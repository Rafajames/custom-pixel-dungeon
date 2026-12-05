#!/usr/bin/env python3
"""Região 4 (cidade e torre). Uso: python3 tools/make_region4.py <clone do onyx>. GPL-3.0."""
import glob, json, re, sys
from PIL import Image
onyx = sys.argv[1]
A = 'core/src/main/assets/'; J = 'core/src/main/java/com/qsr/customspd/'
# classe, textura no Onyx, tom (para esgotos quase iguais ao original)
W = [('AbyssCity','abyssalcity',None), ('GoldenCity','goldencity',None), ('GoblinGrotto','towergoblingrotto',None),
     ('SoulDesert','towersouldesert',None), ('StoneTemple','towertemple',None), ('AncientTemple','arrangedtemple',None),
     ('TreasureVault','sps_vault',None), ('Guild','guild',None), ('Village','sps_town',None),
     ('Haven','dolyahaven',None), ('Sanctum','ues',None), ('Arena','arena',None),
     ('Festival','sps_springfestival',None), ('MageTower','towermages',None), ('SapphireCity','deep_deepcity',(75,95,145)),
     ('JadeCity','lovecraft_city',(75,130,90)), ('AmberCity','sps_city',(140,110,60)),
     ('VioletTower','towercity',(115,75,140)), ('IronGates','towergates',(100,105,110)),
     ('CrimsonCity','unleashed_unleashedcity',(145,70,70))]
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
    water = 'environment/water3.png'
    if w:
        water = 'environment/worlds/water_%s.png' % low
        Image.open(w[0]).save(A + water)
    open(J + 'levels/%sLevel.java' % cls, 'w').write('''package com.qsr.customspd.levels;

/** Cenário trazido do Onyx's Pixel Dungeon (GPL-3.0). */
public class %sLevel extends CityLevel {
	@Override
	public String tilesTex() { return "%s"; }
	@Override
	public String waterTex() { return "%s"; }
}
''' % (cls, tiles, water))

path = A + 'dungeon/dungeon.json'
d = json.load(open(path)); f = d['dungeon']
layouts = [w[0] + 'Level' for w in W]
for name, lay in zip(['17', '18', '19', '19a', '19b'], layouts):
    f[name]['layout'] = lay
rest = layouts[5:]
ids = ['19%s' % chr(ord('g') + i) for i in range(len(rest))]
pool = ['armordwarf','armordwarf2','taur','olddwarf','multielemental','masterwarlock','pukhrajguard']
for i, (n, lay) in enumerate(zip(ids, rest)):
    fl = dict(f['19f'], layout=lay, entrances=[ids[i-1] if i else '19f'],
              exits=[ids[i+1] if i+1 < len(ids) else '20'],
              bestiary=f['19']['bestiary'][-4:] + [pool[(i*3+k) % 7] for k in range(4)])
    fl['chasm'] = fl['exits'][0]; f[n] = fl
f['19f']['exits'] = [ids[0]]; f['19f']['chasm'] = ids[0]; f['20']['entrances'] = [ids[-1]]
for k, q in (('pos_distribution', 2), ('sou_distribution', 3), ('as_distribution', 2)):
    d[k].append({'quantity': q, 'levels': ids})
json.dump(d, open(path, 'w'), indent=2)
c = '1'; n = 1
while f[c]['exits'][0] != c: c = f[c]['exits'][0]; n += 1
print(len(f), 'andares; caminho', n)
