# Plan de reversión de versión (rollback)

## 1. Cuándo revertir
Cuando el trabajo *operacion* falle tras publicar, se detecte un defecto crítico en la release o el JAR no supere `--selftest`.

## 2. Procedimiento
1. Identificar la última versión estable (por ejemplo `v0.9.0`) en *Releases*.
2. Ejecutar: `bash 03_Software/scripts/rollback.sh v0.9.0 usuario/repositorio` (requiere GitHub CLI autenticado). El script descarga el JAR y las sumas, **verifica SHA-256**, ejecuta `--version` y `--selftest` y solo entonces declara `ROLLBACK OK`.
3. Los usuarios vuelven a ejecutar el JAR anterior. Los perfiles son compatibles: las versiones 0.9.0 y 1.0.0 usan el mismo formato de `perfiles.csv`.
4. En GitHub: marcar la release defectuosa como *pre-release* o eliminarla, abrir un issue `defecto` con el run fallido y corregir en una rama `fix/*`.
5. Publicar una versión PATCH (`v1.0.1`) cuando el pipeline esté en verde.

> **Recomendación.** Respalde `perfiles.csv` antes de actualizar o revertir.

## 3. Evidencia de rollback
- **Entorno controlado local (ejecutado):** `02_Gestion_CI_CD/Evidencias_de_Ejecucion/local_04_rollback_controlado.txt` muestra la versión 1.0.0, el rollback a 0.9.0 con sumas verificadas, `--version` = 0.9.0 y `--selftest` correcto.
- **Con releases reales de GitHub (pendiente):** el estudiante debe ejecutar el procedimiento y anexar captura y enlace al run.
