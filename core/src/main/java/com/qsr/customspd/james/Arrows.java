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
		return "Flechas comuns. Ao pegar, vão direto para a Aljava do Arqueiro. Cada poder do arco gasta uma; o tiro comum não gasta.";
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return 3 * quantity; }

	/** a aljava do herói (equipada ou na mochila), ou null */
	public static Treasure.Quiver quiver(Hero hero) {
		return hero == null || hero.belongings == null ? null : hero.belongings.getItem(Treasure.Quiver.class);
	}

	/** com a aljava, as flechas pegas vão direto para ela (não ocupam a mochila) */
	@Override
	public boolean collect(com.qsr.customspd.items.bags.Bag container) {
		Treasure.Quiver q = quiver(com.qsr.customspd.Dungeon.hero);
		if (q != null) {
			q.arrows += quantity();
			q.updateQuickslot();
			return true;
		}
		return super.collect(container);
	}

	/** flechas que o herói tem (na aljava e, sem ela, na mochila) */
	public static int count(Hero hero) {
		if (hero == null) return 0;
		Treasure.Quiver q = quiver(hero);
		Arrows a = hero.belongings.getItem(Arrows.class);
		return (q == null ? 0 : q.arrows) + (a == null ? 0 : a.quantity());
	}

	/** gasta uma flecha; false se não tinha */
	public static boolean spend(Hero hero) {
		if (Cheats.charges()) return true;
		Treasure.Quiver q = quiver(hero);
		if (q != null && q.arrows > 0) {
			q.arrows--;
			q.updateQuickslot();
			return true;
		}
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
