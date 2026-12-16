package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Bestiary;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.modding.LevelScheme;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Partida registrada (teste automático com JAMES_VITRINE=partida): para cada personagem, uma partida
 * simulada do andar 1 ao último do caminho, com os números de verdade do jogo (vida, dano, acerto,
 * esquiva e armadura do herói e dos inimigos de cada andar, já com a escala por andar).
 *
 * Como a partida é jogada:
 * - em cada andar o herói luta, um por vez, com a quantidade de inimigos que o andar cria
 *   (8 no primeiro, 3 + profundidade%5 + 0..2 nos outros) e, nos andares de chefe, com o chefe;
 * - só o golpe comum da arma (sem poderes, varinhas, aliados, encantamentos, poções nem fuga);
 * - ganha o XP de verdade (com o limite de nível do inimigo) e gasta os talentos sozinho;
 * - pega os Pergaminhos de Melhoria e Poções de Força dos andares sorteados no mapa
 *   (melhoria alterna entre a arma e a armadura) e troca a armadura pela melhor que a força aguenta;
 * - começa cada andar com a vida cheia; se a vida zera, conta uma morte, volta cheio e segue.
 * Resultado: relatorio.txt (linhas PARTIDA) e partida.csv.
 */
public class Partida {

	public static final boolean ON = "partida".equals(System.getenv("JAMES_VITRINE"));

	private static boolean done = false;

	private static final HeroClass[] CLASSES = {
			HeroClass.FIGHTER, HeroClass.ARCHER, HeroClass.SPECTRAL, HeroClass.SUMMONER,
			HeroClass.NECROMANCER, HeroClass.ELEMENTAL,
			HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC
	};

	public static void frame(String dir) {
		if (done) return;
		done = true;
		StringBuilder csv = new StringBuilder("modo,classe,andar,nome,profundidade,nivel,vida_max,forca,arma,armadura,inimigos,dano_dado,dano_tomado,menor_vida_pct,mortes,chefe\n");
		Hero original = Dungeon.hero;
		String levelName = Dungeon.levelName;
		int depth = Dungeon.depth;
		for (int mode = 0; mode < 2; mode++) for (HeroClass cls : CLASSES) {
			try {
				smart = mode == 1;
				play(cls, csv);
			} catch (Throwable e) {
				StringBuilder t = new StringBuilder("FALHA partida " + cls + ": " + e);
				for (int i = 0; i < Math.min(6, e.getStackTrace().length); i++) t.append(" | ").append(e.getStackTrace()[i]);
				AutoTest.log(t.toString());
			}
			Dungeon.hero = original;
			Dungeon.levelName = levelName;
			Dungeon.depth = depth;
		}
		Gdx.files.absolute(dir + "/partida.csv").writeString(csv.toString(), false, "UTF-8");
		AutoTest.finish();
	}

	/** false: só o golpe comum. true: também varinha, poções de cura e descanso entre as lutas */
	private static boolean smart = false;
	private static com.qsr.customspd.items.wands.DamageWand wand;
	private static int charges, potions;

	/** chance por andar de achar uma Poção de Cura (no Shattered sai mais ou menos uma a cada 3 andares) */
	private static final float POTION_CHANCE = 0.34f;

	private static void play(HeroClass cls, StringBuilder csv) {
		Random.pushGenerator(1234L + cls.ordinal());
		try {
			Hero hero = new Hero();
			Dungeon.hero = hero;
			hero.live();
			cls.initHero(hero);
			try { Fists.start(hero); } catch (Throwable ignored) {}
			hero.pos = Dungeon.level.entrance() >= 0 ? Dungeon.level.entrance() : Dungeon.level.width() + 1;

			Item weapon = mainWeapon(hero, cls);
			//varinha: quem usa cajado já tem a dele (o nível do cajado +1); os outros acham uma no andar 3
			boolean staff = weapon instanceof com.qsr.customspd.items.weapon.melee.MagesStaff;
			wand = null;
			potions = 0;
			int wandLevel = 1;
			int armorLevel = 0, upgrades = 0, deaths = 0, firstDeath = 0;
			long totalDealt = 0, totalTaken = 0;
			List<String> sou = Dungeon.souLevels == null ? java.util.Collections.<String>emptyList() : Arrays.asList(Dungeon.souLevels);
			List<String> pos = Dungeon.posLevels == null ? java.util.Collections.<String>emptyList() : Arrays.asList(Dungeon.posLevels);
			AutoTest.log("PARTIDA inicio " + cls + " arma=" + (weapon == null ? "nenhuma" : weapon.getClass().getSimpleName())
					+ " melhorias_no_mapa=" + sou.size() + " forca_no_mapa=" + pos.size());

			for (String name : Floors.path()) {
				LevelScheme s = Dungeon.layout.getDungeon().get(name);
				if (s == null) continue;
				int number = Floors.number(name);
				Dungeon.levelName = name;
				Dungeon.depth = s.getDepth();

				// itens garantidos do andar
				if (pos.contains(name)) hero.STR++;
				if (sou.contains(name)) {
					//com varinha, as melhorias se dividem em arma, armadura e varinha (quem usa cajado: cajado e armadura)
					int slots = smart && !staff ? 3 : 2;
					int slot = upgrades % slots;
					if (slot == 0 && weapon != null) weapon.upgrade();
					else if (slot == 2) wandLevel++;
					else armorLevel++;
					upgrades++;
				}
				if (smart) {
					if (wand == null && (staff || number >= 4)) wand = new com.qsr.customspd.items.wands.WandOfLightning();
					if (wand != null) {
						int lvl = staff ? weapon.level() + 1 : wandLevel;
						wand.level(lvl);
						wand.updateLevel();
						charges = wand.maxCharges + (staff ? 1 : 0); //recarrega durante o andar
					}
					if (number > 2 && Random.Float() < POTION_CHANCE) potions++;
				}
				equipArmor(hero, armorLevel);
				growUp(hero, cls);

				hero.HP = hero.HT;
				int lowest = hero.HP;
				long dealt = 0, taken = 0;
				int fought = 0, died = 0;
				String boss = "";

				if (!Towns.isTown(name) && s.getDepth() > 0) {
					java.util.ArrayList<Mob> enemies = new java.util.ArrayList<>();
					if (s.getBoss() || com.qsr.customspd.james.boss.Bosses.arenaFloor(name)) {
						Mob b = boss(name, s);
						if (b != null) {
							enemies.add(b);
							boss = b.name();
						}
					} else if (!s.getBestiary().isEmpty()) {
						int count = s.getDepth() <= 1 ? 8 : 3 + s.getDepth() % 5 + Random.Int(3);
						for (int i = 0; i < count; i++) {
							String mobName = s.getBestiary().get(Random.Int(s.getBestiary().size()));
							Mob m = Bestiary.INSTANCE.create(mobName);
							if (m != null) enemies.add(m);
						}
					}
					for (Mob m : enemies) {
						Scaling.onSpawn(m);
						m.pos = hero.pos + 1;
						//descanso entre as lutas: recupera um pouco da vida (o jogo regenera andando)
						if (smart && fought > 0) hero.HP = Math.min(hero.HT, hero.HP + Math.round(hero.HT * 0.10f));
						long[] r = duel(hero, m);
						dealt += r[0];
						taken += r[1];
						fought++;
						lowest = Math.min(lowest, Math.max(0, hero.HP));
						if (hero.HP <= 0) {
							died++;
							if (deaths + died == 1) firstDeath = number;
							hero.HP = hero.HT;
						}
						if (m.HP <= 0) {
							int exp = hero.lvl <= m.maxLvl ? m.EXP : 0;
							if (exp > 0) hero.earnExp(exp, m.getClass());
							growUp(hero, cls);
						}
					}
				}
				deaths += died;
				totalDealt += dealt;
				totalTaken += taken;
				int lowPct = Math.round(100f * lowest / Math.max(1, hero.HT));
				String arma = weapon == null ? "-" : "+" + weapon.level();
				String armadura = hero.belongings.armor == null ? "-" : "t" + hero.belongings.armor.tier + "+" + hero.belongings.armor.level();
				AutoTest.log("PARTIDA " + (smart ? "estrategia " : "golpe ") + cls + " andar=" + number + " nome=" + name + " prof=" + s.getDepth()
						+ " nivel=" + hero.lvl + " vida=" + hero.HT + " forca=" + hero.STR + " arma=" + arma + " armadura=" + armadura
						+ " inimigos=" + fought + " dado=" + dealt + " tomado=" + taken + " menorvida=" + lowPct + "%"
						+ " mortes=" + died + (boss.isEmpty() ? "" : " chefe=" + boss));
				csv.append(smart ? "estrategia" : "golpe").append(',').append(cls).append(',').append(number).append(',').append(name).append(',').append(s.getDepth()).append(',')
						.append(hero.lvl).append(',').append(hero.HT).append(',').append(hero.STR).append(',').append(arma).append(',')
						.append(armadura).append(',').append(fought).append(',').append(dealt).append(',').append(taken).append(',')
						.append(lowPct).append(',').append(died).append(',').append(boss.replace(',', ' ')).append('\n');
			}
			AutoTest.log("PARTIDA fim " + (smart ? "estrategia " : "golpe ") + cls + " nivel=" + hero.lvl + " mortes=" + deaths
					+ " primeira_morte_andar=" + firstDeath + " dano_dado=" + totalDealt + " dano_tomado=" + totalTaken);
		} finally {
			Random.popGenerator();
		}
	}

	/** a arma que o herói usa: a equipada; arco espiritual para quem é de arco */
	private static Item mainWeapon(Hero hero, HeroClass cls) {
		if (cls == HeroClass.ARCHER || cls == HeroClass.HUNTRESS) {
			SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
			if (bow != null) {
				hero.belongings.weapon = bow;
				return bow;
			}
		}
		return hero.belongings.weapon instanceof Item ? (Item) hero.belongings.weapon : null;
	}

	/** a melhor armadura que a força aguenta, com as melhorias já gastas nela */
	private static void equipArmor(Hero hero, int level) {
		int best = 1;
		for (int t = 1; t <= 5; t++) {
			Armor a = new Armor(t);
			a.level(level);
			if (a.STRReq() <= hero.STR) best = t;
		}
		Armor now = hero.belongings.armor;
		if (now == null || now.tier != best || now.level() != level) {
			Armor a = new Armor(best);
			a.level(level);
			a.identify();
			hero.belongings.armor = a;
		}
	}

	/** subclasse no nível 12, habilidade de armadura no 18, e gasta os pontos de talento */
	private static void growUp(Hero hero, HeroClass cls) {
		try {
			if (hero.lvl >= 12 && hero.subClass == com.qsr.customspd.actors.hero.HeroSubClass.NONE) {
				hero.subClass = cls.subClasses()[0];
				Talent.initSubclassTalents(hero);
			}
			if (hero.lvl >= 18 && hero.armorAbility == null && cls.armorAbilities().length > 0) {
				hero.armorAbility = cls.armorAbilities()[0];
				Talent.initArmorTalents(hero);
			}
		} catch (Throwable ignored) {}
		for (int tier = 1; tier <= hero.talents.size(); tier++) {
			for (Talent t : new LinkedHashMap<>(hero.talents.get(tier - 1)).keySet()) {
				while (hero.talentPointsAvailable(tier) > 0 && hero.pointsInTalent(t) < t.maxPoints) {
					try {
						hero.upgradeTalent(t);
					} catch (Throwable e) {
						break;
					}
				}
			}
		}
		hero.updateHT(false);
	}

	/** o chefe do andar: os novos (BossMob) e os originais das regiões */
	private static Mob boss(String name, LevelScheme s) {
		try {
			Level l = com.qsr.customspd.james.boss.Bosses.levelFor(name);
			if (l instanceof BossFloor) {
				BossFloor f = (BossFloor) l;
				com.qsr.customspd.james.boss.Bosses.Def d = com.qsr.customspd.james.boss.Bosses.def(f.kind);
				if (d != null) {
					com.qsr.customspd.james.boss.BossMob b = Reflection.newInstance(d.cls);
					b.setup(f.tier, f.bossHP);
					return b;
				}
			}
			switch (s.getDepth()) {
				case 5: return new com.qsr.customspd.actors.mobs.Goo();
				case 10: return new com.qsr.customspd.actors.mobs.Tengu();
				case 15: return new com.qsr.customspd.actors.mobs.DM300();
				case 20: return new com.qsr.customspd.actors.mobs.DwarfKing();
			}
			AutoTest.log("AVISO partida: chefe de " + name + " fica de fora (luta especial)");
		} catch (Throwable e) {
			AutoTest.log("AVISO partida: chefe de " + name + " não montado: " + e);
		}
		return null;
	}

	/**
	 * luta de um contra um, golpe comum, com a mesma conta do jogo (Char.attack): acerto, dano,
	 * armadura, escala do inimigo e o mínimo de 1 contra o herói. Devolve {dano dado, dano tomado}.
	 */
	private static long[] duel(Hero hero, Mob m) {
		long dealt = 0, taken = 0;
		float heroTime = 0, mobTime = 0;
		int zaps = 0;
		for (int round = 0; round < 400 && hero.HP > 0 && m.HP > 0; round++) {
			if (heroTime <= mobTime) {
				//poção de cura quando a vida fica abaixo de 30%
				if (smart && potions > 0 && hero.HP < hero.HT * 0.3f) {
					potions--;
					hero.HP = Math.min(hero.HT, hero.HP + Math.round(hero.HT * 0.8f + 14));
					heroTime += 1f;
					continue;
				}
				//varinha: até 2 tiros enquanto o inimigo se aproxima, e nos chefes sempre que houver carga
				if (smart && wand != null && charges > 0 && (zaps < 2 || m.properties().contains(Char.Property.BOSS))) {
					charges--;
					zaps++;
					int dmg = Math.min(wand.damageRoll(wand.level()), m.HP);
					m.HP -= dmg;
					dealt += dmg;
					heroTime += 1f;
					continue;
				}
				if (Char.hit(hero, m, false)) {
					int dmg = Math.max(0, hero.damageRoll() - m.drRoll());
					dmg = Math.min(dmg, m.HP);
					m.HP -= dmg;
					dealt += dmg;
				}
				heroTime += Math.max(0.1f, hero.attackDelay());
			} else {
				if (Char.hit(m, hero, false)) {
					float raw = m.damageRoll() * Scaling.damage(m);
					int dmg = Math.max(0, Math.round(raw) - hero.drRoll());
					if (raw > 0) dmg = Math.max(dmg, Cheats.challenge() ? 1 + Dungeon.depth / 3 : 1);
					dmg = Math.min(dmg, hero.HP);
					hero.HP -= dmg;
					taken += dmg;
				}
				mobTime += Math.max(0.1f, m.attackDelay());
			}
		}
		return new long[]{dealt, taken};
	}
}
