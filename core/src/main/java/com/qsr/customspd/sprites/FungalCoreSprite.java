/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.qsr.customspd.sprites;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.mobs.FungalCore;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Splash;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonWallsTilemap;
import com.watabou.noosa.TextureFilm;

/** desenho de tools/make_fungos.py: o original usa um cogumelo do chão ampliado, sem animação */
public class FungalCoreSprite extends MobSprite {

	public FungalCoreSprite(){
		super();

		texture( Asset.getAssetFilePath(GeneralAsset.FUNGAL_CORE) );

		TextureFilm frames = new TextureFilm( texture, 36, 34 );

		idle = new Animation( 2, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = idle.clone();

		attack = new Animation( 8, false );
		attack.frames( frames, 1, 2, 2, 3, 0 );

		zap = attack.clone();

		die = new Animation( 6, false );
		die.frames( frames, 4, 5, 6, 7 );

		play( idle );
	}

	/** incha quando ergue as raízes */
	public void swell(){
		play( zap );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap) idle();
		else super.onComplete( anim );
	}

	@Override
	public void link(Char ch) {
		super.link(ch);
		if (ch instanceof FungalCore) ((FungalCore) ch).showTargets();
	}

	private boolean wasVisible = false;

	//as pontas do mato de trás não passam por cima do chapéu
	private void skip(boolean on){
		int w = Dungeon.level.width();
		for (int c : new int[]{ch.pos - 2*w, ch.pos - w}) {
			if (on) DungeonWallsTilemap.skipCells.add(c);
			else DungeonWallsTilemap.skipCells.remove(c);
			GameScene.updateMap(c);
		}
	}

	@Override
	public void update() {
		super.update();
		if (curAnim != die && ch != null && visible != wasVisible){
			skip(visible);
			wasVisible = visible;
		}
	}

	@Override
	public void die() {
		super.die();
		Splash.at(center(), blood(), 60);
		if (ch != null && visible) skip(false);
	}

	@Override
	public void turnTo(int from, int to) {
		//do nothing
	}

	@Override
	public int blood() {
		return 0xFF88CC44;
	}
}
