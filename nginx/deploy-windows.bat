@echo off
REM Prompt Expert Windows Nginx 部署脚本
REM Prompt Expert Windows Nginx Deployment Script

setlocal enabledelayedexpansion

echo ========================================
echo Prompt Expert Nginx 部署工具
echo Prompt Expert Nginx Deployment Tool
echo ========================================
echo.

REM 设置路径
set NGINX_DIR=C:\nginx
set PROJECT_ROOT=%~dp0..\..
set FRONTEND_DIST=%PROJECT_ROOT%\prompt-explicit-frontend\dist
set NGINX_HTML=%NGINX_DIR%\html\prompt-expert
set NGINX_CONF=%NGINX_DIR%\conf\nginx.conf
set NGINX_CONF_BACKUP=%NGINX_DIR%\conf\nginx.conf.backup

REM 菜单
:menu
echo 请选择操作:
echo Please select an option:
echo.
echo 1. 部署 Deploy
echo 2. 启动 Nginx Start Nginx
echo 3. 停止 Nginx Stop Nginx
echo 4. 重启 Nginx Restart Nginx
echo 5. 查看状态 Check Status
echo 6. 测试配置 Test Configuration
echo 7. 查看日志 View Logs
echo 8. 退出 Exit
echo.

set /p choice="请输入选项 (1-8) / Enter option (1-8): "

if "%choice%"=="1" goto deploy
if "%choice%"=="2" goto start
if "%choice%"=="3" goto stop
if "%choice%"=="4" goto restart
if "%choice%"=="5" goto status
if "%choice%"=="6" goto test
if "%choice%"=="7" goto logs
if "%choice%"=="8" goto end

echo [ERROR] 无效选项 / Invalid option
timeout /t 2 /nobreak >nul
goto menu

:deploy
echo.
echo ========================================
echo 开始部署 / Starting Deployment
echo ========================================
echo.

REM 检查 Nginx 是否安装
if not exist "%NGINX_DIR%\nginx.exe" (
    echo [ERROR] Nginx 未找到于 / Nginx not found at: %NGINX_DIR%
    echo 请先安装 Nginx 到 / Please install Nginx to: %NGINX_DIR%
    pause
    goto menu
)

REM 检查前端构建文件
if not exist "%PROJECT_ROOT%\prompt-expert-frontend\dist" (
    echo [ERROR] 前端构建文件不存在 / Frontend build not found
    echo 请先运行 / Please run: cd prompt-expert-frontend ^&^& npm run build
    pause
    goto menu
)

echo [INFO] 停止 Nginx / Stopping Nginx...
taskkill /F /IM nginx.exe >nul 2>&1

REM 备份原配置
if exist "%NGINX_CONF%" (
    echo [INFO] 备份原配置 / Backing up original configuration...
    copy "%NGINX_CONF%" "%NGINX_CONF_BACKUP%" /Y >nul
)

REM 复制新配置
echo [INFO] 复制配置文件 / Copying configuration file...
copy "%~dp0prompt-expert-windows.conf" "%NGINX_CONF%" /Y

REM 创建静态文件目录
if not exist "%NGINX_HTML%" (
    echo [INFO] 创建静态文件目录 / Creating static files directory...
    mkdir "%NGINX_HTML%"
)

REM 复制前端文件
echo [INFO] 复制前端文件 / Copying frontend files...
xcopy "%PROJECT_ROOT%\prompt-expert-frontend\dist\*" "%NGINX_HTML%" /E /Y /Q

echo.
echo [SUCCESS] 部署完成 / Deployment completed successfully!
echo.
echo 配置文件 / Configuration: %NGINX_CONF%
echo 静态文件 / Static files: %NGINX_HTML%
echo.

pause
goto menu

:start
echo.
echo [INFO] 启动 Nginx / Starting Nginx...
cd /d "%NGINX_DIR%"
start "" nginx.exe
timeout /t 2 /nobreak >nul
echo [SUCCESS] Nginx 已启动 / Nginx started
echo 访问地址 / Access URL: http://localhost:8081
pause
goto menu

:stop
echo.
echo [INFO] 停止 Nginx / Stopping Nginx...
taskkill /F /IM nginx.exe >nul 2>&1
if %errorlevel%==0 (
    echo [SUCCESS] Nginx 已停止 / Nginx stopped
) else (
    echo [WARNING] Nginx 未运行 / Nginx is not running
)
pause
goto menu

:restart
echo.
echo [INFO] 重启 Nginx / Restarting Nginx...
taskkill /F /IM nginx.exe >nul 2>&1
timeout /t 1 /nobreak >nul
cd /d "%NGINX_DIR%"
start "" nginx.exe
timeout /t 2 /nobreak >nul
echo [SUCCESS] Nginx 已重启 / Nginx restarted
echo 访问地址 / Access URL: http://localhost:8081
pause
goto menu

:status
echo.
echo ========================================
echo Nginx 状态 / Nginx Status
echo ========================================
echo.

tasklist /FI "IMAGENAME eq nginx.exe" 2>nul | find /I /N "nginx.exe">nul
if %errorlevel%==0 (
    echo [RUNNING] Nginx 正在运行 / Nginx is running
    echo.
    echo 访问地址 / Access URL: http://localhost:8081
    tasklist /FI "IMAGENAME eq nginx.exe"
) else (
    echo [STOPPED] Nginx 未运行 / Nginx is not running
)

echo.
pause
goto menu

:test
echo.
echo [INFO] 测试 Nginx 配置 / Testing Nginx configuration...
echo.
cd /d "%NGINX_DIR%"
nginx.exe -t
echo.
pause
goto menu

:logs
echo.
echo ========================================
echo Nginx 日志 / Nginx Logs
echo ========================================
echo.

if exist "%NGINX_DIR%\logs\prompt-expert-error.log" (
    echo ========================================
    echo 错误日志 / Error Log (last 50 lines)
    echo ========================================
    powershell -Command "Get-Content '%NGINX_DIR%\logs\prompt-expert-error.log' -Tail 50"
) else (
    echo [INFO] 错误日志不存在 / Error log not found
)

echo.
echo ========================================
echo 访问日志 / Access Log (last 20 lines)
echo ========================================
if exist "%NGINX_DIR%\logs\prompt-expert-access.log" (
    powershell -Command "Get-Content '%NGINX_DIR%\logs\prompt-expert-access.log' -Tail 20"
) else (
    echo [INFO] 访问日志不存在 / Access log not found
)

echo.
pause
goto menu

:end
echo.
echo 感谢使用 / Thank you for using Prompt Expert!
echo.
exit /b 0
