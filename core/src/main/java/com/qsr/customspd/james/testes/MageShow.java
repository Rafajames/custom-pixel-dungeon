package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.armor.PlateArmor;
import com.qsr.customspd.items.weapon.melee.Sword;
import com.qsr.customspd.james.MageArt;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.windows.WndHero;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.utils.Point;

import java.util.Arrays;

/**
 * Vitrine "mago": a mesma cena com o Mago atual (0), a versão A (1) e a versão B (2), com a câmera parada:
 * parado, anda 5 casas até o gnoll, ataca, lê, e no fim troca de armadura, abre a ficha e chama uma imagem espelhada.
 */
public class MageShow {

	public static final boolean ON = "mago".equals(System.getenv("JAMES_VITRINE"));
	private static final int WALK = 40, HIT = 100, HIT2 = 135, READ = 170, LENGTH = 215, ZOOM = 6;
	private static final int ARMOR = 220, WND = 226, WND_SHOT = 236, MIRROR = 245, MIRROR_SHOT = 262, DIE = 264, END = 300;
	private static int mode = 0, frame = 0, wait = 0;
	private static Mob foe;
	private static Armor worn;

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		if (Vitrine.x0 < 0) {
			Game.fixedStep = 1 / 60f;
			HeroSprite.followCamera = false;
			if (!Vitrine.findArea(l)) {
				AutoTest.log("FALHA vitrine mago: area");
				AutoTest.finish();
				return;
			}
			worn = hero.belongings.armor;
		}
		if (mode > 2) {
			MageArt.mode = 0;
			Game.fixedStep = 0;
			AutoTest.log("OK vitrine mago");
			AutoTest.finish();
			return;
		}
		try {
			int row = Vitrine.y0 + Vitrine.H / 2, left = Vitrine.x0;
			hero.HP = hero.HT;
			if (frame == 0) {
				MageArt.mode = mode;
				hero.belongings.armor = worn;
				for (Mob m : l.mobs.toArray(new Mob[0])) {
					m.destroy();
					if (m.sprite != null) m.sprite.killAndErase();
				}
				for (com.qsr.customspd.items.Heap h : new java.util.ArrayList<>(l.heaps.valueList())) h.destroy();
				for (int y = -1; y < Vitrine.H + 1; y++) for (int x = -1; x < Vitrine.W + 1; x++) {
					int c = Vitrine.cell(left + x, Vitrine.y0 + y);
					if (l.traps.get(c) != null) l.traps.remove(c);
					if (l.map[c] != Terrain.EMPTY && y >= 0 && y < Vitrine.H && x >= 0 && x < Vitrine.W) {
						Level.set(c, Terrain.EMPTY);
						GameScene.updateMap(c);
					}
				}
				hero.pos = Vitrine.cell(left + 1, row);
				((HeroSprite) hero.sprite).updateArmor();
				hero.sprite.place(hero.pos);
				hero.sprite.turnTo(hero.pos, hero.pos + 1);
				hero.sprite.idle();
				foe = new Gnoll();
				foe.HP = foe.HT = 5000;
				foe.pos = Vitrine.cell(left + 7, row);
				foe.state = foe.PASSIVE;
				GameScene.add(foe);
				l.occupyCell(foe);
				Vitrine.rat(Vitrine.cell(left + 6, row - 1));
				l.drop(new Sword(), Vitrine.cell(left + 3, row - 1)).sprite.drop();
				Arrays.fill(l.discoverable, true);
				Dungeon.observe();
				Arrays.fill(l.visited, true);
				GameScene.updateFog();
			}
			if (frame < WND || frame > WND_SHOT) Vitrine.hideUi();
			//segura a contagem até ele sair do lugar, para as três versões ficarem no mesmo tempo
			if (frame == WALK && hero.pos == Vitrine.cell(left + 1, row) && ++wait < 300) {
				if (hero.ready && hero.handle(Vitrine.cell(left + 6, row))) hero.next();
				return;
			}
			if ((frame == HIT || frame == HIT2) && hero.handle(foe.pos)) hero.next();
			if (frame == READ) ((HeroSprite) hero.sprite).read();
			if (frame == ARMOR) {
				hero.belongings.armor = new PlateArmor();
				((HeroSprite) hero.sprite).updateArmor();
			}
			if (frame == WND) {
				WndHero.lastIdx = 0;
				GameScene.show(new WndHero());
			}
			if (frame == MIRROR) {
				com.qsr.customspd.items.scrolls.ScrollOfMirrorImage.spawnImages(hero, 2);
			}
			if (frame == DIE) hero.sprite.die();
			float cx = (left + Vitrine.W / 2f) * DungeonTilemap.SIZE, cy = (row + 0.25f) * DungeonTilemap.SIZE;
			Camera.main.zoom(frame == ARMOR - 1 ? 5 : ZOOM);
			Camera.main.snapTo(cx, cy);
			if (frame >= 4 && frame < LENGTH && frame % 2 == 0) capture(dir, String.format("mago%d_%03d", mode, frame), left, row);
			if (frame == ARMOR - 2) { //zoom ímpar, em que o meio pixel da versão B não fecha certo
				Camera.main.zoom(5);
				Camera.main.snapTo(cx, cy);
			}
			if (frame == ARMOR - 1) full(dir, "mago" + mode + "_zoom5");
			if (frame == ARMOR + 4) capture(dir, "mago" + mode + "_placas", left, row);
			if (frame == MIRROR_SHOT) capture(dir, "mago" + mode + "_espelho", left, row);
			if (frame == DIE + 30) capture(dir, "mago" + mode + "_morto", left, row);
			if (frame == WND_SHOT) {
				full(dir, "mago" + mode + "_ficha");
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA vitrine mago " + mode + " quadro " + frame + ": " + e);
			for (int i = 0; i < Math.min(6, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			frame = END;
		}
		if (++frame > END) {
			frame = 0;
			wait = 0;
			mode++;
		}
	}

	private static void full(String dir, String name) {
		Pixmap all = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), all, 6, true);
		all.dispose();
	}

	/** recorte da cena: 9 casas de largura e 3 de altura */
	private static void capture(String dir, String name, int left, int row) {
		Point p = Camera.main.cameraToScreen(left * DungeonTilemap.SIZE, (row - 1.5f) * DungeonTilemap.SIZE);
		float k = Gdx.graphics.getBackBufferWidth() / (float) Game.width;
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		int x = Math.max(0, Math.round(p.x * k)), w = Math.min(bw - x, Math.round(Vitrine.W * 16 * ZOOM * k));
		int h = Math.round(3 * 16 * ZOOM * k), y = Math.max(0, bh - Math.round(p.y * k) - h);
		Pixmap pixmap = Pixmap.createFromFrameBuffer(x, y, w, Math.min(bh - y, h));
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, 6, true);
		pixmap.dispose();
	}
}
