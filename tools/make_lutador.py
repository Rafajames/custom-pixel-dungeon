#!/usr/bin/env python3
"""Arte nova do Lutador (15/12): Luvas de Combate a partir das Luvas do Shattered (gloves.png,
mesmo desenho, couro vermelho e faixa branca no punho) e os ícones dos poderes Contra-Ataque (45)
e Arremesso (46), sem fundo, na paleta laranja/dourada dos outros poderes do Lutador.
Rodar na raiz do repositório."""
from PIL import Image

D = 'core/src/main/assets/sprites/items/'

# --- Luvas de Combate: recolorir as luvas do Shattered
RECOLOR = {
    (174, 123, 73): (210, 62, 48),   # couro
    (143, 99, 57): (160, 36, 30),    # sombra
    (128, 81, 35): (122, 22, 18),    # sombra funda
    (158, 111, 65): (186, 48, 38),   # meio-tom
    (118, 62, 18): (232, 228, 216),  # faixa do punho
    (97, 49, 11): (172, 166, 154),   # faixa, sombra
}
src = Image.open(D + 'gloves.png').convert('RGBA')
out = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
px = src.load()
for y in range(src.height):
    for x in range(src.width):
        p = px[x, y]
        if p[3] == 0: continue
        out.putpixel((x + 2, y), RECOLOR.get(p[:3], p[:3]) + (255,))
out.save(D + 'james_gloves.png')

# --- ícones dos poderes
PAL = {
    'k': (79, 2, 1), 'd': (122, 13, 4), 'a': (206, 79, 5), 'b': (236, 123, 10), 'c': (252, 176, 21),
    'g': (255, 198, 27), 'h': (255, 218, 55), 'w': (255, 255, 255), 'l': (255, 250, 170),
    's': (90, 90, 100), 'S': (140, 140, 150), 'T': (190, 190, 200), 'm': (70, 50, 40), 'n': (120, 90, 60),
}
ICONS = {
    # Contra-Ataque: escudo dourado com a seta que volta
    45: '''
................
..dddddddddddd..
..dhhhhhhhhhhd..
..dhggggggggcd..
..dhgggwwwwgcd..
..dhggwggggwbd..
..dhgwwwgggwbd..
..dhwwwwwggwbd..
..dhggwggggwbd..
...dhggggggbd...
...dhgggggcbd...
....dhgggcbd....
....ddhgcbdd....
.....ddhbdd.....
.......dd.......
................''',
    # Arremesso: inimigo girando no ar contra a parede, com o rastro do golpe
    46: '''
................
..........k.k...
.........knnnk..
...w....knmmwnk.
..w.w...knmmmnk.
.......w.knnnk..
......h...k.k...
.....hg.........
....hgc.........
...hgc..........
.ddgcb..........
dccdcb..........
dhhcdd..........
dgccbd..........
.dddd...........
................''',
}
for n, art in ICONS.items():
    rows = [r for r in art.strip('\n').split('\n')]
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': im.putpixel((x, y), PAL[ch] + (255,))
    im.save(D + 'james_power_%d.png' % n)
print('ok')
