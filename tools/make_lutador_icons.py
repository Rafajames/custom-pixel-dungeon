#!/usr/bin/env python3
"""Ícones do Lutador no padrão do Shattered (15/12).

No Shattered, cada subclasse e cada habilidade de armadura tem um ícone próprio (quadrado com
fundo de cor), e os talentos dela são esse mesmo ícone com uma marca no canto de baixo à direita
(seta, escudo, coração), como os 3 talentos do Berserker usam a máscara vermelha.
Aqui: 2 subclasses (Pugilista, Mestre Marcial) e 3 habilidades (Pisão Sísmico, Soco Meteoro,
Adrenalina), cada uma com seus 3 talentos, e o talento Faixa Apertada com a Faixa do Campeão.
Bases desenhadas a partir de sprites do Shattered: luvas (gloves.png), botas (artifact_boots.png).
Rodar na raiz do repositório.
"""
from PIL import Image

ITEMS = 'core/src/main/assets/sprites/items/'
HERO = 'core/src/main/assets/interfaces/hero_icons/'
TAL = 'core/src/main/assets/interfaces/talent_icons/'
K = (0, 0, 0, 255)


def base(bg):
    im = Image.new('RGBA', (16, 16), bg + (255,))
    for c in [(0, 0), (15, 0), (0, 15), (15, 15)]:
        im.putpixel(c, (0, 0, 0, 0))
    return im


def grid(im, art, pal, ox=0, oy=0):
    rows = art.strip('\n').split('\n')
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.':
                im.putpixel((ox + x, oy + y), pal[ch] + (255,) if len(pal[ch]) == 3 else pal[ch])
    return im


def paste_sprite(im, path, recolor, ox, oy, flip=False):
    s = Image.open(path).convert('RGBA')
    if flip:
        s = s.transpose(Image.FLIP_TOP_BOTTOM)
    px = s.load()
    for y in range(s.height):
        for x in range(s.width):
            p = px[x, y]
            if p[3] == 0:
                continue
            tx, ty = ox + x, oy + y
            if 0 <= tx < 16 and 0 <= ty < 16:
                im.putpixel((tx, ty), recolor.get(p[:3], p[:3]) + (255,))
    return im


GLOVE = 'core/src/main/assets/sprites/items/gloves.png'

# --- Pugilista: luva de boxe branca, faixa vermelha no punho, fundo vermelho escuro
def pugilist():
    im = base((128, 13, 13))
    white = {(174, 123, 73): (240, 240, 240), (143, 99, 57): (196, 196, 204), (128, 81, 35): (150, 150, 160),
             (158, 111, 65): (220, 220, 226), (118, 62, 18): (220, 40, 30), (97, 49, 11): (150, 20, 15)}
    return paste_sprite(im, GLOVE, white, 2, 0)


# --- Mestre Marcial: faixa preta de artes marciais com o nó, fundo azul
def martial():
    im = base((38, 52, 96))
    pal = {'w': (235, 235, 235), 'b': (40, 40, 44), 'g': (85, 85, 92)}
    return grid(im, '''
................
................
................
wwwwwwwwwwwwwwww
bbbbbbwwwwbbbbbb
gbgbgwbbbbwgbgbg
bbbbbwbggbwbbbbb
wwwwwwbbbbwwwwww
.....wbbbbw.....
....wbbwwbbw....
...wbbw..wbbw...
..wbbw....wbbw..
..wbw......wbw..
..ww........ww..
................
................''', pal)


# --- Pisão Sísmico: as botas pisando e o chão rachando, fundo de terra
def quakestomp():
    im = base((96, 70, 40))
    paste_sprite(im, ITEMS + 'artifact_boots.png',
                 {(115, 85, 56): (150, 110, 70), (130, 95, 62): (170, 128, 82), (120, 89, 57): (158, 116, 74)}, 0, 2)
    pal = {'y': (255, 220, 60), 'o': (230, 150, 30)}
    return grid(im, '''
................
................
................
................
................
................
................
................
................
................
................
..y..........y..
.yo..o.yy.o..oy.
y.oyy.y..y.yyo.y
...o..........o.
................''', pal)


# --- Soco Meteoro: o punho descendo em chamas, fundo escuro
def meteor():
    im = base((44, 22, 30))
    fire = {(174, 123, 73): (255, 150, 30), (143, 99, 57): (220, 90, 20), (128, 81, 35): (170, 50, 10),
            (158, 111, 65): (245, 120, 25), (118, 62, 18): (255, 220, 70), (97, 49, 11): (255, 245, 160),
            (255, 255, 255): (255, 250, 200), (174, 174, 174): (255, 210, 120)}
    paste_sprite(im, GLOVE, fire, 2, 2, flip=True)
    pal = {'y': (255, 230, 80), 'w': (255, 255, 210), 'o': (255, 140, 30)}
    return grid(im, '''
..o..y..o...o...
.oy.o.y.yo.oy...
..y.y.w..y..y...
................''', pal)


# --- Adrenalina: coração com um raio, fundo vermelho
def adrenaline():
    im = base((150, 24, 36))
    pal = {'k': (60, 0, 10), 'w': (255, 235, 240), 'p': (255, 150, 170), 'r': (220, 60, 80), 'y': (255, 230, 50), 'Y': (255, 255, 170)}
    return grid(im, '''
................
................
...kkk....kkk...
..kwwwk..kwppk..
.kwwwwwkkwppprk.
.kwwwwwYwwpprrk.
.kwwwwYYwpprrrk.
.kwwwYYwwpprrrk.
..kwYYYYYYrrrk..
..kwwwwYYrrrrk..
...kwwYYrrrrk...
....kwYrrrrk....
.....kYrrrk.....
......krrk......
.......kk.......
................''', pal)


# --- Faixa Apertada (talento da classe): a Faixa do Campeão, fundo do Lutador
def belt():
    im = base((128, 13, 13))
    return paste_sprite(im, ITEMS + 'james_belt.png', {}, 0, 0)


# marcas do canto, 7x7 com contorno preto, como as do Shattered
MARKS = {
    'up': ('''
...k...
..kyk..
.kyyyk.
kyyyyyk
kkkykkk
..kyk..
..kkk..''', {'k': (0, 0, 0), 'y': (255, 230, 0)}),
    'shield': ('''
kkkkkkk
kwwwwwk
kwwwwwk
kwwwwwk
.kwwwk.
..kwk..
...k...''', {'k': (0, 0, 0), 'w': (255, 255, 255)}),
    'heart': ('''
.kk.kk.
krrkrrk
krrrrrk
krrrrrk
.krrrk.
..krk..
...k...''', {'k': (0, 0, 0), 'r': (230, 40, 50)}),
    'bolt': ('''
...kkk.
..kyyk.
.kyyk..
kyyyyk.
.kkyyk.
..kyk..
..kk...''', {'k': (0, 0, 0), 'y': (255, 200, 40)}),
}


def marked(im, mark):
    out = im.copy()
    art, pal = MARKS[mark]
    return grid(out, art, pal, 9, 9)


def main():
    bases = {'pugilist': pugilist(), 'martial': martial(), 'quakestomp': quakestomp(),
             'meteor': meteor(), 'adrenaline': adrenaline()}
    for name, im in bases.items():
        im.save(HERO + 'james_%s.png' % name)
    # talentos: base + marca
    talents = {
        'sc_pugilist_1': ('pugilist', 'up'), 'sc_pugilist_2': ('pugilist', 'bolt'), 'sc_pugilist_3': ('pugilist', 'heart'),
        'sc_martial_1': ('martial', 'shield'), 'sc_martial_2': ('martial', 'up'), 'sc_martial_3': ('martial', 'bolt'),
        'ab_quakestomp_a': ('quakestomp', 'up'), 'ab_quakestomp_b': ('quakestomp', 'bolt'), 'ab_quakestomp_c': ('quakestomp', 'heart'),
        'ab_meteor_a': ('meteor', 'up'), 'ab_meteor_b': ('meteor', 'bolt'), 'ab_meteor_c': ('meteor', 'heart'),
        'ab_adrenaline_a': ('adrenaline', 'up'), 'ab_adrenaline_b': ('adrenaline', 'bolt'), 'ab_adrenaline_c': ('adrenaline', 'shield'),
    }
    for name, (b, m) in talents.items():
        marked(bases[b], m).save(TAL + 'james_%s.png' % name)
    belt().save(TAL + 'james_ft_belt.png')
    print('ok', len(bases), len(talents) + 1)


main()
