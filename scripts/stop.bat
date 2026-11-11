@echo off
setlocal

set "PORT=%SERVER_PORT%"
if "%PORT%"=="" set "PORT=8080"

set "FOUND="
for /f "tokens=5" %%P in ('netstat -ano ^| findstr ":%PORT%" ^| findstr "LISTENING"') do (
  taskkill /PID %%P /F >nul 2>&1
  if not errorlevel 1 (
    set "FOUND=1"
    echo Stopped PID %%P.
  )
)

if not defined FOUND echo No process is listening on port %PORT%.
