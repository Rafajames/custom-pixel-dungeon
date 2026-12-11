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

	/** tiro da varinha: uma pedra grande que se forma e voa brilhando, com (count-1) pedrinhas em volta */
	public static void volley(Group parent, PointF from, PointF to, int count, Callback hit) {
		RockShot r = new RockShot(1f, DIM);
		r.big = true;
		r.form = FORM;
		r.launch(parent, from, to, 0, hit);
		for (int i = 1; i < Math.min(count, 3); i++) {
			RockShot s = new RockShot(Random.Float(0.6f, 0.8f), PEBBLE);
			s.leader = r;
			s.orbitA = i * 180f;
			s.orbitR = 9f;
			s.orbitSpeed = 540f;
			s.form = FORM;
			s.launch(parent, from, to, 0, null);
		}
	}

	/** pedra que se forma no alto e despenca sobre um ponto (especial do cajado) */
	public static void drop(Group parent, PointF at, float delay, float scale, Callback hit) {
		RockShot r = new RockShot(scale >= 1f ? 1f : scale + 0.3f, scale >= 1f ? DIM : PEBBLE);
		r.fall = true;
		r.big = scale >= 1f;
		r.form = r.big ? FORM : 0;
		r.launch(parent, new PointF(at.x + Random.Float(-3, 3), at.y - 48), at, delay, hit);
		r.dur = 0.2f;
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
		trail.pos(cx - 1, cy - 1, 2, 2);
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
		if (!trail.on && big) trail.pour(MagicMissile.EarthParticle.FACTORY, 0.06f);
		scale.set(baseScale);
		//as rachaduras douradas pulsam (acesa / apagada)
		if (big) {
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
		e.burst(SHARD, big ? 6 : 2);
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

	/** quantas pedras a varinha atira conforme o nível */
	public static int count(int lvl) {
		return Math.min(5, 3 + lvl / 4);
	}

	/** usado pelo teste: confere que a figura da pedra existe */
	public static boolean ok() {
		return Dungeon.level != null && new RockShot(1f, DIM).width > 0;
	}
}
