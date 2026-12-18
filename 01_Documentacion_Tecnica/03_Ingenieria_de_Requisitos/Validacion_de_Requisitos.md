# Registro de validación de requisitos
**Declaración.** La validación se realizó con **usuarios simulados** (PER-01 a PER-03, definidos por el autor) y revisión asistida por IA; no se presentan como opiniones de personas reales.

## Sesión de revisión RV-01
| # | Observación | Origen | Corrección o acuerdo | Estado |
|---|---|---|---|---|
| 1 | Los requisitos de rendimiento y seguridad eran ambiguos | Revisión del SRS (criterio de la actividad: evitar «rápido» o «seguro») | Se reescribieron con umbrales verificables (RNF-01: 10 s; RNF-05: lista blanca; RNF-06: SHA-256) | Corregido |
| 2 | Faltaba definir qué ocurre con nombres con símbolos | PER-03 | Se agregó RF-02 con lista blanca y 9 casos de prueba inválidos | Corregido |
| 3 | No estaba claro si la sombra podía ser golpeada siempre | PER-02 | Se acordó intangibilidad de 0.5 s por ciclo de 3 s (RN-06) y se documentó en RF-07 | Acordado |
| 4 | El jugador casual necesita recuperarse entre jefes | PER-01 | Curación de 2 corazones al vencer a un jefe (RN-03) | Acordado |
| 5 | ¿Se puede verificar el juego sin jugarlo? | PER-03 | Se agregó RF-14 (`--selftest`) | Acordado |
| 6 | La dificultad no se puede validar solo con simulación | PER-02 | Se agregó el caso manual CP-35 y el defecto abierto DEF-05 | Pendiente de ejecución humana |

## Resultado
Los 24 requisitos quedaron con criterio de aceptación verificable. Queda pendiente la validación con jugadores reales (CP-35).
