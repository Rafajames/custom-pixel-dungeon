#!/usr/bin/env python3
"""Ícones 16x16 dos poderes (0 a 14) para o livro e a barra. Rodar na raiz do repositório."""
from PIL import Image, ImageDraw

D = 'core/src/main/assets/sprites/items/'
# paleta apagada, no tom dos itens do jogo
W, Y, O, R = (226, 224, 210, 255), (214, 178, 72, 255), (176, 100, 48, 255), (140, 52, 46, 255)
C, B, G, P = (134, 186, 196, 255), (72, 108, 160, 255), (106, 160, 92, 255), (132, 92, 158, 255)
S, DK = (198, 150, 112, 255), (38, 30, 36, 255)

def fist(d, color, x=0, y=0):
    d.rectangle((6 + x, 5 + y, 13 + x, 11 + y), fill=color)
    for k in (8, 10, 12):
        d.line((k + x, 5 + y, k + x, 7 + y), fill=DK)
    d.rectangle((7 + x, 12 + y, 10 + x, 13 + y), fill=color)

def p0(d):   # punho de fogo
    d.polygon([(1, 13), (4, 6), (5, 9), (7, 2), (9, 6), (11, 1), (12, 7), (6, 13)], fill=O)
    d.polygon([(3, 12), (6, 7), (8, 10)], fill=Y); fist(d, S)
def p1(d):   # rajada
    for y in (2, 7, 12):
        d.line((1, y + 1, 6, y + 1), fill=C); d.rectangle((9, y, 13, y + 2), fill=S); d.point((11, y), DK)
def p2(d):   # trovão
    d.polygon([(9, 1), (3, 9), (7, 9), (5, 15), (13, 6), (9, 6), (12, 1)], fill=Y); d.line((9, 3, 6, 8), fill=W)
def p3(d):   # chute tornado
    for i, (a, b) in enumerate(((2, 13), (3, 12), (5, 10), (6, 9))):
        d.arc((a, 2 + i * 3, b, 6 + i * 3), 0, 320, fill=C if i % 2 == 0 else W)
def p4(d):   # onda de impacto
    d.ellipse((1, 1, 14, 14), outline=B); d.ellipse((4, 4, 11, 11), outline=C); d.rectangle((7, 7, 8, 8), fill=W)
def p5(d):   # passo sombra
    d.ellipse((2, 2, 7, 7), fill=P); d.polygon([(2, 14), (3, 8), (6, 8), (8, 14)], fill=P)
    d.ellipse((8, 2, 13, 7), fill=(88, 66, 112, 255)); d.polygon([(8, 14), (9, 8), (12, 8), (14, 14)], fill=(88, 66, 112, 255))
    d.point((3, 4), W); d.point((5, 4), W)
def p6(d):   # onda ancestral
    d.ellipse((1, 9, 6, 14), fill=Y); d.line((4, 11, 14, 1), fill=O, width=5); d.line((4, 11, 14, 1), fill=Y, width=3)
    d.line((3, 12, 13, 2), fill=W)
def p7(d):   # lâmina esmeralda
    d.pieslice((0, 0, 15, 15), -70, 160, fill=G); d.pieslice((-3, -3, 12, 12), -70, 160, fill=(0, 0, 0, 0))
    d.arc((2, 2, 13, 13), -30, 120, fill=W)
def p8(d):   # aura suprema
    d.polygon([(1, 14), (3, 6), (5, 9), (8, 0), (11, 9), (13, 6), (14, 14)], fill=Y)
    d.ellipse((6, 6, 9, 9), fill=W); d.rectangle((6, 10, 9, 14), fill=O)
def ghost(d, x, y, color):
    d.ellipse((x, y, x + 5, y + 5), fill=color); d.rectangle((x, y + 3, x + 5, y + 6), fill=color)
    for k in (0, 2, 4):
        d.point((x + k, y + 7), color)
    d.point((x + 1, y + 2), W); d.point((x + 4, y + 2), W)
def p9(d):   # invocar aliado
    d.ellipse((3, 2, 12, 11), fill=G); d.rectangle((3, 6, 12, 12), fill=G)
    for x in (3, 6, 9, 12):
        d.line((x, 12, x, 14), fill=G)
    for x in (5, 9):
        d.rectangle((x, 5, x + 1, 7), fill=W); d.point((x + 1, 7), DK)
def p10(d):  # exército
    ghost(d, 1, 2, G); ghost(d, 9, 2, G); ghost(d, 5, 7, (150, 190, 132, 255))
def p11(d):  # golpe de gelo
    d.polygon([(8, 0), (11, 5), (9, 12), (7, 15), (5, 9), (5, 4)], fill=C); d.line((8, 2, 7, 12), fill=W)
    d.polygon([(2, 6), (4, 9), (3, 13), (1, 10)], fill=B); d.polygon([(13, 5), (15, 9), (13, 12), (11, 9)], fill=B)
def p12(d):  # chuva de meteoros
    for x, y in ((8, 8), (11, 2), (3, 3)):
        d.line((x - 3, y - 3, x + 1, y + 1), fill=O, width=2); d.ellipse((x, y, x + 3, y + 3), fill=R); d.point((x + 1, y + 1), Y)
def p13(d):  # buraco negro
    d.ellipse((1, 1, 14, 14), fill=P); d.ellipse((3, 3, 12, 12), fill=(78, 50, 104, 255)); d.ellipse((5, 5, 10, 10), fill=DK)
    d.arc((2, 2, 13, 13), 180, 300, fill=W)
def p14(d):  # nova de gelo
    for line in ((8, 1, 8, 14), (1, 8, 14, 8), (3, 3, 12, 12), (12, 3, 3, 12)):
        d.line(line, fill=C)
    d.rectangle((6, 6, 9, 9), fill=W)
    for p in ((6, 2), (10, 2), (6, 13), (10, 13), (2, 6), (2, 10), (13, 6), (13, 10)):
        d.point(p, B)

def finish(im):
    """sombra em 3 tons e contorno escuro, como os itens do jogo"""
    box = im.getbbox()
    art = im.crop(box)
    k = min(1, 14 / max(art.size))
    art = art.resize((round(art.width * k), round(art.height * k)), Image.NEAREST)
    base = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    base.paste(art, ((16 - art.width) // 2, (16 - art.height) // 2))
    solid = lambda x, y: 0 <= x < 16 and 0 <= y < 16 and base.getpixel((x, y))[3] > 0
    out = base.copy()
    for y in range(16):
        for x in range(16):
            r, g, b, a = base.getpixel((x, y))
            if a:
                f = 1.0
                if not solid(x - 1, y) or not solid(x, y - 1): f = 1.22
                elif not solid(x + 1, y) or not solid(x, y + 1) or not solid(x + 1, y + 1): f = 0.68
                out.putpixel((x, y), (min(255, int(r * f)), min(255, int(g * f)), min(255, int(b * f)), 255))
            elif solid(x - 1, y) or solid(x + 1, y) or solid(x, y - 1) or solid(x, y + 1):
                out.putpixel((x, y), DK)
    return out

preview = Image.new('RGBA', (5 * 150, 3 * 150), (52, 54, 62, 255))
for n in range(15):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    globals()[f'p{n}'](ImageDraw.Draw(im))
    im = finish(im)
    im.save(D + f'james_power_{n}.png')
    preview.alpha_composite(im.resize((128, 128), Image.NEAREST), ((n % 5) * 150 + 11, (n // 5) * 150 + 11))
preview.save('/home/claude/previa_poderes.png')
