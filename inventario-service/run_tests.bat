@echo off
echo Running tests...

REM Try to find Maven in the system path
where mvn >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    mvn clean test
) else (
    echo Maven is not installed or not in the system PATH.
    echo Please install Maven from https://maven.apache.org/download.cgi
    echo and add it to your system PATH.
    pause
)
