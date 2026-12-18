#!/usr/bin/env bash
# Crea una rama con un defecto intencional para demostrar que el pipeline BLOQUEA la liberacion.
#   bash demo_fallo_controlado.sh romper   -> crea rama demo/fallo-controlado con el defecto y la sube
#   bash demo_fallo_controlado.sh corregir -> revierte el defecto en la misma rama y la sube
set -euo pipefail
cd "$(dirname "$0")/../.."
F=03_Software/src/com/bossrush/core/GameConfig.java
case "${1:-}" in
  romper)
    git checkout -b demo/fallo-controlado
    sed -i 's/SWORD_DAMAGE = 2.0;/SWORD_DAMAGE = 0.0;/' "${F}"
    git commit -am "test(demo): defecto intencional (dano de espada = 0) para probar el bloqueo del pipeline"
    git push -u origin demo/fallo-controlado ;;
  corregir)
    sed -i 's/SWORD_DAMAGE = 0.0;/SWORD_DAMAGE = 2.0;/' "${F}"
    git commit -am "fix(demo): restaurar el dano de espada a 2.0"
    git push ;;
  *) echo "Uso: $0 romper|corregir"; exit 2 ;;
esac
