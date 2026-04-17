param(
    [string]$MongoUri = 'mongodb://localhost:27017/arka_catalog?replicaSet=rs0',
    [string]$KafkaBootstrapServers = 'localhost:9092',
    [string]$CatalogPort = '8091'
)

$ErrorActionPreference = 'Stop'
Set-Location 'D:\ACELERA\github\arka-system\ms-catalog'
$logsDir = 'D:\ACELERA\github\arka-system\logs'
New-Item -ItemType Directory -Path $logsDir -Force | Out-Null

$env:JAVA_HOME = 'C:\Users\ANALISTA SOFTWARE\.jdks\corretto-17.0.17'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:GRADLE_USER_HOME = 'C:\Users\admin_sistemas\.gradle'
$env:MONGO_URI = $MongoUri
$env:KAFKA_BOOTSTRAP_SERVERS = $KafkaBootstrapServers
$env:SERVER_PORT = $CatalogPort
$env:LOGGING_FILE_NAME = Join-Path $logsDir 'ms-catalog.log'

Write-Host "Levantando ms-catalog en http://localhost:$CatalogPort" -ForegroundColor Green
Write-Host "Mongo URI : $MongoUri" -ForegroundColor Green
Write-Host "Kafka     : $KafkaBootstrapServers" -ForegroundColor Green
Write-Host "Logs      : $env:LOGGING_FILE_NAME" -ForegroundColor Green

.\gradlew.bat --no-daemon "-Dorg.gradle.jvmargs=-Xms128m -Xmx256m -XX:MaxMetaspaceSize=256m" bootRun
