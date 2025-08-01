@echo off
echo Construyendo microservicios...

echo Construyendo productos-service...
cd productos-service
call mvn clean package -DskipTests
cd ..

echo Construyendo inventario-service...
cd demo
call mvn clean package -DskipTests
cd ..

echo Iniciando contenedores...
docker-compose up --build