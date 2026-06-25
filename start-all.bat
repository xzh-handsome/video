@echo off
chcp 65001 >nul

echo ===========================================
echo    多模态融合AI视频智能生成系统 - 一键启动
echo ===========================================
echo.

echo [1/3] 正在检查端口占用...
netstat -ano | findstr ":8080" >nul
if %errorlevel% equ 0 (
    echo 端口 8080 被占用，正在释放...
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080"') do (
        taskkill /F /PID %%a >nul 2>&1
    )
    timeout /t 2 /nobreak >nul
)

netstat -ano | findstr ":5173" >nul
if %errorlevel% equ 0 (
    echo 端口 5173 被占用，正在释放...
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":5173"') do (
        taskkill /F /PID %%a >nul 2>&1
    )
    timeout /t 2 /nobreak >nul
)
echo 端口检查完成！
echo.

echo [2/3] 正在启动后端服务 (Spring Boot)...
start "后端服务" /D "%~dp0springboot" mvnw.cmd spring-boot:run
echo 后端服务启动中，请等待加载...
timeout /t 15 /nobreak >nul
echo.

echo [3/3] 正在启动前端服务 (Vue3 + Vite)...
start "前端服务" /D "%~dp0my-vue3-project" npm run dev
echo 前端服务启动中...
echo.

echo ===========================================
echo             启动完成！
echo ===========================================
echo.
echo 服务地址：
echo - 前端页面: http://localhost:5173
echo - 后端API:  http://localhost:8080
echo.
echo 提示：
echo - 首次启动可能需要下载依赖，请耐心等待
echo - 如果遇到问题，请检查网络连接和防火墙设置
echo.
echo 按任意键关闭此窗口...
pause >nul