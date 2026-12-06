package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.levels.RegularLevel;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.rooms.Room;
import com.qsr.customspd.levels.rooms.secret.SecretRoom;
import com.qsr.customspd.levels.rooms.special.ShopRoom;

/** Paredes que a Varinha de Desintegração forte pode abrir. Só paredes comuns. */
public class Breach {

	/** quantas paredes cada disparo abre: +7 uma, +10 duas */
	public static int walls(int level) {
		return level >= 10 ? 2 : level >= 7 ? 1 : 0;
	}

	public static boolean canBreak(int cell) {
		if (!(Dungeon.level instanceof RegularLevel) || Dungeon.bossLevel()) return false;
		if ("Town".equals(Dungeon.levelName)) return false;
		int t = Dungeon.level.map[cell];
		if (t != Terrain.WALL && t != Terrain.WALL_DECO) return false;
		int w = Dungeon.level.width(), x = cell % w, y = cell / w;
		//nunca a borda do mapa
		if (x <= 1 || y <= 1 || x >= w - 2 || y >= Dungeon.level.height() - 2) return false;
		for (Room r : ((RegularLevel) Dungeon.level).rooms()) {
			if (x < r.left || x > r.right || y < r.top || y > r.bottom) continue;
			if (r instanceof ShopRoom || r instanceof SecretRoom) return false;
			for (Room.Door d : r.connected.values()) {
				if (d != null && (d.type == Room.Door.Type.LOCKED || d.type == Room.Door.Type.CRYSTAL)) return false;
			}
		}
		return true;
	}

	public static void open(int cell) {
		com.qsr.customspd.levels.Level.set(cell, Terrain.EMPTY);
		com.qsr.customspd.scenes.GameScene.updateMap(cell);
		Fx.burst(cell, 0xC880FF, 14);
	}
}
