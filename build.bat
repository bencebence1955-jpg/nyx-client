@echo off
echo Building Nyx (needs Java 21: https://adoptium.net/temurin/releases/?version=21)
java -version 2>nul || (echo Java not found. Install Java 21 first. & pause & exit /b 1)
call gradlew.bat build
if errorlevel 1 (echo BUILD FAILED - copy the red error text and send it to Claude. & pause & exit /b 1)
echo.
echo Done! Your mod is in build\libs\nyx-client-0.1.0.jar
pause
