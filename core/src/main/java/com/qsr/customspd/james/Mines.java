package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Hunger;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.Splash;
import com.qsr.customspd.items.Gold;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.quest.DarkGold;
import com.qsr.customspd.items.quest.Pickaxe;
import com.qsr.customspd.levels.FungiMiningLevel;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.MiningLevel;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.tiles.CustomTilemap;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * As minas do Ferreiro (James 27/12: uma por região, como fase extra): a dos cristais na 1ª, a dos gnolls na 2ª, a dos fungos na 3ª.
 *
 * O ferreiro do povoado empresta a picareta; um alçapão aparece num andar da região e leva à mina
 * (levels/MiningLevel), que é a do Shattered: a rocha se cava, o ouro escuro está nas paredes, quebrar perto de um
 * cristal quebra os cristais em volta, três guardiões que não morrem dormem em ninhos e o cristal gigante só se
 * quebra com a picareta. Na dos gnolls (levels/GnollMiningLevel) as passagens estão desmoronadas, sapadores e guardas
 * usam as pedras como arma, e o Geomante só sai da armadura de pedra com a picareta.
 * A dos fungos (levels/FungiMiningLevel) ficou pela metade no original: os nós de micélio e a luta do cogumelo são nossos.
 * O ouro e o chefe da mina viram crédito com o ferreiro (WndMineRewards).
 *
 * Diferente do original: pode-se sair e voltar até entregar o ouro, e as recompensas usam a nossa Forja.
 * Os inimigos não crescem por andar (Scaling), porque cada mina é uma só: a força é a de Kind.extra e Kind.damage.
 */
public class Mines {

	public enum Kind {
		CRYSTAL("MinaCristal", Tr.n("Crystal Mine"), State.class, Pickaxe.LOANED, new int[]{20, 21, 19, 22, 18}, 0, 1f,
				Tr.n("Blacksmith"),
				Tr.n("There is an old mine under the forest, and its walls are full of dark gold. I'll lend you my pickaxe: a hatch on floor %d leads down there. The rock is soft, so you can dig straight through it. Bring me 40 pieces and I'll work for you."),
				Tr.n("Be careful: crystals took over the mine, and crystal guardians sleep among them. There is a giant one too. It only breaks with the pickaxe, but I'll pay extra for it."),
				Tr.n("The hatch is on floor %d. Bring me the dark gold from the walls, 40 pieces if you can, and break the giant crystal if you dare."),
				Tr.n("Giant crystal: destroyed."), Tr.n("Giant crystal: still standing."),
				Tr.n("The giant crystal is destroyed! The Blacksmith will pay extra for it.")),
		GNOLL("MinaGnoll", Tr.n("Gnoll Mine"), GnollState.class, Pickaxe.LOANED_GNOLL, new int[]{34, 35, 33, 36, 32, 37}, 14, 1.25f,
				Tr.n("Goban, the Smith"),
				Tr.n("My family's mine is under the old crypts, and gnolls took it for its dark gold. I'll lend you a pickaxe: a hatch on floor %d leads down there. Bring me 40 pieces and I'll work for you."),
				Tr.n("Be careful: their digging made the tunnels cave in. Look for loose boulders, they show where to dig. A geomancer leads them. It sleeps inside a shell of rock that only the pickaxe breaks. I'll pay extra if you defeat it, but deal with the others first."),
				Tr.n("The hatch is on floor %d. Bring me the dark gold from the walls, 40 pieces if you can, and defeat the gnoll geomancer if you dare."),
				Tr.n("Gnoll geomancer: defeated."), Tr.n("Gnoll geomancer: still alive."),
				Tr.n("The gnoll geomancer is defeated! Goban will pay extra for it.")),
		FUNGI("MinaFungo", Tr.n("Fungus Mine"), FungiState.class, Pickaxe.LOANED_FUNGI, new int[]{57, 56, 58, 59, 55, 60}, 26, 1.15f,
				Tr.n("Eithne, the Smith"),
				Tr.n("The old mine under the caves still has dark gold in its walls, but nobody goes down there anymore. I'll lend you a pickaxe: a hatch on floor %d leads down there. Bring me 40 pieces and I'll work for you."),
				Tr.n("Be careful: a fungus took the mine. Its sentries poison whoever they see, but they can't walk, so stay hidden in the tall mushrooms. A giant mushroom rules it all, fed by mycelium nodes that stick out of the walls. Break most of them with the pickaxe and it can be hurt. I'll pay extra for it."),
				Tr.n("The hatch is on floor %d. Bring me the dark gold from the walls, 40 pieces if you can, and kill the giant mushroom if you dare."),
				Tr.n("Giant mushroom: dead."), Tr.n("Giant mushroom: still alive."),
				Tr.n("The giant mushroom is dead! Eithne will pay extra for it."));

		/** andar no dungeon.json */
		public final String level;
		public final String name, giver;
		final Class<? extends State> state;
		/** marca da picareta emprestada (Pickaxe.owner) */
		public final int loan;
		/** andares da região em que o alçapão pode ficar, na ordem de preferência */
		private final int[] floors;
		/** força dos inimigos: quantos andares de crescimento e, por cima, quanto o dano sobe */
		public final int extra;
		public final float damage;
		final String offer, danger, reminder, bossDown, bossUp, bossBeaten;

		Kind(String level, String name, Class<? extends State> state, int loan, int[] floors, int extra, float damage, String giver,
			 String offer, String danger, String reminder, String bossDown, String bossUp, String bossBeaten) {
			this.level = level;
			this.name = name;
			this.state = state;
			this.loan = loan;
			this.floors = floors;
			this.extra = extra;
			this.damage = damage;
			this.giver = giver;
			this.offer = offer;
			this.danger = danger;
			this.reminder = reminder;
			this.bossDown = bossDown;
			this.bossUp = bossUp;
			this.bossBeaten = bossBeaten;
		}

		/** andar mostrado com o alçapão: comum, sem mini chefe e fora dos puxados */
		public int floorNumber() {
			for (int n : floors) {
				String name = nameOf(n);
				if (name != null && Floors.common(name) && !com.qsr.customspd.james.boss.Bosses.arenaFloor(name) && !HardFloors.at(n)) return n;
			}
			return floors[0];
		}

		/** o mapa tem a mina (os de mod podem não ter) */
		public boolean available() {
			return Dungeon.layout != null && Dungeon.layout.getDungeon().containsKey(level) && nameOf(floorNumber()) != null;
		}

		String boss(State s) {
			return Tr.t(s.boss ? bossDown : bossUp);
		}
	}

	/** a mina em que o herói está, ou null */
	public static Kind current() {
		return kind(Dungeon.levelName);
	}

	/** a mina que é este andar, ou null */
	public static Kind kind(String level) {
		for (Kind k : Kind.values()) if (k.level.equals(level)) return k;
		return null;
	}

	/** crédito: 50 por pedaço de ouro (até 40 pedaços) e 1000 pelo chefe da mina, como no original */
	public static final int GOLD_WORTH = 50, GOLD_MAX = 40, BOSS_WORTH = 1000;
	public static final int PICKAXE_COST = 250, PICKAXE_FREE = 2500, FRAGMENTS_COST = 1000, RARE_COST = 2000;

	private static String nameOf(int n) {
		List<String> path = Floors.path();
		return path.size() >= n ? path.get(n - 1) : null;
	}

	public static boolean here() {
		return current() != null;
	}

	// ---------------- estado da missão ----------------

	public static class State extends Buff {
		{ revivePersists = true; }
		public boolean taken, boss, delivered, rare, cashed;
		public int door = -1, favor, fragments, hardens;
		public String origin;
		/** peças que o Ferreiro forjou para o herói escolher uma */
		public ArrayList<Item> choices = new ArrayList<>();

		@Override public boolean act() { spend(TICK * 10); return true; }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("taken", taken);
			b.put("boss", boss);
			b.put("delivered", delivered);
			b.put("rare", rare);
			b.put("cashed", cashed);
			b.put("door", door);
			b.put("favor", favor);
			b.put("fragments", fragments);
			b.put("hardens", hardens);
			b.put("choices", choices);
			if (origin != null) b.put("origin", origin);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			taken = b.getBoolean("taken");
			boss = b.getBoolean("boss");
			delivered = b.getBoolean("delivered");
			rare = b.getBoolean("rare");
			cashed = b.getBoolean("cashed");
			door = b.getInt("door");
			favor = b.getInt("favor");
			fragments = b.getInt("fragments");
			hardens = b.getInt("hardens");
			choices.clear();
			for (Object i : (Collection<?>) b.getCollection("choices")) if (i != null) choices.add((Item) i);
			origin = b.contains("origin") ? b.getString("origin") : null;
		}
	}

	public static class GnollState extends State {}

	public static class FungiState extends State {}

	public static State state(Hero hero, Kind mine) {
		State s = hero.buff(mine.state);
		return s != null ? s : Buff.affect(hero, mine.state);
	}

	/** ainda há o que tratar com o ferreiro sobre a mina */
	public static boolean open(Hero hero, Kind mine) {
		State s = hero.buff(mine.state);
		return mine.available() && (s == null || !s.delivered || !s.choices.isEmpty() || s.favor > 0);
	}

	private static int gold(Hero hero) {
		int n = 0;
		for (Item i : hero.belongings.backpack) if (i instanceof DarkGold) n += i.quantity();
		return n;
	}

	public static int worth(int gold, boolean boss) {
		return Math.min(GOLD_MAX, gold) * GOLD_WORTH + (boss ? BOSS_WORTH : 0);
	}

	public static void beatBoss() {
		Kind mine = current();
		if (Dungeon.hero == null || mine == null) return;
		state(Dungeon.hero, mine).boss = true;
		GLog.p(Tr.t(mine.bossBeaten));
	}

	// ---------------- o Ferreiro ----------------

	public static void talk(final Hero hero, final Kind mine) {
		final State s = state(hero, mine);
		if (s.delivered) {
			GameScene.show(new WndMineRewards(hero, mine));
		} else if (!s.taken) {
			GameScene.show(new WndOptions(new VillagerSprite.Smith(), Tr.t(mine.giver),
					Tr.t(mine.offer, mine.floorNumber()) + "\n\n" + Tr.t(mine.danger),
					Tr.t("Accept quest"), Tr.t("Not now")) {
				@Override
				protected void onSelect(int index) {
					if (index != 0) return;
					s.taken = true;
					lend(hero, mine);
					GLog.p(Tr.t("Quest accepted."));
				}
			});
		} else if (gold(hero) > 0 || s.boss) {
			final int gold = gold(hero);
			final int worth = worth(gold, s.boss);
			GameScene.show(new WndOptions(new VillagerSprite.Smith(), Tr.t(mine.giver),
					Tr.t("Dark gold: %d of %d.", Math.min(gold, GOLD_MAX), GOLD_MAX) + "\n" + mine.boss(s) + "\n\n"
							+ Tr.t("That is worth _%d_ of credit with me. If you hand it over now, I close the mine and take my pickaxe back.", worth),
					Tr.t("Hand it over"), Tr.t("I'll dig some more")) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) deliver(hero, mine);
					else if (index == 1) lend(hero, mine);
				}
			});
		} else {
			lend(hero, mine);
			GameScene.show(new WndMessage(Tr.t(mine.giver) + ": " + Tr.t(mine.reminder, mine.floorNumber())));
		}
	}

	/** empresta a picareta; quem a perdeu recebe outra */
	private static void lend(Hero hero, Kind mine) {
		if (Pickaxe.of(hero, mine.loan) != null) return;
		give(hero, mine.loan);
	}

	private static void give(Hero hero, int owner) {
		Pickaxe pick = new Pickaxe();
		pick.owner = owner;
		pick.identify();
		give(hero, pick);
	}

	static void give(Hero hero, Item item) {
		GLog.p(Tr.t("You received: ") + item.title());
		if (!item.collect()) Dungeon.level.drop(item, hero.pos).sprite.drop();
	}

	public static void deliver(Hero hero, Kind mine) {
		State s = state(hero, mine);
		if (s.delivered) return;
		s.favor = worth(gold(hero), s.boss);
		s.delivered = true;
		for (Item i : new ArrayList<Item>(hero.belongings.backpack.items)) {
			if (i instanceof DarkGold) i.detachAll(hero.belongings.backpack);
		}
		Pickaxe pick = Pickaxe.of(hero, mine.loan);
		if (pick != null) {
			if (pick.isEquipped(hero)) {
				pick.cursed = false; //para sempre poder sair da mão
				pick.doUnequip(hero, false);
			}
			pick.detach(hero.belongings.backpack);
		}
		Sample.INSTANCE.play(Assets.Sounds.GOLD);
		GameScene.show(new WndMineRewards(hero, mine));
	}

	// ---------------- recompensas ----------------

	private static boolean pay(State s, int cost) {
		if (s.favor < cost) return false;
		s.favor -= cost;
		return true;
	}

	/** a picareta fica de graça para quem juntou crédito quase cheio; o preço é o do momento da entrega */
	public static int pickaxeCost(State s) {
		return s.favor >= PICKAXE_FREE ? 0 : PICKAXE_COST;
	}

	public static boolean buyPickaxe(Hero hero, Kind mine) {
		State s = state(hero, mine);
		if (Pickaxe.of(hero, Pickaxe.OWN) != null || !pay(s, pickaxeCost(s))) return false;
		give(hero, Pickaxe.OWN);
		return true;
	}

	public static int fragmentsCost(State s) {
		return FRAGMENTS_COST * (1 + s.fragments);
	}

	public static boolean buyFragments(Hero hero, Kind mine, int kind) {
		State s = state(hero, mine);
		if (!pay(s, fragmentsCost(s))) return false;
		s.fragments++;
		Item f = new Fragments(kind);
		f.quantity(Fragments.PER_UPGRADE);
		give(hero, f);
		return true;
	}

	public static final int HARDEN_COST = 500;

	public static int hardenCost(State s) {
		return HARDEN_COST + 1000 * s.hardens;
	}

	/** arma ou armadura que ainda pode ser endurecida */
	public static boolean canHarden(Item item) {
		if (!item.isIdentified() || item.cursed || !item.isUpgradable()) return false;
		if (item instanceof com.qsr.customspd.items.weapon.Weapon) return !((com.qsr.customspd.items.weapon.Weapon) item).enchantHardened;
		return item instanceof com.qsr.customspd.items.armor.Armor && !((com.qsr.customspd.items.armor.Armor) item).glyphHardened;
	}

	/** o encantamento passa a resistir às melhorias até o +6, em vez do +4 */
	public static void harden(Hero hero, Item item) {
		if (item instanceof com.qsr.customspd.items.weapon.Weapon) ((com.qsr.customspd.items.weapon.Weapon) item).enchantHardened = true;
		else ((com.qsr.customspd.items.armor.Armor) item).glyphHardened = true;
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		Item.evoke(hero);
		GLog.p(Tr.t("%s was hardened: its enchantment now endures more upgrades.", item.title()));
	}

	public static boolean buyHarden(Hero hero, Kind mine, Item item) {
		State s = state(hero, mine);
		if (!canHarden(item) || !pay(s, hardenCost(s))) return false;
		s.hardens++;
		harden(hero, item);
		return true;
	}

	/** acende a forja: quatro peças de grau Raro para escolher uma */
	public static boolean buyRare(Hero hero, Kind mine) {
		State s = state(hero, mine);
		if (s.rare || !pay(s, RARE_COST)) return false;
		s.rare = true;
		s.choices = Prize.workshop(hero, Prize.RARE);
		return true;
	}

	public static void pick(Hero hero, Kind mine, Item item) {
		State s = state(hero, mine);
		if (!s.choices.contains(item)) return;
		s.choices.clear();
		Prize.claim(hero, item);
		give(hero, item);
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
	}

	public static void cashOut(Hero hero, Kind mine) {
		State s = state(hero, mine);
		if (s.favor <= 0) return;
		int amount = s.favor;
		s.favor = 0;
		s.cashed = true;
		new Gold(amount).doPickUp(hero);
	}

	// ---------------- o alçapão ----------------

	/** o desenho da entrada da mina do Shattered, no chão do andar */
	public static class Hatch extends CustomTilemap {
		{
			texture = Asset.getAssetFilePath(GeneralAsset.CAVES_QUEST);
			tileW = tileH = 1;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[]{0}, 1);
			return v;
		}

		@Override public String name(int x, int y) { return Tr.t("Mine hatch"); }
		@Override public String desc(int x, int y) { return Tr.t("This ladder goes down to the old mine the Blacksmith talked about."); }
	}

	/** no andar combinado, com a missão aceita: o alçapão aparece */
	public static void onArrive(Level level) {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		for (Kind mine : Kind.values()) {
			State s = hero.buff(mine.state);
			if (s != null && s.taken && !s.delivered && mine.available() && Dungeon.levelName.equals(nameOf(mine.floorNumber()))) hatch(level, hero, s, mine);
		}
	}

	private static void hatch(Level level, Hero hero, State s, Kind mine) {
		if (s.door < 0 || !Dungeon.levelName.equals(s.origin) || !hatchAt(level, s.door)) {
			int door = pickSpot(level, hero.pos, mine);
			if (door < 0) return;
			Level.set(door, Terrain.EMPTY, level);
			Hatch hatch = new Hatch();
			hatch.pos(door % level.width(), door / level.width());
			level.customTiles.add(hatch);
			s.door = door;
			s.origin = Dungeon.levelName;
		}
		level.mapped[s.door] = true;
		GLog.p(Tr.t("The hatch to the old mine is on this floor. It is marked on the map."));
	}

	private static boolean hatchAt(Level level, int cell) {
		for (CustomTilemap t : level.customTiles) {
			if (t instanceof Hatch && t.tileX + t.tileY * level.width() == cell) return true;
		}
		return false;
	}

	/** chão comum com o entorno livre, longe de escadas, plantas, armadilhas e itens */
	private static int pickSpot(Level level, int heroPos, Kind mine) {
		java.util.Random rnd = new java.util.Random(Dungeon.seed + 7919L * mine.level.hashCode());
		ArrayList<Integer> cand = new ArrayList<>();
		for (int c = 0; c < level.length(); c++) {
			int t = level.map[c];
			if (t != Terrain.EMPTY && t != Terrain.EMPTY_DECO && t != Terrain.GRASS) continue;
			if (!Place.roomy(level, c, heroPos) || level.traps.get(c) != null || level.plants.get(c) != null) continue;
			boolean clear = true;
			for (int step : PathFinder.NEIGHBOURS9) {
				if (!level.passable[c + step] || level.getTransition(c + step) != null) clear = false;
			}
			if (clear) cand.add(c);
		}
		return cand.isEmpty() ? -1 : cand.get(rnd.nextInt(cand.size()));
	}

	public static void onStep(Level level, Char ch) {
		if (!(ch instanceof Hero) || Dungeon.levelName == null) return;
		for (Kind mine : Kind.values()) {
			State s = ((Hero) ch).buff(mine.state);
			if (s != null && s.taken && s.door == ch.pos && Dungeon.levelName.equals(s.origin)) enter(s, mine);
		}
	}

	private static void enter(State s, final Kind mine) {
		if (s.delivered) {
			GLog.i(Tr.t("The hatch is locked. The Blacksmith closed the mine."));
			return;
		}
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(Tr.t("Mine hatch"),
						Tr.t("The old mine is down there. Leave some room in your bag for the gold. You can leave and come back until you hand the gold over."),
						Tr.t("Go down"), Tr.t("Not now")) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) travel(mine.level, -1);
					}
				});
			}
		});
	}

	private static void travel(String level, int pos) {
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = level;
		InterlevelScene.returnPos = pos;
		Game.switchScene(InterlevelScene.class);
	}

	/** a escada da mina volta para o alçapão */
	public static boolean blockTransition(LevelTransition t) {
		final Kind mine = current();
		if (mine == null || Dungeon.hero == null) return false;
		final State s = state(Dungeon.hero, mine);
		final int gold = gold(Dungeon.hero);
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(Tr.t("Leave the mine?"),
						Tr.t("Dark gold: %d of %d.", gold, GOLD_MAX) + "\n" + mine.boss(s),
						Tr.t("Leave"), Tr.t("Stay")) {
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						boolean back = s.origin != null && Dungeon.layout.getDungeon().containsKey(s.origin);
						travel(back ? s.origin : Dungeon.layout.getStart(), back ? s.door : -1);
					}
				});
			}
		});
		return true;
	}

	// ---------------- cavar ----------------

	public static boolean canDig(Hero hero, int cell) {
		if (!(Dungeon.level instanceof MiningLevel) || !Dungeon.level.insideMap(cell)) return false;
		int t = Dungeon.level.map[cell];
		return (t == Terrain.WALL || t == Terrain.WALL_DECO || t == Terrain.MINE_CRYSTAL || t == Terrain.MINE_BOULDER)
				&& hero.belongings.getItem(Pickaxe.class) != null;
	}

	/** o herói, ao lado da casa, dá o golpe; false = não há o que cavar ali */
	public static boolean dig(final Hero hero, final int cell) {
		if (!canDig(hero, cell)) return false;
		hero.busy();
		hero.sprite.attack(cell, new Callback() {
			@Override
			public void call() {
				strike(hero, cell);
			}
		});
		return true;
	}

	private static void strike(final Hero hero, final int cell) {
		final Level level = Dungeon.level;
		int what = level.map[cell];
		if (what == Terrain.WALL_DECO) {
			DarkGold gold = new DarkGold();
			if (gold.collect()) {
				GameScene.pickUp(gold, hero.pos);
				int have = gold(hero);
				if (have % 5 == 0 || have == 1) {
					String text = Tr.t("Dark gold: %d of %d.", have, GOLD_MAX);
					if (have >= GOLD_MAX) GLog.p(text);
					else GLog.i(text);
				}
			} else {
				level.drop(gold, hero.pos).sprite.drop();
			}
			Camera.main.shake(0.5f, 0.5f);
			CellEmitter.center(cell).burst(Speck.factory(Speck.STAR), 7);
			Sample.INSTANCE.play(Assets.Sounds.EVOKE);
			Level.set(cell, Terrain.EMPTY_DECO);
		} else if (what == Terrain.WALL) {
			//cavar a rocha dá fome: 4 turnos no total, contando o do golpe
			Hunger hunger = hero.buff(Hunger.class);
			if (hunger != null) hunger.affectHunger(-3);
			Camera.main.shake(0.5f, 0.5f);
			CellEmitter.get(cell).burst(Speck.factory(Speck.ROCK), 2);
			Sample.INSTANCE.play(Assets.Sounds.MINE);
			Level.set(cell, Terrain.EMPTY_DECO);
			if (level instanceof FungiMiningLevel) ((FungiMiningLevel) level).onDig(cell);
		} else if (what == Terrain.MINE_BOULDER) {
			Splash.at(cell, 0x555555, 5);
			Sample.INSTANCE.play(Assets.Sounds.MINE, 0.6f);
			Level.set(cell, Terrain.EMPTY_DECO);
		} else {
			Splash.at(cell, 0xFFFFFF, 5);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			Level.set(cell, Terrain.EMPTY);
		}
		for (int i : PathFinder.NEIGHBOURS9) level.discoverable[cell + i] = true;
		refresh(cell);
		Dungeon.observe();

		//tirar ouro não quebra os cristais em volta
		if (what != Terrain.WALL_DECO && crystalNear(level, cell) && hero.sprite.parent != null) {
			hero.sprite.parent.add(new Delayer(0.2f) {
				@Override
				protected void onComplete() {
					for (int i : PathFinder.NEIGHBOURS8) {
						if (level.map[cell + i] != Terrain.MINE_CRYSTAL) continue;
						Splash.at(cell + i, 0xFFFFFF, 5);
						Level.set(cell + i, Terrain.EMPTY);
					}
					Sample.INSTANCE.play(Assets.Sounds.SHATTER);
					refresh(cell);
					finish(hero);
				}
			});
		} else {
			finish(hero);
		}
	}

	private static void finish(Hero hero) {
		hero.curAction = null;
		hero.sprite.idle();
		hero.spendAndNext(Actor.TICK);
	}

	private static boolean crystalNear(Level level, int cell) {
		for (int i : PathFinder.NEIGHBOURS8) if (level.map[cell + i] == Terrain.MINE_CRYSTAL) return true;
		return false;
	}

	/** redesenha a casa, as vizinhas e a fileira de cima delas (onde ficam as pontas) */
	private static void refresh(int cell) {
		int w = Dungeon.level.width();
		for (int dy = -2; dy <= 1; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				int c = cell + dx + dy * w;
				if (c >= 0 && c < Dungeon.level.length()) GameScene.updateMap(c);
			}
		}
	}
}
