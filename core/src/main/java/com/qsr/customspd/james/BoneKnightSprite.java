package com.qsr.customspd.james;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Cavaleiro de osso: desenho gerado por tools/make_bone_knight.py (caveira e armadura do Shattered). */
public class BoneKnightSprite extends MobSprite {

	static final int W = 28, H = 20;

	public BoneKnightSprite() {
		super();
		texture(Asset.getAssetFilePath(GeneralAsset.JAMES_BONE_KNIGHT));
		TextureFilm frames = new TextureFilm(texture, W, H);

		idle = new Animation(2, true);
		idle.frames(frames, 0, 0, 0, 1);
		run = new Animation(15, true);
		run.frames(frames, 2, 3, 4, 5, 6, 7);
		attack = new Animation(12, false);
		attack.frames(frames, 8, 9, 9, 10, 10);
		die = new Animation(12, false);
		die.frames(frames, 11, 12, 13, 14);
		play(idle);
	}

	@Override
	public void die() {
		super.die();
		if (visible) emitter().burst(Speck.factory(Speck.BONE), 6);
	}

	@Override
	public int blood() {
		return 0xFFcccccc;
	}
}
