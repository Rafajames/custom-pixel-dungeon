#!/usr/bin/env python3
"""Grupo A. Uso: python3 tools/make_grupoA.py <pasta com os clones Magic Ling PD e Summoning PD>. GPL-3.0."""
import json, os, sys
from PIL import Image
src = sys.argv[1]
A = 'core/src/main/assets/'; J = 'core/src/main/java/com/qsr/customspd/'
ML = src + '/LingASDJ_Magic_Ling_Pixel_Dungeon/core/src/main/assets/environment/'
SU = src + '/TrashboxBobylev_Summoning-Pixel-Dungeon/core/src/main/assets/'
# classe, textura, água (None = padrão da região), classe base, último andar da região, chefe
W = [('Jungle', ML+'tiles_sewers.png', None, 'SewerLevel', '4', '5'),
     ('FrozenJail', ML+'tiles_prison.png', None, 'PrisonLevel', '9', '10'),
     ('StoneCity', ML+'tiles_city.png', None, 'CityLevel', '19', '20'),
     ('GothicHalls', ML+'tiles_halls.png', None, 'HallsLevel', '24', '25'),
     ('DarkPalace', ML+'tiles_palace.png', ML+'water_palace.png', 'HallsLevel', '24', '25'),
     ('BlueTomb', ML+'tiles_tomb.png', ML+'water_tomb.png', 'HallsLevel', '24', '25'),
     ('TheCore', SU+'sounds/tiles_thecore.png', SU+'sounds/water_thecore.png', 'HallsLevel', '24', '25')]
WATER = {'SewerLevel': 0, 'PrisonLevel': 1, 'CityLevel': 3, 'HallsLevel': 4}
path = A + 'dungeon/dungeon.json'; d = json.load(open(path)); f = d['dungeon']
for n, (cls, tiles, water, base, region, boss) in enumerate(W):
    low = cls.lower()
    t = 'environment/worlds/tiles_%s.png' % low
    im = Image.open(tiles).convert('RGBA'); assert im.size == (256, 256)
    box = (0, 48, 80, 64)
    r, g, b, a = im.crop(box).split()
    r, g, b = [c.point(lambda v: v * 35 // 100) for c in (r, g, b)]
    im.paste(Image.merge('RGBA', (r, g, b, a)), box); im.save(A + t)
    w = 'environment/water%d.png' % WATER[base]
    if water:
        w = 'environment/worlds/water_%s.png' % low; Image.open(water).save(A + w)
    open(J + 'levels/%sLevel.java' % cls, 'w').write('''package com.qsr.customspd.levels;

/** Cenário de %s (GPL-3.0). */
public class %sLevel extends %s {
	@Override
	public String tilesTex() { return "%s"; }
	@Override
	public String waterTex() { return "%s"; }
}
''' % ('Summoning Pixel Dungeon' if tiles.startswith(SU) else 'Magic Ling Pixel Dungeon', cls, base, t, w))
    last = f[boss]['entrances'][0]; name = region + 'z%d' % n
    fl = dict(f[last], layout=cls + 'Level', entrances=[last], exits=[boss], chasm=boss)
    f[name] = fl; f[last]['exits'] = [name]; f[last]['chasm'] = name; f[boss]['entrances'] = [name]
    d['sou_distribution'].append({'quantity': 1, 'levels': [last, name]})
json.dump(d, open(path, 'w'), indent=2)
c = '1'; k = 1
while f[c]['exits'][0] != c: c = f[c]['exits'][0]; k += 1
print(len(f), 'andares; caminho', k)
