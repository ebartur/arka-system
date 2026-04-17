param(
    [switch]$IncludeInventory,
    [switch]$BuildInventory,
    [switch]$RebuildInventoryImage
)

$ErrorActionPreference = 'Stop'
Set-Location 'D:\ACELERA\github\arka-system'

$services = @(
    'postgres-orders',
    'postgres-inventory',
    'postgres-payment',
    'mongo',
    'mongo-init',
    'kafka',
    'kafka-ui',
    'localstack',
    'keycloak-db',
    'keycloak'
)

if ($IncludeInventory) {
    $services += 'ms-inventory'
}

if ($BuildInventory) {
    Write-Host 'Generando jar de ms-inventory...' -ForegroundColor Yellow
    & .\ms-inventory\gradlew :app-service:bootJar
}

if ($RebuildInventoryImage -or $BuildInventory) {
    docker compose build --no-cache ms-inventory
}

docker compose up -d $services

docker compose ps
