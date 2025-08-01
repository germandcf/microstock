# Script para verificar el estado de Kafka en Windows usando PowerShell

# Función para obtener el ID del contenedor de Kafka
function Get-KafkaContainerId {
    try {
        $containerId = docker ps --filter "name=kafka" --format "{{.ID}}"
        if (-not $containerId) {
            Write-Host "No se encontró ningún contenedor de Kafka en ejecución." -ForegroundColor Red
            return $null
        }
        return $containerId
    }
    catch {
        Write-Host "Error al obtener el ID del contenedor de Kafka: $_" -ForegroundColor Red
        return $null
    }
}

# Función para listar los tópicos de Kafka
function Get-KafkaTopics {
    param (
        [string]$containerId
    )

    try {
        Write-Host "Listando tópicos de Kafka..." -ForegroundColor Green
        docker exec -it $containerId kafka-topics --list --bootstrap-server localhost:9092
    }
    catch {
        Write-Host "Error al listar los tópicos de Kafka: $_" -ForegroundColor Red
    }
}

# Función para crear un tópico de prueba
function New-KafkaTestTopic {
    param (
        [string]$containerId,
        [string]$topicName = "test-topic"
    )

    try {
        Write-Host "Creando tópico de prueba '$topicName'..." -ForegroundColor Green
        docker exec -it $containerId kafka-topics --create --topic $topicName --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
    }
    catch {
        Write-Host "Error al crear el tópico de prueba: $_" -ForegroundColor Red
    }
}

# Función para enviar un mensaje de prueba
function Send-KafkaTestMessage {
    param (
        [string]$containerId,
        [string]$topicName = "test-topic",
        [string]$message = "Mensaje de prueba desde PowerShell"
    )

    try {
        Write-Host "Enviando mensaje de prueba al tópico '$topicName'..." -ForegroundColor Green
        Write-Host "Escribe tu mensaje y presiona Enter (o escribe 'exit' para salir):" -ForegroundColor Yellow
        $inputMessage = Read-Host

        if ($inputMessage -eq "exit") {
            return
        }

        echo $inputMessage | docker exec -i $containerId kafka-console-producer --topic $topicName --bootstrap-server localhost:9092
        Write-Host "Mensaje enviado correctamente." -ForegroundColor Green
    }
    catch {
        Write-Host "Error al enviar el mensaje de prueba: $_" -ForegroundColor Red
    }
}

# Función para leer mensajes de un tópico
function Read-KafkaMessages {
    param (
        [string]$containerId,
        [string]$topicName = "test-topic"
    )

    try {
        Write-Host "Leyendo mensajes del tópico '$topicName' (presiona Ctrl+C para salir)..." -ForegroundColor Green
        docker exec -it $containerId kafka-console-consumer --topic $topicName --bootstrap-server localhost:9092 --from-beginning
    }
    catch {
        Write-Host "Error al leer los mensajes del tópico: $_" -ForegroundColor Red
    }
}

# Menú principal
function Show-KafkaMenu {
    param (
        [string]$containerId
    )

    do {
        Write-Host "`n=== MENÚ DE KAFKA ===" -ForegroundColor Cyan
        Write-Host "1. Listar tópicos" -ForegroundColor White
        Write-Host "2. Crear tópico de prueba" -ForegroundColor White
        Write-Host "3. Enviar mensaje de prueba" -ForegroundColor White
        Write-Host "4. Leer mensajes de prueba" -ForegroundColor White
        Write-Host "5. Salir" -ForegroundColor White
        Write-Host "====================" -ForegroundColor Cyan

        $choice = Read-Host "Selecciona una opción"

        switch ($choice) {
            1 { Get-KafkaTopics -containerId $containerId }
            2 { New-KafkaTestTopic -containerId $containerId }
            3 { Send-KafkaTestMessage -containerId $containerId }
            4 { Read-KafkaMessages -containerId $containerId }
            5 { return }
            default { Write-Host "Opción no válida. Por favor, selecciona una opción del 1 al 5." -ForegroundColor Red }
        }

        if ($choice -ne 5) {
            Read-Host "Presiona Enter para continuar..."
        }
    } while ($choice -ne 5)
}

# Script principal
Write-Host "Verificando el estado de Kafka..." -ForegroundColor Green
$containerId = Get-KafkaContainerId

if ($containerId) {
    Write-Host "Contenedor de Kafka encontrado: $containerId" -ForegroundColor Green
    Show-KafkaMenu -containerId $containerId
}
else {
    Write-Host "No se pudo encontrar un contenedor de Kafka en ejecución." -ForegroundColor Red
    Write-Host "Asegúrate de que Docker Desktop esté en ejecución y que el contenedor de Kafka esté iniciado." -ForegroundColor Yellow
    Write-Host "Puedes iniciar Kafka con el comando: docker-compose up -d" -ForegroundColor Yellow
}
