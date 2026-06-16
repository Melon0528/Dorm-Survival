@echo off
setlocal EnableDelayedExpansion

cd /d "%~dp0"

title Zombie Dorm Launcher

echo ========================================
echo   Zombie Dorm - One Click Start
echo ========================================
echo.

REM --- Find working JDK (ignore broken system JAVA_HOME) ---
set "_OLD_JAVA_HOME=%JAVA_HOME%"
set "JAVA_HOME="

call :TryJava "C:\Program Files\Java\jdk-24"
if not defined JAVA_HOME call :TryJava "C:\Program Files\Java\jdk-21"
if not defined JAVA_HOME call :TryJava "C:\Program Files\Java\jdk-17"
if not defined JAVA_HOME call :TryJava "C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot"
if not defined JAVA_HOME if defined _OLD_JAVA_HOME call :TryJava "%_OLD_JAVA_HOME%"

if not defined JAVA_HOME (
    echo [ERROR] No working JDK found.
    echo         Tried jdk-24, jdk-21, jdk-17 and your JAVA_HOME:
    echo         %_OLD_JAVA_HOME%
    echo.
    echo         Fix: Install JDK 21+ OR set JAVA_HOME to a valid path, e.g.:
    echo         set JAVA_HOME=C:\Program Files\Java\jdk-24
    pause
    exit /b 1
)

if /I not "%JAVA_HOME%"=="%_OLD_JAVA_HOME%" (
    if defined _OLD_JAVA_HOME (
        echo [INFO] System JAVA_HOME was invalid, using: %JAVA_HOME%
    ) else (
        echo [INFO] Using JDK: %JAVA_HOME%
    )
)

set "PATH=%JAVA_HOME%\bin;%PATH%"

where mvn >nul 2>&1
if errorlevel 1 (
    echo [ERROR] mvn not found. Install Maven and add to PATH.
    pause
    exit /b 1
)

where npm >nul 2>&1
if errorlevel 1 (
    echo [ERROR] npm not found. Install Node.js.
    pause
    exit /b 1
)

REM --- temp dir on project drive ---
set "TEMP=%~dp0.tmp"
set "TMP=%~dp0.tmp"
if not exist "%TEMP%" mkdir "%TEMP%"

REM --- npm install if needed ---
if not exist "frontend\node_modules\" (
    echo [INFO] First run - installing frontend dependencies...
    pushd frontend
    call npm install
    if errorlevel 1 (
        echo [ERROR] npm install failed.
        popd
        pause
        exit /b 1
    )
    popd
    echo.
)

REM --- stop stale services on project ports ---
echo [INFO] Checking old services on ports 8080 and 5173...
call :KillPort 8080
call :KillPort 5173

echo JAVA_HOME=%JAVA_HOME%
echo PROJECT=%~dp0
echo.

set "LAN_IP="
for /f "usebackq delims=" %%a in (`powershell -NoProfile -Command "Get-NetIPAddress -AddressFamily IPv4 | Where-Object { $_.IPAddress -notlike '127.*' -and $_.PrefixOrigin -ne 'WellKnown' -and $_.IPAddress -notlike '169.254.*' } | Select-Object -First 1 -ExpandProperty IPAddress"`) do set "LAN_IP=%%a"

REM --- start backend (pass JAVA_HOME explicitly) ---
echo [1/2] Starting backend...
start "ZombieDorm-Backend" cmd /k "%~dp0scripts\run-backend.bat"
call :WaitForPort 8080 60

REM --- start frontend ---
echo [2/2] Starting frontend...
start "ZombieDorm-Frontend" cmd /k "%~dp0scripts\run-frontend.bat"
call :WaitForPort 5173 40

echo Opening browser...
start "" "http://localhost:5173"

echo.
echo ========================================
echo   Done!
echo   Frontend: http://localhost:5173
echo   Backend:  http://localhost:8080
if defined LAN_IP (
    echo.
    echo   LAN Share URL:
    echo   http://%LAN_IP%:5173
    echo.
    echo   Share this URL with players on the same Wi-Fi/LAN.
) else (
    echo.
    echo   LAN IP not detected. Run "ipconfig" and use:
    echo   http://YOUR_IPV4_ADDRESS:5173
)
echo.
echo   If others cannot open it, allow Node.js and Java through Windows Firewall.
echo   Close Backend / Frontend windows to stop.
echo ========================================
echo.
pause
exit /b 0

REM --- test JDK candidate ---
:TryJava
set "_CAND=%~1"
if "%_CAND%"=="" exit /b 1
if not exist "%_CAND%\bin\java.exe" exit /b 1
"%_CAND%\bin\java.exe" -version >nul 2>&1
if errorlevel 1 exit /b 1
set "JAVA_HOME=%_CAND%"
exit /b 0

REM --- wait until port is listening ---
:KillPort
set "_PORT_TO_KILL=%~1"
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%_PORT_TO_KILL%" ^| findstr "LISTENING"') do (
    echo [INFO] Stop old service on port %_PORT_TO_KILL% PID %%a
    taskkill /PID %%a /F >nul 2>&1
)
exit /b 0

:WaitForPort
set "_PORT=%~1"
set "_MAX=%~2"
set "_N=0"
:WaitForPortLoop
timeout /t 2 /nobreak >nul
netstat -ano | findstr ":%_PORT%" | findstr "LISTENING" >nul
if not errorlevel 1 (
    echo Port %_PORT% is ready.
    exit /b 0
)
set /a _N+=1
if !_N! geq %_MAX% (
    echo [WARN] Port %_PORT% timeout. Check the service window.
    exit /b 1
)
goto WaitForPortLoop
