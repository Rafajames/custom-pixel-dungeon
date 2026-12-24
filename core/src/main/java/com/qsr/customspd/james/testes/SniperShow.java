package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.SnipersMark;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.Game;

import java.util.Arrays;

/** Vitrine "atiradora": a Caçadora Atiradora dá o tiro comum e depois os três especiais DE VERDADE (Marca do Atirador). */
public class SniperShow {

	public static final boolean ON = "atiradora".equals(System.getenv("JAMES_VITRINE"));
	private static final Weapon.Augment[] KIND = {Weapon.Augment.NONE, Weapon.Augment.SPEED, Weapon.Augment.DAMAGE, Weapon.Augment.NONE, Weapon.Augment.NONE};
	private static final int[][] TARGET = {{6, 0}, {6, 0}, {8, 0}, {6, -2}, {-6, 0}};
	private static final int COMMON = 10, SPECIAL = 40, LENGTH = 125, HP = 5000;
	private static int scene = 0, frame = 0, before;
	private static Rat rat;

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
		if (Vitrine.x0 < 0) {
			Game.fixedStep = 1 / 30f;
			if (bow == null || !Vitrine.findArea(l)) {
				AutoTest.log("FALHA vitrine atiradora: area");
				AutoTest.finish();
				return;
			}
		}
		if (scene >= KIND.length) {
			Game.fixedStep = 0;
			AutoTest.finish();
			return;
		}
		Vitrine.hideUi();
		hero.HP = hero.HT;
		int row = Vitrine.y0 + Vitrine.H / 2;
		if (frame == 0) {
			for (Mob m : l.mobs.toArray(new Mob[0])) {
				m.destroy();
				if (m.sprite != null) m.sprite.killAndErase();
			}
			for (com.qsr.customspd.items.Heap h : new java.util.ArrayList<>(l.heaps.valueList())) h.destroy();
			for (int y = 0; y < Vitrine.H; y++) for (int x = 0; x < Vitrine.W; x++) {
				int c = Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y);
				if (l.traps.get(c) != null) l.traps.remove(c);
				if (l.map[c] != Terrain.EMPTY) {
					Level.set(c, Terrain.EMPTY);
					GameScene.updateMap(c);
				}
			}
			int from = Vitrine.x0 + (TARGET[scene][0] < 0 ? 7 : 0);
			hero.pos = Vitrine.cell(from, row);
			hero.sprite.place(hero.pos);
			hero.subClass = HeroSubClass.SNIPER;
			hero.lvl = 20;
			bow.augment = KIND[scene];
			rat = Vitrine.rat(Vitrine.cell(from + TARGET[scene][0], row + TARGET[scene][1]));
			rat.HP = rat.HT = HP;
			hero.sprite.turnTo(hero.pos, rat.pos);
			hero.sprite.idle();
			Arrays.fill(l.discoverable, true);
			Dungeon.observe();
			Arrays.fill(l.visited, true);
			GameScene.updateFog();
		}
		if (frame == COMMON) bow.knockArrow().cast(hero, rat.pos);
		if (frame == SPECIAL) {
			before = rat.HP;
			Buff.prolong(hero, SnipersMark.class, SnipersMark.DURATION).set(rat.id(), 0);
			hero.buff(SnipersMark.class).doAction();
		}
		if (frame == LENGTH) AutoTest.log((!bow.sniperSpecial && hero.ready ? "OK" : "FALHA") + " atiradora " + KIND[scene] + " dmg: " + (before - rat.HP));
		Vitrine.camera();
		Vitrine.capture(dir, String.format("atiradora_%d_%03d", scene, frame));
		if (++frame > LENGTH) {
			scene++;
			frame = 0;
		}
	}
}
