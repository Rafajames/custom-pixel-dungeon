#!/usr/bin/env python3
"""Quadro de avisos da vila inicial (casas 12 e 13, linhas 15 e 16), com a madeira das casas e a neve da própria vila.
Também gera o
dos outros povoados (environment/custom_tiles/james_quadro.png e, para Caer Rhew, com neve). Rodar uma vez, na raiz, sobre a arte sem o quadro:

  git show 301adeb93:core/src/main/assets/dungeon/Town_tiles.png > /tmp/sem_quadro.png
  python3 tools/make_quadro_vila.py /tmp/sem_quadro.png
"""
import json
import sys
from PIL import Image

A = 'core/src/main/assets/dungeon/'
X, Y = 12, 15  # casa de cima, à esquerda
src = Image.open(sys.argv[1]).convert('RGBA')
snow = True
b = None

LIGHT, MID, DARK, EDGE = (102, 73, 31), (83, 61, 27), (61, 45, 23), (36, 26, 14)
SNOW, SNOW2, SNOW3 = (225, 239, 247), (202, 225, 237), (172, 197, 209)
PAPER, PAPER2, INK = (226, 218, 190), (196, 184, 148), (128, 112, 84)
RED, GOLD = (176, 40, 32), (214, 168, 60)


def box(x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            b.putpixel((x, y), c + (255,) if len(c) == 3 else c)


def board(with_snow):
    global b, snow
    b, snow = Image.new('RGBA', (32, 32), (0, 0, 0, 0)), with_snow
    draw()
    return b


def paper(x, y, w, h, pin, tone=PAPER, seal=False):
    box(x, y, x + w - 1, y + h - 1, tone)
    box(x, y + h - 1, x + w - 1, y + h - 1, PAPER2)
    for j in range(y + 2, y + h - 1, 2):
        box(x + 1, j, x + w - 2 - (j % 4 == 0), j, INK)
    b.putpixel((x + w // 2, y), pin + (255,))
    if seal:
        b.putpixel((x + w - 2, y + h - 2), RED + (255,))


def draw():
    # sombra no chão
    box(5, 28, 28, 29, (0, 0, 0, 70))
    # postes
    for x in (4, 25):
        box(x, 7, x + 2, 28, MID)
        box(x, 7, x, 28, LIGHT)
        box(x + 2, 7, x + 2, 28, DARK)
        if snow:
            box(x - 1, 28, x + 3, 28, SNOW2)
            box(x, 27, x + 1, 27, SNOW)
    # tábuas: o mesmo desenho da parede de troncos das casas
    box(6, 9, 25, 24, EDGE)
    for y in range(10, 24):
        c = (LIGHT, MID, DARK)[(y - 10) % 3]
        box(7, y, 24, y, c)
    for x, y in ((12, 11), (19, 14), (10, 17), (21, 20), (15, 23)):
        b.putpixel((x, y), DARK + (255,))
    # telhadinho com neve
    box(2, 6, 29, 8, DARK)
    box(2, 6, 29, 6, LIGHT)
    box(2, 8, 29, 8, EDGE)
    if snow:
        box(3, 3, 28, 5, SNOW)
        box(5, 2, 13, 2, SNOW)
        box(17, 2, 25, 2, SNOW)
        box(2, 5, 29, 5, SNOW2)
        for x in (4, 5, 11, 12, 13, 20, 27):
            b.putpixel((x, 6), SNOW3 + (255,))
    else:
        box(3, 4, 28, 5, MID)
        box(4, 3, 27, 3, LIGHT)
    paper(8, 11, 5, 6, RED)
    paper(14, 10, 5, 8, GOLD, seal=True)
    paper(20, 12, 4, 5, RED, PAPER2)
    paper(9, 18, 4, 5, GOLD, PAPER2)
    paper(15, 19, 6, 4, RED)


src.alpha_composite(board(True), (X * 16, Y * 16))
src.save(A + 'Town_tiles.png')
for name, s in (('james_quadro', False), ('james_quadro_neve', True)):
    board(s).save('core/src/main/assets/environment/custom_tiles/' + name + '.png')

# o quadro é sólido, como a placa e os móveis
text = open(A + 'dungeon.json', encoding='utf8').read()
d = json.loads(text)


def town(o):
    if isinstance(o, dict):
        if 'Town' in o and 'custom_layout' in o['Town']:
            return o['Town']['custom_layout']
        for v in o.values():
            r = town(v)
            if r:
                return r


m = town(d)['map']
for y in (Y, Y + 1):
    for x in (X, X + 1):
        m[y * 32 + x] = 23
open(A + 'dungeon.json', 'w', encoding='utf8').write(json.dumps(d, indent=2, ensure_ascii=False) + text[len(text.rstrip('\n')):])
