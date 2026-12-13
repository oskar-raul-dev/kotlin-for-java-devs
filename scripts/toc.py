#!/usr/bin/env python3
"""Índice al inicio y enlace «volver al índice» al final de cada sección, en los Markdown del repo.

    scripts/toc.py               # regenera todos los documentos (idempotente)
    scripts/toc.py --check       # no escribe: sale con 1 si algún documento está desactualizado
                                 # o si algún enlace interno (#ancla o archivo.md#ancla) no existe
    scripts/toc.py README.md     # solo los archivos indicados

El índice va justo después del título (`# …`), entre `<!-- toc -->` y `<!-- /toc -->`, con todos los encabezados
(#, ##, ###…) salvo el propio «Índice». El enlace de vuelta va antes de cada encabezado que cierra una sección con
contenido y al final del archivo. Las anclas siguen el algoritmo de GitHub (github-slugger). Quedan fuera
`CLAUDE.md` (instrucciones para el agente), `docs/archive/` (material cerrado) y los `Module.md`/`Package.md` que
lee Dokka (deben empezar con `# Module …`: un índice ahí saldría en el sitio con enlaces rotos).
"""
import re
import subprocess
import sys
import unicodedata
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TOC_START, TOC_END = "<!-- toc -->", "<!-- /toc -->"
TOC_TITLE = "## Índice"
BACK = "[↑ Volver al índice](#índice)"
EXCLUDED = ("CLAUDE.md", "docs/archive/")
DOKKA = ("Module.md", "Package.md")
HEADING = re.compile(r"^(#{1,6})\s+(.*?)\s*#*\s*$")
FENCE = re.compile(r"^\s*(```|~~~)")
LINK = re.compile(r"!?\[([^\]]*)\]\([^)]*\)")


def documents():
    out = subprocess.run(["git", "ls-files", "*.md"], cwd=ROOT, capture_output=True, text=True, check=True).stdout
    return [p for p in out.split() if not p.startswith(EXCLUDED) and Path(p).name not in DOKKA]


def slug(text):
    t = LINK.sub(r"\1", text).replace("`", "").replace("*", "").strip().lower()
    keep = lambda c: c in " -" or unicodedata.category(c)[0] in "LMN" or unicodedata.category(c) == "Pc"
    return "".join(c for c in t if keep(c)).replace(" ", "-")


def headings(lines):
    """(índice de línea, nivel, texto) de los encabezados ATX fuera de bloques de código."""
    found, fence = [], None
    for i, line in enumerate(lines):
        m = FENCE.match(line)
        if m:
            fence = None if fence == m.group(1) else (fence or m.group(1))
            continue
        if fence is None:
            h = HEADING.match(line)
            if h:
                found.append((i, len(h.group(1)), h.group(2)))
    return found


def strip(lines):
    """Quita lo que generó una corrida anterior."""
    out, i = [], 0
    while i < len(lines):
        if lines[i] == TOC_START:
            j = lines.index(TOC_END, i)
            i = j + 1
            if i < len(lines) and lines[i] == "":
                i += 1
            continue
        if lines[i] == BACK:
            i += 1
            if i < len(lines) and lines[i] == "":
                i += 1
            continue
        out.append(lines[i])
        i += 1
    while out and out[-1] == "":
        out.pop()
    return out


def anchors(heads):
    seen, result = {}, []
    for _, _, text in heads:
        base = slug(text)
        n = seen.get(base, 0)
        result.append(base if n == 0 else f"{base}-{n}")
        seen[base] = n + 1
    return result


def render(text):
    lines = strip(text.split("\n"))
    heads = headings(lines)
    first_h1 = next((i for i, lvl, _ in heads if lvl == 1), None)
    at = 0 if first_h1 is None else first_h1 + 1
    # anclas del documento final: el título, «Índice», y el resto en orden
    before = [h for h in heads if h[0] < at]
    after = [h for h in heads if h[0] >= at]
    ids = anchors(before + [(-1, 2, TOC_TITLE[3:])] + after)
    entries = before + after
    entry_ids = ids[: len(before)] + ids[len(before) + 1:]
    if not entries:
        return "\n".join(lines) + "\n"
    base = min(lvl for _, lvl, _ in entries)
    toc = [TOC_START, TOC_TITLE, ""]
    toc += ["  " * (lvl - base) + "- [" + LINK.sub(r"\1", t) + f"](#{a})" for (_, lvl, t), a in zip(entries, entry_ids)]
    toc += [TOC_END]

    starts = {i for i, _, _ in after}
    body, last_content = [], "toc"
    first = at
    while first < len(lines) and lines[first] == "":
        first += 1
    for i in range(first, len(lines)):
        line = lines[i]
        if i in starts:
            if last_content == "text":
                body += [BACK, ""]
            last_content = "heading"
        elif line.strip():
            last_content = "text"
        body.append(line)
    tail = ["", BACK] if last_content == "text" else []
    head = lines[:at]
    sep = [""] if head else []
    return "\n".join(head + sep + toc + [""] + body + tail) + "\n"


def link_errors(paths):
    ids = {}
    for p in documents():
        lines = (ROOT / p).read_text().split("\n")
        ids[p] = set(anchors(headings(lines)))
    errors = []
    for p in paths:
        for n, line in enumerate((ROOT / p).read_text().split("\n"), 1):
            for target in re.findall(r"\]\(([^)\s]*#[^)\s]+)\)", line):
                if target.startswith("http"):
                    continue
                file, _, frag = target.partition("#")
                dest = p if not file else str((ROOT / p).parent.joinpath(file).resolve().relative_to(ROOT))
                if dest in ids and frag not in ids[dest]:
                    errors.append(f"{p}:{n}: ancla rota {target}")
    return errors


def main(argv):
    check = "--check" in argv
    paths = [a for a in argv if a != "--check"] or documents()
    stale = []
    for p in paths:
        f = ROOT / p
        old = f.read_text()
        new = render(old)
        if new != old:
            stale.append(p)
            if not check:
                f.write_text(new)
    errors = link_errors(paths)
    for e in errors:
        print(e)
    if check:
        for p in stale:
            print(f"desactualizado: {p}")
        return 1 if stale or errors else 0
    print(f"{len(stale)} documentos regenerados de {len(paths)}")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
