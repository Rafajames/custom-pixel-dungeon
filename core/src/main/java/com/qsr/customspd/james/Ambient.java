package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.blobs.Blob;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Random;

/** Clima dos andares com perigo: neve, brasas, névoa ou poeira em volta do que aparece na tela. */
public class Ambient extends Gizmo {

	private float timer, check;
	private int type = -1; //0 neve, 1 brasas, 2 névoa, 3 poeira

	private int detect() {
		if (Dungeon.level == null) return -1;
		for (Blob b : Hit.copy(Dungeon.level.blobs.values())) {
			if (b.volume <= 0) continue;
			if (b instanceof Hazards.Ice) return 0;
			if (b instanceof Hazards.FireVent) return 1;
			if (b instanceof Hazards.GasVent) return 2;
			if (b instanceof Hazards.CaveIn) return 3;
		}
		return -1;
	}

	private static void soft(float x, float y, float vx, float vy, int color, float size, float life) {
		Soft p = new Soft();
		p.reset(x, y, color, size, life);
		p.speed.set(vx, vy);
		p.peak = size > 6 ? 0.18f : 0.8f;
		com.qsr.customspd.scenes.GameScene.effect(p);
	}

	public static class Soft extends com.watabou.noosa.particles.PixelParticle {
		float peak;
		@Override
		public void update() {
			super.update();
			if (!alive) { if (parent != null) parent.erase(this); return; }
			float p = left / lifespan;
			am = peak * Math.min(1f, Math.min(p * 3, (1 - p) * 3));
		}
	}

	@Override
	public void update() {
		super.update();
		check -= Game.elapsed;
		if (check <= 0) { check = 3f; type = detect(); }
		if (type < 0) return;
		timer -= Game.elapsed;
		if (timer > 0) return;
		timer = type == 2 ? 0.35f : type == 3 ? 0.25f : 0.08f;
		Camera cam = Camera.main;
		float x = cam.scroll.x + Random.Float(cam.width / cam.zoom);
		float top = cam.scroll.y, h = cam.height / cam.zoom;
		switch (type) {
			case 0:
				soft(x, top + Random.Float(h * 0.2f), Random.Float(-6, 3), Random.Float(14, 22), 0xFFFFFF, Random.Float(1, 1.8f), Random.Float(3f, 5f));
				break;
			case 1:
				soft(x, top + h * Random.Float(0.6f, 1f), Random.Float(-4, 4), Random.Float(-18, -8),
						Random.Int(3) == 0 ? 0xFFF3A0 : (Random.Int(2) == 0 ? 0xFFB02E : 0xE8501A), Random.Float(1, 1.6f), Random.Float(2f, 3.5f));
				break;
			case 2:
				soft(cam.scroll.x - 8, top + Random.Float(h), Random.Float(6, 12), Random.Float(-1, 1),
						Random.Int(2) == 0 ? 0x6A8A50 : 0x8AAA70, Random.Float(8, 14), Random.Float(6f, 10f));
				break;
			case 3:
				soft(x, top, Random.Float(-1, 1), Random.Float(10, 18), Random.Int(2) == 0 ? 0x8A7A60 : 0x6A5A48, Random.Float(1, 1.5f), Random.Float(3f, 5f));
				break;
		}
	}
}
