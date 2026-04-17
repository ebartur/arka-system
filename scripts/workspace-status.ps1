param()

$ErrorActionPreference = 'Stop'
$root = 'D:\ACELERA\github\arka-system'
Set-Location $root

function Get-MongoReplicaSetHealth {
    try {
        $mongoRunning = docker inspect arka-mongo --format '{{.State.Running}}' 2>$null
        if ($LASTEXITCODE -ne 0 -or $mongoRunning.Trim() -ne 'true') {
            return 'MONGO_DOWN'
        }
    }
    catch {
        return 'MONGO_DOWN'
    }

    try {
        $rsState = docker exec arka-mongo mongosh --quiet --eval "try { var hello = db.hello(); if (hello.isWritablePrimary) { print('PRIMARY') } else if (hello.secondary) { print('SECONDARY') } else if (hello.setName) { print('NO_PRIMARY') } else { print('NO_RS') } } catch (e) { print('NO_RS') }" 2>$null
        if ($LASTEXITCODE -ne 0) {
            return 'MONGO_UP'
        }

        $state = ($rsState | Select-Object -Last 1).Trim()
        if (-not $state) {
            return 'MONGO_UP'
        }

        return "MONGO_$state"
    }
    catch {
        return 'MONGO_CHECK_FAILED'
    }
}

function Get-LocalServiceStatus {
    param(
        [string]$Name,
        [int]$Port,
        [string]$HealthUrl = ''
    )

    $connections = Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue |
        Select-Object -ExpandProperty OwningProcess -Unique

    if (-not $connections) {
        return [pscustomobject]@{
            Service = $Name
            Port = $Port
            Process = '-'
            Pid = '-'
            Listening = 'No'
            Health = '-'
        }
    }

    $pid = $connections | Select-Object -First 1
    $processName = '-'
    try {
        $processName = (Get-Process -Id $pid -ErrorAction Stop).ProcessName
    }
    catch {
        $processName = 'unknown'
    }

    $health = 'LISTENING'
    if ($HealthUrl) {
        try {
            $response = Invoke-RestMethod -Uri $HealthUrl -TimeoutSec 3 -ErrorAction Stop
            if ($null -ne $response.status) {
                $health = $response.status
            }
            else {
                $health = 'OK'
            }
        }
        catch {
            if ($Name -eq 'ms-catalog') {
                $health = Get-MongoReplicaSetHealth
            }
            else {
                $health = 'NO_HTTP'
            }
        }
    }

    return [pscustomobject]@{
        Service = $Name
        Port = $Port
        Process = $processName
        Pid = $pid
        Listening = 'Yes'
        Health = $health
    }
}

Write-Host ''
Write-Host '=== Docker Compose ===' -ForegroundColor Yellow
docker compose ps

Write-Host ''
Write-Host '=== Local Services ===' -ForegroundColor Yellow
$services = @(
    @{ Name = 'ms-inventory'; Port = 8083; HealthUrl = 'http://localhost:8083/actuator/health' },
    @{ Name = 'ms-catalog'; Port = 8091; HealthUrl = 'http://localhost:8091/actuator/health' },
    @{ Name = 'ms-orders'; Port = 8084; HealthUrl = 'http://localhost:8084/actuator/health' },
    @{ Name = 'ms-payment'; Port = 8087; HealthUrl = 'http://localhost:8087/actuator/health' },
    @{ Name = 'ms-cart'; Port = 8093; HealthUrl = 'http://localhost:8093/actuator/health' },
    @{ Name = 'ms-reports'; Port = 8094; HealthUrl = 'http://localhost:8094/actuator/health' },
    @{ Name = 'ms-notifications'; Port = 8092; HealthUrl = 'http://localhost:8092/actuator/health' },
    @{ Name = 'ms-gateway'; Port = 8085; HealthUrl = 'http://localhost:8085/actuator/health' },
    @{ Name = 'keycloak'; Port = 8086; HealthUrl = 'http://localhost:8086' },
    @{ Name = 'prometheus'; Port = 9090; HealthUrl = 'http://localhost:9090/-/healthy' },
    @{ Name = 'grafana'; Port = 3000; HealthUrl = 'http://localhost:3000/api/health' },
    @{ Name = 'loki'; Port = 3100; HealthUrl = 'http://localhost:3100/ready' },
    @{ Name = 'localstack'; Port = 4566; HealthUrl = 'http://localhost:4566/_localstack/health' },
    @{ Name = 'quarto-preview'; Port = 4200; HealthUrl = 'http://localhost:4200' }
)

$results = $services |
    ForEach-Object { Get-LocalServiceStatus -Name $_.Name -Port $_.Port -HealthUrl $_.HealthUrl }

$results | Format-Table -AutoSize

$catalogStatus = $results | Where-Object { $_.Service -eq 'ms-catalog' } | Select-Object -ExpandProperty Health -ErrorAction SilentlyContinue
if ($catalogStatus -eq 'MONGO_NO_RS' -or $catalogStatus -eq 'MONGO_NO_PRIMARY') {
    Write-Host ''
    Write-Host 'Catalogo: Mongo esta arriba pero el replica set rs0 no esta listo.' -ForegroundColor Yellow
    Write-Host "Ejecuta: docker exec arka-mongo mongosh --eval \"rs.initiate({_id:'rs0', members:[{_id:0, host:'localhost:27017'}]})\""
}
elseif ($catalogStatus -eq 'MONGO_DOWN') {
    Write-Host ''
    Write-Host 'Catalogo: Mongo no esta corriendo o no responde.' -ForegroundColor Yellow
}

Write-Host ''
Write-Host '=== Quick URLs ===' -ForegroundColor Yellow
Write-Host 'inventory : http://localhost:8083/actuator/health'
Write-Host 'catalog   : http://localhost:8091/actuator/health'
Write-Host 'orders    : http://localhost:8084/actuator/health'
Write-Host 'payment   : http://localhost:8087/actuator/health'
Write-Host 'cart      : http://localhost:8093/actuator/health'
Write-Host 'reports   : http://localhost:8094/actuator/health'
Write-Host 'notif     : http://localhost:8092/actuator/health'
Write-Host 'gateway   : http://localhost:8085/actuator/health'
Write-Host 'keycloak  : http://localhost:8086'
Write-Host 'prometheus: http://localhost:9090'
Write-Host 'grafana   : http://localhost:3000'
Write-Host 'loki      : http://localhost:3100/ready'
Write-Host 'localstack: http://localhost:4566/_localstack/health'
Write-Host 'quarto    : http://localhost:4200'
