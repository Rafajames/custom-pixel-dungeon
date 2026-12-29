package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.nio.ByteOrder;
import java.util.ArrayList;

/**
 * Chuva de Meteoros na tela (vídeo do James, 28/12): uma mira e um meteoro para cada inimigo da área, um depois
 * do outro, e o maior por último no centro. O golpe (`hit`) vem com o maior. O desenho é do StormArt.
 */
public class MeteorStorm extends Image {

	private static final float STEP = 1 / 30f;
	/** tempo entre um meteoro e o outro, e o máximo que os menores podem levar juntos */
	private static final float GAP = 0.42f, MOST = 1.7f;
	private static final int FEW = 3, MARGIN = 72;

	private final StormArt art;
	private final StormArt.Hit[] hits;
	private final int[] cells;
	private final Layer ground, front;
	private final Callback hit;
	private float clock = 0, time = 0;
	private int next = 0;

	/** uma das duas camadas do desenho */
	private static class Layer extends Image {
		private final Pixmap map;
		private final int[] px;
		private boolean freed = false;

		Layer(int w, int h, int[] px, float x, float y) {
			super();
			this.px = px;
			map = new Pixmap(w, h, Pixmap.Format.RGBA8888);
			texture(new SmartTexture(map));
			this.x = x;
			this.y = y;
		}

		void show() {
			map.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(px);
			texture.bitmap(map);
		}

		@Override
		public void destroy() {
			super.destroy();
			if (freed) return;
			freed = true;
			texture.delete();
		}
	}

	/** solta a chuva; devolve quantos segundos faltam para o último impacto */
	public static float cast(int center, int radius, boolean fromRight, Callback hit) {
		ArrayList<Integer> spots = new ArrayList<>(), free = new ArrayList<>();
		for (int c : StaffSpecial.area(center, radius)) {
			if (c == center) continue;
			Char ch = Actor.findChar(c);
			if (ch != null && ch != Dungeon.hero && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY) spots.add(c);
			else if (ch == null && !Dungeon.level.solid[c]
					&& Dungeon.level.trueDistance(center, c) >= 1.5f && Dungeon.level.trueDistance(center, c) <= 3f) free.add(c);
		}
		Random.shuffle(spots);
		Random.shuffle(free);
		while (spots.size() < FEW && !free.isEmpty()) spots.add(free.remove(0));
		spots.add(center);
		MeteorStorm s = new MeteorStorm(spots, radius, fromRight, hit);
		GameScene.floorEffect(s.ground);
		GameScene.effect(s.front);
		GameScene.effect(s);
		return s.hits[s.hits.length - 1].at;
	}

	private MeteorStorm(ArrayList<Integer> spots, int radius, boolean fromRight, Callback hit) {
		super();
		this.hit = hit;
		int n = spots.size();
		cells = new int[n];
		PointF[] at = new PointF[n];
		float x0 = Float.MAX_VALUE, y0 = x0, x1 = -x0, y1 = -x0;
		for (int i = 0; i < n; i++) {
			cells[i] = spots.get(i);
			at[i] = DungeonTilemap.raisedTileCenterToWorld(cells[i]);
			x0 = Math.min(x0, at[i].x);
			y0 = Math.min(y0, at[i].y);
			x1 = Math.max(x1, at[i].x);
			y1 = Math.max(y1, at[i].y);
		}
		float wave = (radius + 0.5f) * DungeonTilemap.SIZE;
		//cabe a onda do último e a queda (que vem do alto)
		PointF c = at[n - 1];
		int left = (int) Math.floor(Math.min(x0 - MARGIN, c.x - wave)), top = (int) Math.floor(y0) - 110;
		int w = (int) Math.ceil(Math.max(x1 + MARGIN, c.x + wave)) - left, h = (int) Math.ceil(Math.max(y1 + 40, c.y + wave * 0.7f + 6)) - top;
		float gap = Math.min(GAP, MOST / n);
		hits = new StormArt.Hit[n];
		for (int i = 0; i < n; i++) {
			boolean last = i == n - 1;
			float when = StormArt.AIM + i * gap + (last ? 0.12f : 0);
			hits[i] = new StormArt.Hit(at[i].x - left, at[i].y - top, last ? 1.9f : 1f, when, last ? wave : 19, Random.Int(10000));
		}
		art = new StormArt(w, h, hits, fromRight);
		ground = new Layer(w, h, art.ground, left, top);
		front = new Layer(w, h, art.front, left, top);
		visible = false;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		clock = Math.min(clock + Game.elapsed, 0.2f);
		boolean changed = false;
		while (clock >= STEP - 0.0001f) {
			clock -= STEP;
			art.step(STEP);
			changed = true;
		}
		if (changed) {
			art.paint();
			ground.show();
			front.show();
		}
		while (next < hits.length && time >= hits[next].at) {
			boolean last = next == hits.length - 1;
			Char ch = Actor.findChar(cells[next]);
			if (ch != null && ch != Dungeon.hero && ch.sprite != null) ch.sprite.flash();
			Camera.main.shake(last ? 4f : 1.5f, last ? 0.35f : 0.15f);
			if (!last) Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.5f, 1.2f);
			next++;
			if (last && hit != null) hit.call();
		}
		if (art.done()) {
			ground.killAndErase();
			front.killAndErase();
			ground.destroy();
			front.destroy();
			killAndErase();
			destroy();
		}
	}
}
