# Manual de usuario
**Ember: Boss Rush de Sombras · versión 1.0.0**

![Menú principal](capturas/01_menu.png)

## 1. Propósito y requisitos de uso
Ember, un príncipe de cabello rojo anaranjado, debe vencer a **cinco jefes** hechos de sombra. Las sombras no tienen cuerpo definido y, a medida que pierden fuerza, **mutan en masas de slime**. El objetivo es derrotar a los cinco sin perder los 5 corazones.

**Necesitas:** Java 21 o superior, teclado y una pantalla de 960×540 px o más. No requiere internet.

## 2. Instrucciones de acceso
1. Descarga `ember-boss-rush-1.0.0.jar` desde la página *Releases* del repositorio (o usa el de `03_Software/dist/`).
2. Abre una terminal en esa carpeta y ejecuta: `java -jar ember-boss-rush-1.0.0.jar`.
3. En Windows también puedes hacer doble clic en el JAR si Java está asociado.
4. Para comprobar que todo funciona sin abrir la ventana: `java -jar ember-boss-rush-1.0.0.jar --selftest` (debe decir `victoria=true`).

## 3. Controles
| Acción | Teclas |
|---|---|
| Mover | Flechas o W A S D |
| Atacar con la espada | J o Z |
| Esquivar (dash) | K, X o Espacio |
| Pausar / reanudar | P o Esc |
| Confirmar / continuar | ENTER |
| Borrar un carácter del nombre | Retroceso |

## 4. Descripción de las interfaces
### 4.1 Menú principal
Escribe tu nombre (3 a 12 caracteres: letras, números y espacios) y pulsa ENTER. Si ya jugaste con ese nombre, verás tus estadísticas (partidas, victorias y mejor puntaje).

![Nombre escrito](capturas/02_menu_nombre.png)

Si el nombre no es válido aparece un mensaje en rojo y la partida no comienza:

![Mensaje de error](capturas/03_error_nombre.png)

### 4.2 Presentación del jefe
Durante 2 segundos se muestra el nombre del jefe; puedes moverte pero aún no combatir.

![Presentación](capturas/04_intro_jefe1.png)

### 4.3 Pantalla de combate (HUD)
- **Arriba a la izquierda:** tus corazones (máximo 5).
- **Arriba al centro:** nombre y barra de vida del jefe (violeta en forma sombra, del color del slime cuando muta).
- **Arriba a la derecha:** número de jefe (1/5) y tiempo.
- **Abajo a la izquierda:** último evento (por ejemplo «La sombra muta: SLIME»).

![Combate contra la Sombra Errante](capturas/05_jefe1_sombra.png)

### 4.4 Pausa y fin de la partida
![Pausa](capturas/07_pausa.png)
![Fin de la partida](capturas/08_game_over.png)

## 5. Cómo jugar paso a paso
1. **Comienza:** escribe tu nombre y pulsa ENTER.
2. **Observa al jefe:** en forma de **sombra** se ve como una nube oscura con dos ojos brillantes; cada 3 segundos se vuelve **semitransparente 0.5 s** y en ese instante tu espada no le hace daño.
3. **Esquiva** los proyectiles con K: durante el dash eres invulnerable. Tiene un enfriamiento de 0.7 s.
4. **Ataca** con J cuando el jefe esté cerca: la espada hace un arco frente a ti, daña al jefe y a los slimes pequeños y **desvía los proyectiles** que alcance.
5. **Observa la mutación:** al bajar la vida del jefe a la mitad (45 % en la Hidra), la sombra se convierte en slime: es más grande, avanza a saltos y suelta una onda al aterrizar. El Rey Informe alterna entre ambas formas cada 7 segundos.
6. **Cuida tus corazones:** tras un golpe eres invulnerable 1 s (Ember parpadea). Al vencer a un jefe recuperas 2 corazones.
7. **Termina:** al vencer a los cinco jefes ves la pantalla de victoria; si pierdes todos los corazones, la de derrota. Pulsa ENTER para volver al menú. Tu perfil se guarda solo.

## 6. Los cinco jefes
| # | Jefe | Forma inicial | Mutación | Consejo |
|---|---|---|---|---|
| 1 | Sombra Errante | Sombra | Slime al 50 % de vida | Aprende a esquivar su embestida; invoca un slime pequeño al mutar |
| 2 | Masa Umbría | Slime | Sombra al 50 % | Los saltos terminan en una onda de 6 proyectiles; golpea a los esbirros |
| 3 | Velo del Eco | Sombra | Slime al 50 % | Se teletransporta lejos de ti y dispara abanicos; no te quedes quieto |
| 4 | Hidra Sombría | Sombra | Slime al 45 % | Dispara espirales; tres orbes la rodean |
| 5 | Rey Informe | Sombra | Alterna cada 7 s | Combina todos los ataques; corona de espinas doradas |

| Sombra | Slime |
|---|---|
| ![Jefe 1 sombra](capturas/05_jefe1_sombra.png) | ![Jefe 1 slime](capturas/06_jefe1_slime.png) |
| ![Jefe 2 slime](capturas/05_jefe2_slime.png) | ![Jefe 2 sombra](capturas/06_jefe2_sombra.png) |
| ![Jefe 3 sombra](capturas/05_jefe3_sombra.png) | ![Jefe 3 slime](capturas/06_jefe3_slime.png) |
| ![Jefe 4 sombra](capturas/05_jefe4_sombra.png) | ![Jefe 4 slime](capturas/06_jefe4_slime.png) |
| ![Jefe 5 sombra](capturas/05_jefe5_sombra.png) | ![Jefe 5 slime](capturas/06_jefe5_slime.png) |

*Las capturas se generaron con el mismo renderizador del juego (`--screenshots`).*

## 7. Puntaje
Puntaje = 1000 por jefe derrotado − 75 por golpe recibido. Si ganas, se suman 1500 y un bonus por rapidez (2 puntos por cada segundo por debajo de 900). Nunca es negativo.

## 8. Ejemplos de uso
- **Probar el menú con datos de ejemplo:** `bash 03_Software/scripts/crear_datos_demo.sh` y luego `BOSSRUSH_HOME=./datos_demo java -jar ember-boss-rush-1.0.0.jar`; escribe «Ember» y verás sus estadísticas.
- **Guardar tus perfiles en otra carpeta:** `BOSSRUSH_HOME=/ruta/mis_perfiles java -jar ...`.
- **Verificar la instalación:** `java -jar ember-boss-rush-1.0.0.jar --version`.

## 9. Errores frecuentes y soluciones
| Problema | Causa probable | Solución |
|---|---|---|
| `java: command not found` | Java no instalado | Instala un JRE/JDK 21 y reabre la terminal |
| `UnsupportedClassVersionError` | Java anterior a 21 | Actualiza a Java 21 o superior (`java -version`) |
| La ventana no responde al teclado | La ventana perdió el foco | Haz clic dentro de la ventana |
| «Minimo 3 caracteres» / «Solo letras, numeros y espacios» | Nombre inválido | Usa 3 a 12 caracteres sin símbolos |
| No aparecen mis estadísticas | Nombre distinto o archivo alterado a mano | Escribe el mismo nombre; si editaste `perfiles.csv`, esa fila se descarta por seguridad |
| Error de escritura al terminar | Carpeta de perfiles sin permisos | Define `BOSSRUSH_HOME` en una carpeta con permisos |
| `HeadlessException` | Entorno sin pantalla (SSH, CI) | Usa `--selftest` o `--version`, que no necesitan ventana |
| Texto con otra fuente | La fuente varía según el sistema | No afecta el juego; el lienzo es de tamaño fijo |

## 10. Limitaciones conocidas
Sin sonido ni música; solo teclado; el balance de dificultad no se ha validado con muchos jugadores; si falla la escritura del perfil no se muestra aviso.

## 11. Ayuda
Reporta errores como *issues* en el repositorio indicando versión (`--version`), sistema operativo y pasos para reproducirlo.
