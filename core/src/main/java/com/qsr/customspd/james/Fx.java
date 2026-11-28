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
}
