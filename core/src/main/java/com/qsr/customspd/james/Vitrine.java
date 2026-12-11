package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Point;

import java.util.Arrays;

/**
 * Vitrine (só no teste automático, com JAMES_VITRINE): monta cenas num andar comum, dispara a varinha
 * como o jogador faria e grava cada quadro recortado em volta da cena. Serve para a prévia de aprovação.
 */
public class Vitrine {

	public static final boolean ON = System.getenv("JAMES_VITRINE") != null && !System.getenv("JAMES_VITRINE").isEmpty();

	private static final String[] SCENES = {"carga_1", "carga_2", "carga_3", "tornado"}; //carga_N: rajada com N cargas; tornado: especial do cajado
	private static final int W = 14, H = 9, ZOOM = 2, EXTRA = 2, TRIGGER = 20, SEED = 8, LENGTH = TRIGGER + 120;

	private static int scene = -1, frame = 0, x0 = -1, y0, wait = 0;
	private static Wand loose;
	private static MagesStaff staff;

	/** anota no relatório o que aconteceu e em que quadro (para conferir o tempo da animação) */
	public static void note(String what) {
		if (ON) AutoTest.log("vitrine q" + frame + " " + what);
	}

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		if (scene < 0) {
			Game.fixedStep = 1 / 30f;
			if (!findArea(l)) {
				AutoTest.log("FALHA vitrine: sem área aberta de " + W + "x" + H + " no andar " + Dungeon.levelName);
				AutoTest.finish();
				return;
			}
			loose = new WindWand();
			loose.level(3);
			loose.identify();
			loose.collect();
			staff = new MagesStaff(new WindWand());
			staff.level(6);
			staff.updateWand(false);
			staff.identify();
			staff.collect();
			Arrays.fill(l.visited, true);
			scene = 0;
			frame = 0;
		}
		if (scene >= SCENES.length) {
			Game.fixedStep = 0;
			AutoTest.log("OK vitrine " + SCENES.length + " cenas");
			AutoTest.finish();
			return;
		}

		hideUi();
		hero.HP = hero.HT;
		Buff.detach(hero, Poison.class);

		int row = y0 + H / 2, left = x0;
		if (frame == 0) setup(scene, l, hero, row, left);
		//o ator dos gases pode estar no meio de um turno: limpa de novo e só depois põe o gás e o fogo da cena
		if (frame < SEED) for (Blob b : l.blobs.values()) b.fullyClear();
		if (frame == SEED) seed(scene, row, left);

		if (frame == TRIGGER) {
			if (!hero.ready) {
				if (++wait < 300) return;
			}
			wait = 0;
			trigger(scene, hero, row, left);
		}
		//alguns turnos parados depois, para o gás e o fogo andarem
		if ((frame == TRIGGER + 30 || frame == TRIGGER + 45) && hero.ready) hero.rest(false);

		camera();
		if (frame >= 4) capture(dir, String.format("vento_%d_%s_%03d", scene, SCENES[scene], frame - 4));
		frame++;
		if (frame > LENGTH) {
			AutoTest.log("OK vitrine cena " + SCENES[scene]);
			scene++;
			frame = 0;
		}
	}

	/** o retângulo mais livre do andar (o que estiver no meio vira piso na montagem da cena) */
	private static boolean findArea(Level l) {
		int w = l.width();
		int best = -1, bestFree = -1;
		float bestD = Float.MAX_VALUE;
		for (int y = 3; y + H + 2 < l.height(); y++) {
			for (int x = 2; x + W + 2 < w; x++) {
				int free = 0;
				//conta também a borda em volta: prefere salas abertas a corredores
				for (int dy = -1; dy <= H; dy++) {
					for (int dx = -1; dx <= W; dx++) {
						int c = x + dx + (y + dy) * w;
						if (l.passable[c] && !l.solid[c] && !l.pit[c] && l.traps.get(c) == null
								&& l.map[c] != Terrain.DOOR && l.map[c] != Terrain.OPEN_DOOR) free++;
					}
				}
				float d = Math.abs(x + W / 2f - w / 2f) + Math.abs(y + H / 2f - l.height() / 2f);
				if (free > bestFree || (free == bestFree && d < bestD)) {
					bestFree = free;
					bestD = d;
					best = x + y * w;
				}
			}
		}
		if (best < 0 || bestFree < (W + 2) * (H + 2) * 0.5f) return false;
		x0 = best % w;
		y0 = best / w;
		AutoTest.log("OK vitrine area " + x0 + "," + y0 + " livres=" + bestFree + "/" + (W * H));
		return true;
	}

	private static int cell(int x, int y) {
		return x + y * Dungeon.level.width();
	}

	private static void setup(int s, Level l, Hero hero, int row, int left) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (int dy = 0; dy < H; dy++) {
			for (int dx = 0; dx < W; dx++) {
				int c = cell(x0 + dx, y0 + dy);
				if (l.traps.get(c) != null) l.traps.remove(c);
				if (l.map[c] != Terrain.EMPTY) {
					Level.set(c, Terrain.EMPTY);
					GameScene.updateMap(c);
				}
			}
		}
		Buff.detach(hero, Burning.class);
		hero.pos = cell(left, row);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();

		switch (SCENES[s]) {
			case "rajada":
				rat(cell(left + 6, row));
				break;
			case "gas":
				rat(cell(left + 6, row));
				break;
			case "fogo":
				for (int dx = 2; dx <= 8; dx++) for (int dy = -1; dy <= 1; dy++) grass(cell(left + dx, row + dy));
				rat(cell(left + 7, row));
				break;
			case "carga_1":
			case "carga_2":
			case "carga_3":
				rat(cell(left + 3, row));
				rat(cell(left + 6, row - 1));
				rat(cell(left + 7, row + 2));
				rat(cell(left + 9, row));
				break;
			case "tornado_fogo":
				for (int dx = 3; dx <= 7; dx++) for (int dy = -2; dy <= 2; dy++) grass(cell(left + dx, row + dy));
				//segue igual ao tornado
			case "tornado":
				rat(cell(left + 5, row));
				rat(cell(left + 4, row - 1));
				rat(cell(left + 6, row + 1));
				rat(cell(left + 5, row + 2));
				break;
		}
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		GameScene.updateFog();
	}

	private static void seed(int s, int row, int left) {
		switch (SCENES[s]) {
			case "gas":
				for (int dx = 2; dx <= 3; dx++) for (int dy = -1; dy <= 1; dy++)
					GameScene.add(Blob.seed(cell(left + dx, row + dy), 60, ToxicGas.class));
				break;
			case "fogo":
				GameScene.add(Blob.seed(cell(left + 2, row), 4, Fire.class));
				GameScene.add(Blob.seed(cell(left + 3, row), 4, Fire.class));
				break;
			case "tornado_fogo":
				GameScene.add(Blob.seed(cell(left + 4, row + 1), 4, Fire.class));
				GameScene.add(Blob.seed(cell(left + 6, row - 1), 4, Fire.class));
				break;
		}
	}

	private static void grass(int c) {
		Level.set(c, Terrain.GRASS);
		GameScene.updateMap(c);
	}

	private static void rat(int c) {
		Rat r = new Rat();
		r.HP = r.HT = 300;
		r.pos = c;
		r.state = r.PASSIVE;
		GameScene.add(r);
		Dungeon.level.occupyCell(r);
	}

	private static void trigger(int s, Hero hero, int row, int left) {
		boolean special = SCENES[s].startsWith("tornado");
		Wand w = special ? staff.heldWand() : loose;
		w.curCharges = w.maxCharges;
		int target = special ? cell(left + 5, row) : cell(left + (SCENES[s].equals("rajada") ? 6 : SCENES[s].equals("gas") ? 6 : 7), row);
		if (SCENES[s].startsWith("carga_")) {
			//30% das cargas atuais, arredondado para cima: 1, 5 e 10 cargas dão 1, 2 e 3
			int n = SCENES[s].charAt(6) - '0';
			w.curCharges = n == 1 ? 1 : n == 2 ? 5 : 10;
			target = cell(left + 3, row);
		}
		Wand.zapFor(hero, w, target);
	}

	private static void hideUi() {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g == null) continue;
			if (g instanceof Window) ((Window) g).hide();
			else if (g.camera == PixelScene.uiCamera) g.visible = false;
		}
	}

	private static void camera() {
		float cx = (x0 + (W + EXTRA) / 2f) * DungeonTilemap.SIZE, cy = (y0 + H / 2f - 0.5f) * DungeonTilemap.SIZE;
		Camera.main.zoom(ZOOM);
		Camera.main.snapTo(cx, cy);
	}

	private static void capture(String dir, String name) {
		float wx = (x0 - 1) * DungeonTilemap.SIZE, wy = (y0 - 2) * DungeonTilemap.SIZE;
		int ww = (W + 2 + EXTRA) * DungeonTilemap.SIZE * ZOOM, hh = (H + 3) * DungeonTilemap.SIZE * ZOOM;
		Point p = Camera.main.cameraToScreen(wx, wy);
		float k = Gdx.graphics.getBackBufferWidth() / (float) Game.width;
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		int x = Math.max(0, Math.round(p.x * k)), w = Math.min(bw - x, Math.round(ww * k));
		int h = Math.round(hh * k);
		int y = Math.max(0, bh - Math.round(p.y * k) - h);
		h = Math.min(bh - y, h);
		Pixmap pixmap = Pixmap.createFromFrameBuffer(x, y, w, h);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, 6, true);
		pixmap.dispose();
	}
}
