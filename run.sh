#!/usr/bin/env bash
# Hotel Management System Launch Script
set -e

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" >/dev/null 2>&1 && pwd)"
cd "$DIR"

mkdir -p bin
javac -d bin src/model/*.java src/service/*.java src/storage/*.java src/ui/*.java src/util/*.java HotelManagement.java
java -cp bin HotelManagement
