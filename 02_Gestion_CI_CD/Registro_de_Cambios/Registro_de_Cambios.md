# Registro de cambios relevantes
| ID | Cambio | Justificación | Impacto | Referencia |
|---|---|---|---|---|
| CAM-01 | Refactorizar Boss: de una clase con switch anidados a State (BossForm), Strategy (AttackPattern) y Factory Method (BossCreator). | La clase Boss concentraba 217 LOC y complejidad aprox. 77; agregar un jefe exigia editar 4 switch. | Boss baja a 108 LOC y CC 22; 70 pruebas en verde (62 originales identicas); agregar un jefe = una clase creadora. | PR de refactorizacion (completar enlace) y carpeta 05_Patrones_y_Calidad_Interna/refactorizacion |
| CAM-02 | Introducir la interfaz BossContext para que boss no dependa de World (inversion de dependencias). | Evitar el ciclo de paquetes game &lt;-&gt; boss y poder probar ataques con un contexto falso. | Sin ciclos entre paquetes; 8 pruebas nuevas aisladas (AttackPatternsTest). | Commit/PR (completar enlace) |
| CAM-03 | Aumentar el radio base de los jefes (DEF-03). | Mejorar la legibilidad del arte pixel en la resolucion interna. | Cambio de datos en BossCreators; sin cambios de logica. | Commit (completar enlace) |
| CAM-04 | Agregar pruebas de arquitectura y rendimiento (ArchitectureAndQualityTest). | Vigilar automaticamente RNF-03 (sin dependencias boss hacia game/render/ui), RNF-10 (sin red), RNF-09 y RNF-01 (tiempo menor a 10 s). | 5 pruebas nuevas (75 en total); cualquier violacion de capas rompe la construccion. | Commit (completar enlace) |


## Historial por versión
- **0.9.0 (candidata interna):** juego completo con `Boss` monolítico; 62 pruebas.
- **1.0.0:** refactorización (CAM-01, CAM-02), jefes más grandes (CAM-03), pruebas de arquitectura y rendimiento (CAM-04), 75 pruebas, CI/CD y documentación.
Completar las columnas de referencia con los enlaces a los pull requests y commits reales al publicar.
