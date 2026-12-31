package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroAction;
import com.qsr.customspd.items.food.MysteryMeat;
import com.qsr.customspd.james.QuestLine;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.WndQuestBoard;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.levels.PovoadoLevel;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

/** Prévia do quadro de avisos (JAMES_VITRINE=quadro): o herói anda até ele, abre, lê um aviso, aceita e volta à lista. */
public class BoardShow {

	public static final boolean ON = "quadro".equals(System.getenv("JAMES_VITRINE"));

	private static int frame = 0, wait = 0, town = 0;
	private static boolean started = false, asked = false;

	public static boolean busy() {
		return ON && started;
	}

	private static <T extends Gizmo> T window(Class<T> type) {
		for (Gizmo g : Game.scene().snapshot()) if (type.isInstance(g)) return type.cast(g);
		throw new IllegalStateException(type.getSimpleName() + " not open at frame " + frame);
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	public static void frame(String dir) {
		started = true;
		Game.fixedStep = 1 / 30f;
		try {
			if (++wait > 3000) throw new IllegalStateException("stopped at frame " + frame);
			if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
			if (!Towns.KEYS[town].equals(Dungeon.levelName)) {
				if (!asked) {
					asked = true;
					closeAll();
					WndRegion.go(Towns.KEYS[town]);
				}
				return;
			}
			final Hero hero = Dungeon.hero;
			if (town > 0) {
				town(dir, hero);
				return;
			}
			int w = Dungeon.level.width(), board = 12 + 16 * w;
			frame++;
			if (frame == 20) {
				closeAll();
				hero.pos = 14 + 18 * w;
				hero.sprite.place(hero.pos);
				Dungeon.observe();
				GameScene.updateFog();
				Camera.main.snapTo(hero.sprite.center());
			}
			if (frame == 40) {
				capture(dir + "/quadro_1_vila.png");
				//o toque de verdade no quadro: o herói anda e a janela abre sozinha
				if (!hero.handle(board)) throw new IllegalStateException("touch on the board ignored");
				hero.next();
			}
			if (frame == 120) {
				window(WndQuestBoard.class);
				if (!Dungeon.level.adjacent(hero.pos, board)) throw new IllegalStateException("hero did not walk to the board");
				capture(dir + "/quadro_2_lista.png");
				closeAll();
				WndQuestBoard.open(hero, 0, QuestLine.FISHER);
			}
			if (frame == 135) {
				capture(dir + "/quadro_3_aviso.png");
				choose(0);
			}
			if (frame == 145) {
				window(WndQuestBoard.class);
				if (!QuestLine.taken(hero, 0, QuestLine.FISHER)) throw new IllegalStateException("quest not accepted");
				closeAll();
				for (int id : new int[]{QuestLine.BAKER, QuestLine.FARMER, QuestLine.CANDLES}) {
					WndQuestBoard.open(hero, 0, id);
					choose(0);
				}
				com.qsr.customspd.james.Ending.state(hero).questsDone |= 1 << QuestLine.RUNIST;
				for (int i = 0; i < 3; i++) QuestLine.slain(new com.qsr.customspd.actors.mobs.Rat());
				new MysteryMeat().quantity(3).collect();
				closeAll();
				GameScene.show(new WndQuestBoard(hero));
			}
			if (frame == 160) {
				capture(dir + "/quadro_4_andamento.png");
				AutoTest.log("OK notice board: walked to it, read, accepted and followed the quests");
				next();
			}
		} catch (Throwable e) {
			AutoTest.log("FAIL notice board preview: " + e);
			AutoTest.finish();
		}
	}

	private static void next() {
		closeAll();
		if (++town == Towns.KEYS.length) AutoTest.finish();
		frame = wait = 0;
		asked = false;
	}

	/** os povoados: ninguém fica preso atrás do quadro, o toque abre a lista e aceitar vale para a missão da vila */
	private static void town(String dir, Hero hero) throws Exception {
		PovoadoLevel level = (PovoadoLevel) Dungeon.level;
		int board = level.cellOf('Q') + level.width();
		frame++;
		if (frame == 20) {
			closeAll();
			PathFinder.buildDistanceMap(level.cellOf('E'), level.passable);
			for (char c : "X1234567MP".toCharArray()) {
				int cell = level.cellOf(c);
				if (cell >= 0 && PathFinder.distance[cell] == Integer.MAX_VALUE) throw new IllegalStateException(c + " unreachable in " + Towns.KEYS[town]);
			}
			hero.pos = board + 2 * level.width() + 1;
			if (!level.passable[hero.pos]) throw new IllegalStateException("no room in front of the board of " + Towns.KEYS[town]);
			hero.sprite.place(hero.pos);
			Dungeon.observe();
			GameScene.updateFog();
			Camera.main.snapTo(hero.sprite.center());
		}
		if (frame == 40) {
			capture(dir + "/quadro_" + Towns.KEYS[town] + "_vila.png");
			if (!hero.handle(board)) throw new IllegalStateException("touch on the board ignored");
			hero.next();
		}
		if (frame == 100) {
			window(WndQuestBoard.class);
			capture(dir + "/quadro_" + Towns.KEYS[town] + "_lista.png");
			closeAll();
			int id = QuestLine.all(town)[0];
			WndQuestBoard.open(hero, town, id);
			choose(0);
			if (!QuestLine.taken(hero, town, id)) throw new IllegalStateException("quest not accepted in " + Towns.KEYS[town]);
			for (int q : QuestLine.all(town)) {
				closeAll();
				WndQuestBoard.open(hero, town, q);
			}
		}
		if (frame == 115) {
			capture(dir + "/quadro_" + Towns.KEYS[town] + "_aviso.png");
			AutoTest.log("OK notice board of " + Towns.KEYS[town]);
			next();
		}
	}

	/** aperta uma opção do aviso aberto, como o toque do jogador */
	private static void choose(int index) throws Exception {
		WndOptions w = window(WndOptions.class);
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
