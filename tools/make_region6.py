#!/usr/bin/env python3
"""Região 6 (espacial). Uso: python3 tools/make_region6.py <clone do onyx>. GPL-3.0."""
import glob, json, re, sys
from PIL import Image
onyx = sys.argv[1]
A = 'core/src/main/assets/'; J = 'core/src/main/java/com/qsr/customspd/'
# classe, textura no Onyx, tom (para esgotos quase iguais ao original)
W = [('Habitation','spacebase_habitationring',None), ('Maintenance','spacebase_maintenancedeck',None),
     ('Engineering','spacebase_engineeringdeck',None), ('Containment','spacebase_containmentdeck',None),
     ('SecurityBlock','spacebase_securityblock',None), ('Holodeck','spacebase_holodeck',None),
     ('AlienPlanet','spacebase_alienplanet',None)]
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
    water = 'environment/water4.png'
    if w:
        water = 'environment/worlds/water_%s.png' % low
        Image.open(w[0]).save(A + water)
    open(J + 'levels/%sLevel.java' % cls, 'w').write('''package com.qsr.customspd.levels;

/** Cenário trazido do Onyx's Pixel Dungeon (GPL-3.0). */
public class %sLevel extends HallsLevel {
	@Override
	public String tilesTex() { return "%s"; }
	@Override
	public String waterTex() { return "%s"; }
}
''' % (cls, tiles, water))

path = A + 'dungeon/dungeon.json'
d = json.load(open(path)); f = d['dungeon']
layouts = [w[0] + 'Level' for w in W]
for name, lay in zip(['24g', '24h', '24i', '24j', '24k'], layouts):
    f[name]['layout'] = lay
ids = ['24u', '24v']; after = f['24k']['exits'][0]
for i, (n, lay) in enumerate(zip(ids, layouts[5:])):
    fl = dict(f['24k'], layout=lay, entrances=[ids[i-1] if i else '24k'],
              exits=[ids[i+1] if i+1 < len(ids) else after])
    fl['chasm'] = fl['exits'][0]; f[n] = fl
f['24k']['exits'] = [ids[0]]; f['24k']['chasm'] = ids[0]; f[after]['entrances'] = [ids[-1]]
for k, q in (('pos_distribution', 1), ('sou_distribution', 1), ('as_distribution', 1)):
    d[k].append({'quantity': q, 'levels': ids})
json.dump(d, open(path, 'w'), indent=2)
c = '1'; n = 1
while f[c]['exits'][0] != c: c = f[c]['exits'][0]; n += 1
print(len(f), 'andares; caminho', n)
