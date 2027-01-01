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

package com.qsr.customspd.levels.rooms.standard.entrance;

import com.qsr.customspd.levels.rooms.standard.EntranceRoom;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.painters.Painter;
import com.qsr.customspd.levels.rooms.standard.HallwayRoom;
import com.watabou.utils.Point;

public class HallwayEntranceRoom extends HallwayRoom {

	@Override
	public boolean isEntrance() {
		return true;
	}

	@Override
	public void paint(Level level) {
		super.paint(level);

		int entrance = -1;
		for ( Point p : getPoints()){
			if (level.map[level.pointToCell(p)] == Terrain.ENTRANCE_SP){
				entrance = level.pointToCell(p);
				break;
			}
		}
		EntranceRoom.addTransition(level, entrance);

	}
}
