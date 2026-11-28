package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.QuickSlot;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/** Um poder do livro colocado numa vaga da barra: um toque já usa. */
public class PowerShortcut extends Item {

	private static final String AC_USE = "USE";
	private static final String AC_REMOVE = "REMOVE";
	private static final String POWER = "power";

	private int power = 0;

	{
		defaultAction = AC_USE;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	public PowerShortcut() {}

	private PowerShortcut(int power) {
		this.power = power;
	}

	@Override public Asset image() { return Fists.icon(power); }
	@Override public String name() { return Fists.title(power); }
	@Override public String desc() { return Fists.INFO[power]; }
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public boolean isSimilar(Item item) {
		return item instanceof PowerShortcut && ((PowerShortcut) item).power == power;
	}

	@Override
	public String status() {
		Fists book = Fists.of(Dungeon.hero);
		return book == null ? null : book.status();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_USE);
		actions.add(AC_REMOVE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_USE.equals(action)) return "USAR";
		if (AC_REMOVE.equals(action)) return "TIRAR";
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_REMOVE.equals(action)) {
			remove(hero, power);
		} else if (AC_USE.equals(action)) {
			Fists book = Fists.of(hero);
			if (book != null) book.choose(hero, power);
			else GLog.w("Você precisa do livro de poderes na mochila.");
		}
	}

	public static PowerShortcut find(Hero hero, int power) {
		for (PowerShortcut s : hero.belongings.getAllItems(PowerShortcut.class)) {
			if (s.power == power) return s;
		}
		return null;
	}

	public static void add(Hero hero, int power) {
		PowerShortcut shortcut = new PowerShortcut(power);
		if (!shortcut.collect(hero.belongings.backpack)) {
			GLog.w("A mochila está cheia.");
			return;
		}
		for (int slot = 0; slot < QuickSlot.SIZE; slot++) {
			if (Dungeon.quickslot.contains(shortcut)) break;
			if (Dungeon.quickslot.getItem(slot) == null) Dungeon.quickslot.setSlot(slot, shortcut);
		}
		if (Dungeon.quickslot.contains(shortcut)) {
			GLog.p(shortcut.name() + " foi para a barra.");
		} else {
			GLog.w("Barra cheia. Segure uma vaga e escolha " + shortcut.name() + " na mochila.");
		}
		Item.updateQuickslot();
	}

	public static void remove(Hero hero, int power) {
		PowerShortcut shortcut = find(hero, power);
		if (shortcut == null) return;
		shortcut.detachAll(hero.belongings.backpack);
		Dungeon.quickslot.clearItem(shortcut);
		Item.updateQuickslot();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(POWER, power);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		power = bundle.getInt(POWER);
	}
}
