#!/usr/bin/env python3
"""Só para medir no jogador de testes: troca a tabela EASE do Scaling. Uso: alivio.py "52:1:1 54:.85:.7 70:.85:.7 71:1:1" (andar:vida:dano)."""
import pathlib, re, sys
p = pathlib.Path("core/src/main/java/com/qsr/customspd/james/Scaling.java")
linhas = "".join("\t\t{%s, %sf, %sf},\n" % tuple(float(v) if i else int(v) for i, v in enumerate(x.split(":"))) for x in sys.argv[1].split())
t, n = re.subn(r"(EASE = \{\n).*?(\t\};)", lambda m: m[1] + linhas + m[2], p.read_text(encoding="utf-8"), count=1, flags=re.S)
assert n == 1
p.write_text(t, encoding="utf-8")
print(linhas)
