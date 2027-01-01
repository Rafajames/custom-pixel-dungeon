package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.GamesInProgress;
import com.qsr.customspd.SPDSettings;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Bestiary;
import com.qsr.customspd.actors.mobs.DM300;
import com.qsr.customspd.actors.mobs.DwarfKing;
import com.qsr.customspd.actors.mobs.Goo;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Tengu;
import com.qsr.customspd.actors.mobs.YogDzewa;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.armor.ClassArmor;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.james.boss.BossMob;
import com.qsr.customspd.james.boss.Bosses;
import com.qsr.customspd.james.boss.Props;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.levels.Bosque;
import com.qsr.customspd.levels.CavesBossLevel;
import com.qsr.customspd.levels.CityBossLevel;
import com.qsr.customspd.levels.HallsBossLevel;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.PrisonBossLevel;
import com.qsr.customspd.levels.SewerBossLevel;
import com.qsr.customspd.levels.SewerLevel;
import com.qsr.customspd.levels.SimLevel;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.modding.LevelScheme;
import com.qsr.customspd.modding.SimScheme;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.scenes.TitleScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Sala de simulação (James, 29/12): um salão fixo (levels/SimLevel) onde se escolhe o personagem, o nível, o equipamento, os
 * inimigos e a força do andar, para testar tudo sem montar uma sala nova a cada vez. Entra-se pelos Ajustes, aba do Modo James.
 *
 * É uma partida à parte, numa vaga que a lista de partidas não mostra (SLOT): não mexe nas partidas do jogador, não dá
 * conquista, não entra no ranking e não marca item no diário. As opções do Modo James ligadas aqui só valem aqui (Cheats).
 *
 * "Andar simulado" = a força dos inimigos (Scaling) e o cenário. O chefe luta na arena dele: a sala dá lugar ao mapa do chefe.
 * Inimigo comum posto num andar do jogo aparece na lista sozinho; o que não nasce em andar nenhum entra em EXTRA.
 */
public class Sim {

	public static final String LEVEL = "Simulador";
	public static final int SLOT = 100;
	/** primeiro andar da masmorra (a vila é o 1) */
	public static final int FIRST = 2;

	public static boolean on() {
		return LEVEL.equals(Dungeon.levelName);
	}

	// ---------------- o que fica guardado ----------------

	public static class State extends Buff {
		{ revivePersists = true; actPriority = BUFF_PRIO - 1; }

		int floor = FIRST;
		/** chefe na arena dele; null: a sala */
		String arena;
		/** os inimigos não morrem: a vida volta ao chegar a zero */
		boolean undying;
		/** inimigos parados, que só apanham */
		boolean still;
		private boolean fighting;

		@Override
		public boolean act() {
			boolean foes = foes() > 0;
			if (fighting && !foes) GLog.p(Tr.t("Fight over.") + " " + summary());
			fighting = foes;
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("floor", floor);
			if (arena != null) b.put("arena", arena);
			b.put("undying", undying);
			b.put("still", still);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			floor = b.getInt("floor");
			arena = b.contains("arena") ? b.getString("arena") : null;
			undying = b.getBoolean("undying");
			still = b.getBoolean("still");
		}
	}

	public static State state() {
		State s = Dungeon.hero.buff(State.class);
		return s != null ? s : Buff.affect(Dungeon.hero, State.class);
	}

	/** número do andar simulado (o mostrado) */
	public static int floor() {
		return Dungeon.hero == null ? start.floor : state().floor;
	}

	public static String floorName() {
		List<String> path = Floors.path();
		return path.get(Math.max(FIRST, Math.min(path.size(), floor())) - 1);
	}

	public static int lastFloor() {
		return Floors.path().size();
	}

	/** o chefe da arena atual; null na sala */
	public static String arena() {
		return Dungeon.hero == null ? null : state().arena;
	}

	private static LevelScheme scheme() {
		return Dungeon.layout.getDungeon().get(floorName());
	}

	/** põe o andar da sala no mapa desta partida, com a profundidade do andar simulado */
	private static void putInMap() {
		LevelScheme s = scheme();
		Dungeon.layout.getDungeon().put(LEVEL, SimScheme.of(Math.min(25, Math.max(1, s.getDepth())), "SimLevel", s.getBestiary()));
	}

	private static String sceneryOf;
	private static Level scenery;

	/** o andar simulado, só para o piso e a água dele */
	public static synchronized Level scenery() {
		String layout = null;
		if (on() && Dungeon.layout != null) layout = scheme().getLayout();
		if (layout == null) layout = "SewerLevel";
		if (scenery != null && layout.equals(sceneryOf)) return scenery;
		Object made = null;
		try {
			made = Reflection.newInstance(Reflection.forName("com.qsr.customspd.levels." + layout));
		} catch (Throwable e) {
			Game.reportException(e);
		}
		scenery = made instanceof Level ? (Level) made : new SewerLevel();
		sceneryOf = layout;
		return scenery;
	}

	// ---------------- entrar e sair ----------------

	/** o herói de uma sala nova */
	private static class Start {
		HeroClass cls = HeroClass.WARRIOR;
		HeroSubClass sub = HeroSubClass.NONE;
		int level = 1, floor = FIRST;
	}

	private static Start start = new Start();
	private static boolean starting = false;

	/** pelos Ajustes: volta para a sala guardada ou abre uma nova */
	public static void enter() {
		if (GamesInProgress.gameExists(SLOT)) {
			GamesInProgress.curSlot = SLOT;
			go(InterlevelScene.Mode.CONTINUE);
		} else {
			enter(HeroClass.WARRIOR, HeroSubClass.NONE, 1, FIRST);
		}
	}

	public static void enter(HeroClass cls, HeroSubClass sub, int level, int floor) {
		start = new Start();
		start.cls = cls;
		start.sub = sub;
		start.level = level;
		start.floor = floor;
		starting = true;
		SPDSettings.intro(false);
		GamesInProgress.selectedClass = cls;
		GamesInProgress.curSlot = SLOT;
		Dungeon.hero = null;
		Dungeon.daily = Dungeon.dailyReplay = false;
		team.clear();
		go(InterlevelScene.Mode.DESCEND);
	}

	private static void go(InterlevelScene.Mode mode) {
		clearMeter();
		over = pending = false;
		InterlevelScene.curTransition = null;
		InterlevelScene.mode = mode;
		Game.switchScene(InterlevelScene.class);
	}

	/** fim do Dungeon.init: a partida que começa é a sala */
	public static void begin() {
		if (!starting) return;
		starting = false;
		Dungeon.levelName = LEVEL;
		state().floor = Math.max(FIRST, Math.min(lastFloor(), start.floor));
		putInMap();
		Dungeon.depth = Dungeon.layout.getDungeon().get(LEVEL).getDepth();
		//com semente escolhida o jogo já não dá conquista nem deixa ossos
		Dungeon.customSeedText = "SIMULADOR";
		Dungeon.challenges = 0;
		Statistics.deepestFloor = 99; //sem as histórias de chegada a cada região
		for (Item i : Dungeon.hero.belongings) i.identify();
		setSubclass(start.sub);
		setLevel(start.level);
	}

	/** fim do Dungeon.loadGame */
	public static void loaded() {
		if (!on()) return;
		putInMap();
	}

	/** o andar da sala: o salão ou a arena do chefe escolhido */
	public static Level newLevel() {
		if (!on()) return null;
		String a = arena();
		if (a == null) return new SimLevel();
		switch (a) {
			case "goo":      return new SewerBossLevel();
			case "tengu":    return new PrisonBossLevel();
			case "dm300":    return new CavesBossLevel();
			case "rei":      return new CityBossLevel();
			case "yog":      return new HallsBossLevel();
			case "guardiao": return new Bosque();
		}
		int tier = Math.max(0, Math.min(4, (Dungeon.depth - 1) / 5));
		return new BossFloor(a, tier, Bosses.bossHP(tier, Bosses.def(a).category));
	}

	/** monta o andar de novo: some tudo o que estava nele */
	public static void reload(boolean again) {
		if (!again) team.clear();
		putInMap();
		ArrayList<String> visited = new ArrayList<>(Arrays.asList(Dungeon.visited));
		visited.remove(LEVEL);
		Dungeon.visited = visited.toArray(new String[0]);
		InterlevelScene.returnLevel = LEVEL;
		InterlevelScene.returnPos = -1;
		go(InterlevelScene.Mode.RETURN);
		pending = true;
	}

	public static void setFloor(int floor) {
		state().floor = Math.max(FIRST, Math.min(lastFloor(), floor));
		state().arena = null;
	}

	/** null volta para a sala */
	public static void setArena(String kind) {
		state().arena = kind;
		reload(kind != null);
	}

	/** a tela de título: a sala não fica para trás na memória (os Ajustes de lá são os do jogo normal) */
	public static void leave() {
		if (!on()) return;
		Dungeon.hero = null;
		Dungeon.level = null;
		Dungeon.levelName = null;
	}

	public static boolean blockTransition(LevelTransition t) {
		if (!on()) return false;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				final boolean inArena = arena() != null;
				GameScene.show(new WndOptions(Tr.t("Simulation room"), inArena ? Tr.t("Leave the arena?") : Tr.t("Leave the room? It stays as it is until you come back."),
						inArena ? Tr.t("Back to the room") : Tr.t("Main menu##sim"), Tr.t("Stay")) {
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						if (inArena) setArena(null);
						else quit();
					}
				});
			}
		});
		return true;
	}

	public static void quit() {
		Game.switchScene(TitleScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {
				try {
					Dungeon.saveAll();
				} catch (java.io.IOException e) {
					Game.reportException(e);
				}
			}
			@Override public void afterCreate() {}
		});
	}

	// ---------------- o herói ----------------

	public static void setSubclass(HeroSubClass sub) {
		Hero hero = Dungeon.hero;
		if (sub == HeroSubClass.NONE || hero.subClass != HeroSubClass.NONE) return;
		hero.subClass = sub;
		Talent.initSubclassTalents(hero);
		Besteiro.onChoose(hero);
		Druid.onChoose(hero);
		SummonerPowers.onChoose(hero);
	}

	public static void setLevel(int level) {
		Hero hero = Dungeon.hero;
		level = Math.max(1, Math.min(Hero.MAX_LEVEL, level));
		if (level < hero.lvl) {
			int down = hero.lvl - level;
			hero.loseLevels(down);
			resetTalents();
		}
		boolean triple = Cheats.tripleXp();
		if (triple) Cheats.set(Cheats.XP, false);
		while (hero.lvl < level) hero.earnExp(hero.maxExp() - hero.exp, Sim.class);
		if (triple) Cheats.set(Cheats.XP, true);
		openTiers();
		hero.updateHT(false);
		hero.HP = hero.HT;
	}

	/** a faixa 4 abre no nível 20, sem precisar da coroa nem da missão do personagem */
	private static void openTiers() {
		Hero hero = Dungeon.hero;
		if (hero.lvl < Talent.tierLevelThresholds[4] - 1) return;
		if (hero.subClass == HeroSubClass.NONE && hero.heroClass.subClasses().length > 0) setSubclass(hero.heroClass.subClasses()[0]);
		if (hero.heroClass == HeroClass.DRUID) Grove.state(hero).opened = true;
		if (Trials.of(hero.heroClass) != null) Trials.state(hero).done = true;
		if (hero.armorAbility == null && hero.heroClass.armorAbilities().length > 0) {
			hero.armorAbility = hero.heroClass.armorAbilities()[0];
			Talent.initArmorTalents(hero);
			Armor worn = hero.belongings.armor;
			if (worn != null && !(worn instanceof ClassArmor)) {
				hero.belongings.armor = ClassArmor.upgrade(hero, worn);
				hero.belongings.armor.activate(hero);
			}
		}
	}

	public static void setStrength(int value) {
		Dungeon.hero.STR = Math.max(1, value);
		Dungeon.hero.updateHT(false);
	}

	public static Item weapon() {
		Object w = Dungeon.hero.belongings.weapon;
		return w instanceof Item ? (Item) w : null;
	}

	public static Item armor() {
		return Dungeon.hero.belongings.armor;
	}

	public static void setUpgrade(Item item, int level) {
		item.level(Math.max(0, level));
		if (item instanceof MagesStaff) ((MagesStaff) item).updateWand(false);
		if (item instanceof Wand) {
			((Wand) item).updateLevel();
			((Wand) item).curCharges = ((Wand) item).maxCharges;
		}
		item.identify();
		Dungeon.hero.updateHT(false);
		Item.updateQuickslot();
	}

	public static void resetTalents() {
		for (LinkedHashMap<Talent, Integer> tier : Dungeon.hero.talents) for (Talent t : tier.keySet()) tier.put(t, 0);
		Dungeon.hero.updateHT(false);
	}

	/** todos os talentos no máximo, sem olhar os pontos: para ver poder e talento funcionando */
	public static void fillTalents() {
		Hero hero = Dungeon.hero;
		for (LinkedHashMap<Talent, Integer> tier : hero.talents) {
			for (Talent t : new ArrayList<>(tier.keySet())) while (tier.get(t) < t.maxPoints()) hero.upgradeTalent(t);
		}
	}

	private static int until(String[] levels, int floor) {
		int n = 0;
		if (levels != null) for (String name : levels) if (Floors.number(name) > 0 && Floors.number(name) <= floor) n++;
		return n;
	}

	/** o herói que um jogador teria ao chegar no andar: nível esperado, e as poções de força e os pergaminhos garantidos do caminho */
	public static void readyForFloor() {
		int floor = floor();
		setLevel(Math.round(Scaling.level(floor)));
		setStrength(10 + until(Dungeon.posLevels, floor - 1));
		int scrolls = until(Dungeon.souLevels, floor - 1);
		if (weapon() != null) setUpgrade(weapon(), scrolls / 2);
		if (armor() != null) setUpgrade(armor(), weapon() != null ? scrolls - scrolls / 2 : scrolls);
		heal();
	}

	public static void give(Item item) {
		item.identify();
		if (!item.collect()) Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
		GLog.p(Tr.t("You got: %s.", item.title()));
	}

	/** vida, cargas e energia cheias, sem efeito ruim */
	public static void heal() {
		Hero hero = Dungeon.hero;
		for (Buff b : hero.buffs().toArray(new Buff[0])) if (b.type == Buff.buffType.NEGATIVE) b.detach();
		hero.HP = hero.HT;
		Cheats.fill(hero);
		PowerCore core = PowerCore.of(hero);
		if (core != null) core.fill();
	}

	// ---------------- os inimigos ----------------

	/** os que não nascem em andar nenhum: missões, variações raras e fases próprias. Inimigo novo desses entra aqui. */
	private static final Class<?>[] EXTRA = {
			com.qsr.customspd.actors.mobs.Albino.class, com.qsr.customspd.actors.mobs.FetidRat.class, com.qsr.customspd.actors.mobs.CausticSlime.class, com.qsr.customspd.actors.mobs.GnollExile.class, com.qsr.customspd.actors.mobs.HermitCrab.class,
			com.qsr.customspd.actors.mobs.GnollTrickster.class, com.qsr.customspd.actors.mobs.GreatCrab.class, com.qsr.customspd.actors.mobs.Piranha.class,
			com.qsr.customspd.actors.mobs.Bandit.class, com.qsr.customspd.actors.mobs.SpectralNecromancer.class, com.qsr.customspd.actors.mobs.Wraith.class,
			com.qsr.customspd.actors.mobs.Statue.class, com.qsr.customspd.actors.mobs.ArmoredBrute.class, com.qsr.customspd.actors.mobs.DM201.class,
			com.qsr.customspd.actors.mobs.Senior.class, com.qsr.customspd.actors.mobs.Acidic.class, com.qsr.customspd.actors.mobs.RipperDemon.class,
			NewMobs.ToxicFrog.class, NewMobs.Jailer.class, NewMobs.RockWorm.class, NewMobs.FrostMonk.class, NewMobs.Devourer.class,
			com.qsr.customspd.james.boss.RareMobs.RatQueen.class, com.qsr.customspd.james.boss.RareMobs.ArmoredCrab.class,
			com.qsr.customspd.james.boss.RareMobs.ChainWarden.class, com.qsr.customspd.james.boss.RareMobs.BoneLord.class,
			com.qsr.customspd.james.boss.RareMobs.WebMatriarch.class, com.qsr.customspd.james.boss.RareMobs.StormShaman.class,
			com.qsr.customspd.james.boss.RareMobs.BronzeColossus.class, com.qsr.customspd.james.boss.RareMobs.DarkArchwarlock.class,
			com.qsr.customspd.james.boss.RareMobs.AbyssEye.class, com.qsr.customspd.james.boss.RareMobs.HellScorpion.class,
			TrialMobs.Gladiator.class, TrialMobs.Lancer.class, TrialMobs.Champion.class, TrialMobs.Raider.class, TrialMobs.Breaker.class,
			TrialMobs.Slinger.class, TrialMobs.Shade.class};

	/** chefes originais do Shattered e o Guardião, cada um no mapa dele; os outros vêm de Bosses.DEFS */
	private static final String[][] BOSSES = {{"goo", "Goo"}, {"tengu", "Tengu"}, {"dm300", "DM-300"},
			{"rei", Tr.n("King of Dwarves")}, {"yog", "Yog-Dzewa"}, {"guardiao", Tr.n("Guardian of the Grove")}};

	/** nome (o dos mapas, ou a classe) de todo inimigo comum, na ordem em que aparecem no jogo */
	public static ArrayList<String> kinds() {
		ArrayList<String> out = new ArrayList<>();
		for (String level : Floors.path()) {
			LevelScheme s = Dungeon.layout.getDungeon().get(level);
			for (String name : s.getBestiary()) if (!out.contains(name)) out.add(name);
			if (s.getRareMob() != null && !out.contains(s.getRareMob())) out.add(s.getRareMob());
		}
		//os das minas e do bosque ficam fora do caminho principal
		for (LevelScheme s : new ArrayList<>(Dungeon.layout.getDungeon().values())) {
			for (String name : s.getBestiary()) if (!out.contains(name)) out.add(name);
		}
		for (Class<?> c : EXTRA) if (!out.contains(c.getSimpleName())) out.add(c.getName());
		return out;
	}

	public static Mob create(String kind) {
		if (kind.indexOf('.') < 0) return Bestiary.INSTANCE.create(kind);
		return (Mob) Reflection.newInstance(Reflection.forName(kind));
	}

	/** id e nome de cada chefe */
	public static LinkedHashMap<String, String> bosses() {
		LinkedHashMap<String, String> out = new LinkedHashMap<>();
		for (String[] b : BOSSES) out.put(b[0], Tr.t(b[1]));
		for (Bosses.Def d : Bosses.DEFS.values()) out.put(d.id, d.name());
		return out;
	}

	/** o chefe em si, para o desenho na lista */
	public static Mob face(String id) {
		switch (id) {
			case "goo":      return create(Goo.class.getName());
			case "tengu":    return create(Tengu.class.getName());
			case "dm300":    return create(DM300.class.getName());
			case "rei":      return create(DwarfKing.class.getName());
			case "yog":      return create(YogDzewa.class.getName());
			case "guardiao": return create(Guardian.class.getName());
		}
		return create(Bosses.def(id).cls.getName());
	}

	/** quem foi posto na sala desde a última limpeza, para repetir a luta */
	private static final ArrayList<String> team = new ArrayList<>();

	public static void add(String kind, int count) {
		if (foes() == 0) clearMeter();
		for (int i = 0; i < count; i++) if (put(kind)) team.add(kind);
	}

	public static boolean put(String kind) {
		Mob m = create(kind);
		if (m == null) return false;
		int cell = spot(m);
		if (cell < 0) return false;
		if (m.alignment != Char.Alignment.ALLY) m.alignment = Char.Alignment.ENEMY;
		m.pos = cell;
		m.state = state().still ? m.PASSIVE : m.HUNTING;
		GameScene.add(m);
		Dungeon.level.occupyCell(m);
		if (!state().still) m.aggro(Dungeon.hero);
		return true;
	}

	/** casa livre à vista do herói, nem colada nele nem longe demais */
	private static int spot(Mob m) {
		Level l = Dungeon.level;
		boolean large = Char.hasProp(m, Char.Property.LARGE), fish = m instanceof com.qsr.customspd.actors.mobs.Piranha;
		ArrayList<Integer> near = new ArrayList<>(), any = new ArrayList<>();
		for (int c = 0; c < l.length(); c++) {
			if (!l.passable[c] || l.avoid[c] || Actor.findChar(c) != null || large && !l.openSpace[c] || fish && !l.water[c]) continue;
			int d = l.distance(c, Dungeon.hero.pos);
			if (d < 3) continue;
			any.add(c);
			if (d >= 4 && d <= 8 && l.heroFOV[c]) near.add(c);
		}
		return !near.isEmpty() ? Random.element(near) : !any.isEmpty() ? Random.element(any) : -1;
	}

	public static int foes() {
		int n = 0;
		if (Dungeon.level != null) for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && !(m instanceof Props.Prop)) n++;
		}
		return n;
	}

	public static boolean canRepeat() {
		return arena() != null || !team.isEmpty();
	}

	public static void repeat() {
		heal();
		reload(true);
	}

	// ---------------- a luta ----------------

	/** o andar acabou de ser montado: falta pôr os inimigos ou abrir a arena */
	private static boolean pending = false;
	/** o herói caiu e a janela do resultado está aberta: nada mais o machuca */
	private static boolean over = false;

	public static boolean over() {
		return over && on();
	}

	/** a cada quadro (SimHud) */
	static void tick() {
		if (!pending || !on() || Dungeon.hero == null || !Dungeon.hero.ready || Dungeon.level == null) return;
		pending = false;
		String a = arena();
		if (a == null) {
			for (String kind : team) put(kind);
		} else if (a.equals("guardiao")) {
			Grove.wakeGuardian();
		} else if (Dungeon.level instanceof BossFloor) {
			((BossFloor) Dungeon.level).enterArena(false);
		} else {
			GLog.w(Tr.t("Find the boss on this floor to start the fight."));
		}
	}

	private static int dealt, taken, best, hits;
	private static float began = -1;

	private static float now() {
		return Statistics.duration + Actor.now();
	}

	public static void clearMeter() {
		dealt = taken = best = hits = 0;
		began = -1;
	}

	/** Char.damage, logo depois de tirar a vida */
	public static void onDamage(Char target, int dmg) {
		if (!on() || dmg <= 0) return;
		if (target == Dungeon.hero) {
			taken += dmg;
		} else if (target.alignment == Char.Alignment.ENEMY) {
			dealt += dmg;
			hits++;
			best = Math.max(best, dmg);
			if (target.HP <= 0 && state().undying) target.HP = target.HT;
		} else {
			return;
		}
		if (began < 0) began = now();
	}

	private static int turns() {
		return began < 0 ? 0 : Math.max(1, Math.round(now() - began) + 1);
	}

	/** o contador da tela */
	static String meter() {
		if (began < 0) return "";
		return Tr.t("Damage dealt: %d", dealt) + "\n" + Tr.t("Biggest hit: %d", best) + "\n" + Tr.t("Damage taken: %d", taken) + "\n" + Tr.t("Turns: %d", turns());
	}

	public static String summary() {
		int t = Math.max(1, turns());
		return Tr.t("%1$d turns, %2$d damage dealt (%3$s per turn, biggest hit %4$d) and %5$d taken.", t, dealt, Tr.num(dealt / (float) t, 1), best, taken);
	}

	/** Hero.die: na sala ninguém morre de verdade; a vida volta e o resultado aparece */
	public static boolean onDeath(Hero hero) {
		if (!on()) return false;
		hero.HP = hero.HT;
		if (over) return true;
		over = true;
		hero.interrupt();
		final String text = summary();
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(Tr.t("The hero fell"), text, Tr.t("Repeat the fight"), Tr.t("Clear the room"), Tr.t("Keep fighting with full health")) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) repeat();
						else if (index == 1) setArena(null);
					}
					@Override
					public void hide() {
						super.hide();
						over = false;
						heal();
					}
				});
			}
		});
		return true;
	}

	/** força de chefe na conta do Scaling */
	public static boolean bossFight() {
		return arena() != null;
	}
}
