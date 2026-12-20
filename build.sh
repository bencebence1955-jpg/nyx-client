#!/usr/bin/env bash
set -e
command -v java >/dev/null || { echo "Install Java 21 first: https://adoptium.net/temurin/releases/?version=21"; exit 1; }
chmod +x gradlew
./gradlew build || { echo "BUILD FAILED - send the error text to Claude."; exit 1; }
echo "Done! Your mod is in build/libs/nyx-client-0.3.0.jar"
