@echo off
setlocal

echo ========================================
echo        DuckMemo Android Build
echo ========================================

echo.
echo Building Demo Debug APK...
call gradlew.bat assembleDemoDebug

echo.
echo ========================================
echo        Build process finished
echo ========================================
echo.

cmd /k