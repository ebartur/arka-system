param(
    [string]$OrdersHost = 'localhost',
    [string]$OrdersPort = '5432',
    [string]$OrdersDb = 'db_orders',
    [string]$OrdersSchema = 'public',
    [string]$OrdersUser = 'arka',
    [string]$OrdersPassword = 'arkaSecret2025',
    [string]$KafkaBootstrapServers = 'localhost:9092',
    [string]$ServerPort = '8084'
)

$ErrorActionPreference = 'Stop'
Set-Location 'D:\ACELERA\github\arka-system\ms-orders'
$logsDir = 'D:\ACELERA\github\arka-system\logs'
New-Item -ItemType Directory -Path $logsDir -Force | Out-Null

$env:JAVA_HOME = 'C:\Users\ANALISTA SOFTWARE\.jdks\corretto-17.0.17'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'C:\Users\admin_sistemas\.gradle'
$env:POSTGRES_ORDERS_HOST = $OrdersHost
$env:POSTGRES_ORDERS_PORT = $OrdersPort
$env:POSTGRES_ORDERS_DB = $OrdersDb
$env:POSTGRES_ORDERS_SCHEMA = $OrdersSchema
$env:POSTGRES_USER = $OrdersUser
$env:POSTGRES_PASSWORD = $OrdersPassword
$env:KAFKA_BOOTSTRAP_SERVERS = $KafkaBootstrapServers
$env:SERVER_PORT = $ServerPort
$env:LOGGING_FILE_NAME = Join-Path $logsDir 'ms-orders.log'

Write-Host "Levantando ms-orders en http://localhost:$ServerPort" -ForegroundColor Green
Write-Host "Postgres : $OrdersHost`:$OrdersPort / $OrdersDb" -ForegroundColor Green
Write-Host "Kafka    : $KafkaBootstrapServers" -ForegroundColor Green
Write-Host "Logs     : $env:LOGGING_FILE_NAME" -ForegroundColor Green

.\gradlew.bat --no-daemon "-Dorg.gradle.jvmargs=-Xms128m -Xmx256m -XX:MaxMetaspaceSize=256m" bootRun
