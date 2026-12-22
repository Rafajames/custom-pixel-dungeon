package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.PowerCore;
import com.qsr.customspd.james.Treasure;
import com.qsr.customspd.james.WndPowers;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndTitledMessage;
import com.qsr.customspd.windows.WndUseItem;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.utils.Point;

import java.util.Arrays;

/**
 * Prévia do Lutador (teste automático com JAMES_VITRINE=lutador): o menu de poderes na Faixa do
 * Campeão, as fichas, e cada poder usado num rato, quadro a quadro.
 */
public class FistShow {

	public static final boolean ON = "lutador".equals(System.getenv("JAMES_VITRINE"));

	private static final String[] SCENES = {"punho", "rajada", "tornado", "contra", "arremesso", "aura"};
	private static final int[] POWER = {0, 1, 3, 45, 46, 8};
	private static final int W = 9, H = 5, ZOOM = 3, LENGTH = 110;

	private static int step = -1, frame = 0, x0 = -1, y0, wait = 0;
	private static String dir;
	private static Window wnd;

	public static void frame(String d) {
		dir = d;
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		Treasure belt = Treasure.of(hero, Treasure.ChampionBelt.class);
		Fists book = Fists.of(hero);
		if (step < 0) {
			Game.fixedStep = 1 / 30f;
			if (belt == null || book == null) {
				AutoTest.log("FALHA previa lutador: sem faixa ou sem energia (classe " + hero.heroClass + ")");
				AutoTest.finish();
				return;
			}
			if (!findArea(l)) {
				AutoTest.log("FALHA previa lutador: sem área aberta no andar " + Dungeon.levelName);
				AutoTest.finish();
				return;
			}
			Arrays.fill(l.visited, true);
			step = 0;
			frame = 0;
		}
		hero.HP = hero.HT;
		frame++;
		try {
			if (step == 0) {
				windows(hero, belt);
				return;
			}
			int s = step - 1;
			if (s >= SCENES.length) {
				Game.fixedStep = 0;
				AutoTest.log("OK previa lutador " + SCENES.length + " cenas");
				AutoTest.finish();
				return;
			}
			scene(s, hero, l, book);
		} catch (Throwable e) {
			AutoTest.log("FALHA previa lutador etapa " + step + ": " + e);
			for (int i = 0; i < Math.min(5, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			step++;
			frame = 0;
		}
	}

	private static WndPowers menu(Treasure belt, Hero hero, boolean info) {
		return new WndPowers(belt, hero, new WndPowers.Top() {
			@Override public String label() { return "Golpe do Campeão (40%)"; }
			@Override public void run(Hero h) {}
		}, info);
	}

	/** as janelas: menu (nível 25: faixas 5 e 6 apagadas), o "i", os poderes novos, as luvas, menu completo e talentos */
	private static void windows(Hero hero, Treasure belt) {
		if (frame == 2) hero.lvl = 25;
		if (frame == 10) show(menu(belt, hero, false));
		if (frame == 40) shot("lutador_1_menu");
		if (frame == 42) show(menu(belt, hero, true));
		if (frame == 70) shot("lutador_2_info");
		if (frame == 72) show(new WndTitledMessage(new Image(com.qsr.customspd.assets.Asset.getAssetFilePath(Fists.icon(45))),
				Fists.title(45), Fists.describe(45)));
		if (frame == 100) shot("lutador_3_contra_ataque");
		if (frame == 102) show(new WndTitledMessage(new Image(com.qsr.customspd.assets.Asset.getAssetFilePath(Fists.icon(46))),
				Fists.title(46), Fists.describe(46)));
		if (frame == 130) shot("lutador_4_arremesso");
		if (frame == 132) {
			if (hero.belongings.weapon != null) {
				((com.qsr.customspd.items.weapon.Weapon) hero.belongings.weapon).level(3);
				show(new WndUseItem(null, (com.qsr.customspd.items.Item) hero.belongings.weapon));
			}
		}
		if (frame == 160) shot("lutador_5_luvas");
		if (frame == 162) {
			hero.lvl = 45;
			show(menu(belt, hero, false));
		}
		if (frame == 190) shot("lutador_6_menu_completo");
		if (frame == 192) show(new com.qsr.customspd.windows.WndHero());
		if (frame == 220) shot("lutador_7_heroi");
		if (frame == 222) {
			closeAll();
			com.qsr.customspd.items.Item.updateQuickslot();
		}
		if (frame == 230) shot("lutador_8_barra");
		if (frame == 232) show(new com.qsr.customspd.windows.WndChooseSubclass(new com.qsr.customspd.items.TengusMask(), hero));
		if (frame == 260) shot("lutador_9_subclasses");
		if (frame == 262) show(new com.qsr.customspd.windows.WndChooseAbility(new com.qsr.customspd.items.KingsCrown(), null, hero));
		if (frame == 290) shot("lutador_10_habilidades");
		if (frame == 292) {
			closeAll();
			PowerCore core = PowerCore.of(hero);
			if (core != null) core.setQuick(46);
		}
		if (frame == 320) shot("lutador_11_botao_de_acao");
		if (frame == 322) {
			closeAll();
			step++;
			frame = 0;
		}
	}

	private static void scene(int s, Hero hero, Level l, Fists book) {
		int row = y0 + H / 2, left = x0 + 2;
		String name = SCENES[s];
		if (frame == 1) {
			closeAll();
			setup(l, hero, row, left);
			book.gain(100);
			if (name.equals("arremesso")) {
				rat(cell(left + 1, row), false);
				rat(cell(left + 3, row), false);
			} else if (name.equals("contra")) {
				rat(cell(left + 1, row), true);
			} else if (name.equals("aura")) {
				rat(cell(left + 2, row), false);
			} else {
				rat(cell(left + 1, row), false);
			}
			Dungeon.observe();
			GameScene.updateFog();
		}
		hideUi();
		camera();
		if (frame == 15) {
			if (!hero.ready) {
				if (++wait < 300) {
					frame--;
					return;
				}
			}
			wait = 0;
			book.cast(hero, POWER[s], cell(left + 1, row));
		}
		if (frame >= 3 && frame % 2 == 1) capture(String.format("lutador_cena_%d_%s_%03d", s, name, (frame - 3) / 2));
		if (frame > LENGTH) {
			AutoTest.log("OK previa lutador cena " + name);
			step++;
			frame = 0;
		}
	}

	private static void rat(int c, boolean angry) {
		Rat r = new Rat();
		r.pos = c;
		r.state = angry ? r.HUNTING : r.PASSIVE;
		GameScene.add(r);
		r.HT = r.HP = 999;
		if (angry) r.aggro(Dungeon.hero);
	}

	private static void setup(Level l, Hero hero, int row, int left) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (int dy = 0; dy < H; dy++) {
			for (int dx = 0; dx < W; dx++) {
				int c = cell(x0 + dx, y0 + dy);
				if (l.traps.get(c) != null) l.traps.remove(c);
				if (l.map[c] != Terrain.EMPTY) {
					Level.set(c, Terrain.EMPTY);
					GameScene.updateMap(c);
				}
			}
		}
		for (com.qsr.customspd.actors.blobs.Blob b : l.blobs.values()) b.fullyClear();
		hero.pos = cell(left, row);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
	}

	private static int cell(int x, int y) {
		return x + y * Dungeon.level.width();
	}

	private static boolean findArea(Level l) {
		int w = l.width();
		int best = -1, bestFree = -1;
		for (int y = 4; y + H + 3 < l.height(); y++) {
			for (int x = 3; x + W + 3 < w; x++) {
				int free = 0;
				for (int dy = -2; dy <= H + 1; dy++) {
					for (int dx = -2; dx <= W + 1; dx++) {
						int c = x + dx + (y + dy) * w;
						if (l.passable[c] && !l.solid[c] && !l.pit[c] && l.map[c] != Terrain.DOOR && l.map[c] != Terrain.OPEN_DOOR) free++;
					}
				}
				if (free > bestFree) {
					bestFree = free;
					best = x + y * w;
				}
			}
		}
		if (best < 0) return false;
		x0 = best % w;
		y0 = best / w;
		return true;
	}

	private static void show(Window w) {
		closeAll();
		wnd = w;
		GameScene.show(w);
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void hideUi() {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g == null) continue;
			if (g instanceof Window) ((Window) g).hide();
			else if (g.camera == PixelScene.uiCamera) g.visible = false;
		}
	}

	private static void camera() {
		float cx = (x0 + W / 2f + 0.5f) * DungeonTilemap.SIZE, cy = (y0 + H / 2f - 0.5f) * DungeonTilemap.SIZE;
		Camera.main.zoom(ZOOM);
		Camera.main.snapTo(cx, cy);
	}

	private static void shot(String name) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, -1, true);
		pixmap.dispose();
		AutoTest.log("OK previa lutador " + name);
	}

	private static void capture(String name) {
		float wx = (x0 - 1) * DungeonTilemap.SIZE, wy = (y0 - 2) * DungeonTilemap.SIZE;
		int ww = (W + 2) * DungeonTilemap.SIZE * ZOOM, hh = (H + 3) * DungeonTilemap.SIZE * ZOOM;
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
