---
titulo: Documento de visión y alcance
---
# Documento de visión y alcance
**Proyecto:** Ember: Boss Rush de Sombras · **Versión del documento:** 1.0 · **Versión del producto:** 1.0.0

## 1. Planteamiento del problema
Los juegos de acción de tipo *boss rush* (una sucesión de combates contra jefes, sin niveles intermedios) son una forma compacta de practicar diseño de comportamiento de enemigos, máquinas de estados y patrones de diseño. En el curso de Ingeniería de Software se necesita un producto **funcional, verificable y mantenible** que integre todo el ciclo de vida, pero muchos proyectos de práctica se quedan en prototipos gráficos sin pruebas, sin automatización o con un diseño rígido donde agregar un enemigo obliga a modificar código en varios lugares.

## 2. Justificación y propuesta de solución
Se propone **Ember: Boss Rush de Sombras**, un juego de acción 2D con arte pixel art en el que Ember, un príncipe de cabello rojo anaranjado, enfrenta a cinco jefes. Cada jefe es una **sombra sin forma física aparente** que, al avanzar el combate, muta a una **masa de slime** (o alterna entre ambas, en el jefe final). El tema permite justificar técnicamente dos patrones: *State* para las formas y *Strategy* para los ataques, además de *Factory Method* para crear jefes y *Observer* para desacoplar la persistencia.

La propuesta aporta valor académico porque: (a) cada requisito tiene prueba automatizada; (b) el diseño admite agregar un jefe creando una sola clase; (c) todo el ciclo de integración y entrega está automatizado y documentado.

## 3. Objetivos
**General.** Desarrollar y liberar un juego boss rush pixel art funcional, documentado, probado y reproducible, aplicando prácticas de ingeniería de software de principio a fin.

**Específicos.**
1. Especificar 14 requisitos funcionales y 10 no funcionales medibles, con trazabilidad completa hacia diseño, código y pruebas.
2. Diseñar una arquitectura en capas con dominio independiente de la interfaz y aplicar al menos tres patrones de diseño justificados.
3. Implementar cinco jefes con dos formas visuales y de comportamiento (sombra y slime) y un personaje jugable con espada y esquiva.
4. Verificar el producto con una suite automatizada (75 pruebas JUnit) y registrar indicadores de calidad.
5. Automatizar construcción, pruebas, análisis y publicación del artefacto con GitHub Actions, con procedimiento de reversión.

## 4. Usuarios y partes interesadas
| Parte interesada | Tipo | Necesidad principal |
|---|---|---|
| Jugador casual (PER-01, simulada) | Usuario | Controles simples y combates comprensibles |
| Jugador de acción experimentado (PER-02, simulada) | Usuario | Reto creciente y jefes con patrones distintos |
| Docente evaluador (PER-03) | Revisor | Evidencia verificable, trazabilidad, reproducibilidad |
| Estudiante autor | Desarrollador / mantenedor | Código mantenible y automatización que reduzca errores |
| Colegas que revisan el repositorio | Colaboradores | README claro y proyecto fácil de ejecutar |

## 5. Alcance
**Incluido.** Menú con nombre de jugador; un personaje (Ember) con movimiento, espada y esquiva; cinco jefes con dos formas; esbirros slime; HUD; pantalla final con puntaje; perfil persistente; modos `--version` y `--selftest`; pipeline CI/CD; documentación completa.

**Excluido (delimitaciones).** Multijugador, red, sonido y música, mando/gamepad, editor de niveles, tienda o progresión entre partidas, empaquetado nativo (.exe/.dmg).

**Restricciones.** Solo herramientas libres o gratuitas; Java 21 sin bibliotecas de terceros en ejecución; arte generado por código (sin archivos de imagen externos, evitando problemas de licencias); proyecto individual con apoyo de IA declarado.

## 6. Análisis básico de viabilidad
- **Técnica:** viable; Java 21 con Swing incluye todo lo necesario y el dominio se simula sin ventana, lo que permite pruebas rápidas. Riesgo conocido: diferencias de fuentes entre sistemas (R-02).
- **Económica:** costo monetario cero (JDK, Maven, JUnit, GitHub Actions en repositorio público, PlantUML).
- **Operativa:** cualquier equipo con JRE 21 puede ejecutar el JAR; sin instalación adicional.
- **Legal:** código bajo licencia MIT; arte original generado por código; referencias de otros juegos solo como análisis de género, sin reutilizar recursos.
- **Temporal:** el alcance se acotó a cinco jefes y arte procedural para caber en las iteraciones del curso.

## 7. Documentos relacionados
Planeación y metodología: `02_Vision_y_Planeacion/Vision_y_Planeacion.pdf` · Elicitación y análisis: `Elicitacion_y_Analisis.pdf` · SRS: `SRS.pdf` · Diseño: `04_Diseno_de_Software/SDD.pdf`.
