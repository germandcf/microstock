@echo off
echo Installing Maven automatically...

REM Create maven directory if it doesn't exist
if not exist "maven" mkdir maven
cd maven

REM Download Maven
echo Downloading Maven...
powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.8.6/binaries/apache-maven-3.8.6-bin.zip' -OutFile 'apache-maven-3.8.6-bin.zip'"

if %ERRORLEVEL% NEQ 0 (
    echo Failed to download Maven. Trying alternative URL...
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/apache/maven/apache-maven/3.8.6/apache-maven-3.8.6-bin.zip' -OutFile 'apache-maven-3.8.6-bin.zip'"
)

if %ERRORLEVEL% NEQ 0 (
    echo Failed to download Maven from both sources. Please check your internet connection.
    pause
    exit /b 1
)

REM Extract Maven
echo Extracting Maven...
powershell -Command "Expand-Archive -Path 'apache-maven-3.8.6-bin.zip' -DestinationPath . -Force"

REM Set environment variables for this session
set MAVEN_HOME=%CD%pache-maven-3.8.6
set PATH=%MAVEN_HOME%in;%PATH%

cd ..

REM Run the application
echo Running the application...
call mavenpache-maven-3.8.6in\mvn.cmd clean spring-boot:run -DskipTests

pause
