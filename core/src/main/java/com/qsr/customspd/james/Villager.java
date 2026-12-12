package com.qsr.customspd.james;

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
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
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
	abstract String[] lines();
	/** quantas casas se afasta; 0 fica parado */
	abstract int range();
	/** 0 sem missão, 1 ferreiro, 2 padeira, 3 velho, 6 runista */
	int quest() { return 0; }

	@Override public String name() { return label(); }
	@Override public String description() { return "Mora na aldeia."; }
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
					&& Dungeon.level.map[to] != Terrain.OPEN_DOOR && Dungeon.level.getTransition(to) == null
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
		//o Ferreiro tem a missão do martelo e a forja de raridade, além da missão comum
		if (this instanceof Smith) {
			final ArrayList<String> options = new ArrayList<>();
			if (!HammerQuest.done(hero)) options.add("Martelo roubado");
			options.add("Missão");
			if (Forge.hasAny(hero)) options.add("Forja de raridade");
			options.add("Nada");
			if (options.size() > 2) {
				GameScene.show(new WndOptions(label(), "O que precisa?", options.toArray(new String[0])) {
					@Override protected void onSelect(int index) {
						if (index < 0) return;
						String o = options.get(index);
						if (o.equals("Martelo roubado")) HammerQuest.talk(hero);
						else if (o.equals("Missão")) questTalk(hero);
						else if (o.equals("Forja de raridade")) Forge.open(hero);
					}
				});
				return;
			}
		}
		questTalk(hero);
	}

	private void questTalk(final Hero hero) {
		final int q = quest();
		final Ending.State state = Ending.state(hero);
		if (q == 0 || (state.questsDone & (1 << q)) != 0) {
			say(Random.element(lines()));
			return;
		}
		if (q == 6) {
			runistTalk(hero, state);
			return;
		}
		final String ask = q == 1 ? "Me traga 10 fragmentos e eu pago com um Pergaminho de Melhoria."
				: q == 4 ? "Seu cajado é pequeno demais para um mago do seu nível. Me traga 20 fragmentos e um Núcleo Arcano, "
						+ "que um mini-chefe das cavernas carrega, e eu forjo o Grande Cajado Arcano. Sua varinha continua dentro dele."
				: q == 2 ? "Me traga 3 carnes misteriosas e eu pago com comida e uma poção de cura."
				: "Derrote o mini-chefe da primeira região (os esgotos) e eu te dou um anel.";
		if ((state.questsTaken & (1 << q)) == 0) {
			GameScene.show(new WndOptions(label(), ask, "Aceitar missão", "Agora não") {
				@Override protected void onSelect(int index) {
					if (index == 0) {
						state.questsTaken |= 1 << q;
						GLog.p("Missão aceita.");
					}
				}
			});
		} else if (ready(hero, state, q)) {
			complete(hero, state, q);
			say("Muito obrigado! Aqui está sua recompensa.");
		} else {
			say("Ainda não deu. " + ask);
		}
	}

	/** Mestre Teobaldo e a runa de teleporte que ele acha que não presta */
	private void runistTalk(final Hero hero, final Ending.State state) {
		if ((state.questsTaken & (1 << 6)) == 0) {
			GameScene.show(new WndOptions(label(),
					"Meu irmão desceu para a masmorra fazendo varinhas, e eu fiquei aqui com as runas. "
					+ "Vinte invernos gravando uma única runa. Era para ela me levar direto ao fundo da masmorra, "
					+ "onde dizem que está o Amuleto. E o que ela faz? Me larga de volta aqui na praça, toda vez! "
					+ "Torta, inútil, um fracasso. Preciso recomeçar do zero.\n\n"
					+ "Faça um favor a este velho: me traga 2 pedras rúnicas da masmorra, de qualquer tipo. "
					+ "Em troca você leva essa porcaria. Pelo menos serve de peso de papel.",
					"Aceitar missão", "Agora não") {
				@Override protected void onSelect(int index) {
					if (index == 0) {
						state.questsTaken |= 1 << 6;
						GLog.p("Missão aceita.");
					}
				}
			});
		} else if (ready(hero, state, 6)) {
			complete(hero, state, 6);
			say("Pedras boas! Tome a runa, e não venha reclamar depois. Quando a coisa apertar lá embaixo, "
					+ "ela só sabe te trazer de volta para cá... Espera. Você está sorrindo por quê?");
		} else {
			say("Ainda não? Pedras rúnicas, duas, de qualquer tipo. Elas brilham no chão da masmorra, não tem erro.");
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
	static com.qsr.customspd.items.weapon.melee.MagesStaff staffOf(Hero hero) {
		for (Item i : hero.belongings) {
			if (i instanceof com.qsr.customspd.items.weapon.melee.MagesStaff && !(i instanceof GreatStaff)) {
				return (com.qsr.customspd.items.weapon.melee.MagesStaff) i;
			}
		}
		return null;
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

	static boolean ready(Hero hero, Ending.State state, int q) {
		if (q == 1) return count(hero, Fragments.class) >= 10;
		if (q == 2) return count(hero, MysteryMeat.class) >= 3;
		if (q == 6) return runestones(hero) >= 2;
		if (q == 4) return count(hero, Fragments.class) >= 20 && count(hero, ArcaneCore.class) >= 1 && staffOf(hero) != null;
		return (state.miniBosses & Ending.FIRST_BOSS_DEAD) != 0;
	}

	static void complete(Hero hero, Ending.State state, int q) {
		state.questsDone |= 1 << q;
		if (q == 1) {
			take(hero, Fragments.class, 10);
			give(hero, new ScrollOfUpgrade().identify(false));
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
			GLog.p("O Ferreiro forjou o Grande Cajado Arcano!");
		} else if (q == 2) {
			take(hero, MysteryMeat.class, 3);
			give(hero, new Pasty());
			give(hero, new PotionOfHealing().identify(false));
		} else {
			Item ring = Generator.randomUsingDefaults(Generator.Category.RING);
			ring.cursed = false;
			ring.identify(false);
			give(hero, ring);
		}
	}

	private static void give(Hero hero, Item item) {
		GLog.p("Você recebeu: " + item.title());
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
		put(level, new Runist(), 23, 19, heroPos);
		put(level, new Smith(), 13, 9, heroPos);
		put(level, new Baker(), 17, 24, heroPos);
		put(level, new Elder(), 14, 17, heroPos);
		put(level, new Man(), 22, 14, heroPos);
		put(level, new Woman(), 12, 18, heroPos);
		put(level, new Boy(), 18, 15, heroPos);
		put(level, new Girl(), 9, 17, heroPos);
		put(level, new Fisher(), 3, 19, heroPos);
		put(level, new Farmer(), 27, 25, heroPos);
		put(level, new Dog(), 15, 20, heroPos);
		put(level, new Chicken(), 26, 13, heroPos);
		put(level, new Chicken(), 27, 14, heroPos);
		put(level, new Chicken(), 25, 14, heroPos);
	}

	/** põe o morador na casa livre mais perto do ponto pedido */
	private static void put(Level level, Villager v, int x, int y, int heroPos) {
		int cell = Place.near(level, x + y * level.width(), 0, 4, c -> c != heroPos && level.passable[c]
				&& level.findMob(c) == null && level.heaps.get(c) == null);
		if (cell < 0) return;
		v.pos = v.home = cell;
		level.mobs.add(v);
	}

	public static class Smith extends Villager {
		{ spriteClass = VillagerSprite.Smith.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return "Ferreiro"; }
		@Override int range() { return 0; }
		@Override String[] lines() { return new String[]{"O aço não se dobra sozinho.", "Fragmentos viram coisa boa na minha bigorna."}; }
		@Override int quest() {
			//Grande Cajado: só Mago nível 15+, e sem a missão dos fragmentos em andamento
			Hero h = Dungeon.hero;
			Ending.State s = Ending.state(h);
			boolean fragActive = (s.questsTaken & 2) != 0 && (s.questsDone & 2) == 0;
			boolean staffDone = (s.questsDone & (1 << 4)) != 0;
			if (staffQuestActive(h)) return 4;
			if (!fragActive && !staffDone && h.heroClass == com.qsr.customspd.actors.hero.HeroClass.MAGE && h.lvl >= 15) return 4;
			return 1;
		}
	}

	public static class Runist extends Villager {
		{ spriteClass = VillagerSprite.Runist.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return "Mestre Teobaldo, o Runista"; }
		@Override public String description() { return "Irmão mais velho do Fabricante de Varinhas: mesma careca, mesmo bigode, manto azul em vez de vermelho. "
				+ "Tem os dedos manchados de tinta e resmunga sobre uma runa que não deu certo."; }
		@Override int range() { return 0; }
		@Override String[] lines() { return new String[]{"Ainda acha graça daquela runa torta? Hmpf.",
				"Meu irmão desceu para a masmorra para fazer varinhas. Eu fiquei. Alguém tinha que ter juízo nesta família.",
				"Se encontrar um velho de manto vermelho lá embaixo, diga que o irmão dele mandou lembranças. E que as runas dele são melhores.",
				"Uma runa de verdade leva ao fundo. A minha só sabe voltar para casa.",
				"Se a runa te salvou lá embaixo, não me conte. Vou ficar com inveja."}; }
		@Override int quest() { return 6; }
	}

	public static class Baker extends Villager {
		{ spriteClass = VillagerSprite.Baker.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return "Padeira"; }
		@Override int range() { return 0; }
		@Override String[] lines() { return new String[]{"Pão quente antes de descer faz bem.", "Não coma carne estranha crua, por favor."}; }
		@Override int quest() { return 2; }
	}

	public static class Elder extends Villager {
		{ spriteClass = VillagerSprite.Elder.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return "Velho Anselmo"; }
		@Override int range() { return 0; }
		@Override String[] lines() { return new String[]{"Há um inimigo mais forte que os outros em cada região.", "Nos andares terminados em 5 passa um mercador viajante."}; }
		@Override int quest() { return 3; }
	}

	public static class Man extends Villager {
		{ spriteClass = VillagerSprite.Man.class; }
		@Override String label() { return "Aldeão"; }
		@Override int range() { return 3; }
		@Override String[] lines() { return new String[]{"Dizem que o chão de alguns andares é puro gelo.", "Quando o teto rachar lá embaixo, corra."}; }
	}

	public static class Woman extends Villager {
		{ spriteClass = VillagerSprite.Woman.class; }
		@Override String label() { return "Aldeã"; }
		@Override int range() { return 3; }
		@Override String[] lines() { return new String[]{"Três pedras rúnicas e um pouco de energia transmutam o destino.", "A Sacerdotisa cuida do templo ao sul."}; }
	}

	public static class Boy extends Villager {
		{ spriteClass = VillagerSprite.Boy.class; }
		@Override String label() { return "Menino"; }
		@Override int range() { return 5; }
		@Override String[] lines() { return new String[]{"Quando eu crescer vou buscar o Amuleto!", "Vi uma besta verde que estoura em gás!"}; }
	}

	public static class Girl extends Villager {
		{ spriteClass = VillagerSprite.Girl.class; }
		@Override String label() { return "Menina"; }
		@Override int range() { return 5; }
		@Override String[] lines() { return new String[]{"Você viu meu cachorro?", "As galinhas fugiram de novo."}; }
	}

	public static class Fisher extends Villager {
		{ spriteClass = VillagerSprite.Fisher.class; properties.add(Property.IMMOVABLE); }
		@Override String label() { return "Pescador"; }
		@Override int range() { return 0; }
		@Override String[] lines() { return new String[]{"Hoje o rio congelou.", "Paciência pega mais peixe que força."}; }
	}

	public static class Farmer extends Villager {
		{ spriteClass = VillagerSprite.Farmer.class; }
		@Override String label() { return "Fazendeiro"; }
		@Override int range() { return 2; }
		@Override String[] lines() { return new String[]{"Com esse frio, só planto esperança.", "Leve sementes. Elas salvam vidas."}; }
	}

	public static class Dog extends Villager {
		{ spriteClass = VillagerSprite.Dog.class; }
		@Override String label() { return "Cachorro"; }
		@Override int range() { return 6; }
		@Override String[] lines() { return new String[]{"Au! Au!", "*abana o rabo*"}; }
	}

	public static class Chicken extends Villager {
		{ spriteClass = VillagerSprite.Chicken.class; }
		@Override String label() { return "Galinha"; }
		@Override int range() { return 3; }
		@Override String[] lines() { return new String[]{"Có, có."}; }
	}
}
