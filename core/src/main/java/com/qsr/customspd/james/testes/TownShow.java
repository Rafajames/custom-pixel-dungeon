package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.WndRegion;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

import java.util.Arrays;

/**
 * Prévia dos povoados (teste automático com JAMES_VITRINE=povoados): vai a cada povoado, fotografa o mapa
 * inteiro aceso e sem a interface, e depois a conversa de missão de um morador.
 */
public class TownShow {

	public static final boolean ON = "povoados".equals(System.getenv("JAMES_VITRINE"));

	private static int town = 1, frame = 0, wait = 0;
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
		if (town >= Towns.KEYS.length) {
			Game.fixedStep = 0;
			PixelScene.uiCamera.visible = true;
			AutoTest.log("OK previa povoados");
			AutoTest.finish();
			return;
		}
		if (++wait > 3000) {
			AutoTest.log("FALHA previa povoados: não chegou em " + Towns.KEYS[town]);
			AutoTest.finish();
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
		String key = Towns.KEYS[town];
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
			}
			if (frame >= 10 && frame < 40) {
				Arrays.fill(Dungeon.level.heroFOV, true);
				GameScene.updateFog();
				float w = Dungeon.level.width() * DungeonTilemap.SIZE, h = Dungeon.level.height() * DungeonTilemap.SIZE;
				//o mapa no canto de cima, fora do painel da mochila (tela de 1280x800 do teste)
				float z = Math.min(600 / w, 480 / h);
				Camera.main.zoom(z);
				Camera.main.snapTo((Game.width / 2f - 160) / z, (Game.height / 2f) / z);
			}
			if (frame == 40) capture(dir + "/povoado_" + town + "_" + key + ".png");
			if (frame == 42) {
				PixelScene.uiCamera.visible = true;
				Camera.main.zoom(PixelScene.defaultZoom);
				for (Mob m : Dungeon.level.mobs) {
					if (m instanceof Towns.TownFolk && ((Towns.TownFolk) m).folk().quest != null) {
						((Towns.TownFolk) m).talk(Dungeon.hero);
						break;
					}
				}
			}
			if (frame == 60) {
				capture(dir + "/povoado_" + town + "_" + key + "_missao.png");
				closeAll();
				town++;
				frame = 0;
				wait = 0;
				asked = false;
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa povoados: " + e);
			AutoTest.finish();
		}
	}

	private static void capture(String path) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
