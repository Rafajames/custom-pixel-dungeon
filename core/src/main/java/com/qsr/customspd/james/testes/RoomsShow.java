package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.Wandmaker;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.RegularLevel;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.rooms.Room;
import com.qsr.customspd.levels.rooms.special.MassGraveRoom;
import com.qsr.customspd.levels.rooms.special.RotGardenRoom;
import com.qsr.customspd.levels.rooms.standard.EmptyRoom;
import com.qsr.customspd.levels.rooms.standard.StandardRoom;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.TreeMap;

/**
 * Salas do Shattered 4.0 (itens 43 a 46): a vitrine "salas" monta centenas de andares, confere se dá para ir da entrada à
 * saída, se ninguém nasce dentro de parede ou enfeite, conta quantas vezes cada sala saiu e fotografa uma de cada.
 */
public class RoomsShow {

	public static final boolean ON = "salas".equals(System.getenv("JAMES_VITRINE"));
	private static final int SEEDS = System.getenv("SALAS") == null ? 20 : Integer.parseInt(System.getenv("SALAS"));

	private static final ArrayList<Level> ready = new ArrayList<>();
	private static final ArrayList<Integer> depths = new ArrayList<>();
	private static final ArrayList<Room> rooms = new ArrayList<>();
	/** EM_PE=1: fotos na forma do celular */
	static final boolean TALL = System.getenv("EM_PE") != null;
	private static int step = 0, photo = 0;
	private static boolean asked, done;

	public static boolean busy() {
		return ON && step > 0;
	}

	private static void build() {
		TreeMap<String, Integer> count = new TreeMap<>();
		StringBuilder bad = new StringBuilder();
		int floors = 0, fails = 0;
		for (int depth = 1; depth <= 24; depth++) {
			if (depth % 5 == 0) continue;
			for (int f = 0; f < SEEDS; f++) {
				Dungeon.levelName = String.valueOf(depth);
				Dungeon.depth = depth;
				Dungeon.seed = 5000 + f;
				if (depth < 10) Wandmaker.Quest.reset();
				String err;
				try {
					Level level = Dungeon.newLevel();
					if (!(level instanceof RegularLevel)) continue;
					floors++;
					err = problem(level);
					for (Room r : ((RegularLevel) level).rooms()) {
						if (!(r instanceof StandardRoom) && !(r instanceof MassGraveRoom) && !(r instanceof RotGardenRoom)) continue;
						String name = r.getClass().getSimpleName();
						Integer n = count.get(name);
						count.put(name, n == null ? 1 : n + 1);
						if (r instanceof EmptyRoom) err += " empty room";
						if (n == null) {
							ready.add(level);
							depths.add(depth);
							rooms.add(r);
						}
					}
				} catch (Throwable e) {
					StringBuilder at = new StringBuilder(" " + e);
					for (int i = 0; i < 6 && i < e.getStackTrace().length; i++) at.append(" < ").append(e.getStackTrace()[i]);
					err = at.toString();
				}
				if (!err.isEmpty()) {
					fails++;
					if (bad.length() < 3000) bad.append("\n  ").append(depth).append("/").append(f).append(":").append(err);
				}
			}
		}
		AutoTest.log((fails == 0 ? "OK" : "FALHA") + " shattered salas: " + floors + " floors, bad=" + fails + bad);
		AutoTest.log("salas " + count.size() + " " + count);
	}

	static String problem(Level level) {
		String err = "";
		boolean[] seen = new boolean[level.length()];
		ArrayDeque<Integer> todo = new ArrayDeque<>();
		todo.add(level.entrance());
		seen[level.entrance()] = true;
		while (!todo.isEmpty()) {
			int c = todo.poll();
			for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) {
				int n = c + dx + dy * level.width();
				if (n < 0 || n >= level.length() || seen[n] || !level.insideMap(n)) continue;
				boolean secret = level.map[n] == Terrain.SECRET_DOOR;
				if (!level.passable[n] && !level.avoid[n] && !secret) continue;
				if (level.pit[n]) continue;
				seen[n] = true;
				todo.add(n);
			}
		}
		if (!seen[level.exit()]) err += " no way to exit";
		for (Mob m : level.mobs) {
			int t = level.map[m.pos];
			if (level.solid[m.pos] && !level.openSpace[m.pos] && t != Terrain.DOOR && t != Terrain.OPEN_DOOR) {
				err += " " + m.getClass().getSimpleName() + " on solid " + t + " in " + where(level, m.pos);
			}
		}
		for (Heap h : level.heaps.valueList()) {
			if (level.solid[h.pos] && level.map[h.pos] != Terrain.BOOKSHELF) err += " item on solid " + level.map[h.pos] + " in " + where(level, h.pos);
			else if (!seen[h.pos] && h.type == Heap.Type.HEAP && standard(level, h.pos)) err += " item out of reach in " + where(level, h.pos);
		}
		return err;
	}

	private static boolean standard(Level level, int pos) {
		return ((RegularLevel) level).room(pos) instanceof StandardRoom;
	}

	private static String where(Level level, int pos) {
		Room r = ((RegularLevel) level).room(pos);
		return r == null ? "?" : r.getClass().getSimpleName();
	}

	public static void frame(String dir) {
		try {
			if (done) return;
			if (step == 0) {
				if (TALL) Gdx.graphics.setWindowedMode(432, 768);
				step = 1;
				away();
				return;
			}
			if (!(Game.scene() instanceof GameScene)) {
				if (asked) return;
				if (ready.isEmpty()) build();
				Level next = ready.get(photo);
				Dungeon.depth = depths.get(photo);
				Dungeon.levelName = String.valueOf(Dungeon.depth);
				Dungeon.switchLevel(next, next.entrance());
				ShatteredPixelDungeon.switchNoFade(GameScene.class);
				asked = true;
				step = 1;
				return;
			}
			if (!asked) return;
			if (++step < 5) return;
			Level level = Dungeon.level;
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
			Room room = rooms.get(photo);
			Arrays.fill(level.visited, true);
			Arrays.fill(level.heroFOV, true);
			GameScene.updateFog();
			Camera.main.zoom(TALL ? 2 : 3);
			Camera.main.snapTo((room.left + room.right + 1) / 2f * DungeonTilemap.SIZE, (room.top + room.bottom + 1) / 2f * DungeonTilemap.SIZE);
			if (step < 16) return;
			Pixmap p = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
			PixmapIO.writePNG(Gdx.files.absolute(dir + "/sala_" + (photo < 10 ? "0" : "") + photo + "_" + depths.get(photo) + "_" + room.getClass().getSimpleName() + ".png"), p, -1, true);
			p.dispose();
			if (++photo < ready.size()) away();
			else finish();
		} catch (Throwable e) {
			AutoTest.log("FALHA shattered salas: " + e + " " + e.getStackTrace()[0]);
			finish();
		}
	}

	private static void away() {
		asked = false;
		ShatteredPixelDungeon.switchNoFade(com.qsr.customspd.scenes.AboutScene.class);
	}

	private static void finish() {
		done = true;
		AutoTest.finish();
	}
}
