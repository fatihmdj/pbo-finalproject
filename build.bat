@echo off
setlocal
title Build WatchList App

rem Setup Java environment
if exist "C:\Program Files\Eclipse Adoptium\jdk-17.0.15.6-hotspot\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.15.6-hotspot"
    set "PATH=C:\Program Files\Eclipse Adoptium\jdk-17.0.15.6-hotspot\bin;%PATH%"
) else if exist "C:\Program Files\Java\jdk-21\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Java\jdk-21"
    set "PATH=C:\Program Files\Java\jdk-21\bin;%PATH%"
)

cd /d "%~dp0"
echo ========================================================
echo Recompiling WatchList App to target/WatchListApp.jar...
echo ========================================================

call .\mvnw.cmd clean package -DskipTests
if %ERRORLEVEL% neq 0 (
    echo.
    echo [ERROR] Build failed! Check the error logs above.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo ========================================================
echo [SUCCESS] Build complete! Executable is ready at:
echo target\WatchListApp.jar
echo ========================================================
pause
