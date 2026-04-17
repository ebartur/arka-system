param(
    [string]$InventoryUrl = 'http://localhost:8083',
    [string]$OrdersUrl = 'http://localhost:8084',
    [string]$CatalogUrl = 'http://localhost:8091',
    [string]$PaymentUrl = 'http://localhost:8087',
    [string]$CartUrl = 'http://localhost:8093',
    [string]$ReportsUrl = 'http://localhost:8094',
    [string]$GatewayPort = '8085'
)

$ErrorActionPreference = 'Stop'
Set-Location 'D:\ACELERA\github\arka-system\ms-gateway'
$logsDir = 'D:\ACELERA\github\arka-system\logs'
New-Item -ItemType Directory -Path $logsDir -Force | Out-Null

$env:JAVA_HOME = 'C:\Users\ANALISTA SOFTWARE\.jdks\corretto-17.0.17'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'C:\Users\admin_sistemas\.gradle'
$env:INV_URI = $InventoryUrl
$env:ORD_URI = $OrdersUrl
$env:CAT_URI = $CatalogUrl
$env:PAY_URI = $PaymentUrl
$env:CART_URI = $CartUrl
$env:REP_URI = $ReportsUrl
$env:SERVER_PORT = $GatewayPort
$env:LOGGING_FILE_NAME = Join-Path $logsDir 'ms-gateway.log'

Write-Host "Levantando ms-gateway en http://localhost:$GatewayPort" -ForegroundColor Green
Write-Host "Ruteando inventory hacia $InventoryUrl" -ForegroundColor Green
Write-Host "Ruteando orders hacia $OrdersUrl" -ForegroundColor Green
Write-Host "Ruteando catalog hacia $CatalogUrl" -ForegroundColor Green
Write-Host "Ruteando payment hacia $PaymentUrl" -ForegroundColor Green
Write-Host "Ruteando cart hacia $CartUrl" -ForegroundColor Green
Write-Host "Ruteando reports hacia $ReportsUrl" -ForegroundColor Green
Write-Host "Logs hacia $env:LOGGING_FILE_NAME" -ForegroundColor Green

.\gradlew.bat --no-daemon "-Dorg.gradle.jvmargs=-Xms128m -Xmx256m -XX:MaxMetaspaceSize=256m" bootRun
