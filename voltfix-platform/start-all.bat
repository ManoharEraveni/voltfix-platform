@echo off
echo ===========================================================
echo   VoltFix Hyderabad Multi-Portal Platform
echo   1) Installing shared-core module
echo   2) Launching Admin ^& Hub Portal on http://localhost:8081
echo   3) Launching User Portal on http://localhost:8080
echo ===========================================================
cd /d "%~dp0"
call mvn -pl shared-core install -DskipTests
if errorlevel 1 (
    echo Build failed! Check Maven/Java errors above.
    pause
    exit /b 1
)
start "VoltFix Admin & Hub Portal (8081)" cmd /k "cd /d %~dp0 && mvn -pl admin-portal spring-boot:run"
timeout /t 8 /nobreak >nul
start "VoltFix User Portal (8080)" cmd /k "cd /d %~dp0 && mvn -pl user-portal spring-boot:run"
echo Both portals are starting in separate windows!
echo   - Admin ^& Hub Portal : http://localhost:8081
echo   - User Portal        : http://localhost:8080
