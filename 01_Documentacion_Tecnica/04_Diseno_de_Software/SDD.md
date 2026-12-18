# Descripción del diseño de software (SDD)
Basado en IEEE 1016. Producto: Ember: Boss Rush de Sombras 1.0.0. Los diagramas están en `Diagramas_UML/`, `Arquitectura/`, `Modelos_de_Datos/` y `Prototipos/` (PNG/SVG y fuentes `.puml`).

## 1. Introducción
Este documento explica cómo está diseñado el sistema y cómo se implementan los requisitos del SRS. Cada diagrama incluye título, descripción, propósito y requisitos relacionados (sección 12).

## 2. Arquitectura general y estilo arquitectónico
**Estilo: arquitectura en capas con dominio independiente de la interfaz**, complementada con **eventos (Observer)** para desacoplar la persistencia.

![Arquitectura general](Arquitectura/01_arquitectura_general.png)

*Propósito:* mostrar las capas y el flujo de datos. *Requisitos:* RNF-03, RNF-09, RNF-10. La capa de presentación (`ui`, `render`) depende del dominio (`game`, `boss`, `model`, `core`); el dominio **no** importa Swing ni java.net (verificado por prueba, CP-25).

## 3. Decisiones arquitectónicas
| ID | Decisión | Alternativas | Justificación |
|---|---|---|---|
| ADR-01 | Capas con dominio puro | Todo en el panel Swing | Permite probar sin ventana y ejecutar `--selftest` en CI |
| ADR-02 | Simulación determinista con paso fijo 1/60 s y semilla | Tiempo real con `System.nanoTime` | Pruebas repetibles; RNF-01 medible |
| ADR-03 | Arte procedural y matrices de texto | Archivos PNG externos | Sin licencias, sin dependencias de recursos, estilo pixel consistente |
| ADR-04 | `BossContext` como interfaz hacia el mundo | Jefes usando `World` directamente | Elimina el ciclo de paquetes y permite probar ataques con un contexto falso |
| ADR-05 | Persistencia en CSV con SHA-256 por fila | SQLite o JSON | Volumen mínimo; sin motor de base de datos; integridad verificable |
| ADR-06 | Eventos (Observer) para efectos secundarios | Llamadas directas del mundo a persistencia y HUD | El mundo no conoce quién reacciona (guardar perfil, mostrar mensajes) |

## 4. Organización de módulos y componentes
![Componentes](Diagramas_UML/10_componentes.png)
![Paquetes](Diagramas_UML/12_paquetes.png)

| Paquete | Responsabilidad | Clases principales |
|---|---|---|
| `core` | Configuración, entradas, validación y puntaje (sin dependencias) | `GameConfig`, `InputState`, `NameValidator`, `ScoreCalculator`, `RunResult`, `FormKind` |
| `model` | Entidades circulares de la arena | `Entity`, `Player`, `Projectile`, `Minion` |
| `boss` | Jefes: formas (State), ataques (Strategy), creación (Factory Method) | `Boss`, `BossForm`, `SombraForm`, `SlimeForm`, `AttackPatterns`, `BossCreators`, `BossRoster`, `BossContext` |
| `game` | Máquina de estados de la partida y simulación | `World` |
| `events` | Observer | `EventBus`, `GameListener`, `EventLog`, `GameEvent` |
| `persistence` | Perfiles y repositorio | `PlayerProfile`, `ProfileRepository`, `FileProfileRepository`, `ProfileUpdater` |
| `dto` | Datos seguros hacia la interfaz | `PlayerProfileDTO`, `PlayerProfileMapper` |
| `render` | Pixel art y pantallas | `Renderer`, `SpriteFactory`, `PixelArt` |
| `ui` | Ventana, entrada, CLI | `GamePanel`, `Main`, `SelfTest`, `Screenshots`, `DemoData` |

## 5. Responsabilidades e interfaces
- `BossContext` (implementada por `World`): `target()`, `random()`, `spawnProjectile()`, `spawnMinion()`, `announce()`.
- `BossForm`: `kind()`, `enter()`, `update()`, `radiusScale()`, `attackInterval()`, `nextPattern()`.
- `AttackPattern`: `execute(boss, ctx)`.
- `BossCreator`: `create()`.
- `ProfileRepository`: `find(name)`, `save(profile)`.
- `GameListener`: `onEvent(event, data)`.

![Clases de boss](Diagramas_UML/02_clases_boss.png)
![Clases del núcleo](Diagramas_UML/03_clases_nucleo.png)

## 6. Dependencias y comunicación entre componentes
Las dependencias de paquetes se extrajeron automáticamente de los `import` y **no tienen ciclos** (diagrama de paquetes). La comunicación es: llamadas directas dentro del dominio, la interfaz `BossContext` de los jefes hacia el mundo y eventos del mundo hacia observadores.

![Secuencia: golpe de espada](Diagramas_UML/05_secuencia_golpe_espada.png)
![Secuencia: turno de un jefe](Diagramas_UML/06_secuencia_turno_jefe.png)
![Comunicación: fin de partida](Diagramas_UML/07_comunicacion_fin_partida.png)

**Comportamiento.**
![Actividades](Diagramas_UML/04_actividades_combate.png)
![Estados del jefe](Diagramas_UML/08_estados_jefe.png)
![Estados de la partida](Diagramas_UML/09_estados_partida.png)

## 7. Diseño de datos y persistencia
No se usa un motor de base de datos (ADR-05). El único dato persistente es el perfil del jugador en `perfiles.csv`.

![ER](Modelos_de_Datos/01_er_conceptual_y_logico.png)
![Modelo físico](Modelos_de_Datos/02_modelo_fisico_csv.png)

**Diccionario de datos**
| Campo | Tipo | Restricción | Descripción |
|---|---|---|---|
| nombre | texto(12) | 3–12 caracteres de lista blanca; único sin distinguir mayúsculas | Alias del jugador |
| partidas | entero | ≥ 0 | Partidas terminadas |
| victorias | entero | ≥ 0 y ≤ partidas | Victorias |
| mejor_puntaje | entero | ≥ 0 | Mejor puntaje |
| mejor_tiempo | decimal(8,2) | 0 = sin victoria | Mejor tiempo de victoria en segundos |
| integridad | hex(64) | SHA-256(sal + campos) | Detecta alteraciones; no sale de la capa de persistencia |

Por qué no hay scripts SQL: ver `03_Software/database/README.md`.

## 8. Diseño de interfaces de usuario
Lienzo interno de 320×180 px escalado ×3 con vecino más cercano (RNF-09). Pantallas: menú con nombre, combate con HUD, pausa, fin de partida. Paleta limitada y contraste alto; Ember (cabello naranja rojizo, corona, abrigo azul real, capa roja) contrasta con el fondo violeta oscuro.

| Prototipo de baja fidelidad | |
|---|---|
| ![Menú](Prototipos/01_prototipo_menu.png) | ![HUD](Prototipos/02_prototipo_hud_combate.png) |
| ![Fin](Prototipos/03_prototipo_fin_partida.png) | Implementación final: `04_Manual_de_Usuario/capturas/` |

## 9. Diseño de seguridad
| Amenaza | Control | Verificación |
|---|---|---|
| Entradas maliciosas en el nombre (`;`, rutas, HTML) | Lista blanca y longitud 3–12 (`NameValidator`) | CP-02, CP-34 |
| Alteración manual de `perfiles.csv` | SHA-256 por fila; filas inválidas se descartan | CP-21 |
| Exposición de datos internos | DTO sin campo de integridad | CP-32 |
| Escritura fuera del directorio de datos | El nombre validado nunca contiene separadores de ruta; el directorio es fijo | CP-02, CP-33 |
| Secretos en el repositorio | `verificar_secretos.sh` en CI y `.gitignore` | Ejecución local y CI |
| Dependencias vulnerables | Sin dependencias en ejecución; `dependency-review` y CodeQL en CI | Pipeline |
| Fuga de privacidad | Sin red, sin datos personales (solo alias) | CP-25 |

Límite reconocido: la suma SHA-256 con sal fija detecta ediciones accidentales o ingenuas, **no** protege contra un atacante que lea el código y recalcule la suma.

## 10. Patrones de diseño implementados
| Patrón | Problema que resuelve | Estructura | Ubicación |
|---|---|---|---|
| State | Un jefe cambia de comportamiento y apariencia según su forma | `BossForm` ← `SombraForm`, `SlimeForm` | `boss/BossForm.java`, `SombraForm.java`, `SlimeForm.java`, `Boss.java` |
| Strategy | Cada forma ejecuta ataques intercambiables | `AttackPattern` + `AttackPatterns` | `boss/AttackPattern.java`, `AttackPatterns.java` |
| Factory Method | Crear los cinco jefes sin que `World` conozca sus datos | `BossCreator` ← cinco creadores | `boss/BossCreator.java`, `BossCreators.java`, `BossRoster.java` |
| Observer | Reaccionar a eventos sin acoplar el mundo | `EventBus`, `GameListener` | `events/*`, `persistence/ProfileUpdater.java` |
| DTO + Mapper | Mostrar el perfil sin exponer datos internos | `PlayerProfileDTO`, `PlayerProfileMapper` | `dto/*` |
| Repository | Aislar el almacenamiento | `ProfileRepository` | `persistence/*` |
Análisis detallado y refactorización: `05_Patrones_y_Calidad_Interna/`.

## 11. Infraestructura y entorno de despliegue
![Despliegue](Diagramas_UML/11_despliegue.png)

Ejecución: JRE 21 en el equipo del jugador. Construcción y publicación: GitHub Actions (`ubuntu-latest`, JDK 21). Artefacto: `ember-boss-rush-1.0.0.jar` con `SHA256SUMS.txt` en la release. Flujo CI/CD: `02_Gestion_CI_CD/Diagrama_CI_CD.pdf`.

## 12. Trazabilidad requisitos–diseño y diagramas
| Diagrama | Propósito | Requisitos |
|---|---|---|
| 01 Casos de uso | Actores, funciones y límites | RF-01 a RF-11 |
| 02 Clases (boss) | Patrones State, Strategy, Factory Method | RF-06, RF-07, RF-12, RNF-03 |
| 03 Clases (núcleo) | Mundo, entidades, eventos, persistencia | RF-04, RF-08, RF-10 |
| 04 Actividades | Ciclo de una partida | RF-01, RF-06, RF-08, RF-09 |
| 05 Secuencia | Golpe de espada | RF-04 |
| 06 Secuencia | Turno de un jefe | RF-06, RF-07 |
| 07 Comunicación | Fin de partida y guardado | RF-09, RF-10 |
| 08 Estados del jefe | Formas y mutación | RF-07 |
| 09 Estados de la partida | Flujo del juego | RF-01, RF-08, RF-11 |
| 10 Componentes / 12 Paquetes | Módulos y dependencias | RNF-03 |
| 11 Despliegue | Nodos y artefactos | RNF-02, RNF-08 |
| ER y modelo físico | Persistencia | RF-10, RNF-06 |
**Exclusiones justificadas:** no se genera diagrama de objetos ni de tiempos porque no aportarían información que no esté ya en los de secuencia y estados.
