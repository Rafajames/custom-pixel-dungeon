#!/usr/bin/env python3
"""Ícones dos especiais (james/ClassSpecial), montados com figuras que já estão no jogo: 16x16 (botão de ação e janela) e
7x7 (barra de efeitos). Uso: python3 tools/make_especiais_icons.py [imagem de conferência]"""
import sys
from PIL import Image

BASE = 'core/src/main/assets/'
UI = BASE + 'interfaces/'
C = {'K': (0, 0, 0), 'W': (255, 255, 255), 'g': (150, 150, 158), 'd': (92, 92, 100), 'Y': (255, 232, 64), 'O': (255, 158, 32),
     'F': (255, 226, 184), 'f': (226, 160, 112), 'B': (138, 100, 66), 'b': (92, 64, 44), 'I': (150, 236, 255), 'i': (72, 160, 220),
     'S': (146, 242, 222), 's': (76, 192, 178), 't': (47, 140, 138), 'R': (166, 34, 34)}


def art(rows):
    im = Image.new('RGBA', (len(rows[0]), len(rows)))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.':
                im.putpixel((x, y), C[c] + (255,))
    return im


def load(p):
    im = Image.open(BASE + p).convert('RGBA')
    return im.crop(im.getbbox())


def talent(name):
    """figura de um ícone de talento, sem o quadrado de fundo"""
    im = Image.open(UI + 'talent_icons/' + name + '.png').convert('RGBA')
    bg = im.getpixel((1, 1))
    for y in range(im.height):
        for x in range(im.width):
            if im.getpixel((x, y)) == bg:
                im.putpixel((x, y), (0, 0, 0, 0))
    return im.crop(im.getbbox())


def put(im, part, x, y):
    im.alpha_composite(part, (x, y))


def big():
    out = {}
    fist = talent('james_ft_quick_hands')
    # Lutador: punho e três estrelas de soco
    im = Image.new('RGBA', (16, 16))
    put(im, fist, 0, 16 - fist.height)
    star = art(['..K..', '.KYK.', 'KYWYK', '.KYK.', '..K..'])
    for x, y in ((11, 0), (11, 5), (11, 10)):
        put(im, star, x, y)
    out['combo'] = im
    # Guerreiro: o mesmo punho na frente da onda do golpe
    im = Image.new('RGBA', (16, 16))
    wave = art(['OOK..', '.KOOK', '...OK', 'K..OK', 'YK..O', '.YK.O', '.YK.O', '.YK.O', '.YK.O', 'YK..O', 'K..OK', '...OK', '.KOOK', 'OOK..'])
    put(im, wave, 11, 2)
    put(im, fist, 0, 16 - fist.height)
    out['punch'] = im
    # Besteiro: três virotes lado a lado
    im = Image.new('RGBA', (16, 16))
    bolt = load('sprites/items/james_bolt_fly.png')
    for x, y in ((0, 0), (3, 3), (6, 6)):
        put(im, bolt.crop((0, 0, min(bolt.width, 16 - x), min(bolt.height, 16 - y))), x, y)
    out['bolts'] = im
    # Espectral: katana e o rastro de gelo
    im = Image.new('RGBA', (16, 16))
    trail = art(['IIIII..', '.......', 'iIIIIII', '.......', '..iiIII'])
    put(im, trail, 0, 2)
    blade = load('sprites/items/james_ice_katana.png')
    put(im, blade, 16 - blade.width, 16 - blade.height)
    out['charge'] = im
    # Invocador: elos de alma
    link = art(['.KKKKK.', 'KSSSSsK', 'KSKKKsK', 'KSK.KsK', 'KSKKKsK', 'KssssTK'.replace('T', 't'), '.KKKKK.'])
    im = Image.new('RGBA', (16, 16))
    put(im, link, 0, 9)
    put(im, link, 9, 0)
    put(im, link, 4, 5)
    im.putpixel((5, 10), C['s'] + (255,))
    im.putpixel((9, 6), C['S'] + (255,))
    out['bond'] = im
    # Ladino: três adagas em leque
    im = Image.new('RGBA', (16, 16))
    knife = load('sprites/items/throwing_knife.png')
    k = Image.new('RGBA', (33, 33))
    put(k, knife, 18, 15 - knife.height)
    for turn in (38, -38, 0):
        r = k.rotate(turn, Image.NEAREST, center=(16, 16))
        im.alpha_composite(r.crop((16, 1, 32, 17)))
    out['daggers'] = im
    # Druida: abelhinhas do próprio enxame
    im = Image.new('RGBA', (16, 16))
    bee = Image.open(BASE + 'sprites/james_abelhinhas.png').convert('RGBA')
    a, b = bee.crop((0, 0, 5, 4)), bee.crop((5, 0, 10, 4))
    for f, x, y in ((a, 5, 0), (b, 0, 4), (a.transpose(Image.FLIP_LEFT_RIGHT), 11, 4), (b, 5, 6), (a, 1, 10), (b.transpose(Image.FLIP_LEFT_RIGHT), 9, 11)):
        edge = Image.new('RGBA', (7, 6))
        for dx, dy in ((0, 1), (2, 1), (1, 0), (1, 2)):
            edge.paste((0, 0, 0, 255), (dx, dy), f)
        put(im, edge.crop((max(0, 1 - x), max(0, 1 - y), min(7, 17 - x), min(6, 17 - y))), max(0, x - 1), max(0, y - 1))
        put(im, f, x, y)
    out['swarm'] = im
    return out


SMALL = {
    'combo': ['.FFFF.Y', 'FfFfF..', 'FFFFF.Y', 'FfffF..', '.FFF..Y', '.fff...', '.......'],
    'punch': ['.....O.', 'FFFF..O', 'fFfF..O', 'FFFF..O', 'ffFF..O', 'FFF...O', 'fff..O.'],
    'bolts': ['..W....', '.B..W..', 'b..B..W', '..b..B.', '....b..', '.......', '.......'],
    'charge': ['......W', 'II...W.', '....W..', 'III.I..', '...I...', '.iI....', 'ii.....'],
    'bond': ['...SSSS', '...S..S', 'SSSS..S', 'S..SSsS', 'S..s...', 'S..s...', 'ssss...'],
    'daggers': ['..W...W', '..W..W.', '.g..g..', '.g.g..W', 'd.d.gW.', 'dd.g...', 'ddd....'],
    'swarm': ['.W.....', 'YKY..W.', '....YKY', '..W....', '.YKY...', '.....W.', '....YKY'],
}


def main():
    made = big()
    for name, im in made.items():
        small = art(SMALL[name])
        im.save(f'{UI}large_buffs/james_special_{name}.png')
        small.save(f'{UI}buffs/james_special_{name}.png')
    if len(sys.argv) > 1:
        sheet = Image.new('RGBA', (len(made) * 180, 290), (70, 70, 74, 255))
        for i, (name, im) in enumerate(made.items()):
            put(sheet, im.resize((160, 160), 0), i * 180 + 10, 10)
            s = art(SMALL[name])
            put(sheet, s.resize((98, 98), 0), i * 180 + 40, 182)
        sheet.save(sys.argv[1])


main()
