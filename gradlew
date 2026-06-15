#!/bin/sh
##############################################################################
# Gradle bootstrap wrapper - downloads Gradle 8.8 if not already cached
##############################################################################
set -e

GRADLE_VERSION="8.8"
GRADLE_HOME="$HOME/.gradle/wrapper/dists/gradle-${GRADLE_VERSION}-bin"
GRADLE_BIN="$GRADLE_HOME/gradle-${GRADLE_VERSION}/bin/gradle"

if [ ! -f "$GRADLE_BIN" ]; then
    echo "Downloading Gradle ${GRADLE_VERSION}..."
    mkdir -p "$GRADLE_HOME"
    DIST_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
    DEST="$GRADLE_HOME/gradle-${GRADLE_VERSION}-bin.zip"
    if command -v curl > /dev/null 2>&1; then
        curl -L "$DIST_URL" -o "$DEST"
    elif command -v wget > /dev/null 2>&1; then
        wget "$DIST_URL" -O "$DEST"
    else
        echo "ERROR: Neither curl nor wget found. Please install one."
        exit 1
    fi
    unzip -q "$DEST" -d "$GRADLE_HOME"
    rm "$DEST"
    echo "Gradle downloaded."
fi

exec "$GRADLE_BIN" "$@"
