/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.qsr.customspd.levels.rooms.quest;

import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.mobs.FungalCore;
import com.qsr.customspd.levels.FungiMiningLevel;
import com.qsr.customspd.actors.mobs.GnollGeomancer;
import com.watabou.utils.Rect;
import com.qsr.customspd.actors.mobs.CrystalSpire;
import com.qsr.customspd.levels.GnollMiningLevel;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.painters.Painter;
import com.qsr.customspd.levels.rooms.standard.CaveRoom;
import com.watabou.utils.Point;

public class MineGiantRoom extends CaveRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 0, 1};
	}

	@Override
	protected float fill() {
		return 0.70f;
	}

	@Override
	public int mobSpawnWeight() {
		//This room contains the boss
		// so don't amp up regular enemy spawns too
		return 1;
	}

	@Override
	public void paint(Level level) {
		super.paint(level);

		if (level instanceof GnollMiningLevel) {
			paintGnoll(level);
			return;
		}
		if (level instanceof FungiMiningLevel) {
			paintFungi(level);
			return;
		}

		Painter.fillEllipse(level, this, 3, Terrain.EMPTY);

		for (int i = 0; i < width()*height()/2; i ++){
			Point r = random(1);
			if (level.map[level.pointToCell(r)] != Terrain.WALL) {
				Painter.set(level, r, Terrain.MINE_CRYSTAL);
			}
		}

		Point p = center();
		CrystalSpire m = new CrystalSpire();
		m.pos = level.pointToCell(p);
		level.mobs.add(m);
		Painter.set(level, p, Terrain.EMPTY);
	}

	/** o cogumelo gigante no meio, em anéis de mato alto e baixo */
	private void paintFungi(Level level) {
		Painter.fillEllipse(level, this, 2, Terrain.HIGH_GRASS);
		Painter.fillEllipse(level, this, 3, Terrain.GRASS);
		Painter.fillEllipse(level, this, 4, Terrain.HIGH_GRASS);
		Painter.fillEllipse(level, this, 5, Terrain.GRASS);

		FungalCore m = new FungalCore();
		m.pos = level.pointToCell(center());
		level.mobs.add(m);
		Painter.set(level, center(), Terrain.GRASS);
	}

	/** o Geomante dorme no meio, cercado de pedras */
	private void paintGnoll(Level level) {
		Painter.fillEllipse(level, this, 3, Terrain.EMPTY);
		GnollMiningLevel.boulders(level, this, 0.5f, 3.1f, 3, -1);

		Point center = center();
		Rect centerArea = new Rect(center.x-2, center.y-2, center.x+3, center.y+3);
		Painter.fillEllipse(level, centerArea, 0, Terrain.MINE_BOULDER);
		Painter.fill(level, centerArea, 2, Terrain.EMPTY_DECO);

		GnollGeomancer g = new GnollGeomancer();
		g.pos = level.pointToCell(center);
		Buff.affect(g, GnollGeomancer.RockArmor.class).setShield(50);
		level.mobs.add(g);
	}
}
