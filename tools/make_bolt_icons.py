#!/usr/bin/env python3
"""Ícones dos poderes da besta do Besteiro: o virote do jogo (james_bolts.png, a seta do
Shattered virada virote) pintado na cor de cada elemento, com um detalhe do efeito.
Uso: python3 tools/make_bolt_icons.py [pasta_de_saida]"""
import os, sys
from PIL import Image

ROOT = os.path.join(os.path.dirname(__file__), '..', 'core', 'src', 'main', 'assets', 'sprites', 'items')
OUT = sys.argv[1] if len(sys.argv) > 1 else ROOT
BOLT = Image.open(os.path.join(ROOT, 'james_bolts.png')).convert('RGBA')

def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)

# contorno, escuro, médio, claro de cada elemento
RAMP = {
    31: ('143012', '2c6a24', '48a83a', '7fe06a'),   # perfurante: verde
    35: ('123c58', '2a78a8', '5ab8e8', 'a8ecff'),   # gelo: azul
    36: ('5a3c06', '9a7010', 'd4a017', 'ffe066'),   # chuva: dourado
    37: ('8a3a04', 'c56f06', 'fec207', 'fffa60'),   # dragão: laranja
    44: ('2e0f4a', '5e2a8e', '9a4ad6', 'cc77ff'),   # salto: roxo
}
# madeira e contorno do virote -> rampa do elemento; a ponta de metal fica
WOOD = {'000000': 0, '4d2a13': 1, '6c3c1a': 2, '735538': 2, '8c6845': 3, 'a67c52': 3}

def bolt(power, scale_head=None):
    r = RAMP[power]
    im = Image.new('RGBA', BOLT.size, (0, 0, 0, 0))
    for y in range(BOLT.height):
        for x in range(BOLT.width):
            p = BOLT.getpixel((x, y))
            if p[3] == 0: continue
            k = '%02x%02x%02x' % p[:3]
            im.putpixel((x, y), rgb(r[WOOD[k]]) if k in WOOD else p)
    return im

def dot(im, x, y, h):
    if 0 <= x < 16 and 0 <= y < 16 and im.getpixel((x, y))[3] == 0:
        im.putpixel((x, y), rgb(h))

def make(power):
    r = RAMP[power]
    if power == 36:
        # chuva: três virotes pequenos caindo
        im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        mini = ['..mm', '.mdm', 'ldd.', 'll..']  # m metal, d escuro, l claro
        cols = {'m': 'c6c6ce', 'd': r[1], 'l': r[3]}
        for ox, oy in ((1, 1), (8, 3), (3, 9), (10, 10)):
            for yy, row in enumerate(mini):
                for xx, c in enumerate(row):
                    if c != '.': im.putpixel((ox + xx, oy + yy), rgb(cols[c]))
            # rastro dourado atrás
            dot(im, ox - 1, oy + 4, r[2])
        return im
    im = bolt(power)
    if power == 31:
        # redemoinho verde e branco em volta do corpo
        for i, (x, y) in enumerate([(3, 7), (8, 11), (5, 5), (10, 9), (7, 3), (12, 7), (9, 1), (14, 5)]):
            dot(im, x, y, 'ffffff' if i % 2 else r[3])
    elif power == 35:
        for x, y in [(1, 6), (3, 3), (5, 2), (0, 13), (6, 13), (8, 12)]:
            dot(im, x, y, 'ffffff' if (x + y) % 2 else r[3])
    elif power == 37:
        for x, y, c in [(2, 6, 3), (3, 5, 2), (4, 4, 3), (1, 8, 2), (5, 13, 3), (6, 12, 2), (8, 12, 3), (0, 15, 1)]:
            dot(im, x, y, r[c])
    elif power == 44:
        # arco do salto, em pontinhos
        for x, y in [(1, 4), (2, 2), (4, 1), (6, 1), (14, 12), (13, 14)]:
            dot(im, x, y, r[3])
    return im

if __name__ == '__main__':
    for p in (31, 35, 36, 37, 44):
        make(p).save(os.path.join(OUT, 'james_power_%d.png' % p))
    print('ok')
