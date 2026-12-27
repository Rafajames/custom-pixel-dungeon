#!/usr/bin/env python3
"""Ícones dos talentos do Alquimista (James 27/12), no padrão dos talentos do Shattered: fundo de uma cor, um sprite de
verdade do jogo e uma marca com contorno preto no canto. Rodar na raiz do repositório."""
from PIL import Image

from make_druida_icons import base, grid, paste, ITEMS, TAL

K, W = (0, 0, 0), (255, 255, 255)
BLACK, BLUE, GREEN, RED, PURPLE, BROWN = (0, 0, 0), (0, 160, 255), (0, 88, 38), (120, 16, 24), (74, 36, 110), (92, 60, 30)
Y, O, R = (255, 255, 90), (255, 170, 30), (238, 80, 0)

# marcas de canto (até 8x8)
FLASK = '''
..kkkk..
..kwwk..
.kkw.kk.
.kw..wk.
kwcccdwk
kwccddwk
.kwwwwk.
..kkkk..
'''
PLUS = '''
..kkkk.
..kcck.
kkkcckkk
kcccccck
kcccccck
kkkcckkk
..kcck..
..kkkk..
'''
UP = '''
...kk...
..kcck..
.kcccck.
kcccccck
kkkcckkk
..kcck..
..kcck..
..kkkk..
'''
DROP = '''
...k....
..kck...
..kck...
.kccck..
.kccdck.
.kcddck.
..kcck..
...kk...
'''


def pal(c, d=None):
    return {'k': K, 'w': (225, 225, 225), '.': K, 'c': c, 'd': d or c}


def pot(bg, name, ox=2, oy=1):
    return paste(base(bg), ITEMS + name + '.png', ox, oy)


def ring(im):
    for cor, pts in ((R, ((0, 8), (1, 7), (15, 8), (14, 7), (2, 12), (13, 12))),
                     (O, ((0, 9), (1, 8), (15, 9), (14, 8), (1, 11), (14, 11), (3, 12), (12, 12), (4, 13), (11, 13))),
                     (Y, ((0, 10), (1, 9), (1, 10), (15, 10), (14, 9), (14, 10), (2, 11), (13, 11), (5, 13), (6, 13), (7, 13), (8, 13), (9, 13), (10, 13)))):
        for p in pts:
            im.putpixel(p, cor + (255,))
    return im


def back(im):
    for p in ((12, 6), (13, 6), (2, 6), (3, 6)):
        im.putpixel(p, R + (255,))
    return im


def meal():
    im = Image.open(TAL + 'natures_bounty.png').convert('RGBA')
    #tira a maçã espelhando o lado esquerdo do prato, como no Chá de Ervas da Druida
    for y in range(7, 15):
        for x in range(9, 16):
            im.putpixel((x, y), im.getpixel((16 - x, y)))
    return grid(im, FLASK, pal((60, 220, 60), (20, 150, 40)), 8, 8)


def nose():
    im = Image.open(TAL + 'tested_hypothesis.png').convert('RGBA')
    bg = im.getpixel((14, 2))
    for y in range(8, 15):
        for x in range(6, 16):
            if x > 6 or y > 13:
                im.putpixel((x, y), bg)
    return grid(im, FLASK, pal((255, 90, 200), (190, 40, 140)), 8, 8)


def shield():
    im = Image.open(TAL + 'backup_barrier.png').convert('RGBA')
    return grid(im, FLASK, pal((255, 0, 40), (180, 0, 30)), 4, 3)


def hero():
    im = back(base(BLACK))
    h = Image.open('core/src/main/assets/sprites/chars/james_hero_alchemist.png').convert('RGBA').crop((0, 16, 16, 31))
    return ring(paste(im, h, 0, 0))


ICONS = {
    'herb_meal': meal,
    'nose': nose,
    'sticky_acid': lambda: grid(pot(GREEN, 'brew_caustic', 1, 1), DROP, pal((155, 219, 60), (90, 160, 30)), 9, 8),
    'emergency': shield,
    'manifest': lambda: ring(paste(back(base(BLACK)), ITEMS + 'potion_amber.png', 2, 1)),
    'harvest': lambda: grid(paste(base(PURPLE), ITEMS + 'bones.png', 1, 1), FLASK, pal((190, 90, 255), (120, 40, 190)), 8, 8),
    'steady_hand': lambda: grid(pot(BLUE, 'potion_golden', 1, 1), PLUS, pal((60, 255, 60)), 8, 8),
    'tanned': lambda: grid(paste(base(RED), ITEMS + 'armor_leather.png', 1, 1), DROP, pal(O, Y), 9, 8),
    'big_alembic': lambda: grid(paste(base(BLACK), ITEMS + 'artifact_toolkit.png', 0, 1), PLUS, pal((255, 207, 50)), 8, 8),
    'double_sip': lambda: paste(pot(BROWN, 'potion_azure', 0, 0), ITEMS + 'potion_crimson.png', 4, 2),
    'good_draught': lambda: grid(pot(GREEN, 'potion_crimson', 1, 1), PLUS, pal((255, 0, 0)), 8, 8),
    'living_element': hero,
    'unstable': lambda: grid(paste(pot(PURPLE, 'potion_jade', 0, 0), ITEMS + 'brew_infernal.png', 4, 2), '.y.\nyYy\n.y.', {'y': (255, 207, 50), 'Y': (255, 255, 200)}, 12, 0),
    'reinforced': lambda: grid(pot(RED, 'brew_caustic', 1, 1), UP, pal((255, 207, 50)), 8, 8),
    'no_waste': lambda: grid(paste(base(BLACK), ITEMS + 'bones.png', 1, 1), DROP, pal((155, 219, 60), (90, 160, 30)), 8, 8),
}

if __name__ == '__main__':
    for nome, f in ICONS.items():
        f().save(TAL + 'james_al_' + nome + '.png')
