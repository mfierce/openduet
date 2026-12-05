param(
  [Parameter(Mandatory = $true)]
  [ValidateSet("deepseek", "kilo")]
  [string]$Provider,
  [string]$KiloApiKey = ""
)

$ErrorActionPreference = "Stop"

$Root = $PSScriptRoot
$OpenBotDir = Join-Path $Root "openbot"
$EnvPath = Join-Path $OpenBotDir ".env"
$ModelYamlPath = Join-Path $OpenBotDir "examples\openduet\model.yaml"

function Set-EnvVar([string]$text, [string]$name, [string]$val) {
  if ($text -match "(?m)^$name=") {
    return [regex]::Replace($text, "(?m)^$name=.*$", "$name=$val")
  } elseif ($text -match "(?m)^#\s*$name=") {
    return [regex]::Replace($text, "(?m)^#\s*$name=.*$", "$name=$val")
  } else {
    return ($text.TrimEnd() + "`n$name=$val`n")
  }
}

$envText = Get-Content $EnvPath -Raw
$modelText = Get-Content $ModelYamlPath -Raw

if ($Provider -eq "kilo") {
  $keyToUse = if (-not [string]::IsNullOrWhiteSpace($KiloApiKey)) { $KiloApiKey.Trim() } else { "anonymous" }
  $envText = Set-EnvVar $envText "BOT_PROVIDER" "openai"
  $envText = Set-EnvVar $envText "OPENAI_BASE_URL" "https://ai-gateway.kilo.ai/api/v1"
  $envText = Set-EnvVar $envText "OPENAI_API_KEY" $keyToUse
  $envText = Set-EnvVar $envText "BOT_MODEL" "kilo-auto/free"
  $envText = Set-EnvVar $envText "AGENT_BOT_MODEL" "kilo-auto/free"
  $envText = Set-EnvVar $envText "BOT_RESPONSES_API" "false"
  if (-not [string]::IsNullOrWhiteSpace($KiloApiKey)) {
    $envText = Set-EnvVar $envText "KILO_API_KEY" $keyToUse
  }
  $modelText = [regex]::Replace($modelText, "(?m)^(\s*default_model:\s*).*$", "`${1}kilo-auto/free")
  Write-Host "Switched primary OpenDuet provider to Kilo Gateway (kilo-auto/free)" -ForegroundColor Green
} else {
  $envText = Set-EnvVar $envText "BOT_PROVIDER" "openai"
  $envText = Set-EnvVar $envText "OPENAI_BASE_URL" "https://100milionseek.top/v1"
  $envText = Set-EnvVar $envText "OPENAI_API_KEY" "hms-dWojxbmgMlg3VhjdNwvHwon1fd6MpEdOkRlSGYKHbQ4"
  $envText = Set-EnvVar $envText "BOT_MODEL" "deepseek-v4.1-flash-free"
  $envText = Set-EnvVar $envText "AGENT_BOT_MODEL" "deepseek-v4.1-flash-free"
  $envText = Set-EnvVar $envText "BOT_RESPONSES_API" "false"
  $modelText = [regex]::Replace($modelText, "(?m)^(\s*default_model:\s*).*$", "`${1}deepseek-v4.1-flash-free")
  Write-Host "Switched primary OpenDuet provider to DeepSeek 100milionseek-3 (deepseek-v4.1-flash-free)" -ForegroundColor Green
}

$envText = $envText -replace "`r`n", "`n"
$modelText = $modelText -replace "`r`n", "`n"
[System.IO.File]::WriteAllText($EnvPath, $envText, [System.Text.UTF8Encoding]::new($false))
[System.IO.File]::WriteAllText($ModelYamlPath, $modelText, [System.Text.UTF8Encoding]::new($false))

Write-Host "Restarting OpenDuet services..." -ForegroundColor Cyan
Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue |
  Where-Object { $_.LocalPort -in @(3001, 3010, 4101, 4201) } |
  ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }
Get-CimInstance Win32_Process -Filter "Name='bun.exe'" -ErrorAction SilentlyContinue |
  Where-Object { $_.CommandLine -match "openduet final" } |
  ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 1
Start-Process -FilePath "powershell" -ArgumentList "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", (Join-Path $Root "start-openduet-services.ps1") -WindowStyle Hidden
for ($i = 0; $i -lt 30; $i++) {
  try {
    $r = Invoke-RestMethod "http://127.0.0.1:3001/api/copilotkit/info" -TimeoutSec 2
    if ($r.licenseStatus -eq "valid") { break }
  } catch {}
  Start-Sleep -Seconds 1
}
Write-Host "OpenDuet restarted cleanly." -ForegroundColor Green
