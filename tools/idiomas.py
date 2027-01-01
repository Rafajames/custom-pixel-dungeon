#!/usr/bin/env python3
"""Confere os idiomas do jogo: inglês como base e tradução em português (pt-BR).

Uso: python3 tools/idiomas.py            confere (roda também no scripts/check.sh)
     python3 tools/idiomas.py --faltam   escreve em custom_pt.properties as chaves que faltam, com valor TRADUZIR

Regras:
1. Todo texto em Tr.t("...") ou Tr.n("...") tem tradução em messages/custom/custom_pt.properties, e nada sobra lá.
2. Não há texto em português solto no código do jogo (fora das ferramentas de teste, lista DEV).
3. Nos arquivos messages/*, o português tem as mesmas chaves do inglês e os mesmos %s, %d.
4. O arquivo base (inglês) não tem texto em português.
"""
import glob
import os
import re
import sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
SRC = os.path.join(ROOT, "core/src/main/java/com/qsr/customspd/")
MSG = os.path.join(ROOT, "core/src/main/assets/messages/")
CUSTOM = MSG + "custom/custom_pt.properties"
# ferramentas de teste: escrevem relatórios em português para o James e não aparecem no jogo
DEV = set("""AutoTest BossPortalShow SaveCheck ArenaReturn CopyCheck CopyGearCheck PowerCheck TextShow ReopenCheck KnightShow Explorador Jogador Partida Balance ItemCheck Vitrine DanoShow FistShow BowShow CopyShow ArenaShow
AmuletShow ForjaShow MapShow TownShow DruidShow MetaShow GroveShow GuardianShow SimShow Bancada Duelo ShotCheck SnareShow SpecialShow PotionShow AlchemyShow WildShow BotAlquimista ExclusiveShow CrownShow ArmsShow TierPowerShow MineShow MineCheck TrialShow StrikeShow VilaShow VilasShow Languages ShatteredCheck NewsShow RoomsShow LoadShow""".split())
# palavras portuguesas que não existem em inglês
PT = re.compile(r"[ãõçêôâáíóúàÁÉÍÓÚÂÊÔÃÕÇ]|(?<![\w-])(você|voce|não|nao|uma|para|com|sem|dos|das|pelo|pela|seu|sua|que|mais|turnos|casas|"
                r"dano|inimigos?|escolha|chance de|andar|andares|virotes?|poderes|cura|fogo|gelo|raio|arma|armadura|"
                r"fechar|abrir|voltar|comprar|vender|agora|nenhum)(?![\w-])", re.I)
# nomes próprios com acento, iguais nos dois idiomas
NAMES = re.compile(r"Brígida|Gráinne|Dáire|Scáthach|Garc[ií]a|naïve|Yılmaz", re.I)
# trechos de código, registros de erro e nomes de arquivo que não são texto do jogo
SKIP_LINE = re.compile(r"System\.(out|err)|ErrorLog|err\.append|System\.getenv|reportException|t\.contains\(|JAMES_|bundle\.|\bAC_\w+\s*=|"
                       r"\bKEYS\s*=|\bNAMES = \{\"fogo\"|^\s*(case|def)\b|\.equals\(|\bdef\(\"|_BOSS\b|_ALT\b|_KINDS\b|_LEVELS\b|erros\.txt")


# endereços, pacotes e nomes de arquivo
NOT_TEXT = re.compile(r"\.(png|jpg|ogg|json|md)$|^[\w/]+/|^[\w.]*\bcom\b|\.com\b|https?:")


def strings(src):
    """(posição, texto) de cada texto entre aspas, fora de comentários; junta "a" + "b"."""
    i, n, out = 0, len(src), []
    while i < n:
        if src.startswith("//", i):
            i = src.find("\n", i)
            i = n if i < 0 else i
        elif src.startswith("/*", i):
            i = src.find("*/", i) + 2
            i = n if i < 2 else i
        elif src[i] in "\"'":
            q, j = src[i], i + 1
            while src[j] != q:
                j += 2 if src[j] == "\\" else 1
            if q == '"':
                prev = out[-1] if out else None
                if prev and re.fullmatch(r"\s*\+\s*", src[prev[1]:i]):
                    out[-1] = (prev[0], j + 1, prev[2] + src[i + 1:j])
                else:
                    out.append((i, j + 1, src[i + 1:j]))
            i = j + 1
        else:
            i += 1
    return out


def unescape(s):
    return re.sub(r"\\(u[0-9a-fA-F]{4}|.)", lambda m: chr(int(m[1][1:], 16)) if len(m[1]) == 5
                  else {"n": "\n", "t": "\t"}.get(m[1], m[1]), s)


def props(path):
    table = {}
    for line in open(path, encoding="utf-8").read().split("\n"):
        if not line.strip() or line.lstrip()[0] in "#!":
            continue
        m = re.match(r"\s*((?:\\.|[^\\=:])*?)\s*[=:]\s*(.*)$", line)
        if m:
            table[unescape(m[1])] = unescape(m[2])
    return table


def escape_key(s):
    return "".join({"\\": "\\\\", "\n": "\\n", "\t": "\\t", " ": "\\ ", ":": "\\:", "=": "\\=", "#": "\\#", "!": "\\!"}.get(c, c)
                   for c in s)


def fmt(s):
    return sorted(re.findall(r"%(?:\d\$)?[-+.\d]*[a-zA-Z%]", s))


def main():
    bad = []
    used = {}
    for path in sorted(glob.glob(SRC + "**/*.*", recursive=True)):
        name = os.path.basename(path).split(".")[0]
        if not path.endswith((".java", ".kt")) or name in DEV or "changelist" in path or name == "Tr":
            continue
        src = open(path, encoding="utf-8").read()
        rel = os.path.relpath(path, ROOT)
        for a, b, raw in strings(src):
            line = src.count("\n", 0, a) + 1
            if re.search(r"\bTr\.[tn]\(\s*$", src[max(0, a - 40):a]):
                used.setdefault(unescape(raw), f"{rel}:{line}")
            code = src[src.rfind("\n", 0, a) + 1:src.find("\n", b)]
            if PT.search(NAMES.sub("", raw.split("##")[0])) and not SKIP_LINE.search(code) and not NOT_TEXT.search(raw):
                bad.append(f"português solto no código: {rel}:{line}: {raw[:80]}")
    table = props(CUSTOM)
    missing = [k for k in used if k not in table]
    if "--faltam" in sys.argv and missing:
        with open(CUSTOM, "a", encoding="utf-8") as f:
            for k in missing:
                f.write(escape_key(k) + "=TRADUZIR\n")
        print(f"{len(missing)} chaves novas em {os.path.relpath(CUSTOM, ROOT)}: troque TRADUZIR pela tradução")
        return 1
    bad += [f"sem tradução em português: {used[k]}: {k[:80]!r}" for k in missing]
    bad += [f"tradução que ninguém usa: {k[:80]!r}" for k in table if k not in used]
    bad += [f"falta traduzir: {k[:80]!r}" for k, v in table.items() if v == "TRADUZIR"]
    bad += [f"%s ou %d diferente: {k[:80]!r}" for k, v in table.items() if re.search(r"%[sd]", k) and fmt(k) != fmt(v)]

    total = 0
    for base in sorted(glob.glob(MSG + "*/*.properties")):
        cat = os.path.basename(base)[:-11]
        if "_" in cat:
            continue
        en, pt = props(base), props(base.replace(".properties", "_pt.properties"))
        total += len(en)
        bad += [f"{cat}: falta em português: {k}" for k in en if k not in pt]
        bad += [f"{cat}: só existe em português: {k}" for k in pt if k not in en]
        bad += [f"{cat}: %s ou %d diferente: {k}" for k in en if k in pt and fmt(en[k]) != fmt(pt[k])]
        bad += [f"{cat}: base em português: {k}" for k, v in en.items() if PT.search(NAMES.sub("", v))]
    for b in bad:
        print("FALHA idiomas:", b)
    print(f"idiomas: {len(used)} textos próprios e {total} do Shattered conferidos, {len(bad)} problemas")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
