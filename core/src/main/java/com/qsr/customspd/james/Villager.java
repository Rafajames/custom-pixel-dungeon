package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import java.util.ArrayList;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.food.MysteryMeat;
import com.qsr.customspd.items.food.Pasty;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/** Moradores da aldeia: passeiam, conversam e alguns dão missões. */
public abstract class Villager extends NPC {

	private int home = -1;

	abstract String label();
	public abstract String[] lines();
	/** quantas casas se afasta; 0 fica parado */
	abstract int range();
	/** 0 sem missão; os outros números estão em QuestLine */
	public int quest() { return 0; }

	@Override public String name() { return label(); }
	@Override public String description() { return Tr.t("Lives in the village."); }
	@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean reset() { return true; }

	@Override
	protected boolean act() {
		if (home < 0) home = pos;
		if (range() > 0 && Random.Int(3) == 0) {
			int to = pos + PathFinder.NEIGHBOURS4[Random.Int(4)];
			if (Dungeon.level.passable[to] && Dungeon.level.map[to] != Terrain.DOOR
					&& Dungeon.level.map[to] != Terrain.OPEN_DOOR && Dungeon.level.getTransition(to) == null && !Vila.narrow(to)
					&& Dungeon.level.heaps.get(to) == null && Actor.findChar(to) == null
					&& Dungeon.level.distance(home, to) <= range()) {
				if (sprite != null) sprite.move(pos, to);
				pos = to;
			}
		}
		spend(TICK);
		return true;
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
		//o Ferreiro tem a missão do martelo e a forja, além da missão comum
		if (this instanceof Smith) {
			final ArrayList<String> options = new ArrayList<>();
			if (!HammerQuest.done(hero)) options.add(Tr.t("Stolen hammer"));
			options.add(Tr.t("Quest"));
			if (staffQuestOffered(hero)) options.add(Tr.t("Great Arcane Staff"));
			if (Mines.open(hero, Mines.Kind.CRYSTAL)) options.add(Tr.t("Crystal Mine"));
			options.add(Tr.t("Forge"));
			options.add(Tr.t("Merge items"));
			options.add(Tr.t("Nothing"));
			if (options.size() > 2) {
				GameScene.show(new WndOptions(label(), Tr.t("What do you need?"), options.toArray(new String[0])) {
					@Override protected void onSelect(int index) {
						if (index < 0) return;
						String o = options.get(index);
						if (o.equals(Tr.t("Stolen hammer"))) HammerQuest.talk(hero);
						else if (o.equals(Tr.t("Quest"))) questTalk(hero, quest());
						else if (o.equals(Tr.t("Great Arcane Staff"))) questTalk(hero, 4);
						else if (o.equals(Tr.t("Crystal Mine"))) Mines.talk(hero, Mines.Kind.CRYSTAL);
						else if (o.equals(Tr.t("Forge"))) Forja.open(hero);
						else if (o.equals(Tr.t("Merge items"))) Merge.open(hero);
					}
				});
				return;
			}
		}
		if (this instanceof Innkeeper) {
			GameScene.show(new WndOptions(label(), Random.element(lines()), Tr.t("Buy food and drinks"), Tr.t("Nothing")) {
				@Override protected void onSelect(int index) { if (index == 0) Cozinha.tavern(Villager.this); }
			});
			return;
		}
		if (this instanceof Baker) {
			GameScene.show(new WndOptions(label(), Tr.t("What can I do for you?"), Tr.t("Quest"), Tr.t("Buy food")) {
				@Override protected void onSelect(int index) {
					if (index == 0) questTalk(hero, quest());
					else if (index == 1) Cozinha.bakery(Villager.this);
				}
			});
			return;
		}
		questTalk(hero, quest());
	}

	/** quem vende atrás do balcão atende o herói do outro lado dele */
	boolean overCounter(Char c) {
		return Dungeon.level.distance(pos, c.pos) == 2 && c.pos / Dungeon.level.width() == pos / Dungeon.level.width() + 2;
	}

	private void questTalk(final Hero hero, final int q) {
		final Ending.State state = Ending.state(hero);
		if (q == 0 || (state.questsDone & (1 << q)) != 0) {
			say(Random.element(lines()));
			return;
		}
		if (q == 6) {
			runistTalk(hero, state);
			return;
		}
		final String ask = ask(q);
		if ((state.questsTaken & (1 << q)) == 0) {
			GameScene.show(new WndOptions(label(), ask, Tr.t("Accept quest"), Tr.t("Not now")) {
				@Override protected void onSelect(int index) {
					if (index == 0) {
						state.questsTaken |= 1 << q;
						GLog.p(Tr.t("Quest accepted."));
						if (ready(hero, state, q)) deliver(hero, state, q); //já tinha o que foi pedido
					}
				}
			});
		} else if (ready(hero, state, q)) {
			deliver(hero, state, q);
		} else {
			String progress = q == QuestLine.FARMER || q == QuestLine.HUNTER
					? Tr.t("Enemies defeated: ") + QuestLine.kills(hero, q) + Tr.t(" of ") + (q == QuestLine.FARMER ? QuestLine.RATS : QuestLine.GNOLLS) + ".\n\n" : "";
			say(Tr.t("Not yet. ") + progress + ask);
		}
	}

	private void deliver(Hero hero, Ending.State state, int q) {
		complete(hero, state, q);
		say(q == QuestLine.FISHER ? Tr.t("My girl is home! This armor was my father's. It will serve you better down there.") + QuestLine.next(hero, QuestLine.VILLAGE, q)
				: Tr.t("Thank you so much! Here is your reward.") + (q == 4 ? "" : QuestLine.next(hero, QuestLine.VILLAGE, q)));
	}

	private static String ask(int q) {
		switch (q) {
			case 1: return Tr.t("Bring me 10 fragments and I'll pay you with a Sharpening Rune: your weapon's weakest blow becomes half of the strongest.");
			case 2: return Tr.t("Bring me 3 mystery meats and I'll pay you with food and a potion of healing.");
			case 4: return Tr.t("Your staff is too small for a mage of your level. Bring me 20 fragments and an Arcane Core, carried by a mini-boss in the caves, and I'll forge the Great Arcane Staff. Your wand stays inside it.");
			case QuestLine.FARMER: return Tr.t("Rats come up from the dungeon and eat everything I plant. Defeat 8 rats, on the first floors, and I'll give you 3 seeds and something to eat.");
			case QuestLine.FISHER: return Tr.t("My daughter Eila went down into the dungeon and never came back. They heard her voice on floor 10. Bring her home and I'll give you a Rare armor.");
			case QuestLine.HUNTER: return Tr.t("The gnolls are getting bolder. Defeat 15 gnolls, from floor 13 down, and I'll give you a Scroll of Upgrade I have been keeping.");
			default: return Tr.t("Defeat the mini-boss of the first region (the sewers) and I'll give you a ring.");
		}
	}

	/** Mestre Teobaldo e a runa de teleporte que ele acha que não presta */
	private void runistTalk(final Hero hero, final Ending.State state) {
		if ((state.questsTaken & (1 << 6)) == 0) {
			GameScene.show(new WndOptions(label(),
					Tr.t("My brother went down into the dungeon to make wands, and I stayed here with the runes. Twenty winters engraving a single rune. It was supposed to take me straight to the bottom of the dungeon, where they say the Amulet is. And what does it do? It drops me right back here in the square, every time! Crooked, useless, a failure. I have to start over from scratch.\n\nDo this old man a favor: bring me 2 runestones from the dungeon, of any kind. In exchange you can take that piece of junk. At least it makes a good paperweight."),
					Tr.t("Accept quest"), Tr.t("Not now")) {
				@Override protected void onSelect(int index) {
					if (index == 0) {
						state.questsTaken |= 1 << 6;
						GLog.p(Tr.t("Quest accepted."));
					}
				}
			});
		} else if (ready(hero, state, 6)) {
			complete(hero, state, 6);
			say(Tr.t("Good stones! Take the rune, and don't come complaining later. When things get rough down there, all it can do is bring you back here... Wait. Why are you smiling?") + QuestLine.next(hero, QuestLine.VILLAGE, 6));
		} else {
			say(Tr.t("Not yet? Runestones, two of them, any kind. They glow on the dungeon floor, you can't miss them."));
		}
	}

	private static int runestones(Hero hero) {
		int n = 0;
		for (Item i : hero.belongings.backpack) if (i instanceof com.qsr.customspd.items.stones.Runestone) n += i.quantity();
		return n;
	}

	private static void takeRunestones(Hero hero, int n) {
		while (n > 0) {
			Item stone = null;
			for (Item i : hero.belongings.backpack) if (i instanceof com.qsr.customspd.items.stones.Runestone) { stone = i; break; }
			if (stone == null) return;
			stone.detach(hero.belongings.backpack);
			n--;
		}
	}

	/** cajado do Mago comum (não o grande), equipado ou na mochila */
	public static com.qsr.customspd.items.weapon.melee.MagesStaff staffOf(Hero hero) {
		for (Item i : hero.belongings) {
			if (i instanceof com.qsr.customspd.items.weapon.melee.MagesStaff && !(i instanceof GreatStaff)) {
				return (com.qsr.customspd.items.weapon.melee.MagesStaff) i;
			}
		}
		return null;
	}

	/** Grande Cajado: só do Mago nível 15+, ao lado das outras missões do Ferreiro */
	private static boolean staffQuestOffered(Hero hero) {
		return staffQuestActive(hero) || ((Ending.state(hero).questsDone & (1 << 4)) == 0
				&& hero.heroClass == com.qsr.customspd.actors.hero.HeroClass.MAGE && hero.lvl >= 15);
	}

	/** a missão do Grande Cajado está aceita e não concluída */
	static boolean staffQuestActive(Hero hero) {
		Ending.State s = Ending.state(hero);
		return (s.questsTaken & (1 << 4)) != 0 && (s.questsDone & (1 << 4)) == 0;
	}

	private static int count(Hero hero, Class<? extends Item> type) {
		int n = 0;
		for (Item i : hero.belongings.backpack) if (i.getClass() == type) n += i.quantity();
		return n;
	}

	private static void take(Hero hero, Class<? extends Item> type, int n) {
		for (int k = 0; k < n; k++) hero.belongings.getItem(type).detach(hero.belongings.backpack);
	}

	public static boolean ready(Hero hero, Ending.State state, int q) {
		if (q == 1) return count(hero, Fragments.class) >= 10;
		if (q == 2) return count(hero, MysteryMeat.class) >= 3;
		if (q == 6) return runestones(hero) >= 2;
		if (q == 4) return count(hero, Fragments.class) >= 20 && count(hero, ArcaneCore.class) >= 1 && staffOf(hero) != null;
		if (q == QuestLine.FARMER) return QuestLine.kills(hero, q) >= QuestLine.RATS;
		if (q == QuestLine.HUNTER) return QuestLine.kills(hero, q) >= QuestLine.GNOLLS;
		if (q == QuestLine.FISHER) return Story.rescued(Story.EILA);
		return (state.miniBosses & Ending.FIRST_BOSS_DEAD) != 0;
	}

	public static void complete(Hero hero, Ending.State state, int q) {
		state.questsDone |= 1 << q;
		if (q == 1) {
			take(hero, Fragments.class, 10);
			give(hero, new SharpenRune()); //era um Pergaminho de Melhoria, o mesmo que os 10 fragmentos já valem na troca
		} else if (q == 6) {
			takeRunestones(hero, 2);
			TeleportRune rune = new TeleportRune();
			give(hero, rune);
			if (!Dungeon.quickslot.contains(rune)) {
				for (int slot = 0; slot < com.qsr.customspd.QuickSlot.SIZE; slot++) {
					if (Dungeon.quickslot.getItem(slot) == null) { Dungeon.quickslot.setSlot(slot, rune); break; }
				}
			}
		} else if (q == 4) {
			take(hero, Fragments.class, 20);
			take(hero, ArcaneCore.class, 1);
			GreatStaff.forge(hero, staffOf(hero));
			GLog.p(Tr.t("The Blacksmith forged the Great Arcane Staff!"));
		} else if (q == 2) {
			take(hero, MysteryMeat.class, 3);
			give(hero, new Pasty());
			give(hero, new PotionOfHealing().identify(false));
		} else if (q == QuestLine.FARMER) {
			for (int i = 0; i < 3; i++) give(hero, Generator.randomUsingDefaults(Generator.Category.SEED));
			give(hero, new com.qsr.customspd.items.food.Food());
		} else if (q == QuestLine.FISHER) {
			give(hero, Prize.armor(hero, Prize.RARE));
		} else if (q == QuestLine.HUNTER) {
			give(hero, new com.qsr.customspd.items.scrolls.ScrollOfUpgrade().identify(false));
		} else {
			Item ring = Generator.randomUsingDefaults(Generator.Category.RING);
			ring.cursed = false;
			ring.identify(false);
			give(hero, ring);
		}
	}

	private static void give(Hero hero, Item item) {
		GLog.p(Tr.t("You received: ") + item.title());
		if (!item.collect()) Dungeon.level.drop(item, hero.pos).sprite.drop();
	}

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("home", home + 1);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		home = b.getInt("home") - 1;
	}

	public static void ensure(Level level, int heroPos) {
		if (!"Town".equals(Dungeon.levelName)) return;
		for (Mob mob : level.mobs) if (mob instanceof Villager) return;
		//lojistas dentro de casa, os outros na rua (as mesmas posições de tools/make_vila_maior.py)
		put(level, new Runist(), 9, 30, heroPos);
		put(level, new Smith(), 18, 11, heroPos);
		put(level, new Baker(), 42, 13, heroPos);
		put(level, new Innkeeper(), 25, 6, heroPos);
		put(level, Appraiser.resident(), 32, 23, heroPos);
		put(level, Towns.alchemist(), 11, 9, heroPos);
		put(level, new Elder(), 22, 22, heroPos);
		put(level, new Man(), 29, 13, heroPos);
		put(level, new Woman(), 32, 37, heroPos);
		put(level, new Boy(), 24, 17, heroPos);
		put(level, new Girl(), 19, 23, heroPos);
		put(level, new Fisher(), 9, 23, heroPos);
		put(level, new Farmer(), 40, 33, heroPos);
		put(level, new Dog(), 20, 24, heroPos);
		put(level, new Chicken(), 33, 15, heroPos);
		put(level, new Chicken(), 32, 16, heroPos);
		put(level, new Chicken(), 34, 14, heroPos);
	}

	/** põe o morador na casa livre mais perto do ponto pedido */
	private static void put(Level level, NPC v, int x, int y, int heroPos) {
		int cell = Place.near(level, x + y * level.width(), 0, 4, c -> c != heroPos && level.passable[c]
				&& level.findMob(c) == null && level.heaps.get(c) == null);
		if (cell < 0) return;
		v.pos = cell;
		if (v instanceof Villager) ((Villager) v).home = cell;
		level.mobs.add(v);
	}

	public static class Smith extends Villager {
		{ spriteClass = VillagerSprite.Smith.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return Tr.t("Blacksmith"); }
		@Override int range() { return 0; }
		@Override public String[] lines() { return new String[]{Tr.t("Steel doesn't bend itself."), Tr.t("Fragments turn into fine things on my anvil.")}; }
		@Override public int quest() { return QuestLine.FRAGMENTS; }
	}

	public static class Runist extends Villager {
		{ spriteClass = VillagerSprite.Runist.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return Tr.t("Master Teobaldo, the Runesmith"); }
		@Override public String description() { return Tr.t("The Wandmaker's older brother: same bald head, same mustache, a blue robe instead of a red one. His fingers are stained with ink and he grumbles about a rune that didn't work out."); }
		@Override int range() { return 0; }
		@Override public String[] lines() { return new String[]{Tr.t("Still laughing at that crooked rune? Hmpf."),
				Tr.t("My brother went down into the dungeon to make wands. I stayed. Someone in this family had to have some sense."),
				Tr.t("If you find an old man in a red robe down there, tell him his brother sends his regards. And that his runes are better."),
				Tr.t("A real rune takes you to the bottom. Mine only knows the way home."),
				Tr.t("If the rune saved you down there, don't tell me. I'll be jealous.")}; }
		@Override public int quest() { return 6; }
	}

	public static class Baker extends Villager {
		{ spriteClass = VillagerSprite.Baker.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return Tr.t("Baker"); }
		@Override int range() { return 0; }
		@Override public boolean canInteract(Char c) { return super.canInteract(c) || overCounter(c); }
		@Override public String[] lines() { return new String[]{Tr.t("Warm bread before going down does you good."), Tr.t("Please don't eat strange meat raw.")}; }
		@Override public int quest() { return 2; }
	}

	/** o Taverneiro (James, 31/12): vende comida e as bebidas, que eram da alquimista */
	public static class Innkeeper extends Villager {
		{ spriteClass = VillagerSprite.Innkeeper.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return Tr.t("Innkeeper"); }
		@Override public String description() { return Tr.t("Owner of the village tavern. He knows everyone's favorite drink by heart."); }
		@Override int range() { return 0; }
		@Override public boolean canInteract(Char c) { return super.canInteract(c) || overCounter(c); }
		@Override public String[] lines() { return new String[]{Tr.t("Sit by the fire and have something warm before you go down."), Tr.t("Those who come back always come back hungry.")}; }
	}

	public static class Elder extends Villager {
		{ spriteClass = VillagerSprite.Elder.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return Tr.t("Old Anselmo"); }
		@Override int range() { return 0; }
		@Override public String[] lines() { return new String[]{Tr.t("There is one enemy stronger than the others in each region."), Tr.t("A traveling merchant passes through floors that end in 5.")}; }
		@Override public int quest() { return 3; }
	}

	public static class Man extends Villager {
		{ spriteClass = VillagerSprite.Man.class; }
		@Override String label() { return Tr.t("Bran, the Hunter"); }
		@Override public int quest() { return QuestLine.HUNTER; }
		@Override int range() { return 3; }
		@Override public String[] lines() { return new String[]{Tr.t("They say the ground on some floors is pure ice."), Tr.t("When the ceiling cracks down there, run.")}; }
	}

	public static class Woman extends Villager {
		{ spriteClass = VillagerSprite.Woman.class; }
		@Override String label() { return Tr.t("Villager##f"); }
		@Override int range() { return 3; }
		@Override public String[] lines() { return new String[]{Tr.t("Three runestones and a bit of energy can transmute fate."), Tr.t("The Priestess tends the temple to the south.")}; }
	}

	public static class Boy extends Villager {
		{ spriteClass = VillagerSprite.Boy.class; }
		@Override String label() { return Tr.t("Boy"); }
		@Override int range() { return 5; }
		@Override public String[] lines() { return new String[]{Tr.t("When I grow up I'm going to get the Amulet!"), Tr.t("I saw a green beast that bursts into gas!")}; }
	}

	public static class Girl extends Villager {
		{ spriteClass = VillagerSprite.Girl.class; }
		@Override String label() { return Tr.t("Girl"); }
		@Override int range() { return 5; }
		@Override public String[] lines() { return new String[]{Tr.t("Have you seen my dog?"), Tr.t("The chickens got out again.")}; }
	}

	public static class Fisher extends Villager {
		{ spriteClass = VillagerSprite.Fisher.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return Tr.t("Fisherman"); }
		@Override public int quest() { return QuestLine.FISHER; }
		@Override int range() { return 0; }
		@Override public String[] lines() { return new String[]{Tr.t("The river froze today."), Tr.t("Patience catches more fish than strength.")}; }
	}

	public static class Farmer extends Villager {
		{ spriteClass = VillagerSprite.Farmer.class; }
		@Override String label() { return Tr.t("Farmer"); }
		@Override public int quest() { return QuestLine.FARMER; }
		@Override int range() { return 2; }
		@Override public String[] lines() { return new String[]{Tr.t("In this cold, all I plant is hope."), Tr.t("Take seeds. They save lives.")}; }
	}

	public static class Dog extends Villager {
		{ spriteClass = VillagerSprite.Dog.class; }
		@Override String label() { return Tr.t("Dog"); }
		@Override int range() { return 6; }
		@Override public String[] lines() { return new String[]{Tr.t("Woof! Woof!"), Tr.t("*wags its tail*")}; }
	}

	public static class Chicken extends Villager {
		{ spriteClass = VillagerSprite.Chicken.class; }
		@Override String label() { return Tr.t("Chicken"); }
		@Override int range() { return 3; }
		@Override public String[] lines() { return new String[]{Tr.t("Cluck, cluck.")}; }
	}
}
