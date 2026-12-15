#!/usr/bin/env python3
"""Desenha a Aljava (7 versões: uma flecha por tipo liberado no arco) e o ícone das Flechas no chão.
Uso: python3 tools/make_quiver.py  (grava em core/src/main/assets/sprites/items/)"""
from PIL import Image
import os, sys

OUT = sys.argv[1] if len(sys.argv) > 1 else 'core/src/main/assets/sprites/items'
K = (0, 0, 0, 255)

def hx(c):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255, 255)

# cores das penas: comum (sem cor) e os poderes do arco, na ordem em que o arco libera
FLETCH = [0xE8E8F0, 0x66EE55, 0x99E6FF, 0xFFE066, 0xFF7722, 0xFF3344, 0xCC77FF]
SHAFT = hx(0x9A6A3A)

def shade(c, f):
    r, g, b, a = c
    return (min(255, int(r * f)), min(255, int(g * f)), min(255, int(b * f)), 255)

def quiver(n):
    """aljava de couro em pé; n flechas saem da boca, uma por tipo, com a pena na cor do tipo"""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = im.load()
    body, hi, lo, dark = hx(0x82552D), hx(0xA8743E), hx(0x5E3C1E), hx(0x2E1C0E)
    gold, goldd = hx(0xE0B048), hx(0xA87C28)
    shaft = hx(0xC8C8D2)
    # flechas: lado a lado, centradas na boca (x 4..11), penas em alturas alternadas
    xs = [8 - (n + 1) // 2 + k + (1 if n % 2 == 0 else 0) for k in range(n)]
    if n == 7: xs = [4 + k for k in range(7)]
    for k, x in enumerate(xs):
        top = 1 if k % 2 == 0 else 2
        c = hx(FLETCH[k])
        px[x, top] = c
        px[x, top + 1] = c
        px[x, top + 2] = shade(c, 0.72)
        for y in range(top + 3, 7):
            px[x, y] = shaft
    # contorno das flechas
    for y in range(7):
        for x in range(16):
            if px[x, y][3] and px[x, y] != K:
                for a, b in ((x - 1, y), (x + 1, y), (x, y - 1)):
                    if 0 <= a < 16 and 0 <= b and px[a, b][3] == 0:
                        px[a, b] = K
    # corpo (couro), mais largo em cima, arredondado embaixo
    rows = {6: (3, 12), 7: (3, 12), 8: (3, 12), 9: (3, 12), 10: (3, 12), 11: (4, 11), 12: (4, 11), 13: (4, 11), 14: (5, 10), 15: (6, 9)}
    for y, (a, b) in rows.items():
        for x in range(a, b + 1):
            edge = x == a or x == b or y == 15
            px[x, y] = K if edge else (hi if x == a + 1 else (lo if x >= b - 2 else body))
    # boca: debrum dourado e o fundo escuro entre as flechas
    for x in range(4, 12):
        px[x, 6] = K
        px[x, 7] = gold if x < 9 else goldd
    # alça dourada na diagonal
    for x, y in [(5, 9), (6, 10), (7, 11), (8, 12), (9, 13)]:
        px[x, y] = gold if x < 8 else goldd
    return im

def arrows():
    """flechas no chão: 2 flechas finas cruzadas na diagonal, do tamanho dos dardos do Shattered"""
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = im.load()
    tip, tipd = hx(0xE6E6EE), hx(0xA8A8B4)
    fl, fld = hx(0xE8E8F0), hx(0xB4B4C0)
    def one(ox, oy, length):
        # ponta em cima à direita, pena embaixo à esquerda
        pts = []
        for i in range(length):
            pts.append((ox + i, oy - i))
        for i, (x, y) in enumerate(pts):
            if i == length - 1: c = tip
            elif i == length - 2: c = tipd
            elif i <= 1: c = fl if i == 0 else fld
            else: c = SHAFT
            px[x, y] = c
        # penas para os lados no começo
        x0, y0 = pts[0]
        px[x0, y0 - 1] = fl; px[x0 + 1, y0 + 1] = fld
        px[x0 - 1, y0] = fl if px[x0 - 1, y0][3] == 0 else px[x0 - 1, y0]
        # ponta mais larga
        xt, yt = pts[-1]
        px[xt - 1, yt] = tipd; px[xt, yt + 1] = tipd
    one(3, 13, 10)
    one(5, 14, 9)
    # contorno preto
    pts = [(x, y) for y in range(16) for x in range(16) if px[x, y][3]]
    for x, y in pts:
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                a, b = x + dx, y + dy
                if 0 <= a < 16 and 0 <= b < 16 and px[a, b][3] == 0:
                    px[a, b] = K
    return im

for t in range(7):
    quiver(t + 1).save(os.path.join(OUT, 'james_quiver_%d.png' % t))
arrows().save(os.path.join(OUT, 'james_arrows.png'))
