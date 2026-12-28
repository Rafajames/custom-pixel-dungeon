package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.Scaling;
import com.qsr.customspd.james.Towns;
import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Corrosion;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Ooze;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Bestiary;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.modding.LevelScheme;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;

/**
 * Partida registrada (teste automático com JAMES_VITRINE=partida).
 *
 * Cada personagem joga do andar 1 ao último do caminho, várias vezes (sementes diferentes), em dois modos:
 * - "golpe": só o golpe comum da arma;
 * - "estrategia": também varinha, Poção de Cura e descanso entre as lutas.
 *
 * As lutas usam o combate DE VERDADE do jogo (Char.attack): acerto, dano, armadura, encantamentos,
 * talentos, efeitos especiais dos inimigos (veneno, fogo, sangramento...), resistências, XP ao matar.
 * O inimigo nasce num andar de verdade, com a escala do andar em que o herói está.
 * O herói não morre de verdade: se a vida zera, conta uma morte, volta cheio e segue.
 *
 * Também procura detalhes que passam despercebidos (linhas ACHADO): erros no combate, lutas que não
 * terminam, inimigos que não dão XP, chefes fracos demais, força abaixo do pedido pela arma, etc.
 * Resultado: relatorio.txt (linhas PARTIDA e ACHADO) e partida.csv.
 */
public class Partida {

	public static final boolean ON = "partida".equals(System.getenv("JAMES_VITRINE"));

	private static final HeroClass[] CLASSES = {
			HeroClass.FIGHTER, HeroClass.ARCHER, HeroClass.SPECTRAL, HeroClass.SUMMONER,
			HeroClass.DRUID, HeroClass.ALCHEMIST,
			HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC
	};
	private static final int SEEDS = 3, FLOORS_PER_FRAME = 3, MAX_TURNS = 300;
	private static final float POTION_CHANCE = 0.34f;

	// ---------- estado entre os quadros ----------
	private static boolean started = false;
	private static int mode = 0, seed = 0, classIdx = 0, floorIdx = 0;
	private static List<String> path;
	private static StringBuilder csv;
	private static Hero original, hero;
	private static String origLevelName;
	private static int origDepth;

	// ---------- estado da partida atual ----------
	private static Item weapon;
	private static boolean staff;
	private static com.qsr.customspd.items.wands.DamageWand wand; //a varinha do cajado
	private static Jogador jog;
	private static int charges, potions, armorLevel, upgrades, deaths, firstDeath, wandLevel;

	// ---------- achados ----------
	private static final TreeMap<String, Integer> findings = new TreeMap<>();

	private static void find(String what) {
		Integer n = findings.get(what);
		findings.put(what, n == null ? 1 : n + 1);
	}

	private static boolean smart() { return mode == 1; }

	private static String tag() {
		return (smart() ? "jogador" : "golpe") + " " + CLASSES[classIdx] + " s" + (seed + 1);
	}

	public static void frame(String dir) {
		try {
			if (!started) {
				started = true;
				original = Dungeon.hero;
				origLevelName = Dungeon.levelName;
				origDepth = Dungeon.depth;
				path = new ArrayList<>(Floors.path());
				csv = new StringBuilder("modo,semente,classe,andar,nome,profundidade,nivel,vida_max,forca,arma,armadura,inimigos,dano_dado,dano_tomado,menor_vida_pct,mortes,acerto_heroi_pct,acerto_inimigo_pct,turnos_por_luta,xp_ganho,chefe,build\n");
				//partida normal: nada do Modo James ligado (o teste automático liga Vida infinita e Sem fome)
				for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
				//sem fumaça de névoa para o teste não ficar pesado
				Arrays.fill(Dungeon.level.heroFOV, false);
				startRun();
			}
			for (int i = 0; i < FLOORS_PER_FRAME; i++) {
				if (classIdx >= CLASSES.length) {
					end(dir);
					return;
				}
				Random.pushGenerator(9_000_000L * (seed + 1) + 100_000L * mode + 1000L * classIdx + floorIdx);
				try {
					floor(path.get(floorIdx));
				} catch (Throwable e) {
					error("andar " + path.get(floorIdx), e);
				} finally {
					Random.popGenerator();
				}
				Dungeon.hero = original;
				Dungeon.levelName = origLevelName;
				Dungeon.depth = origDepth;
				floorIdx++;
				if (floorIdx >= path.size()) {
					finishRun();
					floorIdx = 0;
					if (++seed >= SEEDS) {
						seed = 0;
						if (++classIdx >= CLASSES.length && mode == 0) {
							classIdx = 0;
							mode = 1;
						}
					}
					if (classIdx < CLASSES.length) startRun();
				}
			}
		} catch (Throwable e) {
			error("partida", e);
			end(dir);
		}
	}

	private static void end(String dir) {
		Dungeon.hero = original;
		Dungeon.levelName = origLevelName;
		Dungeon.depth = origDepth;
		for (java.util.Map.Entry<String, Integer> f : findings.entrySet()) {
			AutoTest.log("ACHADO " + f.getKey() + " (" + f.getValue() + "x)");
		}
		if (csv != null) Gdx.files.absolute(dir + "/partida.csv").writeString(csv.toString(), false, "UTF-8");
		try {
			Bancada.run(dir);
		} catch (Throwable e) {
			AutoTest.log("FALHA bancada de números: " + e);
		}
		AutoTest.finish();
	}

	private static void error(String where, Throwable e) {
		//o DM-300 e o Tengu só funcionam na sala deles (o teste luta noutro mapa): não é defeito do jogo
		if (e instanceof ClassCastException && (String.valueOf(e.getMessage()).contains("CavesBossLevel") || String.valueOf(e.getMessage()).contains("PrisonBossLevel"))) return;
		StackTraceElement top = null;
		for (StackTraceElement el : e.getStackTrace()) {
			if (el.getClassName().startsWith("com.qsr")) { top = el; break; }
		}
		find("erro no jogo: " + e.getClass().getSimpleName() + (e.getMessage() == null ? "" : " " + e.getMessage())
				+ " em " + (top == null ? "?" : top.getClassName().replace("com.qsr.customspd.", "") + "." + top.getMethodName() + ":" + top.getLineNumber())
				+ " (" + where + ")");
	}

	// ---------- uma partida ----------

	private static void startRun() {
		HeroClass cls = CLASSES[classIdx];
		hero = new Hero();
		Dungeon.hero = hero;
		hero.live();
		cls.initHero(hero);
		try { Fists.start(hero); } catch (Throwable ignored) {}
		hero.pos = original.pos;
		hero.sprite = original.sprite; //efeitos visuais saem do herói da tela
		weapon = mainWeapon(cls);
		staff = weapon instanceof com.qsr.customspd.items.weapon.melee.MagesStaff;
		wand = null;
		jog = smart() ? new Jogador(hero, cls) : null;
		charges = potions = armorLevel = upgrades = deaths = firstDeath = 0;
		wandLevel = 1;
		Dungeon.hero = original;
		if (seed == 0) AutoTest.log("PARTIDA inicio " + tag() + " arma=" + (weapon == null ? "nenhuma" : weapon.getClass().getSimpleName()));
	}

	private static void finishRun() {
		HeroClass cls = CLASSES[classIdx];
		int unspent = 0;
		for (int tier = 1; tier <= hero.talents.size(); tier++) unspent += hero.talentPointsAvailable(tier);
		if (unspent > 0) find(cls + ": " + unspent + " pontos de talento sobram no nível " + hero.lvl + " (não há talento para gastar)");
		AutoTest.log("PARTIDA fim " + tag() + " nivel=" + hero.lvl + " mortes=" + deaths + " primeira_morte_andar=" + firstDeath
				+ (jog == null ? "" : " " + jog.counts() + " armas=" + jog.weaponsUsed + " final=" + jog.build()));
	}

	private static void floor(String name) {
		HeroClass cls = CLASSES[classIdx];
		LevelScheme s = Dungeon.layout.getDungeon().get(name);
		if (s == null) return;
		int number = Floors.number(name);
		Dungeon.hero = hero;
		Dungeon.levelName = name;
		Dungeon.depth = s.getDepth();

		// itens garantidos do andar
		if (Dungeon.posLevels != null && Arrays.asList(Dungeon.posLevels).contains(name)) hero.STR++;
		if (Dungeon.souLevels != null && Arrays.asList(Dungeon.souLevels).contains(name)) {
			if (jog != null) jog.upgrade();
			else if (upgrades % 2 == 0 && weapon != null) weapon.upgrade();
			else armorLevel++;
			upgrades++;
		}
		boolean bossFloor = s.getBoss() || com.qsr.customspd.james.boss.Bosses.arenaFloor(name);
		if (jog == null) equipArmor();
		growUp(cls);
		if (jog != null) {
			//itens do chão do andar (sorteio de verdade do jogo) e troca de equipamento
			if (!Towns.isTown(name) && s.getDepth() > 0) jog.loot(bossFloor);
			jog.checkBow();
			jog.recharge(number);
			weapon = hero.belongings.weapon instanceof Item ? (Item) hero.belongings.weapon : null;
			//cajado: a varinha dele acompanha o nível do cajado
			if (weapon instanceof com.qsr.customspd.items.weapon.melee.MagesStaff) {
				if (wand == null) wand = new com.qsr.customspd.items.wands.WandOfMagicMissile();
				wand.level(weapon.level() + 1);
				wand.updateLevel();
				charges = wand.maxCharges + 1;
			} else {
				wand = null;
			}
		}

		// força pedida pela arma
		if (weapon instanceof Weapon && ((Weapon) weapon).STRReq() > hero.STR) {
			find(cls + ": força " + hero.STR + " abaixo da pedida pela " + weapon.name() + " (" + ((Weapon) weapon).STRReq() + ")");
		}

		hero.HP = hero.HT;
		int lowest = hero.HP, fought = 0, died = 0, heroSwings = 0, heroHits = 0, mobSwings = 0, mobHits = 0, turns = 0;
		long dealt = 0, taken = 0;
		int xpStart = totalXp();
		String boss = "";

		if (!Towns.isTown(name) && s.getDepth() > 0) {
			ArrayList<Mob> enemies = new ArrayList<>();
			if (bossFloor) {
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
					if (m == null) find("andar " + name + ": inimigo \"" + mobName + "\" do mapa não existe");
					else enemies.add(m);
				}
			} else {
				find("andar " + name + ": sem inimigos no mapa");
			}
			for (Mob m : enemies) {
				if (jog != null && fought > 0) hero.HP = Math.min(hero.HT, hero.HP + Math.round(hero.HT * 0.10f));
				Fight f = fight(m, cls, name);
				dealt += f.dealt;
				taken += f.taken;
				heroSwings += f.heroSwings;
				heroHits += f.heroHits;
				mobSwings += f.mobSwings;
				mobHits += f.mobHits;
				turns += f.turns;
				fought++;
				lowest = Math.min(lowest, Math.max(0, f.lowest));
				if (f.died) {
					died++;
					if (deaths + died == 1) firstDeath = number;
				}
				if (jog != null && !m.isAlive()) jog.drop();
				if (jog != null) jog.checkBow();
				growUp(cls);
			}
		}
		weapon = hero.belongings.weapon instanceof Item ? (Item) hero.belongings.weapon : null;
		deaths += died;
		int xp = totalXp() - xpStart;
		int lowPct = Math.round(100f * lowest / Math.max(1, hero.HT));
		int heroAcc = heroSwings == 0 ? -1 : Math.round(100f * heroHits / heroSwings);
		int mobAcc = mobSwings == 0 ? -1 : Math.round(100f * mobHits / mobSwings);
		float tpf = fought == 0 ? 0 : turns / (float) fought;
		String arma = weapon == null ? "-" : "+" + weapon.level();
		String armadura = hero.belongings.armor == null ? "-" : "t" + hero.belongings.armor.tier + "+" + hero.belongings.armor.level();
		if (seed == 0) {
			AutoTest.log("PARTIDA " + tag() + " andar=" + number + " nome=" + name + " nivel=" + hero.lvl + " vida=" + hero.HT
					+ " dado=" + dealt + " tomado=" + taken + " mortes=" + died + (boss.isEmpty() ? "" : " chefe=" + boss));
		}
		csv.append(smart() ? "jogador" : "golpe").append(',').append(seed + 1).append(',').append(cls).append(',')
				.append(number).append(',').append(name).append(',').append(s.getDepth()).append(',')
				.append(hero.lvl).append(',').append(hero.HT).append(',').append(hero.STR).append(',').append(arma).append(',')
				.append(armadura).append(',').append(fought).append(',').append(dealt).append(',').append(taken).append(',')
				.append(lowPct).append(',').append(died).append(',').append(heroAcc).append(',').append(mobAcc).append(',')
				.append(String.format(java.util.Locale.ROOT, "%.1f", tpf)).append(',').append(xp).append(',')
				.append(boss.replace(',', ' ')).append(',').append(jog == null ? "" : jog.build()).append('\n');
	}

	private static int totalXp() {
		int sum = hero.exp;
		for (int l = 1; l < hero.lvl; l++) sum += Hero.maxExp(l);
		return sum;
	}

	// ---------- uma luta, com o combate de verdade ----------

	private static class Fight {
		long dealt, taken;
		int heroSwings, heroHits, mobSwings, mobHits, turns, lowest;
		boolean died;
	}

	/** vida "de mentira" enquanto o inimigo bate: o herói nunca morre de verdade no teste */
	private static final int SHIELD = 1_000_000;

	private static Fight fight(Mob m, HeroClass cls, String floor) {
		Fight f = new Fight();
		f.lowest = hero.HP;
		String who = m.name();
		boolean isBoss = Char.hasProp(m, Char.Property.BOSS) || Char.hasProp(m, Char.Property.MINIBOSS);
		int cell = neighbour();
		m.pos = cell;
		boolean real = true;
		try {
			Dungeon.level.mobs.add(m);
			GameScene.addSprite(m);
			Scaling.onSpawn(m);
			//o inimigo já viu o herói: sem golpe surpresa (que sempre acerta)
			m.state = m.HUNTING;
			m.aggro(hero);
			java.lang.reflect.Field seen = Mob.class.getDeclaredField("enemySeen");
			seen.setAccessible(true);
			seen.setBoolean(m, true);
		} catch (Throwable e) {
			error("nascer " + who, e);
			real = false;
		}
		int startHP = m.HT;
		int xpBefore = totalXp();
		int lvlBefore = hero.lvl;
		float heroTime = 0, mobTime = 0;
		int zaps = 0, heroDmgTotal = 0, heroAttacks = 0;
		int paraHero = 0, paraMob = 0;

		for (int turn = 0; turn < MAX_TURNS && m.isAlive(); turn++) {
			f.turns = turn + 1;
			if (heroTime <= mobTime) {
				// ---- vez do herói ----
				if (hero.paralysed > 0 && paraHero++ < 3) { heroTime += 1f; tick(hero); continue; }
				if (jog != null && jog.heal()) {
					heroTime += 1f;
					continue;
				}
				int before = m.HP;
				boolean usedRanged = false;
				if (jog != null && !(wand != null && charges > 0 && (zaps < 2 || isBoss))) {
					try {
						usedRanged = jog.ranged(m, zaps, isBoss);
					} catch (Throwable e) {
						error("varinha/arremesso em " + who, e);
					}
					if (usedRanged) zaps++;
				}
				if (usedRanged) {
					//já usou a vez com varinha ou arma de arremesso
				} else if (smart() && wand != null && charges > 0 && (zaps < 2 || isBoss)) {
					charges--;
					zaps++;
					try {
						m.damage(wand.damageRoll(wand.level()), wand);
					} catch (Throwable e) {
						error("varinha em " + who, e);
						m.HP -= wand.damageRoll(wand.level());
					}
				} else {
					f.heroSwings++;
					heroAttacks++;
					boolean hit;
					try {
						hit = real ? hero.attack(m) : simpleHit(hero, m);
					} catch (Throwable e) {
						error(cls + " bate em " + who, e);
						hit = simpleHit(hero, m);
					}
					if (hit) f.heroHits++;
				}
				int done = Math.max(0, before - Math.max(0, m.HP));
				f.dealt += done;
				heroDmgTotal += done;
				try { heroTime += Math.max(0.1f, hero.attackDelay()); } catch (Throwable e) { heroTime += 1f; }
				tick(m);
			} else {
				// ---- vez do inimigo ----
				if (m.paralysed > 0 && paraMob++ < 3) { mobTime += 1f; continue; }
				int hp = hero.HP;
				hero.HP = hp + SHIELD;
				f.mobSwings++;
				boolean hit;
				try {
					hit = real ? m.attack(hero) : simpleHit(m, hero);
				} catch (Throwable e) {
					error(who + " bate no herói " + cls, e);
					hit = simpleHit(m, hero);
				}
				if (hit) f.mobHits++;
				int lost = Math.max(0, hp + SHIELD - hero.HP);
				hero.HP = hp - lost;
				f.taken += Math.min(lost, Math.max(0, hp));
				try { mobTime += Math.max(0.1f, m.attackDelay()); } catch (Throwable e) { mobTime += 1f; }
				tick(hero);
			}
			f.lowest = Math.min(f.lowest, hero.HP);
			if (hero.HP <= 0) {
				f.died = true;
				hero.HP = hero.HT;
			}
		}

		// ---- conferências da luta ----
		if (m.isAlive()) {
			if (heroDmgTotal == 0 && heroAttacks > 5) find(cls + " não consegue ferir " + who + " (andar " + floor + ")");
			else find("luta sem fim (" + MAX_TURNS + " turnos): " + cls + " contra " + who + " (andar " + floor + ")");
			try {
				m.destroy();
				Dungeon.level.mobs.remove(m);
				if (m.sprite != null) m.sprite.killAndErase();
			} catch (Throwable e) {
				error("tirar " + who, e);
			}
		} else {
			if (Dungeon.level.mobs.contains(m)) Dungeon.level.mobs.remove(m);
			if (m.EXP > 0 && hero.lvl < Hero.MAX_LEVEL && hero.lvl <= m.maxLvl && totalXp() == xpBefore && hero.lvl == lvlBefore) {
				find(who + " morreu e não deu XP (EXP " + m.EXP + ")");
			}
			if (isBoss && heroAttacks <= 2 && f.turns <= 3) find("chefe " + who + " morre em " + heroAttacks + " golpe(s) (" + cls + ", andar " + floor + ", vida " + startHP + ")");
		}
		if (isBoss && f.taken == 0 && f.turns > 3) find("chefe " + who + " não machucou o " + cls + " (andar " + floor + ")");
		if (f.turns > 60 && !m.isAlive()) find("luta longa (" + f.turns + " turnos): " + cls + " contra " + who + " (andar " + floor + ")");

		//efeitos que acabam com a luta (fraqueza, paralisia...): não passam para a próxima
		for (Buff b : new ArrayList<>(hero.buffs())) {
			if (b instanceof FlavourBuff || b instanceof Poison || b instanceof Burning || b instanceof Bleeding
					|| b instanceof Ooze || b instanceof Corrosion || b instanceof com.qsr.customspd.actors.buffs.Paralysis) b.detach();
		}
		//sujeira no chão (itens que o inimigo deixou)
		if (Dungeon.level.heaps.size > 50) Dungeon.level.heaps.clear();
		return f;
	}

	/** um turno dos efeitos que machucam com o tempo (veneno, fogo, sangramento, gosma, corrosão) */
	private static void tick(Char ch) {
		boolean isHero = ch == hero;
		int hp = ch.HP;
		if (isHero) ch.HP = hp + SHIELD;
		for (Buff b : new ArrayList<>(ch.buffs())) {
			if (b instanceof Poison || b instanceof Burning || b instanceof Bleeding || b instanceof Ooze || b instanceof Corrosion) {
				try {
					b.act();
				} catch (Throwable e) {
					error("efeito " + b.getClass().getSimpleName(), e);
					b.detach();
				}
			}
		}
		if (isHero) {
			int lost = Math.max(0, hp + SHIELD - ch.HP);
			ch.HP = hp - lost;
		}
	}

	/** se o combate de verdade quebrar: a conta simples (acerto, dano, armadura) */
	private static boolean simpleHit(Char a, Char d) {
		if (!Char.hit(a, d, false)) return false;
		float raw = a.damageRoll() * Scaling.damage(a);
		int dmg = Math.max(0, Math.round(raw) - d.drRoll());
		if (d == hero && raw > 0) dmg = Math.max(dmg, 1);
		d.HP -= dmg;
		return true;
	}

	private static int neighbour() {
		int w = Dungeon.level.width();
		for (int o : new int[]{1, -1, w, -w, w + 1, w - 1, -w + 1, -w - 1}) {
			int c = original.pos + o;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && com.qsr.customspd.actors.Actor.findChar(c) == null) return c;
		}
		return original.pos + 1;
	}

	// ---------- equipamento ----------

	private static Item mainWeapon(HeroClass cls) {
		if (cls == HeroClass.ARCHER || cls == HeroClass.HUNTRESS) {
			SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
			if (bow != null) {
				hero.belongings.weapon = bow;
				return bow;
			}
		}
		return hero.belongings.weapon instanceof Item ? (Item) hero.belongings.weapon : null;
	}

	private static void equipArmor() {
		int best = 1;
		for (int t = 1; t <= 5; t++) {
			Armor a = new Armor(t);
			a.level(armorLevel);
			if (a.STRReq() <= hero.STR) best = t;
		}
		Armor now = hero.belongings.armor;
		if (now == null || now.tier != best || now.level() != armorLevel) {
			Armor a = new Armor(best);
			a.level(armorLevel);
			a.identify();
			hero.belongings.armor = a;
		}
	}

	private static void growUp(HeroClass cls) {
		try {
			if (hero.lvl >= 12 && hero.subClass == com.qsr.customspd.actors.hero.HeroSubClass.NONE) {
				hero.subClass = cls.subClasses()[0];
				Talent.initSubclassTalents(hero);
			}
			if (hero.lvl >= 18 && hero.armorAbility == null && cls.armorAbilities().length > 0) {
				hero.armorAbility = cls.armorAbilities()[0];
				Talent.initArmorTalents(hero);
			}
			//Druida: a faixa 4 vem do Bosque Escondido
			if (hero.lvl >= 18 && cls == HeroClass.DRUID) com.qsr.customspd.james.Grove.state(hero).opened = true;
			if (hero.lvl >= 18 && com.qsr.customspd.james.Trials.of(cls) != null) com.qsr.customspd.james.Trials.state(hero).done = true;
		} catch (Throwable e) {
			error("subclasse " + cls, e);
		}
		for (int tier = 1; tier <= hero.talents.size(); tier++) {
			for (Talent t : new LinkedHashMap<>(hero.talents.get(tier - 1)).keySet()) {
				while (hero.talentPointsAvailable(tier) > 0 && hero.pointsInTalent(t) < t.maxPoints) {
					try {
						hero.upgradeTalent(t);
					} catch (Throwable e) {
						error("talento " + t, e);
						break;
					}
				}
			}
		}
		hero.updateHT(false);
	}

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
			if (s.getDepth() != 25) find("andar " + name + ": chefe não montado no teste");
		} catch (Throwable e) {
			error("montar chefe de " + name, e);
		}
		return null;
	}
}
