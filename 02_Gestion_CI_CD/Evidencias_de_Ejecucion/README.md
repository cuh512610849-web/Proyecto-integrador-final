# Evidencias de ejecución
## Ya incluidas (ejecutadas en el entorno de desarrollo, Ubuntu 24.04, OpenJDK 21)
| Archivo | Qué demuestra |
|---|---|
| `local_01_ejecucion_exitosa.txt` y `local_01_resultados_junit.xml` | 75 pruebas aprobadas, código de salida 0 |
| `local_02_ejecucion_fallida_controlada.txt` | Defecto intencional (daño de espada = 0): 3 pruebas fallan, código de salida 1 → bloquearía la liberación |
| `local_03_ejecucion_tras_correccion.txt` | Defecto corregido: 75 pruebas aprobadas |
| `local_04_rollback_controlado.txt` | Rollback de v1.0.0 a v0.9.0 con verificación SHA-256, `--version` y `--selftest` |

Son **evidencias locales**; no sustituyen las de GitHub Actions.

## Que debe generar el estudiante al publicar (checklist)
- [ ] Captura y enlace de una ejecución **exitosa** del pipeline (commit: ______).
- [ ] Rama `demo/fallo-controlado` (`bash 03_Software/scripts/demo_fallo_controlado.sh romper`): captura del run **fallido** y de que el job `release` no se ejecuta.
- [ ] Corrección (`... corregir`) y captura del run exitoso posterior.
- [ ] Release `v1.0.0` publicada con JAR y `SHA256SUMS.txt`; captura del job `operacion` en verde.
- [ ] Rollback con releases reales y captura de `ROLLBACK OK`.
- [ ] Al menos un pull request con revisión técnica (ver `docs/GUIA_PUBLICACION.md`).
Guardar las capturas en esta carpeta con el formato `ci_NN_descripcion.png` y completar la hoja *Automatización* del XLSX.
