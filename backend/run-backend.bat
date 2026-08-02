@echo off
REM CloudCostAI Backend Setup Script
REM Run this in Command Prompt to set up Maven PATH and start the backend

setlocal enabledelayedexpansion

REM Add Maven to PATH
set "PATH=C:\Maven\maven-3.10.0-rc-1\bin;%PATH%"

REM Navigate to backend directory
cd /d "c:\Users\LENOVO\Desktop\CloudCostAI\frontend\backend"

echo.
echo ========================================
echo CloudCostAI Auth Backend Setup
echo ========================================
echo.

echo Step 1: Cleaning and Building Backend...
echo.
call mvn clean package -DskipTests

if errorlevel 1 (
    echo.
    echo X Build failed! Check errors above.
    pause
    exit /b 1
)

echo.
echo [OK] Build successful!
echo.

echo Step 2: Starting Spring Boot Backend...
echo Backend will run on http://localhost:8081
echo Press Ctrl+C to stop the backend.
echo.

call mvn spring-boot:run

pause
