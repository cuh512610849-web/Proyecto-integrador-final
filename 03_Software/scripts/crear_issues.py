#!/usr/bin/env python3
"""Crea issues en el repositorio actual a partir de un CSV (titulo, cuerpo, etiqueta). Requiere GitHub CLI autenticado (gh)."""
import csv
import subprocess
import sys

path = sys.argv[1] if len(sys.argv) > 1 else "docs/issues_iniciales.csv"
with open(path, encoding="utf-8") as f:
    for row in csv.DictReader(f):
        subprocess.run(["gh", "label", "create", row["etiqueta"], "--force"], check=False, capture_output=True)
        subprocess.run(["gh", "issue", "create", "--title", row["titulo"], "--body", row["cuerpo"], "--label", row["etiqueta"]], check=True)
        print("Issue creado:", row["titulo"])
