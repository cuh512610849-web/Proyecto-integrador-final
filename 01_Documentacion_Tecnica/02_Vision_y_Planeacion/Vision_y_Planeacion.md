# Visión, planeación y metodología
Complementa *Vision_y_Alcance.pdf* (problema, justificación, objetivos, partes interesadas, alcance y viabilidad), que se mantiene en `03_Ingenieria_de_Requisitos/` para no duplicar contenido.

## 1. Metodología seleccionada
**Scrum adaptado a un equipo de una persona** con iteraciones de una semana, tablero Kanban (GitHub Projects: *Backlog → En progreso → En revisión → Hecho*) y desarrollo guiado por pruebas en el dominio.

**Justificación.** Los requisitos eran claros pero el diseño de jefes necesitaba descubrirse jugando; las iteraciones cortas con una versión ejecutable al final de cada una reducen el riesgo. Un proceso en cascada completo habría ocultado temprano el problema de diseño que luego motivó la refactorización (CAM-01). Scrum se adapta quitando ceremonias grupales: planificación (selección del backlog), revisión (demostración con `--selftest` y capturas) y retrospectiva (registrada en cada iteración).

## 2. Evidencias de aplicación de la metodología
| Iteración | Objetivo | Entregable verificable | Retrospectiva |
|---|---|---|---|
| I1 | Núcleo del juego sin interfaz | `World`, `Player`, entradas y 20 pruebas del dominio | Separar simulación y Swing permitió probar rápido |
| I2 | Cinco jefes funcionando | Versión 0.9 con `Boss` único (217 LOC, CC 77); 62 pruebas verdes | Agregar un jefe exigía editar 4 `switch`: deuda técnica |
| I3 | Arte pixel, HUD y perfiles | `Renderer`, `SpriteFactory`, perfiles en CSV con SHA-256, capturas reales | Los jefes se veían pequeños → DEF-03 corregido |
| I4 | Refactorización y pruebas de arquitectura | State + Strategy + Factory Method, `BossContext`; 75 pruebas verdes | La inversión de dependencias eliminó el ciclo `game` ↔ `boss` |
| I5 | CI/CD y documentación | `ci-cd.yml`, scripts, SDD, SRS, manual, XLSX | Quedan evidencias que solo se generan al publicar en GitHub |

> Las evidencias de tablero (capturas de GitHub Projects, issues y pull requests) **se generan al publicar el repositorio**; la guía `docs/GUIA_PUBLICACION.md` explica cómo y `issues_iniciales.csv` trae los issues listos para crear.

## 3. Planeación y cronograma
Plan por semanas (la fecha real de cada actividad queda en el historial de commits e issues).
| Semana | Actividad | Requisitos / artefactos |
|---|---|---|
| 1 | Visión, requisitos, SRS; dominio y jugador | RF-01 a RF-05 |
| 2 | Jefes, formas y ataques | RF-06, RF-07, RF-12 |
| 3 | Renderizado, HUD, perfiles | RF-08 a RF-11, RF-13 |
| 4 | Refactorización, pruebas, CI/CD | CAM-01, CAM-02, RNF-03 |
| 5 | Documentación, manual, release v1.0.0 | RF-14, entregables |

Tablero de seguimiento: GitHub Projects con las columnas indicadas y los issues de `issues_iniciales.csv` (etiquetas `requisito`, `defecto`, `mejora`).

## 4. Tecnologías y justificación
| Tecnología | Uso | Justificación |
|---|---|---|
| Java 21 | Lenguaje | Tipado fuerte, `record`, `switch` con expresiones; conocido del curso |
| Swing / Java2D | Interfaz | Incluido en el JDK; sin dependencias externas (RNF-02) |
| JUnit 5 | Pruebas | Estándar de facto en Java; integra con Maven y CI |
| Maven 3 + JaCoCo | Construcción y cobertura | Ciclo de vida estándar; reporte de cobertura en CI |
| Scripts `.sh` con solo el JDK | Alternativa sin Maven | Reduce el riesgo R-04 |
| GitHub Actions + CodeQL | CI/CD y análisis estático | Gratuito en repositorios públicos |
| PlantUML | Diagramas | Fuente de texto versionable (`.puml`) |
| Python 3 (`metricas.py`) | Métricas | Sin dependencias; resultados reproducibles |
