param(
    [switch]$IncludeInventoryDocker,
    [switch]$StopLocalPorts
)

$ErrorActionPreference = 'Stop'
$root = 'D:\ACELERA\github\arka-system'
Set-Location $root

& "$root\scripts\auth-stack-down.ps1" -IncludeInventory:$IncludeInventoryDocker

Write-Host ''
if ($StopLocalPorts) {
    Write-Host 'Intentando detener micros locales por puertos conocidos...' -ForegroundColor Yellow
    $ports = @(8083, 8091, 8084, 8085)
    $connections = foreach ($port in $ports) {
        Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue
    }

    $processIds = $connections | Select-Object -ExpandProperty OwningProcess -Unique

    if (-not $processIds) {
        Write-Host 'No se encontraron procesos escuchando en 8083, 8091, 8084 o 8085.' -ForegroundColor Green
    }
    else {
        foreach ($processId in $processIds) {
            try {
                $process = Get-Process -Id $processId -ErrorAction Stop
                Write-Host "Deteniendo $($process.ProcessName) (PID $processId)..." -ForegroundColor Yellow
                Stop-Process -Id $processId -Force -ErrorAction Stop
            }
            catch {
                Write-Warning "No se pudo detener el proceso PID ${processId}: $($_.Exception.Message)"
            }
        }
    }
}
else {
    Write-Host 'Si dejaste micros locales corriendo, detenlos desde sus terminales o usa:' -ForegroundColor Yellow
    Write-Host "$root\scripts\workspace-down.ps1 -StopLocalPorts"
}

Write-Host ''
Write-Host 'Micros locales habituales:' -ForegroundColor Green
Write-Host '- ms-inventory local  : 8083'
Write-Host '- ms-catalog local    : 8091'
Write-Host '- ms-orders local     : 8084'
Write-Host '- ms-gateway local    : 8085'