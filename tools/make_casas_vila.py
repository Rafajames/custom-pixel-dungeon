#!/usr/bin/env python3
"""Casas da alquimista e do Mestre Teobaldo na vila inicial, montadas só com móveis que a vila já tem
e com os ícones das pedras rúnicas. Rodar uma vez, na raiz do repositório, sobre a arte original:

  git show 6892b64:core/src/main/assets/dungeon/Town_tiles.png > /tmp/original.png
  python3 tools/make_casas_vila.py /tmp/original.png
"""
import sys
from PIL import Image

A = 'core/src/main/assets/'
OUT = A + 'dungeon/Town_tiles.png'
src = Image.open(sys.argv[1]).convert('RGBA')
img = src.copy()


def paste(im, x, y):
    img.alpha_composite(im, (x, y))


# estantes da loja (linha 18, colunas 19 a 23)
shelf = [src.crop((304 + 16 * k, 288, 320 + 16 * k, 304)) for k in range(5)]


def flask(x):
    """frasco pequeno da estante da loja, sem o fundo de madeira"""
    im = src.crop((x, 291, x + 5, 297))
    for i in range(5):
        for j in range(6):
            r, g, b, _ = im.getpixel((i, j))
            if max(r, g, b) < 125 and max(r, g, b) - min(r, g, b) < 60:
                im.putpixel((i, j), (0, 0, 0, 0))
    return im


GOLD, RED, BLUE = flask(322), flask(326), flask(330)

# barril ao lado da casa (sem a parede de trás): primeira e última coluna de cada linha
barrel = Image.new('RGBA', (7, 12), (0, 0, 0, 0))
for j, (a, b) in enumerate([(2, 5), (1, 6), (0, 6), (0, 6), (0, 6), (1, 6), (1, 6), (1, 6), (1, 6), (1, 6), (1, 5), (2, 4)]):
    for i in range(a, b + 1):
        c = src.getpixel((193 + i, 227 + j))
        if j < 7 or max(c[:3]) < 140:  # sem a neve do chão
            barrel.putpixel((i, j), c)

# mesa do Teobaldo sem o jantar, para a alquimista
table = src.crop((65, 353, 95, 366))
for x in range(15, 27):
    for y in range(0, 9):
        table.putpixel((x, y), table.getpixel((2 + (x - 15) % 6, max(y, 1))))
for x in range(8, 13):  # velas
    for y in range(0, 3):
        table.putpixel((x, y), table.getpixel((3 + (x - 8) % 4, max(y, 1))))
for y in range(10, 13):  # o piso de madeira entre os pés vira sombra
    for x in range(30):
        if x not in (3, 4, 25, 26):
            table.putpixel((x, y), (0, 0, 0, 90 if 2 < x < 27 and y < 12 else 0))


def stone(mark):
    """pedra rúnica pequena, com as cores do ícone (sprites/items/stone_*.png)"""
    colors = {'L': (92, 92, 92, 255), 'G': (62, 62, 62, 255), 'D': (28, 28, 28, 255), 'O': mark}
    im = Image.new('RGBA', (5, 4), (0, 0, 0, 0))
    for j, row in enumerate((' LLG ', 'LGOGD', 'GOGGD', ' DDD ')):
        for i, c in enumerate(row):
            if c != ' ':
                im.putpixel((i, j), colors[c])
    return im


ORANGE, SKY = (224, 122, 44, 255), (88, 200, 240, 255)

# alquimista: a casa comprida de pedra (colunas 8 a 10, linhas 6 a 14)
for k, col in ((1, 8), (2, 9), (4, 10)):
    paste(shelf[k], col * 16, 96)
for f, x in ((RED, 132), (GOLD, 139), (BLUE, 148)):  # na bancada
    paste(f, x, 113)
paste(table, 129, 177)  # balcão, linha 11
for f, x in ((BLUE, 133), (RED, 141), (GOLD, 150)):
    paste(f, x, 175)
paste(barrel, 131, 211)
paste(barrel, 166, 211)

# Mestre Teobaldo: a casa da bola de cristal (colunas 4 a 8, linhas 21 a 24)
for col, order in ((4, (ORANGE, SKY, SKY, ORANGE)), (8, (SKY, ORANGE, ORANGE, SKY))):
    paste(shelf[0], col * 16, 336)
    for (x, y), mark in zip(((2, 5), (8, 5), (3, 12), (9, 12)), order):
        paste(stone(mark), col * 16 + x, 336 + y)
paste(stone(ORANGE), 72, 356)
paste(stone(SKY), 78, 358)

img.save(OUT)
