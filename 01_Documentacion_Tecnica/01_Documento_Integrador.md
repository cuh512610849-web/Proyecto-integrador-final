# Documento técnico integrador
**Proyecto:** Ember: Boss Rush de Sombras · **Versión:** 1.0.0 · **Autor:** (nombre del estudiante) · **Curso:** Ingeniería de Software

## Resumen
Ember: Boss Rush de Sombras es un juego de acción 2D en pixel art. Un príncipe de cabello rojo anaranjado enfrenta cinco jefes que son sombras sin forma física y que mutan en masas de slime. El producto es un JAR de Java 21 sin dependencias de terceros, verificado con 75 pruebas automatizadas, con un pipeline de CI/CD en GitHub Actions y documentación completa.

> **Alcance de este paquete.** Por indicación del estudiante se omiten el *video demostrativo* (entregable 6) y el *informe de colaboración técnica* (entregable 7). Las carpetas `06_Video_Demostrativo/` y `07_Colaboracion_Tecnica/` contienen solo un README que lo indica.

## Índice de entregables y dónde encontrarlos
| Sección de la actividad | Documento | Ubicación |
|---|---|---|
| 1.1 Visión, contexto y planeación | Visión y alcance; Visión y planeación | `03_Ingenieria_de_Requisitos/Vision_y_Alcance.pdf`, `02_Vision_y_Planeacion/Vision_y_Planeacion.pdf` |
| 1.2 Ingeniería de requisitos | Elicitación, SRS, casos de uso, backlog, validación, trazabilidad | `03_Ingenieria_de_Requisitos/`; trazabilidad en `05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx` |
| 1.3 SDD | Descripción del diseño | `04_Diseno_de_Software/SDD.pdf` |
| 1.4 UML y modelos | 12 diagramas UML, arquitectura, ER, modelos de datos, prototipos | `04_Diseno_de_Software/{Diagramas_UML,Arquitectura,Modelos_de_Datos,Prototipos}` |
| 1.5 Patrones y calidad | Patrones, acoplamiento, cohesión, refactorización | `05_Patrones_y_Calidad_Interna/Patrones_y_Calidad_Interna.pdf` |
| 1.6 Liberación y mantenimiento | Mantenimiento, despliegue, rollback, liberación | `06_Mantenimiento/`, `02_Gestion_CI_CD/` |
| 2 Repositorio y CI/CD | Pipeline, scripts, evidencias | `.github/workflows/ci-cd.yml`, `02_Gestion_CI_CD/`, `03_Software/scripts/` |
| 3 Software | Código, pruebas, JAR | `03_Software/` |
| 4 Manual | Manual de usuario | `04_Manual_de_Usuario/Manual_de_Usuario.pdf` |
| 5 Pruebas y calidad | Registro de calidad | `05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx` |

## Resultados clave (todos reproducibles)
| Indicador | Resultado |
|---|---|
| Implementación funcional | 100 % (14/14) |
| Cobertura de trazabilidad | 100 % (24/24) |
| Ejecución de pruebas | 91.9 % (34/37; faltan 3 casos manuales) |
| Aprobación de pruebas | 100 % (34/34) |
| Verificación no funcional | 90 % (9/10; portabilidad solo verificada en Linux) |
| Defectos críticos pendientes | 0 |
| Refactorización de `Boss` | LOC −50.2 %, complejidad −71.4 %, 62/62 pruebas de regresión aprobadas antes y después |

## Estado honesto de las evidencias
- **Ejecutado y registrado en este paquete:** 75 pruebas JUnit, compilación con `-Werror`, escaneo de secretos, selftest, fallo controlado y su corrección, rollback en entorno local, capturas reales, métricas.
- **Solo se genera al publicar en GitHub (pendiente del estudiante):** issues, ramas y pull request con revisión, ejecuciones de Actions (exitosa, fallida y corregida), release `v1.0.0`, rollback con releases reales y los casos manuales CP-35, CP-36 y CP-37. Están marcados como **PENDIENTE** en el XLSX y en los registros; no se reportan como exitosos. La guía `docs/GUIA_PUBLICACION.md` explica cada paso.

## Conclusiones individuales
*(Borrador redactado en primera persona; ajusta el texto con tus propias palabras y experiencias antes de entregar, porque debes poder defenderlo.)*

1. **Diseño.** La decisión más valiosa fue separar la simulación de la interfaz: permitió probar el juego completo sin ventana y usar la misma simulación como verificación de operación en CI. La refactorización del jefe monolítico a State, Strategy y Factory Method redujo la complejidad de la clase principal en más de 70 % sin cambiar el comportamiento observable.
2. **Calidad.** Escribir criterios de aceptación medibles obligó a eliminar ambigüedades; por ejemplo, «seguro» se convirtió en una lista blanca de caracteres y una suma de integridad con pruebas que la atacan.
3. **Automatización.** El pipeline convierte la calidad en una puerta: un defecto intencional hizo fallar tres pruebas y habría bloqueado la liberación. Esa demostración local debe repetirse en GitHub para quedar como evidencia pública.
4. **Límites.** El balance de dificultad no se validó con jugadores reales, la portabilidad solo se verificó en Linux y `Renderer` y `World` siguen siendo clases grandes. Reconocerlo está documentado como defecto abierto, riesgo y deuda técnica.
5. **Aprendizaje.** Los patrones de diseño aportan cuando eliminan una incomodidad concreta (agregar un jefe exigía editar cuatro bloques); no se aplicaron por decoración.

## Declaración de uso de inteligencia artificial
Se utilizó **Claude (Anthropic, 2026)** como apoyo para generar la propuesta de arquitectura, el código Java del juego, las pruebas, los diagramas PlantUML, los scripts, el pipeline y el borrador de la documentación. El estudiante debe **comprender, ejecutar y verificar** el resultado: todas las pruebas, métricas y registros incluidos se obtuvieron ejecutando el código (los comandos están en cada evidencia). Las personas usadas en la elicitación son simuladas y así se declara. No se fabricaron commits, ejecuciones de CI ni contribuciones externas; lo que solo existe al publicar quedó marcado como pendiente.

## Referencias (APA 7)
Acid Nerve. (2015). *Titan Souls* [Videojuego]. Devolver Digital.

Anthropic. (2026). *Claude* [Modelo de lenguaje de gran tamaño]. https://claude.ai

Fowler, M. (2018). *Refactoring: Improving the design of existing code* (2.ª ed.). Addison-Wesley.

Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.

GitHub. (s. f.). *GitHub Actions documentation*. https://docs.github.com/actions

IEEE. (2009). *IEEE standard for information technology—Systems design—Software design descriptions* (IEEE Std 1016-2009). https://doi.org/10.1109/IEEESTD.2009.5167255

ISO/IEC/IEEE. (2018). *Systems and software engineering—Life cycle processes—Requirements engineering* (ISO/IEC/IEEE 29148:2018). https://doi.org/10.1109/IEEESTD.2018.8559686

JUnit Team. (s. f.). *JUnit 5 user guide*. https://junit.org/junit5/docs/current/user-guide/

Martin, R. C. (2017). *Clean architecture: A craftsman's guide to software structure and design*. Prentice Hall.

McCabe, T. J. (1976). A complexity measure. *IEEE Transactions on Software Engineering, SE-2*(4), 308–320. https://doi.org/10.1109/TSE.1976.233837

Object Management Group. (2017). *Unified Modeling Language* (Versión 2.5.1). https://www.omg.org/spec/UML/2.5.1

Preston-Werner, T. (s. f.). *Semantic versioning 2.0.0*. https://semver.org/

Schwaber, K., & Sutherland, J. (2020). *The Scrum guide*. https://scrumguides.org/

Studio MDHR. (2017). *Cuphead* [Videojuego]. Studio MDHR.

The Game Bakers. (2016). *Furi* [Videojuego]. The Game Bakers.
