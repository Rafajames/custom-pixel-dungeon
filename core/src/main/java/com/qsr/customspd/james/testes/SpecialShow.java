package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.james.BeeSwarm;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.ClassSpecial;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.IceSheet;
import com.qsr.customspd.james.PactCopy;
import com.qsr.customspd.james.PowerCore;
import com.qsr.customspd.james.Slingshot;
import com.qsr.customspd.james.SoulLink;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.ui.ActionIndicator;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Vitrine "especial_CLASSE" (FIGHTER, ARCHER, SPECTRAL, SUMMONER, WARRIOR, ROGUE, DRUID): confere a carga pelos golpes de
 * verdade, o botão, a gravação e o efeito do especial novo (ClassSpecial) e grava a cena para a prévia.
 */
public class SpecialShow {

	private static final String ENV = System.getenv("JAMES_VITRINE");
	public static final boolean ON = ENV != null && ENV.startsWith("especial_");

	private static final int CHARGE = 20, SHOW = 60, USE = 90;
	private static int frame = 0, hp, others, shots = 0, spent;
	private static float turn;
	private static boolean ok = true;
	private static final ArrayList<Mob> foes = new ArrayList<>();

	public static HeroClass heroClass() {
		return HeroClass.valueOf(ENV.substring("especial_".length()));
	}

	private static void check(boolean good, String what) {
		AutoTest.log((good ? "OK" : "FALHA") + " especial " + heroClass() + " " + what);
		ok &= good;
	}

	/** alvo parado; só o do Ladino conta como surpresa */
	public static class Foe extends Gnoll {
		@Override public boolean surprisedBy(Char enemy, boolean attacking) { return heroClass() == HeroClass.ROGUE; }
		@Override public void notice() { }
	}

	/** outra figura, para não confundir com o companheiro do Invocador */
	public static class Rival extends com.qsr.customspd.actors.mobs.Skeleton {
		@Override public boolean surprisedBy(Char enemy, boolean attacking) { return false; }
		@Override public void notice() { }
	}

	private static Mob foe(int x, int y, int life) {
		Mob g = heroClass() == HeroClass.SUMMONER ? new Rival() : new Foe();
		g.HP = g.HT = life;
		g.pos = Vitrine.cell(x, y);
		g.state = g.PASSIVE;
		GameScene.add(g);
		Dungeon.level.occupyCell(g);
		foes.add(g);
		return g;
	}

	private static int length(HeroClass c) {
		return USE + (c == HeroClass.DRUID || c == HeroClass.SUMMONER ? 200 : c == HeroClass.SPECTRAL ? 110 : 80);
	}

	public static void frame(String dir) {
		final Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		HeroClass cls = hero.heroClass;
		if (frame == 0) {
			Game.fixedStep = 1 / 30f;
			HeroSprite.followCamera = false;
			if (!Vitrine.findArea(l)) {
				check(false, "area");
				AutoTest.finish();
				return;
			}
			setup(hero, l, cls);
		}
		Vitrine.hideUi();
		ClassSpecial s = hero.buff(ClassSpecial.class);
		Char enemy = foes.get(0);
		if (frame < USE) for (Mob m : foes) m.HP = m.HT;

		//carga pelos golpes de verdade
		if (frame >= CHARGE && frame < SHOW && hero.ready && (s == null || !s.ready())) {
			if (cls == HeroClass.ARCHER || cls == HeroClass.DRUID) {
				if (cls == HeroClass.ARCHER) hero.shoot(enemy, hero.belongings.getItem(SpiritBow.class).knockArrow());
				else if (shots++ == 0) hero.belongings.getItem(Slingshot.class).new Pebble().cast(hero, enemy.pos);
				else ClassSpecial.onSling(hero, enemy);
			} else if (cls == HeroClass.SUMMONER) {
				for (Char a : l.mobs.toArray(new Mob[0])) if (a instanceof PactCopy) a.attack(enemy);
			} else hero.attack(enemy);
			for (Mob m : foes) {
				m.HP = m.HT;
				for (Buff b : m.buffs().toArray(new Buff[0])) if (b.type == Buff.buffType.NEGATIVE) b.detach();
			}
		}
		if (frame == SHOW) {
			check(s != null && s.ready() && ActionIndicator.action == s, "carregou e acendeu o botao");
			Bundle b = new Bundle();
			s.storeInBundle(b);
			ClassSpecial copy = new ClassSpecial();
			copy.restoreFromBundle(b);
			copy.target = hero;
			check(copy.ready(), "gravou");
			for (Mob m : foes) for (Buff buff : m.buffs().toArray(new Buff[0])) if (buff.type == Buff.buffType.NEGATIVE) buff.detach();
		}
		if (frame == USE) {
			if (cls == HeroClass.SPECTRAL) {
				enemy.HP = enemy.HT;
				//Gelo Eterno: a investida também põe o bloco de gelo
				for (java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer> tier : hero.talents) {
					if (tier.containsKey(com.qsr.customspd.actors.hero.Talent.SP_ETERNAL_ICE)) tier.put(com.qsr.customspd.actors.hero.Talent.SP_ETERNAL_ICE, 3);
				}
			}
			hp = enemy.HP;
			others = 0;
			for (Mob m : foes) if (m != enemy) others += m.HP;
			hero.HP = hero.HT;
			turn = com.qsr.customspd.actors.Actor.now();
			spent = Fists.of(hero) == null ? 0 : Fists.of(hero).energy();
			s.doAction();
			check(!hero.ready && hero.buff(ClassSpecial.class) == null && ActionIndicator.action != s, "usou e apagou o botao");
		}
		//turnos parados para as abelhas e o elo andarem
		if (frame > USE + 45 && (cls == HeroClass.DRUID || cls == HeroClass.SUMMONER) && frame % 24 == 0 && hero.ready) {
			if (cls == HeroClass.SUMMONER && frame < USE + 190 && hero.buff(SoulLink.class) != null) {
				int before = hero.HP, allies = life(l);
				enemy.sprite.attack(hero.pos, new com.watabou.utils.Callback() {
					@Override
					public void call() {
						foes.get(0).sprite.idle();
					}
				});
				hero.damage(12, enemy);
				check(hero.HP == before && life(l) < allies, "elo passou o dano: aliados " + allies + " para " + life(l));
			}
			hero.rest(false);
		}
		if (frame == length(cls)) {
			int dealt = hp - enemy.HP, rest = -others;
			for (Mob m : foes) if (m != enemy) rest += m.HP;
			AutoTest.log("especial " + cls + " dano no alvo " + dealt + ", nos outros " + -rest + ", turnos " + (com.qsr.customspd.actors.Actor.now() - turn));
			check(hero.ready, "heroi livre no fim");
			check(Fists.of(hero) == null || Fists.of(hero).energy() >= spent, "nao gastou energia");
			if (cls != HeroClass.SUMMONER) check(dealt > 0, "machucou");
			if (cls == HeroClass.FIGHTER || cls == HeroClass.ARCHER || cls == HeroClass.SPECTRAL || cls == HeroClass.WARRIOR)
				check(rest == 0, "so um inimigo");
			if (cls == HeroClass.ROGUE) check(rest < 0, "acertou os outros");
			if (cls == HeroClass.SPECTRAL) check(hero.pos == Vitrine.cell(Vitrine.x0 + 6, y()) && IceSheet.at(Vitrine.cell(Vitrine.x0 + 4, y())) != null && IceSheet.at(hero.pos) == null, "parou atras do inimigo e deixou gelo");
			if (cls == HeroClass.WARRIOR) check(enemy.pos == Vitrine.cell(Vitrine.x0 + 7, y()), "jogou 2 casas para tras");
			if (cls == HeroClass.DRUID) check(hero.buff(BeeSwarm.class) == null, "abelhas foram embora");
			if (cls == HeroClass.SUMMONER) check(hero.buff(SoulLink.class) == null, "elo acabou");
		}
		if (cls == HeroClass.SPECTRAL && frame == USE + 28) {
			Frost ice = enemy.buff(Frost.class);
			check(ice != null, "congelou");
			com.qsr.customspd.james.EternalIce block = com.qsr.customspd.james.EternalIce.of(enemy);
			check(block != null, "bloco do Gelo Eterno em volta");
			//ao reabrir o jogo o inimigo ganha o desenho de novo por aqui
			if (ice != null && block != null) {
				block.killAndErase();
				ice.fx(true);
				check(com.qsr.customspd.james.EternalIce.of(enemy) != null, "o bloco volta ao reabrir o jogo");
			}
		}
		Vitrine.camera();
		if (frame >= SHOW) Vitrine.capture(dir, String.format("especial_%s_%03d", cls, frame - SHOW));
		if (++frame > length(cls)) {
			Game.fixedStep = 0;
			AutoTest.finish();
		}
	}

	private static int y() {
		return Vitrine.y0 + Vitrine.H / 2;
	}

	private static int life(Level l) {
		int n = 0;
		for (Mob m : l.mobs) if (m.alignment == Char.Alignment.ALLY) n += m.HP;
		return n;
	}

	private static void setup(Hero hero, Level l, HeroClass cls) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (com.qsr.customspd.items.Heap h : new ArrayList<>(l.heaps.valueList())) h.destroy();
		for (int dy = -1; dy <= Vitrine.H; dy++) for (int dx = -1; dx < Vitrine.W + 2; dx++) {
			int c = Vitrine.cell(Vitrine.x0 + dx, Vitrine.y0 + dy);
			if (l.traps.get(c) != null) l.traps.remove(c);
			if (l.map[c] != Terrain.EMPTY) {
				Level.set(c, Terrain.EMPTY);
				GameScene.updateMap(c);
			}
		}
		for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
		hero.subClass = HeroSubClass.NONE;
		hero.lvl = 20;
		hero.updateHT(true);
		int x = Vitrine.x0, y = y();
		boolean melee = cls == HeroClass.FIGHTER || cls == HeroClass.WARRIOR;
		hero.pos = Vitrine.cell(melee ? x + 4 : x + 1, y);
		hero.sprite.place(hero.pos);
		if (melee) {
			foe(x + 5, y, 400);
			foe(x + 7, y - 2, 400);
		} else if (cls == HeroClass.SPECTRAL) {
			hero.pos = Vitrine.cell(x + 3, y);
			hero.sprite.place(hero.pos);
			foe(x + 5, y, 400);
			foe(x + 7, y - 2, 400);
		} else if (cls == HeroClass.ROGUE) {
			foe(x + 5, y, 400);
			foe(x + 7, y - 2, 400);
			foe(x + 7, y + 2, 400);
		} else if (cls == HeroClass.DRUID) {
			foe(x + 5, y, 400);
			foe(x + 8, y - 1, 400);
		} else if (cls == HeroClass.SUMMONER) {
			hero.pos = Vitrine.cell(x + 4, y);
			hero.sprite.place(hero.pos);
			foe(x + 5, y, 4000);
		} else {
			foe(x + 7, y, 400);
			foe(x + 8, y - 2, 400);
		}
		hero.sprite.turnTo(hero.pos, foes.get(0).pos);
		hero.sprite.idle();
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		Arrays.fill(l.discoverable, true);
		GameScene.updateFog();
		if (cls == HeroClass.SUMMONER) {
			hero.belongings.artifact.execute(hero, "POWER");
			Fists.of(hero).choose(hero, 9);
		}
		//quem tem poderes no botão: o especial toma o lugar e depois devolve
		if (cls == HeroClass.FIGHTER) PowerCore.of(hero).setQuick(0);
	}
}
