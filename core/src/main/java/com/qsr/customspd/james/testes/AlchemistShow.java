package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.Bebidas;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.VillagerSprite;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

import java.util.ArrayList;
import java.util.Arrays;

/** Prévia da alquimista na vila inicial (JAMES_VITRINE=alquimista): ela e as bebidas no chão, com a câmera perto dela. */
public class AlchemistShow {

	public static final boolean ON = "alquimista".equals(System.getenv("JAMES_VITRINE"));

	private static int frame = 0, wait = 0;
	private static final ArrayList<Gizmo> hidden = new ArrayList<>();
	private static boolean started = false, asked = false;

	public static boolean busy() {
		return ON && started;
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	public static void frame(String dir) {
		started = true;
		Game.fixedStep = 1 / 30f;
		if (++wait > 3000) {
			AutoTest.log("FAIL alchemist preview: village not reached");
			AutoTest.finish();
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
		String key = Towns.KEYS[0];
		if (!key.equals(Dungeon.levelName)) {
			if (!asked) {
				asked = true;
				closeAll();
				WndRegion.go(key);
			}
			return;
		}
		frame++;
		try {
			if (frame == 10) {
				closeAll();
				Arrays.fill(Dungeon.level.visited, true);
				Arrays.fill(Dungeon.level.heroFOV, true);
				GameScene.updateFog();
				for (Mob m : Dungeon.level.mobs) if (m.sprite != null) m.sprite.visible = true;
				PixelScene.uiCamera.visible = false;
				int w = Dungeon.level.width();
				int hero = Dungeon.hero.pos, alch = -1;
				for (int d = 3; d < 12 && alch < 0; d++) {
					int c = hero + d * w + d;
					if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && Dungeon.level.passable[c + 1] && Dungeon.level.passable[c + 2] && Dungeon.level.passable[c - 1] && Dungeon.level.passable[c - w] && Dungeon.level.passable[c + w]) alch = c;
				}
				Towns.spawnPreview(0, alch);
				Dungeon.level.drop(new Bebidas.Milkshake(), alch - w);
				Dungeon.level.drop(new Bebidas.Coffee(), alch + 1);
				Dungeon.level.drop(new Bebidas.Tea(), alch + 2);
			}
			if (frame >= 10 && frame < 40) {
				PixelScene.uiCamera.visible = false;
				for (Gizmo g : Game.scene().snapshot()) {
					if (g != null && g.camera == PixelScene.uiCamera && g.visible) { g.visible = false; hidden.add(g); }
				}
				Arrays.fill(Dungeon.level.heroFOV, true);
				GameScene.updateFog();
				int alch = alchemistCell();
				int w = Dungeon.level.width();
				float px = (alch % w) * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f;
				float py = (alch / w) * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f;
				float z = 3f;
				Camera.main.zoom(z);
				Camera.main.snapTo(px, py);
			}
			if (frame == 20) AutoTest.log(com.qsr.customspd.james.Alquimista.selfTest(Dungeon.hero));
			if (frame == 22) AutoTest.log(com.qsr.customspd.james.Alquimista.selfTestGold(Dungeon.hero, false));
			if (frame == 24) AutoTest.log(com.qsr.customspd.james.Alquimista.selfTestGold(Dungeon.hero, true));
			if (frame == 26) {
				PixelScene.uiCamera.visible = true;
				for (Gizmo g : hidden) g.visible = true;
				hidden.clear();
				for (Mob m : Dungeon.level.mobs) if (m.sprite instanceof VillagerSprite.Alchemist && m instanceof Towns.TownFolk) {
					com.qsr.customspd.james.Alquimista.openShop((Towns.TownFolk) m);
				}
			}
			if (frame == 34) capture(dir + "/alquimista_loja.png");
			if (frame == 19) capture(dir + "/alquimista_cena.png");
			if (frame == 42) {
				AutoTest.log("OK alchemist preview");
				AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FAIL alchemist preview: " + e);
			AutoTest.finish();
		}
	}

	private static int alchemistCell() {
		for (Mob m : Dungeon.level.mobs) if (m.sprite instanceof VillagerSprite.Alchemist) return m.pos;
		return -1;
	}

	private static void capture(String path) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
