package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Gold;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ShopkeeperSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/**
 * Avaliador (proposta de 26/12, pedido do James): uma loja na vila que identifica itens, compra e vende.
 * Preços próprios, diferentes do ferreiro e do comerciante: compra por 1,25 vez o valor e vende por 3 vezes
 * (com o aumento da região). Assim quem compra aqui e vende de volta perde ouro.
 * Só compra e vende itens já identificados. Avaliar custa ouro (proposta; fragmentos entram depois).
 */
public class Appraiser extends NPC {

	{
		spriteClass = ShopkeeperSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	/** o que o avaliador paga pelo item (sobre o valor base, sem o aumento da região) */
	public static int buyPrice(Item item) {
		return Math.round(item.value() * 1.25f);
	}

	/** o que o avaliador cobra pelo item */
	public static int sellPrice(Item item) {
		return WndShop.scale(item.value() * 3);
	}

	/** quanto custa avaliar um item (ouro, com o aumento da região) */
	public static int appraisalCost() {
		return WndShop.scale(50);
	}

	private ArrayList<Item> stock = new ArrayList<>();

	/** o avaliador de um andar: três equipamentos já identificados à venda */
	public static Appraiser resident() {
		Appraiser a = new Appraiser();
		Generator.Category[] cats = {Generator.Category.WEAPON, Generator.Category.ARMOR, Generator.Category.WAND};
		for (Generator.Category c : cats) {
			Item item = Generator.randomUsingDefaults(c);
			if (item == null) continue;
			item.identify();
			a.stock.add(item);
		}
		return a;
	}

	/** itens à venda (a prévia mostra a janela da loja) */
	public ArrayList<Item> stockList() { return stock; }

	@Override public String name() { return Tr.t("Appraiser"); }
	@Override public String description() { return Tr.t("Identifies your items for gold, and buys and sells them at its own prices."); }
	@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean reset() { return true; }

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) return true;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(name(), Tr.t("What do you need?"),
						Tr.t("Appraise an item"), Tr.t("Buy"), Tr.t("Sell"), Tr.t("Nothing")) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) appraise();
						else if (index == 1) buy();
						else if (index == 2) sell();
					}
				});
			}
		});
		return true;
	}

	private void appraise() {
		final int cost = appraisalCost();
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Appraise what?") + " (" + cost + Tr.t(" gold") + ")"; }
			@Override public boolean itemSelectable(Item item) { return !item.isIdentified(); }
			@Override public void onSelect(Item item) {
				if (item == null) return;
				if (Dungeon.gold < cost) {
					GLog.w(Tr.t("Not enough gold."));
					return;
				}
				Dungeon.gold -= cost;
				item.identify();
				GLog.p(Tr.t("The appraiser identified: ") + item.title());
			}
		});
	}

	private void sell() {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Sell what?"); }
			@Override public boolean itemSelectable(Item item) {
				return item.isIdentified() && item.value() > 0 && !item.unique && !item.isEquipped(Dungeon.hero);
			}
			@Override public void onSelect(Item item) {
				if (item == null) return;
				Hero hero = Dungeon.hero;
				int price = buyPrice(item);
				item.detachAll(hero.belongings.backpack);
				new Gold(price).doPickUp(hero);
				GLog.i(Tr.t("Sold for ") + price + Tr.t(" gold."));
			}
		});
	}

	private void buy() {
		final Appraiser self = this;
		GameScene.show(new WndShop(new WndShop.Shop() {
			@Override public String title() { return Tr.t("Appraiser"); }
			@Override public com.watabou.noosa.Image icon() { return self.sprite(); }
			@Override public void sell() { self.sell(); }
			@Override public void caught() {}
			@Override public ArrayList<WndShop.Entry> entries() {
				ArrayList<WndShop.Entry> list = new ArrayList<>();
				for (final Item item : new ArrayList<>(stock)) {
					list.add(new WndShop.Entry(item, sellPrice(item), false, () -> stock.remove(item)));
				}
				return list;
			}
		}, 0, -1));
	}

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("stock", stock);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		stock = new ArrayList<>();
		for (Bundlable i : b.getCollection("stock")) stock.add((Item) i);
	}
}
