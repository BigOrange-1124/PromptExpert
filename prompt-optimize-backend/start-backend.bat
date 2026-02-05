@echo off
REM Prompt Expert Backend 启动脚本 (Windows)
REM Prompt Expert Backend Startup Script (Windows)

setlocal enabledelayedexpansion

set JAR_FILE=prompt-expert-backend-1.0.0.jar
set LOG_FILE=prompt.log
set PID_FILE=app.pid

echo ================================
echo Prompt Expert Backend 启动中...
echo Starting Prompt Expert Backend...
echo ================================

REM 检查 JAR 文件是否存在
if not exist "%JAR_FILE%" (
    echo [ERROR] JAR file %JAR_FILE% not found!
    echo [WARNING] Please run 'mvn clean package' first to build the JAR file.
    pause
    exit /b 1
)

REM 设置环境变量
set SPRING_AI_OPENAI_API_KEY=sk-491ca01090084184b45694748bfa1bdd
set SPRING_AI_OPENAI_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode
set SPRING_AI_OPENAI_CHAT_OPTIONS_MODEL=qwen3-max-2026-01-23

REM JVM 参数配置
set JVM_OPTS=-Xms512m -Xmx1024m
set JVM_OPTS=%JVM_OPTS% -XX:+UseG1GC
set JVM_OPTS=%JVM_OPTS% -XX:MaxGCPauseMillis=200
set JVM_OPTS=%JVM_OPTS% -XX:+HeapDumpOnOutOfMemoryError
set JVM_OPTS=%JVM_OPTS% -XX:HeapDumpPath=heap_dump.hprof

echo [INFO] Starting application with JAR file: %JAR_FILE%
echo [INFO] Log file: %LOG_FILE%
echo.

REM 启动 Java 应用程序（后台运行）
start /B javaw.exe %JVM_OPTS% ^
    -Dspring.ai.openai.api-key=%SPRING_AI_OPENAI_API_KEY% ^
    -Dspring.ai.openai.base-url=%SPRING_AI_OPENAI_BASE_URL% ^
    -Dspring.ai.openai.chat.options.model=%SPRING_AI_OPENAI_CHAT_OPTIONS_MODEL% ^
    -jar %JAR_FILE% >> %LOG_FILE% 2>&1

REM 获取进程ID（Windows需要其他方法）
for /f "tokens=2" %%i in ('tasklist /fi "imagename eq javaw.exe" /fo table /nh ^| findstr javaw.exe') do (
    set PID=%%i
    goto :found_pid
)

:found_pid
echo %PID% > %PID_FILE%

timeout /t 3 /nobreak >nul

echo [SUCCESS] Application started successfully!
echo [SUCCESS] Log file: %LOG_FILE%
echo.
echo 查看日志: type %LOG_FILE%
echo View logs: type %LOG_FILE%
echo.
echo 停止应用: 使用任务管理器结束 javaw.exe 进程
echo Stop application: Use Task Manager to end javaw.exe process
echo ================================
pause
