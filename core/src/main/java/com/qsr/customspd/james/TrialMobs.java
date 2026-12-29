package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.ShadowParticle;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.levels.TrialLevel;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.BruteSprite;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.GnollSprite;
import com.qsr.customspd.sprites.GnollTricksterSprite;
import com.qsr.customspd.sprites.GolemSprite;
import com.qsr.customspd.sprites.GuardSprite;
import com.qsr.customspd.sprites.MobSprite;
import com.qsr.customspd.sprites.TormentedSpiritSprite;
import com.qsr.customspd.sprites.WraithSprite;
import com.qsr.customspd.tiles.DungeonTileSheet;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Os inimigos (e o portão) das fases próprias (james/Trials.java). Os números são os da Cidade; o Scaling cresce por cima. */
public class TrialMobs {

	static final Class<?>[][] ARENA_WAVES = {
			{Gladiator.class, Gladiator.class},
			{Lancer.class, Gladiator.class, Lancer.class},
			{Champion.class, Gladiator.class},
	};

	static final Class<?>[][] SIEGE_WAVES = {
			{Raider.class, Raider.class, Raider.class},
			{Raider.class, Breaker.class, Slinger.class, Raider.class},
			{Breaker.class, Raider.class, Slinger.class, Breaker.class, Raider.class},
	};

	/** põe o que o mapa já tem na chegada: o rei e a torcida, o portão ou o algoz */
	static void setUp(TrialLevel level, Trials.Trial trial, boolean live) {
		if (trial == Trials.Trial.ARENA) {
			if (!has(level, King.class)) {
				add(level, new King(), level.cellOf('K'), live);
				int i = 0;
				for (int c : level.cellsOf('v')) {
					if (i % 2 == 0) {
						Watcher w = new Watcher();
						w.look = i / 2 % 5;
						add(level, w, c, live);
					}
					i++;
				}
			}
		} else if (trial == Trials.Trial.FORTRESS) {
			add(level, new Gate(), level.cellOf('G'), live);
		} else {
			add(level, new Executioner(), level.cellOf('X'), live);
		}
	}

	private static void add(TrialLevel level, Mob m, int cell, boolean live) {
		if (cell < 0) return;
		m.pos = cell;
		if (live) GameScene.add(m);
		else level.mobs.add(m);
	}

	private static boolean has(TrialLevel level, Class<?> type) {
		for (Mob m : level.mobs) if (m.getClass() == type) return true;
		return false;
	}

	static void spawn(TrialLevel level, ArrayList<Integer> gates, Class<?>[] kinds, Hero hero) {
		if (gates.isEmpty()) return;
		for (int i = 0; i < kinds.length; i++) {
			Mob m = (Mob) com.watabou.utils.Reflection.newInstance((Class) kinds[i]);
			spawnAt(level, m, gates.get(i % gates.size()), hero);
		}
	}

	public static void spawnAt(TrialLevel level, Mob m, int at, Hero hero) {
		int cell = Place.near(level, at, 0, 3, c -> level.passable[c] && Actor.findChar(c) == null);
		if (cell < 0) return;
		m.pos = cell;
		m.state = m.HUNTING;
		GameScene.add(m);
		Gate gate = gate();
		if (gate != null) {
			m.beckon(gate.pos);
			m.aggro(gate);
		} else {
			m.beckon(hero.pos);
		}
		CellEmitter.get(cell).burst(Speck.factory(Speck.WOOL), 4);
	}

	static void vanish(Mob m) {
		CellEmitter.get(m.pos).burst(Speck.factory(Speck.WOOL), 4);
		m.destroy();
		if (m.sprite != null) m.sprite.killAndErase();
	}

	static int foes() {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Foe && m.isAlive()) n++;
		return n;
	}

	static Gate gate() {
		for (Mob m : Dungeon.level.mobs) if (m instanceof Gate && m.isAlive()) return (Gate) m;
		return null;
	}

	static Executioner boss() {
		for (Mob m : Dungeon.level.mobs) if (m instanceof Executioner && m.isAlive()) return (Executioner) m;
		return null;
	}

	/** base dos inimigos das fases */
	public static abstract class Foe extends Mob {
		int low, high, aim, armor;
		String called, about;

		{
			EXP = 10;
			maxLvl = 60;
			state = HUNTING;
		}

		void stats(int hp, int low, int high, int aim, int dodge, int armor, String called, String about) {
			HP = HT = hp;
			this.low = low;
			this.high = high;
			this.aim = aim;
			defenseSkill = dodge;
			this.armor = armor;
			this.called = called;
			this.about = about;
		}

		@Override public int damageRoll() { return Random.NormalIntRange(low, high); }
		@Override public int attackSkill(Char target) { return aim; }
		@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(0, armor); }
		@Override public String name() { return Tr.t(called); }
		@Override public String description() { return Tr.t(about); }
	}

	public static class Gladiator extends Foe {
		{
			spriteClass = BruteSprite.class;
			stats(60, 10, 22, 28, 18, 6, Tr.n("gladiator"), Tr.n("A fighter of the king's arena. He lives for the roar of the crowd."));
		}
	}

	public static class Lancer extends Foe {
		{
			spriteClass = GuardSprite.class;
			stats(50, 8, 20, 30, 16, 8, Tr.n("arena lancer"), Tr.n("Heavy armor and a long reach: he hits you from two tiles away."));
		}

		@Override
		protected boolean canAttack(Char enemy) {
			if (Dungeon.level.distance(pos, enemy.pos) <= 1) return true;
			Ballistica b = new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE);
			return Dungeon.level.distance(pos, enemy.pos) == 2 && b.collisionPos == enemy.pos;
		}
	}

	public static class Champion extends Foe {
		{
			spriteClass = GolemSprite.class;
			stats(160, 18, 34, 30, 14, 12, Tr.n("arena champion"), Tr.n("Undefeated for years. When hurt, he hits much harder."));
			EXP = 30;
			properties.add(Property.MINIBOSS);
		}

		@Override
		public int damageRoll() {
			int d = super.damageRoll();
			return HP * 2 < HT ? d * 4 / 3 : d;
		}
	}

	public static class Raider extends Foe {
		{
			spriteClass = GnollSprite.class;
			stats(20, 6, 12, 24, 12, 2, Tr.n("siege raider"), Tr.n("He wants the gate down and will hack at it until it breaks."));
			EXP = 0;
		}
		@Override protected Char chooseEnemy() { Gate g = gate(); return g != null ? g : super.chooseEnemy(); }
	}

	public static class Breaker extends Foe {
		{
			spriteClass = BruteSprite.class;
			stats(42, 10, 20, 26, 10, 5, Tr.n("gate breaker"), Tr.n("Big and slow to fall. Every blow of his shakes the gate."));
			EXP = 0;
		}
		@Override protected Char chooseEnemy() { Gate g = gate(); return g != null ? g : super.chooseEnemy(); }
	}

	/** este mira no herói na muralha, por cima do fosso */
	public static class Slinger extends Foe {
		{
			spriteClass = GnollTricksterSprite.class;
			stats(16, 4, 9, 26, 14, 1, Tr.n("siege slinger"), Tr.n("He ignores the gate and throws at whoever stands on the wall."));
			EXP = 0;
		}

		@Override
		protected boolean canAttack(Char enemy) {
			return Dungeon.level.distance(pos, enemy.pos) <= 8
					&& new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
		}

		@Override
		protected boolean getCloser(int target) {
			//fica do lado de fora, sem encostar no portão
			return pos / Dungeon.level.width() > 11 && super.getCloser(target);
		}

		@Override protected Char chooseEnemy() { return Dungeon.hero; }
	}

	/** os vultos da nevasca */
	public static class Shade extends Foe {
		{
			spriteClass = WraithSprite.class;
			stats(30, 7, 15, 30, 26, 0, Tr.n("frozen shade"), Tr.n("Someone from the village who never found the way out of the snow."));
			flying = true;
			properties.add(Property.UNDEAD);
		}
	}

	/** o espírito que matou o Espectral: some e reaparece ao lado dele */
	public static class Executioner extends Foe {
		private int wait = 4;
		{
			spriteClass = TormentedSpiritSprite.class;
			stats(190, 14, 28, 32, 22, 6, Tr.n("The Headsman of the Snow"), Tr.n("The spirit that took your life on a winter night. It fades into the blizzard and returns at your side."));
			EXP = 60;
			flying = true;
			state = SLEEPING;
			properties.add(Property.MINIBOSS);
			properties.add(Property.UNDEAD);
		}

		@Override
		protected boolean act() {
			if (state == HUNTING && enemy != null && --wait <= 0 && Dungeon.level.distance(pos, enemy.pos) > 1) {
				int to = Place.near(Dungeon.level, enemy.pos, 1, 1, c -> Dungeon.level.passable[c] && Actor.findChar(c) == null);
				if (to >= 0) {
					CellEmitter.get(pos).burst(ShadowParticle.UP, 8);
					ScrollOfTeleportation.appear(this, to);
					Dungeon.level.occupyCell(this);
					Sample.INSTANCE.play(Assets.Sounds.CURSED);
					wait = 5;
					spend(TICK);
					return true;
				}
			}
			return super.act();
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("wait", wait);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			wait = b.getInt("wait");
		}
	}

	/** o portão da fortaleza: aguenta golpes até cair */
	public static class Gate extends Mob {
		{
			spriteClass = GateSprite.class;
			HP = HT = 400;
			defenseSkill = 0;
			EXP = 0;
			alignment = Alignment.ALLY;
			state = PASSIVE;
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
		}

		@Override
		protected void onAdd() {
			super.onAdd();
			//vida pela do herói, para valer em qualquer nível
			if (Dungeon.hero != null && HT == 400) HP = HT = Math.max(400, 8 * Dungeon.hero.HT);
		}

		@Override protected boolean act() { spend(TICK); return true; }
		@Override public boolean interact(Char c) { return true; }
		@Override protected Char chooseEnemy() { return null; }
		@Override public String name() { return Tr.t("fortress gate"); }
		@Override public String description() { return Tr.t("The only way across the moat. If it breaks, the assault starts over."); }
	}

	public static class GateSprite extends MobSprite {
		public GateSprite() {
			super();
			texture("environment/worlds/tiles_fortress.png");
			TextureFilm frames = new TextureFilm(texture, 16, 16);
			int f = DungeonTileSheet.RAISED_DOOR_LOCKED;
			idle = new Animation(1, true);
			idle.frames(frames, f);
			run = idle.clone();
			attack = idle.clone();
			die = new Animation(8, false);
			die.frames(frames, f);
			play(idle);
		}

		@Override public void turnTo(int from, int to) {}
	}

	/** o rei, no alto da arena, e a torcida: só olham */
	public static abstract class Onlooker extends Mob {
		{
			HP = HT = 1;
			EXP = 0;
			alignment = Alignment.NEUTRAL;
			state = PASSIVE;
			properties.add(Property.IMMOVABLE);
		}

		@Override protected boolean act() { spend(TICK); return true; }
		@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
		@Override public void damage(int dmg, Object src) {}
		@Override public boolean add(com.qsr.customspd.actors.buffs.Buff buff) { return false; }
		@Override public boolean interact(Char c) { return true; }
		@Override protected Char chooseEnemy() { return null; }
		@Override public boolean reset() { return true; }
	}

	public static class King extends Onlooker {
		{ spriteClass = com.qsr.customspd.sprites.KingSprite.class; }
		@Override public String name() { return Tr.t("the arena's king"); }
		@Override public String description() { return Tr.t("He watches every fight without moving a finger."); }
	}

	public static class Watcher extends Onlooker {
		int look = 0;

		{ spriteClass = VillagerSprite.Man.class; }

		@Override
		public CharSprite sprite() {
			switch (look) {
				case 1:  return new VillagerSprite.Woman();
				case 2:  return new VillagerSprite.Boy();
				case 3:  return new VillagerSprite.Farmer();
				case 4:  return new VillagerSprite.Girl();
				default: return new VillagerSprite.Man();
			}
		}

		@Override public String name() { return Tr.t("spectator"); }
		@Override public String description() { return Tr.t("Came to see blood, preferably yours."); }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("look", look);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			look = b.getInt("look");
		}
	}
}
