package com.qsr.customspd.james;

import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.wands.*;
import com.watabou.noosa.Game;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

/** Partículas nos ícones: varinhas animadas (cada uma com sua magia) e brilho de raridade. */
public class ItemFx {

	enum Kind { MISSILE, FIRE, FROST, LIGHT, DISINT, CORROSION, BLAST, EARTH, PRISM, WARD, TRANSF, CORRUPT, GROW, VAMP, VOID, WIND }

	private static Kind kindOf(Wand w) {
		if (w instanceof WandOfFireblast) return Kind.FIRE;
		if (w instanceof WandOfFrost) return Kind.FROST;
		if (w instanceof WandOfLightning) return Kind.LIGHT;
		if (w instanceof WandOfDisintegration) return Kind.DISINT;
		if (w instanceof WandOfCorrosion) return Kind.CORROSION;
		if (w instanceof WandOfBlastWave) return Kind.BLAST;
		if (w instanceof WandOfLivingEarth) return Kind.EARTH;
		if (w instanceof WandOfPrismaticLight) return Kind.PRISM;
		if (w instanceof WandOfWarding) return Kind.WARD;
		if (w instanceof WandOfTransfusion) return Kind.TRANSF;
		if (w instanceof WandOfCorruption) return Kind.CORRUPT;
		if (w instanceof WandOfRegrowth) return Kind.GROW;
		if (w instanceof Staves.Vampire) return Kind.VAMP;
		if (w instanceof Staves.Void) return Kind.VOID;
		if (w instanceof WindWand) return Kind.WIND;
		return Kind.MISSILE;
	}

	private static final int[][] COLORS = {
			{0xFFFFFF, 0xC8DCFF},           //MISSILE
			{0xFFF3A0, 0xFFB02E, 0xE8501A},  //FIRE
			{0xE6F8FF, 0x9FDCFF},           //FROST
			{0xFFE94D, 0xFFFFFF},           //LIGHT
			{0xC880FF, 0xFFFFFF},           //DISINT
			{0xD08A2A, 0x96AA28},           //CORROSION
			{0xFFFFFF, 0xC8C8C8},           //BLAST
			{0x96733C, 0x644B28},           //EARTH
			{0xFF5050, 0xFFB02E, 0xFFE94D, 0x7DE0A0, 0x5AA9E6, 0xB070FF}, //PRISM
			{0xB070FF, 0xE6C8FF},           //WARD
			{0xFF5078, 0xFFB0C0},           //TRANSF
			{0x5A2D8F, 0x281440},           //CORRUPT
			{0x7DE0A0, 0x3E9A43},           //GROW
			{0xCC1133, 0xFF6080},           //VAMP
			{0x8833CC, 0xC880FF},           //VOID
			{0xFFFFFF, 0xBFEDE0, 0x8FD9C4}  //WIND
	};

	/** ponta das varinhas no ícone de 16x16 */
	private static final float TIP_X = 12.5f, TIP_Y = 3.5f;

	public static Emitter wand(Wand w) {
		final Kind k = kindOf(w);
		Emitter e = new Emitter();
		e.pos(TIP_X, TIP_Y);
		e.fillTarget = false;
		e.pour(new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				WandParticle p = (WandParticle) emitter.getFirstAvailable(WandParticle.class);
				if (p == null) { p = new WandParticle(); emitter.add(p); }
				p.reset(x, y, k);
			}
			@Override public boolean lightMode() { return k != Kind.CORRUPT && k != Kind.EARTH; }
		}, 0.12f);
		return e;
	}

	public static Emitter rarity(Item item) {
		final int r = item.rarity;
		final int color = r == 3 ? 0xFFCC33 : r == 2 ? 0xB070FF : 0x5AA9E6;
		Emitter e = new Emitter();
		e.pos(2, 2, 12, 12);
		e.fillTarget = false;
		e.pour(new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				Sparkle s = (Sparkle) emitter.getFirstAvailable(Sparkle.class);
				if (s == null) { s = new Sparkle(); emitter.add(s); }
				s.reset(x, y, Random.Int(3) == 0 ? 0xFFFFFF : color, r == 3 ? 1.6f : 1.2f, 0.7f);
				s.speed.set(0, -4);
			}
			@Override public boolean lightMode() { return true; }
		}, r == 3 ? 0.15f : r == 2 ? 0.25f : 0.4f);
		return e;
	}

	/** junta dois emissores num só (ex.: partículas da varinha do cajado + brilho de raridade) */
	public static Emitter combine(Emitter a, Emitter b) {
		Combo c = new Combo(a, b);
		c.start(new Emitter.Factory() {
			@Override public void emit(Emitter emitter, int index, float x, float y) {}
		}, 1e9f, 0);
		return c;
	}

	public static class Combo extends Emitter {
		private final Emitter a, b;
		Combo(Emitter a, Emitter b) { this.a = a; this.b = b; add(a); add(b); }
		@Override public void pos(com.watabou.noosa.Visual target) { super.pos(target); a.pos(target); b.pos(target); }
		@Override public void update() {
			if (!on) { a.on = false; b.on = false; a.autoKill = b.autoKill = true; }
			super.update();
		}
	}

	public static class Sparkle extends PixelParticle {
		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = p > 0.5f ? (1 - p) * 2 : p * 2;
		}
	}

	public static class WandParticle extends PixelParticle {
		private Kind kind;
		private float cx, cy, phase, full;

		public void reset(float x, float y, Kind k) {
			kind = k;
			cx = x; cy = y;
			int[] cols = COLORS[k.ordinal()];
			int color = cols[Random.Int(cols.length)];
			acc.set(0);
			//de vez em quando, um brilho suave na ponta (a ponta "pulsa")
			if (Random.Int(4) == 0) {
				reset(x, y, k == Kind.PRISM ? cols[(int)(Game.timeTotal * 3) % cols.length] : cols[0], 3, 0.5f);
				full = -1;
				speed.set(0);
				return;
			}
			float life = 0.6f, size = 1;
			switch (k) {
				case FIRE: speed.set(Random.Float(-3, 3), Random.Float(-16, -8)); acc.set(0, -8); size = 1.6f; break;
				case FROST: speed.set(Random.Float(-2, 2), Random.Float(5, 9)); y -= 5; x += Random.Float(-4, 4); life = 0.9f; break;
				case LIGHT: { float a = Random.Float(6.283f), s = Random.Float(15, 25); speed.set((float)Math.cos(a)*s, (float)Math.sin(a)*s); life = 0.15f; break; }
				case DISINT: speed.set(10, -10); life = 0.3f; break;
				case CORROSION: speed.set(Random.Float(-1, 1), -6); size = 1.5f; life = 0.8f; break;
				case BLAST: { float a = Random.Float(6.283f); speed.set((float)Math.cos(a)*10, (float)Math.sin(a)*10); life = 0.4f; break; }
				case EARTH: speed.set(Random.Float(-2, 2), 2); acc.set(0, 30); size = 1.5f; break;
				case PRISM: color = cols[(int)(Game.timeTotal * 3) % cols.length]; speed.set(Random.Float(-4, 4), Random.Float(-4, 4)); life = 0.5f; break;
				case WIND: phase = Random.Float(6.283f); speed.set(0); life = 0.7f; break;
				case WARD: phase = Random.Float(6.283f); speed.set(0); life = 0.8f; break;
				case TRANSF: speed.set(Random.Float(-1, 1), -5); size = 1.6f; life = 0.9f; break;
				case CORRUPT: speed.set(Random.Float(-1, 1), -4); size = 1.5f; life = 1f; break;
				case GROW: speed.set(Random.Float(-4, 4), -4); acc.set(0, 8); size = 1.5f; life = 0.9f; break;
				case VAMP: speed.set(0, 3); acc.set(0, 30); life = 0.6f; break;
				case VOID: { float a = Random.Float(6.283f); x += (float)Math.cos(a)*5; y += (float)Math.sin(a)*5; speed.set(-(float)Math.cos(a)*12, -(float)Math.sin(a)*12); life = 0.4f; break; }
				default: { float a = Random.Float(6.283f); speed.set((float)Math.cos(a)*5, (float)Math.sin(a)*5); life = 0.4f; }
			}
			reset(x, y, color, size, life);
			full = size;
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			if (full < 0) { am = 0.35f * (p > 0.5f ? (1 - p) * 2 : p * 2); return; }
			if (kind == Kind.WIND) {
				//espiral que se abre e é levada para o lado
				float t = lifespan - left, a = phase + t * 9, r = 1.5f + t * 6;
				x = cx + (float)Math.cos(a) * r + t * 6;
				y = cy + (float)Math.sin(a) * r * 0.6f - t * 3;
			}
			if (kind == Kind.WARD) {
				float a = phase + (lifespan - left) * 7;
				x = cx + (float)Math.cos(a) * 4;
				y = cy + (float)Math.sin(a) * 2;
			}
			if (kind == Kind.CORRUPT) size(full + (1 - p) * 1.5f);
			else if (kind == Kind.FIRE) size(full * p);
			am = Math.min(1f, p * 2);
		}
	}
}
