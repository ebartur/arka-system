param(
    [switch]$WithBaseInfra,
    [switch]$WithObservability,
    [switch]$IncludeInventory,
    [switch]$BuildInventory,
    [switch]$RebuildInventoryImage,
    [string]$Region = 'us-east-1',
    [int]$MaxHealthAttempts = 20,
    [int]$HealthIntervalSeconds = 2,
    [switch]$SkipResourceSummary
)

$ErrorActionPreference = 'Stop'
$root = 'D:\ACELERA\github\arka-system'
Set-Location $root

$startBaseInfra = $WithBaseInfra -or $WithObservability -or $IncludeInventory -or $BuildInventory -or $RebuildInventoryImage

if ($startBaseInfra) {
    Write-Host 'Levantando infraestructura base + AWS local...' -ForegroundColor Yellow
    & "$root\scripts\auth-stack-up.ps1" `
        -WithCloud `
        -WithObservability:$WithObservability `
        -IncludeInventory:$IncludeInventory `
        -BuildInventory:$BuildInventory `
        -RebuildInventoryImage:$RebuildInventoryImage
}
else {
    Write-Host 'Levantando AWS local (LocalStack)...' -ForegroundColor Yellow
    docker compose up -d localstack
    docker compose ps localstack
}

$healthUrl = 'http://localhost:4566/_localstack/health'
$attempt = 0

do {
    Start-Sleep -Seconds $HealthIntervalSeconds
    $attempt++

    try {
        $health = Invoke-RestMethod -Uri $healthUrl -TimeoutSec 5
        if ($null -ne $health) {
            Write-Host "LocalStack operativo en $healthUrl" -ForegroundColor Green
            break
        }
    }
    catch {
        if ($attempt -eq $MaxHealthAttempts) {
            throw "LocalStack no respondio en $healthUrl tras $MaxHealthAttempts intentos."
        }
    }
} while ($attempt -lt $MaxHealthAttempts)

Write-Host ''
Write-Host 'AWS local listo para pruebas:' -ForegroundColor Green
Write-Host 'LocalStack : http://localhost:4566'
Write-Host "Region     : $Region"
Write-Host 'Health     : http://localhost:4566/_localstack/health'
Write-Host 'Servicios  : s3, secretsmanager, apigateway, cloudformation'
Write-Host 'Nota       : el bootstrap de CloudFormation corre desde localstack/init al arrancar el contenedor'

if (-not $SkipResourceSummary) {
    Write-Host ''
    Write-Host 'Resumen de recursos inicializados:' -ForegroundColor Yellow

    try {
        Write-Host ''
        Write-Host '[CloudFormation stacks]' -ForegroundColor Cyan
        docker exec arka-localstack awslocal --region $Region cloudformation list-stacks
    }
    catch {
        Write-Host 'No se pudo listar stacks de CloudFormation.' -ForegroundColor Yellow
    }

    try {
        Write-Host ''
        Write-Host '[Buckets S3]' -ForegroundColor Cyan
        docker exec arka-localstack awslocal --region $Region s3api list-buckets
    }
    catch {
        Write-Host 'No se pudieron listar buckets S3.' -ForegroundColor Yellow
    }

    try {
        Write-Host ''
        Write-Host '[Secrets Manager]' -ForegroundColor Cyan
        docker exec arka-localstack awslocal --region $Region secretsmanager list-secrets
    }
    catch {
        Write-Host 'No se pudieron listar secrets.' -ForegroundColor Yellow
    }
}
