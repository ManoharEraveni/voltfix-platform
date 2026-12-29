@echo off
echo ===========================================================
echo   VoltFix Hyderabad Multi-Portal Platform
echo   1) Building React frontends and Spring Boot apps
echo   2) Launching Admin ^& Hub Portal on http://localhost:8081
echo   3) Launching User Portal on http://localhost:8080
echo ===========================================================
echo This script uses the local H2 database. For MySQL Workbench, use start-all-mysql.bat.
cd /d "%~dp0"
if not exist "react-frontend\node_modules" (
    pushd react-frontend
    call npm install
    if errorlevel 1 (popd & pause & exit /b 1)
    popd
)
pushd react-frontend
call npm run build
if errorlevel 1 (popd & pause & exit /b 1)
popd
call mvn -DskipTests package
if errorlevel 1 (
    echo Build failed! Check Maven/Java errors above.
    pause
    exit /b 1
)
start "VoltFix Admin & Hub Portal (8081)" java -jar "%~dp0admin-portal\target\admin-portal-2.0.0.jar"
timeout /t 8 /nobreak >nul
start "VoltFix User Portal (8080)" java -jar "%~dp0user-portal\target\user-portal-2.0.0.jar"
echo Both portals are starting in separate windows!
echo   - Admin ^& Hub Portal : http://localhost:8081
echo   - User Portal        : http://localhost:8080
