#!/usr/bin/env python3
"""Só para medir "antes e depois" no jogador de testes: devolve a experiência e a força dos inimigos à regra da versão 899."""
import pathlib, re
p = pathlib.Path("core/src/main/java/com/qsr/customspd/james/Scaling.java")
t = p.read_text(encoding="utf-8")
def troca(velho, novo):
    global t
    assert t.count(velho) == 1, velho
    t = t.replace(velho, novo)
troca("FULL = 50;", "FULL = 100000;")
troca("if (m.EXP <= 0 || m.maxLvl <= 0 || number <= EARLY || boss(m)) return", "if (number >= 0) return")
troca("if (m.EXP > 0 && boss(m)) m.EXP", "if (m.EXP > 0) m.EXP")
troca("if (number > EARLY) m.maxLvl = Math.max", "if (number < 0) m.maxLvl = Math.max")
p.write_text(t, encoding="utf-8")
print("regra antiga aplicada")
