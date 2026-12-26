package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

/**
 * O amuleto falso (ideia do James): o chefe do andar 27 deixa um "Amuleto de Yendor". Na vila, a Sacerdotisa
 * tenta purificá-lo e descobre que é falso: a sombra dele a prende. Voltando ao andar 27, o herói acha uma
 * passagem secreta que leva adiante. Um pergaminho no andar 30 liberta a Sacerdotisa.
 *
 * Etapas em Ending.State.fake: 0 nada, 1 amuleto caiu, 2 Sacerdotisa presa, 3 passagem aberta, 4 Sacerdotisa livre.
 */
public class FakeAmulet extends Item {

	public static final int NONE = 0, DROPPED = 1, TRAPPED = 2, PASSAGE = 3, FREE = 4;
	/** andar (número mostrado) do chefe que deixa o amuleto e do pergaminho */
	public static final int SCROLL_FLOOR = 30;

	{
		image = GeneralAsset.AMULET;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override public String name() { return Tr.t("amulet of Yendor"); }
	@Override public String desc() {
		return Tr.t("The legendary amulet! Or so it seems... It weighs less than it should and chills the hand that holds it. Take it to the Priestess, in the village: only she knows how to purify it.");
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }

	public static int stage(Hero hero) {
		return hero == null ? NONE : Ending.state(hero).fake;
	}

	/** a Sacerdotisa está presa pela sombra do amuleto falso */
	public static boolean trapped() {
		int s = stage(Dungeon.hero);
		return s == TRAPPED || s == PASSAGE;
	}

	public static String bossFloor() {
		return Regions.floor(Regions.BOSS[0]);
	}

	static boolean onBossFloor() {
		return Regions.fits() && Dungeon.levelName != null && Dungeon.levelName.equals(bossFloor());
	}

	// ---------- 1: o chefe do andar 27 cai e deixa o amuleto

	/** chamado por Towns.onDeath no chefe da região 1; true = a história tomou conta (sem portal para o povoado ainda) */
	public static boolean bossFell(Mob boss) {
		Ending.State s = Ending.state(Dungeon.hero);
		if (s.fake != NONE) return false;
		s.fake = DROPPED;
		Dungeon.level.drop(new FakeAmulet(), boss.pos).sprite.drop();
		Portal back = Towns.gate(Dungeon.level, -1, Dungeon.hero.pos);
		if (back != null) GameScene.add(back);
		GLog.p(Tr.t("The boss fell and left behind... the Amulet of Yendor?! A portal back to the village has opened."));
		return true;
	}

	/** a saída do andar 27 fica fechada até a Sacerdotisa ser presa e a passagem aparecer */
	public static boolean blocks(LevelTransition t) {
		if (!onBossFloor() || t.type != LevelTransition.Type.REGULAR_EXIT) return false;
		int s = stage(Dungeon.hero);
		if (s != DROPPED && s != TRAPPED) return false;
		GLog.w(s == DROPPED ? Tr.t("Magic seals the way down. Take the amulet to the Priestess, in the village.")
				: Tr.t("The way down is still sealed... but something has changed on this floor. Search the walls."));
		return true;
	}

	// ---------- 2: na vila, a Sacerdotisa tenta purificar e é presa

	/** conversa com a Sacerdotisa; true se a história do amuleto falso respondeu */
	public static boolean talk(final Priestess priestess, final Hero hero) {
		final Ending.State s = Ending.state(hero);
		final FakeAmulet amulet = hero.belongings.getItem(FakeAmulet.class);
		if (s.fake == DROPPED && amulet != null) {
			GameScene.show(new WndOptions(Tr.t("Brígida, the Priestess"),
					Tr.t("The amulet! You found it so soon? Let me purify it before its shadow spreads."),
					Tr.t("Hand over the amulet"), Tr.t("Not yet##ainda")) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) trap(priestess, hero, amulet);
				}
			});
			return true;
		}
		if (s.fake == TRAPPED || s.fake == PASSAGE) {
			final FreeScroll scroll = hero.belongings.getItem(FreeScroll.class);
			if (scroll != null) {
				scroll.detachAll(hero.belongings.backpack);
				s.fake = FREE;
				if (priestess.sprite instanceof Priestess.TrapSprite) ((Priestess.TrapSprite) priestess.sprite).free();
				Fx.burst(priestess.pos, 0xFFFFFF, 16);
				Fx.ring(priestess.pos, 0xFFE9A0, 2f);
				Sample.INSTANCE.play(Assets.Sounds.READ);
				GameScene.show(new WndMessage(Tr.t("You read the Scroll of Liberation. The words burn the shadow, which dissolves into smoke.\n\nBrígida: \"Thank you... That amulet was bait. The real one is much deeper, at the end of the dungeon. When you find it, bring it to me.\"") + "\n\n"
						+ Tr.t("She takes a blessed ankh from the altar: \"You saved me. Let this save you.\"")));
				Candles.giveAnkh(hero, true);
				GLog.p(Tr.t("The Priestess is free!"));
				return true;
			}
			GameScene.show(new WndMessage(Tr.t("Brígida is trapped in a circle of shadow and can barely speak:\n\n\"The amulet was fake... a trap. They say that on floor ") + SCROLL_FLOOR
					+ Tr.t(" there is a scroll able to break this shadow. Bring it to me.\"")));
			return true;
		}
		return false;
	}

	public static void trap(Priestess priestess, Hero hero, FakeAmulet amulet) {
		Ending.State s = Ending.state(hero);
		amulet.detachAll(hero.belongings.backpack);
		s.fake = TRAPPED;
		Fx.vortex(priestess.pos, 0x9944CC, 2.5f);
		Camera.main.shake(3f, 1f);
		Sample.INSTANCE.play(Assets.Sounds.CURSED);
		if (priestess.sprite instanceof Priestess.TrapSprite) ((Priestess.TrapSprite) priestess.sprite).trap();
		GameScene.show(new WndMessage(Tr.t("Brígida begins the ritual... and the amulet dissolves into shadow in her hands!\n\n\"IT'S FAKE! It's a trap!\" The shadow wraps around her and pins her to the temple floor.\n\nSomething clicked down below, on floor ") + Regions.BOSS[0] + Tr.t(". Maybe the trap opened more than this prison.")));
		GLog.n(Tr.t("The Priestess has been imprisoned by the fake amulet's shadow."));
	}

	// ---------- 3 e 4: a passagem secreta no andar 27 e o pergaminho no andar 30

	/** chamado ao chegar num andar (Story.onArrive) */
	static void onArrive(final Level level, int heroPos) {
		if (Dungeon.hero == null || !Regions.fits()) return;
		final Ending.State s = Ending.state(Dungeon.hero);
		if (onBossFloor()) {
			if (s.fake == DROPPED || s.fake == TRAPPED) {
				//o portal de volta para a vila continua lá
				Portal back = Towns.gate(level, -1, heroPos);
				if (back != null) level.mobs.add(back);
			}
			if (s.fake == TRAPPED) openPassage(level, heroPos, s);
		}
		if (s.fake == PASSAGE && (s.fakeFlags & SCROLL_PLACED) == 0
				&& Dungeon.levelName != null && Dungeon.levelName.equals(Regions.floor(SCROLL_FLOOR))) {
			int cell = Place.near(level, heroPos, 4, 14, c -> level.passable[c] && !level.solid[c] && !level.pit[c]
					&& level.heaps.get(c) == null && level.getTransition(c) == null && level.findMob(c) == null);
			if (cell < 0) cell = Place.near(level, heroPos, 1, 30, c -> level.passable[c] && level.heaps.get(c) == null);
			if (cell >= 0) {
				level.drop(new FreeScroll(), cell);
				s.fakeFlags |= SCROLL_PLACED;
				Game.runOnRenderThread(new Callback() {
					@Override public void call() { GLog.p(Tr.t("You sense a light on this floor: the scroll that can free the Priestess is around here.")); }
				});
			}
		}
	}

	static final int SCROLL_PLACED = 1;

	private static void openPassage(Level level, int heroPos, Ending.State s) {
		s.fake = PASSAGE;
		//a região 2 abre agora, com o portal para o povoado
		s.bossDown |= 1;
		for (Mob m : level.mobs.toArray(new Mob[0])) if (m instanceof Portal) level.mobs.remove(m);
		Portal gate = Towns.gate(level, 0, heroPos);
		if (gate != null) level.mobs.add(gate);
		//a passagem secreta: uma escada para baixo surge no chão, perto do herói
		int cell = Place.near(level, heroPos, 2, 6, c -> level.passable[c] && !level.solid[c] && !level.pit[c]
				&& level.map[c] != com.qsr.customspd.levels.Terrain.ENTRANCE && level.heaps.get(c) == null
				&& level.getTransition(c) == null && level.findMob(c) == null && c != heroPos);
		if (cell >= 0 && !Dungeon.layout.getDungeon().get(Dungeon.levelName).getExits().isEmpty()) {
			com.qsr.customspd.levels.Level.set(cell, com.qsr.customspd.levels.Terrain.EXIT, level);
			level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.REGULAR_EXIT, 0));
		}
		s.fakeFlags |= PASSAGE_NOTE;
		com.qsr.customspd.actors.buffs.Buff.affect(Dungeon.hero, Note.class);
	}

	static final int PASSAGE_NOTE = 2;

	/** mostra o aviso da passagem quando o andar já está na tela (no onArrive a tela ainda não existe) */
	public static class Note extends com.qsr.customspd.actors.buffs.Buff {
		{ actPriority = VFX_PRIO; }

		@Override
		public boolean act() {
			detach();
			final LevelTransition exit = passage();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (exit != null) {
						Fx.vortex(exit.cell(), 0x9944CC, 2f);
						Fx.burst(exit.cell(), 0x9944CC, 12);
					}
					Camera.main.shake(2f, 0.7f);
					Sample.INSTANCE.play(Assets.Sounds.ROCKS);
					GameScene.show(new WndMessage(Tr.t("The ground shook and a secret passage opened: a hidden staircase descends into the darkness!\n\nThe shadow that imprisoned the Priestess opened the way. A portal also leads to the town of ") + Tr.t(Towns.NAMES[1]) + Tr.t(". Brígida still needs help: the scroll that frees her is on floor ") + SCROLL_FLOOR + "."));
				}
			});
			return true;
		}
	}

	/** a escada da passagem secreta (a última saída do andar) */
	public static LevelTransition passage() {
		LevelTransition last = null;
		for (LevelTransition t : Dungeon.level.transitions) if (t.type == LevelTransition.Type.REGULAR_EXIT) last = t;
		return last;
	}

	/** o Pergaminho da Libertação, no andar 30: entregue (lido) na Sacerdotisa, quebra a sombra */
	public static class FreeScroll extends Item {
		{
			image = GeneralAsset.SCROLL_BERKANAN;
			unique = true;
			levelKnown = true;
			cursedKnown = true;
		}

		@Override public String name() { return Tr.t("scroll of liberation"); }
		@Override public String desc() {
			return Tr.t("A scroll that glows with its own light. Read before the Priestess, it breaks the shadow that binds her. Return to the village and speak to her.");
		}
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xFFE9A0); }
	}
}
