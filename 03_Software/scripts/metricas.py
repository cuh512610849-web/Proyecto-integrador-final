#!/usr/bin/env python3
"""Metricas simples de codigo fuente Java (sin dependencias externas).

Calcula por clase: LOC (lineas de codigo sin comentarios ni vacias), complejidad ciclomatica
aproximada (1 + decisiones por metodo, sumada), y acoplamiento por imports internos:
Ce (eferente: clases del proyecto que usa), Ca (aferente: clases del proyecto que la usan),
inestabilidad I = Ce / (Ca + Ce). Uso: python3 metricas.py <carpeta_src> [--csv salida.csv]
"""
import re
import sys
from pathlib import Path

DECISION = re.compile(r"\b(if|for|while|case|catch)\b|&&|\|\||\?(?!\?)")
METHOD = re.compile(r"^\s*(public|private|protected|static|final|abstract|synchronized|\s)*[\w<>\[\], ?]+\s+\w+\s*\([^;{]*\)\s*(throws [\w, .]+)?\s*\{")


def strip_comments(text):
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    return re.sub(r"//.*", "", text)


def analyze(root):
    root = Path(root)
    classes = {}
    for f in sorted(root.rglob("*.java")):
        raw = f.read_text(encoding="utf-8")
        code = strip_comments(raw)
        lines = [l for l in code.splitlines() if l.strip()]
        pkg = re.search(r"^package\s+([\w.]+);", code, re.M)
        name = f.stem
        fq = f"{pkg.group(1)}.{name}" if pkg else name
        methods = sum(1 for l in lines if METHOD.match(l) and not re.match(r"\s*(if|for|while|switch|catch|else|return|new)\b", l))
        decisions = sum(len(DECISION.findall(re.sub(r'"[^"]*"', '""', l))) for l in lines)
        imports = set(re.findall(r"^import\s+(?:static\s+)?([\w.]+);", code, re.M))
        classes[fq] = {"file": str(f.relative_to(root)), "loc": len(lines), "cc": max(1, methods) + decisions,
                       "methods": methods, "imports": imports, "package": pkg.group(1) if pkg else ""}
    names = set(classes)
    simple = {n.rsplit(".", 1)[1]: n for n in names}
    for fq, c in classes.items():
        uses = {i for i in c["imports"] if i in names}
        # mismo paquete: referencias por nombre simple
        src = strip_comments((root / c["file"]).read_text(encoding="utf-8"))
        for s, full in simple.items():
            if full != fq and full.rsplit(".", 1)[0] == c["package"] and re.search(r"\b" + s + r"\b", src):
                uses.add(full)
        c["ce"] = len(uses)
        c["uses"] = uses
    for fq, c in classes.items():
        c["ca"] = sum(1 for o in classes.values() if fq in o["uses"])
        total = c["ca"] + c["ce"]
        c["i"] = round(c["ce"] / total, 2) if total else 0.0
    return classes


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    classes = analyze(sys.argv[1])
    rows = [("clase", "loc", "cc", "ce", "ca", "inestabilidad")]
    for fq, c in sorted(classes.items()):
        rows.append((fq, c["loc"], c["cc"], c["ce"], c["ca"], c["i"]))
    for r in rows:
        print("{:<48}{:>6}{:>6}{:>5}{:>5}{:>8}".format(*r))
    print("TOTAL clases={} loc={} cc={}".format(len(classes), sum(c["loc"] for c in classes.values()), sum(c["cc"] for c in classes.values())))
    if "--csv" in sys.argv:
        out = sys.argv[sys.argv.index("--csv") + 1]
        Path(out).write_text("\n".join(";".join(str(x) for x in r) for r in rows) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
