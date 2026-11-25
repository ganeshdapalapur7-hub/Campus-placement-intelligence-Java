@echo off
setlocal
cd /d "%~dp0"
echo =====================================================
echo   CAMPUS OS - PLACEMENT AND SKILL INTELLIGENCE
echo   Java 21 ^| Spring Boot ^| Local database
echo =====================================================
where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] JDK 21 was not found. Install JDK 21 and add java to PATH.
  echo Verify with: java -version
  pause
  exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\run-with-maven.ps1"
if errorlevel 1 (
  echo.
  echo The application could not start. Review the error above.
  pause
  exit /b 1
)
pause
