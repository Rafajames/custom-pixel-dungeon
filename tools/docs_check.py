#!/usr/bin/env python3
"""Confere a documentação (roda no scripts/check.sh).

1. Todo link de todo arquivo .md aponta para algo que existe.
2. Nas páginas em uso, todo caminho `docs/...`, `tools/...`, `scripts/...` ou `.github/...` citado existe.
   As páginas de histórico podem citar arquivos que já saíram.
3. Todo arquivo de james/ tem uma linha em docs/notas/indice-james.md, e o índice não cita arquivo que não existe.
"""
import os
import re
import subprocess
import sys
from urllib.parse import unquote

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAMES = "core/src/main/java/com/qsr/customspd/james"
INDICE = "docs/notas/indice-james.md"
HISTORICO = ("docs/transferencias/", "docs/porte/", "docs/regioes/", "docs/agua-elementos/", "docs/EVOLUCAO_COMPLETA.md",
             "docs/CHANGELOG.md")


def paginas():
    out = subprocess.run(["git", "ls-files", "-co", "--exclude-standard", "*.md"], cwd=ROOT, capture_output=True, text=True, check=True)
    return sorted(p for p in set(out.stdout.split("\n")) if p and os.path.exists(os.path.join(ROOT, p)))


def main():
    bad, links, docs = [], 0, paginas()
    for doc in docs:
        text = open(os.path.join(ROOT, doc), encoding="utf-8").read()
        text = re.sub(r"^```.*?^```", "", text, flags=re.S | re.M)
        for link in re.findall(r"\]\(\s*<?([^)\s>]+)", re.sub(r"`[^`\n]*`", "", text)):
            if re.match(r"[a-z]+:|#", link):
                continue
            links += 1
            alvo = os.path.join(ROOT, os.path.dirname(doc), unquote(link.split("#")[0]))
            if not os.path.exists(alvo):
                bad.append(f"link quebrado em {doc} -> {link}")
        if not doc.startswith(HISTORICO):
            for cam in re.findall(r"`((?:docs|tools|scripts|\.github)/[\w./-]*\w\.\w+)`", text):
                if not os.path.exists(os.path.join(ROOT, cam)):
                    bad.append(f"{doc} cita um arquivo que não existe: {cam}")

    pasta = os.path.join(ROOT, JAMES)
    tem = {os.path.relpath(os.path.join(d, f), pasta).rsplit(".", 1)[0].replace(os.sep, "/")
           for d, _, fs in os.walk(pasta) for f in fs if f.endswith((".java", ".kt"))}
    texto = open(os.path.join(ROOT, INDICE), encoding="utf-8").read().split("## O que é do James fora da pasta")[0]
    lista = re.findall(r"^\| `([\w/]+)` \|", texto, re.M)
    bad += [f"{f} não está em {INDICE}: acrescente uma linha dizendo o que é" for f in sorted(tem - set(lista))]
    bad += [f"{INDICE} cita {f}, que não existe em james/" for f in sorted(set(lista) - tem)]
    bad += [f"{INDICE} repete {f}" for f in sorted(set(lista)) if lista.count(f) > 1]
    if not links or not tem:
        bad.append("nada foi conferido")
    for b in bad:
        print("FALHA documentação:", b)
    print(f"{len(docs)} páginas, {links} links, {len(tem)} arquivos de james/, {len(bad)} problemas")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
