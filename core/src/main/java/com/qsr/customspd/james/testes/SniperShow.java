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
import com.qsr.customspd.james.SpiritFocus;
import com.qsr.customspd.ui.ActionIndicator;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.Arrays;

/**
 * Vitrine "atiradora": a Caçadora acerta flechas até o Tiro Espiritual carregar e aperta o botão DE VERDADE.
 * Confere a conta (4 não bastam, 5 acendem), o zerar depois do uso, o que fica salvo e o botão com a Marca do Atirador.
 */
public class SniperShow {

	public static final boolean ON = "atiradora".equals(System.getenv("JAMES_VITRINE"));
	private static final int[][] TARGET = {{6, 0}, {6, -2}, {-6, 0}, {6, 0}};
	private static final int FIRST = 5, SPECIAL = 100, LENGTH = 165, HP = 5000;
	private static int scene = 0, frame = 0, before;
	private static boolean ok;
	private static Rat rat;

	private static void check(boolean good, String what) {
		if (!good) AutoTest.log("FALHA atiradora " + scene + " " + what);
		ok &= good;
	}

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
		if (scene >= TARGET.length) {
			Game.fixedStep = 0;
			AutoTest.finish();
			return;
		}
		if (scene < 3) Vitrine.hideUi();
		hero.HP = hero.HT;
		int row = Vitrine.y0 + Vitrine.H / 2;
		if (frame == 0) {
			ok = true;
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
			hero.subClass = scene == 3 ? HeroSubClass.SNIPER : HeroSubClass.NONE;
			hero.lvl = 20;
			rat = Vitrine.rat(Vitrine.cell(from + TARGET[scene][0], row + TARGET[scene][1]));
			rat.HP = rat.HT = HP;
			hero.sprite.turnTo(hero.pos, rat.pos);
			hero.sprite.idle();
			Arrays.fill(l.discoverable, true);
			Dungeon.observe();
			Arrays.fill(l.visited, true);
			GameScene.updateFog();
			for (int i = 0; i < SpiritFocus.SHOTS - 1; i++) SpiritFocus.hit(hero);
			check(!hero.buff(SpiritFocus.class).ready() && ActionIndicator.action == null, "early");
		}
		//a quinta é uma flecha de verdade; se errar, tenta de novo
		if (frame >= FIRST && frame < SPECIAL - 25 && frame % 15 == FIRST && hero.ready && !hero.buff(SpiritFocus.class).ready())
			bow.knockArrow().cast(hero, rat.pos);
		if (frame == SPECIAL) {
			SpiritFocus f = hero.buff(SpiritFocus.class);
			check(f != null && f.ready() && ActionIndicator.action == f, "button");
			Bundle b = new Bundle();
			f.storeInBundle(b);
			SpiritFocus copy = new SpiritFocus();
			copy.restoreFromBundle(b);
			check(copy.ready(), "save");
			before = rat.HP;
			if (scene == 3) {
				//a marca toma o botão, o especial antigo sai com o visual antigo e o Tiro Espiritual volta para o botão
				Buff.prolong(hero, SnipersMark.class, SnipersMark.DURATION).set(rat.id(), 0);
				check(ActionIndicator.action instanceof SnipersMark, "mark");
				bow.augment = Weapon.Augment.SPEED;
			}
			ActionIndicator.action.doAction();
			check(scene == 3 || hero.buff(SpiritFocus.class) == null && ActionIndicator.action == null, "reset");
		}
		if (frame == LENGTH) {
			check(hero.ready && (scene == 3 || rat.HP < before), "miss");
			if (scene == 3) check(ActionIndicator.action instanceof SpiritFocus, "button back");
			AutoTest.log((ok ? "OK" : "FALHA") + " atiradora " + scene + " dmg: " + (before - rat.HP));
			Buff.detach(hero, SpiritFocus.class);
			ActionIndicator.action = null;
			bow.augment = Weapon.Augment.NONE;
		}
		Vitrine.camera();
		Vitrine.capture(dir, String.format("atiradora_%d_%03d", scene, frame));
		if (scene == 3 && frame == SPECIAL - 2) BowShow.shot(dir, "atiradora_tela");
		if (++frame > LENGTH) {
			scene++;
			frame = 0;
		}
	}
}
