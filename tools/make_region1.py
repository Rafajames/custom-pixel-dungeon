#!/usr/bin/env python3
"""Região 1 (natureza e esgotos). Uso: python3 tools/make_region1.py <clone do onyx>. GPL-3.0."""
import glob, json, re, sys
from PIL import Image
onyx = sys.argv[1]
A = 'core/src/main/assets/'; J = 'core/src/main/java/com/qsr/customspd/'
# classe, textura no Onyx, tom (para esgotos quase iguais ao original)
W = [('DeepForest','deep_forest',None), ('Forest','sps_forest',None), ('Beach','beach',None),
     ('GoldenShore','sps_beach',None), ('Wilds','wilds',None), ('Meadow','lushsurface',None),
     ('Snowfield','surface_winter',None), ('WaterGarden','linggarden',None), ('Honeycomb','sps_honeypot',None),
     ('PollutedSewers','pollutedsewers',(95,100,75)), ('AbyssSewers','abyssalsewers',None),
     ('DarkSewers','rbasewers',None), ('DeepSewers','deep_deepsewers',(65,85,130)),
     ('TowerSewers','towersewers',(130,95,75)), ('OozeSewers','toweroozysewers',(75,135,65)),
     ('RoyalSewers','ratkingsewers',(135,115,60)), ('FloodedSewers','sps_sewers',(65,120,125)),
     ('BloodSewers','unleashed_unleashedsewers',(135,70,70)), ('EldritchSewers','lovecraft_sewers',(110,75,135))]
def find(p): return glob.glob(onyx + '/**/' + p, recursive=True)
for cls, key, tint in W:
    low = re.sub(r'(?<!^)([A-Z])', r'_\1', cls).lower()
    tiles = 'environment/worlds/tiles_%s.png' % low
    im = Image.open(find('tiles_%s.png' % key)[0]).convert('RGBA')
    assert im.size == (256, 256), key
    if tint:
        r, g, b, a = im.split()
        r, g, b = [c.point(lambda v, t=t: min(255, v * t // 100)) for c, t in zip((r, g, b), tint)]
        im = Image.merge('RGBA', (r, g, b, a))
    box = (0, 48, 80, 64)  # abismo escurecido, como nos outros cenários
    r, g, b, a = im.crop(box).split()
    r, g, b = [c.point(lambda v: v * 35 // 100) for c in (r, g, b)]
    im.paste(Image.merge('RGBA', (r, g, b, a)), box); im.save(A + tiles)
    w = find('water_%s.png' % key)
    water = 'environment/water0.png'
    if w:
        water = 'environment/worlds/water_%s.png' % low
        Image.open(w[0]).save(A + water)
    open(J + 'levels/%sLevel.java' % cls, 'w').write('''package com.qsr.customspd.levels;

/** Cenário trazido do Onyx's Pixel Dungeon (GPL-3.0). */
public class %sLevel extends SewerLevel {
	@Override
	public String tilesTex() { return "%s"; }
	@Override
	public String waterTex() { return "%s"; }
}
''' % (cls, tiles, water))

path = A + 'dungeon/dungeon.json'
d = json.load(open(path)); f = d['dungeon']
layouts = [w[0] + 'Level' for w in W]
for name, lay in zip(['2', '3', '4', '4a', '4b'], layouts):
    f[name]['layout'] = lay
rest = layouts[5:]
ids = ['4%s' % chr(ord('g') + i) for i in range(len(rest))]
pool = ['cockroach','novicescout','noob','blackmamba','undeadgnoll','fiddlercrab','firefly','littledragon']
for i, (n, lay) in enumerate(zip(ids, rest)):
    fl = dict(f['4f'], layout=lay, entrances=[ids[i-1] if i else '4f'],
              exits=[ids[i+1] if i+1 < len(ids) else '5'],
              bestiary=f['4']['bestiary'][-4:] + [pool[(i*3+k) % 8] for k in range(4)])
    fl['chasm'] = fl['exits'][0]; f[n] = fl
f['4f']['exits'] = [ids[0]]; f['4f']['chasm'] = ids[0]; f['5']['entrances'] = [ids[-1]]
for k, q in (('pos_distribution', 2), ('sou_distribution', 3), ('as_distribution', 2)):
    d[k].append({'quantity': q, 'levels': ids})
json.dump(d, open(path, 'w'), indent=2)
c = '1'; n = 1
while f[c]['exits'][0] != c: c = f[c]['exits'][0]; n += 1
print(len(f), 'andares; caminho', n)
