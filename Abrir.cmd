@echo off
cd /d "%~dp0" || exit /b 1
call mvn compile javafx:run
if errorlevel 1 pause
