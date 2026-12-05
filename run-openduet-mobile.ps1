$ErrorActionPreference = "Stop"

$Root = $PSScriptRoot
$OpenBotDir = Join-Path $Root "openbot"
$AdbExe = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
$KiriWinExe = Join-Path $env:LOCALAPPDATA "Kiri\kiri-win.exe"

if (-not (Test-Path $AdbExe)) {
  throw "adb.exe not found at $AdbExe"
}

Write-Host "==> [1/4] Checking Kiri Docker & Postgres..." -ForegroundColor Cyan
$dockerVer = docker info --format '{{.ServerVersion}}' 2>$null
if (-not $dockerVer) {
  if (Test-Path $KiriWinExe) {
    Start-Process -FilePath $KiriWinExe
    for ($i = 0; $i -lt 30; $i++) {
      $dockerVer = docker info --format '{{.ServerVersion}}' 2>$null
      if ($LASTEXITCODE -eq 0 -and $dockerVer) { break }
      Start-Sleep -Seconds 2
    }
  }
}
if (-not $dockerVer) {
  throw "Kiri Docker daemon is not running."
}

docker compose -f (Join-Path $OpenBotDir "docker-compose.yml") --env-file (Join-Path $OpenBotDir ".env") up -d --no-build postgres | Out-Null
for ($i = 0; $i -lt 20; $i++) {
  docker compose -f (Join-Path $OpenBotDir "docker-compose.yml") --env-file (Join-Path $OpenBotDir ".env") exec -T postgres pg_isready -U openbot -d openbot 2>$null | Out-Null
  if ($LASTEXITCODE -eq 0) { break }
  Start-Sleep -Seconds 1
}

Write-Host "==> [2/4] Ensuring OpenDuet services are running..." -ForegroundColor Cyan
$needStart = -not (Get-NetTCPConnection -LocalPort 3001 -State Listen -ErrorAction SilentlyContinue) -or
             -not (Get-NetTCPConnection -LocalPort 3010 -State Listen -ErrorAction SilentlyContinue)
if ($needStart) {
  Start-Process -FilePath "powershell" -ArgumentList "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", (Join-Path $Root "start-openduet-services.ps1") -WindowStyle Hidden
}

for ($i = 0; $i -lt 30; $i++) {
  try {
    $r1 = Invoke-WebRequest -Uri "http://127.0.0.1:3001/api/copilotkit/info" -UseBasicParsing -TimeoutSec 2
    $r2 = Invoke-WebRequest -Uri "http://127.0.0.1:3010/" -UseBasicParsing -TimeoutSec 2
    if ($r1.StatusCode -eq 200 -and $r2.StatusCode -eq 200) { break }
  } catch {}
  Start-Sleep -Seconds 1
}

Write-Host "==> [3/4] Detecting connected Android device..." -ForegroundColor Cyan
& $AdbExe start-server | Out-Null
$devices = (& $AdbExe devices) | Select-String -Pattern "^([^\s]+)\s+device$"
if (-not $devices) {
  throw "No authorized Android device connected via ADB. Enable USB debugging and connect your phone."
}
$serial = $devices[0].Matches[0].Groups[1].Value
Write-Host "    Connected device: $serial" -ForegroundColor Green

Write-Host "==> [4/4] Setting up ADB reverse (3010, 3001) and opening OpenDuet APK..." -ForegroundColor Cyan
& $AdbExe -s $serial reverse tcp:3010 tcp:3010
& $AdbExe -s $serial reverse tcp:3001 tcp:3001
$pkg = (& $AdbExe -s $serial shell pm list packages com.openduet.app) -join ""
if ($pkg -match "com\.openduet\.app") {
  & $AdbExe -s $serial shell am start -n com.openduet.app/.MainActivity
} else {
  & $AdbExe -s $serial shell am start -a android.intent.action.VIEW -d "http://localhost:3010/"
}

Write-Host ""
Write-Host "OpenDuet is open on your phone ($serial) at http://localhost:3010/" -ForegroundColor Green
Write-Host "Tip: In Chrome on your phone, tap Menu (3 dots) -> 'Add to Home screen' / 'Install app' for a full-screen mobile app." -ForegroundColor Yellow
