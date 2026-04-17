param(
    [switch]$IncludeInventory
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

docker compose stop $services

docker compose ps
