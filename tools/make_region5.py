#!/usr/bin/env python3
"""Região 5 (salões e abismo). Uso: python3 tools/make_region5.py <clone do onyx>. GPL-3.0."""
import glob, json, re, sys
from PIL import Image
onyx = sys.argv[1]
A = 'core/src/main/assets/'; J = 'core/src/main/java/com/qsr/customspd/'
# classe, textura no Onyx, tom (para esgotos quase iguais ao original)
W = [('Abyss','abyss',None), ('AbyssHalls','abyssalhalls',None), ('TrueVoid','truevoid',None),
     ('Inferno','fire',None), ('Fortress','boss',None), ('BrickRuins','surface',None),
     ('FrostHalls','deep_deephalls',(70,115,150)), ('ToxicHalls','lovecraft_halls',(90,140,75)),
     ('GoldenHalls','towerhalls',(150,125,60)), ('VioletHalls','unleashed_unleashedhalls',(125,75,150)),
     ('BloodHalls','sps_halls',(160,65,65)), ('BlueAbyss','abyss',(65,90,160)),
     ('CrimsonAbyss','abyss',(165,60,55)), ('EmeraldAbyss','abyss',(60,145,95))]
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
for name, lay in zip(['22', '23', '24', '24a', '24b'], layouts):
    f[name]['layout'] = lay
rest = layouts[5:]
ids = ['24%s' % chr(ord('l') + i) for i in range(len(rest))]
pool = ['unknown','whiteeye','tentacle','darkmimic','fdragon']
for i, (n, lay) in enumerate(zip(ids, rest)):
    fl = dict(f['24k'], layout=lay, entrances=[ids[i-1] if i else '24k'],
              exits=[ids[i+1] if i+1 < len(ids) else '25'],
              bestiary=f['24']['bestiary'][-4:] + [pool[(i*2+k) % 5] for k in range(4)])
    fl['chasm'] = fl['exits'][0]; f[n] = fl
f['24k']['exits'] = [ids[0]]; f['24k']['chasm'] = ids[0]; f['25']['entrances'] = [ids[-1]]
for k, q in (('pos_distribution', 2), ('sou_distribution', 3), ('as_distribution', 2)):
    d[k].append({'quantity': q, 'levels': ids})
json.dump(d, open(path, 'w'), indent=2)
c = '1'; n = 1
while f[c]['exits'][0] != c: c = f[c]['exits'][0]; n += 1
print(len(f), 'andares; caminho', n)
