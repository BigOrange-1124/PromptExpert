@echo off
REM Prompt Optimizer - Development Startup Script
REM This script starts both backend and frontend services

echo ========================================
echo   Prompt Optimizer - Development
echo ========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed or not in PATH
    echo Please install Java 17+ and add it to your PATH
    pause
    exit /b 1
)

REM Check if Node.js is installed
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Node.js is not installed or not in PATH
    echo Please install Node.js 18+ and add it to your PATH
    pause
    exit /b 1
)

echo [INFO] Starting Backend Service...
cd prompt-optimize-backend
start "Prompt Optimizer Backend" cmd /k "mvn spring-boot:run"

REM Wait for backend to start
echo [INFO] Waiting for backend to start...
timeout /t 15 /nobreak >nul

echo [INFO] Starting Frontend Service...
cd ..\prompt-optimize-frontend

REM Check if node_modules exists
if not exist "node_modules" (
    echo [INFO] Installing frontend dependencies...
    call npm install
)

start "Prompt Optimizer Frontend" cmd /k "npm run dev"

cd ..

echo.
echo ========================================
echo   Services Started Successfully!
echo ========================================
echo.
echo Backend:  http://localhost:8080
echo Frontend: http://localhost:5173
echo.
echo Press any key to open the application in your browser...
pause >nul

start http://localhost:5173

echo.
echo To stop the services, close the command windows that opened.
echo.
