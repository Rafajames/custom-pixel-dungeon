package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.PactCopy;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.Gold;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.weapon.melee.WornShortsword;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Point;

import java.util.Arrays;

/**
 * Prévia da Cópia do Pacto (teste automático com JAMES_VITRINE=copia): o Invocador chama a cópia,
 * ela pega a poção e bebe ferida, troca de arma, mata um rato, pega o ouro que ele soltou,
 * e depois os dois descem juntos para o andar seguinte.
 */
public class CopyShow {

	public static final boolean ON = "copia".equals(System.getenv("JAMES_VITRINE"));

	private static final int TRIGGER = 20, PLAY = 280, AFTER = 300;
	/** tamanho da cena; no andar novo a câmera abre mais para mostrar o mapa sendo revelado */
	private static int W = 11, H = 7, ZOOM = 3;

	private static int frame = 0, x0 = -1, y0, phase = 0, wait = 0;
	private static String firstFloor;

	/** true enquanto os dois estão mudando de andar */
	public static boolean travelling() {
		return ON && phase >= 1;
	}

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		if (phase == 1) {
			//chegou no andar novo
			if (!(Game.scene() instanceof GameScene) || l == null || Dungeon.levelName.equals(firstFloor)) return;
			phase = 2;
			frame = 0;
		}
		if (x0 < 0 && phase == 0) {
			Game.fixedStep = 1 / 30f;
			if (!findArea(l)) {
				AutoTest.log("FALHA copia: sem área aberta no andar " + Dungeon.levelName);
				AutoTest.finish();
				return;
			}
			firstFloor = Dungeon.levelName;
			frame = 0;
		}
		hideUi();

		if (phase == 0) {
			int row = y0 + H / 2, left = x0 + 1;
			if (frame == 0) setup(l, hero, row, left);
			if (frame == TRIGGER - 10) {
				//herói nível 8: a cópia nasce com vida que dá para ver a luta
				hero.lvl = 8;
				hero.updateHT(true);
			}
			if (frame == TRIGGER) {
				int made = PactCopy.create(hero, 1);
				AutoTest.log((made == 1 ? "OK" : "FALHA") + " copia criada");
				for (Mob m : l.mobs) {
					if (m instanceof PactCopy) {
						//ferida de propósito, para mostrar que ela bebe a cura que acha
						m.HP = m.HT / 2 - 1;
					}
				}
			}
			//o herói fica parado: o tempo passa e a cópia age sozinha; no fim ele toca nela para receber os itens
			PactCopy copy = null;
			for (Mob m : l.mobs) if (m instanceof PactCopy) copy = (PactCopy) m;
			if (frame > TRIGGER && hero.ready && frame < PLAY) {
				if (frame > PLAY - 130 && copy != null && copy.carrying() && copy.state != copy.HUNTING) { if (hero.handle(copy.pos)) hero.next(); }
				else hero.rest(false);
			}
			camera(hero);
			if (frame >= 4) capture(dir, String.format("copia_0_%03d", frame - 4));
			frame++;
			if (frame > PLAY) {
				log(l);
				com.qsr.customspd.levels.features.LevelTransition exit =
						l.getTransition(com.qsr.customspd.levels.features.LevelTransition.Type.REGULAR_EXIT);
				if (exit == null) {
					AutoTest.log("FALHA copia: andar sem saída");
					AutoTest.finish();
					return;
				}
				phase = 1;
				Level.beforeTransition();
				InterlevelScene.curTransition = exit;
				InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
				Game.switchScene(InterlevelScene.class);
			}
			return;
		}

		//andar novo: a cópia tem de estar ao lado do herói
		W = 19; H = 13; ZOOM = 2;
		x0 = hero.pos % l.width() - W / 2;
		y0 = hero.pos / l.width() - H / 2;
		if (frame == 2) {
			boolean near = false;
			for (Mob m : l.mobs) if (m instanceof PactCopy && l.distance(m.pos, hero.pos) <= 2) near = true;
			AutoTest.log((near ? "OK" : "FALHA") + " copia desceu junto (" + Dungeon.levelName + ")");
		}
		//no andar novo o herói fica parado (sem passar turno): a cópia explora sozinha com os passos livres
		camera(hero);
		capture(dir, String.format("copia_1_%03d", frame));
		frame++;
		if (frame > AFTER) {
			Game.fixedStep = 0;
			AutoTest.log("OK vitrine copia");
			AutoTest.finish();
		}
	}

	private static void log(Level l) {
		Hero hero = Dungeon.hero;
		boolean pot = false, sword = false;
		for (Heap h : l.heaps.valueList()) {
			if (h.peek() instanceof PotionOfHealing) pot = true;
			if (h.peek() instanceof WornShortsword) sword = true;
		}
		AutoTest.log((!pot ? "OK" : "FALHA") + " copia pegou a pocao");
		AutoTest.log((!sword ? "OK" : "FALHA") + " copia pegou a arma");
		AutoTest.log("copia: ouro do heroi " + Dungeon.gold + ", itens na mochila " + hero.belongings.backpack.items.size());
	}

	private static boolean findArea(Level l) {
		int w = l.width();
		int best = -1, bestFree = -1;
		for (int y = 2; y + H + 2 < l.height(); y++) {
			for (int x = 2; x + W + 2 < w; x++) {
				int free = 0;
				for (int dy = 0; dy < H; dy++) {
					for (int dx = 0; dx < W; dx++) {
						int c = x + dx + (y + dy) * w;
						if (l.passable[c] && !l.solid[c] && !l.pit[c]) free++;
					}
				}
				if (free > bestFree) {
					bestFree = free;
					best = x + y * w;
				}
			}
		}
		if (best < 0) return false;
		x0 = best % w;
		y0 = best / w;
		AutoTest.log("OK copia area " + x0 + "," + y0 + " livres=" + bestFree + "/" + (W * H));
		return true;
	}

	private static int cell(int x, int y) {
		return x + y * Dungeon.level.width();
	}

	private static void setup(Level l, Hero hero, int row, int left) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (Heap h : l.heaps.valueList().toArray(new Heap[0])) h.destroy();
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
		hero.pos = cell(left, row);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();

		l.drop(new PotionOfHealing(), cell(left + 3, row - 2)).sprite.drop();
		WornShortsword sword = new WornShortsword();
		sword.upgrade(3);
		l.drop(sword, cell(left + 5, row + 2)).sprite.drop();

		Rat rat = new Rat() {
			{ EXP = 0; }

			@Override
			public void rollToDropLoot() {
				Dungeon.level.drop(new Gold(40), pos).sprite.drop();
			}
		};
		rat.pos = cell(left + 8, row);
		rat.state = rat.WANDERING;
		GameScene.add(rat);
		l.occupyCell(rat);

		Dungeon.observe();
		Arrays.fill(l.visited, true);
		GameScene.updateFog();
	}

	private static void hideUi() {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g == null) continue;
			if (g instanceof Window) ((Window) g).hide();
			else if (g.camera == PixelScene.uiCamera) g.visible = false;
		}
	}

	private static void camera(Hero hero) {
		float cx = (x0 + W / 2f) * DungeonTilemap.SIZE, cy = (y0 + H / 2f) * DungeonTilemap.SIZE;
		Camera.main.zoom(ZOOM);
		Camera.main.snapTo(cx, cy);
	}

	private static void capture(String dir, String name) {
		float wx = x0 * DungeonTilemap.SIZE, wy = (y0 - 0.5f) * DungeonTilemap.SIZE;
		int ww = W * DungeonTilemap.SIZE * ZOOM, hh = (H + 1) * DungeonTilemap.SIZE * ZOOM;
		Point p = Camera.main.cameraToScreen(wx, wy);
		float k = Gdx.graphics.getBackBufferWidth() / (float) Game.width;
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		int x = Math.max(0, Math.round(p.x * k)), w = Math.min(bw - x, Math.round(ww * k));
		int h = Math.round(hh * k);
		int y = Math.max(0, bh - Math.round(p.y * k) - h);
		h = Math.min(bh - y, h);
		if (w <= 0 || h <= 0) return;
		Pixmap pixmap = Pixmap.createFromFrameBuffer(x, y, w, h);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, 6, true);
		pixmap.dispose();
	}
}
