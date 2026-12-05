$ErrorActionPreference = "Stop"

$Root = $PSScriptRoot
$OpenBotDir = Join-Path $Root "openbot"
$EnvFile = Join-Path $OpenBotDir ".env"
$LogsDir = Join-Path $OpenBotDir ".logs"
New-Item -ItemType Directory -Force -Path $LogsDir | Out-Null

function Get-DotEnvValue([string]$Name, [string]$Default = "") {
  $line = Select-String -Path $EnvFile -Pattern "^\s*$Name=(.*)$" | Select-Object -Last 1
  if (-not $line) { return $Default }
  $val = $line.Matches[0].Groups[1].Value.Trim()
  if (($val.StartsWith('"') -and $val.EndsWith('"')) -or ($val.StartsWith("'") -and $val.EndsWith("'"))) {
    $val = $val.Substring(1, $val.Length - 2)
  }
  if ([string]::IsNullOrEmpty($val)) { return $Default }
  return $val
}

function Test-PortListening([int]$Port) {
  return [bool](Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue)
}

$ServerPort = [int](Get-DotEnvValue "SERVER_PORT" "3001")
$AppPort = [int](Get-DotEnvValue "APP_PORT" "3010")
$LangGraphPort = [int](Get-DotEnvValue "LANGGRAPH_PORT" "4201")
$ComputerPort = 4101
$WorkerSecret = Get-DotEnvValue "WORKER_SHARED_SECRET" "openbot-dev-worker-secret"
$ComputerToken = Get-DotEnvValue "COMPUTER_TOKEN" "openbot-dev-computer-token"
$DatabaseUrl = Get-DotEnvValue "DATABASE_URL" "postgres://openbot:openbot@localhost:5432/openbot"
$LocalComputerDir = Get-DotEnvValue "OPENBOT_LOCAL_COMPUTER_DIR" (Join-Path $Root ".local-computer")

$StartedPids = @()

$BunCmd = (Get-Command bun -ErrorAction Stop).Source
$BunExe = Join-Path (Split-Path $BunCmd -Parent) "node_modules\bun\bin\bun.exe"
if (-not (Test-Path $BunExe)) {
  $BunExe = (Get-Command bun.exe -ErrorAction Stop).Source
}

function Start-BgBun([string]$Name, [string]$WorkDir, [string[]]$CmdArgs, [hashtable]$ExtraEnv) {
  $outLog = Join-Path $LogsDir "$Name.log"
  $errLog = Join-Path $LogsDir "$Name.err.log"
  $prev = @{}
  foreach ($k in $ExtraEnv.Keys) {
    $prev[$k] = [Environment]::GetEnvironmentVariable($k, "Process")
    [Environment]::SetEnvironmentVariable($k, $ExtraEnv[$k], "Process")
  }
  try {
    $proc = Start-Process -FilePath $BunExe -ArgumentList $CmdArgs -WorkingDirectory $WorkDir `
      -RedirectStandardOutput $outLog -RedirectStandardError $errLog `
      -WindowStyle Hidden -PassThru
    Write-Host "Started $Name (PID $($proc.Id))"
    return $proc.Id
  } finally {
    foreach ($k in $ExtraEnv.Keys) {
      [Environment]::SetEnvironmentVariable($k, $prev[$k], "Process")
    }
  }
}

if (-not (Test-PortListening $ComputerPort)) {
  $StartedPids += Start-BgBun "computer" $OpenBotDir @("--env-file=.env", "scripts/start-local-chrome-computer.ts") @{
    PORT = "$ComputerPort"
    COMPUTER_BROWSER_BACKEND = "local-chrome"
    COMPUTER_BROWSER_MODE = "headed"
    COMPUTER_TOKEN = $ComputerToken
    OPENBOT_LOCAL_COMPUTER_DIR = $LocalComputerDir
  }
} else {
  Write-Host "computer already listening on $ComputerPort"
}

if (-not (Test-PortListening $LangGraphPort)) {
  $kiloDisabled = (Get-DotEnvValue "KILO_DISABLE_SECONDARY" "false").ToLower() -eq "true"
  $langGraphEnv = @{
    PORT = "$LangGraphPort"
    OPENBOT_TOOL_URL = "http://localhost:$ServerPort/api/agent-tools/call"
  }
  if (-not $kiloDisabled) {
    $langGraphEnv["BOT_PROVIDER"] = "openai"
    $langGraphEnv["OPENAI_BASE_URL"] = "https://ai-gateway.kilo.ai/api/v1"
    $langGraphEnv["OPENAI_API_KEY"] = (Get-DotEnvValue "KILO_API_KEY" "anonymous")
    $langGraphEnv["BOT_MODEL"] = "kilo-auto/free"
    $langGraphEnv["BOT_RESPONSES_API"] = "false"
  }
  $StartedPids += Start-BgBun "langgraph" (Join-Path $OpenBotDir "agent-langgraph") @("--env-file=../.env", "src/index.ts") $langGraphEnv
} else {
  Write-Host "langgraph already listening on $LangGraphPort"
}

if (-not (Test-PortListening $ServerPort)) {
  $StartedPids += Start-BgBun "server" (Join-Path $OpenBotDir "server") @("--env-file=../.env", "src/production-entry.ts") @{
    PORT = "$ServerPort"
    SERVER_PORT = "$ServerPort"
    AGENT_COMPUTER_URL = "http://127.0.0.1:$ComputerPort"
    COMPUTER_SUPERVISOR_URL = ""
    COMPUTER_TOKEN = $ComputerToken
    WORKER_SHARED_SECRET = $WorkerSecret
    MANAGED_AGENT_AG_UI_URL = "http://localhost:$LangGraphPort/ag-ui"
  }
} else {
  Write-Host "server already listening on $ServerPort"
}

# Wait briefly for server before starting worker so worker handoff finds /internal/routines/run
for ($i = 0; $i -lt 30; $i++) {
  try {
    $r = Invoke-WebRequest -Uri "http://localhost:$ServerPort/api/copilotkit/info" -UseBasicParsing -TimeoutSec 2
    if ($r.StatusCode -eq 200) { break }
  } catch {}
  Start-Sleep -Seconds 1
}

$workerRunning = Get-CimInstance Win32_Process -Filter "Name='bun.exe'" -ErrorAction SilentlyContinue |
  Where-Object { $_.CommandLine -match "worker[\\/]src[\\/]index\.ts" }
if (-not $workerRunning) {
  $StartedPids += Start-BgBun "worker" $OpenBotDir @("--env-file=.env", "worker/src/index.ts") @{
    DATABASE_URL = $DatabaseUrl
    SERVER_INTERNAL_URL = "http://localhost:$ServerPort"
    WORKER_SHARED_SECRET = $WorkerSecret
  }
} else {
  Write-Host "worker already running"
}

if (-not (Test-PortListening $AppPort)) {
  $StartedPids += Start-BgBun "app" (Join-Path $OpenBotDir "app") @("--env-file=../.env", "serve.ts") @{
    APP_PORT = "$AppPort"
    SERVER_PORT = "$ServerPort"
  }
} else {
  Write-Host "app already listening on $AppPort"
}

if ($StartedPids.Count -gt 0) {
  Write-Host "Services running (PIDs: $($StartedPids -join ', ')). Waiting..."
  Wait-Process -Id $StartedPids -ErrorAction SilentlyContinue
}
