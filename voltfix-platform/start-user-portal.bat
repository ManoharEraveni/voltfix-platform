@echo off
title VoltFix User Portal (Port 8080)
echo Building shared-core and starting User Portal on http://localhost:8080 ...
cd /d "%~dp0"
call mvn -pl shared-core install -DskipTests
call mvn -pl user-portal spring-boot:run
pause
