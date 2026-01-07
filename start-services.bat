@echo off
chcp 65001 >nul
title OSS-View 项目启动脚本

echo =====================================
echo   OSS-View 项目启动脚本
echo =====================================
echo.

set PROJECT_ROOT=C:\Users\0\Desktop\OSS-View
set FRONTEND_DIR=%PROJECT_ROOT%\frontend
set BACKEND_DIR=%PROJECT_ROOT%\backend

:: 检查目录是否存在
if not exist "%FRONTEND_DIR%" (
    echo [错误] 前端目录不存在: %FRONTEND_DIR%
    pause
    exit /b 1
)

if not exist "%BACKEND_DIR%" (
    echo [错误] 后端目录不存在: %BACKEND_DIR%
    pause
    exit /b 1
)

echo ========== 环境检查 ==========
echo.

:: 检查Node.js
where node >nul 2>nul
if %errorlevel% neq 0 (
    echo [×] Node.js 未安装！
    pause
    exit /b 1
) else (
    for /f "tokens=*" %%i in ('node -v') do set NODE_VERSION=%%i
    echo [√] Node.js: %NODE_VERSION%
)

:: 检查Java
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo [×] Java 未安装！
    pause
    exit /b 1
) else (
    echo [√] Java: 已安装
)

:: 检查Maven
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo [警告] Maven 未安装，后端服务将无法启动
    set MAVEN_INSTALLED=0
) else (
    echo [√] Maven: 已安装
    set MAVEN_INSTALLED=1
)

echo.
echo ========== 启动服务 ==========
echo.
echo 请选择要启动的服务:
echo   1. 仅前端
echo   2. 仅后端
echo   3. 前端 + 后端 (全部)
echo.

set /p choice=请输入选项 (1/2/3): 

if "%choice%"=="1" goto start_frontend
if "%choice%"=="2" goto start_backend
if "%choice%"=="3" goto start_all
echo 无效的选项！
pause
exit /b 1

:start_frontend
echo.
echo [前端] 正在启动前端服务...
cd /d "%FRONTEND_DIR%"
start "OSS-View 前端服务" cmd /k "node node_modules\vite\bin\vite.js"
echo [前端] 前端服务已启动 (http://localhost:3000)
goto finish

:start_backend
if %MAVEN_INSTALLED% equ 0 (
    echo [错误] Maven 未安装，无法启动后端服务！
    pause
    exit /b 1
)
echo.
echo [后端] 正在启动后端服务...
:: 启动用户服务
cd /d "%BACKEND_DIR%\oss-user-service"
start "OSS-User-Service" cmd /k "mvn spring-boot:run"
echo [后端] 后端服务已启动 (http://localhost:8080)
goto finish

:start_all
if %MAVEN_INSTALLED% equ 0 (
    echo [错误] Maven 未安装，无法启动后端服务！
    pause
    exit /b 1
)
echo.
echo [后端] 正在启动后端服务...
:: 启动用户服务
cd /d "%BACKEND_DIR%\oss-user-service"
start "OSS-User-Service" cmd /k "mvn spring-boot:run"
echo [后端] 后端服务已启动 (http://localhost:8080)

timeout /t 3 /nobreak >nul

echo.
echo [前端] 正在启动前端服务...
cd /d "%FRONTEND_DIR%"
start "OSS-View 前端服务" cmd /k "node node_modules\vite\bin\vite.js"
echo [前端] 前端服务已启动 (http://localhost:3000)
goto finish

:finish
echo.
echo ========== 启动完成 ==========
if "%choice%"=="1" (
    echo 前端地址: http://localhost:3000
)
if "%choice%"=="2" (
    echo 后端地址: http://localhost:8080
)
if "%choice%"=="3" (
    echo 前端地址: http://localhost:3000
    echo 后端地址: http://localhost:8080
)
echo.
echo 提示: 所有服务将在新的命令行窗口中运行
echo 提示: 关闭对应窗口即可停止服务
echo.
pause
