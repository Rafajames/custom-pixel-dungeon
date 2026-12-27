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

import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

public class TargetedCell extends Image {

	private float alpha;
	/** instante do jogo até quando a marca fica no chão, mesmo que o jogador pense à vontade; 0 = só o piscar */
	private float until;

	public TargetedCell( int pos, int color ) {
		super(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_TARGET)));
		hardlight(color);

		origin.set( width/2f );

		point( DungeonTilemap.tileToWorld( pos ) );

		alpha = 1f;
	}

	public TargetedCell( int pos, int color, float until ) {
		this( pos, color );
		this.until = until;
	}

	@Override
	public void update() {
		if (until >= Actor.now() && alpha <= 0.8f) return;
		if ((alpha -= Game.elapsed/2f) > 0) {
			alpha( alpha );
			scale.set( alpha );
		} else {
			killAndErase();
		}
	}
}
