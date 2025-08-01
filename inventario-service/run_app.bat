@echo off
call run_with_maven.bat clean spring-boot:run -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo If you see an error about Maven not being found, please install Maven manually:
    echo 1. Download from https://maven.apache.org/download.cgi
    echo 2. Extract to a folder (e.g., C:\Program Files\Apache\maven)
    echo 3. Add the 'bin' folder to your system PATH
    echo 4. Try running this script again
    pause
)
