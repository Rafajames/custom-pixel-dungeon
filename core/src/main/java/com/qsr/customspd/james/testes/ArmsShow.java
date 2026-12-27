package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Daze;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.melee.Sai;
import com.qsr.customspd.james.AldricBlade;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Weapons;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

/** Vitrine "duelista": usa a habilidade da Duelista em cada arma criada para o jogo, confere o efeito e grava a cena. */
public class ArmsShow {

	public static final boolean ON = "duelista".equals(System.getenv("JAMES_VITRINE"));

	private static final int BIG = 100000, START = 12, SECOND = 45, LENGTH = 95;
	private static final ArrayList<Mob> foes = new ArrayList<>();
	private static MeleeWeapon weapon;
	private static int scene = -1, frame = 0, wait = 0, from;
	private static float energy;

	private static MeleeWeapon arm(int i) {
		switch (i) {
			case 0: return new Weapons.ThunderBlade();
			case 1: return new AldricBlade();
			case 2: return new Weapons.IceKatana();
			case 3: return new Weapons.SeismicHammer();
			case 4: return new Weapons.Cudgel();
			case 5: return new Weapons.VampireScythe();
			case 6: return new Weapons.DruidSickle();
			case 7: return new Weapons.HunterDagger();
			case 8: return new Weapons.CombatGloves();
			default: return null;
		}
	}

	private static void check(boolean good, String what) {
		AutoTest.log((good ? "OK" : "FALHA") + " duelista " + weapon.name() + ": " + what);
	}

	private static Mob foe(int dx, int dy, int hp) {
		Mob g = new CrownShow.Foe();
		g.pos = Vitrine.cell(Vitrine.x0 + dx, Vitrine.y0 + Vitrine.H / 2 + dy);
		GameScene.add(g);
		g.HP = g.HT = hp;
		g.state = g.HUNTING;
		Dungeon.level.occupyCell(g);
		foes.add(g);
		return g;
	}

	private static float charges(Hero hero) {
		MeleeWeapon.Charger c = hero.buff(MeleeWeapon.Charger.class);
		return c.charges + c.partialCharge;
	}

	/** pelo mesmo caminho do jogador: a ação da arma e o toque no inimigo */
	private static void use(Hero hero, Char target) {
		energy = charges(hero);
		weapon.execute(hero, weapon.defaultAction());
		if (GameScene.isCellSelecting()) GameScene.handleCell(target.pos);
		if (GameScene.isCellSelecting()) GameScene.cancelCellSelector();
	}

	private static void setup(Hero hero) {
		foes.clear();
		int x = PowerCheck.x0, y = PowerCheck.y0;
		PowerCheck.x0 = Vitrine.x0;
		PowerCheck.y0 = Vitrine.y0;
		PowerCheck.prepare(hero, HeroClass.DUELIST, HeroSubClass.NONE);
		PowerCheck.x0 = x;
		PowerCheck.y0 = y;
		for (Buff b : hero.buffs().toArray(new Buff[0])) if (b instanceof Haste || b instanceof Invisibility || b instanceof Sai.ComboStrikeTracker || b instanceof MeleeWeapon.Charger) b.detach();
		hero.lvl = 30;
		hero.STR = 17;
		hero.updateHT(true);
		weapon.identify();
		for (int i = 0; i < 9; i++) weapon.upgrade();
		weapon.cursed = false;
		hero.belongings.weapon = weapon;
		weapon.activate(hero);
		hero.buff(MeleeWeapon.Charger.class).charges = 8;
		hero.pos = Vitrine.cell(Vitrine.x0 + 3, Vitrine.y0 + Vitrine.H / 2);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
		from = hero.pos;
		Dungeon.observe();
		Arrays.fill(Dungeon.level.visited, true);
		Arrays.fill(Dungeon.level.discoverable, true);
		GameScene.updateFog();
	}

	/** a ficha e o toque: a Duelista tem a habilidade, o Espectral e os outros não */
	private static void sheet(Hero hero) {
		String text = weapon.info();
		check(MeleeWeapon.AC_ABILITY.equals(weapon.defaultAction()) && weapon.actions(hero).contains(MeleeWeapon.AC_ABILITY)
				&& text.contains("Duelista pode") && !text.contains("%d") && !text.contains("NO TEXT"), "ficha com a habilidade");
		AutoTest.log("FICHA " + weapon.name() + " [" + weapon.actionName(MeleeWeapon.AC_ABILITY, hero) + "] " + text.substring(text.indexOf("A Duelista pode")).replace("\n", " "));
		for (HeroClass c : new HeroClass[]{HeroClass.SPECTRAL, HeroClass.WARRIOR}) {
			hero.heroClass = c;
			String other = weapon.info();
			check(!MeleeWeapon.AC_ABILITY.equals(weapon.defaultAction()) && !weapon.actions(hero).contains(MeleeWeapon.AC_ABILITY)
					&& !other.contains("Duelista") && !other.contains("NO TEXT"), "sem habilidade para " + c);
		}
		hero.heroClass = HeroClass.DUELIST;
	}

	private static void place(Hero hero) {
		if (scene <= 1) { foe(4, 0, 5); foe(4, 1, BIG); }
		else if (scene == 2) foe(5, 0, BIG);
		else if (scene == 7) foe(6, 0, BIG);
		else { foe(4, 0, BIG); foe(5, 1, BIG); }
		if (scene == 8) for (int i = 0; i < 2; i++) Buff.affect(hero, Sai.ComboStrikeTracker.class).addHit();
	}

	private static void after(Hero hero) {
		Mob a = foes.get(0);
		int cost = Math.round((energy - charges(hero)) * 10); //décimos: a carga também volta um pouco a cada turno
		boolean two = scene >= 3 && scene <= 7;
		check(Math.abs(cost - (two ? 20 : 10)) <= 2, "gastou " + cost / 10f + " carga");
		if (scene <= 1) check(!a.isAlive() && weapon.abilityChargeUse(hero, null) == 0, "matou e o próximo corte sai de graça");
		else if (scene == 2) check(hero.pos != from && Dungeon.level.adjacent(hero.pos, a.pos) && a.HP < BIG, "avançou e bateu " + (BIG - a.HP));
		else if (scene <= 4) check(a.buff(Daze.class) != null && a.HP < BIG, "atordoou e bateu " + (BIG - a.HP));
		else if (scene <= 6) check(a.buff(Bleeding.class) != null, "sangrando");
		else if (scene == 7) check(hero.buff(Invisibility.class) != null && hero.invisible > 0, "invisível");
		else check(BIG - a.HP > weapon.max(), "combinação bateu " + (BIG - a.HP) + ", mais que o golpe máximo " + weapon.max());
	}

	public static void frame(String dir) {
		final Hero hero = Dungeon.hero;
		if (scene < 0) {
			Game.fixedStep = 1 / 30f;
			HeroSprite.followCamera = false;
			if (!Vitrine.findArea(Dungeon.level)) {
				AutoTest.log("FALHA duelista: area");
				AutoTest.finish();
				return;
			}
			for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
			scene = 0;
		}
		if (frame == 0) {
			if (!hero.ready && ++wait < 300) return;
			wait = 0;
			weapon = arm(scene);
			if (weapon == null) {
				Game.fixedStep = 0;
				AutoTest.finish();
				return;
			}
			setup(hero);
			sheet(hero);
			place(hero);
		}
		Vitrine.hideUi();
		hero.HP = hero.HT;
		if (frame == START) {
			Random.pushGenerator(5);
			use(hero, foes.get(0));
			Random.popGenerator();
		}
		if (frame == START + 25) after(hero);
		if (frame == SECOND && scene <= 1) use(hero, foes.get(1));
		if (frame == SECOND + 25 && scene <= 1) check(charges(hero) >= energy && foes.get(1).HP < BIG, "segundo corte de graça");
		Vitrine.camera();
		if (frame >= 6) Vitrine.capture(dir, String.format("duelista_%d_%03d", scene, frame - 6));
		if (++frame > LENGTH) {
			scene++;
			frame = 0;
		}
	}
}
