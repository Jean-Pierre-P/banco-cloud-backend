$servicios = @(
    "ms-cheques",
    "ms-analitica",
    "ms-notificaciones",
    "ms-kafka-admin",
    "ms-rabbit-admin"
)

$rutaBase = $PSScriptRoot

foreach ($ms in $servicios) {
    $comando = "`$Host.UI.RawUI.WindowTitle = '$ms'; Set-Location '$rutaBase'; .\env.ps1; mvn -pl $ms spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $comando
    Start-Sleep -Seconds 2
}

Write-Host "Iniciando los 5 microservicios en ventanas separadas..." -ForegroundColor Green