@echo off
echo Downloading Maven...
if not exist "maven" mkdir maven
cd maven
if not exist "apache-maven-3.9.6-bin.zip" (
    powershell -Command "Invoke-WebRequest -Uri 'https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile 'apache-maven-3.9.6-bin.zip'"
    if %ERRORLEVEL% NEQ 0 (
        echo Failed to download Maven. Please download it manually from https://maven.apache.org/download.cgi
        pause
        exit /b 1
    )
    echo Extracting Maven...
    powershell -Command "Expand-Archive -Path 'apache-maven-3.9.6-bin.zip' -DestinationPath ."
)

cd ..
echo Running Maven...
call maven\apache-maven-3.9.6\bin\mvn.cmd %*
