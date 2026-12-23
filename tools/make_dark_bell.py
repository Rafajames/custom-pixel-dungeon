"""Sino dos Pactos sombrio (Invocador). Chifres no Invocador e no Doppelgänger, crânio no Necromante. Contorno e luz seguem os artefatos do Shattered: o roxo vem do livro de
feitiços e da braçadeira, o osso da caveira de ratazana e das ossadas, o brilho da corrente etérea.

Uso: python3 tools/make_dark_bell.py [pasta]   com pasta, grava lá as três opções da prévia
"""
import sys
from pathlib import Path
from PIL import Image

ITEMS = Path(__file__).resolve().parent.parent / "core/src/main/assets/sprites/items"
EDGE = Image.open(ITEMS / "artifact_chalice1.png").convert("RGBA").getpixel((4, 0))
INK = {
    # ferro roxo, do escuro para o claro
    "1": "1c1430", "2": "2e2150", "3": "46337a", "4": "6a52a6",
    # osso
    "a": "7f7c6c", "b": "b1ae9c", "c": "e4e2cf", "w": "fffff0",
    # olhos e brilho de alma
    "k": "0c0a14", "s": "2f8c8a", "t": "92f2de",
    # ferro comum
    "5": "23232b", "6": "3a3a46", "7": "565664", "8": "7c7c8c",
}
# sem contorno: ele é posto em volta de tudo
CAVEIRA = """
......cb......
.....c..b.....
......cb......
.....4322.....
....433221....
....433221....
...43322211...
...4wccccb1...
...4kkcckk1...
...4skccks1...
...43ckkb21...
..433cbcb211..
.443333222211.
.aabbccccbbaa.
......cb......
"""
CRANIO = """
......65......
.....6..5.....
......65......
....wcccbb....
...wccccccb...
..wcccccccbb..
..ccccccccbb..
..ckkkcckkkb..
..cktkcckTkb..
..ckkkcckkka..
..bccckkcbba..
...bccccbba...
...cbcbcbca...
...c.c.c.b....
......ts......
"""
CHIFRES = """
.c..........b.
.cc...65...bb.
..cb.6..5.ba..
...bb6655aa...
.....8766.....
....876655....
....87t655....
...877st655...
...877t6655...
...87st6655...
...8767s655...
..87776t6655..
.877766665555.
.443333222211.
......ts......
"""


def draw(grid):
    rows = [r for r in grid.strip("\n").split("\n")]
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                h = INK[c.lower() if c == "T" else c]
                im.putpixel((x + 1, y + 1 if len(rows) < 15 else y), tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    out = im.copy()
    for y in range(16):
        for x in range(16):
            if im.getpixel((x, y))[3]:
                continue
            near = [(x + i, y + j) for i in (-1, 0, 1) for j in (-1, 0, 1)]
            if any(0 <= a < 16 and 0 <= b < 16 and im.getpixel((a, b))[3] for a, b in near):
                out.putpixel((x, y), EDGE)
    return out


if len(sys.argv) > 1:
    for name, grid in (("a", CAVEIRA), ("b", CRANIO), ("c", CHIFRES)):
        draw(grid).save(Path(sys.argv[1]) / f"sino_{name}.png")
else:
    draw(CHIFRES).save(ITEMS / "james_bell.png")
    draw(CRANIO).save(ITEMS / "james_bell_skull.png")
