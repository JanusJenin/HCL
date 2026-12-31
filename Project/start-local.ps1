# Start Online Examination & Assessment Platform Locally (Windows PowerShell)
$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendDir  = Join-Path $projectRoot "backend"
$frontendDir = Join-Path $projectRoot "frontend"
$runtimeDir  = Join-Path $projectRoot ".local-run"
$pidFile     = Join-Path $runtimeDir "pids.json"

function Stop-ProcessTree([int]$rootPid) {
    if ($rootPid -le 0) { return }
    $children = Get-CimInstance Win32_Process -Filter "ParentProcessId = $rootPid" -ErrorAction SilentlyContinue
    foreach ($child in $children) {
        Stop-ProcessTree -rootPid ([int]$child.ProcessId)
    }
    Stop-Process -Id $rootPid -Force -ErrorAction SilentlyContinue
}

function Test-PortListening([int]$port) {
    return [bool](Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue)
}

Write-Host "=== Online Examination & Assessment Platform Local Startup ===" -ForegroundColor Cyan

# 1. Ensure Node.js is available in PATH if installed in LocalAppData
$localNode = Join-Path $env:LOCALAPPDATA "Programs\nodejs"
if ((Test-Path $localNode) -and -not ($env:Path -split ';' | Where-Object { $_ -eq $localNode })) {
    $env:Path = "$localNode;$env:Path"
}

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Write-Error "Apache Maven ('mvn') was not found on PATH. Install Maven 3.9+ and retry."
    exit 1
}
$npmCmd = Get-Command npm.cmd -ErrorAction SilentlyContinue
if (-not $npmCmd) {
    Write-Error "Node.js / npm.cmd was not found on PATH. Install Node.js LTS and retry."
    exit 1
}

# 2. Check environment configuration files (never prints secret contents)
$backendEnv = Join-Path $backendDir ".env"
if (-not (Test-Path $backendEnv)) {
    Write-Error "Missing backend .env file at '$backendEnv'. Copy backend\.env.example to backend\.env and configure DB_PASSWORD and JWT_SECRET."
    exit 1
}

$frontendEnv = Join-Path $frontendDir ".env"
$frontendEnvExample = Join-Path $frontendDir ".env.example"
if (-not (Test-Path $frontendEnv) -and (Test-Path $frontendEnvExample)) {
    Copy-Item -Path $frontendEnvExample -Destination $frontendEnv
    Write-Host "[OK] Created frontend/.env from frontend/.env.example" -ForegroundColor Yellow
}

# 3. Ensure MySQL service MySQL2610 is running
Write-Host "[1/4] Checking MySQL service 'MySQL2610'..."
$mysqlService = Get-Service -Name "MySQL2610" -ErrorAction SilentlyContinue
if ($null -eq $mysqlService) {
    if (-not (Test-PortListening 3306)) {
        Write-Error "MySQL service 'MySQL2610' was not found and port 3306 is not listening. Start MySQL first."
        exit 1
    }
    Write-Host "[OK] Port 3306 is listening." -ForegroundColor Green
} elseif ($mysqlService.Status -ne "Running") {
    Write-Host "Starting Windows service 'MySQL2610'..." -ForegroundColor Yellow
    try {
        Start-Service -Name "MySQL2610"
        $mysqlService.WaitForStatus("Running", [TimeSpan]::FromSeconds(20))
        Write-Host "[OK] MySQL2610 started." -ForegroundColor Green
    } catch {
        Write-Error "Unable to start MySQL service 'MySQL2610'. Run PowerShell as Administrator or start MySQL2610 from services.msc. Details: $($_.Exception.Message)"
        exit 1
    }
} else {
    Write-Host "[OK] MySQL2610 is running." -ForegroundColor Green
}

# 4. Prevent conflicting ports before spawning processes
if (Test-PortListening 8080) {
    Write-Error "Port 8080 is already in use. Run .\stop-local.ps1 first or stop the existing process on port 8080."
    exit 1
}
if (Test-PortListening 5173) {
    Write-Error "Port 5173 is already in use. Run .\stop-local.ps1 first or stop the existing process on port 5173."
    exit 1
}

New-Item -ItemType Directory -Path $runtimeDir -Force | Out-Null
$backendOut = Join-Path $runtimeDir "backend.out.log"
$backendErr = Join-Path $runtimeDir "backend.err.log"
$frontendOut = Join-Path $runtimeDir "frontend.out.log"
$frontendErr = Join-Path $runtimeDir "frontend.err.log"

# 5. Start Spring Boot backend independently
Write-Host "[2/4] Starting Spring Boot backend on http://localhost:8080 ..."
$backendProc = Start-Process -FilePath "cmd.exe" `
    -ArgumentList "/c", "mvn spring-boot:run" `
    -WorkingDirectory $backendDir `
    -RedirectStandardOutput $backendOut `
    -RedirectStandardError $backendErr `
    -PassThru `
    -WindowStyle Hidden

$backendReady = $false
for ($i = 0; $i -lt 45; $i++) {
    Start-Sleep -Seconds 2
    if ($backendProc.HasExited) {
        break
    }
    try {
        $healthResp = Invoke-RestMethod -Uri "http://localhost:8080/actuator/health" -Method Get -TimeoutSec 2
        if ($healthResp.status -eq "UP") {
            $backendReady = $true
            break
        }
    } catch {
        # Still booting
    }
}

if (-not $backendReady) {
    Stop-ProcessTree -rootPid $backendProc.Id
    Write-Host "[ERROR] Spring Boot backend failed to become healthy on port 8080." -ForegroundColor Red
    Write-Host "Check logs at: $backendOut and $backendErr" -ForegroundColor Yellow
    if (Test-Path $backendOut) { Get-Content $backendOut -Tail 25 }
    if (Test-Path $backendErr) { Get-Content $backendErr -Tail 15 }
    exit 1
}
Write-Host "[OK] Backend is UP at http://localhost:8080" -ForegroundColor Green

# 6. Install frontend dependencies if missing and start Vite dev server independently
if (-not (Test-Path (Join-Path $frontendDir "node_modules"))) {
    Write-Host "[INFO] Installing frontend dependencies (npm.cmd install)..." -ForegroundColor Yellow
    Push-Location $frontendDir
    & $npmCmd.Source install
    if ($LASTEXITCODE -ne 0) {
        Pop-Location
        Stop-ProcessTree -rootPid $backendProc.Id
        Write-Error "Frontend dependency installation failed."
        exit 1
    }
    Pop-Location
}

Write-Host "[3/4] Starting React Vite frontend on http://localhost:5173 ..."
$frontendProc = Start-Process -FilePath "cmd.exe" `
    -ArgumentList "/c", "npm.cmd run dev" `
    -WorkingDirectory $frontendDir `
    -RedirectStandardOutput $frontendOut `
    -RedirectStandardError $frontendErr `
    -PassThru `
    -WindowStyle Hidden

$frontendReady = $false
for ($i = 0; $i -lt 20; $i++) {
    Start-Sleep -Seconds 1
    if ($frontendProc.HasExited) {
        break
    }
    try {
        $feResp = Invoke-WebRequest -Uri "http://localhost:5173/" -UseBasicParsing -TimeoutSec 2
        if ($feResp.StatusCode -eq 200) {
            $frontendReady = $true
            break
        }
    } catch {
        # Still booting
    }
}

if (-not $frontendReady) {
    Stop-ProcessTree -rootPid $frontendProc.Id
    Stop-ProcessTree -rootPid $backendProc.Id
    Write-Host "[ERROR] React frontend failed to start on port 5173." -ForegroundColor Red
    Write-Host "Check logs at: $frontendOut and $frontendErr" -ForegroundColor Yellow
    if (Test-Path $frontendOut) { Get-Content $frontendOut -Tail 20 }
    if (Test-Path $frontendErr) { Get-Content $frontendErr -Tail 20 }
    exit 1
}
Write-Host "[OK] Frontend is UP at http://localhost:5173" -ForegroundColor Green

# 7. Save ONLY our started process IDs for safe shutdown via stop-local.ps1
@{
    backendPid  = $backendProc.Id
    frontendPid = $frontendProc.Id
    startedAt   = (Get-Date).ToString("o")
} | ConvertTo-Json | Set-Content -Path $pidFile -Encoding UTF8

Write-Host ""
Write-Host "[4/4] Online Examination & Assessment Platform is running locally!" -ForegroundColor Cyan
Write-Host "  Frontend : http://localhost:5173"
Write-Host "  Backend  : http://localhost:8080"
Write-Host "  Swagger  : http://localhost:8080/swagger-ui/index.html"
Write-Host "  Health   : http://localhost:8080/actuator/health"
Write-Host ""
Write-Host "Run .\stop-local.ps1 to stop only these started processes." -ForegroundColor Gray
