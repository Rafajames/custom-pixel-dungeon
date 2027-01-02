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

package com.qsr.customspd.sprites;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.mobs.npcs.MirrorImage;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

public class MirrorSprite extends MobSprite {
	
	private static final int FRAME_WIDTH	= 12;
	private static final int FRAME_HEIGHT	= 15;
	
	public MirrorSprite() {
		super();
		
		texture( sheet() );
		updateArmor( 0 );
		idle();
	}
	
	/** folha do desenho; a cópia do Invocador troca só os olhos */
	protected String sheet() {
		return Dungeon.hero.heroClass.spritesheet();
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		updateArmor();
	}

	@Override
	public void bloodBurstA(PointF from, int damage) {
		//do nothing
	}

	public void updateArmor(){
		updateArmor( ((MirrorImage)ch).armTier );
	}
	
	@Override
	public void frame( RectF frame ) {
		super.frame( frame );
		//desenhos em alta resolução ocupam o mesmo espaço no mundo
		if (com.qsr.customspd.james.HD.is( Dungeon.hero.heroClass )) {
			width = com.qsr.customspd.james.HD.WIDTH;
			height = com.qsr.customspd.james.HD.HEIGHT;
			updateVertices();
		}
	}

	public void updateArmor( int tier ) {
		TextureFilm film = com.qsr.customspd.james.HD.is( Dungeon.hero.heroClass )
				? com.qsr.customspd.james.HD.film( sheet(), tier )
				: new TextureFilm( HeroSprite.tiers(), tier, FRAME_WIDTH, FRAME_HEIGHT );
		
		idle = new Animation( 1, true );
		idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );
		
		run = new Animation( 20, true );
		run.frames( film, 2, 3, 4, 5, 6, 7 );
		
		die = new Animation( 20, false );
		die.frames( film, 0 );
		
		attack = new Animation( 15, false );
		attack.frames( film, 13, 14, 15, 0 );

		if (com.qsr.customspd.james.HeroArt.is( Dungeon.hero.heroClass )) {
			idle = new Animation( 4, true );
			idle.frames( film, HeroSprite.box( com.qsr.customspd.james.HeroArt.idle() ) );
			run = new Animation( 26, true );
			run.frames( film, HeroSprite.box( com.qsr.customspd.james.HeroArt.RUN ) );
			attack = new Animation( 24, false );
			attack.frames( film, HeroSprite.box( com.qsr.customspd.james.HeroArt.ATTACK ) );
		}
		
		idle();
	}
}
