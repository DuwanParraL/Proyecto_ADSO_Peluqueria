@echo off
call "%~dp0INICIAR-PROYECTO.bat"

where cloudflared >nul 2>&1
if errorlevel 1 (
    echo ERROR: cloudflared no esta instalado o no esta en el PATH.
    pause
    exit /b 1
)

echo Iniciando tunel publico...
start "Urban Look - Tunel Publico" cmd /d /k "cloudflared tunnel --url http://127.0.0.1:3000"