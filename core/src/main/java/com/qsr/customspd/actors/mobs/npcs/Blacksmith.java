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

import com.qsr.customspd.Assets;
import com.qsr.customspd.Badges;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.AscensionChallenge;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.items.BrokenSeal;
import com.qsr.customspd.items.EquipableItem;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.quest.DarkGold;
import com.qsr.customspd.items.quest.Pickaxe;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.journal.Notes;
import com.qsr.customspd.levels.rooms.Room;
import com.qsr.customspd.levels.rooms.standard.BlacksmithRoom;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.BlacksmithSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBlacksmith;
import com.qsr.customspd.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Gold;
import com.qsr.customspd.james.Mines;
import com.qsr.customspd.james.Prize;
import com.qsr.customspd.james.Smithy;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Blacksmith extends NPC {
	
	{
		spriteClass = BlacksmithSprite.class;

		properties.add(Property.IMMOVABLE);
	}
	
	@Override
	protected boolean act() {
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			die(null);
			return true;
		}
		if (Dungeon.level.visited[pos] && !Quest.reforged){
			Notes.add( Notes.Landmark.TROLL );
		}
		return super.act();
	}
	
	@Override
	public boolean interact(Char c) {
		
		sprite.turnTo( pos, c.pos );

		if (c != Dungeon.hero){
			return true;
		}

		//James: todo ferreiro tem o mesmo menu; a missão deste é a primeira opção, até ele pagar
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Smithy menu = new Smithy();
				if (!Quest.given || !Quest.reforged) menu.add( Tr.t("Quest"), () -> quest() );
				menu.open( Dungeon.hero, sprite(), Messages.titleCase( name() ), Tr.t("What do you need?") );
			}
		});

		return true;
	}

	private void quest() {

		if (!Quest.given) {
			
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show( new WndQuest( Blacksmith.this,
							Quest.alternative ? Messages.get(Blacksmith.this, "blood_1") : Messages.get(Blacksmith.this, "gold_1") ) {
						
						@Override
						public void onBackPressed() {
							super.onBackPressed();
							
							Quest.given = true;
							Quest.completed = false;
							Notes.add( Notes.Landmark.TROLL );
							
							Pickaxe pick = new Pickaxe();
							pick.identify();
							if (pick.doPickUp( Dungeon.hero )) {
								GLog.i( Messages.capitalize(Messages.get(Dungeon.hero, "you_now_have", pick.name()) ));
							} else {
								Dungeon.level.drop( pick, Dungeon.hero.pos ).sprite.drop();
							}
						}
					} );
				}
			});
			
		} else if (!Quest.completed) {
			if (Quest.alternative) {
				
				Pickaxe pick = Pickaxe.of( Dungeon.hero, Pickaxe.TROLL );
				if (pick == null) {
					tell( Messages.get(this, "lost_pick") );
				} else if (!pick.bloodStained) {
					tell( Messages.get(this, "blood_2") );
				} else {
					if (pick.isEquipped( Dungeon.hero )) {
						pick.cursed = false; //so that it can always be removed
						pick.doUnequip( Dungeon.hero, false );
					}
					pick.detach( Dungeon.hero.belongings.backpack );
					tell( Messages.get(this, "completed") );
					
					Quest.completed = true;
					Quest.reforged = false;
					Statistics.questScores[2] = 3000;
				}
				
			} else {
				
				Pickaxe pick = Pickaxe.of( Dungeon.hero, Pickaxe.TROLL );
				DarkGold gold = Dungeon.hero.belongings.getItem( DarkGold.class );
				if (pick == null) {
					tell( Messages.get(this, "lost_pick") );
				} else if (gold == null || gold.quantity() < 15) {
					tell( Messages.get(this, "gold_2") );
				} else {
					if (pick.isEquipped( Dungeon.hero )) {
						pick.doUnequip( Dungeon.hero, false );
					}
					pick.detach( Dungeon.hero.belongings.backpack );
					gold.detachAll( Dungeon.hero.belongings.backpack );
					tell( Messages.get(this, "completed") );
					
					Quest.completed = true;
					Quest.reforged = false;
					Statistics.questScores[2] = 3000;
				}
				
			}
		} else if (!Quest.reforged) {
			
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					reward();
				}
			});
			
		}
	}
	
	/** um serviço, à escolha: reforjar como sempre, ou endurecer, forjar peça nova ou pagar em ouro */
	private void reward() {
		if (Quest.pieces != null) {
			pieces();
			return;
		}
		final Hero hero = Dungeon.hero;
		GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ), Tr.t("Okay, a deal's a deal. I'll do one job for you, so choose well."),
				Tr.t("Reforge two items of the same kind into a better one"), Tr.t("Harden a weapon or armor, so its enchantment endures more upgrades"),
				Tr.t("Forge a new piece, you choose one out of four"), Tr.t("Give me %d gold", Quest.GOLD) ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0) GameScene.show( new WndBlacksmith( Blacksmith.this, hero ) );
				else if (index == 1) GameScene.selectItem( new WndBag.ItemSelector() {
					@Override public String textPrompt() { return Tr.t("Harden an item"); }
					@Override public boolean itemSelectable( Item item ) { return Mines.canHarden( item ); }
					@Override public void onSelect( Item item ) {
						if (item == null) return;
						Mines.harden( hero, item );
						Quest.finish();
					}
				} );
				else if (index == 2) {
					Quest.pieces = Prize.workshop( hero, Prize.RARE );
					pieces();
				} else if (index == 3) {
					new Gold( Quest.GOLD ).doPickUp( hero );
					Quest.finish();
				}
			}
		} );
	}

	/** as quatro peças forjadas esperam a escolha, mesmo que o jogo seja fechado */
	private void pieces() {
		String[] names = new String[Quest.pieces.size()];
		for (int i = 0; i < names.length; i++) names[i] = Messages.titleCase( Quest.pieces.get( i ).title() );
		GameScene.show( new WndOptions( sprite(), Messages.titleCase( name() ), Tr.t("All four are ready. You can only take one."), names ) {
			@Override protected boolean hasIcon( int index ) { return true; }
			@Override protected Image getIcon( int index ) { return new ItemSprite( Quest.pieces.get( index ) ); }
			@Override protected void onSelect( int index ) {
				final Item item = Quest.pieces.get( index );
				GameScene.show( new WndOptions( new ItemSprite( item ), Messages.titleCase( item.title() ), item.info(), Tr.t("Take this one"), Tr.t("Back") ) {
					@Override protected void onSelect( int index ) {
						if (index != 0) {
							pieces();
							return;
						}
						Prize.claim( Dungeon.hero, item );
						if (!item.doPickUp( Dungeon.hero )) Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
						Sample.INSTANCE.play( Assets.Sounds.EVOKE );
						Quest.pieces = null;
						Quest.finish();
					}
				} );
			}
		} );
	}

	private void tell( String text ) {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndQuest( Blacksmith.this, text ) );
			}
		});
	}
	
	public static String verify( Item item1, Item item2 ) {
		
		if (item1 == item2 && (item1.quantity() == 1 && item2.quantity() == 1)) {
			return Messages.get(Blacksmith.class, "same_item");
		}

		if (item1.getClass() != item2.getClass()) {
			return Messages.get(Blacksmith.class, "diff_type");
		}
		
		if (!item1.isIdentified() || !item2.isIdentified()) {
			return Messages.get(Blacksmith.class, "un_ided");
		}
		
		if (item1.cursed || item2.cursed ||
				(item1 instanceof Armor && ((Armor) item1).hasCurseGlyph()) ||
				(item2 instanceof Armor && ((Armor) item2).hasCurseGlyph()) ||
				(item1 instanceof Weapon && ((Weapon) item1).hasCurseEnchant()) ||
				(item2 instanceof Weapon && ((Weapon) item2).hasCurseEnchant())) {
			return Messages.get(Blacksmith.class, "cursed");
		}
		
		if (item1.level() < 0 || item2.level() < 0) {
			return Messages.get(Blacksmith.class, "degraded");
		}
		
		if (!item1.isUpgradable() || !item2.isUpgradable()) {
			return Messages.get(Blacksmith.class, "cant_reforge");
		}
		
		return null;
	}
	
	public static void upgrade( Item item1, Item item2 ) {
		
		Item first, second;
		if (item2.trueLevel() > item1.trueLevel()) {
			first = item2;
			second = item1;
		} else {
			first = item1;
			second = item2;
		}

		Sample.INSTANCE.play( Assets.Sounds.EVOKE );
		ScrollOfUpgrade.upgrade( Dungeon.hero );
		Item.evoke( Dungeon.hero );

		if (second.isEquipped( Dungeon.hero )) {
			((EquipableItem)second).doUnequip( Dungeon.hero, false );
		}
		second.detach( Dungeon.hero.belongings.backpack );

		if (second instanceof Armor){
			BrokenSeal seal = ((Armor) second).checkSeal();
			if (seal != null){
				Dungeon.level.drop( seal, Dungeon.hero.pos );
			}
		}

		//preserves enchant/glyphs if present
		if (first instanceof Weapon && ((Weapon) first).hasGoodEnchant()){
			((Weapon) first).upgrade(true);
		} else if (first instanceof Armor && ((Armor) first).hasGoodGlyph()){
			((Armor) first).upgrade(true);
		} else {
			first.upgrade();
		}
		Dungeon.hero.spendAndNext( 2f );
		Badges.validateItemLevelAquired( first );
		Item.updateQuickslot();
		
		Quest.reforged = true;
		
		Notes.remove( Notes.Landmark.TROLL );
	}
	
	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}
	
	@Override
	public void damage( int dmg, Object src ) {
		//do nothing
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}
	
	@Override
	public boolean reset() {
		return true;
	}

	public static class Quest {
		
		private static boolean spawned;
		
		private static boolean alternative;
		private static boolean given;
		private static boolean completed;
		private static boolean reforged;
		public static final int GOLD = 1000;
		private static ArrayList<Item> pieces;

		private static void finish() {
			reforged = true;
			Notes.remove( Notes.Landmark.TROLL );
		}
		
		public static void reset() {
			spawned		= false;
			given		= false;
			completed	= false;
			reforged	= false;
			pieces		= null;
		}
		
		private static final String NODE	= "blacksmith";
		
		private static final String SPAWNED		= "spawned";
		private static final String ALTERNATIVE	= "alternative";
		private static final String GIVEN		= "given";
		private static final String COMPLETED	= "completed";
		private static final String REFORGED	= "reforged";
		
		public static void storeInBundle( Bundle bundle ) {
			
			Bundle node = new Bundle();
			
			node.put( SPAWNED, spawned );
			
			if (spawned) {
				node.put( ALTERNATIVE, alternative );
				node.put( GIVEN, given );
				node.put( COMPLETED, completed );
				node.put( REFORGED, reforged );
				if (pieces != null) node.put( "pieces", pieces );
			}
			
			bundle.put( NODE, node );
		}
		
		public static void restoreFromBundle( Bundle bundle ) {

			Bundle node = bundle.getBundle( NODE );
			
			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {
				alternative	=  node.getBoolean( ALTERNATIVE );
				given = node.getBoolean( GIVEN );
				completed = node.getBoolean( COMPLETED );
				reforged = node.getBoolean( REFORGED );
				pieces = null;
				if (node.contains( "pieces" )) {
					pieces = new ArrayList<>();
					for (Object i : (java.util.Collection<?>) node.getCollection( "pieces" )) if (i != null) pieces.add( (Item) i );
				}
			} else {
				reset();
			}
		}
		
		public static ArrayList<Room> spawn( ArrayList<Room> rooms ) {
				
			rooms.add(new BlacksmithRoom());
			spawned = true;
			alternative = Random.Int( 2 ) == 0;

			given = false;

			return rooms;
		}
	}
}
