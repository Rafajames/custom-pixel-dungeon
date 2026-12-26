package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.buffs.Recharging;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.food.Food;
import com.qsr.customspd.items.journal.AlchemyPage;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A alquimista da vila inicial: três missões em sequência, na fila de {@link QuestLine} (bits 9, 10 e 11 de
 * {@link Ending.State}). Recompensas: bebidas e páginas do guia de alquimia (receitas).
 */
public class Alquimista {

	static final int FRUITS = QuestLine.ALCHEMIST_1, POTIONS = QuestLine.ALCHEMIST_2, GOLD = QuestLine.ALCHEMIST_3;
	static final int FRUIT_AMOUNT = 3, POTION_KINDS = 3, GOLD_AMOUNT = 800;

	/** a missão que ela oferece agora: a primeira das três ainda não cumprida, ou -1 */
	static int offered(Hero hero) {
		Ending.State s = Ending.state(hero);
		for (int id = FRUITS; id <= GOLD; id++) if ((s.questsDone & (1 << id)) == 0) return id;
		return -1;
	}

	/** fala com ela; true se a conversa foi tratada aqui */
	public static boolean talk(final Hero hero, String label) {
		if (!QuestLine.ALCHEMIST) return false;
		final int id = offered(hero);
		final Ending.State s = Ending.state(hero);
		if (id < 0) {
			GameScene.show(new WndMessage(label + ": " + Tr.t("Milkshakes are for travelers. Potions are for when you need them.")));
			return true;
		}
		if (!QuestLine.open(hero, QuestLine.VILLAGE, id)) {
			GameScene.show(new WndMessage(label + ": " + QuestLine.wait(hero, QuestLine.VILLAGE, id)));
			return true;
		}
		if ((s.questsTaken & (1 << id)) == 0) {
			GameScene.show(new WndOptions(label, ask(id), Tr.t("Accept quest"), Tr.t("Not now")) {
				@Override protected void onSelect(int index) {
					if (index != 0) return;
					s.questsTaken |= 1 << id;
					GLog.p(Tr.t("Quest accepted."));
				}
			});
			return true;
		}
		if (have(hero, id) >= amount(id)) {
			complete(hero, id);
			GameScene.show(new WndMessage(label + ": " + thanks(id) + QuestLine.next(hero, QuestLine.VILLAGE, id)));
		} else {
			GameScene.show(new WndMessage(label + ": " + Tr.t("Not yet. ") + progress(hero, id) + "\n\n" + ask(id)));
		}
		return true;
	}

	/** teste automático (vitrine alquimista): pegar, cumprir, receber, passar para a próxima e bebida com outra ativa */
	public static String selfTest(Hero hero) {
		Ending.State s = Ending.state(hero);
		s.questsTaken |= 1 << FRUITS;
		Comidas.Banana fruit = new Comidas.Banana();
		fruit.quantity(FRUIT_AMOUNT);
		fruit.collect();
		if (have(hero, FRUITS) < FRUIT_AMOUNT) return "FAIL alchemist: fruits not counted";
		complete(hero, FRUITS);
		if ((s.questsDone & (1 << FRUITS)) == 0) return "FAIL alchemist: quest not marked done";
		if (Towns.count(hero, Comidas.Fruit.class) != 0) return "FAIL alchemist: fruits not taken";
		if (offered(hero) != POTIONS) return "FAIL alchemist: next quest is not the potions one";
		Bebidas.Milkshake shake = new Bebidas.Milkshake();
		shake.execute(hero, Food.AC_EAT);
		if (hero.buff(Bebidas.Ativa.class) == null) return "FAIL alchemist: drink effect not active";
		Bebidas.Coffee coffee = new Bebidas.Coffee();
		coffee.execute(hero, Food.AC_EAT);
		if (hero.buff(Recharging.class) != null) return "FAIL alchemist: two drinks with effects at once";
		return "OK alchemist: quest taken, done, paid and handed on; one drink effect at a time";
	}

	static int amount(int id) {
		return id == FRUITS ? FRUIT_AMOUNT : id == POTIONS ? POTION_KINDS : GOLD_AMOUNT;
	}

	static int have(Hero hero, int id) {
		if (id == FRUITS) return Towns.count(hero, Comidas.Fruit.class);
		if (id == POTIONS) return kinds(hero).size();
		return Dungeon.gold;
	}

	/** tipos diferentes de poção na mochila */
	static ArrayList<Class<?>> kinds(Hero hero) {
		ArrayList<Class<?>> list = new ArrayList<>();
		for (Item i : hero.belongings.backpack) {
			if (i instanceof Potion && !list.contains(i.getClass())) list.add(i.getClass());
		}
		return list;
	}

	static String ask(int id) {
		if (id == FRUITS) return Tr.t("Travelers who pass through here are always thirsty. Bring me 3 fruits and I'll mix you a drink from what I know.");
		if (id == POTIONS) return Tr.t("I'm learning what each potion does. Bring me one potion of each of 3 different kinds, and I'll give you a page from my guide.");
		return Tr.t("A traveling master is selling a rare recipe for 800 gold. Give me the gold and I'll share the recipe with you.");
	}

	static String thanks(int id) {
		if (id == FRUITS) return Tr.t("Thank you! Take this drink, it will do you good.");
		if (id == POTIONS) return Tr.t("Excellent. Now you know more than most. Here is a page of my guide.");
		return Tr.t("The gold is well spent. Here is the rare recipe.");
	}

	static String progress(Hero hero, int id) {
		int n = Math.max(0, Math.min(amount(id), have(hero, id)));
		if (id == GOLD) return Tr.t("You have %1$d gold.", Dungeon.gold);
		return Tr.t("You have %1$d of %2$d.", n, amount(id));
	}

	static void complete(Hero hero, int id) {
		Ending.state(hero).questsDone |= 1 << id;
		if (id == FRUITS) Towns.take(hero, Comidas.Fruit.class, FRUIT_AMOUNT);
		if (id == POTIONS) {
			ArrayList<Class<?>> k = kinds(hero);
			for (int i = 0; i < POTION_KINDS && i < k.size(); i++) Towns.take(hero, k.get(i), 1);
		}
		if (id == GOLD) Dungeon.gold -= GOLD_AMOUNT;
		if (id == FRUITS) {
			switch (Random.Int(4)) {
				case 0: give(new Bebidas.Milkshake()); break;
				case 1: give(new Bebidas.Vitamin()); break;
				case 2: give(new Bebidas.Coffee()); break;
				default: give(new Bebidas.Tea());
			}
		} else {
			give(new AlchemyPage());
		}
	}

	static void give(Item item) {
		GLog.p(Tr.t("You received: ") + item.title());
		if (!item.collect()) Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
	}
}
