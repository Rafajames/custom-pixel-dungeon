package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.Merchant;
import com.qsr.customspd.james.Portal;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.Vila;
import com.qsr.customspd.james.WndQuestBoard;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.levels.PovoadoLevel;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndMessage;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

/**
 * Prévia e conferência das outras quatro vilas (JAMES_VITRINE=vilas): caminho até todo mundo, foto do mapa inteiro, entrar em
 * cada casa tocando no telhado (foto), quadro de avisos e o fim das estradas.
 */
public class VilasShow {

	public static final boolean ON = "vilas".equals(System.getenv("JAMES_VITRINE"));

	private static final int HOUSE = 75;

	private static int town = 1, frame = 0, wait = 0;
	private static boolean started = false, asked = false;

	public static boolean busy() {
		return ON && started;
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void expect(Class<?> type) {
		for (Gizmo g : Game.scene().snapshot()) if (type.isInstance(g)) return;
		throw new IllegalStateException(type.getSimpleName() + " not open");
	}

	private static void place(Hero hero, int cell) {
		closeAll();
		hero.interrupt();
		hero.pos = cell;
		hero.sprite.place(cell);
		Dungeon.observe();
		GameScene.updateFog();
		Camera.main.snapTo(hero.sprite.center());
	}

	private static void tap(Hero hero, int cell) {
		if (!hero.handle(cell)) throw new IllegalStateException("touch ignored");
		hero.next();
	}

	/** esconde os botões e textos na foto do mapa inteiro */
	private static void interfaceVisible(boolean on) {
		for (Gizmo g : Game.scene().snapshot()) if (g.camera() == PixelScene.uiCamera) g.visible = on;
	}

	private static void fail(String why) {
		throw new IllegalStateException(why);
	}

	public static void frame(String dir) {
		started = true;
		Game.fixedStep = 1 / 30f;
		String key = town < Towns.KEYS.length ? Towns.KEYS[town] : "";
		try {
			if (++wait > 6000) fail("stopped");
			if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
			if (!key.equals(Dungeon.levelName)) {
				if (!asked) {
					asked = true;
					closeAll();
					WndRegion.go(key);
				}
				return;
			}
			final Hero hero = Dungeon.hero;
			PovoadoLevel level = (PovoadoLevel) Dungeon.level;
			Vila.Plan plan = level.plan();
			int w = level.width();
			frame++;
			if (frame == 10) {
				closeAll();
				if (hero.pos != level.cellOf('E')) fail("arrived at " + hero.pos % w + "," + hero.pos / w);
				PathFinder.buildDistanceMap(hero.pos, level.passable);
				boolean merchant = false, portal = false;
				for (Mob m : level.mobs) {
					merchant |= m instanceof Merchant;
					portal |= m instanceof Portal;
					int near = Integer.MAX_VALUE;
					for (int i : PathFinder.NEIGHBOURS8) near = Math.min(near, PathFinder.distance[m.pos + i]);
					if (near == Integer.MAX_VALUE) fail("no way to " + m.name());
				}
				if (!merchant || !portal) fail("merchant or portal missing");
				for (LevelTransition t : level.transitions) if (PathFinder.distance[t.cell()] == Integer.MAX_VALUE) fail("no way to the exit at " + t.cell());
				int folk = 0;
				for (Mob m : level.mobs) if (m instanceof Towns.TownFolk) folk++;
				for (Towns.Folk f : Towns.FOLK) if (f.town == town) folk--;
				if (folk != 0) fail("residents missing: " + folk);
			}
			if (frame == 20) capture(dir + "/" + key + "_chegada.png");
			if (frame == 22) interfaceVisible(false);
			if (frame >= 22 && frame < 40) {
				java.util.Arrays.fill(level.heroFOV, true);
				for (Mob m : level.mobs) if (m.sprite != null) m.sprite.visible = true;
				Camera.main.zoom(Math.min(Game.width / (w * 16f), Game.height / (level.height() * 16f)));
				Camera.main.snapTo(w * 8, level.height() * 8);
			}
			if (frame == 39) capture(dir + "/" + key + "_inteira.png");
			if (frame == 40) {
				interfaceVisible(true);
				Camera.main.zoom(PixelScene.defaultZoom);
				place(hero, level.cellOf('P') + 2 * w);
			}
			if (frame == 50) {
				capture(dir + "/" + key + "_praca.png");
				tap(hero, level.cellOf('Q'));
			}
			if (frame == 130) {
				expect(WndQuestBoard.class);
				closeAll();
			}
			//cada casa: parado na rua, um toque no telhado leva até a porta; depois, para dentro
			for (int i = 0; i < plan.houses().size(); i++) {
				int[] h = plan.houses().get(i);
				int door = h[4] + (h[1] + h[3] - 1) * w, at = frame - 135 - i * HOUSE;
				if (at == 0) {
					int out = door + w;
					place(hero, level.passable[out + w] ? out + w : out);
				}
				if (at == 4) tap(hero, h[0] + 1 + h[1] * w);
				if (at == 6 && hero.curAction == null && hero.pos != door) tap(hero, h[0] + 1 + h[1] * w);
				if (at == 25) capture(dir + "/" + key + "_casa_" + i + "_porta.png");
				if (at == 35) {
					if (hero.pos != door) fail("the roof of house " + i + " did not lead to the door: " + hero.pos % w + "," + hero.pos / w + " door " + door % w + "," + door / w);
					place(hero, door - w);
				}
				if (at == 65) capture(dir + "/" + key + "_casa_" + i + ".png");
			}
			int end = 135 + plan.houses().size() * HOUSE;
			int road = plan.roads.get(0);
			if (frame == end) place(hero, plan.at(road % w, road / w - 5) == '.' ? road - 5 * w : road - 5);
			if (frame == end + 4 || frame == end + 7) tap(hero, road);
			if (frame == end + 20) capture(dir + "/" + key + "_portao.png");
			if (frame == end + 80) {
				expect(WndMessage.class);
				closeAll();
				place(hero, level.cellOf('X') + 2 * w);
			}
			if (frame == end + 100) {
				capture(dir + "/" + key + "_descida.png");
				AutoTest.log("OK village " + key + ": everyone reachable, " + plan.houses().size() + " houses entered, board, road and stairs");
				frame = wait = 0;
				asked = false;
				if (++town == Towns.KEYS.length) AutoTest.finish();
			}
		} catch (Throwable e) {
			capture(dir + "/erro_" + key + ".png");
			AutoTest.log("FAIL village " + key + " at frame " + frame + ": " + e);
			frame = wait = 0;
			asked = false;
			if (++town >= Towns.KEYS.length) AutoTest.finish();
		}
	}

	private static void capture(String path) {
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
