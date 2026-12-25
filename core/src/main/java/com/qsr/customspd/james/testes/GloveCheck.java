package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Bestiary;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.Gauntlet;
import com.qsr.customspd.items.weapon.melee.Gloves;
import com.qsr.customspd.items.weapon.melee.Sai;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Weapons;
import com.qsr.customspd.scenes.GameScene;

/**
 * Vitrine "luvas" (James, 24/12): dano por turno do Lutador com cada luva e manopla, contra inimigos com armadura.
 * Linhas LUVAS no relatorio.txt.
 */
public class GloveCheck {

	public static final boolean ON = "luvas".equals(System.getenv("JAMES_VITRINE"));

	private static final int HITS = 6000;
	private static final String[] NAMES = {"maos", "combate", "tachas", "sai", "manopla"};
	/** nível, força, nível da luva */
	private static final int[][] HERO = {{10, 14, 2}, {30, 18, 8}};
	private static final String[] FOES = {"Guard", "Golem"};

	private static Weapon weapon(int i) {
		switch (i) {
			case 1: return new Weapons.CombatGloves();
			case 2: return new Gloves();
			case 3: return new Sai();
			case 4: return new Gauntlet();
			default: return null;
		}
	}

	public static void frame(String dir) {
		for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
		if (!PowerCheck.findField()) {
			AutoTest.log("FALHA luvas: sem campo livre");
			AutoTest.finish();
			return;
		}
		try {
			for (int h = 0; h < HERO.length; h++) for (int w = 0; w < NAMES.length; w++) measure(HERO[h], FOES[h], w);
		} catch (Throwable e) {
			AutoTest.log("FALHA luvas " + e + " " + (e.getStackTrace().length > 0 ? e.getStackTrace()[0] : ""));
		}
		AutoTest.finish();
	}

	private static void measure(int[] set, String foe, int i) {
		Hero hero = Dungeon.hero;
		PowerCheck.prepare(hero, HeroClass.FIGHTER, HeroSubClass.NONE);
		hero.lvl = set[0];
		hero.STR = set[1];
		Weapon w = weapon(i);
		if (w != null) {
			w.level(set[2]);
			w.identify();
		}
		hero.belongings.weapon = w;
		Mob mob = Bestiary.INSTANCE.create(foe);
		mob.pos = PowerCheck.cell(1, 0);
		GameScene.add(mob);
		mob.HT = 1000000;
		long sum = 0;
		for (int n = 0; n < HITS; n++) {
			mob.HP = mob.HT;
			hero.attack(mob);
			sum += mob.HT - mob.HP;
		}
		float delay = hero.attackDelay();
		AutoTest.log("OK LUVAS nivel=" + set[0] + " +" + (w == null ? 0 : set[2]) + " " + NAMES[i] + " contra " + foe + ": por golpe "
				+ String.format(java.util.Locale.ROOT, "%.1f", sum / (float) HITS) + ", golpes por turno " + 1 / delay
				+ ", por turno " + Math.round(sum / (float) HITS / delay));
		hero.belongings.weapon = null;
		mob.destroy();
		if (mob.sprite != null) mob.sprite.killAndErase();
	}
}
