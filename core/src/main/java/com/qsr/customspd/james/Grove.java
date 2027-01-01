package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Pushing;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.levels.Bosque;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.PovoadoLevel;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.sprites.MobSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

/**
 * O Bosque Escondido (James 22/12): missão só da Druida que abre a faixa 4 de talentos dela.
 *
 * A Anciã do Bosque mora em Camulodun (só aparece para a Druida). Aceita a missão, abre uma passagem de
 * raízes numa parede do 4º andar da região da Cidade; ela leva a uma fase à parte (levels/Bosque.java),
 * como a área do Diabrete no Shattered 3.3. Lá a Druida joga 3 sementes DIFERENTES nas covas do círculo
 * de pedras: brotam mudas, e as aranhas da mata vêm comê-las. Se as 3 mudas aguentarem 10 turnos, acorda o
 * Guardião do Bosque (james/GroveGuardian.java); vencido, ele deixa a Semente Ancestral, que abre a faixa 4.
 * A escada da clareira volta para a passagem.
 *
 * A coroa do 4º chefe não serve para a Druida (vai virar uma faixa à parte, ainda sem desenho). Num
 * mapa de mod sem o bosque, a coroa abre a faixa 4 direto.
 */
public class Grove {

	public static final String LEVEL = "Bosque";
	public static final int RITUAL_TURNS = 10;
	/** turnos do ritual em que chega uma leva de criaturas, e quantas */
	private static final int[] WAVE_AT = {0, 3, 6};
	private static final int[] WAVE_SIZE = {1, 1, 2};

	/** andar mostrado com a passagem de raízes: o 4º da região da Cidade */
	public static int floorNumber() {
		return Regions.FIRST[3][0] + 3;
	}

	public static String floorName() {
		List<String> path = Floors.path();
		int n = floorNumber();
		return path.size() >= n ? path.get(n - 1) : null;
	}

	/** o mapa tem o bosque e o povoado da Anciã */
	public static boolean available() {
		return Dungeon.layout != null && Dungeon.layout.getDungeon().containsKey(LEVEL)
				&& Dungeon.layout.getDungeon().containsKey(Towns.KEYS[3]) && floorName() != null;
	}

	// ---------------- estado da missão ----------------

	public static class State extends Buff {
		{ revivePersists = true; }
		public boolean taken, done, opened;
		public int door = -1;
		public String origin;

		@Override public boolean act() { spend(TICK * 10); return true; }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("taken", taken);
			b.put("done", done);
			b.put("opened", opened);
			b.put("door", door);
			if (origin != null) b.put("origin", origin);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			taken = b.getBoolean("taken");
			done = b.getBoolean("done");
			opened = b.getBoolean("opened");
			door = b.getInt("door");
			origin = b.contains("origin") ? b.getString("origin") : null;
		}
	}

	public static State state(Hero hero) {
		State s = hero.buff(State.class);
		return s != null ? s : Buff.affect(hero, State.class);
	}

	/** faixa 4 da Druida aberta (Semente Ancestral usada) */
	public static boolean opened(Hero hero) {
		State s = hero.buff(State.class);
		return s != null && s.opened;
	}

	public static void open(Hero hero) {
		state(hero).opened = true;
		if (hero.sprite != null) {
			hero.sprite.emitter().burst(LeafParticle.GENERAL, 20);
			hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 10);
		}
		Sample.INSTANCE.play(Assets.Sounds.MASTERY);
		GLog.p(Tr.t("The fourth row of talents is open!"));
	}

	/** a coroa do 4º chefe: na Druida não abre a faixa 4 (só o bosque); em mapa sem bosque, abre direto */
	public static boolean crownWorks(Hero hero, Item crown) {
		if (hero.heroClass != HeroClass.DRUID) return true;
		if (available()) {
			GLog.w(Tr.t("The crown does not answer the Druid. Her fourth row of talents comes from the Hidden Grove."));
			return false;
		}
		crown.detach(hero.belongings.backpack);
		open(hero);
		return false;
	}

	// ---------------- a Anciã do Bosque (Camulodun) ----------------

	/** põe a Anciã no povoado, só quando a heroína é a Druida */
	public static void populate(PovoadoLevel level) {
		if (Dungeon.hero == null || Dungeon.hero.heroClass != HeroClass.DRUID || !available()) return;
		int cell = level.cellOf('A');
		if (cell < 0) return;
		Ancient e = new Ancient();
		e.pos = cell;
		level.mobs.add(e);
	}

	public static class Ancient extends Villager {
		{
			spriteClass = VillagerSprite.Elder.class;
			properties.add(Property.IMMOVABLE);
		}

		@Override public com.qsr.customspd.sprites.CharSprite sprite() { return new VillagerSprite.Town(21); }

		@Override String label() { return Tr.t("Elder of the Grove"); }
		@Override int range() { return 0; }
		@Override public String description() { return Tr.t("An old druid with moss in her hair. She smells of rain and damp earth, and she looks at you as if she already knew you."); }

		@Override
		public String[] lines() {
			return Tr.all(Tr.n("The grove remembers every seed you planted."),
					Tr.n("Roots are patient. Be patient too."));
		}

		@Override
		public boolean interact(Char c) {
			if (sprite != null) sprite.turnTo(pos, c.pos);
			if (c != Dungeon.hero) return true;
			final Hero hero = Dungeon.hero;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() { talk(hero); }
			});
			return true;
		}

		private void say(String text) {
			GameScene.show(new WndMessage(label() + ": " + text));
		}

		private void talk(final Hero hero) {
			final State s = state(hero);
			if (s.opened) {
				say(Random.element(lines()));
			} else if (s.done) {
				say(Tr.t("The Ancestral Seed is yours. Use it, and the grove will grow inside you."));
			} else if (!s.taken) {
				GameScene.show(new WndOptions(label(), Tr.t("So the seeds chose you, child. Long ago we druids hid a grove under this city. Its roots still reach floor %d. Go there: a passage of roots will open in a wall. In the stone circle, throw three different seeds into the holes and keep the sprouts alive for 10 turns. Then the Guardian of the Grove will wake up. Defeat it, and the grove will give you the Ancestral Seed, and with it your deepest gifts.", floorNumber()),
						Tr.t("Accept quest"), Tr.t("Not now")) {
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						s.taken = true;
						GLog.p(Tr.t("Quest accepted."));
					}
				});
			} else {
				say(Tr.t("Floor %d, child. Look for the roots in the wall. Three different seeds in the holes of the circle, and protect the sprouts for 10 turns. Then face the Guardian.", floorNumber()));
			}
		}
	}

	// ---------------- a passagem de raízes ----------------

	/** no 4º andar da Cidade, com a missão aceita: abre a passagem numa parede */
	public static void onArrive(Level level) {
		Hero hero = Dungeon.hero;
		if (hero == null || hero.heroClass != HeroClass.DRUID) return;
		if (LEVEL.equals(Dungeon.levelName)) {
			arriveAtGrove(level, hero);
			return;
		}
		State s = hero.buff(State.class);
		if (s == null || !s.taken || s.opened || !available() || !Dungeon.levelName.equals(floorName())) return;
		if (s.door >= 0 && Dungeon.levelName.equals(s.origin) && level.passable[s.door]) {
			GLog.p(Tr.t("The passage of roots is still open on this floor."));
			return;
		}
		int door = pickDoor(level);
		if (door < 0) return;
		//uma brecha na parede tomada por mato alto: o mato do próprio andar, no lugar de uma porta comum
		Level.set(door, Terrain.HIGH_GRASS, level);
		level.mapped[door] = true;
		s.door = door;
		s.origin = Dungeon.levelName;
		GLog.p(Tr.t("Ancient roots have opened a passage in a wall of this floor."));
	}

	/** parede com uma casa de chão comum de um lado só, longe das escadas */
	static int pickDoor(Level level) {
		java.util.Random rnd = new java.util.Random(Dungeon.seed + 7919L * LEVEL.hashCode());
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
			if (t != Terrain.EMPTY && t != Terrain.EMPTY_SP && t != Terrain.EMPTY_DECO && t != Terrain.GRASS) continue;
			if (level.heaps.get(room) != null || level.getTransition(room) != null) continue;
			cand.add(c);
		}
		return cand.isEmpty() ? -1 : cand.get(rnd.nextInt(cand.size()));
	}

	/** a Druida pisou na passagem */
	public static void onStep(Level level, Char ch) {
		if (!(ch instanceof Hero) || Dungeon.levelName == null) return;
		State s = ((Hero) ch).buff(State.class);
		if (s == null || !s.taken || s.door != ch.pos || !Dungeon.levelName.equals(s.origin)) return;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(Tr.t("Passage of roots"), Tr.t("The roots part and show a green light. The Hidden Grove is on the other side."),
						Tr.t("Enter"), Tr.t("Not now")) {
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						InterlevelScene.mode = InterlevelScene.Mode.RETURN;
						InterlevelScene.returnLevel = LEVEL;
						InterlevelScene.returnPos = -1;
						Game.switchScene(InterlevelScene.class);
					}
				});
			}
		});
	}

	/** a escada da clareira volta para a passagem de raízes */
	public static boolean blockTransition(LevelTransition t) {
		if (!LEVEL.equals(Dungeon.levelName) || Dungeon.hero == null) return false;
		State s = state(Dungeon.hero);
		boolean back = s.origin != null && Dungeon.layout.getDungeon().containsKey(s.origin);
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = back ? s.origin : Dungeon.layout.getStart();
		InterlevelScene.returnPos = back ? s.door : -1;
		Game.switchScene(InterlevelScene.class);
		return true;
	}

	// ---------------- o ritual ----------------

	private static void arriveAtGrove(Level level, Hero hero) {
		State s = state(hero);
		if (s.done) return;
		if (guardian() != null) {
			GLog.w(Tr.t("The Guardian is still waiting for you in the clearing."));
			return;
		}
		//saiu no meio do ritual: as mudas que ficaram murcharam
		if (hero.buff(Ritual.class) == null) {
			boolean any = false;
			for (Mob m : level.mobs.toArray(new Mob[0])) {
				if (m instanceof Sprout) { level.mobs.remove(m); any = true; }
			}
			if (any) GLog.w(Tr.t("The sprouts withered while you were away."));
		}
		GLog.i(Tr.t("A clearing among ancient trees. Throw three different seeds into the holes of the stone circle."));
	}

	static ArrayList<Sprout> sprouts() {
		ArrayList<Sprout> out = new ArrayList<>();
		if (Dungeon.level == null) return out;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Sprout && m.isAlive()) out.add((Sprout) m);
		return out;
	}

	/** semente jogada ou plantada numa cova do círculo: brota uma muda; true = a semente foi usada aqui */
	public static boolean plantSpot(Bosque level, Plant.Seed seed, int pos) {
		boolean spot = false;
		for (int c : Bosque.spots()) if (c == pos) spot = true;
		if (!spot || Dungeon.hero == null) return false;
		State s = state(Dungeon.hero);
		if (s.done || guardian() != null || Dungeon.hero.buff(Ritual.class) != null) return false;
		String kind = seed.getClass().getName();
		for (Sprout sp : sprouts()) {
			if (sp.pos == pos || sp.seed.equals(kind)) {
				GLog.w(sp.pos == pos ? Tr.t("This hole already has a sprout.") : Tr.t("The circle asks for different seeds."));
				level.drop(seed, pos).sprite.drop();
				return true;
			}
		}
		//plantou de pé na cova: as raízes a empurram para o lado
		Char there = Actor.findChar(pos);
		if (there != null) {
			int to = Place.near(level, pos, 1, 2, c -> level.passable[c] && Actor.findChar(c) == null);
			if (to < 0) {
				level.drop(seed, pos).sprite.drop();
				return true;
			}
			Actor.add(new Pushing(there, pos, to));
			there.pos = to;
			level.occupyCell(there);
			if (there == Dungeon.hero) Dungeon.observe();
		}
		Sprout sp = new Sprout();
		sp.seed = kind;
		sp.image = seed.couch(pos, level).image;
		sp.pos = pos;
		GameScene.add(sp);
		CellEmitter.get(pos).burst(LeafParticle.GENERAL, 10);
		Sample.INSTANCE.play(Assets.Sounds.PLANT);
		int n = sprouts().size();
		if (n < 3) {
			GLog.p(Tr.t("A sprout grew in the circle (%d of 3).", n));
		} else {
			Buff.affect(Dungeon.hero, Ritual.class);
			GLog.p(Tr.t("The circle lights up! Protect the three sprouts for 10 turns."));
		}
		return true;
	}

	// ---------------- o Guardião ----------------

	public static GroveGuardian guardian() {
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs) if (m instanceof GroveGuardian && m.isAlive()) return (GroveGuardian) m;
		return null;
	}

	public static void wakeGuardian() {
		int center = Bosque.cell('o');
		//com a Druida no centro, ele se ergue a duas casas dela
		int from = Actor.findChar(center) == null && Dungeon.level.distance(center, Dungeon.hero.pos) > 1 ? 0 : 2;
		int cell = Place.near(Dungeon.level, center, from, 4, c -> Dungeon.level.passable[c] && Actor.findChar(c) == null
				&& Dungeon.level.distance(c, Dungeon.hero.pos) > 1);
		if (cell < 0) cell = Place.near(Dungeon.level, center, 0, 8, c -> Dungeon.level.passable[c] && Actor.findChar(c) == null);
		GroveGuardian g = new GroveGuardian();
		g.pos = cell;
		GameScene.add(g, 2f);
		if (g.sprite instanceof GroveGuardian.GuardianSprite) ((GroveGuardian.GuardianSprite) g.sprite).rise();
		CellEmitter.get(cell).burst(LeafParticle.GENERAL, 20);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		com.watabou.noosa.Camera.main.shake(2, 0.8f);
		GLog.w(g.hint());
	}

	/** vencido: o círculo floresce e a Semente Ancestral brota onde ele caiu */
	static void guardianFell(int pos) {
		if (!LEVEL.equals(Dungeon.levelName) || Dungeon.hero == null || state(Dungeon.hero).done) return;
		CellEmitter.get(pos).burst(LeafParticle.GENERAL, 30);
		CellEmitter.center(pos).burst(Speck.factory(Speck.STAR), 12);
		Dungeon.level.drop(new AncestralSeed(), pos).sprite.drop();
		Sample.INSTANCE.play(Assets.Sounds.MASTERY);
		state(Dungeon.hero).done = true;
		GLog.p(Tr.t("The Guardian rests, and the circle blooms! The Ancestral Seed sprouted among its stones."));
	}

	/** a contagem do ritual (fica na heroína) */
	public static class Ritual extends Buff {
		public int turn = 0;

		@Override
		public boolean act() {
			if (!LEVEL.equals(Dungeon.levelName)) {
				detach();
				return true;
			}
			if (sprouts().size() < 3) {
				fail();
				return true;
			}
			for (int i = 0; i < WAVE_AT.length; i++) if (WAVE_AT[i] == turn) wave(WAVE_SIZE[i]);
			if (turn >= RITUAL_TURNS) {
				succeed();
				return true;
			}
			int left = RITUAL_TURNS - turn;
			if (turn > 0 && (left == 6 || left == 3)) GLog.i(Tr.t("The circle glows: %d turns left.", left));
			if (turn > 0 && left == 1) GLog.i(Tr.t("The circle glows: one last turn!"));
			turn++;
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("turn", turn);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			turn = b.getInt("turn");
		}

		void fail() {
			for (Sprout sp : sprouts()) sp.wither();
			GLog.n(Tr.t("A sprout was lost and the circle went dark. Throw three different seeds into the holes again."));
			detach();
		}

		/** as mudas voltam para a terra, as aranhas fogem e o Guardião acorda no meio do círculo */
		void succeed() {
			for (Sprout sp : sprouts()) sp.wither();
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m.alignment != Char.Alignment.ENEMY || !m.isAlive()) continue;
				CellEmitter.get(m.pos).burst(LeafParticle.GENERAL, 8);
				m.destroy();
				if (m.sprite != null) m.sprite.killAndErase();
			}
			wakeGuardian();
			detach();
		}

		/** criaturas saem da mata e vão atrás das mudas */
		private void wave(int n) {
			int[] dens = Bosque.dens();
			ArrayList<Sprout> targets = sprouts();
			for (int i = 0; i < n; i++) {
				int den = dens[Random.Int(dens.length)];
				int cell = Place.near(Dungeon.level, den, 0, 2, c -> Dungeon.level.passable[c] && Actor.findChar(c) == null);
				if (cell < 0) continue;
				Mob m = Dungeon.level.createMob();
				m.pos = cell;
				GameScene.add(m);
				Sprout prey = null;
				for (Sprout sp : targets) {
					if (prey == null || Dungeon.level.distance(cell, sp.pos) < Dungeon.level.distance(cell, prey.pos)) prey = sp;
				}
				if (prey != null) {
					m.beckon(prey.pos);
					m.aggro(prey);
				}
				CellEmitter.get(cell).burst(LeafParticle.GENERAL, 6);
			}
			if (n > 0) GLog.w(Tr.t("Something moves in the woods..."));
		}
	}

	/** muda do ritual: não anda nem ataca, só aguenta */
	public static class Sprout extends Mob {
		public String seed = "";
		public int image = 0;

		{
			spriteClass = SproutSprite.class;
			HP = HT = 40;
			defenseSkill = 0;
			EXP = 0;
			alignment = Alignment.ALLY;
			state = PASSIVE;
			properties.add(Property.IMMOVABLE);
		}

		@Override
		protected boolean act() {
			spend(TICK);
			return true;
		}

		@Override
		protected void onAdd() {
			super.onAdd();
			//vida pela força da heroína: aguenta uns golpes, mas não muitos
			if (Dungeon.hero != null && HT == 40) HP = HT = Math.max(40, 2 * Dungeon.hero.HT);
		}

		//as raízes do círculo seguram a muda: cada mordida tira só a metade
		@Override
		public void damage(int dmg, Object src) {
			super.damage(src instanceof Char ? Math.max(1, dmg / 2) : dmg, src);
		}

		@Override public boolean interact(Char c) { return true; }
		@Override public String name() { return Tr.t("sprout"); }
		@Override public String description() { return Tr.t("A sprout of the ritual. The roots of the circle hold it, so bites only do half damage. If it dies, the circle goes dark."); }
		@Override protected Char chooseEnemy() { return null; }

		@Override
		public CharSprite sprite() {
			SproutSprite s = new SproutSprite();
			s.plant(image);
			return s;
		}

		void wither() {
			CellEmitter.get(pos).burst(LeafParticle.GENERAL, 8);
			destroy();
			if (sprite != null) sprite.killAndErase();
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("seed", seed);
			b.put("image", image);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			seed = b.getString("seed");
			image = b.getInt("image");
		}
	}

	/** a muda desenhada com o desenho da planta (o mesmo do chão) */
	public static class SproutSprite extends MobSprite {
		public SproutSprite() {
			super();
			plant(0);
		}

		void plant(int image) {
			texture(Assets.Environment.TERRAIN_FEATURES);
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			int f = image + 7 * 16;
			idle = new Animation(1, true);
			idle.frames(frames, f);
			run = idle.clone();
			attack = idle.clone();
			die = new Animation(1, false);
			die.frames(frames, f);
			play(idle);
		}
	}

	// ---------------- a Semente Ancestral ----------------

	public static class AncestralSeed extends Item {
		private static final String AC_ABSORB = "ABSORB";

		{
			image = GeneralAsset.SEED_SUNGRASS;
			defaultAction = AC_ABSORB;
			unique = true;
		}

		@Override public String name() { return Tr.t("ancestral seed"); }
		@Override public String desc() { return Tr.t("A warm seed that beats like a heart. The Druid who takes it into herself opens her fourth row of talents."); }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0x66FF44); }

		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> actions = super.actions(hero);
			actions.add(AC_ABSORB);
			return actions;
		}

		@Override
		public String actionName(String action, Hero hero) {
			return AC_ABSORB.equals(action) ? Tr.t("ABSORB") : super.actionName(action, hero);
		}

		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (!AC_ABSORB.equals(action)) return;
			if (hero.heroClass != HeroClass.DRUID) {
				GLog.w(Tr.t("Only a druid can take this seed into herself."));
				return;
			}
			detach(hero.belongings.backpack);
			open(hero);
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);
		}
	}
}
