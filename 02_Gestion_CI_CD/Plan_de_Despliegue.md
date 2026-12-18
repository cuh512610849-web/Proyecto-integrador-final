# Plan de instalación y despliegue

## 1. Requisitos
Java Runtime 21 o superior (probado con OpenJDK 21), teclado, pantalla de al menos 960×540 px. No requiere red ni permisos de administrador.

## 2. Instalación para el usuario final
1. Descargar `ember-boss-rush-1.0.0.jar` y `SHA256SUMS.txt` de la página *Releases* del repositorio.
2. Verificar integridad: `sha256sum -c SHA256SUMS.txt` (Linux/macOS) o `Get-FileHash ember-boss-rush-1.0.0.jar` (PowerShell) y comparar.
3. Ejecutar: `java -jar ember-boss-rush-1.0.0.jar`.
4. Comprobar: `java -jar ember-boss-rush-1.0.0.jar --version` y `--selftest` (debe imprimir `victoria=true jefes=5`).

## 3. Construcción desde el código
- Con Maven: `mvn -B -f 03_Software/pom.xml verify` (genera `03_Software/target/ember-boss-rush-1.0.0.jar`).
- Solo con el JDK: `bash 03_Software/scripts/build_sin_maven.sh` (genera `03_Software/dist/…jar`).
- Pruebas sin Maven: `bash 03_Software/scripts/test_sin_maven.sh` (requiere `junit-platform-console-standalone`; en Ubuntu: `sudo apt install junit5`).

## 4. Configuración
Variable opcional `BOSSRUSH_HOME` para la carpeta de perfiles. Ejemplo en `03_Software/config/ejemplo.env`. Datos ficticios de prueba: `bash 03_Software/scripts/crear_datos_demo.sh`.

## 5. Despliegue automatizado (CD)
Al crear una etiqueta `v*` el workflow `.github/workflows/ci-cd.yml` ejecuta: build-test → codeql → release (publica JAR y sumas) → operacion (descarga el artefacto publicado, verifica SHA-256, `--version` y `--selftest`). Entorno de pruebas: el propio runner `ubuntu-latest`. No se contratan servidores.

## 6. Publicar una versión (paso a paso)
```bash
git checkout main && git pull
git tag -a v1.0.0 -m "Version 1.0.0"
git push origin v1.0.0
```
Verificar en la pestaña *Actions* que los cuatro trabajos terminen en verde y que la release contenga el JAR y `SHA256SUMS.txt`.
