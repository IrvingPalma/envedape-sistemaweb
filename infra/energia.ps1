# Apaga o enciende el proyecto en Azure. No borra nada.
# Uso: powershell -ExecutionPolicy Bypass -File infra\energia.ps1 apagar | encender | estado
param([Parameter(Mandatory)][ValidateSet('apagar','encender','estado')][string]$accion)
$env:Path += ';C:\Program Files\Microsoft SDKs\Azure\CLI2\wbin'
$rg = 'enveda-rg'
$srv = 'enveda-jznkqo53h6ux6'
$sub = az account show --query id -o tsv
if (-not $sub) { throw 'Primero ejecuta: az login' }

function Set-App([string]$app, [string]$op) {
    az rest --method post --url "https://management.azure.com/subscriptions/$sub/resourceGroups/$rg/providers/Microsoft.App/containerApps/$app/${op}?api-version=2024-03-01" -o none
    if ($LASTEXITCODE -ne 0) { Write-Warning "Fallo $op en $app" }
}

if ($accion -eq 'apagar') {
    foreach ($a in 'frontend','backend','detector') { Set-App $a 'stop' }
    az mysql flexible-server stop -g $rg -n $srv --only-show-errors -o none
    if ($LASTEXITCODE -ne 0) { Write-Warning 'Fallo al apagar MySQL' }
}
if ($accion -eq 'encender') {
    az mysql flexible-server start -g $rg -n $srv --only-show-errors -o none
    if ($LASTEXITCODE -ne 0) { Write-Warning 'Fallo al encender MySQL' }
    foreach ($a in 'detector','backend','frontend') { Set-App $a 'start' }
}
az mysql flexible-server show -g $rg -n $srv --query "{mysql:state}" -o tsv
az containerapp list -g $rg --query "[].{app:name,estado:properties.runningStatus}" -o table
