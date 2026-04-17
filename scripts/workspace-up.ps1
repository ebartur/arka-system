param(
    [ValidateSet('local', 'docker')]
    [string]$InventoryMode = 'local',
    [switch]$BuildInventory,
    [switch]$RebuildInventoryImage,
    [switch]$StartCatalog = $true,
    [switch]$StartOrders = $true,
    [switch]$StartGateway = $true,
    [switch]$OpenTerminals
)

$ErrorActionPreference = 'Stop'
$root = 'D:\ACELERA\github\arka-system'
Set-Location $root

function Start-LocalScriptWindow {
    param(
        [string]$Title,
        [string]$ScriptPath,
        [string[]]$ScriptArguments = @()
    )

    Write-Host ''
    Write-Host "Abriendo $Title en otra terminal..." -ForegroundColor Green
    Start-Process -FilePath 'powershell.exe' -ArgumentList (@('-NoExit', '-ExecutionPolicy', 'Bypass', '-File', $ScriptPath) + $ScriptArguments)
}

Write-Host 'Levantando infraestructura compartida...' -ForegroundColor Yellow
& "$root\scripts\auth-stack-up.ps1" -IncludeInventory:($InventoryMode -eq 'docker') -BuildInventory:$BuildInventory -RebuildInventoryImage:$RebuildInventoryImage

$inventoryUrl = if ($InventoryMode -eq 'local') { 'http://localhost:8083' } else { 'http://localhost:8081' }

if ($InventoryMode -eq 'local') {
    if ($OpenTerminals) {
        Start-LocalScriptWindow -Title 'ms-inventory' -ScriptPath "$root\scripts\inventory-local-up.ps1"
    }
    else {
        Write-Host ''
        Write-Host 'Levanta ms-inventory local en otra terminal con:' -ForegroundColor Green
        Write-Host "$root\scripts\inventory-local-up.ps1"
    }
}
else {
    Write-Host ''
    Write-Host 'ms-inventory quedo en Docker: http://localhost:8081' -ForegroundColor Green
}

if ($StartCatalog) {
    if ($OpenTerminals) {
        Start-LocalScriptWindow -Title 'ms-catalog' -ScriptPath "$root\scripts\catalog-local-up.ps1"
    }
    else {
        Write-Host ''
        Write-Host 'Levanta ms-catalog local en otra terminal con:' -ForegroundColor Green
        Write-Host "$root\scripts\catalog-local-up.ps1"
    }
}

if ($StartOrders) {
    if ($OpenTerminals) {
        Start-LocalScriptWindow -Title 'ms-orders' -ScriptPath "$root\scripts\orders-local-up.ps1"
    }
    else {
        Write-Host ''
        Write-Host 'Levanta ms-orders local en otra terminal con:' -ForegroundColor Green
        Write-Host "$root\scripts\orders-local-up.ps1"
    }
}

if ($StartGateway) {
    if ($OpenTerminals) {
        Start-LocalScriptWindow -Title 'ms-gateway' -ScriptPath "$root\scripts\gateway-local-up.ps1" -ScriptArguments @('-InventoryUrl', $inventoryUrl)
    }
    else {
        Write-Host ''
        Write-Host 'Levanta ms-gateway local en otra terminal con:' -ForegroundColor Green
        Write-Host "$root\scripts\gateway-local-up.ps1 -InventoryUrl $inventoryUrl"
    }
}

Write-Host ''
Write-Host 'Para pedir token:' -ForegroundColor Yellow
Write-Host "$root\scripts\token.ps1"