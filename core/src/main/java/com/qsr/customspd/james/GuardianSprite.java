package com.qsr.customspd.james;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Guardião do Amuleto, o Cavaleiro Caído (56x48 por quadro, gerado por fonte/swing2.py).
 *  Quadros: 0-3 parado, 4-7 andando, 8-12 golpe de espada (corpo e braços animados, corte em meia-lua),
 *  13-16 golpe preparado (crava o espadão no chão), 17-22 morte (só a espada fica). */
public class GuardianSprite extends MobSprite {

	private Animation slam;

	public GuardianSprite() {
		super();
		texture(Asset.getAssetFilePath(GeneralAsset.JAMES_FALLEN_KNIGHT));
		TextureFilm frames = new TextureFilm(texture, 56, 48);
		idle = new Animation(4, true);
		idle.frames(frames, 0, 1, 2, 3);
		run = new Animation(8, true);
		run.frames(frames, 4, 5, 6, 7);
		attack = new Animation(12, false);
		attack.frames(frames, 8, 9, 9, 10, 11, 12);
		zap = attack.clone();
		slam = new Animation(10, false);
		slam.frames(frames, 13, 14, 15, 16);
		die = new Animation(6, false);
		die.frames(frames, 17, 18, 19, 20, 21, 22);
		play(idle);
	}

	/** golpe preparado (área marcada): o movimento não causa dano pelo sprite */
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
