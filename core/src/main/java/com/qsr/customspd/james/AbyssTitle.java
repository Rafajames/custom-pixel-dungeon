package com.qsr.customspd.james;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.ui.StyledButton;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

/**
 * Tela de título do Abyss Pixel Dungeon: brilho das chamas do logo, faíscas subindo
 * das chamas e moldura animada dos botões (borda roxa pulsando, rachaduras que
 * piscam nos cantos e uma faísca correndo em volta).
 */
public class AbyssTitle {

	/** brilho das partes mágicas do logo (chamas, cristais, rachaduras): tremula como fogo */
	public static float flicker() {
		float t = Game.timeTotal;
		return 0.55f + 0.2f * (float)Math.sin(t * 3.1f)
				+ 0.15f * (float)Math.sin(t * 7.3f + 1f)
				+ 0.1f * (float)Math.sin(t * 13.7f + 2f);
	}

	/** centro das duas chamas no desenho do logo (pixels do PNG) */
	private static final int[] FLAME_X = {27, 126};
	private static final int FLAME_Y = 24;

	public static Group embers(Image title) {
		Group g = new Group();
		for (int fx : FLAME_X) {
			Emitter e = new Emitter();
			e.pos(title.x + fx - 4, title.y + FLAME_Y, 8, 6);
			e.pour(Ember.FACTORY, 0.11f);
			g.add(e);
		}
		return g;
	}

	public static class Ember extends PixelParticle.Shrinking {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				((Ember) emitter.recycle(Ember.class)).reset(x, y);
			}
			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public Ember() {
			super();
			lifespan = 1f;
		}

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			color(Random.Int(3) == 0 ? 0x70E8F8 : 0xB070FF);
			left = lifespan = Random.Float(0.6f, 1.1f);
			size = Random.Int(2) == 0 ? 2 : 1;
			speed.set(Random.Float(-5, 5), Random.Float(-22, -12));
			acc.set(0, -6);
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = p > 0.8f ? (1 - p) * 5 : p * 1.2f;
		}
	}

	private static class Light extends Image {
		Light(Object tx, int l, int t, int w, int h) { super(tx, l, t, w, h); }
		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}
	}

	/** moldura animada por cima de um botão da tela de título */
	public static class Frame extends Group {

		private final StyledButton btn;
		private final float phase;
		private final NinePatch glow;
		private final Image[] cracks = new Image[2];
		private final float[] crackWait = new float[2];
		private final float[] crackAge = new float[2];
		private final Image spark;
		private final float sparkStart;

		public Frame(StyledButton btn, int index) {
			this.btn = btn;
			phase = index * 0.9f;

			glow = new NinePatch(Asset.getAssetFilePath(GeneralAsset.JAMES_ABYSS_BUTTON_GLOW), 4) {
				@Override
				public void draw() {
					Blending.setLightMode();
					super.draw();
					Blending.setNormalMode();
				}
			};
			add(glow);

			String fx = Asset.getAssetFilePath(GeneralAsset.JAMES_ABYSS_FX);
			for (int i = 0; i < 2; i++) {
				cracks[i] = new Light(fx, 12 * Random.Int(3), 0, 12, 8);
				cracks[i].alpha(0);
				add(cracks[i]);
				crackWait[i] = Random.Float(0.3f, 3f);
				crackAge[i] = 99;
			}

			spark = new Light(fx, 36, 0, 2, 3);
			add(spark);
			sparkStart = Random.Float();
		}

		@Override
		public void update() {
			super.update();
			visible = btn.visible;
			if (!visible) return;

			float l = btn.left(), t = btn.top(), w = btn.width(), h = btn.height();
			float time = Game.timeTotal;

			glow.x = l;
			glow.y = t;
			glow.size(w, h);
			glow.alpha(0.2f + 0.22f * (float)Math.sin(time * 2.2f + phase));

			// rachaduras: aparecem num canto, brilham e somem
			for (int i = 0; i < 2; i++) {
				crackAge[i] += Game.elapsed;
				crackWait[i] -= Game.elapsed;
				if (crackWait[i] <= 0) {
					crackWait[i] = Random.Float(2.5f, 5f);
					crackAge[i] = 0;
					Image c = cracks[i];
					c.frame(c.texture.uvRect(12 * Random.Int(3), 0, 12 * Random.Int(3) + 12, 8));
					int corner = Random.Int(4);
					c.flipHorizontal = corner % 2 == 1;
					c.flipVertical = corner >= 2;
					c.x = c.flipHorizontal ? l + w - 13 : l + 1;
					c.y = c.flipVertical ? t + h - 9 : t + 1;
				}
				float a = crackAge[i];
				cracks[i].alpha(a < 0.08f ? a / 0.08f : Math.max(0f, 1f - (a - 0.08f) / 0.7f));
			}

			// faísca correndo pela borda
			float p = (sparkStart + time * 0.12f) % 1f;
			float per = 2 * (w + h);
			float d = p * per;
			float sx, sy;
			if (d < w) { sx = l + d; sy = t; }
			else if (d < w + h) { sx = l + w - 2; sy = t + (d - w); }
			else if (d < 2 * w + h) { sx = l + w - (d - w - h); sy = t + h - 2; }
			else { sx = l; sy = t + h - (d - 2 * w - h); }
			spark.x = sx;
			spark.y = sy;
			spark.alpha(0.6f + 0.4f * (float)Math.sin(time * 9f + phase));
		}
	}
}
