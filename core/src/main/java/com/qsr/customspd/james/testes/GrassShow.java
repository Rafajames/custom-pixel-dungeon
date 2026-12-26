package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Regrowth;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.YogFist;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfRegrowth;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.plants.Blindweed;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.noosa.Game;

import java.util.Arrays;

/**
 * Vitrine "mato": a Druida enxerga através do mato alto, e a Varinha de Regeneração usada ao lado da água
 * prende o inimigo, mas não ela. Confere também que as outras classes continuam como eram.
 */
public class GrassShow {

	public static final boolean ON = "mato".equals(System.getenv("JAMES_VITRINE"));

	private static final int ZAP = 20;
	private static int scene = 0, frame = 0, start, walks = 0, idle = 0;
	private static boolean stuck = false, foeHeld = false;
	private static Gnoll foe;

	/** punho de Yog que sempre acerta, para conferir as raízes dele */
	public static class Fist extends YogFist.SoiledFist {
		@Override public int attackSkill(Char target) { return 1000000; }
		void shoot(Char target) { enemy = target; zap(); }
	}

	private static void check(boolean ok, String what) {
		AutoTest.log((ok ? "OK" : "FALHA") + " mato: " + what);
	}

	private static int at(int x, int y) {
		return Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y);
	}

	private static void put(int c, int terrain) {
		Level l = Dungeon.level;
		if (l.traps.get(c) != null) l.traps.remove(c);
		if (l.plants.get(c) != null) l.uproot(c);
		Level.set(c, terrain);
		GameScene.updateMap(c);
	}

	private static Gnoll gnoll(int c) {
		Gnoll g = new Gnoll();
		g.HP = g.HT = 500;
		g.pos = c;
		g.state = g.PASSIVE;
		GameScene.add(g);
		return g;
	}

	private static void setup(Hero h, Level l) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (com.qsr.customspd.items.Heap p : new java.util.ArrayList<>(l.heaps.valueList())) p.destroy();
		for (Blob b : l.blobs.values()) b.fullyClear();
		for (int y = 0; y < Vitrine.H; y++) for (int x = 0; x < Vitrine.W; x++) put(at(x, y), Terrain.EMPTY);
		h.pos = at(2, 2);
		if (scene == 0) {
			for (int y = 0; y < Vitrine.H; y++) for (int x = 4; x < 6; x++) put(at(x, y), Terrain.HIGH_GRASS);
			foe = gnoll(at(7, 2));
			gnoll(at(8, 1));
			gnoll(at(8, 3));
		} else {
			for (int y = 1; y < 4; y++) for (int x = 1; x < 3; x++) put(at(x, y), Terrain.WATER);
			foe = gnoll(at(5, 2));
		}
		h.sprite.place(h.pos);
		h.sprite.turnTo(h.pos, foe.pos);
		h.sprite.idle();
		Arrays.fill(l.discoverable, true);
		Arrays.fill(l.visited, true);
		Dungeon.observe();
		GameScene.updateFog();
	}

	/** prende (raiz) e cega: o mesmo efeito na Druida e em outra classe */
	private static void rules(Hero h, Level l) {
		for (HeroClass cls : new HeroClass[]{HeroClass.DRUID, HeroClass.WARRIOR}) {
			boolean druid = cls == HeroClass.DRUID;
			h.heroClass = cls;
			free(h);
			for (int y = 0; y < Vitrine.H; y++) put(at(4, y), y % 2 == 0 ? Terrain.HIGH_GRASS : Terrain.FURROWED_GRASS);
			boolean[] fov = new boolean[l.length()];
			l.updateFieldOfView(h, fov);
			check(fov[at(7, 2)] == druid, cls + " atras do mato: " + fov[at(7, 2)]);

			new Blindweed().activate(h);
			check((h.buff(Blindness.class) == null && h.buff(Cripple.class) == null) == druid, cls + " ceguerva");
			free(h);

			Blob b = Blob.seed(h.pos, 30, Regrowth.class, l);
			b.act();
			b.act();
			check((h.buff(Roots.class) == null) == druid, cls + " nuvem de regeneracao");
			b.fullyClear();
			free(h);

			new Fist().shoot(h);
			check((h.buff(Roots.class) == null) == druid, cls + " raiz do punho de Yog");
			free(h);

			Buff.prolong(h, Roots.class, 3f);
			check(h.rooted, cls + " ainda fica presa em teia");
			free(h);
		}
		h.heroClass = HeroClass.DRUID;
	}

	private static void free(Hero h) {
		Buff.detach(h, Roots.class);
		Buff.detach(h, Blindness.class);
		Buff.detach(h, Cripple.class);
	}

	public static void frame(String dir) {
		Hero h = Dungeon.hero;
		Level l = Dungeon.level;
		if (Vitrine.x0 < 0) {
			Game.fixedStep = 1 / 30f;
			HeroSprite.followCamera = false;
			if (!Vitrine.findArea(l)) {
				check(false, "area");
				AutoTest.finish();
				return;
			}
		}
		h.HP = h.HT;
		if (frame == 0) setup(h, l);
		Vitrine.hideUi();
		boolean done = false;
		if (scene == 0) {
			if (frame == ZAP) check(l.heroFOV[foe.pos] && foe.sprite.visible, "gnoll atras do mato aparece na tela");
			done = frame > 30;
		} else if (frame == ZAP) {
			WandOfRegrowth w = new WandOfRegrowth();
			w.level(2);
			w.identify();
			w.collect();
			w.curCharges = w.maxCharges;
			start = h.pos;
			Wand.zapFor(h, w, foe.pos);
		} else if (frame > ZAP + 25) {
			stuck |= h.buff(Roots.class) != null;
			foeHeld |= foe.buff(Roots.class) != null;
			if (h.ready && !h.sprite.isMoving) {
				if (walks < 6) {
					//espera um turno na poça e depois anda até a beira
					if (walks++ < 2) h.rest(false);
					else if (h.pos != at(0, 2) && h.handle(h.pos - 1)) h.next();
				} else done = ++idle > 20;
			}
			if (frame > 500) done = true;
			if (done) {
				check(foeHeld, "varinha prende o gnoll");
				check(!stuck, "Druida livre depois da varinha perto da agua");
				check(h.pos != start, "ela anda depois da varinha");
			}
		}
		Vitrine.camera();
		if (frame >= 4) Vitrine.capture(dir, String.format("mato_%d_%03d", scene, frame));
		frame++;
		if (!done) return;
		frame = 0;
		if (++scene < 2) return;
		rules(h, l);
		Game.fixedStep = 0;
		AutoTest.finish();
	}
}
