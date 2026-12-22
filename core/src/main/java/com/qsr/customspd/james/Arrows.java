package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;

/** Flechas: a munição dos poderes do Arqueiro. O tiro comum do arco não gasta. */
public class Arrows extends Item {

	/** quantas vêm em cada pacote achado na masmorra */
	public static final int PACK = 5;

	{
		image = GeneralAsset.JAMES_BOLTS;
		stackable = true;
		levelKnown = true;
		cursedKnown = true;
	}

	public Arrows() { this(PACK); }

	public Arrows(int amount) { quantity = amount; }

	@Override public String name() { return Tr.t("Bolts"); }
	@Override public String desc() {
		return Tr.t("Short, heavy crossbow bolts made by dwarves. They move to the Bolt Quiver by themselves when it has room. Each crossbow power spends one bolt from the quiver; the regular shot spends none.");
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return 3 * quantity; }

	/** a aljava do herói (equipada ou na mochila), ou null */
	public static Treasure.Quiver quiver(Hero hero) {
		return hero == null || hero.belongings == null ? null : hero.belongings.getItem(Treasure.Quiver.class);
	}

	/** as flechas pegas ficam na mochila e passam para a aljava se houver espaço */
	@Override
	public boolean collect(com.qsr.customspd.items.bags.Bag container) {
		if (!super.collect(container)) return false;
		Hero hero = com.qsr.customspd.Dungeon.hero;
		Treasure.Quiver q = quiver(hero);
		if (q != null) q.refill(hero);
		return true;
	}

	/** flechas prontas para os poderes: as da aljava (sem aljava, as da mochila) */
	public static int count(Hero hero) {
		if (hero == null) return 0;
		Treasure.Quiver q = quiver(hero);
		if (q != null) return q.arrows;
		Arrows a = hero.belongings.getItem(Arrows.class);
		return a == null ? 0 : a.quantity();
	}

	/** gasta uma flecha; false se não tinha */
	public static boolean spend(Hero hero) {
		if (Cheats.charges()) return true;
		Treasure.Quiver q = quiver(hero);
		if (q != null) return q.take(hero);
		Arrows a = hero == null ? null : hero.belongings.getItem(Arrows.class);
		if (a == null) return false;
		a.detach(hero.belongings.backpack);
		return true;
	}

	/** devolve flechas (talento Recarga Arcana) */
	public static void give(Hero hero, int amount) {
		Arrows a = new Arrows(amount);
		if (!a.collect()) com.qsr.customspd.Dungeon.level.drop(a, hero.pos).sprite.drop();
	}
}
