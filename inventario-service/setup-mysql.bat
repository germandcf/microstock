@echo off
echo Configurando base de datos MySQL para los microservicios...

echo.
echo ========================================
echo CREANDO BASE DE DATOS
echo ========================================
echo.

mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS inventario_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

echo.
echo ========================================
echo INICIANDO SERVICIO DE PRODUCTOS
echo ========================================
echo.

cd /d "c:\ProyectoLinktic\Microstock\productos-service"
start "Productos Service" cmd /k "maven\apache-maven-3.8.6\bin\mvn.cmd spring-boot:run"

echo Esperando 30 segundos para que el servicio de productos inicie...
timeout /t 30 /nobreak

echo.
echo ========================================
echo INICIANDO SERVICIO DE INVENTARIO
echo ========================================
echo.

cd /d "c:\ProyectoLinktic\Microstock\demo"
start "Inventario Service" cmd /k "maven\apache-maven-3.8.6\bin\mvn.cmd spring-boot:run -Dspring-boot.run.profiles=prod"

echo.
echo ========================================
echo SERVICIOS INICIADOS
echo ========================================
echo.
echo Productos Service: http://localhost:8081/swagger-ui.html
echo Inventario Service: http://localhost:8082/swagger-ui.html
echo.
echo Presiona cualquier tecla para continuar...
pause