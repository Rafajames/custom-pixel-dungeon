package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Bestiary;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.scenes.GameScene;

/**
 * Vitrine "tiro": o tiro comum da Caçadora e do Besteiro contra inimigos de verdade com armadura. Nenhum tiro que acerta
 * pode dar 0 de dano (James, 24/12). Linhas TIRO no relatorio.txt.
 */
public class ShotCheck {

	public static final boolean ON = "tiro".equals(System.getenv("JAMES_VITRINE"));

	private static final int SHOTS = 2000;
	private static final String[] FOES = {"Rat", "Crab", "Skeleton", "Guard", "Guard", "Golem", "armordwarf"};
	/** nível e força do herói contra cada um */
	private static final int[][] HERO = {{1, 10}, {4, 10}, {4, 10}, {6, 11}, {13, 13}, {30, 17}, {30, 17}};

	public static void frame(String dir) {
		for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
		if (!PowerCheck.findField()) {
			AutoTest.log("FALHA tiro: sem campo livre");
			AutoTest.finish();
			return;
		}
		try {
			for (HeroClass cls : new HeroClass[]{HeroClass.HUNTRESS, HeroClass.ARCHER}) {
				for (int i = 0; i < FOES.length; i++) measure(cls, FOES[i], HERO[i][0], HERO[i][1]);
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA tiro " + e + " " + (e.getStackTrace().length > 0 ? e.getStackTrace()[0] : ""));
		}
		AutoTest.finish();
	}

	private static void measure(HeroClass cls, String foe, int lvl, int str) {
		Hero hero = Dungeon.hero;
		PowerCheck.prepare(hero, cls, HeroSubClass.NONE);
		hero.lvl = lvl;
		hero.STR = str;
		SpiritBow bow = new SpiritBow();
		bow.identify();
		Mob mob = Bestiary.INSTANCE.create(foe);
		mob.pos = PowerCheck.cell(3, 0);
		GameScene.add(mob);
		mob.HT = 1000000;
		int hits = 0, zero = 0;
		long sum = 0;
		for (int i = 0; i < SHOTS; i++) {
			mob.HP = mob.HT;
			if (!hero.shoot(mob, bow.knockArrow())) continue;
			hits++;
			int took = mob.HT - mob.HP;
			sum += took;
			if (took == 0) zero++;
		}
		AutoTest.log((hits == 0 || zero > 0 ? "FALHA " : "OK ") + "TIRO " + cls + " nivel=" + lvl + " contra " + foe + ": ficha " + bow.shotMin() + "-" + bow.shotMax()
				+ ", acertos " + hits + "/" + SHOTS + ", zero " + Math.round(100f * zero / Math.max(1, hits)) + "%, media "
				+ String.format(java.util.Locale.ROOT, "%.1f", sum / (float) Math.max(1, hits)));
		mob.destroy();
		if (mob.sprite != null) mob.sprite.killAndErase();
	}
}
