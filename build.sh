#!/usr/bin/env bash
# Build the mod on Linux/macOS: requires JDK 21+
set -e
chmod +x ./gradlew
./gradlew build
echo "Done: build/libs/coinpurse-1.0.0.jar"
