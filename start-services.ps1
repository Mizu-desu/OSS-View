# ====================================================
# OSS-View 项目启动脚本
# 用于同时启动前端和后端服务
# ====================================================

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "  OSS-View 项目启动脚本" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# 设置项目根目录
$PROJECT_ROOT = "C:\Users\0\Desktop\OSS-View"
$FRONTEND_DIR = "$PROJECT_ROOT\frontend"
$BACKEND_DIR = "$PROJECT_ROOT\backend"

# 检查目录是否存在
if (-not (Test-Path $FRONTEND_DIR)) {
    Write-Host "[错误] 前端目录不存在: $FRONTEND_DIR" -ForegroundColor Red
    exit 1
}

if (-not (Test-Path $BACKEND_DIR)) {
    Write-Host "[错误] 后端目录不存在: $BACKEND_DIR" -ForegroundColor Red
    exit 1
}

# 函数：启动前端服务
function Start-Frontend {
    Write-Host "[前端] 正在启动前端服务..." -ForegroundColor Green
    
    # 检查node_modules是否存在
    if (-not (Test-Path "$FRONTEND_DIR\node_modules")) {
        Write-Host "[前端] 首次运行，正在安装依赖..." -ForegroundColor Yellow
        Set-Location $FRONTEND_DIR
        npm install
        if ($LASTEXITCODE -ne 0) {
            Write-Host "[前端] 依赖安装失败！" -ForegroundColor Red
            return $false
        }
    }
    
    # 启动前端开发服务器
    Set-Location $FRONTEND_DIR
    Write-Host "[前端] 启动 Vite 开发服务器..." -ForegroundColor Green
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$FRONTEND_DIR'; node node_modules\vite\bin\vite.js" -WindowStyle Normal
    
    Write-Host "[前端] 前端服务已启动 (http://localhost:3000)" -ForegroundColor Green
    return $true
}

# 函数：启动后端服务
function Start-Backend {
    Write-Host "[后端] 正在启动后端服务..." -ForegroundColor Green
    
    # 检查Maven是否安装
    try {
        $mvnVersion = mvn -version 2>&1
        if ($LASTEXITCODE -ne 0) {
            Write-Host "[后端] Maven 未安装或未配置环境变量！" -ForegroundColor Red
            return $false
        }
    } catch {
        Write-Host "[后端] Maven 未安装或未配置环境变量！" -ForegroundColor Red
        return $false
    }
    
    # 启动用户服务
    $service = "$BACKEND_DIR\oss-user-service"
    if (Test-Path $service) {
        Write-Host "[后端] 启动 oss-user-service..." -ForegroundColor Green
        Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$service'; mvn spring-boot:run" -WindowStyle Normal
    } else {
        Write-Host "[后端] 错误: 找不到 oss-user-service 服务！" -ForegroundColor Red
        return $false
    }
    
    Write-Host "[后端] 后端服务已启动 (http://localhost:8080)" -ForegroundColor Green
    return $true
}

# 函数：检查端口占用
function Check-Port {
    param($port)
    $connection = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
    return $connection -ne $null
}

# 主流程
Write-Host ""
Write-Host "========== 环境检查 ==========" -ForegroundColor Cyan

# 检查Node.js
try {
    $nodeVersion = node -v 2>&1
    Write-Host "[✓] Node.js: $nodeVersion" -ForegroundColor Green
} catch {
    Write-Host "[✗] Node.js 未安装！" -ForegroundColor Red
    exit 1
}

# 检查Java
try {
    $javaVersion = java -version 2>&1 | Select-Object -First 1
    Write-Host "[✓] Java: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "[✗] Java 未安装！" -ForegroundColor Red
    exit 1
}

# 检查Maven
try {
    $mvnVersion = mvn -version 2>&1 | Select-Object -First 1
    Write-Host "[✓] Maven: $mvnVersion" -ForegroundColor Green
} catch {
    Write-Host "[✗] Maven 未安装！" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "========== 启动服务 ==========" -ForegroundColor Cyan
Write-Host ""

# 询问用户要启动哪些服务
Write-Host "请选择要启动的服务:" -ForegroundColor Yellow
Write-Host "  1. 仅前端"
Write-Host "  2. 仅后端"
Write-Host "  3. 前端 + 后端 (全部)"
Write-Host ""
$choice = Read-Host "请输入选项 (1/2/3)"

switch ($choice) {
    "1" {
        Start-Frontend
        Write-Host ""
        Write-Host "========== 启动完成 ==========" -ForegroundColor Cyan
        Write-Host "前端地址: http://localhost:3000" -ForegroundColor Green
    }
    "2" {
        Start-Backend
        Write-Host ""
        Write-Host "========== 启动完成 ==========" -ForegroundColor Cyan
        Write-Host "后端地址: http://localhost:8080" -ForegroundColor Green
    }
    "3" {
        # 先启动后端（需要时间启动）
        Start-Backend
        Start-Sleep -Seconds 3
        
        # 再启动前端
        Start-Frontend
        
        Write-Host ""
        Write-Host "========== 启动完成 ==========" -ForegroundColor Cyan
        Write-Host "前端地址: http://localhost:3000" -ForegroundColor Green
        Write-Host "后端地址: http://localhost:8080" -ForegroundColor Green
    }
    default {
        Write-Host "无效的选项！" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""
Write-Host "提示: 所有服务将在新的PowerShell窗口中运行" -ForegroundColor Yellow
Write-Host "提示: 关闭对应窗口即可停止服务" -ForegroundColor Yellow
Write-Host ""
Write-Host "按任意键退出..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
