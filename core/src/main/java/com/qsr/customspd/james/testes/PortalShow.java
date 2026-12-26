package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.Portal;
import com.qsr.customspd.james.Regions;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

import java.util.Arrays;

/**
 * Prévia dos portais (JAMES_VITRINE=portais): em cada povoado e no andar de um chefe, o herói anda até o portal, entra
 * nele e sai no lugar seguinte. Também confere que a viagem termina no andar certo e que o herói volta inteiro.
 */
public class PortalShow {

	public static final boolean ON = "portais".equals(System.getenv("JAMES_VITRINE"));

	private static final int WALK = 45, TOUCH = 110, ENTER = 116;
	private static boolean started, asked;
	private static int stop = 0, frame = 0, wait = 0, shot = 0;
	private static Portal portal;

	public static boolean busy() {
		return ON && started;
	}

	/** vila, os quatro povoados e o andar do chefe da região 2 */
	private static String place(int i) {
		return i < Towns.KEYS.length ? Towns.KEYS[i] : i == Towns.KEYS.length ? Regions.floor(Regions.BOSS[1]) : null;
	}

	public static void frame(String dir) {
		started = true;
		Game.fixedStep = 1 / 30f;
		if (entering()) {
			tail(dir);
			return;
		}
		arrived();
		String key = place(stop);
		if (key == null) {
			Game.fixedStep = 0;
			AutoTest.log("OK previa portais");
			AutoTest.finish();
			return;
		}
		if (++wait > 3000) {
			AutoTest.log("FALHA previa portais: parado em " + key + " quadro " + frame);
			AutoTest.finish();
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
		if (!key.equals(Dungeon.levelName)) {
			if (stop == 0 && !asked) {
				asked = true;
				closeAll();
				WndRegion.go(key);
			}
			return;
		}
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		frame++;
		if (frame == 10) {
			closeAll();
			if (stop > 0) AutoTest.log((hero.sprite.visible && hero.sprite.scale.x == 1 ? "OK " : "FALHA ") + "portal levou a " + key);
			portal = null;
			for (Mob m : l.mobs) if (m instanceof Portal) portal = (Portal) m;
			if (portal == null) {
				for (Mob m : l.mobs.toArray(new Mob[0])) {
					m.destroy();
					if (m.sprite != null) m.sprite.killAndErase();
				}
				portal = new Portal();
				portal.gate = 2;
				portal.pos = open(l);
				GameScene.add(portal);
			}
			hero.pos = start(l);
			hero.sprite.place(hero.pos);
			Dungeon.observe();
		}
		if (frame < 10) return;
		hero.HP = hero.HT;
		Arrays.fill(l.visited, true);
		GameScene.updateFog();
		portal.sprite.visible = true;
		for (Gizmo g : Game.scene().snapshot()) if (g != null && !(g instanceof Window) && g.camera == PixelScene.uiCamera) g.visible = false;
		Camera.main.zoom(5);
		Camera.main.snapTo((portal.pos % l.width() + 0.5f) * DungeonTilemap.SIZE, (portal.pos / l.width() + 1) * DungeonTilemap.SIZE);
		if (frame == WALK) GameScene.handleCell(portal.pos + l.width());
		if (frame == TOUCH) {
			AutoTest.log((l.adjacent(hero.pos, portal.pos) ? "OK " : "FALHA ") + "ao lado do portal em " + key);
			portal.interact(hero);
		}
		if (frame == TOUCH + 3) closeAll();
		if (frame == ENTER) {
			String next = place(stop + 1);
			stop++;
			wait = 0;
			if (next == null) next = Towns.KEYS[2];
			Portal.travel(next);
			ending = next;
		}
		if (frame >= 20 && (frame < TOUCH || frame > TOUCH + 4)) grab(dir);
	}

	private static String ending;

	/** segue gravando a entrada: o andar ainda é o de antes */
	private static boolean entering() {
		return ON && ending != null && Game.scene() instanceof GameScene && Dungeon.level != null && !ending.equals(Dungeon.levelName);
	}

	private static void tail(String dir) {
		grab(dir);
		if (++frame > ENTER + 200) {
			AutoTest.log("FALHA previa portais em " + ending);
			AutoTest.finish();
		}
	}

	private static void arrived() {
		if (ending == null || !(Game.scene() instanceof GameScene)) return;
		ending = null;
		frame = 0;
	}

	private static int open(Level l) {
		int best = -1, free = -1;
		for (int c = l.width() * 3; c < l.length() - l.width() * 6; c++) {
			if (!l.passable[c] || l.solid[c] || l.getTransition(c) != null) continue;
			int n = 0;
			for (int dy = -2; dy <= 5; dy++) for (int dx = -3; dx <= 3; dx++) if (c % l.width() + dx > 0 && c % l.width() + dx < l.width() - 1 && l.passable[c + dx + dy * l.width()]) n++;
			if (n > free) {
				free = n;
				best = c;
			}
		}
		return best;
	}

	/** casa a quatro passos da frente do portal, de preferência embaixo dele */
	private static int start(Level l) {
		int door = portal.pos + l.width();
		PathFinder.buildDistanceMap(door, l.passable, 6);
		int best = door, score = -1;
		for (int c = 0; c < l.length(); c++) {
			if (PathFinder.distance[c] == Integer.MAX_VALUE || l.findMob(c) != null) continue;
			int dy = c / l.width() - door / l.width(), dx = Math.abs(c % l.width() - door % l.width());
			int s = PathFinder.distance[c] > 4 || dy < 0 ? 0 : PathFinder.distance[c] * 4 + dy - (dx == 3 ? 0 : 2);
			if (s > score) {
				score = s;
				best = c;
			}
		}
		return best;
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void grab(String dir) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight(), w = 720, h = 720;
		Pixmap p = Pixmap.createFromFrameBuffer((bw - w) / 2, (bh - h) / 2, w, h);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + String.format("portal_%04d", shot++) + ".png"), p, 1, true);
		p.dispose();
	}
}
