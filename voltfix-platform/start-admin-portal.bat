@echo off
title VoltFix Admin and Hub Portal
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
if errorlevel 1 (pause & exit /b 1)
java -jar admin-portal\target\admin-portal-2.0.0.jar
pause
