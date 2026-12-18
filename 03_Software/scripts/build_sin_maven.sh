#!/usr/bin/env bash
# Construye el JAR ejecutable solo con el JDK 21 (sin Maven). Uso: bash build_sin_maven.sh
set -euo pipefail
cd "$(dirname "$0")/.."
VERSION=$(grep -m1 -oP '(?<=<version>)[^<]+' pom.xml)
rm -rf build && mkdir -p build/classes dist
javac -Xlint:all -Werror -d build/classes $(find src -name '*.java')
printf 'Main-Class: com.bossrush.ui.Main\n' > build/manifest.txt
jar --create --file "dist/ember-boss-rush-${VERSION}.jar" --manifest build/manifest.txt -C build/classes .
echo "JAR generado: dist/ember-boss-rush-${VERSION}.jar"
