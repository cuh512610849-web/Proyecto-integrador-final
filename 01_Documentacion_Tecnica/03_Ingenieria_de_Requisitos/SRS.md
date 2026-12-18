# Especificación de requisitos de software (SRS)
Basado en la estructura de ISO/IEC/IEEE 29148. **Producto:** Ember: Boss Rush de Sombras 1.0.0.

## 1. Introducción
**Propósito.** Especificar de forma verificable lo que debe hacer el juego. **Alcance.** Ver *Visión y alcance*. **Definiciones.** *Jefe*: enemigo principal; *forma*: apariencia y comportamiento del jefe (sombra o slime); *esbirro*: slime menor invocado; *arena*: zona de combate; *selftest*: simulación completa sin ventana.

## 2. Descripción general
Juego de escritorio autónomo (un solo JAR). Entrada por teclado. Persistencia local en un archivo CSV. Sin red. Usuarios: jugadores (ver visión).

## 3. Interfaces externas
- **Usuario:** ventana Swing de 960×540 con lienzo interno 320×180; controles: flechas o WASD mover, J o Z atacar, K, X o espacio esquivar, P o Esc pausa, ENTER confirmar.
- **Archivos:** `~/.bossrush/perfiles.csv` (o `BOSSRUSH_HOME`).
- **Línea de comandos:** `--version`, `--selftest`, `--demo-data <dir>`, `--screenshots <dir>`.

## 4. Requisitos funcionales
Cada requisito tiene identificador, descripción, origen, prioridad, criterio de aceptación y estado de implementación (el XLSX `Registro_de_Calidad.xlsx` es la fuente viva).

| ID | Descripción | Origen | Prioridad | Criterio de aceptación | Estado |
|---|---|---|---|---|---|
| RF-01 | El sistema muestra un menu principal con campo de nombre y comienza la partida con ENTER. | DOC-01, BRIEF-01 | Alta | Dado el menu con un nombre valido, al pulsar ENTER el estado de la partida pasa a INTRO y luego a FIGHT en 2 s. | Implementado |
| RF-02 | El sistema valida el nombre (3 a 12 caracteres: letras, numeros y espacios internos) y muestra un mensaje de error si es invalido. | DOC-01, REF-01 | Alta | Los 7 nombres invalidos de prueba (vacio, 2 o 13 caracteres, espacios en los bordes, ';', '../x', '&lt;script&gt;') no inician la partida y muestran un mensaje. | Implementado |
| RF-03 | Ember se mueve en 8 direcciones a 72 px/s sin salir de la arena. | BRIEF-01, REF-01 | Alta | Tras 1 s con la tecla derecha avanza 72 px (+-0.5); en diagonal la rapidez sigue siendo 72 px/s; nunca cruza los limites de la arena. | Implementado |
| RF-04 | Ember ataca con espada (enfriamiento 0.32 s): daña 2 puntos al jefe y a los esbirros y desvia proyectiles dentro del arco. | BRIEF-01, REF-01 | Alta | Un golpe en rango resta 2 de vida al jefe vulnerable, publica BOSS_HIT y elimina los proyectiles del arco; no se puede encadenar golpes dentro del enfriamiento. | Implementado |
| RF-05 | Ember esquiva (dash 0.16 s, enfriamiento 0.7 s) y es invulnerable mientras esquiva. | REF-01 | Alta | Durante el dash takeDamage devuelve falso; durante el enfriamiento no se puede esquivar de nuevo. | Implementado |
| RF-06 | El juego presenta cinco jefes en orden, con vida creciente y ataques propios; al vencer a uno aparece el siguiente. | BRIEF-01, DOC-01 | Alta | Existen 5 jefes con nombre distinto y vida 24&lt;32&lt;40&lt;48&lt;70; cada uno ataca en menos de 12 s; derrotar al quinto termina en victoria. | Implementado |
| RF-07 | Cada jefe tiene dos formas, sombra sin forma fisica y masa de slime, que cambian su apariencia y comportamiento (por vida o por temporizador en el jefe final). | BRIEF-01 | Alta | Los jefes 1 a 4 mutan una sola vez al cruzar su umbral de vida; el jefe 5 alterna cada 7 s; la sombra se vuelve intangible 0.5 s cada 3 s; ambas formas se dibujan distintas. | Implementado |
| RF-08 | Ember tiene 5 corazones, invulnerabilidad de 1 s tras recibir dano, recupera 2 al vencer un jefe y pierde al llegar a 0. | REF-01 | Alta | Un impacto resta 1 corazon y activa 1 s de invulnerabilidad; vencer un jefe cura 2 sin pasar de 5; con 0 corazones la partida termina en GAME_OVER. | Implementado |
| RF-09 | Al terminar la partida se calcula y muestra el puntaje, los jefes derrotados y los golpes recibidos. | DOC-01 | Media | puntaje = 1000 x jefes - 75 x golpes (+1500 + 2 x (900 - segundos) si hay victoria), nunca negativo; la pantalla final lo muestra. | Implementado |
| RF-10 | El sistema guarda el perfil del jugador (partidas, victorias, mejor puntaje, mejor tiempo) y lo muestra en el menu. | DOC-01 | Media | Tras terminar una partida el perfil se actualiza conservando el mejor puntaje; al reabrir el juego y escribir el mismo nombre el menu muestra sus estadisticas. | Implementado |
| RF-11 | La partida puede pausarse y reanudarse con la tecla P. | REF-01 | Media | En pausa el reloj de la partida no avanza; al pulsar P de nuevo se reanuda. | Implementado |
| RF-12 | Los jefes pueden invocar slimes menores (maximo 5 a la vez) que persiguen a Ember y mueren con la espada. | BRIEF-01 | Media | Nunca existen mas de 5 esbirros; un esbirro con 2 de vida muere con un golpe de espada. | Implementado |
| RF-13 | El HUD muestra corazones, nombre y barra de vida del jefe, numero de jefe, tiempo y el ultimo evento. | REF-01 | Media | Todos los estados de la partida se dibujan sin error y con mas de 8 colores distintos; las capturas del manual muestran el HUD. | Implementado |
| RF-14 | El JAR ofrece modos sin ventana --version y --selftest (simulacion completa con un bot) para verificar la operacion. | DOC-01 | Baja | --selftest devuelve codigo de salida 0 e imprime victoria=true y jefes=5. | Implementado |


## 5. Requisitos no funcionales (medibles)
| ID | Descripción (medible) | Origen | Prioridad | Criterio de verificación | Estado |
|---|---|---|---|---|---|
| RNF-01 | Rendimiento: la simulacion completa de una partida contra los 5 jefes se ejecuta sin ventana en menos de 10 s. | DOC-01 | Media | Prueba automatizada con medicion de tiempo &lt; 10 s (CP-26). | Verificado |
| RNF-02 | Portabilidad: el juego se ejecuta con solo JRE 21, sin bibliotecas de terceros en tiempo de ejecucion, en Windows, macOS y Linux. | DOC-01 | Alta | JAR sin dependencias; selftest correcto en Windows, macOS y Linux (CP-36). | Parcial: verificado en Linux |
| RNF-03 | Mantenibilidad: el paquete boss no depende de game, render ni ui, y ninguna clase del paquete boss supera complejidad ciclomatica aproximada de 25. | DOC-01 | Alta | Prueba de arquitectura (CP-25) y script metricas.py (Boss = 22). | Verificado |
| RNF-04 | Usabilidad: iniciar una partida requiere como maximo dos interacciones (escribir el nombre y pulsar ENTER) y los controles usan solo el teclado. | BRIEF-01 | Media | Prueba funcional CP-04: nombre + ENTER lleva a la partida. | Verificado |
| RNF-05 | Seguridad de entrada: el nombre solo admite una lista blanca de caracteres (letras, numeros, espacio) y longitud 3 a 12. | DOC-01 | Alta | 9 entradas invalidas rechazadas (CP-02); el nombre no puede inyectar ';' ni rutas. | Verificado |
| RNF-06 | Integridad: cada fila de perfiles.csv lleva una suma SHA-256; las filas alteradas se descartan al leer. | DOC-01 | Media | Prueba de manipulacion (CP-21): la fila con puntaje alterado no se carga. | Verificado |
| RNF-07 | Calidad de compilacion: 0 advertencias con javac -Xlint:all -Werror. | DOC-01 | Media | La construccion (script y Maven) termina con exito (CP-27 y build). | Verificado |
| RNF-08 | Reproducibilidad: el JAR se construye desde cero con un solo comando y supera el selftest. | DOC-01 | Alta | bash scripts/build_sin_maven.sh y --selftest con codigo 0 (CP-27). | Verificado |
| RNF-09 | Presentacion: lienzo interno de 320x180 px escalado x3 (960x540) con vecino mas cercano, estilo pixel art. | BRIEF-01 | Media | Prueba de configuracion (CP-25) y capturas de 960x540 en el manual. | Verificado |
| RNF-10 | Privacidad: el juego no usa red ni guarda datos personales; solo un alias. | DOC-01 | Alta | Prueba de arquitectura: ningun paquete de logica importa java.net (CP-25). | Verificado |


## 6. Restricciones
Java 21 · sin dependencias de terceros en ejecución · solo herramientas libres · repositorio público · arte generado por código · proyecto individual.

## 7. Reglas de negocio
RN-01 a RN-07 (ver *Elicitación y análisis*, sección 3.5).

## 8. Trazabilidad
La matriz completa (requisito → diseño → componente → implementación → pruebas) está en la hoja *Trazabilidad* de `05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx`. Cobertura de trazabilidad: 100 % (24 de 24 requisitos).

## 9. Control de cambios de requisitos
Versión 1.0 (línea base de la versión 1.0.0). Los cambios posteriores se registran en `02_Gestion_CI_CD/Registro_de_Cambios` y como issues con etiqueta `requisito`.
