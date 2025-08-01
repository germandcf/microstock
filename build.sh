#!/bin/bash

echo "Construyendo microservicios..."

# Construir productos-service
echo "Construyendo productos-service..."
cd productos-service
mvn clean package -DskipTests
cd ..

# Construir inventario-service
echo "Construyendo inventario-service..."
cd inventario-service
mvn clean package -DskipTests
cd ..

echo "Construcción completada!"
echo "Para ejecutar con Docker Compose:"
echo "docker-compose up -d" 