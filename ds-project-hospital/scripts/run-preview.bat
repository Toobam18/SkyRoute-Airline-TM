@echo off
title SkyRoute - Preview Server
cd /d "%~dp0\.."
echo.
echo ========================================
echo   SkyRoute - Starting preview server
echo ========================================
echo.
echo Keep this window OPEN while you use the app.
echo When you see "Started Application" below, open:
echo.
echo     http://localhost:8080
echo.
echo First run may take 2-5 minutes (Maven downloads dependencies).
echo Press Ctrl+C here to stop the server.
echo.
call mvnw.cmd spring-boot:run
pause
