package com.qsr.customspd.james;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Figuras de um quadro só. */
public abstract class FixedSprite extends MobSprite {

	FixedSprite(GeneralAsset asset, float size) {
		super();
		texture(Asset.getAssetFilePath(asset));
		TextureFilm frames = new TextureFilm(texture, 16, 16);
		idle = new Animation(1, true);
		idle.frames(frames, 0);
		run = idle.clone();
		attack = new Animation(8, false);
		attack.frames(frames, 0, 0);
		zap = attack.clone();
		die = new Animation(4, false);
		die.frames(frames, 0, 0);
		scale.set(size);
		play(idle);
	}

	public static class PriestessSprite extends FixedSprite {
		public PriestessSprite() { super(GeneralAsset.JAMES_PRIESTESS, 1f); }
	}
	public static class MerchantSprite extends FixedSprite {
		public MerchantSprite() { super(GeneralAsset.JAMES_MERCHANT, 1f); }
	}
	/** o boneco antigo do Guardião, agora só dos Soldados Sombrios */
	public static class ShadowSoldierSprite extends FixedSprite {
		public ShadowSoldierSprite() { super(GeneralAsset.JAMES_GUARDIAN, 1f); }
	}
	public static class CrystalSprite extends FixedSprite {
		public CrystalSprite() { super(GeneralAsset.JAMES_CRYSTAL, 1f); }
	}
}
