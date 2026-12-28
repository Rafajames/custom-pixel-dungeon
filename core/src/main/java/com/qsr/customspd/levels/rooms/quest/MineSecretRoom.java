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

import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.quest.DarkGold;
import com.qsr.customspd.levels.FungiMiningLevel;
import com.qsr.customspd.levels.GnollMiningLevel;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.painters.Painter;
import com.qsr.customspd.levels.rooms.secret.SecretRoom;
import com.watabou.utils.Random;

public class MineSecretRoom extends SecretRoom {

	@Override
	public int maxWidth() { return 7; }

	@Override
	public int maxHeight() { return 7; }

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );

		entrance().set( Door.Type.HIDDEN );

		if (level instanceof GnollMiningLevel) {
			//o ouro já vem minerado, dentro de um baú
			Painter.fill(level, this, 1, Terrain.EMPTY_SP);
			level.drop(new DarkGold().quantity(Random.NormalIntRange(4, 5)), level.pointToCell(center())).type = Heap.Type.CHEST;
			return;
		}

		Painter.fill(level, this, 1, level instanceof FungiMiningLevel ? Terrain.HIGH_GRASS : Terrain.MINE_CRYSTAL);

		int goldAmount = Random.NormalIntRange(4, 5);

		for (int i = 0; i < goldAmount; i++){
			int cell;
			do {
				cell = level.pointToCell(random(1));
			} while (level.map[cell] == Terrain.WALL_DECO);
			Painter.set(level, random(1), Terrain.WALL_DECO);
		}
	}
}
