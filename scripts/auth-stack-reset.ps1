param(
    [switch]$IncludeInventory,
    [switch]$BuildInventory,
    [switch]$RebuildInventoryImage,
    [switch]$DropVolumes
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

if ($DropVolumes) {
    docker compose down -v --remove-orphans
}
else {
    docker compose stop $services
    docker compose rm -f $services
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

if ($DropVolumes) {
    Write-Host ''
    Write-Host 'Keycloak: al recrear volumenes, el realm arka se importara automaticamente desde keycloak/import/arka-realm.json' -ForegroundColor Green
}
