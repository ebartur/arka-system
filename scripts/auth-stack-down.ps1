param(
    [switch]$IncludeInventory
)

$ErrorActionPreference = 'Stop'
Set-Location 'D:\ACELERA\github\arka-system'

$services = @(
    'postgres-inventory',
    'mongo',
    'mongo-init',
    'kafka',
    'kafka-ui',
    'keycloak-db',
    'keycloak'
)

if ($IncludeInventory) {
    $services += 'ms-inventory'
}

docker compose stop $services

docker compose ps
