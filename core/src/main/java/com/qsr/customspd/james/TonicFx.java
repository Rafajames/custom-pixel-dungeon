package com.qsr.customspd.james;

import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.EarthParticle;
import com.qsr.customspd.effects.particles.EnergyParticle;
import com.qsr.customspd.effects.particles.FlameParticle;
import com.qsr.customspd.effects.particles.PoisonParticle;
import com.qsr.customspd.effects.particles.ShadowParticle;
import com.qsr.customspd.effects.particles.SnowParticle;
import com.qsr.customspd.effects.particles.SparkParticle;
import com.qsr.customspd.effects.particles.WindParticle;
import com.qsr.customspd.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.particles.Emitter;

/**
 * O elemento da poção girando em volta do Alquimista (James, 27/12: "o elemento girando sobre ele, para saber que não é
 * uma transformação"). Três pontos dão a volta; na metade de trás passam por baixo do boneco, na da frente por cima.
 * Cada poção usa uma partícula do próprio jogo.
 */
public class TonicFx extends Gizmo {

	private static final int POINTS = 3;
	private static final float SPEED = 4.5f, RX = 11, RY = 4;

	private final CharSprite sprite;
	private final Emitter[] back = new Emitter[POINTS], front = new Emitter[POINTS];
	private float angle = 0;

	/** turn: quantos outros já giram, para não ficarem um em cima do outro */
	public TonicFx(CharSprite sprite, int kind, int turn) {
		angle = turn * (float) Math.PI / POINTS;
		this.sprite = sprite;
		for (int i = 0; i < POINTS; i++) {
			back[i] = new Emitter();
			front[i] = new Emitter();
			back[i].autoKill = front[i].autoKill = false;
			sprite.parent.addToBack(back[i]);
			sprite.parent.add(front[i]);
		}
		place();
		for (int i = 0; i < POINTS; i++) {
			back[i].pour(factory(kind), interval(kind));
			front[i].pour(factory(kind), interval(kind));
		}
		place();
		sprite.parent.add(this);
	}

	private static float interval(int kind) {
		switch (kind) {
			case Alchemist.FIRE: return 0.03f;
			case Alchemist.FROST: case Alchemist.TOXIC: case Alchemist.INVISIBILITY: case Alchemist.LEVITATION: return 0.05f;
			case Alchemist.PARALYTIC: return 0.05f;
			case Alchemist.HEALING: return 0.55f;
			case Alchemist.PURITY: return 0.3f;
			case Alchemist.HASTE: return 0.06f;
			default: return 0.14f;
		}
	}

	private static Emitter.Factory factory(int kind) {
		switch (kind) {
			case Alchemist.STRENGTH: return Speck.factory(Speck.RED_LIGHT);
			case Alchemist.HEALING: return Speck.factory(Speck.HEALING);
			case Alchemist.FIRE: return FLAME;
			case Alchemist.FROST: return SnowParticle.FACTORY;
			case Alchemist.TOXIC: return PoisonParticle.SPLASH;
			case Alchemist.PARALYTIC: return STONE;
			case Alchemist.HASTE: return SparkParticle.STATIC;
			case Alchemist.INVISIBILITY: return ShadowParticle.UP;
			case Alchemist.LEVITATION: return WindParticle.FACTORY;
			case Alchemist.MIND: return Speck.factory(Speck.LIGHT);
			case Alchemist.PURITY: return Speck.factory(Speck.BUBBLE);
			default: return EnergyParticle.FACTORY;
		}
	}

	private void place() {
		for (int i = 0; i < POINTS; i++) {
			double a = angle + i * 2 * Math.PI / POINTS;
			float x = sprite.x + sprite.width() / 2f + RX * (float) Math.cos(a);
			float y = sprite.y + sprite.height() * 0.6f + RY * (float) Math.sin(a);
			boolean near = Math.sin(a) > 0;
			back[i].pos(x, y);
			front[i].pos(x, y);
			back[i].on = sprite.visible && !near;
			front[i].on = sprite.visible && near;
		}
	}

	@Override
	public void update() {
		super.update();
		if (sprite.parent == null) {
			stop();
			return;
		}
		angle += SPEED * Game.elapsed;
		place();
	}

	/** as últimas partículas terminam sozinhas */
	public void stop() {
		for (int i = 0; i < POINTS; i++) {
			back[i].on = front[i].on = false;
			back[i].autoKill = front[i].autoKill = true;
		}
		killAndErase();
	}

	/** a chama do jogo com vida mais curta: o rastro não se solta quando ele anda */
	public static class Flame extends FlameParticle {
		public Flame() {
			super();
			lifespan = 0.3f;
			acc.set(0, -25);
		}
	}

	private static final Emitter.Factory FLAME = new Emitter.Factory() {
		@Override
		public void emit(Emitter emitter, int index, float x, float y) {
			((Flame) emitter.recycle(Flame.class)).reset(x, y);
		}
		@Override
		public boolean lightMode() {
			return true;
		}
	};

	/** a terra do jogo em pedrinhas menores, para não tapar o rosto dele */
	public static class Stone extends EarthParticle {
		@Override
		public void update() {
			super.update();
			size(1 + 2 * left / lifespan);
		}
	}

	private static final Emitter.Factory STONE = new Emitter.Factory() {
		@Override
		public void emit(Emitter emitter, int index, float x, float y) {
			((Stone) emitter.recycle(Stone.class)).reset(x, y);
		}
	};
}
