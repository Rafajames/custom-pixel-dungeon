#!/usr/bin/env python3
"""Anel do Destino e Anel do Conjurador: o desenho é o anel do jogo (ring_sapphire.png), só com outra cor de joia
(turquesa e rosa, que nenhum outro usa), e um ícone de canto próprio (dado e varinha).
Uso: python3 tools/make_aneis.py"""
import os
from PIL import Image

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../core/src/main/assets/sprites/')


def c(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


# cores da joia do anel de safira -> cores novas (brilho, cor, sombra)
GEMS = {'luck': ('ffffff', '1fe6c3', '0b8f7a'), 'sorcery': ('ffffff', 'ff3fc0', 'a80f77')}

ICONS = {
    # dado: a sorte e o destino
    'luck': (['.wwwww.',
              'wkwwwkw',
              'wwwwwww',
              'wwwkwww',
              'wwwwwww',
              'wkwwwkw',
              '.wwwww.'], {'w': c('ffffff'), 'k': c('222222')}),
    # varinha soltando magia: quem conjura
    'sorcery': (['....p..',
                 '...pwp.',
                 '....p.p',
                 '...b...',
                 '..b....',
                 '.b.....',
                 'b......'], {'w': c('ffffff'), 'p': c('ff3fc0'), 'b': c('c98a3d')}),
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
        ring(gem).save(A + 'items/james_ring_%s.png' % name)
        draw(*ICONS[name]).save(A + 'item_icons/ring_%s.png' % name)
