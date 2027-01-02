package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.armor.PlateArmor;
import com.qsr.customspd.items.scrolls.ScrollOfMirrorImage;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.HeroArt;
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
 * Vitrine "herois": cada herói redesenhado na mesma cena, com a câmera parada: parado, anda 3 casas até o gnoll e ataca.
 * No fim troca de armadura, chama uma imagem espelhada e abre a ficha (retrato). A Druida passa também pelas 4 formas.
 */
public class HeroShow {

	public static final boolean ON = "herois".equals(System.getenv("JAMES_VITRINE"));
	private static final HeroClass[] CLS = {HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE, HeroClass.HUNTRESS, HeroClass.DUELIST, HeroClass.CLERIC,
			HeroClass.FIGHTER, HeroClass.ARCHER, HeroClass.SPECTRAL, HeroClass.SUMMONER, HeroClass.ALCHEMIST, HeroClass.DRUID};
	private static final int WALK = 24, HIT = 60, HIT2 = 90, LENGTH = 120, ZOOM = 6, W = 6;
	private static final int ARMOR = 121, MIRROR = 125, WND = 140, FORMS = 148;
	private static int hero = 0, frame = 0, wait = 0;
	private static Mob foe;
	private static Armor worn;
	private static HeroClass real;

	public static void frame(String dir) {
		Hero h = Dungeon.hero;
		Level l = Dungeon.level;
		if (Vitrine.x0 < 0) {
			Game.fixedStep = 1 / 60f;
			HeroSprite.followCamera = false;
			if (!Vitrine.findArea(l)) {
				AutoTest.log("FALHA vitrine herois: area");
				AutoTest.finish();
				return;
			}
			worn = h.belongings.armor;
			real = h.heroClass;
			HeroArt.ON = true;
		}
		if (hero >= CLS.length) {
			HeroArt.ON = true;
			h.heroClass = real;
			Game.fixedStep = 0;
			AutoTest.log("OK vitrine herois " + CLS.length);
			AutoTest.finish();
			return;
		}
		int end = CLS[hero] == HeroClass.DRUID ? FORMS + 16 : FORMS;
		String name = CLS[hero].name().toLowerCase();
		try {
			int row = Vitrine.y0 + Vitrine.H / 2, left = Vitrine.x0;
			h.HP = h.HT;
			if (frame == 0) {
				h.heroClass = CLS[hero];
				h.belongings.armor = worn;
				for (Mob m : l.mobs.toArray(new Mob[0])) {
					m.destroy();
					if (m.sprite != null) m.sprite.killAndErase();
				}
				for (com.qsr.customspd.items.Heap p : new java.util.ArrayList<>(l.heaps.valueList())) p.destroy();
				for (int y = -1; y < Vitrine.H + 1; y++) for (int x = -1; x < Vitrine.W + 1; x++) {
					int c = Vitrine.cell(left + x, Vitrine.y0 + y);
					if (l.traps.get(c) != null) l.traps.remove(c);
					if (l.map[c] != Terrain.EMPTY && y >= 0 && y < Vitrine.H && x >= 0 && x < Vitrine.W) {
						Level.set(c, Terrain.EMPTY);
						GameScene.updateMap(c);
					}
				}
				h.pos = Vitrine.cell(left + 1, row);
				((HeroSprite) h.sprite).updateArmor();
				h.sprite.place(h.pos);
				h.sprite.turnTo(h.pos, h.pos + 1);
				h.sprite.idle();
				foe = new Gnoll();
				foe.HP = foe.HT = 5000;
				foe.pos = Vitrine.cell(left + 5, row);
				foe.state = foe.PASSIVE;
				GameScene.add(foe);
				l.occupyCell(foe);
				Arrays.fill(l.discoverable, true);
				Dungeon.observe();
				Arrays.fill(l.visited, true);
				GameScene.updateFog();
			}
			if (frame < WND || frame > WND + 5) Vitrine.hideUi();
			//segura a contagem até ele sair do lugar, para todos ficarem no mesmo tempo
			if (frame == WALK && h.pos == Vitrine.cell(left + 1, row) && ++wait < 300) {
				if (h.ready && h.handle(Vitrine.cell(left + 4, row))) h.next();
				return;
			}
			if ((frame == HIT || frame == HIT2) && h.handle(foe.pos)) h.next();
			if (frame == ARMOR) {
				h.belongings.armor = new PlateArmor();
				((HeroSprite) h.sprite).updateArmor();
			}
			if (frame == MIRROR) ScrollOfMirrorImage.spawnImages(h, 2);
			if (frame == WND) {
				WndHero.lastIdx = 0;
				GameScene.show(new WndHero());
			}
			if (frame >= FORMS && (frame - FORMS) % 4 == 0) {
				ElementalForm f = Buff.affect(h, ElementalForm.class);
				f.element = (frame - FORMS) / 4;
				f.left = 10;
				((HeroSprite) h.sprite).updateArmor();
			}
			Camera.main.zoom(ZOOM);
			Camera.main.snapTo((left + W / 2f) * DungeonTilemap.SIZE, (row + 0.25f) * DungeonTilemap.SIZE);
			if (frame >= 4 && frame < LENGTH && frame % 2 == 0) capture(dir, String.format("heroi_%s_%03d", name, frame), left, row);
			if (frame == MIRROR + 14) capture(dir, "heroi_" + name + "_espelho", left, row);
			if (frame >= FORMS && (frame - FORMS) % 4 == 3) capture(dir, "heroi_forma_" + (frame - FORMS) / 4, left, row);
			if (frame == WND + 5) {
				Pixmap all = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
				PixmapIO.writePNG(Gdx.files.absolute(dir + "/heroi_" + name + "_ficha.png"), all, 6, true);
				all.dispose();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA vitrine herois " + name + " quadro " + frame + ": " + e);
			for (int i = 0; i < Math.min(6, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			frame = end;
		}
		if (++frame >= end) {
			Buff.detach(h, ElementalForm.class);
			frame = 0;
			wait = 0;
			hero++;
		}
	}

	private static void capture(String dir, String name, int left, int row) {
		Point p = Camera.main.cameraToScreen(left * DungeonTilemap.SIZE, (row - 0.75f) * DungeonTilemap.SIZE);
		float k = Gdx.graphics.getBackBufferWidth() / (float) Game.width;
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		int x = Math.max(0, Math.round(p.x * k)), w = Math.min(bw - x, Math.round(W * 16 * ZOOM * k));
		int hh = Math.round(2 * 16 * ZOOM * k), y = Math.max(0, bh - Math.round(p.y * k) - hh);
		Pixmap pixmap = Pixmap.createFromFrameBuffer(x, y, w, Math.min(bh - y, hh));
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, 6, true);
		pixmap.dispose();
	}
}
