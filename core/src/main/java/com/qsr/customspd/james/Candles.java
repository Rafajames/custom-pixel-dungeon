package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Ankh;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * As velas do templo (James, 26/12): três velas roubadas estão nos andares 8, 11 e 14, longe da entrada.
 * Quem as devolve à Sacerdotisa ganha um Ankh. O segundo Ankh dela vem no fim da história do amuleto falso (FakeAmulet).
 */
public class Candles {

	private static final int BIT = 1 << 7;
	/** andares (número mostrado) com uma vela cada */
	public static final int[] FLOORS = {8, 11, 14};

	private static boolean taken(Hero hero) { return (Ending.state(hero).questsTaken & BIT) != 0; }
	public static boolean done(Hero hero) { return (Ending.state(hero).questsDone & BIT) != 0; }

	/** conversa com a Sacerdotisa; true se a missão respondeu */
	static boolean talk(final Hero hero) {
		if (done(hero)) return false;
		if (!taken(hero) && !QuestLine.open(hero, QuestLine.VILLAGE, QuestLine.CANDLES)) {
			GameScene.show(new WndMessage(Tr.t(Story.PRIESTESS_INTRO) + "\n\n" + QuestLine.wait(hero, QuestLine.VILLAGE, QuestLine.CANDLES)));
			return true;
		}
		if (!taken(hero)) {
			GameScene.show(new WndOptions(Tr.t("Brígida, the Priestess"),
					Tr.t(Story.PRIESTESS_INTRO) + "\n\n" + Tr.t("There is something else. Three sacred candles were stolen from this temple and taken down, to floors 8, 11 and 14. Bring them back and I will give you an ankh, which returns to life whoever carries it."),
					Tr.t("Accept quest"), Tr.t("Not now")) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) accept(hero);
				}
			});
		} else if (Towns.count(hero, Candle.class) >= FLOORS.length) {
			complete(hero);
			GameScene.show(new WndMessage(Tr.t("Brígida lights the three candles, and the temple glows again.\n\n\"Thank you. Take this ankh. If you fall down there, it will bring you back.\"") + QuestLine.next(hero, QuestLine.VILLAGE, QuestLine.CANDLES)));
		} else {
			GameScene.show(new WndMessage(Tr.t("Brígida: \"The candles are on floors 8, 11 and 14, always far from the stairs. You have %d of 3.\"", Towns.count(hero, Candle.class))));
		}
		return true;
	}

	public static void accept(Hero hero) {
		Ending.state(hero).questsTaken |= BIT;
		GLog.p(Tr.t("Quest accepted."));
	}

	public static void complete(Hero hero) {
		Towns.take(hero, Candle.class, FLOORS.length);
		Ending.state(hero).questsDone |= BIT;
		giveAnkh(hero, false);
	}

	/** o Ankh que a Sacerdotisa dá; abençoado revive na hora, sem derrubar a mochila */
	static void giveAnkh(Hero hero, boolean blessed) {
		Ankh ankh = new Ankh();
		if (blessed) ankh.bless();
		GLog.p(Tr.t("You received: ") + ankh.title());
		if (!ankh.collect()) Dungeon.level.drop(ankh, hero.pos).sprite.drop();
	}

	/** chamado ao chegar num andar (Story.onArrive): põe a vela, uma vez por andar */
	static void onArrive(Level level, int heroPos) {
		Hero hero = Dungeon.hero;
		if (hero == null || !taken(hero) || done(hero)) return;
		int number = Floors.number(Dungeon.levelName);
		Ending.State s = Ending.state(hero);
		for (int i = 0; i < FLOORS.length; i++) {
			if (FLOORS[i] != number || (s.candles & (1 << i)) != 0) continue;
			int cell = far(level, heroPos);
			if (cell < 0) return;
			level.drop(new Candle(), cell);
			s.candles |= 1 << i;
			Game.runOnRenderThread(new Callback() {
				@Override public void call() { GLog.p(Tr.t("You smell burning wax: one of the temple candles is on this floor.")); }
			});
		}
	}

	/** uma casa livre na metade mais distante do andar, onde dá para chegar andando */
	private static int far(Level level, int heroPos) {
		PathFinder.buildDistanceMap(heroPos, level.passable);
		int[] distance = PathFinder.distance.clone();
		int max = 0;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < level.length(); c++) {
			if (distance[c] == Integer.MAX_VALUE || !level.passable[c] || level.solid[c] || level.pit[c] || level.heaps.get(c) != null
					|| level.traps.get(c) != null || level.getTransition(c) != null || level.findMob(c) != null) continue;
			cells.add(c);
			max = Math.max(max, distance[c]);
		}
		ArrayList<Integer> best = new ArrayList<>();
		for (int c : cells) if (distance[c] >= max * 0.6f) best.add(c);
		return best.isEmpty() ? -1 : Random.element(best);
	}

	public static class Candle extends Item {
		{
			image = GeneralAsset.CANDLE;
			unique = true;
			stackable = true;
			levelKnown = true;
			cursedKnown = true;
		}

		@Override public String name() { return Tr.t("temple candle"); }
		@Override public String desc() { return Tr.t("A sacred candle stolen from the village temple. It never melts. The Priestess wants all three back."); }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xFFE9A0); }
	}
}
