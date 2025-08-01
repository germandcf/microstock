@echo off
echo Ejecutando pruebas unitarias con cobertura para Productos Service...
cd /d "c:\ProyectoLinktic\Microstock\productos-service"

echo.
echo ========================================
echo EJECUTANDO PRUEBAS UNITARIAS
echo ========================================
echo.

mvn clean test jacoco:report

echo.
echo ========================================
echo VERIFICANDO COBERTURA MINIMA (80%)
echo ========================================
echo.

mvn jacoco:check

echo.
echo ========================================
echo REPORTE DE COBERTURA GENERADO
echo ========================================
echo.
echo El reporte de cobertura se encuentra en:
echo target\site\jacoco\index.html
echo.

pause