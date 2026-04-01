# 灵雀性能压测助手 - JMeter下载脚本
# PowerShell脚本用于下载和配置JMeter

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  灵雀性能压测助手 - JMeter安装" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$jmeterVersion = "5.6.3"
$downloadUrl = "https://archive.apache.org/dist/jmeter/binaries/apache-jmeter-$jmeterVersion.tgz"
$tarFile = "apache-jmeter-$jmeterVersion.tgz"
$extractDir = "apache-jmeter-$jmeterVersion"
$targetDir = "jmeter"

Write-Host "正在下载 JMeter $jmeterVersion..." -ForegroundColor Yellow
Write-Host "下载地址: $downloadUrl" -ForegroundColor Gray
Write-Host ""

try {
    # 下载JMeter
    Invoke-WebRequest -Uri $downloadUrl -OutFile $tarFile -UseBasicParsing
    Write-Host "✓ 下载完成!" -ForegroundColor Green
    Write-Host ""

    Write-Host "正在解压..." -ForegroundColor Yellow
    
    # 使用tar解压（Windows 10+ 内置支持）
    tar -xzf $tarFile
    
    Write-Host "✓ 解压完成!" -ForegroundColor Green
    Write-Host ""

    Write-Host "正在重命名文件夹..." -ForegroundColor Yellow
    
    # 删除已存在的jmeter文件夹（如果有）
    if (Test-Path $targetDir) {
        Remove-Item -Path $targetDir -Recurse -Force
    }
    
    # 重命名
    Rename-Item -Path $extractDir -NewName $targetDir
    
    Write-Host "✓ 配置完成!" -ForegroundColor Green
    Write-Host ""

    # 清理下载的压缩包
    Write-Host "正在清理临时文件..." -ForegroundColor Yellow
    Remove-Item -Path $tarFile -Force
    Write-Host "✓ 清理完成!" -ForegroundColor Green
    Write-Host ""

    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  JMeter安装成功!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "JMeter已安装到: $(Get-Location)\$targetDir" -ForegroundColor White
    Write-Host ""
    Write-Host "现在可以运行: docker-compose up -d" -ForegroundColor Cyan
    Write-Host ""

} catch {
    Write-Host ""
    Write-Host "✗ 安装失败: $_" -ForegroundColor Red
    Write-Host ""
    Write-Host "请尝试手动下载:" -ForegroundColor Yellow
    Write-Host "1. 访问: $downloadUrl" -ForegroundColor Gray
    Write-Host "2. 下载并解压到当前目录" -ForegroundColor Gray
    Write-Host "3. 将解压后的文件夹重命名为 'jmeter'" -ForegroundColor Gray
    Write-Host ""
}
