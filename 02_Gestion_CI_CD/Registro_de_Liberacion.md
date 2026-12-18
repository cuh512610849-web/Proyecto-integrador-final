# Acta y registro de liberación

| Campo | Valor |
|---|---|
| Producto | Ember: Boss Rush de Sombras |
| Versión | 1.0.0 |
| Etiqueta | `v1.0.0` |
| Commit de la liberación | PENDIENTE: completar con el hash al publicar |
| Run de CI/CD | PENDIENTE: URL del run en GitHub Actions |
| Artefactos | `ember-boss-rush-1.0.0.jar`, `SHA256SUMS.txt` |
| Suma SHA-256 del JAR local de referencia | `404f1d087d41660bc7465656bc38640c43fd5ad969208687fa4f0f230f704cf2` |
| Fecha de liberación | PENDIENTE: fecha de la release |

## Lista de verificación previa a liberar
| Verificación | Resultado | Evidencia |
|---|---|---|
| 75 pruebas automatizadas aprobadas | Cumple (ejecución local) | `local_01_ejecucion_exitosa.txt` |
| Compilación sin advertencias (`-Xlint:all -Werror`) | Cumple (local) | `build_sin_maven.sh` |
| Escaneo de secretos | Cumple (local) | `verificar_secretos.sh` |
| `--selftest` del JAR | Cumple (código 0) | Registro de calidad, CP-27 |
| Defectos críticos abiertos | 0 | Hoja *Defectos* |
| Fallo controlado bloquea la liberación | Demostrado localmente; **pendiente en GitHub** | `local_02_…` |
| Rollback verificado | Demostrado localmente; **pendiente con releases reales** | `local_04_…` |
| Casos manuales (CP-35, CP-36, CP-37) | **Pendientes** | Hoja *Resultados de pruebas* |

## Aceptación
Firmo que la versión cumple los criterios marcados «Cumple» y acepto los pendientes listados.
Nombre: ______________________ Fecha: ______________ Firma: ______________________
