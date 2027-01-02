@echo off
title VoltFix Platform (MySQL Mode)
echo ===========================================================
echo   VoltFix Hyderabad — Launch Both Portals with MySQL
echo   Make sure MySQL Server is running and you ran:
echo     database\01_create_database_and_tables.sql
echo ===========================================================
set /p DB_USERNAME=Enter MySQL username [root]: 
if "%DB_USERNAME%"=="" set DB_USERNAME=root
set /p DB_PASSWORD=Enter MySQL password [root]: 
if "%DB_PASSWORD%"=="" set DB_PASSWORD=root

cd /d "%~dp0"
call mvn -pl shared-core install -DskipTests
if errorlevel 1 (
    echo Build failed! Check errors above.
    pause
    exit /b 1
)

set "DB_USERNAME=%DB_USERNAME%"
set "DB_PASSWORD=%DB_PASSWORD%"
start "VoltFix Admin & Hub Portal (8081 - MySQL)" cmd /k "cd /d %~dp0 && mvn -pl admin-portal spring-boot:run -Dspring-boot.run.profiles=mysql"
timeout /t 8 /nobreak >nul
start "VoltFix User Portal (8080 - MySQL)" cmd /k "cd /d %~dp0 && mvn -pl user-portal spring-boot:run -Dspring-boot.run.profiles=mysql"
echo Both portals are starting against MySQL database: voltfix_hyd
echo   - Admin ^& Hub Portal : http://localhost:8081
echo   - User Portal        : http://localhost:8080
