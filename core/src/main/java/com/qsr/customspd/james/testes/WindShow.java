package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.james.ArcaneBow;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.plants.Stormvine;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.Game;

import java.util.Arrays;

/** Vitrine "vento": a Druida vira ar e usa o Redemoinho DE VERDADE; confere quem apanhou, a trava da forma e a energia. */
public class WindShow {

	public static final boolean ON = "vento".equals(System.getenv("JAMES_VITRINE"));
	private static final int[][] TARGET = {{6, 0}, {5, -2}};
	/** ratos de cada cena, em casas a partir da Druida; o último fica fora do caminho e não pode apanhar */
	private static final int[][][] RATS = {{{2, 0}, {4, 0}, {6, 0}, {6, 1}, {3, 2}}, {{5, -2}, {4, -1}, {2, 1}}};
	private static final int EAT = 5, SHOT = 50, LENGTH = 115, HP = 5000;
	private static final Mob[] rats = new Mob[5];
	private static int scene = 0, frame = 0;

	private static boolean untouched() {
		for (int i = 0; i < RATS[scene].length; i++) if (rats[i].HP != HP) return false;
		return true;
	}

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		if (Vitrine.x0 < 0) {
			Game.fixedStep = 1 / 30f;
			if (!Vitrine.findArea(l)) {
				AutoTest.log("FALHA vitrine vento: area");
				AutoTest.finish();
				return;
			}
		}
		if (scene >= TARGET.length) {
			Game.fixedStep = 0;
			AutoTest.finish();
			return;
		}
		Vitrine.hideUi();
		hero.HP = hero.HT;
		int row = Vitrine.y0 + Vitrine.H / 2;
		int target = Vitrine.cell(Vitrine.x0 + TARGET[scene][0], row + TARGET[scene][1]);
		Fists core = Fists.of(hero);
		if (frame == 0) {
			for (Mob m : l.mobs.toArray(new Mob[0])) {
				m.destroy();
				if (m.sprite != null) m.sprite.killAndErase();
			}
			for (com.qsr.customspd.items.Heap h : new java.util.ArrayList<>(l.heaps.valueList())) h.destroy();
			for (int y = -2; y < Vitrine.H + 2; y++) for (int x = -1; x < Vitrine.W + 1; x++) {
				int c = Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y);
				if (l.traps.get(c) != null) l.traps.remove(c);
				if (l.map[c] != Terrain.EMPTY && (y >= 0 && y < Vitrine.H && x >= 0 && x < Vitrine.W || !l.solid[c] && !l.water[c])) {
					Level.set(c, Terrain.EMPTY);
					GameScene.updateMap(c);
				}
			}
			hero.pos = Vitrine.cell(Vitrine.x0, row);
			hero.sprite.place(hero.pos);
			hero.sprite.turnTo(hero.pos, target);
			hero.sprite.idle();
			hero.subClass = ElementalForm.SUBCLASS;
			hero.lvl = ArcaneBow.level(6);
			ElementalForm old = hero.buff(ElementalForm.class);
			if (old != null) old.detach();
			for (int i = 0; i < RATS[scene].length; i++) {
				Rat r = Vitrine.rat(Vitrine.cell(Vitrine.x0 + RATS[scene][i][0], row + RATS[scene][i][1]));
				r.HP = r.HT = HP;
				rats[i] = r;
			}
			core.gain(100);
			Arrays.fill(l.discoverable, true);
			Dungeon.observe();
			Arrays.fill(l.visited, true);
			GameScene.updateFog();
			//sem a forma de ar o poder não pode sair
			core.cast(hero, Fists.WIND, target);
			AutoTest.log((core.energy() == 100 && untouched() ? "OK" : "FALHA") + " vento " + scene + " travado fora da forma de ar");
		}
		if (frame == EAT) {
			Stormvine.Seed s = new Stormvine.Seed();
			s.collect();
			ElementalForm.eat(hero, s);
		}
		if (frame == SHOT) core.cast(hero, Fists.WIND, target);
		if (frame == LENGTH) {
			int n = RATS[scene].length;
			boolean ok = core.energy() == 0 && rats[n - 1].HP == HP;
			StringBuilder dmg = new StringBuilder();
			for (int i = 0; i < n; i++) {
				if (i < n - 1) ok &= rats[i].HP < HP;
				dmg.append(' ').append(HP - rats[i].HP);
			}
			int[] before = new int[n];
			for (int i = 0; i < n; i++) before[i] = rats[i].HP;
			core.cast(hero, Fists.WIND, target); //sem energia não sai de novo
			for (int i = 0; i < n; i++) ok &= rats[i].HP == before[i];
			AutoTest.log((ok ? "OK" : "FALHA") + " vento " + scene + " dmg:" + dmg + ", energy " + core.energy() + ", lvl " + hero.lvl);
		}
		Vitrine.camera();
		Vitrine.capture(dir, String.format("vento_%d_%03d", scene, frame));
		if (++frame > LENGTH) {
			scene++;
			frame = 0;
		}
	}
}
