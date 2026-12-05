#!/usr/bin/env bash
cd "$(dirname "$0")"
[ -f gradlew ] || gradle wrapper --gradle-version 8.11
chmod +x gradlew
./gradlew build
