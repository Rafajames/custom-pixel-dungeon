#!/usr/bin/env python3
"""Ícones 16x16 dos poderes, no estilo dos ícones de habilidade do jogo (fundo liso + símbolo chapado).
Alguns são os próprios ícones oficiais do Shattered Pixel Dungeon (GPL-3, interfaces/hero_icons.png).
Uso: python3 tools/make_power_icons.py caminho/para/hero_icons.png"""
import sys
from PIL import Image, ImageDraw

D = 'core/src/main/assets/sprites/items/'
sheet = Image.open(sys.argv[1]).convert('RGBA')

def official(n):
    x, y = (n % 8) * 16, (n // 8) * 16
    return sheet.crop((x, y, x + 16, y + 16))

mask = official(16).getchannel('A')

def tile(bg):
    im = Image.new('RGBA', (16, 16), bg + (255,))
    im.putalpha(mask)
    return im

def fire_fist(d):
    d.polygon([(2, 13), (3, 6), (5, 8), (6, 2), (9, 5), (11, 1), (13, 7), (13, 13)], fill=(255, 190, 0))
    d.rectangle((5, 7, 12, 11), fill=(255, 255, 200)); d.rectangle((6, 12, 10, 13), fill=(255, 255, 200))
    for x in (7, 9, 11):
        d.line((x, 7, x, 9), fill=(255, 190, 0))
def bolt(d):
    d.polygon([(9, 1), (3, 9), (7, 9), (5, 14), (13, 6), (9, 6), (12, 1)], fill=(255, 255, 0))
    d.line((9, 3, 6, 8), fill=(255, 255, 255))
def tornado(d):
    for y, a, b, c in ((2, 2, 13, 1), (4, 3, 12, 0), (6, 3, 11, 1), (8, 5, 11, 0), (10, 6, 10, 1), (12, 6, 8, 0)):
        d.rectangle((a, y, b, y + 1), fill=(255, 255, 255) if c else (130, 220, 220))
def ice_strike(d):
    d.polygon([(13, 2), (10, 10), (2, 13), (5, 5)], fill=(150, 235, 255))
    d.line((12, 3, 3, 12), fill=(255, 255, 255)); d.rectangle((2, 2, 3, 3), fill=(255, 255, 255)); d.rectangle((12, 12, 13, 13), fill=(255, 255, 255))
def meteors(d):
    for x, y in ((8, 9), (10, 3), (3, 6)):
        d.line((x - 2, y - 3, x + 1, y), fill=(255, 190, 0), width=2)
        d.rectangle((x, y, x + 3, y + 3), fill=(255, 255, 160)); d.point((x + 3, y + 3), (255, 190, 0))
def hole(d):
    d.ellipse((1, 1, 14, 14), fill=(205, 70, 255)); d.ellipse((3, 3, 12, 12), fill=(120, 20, 190)); d.ellipse((5, 5, 10, 10), fill=(10, 0, 20))
    d.arc((2, 2, 13, 13), 180, 280, fill=(255, 255, 255))
def nova(d):
    for line in ((7, 1, 7, 14), (1, 7, 14, 7), (3, 3, 12, 12), (12, 3, 3, 12)):
        d.line(line, fill=(150, 235, 255))
    d.rectangle((5, 5, 9, 9), fill=(255, 255, 255))
def storm(d):
    d.rectangle((3, 3, 12, 5), fill=(220, 225, 235)); d.rectangle((5, 1, 9, 2), fill=(220, 225, 235)); d.rectangle((2, 4, 13, 5), fill=(150, 160, 185))
    for x in (3, 8):
        d.line((x + 3, 7, x, 11), fill=(255, 255, 0), width=2); d.line((x, 11, x + 2, 11), fill=(255, 255, 0)); d.line((x + 2, 11, x, 14), fill=(255, 255, 0))
def ally(d):
    c = (110, 255, 150)
    d.ellipse((4, 2, 11, 9), fill=c); d.rectangle((4, 6, 11, 12), fill=c)
    for x in (4, 7, 11):
        d.line((x, 12, x, 13), fill=c)
    for x in (6, 9):
        d.rectangle((x, 5, x, 7), fill=(0, 60, 30))

# número oficial, ou (fundo, desenho)
ICONS = {0: ((160, 30, 0), fire_fist), 1: 28, 2: ((95, 80, 0), bolt), 3: ((0, 100, 105), tornado),
         4: 17, 5: 24, 6: 19, 7: 25, 8: 31, 9: ((0, 85, 40), ally), 10: 33,
         11: ((0, 50, 110), ice_strike), 12: ((120, 20, 10), meteors), 13: ((40, 0, 70), hole),
         14: ((20, 60, 140), nova), 25: ((45, 50, 80), storm), 26: 18}

preview = Image.new('RGBA', (6 * 140, 3 * 140), (52, 54, 62, 255))
for pos, (n, spec) in enumerate(sorted(ICONS.items())):
    if isinstance(spec, int):
        im = official(spec)
    else:
        im = tile(spec[0])
        spec[1](ImageDraw.Draw(im))
        im.putalpha(mask)
    im.save(D + f'james_power_{n}.png')
    preview.alpha_composite(im.resize((128, 128), Image.NEAREST), ((pos % 6) * 140 + 6, (pos // 6) * 140 + 6))
preview.save('/home/claude/previa_poderes.png')
