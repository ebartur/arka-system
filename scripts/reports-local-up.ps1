param(
    [string]$MongoUri = 'mongodb://localhost:27017/arka_reports?replicaSet=rs0',
    [string]$MongoDatabase = 'arka_reports',
    [string]$KafkaBootstrapServers = 'localhost:9092',
    [string]$ServerPort = '8094',
    [string]$DefaultZone = 'UTC',
    [ValidateSet('local', 'cloud-local')]
    [string]$Profile = 'local',
    [switch]$SkipLocalStackBootstrap
)

$ErrorActionPreference = 'Stop'
$repoRoot = 'D:\ACELERA\github\arka-system'
$reportsRoot = Join-Path $repoRoot 'ms-reports'
Set-Location $reportsRoot
$logsDir = 'D:\ACELERA\github\arka-system\logs'
New-Item -ItemType Directory -Path $logsDir -Force | Out-Null

$env:MONGO_URI = $MongoUri
$env:MONGO_DATABASE = $MongoDatabase
$env:SPRING_DATA_MONGODB_URI = $MongoUri
$env:SPRING_DATA_MONGODB_DATABASE = $MongoDatabase
$env:KAFKA_BOOTSTRAP_SERVERS = $KafkaBootstrapServers
$env:SPRING_KAFKA_BOOTSTRAP_SERVERS = $KafkaBootstrapServers
$env:SERVER_PORT = $ServerPort
$env:SPRING_PROFILES_ACTIVE = $Profile
$env:REPORTS_DEFAULT_ZONE = $DefaultZone
$env:LOGGING_FILE_NAME = Join-Path $logsDir 'ms-reports.log'

if ($Profile -eq 'cloud-local') {
    if (-not $SkipLocalStackBootstrap) {
        & "$repoRoot\scripts\aws-local-up.ps1" -Region 'us-east-1' -SkipResourceSummary
        Set-Location $reportsRoot
    }

    $env:REPORTS_EXPORT_S3_ENABLED = 'true'
    $env:REPORTS_EXPORT_S3_BUCKET = 'arka-reports-exports'
    $env:REPORTS_EXPORT_S3_ENDPOINT = 'http://localhost:4566'
    $env:REPORTS_EXPORT_S3_REGION = 'us-east-1'
    $env:AWS_ACCESS_KEY_ID = 'test'
    $env:AWS_SECRET_ACCESS_KEY = 'test'
}
else {
    $env:REPORTS_EXPORT_S3_ENABLED = 'false'
    Remove-Item Env:REPORTS_EXPORT_S3_BUCKET -ErrorAction SilentlyContinue
    Remove-Item Env:REPORTS_EXPORT_S3_ENDPOINT -ErrorAction SilentlyContinue
    Remove-Item Env:REPORTS_EXPORT_S3_REGION -ErrorAction SilentlyContinue
    Remove-Item Env:AWS_ACCESS_KEY_ID -ErrorAction SilentlyContinue
    Remove-Item Env:AWS_SECRET_ACCESS_KEY -ErrorAction SilentlyContinue
}

$env:SPRING_APPLICATION_JSON = (@{
    server = @{
        port = $ServerPort
    }
    spring = @{
        data = @{
            mongodb = @{
                uri = $MongoUri
                database = $MongoDatabase
            }
        }
        kafka = @{
            "bootstrap-servers" = $KafkaBootstrapServers
        }
    }
    reports = @{
        "default-zone" = $DefaultZone
    }
} | ConvertTo-Json -Compress -Depth 6)

Write-Host "Levantando ms-reports en http://localhost:$ServerPort" -ForegroundColor Green
Write-Host "Mongo URI : $MongoUri" -ForegroundColor Green
Write-Host "Mongo DB  : $MongoDatabase" -ForegroundColor Green
Write-Host "Kafka     : $KafkaBootstrapServers" -ForegroundColor Green
Write-Host "Perfil    : $Profile" -ForegroundColor Green
Write-Host "Zona      : $DefaultZone" -ForegroundColor Green
if ($Profile -eq 'cloud-local') {
    Write-Host "Export S3 : $env:REPORTS_EXPORT_S3_BUCKET via $env:REPORTS_EXPORT_S3_ENDPOINT" -ForegroundColor Green
    if ($SkipLocalStackBootstrap) {
        Write-Host 'LocalStack : bootstrap omitido por -SkipLocalStackBootstrap' -ForegroundColor Yellow
    }
}
else {
    Write-Host 'Export S3 : deshabilitado para pruebas base' -ForegroundColor Yellow
}
Write-Host "Logs      : $env:LOGGING_FILE_NAME" -ForegroundColor Green

$bootArgs = @(
    "--server.port=$ServerPort"
    "--spring.data.mongodb.uri=$MongoUri"
    "--spring.data.mongodb.database=$MongoDatabase"
    "--spring.kafka.bootstrap-servers=$KafkaBootstrapServers"
    "--reports.default-zone=$DefaultZone"
    "--spring.profiles.active=$Profile"
) -join ' '

.\gradlew.bat --no-daemon bootRun "--args=$bootArgs"
