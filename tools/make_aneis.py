#!/usr/bin/env python3
"""Anéis: duas cores de joia novas (turquesa e rosa), que entram no sorteio como as outras, feitas do anel de safira
do jogo; e os ícones de canto simples do Anel do Destino (trevo) e do Anel do Conjurador (brilho).
Uso: python3 tools/make_aneis.py"""
import os
from PIL import Image

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../core/src/main/assets/sprites/')


def c(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


# cores da joia do anel de safira -> cores novas (brilho, cor, sombra)
GEMS = {'turquoise': ('ffffff', '1fe6c3', '0b8f7a'), 'rose': ('ffffff', 'ff3fc0', 'a80f77')}

ICONS = {
    'luck': (['.aa.aa.',
              '.aa.aa.',
              '...b...',
              '.aa.aa.',
              '.aa.aa.'], {'a': c('ffffff'), 'b': c('999999')}),
    'sorcery': (['...a...',
                 '...a...',
                 '..aaa..',
                 'aaaaabb',
                 '..abb..',
                 '...b...',
                 '...b...'], {'a': c('ff3fc0'), 'b': c('a80f77')}),
}


def ring(gem):
    im = Image.open(A + 'items/ring_sapphire.png').convert('RGBA')
    new = dict(zip((c('ffffff'), c('2a00ff'), c('1a0099')), map(c, gem)))
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p in new:
                im.putpixel((x, y), new[p])
    return im


def draw(rows, pal):
    im = Image.new('RGBA', (len(rows[0]), len(rows)))
    for y, r in enumerate(rows):
        for x, k in enumerate(r):
            if k != '.':
                im.putpixel((x, y), pal[k])
    return im


if __name__ == '__main__':
    for name, gem in GEMS.items():
        ring(gem).save(A + 'items/ring_%s.png' % name)
    for name, icon in ICONS.items():
        draw(*icon).save(A + 'item_icons/ring_%s.png' % name)
