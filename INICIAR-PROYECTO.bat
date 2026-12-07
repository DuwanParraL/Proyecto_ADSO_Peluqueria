@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Urban Look - Iniciando proyecto

set "ROOT_DIR=%~dp0"
set "BACKEND_DIR=%ROOT_DIR%peluqueria-backend"
set "FRONTEND_URL=http://localhost:3000"
set "BACKEND_URL=http://localhost:8080"
set "FRONTEND_READY=0"
set "BACKEND_READY=0"

echo ===========================================
echo           URBAN LOOK - INICIO RAPIDO
echo ===========================================
echo.

where node >nul 2>&1
if errorlevel 1 (
    echo ERROR: Node.js no esta instalado o no esta en el PATH.
    echo Instala Node.js y vuelve a ejecutar este archivo.
    pause
    exit /b 1
)

if not exist "%BACKEND_DIR%\mvnw.cmd" (
    echo ERROR: No se encontro el backend en:
    echo "%BACKEND_DIR%"
    pause
    exit /b 1
)

if not exist "%ROOT_DIR%server.js" (
    echo ERROR: No se encontro el servidor frontend server.js.
    pause
    exit /b 1
)

echo Iniciando backend...
start "Urban Look - Backend" /D "%BACKEND_DIR%" cmd /d /k "call mvnw.cmd spring-boot:run"

echo Iniciando frontend...
start "Urban Look - Frontend" /D "%ROOT_DIR%" cmd /d /k "node server.js"

echo.
echo Esperando a que ambos servicios respondan...

for /L %%I in (1,1,30) do (
    if not "!FRONTEND_READY!"=="1" (
        curl.exe --silent --fail --max-time 2 "%FRONTEND_URL%/" >nul 2>&1
        if not errorlevel 1 set "FRONTEND_READY=1"
    )
    if not "!BACKEND_READY!"=="1" (
        curl.exe --silent --fail --max-time 2 "%BACKEND_URL%/api/servicios/estado" >nul 2>&1
        if not errorlevel 1 set "BACKEND_READY=1"
    )
    if "!FRONTEND_READY!"=="1" if "!BACKEND_READY!"=="1" goto servicios_listos
    timeout /t 1 /nobreak >nul
)

:servicios_listos
set "LOCAL_IP=localhost"
for /f "usebackq delims=" %%A in (`node "%ROOT_DIR%server.js" --print-ip 2^>nul`) do set "LOCAL_IP=%%A"

if "%FRONTEND_READY%"=="1" (
    echo Frontend ^(este PC^): %FRONTEND_URL% [LISTO]
    if not "%LOCAL_IP%"=="localhost" (
        echo Otro PC / Celular:  http://%LOCAL_IP%:3000 [MISMA RED WI-FI/LAN]
    )
) else (
    echo Frontend: %FRONTEND_URL% [REVISA LA VENTANA "Urban Look - Frontend"]
)

if "%BACKEND_READY%"=="1" (
    echo Backend:  %BACKEND_URL% [LISTO]
) else (
    echo Backend:  %BACKEND_URL% [REVISA LA VENTANA "Urban Look - Backend"]
)

echo.
if "%FRONTEND_READY%"=="1" (
    echo Abriendo el proyecto en el navegador...
    start "" "%FRONTEND_URL%"
) else (
    echo El frontend no respondio a tiempo. Corrige el error mostrado en su ventana.
)

echo.
echo Puedes cerrar esta ventana cuando hayas terminado de usar el proyecto.
