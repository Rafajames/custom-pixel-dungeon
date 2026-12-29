package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.Forja;
import com.qsr.customspd.james.FragmentTable;
import com.qsr.customspd.james.Fragments;
import com.qsr.customspd.james.WndFragments;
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
 * e os menus do Ferreiro e da Bancada.
 */
public class ForjaShow {

	public static final boolean ON = "forja".equals(System.getenv("JAMES_VITRINE"));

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
				GameScene.show(new WndOptions(Tr.t("Bench"), Tr.t("What do you want to do?"), Tr.t("Dismantle"), Tr.t("Forge"), Tr.t("Fragment table")));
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
			case 12: //diário, na aba da tabela de fragmentos
				give(new Longsword(), 2);
				give(new com.qsr.customspd.items.rings.RingOfHaste(), 3);
				give(new com.qsr.customspd.items.rings.RingOfMight(), 0);
				new com.qsr.customspd.items.weapon.melee.Mace().collect();
				FragmentTable.select(Fragments.WEAPON);
				com.qsr.customspd.windows.WndJournal.last_index = 5;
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
