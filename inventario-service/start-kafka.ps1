# Script para iniciar y verificar Kafka automáticamente

Write-Host "Iniciando servicios de Kafka y Zookeeper..." -ForegroundColor Green

# Verificar si Docker está en ejecución
try {
    $dockerVersion = docker version
    Write-Host "Docker está funcionando correctamente." -ForegroundColor Green
}
catch {
    Write-Host "Error: Docker no está funcionando correctamente." -ForegroundColor Red
    Write-Host "Por favor, inicia Docker Desktop y vuelve a intentarlo." -ForegroundColor Yellow
    exit 1
}

# Detener contenedores existentes si los hay
Write-Host "Verificando contenedores existentes..." -ForegroundColor Yellow
$existingKafka = docker ps -a --filter "name=demo-kafka" --format "{{.Names}}"
$existingZookeeper = docker ps -a --filter "name=demo-zookeeper" --format "{{.Names}}"

if ($existingKafka -or $existingZookeeper) {
    Write-Host "Deteniendo contenedores existentes..." -ForegroundColor Yellow
    docker-compose down
}

# Iniciar los contenedores
Write-Host "Iniciando contenedores con docker-compose..." -ForegroundColor Green
docker-compose up -d

# Esperar a que los contenedores se inicien completamente
Write-Host "Esperando a que los servicios se inicien..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# Verificar que los contenedores estén en ejecución
Write-Host "Verificando que los contenedores estén en ejecución..." -ForegroundColor Green
$runningKafka = docker ps --filter "name=demo-kafka" --format "{{.Names}}"
$runningZookeeper = docker ps --filter "name=demo-zookeeper" --format "{{.Names}}"

if ($runningKafka) {
    Write-Host "Contenedor de Kafka está en ejecución: $runningKafka" -ForegroundColor Green
} else {
    Write-Host "Error: El contenedor de Kafka no se pudo iniciar." -ForegroundColor Red
}

if ($runningZookeeper) {
    Write-Host "Contenedor de Zookeeper está en ejecución: $runningZookeeper" -ForegroundColor Green
} else {
    Write-Host "Error: El contenedor de Zookeeper no se pudo iniciar." -ForegroundColor Red
}

# Verificar los tópicos de Kafka
if ($runningKafka) {
    Write-Host "`nVerificando tópicos de Kafka..." -ForegroundColor Green
    try {
        $topics = docker exec demo-kafka-1 kafka-topics --list --bootstrap-server localhost:9092
        Write-Host "Tópicos disponibles:" -ForegroundColor Cyan
        if ($topics) {
            Write-Host $topics
        } else {
            Write-Host "No hay tópicos disponibles. Esto es normal si es la primera vez que se inicia Kafka." -ForegroundColor Yellow
        }
    }
    catch {
        Write-Host "Error al listar los tópicos de Kafka: $_" -ForegroundColor Red
    }
}

Write-Host "`nProceso completado. Los servicios de Kafka y Zookeeper están listos para usar." -ForegroundColor Green
Write-Host "Para detener los servicios, ejecuta: docker-compose down" -ForegroundColor Yellow
