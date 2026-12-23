package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.james.KnightServant;
import com.qsr.customspd.james.PactCopy;
import com.qsr.customspd.james.SoulFx;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.Game;

import java.util.Arrays;

/** Vitrine "cavaleiro": o especial da subclasse Necromante ergue o cavaleiro de osso, que depois luta com um rato. */
public class KnightShow {

	public static final boolean ON = "cavaleiro".equals(System.getenv("JAMES_VITRINE"));

	private static final int CAST = 15, FIGHT = CAST + 112, SECOND = 236, LENGTH = SECOND + 135;
	private static int frame = 0;
	private static KnightServant knight;
	private static Rat rat;

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		int row = Vitrine.y0 + Vitrine.H / 2;
		if (frame == 0) {
			Game.fixedStep = 1 / 30f;
			if (!Vitrine.findArea(l)) {
				AutoTest.log("FALHA vitrine cavaleiro: area");
				AutoTest.finish();
				return;
			}
			row = Vitrine.y0 + Vitrine.H / 2;
			setup(l, hero, row);
		}
		Vitrine.hideUi();
		hero.HP = hero.HT;
		if (frame == CAST) {
			int cell = Vitrine.cell(Vitrine.x0 + 5, row);
			hero.sprite.zap(cell);
			knight = KnightServant.summon(cell);
			AutoTest.log((knight != null ? "OK" : "FALHA") + " cavaleiro erguido");
		}
		if (frame == FIGHT) {
			rat = Vitrine.rat(Vitrine.cell(Vitrine.x0 + 9, row));
			rat.HP = rat.HT = 40;
			rat.state = rat.WANDERING;
		}
		if (frame == SECOND) {
			AutoTest.log((rat.HP < rat.HT ? "OK" : "FALHA") + " cavaleiro bateu no rato");
			setup(l, hero, row);
		}
		//a mesma invocação com a cor da outra subclasse: sobe a Cópia do Pacto
		if (frame == SECOND + CAST) {
			hero.sprite.zap(Vitrine.cell(Vitrine.x0 + 5, row));
			PactCopy.create(hero, 1);
			for (Mob m : l.mobs) if (m instanceof PactCopy) {
				m.pos = Vitrine.cell(Vitrine.x0 + 5, row);
				m.sprite.place(m.pos);
				SoulFx.play(m.sprite, SoulFx.DOUBLE);
			}
		}
		if (frame > FIGHT + 10 && frame < SECOND && hero.ready) hero.rest(false);
		Vitrine.camera();
		Vitrine.capture(dir, String.format("cavaleiro_%03d", frame));
		if (++frame > LENGTH) {
			Game.fixedStep = 0;
			AutoTest.log("OK vitrine cavaleiro");
			AutoTest.finish();
		}
	}

	private static void setup(Level l, Hero hero, int row) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (com.qsr.customspd.items.Heap h : new java.util.ArrayList<>(l.heaps.valueList())) h.destroy();
		for (int y = -3; y < Vitrine.H + 3; y++) for (int x = -2; x < Vitrine.W + 4; x++) {
			if (Vitrine.x0 + x < 1 || Vitrine.x0 + x >= l.width() - 1 || Vitrine.y0 + y < 1 || Vitrine.y0 + y >= l.height() - 1) continue;
			int c = Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y);
			if (l.traps.get(c) != null) l.traps.remove(c);
			if (l.map[c] != Terrain.EMPTY) {
				Level.set(c, Terrain.EMPTY);
				GameScene.updateMap(c);
			}
		}
		hero.pos = Vitrine.cell(Vitrine.x0 + 2, row);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		GameScene.updateFog();
	}
}
