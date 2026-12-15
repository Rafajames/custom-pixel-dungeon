package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;

/** Flechas: a munição dos poderes do Arqueiro. O tiro comum do arco não gasta. */
public class Arrows extends Item {

	/** quantas vêm em cada pacote achado na masmorra */
	public static final int PACK = 5;

	{
		image = GeneralAsset.JAMES_ARROWS;
		stackable = true;
		levelKnown = true;
		cursedKnown = true;
	}

	public Arrows() { this(PACK); }

	public Arrows(int amount) { quantity = amount; }

	@Override public String name() { return "Flechas"; }
	@Override public String desc() {
		return "Flechas comuns. Cada poder do arco do Arqueiro gasta uma. O tiro comum do arco não gasta flecha.";
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return 3 * quantity; }

	/** flechas na mochila */
	public static int count(Hero hero) {
		if (hero == null) return 0;
		Arrows a = hero.belongings.getItem(Arrows.class);
		return a == null ? 0 : a.quantity();
	}

	/** gasta uma flecha; false se não tinha */
	public static boolean spend(Hero hero) {
		if (Cheats.charges()) return true;
		Arrows a = hero == null ? null : hero.belongings.getItem(Arrows.class);
		if (a == null) return false;
		a.detach(hero.belongings.backpack);
		return true;
	}

	/** devolve uma flecha (talento Recarga Arcana) */
	public static void give(Hero hero, int amount) {
		Arrows a = new Arrows(amount);
		if (!a.collect()) com.qsr.customspd.Dungeon.level.drop(a, hero.pos).sprite.drop();
	}
}
