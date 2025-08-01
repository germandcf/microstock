@echo off
set MAVEN_OPTS=-Xmx1024m -XX:MaxPermSize=128m
call mvn clean spring-boot:run -DskipTests
pause
