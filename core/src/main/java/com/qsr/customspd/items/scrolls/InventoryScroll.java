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

package com.qsr.customspd.items.scrolls;

import com.qsr.customspd.Assets;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

public abstract class InventoryScroll extends Scroll {

	protected static boolean identifiedByUse = false;

	@Override
	public void doRead() {
		
		if (!isKnown()) {
			identify();
			identifiedByUse = true;
		} else {
			identifiedByUse = false;
		}
		
		GameScene.selectItem( itemSelector );
	}
	
	private void confirmCancelation() {
		GameScene.show( new WndOptions(new ItemSprite(this),
				Messages.titleCase(name()),
				Messages.get(this, "warning"),
				Messages.get(this, "yes"),
				Messages.get(this, "no") ) {
			@Override
			protected void onSelect( int index ) {
				switch (index) {
				case 0:
					curUser.spendAndNext( TIME_TO_READ );
					identifiedByUse = false;
					break;
				case 1:
					GameScene.selectItem( itemSelector );
					break;
				}
			}
			public void onBackPressed() {}
		} );
	}

	private String inventoryTitle(){
		return Messages.get(this, "inv_title");
	}

	protected Class<?extends Bag> preferredBag = null;

	protected boolean usableOnItem( Item item ){
		return true;
	}
	
	protected abstract void onItemSelected( Item item );

	/** true = mostra a prévia da melhoria antes de gastar */
	protected boolean confirms() { return false; }

	private static int count(Item scroll) {
		Item more = curUser.belongings.getItem(scroll.getClass());
		return more == null || more == scroll ? 0 : more.quantity();
	}

	private static void use(InventoryScroll scroll, Item item) {
		curItem = scroll;
		scroll.onItemSelected( item );
		scroll.readAnimation();
		//sobrou outro igual? a escolha do item reabre sozinha
		com.qsr.customspd.james.RepeatUse.mark(scroll, true);
		Sample.INSTANCE.play( Assets.Sounds.READ );
	}
	
	protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return inventoryTitle();
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return preferredBag;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return usableOnItem(item);
		}

		@Override
		public void onSelect( final Item item ) {
			
			//FIXME this safety check shouldn't be necessary
			//it would be better to eliminate the curItem static variable.
			if (!(curItem instanceof InventoryScroll)){
				return;
			}
			
			if (item != null) {

				final InventoryScroll scroll = (InventoryScroll) curItem;
				if (scroll.confirms()) {
					//mostra como o item fica antes de gastar o pergaminho; voltar reabre a escolha
					GameScene.show(new com.qsr.customspd.windows.WndUpgrade(scroll, item, 1 + count(scroll),
							new com.watabou.utils.Callback() {
								@Override public void call() { use(scroll, item); }
							},
							new com.watabou.utils.Callback() {
								@Override public void call() {
									curItem = scroll;
									GameScene.selectItem(itemSelector);
								}
							}));
				} else {
					use(scroll, item);
				}
				
			} else if (identifiedByUse && !((Scroll)curItem).anonymous) {
				
				((InventoryScroll)curItem).confirmCancelation();
				
			} else if (!((Scroll)curItem).anonymous) {
				
				curItem.collect( curUser.belongings.backpack );
				
			} else {

				curUser.spendAndNext( TIME_TO_READ );

			}
		}
	};
}
