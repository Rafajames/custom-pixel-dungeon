package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Brute;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Monk;
import com.qsr.customspd.actors.mobs.Skeleton;
import com.qsr.customspd.actors.mobs.Succubus;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.potions.PotionOfStrength;
import com.qsr.customspd.items.scrolls.Scroll;
import com.qsr.customspd.items.scrolls.ScrollOfRemoveCurse;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.PovoadoLevel;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * Povoados das regiões 2 a 5 (plano docs/regioes/): quem mora em cada um, as missões e o portal que abre
 * no andar do chefe quando ele morre. O mapa de cada povoado está em levels/PovoadoLevel.java.
 */
public class Towns {

	/** nome do andar no dungeon.json; o índice é a região do mapa (0 = vila inicial) */
	public static final String[] KEYS = {"Town", "CarnDubh", "CaerRhew", "Camulodun", "EmainArd"};
	public static final String[] NAMES = {Tr.n("Starting village"), "Carn Dubh", "Caer Rhew", "Camulodun", "Emain Ard"};
	/** faixa do mercador de cada povoado */
	private static final int[] MERCHANT = {0, 1, 2, 2, 3};

	/** região do povoado em que o herói está (0 = vila inicial), ou -1 */
	public static int index(String level) {
		if (level == null) return -1;
		for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(level)) return i;
		return -1;
	}

	public static boolean isTown(String level) {
		return index(level) >= 0;
	}

	/** povoado aberto: a região dele está liberada (chefe da anterior vencido) */
	public static boolean open(int region) {
		return Regions.open(region) && Dungeon.layout != null && Dungeon.layout.getDungeon().containsKey(KEYS[region]);
	}

	// ---------------- moradores ----------------

	public static final int KILL = 0, ITEM = 1, GOLD = 2, DEEP = 3;
	static final int R_UPGRADE = 0, R_RING = 1, R_WAND3 = 2, R_ARTIFACT = 3, R_STRENGTH = 4, R_HEALING = 5, R_LEGENDARY = 6, R_RING4 = 7, R_RARE = 8;

	public static class Quest {
		public final int id, kind, amount, reward;
		public final Class<?> item;
		final String ask, thanks;

		Quest(int id, int kind, int amount, Class<?> item, int reward, String ask, String thanks) {
			this.id = id;
			this.kind = kind;
			this.amount = amount;
			this.item = item;
			this.reward = reward;
			this.ask = ask;
			this.thanks = thanks;
		}
	}

	public static class Folk {
		public final int town;
		final char slot;
		public final String name, desc;
		final Class<? extends CharSprite> sprite;
		final int range;
		final String[] lines;
		public final Quest quest;

		Folk(int town, char slot, String name, Class<? extends CharSprite> sprite, int range, String desc, Quest quest, String... lines) {
			this.town = town;
			this.slot = slot;
			this.name = name;
			this.sprite = sprite;
			this.range = range;
			this.desc = desc;
			this.quest = quest;
			this.lines = lines;
		}
	}

	public static final Folk[] FOLK = {
			// ---- Vila inicial: alquimista
			new Folk(0, '8', Tr.n("Alchemist"), VillagerSprite.Alchemist.class, 0,
					Tr.n("Brews potions in the back room of the village. Her shelves are full of colored bottles and cups."), null,
					Tr.n("Milkshakes are for travelers. Potions are for when you need them."),
					Tr.n("Sit down, drink something, and tell me where you have been.")),

			// ---- Carn Dubh: vilarejo entre ruínas e o cemitério (Prisão e terror)
			new Folk(1, '1', Tr.n("Morag, the Gravedigger"), VillagerSprite.Woman.class, 1,
					Tr.n("Tends the cemetery of Carn Dubh. She has dirt up to her elbows and the dark circles of someone who doesn't sleep."),
					new Quest(0, KILL, 20, Skeleton.class, R_RARE,
							Tr.n("Ever since the prison fell, the dead down there don't rest, and I hear it all from here. Defeat 20 skeletons and maybe I'll sleep tonight. I'll pay with a Rare weapon, buried with someone of your trade."),
							Tr.n("Silence, at last. Here, you've earned it.")),
					Tr.n("Every grave here has a name. The ones down there don't."),
					Tr.n("Don't step on the tall grass in the cemetery. Out of respect."),
					Tr.n("Carn Dubh means black stone. The cairn is behind the chapel.")),
			new Folk(1, '2', Tr.n("Brother Fergus"), VillagerSprite.Elder.class, 0,
					Tr.n("Monk of the chapel of Carn Dubh. Prays quietly for those who go down and don't return."),
					new Quest(1, ITEM, 1, ScrollOfRemoveCurse.class, R_RING,
							Tr.n("A curse weighs on the Cursed Temple, down below, and it reaches all the way to our chapel. Bring me a Scroll of Remove Curse and I'll give you a ring I've kept for years."),
							Tr.n("The chapel already breathes easier. Take the ring, may it protect you.")),
					Tr.n("May the light go with you through the dark corridors."),
					Tr.n("I prayed for you yesterday. It costs nothing.")),
			new Folk(1, '3', Tr.n("Ailbe, the Jailer"), VillagerSprite.Man.class, 0,
					Tr.n("He was the prison's jailer before it became a dungeon. Still carries a ring of keys that open nothing."),
					null,
					Tr.n("Cadoc was a good lad. They say he was locked in a cell, down around floor 30."),
					Tr.n("Tengu knows every corridor of that prison. So did I."),
					Tr.n("These keys? They opened the cells. Today they just make noise.")),
			new Folk(1, '4', Tr.n("Widow Gráinne"), VillagerSprite.Baker.class, 2,
					Tr.n("Lives alone in the house next to the merchant. Swears her husband appears at the window at midnight."),
					null,
					Tr.n("In the Haunting down below the houses are just like mine. Only empty."),
					Tr.n("If you see a ghost in a hat, tell him dinner's gone cold.")),
			new Folk(1, '5', "Niall", VillagerSprite.Boy.class, 4, Tr.n("A boy who plays ghost hunter in the square."), null,
					Tr.n("I saw a walking skeleton! It was Ailbe, freezing."),
					Tr.n("When I grow up I'm going to be a jailer. Or a gravedigger. Or a hero.")),
			new Folk(1, '6', Tr.n("Black dog"), VillagerSprite.Dog.class, 5, Tr.n("Barks at the cemetery every night."), null,
					Tr.n("Woof!"), Tr.n("*growls at the graves*")),
			//a missão dele é a mina dos gnolls (Mines), fora da fila de missões da vila
			new Folk(1, '7', Tr.n("Goban, the Smith"), VillagerSprite.Smith.class, 0,
					Tr.n("The smith of Carn Dubh. His family dug dark gold for generations, until the gnolls came."),
					null,
					Tr.n("Good dark gold rings like a bell. Bad gold just cracks."),
					Tr.n("My grandfather opened that mine. I mean to close it properly.")),

			// ---- Caer Rhew: forte do gelo, forja e lago congelado (Cavernas e gelo)
			new Folk(2, '1', Tr.n("Eithne, the Smith"), VillagerSprite.Smith.class, 0,
					Tr.n("The smith of Caer Rhew. Says the best steel is tempered in snow."),
					new Quest(2, ITEM, 15, Fragments.class, R_STRENGTH,
							Tr.n("The cold cracks any metal that comes from outside. Bring me 15 fragments and I'll pay you with a Potion of Strength."),
							Tr.n("Excellent fragments. Take the potion and don't let your blade freeze.")),
					Tr.n("The forge is the only warm place in this town."),
					Tr.n("The DM-300 was made of a steel I'd give an arm to study.")),
			new Folk(2, '2', Tr.n("Lorcan, the Hunter"), VillagerSprite.Man.class, 1,
					Tr.n("A fur hunter from Caer Rhew. Knows the caves by their smell."),
					new Quest(3, KILL, 15, Brute.class, R_WAND3,
							Tr.n("The gnoll brutes are coming out of their burrows and stealing our game. Defeat 15 gnoll brutes and I'll give you a +3 wand I took from a gnoll shaman."),
							Tr.n("The burrows have gone quiet. The wand is yours.")),
					Tr.n("A gnoll's footprint in the ice lasts three days."),
					Tr.n("Down in Lava and Dragon, not even snow survives.")),
			new Folk(2, '3', Tr.n("Saoirse, the Healer"), VillagerSprite.Woman.class, 0,
					Tr.n("Tends the garden and the sick. Her plants grow even under the snow."),
					new Quest(4, ITEM, 3, Plant.Seed.class, R_HEALING,
							Tr.n("My garden needs new seeds. Bring me 3 seeds of any plant and I'll give you two Potions of Healing."),
							Tr.n("They'll sprout before the thaw. Take the potions.")),
					Tr.n("The right seed in the right soil saves a life."),
					Tr.n("Don't drink water from the lake. Not even when it melts.")),
			new Folk(2, '4', Tr.n("Donal, the Miner"), VillagerSprite.Farmer.class, 2,
					Tr.n("An old miner with rough hands. Talks more about gems than about his family."),
					null,
					Tr.n("Ronan went down looking for gold and never came back. They say he's still fighting, down around floor 61."),
					Tr.n("In the Gems, down below, the ground glitters. And bites."),
					Tr.n("Caer Rhew means fort of ice. The fort has fallen; the ice stayed.")),
			new Folk(2, '5', Tr.n("Lake fisherman"), VillagerSprite.Fisher.class, 0, Tr.n("Fishes through a hole in the ice."), null,
					Tr.n("The lake froze again. So did the fish."),
					Tr.n("Patience catches more fish than strength.")),
			new Folk(2, '6', Tr.n("Girl"), VillagerSprite.Girl.class, 4, Tr.n("Builds snowmen in the square."), null,
					Tr.n("My snowman has a carrot nose and a sword!"),
					Tr.n("Have you ever seen a real dragon?")),
			new Folk(2, '7', Tr.n("Dog"), VillagerSprite.Dog.class, 5, Tr.n("A chubby little sled dog."), null,
					Tr.n("Woof! Woof!"), Tr.n("*rolls in the snow*")),

			// ---- Camulodun: cidade murada (Cidade e torre)
			new Folk(3, '1', Tr.n("Captain Cathal"), VillagerSprite.Smith.class, 0,
					Tr.n("Captain of the guard of Camulodun. Still wears armor polished since the days the city had a king."),
					new Quest(5, KILL, 20, Monk.class, R_ARTIFACT,
							Tr.n("The King's dwarf monks are climbing up to our walls. Defeat 20 dwarf monks and I'll hand you an artifact from the guard's treasury."),
							Tr.n("The walls thank you. This artifact is yours.")),
					Tr.n("Camulodun has never fallen. Yet."),
					Tr.n("The gate closes at nightfall. No exceptions, not even for heroes.")),
			new Folk(3, '2', Tr.n("Orla, the Librarian"), VillagerSprite.Woman.class, 0,
					Tr.n("Takes care of the city library. Knows where every book is, even the ones nobody reads."),
					new Quest(6, ITEM, 3, Scroll.class, R_UPGRADE,
							Tr.n("The scrolls in the dungeon are copies of books we lost. Bring me 3 scrolls of any kind and I'll give you a Scroll of Upgrade."),
							Tr.n("What a find! Here, this is one I won't be reading.")),
					Tr.n("Silence in the library, please."),
					Tr.n("The Towers down below used to be libraries too. Now they are just towers.")),
			new Folk(3, '3', Tr.n("Lady Fionnuala"), VillagerSprite.Baker.class, 0,
					Tr.n("A noblewoman of Camulodun. Rich, bored and very interested in heroes."),
					new Quest(7, GOLD, 1500, null, R_STRENGTH,
							Tr.n("I'm raising gold to rebuild the clock tower. Donate 1500 gold and I'll give you a Potion of Strength my grandfather brought from the Castles."),
							Tr.n("How generous! Take the potion, and come back for tea.")),
					Tr.n("A hero! Sit down, tell me everything."),
					Tr.n("My grandfather used to say the Castles down below were prettier than ours.")),
			new Folk(3, '4', Tr.n("Dáire, the Innkeeper"), VillagerSprite.Farmer.class, 1,
					Tr.n("Owner of the tavern. Serves a broth that cures everything except a hangover."),
					null,
					Tr.n("Ysolde, the rune scribe, used to drink here every week. She went down to the Temples and vanished."),
					Tr.n("The King of Dwarves? Never paid a tab."),
					Tr.n("A mug on the house for anyone who comes back from floor 100.")),
			new Folk(3, '5', Tr.n("Guard"), VillagerSprite.Man.class, 2, Tr.n("A guard on duty in the square."), null,
					Tr.n("Move along, move along."),
					Tr.n("I saw a mage in a dark cloak prowling around the wall yesterday.")),
			new Folk(3, '6', Tr.n("Boy"), VillagerSprite.Boy.class, 5, Tr.n("Runs around the square with a wooden sword."), null,
					Tr.n("One day I'll join the guard!"),
					Tr.n("There are coins in the fountain. Don't tell anyone.")),
			new Folk(3, '7', Tr.n("Girl"), VillagerSprite.Girl.class, 5, Tr.n("Throws pebbles into the fountain."), null,
					Tr.n("I made a wish at the fountain. I can't tell you."),
					Tr.n("The captain is grumpy, but he gives us candy.")),

			// ---- Emain Ard: a capital alta (Salões, abismo e espaço)
			new Folk(4, '1', Tr.n("King Conaire"), VillagerSprite.Elder.class, 0,
					Tr.n("King of Emain Ard, the high capital. Rules a kingdom that ends at the edge of the abyss."),
					new Quest(8, DEEP, 130, null, R_LEGENDARY,
							Tr.n("The Abyss and the Void swallow my scouts. Reach floor 130 and come back to tell me what you saw. I'll pay with a Legendary weapon from my treasury, fit for your hands."),
							Tr.n("So it's true... Here, and may the kingdom remember you.")),
					Tr.n("Emain Ard was built on the highest point in the world. And still the abyss comes close."),
					Tr.n("A knight of mine, Aldric, went down long ago. If you find him, don't trust what he has become.")),
			new Folk(4, '2', Tr.n("Cathbad, the Druid"), VillagerSprite.Runist.class, 0,
					Tr.n("Druid of the capital's sacred grove. Reads the future in leaves and potions."),
					new Quest(9, ITEM, 3, Potion.class, R_ARTIFACT,
							Tr.n("The leaves say you will return with potions. Bring me 3 potions of any kind and I'll give you an artifact the grove entrusted to me."),
							Tr.n("The leaves were right again. Take the artifact.")),
					Tr.n("The grove knows who you are. I only translate."),
					Tr.n("From the Laboratory down below comes a light that belongs to neither sun nor moon.")),
			new Folk(4, '3', Tr.n("Scáthach, the Weapon Master"), VillagerSprite.Woman.class, 1,
					Tr.n("Trains the king's guards in the courtyard. They say she has never lost a duel."),
					new Quest(10, KILL, 25, Succubus.class, R_RING4,
							Tr.n("You want to train with me? Prove yourself first. Defeat 25 succubi and I'll give you the +4 ring I won at my first tournament."),
							Tr.n("Not bad. The ring is yours, and the courtyard is open.")),
					Tr.n("Firm feet, high guard."),
					Tr.n("The demons of the Halls hit hard, but they defend poorly.")),
			new Folk(4, '4', Tr.n("Amergin, the Bard"), VillagerSprite.Man.class, 2,
					Tr.n("The court bard. Can sing the story of every hero who went down."),
					null,
					Tr.n("I sing the story of Tam, the youngest of the five, who went down to the Void without fear."),
					Tr.n("The ballad of the Priestess Brígida has forty verses. Want to hear it? No? That's all right."),
					Tr.n("Every good song ends with someone coming home.")),
			new Folk(4, '5', Tr.n("Villager"), VillagerSprite.Farmer.class, 3, Tr.n("Has always lived in the capital."), null,
					Tr.n("From up here you can see the whole map on a clear day."),
					Tr.n("The king is good. It's the wind that's bad.")),
			new Folk(4, '6', Tr.n("Girl"), VillagerSprite.Girl.class, 4, Tr.n("Chases the castle pigeons."), null,
					Tr.n("The pigeons here fly higher than the ones in the village!"),
					Tr.n("My father is one of the king's guards.")),
	};

	/** a alquimista: a única da tabela que mora na vila inicial (Villager.ensure escolhe o lugar) */
	static TownFolk alchemist() {
		TownFolk f = new TownFolk();
		f.who(0);
		return f;
	}

	/** povoa o povoado da região (moradores, mercador e portal) */
	public static void populate(PovoadoLevel level, int region) {
		for (int i = 0; i < FOLK.length; i++) {
			if (FOLK[i].town != region) continue;
			int cell = level.cellOf(FOLK[i].slot);
			if (cell < 0) continue;
			TownFolk f = new TownFolk();
			f.who(i);
			f.pos = cell;
			level.mobs.add(f);
		}
		int m = level.cellOf('M');
		if (m >= 0) {
			Merchant merchant = Merchant.resident(MERCHANT[region]);
			merchant.pos = m;
			level.mobs.add(merchant);
		}
		int p = level.cellOf('P');
		if (p >= 0) {
			Portal portal = new Portal();
			portal.pos = p;
			portal.region = region;
			level.mobs.add(portal);
		}
		//Camulodun: a Anciã do Bosque, só para a Druida
		if (region == 3) {
			Grove.populate(level);
			Trials.populate(level);
		}
	}

	/** morador dos povoados novos: mesma vida dos da vila, com missão própria */
	public static class TownFolk extends Villager {

		private int who = 0;

		public void who(int i) {
			who = i;
			spriteClass = FOLK[i].sprite;
			if (FOLK[i].range == 0) properties.add(Property.IMMOVABLE);
		}

		public Folk folk() {
			return FOLK[Math.max(0, Math.min(FOLK.length - 1, who))];
		}

		@Override String label() { return Tr.t(folk().name); }
		@Override public String[] lines() { return Tr.all(folk().lines); }
		@Override int range() { return folk().range; }
		@Override public String description() { return Tr.t(folk().desc); }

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

		private void deliver(Hero hero, Log log, Quest q) {
			Towns.complete(hero, log, q);
			say(Tr.t(q.thanks) + QuestLine.next(hero, folk().town, q.id));
		}

		public void talk(final Hero hero) {
			//o Taverneiro de Camulodun guarda a missão do Pergaminho dos Três Mestres
			if (folk().town == 3 && folk().slot == '4' && Masters.talk(hero, label())) return;
			//a alquimista da vila inicial tem a própria fila de missões (Alquimista.java)
			if (folk().town == 0 && folk().slot == '8' && Alquimista.talk(hero, label(), this)) return;
			//o ferreiro de Carn Dubh tem a mina dos gnolls
			if (folk().town == 1 && folk().slot == '7' && Mines.open(hero, Mines.Kind.GNOLL)) {
				Mines.talk(hero, Mines.Kind.GNOLL);
				return;
			}
			//a ferreira de Caer Rhew tem a mina dos fungos, além da missão da vila
			if (folk().town == 2 && folk().slot == '1' && Mines.open(hero, Mines.Kind.FUNGI)) {
				if ((Towns.log(hero).done & (1 << folk().quest.id)) != 0) {
					Mines.talk(hero, Mines.Kind.FUNGI);
					return;
				}
				GameScene.show(new WndOptions(label(), Tr.t("What do you need?"), Tr.t("Quest"), Tr.t(Mines.Kind.FUNGI.name), Tr.t("Nothing")) {
					@Override protected void onSelect(int index) {
						if (index == 0) quest(hero);
						else if (index == 1) Mines.talk(hero, Mines.Kind.FUNGI);
					}
				});
				return;
			}
			quest(hero);
		}

		private void quest(final Hero hero) {
			final Quest q = folk().quest;
			final Log log = Towns.log(hero);
			if (q == null || (log.done & (1 << q.id)) != 0) {
				say(Random.element(lines()));
				return;
			}
			final int town = folk().town;
			if ((log.taken & (1 << q.id)) == 0) {
				if (!QuestLine.open(hero, town, q.id)) {
					say(Random.element(lines()) + "\n\n" + QuestLine.wait(hero, town, q.id));
					return;
				}
				GameScene.show(new WndOptions(label(), Tr.t(q.ask), Tr.t("Accept quest"), Tr.t("Not now")) {
					@Override protected void onSelect(int index) {
						if (index != 0) return;
						log.taken |= 1 << q.id;
						GLog.p(Tr.t("Quest accepted."));
						if (Towns.ready(hero, log, q)) deliver(hero, log, q); //já tinha o que foi pedido
					}
				});
			} else if (Towns.ready(hero, log, q)) {
				deliver(hero, log, q);
			} else {
				say(Tr.t("Not yet. ") + Towns.progress(hero, log, q) + "\n\n" + Tr.t(q.ask));
			}
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("who", who);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			who(b.getInt("who"));
		}
	}

	// ---------------- missões ----------------

	/** missões dos povoados: aceitas, concluídas e quantos inimigos pedidos já caíram desde que cada uma foi aceita */
	public static class Log extends Buff {
		{ revivePersists = true; }
		public int taken = 0, done = 0;
		public int[] kills = new int[32];

		@Override public boolean act() { spend(TICK * 10); return true; }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("taken", taken);
			b.put("done", done);
			b.put("kills", kills);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			taken = b.getInt("taken");
			done = b.getInt("done");
			//partida da versão publicada até 26/12 não tem a contagem: começa do zero, em vez de fechar o jogo ao abrir
			if (b.contains("kills")) kills = b.getIntArray("kills");
		}
	}

	public static Log log(Hero hero) {
		Log l = hero.buff(Log.class);
		return l != null ? l : Buff.affect(hero, Log.class);
	}

	static int count(Hero hero, Class<?> type) {
		int n = 0;
		for (Item i : hero.belongings.backpack) if (type.isInstance(i)) n += i.quantity();
		return n;
	}

	static void take(Hero hero, Class<?> type, int n) {
		while (n > 0) {
			Item found = null;
			for (Item i : hero.belongings.backpack) if (type.isInstance(i)) { found = i; break; }
			if (found == null) return;
			found.detach(hero.belongings.backpack);
			n--;
		}
	}

	/** o andar mais raso, na região do povoado que dá a missão, onde o inimigo pedido nasce; 0 se um mod o tirou de lá */
	public static int firstFloor(Quest q) {
		int region = 0;
		for (Folk f : FOLK) if (f.quest == q) region = f.town;
		return QuestLine.firstFloor(q.item, Regions.BOSS[region - 1] + 1, Regions.BOSS[region]);
	}

	/** um inimigo caiu (ou virou aliado): conta nas missões aceitas que pedem esse tipo, com as variantes dele */
	public static void slain(Mob mob) {
		if (Dungeon.hero == null) return;
		QuestLine.slain(mob);
		Log log = Dungeon.hero.buff(Log.class);
		if (log == null || (log.taken & ~log.done) == 0) return;
		for (Folk f : FOLK) {
			Quest q = f.quest;
			if (q == null || q.kind != KILL || (log.taken & (1 << q.id)) == 0 || (log.done & (1 << q.id)) != 0) continue;
			//mapa de mod sem esse inimigo: vale qualquer um, para a missão nunca ficar impossível
			if (log.kills[q.id] >= q.amount || (!q.item.isInstance(mob) && firstFloor(q) > 0)) continue;
			QuestLine.tell(Tr.t(f.name), ++log.kills[q.id], q.amount);
		}
	}

	static int have(Hero hero, Log log, Quest q) {
		switch (q.kind) {
			case KILL: return log.kills[q.id];
			case ITEM: return count(hero, q.item);
			case GOLD: return Dungeon.gold;
			default: return Regions.deepest();
		}
	}

	public static boolean ready(Hero hero, Log log, Quest q) {
		return have(hero, log, q) >= q.amount;
	}

	public static String progress(Hero hero, Log log, Quest q) {
		int n = Math.max(0, Math.min(q.amount, have(hero, log, q)));
		switch (q.kind) {
			case KILL: {
				int first = firstFloor(q);
				return Tr.t("Enemies defeated: ") + n + Tr.t(" of ") + q.amount + "."
						+ (first > 0 ? " " + Tr.t("They live from floor %d on.", first) : " " + Tr.t("Any enemy counts."));
			}
			case GOLD: return Tr.t("You have ") + Dungeon.gold + Tr.t(" gold.");
			case DEEP: return Tr.t("Deepest floor reached: ") + Regions.deepest() + ".";
			default: return Tr.t("You have ") + n + Tr.t(" of ") + q.amount + ".";
		}
	}

	public static void complete(Hero hero, Log log, Quest q) {
		log.done |= 1 << q.id;
		if (q.kind == ITEM) take(hero, q.item, q.amount);
		if (q.kind == GOLD) Dungeon.gold -= q.amount;
		for (Item item : reward(q)) give(item);
	}

	/** o que a missão paga; a varinha de Lorcan e o anel de Scáthach já vêm melhorados, porque chegam tarde no jogo */
	public static Item[] reward(Quest q) {
		switch (q.reward) {
			case R_LEGENDARY: return new Item[]{Prize.forHero(Dungeon.hero, Prize.LEGENDARY)};
			case R_RARE: return new Item[]{Prize.forHero(Dungeon.hero, Prize.RARE)};
			case R_UPGRADE: return new Item[]{new ScrollOfUpgrade().identify(false)};
			case R_STRENGTH: return new Item[]{new PotionOfStrength().identify(false)};
			case R_HEALING: return new Item[]{new PotionOfHealing().quantity(2).identify(false)};
			default: {
				Generator.Category c = q.reward == R_RING || q.reward == R_RING4 ? Generator.Category.RING
						: q.reward == R_WAND3 ? Generator.Category.WAND : Generator.Category.ARTIFACT;
				Item item = Generator.randomUsingDefaults(c);
				if (item == null) item = Generator.randomUsingDefaults(Generator.Category.RING);
				int level = q.reward == R_WAND3 ? 3 : q.reward == R_RING4 ? 4 : 0;
				if (item.level() < level) item.upgrade(level - item.level());
				item.cursed = false;
				item.identify(false);
				return new Item[]{item};
			}
		}
	}

	private static void give(Item item) {
		GLog.p(Tr.t("You received: ") + item.title());
		if (!item.collect()) Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
	}

	// ---------------- portal do chefe ----------------

	/** um chefe morreu: se for o chefe de uma região (1 a 4) e não sobrou outro chefe vivo, abre o portal para o povoado */
	public static void onDeath(Mob mob) {
		if (Dungeon.hero == null || Dungeon.level == null || !mob.properties().contains(Char.Property.BOSS)) return;
		if (!Regions.fits()) return;
		int r = bossRegion(Dungeon.levelName);
		boolean last = Dungeon.levelName != null && Dungeon.levelName.equals(Regions.floor(Regions.BOSS[Regions.COUNT - 1]));
		if (r < 0 && !last) return;
		for (Mob m : Dungeon.level.mobs) {
			if (m != mob && m.isAlive() && m.properties().contains(Char.Property.BOSS)) return;
		}
		if (last) {
			openHome(Dungeon.level);
			return;
		}
		Ending.State s = Ending.state(Dungeon.hero);
		if ((s.bossDown & (1 << r)) != 0) return;
		//chefe da região 1: deixa o amuleto falso; a região 2 só abre depois (FakeAmulet)
		if (r == 0 && FakeAmulet.bossFell(mob)) return;
		s.bossDown |= 1 << r;
		Portal gate = gate(Dungeon.level, r, Dungeon.hero.pos);
		if (gate != null) GameScene.add(gate);
		GLog.p(Tr.t("The boss has fallen! A portal to ") + Tr.t(NAMES[r + 1]) + Tr.t(" has opened, and Region ") + (r + 2) + Tr.t(" is unlocked on the map."));
	}

	/** região (0 a 3) cujo chefe fica neste andar, ou -1 (o chefe da última região não abre povoado) */
	public static int bossRegion(String level) {
		for (int r = 0; r < Regions.COUNT - 1; r++) {
			if (level != null && level.equals(Regions.floor(Regions.BOSS[r]))) return r;
		}
		return -1;
	}

	/** portal para o povoado da região seguinte, perto do herói */
	static Portal gate(Level level, int r, int heroPos) {
		for (Mob m : level.mobs) if (m instanceof Portal) return null;
		int cell = Place.near(level, heroPos, 1, 6, c -> level.passable[c] && !level.solid[c]
				&& level.findMob(c) == null && level.heaps.get(c) == null && level.getTransition(c) == null);
		if (cell < 0) return null;
		Portal p = new Portal();
		p.pos = cell;
		p.gate = r + 1;
		return p;
	}

	/** o mini chefe (BossFloor.win) ou o chefe da última região caiu: abre o portal de volta para a vila */
	public static void openHome(Level level) {
		Portal p = homeGate(level, Dungeon.hero.pos);
		if (p == null) return;
		GameScene.add(p);
		Fx.vortex(p.pos, 0x946BF2, 1.5f);
		GLog.p(Tr.t("A portal back to town has opened: ") + Tr.t(NAMES[p.home]) + ".");
	}

	/** portal de volta para a vila da região deste andar, perto do herói e sem fechar passagem; null se já há um */
	static Portal homeGate(final Level level, final int heroPos) {
		for (Mob m : level.mobs) if (m instanceof Portal) return null;
		int town = 0;
		if (Regions.fits()) {
			int n = Floors.number(Dungeon.levelName);
			while (town + 1 < Regions.COUNT && n > Regions.BOSS[town]) town++;
		}
		if (!Dungeon.layout.getDungeon().containsKey(KEYS[town])) return null;
		//nas arenas de lava a água do mapa queima
		final boolean lava = level instanceof BossFloor && ((BossFloor) level).lava();
		int cell = Place.near(level, heroPos, 2, 12, c -> Place.roomy(level, c, heroPos) && level.getTransition(c) == null && !(lava && level.water[c]));
		if (cell < 0) cell = Place.near(level, heroPos, 1, 12, c -> level.passable[c] && !level.solid[c] && !(lava && level.water[c])
				&& level.findMob(c) == null && level.heaps.get(c) == null && level.getTransition(c) == null);
		if (cell < 0) return null;
		Portal p = new Portal();
		p.pos = cell;
		p.home = town;
		return p;
	}
}
