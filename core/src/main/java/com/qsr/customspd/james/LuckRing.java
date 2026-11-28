package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/** Anel de 100% de sorte: liga e desliga pelo próprio item. */
public class LuckRing extends Item {

	private static final String AC_TOGGLE = "TOGGLE";
	private static final String ON = "on";

	private boolean on = false;

	{
		image = GeneralAsset.JAMES_LUCK_RING;
		defaultAction = AC_TOGGLE;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	/** verdadeiro se este personagem é o herói com o anel ligado */
	public static boolean active(Char ch){
		if (ch == null || ch != Dungeon.hero || Dungeon.hero.belongings == null) return false;
		LuckRing ring = Dungeon.hero.belongings.getItem(LuckRing.class);
		return ring != null && ring.on;
	}

	@Override public String name() { return "Anel da Sorte"; }
	@Override public String desc() {
		return "Ligado: você desvia de todos os ataques, nunca erra e os encantamentos da sua arma disparam muito mais. "
				+ "Não protege de armadilhas, fogo, gás ou fome. Está " + (on ? "LIGADO." : "DESLIGADO.");
	}
	@Override public String status() { return on ? "ON" : "OFF"; }
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public ItemSprite.Glowing glowing() { return on ? new ItemSprite.Glowing(0xFFD700) : null; }
	@Override public String actionName(String action, Hero hero) {
		return AC_TOGGLE.equals(action) ? (on ? "DESLIGAR" : "LIGAR") : super.actionName(action, hero);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_TOGGLE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_TOGGLE.equals(action)){
			on = !on;
			if (on) GLog.p("A sorte está do seu lado: anel LIGADO.");
			else GLog.w("Anel da Sorte DESLIGADO.");
			updateQuickslot();
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ON, on);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		on = bundle.getBoolean(ON);
	}
}
