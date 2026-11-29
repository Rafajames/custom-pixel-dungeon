package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.utils.GLog;

/** Sobra dos itens desmontados; juntando o bastante vira Pergaminho de Melhoria. */
public class Fragments extends Item {

	public static final int PER_SCROLL = 10;

	{
		image = GeneralAsset.JAMES_FRAGMENT;
		stackable = true;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override public String name() { return "Fragmentos"; }
	@Override public String desc() {
		return "Restos de itens desmontados. A cada " + PER_SCROLL + ", a bancada troca por um Pergaminho de Melhoria.";
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }

	/** entrega os fragmentos e troca cada grupo completo por um pergaminho */
	public static void give(Hero hero, int amount) {
		Fragments held = hero.belongings.getItem(Fragments.class);
		int total = amount + (held == null ? 0 : held.quantity());
		if (held != null) held.detachAll(hero.belongings.backpack);

		for (; total >= PER_SCROLL; total -= PER_SCROLL) {
			ScrollOfUpgrade scroll = new ScrollOfUpgrade();
			scroll.identify();
			collectOrDrop(hero, scroll);
			GLog.p("Você ganhou um Pergaminho de Melhoria!");
		}
		if (total > 0) {
			Item rest = new Fragments().quantity(total);
			collectOrDrop(hero, rest);
		}
		updateQuickslot();
	}

	private static void collectOrDrop(Hero hero, Item item) {
		if (!item.collect(hero.belongings.backpack)) {
			Dungeon.level.drop(item, hero.pos).sprite.drop();
		}
	}
}
