package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.james.Staves;
import com.watabou.noosa.Game;

/**
 * Teste da varinha que não se revela com o uso (JAMES_VITRINE=varinhaid): dispara uma varinha nova
 * e anota quando ela se identifica, antes e depois de o herói ganhar experiência.
 */
public class WandIdShow {

	public static final boolean ON = "varinhaid".equals(System.getenv("JAMES_VITRINE"));

	private static int step = 0;
	private static Wand wand;

	public static void frame(String dir) {
		Game.fixedStep = 1 / 30f;
		Hero hero = Dungeon.hero;
		step++;
		try {
			if (step == 1) {
				wand = new Staves.Void();
				wand.identify(false);
				wand.collect();
				Item.curUser = hero;
				AutoTest.log("VARINHA inicio identificada=" + wand.isIdentified());
			}
			if (step > 1 && step <= 40) {
				hero.HP = hero.HT;
				Item.curUser = hero;
				wand.curCharges = wand.maxCharges;
				wand.wandUsed();
				AutoTest.log("VARINHA uso " + (step - 1) + " identificada=" + wand.isIdentified() + " xp=" + hero.exp + " nivel=" + hero.lvl);
			}
			if (step == 41) {
				hero.earnExp(hero.maxExp() - hero.exp, WandIdShow.class);
				AutoTest.log("VARINHA ganhou nivel, agora nivel=" + hero.lvl + " identificada=" + wand.isIdentified());
			}
			if (step > 41 && step <= 50) {
				hero.HP = hero.HT;
				Item.curUser = hero;
				wand.curCharges = wand.maxCharges;
				wand.wandUsed();
				AutoTest.log("VARINHA depois uso " + (step - 41) + " identificada=" + wand.isIdentified());
			}
			if (step > 50) {
				Game.fixedStep = 0;
				AutoTest.log("OK previa varinhaid");
				AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA varinhaid: " + e);
			AutoTest.finish();
		}
	}
}
