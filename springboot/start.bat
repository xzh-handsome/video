@echo off
echo ========================================
echo Spring Boot AI视频生成后端启动脚本
echo ========================================
echo.

echo 检查Java环境...
java -version
if errorlevel 1 (
    echo 错误: 未找到Java环境，请安装JDK 17+
    pause
    exit /b 1
)

echo.
echo 检查Maven环境...
mvn -version
if errorlevel 1 (
    echo 错误: 未找到Maven环境，请安装Maven 3.6+
    pause
    exit /b 1
)

echo.
echo 开始编译和启动项目...
echo.

cd /d "%~dp0"
mvn spring-boot:run

pause
