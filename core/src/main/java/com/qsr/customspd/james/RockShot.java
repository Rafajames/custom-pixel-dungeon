package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.MagicMissile;
import com.qsr.customspd.effects.particles.EarthParticle;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * Ataque mágico da varinha de terra: a pedra mágica (desenho de James, effects/james_earth_rock.png,
 * com rachaduras douradas que pulsam) se forma na ponta da varinha, voa reto girando devagar com
 * duas pedrinhas em órbita e se quebra no alvo em lascas.
 */
public class RockShot extends Image {

	private static final float SPEED = 170f, FORM = 0.16f;
	/** marrom da partícula da varinha de terra (MagicMissile.EarthParticle) */
	public static final int TINT = 0xFFB050;
	/** brilho dourado da magia */
	public static final int GLOW = 0xFFCC55;

	private final PointF from = new PointF(), to = new PointF();
	private float delay, dur, t, form;
	private boolean fall, big;
	private Callback hit;
	private Emitter trail;
	private float baseScale;
	//pedrinha orbitando uma pedra maior
	private RockShot leader;
	private float orbitA, orbitR, orbitSpeed;

	/** figuras em james_earth_rock.png, cada uma numa casa de 16x16 */
	public static final int DIM = 0, LIT = 1, PEBBLE = 2, SHARD_A = 3, SHARD_B = 4;
	private int look;

	private RockShot(float scale, int look) {
		super(Asset.getAssetFilePath(GeneralAsset.JAMES_EARTH_ROCK), look * 16, 0, 16, 16);
		this.look = look;
		baseScale = scale;
		this.scale.set(scale);
		origin.set(width / 2, height / 2);
		visible = false;
	}

	/** centro da casa (ou do personagem que está nela) */
	public static PointF target(int cell) {
		Char ch = Actor.findChar(cell);
		if (ch != null && ch.sprite != null) return ch.sprite.center();
		return DungeonTilemap.raisedTileCenterToWorld(cell);
	}

	/** tiro da varinha: uma pedra só, cujo tamanho mostra a força (0 fraca, 1 média, 2 forte) */
	public static void volley(Group parent, PointF from, PointF to, int power, Callback hit) {
		RockShot r = power <= 0 ? new RockShot(1f, PEBBLE)
				: new RockShot(power == 1 ? 0.8f : 1.15f, DIM);
		r.big = power > 0;
		r.form = FORM;
		r.launch(parent, from, to, 0, hit);
	}

	/** pedra que se forma no alto e despenca sobre um ponto (especial do cajado) */
	public static void drop(Group parent, PointF at, float delay, float scale, Callback hit) {
		RockShot r = new RockShot(scale >= 1f ? scale : scale + 0.3f, scale >= 1f ? DIM : PEBBLE);
		r.fall = true;
		r.big = scale >= 1f;
		r.form = r.big ? FORM : 0;
		r.launch(parent, new PointF(at.x + Random.Float(-3, 3), at.y - 56), at, delay, hit);
		r.dur = 0.22f;
	}

	private void launch(Group parent, PointF a, PointF b, float delay, Callback hit) {
		from.set(a);
		to.set(b);
		this.delay = delay;
		this.hit = hit;
		dur = Math.max(0.12f, PointF.distance(a, b) / SPEED);
		//gira devagar, como se flutuasse (pedra arremessada gira rápido)
		angularSpeed = Random.Float(-120, 120);
		angle = Random.Float(360);
		trail = new Emitter();
		parent.add(trail);
		place(0);
		parent.add(this);
	}

	private float cx, cy;

	private void place(float p) {
		if (leader != null) {
			float a = (orbitA + orbitSpeed * (t - form)) * PointF.G2R;
			cx = leader.cx + (float) Math.cos(a) * orbitR;
			cy = leader.cy + (float) Math.sin(a) * orbitR * 0.6f;
		} else {
			cx = from.x + (to.x - from.x) * p;
			cy = from.y + (to.y - from.y) * (fall ? p * p : p);
		}
		x = cx - width / 2;
		y = cy - height / 2;
		//rastro do tamanho da pedra, como o do tiro antigo (área de 4x4 na pedra média)
		float r = 2.5f * scale.x;
		trail.pos(cx - r, cy - r, 2 * r, 2 * r);
	}

	@Override
	public void update() {
		if (delay > 0) {
			delay -= Game.elapsed;
			if (delay > 0) return;
		}
		if (!visible) {
			visible = true;
			if (form > 0 && leader == null) {
				//a pedra se forma: partículas de terra sendo puxadas para o ponto
				Emitter e = new Emitter();
				e.pos(from.x - 1, from.y - 1, 2, 2);
				parent.add(e);
				e.burst(MagicMissile.EarthParticle.ATTRACT, big ? 6 : 3);
			}
		}
		super.update();
		t += Game.elapsed;
		if (t < form) {
			float f = t / form;
			scale.set(baseScale * f);
			place(0);
			return;
		}
		if (!trail.on) trail.pour(fall ? TRAIL_FALL : TRAIL, big ? 0.01f : 0.015f);
		scale.set(baseScale);
		//as rachaduras douradas pulsam (acesa / apagada)
		if (look == DIM || look == LIT) {
			int f = ((int) (t / 0.08f)) % 2 == 0 ? LIT : DIM;
			if (f != look) { look = f; frame(f * 16, 0, 16, 16); }
		}
		if (leader != null) {
			place(0);
			if (leader.parent == null) impact();
			return;
		}
		float p = Math.min(1f, (t - form) / dur);
		place(p);
		if (p >= 1f) impact();
	}

	private void impact() {
		trail.on = false;
		Emitter e = new Emitter();
		e.pos(cx - 2, cy - 2, 4, 4);
		parent.add(e);
		e.burst(SHARD, big ? 4 : 2);
		//a pedra se espatifa: os quatro pedaços do próprio desenho voam para os lados
		for (int qy = 0; qy < 2; qy++) for (int qx = 0; qx < 2; qx++) {
			Chunk c = new Chunk(look, qx, qy, scale.x);
			c.x = cx + (qx == 0 ? -4 : 4) * scale.x - 4;
			c.y = cy + (qy == 0 ? -4 : 4) * scale.y - 4;
			parent.add(c);
		}
		if (big) {
			Emitter dust = new Emitter();
			dust.pos(cx - 4, cy - 2, 8, 4);
			parent.add(dust);
			dust.burst(MagicMissile.EarthParticle.BURST, 5);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS, fall ? 0.6f : 0.35f, Random.Float(1.1f, 1.3f));
			if (fall) Camera.main.shake(1.5f, 0.15f);
		}
		killAndErase();
		if (hit != null) {
			Callback h = hit;
			hit = null;
			h.call();
		}
	}

	/** rastro atrás da pedra: a partícula do tiro antigo da varinha (MagicMissile.EarthParticle),
	 *  com as cores da pedra desenhada (marrons e o dourado das rachaduras) */
	public static class Trail extends com.watabou.noosa.particles.PixelParticle.Shrinking {
		private static final int[] BROWN = {0x5A3C00, 0x805500, 0xA8742E, 0xC9965A};
		private static final int[] GOLD = {0xFFD400, 0xCC8800, 0xFFF266};

		public void reset(float x, float y, boolean fall) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan = 0.5f;
			size = Random.Int(6) == 0 ? 3 : 4;
			color(Random.Int(6) == 0 ? GOLD[Random.Int(GOLD.length)] : BROWN[Random.Int(BROWN.length)]);
			speed.set(Random.Float(-10, 10), Random.Float(-10, 10));
			acc.set(0, fall ? -10 : 40);
		}
	}

	public static final Emitter.Factory TRAIL = new Emitter.Factory() {
		@Override
		public void emit(Emitter emitter, int index, float x, float y) {
			((Trail) emitter.recycle(Trail.class)).reset(x, y, false);
		}
	};

	public static final Emitter.Factory TRAIL_FALL = new Emitter.Factory() {
		@Override
		public void emit(Emitter emitter, int index, float x, float y) {
			((Trail) emitter.recycle(Trail.class)).reset(x, y, true);
		}
	};

	/** um quarto da pedra, voando depois de ela se espatifar */
	public static class Chunk extends Image {
		private float left, life;

		Chunk(int look, int qx, int qy, float s) {
			super(Asset.getAssetFilePath(GeneralAsset.JAMES_EARTH_ROCK), look * 16 + qx * 8, qy * 8, 8, 8);
			origin.set(4, 4);
			scale.set(s);
			speed.set((qx == 0 ? -1 : 1) * Random.Float(25, 55), (qy == 0 ? -1 : 0.3f) * Random.Float(30, 60));
			acc.set(0, 220);
			angularSpeed = (qx == 0 ? -1 : 1) * Random.Float(200, 500);
			left = life = Random.Float(0.4f, 0.55f);
		}

		@Override
		public void update() {
			super.update();
			if ((left -= Game.elapsed) <= 0) {
				killAndErase();
			} else {
				float p = left / life;
				alpha(p < 0.5f ? p / 0.5f : 1f);
			}
		}
	}

	/** poeira miúda do rastro (cores da partícula de terra do jogo) */
	public static class Dust extends EarthParticle {
		public void resetDust(float x, float y) {
			resetFalling(x, y);
			left = lifespan = 0.45f;
			size = 4;
			acc.y = 40;
			speed.set(Random.Float(-6, 6), Random.Float(-4, 4));
		}
	}

	public static final Emitter.Factory DUST = new Emitter.Factory() {
		@Override
		public void emit(Emitter emitter, int index, float x, float y) {
			((Dust) emitter.recycle(Dust.class)).resetDust(x, y);
		}
	};

	/** lasca de rocha que voa para os lados quando a pedra se quebra */
	public static class Shard extends Image {
		private float left, life;

		public Shard() {
			super(Asset.getAssetFilePath(GeneralAsset.JAMES_EARTH_ROCK), SHARD_A * 16, 0, 16, 16);
			origin.set(width / 2, height / 2);
		}

		public void reset(float x, float y) {
			revive();
			frame((Random.Int(2) == 0 ? SHARD_A : SHARD_B) * 16, 0, 16, 16);
			this.x = x - width / 2;
			this.y = y - height / 2;
			scale.set(Random.Float(0.5f, 0.9f));
			angle = Random.Float(360);
			angularSpeed = Random.Float(-540, 540);
			speed.polar(Random.Float(-PointF.PI, 0), Random.Float(25, 60));
			acc.set(0, 160);
			left = life = Random.Float(0.3f, 0.5f);
			alpha(1f);
		}

		@Override
		public void update() {
			super.update();
			if ((left -= Game.elapsed) <= 0) {
				kill();
			} else {
				float p = left / life;
				alpha(p < 0.4f ? p / 0.4f : 1f);
			}
		}
	}

	public static final Emitter.Factory SHARD = new Emitter.Factory() {
		@Override
		public void emit(Emitter emitter, int index, float x, float y) {
			((Shard) emitter.recycle(Shard.class)).reset(x, y);
		}
	};

	/** força do tiro conforme o nível da varinha: 0 fraca (pedrinha), 1 média, 2 forte (pedra grande) */
	public static int power(int lvl) {
		return lvl < 4 ? 0 : lvl < 8 ? 1 : 2;
	}

	/** usado pelo teste: confere que a figura da pedra existe */
	public static boolean ok() {
		return Dungeon.level != null && new RockShot(1f, DIM).width > 0;
	}
}
