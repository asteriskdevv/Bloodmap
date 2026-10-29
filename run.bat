@echo off

cd /d  "%~dp0server"
if errorlevel 1 (
    pause
    exit /b 1
)

call gradlew.bat bootRun --args="--spring.profiles.active=postgres"

pause