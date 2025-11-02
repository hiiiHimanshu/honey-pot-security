@echo off
echo ================================
echo  Honeypot Application Demo
echo ================================

echo.
echo Checking Java installation...
java -version
if %errorlevel% neq 0 (
    echo ERROR: Java not found! Please install Java 25 first.
    pause
    exit /b 1
)

echo.
echo Checking Maven installation...
mvn -version
if %errorlevel% neq 0 (
    echo ERROR: Maven not found! Please install Maven first.
    pause
    exit /b 1
)

echo.
echo Cleaning and compiling project...
mvn clean compile
if %errorlevel% neq 0 (
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo.
echo Starting Honeypot Application...
echo Application will be available at: http://localhost:8080
echo Press Ctrl+C to stop the application
echo.

mvn spring-boot:run