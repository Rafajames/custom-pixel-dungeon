/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2023 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.qsr.customspd.actors.mobs.npcs;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.AscensionChallenge;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.particles.ElmoParticle;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.journal.Notes;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.sprites.ShopkeeperSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndOptions;
import com.qsr.customspd.windows.WndTitledMessage;
import com.qsr.customspd.windows.WndTradeItem;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class Shopkeeper extends NPC {

	{
		spriteClass = ShopkeeperSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	public static int MAX_BUYBACK_HISTORY = 3;
	public ArrayList<Item> buybackItems = new ArrayList<>();
	/** itens à venda: ficam com o mercador e aparecem na janela da loja (não no chão) */
	public ArrayList<Item> stock = new ArrayList<>();

	@Override
	protected boolean act() {

		if (Dungeon.level.visited[pos]){
			Notes.add(Notes.Landmark.SHOP);
		}


		sprite.turnTo( pos, Dungeon.hero.pos );
		spend( TICK );
		return super.act();
	}
	
	@Override
	public void damage( int dmg, Object src ) {
		flee();
	}
	
	@Override
	public boolean add( Buff buff ) {
		if (super.add(buff)) {
			flee();
			return true;
		}
		return false;
	}
	
	public void flee() {
		destroy();

		Notes.remove(Notes.Landmark.SHOP);

		if (sprite != null) {
			sprite.killAndErase();
			CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6);
		}
	}
	
	@Override
	public void destroy() {
		super.destroy();
		for (Heap heap: Dungeon.level.heaps.valueList()) {
			if (heap.type == Heap.Type.FOR_SALE) {
				if (ShatteredPixelDungeon.scene() instanceof GameScene) {
					CellEmitter.get(heap.pos).burst(ElmoParticle.FACTORY, 4);
				}
				if (heap.size() == 1) {
					heap.destroy();
				} else {
					heap.items.remove(heap.size()-1);
					heap.type = Heap.Type.HEAP;
				}
			}
		}
	}
	
	@Override
	public boolean reset() {
		return true;
	}

	//shopkeepers are greedy!
	public static int sellPrice(Item item){
		//como no jogo original: o preço sobe a cada chefe (região de 5 andares), também além do andar 26
		return item.value() * 5 * com.qsr.customspd.james.WndShop.regionMultiplier();
	}
	
	public static WndBag sell() {
		return GameScene.selectItem( itemSelector );
	}

	public static boolean canSell(Item item){
		if (item.value() <= 0)                                              return false;
		if (item.unique && !item.stackable)                                 return false;
		if (item instanceof Armor && ((Armor) item).checkSeal() != null)    return false;
		if (item.isEquipped(Dungeon.hero) && item.cursed)                   return false;
		return true;
	}

	private static WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(Shopkeeper.class, "sell");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return Shopkeeper.canSell(item);
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null) {
				WndBag parentWnd = sell();
				GameScene.show( new WndTradeItem( item, parentWnd ) );
			}
		}
	};

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		final Shopkeeper keeper = this;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new com.qsr.customspd.james.WndShop(new com.qsr.customspd.james.WndShop.Shop() {
					@Override public String title() { return Messages.titleCase(name()); }
					@Override public Image icon() { return sprite(); }
					@Override public void sell() { Shopkeeper.sell(); }
					@Override public void caught() { keeper.yell(Messages.get(keeper, "thief")); keeper.flee(); }
					@Override public ArrayList<com.qsr.customspd.james.WndShop.Entry> entries() {
						ArrayList<com.qsr.customspd.james.WndShop.Entry> list = new ArrayList<>();
						for (final Item item : new ArrayList<>(keeper.stock)) {
							list.add(new com.qsr.customspd.james.WndShop.Entry(item,
									sellPrice(item), false,
									() -> keeper.stock.remove(item)));
						}
						//itens vendidos que dá para recomprar
						for (final Item item : new ArrayList<>(keeper.buybackItems)) {
							list.add(new com.qsr.customspd.james.WndShop.Entry(item, item.value(), false,
									() -> { keeper.buybackItems.remove(item); Statistics.goldCollected -= item.value(); }));
						}
						return list;
					}
				}, 0, -1));
			}
		});
		return true;
	}

	public String chatText(){
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			return Messages.get(this, "talk_ascent");
		}
		switch (Dungeon.depth){
			case 6: default:
				return Messages.get(this, "talk_prison_intro") + "\n\n" + Messages.get(this, "talk_prison_" + Dungeon.hero.heroClass.base().name());
			case 11:
				return Messages.get(this, "talk_caves");
			case 16:
				return Messages.get(this, "talk_city");
			case 20:
				return Messages.get(this, "talk_halls");
		}
	}

	public static String BUYBACK_ITEMS = "buyback_items";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(BUYBACK_ITEMS, buybackItems);
		bundle.put("james_stock", stock);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		buybackItems.clear();
		stock.clear();
		if (bundle.contains("james_stock")){
			for (Bundlable i : bundle.getCollection("james_stock")){
				stock.add((Item) i);
			}
		}
		if (bundle.contains(BUYBACK_ITEMS)){
			for (Bundlable i : bundle.getCollection(BUYBACK_ITEMS)){
				buybackItems.add((Item) i);
			}
		}
	}
}
