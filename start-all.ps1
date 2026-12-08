$servicios = @(
    "ms-cheques",
    "ms-analitica",
    "ms-notificaciones",
    "ms-kafka-admin",
    "ms-rabbit-admin"
)

$rutaBase = $PSScriptRoot

foreach ($ms in $servicios) {
    $comando = @"
`$Host.UI.RawUI.WindowTitle = '$ms'
`$env:Path = [Environment]::GetEnvironmentVariable('Path','Machine') + ';' + [Environment]::GetEnvironmentVariable('Path','User')
`$jh = [Environment]::GetEnvironmentVariable('JAVA_HOME','User')
if (-not `$jh) { `$jh = [Environment]::GetEnvironmentVariable('JAVA_HOME','Machine') }
if (`$jh) { `$env:JAVA_HOME = `$jh }
Set-Location '$rutaBase'
.\env.ps1
mvn -pl $ms spring-boot:run
"@
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $comando
    Start-Sleep -Seconds 2
}

Write-Host "Iniciando los 5 microservicios con PATH y JAVA_HOME actualizados..." -ForegroundColor Green