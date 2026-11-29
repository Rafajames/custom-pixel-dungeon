#!/usr/bin/env python3
"""Ícones 16x16 dos arcos e cajados novos. Rodar na raiz do repositório."""
from PIL import Image, ImageDraw

D = 'core/src/main/assets/sprites/items/james_'
OUT = (20, 18, 30, 255)

def save(im, name):
    base = im.copy()
    for y in range(16):
        for x in range(16):
            if not base.getpixel((x, y))[3] and any(
                    0 <= x + a < 16 and 0 <= y + b < 16 and base.getpixel((x + a, y + b))[3]
                    for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                im.putpixel((x, y), OUT)
    im.save(D + name + '.png')

for name, wood, tip, size in (('bow_short', (160, 110, 60), (230, 230, 230), 3), ('bow_long', (110, 75, 45), (200, 200, 210), 1),
                              ('bow_elven', (90, 190, 110), (240, 230, 140), 2), ('bow_dragon', (190, 50, 40), (255, 180, 40), 1)):
    im = Image.new('RGBA', (16, 16))
    d = ImageDraw.Draw(im)
    a, b = size, 15 - size
    d.line([(a, a), (b, b)], fill=(220, 220, 220, 255))                       # corda
    d.line([(a, a), (b - 2, a + 1), (b - 1, a + 3), (b, b)], fill=wood + (255,), width=2)
    for p in ((a, a), (b, b)):
        d.point(p, fill=tip + (255,))
    save(im, name)

for name, gem in (('staff_meteor', (255, 120, 30)), ('staff_vampire', (200, 20, 60)),
                  ('staff_storm', (90, 190, 255)), ('staff_void', (150, 60, 210))):
    im = Image.new('RGBA', (16, 16))
    d = ImageDraw.Draw(im)
    d.line([(2, 13), (10, 5)], fill=(130, 90, 55, 255), width=2)
    d.ellipse([9, 1, 14, 6], fill=gem + (255,))
    d.point((11, 2), fill=(255, 255, 255, 255))
    save(im, name)
