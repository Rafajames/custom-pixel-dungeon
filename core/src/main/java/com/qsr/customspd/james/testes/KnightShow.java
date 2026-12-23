package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.TengusMask;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.KnightServant;
import com.qsr.customspd.james.PactCopy;
import com.qsr.customspd.james.PowerCore;
import com.qsr.customspd.james.Servant;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

import java.util.Arrays;

/**
 * Vitrine "cavaleiro": as subclasses do Invocador do jeito que o jogador usa. Escolha da subclasse, menu do Sino,
 * especial pelo botão de ação (gasta a energia toda), cavaleiro lutando; depois o Doppelgänger: exército e troca de lugar.
 */
public class KnightShow {

	public static final boolean ON = "cavaleiro".equals(System.getenv("JAMES_VITRINE"));

	private static final int CHOOSE = 80, BELL = 100, CAST = 165, FIGHT = CAST + 115, SECOND = FIGHT + 90,
			BELL2 = SECOND + 15, ARMY = BELL2 + 65, SWAP = ARMY + 135, GATHER = SWAP + 60, LENGTH = GATHER + 60;
	private static int frame = 0, was;
	private static TengusMask mask;
	private static KnightServant knight;
	private static PactCopy copy;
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
			hero.lvl = 31;
			hero.updateHT(true);
			Cheats.set(2, false);
			close();
			mask = new TengusMask();
			mask.collect();
		}
		hero.HP = hero.HT;
		Fists core = Fists.of(hero);
		if (frame == 5) {
			AutoTest.log(ok(!Fists.unlocked(Fists.KNIGHT) || !own(hero, Fists.KNIGHT)) + "sem subclasse nao tem o cavaleiro");
			mask.execute(hero, "WEAR");
		}
		if (frame == CHOOSE) {
			close();
			mask.choose(HeroSubClass.NECROMANCER);
			AutoTest.log(ok(own(hero, 9) && own(hero, 4) && own(hero, 33) && own(hero, 27) && own(hero, 28) && own(hero, 29) && own(hero, 30) && own(hero, 34) && own(hero, Fists.KNIGHT)) + "Necromante tem todos os poderes");
		}
		if (frame == BELL || frame == BELL2) hero.belongings.artifact.execute(hero, "MENU");
		if (frame == CAST - 5 || frame == ARMY - 5) close();
		if (frame == CAST) {
			core.gain(100);
			hero.buff(PowerCore.class).doAction();
			for (Mob m : l.mobs) if (m instanceof KnightServant) knight = (KnightServant) m;
			AutoTest.log(ok(knight != null && !hero.ready) + "cavaleiro chamado pelo botao");
		}
		if (frame == FIGHT) {
			AutoTest.log(ok(core.energy() < 20 && hero.ready) + "especial gastou a energia: " + core.energy());
			core.gain(100);
			hero.buff(PowerCore.class).doAction();
			AutoTest.log(ok(Servant.count(KnightServant.class) == 1 && core.energy() == 100) + "um cavaleiro por vez");
			rat = Vitrine.rat(Vitrine.cell(Vitrine.x0 + 8, row));
			rat.HP = rat.HT = 60;
			rat.state = rat.WANDERING;
		}
		if (frame > FIGHT + 10 && frame < SECOND && hero.ready) hero.rest(false);
		if (frame == SECOND) {
			AutoTest.log(ok(rat.HP < rat.HT) + "cavaleiro bateu no rato");
			setup(l, hero, row);
			mask = new TengusMask();
			mask.collect();
			hero.subClass = HeroSubClass.NONE;
			mask.choose(HeroSubClass.DOPPELGANGER);
			AutoTest.log(ok(own(hero, 10) && own(hero, Fists.SWAP) && !own(hero, Fists.KNIGHT) && !own(hero, 27)) + "Doppelganger tem os poderes dele");
		}
		if (frame == ARMY) {
			hero.pos = Vitrine.cell(Vitrine.x0 + 4, row);
			hero.sprite.place(hero.pos);
			core.gain(100);
			hero.buff(PowerCore.class).doAction();
			int n = 0;
			for (Mob m : l.mobs) if (m instanceof PactCopy) n++;
			AutoTest.log(ok(n == 3) + "exercito com " + n + " copias");
		}
		if (frame == SWAP) {
			for (Mob m : l.mobs) if (m instanceof PactCopy && l.heroFOV[m.pos]) copy = (PactCopy) m;
			was = hero.pos;
			core.gain(100);
			core.choose(hero, Fists.SWAP);
			int to = copy.pos;
			GameScene.handleCell(to);
			AutoTest.log(ok(hero.pos == to && copy.pos == was) + "trocou de lugar com a copia");
		}
		if (frame == SWAP + 30) {
			//espalha as cópias e machuca: o Sino tem que trazer de volta e curar
			int k = 0;
			for (Mob m : l.mobs) if (m instanceof PactCopy) {
				m.pos = Vitrine.cell(Vitrine.x0 + 8, row - 2 + 2 * k++);
				m.sprite.place(m.pos);
				m.HP = m.HT / 3;
			}
			hero.belongings.artifact.execute(hero, "MENU");
		}
		if (frame == GATHER) {
			close();
			hero.belongings.artifact.execute(hero, "POWER");
			int near = 0, healed = 0;
			for (Mob m : l.mobs) if (m instanceof PactCopy) {
				if (l.adjacent(m.pos, hero.pos)) near++;
				if (m.HP > m.HT / 3) healed++;
			}
			AutoTest.log(ok(near == 3 && healed == 3) + "Sino reuniu " + near + " e curou " + healed);
		}
		float cx = (Vitrine.x0 + Vitrine.W / 2f) * DungeonTilemap.SIZE, cy = (row + 0.5f) * DungeonTilemap.SIZE;
		Camera.main.snapTo(cx, cy);
		//um quadro sim, um não: metade do tempo de gravação
		if (frame % 2 == 0) grab(dir);
		if (++frame > LENGTH) {
			Game.fixedStep = 0;
			AutoTest.log("OK vitrine cavaleiro");
			AutoTest.finish();
		}
	}

	private static void grab(String dir) {
		int w = Gdx.graphics.getBackBufferWidth(), h = Gdx.graphics.getBackBufferHeight();
		Pixmap all = Pixmap.createFromFrameBuffer(0, 0, w, h);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + String.format("cavaleiro_%03d", frame) + ".png"), all, 1, true);
		all.dispose();
	}

	private static String ok(boolean ok) {
		return ok ? "OK " : "FALHA ";
	}

	private static boolean own(Hero hero, int power) {
		for (int p : Fists.powersOf(hero.heroClass)) if (p == power) return Fists.unlocked(power);
		return false;
	}

	private static void close() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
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
		for (com.qsr.customspd.actors.blobs.Blob b : l.blobs.values()) b.fullyClear();
		com.qsr.customspd.actors.buffs.Buff.detach(hero, com.qsr.customspd.actors.buffs.Shadows.class);
		hero.pos = Vitrine.cell(Vitrine.x0 + 2, row);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		Arrays.fill(l.discoverable, true);
		GameScene.updateFog();
	}
}
