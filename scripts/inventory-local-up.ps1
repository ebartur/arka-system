param(
    [string]$InventoryHost = 'localhost',
    [string]$InventoryPort = '5433',
    [string]$InventoryDb = 'db_inventory',
    [string]$InventorySchema = 'public',
    [string]$InventoryUser = 'arka',
    [string]$InventoryPassword = 'arkaSecret2025',
    [string]$ServerPort = '8083'
)

$ErrorActionPreference = 'Stop'
Set-Location 'D:\ACELERA\github\arka-system\ms-inventory'
$logsDir = 'D:\ACELERA\github\arka-system\logs'
New-Item -ItemType Directory -Path $logsDir -Force | Out-Null

$env:JAVA_HOME = 'C:\Users\ANALISTA SOFTWARE\.jdks\corretto-17.0.17'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'C:\Users\admin_sistemas\.gradle'
$env:POSTGRES_INVENTORY_HOST = $InventoryHost
$env:POSTGRES_INVENTORY_PORT = $InventoryPort
$env:POSTGRES_INVENTORY_DB = $InventoryDb
$env:POSTGRES_INVENTORY_SCHEMA = $InventorySchema
$env:POSTGRES_USER = $InventoryUser
$env:POSTGRES_PASSWORD = $InventoryPassword
$env:SERVER_PORT = $ServerPort
$env:LOGGING_FILE_NAME = Join-Path $logsDir 'ms-inventory.log'

Write-Host "Levantando ms-inventory en http://localhost:$ServerPort" -ForegroundColor Green
Write-Host "Postgres : $InventoryHost`:$InventoryPort / $InventoryDb" -ForegroundColor Green
Write-Host "Logs     : $env:LOGGING_FILE_NAME" -ForegroundColor Green

.\gradlew.bat --no-daemon "-Dorg.gradle.jvmargs=-Xms128m -Xmx256m -XX:MaxMetaspaceSize=256m" bootRun
