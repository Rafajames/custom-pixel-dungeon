package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.utils.GLog;

/**
 * Sobra dos itens desmontados. Ficam guardados para pagar a Forja do Ferreiro;
 * o jogador escolhe quando trocar 10 por um Pergaminho de Melhoria (ação TROCAR).
 */
public class Fragments extends Item {

	public static final int PER_SCROLL = 10;

	{
		image = GeneralAsset.JAMES_FRAGMENT;
		stackable = true;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override public String name() { return Tr.t("fragments"); }
	private static final String AC_TRADE = "TRADE";

	@Override public String desc() {
		return Tr.t("Remains of dismantled items. They pay for the Blacksmith's Forge (raising the grade of weapons, armor and wands), or can be traded (") + PER_SCROLL + Tr.t(" for one) for Scrolls of Upgrade.");
	}

	@Override
	public java.util.ArrayList<String> actions(Hero hero) {
		java.util.ArrayList<String> actions = super.actions(hero);
		if (quantity() >= PER_SCROLL) {
			actions.add(AC_TRADE);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		return AC_TRADE.equals(action) ? Tr.t("TRADE") : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_TRADE.equals(action) && quantity() >= PER_SCROLL) {
			int rest = quantity() - PER_SCROLL;
			detachAll(hero.belongings.backpack);
			if (rest > 0) collectOrDrop(hero, new Fragments().quantity(rest));
			ScrollOfUpgrade scroll = new ScrollOfUpgrade();
			scroll.identify();
			collectOrDrop(hero, scroll);
			GLog.p(Tr.t("You traded ") + PER_SCROLL + Tr.t(" fragments for a Scroll of Upgrade!"));
			updateQuickslot();
		}
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }

	/** entrega os fragmentos, juntando com os que o herói já tem (não troca sozinho) */
	public static void give(Hero hero, int amount) {
		if (amount <= 0) return;
		collectOrDrop(hero, new Fragments().quantity(amount));
		GLog.p("+" + amount + Tr.t(" fragments."));
		updateQuickslot();
	}

	private static void collectOrDrop(Hero hero, Item item) {
		if (!item.collect(hero.belongings.backpack)) {
			Dungeon.level.drop(item, hero.pos).sprite.drop();
		}
	}
}
