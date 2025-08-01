@echo off
echo Iniciando servicio de inventario con MySQL...

cd /d "c:\ProyectoLinktic\Microstock\demo"

echo.
echo ========================================
echo COMPILANDO PROYECTO
echo ========================================
echo.

maven\apache-maven-3.8.6\bin\mvn.cmd clean compile

echo.
echo ========================================
echo INICIANDO CON PERFIL DE PRODUCCION (MySQL)
echo ========================================
echo.

maven\apache-maven-3.8.6\bin\mvn.cmd spring-boot:run -Dspring-boot.run.profiles=prod

pause