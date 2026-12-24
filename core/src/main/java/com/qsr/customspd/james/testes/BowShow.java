package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Arrows;
import com.qsr.customspd.james.Besteiro;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.Treasure;
import com.qsr.customspd.james.WndBowPowers;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.weapon.SpiritBow;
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
 * Prévia do arco do Arqueiro (teste automático com JAMES_VITRINE=arco): o menu de poderes do arco,
 * a ficha do arco, e cada poder usado num rato, quadro a quadro.
 */
public class BowShow {

	public static final boolean ON = "arco".equals(System.getenv("JAMES_VITRINE"));

	private static final String[] SCENES = {"perfurante", "gelo", "chuva", "dragao", "marca", "salto", "vigilia", "torre"};
	private static final int[] POWER = {31, 35, 36, 37, 43, 44, 47, 48};
	private static final int W = 9, H = 5, ZOOM = 3, LENGTH = 110;

	private static int step = -1, frame = 0, x0 = -1, y0, wait = 0;
	private static String dir;
	private static Window wnd;

	public static void frame(String d) {
		dir = d;
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
		Fists book = Fists.of(hero);
		if (step < 0) {
			Game.fixedStep = 1 / 30f;
			if (bow == null || book == null) {
				AutoTest.log("FALHA previa arco: sem arco ou sem energia (classe " + hero.heroClass + ")");
				AutoTest.finish();
				return;
			}
			if (!findArea(l)) {
				AutoTest.log("FALHA previa arco: sem área aberta no andar " + Dungeon.levelName);
				AutoTest.finish();
				return;
			}
			Arrays.fill(l.visited, true);
			new Arrows(30).collect();
			step = 0;
			frame = 0;
		}
		hero.HP = hero.HT;
		frame++;
		try {
			if (step == 0) {
				windows(hero, bow);
				return;
			}
			int s = step - 1;
			if (s >= SCENES.length) {
				Game.fixedStep = 0;
				AutoTest.log("OK previa arco " + SCENES.length + " cenas");
				AutoTest.finish();
				return;
			}
			scene(s, hero, l, bow, book);
		} catch (Throwable e) {
			AutoTest.log("FALHA previa arco etapa " + step + ": " + e);
			for (int i = 0; i < Math.min(5, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			step++;
			frame = 0;
		}
	}

	/** as janelas: menu do arco (nível 25: faixas 5 e 6 ainda apagadas), o "i", um poder e a ficha do arco */
	private static void windows(Hero hero, SpiritBow bow) {
		if (frame == 2) hero.lvl = 25;
		//James (20/12): tocar na aljava é que abre o menu de poderes
		if (frame == 10) {
			Treasure.Quiver aljava = Arrows.quiver(hero);
			if (aljava != null) show(new WndUseItem(null, aljava));
		}
		if (frame == 40) shot("arco_1_menu");
		if (frame == 42) show(new WndBowPowers(bow, hero, true));
		if (frame == 70) shot("arco_2_info");
		if (frame == 72) show(new WndTitledMessage(new Image(com.qsr.customspd.assets.Asset.getAssetFilePath(Fists.icon(35))),
				Fists.title(35), Fists.describe(35)));
		if (frame == 100) shot("arco_3_flecha_de_gelo");
		if (frame == 102) show(new WndUseItem(null, bow));
		if (frame == 130) shot("arco_4_ficha_do_arco");
		if (frame == 132) {
			hero.lvl = 45;
			show(new WndBowPowers(bow, hero));
		}
		if (frame == 160) shot("arco_5_menu_completo");
		if (frame == 162) {
			closeAll();
			Treasure.Quiver q = Arrows.quiver(hero);
			if (q != null) show(new WndUseItem(null, q));
		}
		if (frame == 190) shot("arco_6_aljava");
		if (frame == 192) {
			closeAll();
			show(new com.qsr.customspd.windows.WndBag(hero.belongings.backpack));
		}
		if (frame == 220) shot("arco_7_mochila");
		if (frame == 222) {
			closeAll();
			show(new com.qsr.customspd.windows.WndChooseSubclass(new com.qsr.customspd.items.TengusMask(), hero));
		}
		if (frame == 250) shot("arco_8_subclasses");
		if (frame == 252) {
			closeAll();
			show(new com.qsr.customspd.windows.WndInfoSubclass(hero.heroClass, HeroSubClass.MARKSMAN));
		}
		if (frame == 280) shot("arco_9_sentinela");
		if (frame == 282) {
			closeAll();
			show(new com.qsr.customspd.windows.WndInfoSubclass(hero.heroClass, HeroSubClass.HUNTER));
		}
		if (frame == 310) shot("arco_10_artifice");
		if (frame == 312) {
			closeAll();
			hero.subClass = HeroSubClass.MARKSMAN;
			show(new WndBowPowers(bow, hero));
		}
		if (frame == 340) shot("arco_11_menu_sentinela");
		if (frame == 342) {
			closeAll();
			show(new WndTitledMessage(new Image(com.qsr.customspd.assets.Asset.getAssetFilePath(Fists.icon(Besteiro.VIGILIA))),
					Fists.title(Besteiro.VIGILIA), Fists.describe(Besteiro.VIGILIA)));
		}
		if (frame == 370) shot("arco_12_vigilia");
		if (frame == 372) {
			closeAll();
			hero.subClass = HeroSubClass.HUNTER;
			show(new WndBowPowers(bow, hero));
		}
		if (frame == 400) shot("arco_13_menu_artifice");
		if (frame == 402) {
			closeAll();
			show(new WndTitledMessage(new Image(com.qsr.customspd.assets.Asset.getAssetFilePath(Fists.icon(Besteiro.TORRE))),
					Fists.title(Besteiro.TORRE), Fists.describe(Besteiro.TORRE)));
		}
		if (frame == 430) shot("arco_14_torre");
		if (frame == 432) {
			closeAll();
			hero.subClass = HeroSubClass.NONE;
			step++;
			frame = 0;
		}
	}

	private static void scene(int s, Hero hero, Level l, SpiritBow bow, Fists book) {
		int row = y0 + H / 2, left = x0 + 1;
		if (frame == 1) {
			closeAll();
			setup(l, hero, row, left);
			book.gain(100);
			String name = SCENES[s];
			hero.subClass = name.equals("vigilia") ? HeroSubClass.MARKSMAN : name.equals("torre") ? HeroSubClass.HUNTER : HeroSubClass.NONE;
			if (name.equals("torre")) {
				rat(cell(left + 6, row - 1));
				rat(cell(left + 7, row + 1));
			} else if (name.equals("perfurante") || name.equals("dragao")) {
				rat(cell(left + 3, row));
				rat(cell(left + 5, row));
				rat(cell(left + 7, row));
			} else if (name.equals("chuva")) {
				rat(cell(left + 5, row));
				rat(cell(left + 6, row - 1));
				rat(cell(left + 6, row + 1));
			} else if (name.equals("salto")) {
				rat(cell(left + 5, row));
				hero.pos = cell(left + 4, row);
				hero.sprite.place(hero.pos);
			} else {
				rat(cell(left + 5, row));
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
			int target = SCENES[s].equals("chuva") ? cell(left + 6, row) : cell(left + (SCENES[s].equals("salto") ? 5 : 5), row);
			if (SCENES[s].equals("perfurante") || SCENES[s].equals("dragao")) target = cell(left + 7, row);
			if (SCENES[s].equals("torre")) target = cell(left + 2, row);
			book.cast(hero, POWER[s], target);
		}
		//gelo: um tiro comum depois, que não quebra o gelo
		if (SCENES[s].equals("gelo") && frame == 55 && hero.ready) {
			Char rat = Actor.findChar(cell(left + 5, row));
			if (rat != null) bow.knockArrow().cast(hero, rat.pos);
		}
		//vigília: um tiro comum parado, com o dobro do dano
		if (SCENES[s].equals("vigilia") && frame == 50 && hero.ready) {
			Char rat = Actor.findChar(cell(left + 5, row));
			if (rat != null) bow.knockArrow().cast(hero, rat.pos);
		}
		//torre: o herói espera e a besta do chão atira sozinha
		if (SCENES[s].equals("torre") && frame > 30 && frame % 12 == 0 && hero.ready) hero.rest(false);
		//marca: um tiro comum no marcado, para ver o dano maior
		if (SCENES[s].equals("marca") && frame == 55 && hero.ready) {
			Char rat = Actor.findChar(cell(left + 5, row));
			if (rat != null) bow.knockArrow().cast(hero, rat.pos);
		}
		if (frame >= 3 && frame % 2 == 1) capture(String.format("arco_cena_%d_%s_%03d", s, SCENES[s], (frame - 3) / 2));
		if (frame > LENGTH) {
			AutoTest.log("OK previa arco cena " + SCENES[s]);
			step++;
			frame = 0;
		}
	}

	private static void rat(int c) {
		Rat r = new Rat();
		r.pos = c;
		r.state = r.PASSIVE;
		GameScene.add(r);
		r.HT = r.HP = 999;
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

	static void shot(String d, String name) {
		dir = d;
		shot(name);
	}

	private static void shot(String name) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, -1, true);
		pixmap.dispose();
		AutoTest.log("OK previa arco " + name);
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
