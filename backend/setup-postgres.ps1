# PostgreSQL Setup Script for CloudCostAI
# This script creates the PostgreSQL database and user

# Note: Make sure PostgreSQL is installed and running first
# https://www.postgresql.org/download/windows/

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "CloudCostAI PostgreSQL Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Write-Host "`nChecking PostgreSQL..." -ForegroundColor Yellow

# Try to connect to PostgreSQL
try {
    $psqlPath = Get-Command psql -ErrorAction Stop | Select-Object -ExpandProperty Source
    Write-Host "✓ PostgreSQL found at: $psqlPath" -ForegroundColor Green
} catch {
    Write-Host "✗ PostgreSQL not found or not in PATH" -ForegroundColor Red
    Write-Host "  Please install PostgreSQL from: https://www.postgresql.org/download/windows/" -ForegroundColor Yellow
    Write-Host "  Or add PostgreSQL bin folder to your PATH" -ForegroundColor Yellow
    exit 1
}

Write-Host "`nEnter PostgreSQL connection details:" -ForegroundColor Cyan
$pgUser = Read-Host "PostgreSQL user (default: postgres)"
if ([string]::IsNullOrEmpty($pgUser)) { $pgUser = "postgres" }

$pgPassword = Read-Host "PostgreSQL password" -AsSecureString
$pgPasswordPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToCoTaskMemUnicode($pgPassword))

Write-Host "`nCreating database 'cloudcostai'..." -ForegroundColor Yellow

# Create database
$env:PGPASSWORD = $pgPasswordPlain
try {
    & psql -U $pgUser -h localhost -c "CREATE DATABASE cloudcostai;" 2>&1
    
    if ($LASTEXITCODE -eq 0 -or $output -like "*already exists*") {
        Write-Host "✓ Database created successfully (or already exists)" -ForegroundColor Green
    } else {
        throw "Failed to create database"
    }
} catch {
    Write-Host "✗ Error: $_" -ForegroundColor Red
    exit 1
} finally {
    Remove-Item Env:\PGPASSWORD
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "PostgreSQL setup complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "`nDatabase: cloudcostai" -ForegroundColor Cyan
Write-Host "User: $pgUser" -ForegroundColor Cyan
Write-Host "Host: localhost" -ForegroundColor Cyan
Write-Host "Port: 5432" -ForegroundColor Cyan

Write-Host "`nNext steps:" -ForegroundColor Yellow
Write-Host "1. Update backend/src/main/resources/application.yml with your credentials (if different)" -ForegroundColor Cyan
Write-Host "2. Run: .\run-backend.ps1" -ForegroundColor Cyan
