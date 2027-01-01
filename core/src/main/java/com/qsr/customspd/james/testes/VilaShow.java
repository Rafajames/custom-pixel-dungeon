package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.james.Vila;
import com.qsr.customspd.james.Villager;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.james.WndShop;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

/**
 * Prévia e conferência da vila inicial grande (JAMES_VITRINE=vila): foto do mapa inteiro fechado, o herói anda até a taverna e
 * compra, entra em cada casa (foto) e sai pelas duas estradas.
 */
public class VilaShow {

	public static final boolean ON = "vila".equals(System.getenv("JAMES_VITRINE"));

	/** dentro de cada casa, perto da porta */
	private static final int[][] INSIDE = {{11, 12}, {22, 34}, {39, 26}, {9, 33}, {43, 16}, {31, 35}, {13, 21}, {43, 33}};
	private static final int[][] ROADS = {{26, 48}, {53, 18}};

	private static int frame = 0, wait = 0;
	private static boolean started = false, asked = false;

	public static boolean busy() {
		return ON && started;
	}

	private static boolean shown(Class<?> type) {
		for (Gizmo g : Game.scene().snapshot()) if (type.isInstance(g)) return true;
		return false;
	}

	private static void expect(Class<?> type) {
		if (!shown(type)) throw new IllegalStateException(type.getSimpleName() + " not open at frame " + frame);
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void place(Hero hero, int x, int y) {
		closeAll();
		hero.interrupt();
		hero.pos = Vila.cell(x, y);
		hero.sprite.place(hero.pos);
		Dungeon.observe();
		GameScene.updateFog();
		Camera.main.snapTo(hero.sprite.center());
	}

	private static void tap(Hero hero, int cell) {
		if (!hero.handle(cell)) throw new IllegalStateException("touch ignored at frame " + frame);
		hero.next();
	}

	private static Mob find(Class<?> who) {
		for (Mob m : Dungeon.level.mobs) if (who.isInstance(m)) return m;
		throw new IllegalStateException(who.getSimpleName() + " missing");
	}

	public static void frame(String dir) {
		started = true;
		Game.fixedStep = 1 / 30f;
		try {
			if (++wait > 6000) throw new IllegalStateException("stopped at frame " + frame);
			if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
			if (!"Town".equals(Dungeon.levelName)) {
				if (!asked) {
					asked = true;
					closeAll();
					WndRegion.go("Town");
				}
				return;
			}
			final Hero hero = Dungeon.hero;
			frame++;
			if (frame == 10) {
				if (!Vila.on(Dungeon.level)) throw new IllegalStateException("not the big village");
				if (hero.pos != Vila.cell(Vila.ARRIVE_X, Vila.ARRIVE_Y)) throw new IllegalStateException("arrived at " + hero.pos);
				closeAll();
				PathFinder.buildDistanceMap(hero.pos, Dungeon.level.passable);
				for (Mob m : Dungeon.level.mobs) if (m instanceof NPC) {
					int near = Integer.MAX_VALUE;
					for (int i : PathFinder.NEIGHBOURS8) near = Math.min(near, PathFinder.distance[m.pos + i]);
					if (near == Integer.MAX_VALUE) throw new IllegalStateException("no way to " + m.name());
				}
				for (LevelTransition t : Dungeon.level.transitions) {
					if (PathFinder.distance[t.cell()] == Integer.MAX_VALUE) throw new IllegalStateException("no way to the exit at " + t.cell());
				}
			}
			if (frame == 20) capture(dir + "/vila_1_praca.png");
			if (frame == 22) PixelScene.uiCamera.visible = false;
			if (frame >= 22 && frame < 40) {
				java.util.Arrays.fill(Dungeon.level.heroFOV, true);
				for (Mob m : Dungeon.level.mobs) if (m.sprite != null) m.sprite.visible = true;
				float z = Math.min(Game.width / (Vila.WIDTH * 16f), Game.height / (Vila.HEIGHT * 16f));
				Camera.main.zoom(z);
				Camera.main.snapTo(Vila.WIDTH * 8, Vila.HEIGHT * 8);
			}
			if (frame == 39) capture(dir + "/vila_2_inteira.png");
			if (frame == 40) {
				PixelScene.uiCamera.visible = true;
				Camera.main.zoom(PixelScene.defaultZoom);
				place(hero, 26, 15);
				//tocar no telhado leva à porta; depois, falar com o Taverneiro por cima do balcão
				tap(hero, Vila.cell(28, 5));
			}
			if (frame == 44) capture(dir + "/vila_3_porta.png");
			if (frame == 130) {
				if (hero.pos != Vila.cell(27, 12)) throw new IllegalStateException("the roof did not lead to the door: " + hero.pos);
				tap(hero, find(Villager.Innkeeper.class).pos);
			}
			if (frame == 220) {
				expect(WndOptions.class);
				capture(dir + "/vila_4_taverneiro.png");
				choose(0);
			}
			if (frame == 235) {
				expect(WndShop.class);
				capture(dir + "/vila_5_loja_da_taverna.png");
				closeAll();
			}
			if (frame == 240) capture(dir + "/vila_6_taverna.png");
			if (frame == 245) {
				place(hero, 43, 16);
				tap(hero, find(Villager.Baker.class).pos);
			}
			if (frame == 330) {
				expect(WndOptions.class);
				choose(1);
			}
			if (frame == 345) {
				expect(WndShop.class);
				capture(dir + "/vila_7_loja_da_padaria.png");
				closeAll();
			}
			for (int i = 0; i < INSIDE.length; i++) {
				if (frame == 350 + i * 30) place(hero, INSIDE[i][0], INSIDE[i][1]);
				if (frame == 375 + i * 30) capture(dir + "/vila_casa_" + i + ".png");
			}
			int out = 350 + INSIDE.length * 30;
			for (int i = 0; i < ROADS.length; i++) {
				if (frame == out + i * 150) {
					place(hero, i == 0 ? 26 : 45, i == 0 ? 39 : 18);
					tap(hero, Vila.cell(ROADS[i][0], ROADS[i][1]));
				}
				//o caminho guardado de antes do teletransporte do teste atrapalha o primeiro toque: toca de novo, como o jogador faria
				if (frame == out + 5 + i * 150 && hero.pos == Vila.cell(i == 0 ? 26 : 45, i == 0 ? 39 : 18)) tap(hero, Vila.cell(ROADS[i][0], ROADS[i][1]));
				if (frame == out + 20 + i * 150) capture(dir + "/vila_portao_" + i + ".png");
				if (frame == out + 140 + i * 150) {
					expect(WndMessage.class);
					capture(dir + "/vila_saida_" + i + ".png");
					closeAll();
				}
			}
			if (frame == out + 300) {
				AutoTest.log("OK big village: walked into the houses, both sellers open, both roads reached");
				AutoTest.finish();
			}
		} catch (Throwable e) {
			capture(dir + "/vila_erro.png");
			AutoTest.log("FAIL big village: " + e);
			AutoTest.finish();
		}
	}

	private static void choose(int index) throws Exception {
		WndOptions w = null;
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof WndOptions) w = (WndOptions) g;
		w.hide();
		java.lang.reflect.Method m = w.getClass().getDeclaredMethod("onSelect", int.class);
		m.setAccessible(true);
		m.invoke(w, index);
	}

	private static void capture(String path) {
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
