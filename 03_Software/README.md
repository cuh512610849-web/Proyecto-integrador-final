# 03_Software

Código fuente (`src/`), pruebas (`tests/`), configuración (`config/`), notas de persistencia (`database/`) y scripts (`scripts/`).

```
src/com/bossrush/
  core/         configuración, validación, puntaje (sin dependencias)
  model/        Entity, Player, Projectile, Minion
  boss/         Boss, State (BossForm), Strategy (AttackPattern), Factory Method (BossCreator)
  game/         World (máquina de estados y simulación)
  events/       Observer (EventBus, EventLog)
  persistence/  repositorio CSV con SHA-256 por fila
  dto/          PlayerProfileDTO y mapper
  render/       pixel art y pantallas
  ui/           Swing, CLI (--version, --selftest, --demo-data, --screenshots)
tests/com/bossrush/   75 pruebas JUnit 5
```

## Construir y probar
- **Maven:** `mvn -B verify` (compila con `-Xlint:all -Werror`, prueba, mide cobertura JaCoCo y empaqueta).
- **Solo JDK 21:** `bash scripts/build_sin_maven.sh` y `bash scripts/test_sin_maven.sh`.
- **Ejecutar:** `bash scripts/run.sh` o `java -jar dist/ember-boss-rush-1.0.0.jar`.
- **Verificar sin ventana:** `java -jar dist/ember-boss-rush-1.0.0.jar --selftest`.

`dist/ember-boss-rush-1.0.0.jar` es un JAR construido con `build_sin_maven.sh` a partir de este código; el artefacto oficial es el de la release del repositorio.

## Scripts
| Script | Función |
|---|---|
| `build_sin_maven.sh` | Compila y empaqueta con el JDK |
| `test_sin_maven.sh` | Ejecuta JUnit con el lanzador de consola |
| `run.sh` | Ejecuta el juego |
| `crear_datos_demo.sh` | Perfiles ficticios válidos |
| `verificar_secretos.sh` | Escaneo de secretos (usado en CI) |
| `rollback.sh` | Reversión verificada a una versión anterior |
| `demo_fallo_controlado.sh` | Rama con defecto intencional para demostrar el bloqueo del pipeline |
| `metricas.py` | LOC, complejidad aproximada y acoplamiento |
| `crear_issues.py` | Crea en GitHub los issues de `docs/issues_iniciales.csv` (requiere `gh`) |
