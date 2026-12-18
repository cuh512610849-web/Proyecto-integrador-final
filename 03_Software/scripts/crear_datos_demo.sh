#!/usr/bin/env bash
# Crea perfiles ficticios en ./datos_demo y explica como usarlos.
set -euo pipefail
cd "$(dirname "$0")/.."
JAR=$(ls dist/ember-boss-rush-*.jar target/ember-boss-rush-*.jar 2>/dev/null | head -n1)
java -Djava.awt.headless=true -jar "${JAR}" --demo-data datos_demo
echo "Para usarlos: BOSSRUSH_HOME=./datos_demo bash scripts/run.sh"
