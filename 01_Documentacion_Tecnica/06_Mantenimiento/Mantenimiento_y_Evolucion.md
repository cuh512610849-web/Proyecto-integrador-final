# Liberación, operación y mantenimiento

## 1. Identificación de la versión final
**Versión 1.0.0** (SemVer). Etiqueta Git: `v1.0.0`. Artefacto: `ember-boss-rush-1.0.0.jar` + `SHA256SUMS.txt`, publicados en la release de GitHub. Un JAR construido localmente con el mismo código está en `03_Software/dist/` para evaluación sin esperar al pipeline; el JAR **oficial** es el de la release.

## 2. Plan de instalación y despliegue
Ver `02_Gestion_CI_CD/Plan_de_Despliegue.pdf`. Resumen: instalar JRE 21, descargar el JAR de la release, verificar la suma SHA-256 y ejecutar `java -jar ember-boss-rush-1.0.0.jar`.

## 3. Reversión (rollback)
Ver `02_Gestion_CI_CD/Plan_de_Rollback.pdf` y el script `03_Software/scripts/rollback.sh`. Se demostró en entorno controlado local (v1.0.0 → v0.9.0, `local_04_rollback_controlado.txt`); la demostración con las releases reales de GitHub debe ejecutarla el estudiante.

## 4. Respaldo y recuperación
El único dato del usuario es `~/.bossrush/perfiles.csv` (o `BOSSRUSH_HOME`). **Respaldo:** copiar el archivo. **Recuperación:** restaurar la copia; las filas con suma inválida se ignoran, por lo que una restauración parcial no rompe el juego. Si el archivo se corrompe por completo, se puede borrar y el juego crea uno nuevo.

## 5. Registro de validación y aceptación
Criterios y resultados en la hoja *Aceptación* de `05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx`. Estado al cierre: 75 pruebas automatizadas aprobadas; 3 casos manuales pendientes (juego completo por una persona, Windows/macOS y verificación de la release en CI). La firma de aceptación está en `02_Gestion_CI_CD/Registro_de_Liberacion.pdf`.

## 6. Limitaciones y defectos conocidos
| ID | Descripción | Estado |
|---|---|---|
| LIM-01 | Sin sonido ni música | Fuera de alcance |
| LIM-02 | Un error de escritura del perfil no se muestra al jugador | Conocida; mejora propuesta |
| LIM-03 | Solo teclado (sin gamepad) | Fuera de alcance |
| LIM-04 | `Renderer` (CC 84) y `World` (CC 58) son clases grandes | Deuda técnica documentada |
| LIM-05 | Solo probado en Linux de forma automatizada | Riesgo R-02, caso CP-36 |
| DEF-05 | Balance de dificultad no validado con jugadores reales | Abierto |

## 7. Plan básico de mantenimiento
| Tipo | Actividad | Frecuencia / disparador |
|---|---|---|
| Correctivo | Crear issue `defecto`, reproducir con una prueba que falle, corregir, abrir PR | Al detectar un defecto |
| Preventivo | Ejecutar `metricas.py` y revisar clases con CC > 25; actualizar versión de JUnit y plugins | Cada release |
| Adaptativo | Probar con nuevas versiones LTS de Java | Cada 6 meses |
| Perfectivo | Ajustar parámetros de jefes en `BossCreators` tras sesiones de juego | Tras CP-35 |
| Versionado | SemVer: PATCH = correcciones, MINOR = jefes o funciones nuevas, MAJOR = cambios incompatibles del archivo de perfiles | Cada release |
**Cómo agregar un jefe:** crear una clase en `BossCreators`, registrarla en `BossRoster`, ajustar `BossRoster.size()` si aplica y agregar sus pruebas; actualizar arte en `Renderer` si requiere un estilo propio.

## 8. Propuestas de evolución futura
1. Sonido y música; 2. soporte de gamepad; 3. dividir `Renderer` y `World`; 4. tabla de récords con exportación; 5. modo difícil con jefes que combinan formas; 6. empaquetado nativo con `jpackage`; 7. pruebas visuales con imágenes de referencia.
