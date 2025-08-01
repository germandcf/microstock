@echo off
echo Configurando bases de datos MySQL...

echo.
echo ========================================
echo CREANDO BASES DE DATOS
echo ========================================
echo.

mysql -u root -p < setup-databases.sql

echo.
echo ========================================
echo BASES DE DATOS CREADAS
echo ========================================
echo.
echo - productos_db (para productos-service)
echo - inventario_db (para inventario-service)
echo.
echo Ahora puedes iniciar los microservicios:
echo 1. Productos Service: http://localhost:8081
echo 2. Inventario Service: http://localhost:8082
echo.
pause