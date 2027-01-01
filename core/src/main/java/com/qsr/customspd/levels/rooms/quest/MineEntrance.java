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

import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.levels.FungiMiningLevel;
import com.qsr.customspd.levels.GnollMiningLevel;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.levels.painters.Painter;
import com.qsr.customspd.levels.rooms.standard.CaveRoom;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;

public class MineEntrance extends CaveRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{1, 0, 0};
	}

	@Override
	public int minWidth() {
		return Math.max(super.minWidth(), 7);
	}

	@Override
	public int minHeight() {
		return Math.max(super.minHeight(), 7);
	}

	@Override
	public void paint(Level level) {
		super.paint(level);

		int entrance;
		boolean valid;
		do {
			valid = false;
			entrance = level.pointToCell(random(3));
			for (int i : PathFinder.NEIGHBOURS9){
				if (level.map[entrance+i] != Terrain.WALL){
					valid = true;
				}
			}
			if (height() == 7 && width() == 7){
				valid = true;
			}
		} while (level.findMob(entrance) != null || !valid);
		Painter.set( level, entrance, Terrain.ENTRANCE_SP );

		for (int i : PathFinder.NEIGHBOURS8){
			Painter.set( level, entrance+i, Terrain.EMPTY_SP );
		}

		QuestExit vis = new QuestExit();
		Point e = level.cellToPoint(entrance);
		vis.pos(e.x - 1, e.y - 1);
		level.customTiles.add(vis);

		level.transitions.add(new LevelTransition(level,
				entrance,
				LevelTransition.Type.REGULAR_ENTRANCE,
				0));

		if (level instanceof GnollMiningLevel) {
			GnollMiningLevel.boulders(level, this, 0.5f, 5f, 3, entrance);
			return;
		}
		//na dos fungos o mato já toma conta (FungiMiningLevel.painter)
		if (level instanceof FungiMiningLevel) return;

		for (int i = 0; i < width()*height()/2; i ++){
			Point r = random(1);
			if (level.distance(level.pointToCell(r), entrance) > 1
				&& level.map[level.pointToCell(r)] != Terrain.WALL) {
				Painter.set(level, r, Terrain.MINE_CRYSTAL);
			}
		}
	}

	public static class QuestExit extends CustomTilemap {

		{
			texture = Asset.getAssetFilePath(GeneralAsset.CAVES_QUEST);

			tileW = tileH = 3;
		}

		final int TEX_WIDTH = 64;

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(mapSimpleImage(0, 1, TEX_WIDTH), 3);
			return v;
		}

		@Override
		public String name(int tileX, int tileY) {
			if (tileX == 1 && tileY == 1){
				return Messages.get(this, "name");
			}
			return super.name(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			if (tileX == 1 && tileY == 1){
				return Messages.get(this, "desc");
			}
			return super.desc(tileX, tileY);
		}

		@Override
		public Image image(int tileX, int tileY) {
			if (tileX == 1 && tileY == 1){
				return super.image(tileX, tileY);
			}
			return null;
		}
	}

	@Override
	public boolean isEntrance() {
		return true;
	}
}
