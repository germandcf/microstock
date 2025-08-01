@echo off

echo Construyendo microservicios...

REM Construir productos-service
echo Construyendo productos-service...
cd productos-service
call mvn clean package -DskipTests
cd ..

REM Construir inventario-service
echo Construyendo inventario-service...
cd inventario-service
call mvn clean package -DskipTests
cd ..

echo Construccion completada!
echo Para ejecutar con Docker Compose:
echo docker-compose up -d 