#!/usr/bin/env python3
"""Ícones dos talentos próprios da Druida (James 22/12), no padrão dos talentos da Caçadora do Shattered.

Fundo verde-escuro (0,88,38) dos talentos de natureza da Caçadora; os de comida usam o prato no
verde-claro (natures_bounty). O desenho vem de sprites reais do jogo:
  pedrinha do estilingue (james_pebble), foice (sickle), sementes (seed_*), escudo (natures_aid),
  planta Raiz-da-Terra (terrain_features/earthroot), mato alto (sewers_high_grass),
  armadilha (red_diamond), brilho de energia (invigorating_meal), olho (james_ar_steady).
Marca no canto de baixo à direita com contorno preto, como no Shattered.
Rodar na raiz do repositório.
"""
from PIL import Image

ITEMS = 'core/src/main/assets/sprites/items/'
TAL = 'core/src/main/assets/interfaces/talent_icons/'
FEAT = 'core/src/main/assets/environment/terrain_features/'
DARK = (0, 88, 38)
TAN = (153, 143, 92)
K = (0, 0, 0)


def base(bg=DARK):
    im = Image.new('RGBA', (16, 16), bg + (255,))
    for c in [(0, 0), (15, 0), (0, 15), (15, 15)]:
        im.putpixel(c, (0, 0, 0, 0))
    return im


def inside(x, y):
    return 0 <= x < 16 and 0 <= y < 16 and (x, y) not in [(0, 0), (15, 0), (0, 15), (15, 15)]


def paste(im, path, ox, oy, recolor=None, flip=False):
    """cola um sprite do jogo (com transparência parcial, como a sombra das plantas) e deixa opaco"""
    s = Image.open(path).convert('RGBA')
    if flip:
        s = s.transpose(Image.FLIP_TOP_BOTTOM)
    for y in range(s.height):
        for x in range(s.width):
            p = s.getpixel((x, y))
            tx, ty = ox + x, oy + y
            if p[3] == 0 or not inside(tx, ty):
                continue
            rgb = (recolor or {}).get(p[:3], p[:3])
            a = p[3] / 255
            under = im.getpixel((tx, ty))
            mix = tuple(round(rgb[i] * a + under[i] * (1 - a)) for i in range(3))
            im.putpixel((tx, ty), mix + (255,))
    return im


def grid(im, art, pal, ox=0, oy=0):
    for y, r in enumerate(art.strip('\n').split('\n')):
        for x, ch in enumerate(r):
            if ch != '.' and inside(ox + x, oy + y):
                im.putpixel((ox + x, oy + y), pal[ch] + (255,))
    return im


# ---------- marcas de canto (8x8, contorno preto) ----------

SEED_MARK = '''
....kkk.
..kkbbbk
.kbbcbck
kbcccccк
kcccccck
kcdcddk.
kddddk..
.kkkk...
'''.replace('к', 'k')

LEAF_MARK = '''
....kkkk
..kkbbbk
.kbbbcbk
kbbbcbbk
kbbcbbk.
kbcbbk..
kckkk...
.k......
'''

EYE_MARK = '''
.kkkkk.
kkdddkk
kddkddk
kkdddkk
.kkkkk.
'''

STAR = '''
.y.
yYy
.y.
'''

GREEN = {'k': K, 'b': (153, 255, 52), 'c': (46, 230, 46), 'd': (0, 179, 59)}
FIRE = {'k': K, 'b': (255, 195, 77), 'c': (255, 127, 0), 'd': (179, 30, 0)}
EYE = {'k': K, 'd': (161, 210, 207)}
YELLOW = {'y': (255, 207, 50), 'Y': (255, 255, 200)}


def sparkle(im):
    """o brilho amarelo de energia do invigorating_meal (só a marca, sem o prato)"""
    src = Image.open(TAL + 'invigorating_meal.png').convert('RGBA')
    for y in range(7, 15):
        for x in range(8, 16):
            p = src.getpixel((x, y))[:3]
            if p in [(0, 0, 0), (255, 207, 50)]:
                im.putpixel((x, y), p + (255,))
    return im


# ---------- os 9 ícones ----------

def pebble_stun():
    im = paste(base(), ITEMS + 'james_pebble.png', 2, 5)
    for x, y in [(3, 2), (8, 1), (13, 3)]:
        grid(im, STAR, YELLOW, x - 1, y - 1)
    return im


def sickle_harvest():
    im = paste(base(), ITEMS + 'sickle.png', 0, 0)
    return grid(im, SEED_MARK, GREEN, 8, 8)


def herbal_tea():
    # o prato dos talentos de comida (natures_bounty) com uma folha no lugar da fruta
    im = Image.open(TAL + 'natures_bounty.png').convert('RGBA')
    for y in range(7, 15):
        for x in range(9, 16):
            mx = 16 - x
            im.putpixel((x, y), im.getpixel((mx, y)))
    return grid(im, LEAF_MARK, GREEN, 8, 7)


def plant_friend():
    im = Image.open(TAL + 'natures_aid.png').convert('RGBA')
    return grid(im, SEED_MARK, FIRE, 8, 8)


def twin_seed():
    im = paste(base(), ITEMS + 'seed_sungrass.png', 1, 1)
    return paste(im, ITEMS + 'seed_sungrass.png', 5, 5)


def sap():
    im = paste(base(), ITEMS + 'james_pebble.png', 1, 1)
    return sparkle(im)


def roots():
    return paste(base(), FEAT + 'earthroot.png', 0, 1)


def trap_sense():
    im = paste(base(), FEAT + 'red_diamond.png', -1, -1)
    return grid(im, EYE_MARK, EYE, 8, 10)


def living_garden():
    im = base()
    grass = Image.open(FEAT + 'sewers_high_grass.png').convert('RGBA')
    for y in range(16):
        for x in range(16):
            p = grass.getpixel((x, y))
            if p[3] and inside(x, y):
                im.putpixel((x, y), p)
    return grid(im, SEED_MARK, GREEN, 8, 8)


ICONS = {
    'pebble_stun': pebble_stun, 'sickle_harvest': sickle_harvest, 'herbal_tea': herbal_tea,
    'plant_friend': plant_friend, 'twin_seed': twin_seed, 'sap': sap, 'roots': roots,
    'trap_sense': trap_sense, 'living_garden': living_garden,
}


# ---------- faixa 4 (James 22/12): habilidades conforme a subclasse ----------
# Base = ícone da habilidade (hero_icons, fundo colorido como os do Shattered); talentos = base + marca no
# canto (seta = força, raio = alcance, coração = cura), como os do Lutador (tools/make_lutador_icons.py).

HERO = 'core/src/main/assets/interfaces/hero_icons/'


def recolor_icon(path, pal):
    """ícone do Shattered com as cores trocadas (elemental_blast vira fogo da Supernova e gelo do Zero)"""
    im = Image.open(path).convert('RGBA')
    px = im.load()
    for y in range(16):
        for x in range(16):
            p = px[x, y]
            if p[3]:
                px[x, y] = pal.get(p[:3], p[:3]) + (255,)
    return im


def supernova():
    # explosão de fogo (elemental_blast do Shattered) num vermelho mais escuro, para não ser o do Mago
    return recolor_icon(HERO + 'elemental_blast.png', {(255, 42, 0): (150, 24, 0)})


def zero():
    return recolor_icon(HERO + 'elemental_blast.png', {(255, 42, 0): (24, 46, 120), (255, 170, 51): (90, 160, 240),
                                                       (255, 255, 102): (190, 235, 255), (255, 255, 255): (255, 255, 255)})


def thunder():
    im = base((60, 28, 110))
    return grid(im, '''
................
................
.........kkkk...
........kyyyk...
.......kyyyk....
......kyyyk.....
.....kyyyykkkk..
....kyyyyyyyyk..
....kkkkkyyyk...
........kyyk....
.......kyyk.....
......kyyk......
.....kyk........
.....kk.........
................
................
''', {'k': (20, 10, 40), 'y': (255, 230, 60)})


def animal(power, bg):
    return paste(base(bg), ITEMS + 'james_power_%d.png' % power, 0, 0)


def wolf():
    return animal(49, (150, 40, 30))


def roar():
    return animal(50, (255, 219, 101))


def dive():
    return animal(51, (38, 5, 140))


MARKS = {
    'up': ('''
...k...
..kyk..
.kyyyk.
kyyyyyk
kkkykkk
..kyk..
..kkk..''', {'k': (0, 0, 0), 'y': (255, 230, 0)}),
    'bolt': ('''
...kkk.
..kyyk.
.kyyk..
kyyyyk.
.kkyyk.
..kyk..
..kk...''', {'k': (0, 0, 0), 'y': (255, 200, 40)}),
    'heart': ('''
.kk.kk.
krrkrrk
krrrrrk
krrrrrk
.krrrk.
..krk..
...k...''', {'k': (0, 0, 0), 'r': (230, 40, 50)}),
}

ABILITIES = {'supernova': supernova, 'zero': zero, 'thunder': thunder, 'wolf': wolf, 'roar': roar, 'dive': dive}


def main():
    for name, make in ICONS.items():
        make().save(TAL + 'james_dr_%s.png' % name)
    for name, make in ABILITIES.items():
        b = make()
        b.save(HERO + 'james_dr_%s.png' % name)
        for k, mark in zip('abc', ['up', 'bolt', 'heart']):
            art, pal = MARKS[mark]
            grid(b.copy(), art, pal, 9, 9).save(TAL + 'james_ab_%s_%s.png' % (name, k))
    print('ok', len(ICONS), len(ABILITIES))


main()
