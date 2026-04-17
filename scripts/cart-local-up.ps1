param(
    [string]$MongoUri = 'mongodb://localhost:27017/arka_cart?replicaSet=rs0',
    [string]$MongoDatabase = 'arka_cart',
    [string]$KafkaBootstrapServers = 'localhost:9092',
    [string]$ServerPort = '8093',
    [int]$AbandonmentMinutes = 15
)

$ErrorActionPreference = 'Stop'
Set-Location 'D:\ACELERA\github\arka-system\ms-cart'
$logsDir = 'D:\ACELERA\github\arka-system\logs'
New-Item -ItemType Directory -Path $logsDir -Force | Out-Null

$env:MONGO_URI = $MongoUri
$env:MONGO_DATABASE = $MongoDatabase
$env:SPRING_DATA_MONGODB_URI = $MongoUri
$env:SPRING_DATA_MONGODB_DATABASE = $MongoDatabase
$env:KAFKA_BOOTSTRAP_SERVERS = $KafkaBootstrapServers
$env:SPRING_KAFKA_BOOTSTRAP_SERVERS = $KafkaBootstrapServers
$env:SERVER_PORT = $ServerPort
$env:CART_ABANDONMENT_MINUTES = $AbandonmentMinutes
$env:LOGGING_FILE_NAME = Join-Path $logsDir 'ms-cart.log'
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
    cart = @{
        "abandonment-minutes" = $AbandonmentMinutes
    }
} | ConvertTo-Json -Compress -Depth 6)

Write-Host "Levantando ms-cart en http://localhost:$ServerPort" -ForegroundColor Green
Write-Host "Mongo URI : $MongoUri" -ForegroundColor Green
Write-Host "Mongo DB  : $MongoDatabase" -ForegroundColor Green
Write-Host "Kafka     : $KafkaBootstrapServers" -ForegroundColor Green
Write-Host "Abandono  : $AbandonmentMinutes minuto(s)" -ForegroundColor Green
Write-Host "Topic req : cart.abandoned.v1" -ForegroundColor Green
Write-Host "Logs      : $env:LOGGING_FILE_NAME" -ForegroundColor Green

$bootArgs = @(
    "--server.port=$ServerPort"
    "--spring.data.mongodb.uri=$MongoUri"
    "--spring.data.mongodb.database=$MongoDatabase"
    "--spring.kafka.bootstrap-servers=$KafkaBootstrapServers"
    "--cart.abandonment-minutes=$AbandonmentMinutes"
) -join ' '

.\gradlew.bat --no-daemon bootRun "--args=$bootArgs"
