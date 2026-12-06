package com.qsr.customspd.james;

import com.qsr.customspd.actors.Char;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/** Animações novas feitas só com partículas. São apenas visuais. */
public class Fx {

	private static class Dot extends PixelParticle {
		float full;
		@Override
		public void update() {
			super.update();
			if (!alive) {
				if (parent != null) parent.erase(this);
				return;
			}
			float p = left / lifespan;
			size(full * (0.3f + 0.7f * p));
			alpha(Math.min(1f, p * 2f));
		}
	}

	private static void dot(float x, float y, float vx, float vy, int color, float size, float life){
		Dot d = new Dot();
		d.reset(x, y, color, size, life);
		d.full = size;
		d.speed.set(vx, vy);
		GameScene.effect(d);
	}

	private static PointF at(int cell){
		return DungeonTilemap.tileCenterToWorld(cell);
	}

	/** explosão de faíscas */
	public static void burst(int cell, int color, int amount){
		PointF c = at(cell);
		for (int i = 0; i < amount; i++){
			float a = Random.Float(6.283f), s = Random.Float(20, 60);
			dot(c.x, c.y, (float)Math.cos(a)*s, (float)Math.sin(a)*s, color, Random.Float(1, 3), Random.Float(0.2f, 0.45f));
		}
	}

	/** onda de choque circular; radius em casas */
	public static void ring(int cell, int color, float radius){
		PointF c = at(cell);
		float life = 0.4f, speed = radius * DungeonTilemap.SIZE / life;
		for (int i = 0; i < 40; i++){
			float a = i * 6.283f / 40;
			dot(c.x, c.y, (float)Math.cos(a)*speed, (float)Math.sin(a)*speed, color, 2.5f, life);
		}
	}

	/** corte em forma de meia-lua */
	public static void slash(int cell, int color){
		PointF c = at(cell);
		float start = Random.Float(6.283f);
		for (int i = 0; i < 18; i++){
			float a = start + i * 0.13f;
			float x = (float)Math.cos(a), y = (float)Math.sin(a);
			dot(c.x + x*7, c.y + y*7, x*14, y*14, color, 1 + 2.5f*(float)Math.sin(i * 3.14f / 17), 0.22f);
		}
	}

	/** meteoro caindo na casa */
	public static void meteor(int cell){
		PointF c = at(cell);
		float life = 0.35f;
		for (int i = 0; i < 14; i++){
			float h = 70 + i*3;
			dot(c.x + h*0.4f, c.y - h, -h*0.4f/life, h/life, i < 5 ? 0xFFEE88 : 0xFF6622, 6 - i*0.3f, life);
		}
	}

	/** partículas sendo sugadas para o centro */
	public static void vortex(int cell, int color, float radius){
		PointF c = at(cell);
		float life = 0.6f;
		for (int i = 0; i < 70; i++){
			float a = Random.Float(6.283f), r = Random.Float(0.5f, 1f) * radius * DungeonTilemap.SIZE;
			float x = (float)Math.cos(a)*r, y = (float)Math.sin(a)*r;
			dot(c.x + x, c.y + y, (-x - y*0.6f)/life, (-y + x*0.6f)/life, color, Random.Float(1.5f, 3), life);
		}
	}

	/** impacto de golpe do herói */
	public static void impact(Char enemy, int damage){
		if (!Cheats.impact() || enemy.sprite == null) return;
		boolean heavy = !enemy.isAlive() || damage >= enemy.HT / 3;
		slash(enemy.pos, 0xFFFFFF);
		burst(enemy.pos, heavy ? 0xFFCC33 : 0xFF5544, heavy ? 18 : 8);
		if (heavy) ring(enemy.pos, 0xFFDD88, 1f);
		Camera.main.shake(heavy ? 3f : 1f, heavy ? 0.2f : 0.1f);
	}

	/** faíscas amarelas e brancas num ponto (raio) */
	public static void sparks(PointF c, int amount){
		for (int i = 0; i < amount; i++){
			float a = Random.Float(6.283f), s = Random.Float(15, 45);
			dot(c.x, c.y, (float)Math.cos(a)*s, (float)Math.sin(a)*s, Random.Int(2) == 0 ? 0xFFE94D : 0xFFFFFF, Random.Float(1, 2), Random.Float(0.15f, 0.35f));
		}
	}

	private static final int[] FIRE = {0xFFF3A0, 0xFFB02E, 0xFFB02E, 0xE8501A, 0xE8501A, 0x7A1D12};

	/** explosão da bola de fogo: clarão, chamas e brasas */
	public static void fireBlast(int cell, int power){
		PointF c = at(cell);
		dot(c.x, c.y, 0, 0, 0xFFF3A0, 10 + 3*power, 0.15f);
		for (int i = 0; i < 12 + 8*power; i++){
			float a = Random.Float(6.283f), s = Random.Float(20, 50 + 10*power);
			dot(c.x, c.y, (float)Math.cos(a)*s, (float)Math.sin(a)*s, FIRE[Random.Int(FIRE.length)], Random.Float(2, 4), Random.Float(0.25f, 0.5f));
		}
	}

	/** rastro da bola de fogo: chamas que encolhem e um pouco de fumaça */
	public static void fireTrail(PointF c, int power){
		for (int i = 0; i < 1 + power; i++){
			dot(c.x + Random.Float(-2, 2), c.y + Random.Float(-2, 2), Random.Float(-6, 6), Random.Float(-14, -2),
					FIRE[Random.Int(FIRE.length)], Random.Float(2, 3 + power), Random.Float(0.3f, 0.6f));
		}
		if (Random.Int(3) == 0) dot(c.x, c.y, Random.Float(-4, 4), -10, 0x4A3A3A, 2.5f, 0.6f);
	}

	/** rastro do cristal de gelo */
	public static void frostTrail(PointF c){
		dot(c.x + Random.Float(-2, 2), c.y + Random.Float(-2, 2), Random.Float(-4, 4), Random.Float(-4, 4),
				Random.Int(2) == 0 ? 0x9FDCFF : 0xE6F8FF, Random.Float(1, 2), 0.35f);
	}

	/** cristais de gelo que brotam do chão; delay em segundos para crescer depois do alvo */
	public static void iceSpikes(int cell, float delay){
		PointF c = DungeonTilemap.tileToWorld(cell);
		int[][] spikes = {{3, 9}, {7, 13}, {11, 10}, {14, 7}};
		for (int[] sp : spikes){
			if (com.qsr.customspd.Dungeon.hero == null || com.qsr.customspd.Dungeon.hero.sprite == null
					|| com.qsr.customspd.Dungeon.hero.sprite.parent == null) return;
			com.qsr.customspd.Dungeon.hero.sprite.parent.addToFront(
					new Spike(c.x + sp[0], c.y + 15, sp[1] + Random.Int(-1, 2), delay + Random.Float(0.08f)));
		}
	}

	/** estilhaços de gelo caindo */
	public static void iceShatter(int cell){
		PointF c = at(cell);
		int[] cols = {0xFFFFFF, 0xE6F8FF, 0x9FDCFF, 0x5AA9E6};
		for (int i = 0; i < 14; i++){
			float a = -Random.Float(3.14f), s = Random.Float(15, 45);
			Dot d = new Dot();
			d.reset(c.x + Random.Float(-6, 6), c.y + Random.Float(-6, 4), cols[i % 4], 2, Random.Float(0.4f, 0.7f));
			d.full = 2;
			d.speed.set((float)Math.cos(a)*s, (float)Math.sin(a)*s);
			d.acc.set(0, 120);
			GameScene.effect(d);
		}
	}

	private static class Spike extends com.watabou.noosa.Group {
		private final com.watabou.noosa.ColorBlock body, tip;
		private final float bx, by, h;
		private float t, delay;
		private boolean shattered;
		private static final float GROW = 0.15f, HOLD = 0.5f, FADE = 0.25f;

		Spike(float x, float y, float h, float delay){
			bx = x; by = y; this.h = h; this.delay = delay;
			body = new com.watabou.noosa.ColorBlock(2, 1, Random.Int(2) == 0 ? 0xFF5AA9E6 : 0xFF9FDCFF);
			tip = new com.watabou.noosa.ColorBlock(1, 2, 0xFFFFFFFF);
			add(body); add(tip);
			body.visible = tip.visible = false;
		}

		@Override
		public void update(){
			super.update();
			float e = com.watabou.noosa.Game.elapsed;
			if (delay > 0){ delay -= e; return; }
			t += e;
			float g = Math.min(1f, t / GROW);
			float cur = Math.max(1, h * g);
			body.visible = tip.visible = true;
			body.size(2, cur);
			body.x = bx - 1; body.y = by - cur;
			tip.x = bx - 0.5f; tip.y = by - cur - 1;
			if (!shattered && t >= GROW + HOLD) {
				shattered = true;
				for (int i = 0; i < 3; i++) {
					Dot d = new Dot();
					d.reset(bx, by - h * Random.Float(), Random.Int(2) == 0 ? 0xFFFFFF : 0x9FDCFF, 2, Random.Float(0.3f, 0.5f));
					d.full = 2;
					d.speed.set(Random.Float(-20, 20), Random.Float(-30, -5));
					d.acc.set(0, 120);
					GameScene.effect(d);
				}
			}
			float a = t < GROW + HOLD ? 1f : 1f - (t - GROW - HOLD) / FADE;
			body.alpha(Math.max(0, a)); tip.alpha(Math.max(0, a));
			if (t > GROW + HOLD + FADE) killAndErase();
		}
	}
}
