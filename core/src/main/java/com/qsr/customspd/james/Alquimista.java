package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.buffs.Recharging;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.food.Food;
import com.qsr.customspd.items.journal.AlchemyPage;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.potions.exotic.PotionOfMagicalSight;
import com.qsr.customspd.items.potions.exotic.PotionOfShielding;
import com.qsr.customspd.items.potions.exotic.PotionOfShroudingFog;
import com.qsr.customspd.journal.Document;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A alquimista da vila inicial: três missões, abertas ao mesmo tempo, na lista de {@link QuestLine} (bits 9, 10 e 11 de
 * {@link Ending.State}), e a loja de bebidas. Recompensas: bebidas e páginas do guia de alquimia (receitas).
 */
public class Alquimista {

	static final int FRUITS = QuestLine.ALCHEMIST_1, POTIONS = QuestLine.ALCHEMIST_2, GOLD = QuestLine.ALCHEMIST_3;
	static final int FRUIT_AMOUNT = 3, POTION_KINDS = 3, GOLD_AMOUNT = 800;

	/** páginas do guia para a missão das poções (as mais básicas) e para a do ouro (as mais avançadas) */
	static final String[] BASIC_PAGES = {"Potions", "Stones", "Energy_Food", "Bombs", "Weapons", "Catalysts"};
	static final String[] ADVANCED_PAGES = {"Exotic_Potions", "Brews_Elixirs", "Spells", "Exotic_Scrolls"};

	/** preços base das bebidas na loja (vezes a região, como as outras lojas) */
	static final int PRICE_TEA = 30, PRICE_VITAMIN = 45, PRICE_COFFEE = 60, PRICE_MILKSHAKE = 60;

	/** as missões dela ainda não cumpridas */
	static ArrayList<Integer> offered(Hero hero) {
		ArrayList<Integer> list = new ArrayList<>();
		for (int id = FRUITS; id <= GOLD; id++) if (!QuestLine.done(hero, QuestLine.VILLAGE, id)) list.add(id);
		return list;
	}

	/** o que acontece quando alguém fala com ela: missão ou loja */
	public static boolean talk(final Hero hero, final String label, final Towns.TownFolk self) {
		GameScene.show(new WndOptions(label, Tr.t("What can I do for you?"), Tr.t("Quest"), Tr.t("Buy drinks")) {
			@Override protected void onSelect(int index) {
				if (index == 0) quest(hero, label);
				else if (index == 1) shop(self);
			}
		});
		return true;
	}

	/** com mais de um pedido aberto, o jogador escolhe sobre qual falar */
	public static void quest(final Hero hero, final String label) {
		final ArrayList<Integer> open = offered(hero);
		if (open.isEmpty()) {
			GameScene.show(new WndMessage(label + ": " + Tr.t("Milkshakes are for travelers. Potions are for when you need them.")));
			return;
		}
		if (open.size() == 1) {
			quest(hero, label, open.get(0));
			return;
		}
		String[] names = new String[open.size()];
		for (int i = 0; i < names.length; i++) names[i] = title(open.get(i));
		GameScene.show(new WndOptions(label, Tr.t("I have more than one request. Which one?"), names) {
			@Override protected void onSelect(int index) {
				if (index >= 0 && index < open.size()) quest(hero, label, open.get(index));
			}
		});
	}

	static String title(int id) {
		return id == FRUITS ? Tr.t("3 fruits") : id == POTIONS ? Tr.t("3 different potions") : Tr.t("800 gold");
	}

	/** conversa de uma das missões */
	private static void quest(final Hero hero, String label, final int id) {
		final Ending.State s = Ending.state(hero);
		if ((s.questsTaken & (1 << id)) == 0) {
			GameScene.show(new WndOptions(label, ask(id), Tr.t("Accept quest"), Tr.t("Not now")) {
				@Override protected void onSelect(int index) {
					if (index != 0) return;
					s.questsTaken |= 1 << id;
					GLog.p(Tr.t("Quest accepted."));
				}
			});
			return;
		}
		if (have(hero, id) >= amount(id)) {
			String thanks = thanks(id); //antes de pagar: depende das páginas que o herói ainda não tem
			complete(hero, id);
			GameScene.show(new WndMessage(label + ": " + thanks + QuestLine.next(hero, QuestLine.VILLAGE, id)));
		} else {
			GameScene.show(new WndMessage(label + ": " + Tr.t("Not yet. ") + progress(hero, id) + "\n\n" + ask(id)));
		}
	}

	/** a loja de bebidas, na janela de loja que o jogo já usa; as bebidas são sempre as mesmas, uma por compra */
	static void shop(final Towns.TownFolk self) {
		GameScene.show(new WndShop(new WndShop.Shop() {
			@Override public String title() { return Tr.t("Alchemist"); }
			@Override public Image icon() { return self.sprite(); }
			@Override public void sell() { com.qsr.customspd.actors.mobs.npcs.Shopkeeper.sell(); }
			@Override public void caught() { }
			@Override public ArrayList<WndShop.Entry> entries() {
				ArrayList<WndShop.Entry> list = new ArrayList<>();
				list.add(new WndShop.Entry(new Bebidas.Tea(), WndShop.scale(PRICE_TEA), false, () -> { }));
				list.add(new WndShop.Entry(new Bebidas.Vitamin(), WndShop.scale(PRICE_VITAMIN), false, () -> { }));
				list.add(new WndShop.Entry(new Bebidas.Coffee(), WndShop.scale(PRICE_COFFEE), false, () -> { }));
				list.add(new WndShop.Entry(new Bebidas.Milkshake(), WndShop.scale(PRICE_MILKSHAKE), false, () -> { }));
				return list;
			}
		}, 0, -1));
	}

	/** abre a loja de bebidas (também usado pela prévia) */
	public static void openShop(Towns.TownFolk self) {
		shop(self);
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
		if (page(id == POTIONS ? BASIC_PAGES : ADVANCED_PAGES) == null) return Tr.t("Thank you! But you already know every recipe I could teach you. Take this instead.");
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
		if (id == FRUITS) {
			Towns.take(hero, Comidas.Fruit.class, FRUIT_AMOUNT);
			switch (Random.Int(4)) {
				case 0: give(new Bebidas.Milkshake()); break;
				case 1: give(new Bebidas.Vitamin()); break;
				case 2: give(new Bebidas.Coffee()); break;
				default: give(new Bebidas.Tea());
			}
		} else if (id == POTIONS) {
			ArrayList<Class<?>> k = kinds(hero);
			for (int i = 0; i < POTION_KINDS && i < k.size(); i++) Towns.take(hero, k.get(i), 1);
			//sem página sobrando, a recompensa é uma poção de cura
			AlchemyPage page = page(BASIC_PAGES);
			give(page != null ? page : new PotionOfHealing().identify(false));
		} else {
			Dungeon.gold -= GOLD_AMOUNT;
			//a recompensa de ouro vale mais: uma página avançada e uma poção exótica pronta.
			//Se o jogador já tem todas as páginas avançadas, ganha duas poções exóticas.
			AlchemyPage page = page(ADVANCED_PAGES);
			if (page != null) give(page);
			give(exotic());
			if (page == null) give(exotic());
		}
	}

	/** a primeira página do guia que o jogador ainda não tem, ou null se já tem todas */
	static AlchemyPage page(String[] pages) {
		for (String name : pages) {
			if (!Document.ALCHEMY_GUIDE.isPageFound(name)) {
				AlchemyPage p = new AlchemyPage();
				p.page(name);
				return p;
			}
		}
		return null;
	}

	/** poção exótica pronta, de efeito pequeno e fácil de usar */
	static Item exotic() {
		switch (Random.Int(3)) {
			case 0: return new PotionOfShielding().identify(false);
			case 1: return new PotionOfShroudingFog().identify(false);
			default: return new PotionOfMagicalSight().identify(false);
		}
	}

	static void give(Item item) {
		GLog.p(Tr.t("You received: ") + item.title());
		//a página vai direto para o guia de alquimia: na mochila ela não serve para nada
		if (item instanceof AlchemyPage) {
			Document.ALCHEMY_GUIDE.findPage(((AlchemyPage) item).page());
			GameScene.flashForDocument(Document.ALCHEMY_GUIDE, ((AlchemyPage) item).page());
			return;
		}
		if (!item.collect()) Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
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
		if (offered(hero).size() != 2) return "FAIL alchemist: the other two quests are not open";
		new Bebidas.Milkshake().execute(hero, Food.AC_EAT);
		if (hero.buff(Bebidas.Ativa.class) == null) return "FAIL alchemist: drink effect not active";
		new Bebidas.Coffee().execute(hero, Food.AC_EAT);
		if (hero.buff(Recharging.class) != null) return "FAIL alchemist: two drinks with effects at once";
		return "OK alchemist: quest taken, done, paid and handed on; one drink effect at a time";
	}

	/** teste automático: a missão do ouro entrega página e poção exótica; sem páginas sobrando, duas poções */
	public static String selfTestGold(Hero hero, boolean allPagesFound) {
		Ending.State s = Ending.state(hero);
		s.questsDone &= ~(1 << GOLD);
		s.questsTaken |= 1 << GOLD;
		Dungeon.gold = GOLD_AMOUNT;
		if (allPagesFound) for (String name : ADVANCED_PAGES) Document.ALCHEMY_GUIDE.findPage(name);
		int before = hero.belongings.backpack.items.size();
		complete(hero, GOLD);
		if (Dungeon.gold != 0) return "FAIL alchemist gold: gold not taken";
		if ((s.questsDone & (1 << GOLD)) == 0) return "FAIL alchemist gold: quest not marked done";
		int now = hero.belongings.backpack.items.size();
		if (!allPagesFound && hero.belongings.getItem(AlchemyPage.class) != null) return "FAIL alchemist gold: page left in the bag";
		return (now > before ? "OK" : "FAIL") + " alchemist gold (all pages found=" + allPagesFound + "): items given=" + (now - before);
	}
}
