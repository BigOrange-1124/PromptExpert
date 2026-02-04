@echo off
echo ========================================
echo   配置 Java 和 Maven 系统环境变量
echo ========================================
echo.

echo 正在设置 JAVA_HOME...
setx JAVA_HOME "D:\AI\jdk" /M
if %errorlevel% equ 0 (
    echo [OK] JAVA_HOME 设置成功
) else (
    echo [ERROR] JAVA_HOME 设置失败
)
echo.

echo 正在设置 MAVEN_HOME...
setx MAVEN_HOME "D:\AI\maven" /M
if %errorlevel% equ 0 (
    echo [OK] MAVEN_HOME 设置成功
) else (
    echo [ERROR] MAVEN_HOME 设置失败
)
echo.

echo 正在添加 Java 和 Maven 到 PATH...
setx PATH "%PATH%;%%JAVA_HOME%%\bin;%%MAVEN_HOME%%\bin" /M
if %errorlevel% equ 0 (
    echo [OK] PATH 更新成功
) else (
    echo [ERROR] PATH 更新失败
)
echo.

echo ========================================
echo   配置完成！
echo ========================================
echo.
echo 请按以下步骤操作：
echo 1. 关闭所有命令提示符和 PowerShell 窗口
echo 2. 重新打开命令提示符
echo 3. 运行以下命令验证配置：
echo    java -version
echo    mvn -version
echo.
pause
