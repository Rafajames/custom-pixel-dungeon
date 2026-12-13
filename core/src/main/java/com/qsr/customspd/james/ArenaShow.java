package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.boss.Bosses;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Prévia dos mini chefes por tema (teste automático com JAMES_VITRINE=chefes): vai à arena de cada mini região,
 * abre a porta do chefe, fotografa o aviso do chefe e a arena inteira acesa.
 */
public class ArenaShow {

	public static final boolean ON = "chefes".equals(System.getenv("JAMES_VITRINE"));

	private static ArrayList<String> floors = null;
	private static int at = 0, frame = 0, wait = 0;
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
		if (floors == null) {
			floors = new ArrayList<>();
			for (String f : Floors.path()) if (Bosses.themeKind(f) != null) floors.add(f);
			AutoTest.log("arenas por tema: " + floors.size());
		}
		if (at >= floors.size()) {
			Game.fixedStep = 0;
			PixelScene.uiCamera.visible = true;
			AutoTest.log((floors.size() == 21 ? "OK" : "FALHA") + " previa chefes " + floors.size());
			AutoTest.finish();
			return;
		}
		String key = floors.get(at);
		if (++wait > 3000) {
			AutoTest.log("FALHA previa chefes: não chegou em " + key);
			AutoTest.finish();
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
		if (!key.equals(Dungeon.levelName)) {
			if (!asked) {
				asked = true;
				closeAll();
				WndRegion.go(key);
			}
			return;
		}
		frame++;
		String tag = String.format("%02d", at + 1) + "_andar" + Floors.number(key) + "_" + Bosses.themeKind(key);
		try {
			if (!(Dungeon.level instanceof BossFloor)) {
				AutoTest.log("FALHA previa chefes: andar " + Floors.number(key) + " não é arena");
				next();
				return;
			}
			BossFloor bf = (BossFloor) Dungeon.level;
			if (frame == 5) {
				closeAll();
				bf.enterArena(false);
			}
			if (frame == 30) capture(dir + "/chefe_" + tag + "_aviso.png");
			if (frame == 32) {
				closeAll();
				Arrays.fill(Dungeon.level.visited, true);
				Arrays.fill(Dungeon.level.heroFOV, true);
				GameScene.updateFog();
				for (Mob m : Dungeon.level.mobs) if (m.sprite != null) m.sprite.visible = true;
				PixelScene.uiCamera.visible = false;
			}
			if (frame >= 32 && frame <= 60) {
				PixelScene.uiCamera.visible = false;
				for (Gizmo g : Game.scene().snapshot()) {
					if (g != null && g.camera == PixelScene.uiCamera && g.visible) { g.visible = false; hidden.add(g); }
				}
				Arrays.fill(Dungeon.level.heroFOV, true);
				GameScene.updateFog();
				for (Mob m : Dungeon.level.mobs) if (m.sprite != null) m.sprite.visible = true;
				int[] a = bf.arenaRect();
				float s = DungeonTilemap.SIZE;
				float w = (a[2] + 2) * s, h = (a[3] + 2) * s;
				//a arena no canto de cima, fora do painel da mochila (tela de 1280x800 do teste)
				float z = Math.min(600 / w, 480 / h);
				float x0 = (a[0] - 1) * s, y0 = (a[1] - 1) * s;
				Camera.main.zoom(z);
				Camera.main.snapTo(x0 + (Game.width / 2f - 160) / z, y0 + (Game.height / 2f) / z);
			}
			if (frame == 60) {
				capture(dir + "/chefe_" + tag + ".png");
				AutoTest.log("OK foto chefe " + tag + " cenario=" + bf.themeTiles);
				next();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa chefes: " + e);
			AutoTest.finish();
		}
	}

	private static final ArrayList<Gizmo> hidden = new ArrayList<>();

	private static void next() {
		PixelScene.uiCamera.visible = true;
		for (Gizmo g : hidden) g.visible = true;
		hidden.clear();
		Camera.main.zoom(PixelScene.defaultZoom);
		closeAll();
		at++;
		frame = 0;
		wait = 0;
		asked = false;
	}

	private static void capture(String path) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
