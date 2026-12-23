#!/usr/bin/env bash
# Compile everything into ./out and (optionally) run the tests.
#   ./build.sh          compile only
#   ./build.sh test     compile and run the tests
set -euo pipefail
rm -rf out
mkdir out
javac -d out src/main/java/library/*.java src/test/java/library/*.java
if [ "${1:-}" = "test" ]; then
  java -cp out library.LibraryTests
fi
