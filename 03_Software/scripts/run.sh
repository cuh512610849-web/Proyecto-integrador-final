#!/usr/bin/env bash
# Ejecuta el juego desde el JAR (construye antes si no existe).
set -euo pipefail
cd "$(dirname "$0")/.."
JAR=$(ls dist/ember-boss-rush-*.jar target/ember-boss-rush-*.jar 2>/dev/null | head -n1 || true)
if [ -z "${JAR}" ]; then bash scripts/build_sin_maven.sh; JAR=$(ls dist/ember-boss-rush-*.jar | head -n1); fi
exec java -jar "${JAR}" "$@"
