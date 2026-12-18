#!/usr/bin/env bash
# Escaneo basico de secretos y datos personales en el repositorio (control de seguridad del pipeline).
set -uo pipefail
cd "$(dirname "$0")/../.."
PATTERN='(ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|AKIA[0-9A-Z]{16}|-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----|password\s*=\s*["'"'"'][^"'"'"']+["'"'"']|api[_-]?key\s*[:=]\s*["'"'"'][A-Za-z0-9]{16,})'
if grep -rIEn --exclude-dir=.git --exclude-dir=target --exclude-dir=build --exclude=verificar_secretos.sh --exclude=*.pdf --exclude=*.xlsx "${PATTERN}" . ; then
  echo "ERROR: posibles secretos encontrados"; exit 1
fi
echo "OK: no se encontraron secretos"
