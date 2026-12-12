package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.MobSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * Aldric, o Cavaleiro Caído: de lado como o herói, virado para a direita (o jogo espelha para a esquerda).
 * Quadros de 80x56 (gerados por fonte/side_anim.py), 8 por linha:
 * 0-3 parado, 4-7 andando, 8-12 golpe por cima, 13-16 golpe de baixo para cima, 17-20 estocada,
 * 21-24 onda de corte (de longe), 25-31 morte (ajoelha, vira sombra, só a espada fica).
 */
public class GuardianSprite extends MobSprite {

	private Animation slam;
	private Animation[] swings;

	public GuardianSprite() {
		super();
		texture(Asset.getAssetFilePath(GeneralAsset.JAMES_FALLEN_KNIGHT));
		TextureFilm frames = new TextureFilm(texture, 80, 56);
		idle = new Animation(4, true);
		idle.frames(frames, 0, 1, 2, 3);
		run = new Animation(8, true);
		run.frames(frames, 4, 5, 6, 7);
		Animation over = new Animation(12, false);
		over.frames(frames, 8, 9, 9, 10, 11, 12);
		Animation rising = new Animation(12, false);
		rising.frames(frames, 13, 13, 14, 15, 16);
		Animation thrust = new Animation(12, false);
		thrust.frames(frames, 17, 17, 18, 19, 20);
		swings = new Animation[]{over, rising, thrust};
		attack = over;
		zap = new Animation(10, false);
		zap.frames(frames, 21, 22, 22, 23, 24);
		slam = over.clone();
		die = new Animation(6, false);
		die.frames(frames, 25, 26, 27, 28, 29, 30, 31);
		play(idle);
	}

	/** cada golpe sorteia um dos três movimentos */
	@Override
	public synchronized void attack(int cell, Callback callback) {
		attack = swings[Random.Int(swings.length)];
		super.attack(cell, callback);
	}

	/** golpe preparado (área marcada): o movimento não causa dano pelo sprite */
	public void slam() {
		play(slam);
	}

	/** onda de corte: ergue a espada, corta o ar e a onda voa até a casa */
	public void wave(final int cell, final Guardian g) {
		zap(cell, new Callback() {
			@Override
			public void call() {
				idle();
				Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.8f, 1.4f);
				if (parent == null) {
					g.waveDone();
					return;
				}
				parent.add(new SlashWave(center(), DungeonTilemap.raisedTileCenterToWorld(cell), new Callback() {
					@Override public void call() { g.waveDone(); }
				}));
			}
		});
	}

	@Override
	public synchronized void onComplete(Animation anim) {
		if (anim == slam) {
			idle();
			return;
		}
		super.onComplete(anim);
	}

	/** a meia-lua roxa que voa (effects/james_slash_wave.png, aponta para a direita) */
	public static class SlashWave extends Image {
		private static final float SPEED = 260f;
		private final PointF to;
		private final float dx, dy;
		private float left, trail;
		private final Callback done;

		SlashWave(PointF from, PointF to, Callback done) {
			super(Asset.getAssetFilePath(GeneralAsset.JAMES_SLASH_WAVE));
			this.to = to;
			this.done = done;
			origin.set(width / 2, height / 2);
			x = from.x - width / 2;
			y = from.y - height / 2;
			float dist = (float) Math.hypot(to.x - from.x, to.y - from.y);
			left = dist / SPEED;
			dx = dist == 0 ? 0 : (to.x - from.x) / dist * SPEED;
			dy = dist == 0 ? 0 : (to.y - from.y) / dist * SPEED;
			angle = (float) Math.toDegrees(Math.atan2(to.y - from.y, to.x - from.x));
		}

		@Override
		public void update() {
			super.update();
			float t = Game.elapsed;
			x += dx * t;
			y += dy * t;
			trail -= t;
			if (trail <= 0 && parent != null) {
				trail = 0.03f;
				final Image ghost = new Image(this);
				ghost.x = x; ghost.y = y; ghost.angle = angle; ghost.origin.set(origin);
				ghost.alpha(0.45f);
				parent.addToBack(new com.watabou.noosa.tweeners.AlphaTweener(ghost, 0, 0.15f) {
					@Override protected void onComplete() { ghost.killAndErase(); }
				});
				parent.addToBack(ghost);
			}
			left -= t;
			if (left <= 0) {
				killAndErase();
				done.call();
			}
		}
	}
}
