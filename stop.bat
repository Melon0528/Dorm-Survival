@echo off
echo Stopping Zombie Dorm services...

for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080" ^| findstr "LISTENING"') do (
    echo Kill backend PID %%a
    taskkill /PID %%a /F >nul 2>&1
)

for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":5173" ^| findstr "LISTENING"') do (
    echo Kill frontend PID %%a
    taskkill /PID %%a /F >nul 2>&1
)

echo Done.
pause
