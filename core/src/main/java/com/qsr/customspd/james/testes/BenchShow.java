package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.items.armor.MailArmor;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.james.SalvageBench;
import com.watabou.noosa.Game;

/**
 * Teste da Bancada (JAMES_VITRINE=bancada): quais armaduras ela aceita. Sem identificar, comum e lendária
 * devem ser recusadas do mesmo jeito; identificada e comum, aceita; identificada e lendária, recusada.
 */
public class BenchShow {

	public static final boolean ON = "bancada".equals(System.getenv("JAMES_VITRINE"));

	private static int step = 0;

	private static void check(String label, Item item) {
		Dungeon.hero.belongings.backpack.items.add(item);
		AutoTest.log("BANCADA " + label + " accepted=" + SalvageBench.canSalvage(item));
	}

	public static void frame(String dir) {
		Game.fixedStep = 1 / 30f;
		step++;
		if (step == 1) {
			MailArmor a = new MailArmor();
			check("unidentified common", a);
			MailArmor b = new MailArmor();
			b.rarity = 3;
			check("unidentified legendary", b);
			MailArmor c = new MailArmor();
			c.identify();
			check("identified common", c);
			MailArmor d = new MailArmor();
			d.rarity = 3;
			d.identify();
			check("identified legendary", d);
			Game.fixedStep = 0;
			AutoTest.log("OK previa bancada");
			AutoTest.finish();
		}
	}
}
