#!/usr/bin/env python3
"""Ícones dos talentos próprios da Druida (James 22/12), no padrão dos talentos da Caçadora do Shattered.
Faixa 3 da Elemental: prato com semente (Fome elemental), rastro dos elementos (Rastro vivo) e a Druida
com a cruz de cura (Volta à terra).
Faixa 4 (passiva): a Druida na forma de cada elemento com um coração, e os bichos da Metamorfa com a marca.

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
    s = (path if isinstance(path, Image.Image) else Image.open(path)).convert('RGBA')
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


# ---------- faixa 4 (passiva, James 22/12): as formas mais fortes ----------

CHARS = 'core/src/main/assets/sprites/chars/'

HEART_MARK = '''
.kk.kk.
kbbkcck
kbccccк
kcccccк
.kcdck.
..kdk..
...k...
'''.replace('к', 'k')

DROP_MARK = '''
...k...
..kbk..
.kbcck.
kbcccdk
kccccdk
.kcddk.
..kkk..
'''

ICE = {'k': K, 'b': (220, 255, 255), 'c': (112, 200, 255), 'd': (40, 110, 200)}
AIR = {'k': K, 'b': (255, 255, 255), 'c': (200, 220, 220), 'd': (130, 160, 160)}
GRASS = {'k': K, 'b': (230, 255, 176), 'c': (153, 255, 52), 'd': (0, 179, 59)}
RED = {'k': K, 'b': (255, 150, 150), 'c': (230, 30, 30), 'd': (140, 0, 0)}


def form(sheet, mark, pal):
    """a Druida na forma do elemento (1º quadro do desenho dela) com um coração da cor do elemento"""
    im = base()
    paste(im, Image.open(CHARS + sheet).crop((0, 0, 16, 16)), -2, 0)
    return grid(im, mark, pal, 9, 9)


def animal(power, mark, pal):
    """o bicho do poder da Metamorfa (o mesmo ícone da faixa 3) com a marca do talento"""
    im = paste(base(), ITEMS + 'james_power_%d.png' % power, -1, -1)
    return grid(im, mark, pal, 9, 9)


def heart_fire():
    return form('james_druid_fogo.png', HEART_MARK, FIRE)


def heart_ice():
    return form('james_druid_gelo.png', HEART_MARK, ICE)


def heart_wind():
    return form('james_druid_ar.png', HEART_MARK, AIR)


def heart_storm():
    return form('james_druid_grama.png', HEART_MARK, GRASS)


def soul_wolf():
    return animal(49, DROP_MARK, RED)


def soul_bear():
    return animal(50, HEART_MARK, RED)


def soul_falcon():
    im = paste(base(), ITEMS + 'james_power_51.png', -1, -2)
    return grid(im, EYE_MARK, EYE, 8, 10)


def wild_instinct():
    im = base()
    paste(im, Image.open(CHARS + 'james_druid.png').crop((0, 0, 16, 16)), -2, 0)
    return sparkle(im)


# ---------- faixa 3 da Elemental (James 22/12: ícones próprios no lugar dos punhos do Lutador) ----------

def corner_mark(im, ref, keep, x0=7, y0=7):
    """copia a marca do canto de um ícone do Shattered (só as cores da marca)"""
    src = Image.open(TAL + ref).convert('RGBA')
    for y in range(y0, 16):
        for x in range(x0, 16):
            p = src.getpixel((x, y))
            if p[3] and p[:3] in keep and inside(x, y):
                im.putpixel((x, y), p[:3] + (255,))
    return im


def elemental_hunger():
    """Fome elemental: o prato dos talentos de comida com uma semente de fogo no lugar da fruta"""
    im = Image.open(TAL + 'natures_bounty.png').convert('RGBA')
    for y in range(7, 15):
        for x in range(9, 16):
            im.putpixel((x, y), im.getpixel((16 - x, y)))
    return grid(im, SEED_MARK, FIRE, 8, 8)


# o caminho em S que ela deixa: fogo, gelo, ar e grama, 2 casas de largura
TRAIL = [(1, 14), (1, 13), (2, 12), (2, 11), (3, 10), (4, 10), (5, 9), (6, 9), (7, 8), (7, 7), (7, 6), (8, 5),
         (9, 5), (10, 4), (11, 4), (12, 3), (12, 2), (13, 1), (14, 1)]
TRAIL_PAL = [FIRE] * 5 + [ICE] * 5 + [AIR] * 4 + [GRASS] * 5


def living_trail():
    """Rastro vivo: o rastro dos quatro elementos subindo pelo fundo verde, e a seta amarela
    do Poder Elemental do Shattered (o rastro fica mais forte)"""
    im = base()
    for (x, y), pal in zip(TRAIL, TRAIL_PAL):
        for dx, dy, k in [(0, 0, 'b'), (1, 0, 'c'), (0, 1, 'c'), (1, 1, 'd')]:
            if inside(x + dx, y + dy):
                im.putpixel((x + dx, y + dy), pal[k] + (255,))
    return corner_mark(im, 'elemental_power.png', {(0, 0, 0), (255, 255, 0), (255, 255, 102)}, 8, 8)


def back_to_earth():
    """Volta à terra: a Druida na forma normal com a cruz vermelha de cura da Refeição Farta"""
    im = base()
    paste(im, Image.open(CHARS + 'james_druid.png').crop((0, 0, 16, 16)), -2, 0)
    return corner_mark(im, 'hearty_meal.png', {(0, 0, 0), (255, 0, 0)}, 8, 7)


ICONS = {
    'heart_fire': heart_fire, 'heart_ice': heart_ice, 'heart_wind': heart_wind, 'heart_storm': heart_storm,
    'soul_wolf': soul_wolf, 'soul_bear': soul_bear, 'soul_falcon': soul_falcon, 'wild_instinct': wild_instinct,
    'pebble_stun': pebble_stun, 'sickle_harvest': sickle_harvest, 'herbal_tea': herbal_tea,
    'plant_friend': plant_friend, 'twin_seed': twin_seed, 'sap': sap, 'roots': roots,
    'trap_sense': trap_sense, 'living_garden': living_garden,
    'elemental_hunger': elemental_hunger, 'living_trail': living_trail, 'back_to_earth': back_to_earth,
}


def main():
    for name, make in ICONS.items():
        make().save(TAL + 'james_dr_%s.png' % name)
    print('ok', len(ICONS))


if __name__ == '__main__':
    main()
