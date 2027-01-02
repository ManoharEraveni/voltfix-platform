@echo off
setlocal
cd /d "%~dp0"

for %%V in (DB_USERNAME DB_PASSWORD ADMIN_SEED_PASSWORD HUB_SEED_PASSWORD MECHANIC_SEED_PASSWORD) do (
    if not defined %%V (
        echo Required environment variable %%V is not set.
        echo Set the MySQL app credentials and seed passwords in PowerShell, then run this file from that same PowerShell window.
        pause
        exit /b 1
    )
)

echo Building VoltFix portals with the MySQL profile...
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
    echo Build failed. Check the Maven output above.
    pause
    exit /b 1
)

start "VoltFix Admin and Hub Portal (MySQL)" java -jar "%~dp0admin-portal\target\admin-portal-2.0.0.jar" --spring.profiles.active=mysql
timeout /t 12 /nobreak >nul
start "VoltFix User Portal (MySQL)" java -jar "%~dp0user-portal\target\user-portal-2.0.0.jar" --spring.profiles.active=mysql

echo Admin portal: http://localhost:8081
echo Customer portal: http://localhost:8080
echo Both portals are configured to use the same MySQL database.
