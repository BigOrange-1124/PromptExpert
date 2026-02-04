@echo off
setlocal

REM 设置自定义 JAVA_HOME 和 Maven 路径
set JAVA_HOME=D:\AI\jdk
set MAVEN_HOME=D:\AI\maven
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%

echo ========================================
echo   Prompt Optimizer Backend
echo ========================================
echo.
echo Java Home: %JAVA_HOME%
echo Maven Home: %MAVEN_HOME%
echo.

echo Checking Java...
java -version
echo.

echo Checking Maven...
call mvn -version
echo.

echo ========================================
echo   Starting Backend Service...
echo ========================================
echo.

cd prompt-optimize-backend

echo [INFO] Building and starting Spring Boot application...
echo.

mvn clean install -DskipTests && mvn spring-boot:run

pause
