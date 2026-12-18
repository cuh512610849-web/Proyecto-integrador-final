# Patrones de diseño, modularidad, acoplamiento, cohesión y refactorización
Todas las cifras de este documento salen de ejecuciones reales registradas en `refactorizacion/` (métricas con `03_Software/scripts/metricas.py` y resultados JUnit de antes y después).

## 1. Patrones implementados y justificados
| Patrón | Problema | Estructura | Ubicación en el código |
|---|---|---|---|
| **State** | La clase `Boss` mezclaba el movimiento y los ataques de la forma sombra y de la forma slime con condicionales | Interfaz `BossForm` con `SombraForm` y `SlimeForm`; `Boss` delega y cambia de forma | `boss/BossForm.java`, `SombraForm.java`, `SlimeForm.java`, `Boss.java` |
| **Strategy** | Los ataques (disparo dirigido, anillo, espiral, embestida, invocación, teletransporte) eran ramas de un `switch` | Interfaz `AttackPattern`; fábrica `AttackPatterns`; cada forma recibe su lista | `boss/AttackPattern.java`, `AttackPatterns.java` |
| **Factory Method** | `World` no debe conocer vida, radio, formas ni ataques de cada jefe | `BossCreator.create()` con 5 creadores concretos; `BossRoster` los ordena | `boss/BossCreator.java`, `BossCreators.java`, `BossRoster.java` |
| **Observer** | Guardar el perfil y mostrar mensajes sin acoplar `World` | `EventBus` + `GameListener` | `events/*`, `persistence/ProfileUpdater.java` |
| **DTO + Mapper** | Mostrar el perfil en el menú sin exponer la suma de integridad | `PlayerProfileDTO` (record) y `PlayerProfileMapper` | `dto/*` |

## 2. Análisis de acoplamiento y cohesión (3 componentes)
Métricas: Ce = clases del proyecto que usa; Ca = clases que la usan; I = Ce / (Ca + Ce) (inestabilidad); CC = complejidad ciclomática aproximada.

| Componente | LOC | CC | Ce | Ca | I | Responsabilidades | Dependencias | Cohesión | Oportunidades de mejora |
|---|---|---|---|---|---|---|---|---|---|
| `Boss` (después) | 108 | 22 | 6 | 12 | 0.33 | Vida, daño, cambio de forma, embestida | `BossContext`, `BossForm`, `Entity`, `FormKind`, `GameEvent`, `GameConfig` | Alta: solo coordina al jefe | Es estable (muchos dependen de él); mantener pequeña su interfaz |
| `World` | 244 | 58 | 14 | 5 | 0.74 | Máquina de estados de la partida, colisiones, golpes, puntaje, servicios para jefes | `Boss`, `Player`, `Projectile`, `Minion`, `EventBus`, `NameValidator`, … | Media: mezcla estados de partida y resolución de colisiones | Extraer `CollisionResolver` y `RunStateMachine` |
| `Renderer` | 346 | 84 | 10 | 3 | 0.77 | Fondo, jugador, jefes (sombra y slime), HUD, menú y overlays | `World`, `Boss`, `Player`, DTO, `SpriteFactory`, … | Baja: dibuja todo en una sola clase | Dividir en `BossPainter`, `HudPainter`, `MenuPainter` |

**Lectura.** `Boss` tiene inestabilidad baja (0.33) y alta cohesión: es el componente estable. `World` y `Renderer` son los candidatos a la próxima refactorización: son grandes (CC 58 y 84) y mezclan responsabilidades. Se documentan como deuda técnica conocida en `06_Mantenimiento`.

**Modularidad.** Las dependencias entre paquetes no tienen ciclos (diagrama de paquetes, extraído de los `import`), y se vigila con una prueba de arquitectura (`ArchitectureAndQualityTest`).

## 3. Refactorización significativa (CAM-01 y CAM-02)
**Estado inicial (versión 0.9, archivos en `refactorizacion/antes/`).** Una sola clase `Boss` de 217 líneas y complejidad 77 con tres niveles de `switch` anidados: uno para la configuración de cada jefe, otro para el comportamiento por forma y otro para elegir el ataque. Además `Boss` usaba directamente `World`, formando un ciclo de paquetes `game` ↔ `boss`.

**Problemas (olores de código).** *Long class*, *switch statements*, violación de OCP (agregar un jefe exige modificar cuatro bloques) y de DIP (el jefe depende de la clase concreta `World`).

**Estado final (archivos en `refactorizacion/despues/`).** State + Strategy + Factory Method + interfaz `BossContext`.

**Antes** (fragmento de `Boss.attack`):
```java
case 4: // Rey Informe
    if (sombra) {
        int k = n % 3;
        if (k == 0) { teleport(w); aimed(w, 3, 0.3, 90); } else if (k == 1) { spiral(w, 10, 75); } else { dash(w); }
    } else { /* ... otro bloque equivalente ... */ }
```
**Después** (`BossCreators.ReyInforme`):
```java
return new Boss(4, "Rey Informe", 70, 20, FormKind.SOMBRA, 0, 7,
    new SombraForm(1.0, List.of(teleportShot(3, 0.3, 90), spiral(10, 75), dash(150, 0.45))),
    new SlimeForm(1.4, List.of(radial(12, 70), summon(2), aimed(5, 0.5, 90))));
```

### Comparación medida
| Medida (clase `Boss`) | Antes | Después | Cambio |
|---|---|---|---|
| Líneas de código | 217 | 108 | −50.2 % |
| Complejidad ciclomática aprox. | 77 | 22 | −71.4 % |
| Dependencia de `World` | Sí (ciclo de paquetes) | No (`BossContext`) | Ciclo eliminado |
| Pasos para agregar un jefe | Editar 4 bloques `switch` | Crear 1 clase creadora y registrarla | Cumple OCP |
| Pruebas con contexto falso | No era posible | 8 pruebas (`AttackPatternsTest`) | Mejor testabilidad |

Costo reconocido: el código total del paquete `boss` aumentó (se pasó de 2 a 11 archivos) a cambio de menor complejidad por clase.

### Pruebas de regresión
- **Antes:** 62 pruebas, 62 aprobadas (`evidencias_pruebas/antes_consola.txt`, `antes_junit.xml`).
- **Después:** las mismas 62 pruebas, sin modificar sus aserciones de comportamiento, 62 aprobadas; más 13 pruebas nuevas (8 de estrategias aisladas y 5 de arquitectura y rendimiento): 75 en total (`despues_consola.txt`, `despues_junit.xml`).
- La comprobación automática de que **todas** las pruebas anteriores siguen aprobadas está en el caso CP-24 del XLSX.
- *Honestidad metodológica:* la prueba `rendersBothFormsOfEveryBoss` se reescribió durante el proceso (DEF-04) porque su condición era ambigua; el resto de las 62 pruebas no cambió.

## 4. Relación con los principios de diseño
| Principio | Aplicación |
|---|---|
| **SRP** (responsabilidad única) | Cada forma y cada ataque tiene una sola razón de cambio; `NameValidator` solo valida |
| **OCP** (abierto/cerrado) | Un jefe nuevo = una clase creadora; un ataque nuevo = una función en `AttackPatterns` |
| **LSP** (sustitución de Liskov) | `SombraForm` y `SlimeForm` son intercambiables detrás de `BossForm` |
| **ISP** (segregación de interfaces) | `BossContext` expone solo cinco operaciones que un jefe necesita |
| **DIP** (inversión de dependencias) | `boss` depende de la abstracción `BossContext`, no de `World`; `ProfileUpdater` depende de `ProfileRepository` |
| Alta cohesión / bajo acoplamiento | Paquetes sin ciclos; `core` es hoja; el dominio no conoce Swing |
| DRY y *Tell, don't ask* | Los ataques se construyen con parámetros en lugar de duplicar código |

## 5. Cómo reproducir las métricas
```bash
python3 03_Software/scripts/metricas.py 03_Software/src --csv metricas.csv
bash 03_Software/scripts/test_sin_maven.sh
```
