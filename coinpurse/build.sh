#!/usr/bin/env bash
# Сборка мода на Linux/macOS: нужен JDK 21+
set -e
chmod +x ./gradlew
./gradlew build
echo "Готово: build/libs/coinpurse-1.0.0.jar"
