@echo off
setlocal EnableExtensions
title DuckMemo - Build Windows Release MSI

cd /d "%~dp0"

echo ==========================================
echo       DuckMemo Windows Release Builder
echo ==========================================
echo.

if not exist "%CD%\gradlew.bat" (
    echo ERROR: gradlew.bat was not found.
    echo Make sure this BAT file is in the project root.
    pause
    exit /b 1
)

set "OUTPUT_DIR=%CD%\cmp-desktop\build\compose\binaries\main-release"

echo [1/2] Building Windows release distribution...
echo.

call "%CD%\gradlew.bat" :cmp-desktop:packageReleaseDistributionForCurrentOS -PkmpFlavor=demo --stacktrace

if errorlevel 1 goto :build_failed

echo.
echo ==========================================
echo Build completed successfully!
echo ==========================================
echo.

echo [2/2] Searching for generated MSI installer...
echo.

if not exist "%OUTPUT_DIR%\msi" (
    echo WARNING: MSI output directory was not found.
    echo Expected directory:
    echo "%OUTPUT_DIR%\msi"
    echo.
    goto :show_output
)

dir /b /s "%OUTPUT_DIR%\msi\*.msi" 2>nul

if errorlevel 1 (
    echo WARNING: No MSI installer was found.
)

:show_output
echo.
echo ==========================================
echo Build output directory:
echo "%OUTPUT_DIR%"
echo ==========================================
echo.
echo Install the generated MSI file.
echo Do not use the EXE package for this test.
echo.
pause
exit /b 0

:build_failed
echo.
echo ==========================================
echo ERROR: Build failed.
echo Check the Gradle output above.
echo ==========================================
echo.
pause
exit /b 1