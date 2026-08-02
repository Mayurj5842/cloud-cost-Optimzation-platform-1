# CloudCostAI Backend Setup Script
# Run this in PowerShell to set up Maven PATH and start the backend

# Add Maven to PATH
$env:PATH += ";C:\Maven\maven-3.10.0-rc-1\bin"

# Navigate to backend directory
Push-Location "c:\Users\LENOVO\Desktop\CloudCostAI\frontend\backend"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "CloudCostAI Auth Backend Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Write-Host "`nStep 1: Cleaning and Building Backend..." -ForegroundColor Yellow
mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n✓ Build successful!" -ForegroundColor Green
} else {
    Write-Host "`n✗ Build failed! Check errors above." -ForegroundColor Red
    Pop-Location
    exit 1
}

Write-Host "`nStep 2: Starting Spring Boot Backend..." -ForegroundColor Yellow
Write-Host "Backend will run on http://localhost:8081" -ForegroundColor Cyan
Write-Host "Press Ctrl+C to stop the backend." -ForegroundColor Cyan
Write-Host "`n"

mvn spring-boot:run

Pop-Location
