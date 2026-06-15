@echo off
setlocal enabledelayedexpansion

set GRADLE_VERSION=8.8
set GRADLE_HOME=%USERPROFILE%\.gradle\wrapper\dists\gradle-%GRADLE_VERSION%-bin
set GRADLE_BIN=%GRADLE_HOME%\gradle-%GRADLE_VERSION%\bin\gradle.bat

if not exist "%GRADLE_BIN%" (
    echo Downloading Gradle %GRADLE_VERSION%...
    mkdir "%GRADLE_HOME%" 2>nul
    set DIST_URL=https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip
    set DEST=%GRADLE_HOME%\gradle-%GRADLE_VERSION%-bin.zip
    powershell -Command "Invoke-WebRequest '%DIST_URL%' -OutFile '%DEST%'"
    powershell -Command "Expand-Archive '%DEST%' -DestinationPath '%GRADLE_HOME%'"
    del "%DEST%"
    echo Gradle downloaded.
)

call "%GRADLE_BIN%" %*
