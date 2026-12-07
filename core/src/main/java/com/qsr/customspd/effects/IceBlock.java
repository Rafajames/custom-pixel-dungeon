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

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.effects.particles.SnowParticle;
import com.qsr.customspd.sprites.CharSprite;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.RectF;

public class IceBlock extends Gizmo {
	
	private float phase;
	
	private CharSprite target;
	
	public IceBlock( CharSprite target ) {
		super();

		this.target = target;
		phase = 0;
	}

	private boolean rising;
	private float delay;
	private Image cover;
	private ColorBlock[] crystals;
	private Emitter snow;
	private static final int[][] SPIKES = {{0, 4}, {2, 6}, {-3, 5}, {-1, 3}};

	public void rise( float delay ) {
		rising = true;
		this.delay = delay;
		phase = 0;
	}
	
	@Override
	public void update() {
		super.update();

		if (rising) {
			updateRise();
			return;
		}

		if ((phase += Game.elapsed * 2) < 1) {
			target.tint( 0.83f, 1.17f, 1.33f, phase * 0.6f );
		} else {
			target.tint( 0.83f, 1.17f, 1.33f, 0.6f );
		}
	}
	
	private void updateRise() {
		if (delay > 0) {
			delay -= Game.elapsed;
			return;
		}
		if (target.parent == null) return;
		if (snow == null) {
			snow = target.emitter();
			snow.pour( SnowParticle.FACTORY, 0.1f );
			crystals = new ColorBlock[SPIKES.length * 2];
			for (int i = 0; i < crystals.length; i++) {
				crystals[i] = new ColorBlock( 1, 1, i % 2 == 0 ? 0xFFBEE6FF : 0xFFFFFFFF );
				target.parent.addToFront( crystals[i] );
			}
		}
		phase = Math.min( 1f, phase + Game.elapsed / 0.8f );

		if (phase < 1) {
			if (cover == null) {
				cover = new Image();
				target.parent.addToFront( cover );
			}
			RectF f = target.frame();
			cover.copy( target );
			cover.frame( new RectF( f.left, f.bottom - (f.bottom - f.top) * phase, f.right, f.bottom ) );
			cover.flipHorizontal = target.flipHorizontal;
			cover.scale.set( target.scale );
			cover.x = target.x;
			cover.y = target.y + target.height() * (1 - phase);
			cover.visible = target.visible;
			cover.tint( 0.83f, 1.17f, 1.33f, 0.65f );
		} else {
			if (cover != null) {
				cover.killAndErase();
				cover = null;
			}
			target.tint( 0.83f, 1.17f, 1.33f, 0.65f );
		}

		float bottom = target.y + target.height();
		for (int i = 0; i < SPIKES.length; i++) {
			float x = target.x + (SPIKES[i][0] >= 0 ? SPIKES[i][0] : target.width() + SPIKES[i][0]);
			float h = SPIKES[i][1] * phase;
			ColorBlock body = crystals[i*2], tip = crystals[i*2+1];
			body.size( 1, h );
			body.x = tip.x = x;
			body.y = bottom - h;
			tip.y = body.y - 1;
			body.visible = tip.visible = target.visible;
		}
	}

	private void clearRise() {
		if (cover != null) cover.killAndErase();
		if (crystals != null) for (ColorBlock c : crystals) c.killAndErase();
		if (snow != null) snow.on = false;
		if (rising && target.visible && target.ch != null && Dungeon.level != null) {
			com.qsr.customspd.james.Fx.iceShatter( target.ch.pos );
		}
		cover = null;
		crystals = null;
		snow = null;
		rising = false;
	}

	public void melt() {

		clearRise();

		target.resetColor();
		killAndErase();

		if (visible) {
			Splash.at( target.center(), 0xFFB2D6FF, 5 );
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		}
	}
	
	public static IceBlock freeze( CharSprite sprite ) {
		
		IceBlock iceBlock = new IceBlock( sprite );
		if (sprite.parent != null)
			sprite.parent.add( iceBlock );
		
		return iceBlock;
	}
}
