#!/usr/bin/env python3
"""Anel da Sorte (trevo) e Anel da Magia (lua): gema e ícone do canto próprios.
Partem do anel comum do Shattered (ring_sapphire.png): o aro é o mesmo, só a gema muda.
Uso: python3 tools/make_aneis.py"""
import os
from PIL import Image

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../core/src/main/assets/sprites/')
OUT = (0, 0, 0, 0x66)  # contorno dos anéis do Shattered


def c(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


LUCK = {'w': c('d8ffb0'), 'a': c('4fe03a'), 'b': c('1f9a2c'), 'd': c('0c5a20')}
MAGIC = {'w': c('ffffff'), 'a': c('f09bff'), 'b': c('c04be6'), 'd': c('74209e')}

GEM_LUCK = ['.wa..wa',
            '.aabbab',
            '..addb.',
            '.aabbbb',
            '...bb..']
GEM_MAGIC = ['...ww..',
             '.w....a',
             '.aa..ab',
             '.abaabb',
             '..bbbd.']
ICON_LUCK = ['.aa.aa.',
             'aaabaaa',
             '.abbba.',
             'aaabaaa',
             '.aa.ab.',
             '...b...',
             '..b....']
ICON_MAGIC = ['..aaa..',
              '.aa....',
              'aa...w.',
              'aa..www',
              'aab..w.',
              '.aabbb.',
              '..bbb..']


def draw(rows, pal):
    im = Image.new('RGBA', (len(rows[0]), len(rows)))
    for y, r in enumerate(rows):
        for x, k in enumerate(r):
            if k != '.':
                im.putpixel((x, y), pal[k])
    return im


def ring(gem, pal):
    base = Image.open(A + 'items/ring_sapphire.png').convert('RGBA')
    band = base.crop((0, 4, 8, 10))
    g = draw(gem, pal)
    h = 1 + g.height
    im = Image.new('RGBA', (8, h + 6))
    im.paste(band, (0, h))
    for y in range(g.height):
        for x in range(g.width):
            if g.getpixel((x, y))[3]:
                im.putpixel((x, y + 1), g.getpixel((x, y)))
    solid = {(x, y) for x in range(8) for y in range(h + 6) if im.getpixel((x, y))[3] == 255}
    for y in range(h + 1):
        for x in range(8):
            if (x, y) not in solid and any((x + i, y + j) in solid for i in (-1, 0, 1) for j in (-1, 0, 1)):
                im.putpixel((x, y), OUT)
    return im


if __name__ == '__main__':
    ring(GEM_LUCK, LUCK).save(A + 'items/james_ring_luck.png')
    ring(GEM_MAGIC, MAGIC).save(A + 'items/james_ring_sorcery.png')
    draw(ICON_LUCK, LUCK).save(A + 'item_icons/ring_luck.png')
    draw(ICON_MAGIC, MAGIC).save(A + 'item_icons/ring_sorcery.png')
