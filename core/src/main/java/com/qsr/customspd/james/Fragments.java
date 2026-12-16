package com.qsr.customspd.james;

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

	@Override public String name() { return "Fragmentos"; }
	private static final String AC_TRADE = "TRADE";
	private static final String AC_RUNE = "RUNE";

	@Override public String desc() {
		return "Restos de itens desmontados. Pagam a Forja do Ferreiro (subir o grau de armas, armaduras e varinhas), "
				+ "ou podem ser trocados (" + PER_SCROLL + " por um) por Pergaminhos de Melhoria.";
	}

	@Override
	public java.util.ArrayList<String> actions(Hero hero) {
		java.util.ArrayList<String> actions = super.actions(hero);
		if (quantity() >= PER_SCROLL) {
			actions.add(AC_TRADE);
			actions.add(AC_RUNE);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_RUNE.equals(action)) return "RUNA DE AFIAR";
		return AC_TRADE.equals(action) ? "TROCAR" : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_RUNE.equals(action) && quantity() >= PER_SCROLL) {
			int rest = quantity() - PER_SCROLL;
			detachAll(hero.belongings.backpack);
			if (rest > 0) collectOrDrop(hero, new Fragments().quantity(rest));
			collectOrDrop(hero, new SharpenRune());
			GLog.p("Você trocou " + PER_SCROLL + " fragmentos por uma Runa de Afiar!");
			updateQuickslot();
		}
		if (AC_TRADE.equals(action) && quantity() >= PER_SCROLL) {
			int rest = quantity() - PER_SCROLL;
			detachAll(hero.belongings.backpack);
			if (rest > 0) collectOrDrop(hero, new Fragments().quantity(rest));
			ScrollOfUpgrade scroll = new ScrollOfUpgrade();
			scroll.identify();
			collectOrDrop(hero, scroll);
			GLog.p("Você trocou " + PER_SCROLL + " fragmentos por um Pergaminho de Melhoria!");
			updateQuickslot();
		}
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }

	/** entrega os fragmentos, juntando com os que o herói já tem (não troca sozinho) */
	public static void give(Hero hero, int amount) {
		if (amount <= 0) return;
		collectOrDrop(hero, new Fragments().quantity(amount));
		GLog.p("+" + amount + " fragmentos.");
		updateQuickslot();
	}

	private static void collectOrDrop(Hero hero, Item item) {
		if (!item.collect(hero.belongings.backpack)) {
			Dungeon.level.drop(item, hero.pos).sprite.drop();
		}
	}
}
