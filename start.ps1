# FarmerIsland - one command start (Windows)
# Requires: Java 17+, Node.js 20+, Maven (winget install Apache.Maven)

$ErrorActionPreference = "Stop"

function Test-Command($name) {
    return $null -ne (Get-Command $name -ErrorAction SilentlyContinue)
}

if (-not (Test-Command java)) {
    Write-Host "Install Java 17: winget install Microsoft.OpenJDK.17" -ForegroundColor Red
    exit 1
}
if (-not (Test-Command mvn)) {
    Write-Host "Install Maven: winget install Apache.Maven" -ForegroundColor Red
    exit 1
}
if (-not (Test-Command node)) {
    Write-Host "Install Node.js: winget install OpenJS.NodeJS.LTS" -ForegroundColor Red
    exit 1
}

# Use ASCII path if current folder has special characters (e.g. İ in Farmerİsland)
$Source = $PSScriptRoot
$Runtime = "C:\FarmerIsland"

if ($Source -match '[^\u0000-\u007F]' -or $Source -like '*OneDrive*') {
    Write-Host "Syncing project to $Runtime (fixes Windows path issues)..." -ForegroundColor Yellow
    New-Item -ItemType Directory -Force -Path $Runtime | Out-Null
    robocopy $Source $Runtime /MIR /XD node_modules target .next .git backend\target backend\.data frontend\node_modules frontend\.next /NFL /NDL /NJH /NJS /nc /ns /np | Out-Null
    if ($LASTEXITCODE -ge 8) { throw "Failed to sync project to $Runtime" }
    $Root = $Runtime
} else {
    $Root = $Source
}

$Backend = Join-Path $Root "backend"
$Frontend = Join-Path $Root "frontend"

Write-Host "`n=== Building Spring Boot API (MySQL: farmerisland) ===" -ForegroundColor Green
Write-Host "DB user: root | Flyway will create tables + demo data on first start" -ForegroundColor Gray
Write-Host "If DB is empty, run scripts\reset-mysql.sql in MySQL then start again.`n" -ForegroundColor Gray
Push-Location $Backend
$env:SPRING_PROFILES_ACTIVE = "mysql"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "farhad20111!"
& mvn clean package -DskipTests -q
if ($LASTEXITCODE -ne 0) {
    Pop-Location
    Write-Host "Backend build failed. Run: cd backend; mvn clean package -DskipTests" -ForegroundColor Red
    exit 1
}

$jar = Join-Path $Backend "target\ecotrace-api-1.0.0.jar"
if (-not (Test-Path $jar)) {
    Pop-Location
    throw "JAR not found: $jar"
}

Write-Host "Starting API on http://localhost:8080/api ..." -ForegroundColor Green
$api = Start-Process -FilePath "java" -ArgumentList "-jar", $jar, "--spring.profiles.active=mysql" -WorkingDirectory $Backend -PassThru -WindowStyle Hidden

Pop-Location

Write-Host "Waiting for API..." -ForegroundColor Gray
$ready = $false
for ($i = 0; $i -lt 90; $i++) {
    try {
        $r = Invoke-WebRequest -Uri "http://localhost:8080/api/products" -UseBasicParsing -TimeoutSec 2
        if ($r.StatusCode -eq 200) { $ready = $true; break }
    } catch { Start-Sleep -Seconds 2 }
}
if (-not $ready) {
    Stop-Process -Id $api.Id -Force -ErrorAction SilentlyContinue
    Write-Host "API did not start in time. Check Java and port 8080." -ForegroundColor Red
    exit 1
}

Write-Host "API ready." -ForegroundColor Green

$envFile = Join-Path $Frontend ".env.local"
if (-not (Test-Path $envFile)) {
    @"
NEXT_PUBLIC_API_URL=http://localhost:8080/api
"@ | Set-Content $envFile -Encoding UTF8
}

Write-Host "`n=== Starting Next.js frontend ===" -ForegroundColor Green
Push-Location $Frontend
if (-not (Test-Path "node_modules")) {
    Write-Host "Installing frontend dependencies (first time only)..." -ForegroundColor Gray
    npm install --silent
}
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  App:  http://localhost:3000/en" -ForegroundColor Cyan
Write-Host "  API:  http://localhost:8080/api" -ForegroundColor Cyan
Write-Host "  Login: consumer@demo.az / Password123!" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

npm run dev

# When frontend stops, stop API
Stop-Process -Id $api.Id -Force -ErrorAction SilentlyContinue
Pop-Location
