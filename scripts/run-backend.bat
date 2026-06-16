@echo off
cd /d "%~dp0..\backend"

REM fallback if JAVA_HOME missing or broken
if not exist "%JAVA_HOME%\bin\java.exe" (
    if exist "C:\Program Files\Java\jdk-24\bin\java.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-24"
)
if exist "%JAVA_HOME%\bin\java.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"

echo [Backend] JAVA_HOME=%JAVA_HOME%
"%JAVA_HOME%\bin\java.exe" -version 2>&1
if errorlevel 1 (
    echo [ERROR] Java not working. Install JDK 21+ or fix JAVA_HOME.
    pause
    exit /b 1
)

echo [Backend] Spring Boot starting on http://localhost:8080
echo Do NOT close this window.
echo.
mvn spring-boot:run
echo.
echo [Backend] stopped.
pause
