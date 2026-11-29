#!/usr/bin/env python3
"""Gera os andares extras. Rodar na raiz do repositório:
python3 tools/make_floors.py <clone do onyx-pixel-dungeon> <clone do Re-ARranged-Pixel-Dungeon>
Fontes (GPL-3.0): Onyx (cenários de Combusted, Devoted, Magic Ling e Transformation PD),
Re-ARranged PD (laboratórios) e os mods de marketplace/ (More Mobs, Exotic Dungeon, Little Dragons)."""
import glob, json, os, re, shutil, sys

onyx, rearr = sys.argv[1], sys.argv[2]
A = 'core/src/main/assets/'
J = 'core/src/main/java/com/qsr/customspd/'

# (classe, nome, arquivo de textura no Onyx, mod de origem), 5 regiões
WORLDS = [
    [('Gardens', 'devoted'), ('SpiderNest', 'combusted'), ('LostTomb', 'magicling'), ('SkyAlchemyGreenhouse', 'transformation')],
    [('Necropolis', 'combusted'), ('Coldhouse', 'devoted'), ('PalePalace', 'magicling'), ('ChineseHall', 'transformation')],
    [('IceCaves', 'combusted'), ('Forge', 'devoted'), ('DragonCave', 'magicling'), ('TowerCoreGearworks', 'transformation')],
    [('Citadel', 'devoted'), ('AncientCity', 'magicling'), ('AstralLibrary', 'transformation'), ('GothicCastle', 'transformation')],
    [('Void', 'devoted'), ('Hollow', 'magicling'), ('FrostArchive', 'transformation')],
]
CREDIT = {'combusted': 'Combusted Pixel Dungeon', 'devoted': 'Devoted Pixel Dungeon',
          'magicling': 'Magic Ling Pixel Dungeon', 'transformation': 'Transformation Pixel Dungeon'}
BASE = ['SewerLevel', 'PrisonLevel', 'CavesLevel', 'CityLevel', 'HallsLevel']
EXTRA_MOBS = [
    ['cockroach', 'novicescout', 'noob', 'blackmamba', 'undeadgnoll', 'fiddlercrab', 'firefly', 'littledragon'],
    ['paul', 'tengucopymobile', 'hauntedcorpse', 'ghostlyguard', 'dm101', 'master'],
    ['goblin', 'popeteer', 'turret', 'vampire', 'huntergnoll', 'tarantula', 'lizardman', 'werebat'],
    ['armordwarf', 'armordwarf2', 'taur', 'olddwarf', 'multielemental', 'masterwarlock', 'pukhrajguard'],
    ['unknown', 'whiteeye', 'tentacle', 'darkmimic', 'fdragon'],
]

# --- cenários ---
os.makedirs(A + 'environment/worlds', exist_ok=True)
onyx_levels = onyx + '/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/worlds/'
for region, worlds in enumerate(WORLDS):
    for cls, mod in worlds:
        src = open(onyx_levels + cls + 'Level.java', encoding='utf-8').read()
        tiles, water = [re.search(r'"(environment/[^"]*%s[^"]*\.png)"' % k, src).group(1) for k in ('tiles', 'water')]
        for p in (tiles, water):
            if not os.path.exists(A + p):  # água padrão do jogo não é sobrescrita
                shutil.copy(onyx + '/core/src/main/assets/' + p, A + p)
        open(J + 'levels/%sLevel.java' % cls, 'w').write(f'''package com.qsr.customspd.levels;

/** Cenário de {CREDIT[mod]}, trazido via Onyx's Pixel Dungeon (GPL-3.0). */
public class {cls}Level extends {BASE[region]} {{
	@Override
	public String tilesTex() {{ return "{tiles}"; }}
	@Override
	public String waterTex() {{ return "{water}"; }}
}}
''')

# --- laboratórios ---
shutil.copy(rearr + '/core/src/main/assets/environment/tiles_labs.png', A + 'environment/worlds/tiles_labs.png')
shutil.copy(rearr + '/core/src/main/assets/environment/water5.png', A + 'environment/worlds/water_labs.png')
open(J + 'levels/LabsLevel.java', 'w').write('''package com.qsr.customspd.levels;

/** Laboratórios de Re-ARranged Pixel Dungeon (GPL-3.0). */
public class LabsLevel extends HallsLevel {
	@Override
	public String tilesTex() { return "environment/worlds/tiles_labs.png"; }
	@Override
	public String waterTex() { return "environment/worlds/water_labs.png"; }
}
''')

# o desenho do abismo destes cenários parece chão: escurecer para ler como buraco
from PIL import Image
for f in glob.glob(A + 'environment/worlds/tiles_*.png'):
    im = Image.open(f).convert('RGBA')
    box = (0, 48, 80, 64)  # CHASM e as 4 bordas (DungeonTileSheet)
    part = im.crop(box)
    r, g, b, a = part.split()
    r, g, b = [c.point(lambda v: v * 35 // 100) for c in (r, g, b)]
    im.paste(Image.merge('RGBA', (r, g, b, a)), box)
    im.save(f)

# --- inimigos ---
os.makedirs(A + 'mobs', exist_ok=True)
names = {}
for pack in ('More Mobs', 'Exotic Dungeon', 'Little Dragons!'):
    root = 'marketplace/%s/' % pack
    for line in open(root + 'messages.properties', encoding='utf-8'):
        if '=' in line:
            k, v = line.rstrip('\n').split('=', 1)
            names[k.strip().lower()] = v.strip()
    for f in os.listdir(root + 'mobs'):
        if not f.endswith('.json'):
            continue
        mob = f[:-5].lower()
        if not any(mob in r for r in EXTRA_MOBS):
            continue
        text = open(root + 'mobs/' + f, encoding='utf-8-sig').read()
        # alguns arquivos dos mods vêm sem vírgula ou com vírgula sobrando
        text = re.sub(r'(["\d\]}]|true|false)([ \t\r]*\n\s*")', r'\1,\2', text)
        text = re.sub(r',(\s*[}\]])', r'\1', text)
        data = json.loads(text)
        tex = data['animation']['texture']
        real = {n.lower(): n for n in os.listdir(root + 'mobs')}[os.path.basename(tex).lower()]
        shutil.copy(root + 'mobs/' + real, A + tex)
        json.dump(data, open(A + 'mobs/%s.json' % mob, 'w'), indent=1)

# inimigos dos laboratórios: (frames idle, run, attack, die), largura, hp, dano mín, dano máx, precisão, evasão, à distância
human = ([0, 0, 0, 1, 0, 0, 1, 1], [2, 3, 4, 5, 6, 7], [8, 9, 10, 0], [11, 12, 13, 14, 15, 14])
LABS = {
    'soldier': (human, 12, 120, 28, 40, 45, 20, False, 'Soldado', 'Guarda armado dos laboratórios.'),
    'researcher': (human, 12, 100, 24, 38, 42, 25, True, 'Pesquisador', 'Ataca de longe com seus experimentos.'),
    'suppression': (human, 12, 120, 18, 32, 46, 15, True, 'Supressor', 'Atira de longe para conter intrusos.'),
    'tank': (([0, 1], [2, 3], [4, 5, 6, 5, 6], [10, 11, 12, 13, 14, 15, 16]), 25, 220, 25, 40, 45, 10, False, 'Tanque', 'Máquina pesada e muito resistente.'),
    'medic': (human, 12, 70, 12, 22, 40, 15, False, 'Médico', 'Funcionário dos laboratórios.'),
}
for mob, (fr, width, hp, lo, hi, acc, eva, ranged, name, desc) in LABS.items():
    shutil.copy(rearr + '/core/src/main/assets/sprites/%s.png' % mob, A + 'mobs/%s.png' % mob)
    anim = {'texture': 'mobs/%s.png' % mob, 'width': width, 'height': 15}
    for key, frames, fps in zip(('idle', 'run', 'attack', 'die'), fr, (2, 15, 15, 20)):
        anim[key + '_fps'] = fps
        anim[key + '_frames'] = frames
    json.dump({'animation': anim, 'hp': hp, 'exp': 14, 'max_lvl': 30, 'speed': 1, 'accuracy': acc, 'evasion': eva,
               'min_damage': lo, 'max_damage': hi, 'min_armor': 0, 'max_armor': 10, 'ranged': ranged,
               'alignment': 'enemy'}, open(A + 'mobs/%s.json' % mob, 'w'), indent=1)
    names[mob + '.name'] = name
    names[mob + '.desc'] = desc

# nomes: o jogo procura "<mob>.name" nos textos
with open(A + 'messages/actors/actors.properties', 'a', encoding='utf-8') as out:
    out.write('\n# inimigos dos andares extras\n')
    for mobs in EXTRA_MOBS + [list(LABS)]:
        for mob in mobs:
            for k in ('name', 'desc'):
                out.write('%s.%s=%s\n' % (mob, k, names.get(mob + '.' + k, mob.capitalize() if k == 'name' else '')))

# --- mapa da masmorra ---
path = A + 'dungeon/dungeon.json'
layout = json.load(open(path))
floors = layout['dungeon']
for region in range(5):
    first, last, boss = (str(region * 5 + n) for n in (1, 4, 5))
    base = floors[last]
    chain = [('a', BASE[region]), ('b', BASE[region])] + [(None, w[0] + 'Level') for w in WORLDS[region]]
    if region == 4:
        chain += [(None, 'LabsLevel')] * 6
    ids = ['%s%s' % (last, chr(ord('a') + i)) for i in range(len(chain))]
    pool = EXTRA_MOBS[region]
    for i, (name, (_, cls)) in enumerate(zip(ids, chain)):
        if cls == 'LabsLevel':
            n = i - (len(chain) - 6)
            bestiary = [['soldier', 'soldier', 'soldier', 'researcher'],
                        ['soldier', 'soldier', 'researcher', 'researcher', 'suppression'],
                        ['soldier', 'soldier', 'researcher', 'suppression', 'tank', 'medic'],
                        ['soldier', 'researcher', 'researcher', 'suppression', 'suppression', 'tank', 'medic', 'medic']][min(n, 3)]
        else:
            # mistura os inimigos da região com 4 dos novos, variando por andar
            bestiary = base['bestiary'][-4:] + [pool[(i * 2 + k) % len(pool)] for k in range(4)]
        floor = {'depth': base['depth'], 'type': 'regular', 'layout': cls,
                 'entrances': [ids[i - 1] if i else last],
                 'exits': [ids[i + 1] if i + 1 < len(ids) else boss],
                 'passage': base['passage'], 'bestiary': bestiary}
        floor['chasm'] = floor['exits'][0]
        if 'spawner_cooldown' in base:
            floor['spawner_cooldown'] = base['spawner_cooldown']
        floors[name] = floor
    floors[last]['exits'] = [ids[0]]
    floors[last]['chasm'] = ids[0]
    floors[boss]['entrances'] = [ids[-1]]
    # recompensas extras pelos andares a mais
    layout['pos_distribution'].append({'quantity': 1, 'levels': ids[:4]})
    layout['sou_distribution'].append({'quantity': 2, 'levels': ids})
    layout['as_distribution'].append({'quantity': 1, 'levels': ids})
json.dump(layout, open(path, 'w'), indent=2)
print(len(floors), 'andares')
