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

package com.qsr.customspd.items;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Badges;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.james.Scaling;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.assets.GeneralAsset;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Gold extends Item {

	private static final String TXT_VALUE	= "%+d";
	
	{
		image = GeneralAsset.GOLD;
		stackable = true;
	}
	
	public Gold() {
		this( 1 );
	}
	
	public Gold( int value ) {
		this.quantity = value;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		return new ArrayList<>();
	}
	
	@Override
	public boolean doPickUp(Hero hero, int pos) {
		
		quantity = Math.round(quantity * com.qsr.customspd.james.Ending.fortune(hero));
		Dungeon.gold += quantity;
		Statistics.goldCollected += quantity;
		Badges.validateGoldCollected();

		GameScene.pickUp( this, pos );
		hero.sprite.showStatusWithIcon(CharSprite.NEUTRAL, TXT_VALUE, com.qsr.customspd.effects.FloatingText.GOLD, quantity);
		hero.spendAndNext( TIME_TO_PICK_UP );
		
		Sample.INSTANCE.play( Assets.Sounds.GOLD, 1, 1, Random.Float( 0.9f, 1.1f ) );
		updateQuickslot();
		
		return true;
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	/**
	 * ouro a mais por andar mostrado {andar, vezes}, em linha reta entre os pontos. James (26/12): o jogo tinha pouco
	 * dinheiro, principalmente no início. No fim sobe um pouco de novo porque lá os preços são 5 vezes os do começo.
	 */
	private static final float[][] PLENTY = { {10, 3f}, {27, 2f}, {52, 2f}, {60, 1.25f}, {105, 1.25f}, {106, 2f} };

	public static float plenty( int floor ) {
		if (floor <= PLENTY[0][0]) return PLENTY[0][1];
		for (int i = 1; i < PLENTY.length; i++) {
			float[] a = PLENTY[i - 1], b = PLENTY[i];
			if (floor <= b[0]) return a[1] + (b[1] - a[1]) * (floor - a[0]) / (b[0] - a[0]);
		}
		return PLENTY[PLENTY.length - 1][1];
	}

	@Override
	public Item random() {
		quantity = Math.round( Random.IntRange( 30 + Dungeon.depth * 10, 60 + Dungeon.depth * 20 ) * plenty( Scaling.floor() ) );
		return this;
	}

}
