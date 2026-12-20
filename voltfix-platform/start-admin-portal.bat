@echo off
title VoltFix Admin ^& Hub Portal (Port 8081)
echo Building shared-core and starting Admin ^& Hub Portal on http://localhost:8081 ...
cd /d "%~dp0"
call mvn -pl shared-core install -DskipTests
call mvn -pl admin-portal spring-boot:run
pause
