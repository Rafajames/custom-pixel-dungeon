#!/usr/bin/env python3
"""Alquimista (27/12): ícones dos dois mestres, das 3 habilidades da coroa e dos 9 talentos delas, do especial, a armadura
da coroa e a medalha. Tudo com figuras que já estão no jogo. Rodar na raiz do repositório."""
from PIL import Image

from make_druida_icons import base, grid, paste, ITEMS, TAL

A = 'core/src/main/assets/'
UI = A + 'interfaces/'
K, W = (0, 0, 0), (255, 255, 255)
GREEN, PURPLE, BLUE, BROWN, RED = (0, 88, 38), (74, 36, 110), (44, 70, 120), (92, 60, 30), (120, 16, 24)
Y, O, R = (255, 255, 90), (255, 170, 30), (238, 80, 0)

MARK_A = ('''
...kk...
..kYYk..
.kYYYYk.
kYYYYYYk
.kkYYkk.
..kYYk..
..kkkk..
''', {'k': K, 'Y': (255, 232, 40)})
MARK_B = ('''
...kkkk.
..kOOOk.
.kOOOk..
kOOOOOk.
.kkOOk..
.kOOk...
kOOk....
.kk.....
''', {'k': K, 'O': (255, 158, 32)})
MARK_C = ('''
.kk.kk..
krRkrrk.
krrrrrk.
.krrrk..
..krk...
...k....
''', {'k': K, 'r': (232, 32, 48), 'R': (255, 140, 150)})


def small(name, s=0.6):
    im = Image.open(ITEMS + name + '.png').convert('RGBA')
    im = im.crop(im.getbbox())
    return im.resize((max(1, round(im.width * s)), max(1, round(im.height * s))), Image.NEAREST)


CAULDRON = '''
................
................
................
..kkkkkkkkkkkk..
.kaAAaaAaaaAAak.
.kkkkkkkkkkkkkk.
..kgGgggggggdk..
.kgGGgggggggddk.
.kgGggggggggddk.
.kgGggggggggddk.
.kggggggggggddk.
..kgggggggdddk..
...kkddddddkk...
...koOkkkkOok...
..koYOooooOYok..
..kkkkkkkkkkkk..
'''
FLASK_S = '''
.kbk.
.kwk.
kwcwk
kcCck
kcccK
.kkk.
'''


def flask(im, x, y, c, C):
    return grid(im, FLASK_S.replace('K', 'k'), {'k': K, 'b': (150, 100, 60), 'w': (225, 225, 230), 'c': c, 'C': C}, x, y)


FIRE = ((255, 140, 20), (255, 220, 90))
ICE = ((90, 210, 255), (210, 246, 255))
TOX = ((110, 200, 50), (200, 240, 110))
PINK = ((230, 60, 170), (255, 160, 220))


def cauldron():
    im = base(GREEN)
    grid(im, CAULDRON, {'k': K, 'g': (92, 92, 104), 'G': (150, 150, 162), 'd': (58, 58, 70), 'a': (120, 200, 40), 'A': (200, 246, 110),
                        'o': R, 'O': O, 'Y': Y})
    for x, y, c in ((4, 1, (155, 219, 60)), (5, 1, (155, 219, 60)), (9, 0, (200, 246, 110)), (11, 2, (155, 219, 60)), (7, 2, (200, 246, 110)), (12, 1, (155, 219, 60))):
        im.putpixel((x, y), c + (255,))
    return im


def rain():
    im = base(BLUE)
    for x, y, c in ((0, 1, FIRE), (6, 5, ICE), (11, 0, TOX)):
        flask(im, x, y + 3, *c)
        for i in range(0, 3):
            if y + 2 - i >= 0:
                im.putpixel((x + 2, y + 2 - i), (200, 214, 240, 255))
    for x, y in ((2, 13), (5, 12), (13, 12), (12, 14), (8, 14), (3, 14)):
        im.putpixel((x, y), (225, 232, 250, 255))
    return im


def distill():
    im = base(PURPLE)
    paste(im, ITEMS + 'artifact_toolkit.png', 0, 2)
    return grid(im, '..y..\n.yYy.\nyYWYy\n.yYy.\n..y..', {'y': (255, 170, 30), 'Y': (255, 240, 110), 'W': W}, 10, 0)


def ring(im):
    for cor, pts in ((R, ((0, 7), (15, 7), (1, 6), (14, 6))), (O, ((0, 8), (1, 7), (15, 8), (14, 7), (1, 10), (14, 10), (3, 12), (12, 12))),
                     (Y, ((0, 9), (1, 9), (1, 8), (15, 9), (14, 9), (14, 8), (2, 11), (13, 11), (2, 10), (13, 10), (4, 13), (5, 13), (6, 14), (7, 14), (8, 14), (9, 14), (10, 13), (11, 13)))):
        for p in pts:
            im.putpixel(p, cor + (255,))
    return im


def elixirist():
    #o cálice: a mesma poção da Cura, com o elemento girando
    return ring(paste(base(RED), ITEMS + 'potion_crimson.png', 2, 0))


def mixer():
    im = paste(base(BROWN), ITEMS + 'potion_jade.png', 0, 0)
    paste(im, ITEMS + 'potion_amber.png', 4, 3)
    return grid(im, '.y.\nyWy\n.y.', {'y': (255, 207, 50), 'W': W}, 12, 1)


def special():
    """três frascos ácidos em cadeia"""
    im = Image.new('RGBA', (16, 16))
    f = Image.open(ITEMS + 'brew_caustic.png').convert('RGBA')
    f = f.crop(f.getbbox())
    im.alpha_composite(f.crop((0, 0, min(16, f.width), min(16, f.height))), (0, 0))
    g = {'k': K, 'g': (155, 219, 60), 'G': (214, 250, 140)}

    def put(s, x0, y0):
        for y, r in enumerate(s.strip('\n').split('\n')):
            for x, ch in enumerate(r):
                if ch != '.' and x0 + x < 16 and y0 + y < 16:
                    im.putpixel((x0 + x, y0 + y), g[ch] + (255,))
    put('.kkk.\nkgGgk\nkGggk\nkgggk\n.kkk.', 11, 5)
    put('.kkk.\nkgGgk\nkGggk\nkgggk\n.kkk.', 7, 11)
    return im


SMALL = ['.gg....', 'gGgg...', 'gggg.g.', '.gg.gGg', '.....g.', '..gg...', '..gG...']


def small_special():
    im = Image.new('RGBA', (7, 7))
    for y, r in enumerate(SMALL):
        for x, ch in enumerate(r):
            if ch != '.':
                im.putpixel((x, y), ((155, 219, 60) if ch == 'g' else (224, 255, 160)) + (255,))
    return im


# ---------- armadura da coroa e medalha, no molde de /mnt/project-files/armaduras-medalhas/desenhos.py

def h(c):
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def item(rows, pal):
    w = max(map(len, rows))
    im = Image.new('RGBA', (w + 2, len(rows) + 2))
    body = set()
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.':
                body.add((x + 1, y + 1))
                im.putpixel((x + 1, y + 1), h(pal[c]))
    for x, y in body:  # contorno do Shattered: preto a 40%
        for a in (-1, 0, 1):
            for b in (-1, 0, 1):
                if (x + a, y + b) not in body:
                    im.putpixel((x + a, y + b), (0, 0, 0, 102))
    return im


def armor():
    #jaqueta de couro do boneco, avental claro e dois frascos no cinto
    return item([
        '...ll..mm...',
        '.lllmkkmmdd.',
        'llmmakkammdd',
        'lmmmaAAammdd',
        'lmkmaAAamkdd',
        '.k.maAAam.k.',
        '...maAAad...',
        '...bbyybb...',
        '..gwbbbbwr..',
        '..GgaAAarR..',
        '..ggaAAarr..',
        '..mmaAAadd..',
        '..mddaaddk..',
    ], dict(l='c8743c', m='9c4f24', d='743616', k='4a2010', a='c4b48c', A='efe4c4', b='3a2414', y='ffe27a', g='38b848', G='a8f098',
            r='d02838', R='ff98a0', w='e8f0f4'))


def medal():
    v = Image.open(UI + 'badges/victory.png').convert('RGBA')
    im = v.copy()
    a, b = h('b4d24a'), h('5f7f1e')
    frame = {(0x9b, 0x60, 0), (0xdf, 0x99, 0), (0xf9, 0xe9, 0x47)}
    for y in range(16):
        for x in range(16):
            p = v.getpixel((x, y))
            if p[3] and p[:3] not in frame:
                im.putpixel((x, y), a if y < 6 or (y < 10 and (x + y) % 2 == 0) else b)
    s = Image.open(A + 'sprites/chars/james_hero_alchemist.png').convert('RGBA').crop((0, 90, 16, 98))
    bb = s.getbbox()
    top, dx = 10 - bb[3], (16 - (bb[2] - bb[0])) // 2 - bb[0]
    for y in range(8):
        for x in range(16):
            p = s.getpixel((x, y))
            X, Q = x + dx, y + top
            if p[3] and 2 <= X <= 13 and Q >= 2:
                im.putpixel((X, Q), p)
    for y, r in enumerate(['.ee.', 'epte', 'orgo', '.oo.']):
        for x, c in enumerate(r):
            if c != '.':
                im.putpixel((6 + x, 10 + y), h(dict(e='f2ea8c', o='d0a72d', p='9966ff', t='5ce6cf', r='ff667f', g='b8e65c')[c]))
    return im


def main():
    powers = {'cauldron': cauldron, 'flasks': rain, 'distill': distill}
    for n, f in powers.items():
        f().save(UI + f'hero_icons/james_{n}.png')
        for m, (art, pal) in zip('abc', (MARK_A, MARK_B, MARK_C)):
            grid(f(), art, pal, 8, 8 if m != 'c' else 9).save(TAL + f'james_ab_{n}_{m}.png')
    elixirist().save(UI + 'hero_icons/james_elixirist.png')
    mixer().save(UI + 'hero_icons/james_mixer.png')
    special().save(UI + 'large_buffs/james_special_chain.png')
    small_special().save(UI + 'buffs/james_special_chain.png')
    armor().save(ITEMS + 'james_armor_alchemist.png')
    medal().save(UI + 'badges/victory_alchemist.png')


if __name__ == '__main__':
    main()
