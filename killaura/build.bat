@echo off
cd /d "%~dp0"
if not exist gradlew.bat (
    echo Brak gradlew - generuje wrapper...
    gradle wrapper --gradle-version 8.11
)
call gradlew.bat build
echo.
echo Gotowe. Jar: build\libs\ oraz skopiowany do folderu mods.
pause
