param(
    [string]$MongoUri = 'mongodb://localhost:27017/arka_notifications?replicaSet=rs0',
    [string]$MongoDatabase = 'arka_notifications',
    [string]$KafkaBootstrapServers = 'localhost:9092',
    [string]$NotificationsPort = '8092',
    [string]$LowStockRecipient = '+51999999999',
    [string]$LowStockChannel = 'SMS'
)

$ErrorActionPreference = 'Stop'
Set-Location 'D:\ACELERA\github\arka-system\ms-notifications'
$logsDir = 'D:\ACELERA\github\arka-system\logs'
New-Item -ItemType Directory -Path $logsDir -Force | Out-Null

$env:MONGO_URI = $MongoUri
$env:MONGO_DATABASE = $MongoDatabase
$env:SPRING_DATA_MONGODB_URI = $MongoUri
$env:SPRING_DATA_MONGODB_DATABASE = $MongoDatabase
$env:KAFKA_BOOTSTRAP_SERVERS = $KafkaBootstrapServers
$env:SPRING_KAFKA_BOOTSTRAP_SERVERS = $KafkaBootstrapServers
$env:SERVER_PORT = $NotificationsPort
$env:NOTIFICATIONS_LOW_STOCK_RECIPIENT = $LowStockRecipient
$env:NOTIFICATIONS_LOW_STOCK_CHANNEL = $LowStockChannel
$env:LOGGING_FILE_NAME = Join-Path $logsDir 'ms-notifications.log'
$env:SPRING_APPLICATION_JSON = (@{
    server = @{
        port = $NotificationsPort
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
    notifications = @{
        "low-stock-recipient" = $LowStockRecipient
        "low-stock-channel" = $LowStockChannel
    }
} | ConvertTo-Json -Compress -Depth 6)

Write-Host "Levantando ms-notifications en http://localhost:$NotificationsPort" -ForegroundColor Green
Write-Host "Mongo URI : $MongoUri" -ForegroundColor Green
Write-Host "Mongo DB  : $MongoDatabase" -ForegroundColor Green
Write-Host "Kafka     : $KafkaBootstrapServers" -ForegroundColor Green
Write-Host "Low stock : $LowStockChannel -> $LowStockRecipient" -ForegroundColor Green
Write-Host "Logs      : $env:LOGGING_FILE_NAME" -ForegroundColor Green
Write-Host "Spring JSON: aplicado" -ForegroundColor Green

$bootArgs = @(
    "--server.port=$NotificationsPort"
    "--spring.data.mongodb.uri=$MongoUri"
    "--spring.data.mongodb.database=$MongoDatabase"
    "--spring.kafka.bootstrap-servers=$KafkaBootstrapServers"
    "--notifications.low-stock-recipient=$LowStockRecipient"
    "--notifications.low-stock-channel=$LowStockChannel"
) -join ' '

.\gradlew.bat --no-daemon bootRun "--args=$bootArgs"
