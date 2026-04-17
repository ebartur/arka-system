param(
    [switch]$IncludeInventory,
    [switch]$BuildInventory,
    [switch]$RebuildInventoryImage,
    [switch]$WithCloud,
    [switch]$WithObservability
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
    'keycloak-db',
    'keycloak'
)

if ($WithCloud) {
    $services += 'localstack'
}

if ($WithObservability) {
    $services += @('prometheus', 'loki', 'promtail', 'grafana')
}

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

Write-Host ''
Write-Host 'Listo para pruebas locales:' -ForegroundColor Green
Write-Host 'Keycloak : http://localhost:8086'
Write-Host 'Mongo    : mongodb://localhost:27017/arka_catalog?replicaSet=rs0'
Write-Host 'Kafka    : localhost:9092'
Write-Host 'Orders   : PostgreSQL local en localhost:5432 / db_orders'
Write-Host 'Inventory: local por defecto; Docker solo si usas -IncludeInventory -> http://localhost:8081'
Write-Host 'Payment  : PostgreSQL local en localhost:5434 / db_payment'
Write-Host 'Catalog  : http://localhost:8091 (si lo corres local)'
Write-Host 'Gateway  : http://localhost:8085 (si lo corres local)'
Write-Host 'Keycloak : realm arka importado automaticamente desde keycloak/import/arka-realm.json si la BD esta vacia' -ForegroundColor Green
if ($WithObservability) {
    Write-Host 'Grafana  : http://localhost:3000'
    Write-Host 'Prometheus: http://localhost:9090'
    Write-Host 'Loki     : http://localhost:3100'
}
if ($WithCloud) {
    Write-Host 'LocalStack: http://localhost:4566'
    Write-Host 'Tip      : si usaras LocalStack autenticado, define LOCALSTACK_AUTH_TOKEN y LOCALSTACK_ACTIVATE_PRO=1 en .env' -ForegroundColor Yellow
}
