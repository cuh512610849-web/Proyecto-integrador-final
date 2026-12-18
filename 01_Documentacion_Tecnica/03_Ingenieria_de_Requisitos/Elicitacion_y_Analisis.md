# Registro de elicitación y análisis de requisitos
Este registro documenta qué técnicas se usaron realmente. **No se fabricaron entrevistas ni encuestas**: donde se usan personas, son *simuladas* y se declaran como tales.

## 1. Fuentes y técnicas de elicitación
| ID | Técnica | Fuente / descripción | Resultado |
|---|---|---|---|
| DOC-01 | Análisis documental | Instrucciones y rúbrica de la actividad final (7 entregables, indicadores, CI/CD) | Requisitos de calidad, trazabilidad, reproducibilidad, selftest, seguridad de entradas |
| BRIEF-01 | Declaración del cliente (autor) | Solicitud inicial: juego boss rush pixel art; príncipe de cabello rojo anaranjado; sombras sin forma física que a veces se vuelven masas de slime; hasta 5 jefes | RF-03, RF-04, RF-06, RF-07, RF-12, RNF-04, RNF-09 |
| REF-01 | Análisis de referencias del género | Convenciones de *Cuphead* (Studio MDHR, 2017), *Titan Souls* (Acid Nerve, 2015) y *Furi* (The Game Bakers, 2016): jefes con fases, invulnerabilidad breve tras daño, esquiva, patrones legibles | RF-02, RF-03, RF-05, RF-08, RF-11, RF-13 |
| SIM-01..03 | Personas simuladas | PER-01 jugador casual, PER-02 jugador experimentado, PER-03 docente evaluador (construidas por el autor) | Priorización y criterios de aceptación |
| PRE-01 | Reutilización de trabajo previo | Patrones DTO y Factory Method practicados en actividades anteriores del curso | RF-10 (DTO de perfil) y RF-06 (Factory Method) |

**Pendiente opcional (para el estudiante):** aplicar el cuestionario del Anexo A a 3 o más compañeros reales y anexar sus respuestas; si se hace, registrar aquí fecha y resultados.

## 2. Necesidades identificadas
| Necesidad | Origen | Requisito |
|---|---|---|
| Empezar a jugar rápido | PER-01 | RF-01, RNF-04 |
| Que el nombre no rompa el juego ni el archivo de datos | DOC-01 | RF-02, RNF-05, RNF-06 |
| Jefes distintos entre sí y con reto creciente | PER-02, REF-01 | RF-06, RF-07 |
| Tener una forma de verificar el producto sin jugarlo | PER-03, DOC-01 | RF-14, RNF-08 |
| Entregar un producto reproducible | PER-03 | RNF-02, RNF-07, RNF-08 |

## 3. Análisis
### 3.1 Clasificación y priorización (MoSCoW)
- **Debe (Alta):** RF-01 a RF-08, RNF-02, RNF-03, RNF-05, RNF-08, RNF-10.
- **Debería (Media):** RF-09 a RF-13, RNF-01, RNF-04, RNF-06, RNF-07, RNF-09.
- **Podría (Baja):** RF-14.
- **No tendrá ahora:** sonido, gamepad, multijugador (ver alcance).

### 3.2 Dependencias
RF-01 → RF-02 (validar antes de comenzar) · RF-06 → RF-07 y RF-12 (los jefes usan formas y esbirros) · RF-09 → RF-10 (el puntaje alimenta el perfil) · RF-13 depende de RF-06 y RF-08 (muestra jefe y corazones) · RF-14 depende de RF-06 (el bot vence a los cinco jefes).

### 3.3 Conflictos y decisiones
| Conflicto | Decisión |
|---|---|
| Arte rico vs. tiempo y licencias (RNF-09 vs. alcance) | Arte generado por código: sprites por matrices de texto y formas procedurales |
| Base de datos vs. simplicidad (RF-10 vs. RNF-08) | CSV con integridad SHA-256; no se instala ningún motor |
| Dificultad vs. accesibilidad (RF-06 vs. RNF-04) | Invulnerabilidad de 1 s, curación entre jefes y parámetros centralizados para ajustar |

### 3.4 Restricciones y factibilidad
Ver *Visión y alcance*, secciones 5 y 6. Todo requisito se juzgó factible con Java 21 sin dependencias.

### 3.5 Reglas de negocio
| ID | Regla |
|---|---|
| RN-01 | puntaje = 1000 × jefes − 75 × golpes; con victoria suma 1500 + 2 × max(0, 900 − segundos); nunca negativo |
| RN-02 | Tras recibir daño Ember es invulnerable 1 s; durante la esquiva también |
| RN-03 | Al vencer a un jefe Ember recupera 2 corazones sin exceder 5 |
| RN-04 | Los jefes aparecen siempre en el mismo orden y con vida creciente |
| RN-05 | Los jefes 1 a 4 mutan una sola vez al cruzar su umbral de vida; el jefe 5 alterna cada 7 s |
| RN-06 | La forma sombra es intangible 0.5 s de cada ciclo de 3 s |
| RN-07 | Máximo 5 esbirros simultáneos |

## Anexo A. Cuestionario sugerido (no aplicado)
1) ¿Cuánta experiencia tienes con juegos de acción? 2) ¿Qué te parece una vida de 5 corazones? 3) ¿Preferirías ver los ataques del jefe antes de recibir daño? 4) ¿Qué tan legible es el arte de la sombra frente al slime? 5) ¿Qué agregarías primero: sonido o gamepad?
