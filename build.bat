@echo off
chcp 65001 >nul
echo === Coin Purse: building the mod ===
where java >nul 2>nul
if errorlevel 1 (
  echo Java was not found. Install JDK 21 or newer: https://adoptium.net/
  echo After installing, close this window and run build.bat again.
  pause
  exit /b 1
)
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo Build failed. Copy the error text above and send it to Claude.
  pause
  exit /b 1
)
echo.
echo Done! The mod is in build\libs\ - file coinpurse-1.0.0.jar
echo (the file with -sources in its name is not needed).
start "" build\libs
pause
