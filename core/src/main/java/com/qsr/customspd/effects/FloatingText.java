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

package com.qsr.customspd.effects;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;

public class FloatingText extends RenderedTextBlock {

	private static final float LIFESPAN	= 1f;
	private static final float DISTANCE	= DungeonTilemap.SIZE;

	public static final int ICON_WIDTH = 7;
	public static final int ICON_HEIGHT = 8;
	private static TextureFilm iconFilm;

	public static final int NO_ICON   = -1;

	//combat damage icons
	public static final int PHYS_DMG          = 0;
	public static final int PHYS_DMG_NO_BLOCK = 1;
	public static final int MAGIC_DMG         = 2;
	public static final int PICK_DMG          = 3;

	//debuff/dot damage icons
	public static final int HUNGER    = 5;
	public static final int BURNING   = 6;
	public static final int SHOCKING  = 7;
	public static final int FROST     = 8;
	public static final int WATER     = 9;
	public static final int BLEEDING  = 10;
	public static final int TOXIC     = 11;
	public static final int CORROSION = 12;
	public static final int POISON    = 13;
	public static final int OOZE      = 14;
	public static final int DEFERRED  = 15;
	public static final int CORRUPTION= 16;
	public static final int AMULET    = 17;

	//positive icons
	public static final int HEALING   = 18;
	public static final int SHIELDING = 19;
	public static final int EXPERIENCE= 20;
	public static final int STRENGTH  = 21;

	//currency icons
	public static final int GOLD      = 23;
	public static final int ENERGY    = 24;

	//hit reason icons
	public static final int HIT_WEP   = 36;
	public static final int HIT_ARM   = 37;
	public static final int HIT_BLS   = 38;
	public static final int HIT_HEX   = 39;
	public static final int HIT_DAZE  = 40;
	public static final int HIT_ACC   = 41;
	public static final int HIT_EVA   = 42;
	public static final int HIT_LIQ   = 43;
	public static final int HIT_DANCE = 44;
	public static final int HIT_SUPR  = 45;
	public static final int HIT_PRES  = 46;
	public static final int HIT_MOMEN = 47;

	//extra row for hit icons that are armor-piercing

	//miss reason icons
	public static final int MISS_WEP  = 72;
	public static final int MISS_ARM  = 73;
	public static final int MISS_BLS  = 74;
	public static final int MISS_HEX  = 75;
	public static final int MISS_DAZE = 76;
	public static final int MISS_ACC  = 77;
	public static final int MISS_EVA  = 78;
	public static final int MISS_LIQ  = 79;
	public static final int MISS_DEF  = 80;
	public static final int MISS_TUFT = 81;
	public static final int MISS_RUN  = 82;

	private Image icon;
	private boolean iconLeft;

	private float timeLeft;
	
	private int key = -1;

	private static final SparseArray<ArrayList<FloatingText>> stacks = new SparseArray<>();
	
	public FloatingText() {
		super(9*PixelScene.defaultZoom);
		setHightlighting(false);
	}
	
	@Override
	public void update() {
		super.update();
		
		if (timeLeft > 0) {
			if ((timeLeft -= Game.elapsed) <= 0) {
				kill();
			} else {
				float p = timeLeft / LIFESPAN;
				alpha( p > 0.5f ? 1 : p * 2 );
				
				float yMove = (DISTANCE / LIFESPAN) * Game.elapsed;
				y -= yMove;
				for (RenderedText t : words){
					t.y -= yMove;
				}
				if (icon != null){
					icon.alpha(p > 0.5f ? 1 : p * 2);
					icon.y -= yMove;
				}
			}
		}
	}
	
	@Override
	protected synchronized void layout() {
		super.layout();
		if (icon != null){
			if (iconLeft){
				icon.x = left();
			} else {
				icon.x = left() + width() - icon.width();
			}
			icon.x = PixelScene.align(Camera.main, icon.x);
			icon.y = PixelScene.align(Camera.main, top());
		}
	}

	@Override
	public float width() {
		float width = super.width();
		if (icon != null){
			width += icon.width()-0.5f;
		}
		return width;
	}

	@Override
	public void kill() {
		if (key != -1) {
			synchronized (stacks) {
				stacks.get(key).remove(this);
			}
			key = -1;
		}
		super.kill();
	}
	
	@Override
	public void destroy() {
		kill();
		super.destroy();
	}
	
	public void reset( float x, float y, String text, int color, int iconIdx, boolean left ) {
		
		revive();
		
		zoom( 1 / (float)PixelScene.defaultZoom );

		text( text );
		hardlight( color );

		if (icon != null) {
			remove(icon);
			icon.destroy();
			icon = null;
		}
		align(LEFT_ALIGN);
		if (iconIdx != NO_ICON){
			String tx = Asset.getAssetFilePath(GeneralAsset.TEXT_ICONS);
			if (iconFilm == null) iconFilm = new TextureFilm( tx, ICON_WIDTH, ICON_HEIGHT );
			icon = new Image( tx );
			icon.frame( iconFilm.get( iconIdx ) );
			add( icon );
			iconLeft = left;
			if (iconLeft) align(RIGHT_ALIGN);
		}

		setPos(
			PixelScene.align( Camera.main, x - width() / 2),
			PixelScene.align( Camera.main, y - height())
		);
		
		timeLeft = LIFESPAN;
	}
	
	/* STATIC METHODS */
	
	public static void show( float x, float y, String text, int color) {
		show(x, y, -1, text, color, -1, false);
	}
	
	public static void show( float x, float y, int key, String text, int color) {
		show(x, y, key, text, color, -1, false);
	}
	
	public static void show( float x, float y, int key, String text, int color, int iconIdx, boolean left ) {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				FloatingText txt = GameScene.status();
				if (txt != null){
					txt.reset(x, y, text, color, iconIdx, left);
					if (key != -1) push(txt, key);
				}
			}
		});
	}
	
	private static void push( FloatingText txt, int key ) {
		
		synchronized (stacks) {
			txt.key = key;
			
			ArrayList<FloatingText> stack = stacks.get(key);
			if (stack == null) {
				stack = new ArrayList<>();
				stacks.put(key, stack);
			}
			
			if (stack.size() > 0) {
				FloatingText below = txt;
				int aboveIndex = stack.size() - 1;
				int numBelow = 0;
				while (aboveIndex >= 0) {
					numBelow++;
					FloatingText above = stack.get(aboveIndex);
					if (above.bottom() + 4 > below.top()) {
						above.setPos(above.left(), below.top() - above.height() - 4);
						//texto empurrado para cima some antes, para não empilhar
						above.timeLeft = Math.max(0.001f, Math.min(above.timeLeft, LIFESPAN-(numBelow/5f)));
						
						below = above;
						aboveIndex--;
					} else {
						break;
					}
				}
			}
			
			stack.add(txt);
		}
	}
}
