@echo off
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.15.6-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd /d "%~dp0"
if not exist "target\watchlist-app-1.0.0-SNAPSHOT.jar" (
    echo File JAR belum ditemukan. Memulai proses build...
    call .\mvnw.cmd clean package -DskipTests
)
start javaw -jar "target\watchlist-app-1.0.0-SNAPSHOT.jar"
