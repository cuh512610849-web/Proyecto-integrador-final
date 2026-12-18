#!/usr/bin/env bash
# Ejecuta las pruebas JUnit 5 sin Maven. Requiere el JAR "junit-platform-console-standalone"
# (variable JUNIT_CONSOLE, p. ej. /usr/share/java/junit-platform-console-standalone.jar en Ubuntu: apt install junit5).
set -euo pipefail
cd "$(dirname "$0")/.."
JUNIT_CONSOLE=${JUNIT_CONSOLE:-/usr/share/java/junit-platform-console-standalone.jar}
rm -rf build/classes build/test-classes build/reports && mkdir -p build/classes build/test-classes
javac -Xlint:all -Werror -d build/classes $(find src -name '*.java')
javac -Xlint:all -cp "build/classes:${JUNIT_CONSOLE}" -d build/test-classes $(find tests -name '*.java')
java -Djava.awt.headless=true -jar "${JUNIT_CONSOLE}" --class-path build/classes:build/test-classes \
  --scan-class-path build/test-classes --reports-dir build/reports --details tree --disable-banner
