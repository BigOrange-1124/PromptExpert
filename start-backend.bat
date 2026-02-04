@echo off
REM Prompt Optimizer Backend - Startup Script

echo ========================================
echo   Checking Environment...
echo ========================================
echo.

java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed!
    echo Please install Java 17+ from: https://adoptium.net/
    echo.
    echo Quick install with winget (PowerShell as Administrator):
    echo   winget install EclipseAdoptium.Temurin.17.JDK
    pause
    exit /b 1
)

echo [OK] Java is installed
java -version

echo.
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Maven is not installed!
    echo Please install Maven from: https://maven.apache.org/download.cgi
    echo.
    echo Quick install with winget (PowerShell as Administrator):
    echo   winget install Apache.Maven
    pause
    exit /b 1
)

echo [OK] Maven is installed
mvn -version

echo.
echo ========================================
echo   Starting Backend Service...
echo ========================================
echo.

REM Check if API keys are configured
echo [INFO] Make sure to set your API keys:
echo   - OPENAI_API_KEY (optional)
echo   - ANTHROPIC_API_KEY (optional)
echo   - GOOGLE_API_KEY (optional)
echo.
echo You can set them in:
echo   1. Environment variables
echo   2. application.yml file
echo.

cd prompt-optimize-backend

echo [INFO] Compiling and running Spring Boot application...
echo.

mvn spring-boot:run

pause
