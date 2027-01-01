package com.qsr.customspd.levels;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.mobs.DM100;
import com.qsr.customspd.actors.mobs.Mimic;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Gold;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.keys.IronKey;
import com.qsr.customspd.james.Hazards;
import com.qsr.customspd.james.boss.ArenaStuff;
import com.qsr.customspd.james.boss.BossKinds;
import com.qsr.customspd.james.boss.BossKindsHelper;
import com.qsr.customspd.james.boss.BossMob;
import com.qsr.customspd.james.boss.Bosses;
import com.qsr.customspd.james.boss.Maps;
import com.qsr.customspd.james.boss.Props;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.levels.painters.Painter;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.BossHealthBar;
import com.qsr.customspd.utils.BArray;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Andar de chefe: primeiro o caminho até a porta (com chaves, placas, etc.), depois o mapa troca
 * e fica só a arena do chefe. Quando ele cai, aparecem as escadas.
 */
public class BossFloor extends Level {

	public static final int APPROACH = 0, FIGHT = 1, WON = 2;
	private static final int SIZE = 32;

	public String kind;
	public int tier = 0, bossHP = 100;
	public int state = APPROACH;
	public int region = 0;
	/** cenário da mini região (mini chefe por tema); null: o cenário do chefe */
	public String themeTiles = null, themeWater = null;

	/** usa o piso e a parede do andar que a arena substitui */
	public void theme(String layout) {
		try {
			Level l = (Level) com.watabou.utils.Reflection.newInstance(com.watabou.utils.Reflection.forName("com.qsr.customspd.levels." + layout));
			if (l != null) { themeTiles = l.tilesTex(); themeWater = l.waterTex(); }
		} catch (Throwable e) {
			com.watabou.noosa.Game.reportException(e);
			themeTiles = themeWater = null;
		}
	}
	private int bossDoor = -1, heroStart = -1, exitSpot = -1;
	private int arenaLeft, arenaTop, arenaW, arenaH;
	private boolean dark = false;
	public ArrayList<Integer> cracks = new ArrayList<>();
	public ArrayList<Integer> burrows = new ArrayList<>();
	/** casas de água da arena (os lagos que as comportas secam) */
	public ArrayList<Integer> pool = new ArrayList<>();
	/** lugares marcados no mapa da arena ('n'): ninhos, cristais novos, estandarte novo */
	public ArrayList<Integer> spots = new ArrayList<>();

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	public BossFloor() {
	}

	public BossFloor(String kind, int tier, int hp) {
		this.kind = kind;
		this.tier = tier;
		this.bossHP = hp;
	}

	private void put(int cell, int terrain) {
		Level.set(cell, terrain, this);
		if (Game.scene() instanceof GameScene) GameScene.updateMap(cell);
	}

	private Bosses.Def def() {
		return Bosses.def(kind);
	}

	@Override
	public String tilesTex() {
		if (themeTiles != null) return themeTiles;
		switch (region) {
			case 0: return Assets.Environment.TILES_SEWERS;
			case 1: return Assets.Environment.TILES_PRISON;
			case 2: return Assets.Environment.TILES_CAVES;
			case 3: return Assets.Environment.TILES_CITY;
			default: return Assets.Environment.TILES_HALLS;
		}
	}

	@Override
	public String waterTex() {
		if (themeWater != null) return themeWater;
		switch (region) {
			case 0: return Asset.getAssetFilePath(GeneralAsset.WATER_SEWERS);
			case 1: return Asset.getAssetFilePath(GeneralAsset.WATER_PRISON);
			case 2: return Asset.getAssetFilePath(GeneralAsset.WATER_CAVES);
			case 3: return Asset.getAssetFilePath(GeneralAsset.WATER_CITY);
			default: return Asset.getAssetFilePath(GeneralAsset.WATER_HALLS);
		}
	}

	private static final String[] CALM = {Assets.Music.SEWERS_1, Assets.Music.PRISON_1, Assets.Music.CAVES_1, Assets.Music.CITY_1, Assets.Music.HALLS_1};
	private static final String[] FIGHTING = {Assets.Music.SEWERS_BOSS, Assets.Music.PRISON_BOSS, Assets.Music.CAVES_BOSS, Assets.Music.CITY_BOSS, Assets.Music.HALLS_BOSS};

	@Override
	public void playLevelMusic() {
		int r = Math.max(0, Math.min(4, themeTiles != null ? tier : region));
		Music.INSTANCE.play(state == FIGHT ? FIGHTING[r] : CALM[r], true);
	}

	public boolean lava() {
		return region == 4;
	}

	@Override
	protected boolean build() {
		if (kind == null) Bosses.setupQuestFloor(this, Dungeon.levelName);
		if (def() == null) kind = "troll";
		region = def().tileset;
		feeling = Feeling.NONE;
		viewDistance = 8;
		setSize(SIZE, SIZE);
		Painter.fill(this, 0, 0, SIZE, SIZE, Terrain.WALL);
		transitions.clear();
		paint(Maps.approach(kind), false, null);
		dark = kind.equals("trevas");
		if (dark) viewDistance = 3;
		return bossDoor >= 0 && getTransition(null) != null;
	}

	/** marca: c = caractere, cell = casa */
	private static class Spawn {
		final char c;
		final int cell;
		Spawn(char c, int cell) { this.c = c; this.cell = cell; }
	}

	/** pinta um mapa de texto centralizado; arena = true troca as letras de arena */
	private void paint(String[] rows, boolean arena, ArrayList<Spawn> spawns) {
		int h = rows.length, w = 0;
		for (String r : rows) w = Math.max(w, r.length());
		int ox = (SIZE - w) / 2, oy = (SIZE - h) / 2;
		if (arena) { arenaLeft = ox; arenaTop = oy; arenaW = w; arenaH = h; }
		ArrayList<Spawn> later = spawns != null ? spawns : new ArrayList<>();
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				char c = x < rows[y].length() ? rows[y].charAt(x) : ' ';
				int cell = (x + ox) + (y + oy) * SIZE;
				int t = Terrain.EMPTY;
				switch (c) {
					case '#': case ' ': t = Terrain.WALL; break;
					case '~': t = Terrain.WATER; break;
					case '=': t = Terrain.EMPTY_SP; break;
					case ',': t = Terrain.EMPTY_DECO; break;
					case '|': t = Terrain.STATUE; break;
					case 'Z': t = Terrain.SIGN; break;
					case 'd': t = Terrain.DOOR; break;
					case 'h': t = Terrain.HIGH_GRASS; break;
					case 'Y': t = Terrain.BOOKSHELF; break;
					case 'n': t = Terrain.EMPTY_SP; if (arena) spots.add(cell); break;
					case 'O': t = Terrain.EMPTY_WELL; if (arena) burrows.add(cell); break;
					case 'F': t = Terrain.EMBERS; later.add(new Spawn(c, cell)); break;
					case 'R': t = Terrain.EMPTY_DECO; later.add(new Spawn(c, cell)); break;
					case 'E':
						t = Terrain.ENTRANCE;
						transitions.add(new LevelTransition(this, cell, LevelTransition.Type.REGULAR_ENTRANCE, 0));
						break;
					case 'B':
						bossDoor = cell;
						t = def().locked ? Terrain.LOCKED_DOOR : Terrain.DOOR;
						break;
					case 'H': heroStart = cell; break;
					case 'x': exitSpot = cell; break;
					case '.': break;
					default: later.add(new Spawn(c, cell)); break;
				}
				map[cell] = t;
			}
		}
		if (spawns == null) for (Spawn s : later) place(s, false);
	}

	private void addMob(Mob m, int cell, boolean live) {
		m.pos = cell;
		if (live) GameScene.add(m);
		else mobs.add(m);
	}

	private void place(Spawn s, boolean live) {
		int cell = s.cell;
		switch (s.c) {
			case 'k': {
				IronKey key = new IronKey(Dungeon.levelName);
				if (kind.equals("mimico")) chest(cell, key, Heap.Type.CHEST);
				else if (kind.equals("lich")) chest(cell, key, Heap.Type.TOMB);
				else drop(key, cell);
				break;
			}
			case 'g': drop(new ArenaStuff.Gear(), cell); break;
			case 'I': drop(new ArenaStuff.Bait().quantity(2), cell); break;
			case 'C': case 'c': chest(cell, new Gold(10 + tier * 15), Heap.Type.CHEST); break;
			case 'T': chest(cell, Generator.random(), Heap.Type.TOMB); break;
			case 'M': {
				Mimic m = Mimic.spawnAt(cell, new Gold(20 + tier * 20));
				addMob(m, cell, live);
				break;
			}
			case 'm': addMob(new ArenaStuff.KeyKeeper(), cell, live); break;
			case 't': addMob(new DM100(), cell, live); break;
			case 'v': Blob.seed(cell, 1, Hazards.FireVent.class, this); break;
			case 'R':
				if (state == APPROACH && !live) Blob.seed(cell, 1, Hazards.CaveIn.class, this);
				else addCrack(cell);
				break;
			case 'F': addFirePit(cell); break;
			case 'p': addMob(new Props.Plate(), cell, live); break;
			case 'A': addMob(new Props.Altar(), cell, live); break;
			case 'L': addMob(new Props.Lever(), cell, live); break;
			case 'W': addMob(new Props.Socket(), cell, live); break;
			case 'V': addMob(new Props.Valve(), cell, live); break;
			case 'N': addMob(new Props.Furnace(), cell, live); break;
			case 'b': addMob(new Props.Brazier(), cell, live); break;
			case 'P': addMob(new Props.Portal(), cell, live); break;
			case 'Q': addMob(new Props.Circle(), cell, live); break;
			case 'K': {
				Props.Crystal c = new Props.Crystal();
				c.HP = c.HT = 10 + tier * 10;
				addMob(c, cell, live);
				break;
			}
			case 'S': {
				Props.Banner b = new Props.Banner();
				b.HP = b.HT = 30 + tier * 25;
				addMob(b, cell, live);
				break;
			}
			case 's': addMob(BossKindsHelper.soldier(), cell, live); break;
			case 'o': {
				com.qsr.customspd.james.boss.Props.Cocoon o = new com.qsr.customspd.james.boss.Props.Cocoon();
				o.tier = tier;
				o.HP = o.HT = 6 + tier * 10;
				addMob(o, cell, live);
				break;
			}
			case 'U': {
				Props.Urn u = new Props.Urn();
				u.HP = u.HT = 25 + tier * 20;
				addMob(u, cell, live);
				break;
			}
			default: break;
		}
	}

	private void chest(int cell, Item item, Heap.Type type) {
		Heap h = drop(item, cell);
		h.type = type;
	}

	@Override
	protected void createMobs() {
		super.createMobs();
		int n = 4 + tier / 2;
		for (int i = 0; i < n; i++) {
			Mob m = createMob();
			for (int t = 0; t < 200; t++) {
				int c = Random.Int(length());
				if (passable[c] && !solid[c] && map[c] != Terrain.ENTRANCE && Actor.findChar(c) == null && findMob(c) == null
						&& distance(c, entrance()) >= 6 && distance(c, bossDoor) >= 2 && (!water[c] || !lava())) {
					m.pos = c;
					mobs.add(m);
					break;
				}
			}
		}
		if (lava()) {
			for (int c = 0; c < length(); c++) if (map[c] == Terrain.WATER) Blob.seed(c, 1, ArenaStuff.Lava.class, this);
		}
	}

	@Override
	protected void createItems() {
	}

	@Override
	public int randomRespawnCell(Char ch) {
		for (int t = 0; t < 300; t++) {
			int c = Random.Int(length());
			if (passable[c] && !solid[c] && Actor.findChar(c) == null && (state == APPROACH || inArena(c))) return c;
		}
		return -1;
	}

	/** durante a luta não há escada nenhuma: quem saiu sem vencer volta para onde a luta começou, ou logo ao lado */
	@Override
	public int entrance() {
		if (state != FIGHT || heroStart < 0 || getTransition(null) != null) return super.entrance();
		if (standable(heroStart)) return heroStart;
		for (int s : PathFinder.NEIGHBOURS8) if (standable(heroStart + s)) return heroStart + s;
		return heroStart;
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	public boolean inArena(int cell) {
		if (state == APPROACH) return true;
		int x = cell % SIZE, y = cell / SIZE;
		return x >= arenaLeft && y >= arenaTop && x < arenaLeft + arenaW && y < arenaTop + arenaH;
	}

	/** dentro da arena, longe da borda (paredes de fora não quebram) */
	public boolean inArenaInterior(int cell) {
		int x = cell % SIZE, y = cell / SIZE;
		return state != APPROACH && x > arenaLeft && y > arenaTop && x < arenaLeft + arenaW - 1 && y < arenaTop + arenaH - 1;
	}

	// ---------- passos do herói ----------

	@Override
	public void occupyCell(Char ch) {
		super.occupyCell(ch);
		if (ch != Dungeon.hero || state != APPROACH || ch.pos != bossDoor) return;
		if (kind.equals("troll")) {
			final int toll = 60 + tier * 80;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndOptions(Tr.t("Troll's Bridge"), Tr.t("The Troll Knight demands a toll: ") + toll + Tr.t(" gold to pass without a fight. If you don't pay, there is no prize... but there is no fight either."),
							Tr.t("Fight"), Dungeon.gold >= toll ? Tr.t("Pay ") + toll : Tr.t("Not enough gold##sem")) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) enterArena(false);
							else if (index == 1 && Dungeon.gold >= toll) {
								Dungeon.gold -= toll;
								enterArena(true);
							}
						}
					});
				}
			});
			return;
		}
		enterArena(false);
	}

	/** a porta que começa a luta; -1 depois que ela começou (o jogador de testes procura por aqui) */
	public int door() {
		return state == APPROACH ? bossDoor : -1;
	}

	/** troca o mapa: some o caminho, fica a arena */
	public void enterArena(boolean peaceful) {
		if (state != APPROACH) return;
		state = FIGHT;
		com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
		ArrayList<Item> left = new ArrayList<>();
		for (Heap h : heaps.valueList().toArray(new Heap[0])) {
			if (h.type == Heap.Type.HEAP) left.addAll(h.items);
			h.destroy();
		}
		ArrayList<Mob> allies = new ArrayList<>();
		for (Mob m : mobs.toArray(new Mob[0])) {
			if (m.alignment == Char.Alignment.ALLY) { allies.add(m); continue; }
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (Blob b : blobs.values()) b.fullyClear();
		transitions.clear();
		dark = false;
		viewDistance = 8;
		cracks.clear();
		burrows.clear();
		spots.clear();
		//enfeites de chão/parede do mapa anterior (gelo, entulho) não valem na arena nova
		if (customTiles != null) customTiles.clear();
		if (customWalls != null) customWalls.clear();
		Painter.fill(this, 0, 0, SIZE, SIZE, Terrain.WALL);
		String[] rows = Maps.ARENA.get(kind);
		ArrayList<Spawn> spawns = new ArrayList<>();
		paint(rows, true, spawns);
		pool.clear();
		for (int c = 0; c < length(); c++) if (map[c] == Terrain.WATER) pool.add(c);
		//a urna fica num dos lugares marcados
		ArrayList<Spawn> urns = new ArrayList<>();
		for (Spawn s : spawns) if (s.c == 'u') { urns.add(s); spots.add(s.cell); }
		if (!urns.isEmpty()) spawns.add(new Spawn('U', Random.element(urns).cell));

		buildFlagMaps();
		cleanWalls();
		BArray.setFalse(visited);
		BArray.setFalse(mapped);
		addVisuals();
		GameScene.resetMap();

		hero.interrupt();
		hero.pos = heroStart;
		if (hero.sprite != null) {
			hero.sprite.interruptMotion();
			hero.sprite.place(heroStart);
		}
		for (Mob a : allies) {
			int c = -1;
			for (int s : PathFinder.NEIGHBOURS8) if (passable[heroStart + s] && Actor.findChar(heroStart + s) == null) { c = heroStart + s; break; }
			if (c < 0) { a.destroy(); if (a.sprite != null) a.sprite.killAndErase(); continue; }
			a.pos = c;
			if (a.sprite != null) a.sprite.place(c);
		}
		for (Spawn s : spawns) place(s, true);
		if (lava()) for (int c = 0; c < length(); c++) if (map[c] == Terrain.WATER) GameScene.add(Blob.seed(c, 1, ArenaStuff.Lava.class));
		for (Item i : left) drop(i, heroStart).sprite.drop();

		int bossCell = -1;
		for (Spawn s : spawns) if (s.c == 'X') bossCell = s.cell;
		if (peaceful) {
			GLog.p(Tr.t("You paid the toll. The Troll Knight lets you through."));
			win(heroStart, false);
		} else {
			BossMob boss = makeBoss();
			boss.pos = bossCell;
			GameScene.add(boss);
			boss.notice();
			GameScene.flash(0x80FFFFFF);
			Sample.INSTANCE.play(Assets.Sounds.BOSS);
			GLog.n(Tr.t("The door closes behind you! ") + def().name() + "!");
			GLog.w(boss.hint());
			final String hint = boss.hint();
			final String title = def().name();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new com.qsr.customspd.windows.WndMessage(title + "\n\n" + hint));
				}
			});
		}
		Dungeon.observe();
		GameScene.updateFog();
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				playLevelMusic();
			}
		});
	}

	public BossMob makeBoss() {
		BossMob boss;
		try {
			boss = com.watabou.utils.Reflection.newInstance(def().cls);
		} catch (Exception e) {
			com.watabou.noosa.Game.reportException(e);
			boss = new BossKinds.TrollKnight();
		}
		boss.setup(tier, bossHP);
		return boss;
	}

	// ---------- fim da luta ----------

	public void onBossDeath(BossMob boss) {
		if (state != FIGHT) return;
		for (Mob m : mobs) if (m instanceof BossMob && m.isAlive() && m != boss) return;
		win(boss.pos, true);
	}

	private void win(int lootCell, boolean reward) {
		state = WON;
		BossHealthBar.bleed(false);
		int up = heroStart;
		if (Actor.findChar(up) != null) {
			for (int s : PathFinder.NEIGHBOURS8) if (passable[up + s] && Actor.findChar(up + s) == null) { up = up + s; break; }
		}
		put(up, Terrain.ENTRANCE);
		transitions.add(new LevelTransition(this, up, LevelTransition.Type.REGULAR_ENTRANCE, 0));
		boolean quest = Bosses.questRegion(Dungeon.levelName) >= 0;
		if (!quest && exitSpot >= 0) {
			int down = exitSpot;
			if (Actor.findChar(down) != null || down == up || !passable[down]) {
				for (int s2 : PathFinder.NEIGHBOURS8) if (passable[exitSpot + s2] && Actor.findChar(exitSpot + s2) == null && exitSpot + s2 != up) { down = exitSpot + s2; break; }
			}
			put(down, Terrain.EXIT);
			transitions.add(new LevelTransition(this, down, LevelTransition.Type.REGULAR_EXIT, 0));
			GameScene.updateMap(down);
		}
		GameScene.updateMap(up);
		//inimigos que sobraram fogem
		for (Mob m : mobs.toArray(new Mob[0])) {
			if (m instanceof Props.Prop || m.alignment != Char.Alignment.ENEMY) continue;
			m.die(null);
		}
		if (reward) Bosses.reward(this, lootCell >= 0 ? lootCell : heroStart);
		//mini chefe: portal de volta para a vila (James, 31/12); os chefes de região têm o deles (Towns.onDeath)
		if (Bosses.arenaFloor(Dungeon.levelName)) com.qsr.customspd.james.Towns.openHome(this);
		Dungeon.observe();
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				playLevelMusic();
			}
		});
	}

	// ---------- objetos da arena ----------

	public ArrayList<Props.Prop> props(Class<? extends Props.Prop> type) {
		ArrayList<Props.Prop> out = new ArrayList<>();
		for (Mob m : mobs) if (type.isInstance(m) && m.isAlive()) out.add((Props.Prop) m);
		return out;
	}

	/** seca casas de água (viram chão) */
	public void dryCells(ArrayList<Integer> cells) {
		for (int c : cells) {
			if (map[c] != Terrain.WATER) continue;
			put(c, Terrain.EMPTY_DECO);
			if (heroFOV[c] && Random.Int(3) == 0) CellEmitter.get(c).burst(Speck.factory(Speck.STEAM), 3);
		}
		Dungeon.observe();
	}

	/** casa do meio da arena */
	/** retângulo da arena: x, y, largura, altura (em casas) */
	public int[] arenaRect() {
		return new int[]{arenaLeft, arenaTop, arenaW, arenaH};
	}

	public int arenaCenter() {
		return (arenaLeft + arenaW / 2) + (arenaTop + arenaH / 2) * SIZE;
	}

	/** põe um objeto novo na arena durante a luta */
	public void addProp(Mob m, int cell) {
		addMob(m, cell, true);
	}

	/** quadrante da arena (0..3), -1 nas linhas do meio */
	public int quadrant(int cell) {
		if (cell < 0) return -1;
		int x = cell % SIZE - arenaLeft, y = cell / SIZE - arenaTop;
		int cx = arenaW / 2, cy = arenaH / 2;
		if (x == cx || y == cy) return -1;
		return (x < cx ? 0 : 1) + (y < cy ? 0 : 2);
	}

	public ArrayList<Integer> poolOf(int q) {
		ArrayList<Integer> out = new ArrayList<>();
		for (int c : pool) if (quadrant(c) == q) out.add(c);
		return out;
	}

	/** o lago do quadrante está seco */
	public boolean dry(int q) {
		if (q < 0) return false;
		ArrayList<Integer> p = poolOf(q);
		if (p.isEmpty()) return false;
		for (int c : p) if (map[c] == Terrain.WATER) return false;
		return true;
	}

	public int anyDry() {
		ArrayList<Integer> d = new ArrayList<>();
		for (int q = 0; q < 4; q++) if (dry(q)) d.add(q);
		return d.isEmpty() ? -1 : Random.element(d);
	}

	/** a comporta abre: o lago do quadrante seca */
	public void drain(int q) {
		for (int c : poolOf(q)) {
			put(c, Terrain.EMPTY_DECO);
			if (heroFOV[c] && Random.Int(3) == 0) CellEmitter.get(c).burst(Speck.factory(Speck.STEAM), 2);
		}
		Sample.INSTANCE.play(Assets.Sounds.WATER);
		GLog.p(Tr.t("The sluice opens and the lake in this corner drains!"));
	}

	/** o lago do quadrante enche de novo (a alavanca dele volta) */
	public void flood(int q) {
		if (q < 0) return;
		for (int c : poolOf(q)) put(c, Terrain.WATER);
		for (Props.Prop p : props(Props.Lever.class)) if (quadrant(p.pos) == q && p.on) ((Props.Lever) p).close();
		Sample.INSTANCE.play(Assets.Sounds.WATER);
		GLog.w(Tr.t("Water starts filling one of the lakes again."));
	}

	public void onValve(Props.Prop valve) {
		Props.Furnace best = null;
		for (Props.Prop p : props(Props.Furnace.class)) {
			if (!p.on) continue;
			//a válvula apaga a fornalha mais longe dela (do outro lado da fundição)
			if (best == null || distance(p.pos, valve.pos) > distance(best.pos, valve.pos)) best = (Props.Furnace) p;
		}
		if (best != null) {
			BossKindsHelper.furnaceOff(best);
			GLog.p(Tr.t("A furnace on the other side has gone out! It relights in 20 turns."));
		}
	}

	public void onPlate() {
		for (Props.Prop p : props(Props.Plate.class)) if (!p.on) {
			GLog.i(Tr.t("The plate glows. There are others left."));
			return;
		}
		if (bossDoor >= 0 && map[bossDoor] == Terrain.LOCKED_DOOR) {
			put(bossDoor, Terrain.DOOR);
			GameScene.updateMap(bossDoor);
		}
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		GLog.p(Tr.t("The three plates glow: the vault has opened!"));
	}

	public void onAltar() {
		dark = false;
		viewDistance = 8;
		Dungeon.observe();
		GameScene.updateFog();
		GLog.p(Tr.t("The altar flame lights up the cathedral!"));
	}

	public void onBanner() {
		BossKindsHelper.scare();
	}

	/** lava sobe: o chão ao lado da lava vira lava */
	public void raiseLava() {
		ArrayList<Integer> add = new ArrayList<>();
		for (int c = 0; c < length(); c++) {
			if (map[c] != Terrain.EMPTY || !inArena(c) || Actor.findChar(c) != null) continue;
			for (int s : PathFinder.NEIGHBOURS4) if (map[c + s] == Terrain.WATER || (map[c + s] == Terrain.WALL && !inArenaInterior(c + s))) { add.add(c); break; }
		}
		if (add.isEmpty()) return;
		for (int c : add) {
			if (Random.Int(2) == 0) continue;
			put(c, Terrain.WATER);
			GameScene.add(Blob.seed(c, 1, ArenaStuff.Lava.class));
		}
		GameScene.updateMap();
		GLog.w(lava() ? Tr.t("The lava rises!") : Tr.t("The water rises!"));
	}

	public void addFirePit(int cell) {
		put(cell, Terrain.EMBERS);
		Blob b = Blob.seed(cell, 1, ArenaStuff.FirePit.class, this);
		if (Game.scene() instanceof GameScene && Dungeon.level == this) GameScene.add(b);
	}

	public void addCrack(int cell) {
		if (cracks.contains(cell)) return;
		cracks.add(cell);
		Blob b = Blob.seed(cell, 1, ArenaStuff.Crack.class, this);
		if (Game.scene() instanceof GameScene && Dungeon.level == this) GameScene.add(b);
	}

	public void removeCrack(int cell) {
		if (!cracks.remove((Integer) cell)) return;
		Blob b = blobs.get(ArenaStuff.Crack.class);
		if (b != null) b.clear(cell);
	}

	@Override
	public String tileDesc(int tile) {
		if (tile == Terrain.WATER && lava()) return Tr.t("Bubbling lava. Burns anyone who steps on it.");
		return super.tileDesc(tile);
	}

	@Override
	public String tileName(int tile) {
		if (tile == Terrain.WATER && lava()) return "Lava";
		return super.tileName(tile);
	}

	// ---------- salvar ----------

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("kind", kind);
		b.put("tier", tier);
		b.put("bossHP", bossHP);
		b.put("bstate", state);
		b.put("region", region);
		if (themeTiles != null) b.put("themeTiles", themeTiles);
		if (themeWater != null) b.put("themeWater", themeWater);
		b.put("bossDoor", bossDoor);
		b.put("heroStart", heroStart);
		b.put("exitSpot", exitSpot);
		b.put("arena", new int[]{arenaLeft, arenaTop, arenaW, arenaH});
		b.put("dark", dark);
		b.put("cracks", toArray(cracks));
		b.put("burrows", toArray(burrows));
		b.put("pool", toArray(pool));
		b.put("spots", toArray(spots));
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		kind = b.getString("kind");
		tier = b.getInt("tier");
		bossHP = b.getInt("bossHP");
		state = b.getInt("bstate");
		region = b.getInt("region");
		themeTiles = b.contains("themeTiles") ? b.getString("themeTiles") : null;
		themeWater = b.contains("themeWater") ? b.getString("themeWater") : null;
		bossDoor = b.getInt("bossDoor");
		heroStart = b.getInt("heroStart");
		exitSpot = b.getInt("exitSpot");
		int[] a = b.getIntArray("arena");
		if (a != null && a.length == 4) { arenaLeft = a[0]; arenaTop = a[1]; arenaW = a[2]; arenaH = a[3]; }
		dark = b.getBoolean("dark");
		viewDistance = dark ? 3 : 8;
		cracks = fromArray(b.getIntArray("cracks"));
		burrows = fromArray(b.getIntArray("burrows"));
		pool = fromArray(b.contains("pool") ? b.getIntArray("pool") : null);
		spots = fromArray(b.contains("spots") ? b.getIntArray("spots") : null);
	}

	private static int[] toArray(ArrayList<Integer> l) {
		int[] r = new int[l.size()];
		for (int i = 0; i < r.length; i++) r[i] = l.get(i);
		return r;
	}

	private static ArrayList<Integer> fromArray(int[] a) {
		ArrayList<Integer> l = new ArrayList<>();
		if (a != null) for (int i : a) l.add(i);
		return l;
	}

	// ---------- teste ----------

	/** só para a foto do teste: desenha a escada de subir (onde o herói chega) e a de descer (saída) */
	public void showStairsForPhoto() {
		if (heroStart >= 0) put(heroStart, Terrain.ENTRANCE);
		if (exitSpot >= 0) put(exitSpot, Terrain.EXIT);
	}

	/** confere o mapa do caminho e o da arena; devolve "" se estiver tudo certo */
	public static String selfTest(String kind) {
		StringBuilder err = new StringBuilder();
		String[][] maps = {Maps.approach(kind), Maps.ARENA.get(kind)};
		for (int i = 0; i < 2; i++) {
			String[] rows = maps[i];
			if (rows == null) { err.append(i == 0 ? " sem-caminho" : " sem-arena"); continue; }
			int h = rows.length, w = rows[0].length();
			if (w > SIZE - 2 || h > SIZE - 2) err.append(" grande-demais");
			int start = -1, goal = -1, exit = -1;
			for (int y = 0; y < h; y++) for (int x = 0; x < rows[y].length(); x++) {
				char c = rows[y].charAt(x);
				if (i == 1 && c == 'x') exit = x + y * w;
				if (c == (i == 0 ? 'E' : 'H')) start = x + y * w;
				if (c == (i == 0 ? 'B' : 'X')) goal = x + y * w;
			}
			if (start < 0 || goal < 0) { err.append(i == 0 ? " sem-entrada-ou-porta" : " sem-heroi-ou-chefe"); continue; }
			boolean[] seen = new boolean[w * h];
			ArrayList<Integer> st = new ArrayList<>();
			st.add(start);
			seen[start] = true;
			while (!st.isEmpty()) {
				int p = st.remove(st.size() - 1);
				int px = p % w, py = p / w;
				int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
				for (int[] q : d) {
					int nx = px + q[0], ny = py + q[1];
					if (nx < 0 || ny < 0 || nx >= w || ny >= h || nx >= rows[ny].length()) continue;
					char c = rows[ny].charAt(nx);
					if (c == '#' || c == ' ' || c == '|' || c == 'Z' || seen[nx + ny * w]) continue;
					seen[nx + ny * w] = true;
					st.add(nx + ny * w);
				}
			}
			if (!seen[goal]) err.append(i == 0 ? " porta-inalcancavel" : " chefe-inalcancavel");
			//James (17/12): a saída fica em cima do mapa e a entrada (onde o herói chega) embaixo, longe uma da outra
			if (i == 1) {
				if (exit < 0) err.append(" sem-saida");
				else if (!seen[exit]) err.append(" saida-inalcancavel");
				else if (exit / w > 2 || start / w <= h / 2) err.append(" saida-nao-fica-em-cima");
			}
		}
		return err.toString();
	}
}
