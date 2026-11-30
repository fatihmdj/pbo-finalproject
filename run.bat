@echo off
title WatchList Desktop App
cd /d "%~dp0"
echo Starting WatchList Desktop App...

if exist "C:\Program Files\Java\jdk-21\bin\java.exe" (
    "C:\Program Files\Java\jdk-21\bin\java.exe" -jar "target\watchlist-app-1.0.0-SNAPSHOT.jar"
) else (
    java -jar "target\watchlist-app-1.0.0-SNAPSHOT.jar"
)
