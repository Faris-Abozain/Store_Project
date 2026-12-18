@echo off
cd /d "%~dp0"
netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul
if %errorlevel%==0 (
    echo Store API is already running on port 8080.
    exit /b 0
)
if not exist "target\store-0.0.1-SNAPSHOT.jar" (
    call mvnw.cmd package -DskipTests
)
start "" "C:\Program Files\Java\jdk-17\bin\javaw.exe" -jar "%~dp0target\store-0.0.1-SNAPSHOT.jar" --spring.profiles.active=local
echo Store API started in background on http://localhost:8080
