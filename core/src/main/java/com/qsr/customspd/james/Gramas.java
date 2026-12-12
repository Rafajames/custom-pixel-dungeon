package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTileSheet;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.utils.Point;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Prévia das gramas (JAMES_VITRINE=gramas): uma fileira por tipo de grama, normal à esquerda e pisada à direita,
 * fotografada com a folha de tiles de cada região. Só para a crítica visual; não muda o jogo.
 */
public class Gramas {

	private static final String[] TEX = {
			Assets.Environment.TILES_SEWERS, Assets.Environment.TILES_PRISON, Assets.Environment.TILES_CAVES,
			Assets.Environment.TILES_CITY, Assets.Environment.TILES_HALLS,
			"environment/worlds/tiles_forest.png", "environment/worlds/tiles_crystal_caves.png", "environment/worlds/tiles_dead_lands.png"};
	private static final String[] NAME = {"esgoto", "prisao", "cavernas", "cidade", "salas", "floresta", "cavernas_cristal", "terras_mortas"};

	//fileiras: 0 grama curta original, 1 grama alta original, 2 grama pisada nova (normal), 3 alternativa, 4 seca
	private static final int ROWS = 5, PW = 3, PH = 2, W = 2 * PW + 4, H = ROWS * (PH + 1) + 1, ZOOM = 2, STEP = 25;
	private static final int[] VARIANCE = {10, 10, 10, 60, 90};

	private static int f = -1, x0, y0;

	public static void frame(String dir) {
		if (f < 0) {
			Level l = Dungeon.level;
			if (!Dungeon.hero.ready) return;
			x0 = l.width() / 2 - W / 2;
			y0 = l.height() / 2 - H / 2;
			if (x0 < 2 || y0 < 2 || x0 + W + 2 > l.width() || y0 + H + 2 > l.height()) {
				AutoTest.log("FALHA gramas: andar pequeno " + l.width() + "x" + l.height());
				AutoTest.finish();
				return;
			}
			setup(l, Dungeon.hero);
			f = 0;
		}
		Vitrine.hideUi();
		//sem névoa: a cena inteira à vista em todo quadro
		Arrays.fill(Dungeon.level.heroFOV, true);
		Arrays.fill(Dungeon.level.visited, true);
		if (f % STEP < 3) GameScene.updateFog();
		int i = f / STEP, k = f % STEP;
		if (i >= TEX.length) {
			AutoTest.log("OK gramas " + TEX.length + " folhas");
			AutoTest.finish();
			return;
		}
		if (k == 0) retexture(Game.scene(), TEX[i]);
		camera();
		if (k == STEP - 1) {
			capture(dir, "gramas_" + (i + 1) + "_" + NAME[i]);
			AutoTest.log("OK gramas " + NAME[i]);
		}
		f++;
	}

	private static int cell(int x, int y) {
		return x + y * Dungeon.level.width();
	}

	private static void setup(Level l, Hero hero) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (Blob b : l.blobs.values()) b.fullyClear();
		for (int dy = -1; dy <= H; dy++) {
			for (int dx = -1; dx <= W; dx++) {
				int c = cell(x0 + dx, y0 + dy);
				if (l.traps.get(c) != null) l.traps.remove(c);
				if (l.plants.get(c) != null) l.plants.remove(c);
				if (l.heaps.get(c) != null) l.heaps.get(c).destroy();
				Level.set(c, Terrain.EMPTY);
				DungeonTileSheet.tileVariance[c] = 10;
			}
		}
		for (int r = 0; r < ROWS; r++) {
			int top = y0 + 1 + r * (PH + 1);
			for (int dy = 0; dy < PH; dy++) {
				for (int dx = 0; dx < PW; dx++) {
					int a = cell(x0 + 1 + dx, top + dy), b = cell(x0 + 2 + PW + dx, top + dy);
					DungeonTileSheet.tileVariance[a] = DungeonTileSheet.tileVariance[b] = (byte) VARIANCE[r];
					int t = r == 0 ? Terrain.GRASS : r == 1 ? Terrain.HIGH_GRASS : Terrain.FURROWED_GRASS;
					Level.set(a, t);
					//pisada: como em HighGrass.trample sem herói caçadora (a alta vira curta; a nova vira curta amassada)
					Level.set(b, Terrain.GRASS);
					if (r >= 2) Flora.tread(b);
				}
			}
		}
		//o herói fica de pé na grama pisada nova, na ponta de baixo à direita
		hero.pos = cell(x0 + 1 + PW + PW, y0 + 2 * (PH + 1) + PH);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
		GameScene.updateMap();
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		Arrays.fill(l.heroFOV, true);
		GameScene.updateFog();
	}

	private static void retexture(Group g, String tex) {
		ArrayList<Gizmo> all = g.snapshot();
		for (Gizmo z : all) {
			if (z instanceof com.qsr.customspd.tiles.DungeonTerrainTilemap || z instanceof com.qsr.customspd.tiles.DungeonWallsTilemap
					|| z instanceof com.qsr.customspd.tiles.RaisedTerrainTilemap) ((DungeonTilemap) z).retexture(tex);
			else if (z instanceof DungeonTilemap) continue; //grade e afins usam outra folha
			else if (z instanceof com.qsr.customspd.tiles.FogOfWar) z.visible = false; //a névoa ainda via as paredes antigas
			//desenhos próprios do andar (CustomTilemap) cobririam a cena
			else if (z instanceof com.watabou.noosa.Tilemap) {
				if (z.visible) AutoTest.log("OK gramas escondeu " + z.getClass().getSimpleName());
				z.visible = false;
			}
			else if (z instanceof Group) retexture((Group) z, tex);
		}
	}

	private static void camera() {
		float cx = (x0 + W / 2f) * DungeonTilemap.SIZE, cy = (y0 + H / 2f) * DungeonTilemap.SIZE;
		Camera.main.zoom(ZOOM);
		Camera.main.snapTo(cx, cy);
	}

	private static void capture(String dir, String name) {
		float wx = (x0 - 1) * DungeonTilemap.SIZE, wy = (y0 - 1) * DungeonTilemap.SIZE;
		int ww = (W + 2) * DungeonTilemap.SIZE * ZOOM, hh = (H + 2) * DungeonTilemap.SIZE * ZOOM;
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
