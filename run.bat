@echo off
title WatchList Desktop App
cd /d "%~dp0"
echo Starting WatchList Desktop App...

if exist "C:\Program Files\Java\jdk-21\bin\java.exe" (
    if exist "target\WatchListApp.jar" (
        "C:\Program Files\Java\jdk-21\bin\java.exe" -jar "target\WatchListApp.jar"
    ) else (
        "C:\Program Files\Java\jdk-21\bin\java.exe" -jar "target\watchlist-app-1.0.0-SNAPSHOT.jar"
    )
) else (
    if exist "target\WatchListApp.jar" (
        java -jar "target\WatchListApp.jar"
    ) else (
        java -jar "target\watchlist-app-1.0.0-SNAPSHOT.jar"
    )
)
