@echo off
echo ========================================
echo   Starting Ecommerce Backend
echo ========================================

cd /d %~dp0

echo.
echo Building and starting Spring Boot...
echo.

mvn spring-boot:run

pause
