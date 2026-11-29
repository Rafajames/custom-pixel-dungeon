package com.qsr.customspd.james;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class BenchSprite extends MobSprite {

	public BenchSprite() {
		super();
		texture( Asset.getAssetFilePath(GeneralAsset.JAMES_BENCH) );
		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 1, true );
		idle.frames( frames, 0 );
		run = idle.clone();
		attack = idle.clone();
		die = new Animation( 1, false );
		die.frames( frames, 0 );

		play( idle );
	}
}
