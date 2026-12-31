# Stop ONLY the Online Examination & Assessment Platform local processes started by start-local.ps1
$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$pidFile     = Join-Path $projectRoot ".local-run\pids.json"

function Stop-ProcessTree([int]$rootPid) {
    if ($rootPid -le 0) { return }
    $children = Get-CimInstance Win32_Process -Filter "ParentProcessId = $rootPid" -ErrorAction SilentlyContinue
    foreach ($child in $children) {
        Stop-ProcessTree -rootPid ([int]$child.ProcessId)
    }
    $proc = Get-Process -Id $rootPid -ErrorAction SilentlyContinue
    if ($null -ne $proc) {
        Stop-Process -Id $rootPid -Force -ErrorAction SilentlyContinue
        Write-Host "[STOPPED] PID $rootPid ($($proc.ProcessName))" -ForegroundColor Green
    }
}

if (-not (Test-Path $pidFile)) {
    Write-Host "No .local-run/pids.json file found. No tracked processes were started by start-local.ps1." -ForegroundColor Yellow
    exit 0
}

$pids = Get-Content -Path $pidFile -Raw | ConvertFrom-Json

Write-Host "=== Stopping Local Platform Processes ===" -ForegroundColor Cyan
if ($pids.frontendPid) {
    Stop-ProcessTree -rootPid ([int]$pids.frontendPid)
}
if ($pids.backendPid) {
    Stop-ProcessTree -rootPid ([int]$pids.backendPid)
}

Remove-Item -Path $pidFile -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 1

$port8080Busy = [bool](Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue)
$port5173Busy = [bool](Get-NetTCPConnection -LocalPort 5173 -State Listen -ErrorAction SilentlyContinue)

Write-Host "Port 8080 free: $(-not $port8080Busy)"
Write-Host "Port 5173 free: $(-not $port5173Busy)"
Write-Host "Note: MySQL service 'MySQL2610' was left untouched." -ForegroundColor Gray
