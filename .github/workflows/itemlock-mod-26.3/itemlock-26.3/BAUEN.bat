@echo off
cd /d "%~dp0"
java -version >nul 2>&1
if errorlevel 1 (
  echo Java fehlt. Bitte JDK 25 von https://adoptium.net installieren und neu starten.
  pause
  exit /b 1
)
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo FEHLER: Bitte den Text oben kopieren und an Claude schicken.
  pause
  exit /b 1
)
echo Fertig! Die Mod liegt im Ordner, der jetzt aufgeht.
explorer build\libs
pause
