param(
    [string]$PaymentHost = 'localhost',
    [string]$PaymentPort = '5434',
    [string]$PaymentDb = 'db_payment',
    [string]$PaymentSchema = 'public',
    [string]$PaymentUser = 'arka',
    [string]$PaymentPassword = 'arkaSecret2025',
    [string]$ServerPort = '8087'
)

$ErrorActionPreference = 'Stop'
Set-Location 'D:\ACELERA\github\arka-system\ms-payment'
$logsDir = 'D:\ACELERA\github\arka-system\logs'
New-Item -ItemType Directory -Path $logsDir -Force | Out-Null

$env:JAVA_HOME = 'C:\Users\ANALISTA SOFTWARE\.jdks\corretto-17.0.17'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'C:\Users\admin_sistemas\.gradle'
$env:POSTGRES_PAYMENT_HOST = $PaymentHost
$env:POSTGRES_PAYMENT_PORT = $PaymentPort
$env:POSTGRES_PAYMENT_DB = $PaymentDb
$env:POSTGRES_PAYMENT_SCHEMA = $PaymentSchema
$env:POSTGRES_USER = $PaymentUser
$env:POSTGRES_PASSWORD = $PaymentPassword
$env:SERVER_PORT = $ServerPort
$env:LOGGING_FILE_NAME = Join-Path $logsDir 'ms-payment.log'

Write-Host "Levantando ms-payment en http://localhost:$ServerPort" -ForegroundColor Green
Write-Host "Postgres : $PaymentHost`:$PaymentPort / $PaymentDb" -ForegroundColor Green
Write-Host "Logs     : $env:LOGGING_FILE_NAME" -ForegroundColor Green

.\gradlew.bat --no-daemon "-Dorg.gradle.jvmargs=-Xms128m -Xmx256m -XX:MaxMetaspaceSize=256m" bootRun
