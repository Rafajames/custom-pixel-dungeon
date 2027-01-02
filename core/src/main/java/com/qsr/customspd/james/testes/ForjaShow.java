package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.Forja;
import com.qsr.customspd.james.FragmentTable;
import com.qsr.customspd.james.Fragments;
import com.qsr.customspd.james.WndFragments;
import com.qsr.customspd.james.Merge;
import com.qsr.customspd.james.MerchantSprite;
import com.qsr.customspd.james.SharpenRune;
import com.qsr.customspd.james.WndForja;
import com.qsr.customspd.james.WndShop;
import com.qsr.customspd.messages.Tr;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.MailArmor;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.Longsword;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.Spear;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndInfoItem;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

import java.util.ArrayList;

/**
 * Prévia da Forja única (teste automático com JAMES_VITRINE=forja, janela em pé como no celular):
 * fotografa a janela da forja com vários itens e graus, a ficha do item com "de onde vem o dano"
 * e os menus do Ferreiro e da Bancada. Com JAMES_VITRINE=juntar, as telas de juntar itens repetidos.
 */
public class ForjaShow {

	public static final boolean ON = "forja".equals(System.getenv("JAMES_VITRINE")) || "juntar".equals(System.getenv("JAMES_VITRINE"))
			|| "ferreiros".equals(System.getenv("JAMES_VITRINE"));
	/** o menu de cada ferreiro e a troca por fragmentos (JAMES_VITRINE=ferreiros) */
	private static final boolean SMITHS = "ferreiros".equals(System.getenv("JAMES_VITRINE"));
	/** só as telas de juntar itens repetidos (JAMES_VITRINE=juntar) */
	private static final boolean MERGE = "juntar".equals(System.getenv("JAMES_VITRINE"));

	private static int step = 0;
	private static Longsword sword;
	private static Spear spear;
	private static MailArmor mail;
	private static MagesStaff staff;
	private static WandOfFireblast wand;

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	/** finge que o herói já chegou ao andar n */
	private static void deepest(int n) {
		String best = null;
		for (String name : Floors.path()) {
			if (Floors.number(name) >= n) { best = name; break; }
		}
		Dungeon.visited = best == null ? new String[0] : new String[]{best};
	}

	/** n de cada tipo */
	private static void fragments(Hero hero, int n) {
		for (Item i : new ArrayList<Item>(hero.belongings.backpack.items)) {
			if (i instanceof Fragments) i.detachAll(hero.belongings.backpack);
		}
		if (n > 0) for (int k = 0; k < Fragments.KINDS; k++) new Fragments(k).quantity(n).collect();
	}

	private static <T extends Item> T give(T item, int level) {
		item.identify();
		item.studied = true;
		if (level > 0) item.level(level);
		item.collect();
		return item;
	}

	public static void frame(String dir) {
		Game.fixedStep = 1 / 30f;
		Hero hero = Dungeon.hero;
		step++;
		try {
			if (step == 1) {
				closeAll();
				sword = give(new Longsword(), 3);
				spear = give(new Spear(), 5);
				mail = give(new MailArmor(), 2);
				staff = give(new MagesStaff(new WandOfFireblast()), 4);
				wand = give(new WandOfFireblast(), 3);
				hero.STR = 16;
				deepest(12);
				fragments(hero, 22);
				if (MERGE) mergeSetup(hero);
			}
			if (SMITHS) {
				smithFrame(dir, hero);
				return;
			}
			if (MERGE) {
				mergeFrame(dir, hero);
				return;
			}
			int[] at = {5, 30, 55, 80, 105, 130, 155, 180, 205, 230, 255, 280, 305, 330, 355, 380, 405, 430, 455, 480, 505, 530, 555, 580, 605};
			for (int k = 0; k < at.length; k++) {
				if (step == at[k]) open(k, hero);
				if (step == at[k] + 18) {
					capture(dir + "/forja_" + (k + 1) + ".png");
					closeAll();
				}
			}
			if (step > 640) {
				AutoTest.log("OK previa forja");
				Game.fixedStep = 0;
				AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa forja: " + e);
			AutoTest.finish();
		}
	}

	private static WndOptions menu() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof WndOptions) return (WndOptions) g;
		return null;
	}

	private static boolean bag() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof com.qsr.customspd.windows.WndBag) return true;
		return false;
	}

	/** o texto dos botões do menu aberto */
	private static ArrayList<String> buttons(WndOptions w) {
		ArrayList<String> out = new ArrayList<>();
		for (Gizmo g : w.snapshot()) if (g instanceof com.qsr.customspd.ui.RedButton) out.add(((com.qsr.customspd.ui.RedButton) g).text());
		return out;
	}

	private static com.qsr.customspd.actors.mobs.npcs.NPC smith(int n) {
		if (n == 0) return new com.qsr.customspd.james.Villager.Smith();
		if (n == 3) return new com.qsr.customspd.actors.mobs.npcs.Blacksmith();
		for (int i = 0; i < com.qsr.customspd.james.Towns.FOLK.length; i++) {
			com.qsr.customspd.james.Towns.TownFolk f = new com.qsr.customspd.james.Towns.TownFolk();
			f.who(i);
			if (f.smith() && f.folk().town == n) return f;
		}
		return null;
	}

	/** os quatro ferreiros: o mesmo menu, e a primeira função abre a mochila; no fim, uma troca de verdade */
	private static void smithFrame(String dir, Hero hero) {
		if (step == 2) { //a tela do celular, sem o painel da mochila do computador
			com.qsr.customspd.SPDSettings.interfaceSize(0);
			com.qsr.customspd.ShatteredPixelDungeon.seamlessResetScene();
		}
		if (step < 60) return;
		int n = step / 60 - 1, at = step % 60;
		if (n < 4) {
			if (at == 5) {
				com.qsr.customspd.actors.mobs.npcs.NPC npc = smith(n);
				npc.pos = hero.pos + 1;
				GameScene.add(npc);
				npc.interact(hero);
				Dungeon.level.mobs.remove(npc);
			}
			if (at == 25) {
				capture(dir + "/ferreiro_" + (n + 1) + ".png");
				ArrayList<String> names = buttons(menu());
				int k = names.indexOf(Tr.t("Forge"));
				AutoTest.log((k >= 0 && names.subList(k, names.size()).equals(java.util.Arrays.asList(Tr.t("Forge"), Tr.t("Merge items"), Tr.t("Nothing")))
						? "OK" : "FALHA") + " menu do ferreiro " + (n + 1) + ": " + names);
				WndOptions w = menu();
				w.hide();
				w.choose(k);
			}
			if (at == 45) {
				AutoTest.log((bag() ? "OK" : "FALHA") + " ferreiro " + (n + 1) + " abre a escolha do item");
				if (n == 0) capture(dir + "/ferreiro_escolha.png");
			}
			if (at == 55) closeAll();
			return;
		}
		if (n < 11) { //a tabela só nos Registros do diário; a forja e o fragmento sem ela
			if (at == 5) {
				if (n == 4) {
					com.qsr.customspd.windows.WndJournal.last_index = 4;
					GameScene.show(new com.qsr.customspd.windows.WndJournal());
				} else if (n == 5) GameScene.show(new WndFragments());
				else if (n == 6) GameScene.show(new WndForja(hero, sword));
				else if (n == 7) { //a janela mais alta: épica, encantada, na mão e com outra igual
					sword.rarity = 2;
					sword.enchant(new com.qsr.customspd.items.weapon.enchantments.Blazing());
					give(new Longsword(), 1);
					GameScene.show(new WndForja(hero, sword));
				} else if (n == 8) { //desmontar pela janela
					for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
					com.qsr.customspd.james.WndForja w = new WndForja(hero, spear);
					GameScene.show(w);
					w.dismantle();
				} else if (n == 9) GameScene.show(new WndForja(hero, hero.belongings.armor()));
				else for (Item i : hero.belongings.backpack) if (i instanceof Fragments) {
					GameScene.show(new com.qsr.customspd.windows.WndUseItem(null, i));
					break;
				}
			}
			if (at == 25) capture(dir + "/tabela_" + (n - 3) + ".png");
			if (at == 30) closeAll();
			return;
		}
		if (at == 5) {
			int before = Fragments.count(hero, Fragments.WEAPON), worth = com.qsr.customspd.james.SalvageBench.value(sword);
			com.qsr.customspd.james.SalvageBench.dismantle(hero, sword);
			AutoTest.log((!hero.belongings.contains(sword) && Fragments.count(hero, Fragments.WEAPON) == before + worth ? "OK" : "FALHA") + " espada virou " + worth + " fragmentos");
			AutoTest.log("OK previa ferreiros");
			Game.fixedStep = 0;
			AutoTest.finish();
		}
	}

	private static Longsword one, two;

	private static void mergeSetup(Hero hero) {
		spear.detachAll(hero.belongings.backpack);
		give(new Spear(), 0);
		sword.detachAll(hero.belongings.backpack);
		one = give(new Longsword(), 2);
		one.enchant(new com.qsr.customspd.items.weapon.enchantments.Blazing());
		two = give(new Longsword(), 1);
		two.rarity = two.giftRarity = 1;
		Dungeon.gold = 1000;
	}

	private static void mergeFrame(String dir, Hero hero) {
		int shot = step / 30, at = step % 30;
		if (at == 5) {
			if (shot == 0) GameScene.show(new WndOptions(Tr.t("Blacksmith"), Tr.t("What do you need?"), Tr.t("Stolen hammer"), Tr.t("Quest"), Tr.t("Forge"), Tr.t("Merge items"), Tr.t("Nothing")));
			else if (shot == 1) Merge.open(hero);
			else if (shot == 2) GameScene.show(new WndInfoItem(Merge.result(one, two)));
			else if (shot == 3) GameScene.show(new WndForja(hero, one));
			else if (shot == 4) {
				Item kept = Merge.merge(hero, one, two);
				AutoTest.log((kept == one && !hero.belongings.contains(two) ? "OK" : "FALHA") + " juntou: " + (kept == null ? "nada" : kept.title()));
			} else if (shot == 5) GameScene.show(new WndForja(hero, one));
			else if (shot == 6) { //a gasta valia mais do que o +1: sobra em fragmentos
				one.level(5);
				give(new Longsword(), 5);
				GameScene.show(new com.qsr.customspd.james.WndMerge(hero, one, Merge.mates(hero, one).get(0)));
			} else if (shot == 7) { //falta identificar
				Longsword raw = new Longsword();
				raw.collect();
				GameScene.show(new com.qsr.customspd.james.WndMerge(hero, one, raw));
			} else if (shot == 8) { //anel
				com.qsr.customspd.items.rings.Ring r = give(new com.qsr.customspd.items.rings.RingOfHaste(), 2);
				give(new com.qsr.customspd.items.rings.RingOfHaste(), 1);
				GameScene.show(new com.qsr.customspd.james.WndMerge(hero, r, Merge.mates(hero, r).get(0)));
			} else if (shot == 9) { //cajado, sem ouro
				Item s = give(new com.qsr.customspd.james.Staves.Storm(), 3);
				give(new com.qsr.customspd.james.Staves.Storm(), 0).rarity = 1;
				Dungeon.gold = 60;
				GameScene.show(new com.qsr.customspd.james.WndMerge(hero, s, Merge.mates(hero, s).get(0)));
			} else if (shot == 10) { //sem repetidas
				for (Item i : new ArrayList<Item>(hero.belongings.backpack.items)) if (Merge.accepts(i)) i.detachAll(hero.belongings.backpack);
				Merge.open(hero);
			}
		}
		if (at == 25) {
			capture(dir + "/juntar_" + (shot + 1) + ".png");
			closeAll();
		}
		if (shot > 10) {
			AutoTest.log("OK previa juntar");
			Game.fixedStep = 0;
			AutoTest.finish();
		}
	}

	/** regras de juntar itens repetidos (roda no teste rápido) */
	static boolean mergeRules(Hero hero) {
		int before = Fragments.count(hero, Fragments.WEAPON);
		com.qsr.customspd.items.KindOfWeapon hand = hero.belongings.weapon, off = hero.belongings.secondWep;
		boolean ok = true;
		int gold = Dungeon.gold;
		Dungeon.gold = 10000;
		//maior nível +1, maior grau, encantamento da que tem; o nível da gasta volta em fragmentos
		Longsword a = give(new Longsword(), 1), b = give(new Longsword(), 3);
		a.rarity = a.giftRarity = 2;
		b.enchant(new com.qsr.customspd.items.weapon.enchantments.Blazing());
		ok &= Merge.mates(hero, a).contains(b) && Merge.leftover(a, b) == 5 && Merge.price(a, b) == 125;
		ok &= Merge.merge(hero, a, b) == a && a.trueLevel() == 4 && a.rarity == 2 && a.enchantment != null
				&& hero.belongings.contains(a) && !hero.belongings.contains(b) && Fragments.count(hero, Fragments.WEAPON) == before + 5 && Dungeon.gold == 9875;
		//arma na mão continua na mão, mesmo escolhida em segundo; a sobra volta em fragmentos
		Longsword c = give(new Longsword(), 6);
		a.detachAll(hero.belongings.backpack);
		hero.belongings.weapon = a;
		int back = Merge.leftover(c, a);
		ok &= back == 0;
		ok &= Merge.merge(hero, c, a) == a && hero.belongings.weapon == a && a.trueLevel() == 9 && a.rarity == 2
				&& !hero.belongings.contains(c) && Fragments.count(hero, Fragments.WEAPON) == before + 5 + back;
		//+5 com +5 dá +8 e devolve 5 fragmentos (pergunta do James, 31/12)
		Longsword five = new Longsword(), other5 = new Longsword();
		five.level(5);
		other5.level(5);
		ok &= Merge.level(five, other5) == 8 && Merge.leftover(five, other5) == 5;
		//recusas: a mesma arma, tipos diferentes, sem identificar, amaldiçoada, cajado
		Longsword raw = new Longsword(), bad = new Longsword();
		bad.identify();
		bad.cursed = true;
		Spear other = new Spear();
		other.identify();
		ok &= Merge.merge(hero, a, a) == null && Merge.merge(hero, a, other) == null && Merge.merge(hero, a, raw) == null
				&& Merge.merge(hero, a, bad) == null && !Merge.accepts(new MagesStaff()) && a.trueLevel() == 9;
		//anel no dedo continua no dedo; cajado soma nível, grau e carga; sem ouro não junta
		com.qsr.customspd.items.KindofMisc misc = hero.belongings.misc;
		com.qsr.customspd.items.rings.RingOfHaste r1 = give(new com.qsr.customspd.items.rings.RingOfHaste(), 1), r2 = give(new com.qsr.customspd.items.rings.RingOfHaste(), 0);
		r1.detachAll(hero.belongings.backpack);
		hero.belongings.misc = r1;
		ok &= Merge.price(r2, r1) == 150 && Merge.merge(hero, r2, r1) == r1 && r1.trueLevel() == 2 && hero.belongings.misc == r1 && !hero.belongings.contains(r2);
		hero.belongings.misc = misc;
		com.qsr.customspd.james.Staves.Storm s1 = give(new com.qsr.customspd.james.Staves.Storm(), 2), s2 = give(new com.qsr.customspd.james.Staves.Storm(), 0);
		s2.rarity = s2.giftRarity = 1;
		Dungeon.gold = 199;
		ok &= Merge.price(s1, s2) == 200 && Merge.merge(hero, s1, s2) == null && hero.belongings.contains(s2);
		Dungeon.gold = 200;
		ok &= Merge.merge(hero, s1, s2) == s1 && s1.trueLevel() == 3 && s1.rarity == 1 && s1.maxCharges == 6 && Dungeon.gold == 0;
		s1.detachAll(hero.belongings.backpack);
		Dungeon.gold = gold;
		hero.belongings.weapon = hand;
		hero.belongings.secondWep = off;
		Fragments.spend(hero, Fragments.WEAPON, back + 5);
		return ok;
	}

	private static void open(int k, Hero hero) {
		switch (k) {
			case 0: //menu do Ferreiro na aldeia
				GameScene.show(new WndOptions(Tr.t("Blacksmith"), Tr.t("What do you need?"), Tr.t("Stolen hammer"), Tr.t("Quest"), Tr.t("Forge"), Tr.t("Nothing")));
				break;
			case 1: //espada comum, pronta para Raro
				GameScene.show(new WndForja(hero, sword));
				break;
			case 2: //forjou: Raro; falta andar para o Épico
				Forja.forge(hero, sword);
				GameScene.show(new WndForja(hero, sword));
				break;
			case 3: //Épico, pronta para Lendário
				deepest(55);
				fragments(hero, 100);
				Forja.forge(hero, sword);
				GameScene.show(new WndForja(hero, sword));
				break;
			case 4: //Lendária: nome de lenda
				Forja.forge(hero, sword);
				GameScene.show(new WndForja(hero, sword));
				break;
			case 5: //ficha da espada com de onde vem o dano
				GameScene.show(new WndInfoItem(sword));
				break;
			case 6: //armadura épica
				mail.rarity = 2;
				GameScene.show(new WndForja(hero, mail));
				break;
			case 7: //cajado do mago, raro
				deepest(62);
				fragments(hero, 90);
				staff.rarity = 1;
				staff.updateWand(false);
				GameScene.show(new WndForja(hero, staff));
				break;
			case 8: //arco do arqueiro
				SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
				if (bow == null) bow = give(new SpiritBow(), 2);
				GameScene.show(new WndForja(hero, bow));
				break;
			case 9: //varinha solta
				GameScene.show(new WndForja(hero, wand));
				break;
			case 10: //bancada de desmonte
				GameScene.show(new WndOptions(Tr.t("Bench"), Tr.t("What do you want to do?"), Tr.t("Dismantle"), Tr.t("Forge")));
				break;
			case 11: { //mercador com o Bracelete do Mestre Ladrão: botão de roubar a Runa de Afiar
				com.qsr.customspd.items.artifacts.MasterThievesArmband band = new com.qsr.customspd.items.artifacts.MasterThievesArmband();
				band.identify();
				band.activate(hero);
				band.charge(hero, 50);
				Dungeon.gold = 300;
				final ArrayList<WndShop.Entry> list = new ArrayList<>();
				list.add(new WndShop.Entry(new SharpenRune(), WndShop.scale(400), true, new Runnable() { public void run() {} }));
				list.add(new WndShop.Entry(new Fragments().quantity(10), WndShop.scale(175), true, new Runnable() { public void run() {} }));
				GameScene.show(new WndShop(new WndShop.Shop() {
					@Override public String title() { return "Mercador viajante"; }
					@Override public com.watabou.noosa.Image icon() { return new MerchantSprite.Wanderer(); }
					@Override public ArrayList<WndShop.Entry> entries() { return list; }
					@Override public void sell() {}
					@Override public void caught() {}
				}, 0, 0));
				break;
			}
			case 12: //diário, nos Registros, onde fica a tabela de fragmentos
				give(new Longsword(), 2);
				give(new com.qsr.customspd.items.rings.RingOfHaste(), 3);
				give(new com.qsr.customspd.items.rings.RingOfMight(), 0);
				new com.qsr.customspd.items.weapon.melee.Mace().collect();
				FragmentTable.select(Fragments.WEAPON);
				com.qsr.customspd.windows.WndJournal.last_index = 4;
				GameScene.show(new com.qsr.customspd.windows.WndJournal());
				break;
			case 13:
				GameScene.show(new WndFragments(Fragments.ARMOR));
				break;
			case 14:
				GameScene.show(new WndFragments(Fragments.WAND));
				break;
			case 15:
				GameScene.show(new WndFragments(Fragments.RING));
				break;
			case 16: //anel na forja
				GameScene.show(new WndForja(hero, hero.belongings.getItem(com.qsr.customspd.items.rings.RingOfHaste.class)));
				break;
			case 17: //fragmento de anel na mochila
				for (Item i : hero.belongings.backpack) if (i instanceof Fragments && ((Fragments) i).kind() == Fragments.RING) {
					GameScene.show(new com.qsr.customspd.windows.WndUseItem(null, i));
					break;
				}
				break;
			case 18: //ficha do anel: quanto rende
				GameScene.show(new WndInfoItem(hero.belongings.getItem(com.qsr.customspd.items.rings.RingOfHaste.class)));
				break;
			case 19: //a mochila com os quatro tipos
				GameScene.show(new com.qsr.customspd.windows.WndBag(hero.belongings.backpack));
				break;
			case 20: //a mesma espada achada em cada grau: tabela com a mochila à vista e fichas
				for (Item i : new ArrayList<Item>(hero.belongings.backpack.items)) {
					if (Fragments.kindOf(i) == Fragments.WEAPON && !i.unique) i.detachAll(hero.belongings.backpack);
				}
				for (int g = 0; g <= 3; g++) {
					found[g] = new Longsword();
					found[g].rarity = found[g].giftRarity = g;
					give(found[g], 0);
				}
				GameScene.show(new WndFragments(Fragments.WEAPON));
				scroll(Game.scene(), 95);
				break;
			case 21: case 22: case 23: case 24:
				GameScene.show(new WndInfoItem(found[k - 21]));
				break;
		}
	}

	private static final Longsword[] found = new Longsword[4];

	/** rola as listas abertas na tela */
	private static void scroll(com.watabou.noosa.Group group, float y) {
		for (Gizmo g : group.snapshot()) {
			if (g instanceof com.qsr.customspd.ui.ScrollPane) ((com.qsr.customspd.ui.ScrollPane) g).scrollTo(0, y);
			else if (g instanceof com.watabou.noosa.Group) scroll((com.watabou.noosa.Group) g, y);
		}
	}

	private static void capture(String path) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
