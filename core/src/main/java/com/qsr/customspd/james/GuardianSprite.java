package com.qsr.customspd.james;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Guardião do Amuleto, o Cavaleiro Caído (32x40 por quadro).
 *  Quadros: 0-3 parado, 4-7 andando, 8-11 golpe com o espadão, 12-17 morte (só a espada fica). */
public class GuardianSprite extends MobSprite {

	/** golpe preparado (área marcada): mesmo movimento do ataque, sem causar dano pelo sprite */
	private Animation slam;

	public GuardianSprite() {
		super();
		texture(Asset.getAssetFilePath(GeneralAsset.JAMES_FALLEN_KNIGHT));
		TextureFilm frames = new TextureFilm(texture, 32, 40);
		idle = new Animation(4, true);
		idle.frames(frames, 0, 1, 2, 3);
		run = new Animation(8, true);
		run.frames(frames, 4, 5, 6, 7);
		attack = new Animation(10, false);
		attack.frames(frames, 8, 9, 10, 11);
		zap = attack.clone();
		die = new Animation(6, false);
		die.frames(frames, 12, 13, 14, 15, 16, 17);
		slam = attack.clone();
		play(idle);
	}

	public void slam() {
		play(slam);
	}

	@Override
	public synchronized void onComplete(Animation anim) {
		if (anim == slam) {
			idle();
			return;
		}
		super.onComplete(anim);
	}
}
