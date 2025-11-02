@echo off
echo ================================
echo  Testing Honeypot Endpoints
echo ================================

echo.
echo Testing Dashboard API...
curl -s http://localhost:8080/api/dashboard
echo.

echo.
echo Testing fake login (this will be captured)...
curl -X POST http://localhost:8080/auth/login -d "username=admin&password=secret" -H "Content-Type: application/x-www-form-urlencoded"
echo.

echo.
echo Testing fake search (this will be captured)...
curl "http://localhost:8080/api/search?q=hack"
echo.

echo.
echo Checking captured events...
curl -s http://localhost:8080/api/dashboard
echo.

echo.
echo Demo complete! Check the dashboard at http://localhost:8080
pause