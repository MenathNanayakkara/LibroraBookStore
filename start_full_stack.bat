@echo off
setlocal
if not defined DB_PASSWORD (
    echo Set DB_PASSWORD before starting the backend.
    exit /b 1
)
if not defined JWT_SECRET (
    echo Set JWT_SECRET to a random value of at least 32 bytes before starting.
    exit /b 1
)
where npm.cmd >nul 2>&1
if errorlevel 1 (
    echo npm is required. Install Node.js and reopen your terminal.
    exit /b 1
)
if not exist "%~dp0Frontend\node_modules" (
    echo Install frontend dependencies first: cd Frontend, then npm ci.
    exit /b 1
)
start "Librora backend" /D "%~dp0" cmd /k call start_application.bat
if errorlevel 1 exit /b 1
start "Librora frontend" /D "%~dp0Frontend" cmd /k npm.cmd run dev
if errorlevel 1 exit /b 1
echo Backend starting at http://localhost:8080
echo Frontend starting at http://localhost:5173
echo Watch both terminal windows for readiness or errors.
echo Stop each application with Ctrl+C in its terminal.
exit /b 0
