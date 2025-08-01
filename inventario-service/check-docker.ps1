# Script para verificar el estado de Docker y Kafka

Write-Host "Verificando el estado de Docker..." -ForegroundColor Green
try {
    $dockerVersion = docker version
    Write-Host "Docker está funcionando correctamente." -ForegroundColor Green
}
catch {
    Write-Host "Error: Docker no está funcionando correctamente." -ForegroundColor Red
    Write-Host "Por favor, inicia Docker Desktop y vuelve a intentarlo." -ForegroundColor Yellow
    exit 1
}

Write-Host "`nVerificando contenedores en ejecución..." -ForegroundColor Green
try {
    $runningContainers = docker ps --format "table {{.Names}}	{{.Status}}	{{.Ports}}"
    Write-Host "Contenedores en ejecución:" -ForegroundColor Cyan
    Write-Host $runningContainers

    $kafkaContainer = docker ps --filter "name=kafka" --format "{{.Names}}"
    $zookeeperContainer = docker ps --filter "name=zookeeper" --format "{{.Names}}"

    if (-not $kafkaContainer) {
        Write-Host "`nAdvertencia: No se encontró un contenedor de Kafka en ejecución." -ForegroundColor Yellow
        Write-Host "Para iniciar Kafka, ejecuta: docker-compose up -d" -ForegroundColor Yellow
    }
    else {
        Write-Host "`nContenedor de Kafka encontrado: $kafkaContainer" -ForegroundColor Green

        Write-Host "`nVerificando tópicos de Kafka..." -ForegroundColor Green
        try {
            $topics = docker exec $kafkaContainer kafka-topics --list --bootstrap-server localhost:9092
            Write-Host "Tópicos disponibles:" -ForegroundColor Cyan
            Write-Host $topics
        }
        catch {
            Write-Host "Error al listar los tópicos de Kafka: $_" -ForegroundColor Red
        }
    }

    if (-not $zookeeperContainer) {
        Write-Host "`nAdvertencia: No se encontró un contenedor de Zookeeper en ejecución." -ForegroundColor Yellow
    }
    else {
        Write-Host "`nContenedor de Zookeeper encontrado: $zookeeperContainer" -ForegroundColor Green
    }
}
catch {
    Write-Host "Error al verificar los contenedores: $_" -ForegroundColor Red
}

Write-Host "`nPresiona cualquier tecla para salir..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
