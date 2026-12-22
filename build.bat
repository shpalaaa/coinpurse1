@echo off
chcp 65001 >nul
echo === Сборка мода Coin Purse ===
where java >nul 2>nul
if errorlevel 1 (
  echo Java не найдена. Установи JDK 21 или новее: https://adoptium.net/
  echo После установки закрой это окно и запусти build.bat ещё раз.
  pause
  exit /b 1
)
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo Сборка не удалась. Скопируй текст ошибки выше и отправь Claude.
  pause
  exit /b 1
)
echo.
echo Готово! Мод лежит в папке build\libs\ - файл coinpurse-1.0.0.jar
echo (файл с -sources в названии не нужен).
start "" build\libs
pause
