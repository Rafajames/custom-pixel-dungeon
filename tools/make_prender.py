#!/usr/bin/env python3
"""Desenhos de "prender quem chega perto": vinhas da Druida e armadilha de urso do Besteiro.

Cores tiradas do Shattered: vinha = Rot Lasher (sprites/chars/rot_lasher.png), folhas e terra = Earthroot,
ferro e madeira = armadilha de item e boneco de madeira (reclaim_trap.png, ninja_log.png).
"""
import os
from PIL import Image

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "core/src/main/assets")
COR = {"k": "1a1a1a", "d": "555555", "m": "7c7c7c", "l": "9e9e9e", "h": "dddddd",
       "w": "7e5822", "b": "523518", "t": "67583d", "e": "4d3d2e"}


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def curva(p, n=14):
    """linha suave que passa pelos pontos"""
    q = [p[0]] + p + [p[-1]]
    out = []
    for i in range(1, len(q) - 2):
        a, b, c, d = q[i - 1:i + 3]
        for s in range(n):
            t = s / n
            out.append(tuple(0.5 * (2 * b[k] + (c[k] - a[k]) * t + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t * t
                                    + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * t ** 3) for k in (0, 1)))
    return out + [p[-1]]


VW, VH = 24, 14
FRENTE = [[(3, 13), (2, 10), (5, 8), (10, 9), (15, 9), (19, 7), (20, 4), (18, 3)],
          [(20, 13), (20, 11), (15, 12), (9, 12), (5, 10), (3, 6), (4, 3), (6, 4)]]
TRAS = [[(8, 13), (6, 9), (6, 4), (8, 1), (10, 2)], [(16, 13), (18, 9), (17, 4), (15, 1)]]
FOLHAS = {0: [(0.75, 1, 1)], 1: [(0.8, -1, 0)]}


def vinha(caminhos, quanto, balanco=0):
    im = Image.new("RGBA", (VW, VH))
    px = im.load()

    def ponto(x, y, c):
        if 0 <= x < VW and 0 <= y < VH:
            px[x, y] = rgb(c)

    for n, p in enumerate(caminhos):
        pts = curva(p)
        ate = int(len(pts) * quanto)
        if ate < 2:
            continue
        cel = []
        for i, (x, y) in enumerate(pts[:ate]):
            if balanco and i > len(pts) * 0.75:
                y -= 1
            c = (round(x), round(y))
            if not cel or cel[-1] != c:
                cel.append(c)
        for x, y in cel:
            for dx, dy in ((1, 0), (-1, 0), (0, -1), (0, 1)):
                ponto(x + dx, y + dy, "33391d")
        for i, (x, y) in enumerate(cel):
            ponto(x, y, "a4b05c" if i % 4 else "6a723d")
        for f, dx, dy in FOLHAS[n]:
            if quanto >= f + 0.15:
                x, y = pts[int(len(pts) * f)]
                x, y = round(x) + dx, round(y) + dy * 2
                ponto(x, y, "197b30")
                ponto(x + 1, y, "197b30")
                ponto(x, y + 1, "156628")
    return im


def terra(im, xs):
    for i, x in enumerate(xs):
        for dx in (-1, 0, 1, 2):
            if 0 <= x + dx < im.width:
                im.putpixel((x + dx, im.height - 1), rgb(COR["t" if (dx + i) % 2 else "e"]))


ABERTA = """
....h...h..h...h....
...khk.khkkhk.khk...
..kmmmmmmmmmmmmmmk..
.kmk..bbbbbbbb..kmk.
.kmk.bwwwwwwwwb.kmk.
.kdk.bwwwwwwwwb.kdk.
.kdkh.hbbbbbbh.hkdk.
.kddllllllllllllddk.
..kddddddddddddddk..
...kkkkkkkkkkkkkk...
"""
MEIO_F = """
....................
....................
....................
....................
...h..h..h..h..h....
..klkklkklkklkklkk..
.kmmllllllllllllmmk.
.kdkkkkkkkkkkkkkkdk.
..kwwwwwwwwwwwwwwk..
..kkkkkkkkkkkkkkkk..
"""
MEIO_T = """
....................
...h..h..h..h..h....
..klkklkklkklkklkk..
.kmmmmmmmmmmmmmmmmk.
.kdkkkkkkkkkkkkkkdk.
..kdk..........kdk..
...kdk........kdk...
....................
....................
....................
"""
FECHADA_F = """
....................
....................
.....h..h..h..h.....
....klkklkklkklk....
...kmllllllllllmk...
...kdkkkkkkkkkkdk...
..kdk..........kdk..
..kdk..........kdk..
..kbwwwwwwwwwwwwbk..
...kkkkkkkkkkkkkk...
"""
FECHADA_T = """
.....kkkkkkkkkk.....
....kmmmmmmmmmmk....
....kdddddddddddk...
....khkkhkkhkkhk....
...kd.h..h..h..dk...
...kd..........dk...
..kd............dk..
....................
....................
....................
"""


def peca(texto):
    linhas = texto.strip("\n").split("\n")
    im = Image.new("RGBA", (20, 10))
    for y, l in enumerate(linhas):
        assert len(l) == 20, (y, l)
        for x, c in enumerate(l):
            if c != ".":
                im.putpixel((x, y), rgb(COR[c]))
    return im


def folha(linhas, w, h):
    im = Image.new("RGBA", (w * len(linhas[0]), h * len(linhas)))
    for y, l in enumerate(linhas):
        for x, q in enumerate(l):
            im.paste(q, (x * w, y * h))
    return im


def main():
    cresce = [0.18, 0.36, 0.55, 0.75, 0.9, 1, 1]
    frente, tras = [], []
    for i, q in enumerate(cresce):
        b = 1 if i == 6 else 0
        f, t = vinha(FRENTE, q, b), vinha(TRAS, q, b)
        terra(f, (3, 20))
        terra(t, (8, 16))
        frente.append(f)
        tras.append(t)
    folha([frente, tras], VW, VH).save(os.path.join(RAIZ, "effects/james_vines.png"))

    aberta, nada = peca(ABERTA), Image.new("RGBA", (20, 10))
    subindo = []
    for falta in (7, 5, 2):
        q = Image.new("RGBA", (20, 10))
        q.paste(aberta.crop((0, 0, 20, 10 - falta)), (0, falta))
        for x in range(2, 18):
            if (x * 7 + falta) % 5 < 3:
                q.putpixel((x, 9), rgb(COR["t" if x % 2 else "e"]))
        for x, y in ((1, 8), (18, 8), (4 + falta % 3, 9 - falta), (14, 8 - falta)):
            q.putpixel((x, max(0, y)), rgb(COR["t"]))
        subindo.append(q)
    folha([subindo + [aberta, peca(MEIO_F), peca(FECHADA_F)], [nada] * 4 + [peca(MEIO_T), peca(FECHADA_T)]],
          20, 10).save(os.path.join(RAIZ, "effects/james_bear_trap.png"))

    icone = Image.new("RGBA", (16, 16))
    icone.paste(aberta.crop((0, 0, 8, 10)), (0, 3))
    icone.paste(aberta.crop((12, 0, 20, 10)), (8, 3))
    icone.save(os.path.join(RAIZ, "interfaces/hero_icons/james_bear_trap.png"))


if __name__ == "__main__":
    main()
