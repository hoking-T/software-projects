# fitclub-system 一键启停脚本
# 用法：powershell -ExecutionPolicy Bypass -File .\start-all.ps1
#       停止：powershell -ExecutionPolicy Bypass -File .\start-all.ps1 -Stop
param([switch]$Stop)

$ErrorActionPreference = 'Stop'

$proj      = 'C:\Users\Lenovo\Desktop\fitclub-system'
$dbHome    = 'C:\Users\Lenovo\fitclub-db'
$mysqlBin  = 'C:\Program Files\MySQL\MySQL Server 8.0\bin'
$java      = 'D:\develop\Java\jdk-21\bin\java.exe'
$npm       = 'C:\Users\Lenovo\AppData\Local\Doubao\User Data\sandbox_runtime\bases\443d029cf52a32ab98529bf54f395ce1\node\npm.cmd'
$jar       = Join-Path $proj 'backend\target\fitclub-backend-1.0.0.jar'
$dbPort    = 3307
$apiPort   = 8081
$webPort   = 5173

function Test-Port([int]$Port) {
    [bool](Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue)
}

function Wait-Port([int]$Port, [string]$Name, [int]$TimeoutSec = 90) {
    for ($i = 0; $i -lt $TimeoutSec; $i++) {
        if (Test-Port $Port) { Write-Host "[OK] $Name 已就绪 (端口 $Port)"; return $true }
        Start-Sleep -Seconds 1
    }
    Write-Host "[!!] $Name 启动超时，请查看 $dbHome 下的日志"; return $false
}

if ($Stop) {
    Write-Host '正在停止服务...'
    Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
        Where-Object { $_.CommandLine -like "*fitclub-backend*" } |
        ForEach-Object { taskkill /PID $_.ProcessId /T /F | Out-Null; Write-Host "[STOP] 后端 $($_.ProcessId)" }
    if (Test-Port $webPort) {
        $own = (Get-NetTCPConnection -State Listen -LocalPort $webPort | Select-Object -First 1).OwningProcess
        taskkill /PID $own /T /F | Out-Null; Write-Host "[STOP] 前端 $own"
    }
    Get-CimInstance Win32_Process -Filter "Name='mysqld.exe'" |
        Where-Object { $_.CommandLine -like '*fitclub-db*' } |
        ForEach-Object { taskkill /PID $_.ProcessId /T /F | Out-Null; Write-Host "[STOP] MySQL $($_.ProcessId)" }
    Write-Host '已停止。'
    return
}

# 1) MySQL（3307，项目专用实例，不影响你原有的 3306 服务）
if (-not (Test-Port $dbPort)) {
    Start-Process -FilePath (Join-Path $mysqlBin 'mysqld.exe') `
        -ArgumentList "--defaults-file=$dbHome/my.ini" -WindowStyle Hidden
    [void](Wait-Port $dbPort 'MySQL' 60)
} else { Write-Host "[SKIP] MySQL 已在运行 (端口 $dbPort)" }

# 2) 后端（8081；8080 被系统进程占用）
if (-not (Test-Port $apiPort)) {
    $env:SPRING_DATASOURCE_URL = "jdbc:mysql://127.0.0.1:$dbPort/fitclub?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
    $env:SPRING_DATASOURCE_USERNAME = 'root'
    $env:SPRING_DATASOURCE_PASSWORD = 'root'
    # mybatis-spring 3.0.3 覆盖 jar 内的 2.1.2（解决 Spring Boot 3.2 兼容问题）
    Start-Process -FilePath $java `
        -ArgumentList "-Dloader.path=$dbHome\mybatis-spring-3.0.3.jar", '-cp', $jar,
                      'org.springframework.boot.loader.launch.PropertiesLauncher', "--server.port=$apiPort" `
        -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $dbHome 'backend.log2') `
        -RedirectStandardError  (Join-Path $dbHome 'backend.err2.log')
    [void](Wait-Port $apiPort '后端 API' 120)
} else { Write-Host "[SKIP] 后端 已在运行 (端口 $apiPort)" }

# 3) 前端
if (-not (Test-Port $webPort)) {
    $env:VITE_API_TARGET = "http://127.0.0.1:$apiPort"
    Start-Process -FilePath $npm -ArgumentList 'run', 'dev' -WorkingDirectory (Join-Path $proj 'frontend') `
        -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $dbHome 'frontend.log2') `
        -RedirectStandardError  (Join-Path $dbHome 'frontend.err2.log')
    [void](Wait-Port $webPort '前端页面' 90)
} else { Write-Host "[SKIP] 前端 已在运行 (端口 $webPort)" }

Write-Host ''
Write-Host '访问 http://127.0.0.1:5173/'
Write-Host '演示账号（密码均为 123456）：admin / coach001 / member001'
Write-Host "接口文档 http://127.0.0.1:$apiPort/swagger-ui/index.html"
