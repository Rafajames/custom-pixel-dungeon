#!/usr/bin/env python3
"""Região 2 (prisão e terror). Uso: python3 tools/make_region2.py <clone do onyx>. GPL-3.0."""
import glob, json, re, sys
from PIL import Image
onyx = sys.argv[1]
A = 'core/src/main/assets/'; J = 'core/src/main/java/com/qsr/customspd/'
# classe, textura no Onyx, tom (para esgotos quase iguais ao original)
W = [('Ghost','ghost',None), ('Halloween','halloween',None), ('CursedTemple','cursedtemple',None),
     ('DeadLands','diedlands',None), ('OldCrypt','lovecraft_overworld',None), ('AbyssPrison','abyssalprison',None),
     ('SandPrison','rbaprison',None), ('BoneArena','sps_skeletonarena',None), ('IcePrison','nilheim',None),
     ('FleshLair','lair',None), ('Asylum','deep_annex',None), ('GhostManor','ghostmanor',(80,90,140)),
     ('MossPrison','sps_prison',(70,120,70)), ('DrownedPrison','deep_deepprison',(65,100,135)),
     ('TorturePrison','towerprison',(135,70,65)), ('GoldenCells','tenguhideout',(135,115,55)),
     ('VioletPrison','unleashed_unleashedprison',(105,70,135)), ('PlaguePrison','lovecraft_prison',(110,125,55))]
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
    water = 'environment/water1.png'
    if w:
        water = 'environment/worlds/water_%s.png' % low
        Image.open(w[0]).save(A + water)
    open(J + 'levels/%sLevel.java' % cls, 'w').write('''package com.qsr.customspd.levels;

/** Cenário trazido do Onyx's Pixel Dungeon (GPL-3.0). */
public class %sLevel extends PrisonLevel {
	@Override
	public String tilesTex() { return "%s"; }
	@Override
	public String waterTex() { return "%s"; }
}
''' % (cls, tiles, water))

path = A + 'dungeon/dungeon.json'
d = json.load(open(path)); f = d['dungeon']
layouts = [w[0] + 'Level' for w in W]
for name, lay in zip(['7', '8', '9', '9a', '9b'], layouts):
    f[name]['layout'] = lay
rest = layouts[5:]
ids = ['9%s' % chr(ord('g') + i) for i in range(len(rest))]
pool = ['paul','tengucopymobile','hauntedcorpse','ghostlyguard','dm101','master']
for i, (n, lay) in enumerate(zip(ids, rest)):
    fl = dict(f['9f'], layout=lay, entrances=[ids[i-1] if i else '9f'],
              exits=[ids[i+1] if i+1 < len(ids) else '10'],
              bestiary=f['9']['bestiary'][-4:] + [pool[(i+k) % 6] for k in range(4)])
    fl['chasm'] = fl['exits'][0]; f[n] = fl
f['9f']['exits'] = [ids[0]]; f['9f']['chasm'] = ids[0]; f['10']['entrances'] = [ids[-1]]
for k, q in (('pos_distribution', 2), ('sou_distribution', 3), ('as_distribution', 2)):
    d[k].append({'quantity': q, 'levels': ids})
json.dump(d, open(path, 'w'), indent=2)
c = '1'; n = 1
while f[c]['exits'][0] != c: c = f[c]['exits'][0]; n += 1
print(len(f), 'andares; caminho', n)
