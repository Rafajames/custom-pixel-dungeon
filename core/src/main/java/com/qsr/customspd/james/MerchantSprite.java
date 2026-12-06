package com.qsr.customspd.james;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Mercadores viajantes: feitos sobre o fazendeiro, com mochila e lanterna; um visual por faixa de andar. */
public abstract class MerchantSprite extends MobSprite {

	MerchantSprite(GeneralAsset asset) {
		super();
		texture(Asset.getAssetFilePath(asset));
		TextureFilm frames = new TextureFilm(texture, 19, 16);
		idle = new Animation(2, true);
		idle.frames(frames, 0, 0, 0, 1, 0, 0, 1, 1);
		run = new Animation(15, true);
		run.frames(frames, 2, 3, 4, 5, 6, 7);
		attack = new Animation(8, false);
		attack.frames(frames, 0, 0);
		zap = attack.clone();
		die = new Animation(4, false);
		die.frames(frames, 0, 0);
		play(idle);
	}

	public static class Wanderer extends MerchantSprite { public Wanderer() { super(GeneralAsset.JAMES_MERCHANT_0); } }
	public static class Caravan extends MerchantSprite { public Caravan() { super(GeneralAsset.JAMES_MERCHANT_1); } }
	public static class Errant extends MerchantSprite { public Errant() { super(GeneralAsset.JAMES_MERCHANT_2); } }
	public static class Grand extends MerchantSprite { public Grand() { super(GeneralAsset.JAMES_MERCHANT_3); } }
}
