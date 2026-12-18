# Catálogo de historias de usuario y especificaciones de casos de uso

## 1. Historias de usuario
| ID | Requisito | Historia de usuario | Criterio de aceptación (resumen) |
|---|---|---|---|
| HU-01 | RF-01 | Como jugador quiero escribir mi nombre y pulsar ENTER para empezar a jugar de inmediato. | Dado el menu con un nombre valido, al pulsar ENTER el estado de la partida pasa a INTRO y luego a FIGHT en 2 s. |
| HU-02 | RF-02 | Como jugador quiero que el juego me avise si mi nombre no es válido para corregirlo sin perder tiempo. | Los 7 nombres invalidos de prueba (vacio, 2 o 13 caracteres, espacios en los bordes, ';', '../x', '&lt;script&gt;') no inician la partida y muestran un mensaje. |
| HU-03 | RF-03 | Como jugador quiero mover a Ember en todas direcciones para esquivar ataques sin salir de la arena. | Tras 1 s con la tecla derecha avanza 72 px (+-0.5); en diagonal la rapidez sigue siendo 72 px/s; nunca cruza los limites de la arena. |
| HU-04 | RF-04 | Como jugador quiero atacar con la espada para dañar al jefe y desviar proyectiles. | Un golpe en rango resta 2 de vida al jefe vulnerable, publica BOSS_HIT y elimina los proyectiles del arco; no se puede encadenar golpes dentro del enfriamiento. |
| HU-05 | RF-05 | Como jugador quiero esquivar con un impulso invulnerable para escapar de ataques peligrosos. | Durante el dash takeDamage devuelve falso; durante el enfriamiento no se puede esquivar de nuevo. |
| HU-06 | RF-06 | Como jugador quiero enfrentar cinco jefes distintos y cada vez más difíciles para sentir progresión. | Existen 5 jefes con nombre distinto y vida 24&lt;32&lt;40&lt;48&lt;70; cada uno ataca en menos de 12 s; derrotar al quinto termina en victoria. |
| HU-07 | RF-07 | Como jugador quiero que las sombras muten en masas de slime para que cada combate cambie a mitad de pelea. | Los jefes 1 a 4 mutan una sola vez al cruzar su umbral de vida; el jefe 5 alterna cada 7 s; la sombra se vuelve intangible 0.5 s cada 3 s; ambas formas se dibujan distintas. |
| HU-08 | RF-08 | Como jugador quiero tener corazones, un respiro tras recibir daño y curarme entre jefes para que el reto sea justo. | Un impacto resta 1 corazon y activa 1 s de invulnerabilidad; vencer un jefe cura 2 sin pasar de 5; con 0 corazones la partida termina en GAME_OVER. |
| HU-09 | RF-09 | Como jugador quiero ver mi puntaje al terminar para compararme con mis intentos anteriores. | puntaje = 1000 x jefes - 75 x golpes (+1500 + 2 x (900 - segundos) si hay victoria), nunca negativo; la pantalla final lo muestra. |
| HU-10 | RF-10 | Como jugador quiero que mis estadísticas se guarden para verlas la próxima vez. | Tras terminar una partida el perfil se actualiza conservando el mejor puntaje; al reabrir el juego y escribir el mismo nombre el menu muestra sus estadisticas. |
| HU-11 | RF-11 | Como jugador quiero pausar la partida para atender una interrupción. | En pausa el reloj de la partida no avanza; al pulsar P de nuevo se reanuda. |
| HU-12 | RF-12 | Como jugador quiero que los jefes invoquen slimes pequeños que pueda eliminar para variar el combate. | Nunca existen mas de 5 esbirros; un esbirro con 2 de vida muere con un golpe de espada. |
| HU-13 | RF-13 | Como jugador quiero ver mis corazones y la vida del jefe para decidir cuándo arriesgarme. | Todos los estados de la partida se dibujan sin error y con mas de 8 colores distintos; las capturas del manual muestran el HUD. |
| HU-14 | RF-14 | Como evaluador quiero ejecutar una verificación automática sin ventana para comprobar el producto sin jugarlo. | --selftest devuelve codigo de salida 0 e imprime victoria=true y jefes=5. |


## 2. Especificaciones de casos de uso
Diagrama: `04_Diseno_de_Software/Diagramas_UML/01_casos_de_uso.png`.

### UC-01 Ingresar nombre y comenzar partida
| Campo | Contenido |
|---|---|
| Actores | Jugador |
| Precondiciones | El juego esta abierto en el menu |
| Flujo principal | 1. El jugador escribe su nombre. 2. Pulsa ENTER. 3. El sistema valida el nombre (UC-02). 4. El sistema crea la partida y presenta al jefe 1. |
| Flujos alternativos | 3a. Nombre invalido: se muestra el mensaje y se permanece en el menu. |
| Poscondiciones | Partida iniciada en estado INTRO |


### UC-02 Validar nombre
| Campo | Contenido |
|---|---|
| Actores | Sistema |
| Precondiciones | Hay texto en el campo de nombre |
| Flujo principal | 1. Comprobar longitud 3 a 12. 2. Comprobar lista blanca de caracteres. 3. Aceptar. |
| Flujos alternativos | 1a. Longitud o caracteres invalidos: devolver mensaje de error. |
| Poscondiciones | Nombre aceptado o mensaje de error |


### UC-03 Mover a Ember
| Campo | Contenido |
|---|---|
| Actores | Jugador |
| Precondiciones | Partida en INTRO o FIGHT |
| Flujo principal | 1. El jugador pulsa flechas o WASD. 2. Ember se mueve y mira en esa direccion. |
| Flujos alternativos | 2a. Ember llega al limite: se detiene en el borde de la arena. |
| Poscondiciones | Posicion actualizada dentro de la arena |


### UC-04 Atacar con espada
| Campo | Contenido |
|---|---|
| Actores | Jugador |
| Precondiciones | Partida en FIGHT y enfriamiento terminado |
| Flujo principal | 1. El jugador pulsa J. 2. Se resuelve el arco: dano al jefe y esbirros, desvio de proyectiles. |
| Flujos alternativos | 2a. Jefe intangible: no recibe dano. 2b. Enfriamiento activo: no ataca. |
| Poscondiciones | Vida del jefe reducida o sin cambios |


### UC-05 Esquivar (dash)
| Campo | Contenido |
|---|---|
| Actores | Jugador |
| Precondiciones | Partida en FIGHT y enfriamiento terminado |
| Flujo principal | 1. El jugador pulsa K. 2. Ember avanza rapido e invulnerable 0.16 s. |
| Flujos alternativos | 2a. Enfriamiento activo: no ocurre. |
| Poscondiciones | Ember reposicionado |


### UC-06 Combatir jefe
| Campo | Contenido |
|---|---|
| Actores | Jugador |
| Precondiciones | Partida en FIGHT |
| Flujo principal | 1. El jefe se mueve y ataca. 2. El jugador esquiva y golpea. 3. El jefe muta de forma. 4. El jefe llega a 0 de vida. |
| Flujos alternativos | 2a. Ember llega a 0 corazones: GAME_OVER. 4a. Era el ultimo jefe: WIN. |
| Poscondiciones | Jefe derrotado, Ember curado 2 corazones |


### UC-07 Pausar / reanudar
| Campo | Contenido |
|---|---|
| Actores | Jugador |
| Precondiciones | Partida en FIGHT o PAUSED |
| Flujo principal | 1. El jugador pulsa P. 2. La simulacion se congela. 3. Pulsa P de nuevo y continua. |
| Flujos alternativos | — |
| Poscondiciones | Estado FIGHT o PAUSED |


### UC-08 Ver resultado final
| Campo | Contenido |
|---|---|
| Actores | Jugador |
| Precondiciones | Partida en WIN o GAME_OVER |
| Flujo principal | 1. El sistema muestra jefes derrotados, golpes y puntaje. 2. El jugador pulsa ENTER y vuelve al menu. |
| Flujos alternativos | — |
| Poscondiciones | Menu principal |


### UC-09 Consultar perfil y estadisticas
| Campo | Contenido |
|---|---|
| Actores | Jugador, Sistema de archivos |
| Precondiciones | El jugador escribe un nombre ya usado |
| Flujo principal | 1. El sistema busca el perfil. 2. El menu muestra partidas, victorias y mejor puntaje. |
| Flujos alternativos | 1a. No existe o esta corrupto: se muestra 'ENTER para comenzar'. |
| Poscondiciones | Estadisticas visibles |


### UC-10 Guardar perfil
| Campo | Contenido |
|---|---|
| Actores | Sistema, Sistema de archivos |
| Precondiciones | Partida terminada (RUN_ENDED) |
| Flujo principal | 1. El observador ProfileUpdater lee o crea el perfil. 2. Actualiza contadores y mejores marcas. 3. Guarda con suma SHA-256. |
| Flujos alternativos | 3a. Error de E/S: se lanza una excepcion no controlada que se registra (limitacion LIM-02). |
| Poscondiciones | perfiles.csv actualizado |



## 3. Escenarios (Dado / Cuando / Entonces)
- **Nombre inválido.** Dado el menú con «ab», cuando el jugador pulsa ENTER, entonces permanece en el menú y ve «Minimo 3 caracteres».
- **Mutación de jefe.** Dado un jefe de sombra con 50 % de vida o menos, cuando se actualiza, entonces cambia a slime, aumenta su tamaño y se anuncia el evento.
- **Derrota.** Dado Ember con 1 corazón, cuando recibe un impacto, entonces la partida pasa a GAME_OVER y se guarda el perfil.
- **Victoria.** Dado el jefe 5 con 0 de vida, cuando termina la pausa de victoria, entonces la partida pasa a WIN y se muestra el puntaje.

## 4. Prototipos
Baja fidelidad (PlantUML Salt): `04_Diseno_de_Software/Prototipos/`. Alta fidelidad: capturas reales en `04_Manual_de_Usuario/capturas/`.
