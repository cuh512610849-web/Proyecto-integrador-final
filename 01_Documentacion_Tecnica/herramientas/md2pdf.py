#!/usr/bin/env python3
"""Convierte Markdown a PDF (A4) con WeasyPrint. Uso: python3 md2pdf.py entrada.md salida.pdf
Requiere: pip install markdown weasyprint. Las imagenes se resuelven relativas al .md."""
import sys
from pathlib import Path
import markdown
from weasyprint import HTML

CSS = """
@page { size: A4; margin: 18mm 16mm 18mm 16mm; @bottom-center { content: counter(page) " / " counter(pages); font: 8pt sans-serif; color:#666 } }
body { font-family: 'DejaVu Sans', Arial, sans-serif; font-size: 9.5pt; line-height: 1.4; color:#222 }
h1 { font-size: 20pt; color:#1F3864; border-bottom: 2px solid #1F3864; padding-bottom: 4px }
h2 { font-size: 14pt; color:#1F3864; margin-top: 18px } h3 { font-size: 11.5pt; color:#2F5597 }
table { border-collapse: collapse; width: 100%; margin: 8px 0; font-size: 8.3pt; page-break-inside: auto }
th { background:#1F3864; color:#fff; padding:4px; text-align:left }
td { border:1px solid #bbb; padding:3px 4px; vertical-align: top } tr:nth-child(even) td { background:#F3F6FB }
code { background:#eef; padding:0 2px; font-size: 8.5pt } pre { background:#f4f4f4; padding:6px; font-size:7.6pt; white-space: pre-wrap; border-left:3px solid #1F3864 }
img { max-width: 100%; max-height: 230mm } blockquote { border-left:3px solid #c90; background:#fff8e6; margin:6px 0; padding:4px 8px }
"""

def main(src, dst):
    text = Path(src).read_text(encoding="utf-8")
    if text.startswith("---"):
        text = text.split("---", 2)[2]
    html = markdown.markdown(text, extensions=["tables", "fenced_code", "sane_lists"])
    HTML(string="<html><head><meta charset='utf-8'></head><body>%s</body></html>" % html, base_url=str(Path(src).resolve().parent)).write_pdf(dst, stylesheets=[__import__("weasyprint").CSS(string=CSS)])

if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
