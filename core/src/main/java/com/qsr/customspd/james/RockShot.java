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
 * Ataque de pedra da varinha de terra: pedras de verdade (a pedra de arremesso do jogo)
 * saem da varinha girando, deixam um rastro de poeira e se quebram no alvo em lascas
 * (a lasca de rocha do DM-300 / armadilha de desmoronamento).
 */
public class RockShot extends Image {

	private static final float SPEED = 200f;
	/** marrom da partícula da varinha de terra (MagicMissile.EarthParticle) */
	public static final int TINT = 0xFFB050;

	private final PointF from = new PointF(), to = new PointF();
	private float delay, dur, t, arc;
	private boolean fall, big;
	private Callback hit;
	private Emitter trail;

	private RockShot(float scale) {
		super(Asset.getAssetFilePath(GeneralAsset.THROWING_STONE));
		this.scale.set(scale);
		origin.set(width / 2, height / 2);
		//pedra cinza do jogo pintada com o marrom da magia de terra (o contorno escuro continua)
		hardlight(TINT);
		visible = false;
	}

	/** centro da casa (ou do personagem que está nela) */
	public static PointF target(int cell) {
		Char ch = Actor.findChar(cell);
		if (ch != null && ch.sprite != null) return ch.sprite.center();
		return DungeonTilemap.raisedTileCenterToWorld(cell);
	}

	/** rajada da varinha: a pedra grande chama hit ao bater; as menores vêm logo atrás */
	public static void volley(Group parent, PointF from, PointF to, int count, Callback hit) {
		PointF d = PointF.diff(to, from);
		float len = Math.max(1f, d.length());
		//perpendicular, para espalhar as pedras menores
		float px = -d.y / len, py = d.x / len;
		for (int i = 0; i < count; i++) {
			RockShot r = new RockShot(i == 0 ? 1f : Random.Float(0.55f, 0.75f));
			float spread = i == 0 ? 0 : Random.Float(-5f, 5f);
			r.big = i == 0;
			r.throwFrom(parent, from, new PointF(to.x + px * spread, to.y + py * spread),
					i * 0.07f, Math.min(10f, len * 0.08f), i == 0 ? hit : null);
		}
	}

	/** pedra que despenca do alto sobre um ponto (especial do cajado) */
	public static void drop(Group parent, PointF at, float delay, float scale, Callback hit) {
		RockShot r = new RockShot(scale);
		r.fall = true;
		r.big = scale >= 1f;
		r.throwFrom(parent, new PointF(at.x + Random.Float(-3, 3), at.y - 56), at, delay, 0, hit);
		r.dur = 0.22f;
	}

	private void throwFrom(Group parent, PointF a, PointF b, float delay, float arc, Callback hit) {
		from.set(a);
		to.set(b);
		this.delay = delay;
		this.arc = arc;
		this.hit = hit;
		dur = Math.max(0.12f, PointF.distance(a, b) / SPEED);
		angularSpeed = (b.x >= a.x ? 1 : -1) * (fall ? 360 : 720);
		angle = Random.Float(360);
		place(0);

		trail = new Emitter();
		trail.pos(a.x, a.y);
		parent.add(trail);
		parent.add(this);
	}

	private void place(float p) {
		float cx = from.x + (to.x - from.x) * p;
		float cy = from.y + (to.y - from.y) * (fall ? p * p : p) - arc * 4 * p * (1 - p);
		x = cx - width / 2;
		y = cy - height / 2;
		if (trail != null) trail.pos(cx - 1, cy - 1, 2, 2);
	}

	@Override
	public void update() {
		if (delay > 0) {
			delay -= Game.elapsed;
			if (delay > 0) return;
		}
		if (!visible) {
			visible = true;
			trail.pour(MagicMissile.EarthParticle.FACTORY, fall ? 0.025f : 0.015f);
		}
		super.update();
		t += Game.elapsed;
		float p = Math.min(1f, t / dur);
		place(p);
		if (p >= 1f) impact();
	}

	private void impact() {
		trail.on = false;
		Emitter e = new Emitter();
		e.pos(to.x - 2, to.y - 2, 4, 4);
		parent.add(e);
		e.burst(SHARD, big ? 7 : 3);
		Emitter dust = new Emitter();
		dust.pos(to.x - 4, to.y + 2, 8, 2);
		parent.add(dust);
		dust.burst(MagicMissile.EarthParticle.BURST, big ? 8 : 3);
		if (big) {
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
			super(Asset.getAssetFilePath(GeneralAsset.ROCK));
			origin.set(width / 2, height / 2);
			hardlight(TINT);
		}

		public void reset(float x, float y) {
			revive();
			this.x = x - width / 2;
			this.y = y - height / 2;
			scale.set(Random.Float(0.35f, 0.7f));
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
		return Dungeon.level != null && new RockShot(1f).width > 0;
	}
}
