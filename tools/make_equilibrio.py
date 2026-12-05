#!/usr/bin/env python3
"""Inimigos por tema e nomes dos cenários em português. Rodar na raiz do repositório."""
import json
path = 'core/src/main/assets/dungeon/dungeon.json'
d = json.load(open(path)); f = d['dungeon']
# cada tema: (inimigos, "cenário=Nome" ...). Só inimigos da própria região, para manter a força.
R = [
 # esgotos e natureza
 [('Snake Snake Gnoll Gnoll blackmamba firefly littledragon blackmamba', 'DeepForest=Mata fechada,Forest=Floresta,Jungle=Selva,Gardens=Jardins,Meadow=Campina,WaterGarden=Jardim aquático'),
  ('Crab Crab Crab fiddlercrab fiddlercrab Slime Gnoll fiddlercrab', 'Beach=Praia,GoldenShore=Costa dourada'),
  ('Gnoll Gnoll undeadgnoll undeadgnoll novicescout noob Rat Swarm', 'Wilds=Ermos,Snowfield=Campo nevado,LostTomb=Tumba perdida'),
  ('Swarm Swarm firefly firefly cockroach cockroach Snake Swarm', 'Honeycomb=Colmeia,SpiderNest=Ninho de aranhas,SkyAlchemyGreenhouse=Estufa celeste'),
  ('Rat Rat Slime Slime cockroach cockroach Swarm Crab', 'Sewer=Esgoto,PollutedSewers=Esgoto poluído,AbyssSewers=Esgoto abissal,DarkSewers=Esgoto escuro,DeepSewers=Esgoto fundo,TowerSewers=Esgoto da torre,OozeSewers=Esgoto viscoso,RoyalSewers=Esgoto real,FloodedSewers=Esgoto alagado,BloodSewers=Esgoto rubro,EldritchSewers=Esgoto sinistro')],
 # prisão e terror
 [('Skeleton Skeleton Necromancer hauntedcorpse hauntedcorpse ghostlyguard ghostlyguard Skeleton', 'Ghost=Assombração,GhostManor=Mansão fantasma,Halloween=Halloween,OldCrypt=Cripta,BoneArena=Arena de ossos,Necropolis=Necrópole,DeadLands=Terras mortas'),
  ('Necromancer Necromancer Skeleton Swarm hauntedcorpse paul master Skeleton', 'CursedTemple=Templo maldito,FleshLair=Covil de carne,PlaguePrison=Prisão da peste,Asylum=Asilo'),
  ('Guard Guard Thief DM100 ghostlyguard master tengucopymobile dm101', 'Prison=Prisão,AbyssPrison=Prisão abissal,SandPrison=Prisão de areia,MossPrison=Prisão musgosa,DrownedPrison=Prisão alagada,TorturePrison=Sala de tortura,GoldenCells=Celas douradas,VioletPrison=Prisão violeta,IcePrison=Prisão de gelo,FrozenJail=Cárcere nevado'),
  ('Thief Thief DM100 dm101 tengucopymobile paul master Guard', 'Coldhouse=Frigorífico,PalePalace=Palácio pálido,ChineseHall=Salão oriental')],
 # cavernas e gelo
 [('Bat Bat Brute werebat werebat vampire lizardman Spinner', 'Glacier=Geleira,IceSnow=Gelo e neve,IceCaves=Cavernas de gelo,FrozenCaves=Cavernas geladas,FrozenVault=Cofre gelado,SnowTown=Vila na neve,FestiveCaves=Cavernas festivas,WhiteCaves=Cavernas brancas'),
  ('Brute Brute Shaman Shaman goblin goblin huntergnoll huntergnoll', 'GnollVillage=Vila gnoll,GnollMines=Minas gnoll,KoboldCaves=Toca kobold'),
  ('lizardman lizardman Brute Shaman Bat werebat goblin lizardman', 'DragonCave=Gruta do dragão,DragonLair=Covil do dragão,LavaMines=Minas de lava,Forge=Forja'),
  ('DM200 turret turret popeteer goblin Bat Brute DM200', 'TowerCoreGearworks=Engrenagens,EmeraldMines=Minas de esmeralda,Caves=Caverna'),
  ('Spinner Spinner tarantula tarantula Bat vampire Shaman popeteer', 'CrystalCaves=Cristais,MagicCaves=Caverna mágica,SapphireCaves=Safira,JadeCaves=Jade,VoidCaves=Caverna sombria,RubyCaves=Rubi,TurquoiseCaves=Turquesa')],
 # cidade e torre
 [('Warlock masterwarlock Elemental multielemental multielemental Warlock Monk Elemental', 'MageTower=Torre dos magos,AstralLibrary=Biblioteca astral,VioletTower=Torre violeta,AbyssCity=Cidade do abismo,SoulDesert=Deserto das almas'),
  ('Monk Monk Golem taur taur Elemental pukhrajguard Monk', 'StoneTemple=Templo de pedra,AncientTemple=Templo antigo,AncientCity=Cidade antiga,Sanctum=Santuário,Arena=Arena'),
  ('armordwarf armordwarf2 olddwarf Golem Ghoul pukhrajguard armordwarf Ghoul', 'City=Cidade,Citadel=Cidadela,IronGates=Portões de ferro,GothicCastle=Castelo gótico,Guild=Guilda,TreasureVault=Cofre do tesouro,GoldenCity=Cidade dourada,StoneCity=Cidade de pedra'),
  ('Ghoul Ghoul olddwarf olddwarf taur Monk Warlock armordwarf', 'GoblinGrotto=Gruta goblin,Village=Aldeia,Haven=Refúgio,Festival=Festival,SapphireCity=Cidade safira,JadeCity=Cidade jade,AmberCity=Cidade âmbar,CrimsonCity=Cidade rubra')],
 # salões, abismo e espaço
 [('soldier soldier researcher suppression tank medic soldier suppression', 'Labs=Laboratório,Habitation=Alojamento,Maintenance=Manutenção,Engineering=Engenharia,SecurityBlock=Segurança,Holodeck=Holodeck,TheCore=O Núcleo'),
  ('unknown unknown tentacle tentacle darkmimic Eye researcher unknown', 'Containment=Contenção,AlienPlanet=Planeta alienígena'),
  ('Eye Eye whiteeye whiteeye tentacle unknown darkmimic Succubus', 'Void=Vazio,TrueVoid=Vazio profundo,Abyss=Abismo,AbyssHalls=Salão abissal,BlueAbyss=Abismo azul,CrimsonAbyss=Abismo rubro,EmeraldAbyss=Abismo verde,Hollow=Oco'),
  ('Succubus Succubus Scorpio fdragon fdragon Eye Scorpio darkmimic', 'Inferno=Inferno,Halls=Salões,Fortress=Fortaleza,BrickRuins=Ruínas,BloodHalls=Salão rubro,GoldenHalls=Salão dourado,GothicHalls=Salão gótico,DarkPalace=Palácio sombrio'),
  ('Scorpio Scorpio Eye Succubus whiteeye darkmimic tentacle fdragon', 'FrostArchive=Arquivo gelado,FrostHalls=Salão gelado,ToxicHalls=Salão tóxico,VioletHalls=Salão violeta,BlueTomb=Tumba azul')],
]
themes, names = {}, {}
for region, groups in enumerate(R):
    for mobs, floors in groups:
        for item in floors.split(','):
            k, v = item.split('=')
            themes[k + 'Level'] = (region, mobs.split()); names[k + 'Level'] = v
first = {'1', '6', '11', '16', '21'}  # o começo de cada região continua o original
changed = 0; missing = set()
for key, fl in f.items():
    lay = fl.get('layout', '')
    if lay in themes and key not in first:
        region, mobs = themes[lay]
        assert region == min(4, (fl['depth'] - 1) // 5), (key, lay)
        fl['bestiary'] = mobs; changed += 1
    elif lay not in themes and 'Boss' not in lay and lay != 'LastLevel':
        missing.add(lay)
json.dump(d, open(path, 'w'), indent=2)
names.update(SewerBossLevel='Chefe: Gosma', PrisonBossLevel='Chefe: Tengu', CavesBossLevel='Chefe: DM-300',
             CityBossLevel='Chefe: Rei Anão', HallsBossLevel='Chefe: Yog', LastLevel='Amuleto')
java = ''.join('\t\tNAMES.put("%s", "%s");\n' % kv for kv in sorted(names.items()))
open('core/src/main/java/com/qsr/customspd/james/SceneryNames.java', 'w').write('''package com.qsr.customspd.james;

import java.util.HashMap;

/** Nomes dos cenários em português (gerado por tools/make_equilibrio.py). */
public class SceneryNames {
	private static final HashMap<String, String> NAMES = new HashMap<>();
	static {
''' + java + '''	}

	public static String of(String layout){
		if (layout == null) return "";
		String name = NAMES.get(layout);
		return name != null ? name : layout.replace("Level", "");
	}
}
''')
print('temas', changed, 'sem tema', missing)
