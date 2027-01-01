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

package com.qsr.customspd.items.spells;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.windows.WndBag;
import com.watabou.noosa.audio.Sample;

public abstract class InventorySpell extends Spell {
	
	@Override
	protected void onCast(Hero hero) {
		curItem = detach( hero.belongings.backpack );
		GameScene.selectItem( itemSelector );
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

	private static void use(InventorySpell spell, Item item) {
		curItem = spell;
		spell.onItemSelected( item );
		curUser.spend( 1f );
		curUser.busy();
		curUser.sprite.operate( curUser.pos );
		Sample.INSTANCE.play( Assets.Sounds.READ );
		Invisibility.dispel();
		spell.onUsed();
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
			if (!(curItem instanceof InventorySpell)){
				return;
			}
			
			if (item != null) {
				
				final InventorySpell spell = (InventorySpell) curItem;
				if (spell.confirms()) {
					Item more = curUser.belongings.getItem(spell.getClass());
					GameScene.show(new com.qsr.customspd.windows.WndUpgrade(spell, item, 1 + (more == null ? 0 : more.quantity()),
							new com.watabou.utils.Callback() {
								@Override public void call() { use(spell, item); }
							},
							new com.watabou.utils.Callback() {
								@Override public void call() {
									curItem = spell;
									GameScene.selectItem(itemSelector);
								}
							}));
				} else {
					use(spell, item);
				}
				
			} else {
				curItem.collect( curUser.belongings.backpack );
			}
		}
	};
}
