package com.qsr.customspd.james.boss;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Challenges;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.KingsCrown;
import com.qsr.customspd.items.TengusMask;
import com.qsr.customspd.james.Ending;
import com.qsr.customspd.james.Merchant;
import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.MiniBoss;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.modding.LevelScheme;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/** Quem é chefe onde: sorteio por partida, arenas, missões e recompensas. */
public class Bosses {

	public static final int REGION = 0, ARENA = 1, QUEST = 2;

	public static class Def {
		public final String id;
		/** nome em inglês; para mostrar, name() */
		private final String english;
		public final int tileset, category;
		public final boolean locked;
		public final Class<? extends BossMob> cls;

		Def(String id, String name, int tileset, int category, boolean locked, Class<? extends BossMob> cls) {
			this.id = id;
			this.english = name;
			this.tileset = tileset;
			this.category = category;
			this.locked = locked;
			this.cls = cls;
		}

		public String name() {
			return Tr.t(english);
		}
	}

	public static final LinkedHashMap<String, Def> DEFS = new LinkedHashMap<>();

	static void def(String id, String name, int tileset, int category, boolean locked, Class<? extends BossMob> cls) {
		DEFS.put(id, new Def(id, name, tileset, category, locked, cls));
	}

	static {
		def("lagarto", Tr.n("Lizard King"), 0, REGION, false, BossKinds.LizardKing.class);
		def("mimico", Tr.n("Shadow Mimic"), 1, REGION, true, BossKinds.ShadowMimic.class);
		def("dragaoprof", Tr.n("Dragon of the Depths"), 2, REGION, false, BossKinds.DeepWyrm.class);
		def("maquina", Tr.n("War Machine"), 3, REGION, true, BossKinds.WarMachine.class);
		def("trevas", Tr.n("Lord of Darkness"), 4, ARENA, false, BossKinds.DarkLord.class);
		def("dragaov", Tr.n("Red Dragon"), 2, ARENA, false, BossKinds.RedDragon.class);
		def("diamante", Tr.n("Diamond King"), 3, ARENA, true, BossKinds.DiamondKing.class);
		def("fornalha", Tr.n("Furnace Demon"), 1, ARENA, true, BossKinds.FurnaceDemon.class);
		def("demonio", Tr.n("Demon Lord"), 4, ARENA, false, BossKinds.DemonLord.class);
		def("elemental", Tr.n("Fire Elemental"), 4, ARENA, true, BossKinds.FireElemental.class);
		def("troll", Tr.n("Troll Knight"), 0, ARENA, false, BossKinds.TrollKnight.class);
		def("bruxa", Tr.n("Fire Witch"), 1, ARENA, false, BossKinds.FireWitch.class);
		def("aranha", Tr.n("Spider Queen"), 0, ARENA, false, BossKinds.SpiderQueen.class);
		def("rasgador", Tr.n("Ancestral Ripper"), 4, ARENA, false, BossKinds.Rasgador.class);
		def("olho", Tr.n("Eye of the Void"), 4, ARENA, false, BossKinds.VoidEye.class);
		def("prototipo", Tr.n("DM-X Prototype"), 4, ARENA, false, BossKinds.Prototype.class);
		def("ratazana", Tr.n("Rat Beast"), 0, QUEST, false, BossKinds.RatBeast.class);
		def("lich", "Lich", 1, QUEST, true, BossKinds.Lich.class);
		def("golem", Tr.n("Black Rock Golem"), 2, QUEST, false, BossKinds.BedrockGolem.class);
		def("general", Tr.n("Dwarf General"), 3, QUEST, true, BossKinds.DwarfGeneral.class);
		def("sombrio", Tr.n("Dark Knight"), 4, QUEST, false, BossKinds.DreadKnight.class);
	}

	/**
	 * Mini chefe de cada mini região (Regions.MINI), que combina com o tema dela; a última mini região de cada
	 * região termina no chefe da região, então fica de fora.
	 */
	public static final String[][] MINI_BOSS = {
			{"ratazana", "aranha", "lagarto", "troll"},
			{"sombrio", "lich", "demonio", "trevas"},
			{"golem", "diamante", "general", "dragaov"},
			{"maquina", "bruxa", "elemental", "mimico"},
			{"fornalha", "rasgador", "olho", "prototipo", "dragaoprof"}};

	public static final String[] REGION_ALT = {"lagarto", "mimico", "dragaoprof", "maquina"};
	public static final String[] ARENA_KINDS = {"dragaov", "diamante", "fornalha", "demonio", "elemental", "troll", "bruxa", "trevas", "aranha", "rasgador", "olho", "prototipo"};
	public static final String[] QUEST_KINDS = {"ratazana", "lich", "golem", "general", "sombrio"};
	public static final String[] QUEST_LEVELS = {"missao1", "missao2", "missao3", "missao4", "missao5"};
	/** vida do chefe original de cada região (na 5ª, 800: o Yog luta junto dos punhos) */
	private static final int[] REGION_HP = {100, 200, 300, 300, 800};
	private static final float QUEST_PART = 0.8f, ARENA_PART = 0.6f;

	/** vida do chefe novo: parte da vida do chefe da região */
	public static int bossHP(int region, int category) {
		float hp = REGION_HP[region] * (category == QUEST ? QUEST_PART : category == ARENA ? ARENA_PART : 1f);
		if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) hp *= 1.25f;
		return Math.round(hp * timelineMul());
	}

	public static Def def(String id) {
		return DEFS.get(id);
	}

	static int timeline() {
		if (Dungeon.hero == null) return 1;
		Ending.State s = Dungeon.hero.buff(Ending.State.class);
		return s == null ? 1 : s.timeline;
	}

	static long mix(long a, long b) {
		long x = (a * 0x9E3779B97F4A7C15L) ^ (b * 0xC2B2AE3D27D4EB4FL);
		x ^= x >>> 31;
		x *= 0xBF58476D1CE4E5B9L;
		return (x ^ (x >>> 29)) & Long.MAX_VALUE;
	}

	// ---------- plano da partida ----------

	private static long planKey = Long.MIN_VALUE;
	private static HashMap<String, Integer> arenaIndex = new HashMap<>();
	private static HashMap<String, String> themeKind = new HashMap<>();
	private static String[] questFloor = new String[5];

	static boolean common(String name) {
		return Floors.common(name);
	}

	/** andares que já têm outra coisa importante (lojas, missões, alquimia, mercador) */
	static boolean busy(String name) {
		LevelScheme s = Dungeon.layout.getDungeon().get(name);
		if (s == null || s.getShop()) return true;
		if (Dungeon.layout.getGhostSpawnLevels().contains(name) || Dungeon.layout.getWandmakerSpawnLevels().contains(name)
				|| Dungeon.layout.getBlacksmithSpawnLevels().contains(name) || Dungeon.layout.getImpSpawnLevels().contains(name)
				|| name.equals(Dungeon.layout.getRatKingLevel())) return true;
		if (Dungeon.labFloor(name)) return true;
		return Merchant.here(name);
	}

	static synchronized void plan() {
		long key = Dungeon.seed * 31 + timeline();
		if (key == planKey) return;
		planKey = key;
		arenaIndex = new HashMap<>();
		questFloor = new String[5];
		java.util.List<String> path = Floors.path();
		ArrayList<Integer> bosses = new ArrayList<>();
		for (int i = 0; i < path.size(); i++) if (Dungeon.layout.getDungeon().get(path.get(i)).getBoss()) bosses.add(i + 1);
		int k = 0;
		themeKind = new HashMap<>();
		if (com.qsr.customspd.james.Regions.fits()) {
			//um mini chefe no último andar de cada mini região (ou um antes, se o último já tem outra coisa)
			int[][] first = com.qsr.customspd.james.Regions.FIRST;
			for (int r = 0; r < first.length; r++) {
				for (int i = 0; i + 1 < first[r].length && i < MINI_BOSS[r].length; i++) {
					for (int back = 1; back <= 3; back++) {
						int n = first[r][i + 1] - back;
						if (n < first[r][i] || n > path.size()) break;
						String name = path.get(n - 1);
						if (!common(name) || busy(name)) continue;
						arenaIndex.put(name, k++);
						themeKind.put(name, MINI_BOSS[r][i]);
						break;
					}
				}
			}
		}
		for (int t = 5; t <= path.size() && themeKind.isEmpty(); t += 5) {
			boolean nearBoss = false;
			for (int b : bosses) if (Math.abs(b - t) <= 2) nearBoss = true;
			if (nearBoss) continue;
			for (int m = t; m < t + 5 && m <= path.size(); m++) {
				String name = path.get(m - 1);
				boolean bad = !common(name) || busy(name);
				for (int b : bosses) if (Math.abs(b - m) <= 1) bad = true;
				if (bad) continue;
				arenaIndex.put(name, k++);
				break;
			}
		}
		for (int r = 0; r < 5; r++) {
			ArrayList<String> cand = new ArrayList<>();
			for (int i = 2; i < path.size(); i++) {
				String name = path.get(i);
				if (!common(name) || busy(name) || arenaIndex.containsKey(name)) continue;
				if ((Dungeon.layout.getDungeon().get(name).getDepth() - 1) / 5 != r) continue;
				cand.add(name);
			}
			if (!cand.isEmpty()) questFloor[r] = cand.get((int) (mix(Dungeon.seed + timeline(), 100 + r) % cand.size()));
		}
	}

	public static int arenaIndex(String name) {
		if (Dungeon.layout == null || name == null) return -1;
		plan();
		Integer i = arenaIndex.get(name);
		return i == null ? -1 : i;
	}

	/** chefes que se repetiam: na segunda mini região eles vagam pelos andares como inimigos fortes (região, mini região, tipo) */
	public static final String[][] WANDERERS = {{"4", "1", "demonio"}, {"4", "2", "trevas"}, {"4", "3", "maquina"}};

	/** tipo do chefe errante da mini região do andar (null: nenhum) */
	public static String wanderer(String name) {
		if (!com.qsr.customspd.james.Regions.fits()) return null;
		int n = com.qsr.customspd.james.Floors.number(name);
		int[][] first = com.qsr.customspd.james.Regions.FIRST;
		for (String[] w : WANDERERS) {
			int r = Integer.parseInt(w[0]), i = Integer.parseInt(w[1]);
			int end = i + 1 < first[r].length ? first[r][i + 1] : com.qsr.customspd.james.Regions.BOSS[r];
			if (n >= first[r][i] && n < end) return w[2];
		}
		return null;
	}

	/** mini chefe por tema do andar (null: não é arena de mini região) */
	public static String themeKind(String name) {
		if (Dungeon.layout == null || name == null) return null;
		plan();
		return themeKind.get(name);
	}

	public static boolean arenaFloor(String name) {
		return arenaIndex(name) >= 0;
	}

	static String arenaKind(int k) {
		String[] order = ARENA_KINDS.clone();
		java.util.Random r = new java.util.Random(mix(Dungeon.seed, 7 + timeline()));
		for (int i = order.length - 1; i > 0; i--) {
			int j = r.nextInt(i + 1);
			String t = order[i];
			order[i] = order[j];
			order[j] = t;
		}
		return order[k % order.length];
	}

	/** o chefe da região é o original ou o novo, sorteado por partida; o último é sempre o Yog */
	public static boolean regionAlt(int region) {
		return region < REGION_ALT.length && mix(Dungeon.seed + 13L * timeline(), region) % 2 == 1;
	}

	public static String questFloor(int region) {
		if (Dungeon.layout == null) return null;
		plan();
		return questFloor[region];
	}

	static float timelineMul() {
		return 1f + 0.25f * (timeline() - 1);
	}

	/** andar de chefe que substitui o andar do mapa (null: segue o normal) */
	public static Level levelFor(String name) {
		if (Dungeon.layout == null || name == null || !Dungeon.layout.getDungeon().containsKey(name)) return null;
		LevelScheme s = Dungeon.layout.getDungeon().get(name);
		if (s.getBoss() && s.getDepth() % 5 == 0 && s.getDepth() >= 5 && s.getDepth() <= 25) {
			int r = s.getDepth() / 5 - 1;
			if (!regionAlt(r)) return null;
			return new BossFloor(REGION_ALT[r], r, bossHP(r, REGION));
		}
		int k = arenaIndex(name);
		if (k >= 0) {
			int tier = Math.max(0, Math.min(4, (s.getDepth() - 1) / 5));
			String kind = themeKind.get(name);
			BossFloor f = new BossFloor(kind != null ? kind : arenaKind(k), tier, bossHP(tier, ARENA));
			if (kind != null) {
				f.theme(s.getLayout());
				//chefes que dependem da água: água de verdade, não a "lava" pintada de alguns cenários
				if (kind.equals("dragaov") || kind.equals("troll") || kind.equals("lagarto")) f.themeWater = null;
			}
			return f;
		}
		return null;
	}

	/** chefe das fases de missão (missao1..missao5) */
	public static int questRegion(String name) {
		for (int r = 0; r < 5; r++) if (QUEST_LEVELS[r].equals(name)) return r;
		return -1;
	}

	public static void setupQuestFloor(BossFloor f, String name) {
		int r = Math.max(0, questRegion(name));
		f.kind = QUEST_KINDS[r];
		f.tier = r;
		f.bossHP = bossHP(r, QUEST);
	}

	// ---------- missões: a porta secreta ----------

	public static class QuestState extends Buff {
		{ revivePersists = true; }
		public int done = 0, timeline = 1;
		public int[] door = {-1, -1, -1, -1, -1};
		public String[] origin = new String[5];
		@Override public boolean act() { spend(TICK); return true; }
		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("done", done);
			b.put("tl", timeline);
			b.put("door", door);
			for (int i = 0; i < 5; i++) if (origin[i] != null) b.put("origin" + i, origin[i]);
		}
		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			done = b.getInt("done");
			timeline = b.getInt("tl");
			if (b.contains("door")) door = b.getIntArray("door");
			for (int i = 0; i < 5; i++) origin[i] = b.contains("origin" + i) ? b.getString("origin" + i) : null;
		}
	}

	public static QuestState quests() {
		QuestState q = Buff.affect(Dungeon.hero, QuestState.class);
		if (q.timeline != timeline()) {
			q.timeline = timeline();
			q.done = 0;
			q.door = new int[]{-1, -1, -1, -1, -1};
			q.origin = new String[5];
		}
		return q;
	}

	static int regionOfQuestFloor(String name) {
		for (int r = 0; r < 5; r++) if (name != null && name.equals(questFloor(r))) return r;
		return -1;
	}

	/** depois de criar um andar comum: se for o da missão, esconde a porta secreta */
	public static void afterCreate(Level level) {
		if (Dungeon.hero == null || level instanceof BossFloor) return;
		int r = regionOfQuestFloor(Dungeon.levelName);
		if (r < 0) return;
		QuestState q = quests();
		if ((q.done & (1 << r)) != 0) return;
		java.util.Random rnd = new java.util.Random(mix(Dungeon.seed, Dungeon.levelName.hashCode()));
		int w = level.width();
		ArrayList<Integer> cand = new ArrayList<>();
		for (int c = w * 2; c < level.length() - w * 2; c++) {
			int x = c % w;
			if (x < 2 || x > w - 3 || level.map[c] != Terrain.WALL) continue;
			int open = 0, room = -1;
			for (int s : new int[]{-1, 1, -w, w}) {
				if (level.passable[c + s]) { open++; room = c + s; }
			}
			if (open != 1) continue;
			int t = level.map[room];
			if (t != Terrain.EMPTY && t != Terrain.EMPTY_SP && t != Terrain.EMPTY_DECO) continue;
			if (level.heaps.get(room) != null) continue;
			cand.add(c);
		}
		if (cand.isEmpty()) return;
		int door = cand.get(rnd.nextInt(cand.size()));
		Level.set(door, Terrain.SECRET_DOOR, level);
		q.door[r] = door;
		q.origin[r] = Dungeon.levelName;
	}

	public static void onArrive(Level level) {
		if (Dungeon.hero == null || level instanceof BossFloor) return;
		int r = regionOfQuestFloor(Dungeon.levelName);
		if (r < 0) return;
		QuestState q = quests();
		if ((q.done & (1 << r)) != 0 || !Dungeon.levelName.equals(q.origin[r])) return;
		GLog.w(Tr.t("You hear something behind the wall..."));
	}

	/** o herói passou pela porta secreta da missão */
	public static void onStep(Level level, Char ch) {
		if (!(ch instanceof Hero) || level instanceof BossFloor || Dungeon.hero == null) return;
		int r = regionOfQuestFloor(Dungeon.levelName);
		if (r < 0) return;
		final QuestState q = quests();
		if ((q.done & (1 << r)) != 0 || q.door[r] != ch.pos || !Dungeon.levelName.equals(q.origin[r])) return;
		final int region = r;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(Tr.t("Secret door"), Tr.t("There is a boss in there: ") + DEFS.get(QUEST_KINDS[region]).name() + Tr.t(". The room only opens when it falls."),
						Tr.t("Enter"), Tr.t("Not now")) {
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						InterlevelScene.mode = InterlevelScene.Mode.RETURN;
						InterlevelScene.returnLevel = QUEST_LEVELS[region];
						InterlevelScene.returnPos = -1;
						Game.switchScene(InterlevelScene.class);
					}
				});
			}
		});
	}

	/** escadas: true se o andar de chefe tratou a escada */
	public static boolean blockTransition(LevelTransition t) {
		if (com.qsr.customspd.james.Sim.blockTransition(t)) return true;
		if (com.qsr.customspd.james.FakeAmulet.blocks(t)) return true;
		if (com.qsr.customspd.james.Grove.blockTransition(t)) return true;
		if (com.qsr.customspd.james.Trials.blockTransition(t)) return true;
		if (com.qsr.customspd.james.Mines.blockTransition(t)) return true;
		if (Dungeon.level instanceof com.qsr.customspd.levels.Sanctum) {
			GLog.w(Tr.t("There is no way out. The amulet's shadow has closed the way back."));
			return true;
		}
		if (!(Dungeon.level instanceof BossFloor)) return false;
		BossFloor f = (BossFloor) Dungeon.level;
		if (f.state != BossFloor.WON && t.type == LevelTransition.Type.REGULAR_EXIT) {
			GLog.w(Tr.t("Defeat this floor's boss to descend."));
			return true;
		}
		int r = questRegion(Dungeon.levelName);
		if (r >= 0 && t.type != LevelTransition.Type.REGULAR_EXIT) {
			QuestState q = quests();
			String back = q.origin[r] != null && Dungeon.layout.getDungeon().containsKey(q.origin[r]) ? q.origin[r] : Dungeon.layout.getStart();
			InterlevelScene.mode = InterlevelScene.Mode.RETURN;
			InterlevelScene.returnLevel = back;
			InterlevelScene.returnPos = back.equals(q.origin[r]) ? q.door[r] : -1;
			Game.switchScene(InterlevelScene.class);
			return true;
		}
		return false;
	}

	// ---------- recompensas ----------

	public static void reward(BossFloor f, int cell) {
		Def d = def(f.kind);
		if (d == null) return;
		switch (d.category) {
			case REGION: {
				int r = Math.max(0, Math.min(4, f.tier));
				if (r == 1) Dungeon.level.drop(new TengusMask(), cell).sprite.drop();
				if (r == 3) Dungeon.level.drop(new KingsCrown(), cell).sprite.drop();
				//todo chefe de região solta uma Runa de Afiar (James, 16/12)
				Dungeon.level.drop(new com.qsr.customspd.james.SharpenRune(), cell).sprite.drop();
				Statistics.bossScores[r] += 1000 * (r + 1);
				MiniBoss.bossLoot(cell, 2 + r / 2, 8);
				GLog.p(d.name() + Tr.t(" was defeated!"));
				break;
			}
			case ARENA:
				MiniBoss.bossLoot(cell, 1 + f.tier / 2, 5 + f.tier);
				GLog.p(d.name() + Tr.t(" was defeated! The stairs down have appeared."));
				break;
			default: {
				int r = Math.max(0, questRegion(Dungeon.levelName));
				QuestState q = quests();
				q.done |= 1 << r;
				MiniBoss.bossLoot(cell, 3, 10);
				GLog.p(Tr.t("Mission accomplished! ") + d.name() + Tr.t(" was defeated. Return by the stairs."));
				break;
			}
		}
	}
}
