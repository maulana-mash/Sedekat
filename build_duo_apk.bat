@echo off
setlocal enabledelayedexpansion

echo ========================================================
echo       KOMPILASI OTOMATIS DUOPRESENCE APK
echo ========================================================
echo.

set "JAVA_HOME=D:\Game Mash_\Android Studio\jbr"
set "PATH=%JAVA_HOME%\bin;%PATH%"

cd /d "%~dp0duo-presence"

echo [*] Menjalankan Gradle Assemble Debug...
call gradlew.bat assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================================
    echo  [BERHASIL] APK DuoPresence Telah Dikompilasi ke:
    echo  D:\Game Mash_\Antigravity Project\Sinau App\DuoPresence.apk
    echo ========================================================
) else (
    echo.
    echo [ERROR] Terjadi kesalahan saat kompilasi Gradle.
)

pause
