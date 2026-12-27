package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.keys.CrystalKey;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.items.scrolls.Scroll;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.RegularLevel;
import com.qsr.customspd.levels.SewerLevel;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.rooms.Room;
import com.qsr.customspd.levels.rooms.special.CrystalAislesRoom;
import com.qsr.customspd.levels.rooms.special.CrystalChoiceRoom;
import com.qsr.customspd.levels.rooms.special.CrystalPathRoom;
import com.qsr.customspd.levels.rooms.special.CrystalVaultRoom;
import com.qsr.customspd.levels.rooms.special.PitRoom;
import com.qsr.customspd.levels.rooms.special.SpecialRoom;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.SparseArray;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

/**
 * Salas das portas de cristal (27/12): a de escolha (3 poções, 3 pergaminhos, 3 chaves) em todos os tamanhos e portas, e o
 * sorteio dos andares, que nunca junta duas salas que usam chave de cristal. Roda em todo teste. A vitrine "cristal" monta
 * andares de verdade com a sala, confere as chaves e fotografa quatro deles.
 */
public class CrystalRoomCheck {

	public static final boolean ON = "cristal".equals(System.getenv("JAMES_VITRINE"));

	/** andar vazio só para desenhar a sala; deixa ver o que ela mandou espalhar */
	private static class Blank extends SewerLevel {
		int crystalKeys() {
			int n = 0;
			for (Item i : itemsToSpawn) if (i instanceof CrystalKey) n++;
			return n;
		}
	}

	private static void log(boolean good, String what) {
		AutoTest.log((good ? "OK" : "FALHA") + " salas de cristal: " + what);
	}

	public static void check() {
		Bundle rooms = new Bundle();
		SpecialRoom.storeRoomsInBundle(rooms);
		float[] potions = Generator.Category.POTION.probs.clone(), scrolls = Generator.Category.SCROLL.probs.clone();
		int potionsDropped = Generator.Category.POTION.dropped, scrollsDropped = Generator.Category.SCROLL.dropped;
		String floor = Dungeon.levelName;
		try {
			Dungeon.levelName = "3"; //andar comum: o último não tem andar abaixo
			draw();
			shapes();
		} finally {
			Dungeon.levelName = floor;
			SpecialRoom.restoreRoomsFromBundle(rooms);
			Generator.Category.POTION.probs = potions;
			Generator.Category.SCROLL.probs = scrolls;
			Generator.Category.POTION.dropped = potionsDropped;
			Generator.Category.SCROLL.dropped = scrollsDropped;
		}
	}

	/** 5000 andares com 4 salas especiais cada um */
	private static void draw() {
		SpecialRoom.initForRun();
		int older = 0, newer = 0, together = 0, twoCrystal = 0;
		for (int f = 0; f < 5000; f++) {
			SpecialRoom.initForFloor();
			int a = 0, b = 0, crystal = 0;
			for (int i = 0; i < 4; i++) {
				SpecialRoom r = SpecialRoom.createRoom();
				if (r instanceof CrystalPathRoom) a++;
				if (r instanceof CrystalAislesRoom) b++;
				if (r instanceof CrystalPathRoom || r instanceof CrystalAislesRoom || r instanceof CrystalVaultRoom
						|| r instanceof CrystalChoiceRoom || r instanceof PitRoom) crystal++;
			}
			older += a;
			newer += b;
			if (a > 0 && b > 0) together++;
			if (crystal > 1) twoCrystal++;
		}
		log(older > 0 && newer > 0 && together == 0 && twoCrystal == 0, "5000 floors, older=" + older + " newer=" + newer
				+ " together=" + together + " two crystal=" + twoCrystal);
	}

	private static void shapes() {
		int made = 0;
		String bad = "";
		for (int w = 7; w <= 10; w++) for (int h = 7; h <= 10; h++) {
			CrystalAislesRoom probe = room(w, h);
			for (int x = probe.left; x <= probe.right; x++) for (int y = probe.top; y <= probe.bottom; y++) {
				Point p = new Point(x, y);
				if (!probe.canConnect(p)) continue;
				for (int again = 0; again < 4; again++) {
					String err = paint(w, h, p);
					made++;
					if (!err.isEmpty() && bad.length() < 400) bad += " " + w + "x" + h + "@" + x + "," + y + ":" + err;
				}
			}
		}
		log(made >= 16 * 4 * 4 && bad.isEmpty(), made + " rooms painted" + bad);
	}

	private static CrystalAislesRoom room(int w, int h) {
		CrystalAislesRoom r = new CrystalAislesRoom();
		r.set(2, 2, 1 + w, 1 + h);
		return r;
	}

	private static String paint(int w, int h, Point at) {
		Blank level = new Blank();
		level.setSize(16, 16);
		level.heaps = new SparseArray<>();
		level.plants = new SparseArray<>();
		level.traps = new SparseArray<>();
		level.mobs = new HashSet<>();
		CrystalAislesRoom r = room(w, h);
		r.connected.put(new CrystalAislesRoom(), new Room.Door(at));
		r.paint(level);
		level.map[level.pointToCell(at)] = Terrain.DOOR;

		String err = "";
		for (int x = r.left; x <= r.right; x++) for (int y = r.top; y <= r.bottom; y++) {
			boolean edge = x == r.left || x == r.right || y == r.top || y == r.bottom;
			if (edge && !(x == at.x && y == at.y) && level.map[x + y * 16] != Terrain.WALL) err += "hole in wall ";
		}
		int potions = 0, scrolls = 0, doors = 0;
		HashSet<Class<?>> kinds = new HashSet<>();
		for (Heap heap : level.heaps.valueList()) for (Item i : heap.items) {
			kinds.add(i.getClass());
			if (i instanceof Potion) potions++;
			if (i instanceof Scroll) scrolls++;
		}
		for (Heap heap : level.heaps.valueList()) if (heap.sprite != null) heap.sprite.killAndErase();
		for (int t : level.map) if (t == Terrain.CRYSTAL_DOOR) doors++;
		if (potions != 3 || scrolls != 3 || kinds.size() != 6 || level.heaps.valueList().size() != 6) err += "items " + potions + "+" + scrolls + " ";
		if (doors != 6) err += "doors " + doors + " ";
		if (level.crystalKeys() != 3) err += "keys " + level.crystalKeys() + " ";
		//sem chave não se pega nada; de cada porta aberta sai um item, e as duas do fundo só depois de abrir outra
		int start = level.pointToCell(at);
		HashSet<Integer> open = new HashSet<>();
		int[] none = reach(level, start, open);
		if (none[0] != 0 || none[1] != 4) err += "no key " + none[0] + " items, " + none[1] + " doors ";
		for (int k = 1; k <= 3; k++) {
			open.add(none[2]);
			none = reach(level, start, open);
			if (none[0] != k) err += "with " + k + " keys " + none[0] + " items ";
		}
		for (int i = 0; i < level.map.length; i++) if (level.map[i] == Terrain.CRYSTAL_DOOR) open.add(i);
		if (reach(level, start, open)[0] != 6) err += "stuck item ";
		return err;
	}

	/** itens ao alcance, portas fechadas ao alcance e a última delas */
	private static int[] reach(Level level, int start, HashSet<Integer> open) {
		boolean[] seen = new boolean[level.length()];
		ArrayDeque<Integer> todo = new ArrayDeque<>();
		ArrayList<Integer> closed = new ArrayList<>();
		todo.add(start);
		seen[start] = true;
		int items = 0;
		while (!todo.isEmpty()) {
			int c = todo.poll();
			if (level.heaps.get(c) != null) items++;
			boolean door = c == start || level.map[c] == Terrain.CRYSTAL_DOOR;
			for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) {
				int n = c + dx + dy * level.width();
				if (seen[n] || level.map[n] == Terrain.WALL) continue;
				boolean nextDoor = level.map[n] == Terrain.CRYSTAL_DOOR;
				if (dx != 0 && dy != 0 && (door || nextDoor)) continue; //não se passa por porta na diagonal
				seen[n] = true;
				if (nextDoor && !open.contains(n)) closed.add(n);
				else todo.add(n);
			}
		}
		return new int[]{items, closed.size(), closed.isEmpty() ? -1 : closed.get(closed.size() - 1)};
	}

	private static final int SHOTS = 4, FLOORS = 80;
	private static final ArrayList<Level> ready = new ArrayList<>();
	private static int step = 0, photo = 0;
	private static boolean asked, done;

	/** a vitrine troca de tela sozinha */
	public static boolean busy() {
		return ON && step > 0;
	}

	public static void frame(String dir) {
		try {
			if (done) return;
			if (step == 0) {
				check();
				step = 1;
				away();
				return;
			}
			if (!(Game.scene() instanceof GameScene)) {
				if (asked) return;
				//monta e troca de andar fora da partida: com ela aberta, a tela desenharia o andar pela metade
				if (ready.isEmpty()) build();
				Level next = ready.get(photo);
				Dungeon.switchLevel(next, next.entrance());
				ShatteredPixelDungeon.switchNoFade(GameScene.class);
				asked = true;
				step = 1;
				return;
			}
			if (!asked) return;
			if (++step < 10) return;
			Level level = Dungeon.level;
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
			Room room = crystal(level);
			for (Heap h : level.heaps.valueList()) {
				h.seen = true;
				if (h.sprite != null) h.sprite.visible = true;
			}
			Arrays.fill(level.visited, true);
			Arrays.fill(level.heroFOV, true);
			GameScene.updateFog();
			Camera.main.zoom(3);
			Camera.main.snapTo((room.left + room.right + 1) / 2f * DungeonTilemap.SIZE, (room.top + room.bottom + 1) / 2f * DungeonTilemap.SIZE);
			if (step < 40) return;
			Pixmap p = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
			PixmapIO.writePNG(Gdx.files.absolute(dir + "/cristal_" + photo + ".png"), p, -1, true);
			p.dispose();
			if (++photo < ready.size()) away();
			else finish();
		} catch (Throwable e) {
			AutoTest.log("FALHA salas de cristal: " + e + " " + e.getStackTrace()[0]);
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

	private static Room crystal(Level level) {
		for (Room r : ((RegularLevel) level).rooms()) if (r instanceof CrystalAislesRoom) return r;
		return null;
	}

	/** andares inteiros, com a sala das portas de cristal na frente da fila */
	private static void build() {
		Dungeon.levelName = "3";
		Dungeon.depth = 3;
		int older = 0, newer = 0, bad = 0, hidden = 0;
		for (int f = 0; f < FLOORS; f++) {
			Dungeon.seed = 1000 + f;
			SpecialRoom.runSpecials.remove(CrystalPathRoom.class);
			SpecialRoom.runSpecials.add(0, CrystalPathRoom.class);
			Level level = Dungeon.newLevel();
			int a = 0, b = 0, keys = 0;
			for (Room r : ((RegularLevel) level).rooms()) {
				if (r instanceof CrystalPathRoom) a++;
				if (r instanceof CrystalAislesRoom) {
					b++;
					if (level.map[level.pointToCell(((CrystalAislesRoom) r).entrance())] == Terrain.SECRET_DOOR) hidden++;
				}
			}
			for (Heap h : level.heaps.valueList()) for (Item i : h.items) if (i instanceof CrystalKey) keys += i.quantity();
			older += a;
			newer += b;
			if (a + b > 1 || (a + b == 1 && keys != 3)) bad++;
			if (b == 1 && ready.size() < SHOTS) ready.add(level);
		}
		log(older > 0 && newer > 0 && bad == 0, FLOORS + " floors built, older=" + older + " newer=" + newer + " bad=" + bad + " hidden door=" + hidden);
	}
}
