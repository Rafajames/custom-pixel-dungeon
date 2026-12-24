package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.Dagger;
import com.qsr.customspd.james.BearTrap;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.Snare;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.ui.ActionIndicator;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.Arrays;

/**
 * Vitrine "prender": Caçadora, Druida, Besteiro e Mago prendem de verdade um gnoll que encosta e saem de perto.
 * Depois, sem gravar, a armadilha nas 8 direções e encurralada, e as regras (escudo gasto, formas da Druida, gravação).
 */
public class SnareShow {

	public static final boolean ON = "prender".equals(System.getenv("JAMES_VITRINE"));

	private static final HeroClass[] CLS = {HeroClass.HUNTRESS, HeroClass.DRUID, HeroClass.ARCHER, HeroClass.MAGE};
	/** a = golpe sem sorte, h = golpe que prende, t = botão da armadilha, w = um passo para longe, s = tiro da besta, r = espera um turno */
	private static final String[] ACTS = {"rahwwwrr", "rahwwwrr", "rtrwsrrr", "rwwwwwrr"};
	private static final int[] TURNS = {Snare.TURNS, Snare.TURNS, Snare.TURNS, Snare.FULL};
	private static final int QUICK = 9;

	private static int scene = 0, frame = 0, act = 0, rest = 0, idle = 0, foeAt, trapAt;
	private static float since, held;
	private static boolean seen, moved, photo;
	private static Gnoll foe;

	/** gnoll que não desvia e não erra */
	public static class Dummy extends Gnoll {
		{ HP = HT = 500; defenseSkill = 0; }
		@Override public int attackSkill(Char target) { return 10000; }
		@Override public int damageRoll() { return 1; }
	}

	/** um especial qualquer que já estava no botão de ação */
	public static class Other extends Buff implements ActionIndicator.Action {
		@Override public boolean act() { spend(TICK); return true; }
		@Override public String actionName() { return "teste"; }
		@Override public int indicatorColor() { return 0; }
		@Override public void doAction() {}
	}

	private static void check(boolean ok, String what) {
		AutoTest.log((ok ? "OK" : "FALHA") + " prender: " + what);
	}

	private static void clear(Level l) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (com.qsr.customspd.items.Heap p : new java.util.ArrayList<>(l.heaps.valueList())) p.destroy();
		for (int y = 0; y < Vitrine.H; y++) for (int x = 0; x < Vitrine.W; x++) floor(l, Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y), Terrain.EMPTY);
	}

	private static void floor(Level l, int c, int terrain) {
		if (l.traps.get(c) != null) l.traps.remove(c);
		if (l.map[c] == terrain) return;
		Level.set(c, terrain);
		GameScene.updateMap(c);
	}

	private static void setup(Hero h, Level l, HeroClass cls, int at, int foePos) {
		clear(l);
		h.heroClass = cls;
		h.belongings.weapon = cls == HeroClass.HUNTRESS ? new Dagger() : null;
		h.talents.clear();
		Talent.initClassTalents(h);
		if (cls == HeroClass.MAGE) {
			h.upgradeTalent(Talent.BACKUP_BARRIER);
			h.upgradeTalent(Talent.BACKUP_BARRIER);
		}
		Buff.detach(h, Barrier.class);
		Buff.detach(h, BearTrap.class);
		if (ActionIndicator.action instanceof BearTrap) ActionIndicator.action = null;
		BearTrap.keep(h);
		h.pos = at;
		((HeroSprite) h.sprite).updateArmor();
		h.sprite.place(at);
		h.sprite.turnTo(at, foePos);
		h.sprite.idle();
		foe = new Dummy();
		foe.pos = foePos;
		foe.state = foe.HUNTING;
		GameScene.add(foe);
		foe.sprite.turnTo(foePos, at);
		Arrays.fill(l.discoverable, true);
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		GameScene.updateFog();
		if (cls == HeroClass.MAGE) Buff.affect(h, Barrier.class).setShield(5);
		act = rest = idle = 0;
		held = 0;
		seen = moved = false;
	}

	/** um passo da cena; true quando acabou */
	private static boolean step(Hero h, String acts, int pause) {
		Snare.Held b = foe.buff(Snare.Held.class);
		if (b != null && !seen) {
			seen = true;
			since = Actor.now();
			foeAt = foe.pos;
		}
		if (b != null) moved |= foe.pos != foeAt;
		if (b == null && seen && held == 0) held = Actor.now() - since;
		if (rest > 0) {
			rest--;
			return false;
		}
		if (!h.ready || h.sprite.isMoving) {
			if (++idle > 400) {
				check(false, "cena " + scene + " parou");
				return true;
			}
			return false;
		}
		idle = 0;
		if (act >= acts.length()) return true;
		char a = acts.charAt(act++);
		rest = pause;
		Snare.forced = a == 'h' ? 0 : 99;
		if (a == 'a' || a == 'h') {
			if (h.handle(foe.pos)) h.next();
		} else if (a == 'w') {
			if (h.handle(h.pos - 1)) h.next();
		} else if (a == 't') {
			trapAt = h.pos;
			check(ActionIndicator.action instanceof BearTrap, "botao da armadilha acende");
			if (ActionIndicator.action instanceof BearTrap) ActionIndicator.action.doAction();
		} else if (a == 's') {
			SpiritBow bow = h.belongings.getItem(SpiritBow.class);
			if (bow != null) bow.knockArrow().cast(h, foe.pos);
		} else {
			h.rest(false);
		}
		return false;
	}

	private static void rules(Hero h) {
		Snare.forced = 0;
		Buff.detach(foe, Snare.Held.class);
		Buff.detach(foe, Snare.Loose.class);
		h.pos = foe.pos - 1;
		h.heroClass = HeroClass.MAGE;
		h.talents.clear();
		Talent.initClassTalents(h);
		Buff.detach(h, Barrier.class);
		Buff.affect(h, Barrier.class).setShield(20);
		check(Snare.shielded(foe, h) == 0, "mago sem talento nao prende");
		h.upgradeTalent(Talent.SHIELD_BATTERY);
		check(Snare.shielded(foe, h) == Snare.FULL, "escudo inteiro = 5");
		h.buff(Barrier.class).absorbDamage(1);
		check(Snare.shielded(foe, h) == Snare.TURNS, "escudo gasto = 3");
		Bundle bb = new Bundle();
		bb.put("b", h.buff(Barrier.class));
		check(!((Barrier) bb.get("b")).whole(), "escudo gasto fica gravado");
		h.pos -= 1;
		check(Snare.shielded(foe, h) == 0, "golpe de longe nao prende");
		h.pos += 1;
		Buff.detach(h, Barrier.class);

		h.heroClass = HeroClass.DRUID;
		ElementalForm f = Buff.affect(h, ElementalForm.class);
		f.element = 0;
		f.left = 10;
		Snare.onBlow(h, foe);
		check(foe.buff(Snare.Held.class) == null, "druida transformada nao prende");
		f.detach();
		Snare.onBlow(h, foe);
		check(foe.buff(Snare.Held.class) != null && foe.paralysed == 1, "druida normal prende");
		Bundle b = new Bundle();
		foe.storeInBundle(b);
		Dummy copy = new Dummy();
		copy.restoreFromBundle(b);
		Snare.Held k = copy.buff(Snare.Held.class);
		check(k != null && k.kind == Snare.VINES && copy.paralysed == 1, "preso continua preso ao gravar e abrir");
		check(!Snare.hold(foe, Snare.TRAP, 3), "nao prende duas vezes");
		Buff.detach(foe, Snare.Held.class);
		check(foe.paralysed == 0, "solto volta ao normal");
		h.heroClass = HeroClass.WARRIOR;
		Snare.onBlow(h, foe);
		check(foe.buff(Snare.Held.class) == null, "guerreiro nao prende");
		Snare.forced = -1;
		int n = 0;
		h.heroClass = HeroClass.DRUID;
		for (int i = 0; i < 4000; i++) {
			Snare.onBlow(h, foe);
			if (foe.buff(Snare.Held.class) != null) n++;
			Buff.detach(foe, Snare.Held.class);
		}
		check(n > 880 && n < 1120, "chance medida " + n / 40f + "%");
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
		int mid = Vitrine.cell(Vitrine.x0 + 4, Vitrine.y0 + 2);
		if (!photo) {
			//primeiro a tela inteira do Besteiro com o botão aceso
			if (frame == 0) setup(h, l, HeroClass.ARCHER, mid, mid + 1);
			if (frame == 8) h.rest(false);
			if (++frame > 60 && h.ready) {
				screen(dir, "prender_botao");
				photo = true;
				frame = 0;
			}
			return;
		}
		if (scene < CLS.length) {
			if (frame == 0) setup(h, l, CLS[scene], mid + 2, mid + 3);
			Vitrine.hideUi();
			boolean done = frame > 12 && step(h, ACTS[scene], CLS[scene] == HeroClass.ARCHER && act == 1 ? 24 : 9);
			Vitrine.camera();
			Vitrine.capture(dir, String.format("prender_%d_%s_%03d", scene, foe.buff(Snare.Held.class) != null ? "preso" : seen ? "solto" : "livre", frame));
			if (++frame > 600) done = true;
			if (done) {
				check(seen && !moved && held >= TURNS[scene], CLS[scene] + " prendeu por " + held + " turnos");
				if (CLS[scene] == HeroClass.ARCHER) check(foeAt == trapAt, "gnoll pisou na armadilha");
				scene++;
				frame = 0;
			}
			return;
		}
		int q = scene - CLS.length;
		if (q < QUICK) {
			int w = l.width();
			int[] around = {1, -1, w, -w, w + 1, w - 1, -w + 1, -w - 1, 1};
			if (frame++ == 0) {
				setup(h, l, HeroClass.ARCHER, mid, mid + around[q]);
				if (q == 0) ActionIndicator.setAction(Buff.affect(h, Other.class));
				//a última: paredes em volta, sem casa para pular
				if (q == QUICK - 1) for (int i = 1; i < 8; i++) floor(l, mid + around[i], Terrain.WALL);
			}
			if (frame > 4 && step(h, "rtrr", 2)) {
				boolean corner = q == QUICK - 1;
				check(seen && foeAt == (corner ? mid + 1 : trapAt) && (h.pos == mid) == corner, "armadilha " + (corner ? "encurralado" : "direcao " + q));
				if (q == 0) {
					check(ActionIndicator.action instanceof Other, "o especial volta para o botao depois da armadilha");
					Buff.detach(h, Other.class);
					ActionIndicator.action = null;
				}
				scene++;
				frame = 0;
			}
			return;
		}
		if (frame++ < 30 || !h.ready) return;
		rules(h);
		Game.fixedStep = 0;
		AutoTest.finish();
	}

	/** foto da tela inteira, com o botão */
	static void screen(String dir, String name) {
		Pixmap all = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), all, 6, true);
		all.dispose();
	}
}
