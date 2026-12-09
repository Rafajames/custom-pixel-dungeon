#!/usr/bin/env python3
"""Cenário A: cada andar usa o cenário da sua mini região (docs/regioes/plano-regioes-e-mapa.md).
Rodar na raiz do repositório. Mantém os ids e a ordem dos andares; só troca layout e inimigos.
Andares de chefe, a aldeia e as missões não mudam. Número do andar = posição na cadeia (Town = 1)."""
import json
path = 'core/src/main/assets/dungeon/dungeon.json'
d = json.load(open(path)); f = d['dungeon']

# (primeiro andar, último andar, cenário principal, variações leves, inimigos)
M = [
 # região 1: esgotos e natureza (boss 27)
 (2, 7, 'Sewer', 'PollutedSewers DarkSewers', 'Rat Rat Slime Slime cockroach cockroach Swarm Crab'),
 (8, 12, 'Honeycomb', 'SpiderNest', 'Swarm Swarm firefly firefly cockroach cockroach Snake Swarm'),
 (13, 17, 'Beach', 'GoldenShore', 'Crab Crab Crab fiddlercrab fiddlercrab Slime Gnoll fiddlercrab'),
 (18, 22, 'Forest', 'DeepForest Meadow Jungle', 'Snake Snake Gnoll Gnoll blackmamba firefly littledragon blackmamba'),
 (23, 26, 'Gardens', 'WaterGarden SkyAlchemyGreenhouse', 'Gnoll Gnoll undeadgnoll undeadgnoll novicescout noob Rat Swarm'),
 # região 2: prisão e terror (boss 52)
 (28, 32, 'Prison', 'GoldenCells MossPrison PlaguePrison TorturePrison', 'Guard Guard Thief DM100 ghostlyguard master tengucopymobile dm101'),
 (33, 37, 'OldCrypt', 'Necropolis DeadLands', 'Skeleton Skeleton Necromancer hauntedcorpse hauntedcorpse ghostlyguard ghostlyguard Skeleton'),
 (38, 42, 'CursedTemple', 'FleshLair Asylum', 'Necromancer Necromancer Skeleton Swarm hauntedcorpse paul master Skeleton'),
 (43, 47, 'Ghost', 'GhostManor Halloween', 'Skeleton Skeleton hauntedcorpse hauntedcorpse ghostlyguard ghostlyguard Necromancer paul'),
 (48, 51, 'Coldhouse', 'ChineseHall FrozenJail', 'Thief Thief DM100 dm101 tengucopymobile paul master Guard'),
 # região 3: cavernas e gelo (boss 78)
 (53, 58, 'Caves', 'MagicCaves SapphireCaves TurquoiseCaves', 'DM200 turret turret popeteer goblin Bat Brute DM200'),
 (59, 63, 'IceCaves', 'Glacier IceSnow WhiteCaves FrozenCaves', 'Bat Bat Brute werebat werebat vampire lizardman Spinner'),
 (64, 68, 'GnollVillage', 'KoboldCaves FestiveCaves', 'Brute Brute Shaman Shaman goblin goblin huntergnoll huntergnoll'),
 (69, 73, 'LavaMines', 'Forge DragonCave DragonLair', 'lizardman lizardman Brute Shaman Bat werebat goblin lizardman'),
 (74, 77, 'CrystalCaves', 'JadeCaves RubyCaves EmeraldMines GnollMines', 'Spinner Spinner tarantula tarantula Bat vampire Shaman popeteer'),
 # região 4: cidade e torre (boss 105)
 (79, 84, 'City', 'StoneCity GoldenCity', 'armordwarf armordwarf2 olddwarf Golem Ghoul pukhrajguard armordwarf Ghoul'),
 (85, 90, 'MageTower', 'VioletTower IronGates AmberCity JadeCity', 'Warlock masterwarlock Elemental multielemental multielemental Warlock Monk Elemental'),
 (91, 95, 'StoneTemple', 'AncientTemple AncientCity', 'Monk Monk Golem taur taur Elemental pukhrajguard Monk'),
 (96, 100, 'Citadel', 'GothicCastle TreasureVault', 'Ghoul Ghoul olddwarf olddwarf taur Monk Warlock armordwarf'),
 (101, 104, 'Village', 'Haven Festival CrimsonCity SapphireCity', 'Ghoul Ghoul armordwarf2 olddwarf taur Warlock Monk Golem'),
 # região 5: salões, abismo e espaço (boss 136)
 (106, 111, 'Halls', 'Fortress BrickRuins Inferno BloodHalls', 'Succubus Succubus Scorpio fdragon fdragon Eye Scorpio darkmimic'),
 (112, 116, 'Abyss', 'BlueAbyss CrimsonAbyss EmeraldAbyss', 'Succubus Scorpio Eye whiteeye darkmimic tentacle Succubus Scorpio'),
 (117, 121, 'Void', 'TrueVoid Hollow', 'Eye Eye whiteeye whiteeye tentacle unknown darkmimic Succubus'),
 (122, 126, 'Labs', 'Habitation Maintenance Engineering SecurityBlock', 'soldier soldier researcher suppression tank medic soldier suppression'),
 (127, 131, 'Containment', 'AlienPlanet', 'unknown unknown tentacle tentacle darkmimic Eye researcher unknown'),
 (132, 135, 'FrostArchive', 'FrostHalls ToxicHalls VioletHalls', 'Scorpio Scorpio Eye Succubus whiteeye darkmimic tentacle fdragon'),
]
FIRST = {2, 28, 53, 79, 106}  # começo de cada região: inimigos originais

seq, k = [], 'Town'
while k in f and k not in seq:
    seq.append(k); e = f[k].get('exits'); k = e[0] if e else None
label = {fid: i + 1 for i, fid in enumerate(seq)}
n = 0
for a, b, main, var, mobs in M:
    variants = var.split()
    for lab in range(a, b + 1):
        fl = f[seq[lab - 1]]
        assert 'Boss' not in fl['layout'] and fl['type'] == 'regular', (lab, fl['layout'])
        i = lab - a
        fl['layout'] = (main if i % 2 == 0 or not variants else variants[(i // 2) % len(variants)]) + 'Level'
        if lab not in FIRST:
            fl['bestiary'] = mobs.split()
        n += 1
json.dump(d, open(path, 'w'), indent=2)
print(n, 'andares atualizados')
