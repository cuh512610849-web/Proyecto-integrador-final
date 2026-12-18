#!/usr/bin/env bash
# Procedimiento de reversion (rollback) a una version anterior publicada.
# Uso GitHub : bash rollback.sh v0.9.0 owner/repo        (requiere GitHub CLI autenticado)
# Uso local  : bash rollback.sh v0.9.0 --local carpeta_con_jars/   (entorno controlado)
set -euo pipefail
TAG=${1:?"indica la etiqueta destino, p. ej. v0.9.0"}
DEST=${3:-}
WORK=${ROLLBACK_DIR:-rollback_${TAG}}
rm -rf "${WORK}" && mkdir -p "${WORK}"
if [ "${2:-}" = "--local" ]; then
  cp "${DEST}"/ember-boss-rush-"${TAG#v}".jar "${WORK}/"
  ( cd "${WORK}" && sha256sum ember-boss-rush-*.jar > SHA256SUMS.txt )
else
  gh release download "${TAG}" --repo "${2:?"indica owner/repo"}" --dir "${WORK}" --pattern "*.jar" --pattern "SHA256SUMS.txt"
fi
( cd "${WORK}" && sha256sum -c SHA256SUMS.txt )
java -Djava.awt.headless=true -jar "${WORK}"/ember-boss-rush-*.jar --version
java -Djava.awt.headless=true -jar "${WORK}"/ember-boss-rush-*.jar --selftest
echo "ROLLBACK OK: la version ${TAG} fue verificada. Ejecutala con: java -jar ${WORK}/ember-boss-rush-*.jar"
