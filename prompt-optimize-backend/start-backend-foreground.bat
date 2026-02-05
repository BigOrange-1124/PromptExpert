@echo off
REM Prompt Expert Backend 启动脚本 (前台运行，适合开发调试)
REM Prompt Expert Backend Startup Script (Foreground mode, for development)

setlocal enabledelayedexpansion

set JAR_FILE=prompt-expert-backend-1.0.0.jar

echo ================================
echo Prompt Expert Backend 启动中...
echo Starting Prompt Expert Backend...
echo ================================

REM 检查 JAR 文件是否存在
if not exist "%JAR_FILE%" (
    echo [ERROR] JAR file %JAR_FILE% not found!
    echo [WARNING] Please run 'mvn clean package' first.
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

echo [INFO] Starting application...
echo [INFO] Press Ctrl+C to stop
echo.

REM 前台运行（可以直接看到日志）
java %JVM_OPTS% ^
    -Dspring.ai.openai.api-key=%SPRING_AI_OPENAI_API_KEY% ^
    -Dspring.ai.openai.base-url=%SPRING_AI_OPENAI_BASE_URL% ^
    -Dspring.ai.openai.chat.options.model=%SPRING_AI_OPENAI_CHAT_OPTIONS_MODEL% ^
    -jar %JAR_FILE%

pause
