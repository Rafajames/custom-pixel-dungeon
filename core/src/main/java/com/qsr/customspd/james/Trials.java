package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.ShadowParticle;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.PovoadoLevel;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.TrialLevel;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

/**
 * As fases próprias da 4ª região (James 27/12): cada personagem tem a sua, "como a Druida no bosque", e só
 * quem a vence abre a faixa 4 de talentos (a coroa do 4º chefe dá a armadura e o poder, mais nada).
 *
 * Um morador de Camulodun (só para aquele personagem) dá a missão, abre uma passagem numa parede do 4º andar
 * da Cidade e ela leva a um mapa à parte (levels/TrialLevel). Feitas: Guerreiro (Arena do Rei), Besteiro
 * (Fortaleza) e Espectral (Vila na Neve). Os outros continuam como antes até terem a deles.
 */
public class Trials {

	public enum Trial {
		ARENA("ProvaArena", HeroClass.WARRIOR, Tr.n("King's Arena"),
				Tr.n("Master of the Arena"),
				Tr.n("A warrior who never stepped into the sand is only half a warrior. The king's arena is under this city, and a passage to it will open on floor %d. Survive three rounds of gladiators and you will learn what only the arena teaches."),
				Tr.n("The passage to the arena is on floor %d. Three rounds, warrior. The king is waiting."),
				Tr.n("The king's gladiators are waiting behind the gates. Step into the middle of the sand.")),
		FORTRESS("ProvaFortaleza", HeroClass.ARCHER, Tr.n("The Fortress"),
				Tr.n("Captain of the Wall"),
				Tr.n("My fortress is under siege and I have no marksman left. A passage to it will open on floor %d. Hold the gate from the top of the wall through three assaults, and I will teach you what I know."),
				Tr.n("The passage to the fortress is on floor %d. The gate must not fall."),
				Tr.n("You are on the wall. The enemy will try to break the gate: shoot them across the moat.")),
		SNOW("ProvaNeve", HeroClass.SPECTRAL, Tr.n("Village in the Snow"),
				Tr.n("Woman from the North"),
				Tr.n("I know your face. You died in a village of the north, in the middle of a blizzard. The way back will open on floor %d. Cross the snow and face the spirit that took your life."),
				Tr.n("The way to the village is on floor %d. The one who killed you never left."),
				Tr.n("The village where you died. The blizzard hides everything, and something waits at the far end."));

		/** andar no dungeon.json */
		public final String level;
		public final HeroClass owner;
		public final String title, giver;
		final String offer, reminder, arrival;

		Trial(String level, HeroClass owner, String title, String giver, String offer, String reminder, String arrival) {
			this.level = level;
			this.owner = owner;
			this.title = title;
			this.giver = giver;
			this.offer = offer;
			this.reminder = reminder;
			this.arrival = arrival;
		}

		/** o mapa tem a fase, o povoado e o andar da passagem (os de mod podem não ter) */
		public boolean available() {
			return Dungeon.layout != null && Dungeon.layout.getDungeon().containsKey(level)
					&& Dungeon.layout.getDungeon().containsKey(Towns.KEYS[3]) && Grove.floorName() != null;
		}
	}

	/** a fase do personagem, ou null se ele ainda não tem (ou o mapa não tem) */
	public static Trial of(HeroClass cls) {
		for (Trial t : Trial.values()) if (t.owner == cls && t.available()) return t;
		return null;
	}

	/** a fase que é este andar, ou null */
	public static Trial at(String level) {
		for (Trial t : Trial.values()) if (t.level.equals(level)) return t;
		return null;
	}

	// ---------------- estado ----------------

	public static class State extends Buff {
		{ revivePersists = true; }
		public boolean taken, done;
		public int door = -1;
		public String origin;

		@Override public boolean act() { spend(TICK * 10); return true; }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("taken", taken);
			b.put("done", done);
			b.put("door", door);
			if (origin != null) b.put("origin", origin);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			taken = b.getBoolean("taken");
			done = b.getBoolean("done");
			door = b.getInt("door");
			origin = b.contains("origin") ? b.getString("origin") : null;
		}
	}

	public static State state(Hero hero) {
		State s = hero.buff(State.class);
		return s != null ? s : Buff.affect(hero, State.class);
	}

	public static boolean done(Hero hero) {
		State s = hero.buff(State.class);
		return s != null && s.done;
	}

	/** venceu a fase: abre a faixa 4 */
	public static void win(Hero hero) {
		State s = state(hero);
		if (s.done) return;
		s.done = true;
		if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 14);
		Sample.INSTANCE.play(Assets.Sounds.MASTERY);
		GLog.p(Tr.t("The fourth row of talents is open!"));
		Buff.detach(hero, Fight.class);
	}

	// ---------------- o morador de Camulodun ----------------

	public static void populate(PovoadoLevel level) {
		if (Dungeon.hero == null || of(Dungeon.hero.heroClass) == null) return;
		int cell = level.cellOf('A');
		if (cell < 0) return;
		Giver g = new Giver();
		g.trial = of(Dungeon.hero.heroClass);
		g.pos = cell;
		level.mobs.add(g);
	}

	public static class Giver extends Villager {
		Trial trial = Trial.ARENA;
		{
			spriteClass = VillagerSprite.Man.class;
			properties.add(Property.IMMOVABLE);
		}

		@Override String label() { return Tr.t(trial.giver); }
		@Override int range() { return 0; }
		@Override public String[] lines() { return Tr.all(Tr.n("What you learned down there stays with you.")); }

		@Override
		public com.qsr.customspd.sprites.CharSprite sprite() {
			switch (trial) {
				case FORTRESS: return new VillagerSprite.Woman();
				case SNOW:     return new VillagerSprite.Elder();
				default:       return new VillagerSprite.Man();
			}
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

		private void talk(Hero hero) {
			final State s = state(hero);
			if (s.done) {
				GameScene.show(new WndMessage(label() + ": " + lines()[0]));
			} else if (!s.taken) {
				GameScene.show(new WndOptions(label(), Tr.t(trial.offer, Grove.floorNumber()), Tr.t("Accept quest"), Tr.t("Not now")) {
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						s.taken = true;
						GLog.p(Tr.t("Quest accepted."));
					}
				});
			} else {
				GameScene.show(new WndMessage(label() + ": " + Tr.t(trial.reminder, Grove.floorNumber())));
			}
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("trial", trial);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			trial = b.getEnum("trial", Trial.class);
		}
	}

	// ---------------- a passagem e a fase ----------------

	/** chegada num andar: abre a passagem no da Cidade, ou começa a fase */
	public static void onArrive(Level level) {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		Trial trial = of(hero.heroClass);
		if (trial == null) return;
		State s = hero.buff(State.class);
		if (trial.level.equals(Dungeon.levelName)) {
			if (state(hero).done) return;
			//saiu no meio: a fase recomeça
			for (Mob m : level.mobs.toArray(new Mob[0])) {
				if (m instanceof TrialMobs.Foe || m instanceof TrialMobs.Gate) level.mobs.remove(m);
			}
			Buff.detach(hero, Fight.class);
			TrialMobs.setUp((TrialLevel) level, trial, false);
			Buff.affect(hero, Fight.class);
			GLog.i(Tr.t(trial.arrival));
			return;
		}
		if (s == null || !s.taken || s.done || !Dungeon.levelName.equals(Grove.floorName())) return;
		if (s.door >= 0 && Dungeon.levelName.equals(s.origin) && level.passable[s.door]) {
			GLog.p(Tr.t("The passage is still open on this floor."));
			return;
		}
		int door = Grove.pickDoor(level);
		if (door < 0) return;
		Level.set(door, Terrain.HIGH_GRASS, level);
		level.mapped[door] = true;
		s.door = door;
		s.origin = Dungeon.levelName;
		GLog.p(Tr.t("A hidden passage has opened in a wall of this floor."));
	}

	/** o herói pisou na passagem */
	public static void onStep(Char ch) {
		if (!(ch instanceof Hero) || Dungeon.levelName == null) return;
		final Trial trial = of(((Hero) ch).heroClass);
		State s = ((Hero) ch).buff(State.class);
		if (trial == null || s == null || !s.taken || s.done || s.door != ch.pos || !Dungeon.levelName.equals(s.origin)) return;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(Tr.t(trial.title), Tr.t("A passage hidden in the wall. Your trial is on the other side."),
						Tr.t("Enter"), Tr.t("Not now")) {
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						InterlevelScene.mode = InterlevelScene.Mode.RETURN;
						InterlevelScene.returnLevel = trial.level;
						InterlevelScene.returnPos = -1;
						Game.switchScene(InterlevelScene.class);
					}
				});
			}
		});
	}

	/** a entrada da fase volta para a passagem */
	public static boolean blockTransition(LevelTransition t) {
		if (at(Dungeon.levelName) == null || Dungeon.hero == null) return false;
		State s = state(Dungeon.hero);
		boolean back = s.origin != null && Dungeon.layout.getDungeon().containsKey(s.origin);
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = back ? s.origin : Dungeon.layout.getStart();
		InterlevelScene.returnPos = back ? s.door : -1;
		Game.switchScene(InterlevelScene.class);
		return true;
	}

	/** o andamento da fase, no herói: um passo por turno */
	public static class Fight extends Buff {
		{ actPriority = BUFF_PRIO - 1; }
		/** ondas já soltas (arena e fortaleza) ou emboscadas já disparadas, um bit cada (neve) */
		public int wave = 0, sprung = 0, pause = 3;

		@Override
		public boolean act() {
			Trial trial = at(Dungeon.levelName);
			if (trial == null || !(Dungeon.level instanceof TrialLevel)) {
				detach();
				return true;
			}
			TrialLevel level = (TrialLevel) Dungeon.level;
			Hero hero = (Hero) target;
			switch (trial) {
				case ARENA:    arena(level, hero); break;
				case FORTRESS: fortress(level, hero); break;
				default:       snow(level, hero);
			}
			spend(TICK);
			return true;
		}

		private void arena(TrialLevel level, Hero hero) {
			//começa quando ele pisa na areia
			if (wave == 0 && hero.pos / level.width() > 10) return;
			if (TrialMobs.foes() > 0) return;
			if (wave >= TrialMobs.ARENA_WAVES.length) {
				GLog.p(Tr.t("The crowd roars your name! The king rises and salutes you."));
				win(hero);
				return;
			}
			if (pause-- > 0) return;
			pause = 2;
			GLog.w(Tr.t("Round %d of %d!", wave + 1, TrialMobs.ARENA_WAVES.length));
			TrialMobs.spawn(level, level.cellsOf('s'), TrialMobs.ARENA_WAVES[wave], hero);
			wave++;
		}

		private void fortress(TrialLevel level, Hero hero) {
			TrialMobs.Gate gate = TrialMobs.gate();
			if (gate == null) {
				GLog.n(Tr.t("The gate fell! The captain raises a new one and the assault starts over."));
				for (Mob m : level.mobs.toArray(new Mob[0])) {
					if (m instanceof TrialMobs.Foe) TrialMobs.vanish(m);
				}
				TrialMobs.setUp(level, Trial.FORTRESS, true);
				wave = 0;
				pause = 3;
				return;
			}
			if (TrialMobs.foes() > 0) return;
			if (wave >= TrialMobs.SIEGE_WAVES.length) {
				GLog.p(Tr.t("The siege is broken and the gate still stands!"));
				win(hero);
				return;
			}
			if (pause-- > 0) return;
			pause = 2;
			GLog.w(Tr.t("Assault %d of %d!", wave + 1, TrialMobs.SIEGE_WAVES.length));
			TrialMobs.spawn(level, level.cellsOf('s'), TrialMobs.SIEGE_WAVES[wave], hero);
			wave++;
		}

		private void snow(TrialLevel level, Hero hero) {
			//as emboscadas: os vultos saem de dentro das casas quando ele chega perto
			int i = 0;
			for (int cell : level.cellsOf('s')) {
				if ((sprung & (1 << i)) == 0 && level.distance(hero.pos, cell) <= 3) {
					sprung |= 1 << i;
					TrialMobs.spawnAt(level, new TrialMobs.Shade(), cell, hero);
					CellEmitter.get(cell).burst(ShadowParticle.UP, 6);
					Sample.INSTANCE.play(Assets.Sounds.CURSED, 0.6f);
				}
				i++;
			}
			if (TrialMobs.boss() == null) {
				GLog.p(Tr.t("The blizzard stops. The one who killed you is gone, and you remember who you were."));
				win(hero);
			}
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("wave", wave);
			b.put("sprung", sprung);
			b.put("pause", pause);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			wave = b.getInt("wave");
			sprung = b.getInt("sprung");
			pause = b.getInt("pause");
		}
	}
}
