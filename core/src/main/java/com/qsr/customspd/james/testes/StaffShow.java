package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfCorrosion;
import com.qsr.customspd.items.wands.WandOfCorruption;
import com.qsr.customspd.items.wands.WandOfDisintegration;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfFrost;
import com.qsr.customspd.items.wands.WandOfLightning;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.james.Staves;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.Game;

import java.util.Arrays;

/** Vitrine "cajado": o Mago dispara cada magia do cajado em inimigos, uma vez reto e uma na diagonal. */
public class StaffShow {

	public static final boolean ON = "cajado".equals(System.getenv("JAMES_VITRINE"));

	private static final int SHOT1 = 12, SHOT2 = 72, LENGTH = 132;
	private static final String[] NAMES = {"fogo", "fogo_esp", "gelo", "gelo_esp", "raio", "corrosao", "desint", "meteoro", "corrupcao", "azul"};
	/** ordem de gravação: o que suja o chão fica por último */
	private static final int[] ORDER = {4, 5, 8, 7, 2, 0, 9, 6, 3, 1};
	private static int turn = 0, scene = 4, frame = 0, wait = 0;
	private static MagesStaff staff;

	private static Wand wand(int s) {
		switch (s) {
			case 2: case 3: return new WandOfFrost();
			case 4: return new WandOfLightning();
			case 5: return new WandOfCorrosion();
			case 6: return new WandOfDisintegration();
			case 7: return new Staves.Meteor();
			case 8: return new WandOfCorruption();
			default: return new WandOfFireblast();
		}
	}

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		if (Vitrine.x0 < 0) {
			Game.fixedStep = 1 / 30f;
			if (!Vitrine.findArea(l)) {
				AutoTest.log("FALHA vitrine cajado: area");
				AutoTest.finish();
				return;
			}
		}
		if (turn >= ORDER.length) {
			Game.fixedStep = 0;
			AutoTest.log("OK vitrine cajado " + NAMES.length + " cenas");
			AutoTest.finish();
			return;
		}
		Vitrine.hideUi();
		hero.HP = hero.HT;
		if (frame == 0) setup(l, hero);
		if (frame < SHOT1 || frame > SHOT2 - 18 && frame < SHOT2) for (Blob b : l.blobs.values()) b.fullyClear();
		if (frame == SHOT1 || frame == SHOT2) {
			if (!hero.ready && ++wait < 300) return;
			wait = 0;
			fire(hero, frame == SHOT1 ? 0 : -2);
		}
		Vitrine.camera();
		Vitrine.capture(dir, String.format("cajado_%d_%03d", scene, frame));
		if (++frame > LENGTH) {
			AutoTest.log("OK vitrine cajado cena " + NAMES[scene]);
			if (++turn < ORDER.length) scene = ORDER[turn];
			frame = 0;
		}
	}

	private static void fire(Hero hero, int dy) {
		Wand w = staff.heldWand();
		w.curCharges = scene == 1 || scene == 3 ? w.maxCharges : 3;
		Wand.zapMode(hero, w, Vitrine.cell(Vitrine.x0 + (dy == 0 ? 6 : 5), Vitrine.y0 + Vitrine.H / 2 + dy), scene == 1 || scene == 3 ? 1 : 0);
	}

	private static void setup(Level l, Hero hero) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (com.qsr.customspd.items.Heap h : new java.util.ArrayList<>(l.heaps.valueList())) h.destroy();
		for (Blob b : l.blobs.values()) b.fullyClear();
		for (int y = -2; y < Vitrine.H + 2; y++) for (int x = -1; x < Vitrine.W + 4; x++) {
			int c = Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y);
			if (l.traps.get(c) != null) l.traps.remove(c);
			com.qsr.customspd.james.IceSheet.melt(c);
			boolean in = y >= 0 && y < Vitrine.H && x >= 0 && x < Vitrine.W;
			if (l.map[c] != Terrain.EMPTY && (in || !l.solid[c] && !l.water[c])) {
				Level.set(c, Terrain.EMPTY);
				GameScene.updateMap(c);
			}
		}
		for (Buff b : hero.buffs().toArray(new Buff[0])) if (b instanceof com.qsr.customspd.actors.buffs.Burning) b.detach();
		if (staff != null) staff.detachAll(hero.belongings.backpack);
		staff = new MagesStaff(wand(scene));
		staff.level(scene == 9 ? 11 : scene == 1 || scene == 3 ? 6 : 3);
		staff.updateWand(false);
		staff.identify();
		staff.collect();
		int row = Vitrine.y0 + Vitrine.H / 2;
		hero.pos = Vitrine.cell(Vitrine.x0, row);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
		Vitrine.rat(Vitrine.cell(Vitrine.x0 + 6, row));
		Vitrine.rat(Vitrine.cell(Vitrine.x0 + 5, row - 2));
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		GameScene.updateFog();
	}
}
