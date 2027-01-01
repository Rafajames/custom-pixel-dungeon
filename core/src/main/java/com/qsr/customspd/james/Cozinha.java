package com.qsr.customspd.james;

import com.qsr.customspd.actors.mobs.npcs.Shopkeeper;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.food.Food;
import com.qsr.customspd.items.food.Pasty;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.Image;

import java.util.ArrayList;

/**
 * Comida e bebida à venda na vila inicial (James, 31/12): o Taverneiro na taverna e a Padeira na padaria. As bebidas eram da
 * alquimista. O estoque é sempre o mesmo, uma unidade por compra; a comida custa o mesmo que nas outras lojas do jogo.
 */
public class Cozinha {

	/** preços base das bebidas (vezes a região, como as outras lojas) */
	private static final int PRICE_TEA = 30, PRICE_VITAMIN = 45, PRICE_COFFEE = 60, PRICE_MILKSHAKE = 60;

	static void tavern(Villager seller) {
		ArrayList<WndShop.Entry> list = new ArrayList<>();
		food(list, new Food());
		food(list, new Comidas.SteamedFish());
		drink(list, new Bebidas.Tea(), PRICE_TEA);
		drink(list, new Bebidas.Vitamin(), PRICE_VITAMIN);
		drink(list, new Bebidas.Coffee(), PRICE_COFFEE);
		drink(list, new Bebidas.Milkshake(), PRICE_MILKSHAKE);
		open(seller, Tr.t("Tavern"), list);
	}

	static void bakery(Villager seller) {
		ArrayList<WndShop.Entry> list = new ArrayList<>();
		food(list, new Pasty());
		food(list, new Comidas.ApplePie());
		food(list, new Comidas.BerryPie());
		food(list, new Comidas.PumpkinPie());
		open(seller, Tr.t("Bakery"), list);
	}

	private static void food(ArrayList<WndShop.Entry> list, Item item) {
		list.add(new WndShop.Entry(item, Shopkeeper.sellPrice(item), false, () -> { }));
	}

	private static void drink(ArrayList<WndShop.Entry> list, Item item, int price) {
		list.add(new WndShop.Entry(item, WndShop.scale(price), false, () -> { }));
	}

	private static void open(final Villager seller, final String title, final ArrayList<WndShop.Entry> list) {
		GameScene.show(new WndShop(new WndShop.Shop() {
			@Override public String title() { return title; }
			@Override public Image icon() { return seller.sprite(); }
			@Override public void sell() { Shopkeeper.sell(); }
			@Override public void caught() { }
			@Override public ArrayList<WndShop.Entry> entries() { return list; }
		}, 0, -1));
	}
}
