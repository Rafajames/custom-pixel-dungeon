#!/usr/bin/env python3
"""Ícones próprios (16x16) das armas, flechas, anel e grimórios. Rodar na raiz do repositório."""
from PIL import Image, ImageDraw

D = 'core/src/main/assets/sprites/items/'
OUT = (20, 18, 30, 255)

def new():
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)

def outline(im):
    base = im.copy()
    for y in range(16):
        for x in range(16):
            if base.getpixel((x, y))[3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if 0 <= x + dx < 16 and 0 <= y + dy < 16 and base.getpixel((x + dx, y + dy))[3]:
                    im.putpixel((x, y), OUT)
                    break
    return im

def save(name, im):
    outline(im).save(D + f'james_{name}.png')

BROWN, GOLD, STEEL = (132, 86, 48, 255), (238, 190, 62, 255), (196, 204, 220, 255)
WHITE = (250, 252, 255, 255)

# lâmina do trovão: serrilhada como um raio
im, d = new()
d.line([(13, 1), (8, 6), (10, 7), (5, 11)], fill=(255, 224, 60, 255), width=2)
d.line([(13, 1), (9, 5)], fill=WHITE)
d.line((3, 9, 7, 13), fill=(70, 110, 220, 255), width=1)
d.line((4, 12, 2, 14), fill=BROWN, width=2); d.point((1, 14), GOLD)
save('thunder_blade', im)

# foice vampírica
im, d = new()
d.line((3, 14, 11, 3), fill=(70, 52, 66, 255), width=2)
d.polygon([(12, 2), (7, 1), (3, 3), (1, 8), (4, 5), (8, 4), (11, 5)], fill=(176, 30, 52, 255))
d.line([(2, 6), (4, 3), (8, 2), (11, 2)], fill=(255, 112, 112, 255))
d.point((2, 10), (176, 30, 52, 255)); d.point((13, 3), GOLD)
save('vampire_scythe', im)

# martelo sísmico
im, d = new()
d.line((2, 14, 9, 7), fill=BROWN, width=2)
d.polygon([(7, 1), (14, 8), (11, 11), (4, 4)], fill=(132, 126, 120, 255))
d.line((7, 2, 13, 8), fill=(188, 182, 172, 255))
d.line([(7, 5), (9, 6), (9, 8), (11, 9)], fill=(255, 140, 40, 255))
save('seismic_hammer', im)

# katana de gelo
im, d = new()
d.line([(14, 1), (11, 3), (5, 10)], fill=(130, 220, 255, 255), width=2)
d.line([(14, 1), (11, 4), (6, 9)], fill=WHITE)
d.line((3, 9, 7, 13), fill=GOLD)
d.line((4, 12, 1, 15), fill=(50, 70, 150, 255), width=2)
d.point((12, 7), (190, 240, 255, 255)); d.point((7, 3), (190, 240, 255, 255))
save('ice_katana', im)

# flechas: mesma haste, ponta e penas diferentes
def shaft(d, feather, x=0, y=0):
    d.line((2 + x, 13 + y, 11 + x, 4 + y), fill=BROWN)
    d.line((1 + x, 12 + y, 3 + x, 12 + y), fill=feather); d.line((3 + x, 14 + y, 3 + x, 12 + y), fill=feather)
    d.line((2 + x, 11 + y, 4 + x, 11 + y), fill=feather); d.line((4 + x, 13 + y, 4 + x, 11 + y), fill=feather)

def head(d, color, x=0, y=0):
    d.polygon([(14 + x, 1 + y), (9 + x, 3 + y), (12 + x, 6 + y)], fill=color)

im, d = new(); shaft(d, (232, 80, 50, 255))
d.ellipse((8, 2, 13, 7), fill=(60, 56, 66, 255)); d.line((12, 3, 14, 1), fill=GOLD); d.point((14, 0), (255, 90, 40, 255))
d.point((9, 3), WHITE); save('arrow_explosive', im)

im, d = new(); shaft(d, (80, 200, 220, 255))
d.polygon([(15, 0), (8, 4), (11, 5), (11, 8)], fill=STEEL); d.line((15, 0, 11, 4), fill=WHITE); save('arrow_piercing', im)

im, d = new()
for tx, ty in ((7, 1), (13, 2), (14, 8)):
    d.line((3, 12, tx, ty), fill=BROWN)
    d.rectangle((tx - 1, ty - 1, tx + 1, ty + 1), fill=STEEL); d.point((tx, ty), WHITE)
d.polygon([(3, 10), (1, 13), (3, 15), (5, 12)], fill=(110, 210, 80, 255))
save('arrow_triple', im)

im, d = new(); shaft(d, (190, 110, 250, 255)); head(d, (190, 110, 250, 255))
d.point((12, 3), WHITE); d.arc((6, 6, 15, 15), 0, 110, fill=(220, 170, 255, 255)); save('arrow_homing', im)

# anel da sorte: aro dourado com trevo
im, d = new()
d.ellipse((3, 6, 12, 14), outline=GOLD, width=2)
for cx, cy in ((6, 3), (9, 3), (6, 6), (9, 6)):
    d.ellipse((cx - 1, cy - 1, cx + 1, cy + 1), fill=(62, 204, 90, 255))
d.point((7, 4), (200, 255, 190, 255)); d.point((8, 5), (200, 255, 190, 255))
save('luck_ring', im)

# grimórios: capa por classe e um símbolo
def book(name, cover, light, sym):
    im, d = new()
    d.rectangle((2, 1, 13, 14), fill=cover)
    d.line((3, 1, 3, 14), fill=OUT); d.line((4, 2, 13, 2), fill=light)
    d.line((4, 13, 13, 13), fill=(232, 222, 190, 255))
    for p in ((12, 3), (12, 11)):
        d.point(p, GOLD)
    sym(d)
    save('book_' + name, im)

book('fighter', (190, 82, 36, 255), (240, 140, 70, 255),   # punho
     lambda d: (d.rectangle((6, 6, 11, 9), fill=GOLD), d.line((7, 5, 11, 5), fill=GOLD), d.line((8, 10, 10, 10), fill=GOLD),
                d.line((8, 6, 8, 7), fill=OUT), d.line((10, 6, 10, 7), fill=OUT)))
book('archer', (52, 118, 62, 255), (102, 180, 100, 255),   # arco
     lambda d: (d.arc((4, 4, 11, 11), -80, 80, fill=GOLD), d.line((8, 4, 8, 11), fill=WHITE), d.line((6, 8, 12, 8), fill=GOLD)))
book('spectral', (38, 46, 70, 255), (70, 90, 130, 255),    # alma
     lambda d: (d.ellipse((6, 4, 10, 8), fill=(80, 240, 190, 255)), d.line([(8, 8), (7, 10), (9, 11)], fill=(80, 240, 190, 255), width=2),
                d.point((7, 6), OUT), d.point((9, 6), OUT)))
book('summoner', (96, 48, 130, 255), (150, 90, 190, 255),  # olho
     lambda d: (d.polygon([(5, 8), (8, 5), (11, 8), (8, 11)], fill=(240, 220, 255, 255)), d.rectangle((7, 7, 9, 9), fill=(210, 40, 120, 255)),
                d.point((8, 8), OUT)))
book('elemental', (36, 90, 140, 255), (80, 150, 200, 255), # três elementos
     lambda d: (d.rectangle((7, 4, 9, 6), fill=(255, 120, 40, 255)), d.rectangle((5, 9, 7, 11), fill=(120, 220, 255, 255)),
                d.rectangle((9, 9, 11, 11), fill=(255, 230, 60, 255))))

# armadura ancestral: peitoral dourado com chama
im, d = new()
d.polygon([(1, 3), (4, 1), (6, 3), (9, 3), (11, 1), (14, 3), (14, 6), (12, 7), (12, 14), (3, 14), (3, 7), (1, 6)], fill=GOLD)
d.line((2, 3, 4, 2), fill=(255, 236, 150, 255)); d.line((11, 2, 13, 3), fill=(255, 236, 150, 255))
d.line((4, 8, 4, 13), fill=(255, 236, 150, 255)); d.line((11, 8, 11, 13), fill=(170, 112, 30, 255))
d.line((3, 12, 12, 12), fill=(170, 112, 30, 255))
d.polygon([(7, 5), (10, 8), (9, 10), (6, 10), (5, 8)], fill=(224, 64, 30, 255)); d.rectangle((7, 8, 8, 10), fill=(255, 210, 60, 255))
save('ancestral_armor', im)

names = ['ancestral_armor', 'thunder_blade', 'vampire_scythe', 'seismic_hammer', 'ice_katana', 'arrow_explosive', 'arrow_piercing',
         'arrow_triple', 'arrow_homing', 'luck_ring', 'book_fighter', 'book_archer', 'book_spectral',
         'book_summoner', 'book_elemental']
sheet = Image.new('RGBA', (8 * 160, 2 * 160), (52, 54, 62, 255))
for i, n in enumerate(names):
    sheet.alpha_composite(Image.open(D + f'james_{n}.png').resize((144, 144), Image.NEAREST), ((i % 8) * 160 + 8, (i // 8) * 160 + 8))
sheet.save('/home/claude/previa_itens.png')

# adaga de caça
im, d = new()
d.polygon([(13, 2), (7, 5), (5, 8), (8, 11), (11, 8)], fill=STEEL)
d.line((12, 3, 7, 8), fill=WHITE)
d.line((3, 8, 8, 13), fill=GOLD, width=1)
d.line((5, 11, 2, 14), fill=BROWN, width=2)
save('hunter_dagger', im)
