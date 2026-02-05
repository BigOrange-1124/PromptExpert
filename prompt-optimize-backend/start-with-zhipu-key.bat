@echo off
REM 设置智谱 AI API Key
REM 请将下面的 YOUR_API_KEY_HERE 替换为你的实际 API Key
set ZHIPU_API_KEY=YOUR_API_KEY_HERE

echo Starting Prompt Optimizer Backend with Zhipu AI integration...
echo API Key is set from environment variable
echo.

REM 启动 Spring Boot 应用
mvn spring-boot:run
