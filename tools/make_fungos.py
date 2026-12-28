#!/usr/bin/env python3
"""Arte da mina dos fungos que o Shattered deixou pela metade: a sentinela, o cogumelo gigante e o nó de micélio.

No original os dois primeiros são só um cogumelo do chão ampliado 2 e 3 vezes, sem animação, e o nó não existe. Aqui
eles são redesenhados no tamanho certo do pixel, com as mesmas cores e a mesma luz dos cogumelos do chão das cavernas.

Uso: python3 tools/make_fungos.py
"""
import math
import os

from PIL import Image

ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "core", "src", "main", "assets")

# as cores dos cogumelos de tiles_caves.png
LIGHT, MID, DARK, DEEP = (185, 214, 97), (140, 155, 82), (94, 93, 54), (52, 74, 42)
SPOT, GLOW = (79, 131, 62), (94, 187, 68)
STEM, STEM_MID, STEM_DARK = (127, 141, 95), (100, 110, 62), (83, 79, 62)
SHADE = (41, 24, 30)


def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), c + (255,))


def cap(im, cx, top, half, high, spots, glow=False):
    """chapéu: cúpula clara em cima à esquerda, escura embaixo à direita, e as lâminas na sombra"""
    for j in range(high):
        t = (high - j - 0.5) / high
        w = int(round(half * math.sqrt(1 - t * t) + 0.3))
        for x in range(cx - w, cx + w + 1):
            u = (x - cx) / half
            lit = math.hypot((u + 0.42) * 0.75, (j / high - 0.12) * 0.95) + (0.05 if (x * 3 + j * 5) % 7 == 0 else 0)
            c = LIGHT if lit < 0.52 else MID if lit < 1.02 else DARK
            put(im, x, top + j, c)
        # beirada
        if w > 2:
            put(im, cx + w, top + j, MID if j < high / 3 else DARK)
            if j < high / 2:
                put(im, cx - w, top + j, MID)
    for j, cut in enumerate((1, max(2, half // 3))):
        for x in range(cx - half + cut, cx + half - cut + 1):
            put(im, x, top + high + j, DARK if j == 0 else (DEEP if (x - cx) % 2 else SHADE))
    for sx, sy, r in spots:
        for dx in range(r):
            for dy in range(max(1, r - 1)):
                on = dx == 0 and dy == 0
                put(im, cx + sx + dx, top + sy + dy, GLOW if on or glow else SPOT)


def stem(im, cx, top, bottom, half, foot):
    for y in range(top, bottom + 1):
        w = half + (foot if y == bottom else (foot + 1) // 2 if y == bottom - 1 else 0)
        for x in range(cx - w, cx + w + 1):
            u = x - cx
            c = SHADE if y == top else STEM_DARK if y == top + 1 or u == w else STEM if u <= -w + max(1, w // 2 + 1) else STEM_MID
            put(im, x, y, c)


def small(im, x, y, w):
    """cogumelo pequeno do chão: chapéu de w casas e o cabo embaixo"""
    for i in range(w):
        put(im, x + i, y, LIGHT if i < w - 1 else MID)
        put(im, x + i, y + 1, MID if i else LIGHT)
    put(im, x + w - 2, y + 1, SPOT)
    put(im, x + 1, y, GLOW)
    put(im, x + w // 2, y + 2, SHADE)
    put(im, x + w // 2, y + 3, STEM)


def wilt(im, amount):
    """murcha: encolhe em direção ao chão e escurece"""
    h = max(4, int(im.height * (1 - amount)))
    flat = im.resize((im.width, h), Image.NEAREST)
    out = Image.new("RGBA", im.size, (0, 0, 0, 0))
    out.paste(flat, (0, im.height - h))
    k = 1 - amount * 0.6
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a:
                px[x, y] = (int(r * k), int(g * k * 0.92), int(b * k), 255)
    return out


def sheet(frames, path):
    w, h = frames[0].size
    out = Image.new("RGBA", (w * len(frames), h), (0, 0, 0, 0))
    for i, f in enumerate(frames):
        out.paste(f, (i * w, 0))
    out.save(os.path.join(ASSETS, path), optimize=True)


def sentry(drop=0, glow=False, wide=0):
    im = Image.new("RGBA", (18, 24), (0, 0, 0, 0))
    stem(im, 9, 10 + drop, 23, 1, 2)
    put(im, 8, 15, STEM_DARK)
    put(im, 9, 18, STEM_DARK)
    cap(im, 9, 1 + drop, 7 + wide, 8 - (1 if wide else 0) + 0, [(-3, 2, 2), (2, 3, 2), (-1, 5, 2), (4, 5, 1)], glow)
    return im


def core(drop=0, glow=False, wide=0):
    im = Image.new("RGBA", (36, 34), (0, 0, 0, 0))
    stem(im, 18, 17 + drop, 33, 4, 4)
    for x, y in ((15, 22), (15, 23), (18, 25), (18, 26), (20, 21), (16, 29), (21, 28), (21, 29)):
        put(im, x, y, STEM_DARK)
    # raízes que entram no chão
    for x, y in ((9, 33), (8, 33), (10, 32), (27, 33), (28, 33), (26, 32)):
        put(im, x, y, STEM_MID)
    cap(im, 18, 1 + drop, 15 + wide, 14, [(-9, 5, 3), (-3, 2, 3), (4, 5, 4), (-6, 10, 3), (0, 9, 2), (9, 9, 3), (-12, 10, 2), (5, 11, 2)], glow)
    small(im, 3, 28, 5)
    small(im, 28, 27, 6)
    small(im, 24, 30, 4)
    return im


def node():
    """cogumelos e fios de micélio que saem da rocha"""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    veins = [(7, 7), (6, 8), (5, 9), (4, 9), (3, 10), (2, 11), (1, 11), (9, 8), (10, 9), (11, 9), (12, 10), (13, 11), (14, 11),
             (7, 9), (7, 10), (8, 11), (8, 12), (7, 13), (6, 14), (9, 6), (10, 5), (11, 4), (12, 3), (13, 3), (6, 6), (5, 5), (4, 4), (3, 4), (2, 3),
             (10, 13), (11, 14), (5, 12), (4, 13), (3, 14)]
    for x, y in veins:
        put(im, x, y, STEM_MID if (x + y) % 3 else STEM)
    for x, y in ((3, 10), (12, 10), (11, 4), (4, 4), (8, 12)):
        put(im, x, y, GLOW)
    cap(im, 8, 5, 4, 4, [(-2, 1, 2), (1, 2, 1)], True)
    small(im, 11, 8, 4)
    small(im, 1, 5, 4)
    return im


s = sentry()
sheet([s, sentry(1), sentry(1, True, 1), sentry(0, True), wilt(s, .2), wilt(s, .5), wilt(s, .72)], "sprites/chars/fungal_sentry.png")
c = core()
sheet([c, core(1), core(2, True, 1), core(0, True), wilt(c, .15), wilt(c, .4), wilt(c, .6), wilt(c, .75)], "sprites/chars/fungal_core.png")
node().save(os.path.join(ASSETS, "environment/custom_tiles/fungal_node.png"), optimize=True)
