package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.particles.ShadowParticle;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.scrolls.ScrollOfRemoveCurse;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Sanctum;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * A história do jogo: Sir Aldric (o guarda da vila, hoje o Cavaleiro Caído), a irmã dele, a Sacerdotisa Brígida,
 * as cinco pessoas para resgatar (uma por região) e o final no Santuário Partido.
 * Plano aprovado pelo James em 12/12/2026 (documento "História e final do Abyss Pixel Dungeon").
 */
public class Story {

	// ---------- textos

	public static final String PRIESTESS_INTRO =
			Tr.n("My brother, Sir Aldric, was the guard of this village. He went down after the Amulet of Yendor and never came back. Since then, people from here have been vanishing down there. Bring me the amulet and I will put an end to this shadow.");

	static final String RITUAL =
			Tr.n("Brígida raises the amulet and begins the purification. The temple runes light up...\n\nSuddenly the amulet releases threads of shadow that wrap around her. The ground vanishes beneath your feet and everything turns purple. You are being pulled to another place.");

	static final String ARRIVAL =
			Tr.n("A cold stone chamber, outside the world. Up above, Brígida is bound to the altar, wrapped in the amulet's shadow. A barrier of crystals blocks the way to her.\n\nBetween you and the altar, a huge suit of armor rises. You know those purple eyes from the drawings in the village: it is Sir Aldric.");

	static final String ALDRIC_FALLS =
			Tr.n("The armor falls to its knees. For a moment the purple light fades from its eyes.\n\nAldric: \"I... tried to keep the amulet away from her. It devoured me from within. Save my sister. Don't let it take anyone else.\"\n\nThe crystals of the barrier crack and crumble.");

	static final String ALDRIC_ALL =
			Tr.n("\n\nAldric looks at you: \"Eila, Cadoc, Ronan, Ysolde... you brought them all back. And Tam... tell him that I remembered.\"");

	static final String FREED =
			Tr.n("You break the threads of shadow. Brígida falls into your arms, weak but alive. The amulet pulses feebly on the altar.\n\nBrígida: \"He was still in there, wasn't he? Thank you for bringing him back, even if only for a moment.\"");

	// ---------- o ritual (vila -> Santuário)

	public static boolean sanctumExists() {
		return Dungeon.layout != null && Dungeon.layout.getDungeon().containsKey(Sanctum.NAME);
	}

	/** a Sacerdotisa começa o ritual; o amuleto a prende e leva todos para o Santuário */
	static void ritual(final Hero hero, final int priestessPos) {
		Fx.vortex(priestessPos, 0x9944CC, 2.5f);
		Camera.main.shake(3f, 1f);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		GameScene.show(new WndOptions(Tr.t("The ritual"), Tr.t(RITUAL), "...") {
			@Override
			protected void onSelect(int index) {
				Ending.state(hero).ritual = true;
				InterlevelScene.mode = InterlevelScene.Mode.RETURN;
				InterlevelScene.returnLevel = Sanctum.NAME;
				InterlevelScene.returnPos = Sanctum.start();
				Game.switchScene(InterlevelScene.class);
			}
		});
	}

	/** volta para a vila (depois da escolha final, se o jogador continuar) */
	public static void backToTown() {
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = "Town";
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}

	/** chamado ao chegar num andar (Dungeon.switchLevel) */
	public static void onArrive(Level level, int heroPos) {
		if (Dungeon.hero == null) return;
		if (level instanceof Sanctum) {
			Ending.State s = Ending.state(Dungeon.hero);
			if (!s.defeated && !s.sanctumSeen) {
				s.sanctumSeen = true;
				Game.runOnRenderThread(new Callback() {
					@Override public void call() { GameScene.show(new WndMessage(Tr.t(ARRIVAL))); }
				});
			}
			return;
		}
		Captive.ensure(level, heroPos);
		Rescued.ensureInTown(level, heroPos);
		FakeAmulet.onArrive(level, heroPos);
		Candles.onArrive(level, heroPos);
	}

	/** o Cavaleiro Caído morreu no Santuário: a barreira cai e Aldric fala */
	static void guardianFell() {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m instanceof Barrier) {
				Fx.burst(m.pos, 0xC080FF, 10);
				m.die(null);
			}
		}
		Hero hero = Dungeon.hero;
		String text = Tr.t(ALDRIC_FALLS) + (Ending.state(hero).rescued == ALL ? Tr.t(ALDRIC_ALL) : "");
		GameScene.show(new WndMessage(text));
		GLog.p(Tr.t("The barrier has fallen. Go to Brígida, at the altar."));
	}

	// ---------- a Sacerdotisa presa no altar

	public static class Bound extends NPC {

		{
			spriteClass = BoundSprite.class;
			properties.add(Property.IMMOVABLE);
		}

		@Override public String name() { return Tr.t("Brígida, the Priestess"); }
		@Override public String description() {
			return Ending.state(Dungeon.hero).freed ? Tr.t("The village Priestess, free from the shadow.")
					: Tr.t("Bound to the altar, wrapped in the amulet's shadow.");
		}
		@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
		@Override protected Char chooseEnemy() { return null; }
		@Override public void damage(int dmg, Object src) {}
		@Override public boolean add(Buff buff) { return false; }
		@Override public boolean reset() { return true; }
		@Override protected boolean act() { spend(TICK); return true; }

		@Override
		public boolean interact(Char c) {
			if (c != Dungeon.hero) return true;
			final Hero hero = Dungeon.hero;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Ending.State s = Ending.state(hero);
					if (!s.defeated) {
						GameScene.show(new WndMessage(Tr.t("Brígida can barely speak: \"Aldric... he is no longer himself. Be careful!\"")));
					} else if (!s.freed) {
						s.freed = true;
						if (sprite instanceof BoundSprite) ((BoundSprite) sprite).release();
						Fx.burst(pos, 0xFFFFFF, 14);
						GameScene.show(new WndOptions("Brígida", Tr.t(FREED), Tr.t("Continue")) {
							@Override protected void onSelect(int index) {
								if (s.purified == 0) Ending.chooseFate(hero);
								else Ending.chooseEnd(hero);
							}
						});
					} else if (s.purified == 0) {
						Ending.chooseFate(hero);
					} else {
						Ending.chooseEnd(hero);
					}
				}
			});
			return true;
		}
	}

	public static class BoundSprite extends VillagerSprite.Priestess {
		private Emitter aura;

		@Override
		public void link(Char ch) {
			super.link(ch);
			if (Dungeon.hero != null && !Ending.state(Dungeon.hero).freed) {
				hardlight(0.75f, 0.5f, 1f);
				aura = emitter();
				aura.pour(ShadowParticle.UP, 0.08f);
			}
		}

		void release() {
			resetColor();
			if (aura != null) aura.on = false;
		}

		@Override
		public void kill() {
			super.kill();
			if (aura != null) aura.on = false;
		}
	}

	// ---------- a barreira de cristais (cai quando o Cavaleiro morre)

	public static class Barrier extends Mob {
		{
			spriteClass = FixedSprite.CrystalSprite.class;
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
			EXP = 0;
			state = PASSIVE;
			alignment = Alignment.NEUTRAL;
			HP = HT = 1;
		}
		@Override public String name() { return Tr.t("Crystal barrier"); }
		@Override public String description() { return Tr.t("Crystals of the amulet's shadow. They only fall when the Fallen Knight dies."); }
		@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
		@Override public void damage(int dmg, Object src) {}
		@Override public boolean add(Buff buff) { return false; }
		@Override protected boolean act() { spend(TICK); return true; }
		@Override public void beckon(int cell) {}
	}

	// ---------- resgates: uma pessoa por região

	public static final int EILA = 0, CADOC = 1, RONAN = 2, YSOLDE = 3, TAM = 4;
	public static final int ALL = 31;
	/** andar (número mostrado) de cada resgate: Colmeia, Prisão, Gelo, Torres, Vazio */
	public static final int[] FLOORS = {10, 30, 61, 87, 119};
	static final String[] NAMES = {"Eila", Tr.n("Brother Cadoc"), "Ronan", "Ysolde", "Tam"};
	static final String[] FOUND = {
			Tr.n("An unconscious young woman, trapped in a thick web. It's Eila, the daughter of the village fisherman."),
			Tr.n("A gaunt monk, locked in a filthy cell. He can barely open his eyes."),
			Tr.n("A miner frozen inside a block of ice. He is still breathing, slowly."),
			Tr.n("A mage passed out inside a barrier of light that flickers on and off."),
			Tr.n("A young man with the village shield, lying in a pool of blood. It's Tam, Aldric's squire."),
	};
	static final String[] ACTION = {Tr.n("Cut the web"), Tr.n("Open the cell"), Tr.n("Break the ice"), Tr.n("Dispel the barrier"), Tr.n("Help Tam")};
	static final String[] TELL = {
			Tr.n("Eila: \"Thank you! I saw Sir Aldric come down here, years ago. He had a purple light in his chest... I'll go back to the village.\""),
			Tr.n("Cadoc: \"The amulet chooses a guardian and slowly devours their soul. That is what the ancients wrote. May the gods protect Aldric.\" He hands you a scroll and vanishes in a flash of light."),
			Tr.n("Ronan: \"I fought beside Aldric here in the ice. In the end he no longer recognized anyone, not even me.\" He gives you a forge stone and returns to the surface."),
			Tr.n("Ysolde: \"Did you know the Priestess is Aldric's sister? She knows more than she told you. Be careful with the ritual.\" She gives you a scroll and teleports away."),
			Tr.n("Tam coughs up blood: \"It's over for me... Take his journal. Aldric is still fighting inside that armor. Don't leave... his sister... alone.\" Tam closes his eyes and doesn't wake again."),
	};

	public static Item reward(int who) {
		switch (who) {
			case EILA: return new PotionOfHealing().quantity(2);
			case CADOC: return new ScrollOfRemoveCurse();
			case RONAN: return new Fragments().quantity(15);
			case YSOLDE: return new ScrollOfUpgrade();
			default: return null;
		}
	}

	static boolean rescued(int who) {
		return Dungeon.hero != null && (Ending.state(Dungeon.hero).rescued & (1 << who)) != 0;
	}

	static int whoHere(String levelName) {
		if (levelName == null || !Floors.common(levelName)) return -1;
		int n = Floors.number(levelName);
		for (int i = 0; i < FLOORS.length; i++) if (FLOORS[i] == n) return i;
		return -1;
	}

	/** a pessoa presa, no andar dela, até ser resgatada */
	public static abstract class Captive extends NPC {
		{
			properties.add(Property.IMMOVABLE);
		}
		abstract int who();

		@Override public String name() { return Tr.t(NAMES[who()]); }
		@Override public String description() { return Tr.t(FOUND[who()]) + " " + RescueTasks.task(who()); }
		@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
		@Override protected Char chooseEnemy() { return null; }
		@Override public void damage(int dmg, Object src) {}
		@Override public boolean add(Buff buff) { return false; }
		@Override public boolean reset() { return true; }
		@Override
		protected boolean act() {
			//fogo encostado derrete o gelo de Ronan sozinho
			if (who() == RONAN && ice < RescueTasks.ICE_HITS && RescueTasks.fireNear(pos)) {
				melt();
				GLog.p(Tr.t("The fire melted the ice around Ronan!"));
			}
			spend(TICK);
			return true;
		}

		/** golpes já dados no gelo de Ronan (5 = livre) */
		public int ice;

		void melt() {
			ice = RescueTasks.ICE_HITS;
			if (sprite instanceof FrozenMan) ((FrozenMan) sprite).melt();
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("ice", ice);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			ice = bundle.getInt("ice");
		}

		static void ensure(Level level, int heroPos) {
			int who = whoHere(Dungeon.levelName);
			if (who < 0 || rescued(who)) return;
			for (Mob m : level.mobs) if (m instanceof Captive) return;
			Captive c = make(who);
			int entrance = level.getTransition(null) == null ? heroPos : level.getTransition(null).cell();
			//longe da chegada, num canto livre
			for (int t = 0; t < 400 && c.pos < 0; t++) {
				int cell = Random.Int(level.length());
				if (Place.roomy(level, cell, heroPos) && RescueTasks.fits(level, who, cell) && level.distance(cell, entrance) >= 10 - t / 50) c.pos = cell;
			}
			if (c.pos < 0) c.pos = Place.near(level, entrance, 2, 12, cell -> Place.roomy(level, cell, heroPos) && RescueTasks.fits(level, who, cell));
			if (c.pos < 0) return;
			level.mobs.add(c);
			RescueTasks.setUp(level, c, heroPos);
		}

		public static Captive make(int who) {
			switch (who) {
				case EILA: return new CaptiveEila();
				case CADOC: return new CaptiveCadoc();
				case RONAN: return new CaptiveRonan();
				case YSOLDE: return new CaptiveYsolde();
				default: return new CaptiveTam();
			}
		}

		{
			pos = -1;
		}

		@Override
		public boolean interact(Char c) {
			if (c != Dungeon.hero) return true;
			final Hero hero = Dungeon.hero;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndOptions(name(), description(), RescueTasks.action(Captive.this), Tr.t("Not now")) {
						@Override protected void onSelect(int index) {
							if (index == 0 && RescueTasks.ready(Captive.this, hero)) rescue(hero);
						}
					});
				}
			});
			return true;
		}

		void rescue(Hero hero) {
			final int who = who();
			Ending.state(hero).rescued |= 1 << who;
			Item item = reward(who);
			if (item != null && !item.collect()) Dungeon.level.drop(item, hero.pos).sprite.drop();
			RescueTasks.release(this);
			GameScene.show(new WndMessage(Tr.t(TELL[who])));
			if (who == TAM) {
				GLog.n(Tr.t("Tam is dead. You keep Aldric's journal."));
				destroy();
				if (sprite != null) sprite.die();
			} else {
				GLog.p(Tr.t(NAMES[who]) + Tr.t(" was saved and returns to the village."));
				Fx.vortex(pos, 0x7B3FE4, 1.2f);
				destroy();
				if (sprite != null) sprite.killAndErase();
			}
		}
	}

	public static class CaptiveEila extends Captive { { spriteClass = LyingGirl.class; } @Override int who() { return EILA; } }
	public static class CaptiveCadoc extends Captive { { spriteClass = LyingElder.class; } @Override int who() { return CADOC; } }
	public static class CaptiveRonan extends Captive { { spriteClass = FrozenMan.class; } @Override int who() { return RONAN; } }
	public static class CaptiveYsolde extends Captive { { spriteClass = LyingWoman.class; } @Override int who() { return YSOLDE; } }
	public static class CaptiveTam extends Captive { { spriteClass = LyingBoy.class; } @Override int who() { return TAM; } }

	/** deitado no chão (desacordado) */
	static void lie(CharSprite s) {
		s.origin.set(s.width / 2, s.height / 2);
		s.angle = 90;
	}

	public static class LyingGirl extends VillagerSprite.Girl {
		@Override public void link(Char ch) { super.link(ch); lie(this); tint(0.85f, 0.85f, 0.85f, 0.35f); }
	}
	public static class LyingElder extends VillagerSprite.Elder {
		@Override public void link(Char ch) { super.link(ch); lie(this); }
	}
	public static class FrozenMan extends VillagerSprite.Man {
		boolean frozen;
		@Override
		public void link(Char ch) {
			super.link(ch);
			if (ch instanceof Captive && ((Captive) ch).ice >= RescueTasks.ICE_HITS) return;
			frozen = true;
			hardlight(0.55f, 0.8f, 1.2f);
			RescueTasks.ice(this);
		}
		void melt() {
			if (!frozen) return;
			frozen = false;
			resetColor();
			paused = false;
			RescueTasks.uncover(this);
			com.qsr.customspd.effects.Splash.at(center(), 0xCCEEFF, 12);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		}
		@Override public void update() { super.update(); if (frozen && curAnim == idle) paused = true; }
	}
	public static class LyingWoman extends VillagerSprite.Woman {
		@Override
		public void link(Char ch) {
			super.link(ch);
			lie(this);
			if (Dungeon.level != null && RescueTasks.alive(RescueTasks.RuneCrystal.class) > 0) {
				hardlight(0.9f, 0.7f, 1.1f);
				RescueTasks.Overlay o = RescueTasks.under(this, GeneralAsset.JAMES_RUNE_CIRCLE);
				if (o != null) o.hardlight(0.75f, 0.45f, 1.3f);
			}
		}
	}
	public static class LyingBoy extends VillagerSprite.Boy {
		@Override public void link(Char ch) { super.link(ch); lie(this); tint(0.6f, 0f, 0f, 0.25f); RescueTasks.under(this, GeneralAsset.JAMES_BLOOD_POOL); }
	}

	/** quem foi salvo mora na vila e conta o que sabe */
	public static abstract class Rescued extends Villager {
		abstract int who();
		@Override String label() { return Tr.t(NAMES[who()]); }
		@Override int range() { return 2; }
		@Override public String description() { return Tr.t("You saved this person in the dungeon."); }

		static void ensureInTown(Level level, int heroPos) {
			if (!"Town".equals(Dungeon.levelName)) return;
			for (int who = EILA; who <= YSOLDE; who++) {
				if (!rescued(who)) continue;
				boolean here = false;
				for (Mob m : level.mobs) if (m instanceof Rescued && ((Rescued) m).who() == who) here = true;
				if (here) continue;
				Rescued r = who == EILA ? new RescuedEila() : who == CADOC ? new RescuedCadoc() : who == RONAN ? new RescuedRonan() : new RescuedYsolde();
				int cell = Place.near(level, level.getTransition(null).cell(), 3, 12, c -> Place.roomy(level, c, heroPos) && Actor.findChar(c) == null);
				if (cell < 0) continue;
				r.pos = cell;
				level.mobs.add(r);
			}
		}
	}

	public static class RescuedEila extends Rescued {
		{ spriteClass = VillagerSprite.Girl.class; }
		@Override int who() { return EILA; }
		@Override public String[] lines() { return new String[]{
				Tr.t("I still dream of those webs. Thank you for getting me out of there."),
				Tr.t("My father cried when he saw me. You are always welcome in our home."),
				Tr.t("Sir Aldric had a purple light in his chest. It was the amulet, I'm sure of it.")}; }
	}
	public static class RescuedCadoc extends Rescued {
		{ spriteClass = VillagerSprite.Elder.class; }
		@Override int who() { return CADOC; }
		@Override public String[] lines() { return new String[]{
				Tr.t("The ancients called the amulet \"the one that chooses\". It always wants a guardian."),
				Tr.t("I pray for Aldric every night. And for you too."),
				Tr.t("If the Priestess begins the ritual, stay close to her.")}; }
	}
	public static class RescuedRonan extends Rescued {
		{ spriteClass = VillagerSprite.Man.class; }
		@Override int who() { return RONAN; }
		@Override public String[] lines() { return new String[]{
				Tr.t("My fingers still haven't warmed up properly."),
				Tr.t("Aldric saved me once down there. Later, he no longer recognized me."),
				Tr.t("If you find Tam, his squire, tell him I'm alive.")}; }
	}
	public static class RescuedYsolde extends Rescued {
		{ spriteClass = VillagerSprite.Woman.class; }
		@Override int who() { return YSOLDE; }
		@Override public String[] lines() { return new String[]{
				Tr.t("The amulet's magic doesn't purify: it binds. Be careful."),
				Tr.t("Brígida and Aldric grew up in this village. She never stopped waiting for him."),
				Tr.t("I'm studying a way to weaken the shadow. Come back later.")}; }
	}

	// ---------- salvar o estado (campos ficam em Ending.State)

	static void store(Ending.State s, Bundle b) {
		b.put("ritual", s.ritual);
		b.put("freed", s.freed);
		b.put("sanctumSeen", s.sanctumSeen);
		b.put("rescued", s.rescued);
	}

	static void restore(Ending.State s, Bundle b) {
		s.ritual = b.getBoolean("ritual");
		s.freed = b.getBoolean("freed");
		s.sanctumSeen = b.getBoolean("sanctumSeen");
		s.rescued = b.getInt("rescued");
	}
}
