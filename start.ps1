# 灵雀性能压测助手 - 快速启动脚本
# PowerShell脚本用于启动所有服务

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  灵雀性能压测助手 - 启动中..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查MySQL数据库
Write-Host "检查数据库..." -ForegroundColor Yellow
try {
    mysql --version | Out-Null
    mysql -u root -pAbc2123qwe -e "CREATE DATABASE IF NOT EXISTS lingque_performance_test;" 2>$null
    Write-Host "✓ 数据库就绪" -ForegroundColor Green
} catch {
    Write-Host "⚠ 无法连接MySQL，请确保MySQL已启动" -ForegroundColor Yellow
}
Write-Host ""

# 创建输出目录
if (-not (Test-Path "test-output")) {
    New-Item -ItemType Directory -Path "test-output" | Out-Null
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  服务启动说明" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "请在单独的终端窗口中执行以下命令:" -ForegroundColor White
Write-Host ""
Write-Host "1. 启动Mock服务 (终端1):" -ForegroundColor Yellow
Write-Host "   cd mock-service" -ForegroundColor Gray
Write-Host "   java -jar target/mock-service-1.0.0.jar" -ForegroundColor Gray
Write-Host ""
Write-Host "2. 启动后端服务 (终端2):" -ForegroundColor Yellow
Write-Host "   cd backend" -ForegroundColor Gray
Write-Host "   java -jar target/performance-test-1.0.0.jar" -ForegroundColor Gray
Write-Host ""
Write-Host "3. 启动前端服务 (终端3):" -ForegroundColor Yellow
Write-Host "   cd frontend" -ForegroundColor Gray
Write-Host "   npm run dev" -ForegroundColor Gray
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  访问地址" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "前端界面:    http://localhost:3000" -ForegroundColor Green
Write-Host "后端API:     http://localhost:8082" -ForegroundColor Green
Write-Host "Mock服务:    http://localhost:8081" -ForegroundColor Green
Write-Host ""
Write-Host "所有服务已就绪！" -ForegroundColor Cyan
Write-Host ""
