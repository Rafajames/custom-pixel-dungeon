#!/usr/bin/env python3
"""Ícones próprios para as subclasses e os poderes de coroa que usavam desenho repetido (25/12).

Antes, 4 subclasses dividiam 2 ícones, 12 poderes de coroa dividiam 3 e os 48 talentos deles repetiam
os da classe. Aqui cada um ganha o seu, no padrão do Shattered: quadrado de fundo liso com os cantos
cortados, um desenho só, contorno preto; os talentos são o mesmo ícone com uma marca no canto.
Tudo sai de sprites do próprio jogo (recorte e troca de cor). As marcas do canto também: seta, raio,
escudo e coração são as do Lutador (make_lutador_icons.py); ondas, relógio, corrida, caveira e pilha
são recortadas dos ícones do Shattered.

Rodar na raiz do repositório: python3 tools/make_icones_padrao.py [pasta de saída para a prévia]
"""
import sys
from pathlib import Path
from PIL import Image, ImageOps

A = Path('core/src/main/assets')
HERO, TAL = A / 'interfaces/hero_icons', A / 'interfaces/talent_icons'
K = (0, 0, 0, 255)


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def base(bg):
    im = Image.new('RGBA', (16, 16), rgb(bg))
    for c in ((0, 0), (15, 0), (0, 15), (15, 15)):
        im.putpixel(c, (0, 0, 0, 0))
    return im


def sprite(path, box=None, swap=None, flip=False, turn=False):
    """recorta um sprite; a sombra meio transparente em volta dele some (o contorno é feito depois)"""
    im = Image.open(A / path).convert('RGBA')
    if box:
        im = im.crop(box)
    swap = {k: v for k, v in (swap or {}).items()}
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = im.getpixel((x, y))
            h = '%02x%02x%02x' % (r, g, b)
            if a < 160 and h not in swap:
                im.putpixel((x, y), (0, 0, 0, 0))
            elif a and h in swap:
                im.putpixel((x, y), rgb(swap[h]) if swap[h] else (0, 0, 0, 0))
            elif a:
                im.putpixel((x, y), (r, g, b, 255))
    if flip:
        im = ImageOps.mirror(im)
    if turn:
        im = ImageOps.flip(im)
    return im


def draw(art, pal):
    rows = art.strip('\n').split('\n')
    im = Image.new('RGBA', (max(map(len, rows)), len(rows)))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.':
                im.putpixel((x, y), rgb(pal[ch]))
    return im


def put(to, im, at, line=True):
    """cola com contorno preto de 1 pixel, sem mexer nos cantos cortados do quadrado"""
    out = to.copy()
    px = im.load()

    def paint(x, y, c):
        x, y = x + at[0], y + at[1]
        if 0 <= x < 16 and 0 <= y < 16 and to.getpixel((x, y))[3]:
            out.putpixel((x, y), c)
    if line:
        for y in range(im.height):
            for x in range(im.width):
                if px[x, y][3]:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        paint(x + dx, y + dy, K)
    for y in range(im.height):
        for x in range(im.width):
            if px[x, y][3]:
                paint(x, y, px[x, y])
    return out


# ---------------------------------------------------------------- subclasses

def reaper():
    """Ceifeiro: a foice de guerra do jogo com lâmina de gelo, no fundo preto do Assassino"""
    s = sprite('sprites/items/war_scythe.png', swap={
        'ffffff': 'ffffff', 'c9c9c9': '99ffff', '7f7f7f': '4fa3c7', 'bf670f': '8c9ede', '801e0a': '5563a8',
        '737373': '99ffff', '616161': '4fa3c7', '4d4d4d': '4fa3c7'})
    return put(base('000000'), s, (1, 1), line=False)


def veilwalker():
    """Andarilho do Véu: o manto das sombras vestido, com os olhos de espectro acesos"""
    s = sprite('sprites/items/artifact_cloak.png', swap={'202020': '3d5a9e', '1a1a1a': '2a3f78', '090909': '0c1230'})
    im = put(base('6bb3b3'), s, (4, 1))
    for x in (7, 9):
        im.putpixel((x, 5), rgb('99ffff'))
    return im


def metamorfa():
    """Metamorfa: o rosto da Druida e a cabeça do lobo dela, na composição do ícone do Doppelgänger"""
    im = put(base('005826'), sprite('sprites/chars/james_druid.png', (3, 0, 12, 8)), (0, 1))
    wolf = sprite('sprites/items/james_power_49.png', (6, 0, 16, 10), swap={
        '1e1e24': '000000', '3e3e46': '5c5c68', '5e5e68': '8a8a96', '121214': '2c2c34',
        'aaa290': 'c8c0a8', '82828c': 'b0b0ba', 'd6ccb0': 'f0e8d0'})
    return put(im, wolf, (6, 6))


def elemental():
    """Elemental: os quatro elementais do jogo, um por elemento (fogo, gelo, grama e vento). A grama é o
    amarelo com os verdes da grama-solar (James 26/12)"""
    sheet = Image.open(A / 'sprites/chars/elemental.png').convert('RGBA')
    im = base('000000')
    for (x, y), at in (((0, 0), (0, 0)), ((336, 0), (8, 0)), ((0, 14), (0, 8)), ((168, 14), (8, 8))):
        f = sheet.crop((x + 2, y + 1, x + 10, y + 9))
        f.putalpha(f.getchannel('A').point(lambda a: 255 if a else 0))
        if (x, y) == (0, 14):
            greens = [bytes.fromhex(c) for c in ('156628', '00b33b', '2ee62e', '99ff34', 'e6ffb0')]
            tones = sorted({p[:3] for p in f.getdata() if p[3]}, key=sum)
            swap = {t: tuple(greens[i * 4 // max(1, len(tones) - 1)]) for i, t in enumerate(tones)}
            f.putdata([swap[p[:3]] + (255,) if p[3] else p for p in f.getdata()])
        im = put(im, f, at, line=False)
    return im


# ---------------------------------------------------------------- Besteiro

def bolt_storm():
    """Tempestade de Virotes: a nuvem do antigo poder de chuva, com virotes de ponta para baixo"""
    im = base('3b4a6b')
    bolt = draw('''
f.f
fsf
.s.
.s.
.t.
.t.''', {'f': 'e0c08c', 's': 'a67c52', 't': 'ffffff'})
    for at in ((1, 7), (11, 7), (6, 9)):
        im = put(im, bolt, at)
    cloud = draw('''
.....aaaa.......
...aaaaaabb.....
..aaaaaabbbbaa..
.aaaaaabbbbbaab.
.bbbbbbbbbbbbbb.
..cccbbcccbbcc..''', {'a': 'e4e8f0', 'b': 'a9b2c6', 'c': '727c96'})
    return put(im, cloud, (0, 1))


def siege_bolt():
    """Virote de Cerco: o virote grande do jogo em voo, com o rastro atrás"""
    im = base('6b1a12')
    for x, y, n in ((0, 7, 3), (2, 3, 4), (8, 15, 3), (11, 12, 4)):
        for k in range(n):
            if im.getpixel((x + k, y - k))[3]:
                im.putpixel((x + k, y - k), rgb('e0603a' if k else 'a03a22'))
    return put(im, sprite('sprites/items/james_bolts.png'), (0, 0))


VINE = {'dddddd': 'f2f6c8', '9e9e9e': 'a4b05c', '7c7c7c': '6a723d', '555555': '4a5226', '1a1a1a': '000000',
        '7e5822': '197b30', '523518': '156628', '4d3d2e': '33391d', '67583d': '6a723d'}


def thorn_trap():
    """Armadilha de Espinhos: a armadilha do Besteiro (especial dele) feita de vinha, com espinhos compridos"""
    im = base('005826')
    trap = sprite('effects/james_bear_trap.png', (48, 0, 64, 7), swap=VINE)
    im = put(im, trap, (0, 6))
    thorn = draw('''
.t
.t
aa
ab''', {'t': 'f2f6c8', 'a': 'a4b05c', 'b': '6a723d'})
    for i, x in enumerate((2, 5, 8, 11)):
        im = put(im, thorn, (x, 3 if i in (0, 3) else 1))
    return im


# ---------------------------------------------------------------- Espectral

def blades():
    """Dança das Lâminas: duas katanas de gelo cruzadas"""
    im = base('1d3a6b')
    k = 'sprites/items/james_ice_katana.png'
    return put(put(im, sprite(k, flip=True), (0, 0)), sprite(k), (0, 0))


def execution():
    """Execução: a caveira do Bruxo partida pelo corte do Assassino"""
    im = put(base('4a0a12'), sprite('interfaces/hero_icons/warlock.png', swap={'000000': None}), (0, -1))
    for x, y in ((3, 5), (4, 5), (5, 5), (10, 5), (11, 5), (12, 5), (3, 6), (4, 6), (5, 6), (6, 6), (9, 6), (10, 6), (11, 6), (12, 6),
                 (4, 7), (5, 7), (7, 7), (8, 7), (10, 7), (11, 7)):
        im.putpixel((x, y), K)
    slash = sprite('interfaces/hero_icons/assassin.png', swap={'000000': None, 'ff002a': '99ffff', '8f0018': None})
    return put(im, slash, (0, 5))


def veil():
    """Véu Espectral: a máscara do Espectral sumindo"""
    im = base('46337a')
    mask = sprite('sprites/items/james_mask.png')
    for y in range(16):
        for x in range(16):
            #do meio para a direita ela se desmancha: metade dos pontos, depois um quarto
            if x > 11 and (x % 2 or y % 2) or x > 7 and (x + y) % 2:
                mask.putpixel((x, y), (0, 0, 0, 0))
    return put(im, mask, (0, 0), line=False)


# ---------------------------------------------------------------- Invocador

def legion():
    """Legião: três caveiras em formação (a caveira pequena das marcas do Shattered)"""
    im = base('5a00b2')
    skull = sprite('interfaces/buffs/corrupt.png')
    for x in range(7):
        for y in range(7):
            if x in (0, 6) or y in (0, 6):
                skull.putpixel((x, y), (0, 0, 0, 0))
    for at in ((4, 0), (0, 8), (8, 8)):
        im = put(im, skull, at)
    return im


def warcry():
    """Grito de Guerra: o chifre do jogo com as ondas do som, nas cores da Onda de Choque do Guerreiro"""
    im = base('ffdb65')
    for r in (5.4, 8.0):
        for y in range(16):
            for x in range(16):
                d = ((x - 4.5) ** 2 + (y - 8) ** 2) ** 0.5
                if r <= d < r + 1.3 and x < 10 and y < 5 and im.getpixel((x, y))[3]:
                    im.putpixel((x, y), rgb('806e33'))
    return put(im, sprite('sprites/items/artifact_horn1.png'), (0, 1))


def cataclysm():
    """Cataclismo do Pacto: o cristal do Invocador soltando a onda"""
    im = base('1c0f33')
    for r, c in ((6.2, 'b06ce8'), (8.6, '5e3596')):
        for y in range(16):
            for x in range(16):
                d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
                if r <= d < r + 1.1 and abs(y - 7.5) < 5 and im.getpixel((x, y))[3]:
                    im.putpixel((x, y), rgb(c))
    return put(im, sprite('sprites/items/james_crystal.png', swap={'14121e': '000000'}), (0, 0), line=False)


# ---------------------------------------------------------------- Necromante

def harvest():
    """Colheita de Almas: a chama de alma do Necromante com rosto, e duas menores subindo"""
    im = base('000000')
    flame = sprite('sprites/items/james_power_28.png', swap={
        '0f3513': '1f7a2e', '297b25': '3fbf3a', '03130b': '1f7a2e', '071c0f': '1f7a2e', '051a0d': '1f7a2e',
        '06190d': '1f7a2e', '061a0e': '1f7a2e', '6ef45d': 'a8ff8c'})
    im = put(im, flame, (0, 0), line=False)
    for x, y in ((6, 9), (9, 9), (6, 10), (9, 10), (7, 12), (8, 12)):
        im.putpixel((x, y), rgb('0f3513'))
    small = draw('''
.g.
gag
gag
.g.''', {'g': '3fbf3a', 'a': 'a8ff8c'})
    for at in ((1, 3), (12, 5)):
        im = put(im, small, at, line=False)
    return im


def undead():
    """Exército Morto: um esqueleto na frente e a sombra de mais dois atrás, como na Cópia das Sombras"""
    im = base('7b8a70')
    dark = {c: '3a4632' for c in ('cecece', 'e5e5e5', 'a3a3a3', 'b3b3b3', '7e7e7e', 'cccccc')}
    dark['000000'] = '7b8a70'
    for at in ((-4, 0), (7, 0)):
        im = put(im, sprite('sprites/chars/skeleton.png', (0, 0, 12, 15), swap=dark), at, line=False)
    return put(im, sprite('sprites/chars/skeleton.png', (0, 0, 12, 15)), (2, 1))


def plague():
    """Praga: os ossos do jogo verdes de veneno, com bolhas"""
    im = base('2c3a10')
    s = sprite('sprites/items/bones.png', swap={'cecece': '9ed83a', 'e5e5e5': 'c4f05e', 'b3b3b3': '86bc30',
                                                'a3a3a3': '6f9e28', '7e7e7e': '4f7420', 'cccccc': '9ed83a'})
    im = put(im, s, (1, 5))
    for x, y in ((3, 1), (2, 2), (4, 2), (3, 3), (12, 0), (11, 1), (13, 1), (12, 2), (8, 2), (13, 5), (1, 6)):
        im.putpixel((x, y), rgb('9ed83a'))
    return im


ICONS = {f.__name__: f for f in (reaper, veilwalker, metamorfa, elemental, bolt_storm, siege_bolt, thorn_trap,
                                 blades, execution, veil, legion, warcry, cataclysm, harvest, undead, plague)}


# ---------------------------------------------------------------- marcas do canto dos talentos

Y, W, R, O, G = 'ffe600', 'ffffff', 'e62832', 'ffc828', '99ff33'
MARKS = {
    'up': ('''
...k...
..kyk..
.kyyyk.
kyyyyyk
kkkykkk
..kyk..
..kkk..''', {'k': '000000', 'y': Y}, 9),
    'shield': ('''
kkkkkkk
kwwwwwk
kwwwwwk
kwwwwwk
.kwwwk.
..kwk..
...k...''', {'k': '000000', 'w': W}, 9),
    'heart': ('''
.kk.kk.
krrkrrk
krrrrrk
krrrrrk
.krrrk.
..krk..
...k...''', {'k': '000000', 'r': R}, 9),
    'bolt': ('''
...kkk.
..kyyk.
.kyyk..
kyyyyk.
.kkyyk.
..kyk..
..kk...''', {'k': '000000', 'y': O}, 9),
    # daqui para baixo, copiadas dos ícones do Shattered
    'waves': ('''
kkkkkkk
kgggggk
kkkkkgk
kgggkgk
kkkgkgk
kgkgkgk
kkkkkkk''', {'k': '000000', 'g': G}, 8),       # Raio da Explosão (blast_radius)
    'clock': ('''
.kkkkk.
kkoookk
kokckok
kokodok
kokkkok
kkoookk
.kkkkk.''', {'k': '000000', 'o': 'ffcf32', 'c': 'b39123', 'd': '806e33'}, 8),   # Golpe Paciente
    'run': ('''
..kkk..
.kkokkk
kkookok
kokookk
kkkokk.
kkokok.
kokkok.
kkkkkk.''', {'k': '000000', 'o': 'ffcf32'}, 8),    # Refeição Revigorante
    'skull': ('''
.kkkkkk.
kkwwwwkk
kwwwwwwk
kwkwwkwk
kwwwwwwk
kkwwwwkk
.kwkkwk.
.kkkkkk.''', {'k': '000000', 'w': W}, 7),       # Passos Silenciosos
    'charge': ('''
kkkkkkk.
kyyyyykk
kyddykyk
kyddykyk
kyyyyykk
kkkkkkk.''', {'k': '000000', 'y': 'ffff00', 'd': '999900'}, 8),  # Refeição Energizante
}

TALENTS = {
    'sc_reaper': ('reaper', 'up', 'heart', 'skull'),
    'sc_veilwalker': ('veilwalker', 'bolt', 'run', 'shield'),
    'sc_necromancer': ('necromante', 'up', 'shield', 'skull'),
    'sc_doppelganger': ('doppelganger', 'shield', 'up', 'charge'),
    'ab_blades': ('blades', 'up', 'bolt', 'heart'),
    'ab_execution': ('execution', 'up', 'bolt', 'heart'),
    'ab_veil': ('veil', 'shield', 'clock', 'heart'),
    'ab_rain': ('bolt_storm', 'up', 'bolt', 'heart'),
    'ab_piercer': ('siege_bolt', 'up', 'bolt', 'heart'),
    'ab_thorns': ('thorn_trap', 'up', 'waves', 'heart'),
    'ab_legion': ('legion', 'up', 'waves', 'heart'),
    'ab_warcry': ('warcry', 'shield', 'run', 'heart'),
    'ab_shock': ('cataclysm', 'up', 'waves', 'heart'),
    'ab_harvest': ('harvest', 'up', 'bolt', 'heart'),
    'ab_undead': ('undead', 'up', 'shield', 'heart'),
    'ab_plague': ('plague', 'up', 'waves', 'heart'),
}


def marked(im, mark):
    art, pal, at = MARKS[mark]
    m = draw(art, pal)
    return put(im, m, (at, {'charge': 9, 'run': 7}.get(mark, at)), line=False)


# ---------------------------------------------------------------- talentos das faixas 5 e 6, iguais para todos

def shared():
    gold, violet = '6e5200', '3a1260'
    out = {}
    out['lg_force'] = put(base(gold), sprite('sprites/items/war_hammer.png'), (0, 0))
    out['lg_life'] = put(base(gold), sprite('sprites/items/elixir_might.png', swap={
        'aeaeae': 'aeaeae', 'dadada': 'dadada', 'c4c4c4': 'c4c4c4'}), (2, 1))
    bat = draw('''
yyyyyyyyyyy.
y.........y.
y.gg.gg.g.yy
y.gg.gg.g.yy
y.gg.gg.g.yy
y.gg.gg.g.yy
y.........y.
yyyyyyyyyyy.''', {'y': 'ffff00', 'g': G})
    out['lg_charge'] = put(base(gold), bat, (2, 4))
    out['lg_luck'] = put(base(gold), sprite('sprites/items/trinket_clover.png', swap={
        '00bb00': '4ce04c', '00a600': '2fc42f', '008d00': '1ea01e', '007600': '128012'}), (3, 1))
    stone = {'95a7a2': '8c8478', 'd6b7e5': 'c9c0b0', 'c1acd3': 'aaa294', 'f0f0f0': 'dcd4c4', 'd2e0d6': 'b8b0a0',
             '9684af': '746c60', 'b3c3bc': '9a9284', '596d6d': '5a5248', '778a87': '6c6458', '6c5b8a': '4c453c'}
    out['mt_skin'] = put(base(violet), sprite('sprites/items/armor_plate.png', swap=stone), (2, 2))
    out['mt_crit'] = put(base(violet), sprite('interfaces/hero_icons/snipers_mark.png', swap={
        'ff3333': 'ffcf32', 'cccccc': 'f0e4ff'}), (0, 0), line=False)
    out['mt_thirst'] = put(base(violet), sprite('sprites/items/artifact_chalice3.png', swap={
        '6b0b0e': 'e0202c', '5e0a0c': 'b01420'}), (2, 1))
    im = base(violet)
    for x, y, n in ((1, 3, 4), (6, 2, 5), (2, 13, 5), (9, 13, 4)):
        for k in range(n):
            im.putpixel((x + k, y), rgb('b98cff'))
    out['mt_swift'] = put(im, sprite('sprites/items/artifact_boots.png'), (0, 4))
    return out


# ---------------------------------------------------------------- talentos das faixas 5 e 6 de um personagem só

SHIELD = '''
aaaaaaaaaaa
abbbbbbbbba
abbbbbbbbba
abbbbbbbbba
abbbbbbbbba
abbbbbbbbba
abbbbbbbbba
.abbbbbbba.
..abbbbba..
...abbba...
....aba....
.....a.....'''


def exclusive():
    """27/12: gelo no fundo do Espectral, escudo no fundo branco do Guerreiro (como a Determinação de Ferro)"""
    teal = '145064'
    #o floco do Shattered: o quarto de cima do ícone de gelo, espelhado (o de baixo tem a marca do canto)
    src, flake = Image.open(TAL / 'james_deep_winter.png').convert('RGBA'), Image.new('RGBA', (16, 16))
    for y in range(8):
        for x in range(8):
            p = src.getpixel((x, y))
            if p[3] and p != src.getpixel((2, 0)) and p[:3] != (0, 0, 0):
                for at in ((x, y), (15 - x, y), (x, 15 - y), (15 - x, 15 - y)):
                    flake.putpixel(at, p)
    out = {'sp_eternal_ice': marked(put(base(teal), flake, (0, 0)), 'clock')}
    a, b = Image.new('RGBA', (16, 16)), Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            if x + y < 14:
                a.putpixel((x, y), flake.getpixel((x, y)))
            elif x + y > 16:
                b.putpixel((x, y), flake.getpixel((x, y)))
    im = put(put(base(teal), a, (-1, -1)), b, (1, 1))
    for at in ((13, 1), (12, 3), (10, 4), (4, 10), (3, 12), (1, 13), (14, 4), (5, 14)):
        im.putpixel(at, rgb('99ffff'))
    out['sp_shatter'] = im
    wall = draw(SHIELD, {'a': '7f7f7f', 'b': 'c9c9c9'})
    for y in range(1, 11):
        for x in range(1, 10):
            row = (y - 1) // 3
            if wall.getpixel((x, y)) == rgb('c9c9c9') and ((y - 1) % 3 == 2 or (x + row % 2 * 2) % 4 == 0):
                wall.putpixel((x, y), rgb('616161'))
    out['wr_bulwark'] = put(base('ffffff'), wall, (3, 2))
    split = draw(SHIELD, {'a': '7f7f7f', 'b': 'e5e5e5'})
    for at in ((6, 0), (5, 1), (6, 2), (5, 3), (4, 4), (5, 5), (6, 6), (5, 7)):
        split.putpixel(at, K)
    out['wr_last_stand'] = marked(put(base('ffffff'), split, (2, 1)), 'heart')
    return out


# ---------------------------------------------------------------- poderes da Elemental (sem fundo, como todo poder)

def powers():
    out = {}
    wind = {'8e4622': '6c6c6c', '6b1309': '848484', 'c18d23': '9e9e9e', 'f5db52': 'cccccc', 'fffa55': 'e3e3e3',
            'fffe9a': 'fefefe', '4f0201': '848484', '5e0303': '9e9e9e', '630604': 'b6b6b6'}
    out['james_power_56'] = sprite('sprites/items/james_power_3.png', swap=wind)
    # as pedras do próprio poder (LavaSpikes.java), nas mesmas cores: três espinhos inclinados saindo da lava
    out['james_power_54'] = draw('''
.............hk.
............hmk.
.......hk...hmk.
......hmk..hmdk.
......hmk..hmdk.
.....hmdk.hmmdk.
.....hmdk.hmddk.
..hk.hmdkkhLddk.
.hmkhmmdkhmLddk.
.hmkhmLdkhmdLdk.
hmdkhLddhmmdLdk.
hmdkmLddhmLdddk.
hmLrmdLrhmLrddrk
rLoyroLoyLoyoLor
.roLyyLoyyLyoor.
..rrroorrroorr..''', {'h': 'a58c8c', 'm': '7d6468', 'd': '5a444a', 'k': '3b2a30', 'L': 'ff8822', 'o': 'e8501a',
                      'r': 'b8321a', 'y': 'ffe070'})
    return out


if __name__ == '__main__':
    test = Path(sys.argv[1]) if len(sys.argv) > 1 else None
    hero, tal, item = (test,) * 3 if test else (HERO, TAL, A / 'sprites/items')
    done = {n: f() for n, f in ICONS.items()}
    for n, im in done.items():
        im.save(hero / ('james_%s.png' % n))
    for n in ('necromante', 'doppelganger'):
        done[n] = Image.open(HERO / ('james_%s.png' % n)).convert('RGBA')
    for n, (b, *marks) in TALENTS.items():
        for end, m in zip('123' if n.startswith('sc_') else 'abc', marks):
            marked(done[b], m).save(tal / ('james_%s_%s.png' % (n, end)))
    for n, im in list(shared().items()) + list(exclusive().items()):
        im.save(tal / ('james_%s.png' % n))
    for n, im in powers().items():
        im.save(item / (n + '.png'))
    print('ícones:', len(ICONS), 'talentos:', len(TALENTS) * 3 + len(shared()) + len(exclusive()), 'poderes:', len(powers()))
