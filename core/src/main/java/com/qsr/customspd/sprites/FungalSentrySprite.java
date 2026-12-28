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

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.MagicMissile;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

/** desenho de tools/make_fungos.py: o original usa um cogumelo do chão ampliado, sem animação */
public class FungalSentrySprite extends MobSprite {

	private int cellToAttack;

	public FungalSentrySprite(){
		super();

		texture( Asset.getAssetFilePath(GeneralAsset.FUNGAL_SENTRY) );

		TextureFilm frames = new TextureFilm( texture, 18, 24 );

		idle = new Animation( 2, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = idle.clone();

		attack = new Animation( 12, false );
		attack.frames( frames, 1, 2, 3, 0 );

		zap = attack.clone();

		die = new Animation( 8, false );
		die.frames( frames, 4, 5, 6 );

		play( idle );
	}

	@Override
	public void attack( int cell ) {
		if (!Dungeon.level.adjacent( cell, ch.pos )) {
			cellToAttack = cell;
			zap(cell);
		} else {
			super.attack( cell );
		}
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap) {
			idle();
			Sample.INSTANCE.play( Assets.Sounds.MISS, 0.8f, 0.8f );
			MagicMissile.boltFromChar(parent, MagicMissile.FOLIAGE, this, cellToAttack, new Callback() {
				@Override
				public void call() {
					ch.onAttackComplete();
				}
			} );
		} else {
			super.onComplete( anim );
		}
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
