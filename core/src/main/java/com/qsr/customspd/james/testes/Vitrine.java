package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Staves;
import com.qsr.customspd.james.WindWand;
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

	public static final boolean ON = System.getenv("JAMES_VITRINE") != null && !System.getenv("JAMES_VITRINE").isEmpty() && !"dano".equals(System.getenv("JAMES_VITRINE"));

	/** JAMES_VITRINE=vazio grava a Varinha do Vazio; qualquer outro valor, a do vento */
	private static final boolean VOID = ON && System.getenv("JAMES_VITRINE").trim().startsWith("vazio");
	/** JAMES_VITRINE=vazio_gas: só as cenas da varinha sugando os gases venenosos */
	private static final boolean GAS = VOID && System.getenv("JAMES_VITRINE").trim().equals("vazio_gas");
	/** JAMES_VITRINE=escolha grava a janelinha de escolha do disparo (tiro normal / especial) */
	private static final boolean CHOICE = ON && System.getenv("JAMES_VITRINE").trim().equals("escolha");
	/** JAMES_VITRINE=carga: só o especial de uma varinha, com a carga longa */
	private static final boolean CARGA = ON && System.getenv("JAMES_VITRINE").trim().startsWith("carga");
	/** JAMES_VITRINE=extra: o ataque de 10 cargas do Vazio +10 numa porta trancada */
	private static final boolean TEN = ON && System.getenv("JAMES_VITRINE").trim().equals("extra");
	/** JAMES_VITRINE=carga_fogo: a mesma carga, com a varinha de fogo */
	private static final boolean FOGO = ON && System.getenv("JAMES_VITRINE").trim().equals("carga_fogo");
	private static final String[] SCENES = TEN ? new String[]{"vazio_porta"} : CARGA ? new String[]{"carga"} : CHOICE ? new String[]{"escolha"} : GAS ? new String[]{"vazio_gas", "vazio_gases", "vazio_especial_gas"} : VOID ? new String[]{"vazio_porta", "vazio_bau", "vazio", "vazio_especial"}
			: new String[]{"rajada", "especial_neblina"}; //rajada: a varinha solta; especial_*: as opções do especial do cajado
	static final int W = 9, H = 5, ZOOM = 3, EXTRA = 2, TRIGGER = 20, SEED = 8, LENGTH = TRIGGER + 120;

	private static int scene = -1, frame = 0, wait = 0;
	static int x0 = -1, y0;
	private static Wand loose;
	private static MagesStaff staff;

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
			loose = VOID ? new Staves.Void() : new WindWand();
			loose.level(VOID ? 10 : 3);
			loose.identify();
			loose.collect();
			staff = new MagesStaff(VOID || TEN ? new Staves.Void() : FOGO ? new com.qsr.customspd.items.wands.WandOfFireblast() : new WindWand());
			staff.level(TEN ? 10 : VOID ? 8 : 6);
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

		if (!CHOICE) hideUi();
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
		boolean rest = VOID ? (frame == TRIGGER + 70 || frame == TRIGGER + 110)
				: (frame == TRIGGER + 30 || frame == TRIGGER + 45);
		if (rest && hero.ready) hero.rest(false);

		camera();
		if (frame >= 4) capture(dir, String.format((TEN ? "extra" : CARGA ? "carga" : CHOICE ? "escolha" : VOID ? "vazio" : "vento") + "_%d_%s_%03d", scene, SCENES[scene], frame - 4));
		frame++;
		if (frame > LENGTH + (VOID ? 40 : 0)) {
			AutoTest.log("OK vitrine cena " + SCENES[scene]);
			scene++;
			frame = 0;
		}
	}

	/** o retângulo mais livre do andar (o que estiver no meio vira piso na montagem da cena) */
	static boolean findArea(Level l) {
		int w = l.width();
		int best = -1, bestFree = -1;
		float bestD = Float.MAX_VALUE;
		for (int y = 4; y + H + 3 < l.height(); y++) {
			for (int x = 3; x + W + 3 < w; x++) {
				int free = 0;
				//conta também a borda em volta: prefere salas abertas a corredores
				//conta também duas casas de borda em volta: prefere salas bem abertas (nada de parede colada no herói)
				for (int dy = -2; dy <= H + 1; dy++) {
					for (int dx = -2; dx <= W + 1; dx++) {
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
		if (best < 0 || bestFree < (W + 4) * (H + 4) * 0.5f) return false;
		x0 = best % w;
		y0 = best / w;
		AutoTest.log("OK vitrine area " + x0 + "," + y0 + " livres=" + bestFree + "/" + (W * H));
		return true;
	}

	static int cell(int x, int y) {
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
				//o corte pega só o primeiro: os vizinhos ficam de pé
				rat(cell(left + 6, row));
				rat(cell(left + 7, row - 1));
				rat(cell(left + 7, row + 1));
				break;
			case "gas":
				rat(cell(left + 6, row));
				break;
			case "vazio":
				//um dos ratos tem escudo, para ver a magia sendo apagada
				rat(cell(left + 6, row));
				com.qsr.customspd.actors.buffs.Buff.affect(rat(cell(left + 8, row - 1)),
						com.qsr.customspd.actors.buffs.Barrier.class).setShield(30);
				rat(cell(left + 8, row + 2));
				rat(cell(left + 4, row - 2));
				break;
			case "carga":
				rat(cell(left + 5, row));
				break;
			case "escolha":
				rat(cell(left + 5, row));
				break;
			case "vazio_gas":
			case "vazio_gases":
			case "vazio_especial_gas":
				rat(cell(left + 6, row));
				rat(cell(left + 7, row - 1));
				break;
			case "vazio_porta":
				for (int dy = -2; dy <= 2; dy++) {
					int c = cell(left + 7, row + dy);
					Level.set(c, dy == 0 ? Terrain.LOCKED_DOOR : Terrain.WALL);
					GameScene.updateMap(c);
				}
				break;
			case "vazio_bau": {
				com.qsr.customspd.items.Heap h = l.drop(new com.qsr.customspd.items.Gold(50), cell(left + 6, row));
				h.type = com.qsr.customspd.items.Heap.Type.LOCKED_CHEST;
				if (h.sprite != null) h.sprite.view(h).place(h.pos);
				break;
			}
			case "vazio_especial":
				rat(cell(left + 5, row));
				rat(cell(left + 3, row - 2));
				rat(cell(left + 7, row + 2));
				rat(cell(left + 8, row - 1));
				rat(cell(left + 3, row + 1));
				break;
			case "fogo":
				for (int dx = 2; dx <= 8; dx++) for (int dy = -1; dy <= 1; dy++) grass(cell(left + dx, row + dy));
				rat(cell(left + 7, row));
				break;
			case "tornado_fogo":
				for (int dx = 3; dx <= 7; dx++) for (int dy = -2; dy <= 2; dy++) grass(cell(left + dx, row + dy));
				//segue igual ao tornado
			case "tornado":
			case "especial_grosso":
			case "especial_neblina":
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
			case "vazio_gas":
			case "vazio_especial_gas":
				for (int dx = 0; dx < W; dx++) for (int dy = 0; dy < H; dy++)
					GameScene.add(Blob.seed(cell(x0 + dx, y0 + dy), 30, ToxicGas.class));
				break;
			case "vazio_gases":
				for (int dx = 0; dx < W; dx++) for (int dy = 0; dy < H; dy++) {
					int c = cell(x0 + dx, y0 + dy);
					if (dx < 3) GameScene.add(Blob.seed(c, 30, com.qsr.customspd.actors.blobs.CorrosiveGas.class));
					else if (dx < 6) GameScene.add(Blob.seed(c, 30, com.qsr.customspd.actors.blobs.ParalyticGas.class));
					else GameScene.add(Blob.seed(c, 30, com.qsr.customspd.actors.blobs.ConfusionGas.class));
				}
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

	static Rat rat(int c) {
		Rat r = new Rat();
		r.HP = r.HT = 300;
		r.pos = c;
		r.state = r.PASSIVE;
		GameScene.add(r);
		Dungeon.level.occupyCell(r);
		return r;
	}

	private static void trigger(int s, Hero hero, int row, int left) {
		if (TEN) {
			Wand c = staff.heldWand();
			c.curCharges = c.maxCharges;
			Wand.zapMode(hero, c, cell(left + 7, row), 2);
			return;
		}
		if (CARGA) {
			Wand c = staff.heldWand();
			c.curCharges = c.maxCharges;
			Wand.zapFor(hero, c, cell(left + 5, row));
			return;
		}
		if (CHOICE) {
			Wand c = staff.heldWand();
			c.curCharges = c.maxCharges;
			Wand.zapAsk(hero, c, cell(left + 5, row));
			return;
		}
		boolean special = SCENES[s].startsWith("tornado") || SCENES[s].contains("especial");
		Wand w = special ? staff.heldWand() : loose;
		w.curCharges = w.maxCharges;
		if (SCENES[s].equals("vazio_porta")) target(hero, loose, cell(left + 7, row));
		else if (SCENES[s].equals("vazio_bau")) target(hero, loose, cell(left + 6, row));
		if (SCENES[s].equals("vazio_porta") || SCENES[s].equals("vazio_bau")) return;
		int target = special ? cell(left + 5, row) : cell(left + (SCENES[s].equals("rajada") || SCENES[s].startsWith("vazio") ? 6 : SCENES[s].equals("gas") ? 6 : 7), row);
		Wand.zapFor(hero, w, target);
	}

	private static void target(Hero hero, Wand w, int c) {
		w.curCharges = w.maxCharges;
		Wand.zapFor(hero, w, c);
	}

	static void hideUi() {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g == null) continue;
			if (g instanceof Window) ((Window) g).hide();
			else if (g.camera == PixelScene.uiCamera) g.visible = false;
		}
	}

	static void camera() {
		float cx = (x0 + (W + EXTRA) / 2f) * DungeonTilemap.SIZE, cy = (y0 + H / 2f - 0.5f) * DungeonTilemap.SIZE;
		Camera.main.zoom(ZOOM);
		Camera.main.snapTo(cx, cy);
	}

	static void capture(String dir, String name) {
		if (CHOICE) {
			//a janelinha fica na tela inteira (não é do cenário): grava o quadro todo
			int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
			Pixmap all = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
			PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), all, 6, true);
			all.dispose();
			return;
		}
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
