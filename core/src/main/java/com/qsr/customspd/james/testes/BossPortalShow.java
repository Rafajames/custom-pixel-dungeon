package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.YogDzewa;
import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.Portal;
import com.qsr.customspd.james.Regions;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.james.WndWorld;
import com.qsr.customspd.james.boss.BossMob;
import com.qsr.customspd.james.boss.Bosses;
import com.qsr.customspd.james.boss.Props;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/**
 * Portal de volta para a vila depois do mini chefe (JAMES_VITRINE=portalchefe): grava a luta acabando, o portal, a vila e
 * a volta ao mesmo andar; depois vence o chefe de cada arena e o da última região e confere o portal em todas.
 */
public class BossPortalShow {

	public static final boolean ON = "portalchefe".equals(System.getenv("JAMES_VITRINE"));

	private static boolean started;
	private static ArrayList<String> floors;
	private static int step = 0, frame = 0, wait = 0, shot = 0, at = 0, good = 0;
	private static String going;

	public static boolean busy() {
		return ON && started;
	}

	public static void frame(String dir) {
		started = true;
		Game.fixedStep = 1 / 30f;
		if (floors == null) {
			floors = new ArrayList<>();
			for (String f : Floors.path()) if (Bosses.arenaFloor(f)) floors.add(f);
			floors.add(Regions.floor(Regions.BOSS[Regions.COUNT - 1]));
			go(floors.get(0));
			return;
		}
		if (++wait > 3000) {
			AutoTest.log("FALHA portal do chefe: parado em " + Dungeon.levelName + " passo " + step + " arena " + at);
			AutoTest.finish();
			return;
		}
		boolean ready = Game.scene() instanceof GameScene && Dungeon.level != null && Dungeon.hero != null && Dungeon.hero.sprite != null;
		if (going != null && (!ready || !going.equals(Dungeon.levelName))) {
			if (ready && step < 100) grab(dir);
			return;
		}
		if (!ready) return;
		if (going != null) {
			going = null;
			frame = 0;
			if (step < 100) step++;
		}
		frame++;
		Dungeon.hero.HP = Dungeon.hero.HT;
		try {
			if (step < 100) film(dir);
			else checkAll();
		} catch (Throwable e) {
			AutoTest.log("FALHA portal do chefe: " + e + " " + (e.getStackTrace().length > 0 ? e.getStackTrace()[0] : ""));
			AutoTest.finish();
		}
	}

	private static void film(String dir) {
		Hero hero = Dungeon.hero;
		Portal p = portal();
		if (step == 1) { //a arena, o chefe caindo, o portal
			if (frame == 5) ((BossFloor) Dungeon.level).enterArena(false);
			if (frame == 12) closeAll();
			if (frame == 45) for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m instanceof BossMob) m.die(null);
			if (frame == 110 && p != null) GameScene.handleCell(p.pos);
			if (frame == 150 && p != null) {
				closeAll();
				p.interact(hero);
			}
			if (frame == 215) {
				Window w = window();
				AutoTest.log((w instanceof Portal.WndHome ? "OK " : "FALHA ") + "janela do portal de volta");
				closeAll();
				if (p != null) p.interact(hero);
			}
			if (frame == 218) {
				closeAll();
				leave(Towns.KEYS[0]);
			}
			if (frame >= 20) grab(dir);
		} else if (step == 2) { //a vila: o portal dela e o mapa
			if (frame == 5) closeAll();
			if (frame == 40) GameScene.handleCell(p.pos);
			if (frame == 160) {
				closeAll();
				p.interact(hero);
			}
			if (frame == 205) {
				AutoTest.log((window() instanceof WndWorld ? "OK " : "FALHA ") + "portal da vila abre o mapa");
				((WndWorld) window()).travel();
			}
			if (frame == 270) {
				Window w = window();
				if (w instanceof WndRegion) {
					going = floors.get(0);
					((WndRegion) w).travel();
				} else AutoTest.log("FALHA o mapa não abriu a região");
			}
			if (frame >= 10) grab(dir);
		} else { //de volta ao mesmo andar
			if (frame == 30) {
				check("na volta pelo mapa");
			}
			if (frame > 5) grab(dir);
			if (frame == 75) {
				step = 100;
				at = 1;
				go(floors.get(1));
			}
		}
	}

	private static void checkAll() {
		if (frame == 5) {
			closeAll();
			Level l = Dungeon.level;
			if (l instanceof BossFloor) ((BossFloor) l).enterArena(false);
			else l.seal();
		}
		//o Lich se levanta de novo enquanto a urna dele está inteira
		if (frame == 15 && Dungeon.level instanceof BossFloor) for (Mob u : ((BossFloor) Dungeon.level).props(Props.Urn.class)) u.die(null);
		if (frame == 20) for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m instanceof BossMob || m instanceof YogDzewa) m.die(null);
		if (frame < 40) return;
		if (check("arena " + Floors.number(Dungeon.levelName))) good++;
		closeAll();
		if (++at < floors.size()) {
			go(floors.get(at));
			return;
		}
		AutoTest.log((good == floors.size() - 1 && good == 21 ? "OK " : "FALHA ") + "portal de volta em " + good + " de " + (floors.size() - 1));
		Game.fixedStep = 0;
		AutoTest.finish();
	}

	/** um portal só, para a vila da região, que o herói alcança e que não fecha o caminho até as escadas */
	static boolean check(String when) {
		Level l = Dungeon.level;
		int count = 0;
		Portal p = null;
		for (Mob m : l.mobs) if (m instanceof Portal) {
			count++;
			p = (Portal) m;
		}
		int n = Floors.number(Dungeon.levelName), region = 0;
		while (n > Regions.BOSS[region]) region++;
		boolean ok = count == 1 && p.home == region && p.sprite != null, path = ok;
		if (ok) {
			boolean[] walk = l.passable.clone();
			walk[p.pos] = false;
			PathFinder.buildDistanceMap(Dungeon.hero.pos, walk);
			boolean beside = false;
			for (int s : PathFinder.NEIGHBOURS8) if (PathFinder.distance[p.pos + s] != Integer.MAX_VALUE) beside = true;
			path = beside;
			if (l instanceof BossFloor) for (LevelTransition t : l.transitions) if (PathFinder.distance[t.cell()] == Integer.MAX_VALUE) path = false;
		}
		AutoTest.log((ok && path ? "OK" : "FALHA") + " portal de volta " + when + ": portais=" + count + " vila=" + (p == null ? "?" : p.home) + " caminho=" + path);
		return ok && path;
	}

	private static Portal portal() {
		for (Mob m : Dungeon.level.mobs) if (m instanceof Portal) return (Portal) m;
		return null;
	}

	private static Window window() {
		Window last = null;
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) last = (Window) g;
		return last;
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void leave(String floor) {
		going = floor;
		wait = 0;
		Portal.travel(floor);
	}

	private static void go(String floor) {
		going = floor;
		wait = 0;
		WndRegion.go(floor);
	}

	private static void grab(String dir) {
		if (Camera.main == null) return;
		Pixmap p = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + String.format("volta_%04d", shot++) + ".png"), p, 1, true);
		p.dispose();
	}
}
