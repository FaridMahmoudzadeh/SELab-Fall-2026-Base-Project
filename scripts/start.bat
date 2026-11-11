@echo off
setlocal

set "ROOT=%~dp0.."
set "PORT=%SERVER_PORT%"
if "%PORT%"=="" set "PORT=8080"

netstat -ano | findstr ":%PORT%" | findstr "LISTENING" >nul
if not errorlevel 1 (
  echo The application is already running on port %PORT%.
  exit /b 0
)

if not exist "%ROOT%\backend\target\selab-0.1.0.jar" (
  echo Building the application...
  pushd "%ROOT%\backend"
  call mvnw.cmd -DskipTests package
  if errorlevel 1 (
    popd
    echo Build failed.
    exit /b 1
  )
  popd
)

start "selab" /MIN /D "%ROOT%\backend" java -jar "target\selab-0.1.0.jar"
echo Started the application.
echo Open http://localhost:%PORT%
