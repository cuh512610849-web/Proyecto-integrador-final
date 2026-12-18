# Guía de publicación y generación de evidencias en GitHub
El historial del repositorio **debe ser auténtico**: haz los commits tú mismo, con tus fechas reales, y no copies ejecuciones de otros. Esta guía solo ordena los pasos.

## 1. Crear el repositorio público
```bash
git init -b main
git add .gitignore LICENSE README.md 03_Software
git commit -m "feat: juego base con jefes, pruebas y scripts"
git remote add origin https://github.com/USUARIO/SombrasDelPrincipe.git
git push -u origin main
```
Confirma que el docente tenga acceso (repositorio público).

## 2. Commits sugeridos por área (haz uno por cada bloque que realmente revises)
1. `docs: visión, planeación y requisitos` (carpetas 01 y 03_Ingenieria_de_Requisitos).
2. `docs: diseño, diagramas y modelos`.
3. `ci: pipeline y scripts de entrega` (`.github/`, `scripts/`).
4. `docs: manual, calidad y mantenimiento`.
Antes de publicar lee cada documento; deberás defenderlo.

## 3. Issues y tablero
```bash
gh auth login
python3 03_Software/scripts/crear_issues.py docs/issues_iniciales.csv
```
Crea un proyecto en *GitHub Projects* con columnas Backlog / En progreso / En revisión / Hecho y captura el tablero para `02_Gestion_CI_CD/Evidencias_de_Ejecucion/`.

## 4. Pull request con revisión técnica (obligatorio: al menos uno)
Ejemplo real y útil: abre `feature/dividir-renderer` para atender LIM-04 (dividir `Renderer`) o `fix/aviso-error-perfil` para LIM-02. Pide revisión a otra persona o revisa tú mismo con la lista: pruebas en verde, sin ciclos de paquetes (`ArchitectureAndQualityTest`), complejidad (`metricas.py`), README actualizado. Fusiona solo con el pipeline en verde y guarda captura de la revisión.

## 5. Ejecución exitosa, fallida y corregida
```bash
bash 03_Software/scripts/demo_fallo_controlado.sh romper    # rama demo/fallo-controlado
# Actions: el run falla (3 pruebas); anota commit y URL
bash 03_Software/scripts/demo_fallo_controlado.sh corregir  # el run vuelve a verde
```
Guarda capturas `ci_01_exitoso.png`, `ci_02_fallido.png`, `ci_03_corregido.png` y completa la hoja *Automatización* del XLSX con las URL.

## 6. Release y operación
```bash
git tag -a v1.0.0 -m "Version 1.0.0" && git push origin v1.0.0
```
Verifica: release con JAR y `SHA256SUMS.txt`; trabajo `operacion` en verde. Luego `bash 03_Software/scripts/rollback.sh v0.9.0 USUARIO/REPO` (necesitas una release previa; puedes crear `v0.9.0` con el JAR de `02_Gestion_CI_CD/` si lo reconstruyes del commit de la versión previa) y guarda la captura.
Completa `02_Gestion_CI_CD/Registro_de_Liberacion.pdf` (commit, run, fecha) regenerando el PDF desde su `.md`.

## 7. Casos manuales pendientes
CP-35 (jugar una partida completa), CP-36 (Windows/macOS), CP-37 (release en CI): ejecútalos, actualiza *Resultados de pruebas* en el XLSX (los indicadores se recalculan solos) y cierra DEF-05 si ajustas la dificultad.

## 8. Regenerar documentos
Los PDF se generan desde los `.md` con `01_Documentacion_Tecnica/herramientas/md2pdf.py` (requiere `pip install markdown weasyprint`). Los diagramas desde los `.puml` con PlantUML (`java -jar plantuml.jar -tsvg -tpng archivo.puml`).
