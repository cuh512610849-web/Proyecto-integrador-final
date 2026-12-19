# Ember: Boss Rush de Sombras

Juego de acción 2D en pixel art hecho en Java 21 (sin dependencias de terceros). Un príncipe de cabello rojo anaranjado enfrenta cinco jefes que son sombras sin forma física y que mutan en masas de slime. Es el proyecto integrador final de **Ingeniería de Software**.

- **Versión:** 1.0.0 (etiqueta `v1.0.0`)
- **Autor:** _(nombre del estudiante)_
- **Repositorio:** https://github.com/cuh512610849-web/Proyecto-integrador-final

## Requisitos
- JDK/JRE **21** o superior
- Pantalla de al menos 960×540 px y teclado
- Para construir: Maven 3.9+ (o solo el JDK con los scripts incluidos)

## Instalación y ejecución

### Opción A: usar el JAR de la release (usuario final)
1. Descarga `ember-boss-rush-1.0.0.jar` y `SHA256SUMS.txt` desde la página **Releases** del repositorio.
2. Verifica la integridad: `sha256sum -c SHA256SUMS.txt` (Linux/macOS) o `Get-FileHash ember-boss-rush-1.0.0.jar` (PowerShell).
3. Ejecuta: `java -jar ember-boss-rush-1.0.0.jar`
4. Comprueba: `java -jar ember-boss-rush-1.0.0.jar --version` y `--selftest` (debe imprimir `victoria=true jefes=5`).

### Opción B: construir desde el código
```bash
git clone https://github.com/cuh512610849-web/Proyecto-integrador-final.git
cd Proyecto-integrador-final
mvn -B -f 03_Software/pom.xml verify        # compila, prueba, mide cobertura y empaqueta
java -jar 03_Software/target/ember-boss-rush-1.0.0.jar
```
Solo con el JDK: `bash 03_Software/scripts/build_sin_maven.sh` y `bash 03_Software/scripts/run.sh`.

## Configuración
Variable opcional `BOSSRUSH_HOME`: carpeta donde se guardan los perfiles. Ejemplo en [`03_Software/config/ejemplo.env`](03_Software/config/ejemplo.env). Perfiles ficticios para pruebas: `bash 03_Software/scripts/crear_datos_demo.sh`.

## Controles
| Acción | Teclas |
|---|---|
| Mover | Flechas o W A S D |
| Espada | J o Z |
| Esquivar | K, X o Espacio |
| Pausar | P o Esc |
| Confirmar | ENTER |

## Pruebas
- Con Maven: `mvn -B -f 03_Software/pom.xml verify` (75 pruebas JUnit 5, `-Xlint:all -Werror`, cobertura JaCoCo).
- Solo con el JDK: `bash 03_Software/scripts/test_sin_maven.sh` (requiere `junit-platform-console-standalone`).
- Verificación sin ventana: `java -jar ember-boss-rush-1.0.0.jar --selftest`.

## CI/CD
El workflow [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml) se ejecuta en cada push y pull request, y ofrece:
`build-test` (escaneo de secretos, `mvn verify`, selftest) → `codeql` (análisis estático) → `release` (al crear una etiqueta `v*`: publica JAR y `SHA256SUMS.txt`) → `operacion` (descarga lo publicado y verifica SHA-256, `--version` y `--selftest`). `dependency-review` corre solo en pull requests.
Diagrama, planes, registros y evidencias: [`02_Gestion_CI_CD/`](02_Gestion_CI_CD/).

## Índice de entregables
| # | Entregable | Ubicación |
|---|---|---|
| 1 | Documentación técnica | [`01_Documentacion_Tecnica/`](01_Documentacion_Tecnica/) — [Documento integrador](01_Documentacion_Tecnica/01_Documento_Integrador.pdf) |
| 1.1 | Visión y planeación | [Visión y planeación](01_Documentacion_Tecnica/02_Vision_y_Planeacion/Vision_y_Planeacion.pdf), [Visión y alcance](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/Vision_y_Alcance.pdf) |
| 1.2 | Ingeniería de requisitos | [`03_Ingenieria_de_Requisitos/`](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/) (Elicitación, SRS, Casos de uso, Backlog, Validación); trazabilidad en el [Registro de calidad](05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) |
| 1.3 / 1.4 | SDD, UML y modelos | [SDD](01_Documentacion_Tecnica/04_Diseno_de_Software/SDD.pdf), [Diagramas UML](01_Documentacion_Tecnica/04_Diseno_de_Software/Diagramas_UML/), [Arquitectura](01_Documentacion_Tecnica/04_Diseno_de_Software/Arquitectura/), [Modelos de datos](01_Documentacion_Tecnica/04_Diseno_de_Software/Modelos_de_Datos/), [Prototipos](01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/) |
| 1.5 | Patrones, acoplamiento, cohesión y refactorización | [Patrones y calidad interna](01_Documentacion_Tecnica/05_Patrones_y_Calidad_Interna/Patrones_y_Calidad_Interna.pdf) |
| 1.6 | Liberación, operación y mantenimiento | [Mantenimiento y evolución](01_Documentacion_Tecnica/06_Mantenimiento/Mantenimiento_y_Evolucion.pdf), [Plan de despliegue](02_Gestion_CI_CD/Plan_de_Despliegue.pdf), [Plan de rollback](02_Gestion_CI_CD/Plan_de_Rollback.pdf), [Registro de liberación](02_Gestion_CI_CD/Registro_de_Liberacion.pdf) |
| 2 | Repositorio y CI/CD | [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml), [`02_Gestion_CI_CD/`](02_Gestion_CI_CD/), [Registro de cambios](02_Gestion_CI_CD/Registro_de_Cambios/Registro_de_Cambios.pdf), [Evidencias de ejecución](02_Gestion_CI_CD/Evidencias_de_Ejecucion/) |
| 3 | Producto de software | [`03_Software/`](03_Software/) (código, pruebas, configuración, scripts, JAR) |
| 4 | Manual de usuario | [Manual de usuario (PDF)](04_Manual_de_Usuario/Manual_de_Usuario.pdf) |
| 5 | Registro de pruebas, trazabilidad y calidad | [Registro_de_Calidad.xlsx](05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx), [evidencias](05_Pruebas_y_Calidad/Evidencias/) |
| 6 | Video demostrativo | [`06_Video_Demostrativo/`](06_Video_Demostrativo/) |
| 7 | Informe de colaboración técnica | [`07_Colaboracion_Tecnica/`](07_Colaboracion_Tecnica/) |

## Estructura
```
.github/workflows/ci-cd.yml   pipeline de CI/CD
01_Documentacion_Tecnica/     documentos, diagramas y modelos
02_Gestion_CI_CD/             diagrama, planes, registros y evidencias del pipeline
03_Software/                  src/, tests/, config/, database/, scripts/, pom.xml
04_Manual_de_Usuario/         manual y capturas
05_Pruebas_y_Calidad/         registro de calidad y evidencias
06_Video_Demostrativo/        video de 3 min
07_Colaboracion_Tecnica/      informe y evidencias de colaboración
docs/                         guías y checklist de entrega
```

## Uso de inteligencia artificial
Se usó Claude (Anthropic) como apoyo para propuesta de arquitectura, código, pruebas, diagramas, scripts, pipeline y borradores de documentación. El autor revisó, ejecutó y verificó los resultados. Detalle en el [Documento integrador](01_Documentacion_Tecnica/01_Documento_Integrador.pdf).

## Licencia
Ver [LICENSE](LICENSE).
