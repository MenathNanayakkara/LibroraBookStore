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
pushd "%~dp0"
if errorlevel 1 exit /b 1
echo Starting Librora backend at http://localhost:8080
echo Flyway is disabled in the default development configuration.
call "%~dp0mvnw.cmd" spring-boot:run
set "backendExitCode=%ERRORLEVEL%"
popd
exit /b %backendExitCode%
