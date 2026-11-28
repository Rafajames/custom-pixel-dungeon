#!/usr/bin/env python3
"""Telas de seleção (800x450) dos personagens novos, em pixel art. Rodar na raiz."""
import random
from PIL import Image, ImageDraw, ImageFilter

D = 'core/src/main/assets/'
W, H = 200, 112
SCENES = {   # céu em cima, céu embaixo, brilho, chão
    'fighter':   ((40, 14, 12), (150, 70, 30), (255, 150, 60), (50, 28, 22)),
    'archer':    ((8, 22, 30), (30, 90, 70), (130, 255, 190), (14, 36, 24)),
    'spectral':  ((8, 12, 36), (50, 80, 140), (150, 220, 255), (20, 26, 52)),
    'summoner':  ((18, 6, 30), (70, 30, 100), (130, 255, 160), (26, 12, 38)),
    'elemental': ((24, 4, 4), (140, 40, 10), (255, 200, 60), (34, 10, 6)),
}

def splash(kind):
    top, bottom, glow, ground = SCENES[kind]
    rng = random.Random(kind)
    im = Image.new('RGB', (W, H))
    d = ImageDraw.Draw(im)
    for y in range(H):
        k = y / H
        d.line((0, y, W, y), tuple(int(a + (b - a) * k) for a, b in zip(top, bottom)))

    # halo atrás do personagem
    halo = Image.new('L', (W, H), 0)
    ImageDraw.Draw(halo).ellipse((62, 8, 138, 92), fill=150)
    im = Image.composite(Image.new('RGB', (W, H), glow), im, halo.filter(ImageFilter.GaussianBlur(14)))
    d = ImageDraw.Draw(im)
    dark = tuple(c // 2 for c in ground)

    # cenário de cada um
    if kind == 'fighter':        # montanhas e pilares de arena
        d.polygon([(0, 90), (40, 45), (75, 90)], fill=dark); d.polygon([(120, 90), (165, 40), (200, 90)], fill=dark)
        for x in (18, 172):
            d.rectangle((x, 36, x + 9, 96), fill=ground); d.rectangle((x - 3, 32, x + 12, 38), fill=ground)
    elif kind == 'archer':       # floresta e lua
        d.ellipse((150, 10, 172, 32), fill=(220, 255, 230))
        for x in range(-6, W, 17):
            h = rng.randint(30, 65)
            d.polygon([(x, 96), (x + 9, 96 - h), (x + 18, 96)], fill=dark if x % 2 else ground)
    elif kind == 'spectral':     # portão torii e lua grande
        d.ellipse((120, 6, 168, 54), fill=(215, 235, 255))
        d.rectangle((30, 34, 36, 96), fill=dark); d.rectangle((74, 34, 80, 96), fill=dark)
        d.rectangle((20, 30, 90, 36), fill=dark); d.rectangle((28, 44, 82, 48), fill=dark)
    elif kind == 'summoner':     # círculo de invocação e lápides
        for r in (46, 36):
            d.ellipse((100 - r, 92 - r // 4, 100 + r, 92 + r // 4), outline=glow)
        for x in (14, 40, 160, 182):
            d.rounded_rectangle((x - 7, 70, x + 7, 96), 6, fill=dark)
    else:                        # vulcão e lava
        d.polygon([(20, 96), (70, 38), (130, 38), (185, 96)], fill=dark)
        d.polygon([(86, 38), (100, 48), (114, 38)], fill=(255, 180, 40))
        for x in (80, 100, 118):
            d.line((x, 42, x + rng.randint(-14, 14), 92), fill=(255, 110, 20), width=2)
    d.rectangle((0, 92, W, H), fill=ground)
    for _ in range(90):          # pedrinhas
        x, y = rng.randrange(W), rng.randrange(93, H)
        d.point((x, y), dark)

    # o próprio personagem, grande, com a armadura mais alta
    sheet = Image.open(D + f'sprites/chars/james_{kind}.png').convert('RGBA')
    frame = 15 * 12 if kind != 'archer' else 14 * 12
    hero = sheet.crop((frame, 3 * 15, frame + 12, 4 * 15))
    big = hero.resize((72, 90), Image.NEAREST)
    shadow = Image.new('L', (W, H), 0)
    ImageDraw.Draw(shadow).ellipse((68, 92, 132, 102), fill=160)
    im = Image.composite(Image.new('RGB', (W, H), (0, 0, 0)), im, shadow.filter(ImageFilter.GaussianBlur(2)))
    im.paste(big, (64, 8), big)
    d = ImageDraw.Draw(im)

    # efeitos na frente
    if kind == 'fighter':
        for cx, cy in ((70, 62), (134, 62)):
            for r, c in ((9, (255, 120, 30)), (5, (255, 220, 90)), (2, (255, 255, 230))):
                d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=c)
    elif kind == 'archer':
        for y in (40, 56, 72):
            x = 134 + rng.randint(0, 10)
            d.line((x, y, x + 34, y - 6), fill=(190, 255, 220)); d.polygon([(x + 34, y - 9), (x + 41, y - 7), (x + 35, y - 3)], fill=(255, 255, 255))
    elif kind == 'spectral':
        d.arc((52, 24, 168, 118), 285, 30, fill=(255, 255, 255), width=3)
        d.arc((56, 30, 162, 112), 290, 25, fill=(140, 220, 255), width=2)
    elif kind == 'summoner':
        for cx, cy in ((46, 40), (152, 34), (160, 70), (40, 74)):
            d.ellipse((cx - 5, cy - 6, cx + 5, cy + 4), fill=glow); d.polygon([(cx - 5, cy), (cx, cy + 12), (cx + 5, cy)], fill=glow)
            d.point((cx - 2, cy - 1), (20, 0, 30)); d.point((cx + 2, cy - 1), (20, 0, 30))
    else:
        for x in (52, 148):
            d.polygon([(x - 9, 92), (x - 3, 62), (x, 78), (x + 4, 50), (x + 10, 92)], fill=(255, 100, 20))
            d.polygon([(x - 3, 92), (x + 2, 70), (x + 6, 92)], fill=(255, 220, 70))
    for _ in range(70):          # partículas
        x, y = rng.randrange(W), rng.randrange(0, 92)
        if not 66 < x < 134:
            d.point((x, y), glow)
    return im.resize((800, 450), Image.NEAREST)

if __name__ == '__main__':
    sheet = Image.new('RGB', (400, 675))
    for i, kind in enumerate(SCENES):
        s = splash(kind)
        s.save(D + f'splashes/james_{kind}.jpg', quality=93)
        sheet.paste(s.resize((400, 225)), (0, i * 225)) if i < 3 else None
    full = Image.new('RGB', (800, 675), (20, 20, 20))
    for i, kind in enumerate(list(SCENES) + ['cleric']):
        full.paste(Image.open(D + f'splashes/james_{kind}.jpg').resize((400, 225)), ((i % 2) * 400, i // 2 * 225))
    full.save('/home/claude/previa_selecao.png')
    print('ok')
