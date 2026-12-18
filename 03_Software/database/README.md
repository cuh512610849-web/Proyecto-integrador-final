# Persistencia de datos

El juego **no usa un motor de base de datos** (decision justificada en el SDD, seccion 5): solo guarda
perfiles de jugador, un volumen minimo que se resuelve con un archivo CSV con suma de integridad SHA-256
por fila. No hay scripts SQL que ejecutar.

- Archivo generado: `perfiles.csv` dentro de `~/.bossrush/` (o de `BOSSRUSH_HOME`).
- Datos ficticios de prueba: `scripts/crear_datos_demo.sh` crea perfiles de ejemplo validos
  (no se versiona el CSV porque cada fila lleva una suma de integridad generada por el propio programa).
- Modelo logico/fisico y diccionario de datos: `01_Documentacion_Tecnica/04_Diseno_de_Software/Modelos_de_Datos/`.
