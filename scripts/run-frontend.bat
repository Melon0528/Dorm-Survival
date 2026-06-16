@echo off
cd /d "%~dp0..\frontend"
if not defined TEMP set "TEMP=%~dp0..\.tmp"
if not defined TMP set "TMP=%~dp0..\.tmp"
if not exist "%TEMP%" mkdir "%TEMP%"
echo [Frontend] Vite starting on http://0.0.0.0:5173
echo Do NOT close this window.
echo.
npm run dev -- --host 0.0.0.0
echo.
echo [Frontend] stopped.
pause
