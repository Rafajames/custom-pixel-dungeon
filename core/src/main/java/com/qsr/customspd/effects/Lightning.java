/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2023 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.qsr.customspd.effects;

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.Arrays;
import java.util.List;

public class Lightning extends Group {

	private static final float DURATION = 0.3f;
	
	private float life;

	private List<Arc> arcs;
	
	private Callback callback;

	public Lightning(int from, int to, Callback callback){
		this(Arrays.asList(new Arc(from, to)), callback);
	}

	public Lightning(PointF from, int to, Callback callback){
		this(Arrays.asList(new Arc(from, to)), callback);
	}

	public Lightning(int from, PointF to, Callback callback){
		this(Arrays.asList(new Arc(from, to)), callback);
	}

	public Lightning(PointF from, PointF to, Callback callback){
		this(Arrays.asList(new Arc(from, to)), callback);
	}
	
	public Lightning( List<Arc> arcs, Callback callback ) {
		
		super();

		this.arcs = arcs;
		for (Arc arc : this.arcs)
			add(arc);

		this.callback = callback;
		
		life = DURATION;
		//raio forte: leve clarão na tela e tremor
		if (nextPower >= 2) {
			com.qsr.customspd.scenes.GameScene.flash(0x222244, true);
			com.watabou.noosa.Camera.main.shake(1.5f, 0.15f);
		}
		nextPower = 0;
	}
	
	private static final double A = 180 / Math.PI;
	
	@Override
	public void update() {
		if ((life -= Game.elapsed) < 0) {
			
			killAndErase();
			if (callback != null) {
				callback.call();
			}
			
		} else {
			
			float alpha = life / DURATION;
			
			for (Arc arc : arcs) {
				arc.alpha(alpha);
			}

			super.update();
		}
	}
	
	@Override
	public void draw() {
		Blending.setLightMode();
		super.draw();
		Blending.setNormalMode();
	}

	/** força do próximo raio criado: 0 fraco (como o original), 1 médio, 2 forte */
	public static int nextPower = 0;

	/** força pelo nível do item: +0 a +2 fraco, +3 a +6 médio, +7 ou mais forte */
	public static int powerFor(int level){
		return level >= 7 ? 2 : level >= 3 ? 1 : 0;
	}

	//A lightning object is meant to be loaded up with arcs.
	//these act as a means of easily expressing lighting between two points.
	//o raio é uma linha contínua em vários trechos; nos níveis maiores ganha brilho amarelo e faíscas
	public static class Arc extends Group {

		private Image[] core, glow;
		private final int power;

		//starting and ending x/y values
		private PointF start, end;

		public Arc(int from, int to){
			this( DungeonTilemap.tileCenterToWorld(from),
					DungeonTilemap.tileCenterToWorld(to));
		}

		public Arc(PointF from, int to){
			this( from, DungeonTilemap.tileCenterToWorld(to));
		}

		public Arc(int from, PointF to){
			this( DungeonTilemap.tileCenterToWorld(from), to);
		}

		public Arc(PointF from, PointF to){
			start = from;
			end = to;
			power = nextPower;

			int parts = power == 0 ? 2 : power == 1 ? 4 : 6;
			if (power > 0) {
				glow = new Image[parts];
				for (int i = 0; i < parts; i++) {
					glow[i] = new Image(Asset.getAssetFilePath(GeneralAsset.LIGHTNING));
					glow[i].origin.set(0, glow[i].height() / 2);
					glow[i].scale.y = power == 1 ? 2f : 3f;
					glow[i].hardlight(0xFFE94D);
					add(glow[i]);
				}
			}
			core = new Image[parts];
			for (int i = 0; i < parts; i++) {
				core[i] = new Image(Asset.getAssetFilePath(GeneralAsset.LIGHTNING));
				core[i].origin.set(0, core[i].height() / 2);
				add(core[i]);
			}

			update();

			if (power > 0) {
				com.qsr.customspd.james.Fx.sparks(end, power == 1 ? 8 : 16);
				for (int i = 1; i < parts; i++) {
					com.qsr.customspd.james.Fx.sparks(new PointF(
							start.x + (end.x - start.x) * i / parts,
							start.y + (end.y - start.y) * i / parts), power);
				}
			}
		}

		public PointF from() { return start; }
		public PointF to() { return end; }

		public void alpha(float alpha) {
			for (Image i : core) i.am = alpha;
			if (glow != null) for (Image i : glow) i.am = alpha * 0.6f;
		}

		@Override
		public void update() {
			int parts = core.length;
			float jitter = power == 0 ? 4 : 5;
			float px = start.x, py = start.y;
			for (int i = 0; i < parts; i++) {
				float nx, ny;
				if (i == parts - 1) {
					nx = end.x; ny = end.y;
				} else {
					nx = start.x + (end.x - start.x) * (i + 1) / parts + Random.Float(-jitter, jitter);
					ny = start.y + (end.y - start.y) * (i + 1) / parts + Random.Float(-jitter, jitter);
				}
				place(core[i], px, py, nx, ny);
				if (glow != null) place(glow[i], px, py, nx, ny);
				px = nx; py = ny;
			}
		}

		private static void place(Image img, float x1, float y1, float x2, float y2) {
			float dx = x2 - x1, dy = y2 - y1;
			img.angle = (float)(Math.atan2(dy, dx) * A);
			img.scale.x = (float)Math.sqrt(dx * dx + dy * dy) / img.width;
			img.x = x1 - img.origin.x;
			img.y = y1 - img.origin.y;
		}
	}
}
