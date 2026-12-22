package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.WndRegion;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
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

	public static final boolean ON = "chefes".equals(System.getenv("JAMES_VITRINE")) || "chefes2".equals(System.getenv("JAMES_VITRINE"));
	/** chefes2: só a Rainha Aranha, o Mímico no cofre e os chefes errantes */
	static final boolean NEW_ONLY = "chefes2".equals(System.getenv("JAMES_VITRINE"));
	private static boolean wanderDone = false;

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
			for (String f : Floors.path()) {
				String k = Bosses.themeKind(f);
				if (k != null && (!NEW_ONLY || k.equals("aranha") || k.equals("mimico"))) floors.add(f);
			}
			AutoTest.log("arenas por tema: " + floors.size());
		}
		if (at >= floors.size() && NEW_ONLY && !wanderDone) {
			wanderers(dir);
			return;
		}
		if (at >= floors.size()) {
			Game.fixedStep = 0;
			PixelScene.uiCamera.visible = true;
			AutoTest.log((floors.size() == (NEW_ONLY ? 2 : 21) ? "OK" : "FALHA") + " previa chefes " + floors.size());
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
	private static String wanderFloor = null;

	/** os três chefes errantes juntos, num andar do Abismo */
	private static void wanderers(String dir) {
		if (wanderFloor == null) {
			for (String f : Floors.path()) if ("demonio".equals(Bosses.wanderer(f)) && Floors.common(f)) { wanderFloor = f; break; }
			if (wanderFloor == null) { AutoTest.log("FALHA previa errantes: sem andar"); wanderDone = true; return; }
		}
		if (++wait > 3000) { AutoTest.log("FALHA previa errantes"); wanderDone = true; return; }
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
		if (!wanderFloor.equals(Dungeon.levelName)) {
			if (!asked) { asked = true; closeAll(); WndRegion.go(wanderFloor); }
			return;
		}
		frame++;
		try {
			if (frame == 5) {
				closeAll();
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY) { m.destroy(); if (m.sprite != null) m.sprite.killAndErase(); }
				}
				String[] kinds = {"demonio", "trevas", "maquina"};
				int[] offs = {-2, 0, 2};
				int w = Dungeon.level.width();
				int placed = 0;
				for (int i = 0; i < 3; i++) {
					int c = com.qsr.customspd.james.boss.BossMob.freeNearPublic(Dungeon.hero.pos - 2 * w + offs[i]);
					if (c < 0) continue;
					com.qsr.customspd.james.boss.RareMobs.Wanderer m = com.qsr.customspd.james.boss.RareMobs.Wanderer.make(kinds[i]);
					m.pos = c;
					m.state = m.PASSIVE;
					GameScene.add(m);
					placed++;
				}
				AutoTest.log((placed == 3 ? "OK" : "FALHA") + " errantes no andar " + Floors.number(wanderFloor));
			}
			if (frame == 20) {
				Arrays.fill(Dungeon.level.visited, true);
				Arrays.fill(Dungeon.level.heroFOV, true);
				GameScene.updateFog();
			}
			if (frame >= 20 && frame <= 40) {
				PixelScene.uiCamera.visible = false;
				for (Gizmo g : Game.scene().snapshot()) {
					if (g != null && g.camera == PixelScene.uiCamera && g.visible) { g.visible = false; hidden.add(g); }
				}
				Arrays.fill(Dungeon.level.heroFOV, true);
				for (Mob m : Dungeon.level.mobs) if (m.sprite != null) m.sprite.visible = true;
				Camera.main.zoom(PixelScene.defaultZoom * 1.5f);
				float s = DungeonTilemap.SIZE;
				int w = Dungeon.level.width();
				Camera.main.snapTo((Dungeon.hero.pos % w + 0.5f) * s, (Dungeon.hero.pos / w - 0.5f) * s);
			}
			if (frame == 40) {
				capture(dir + "/chefe_errantes.png");
				next();
				at = floors.size();
				wanderDone = true;
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa errantes: " + e);
			wanderDone = true;
		}
	}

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
