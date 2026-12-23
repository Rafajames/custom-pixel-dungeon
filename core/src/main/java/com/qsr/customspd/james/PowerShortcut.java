package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.QuickSlot;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.ui.QuickSlotButton;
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
	@Override public String desc() { return Fists.describe(power); }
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
		//Druida: os poderes e os animais não têm menu para voltar, então o botão não se apaga
		if (!Druid.is(hero)) actions.add(AC_REMOVE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_USE.equals(action)) return Tr.t("USE");
		if (AC_REMOVE.equals(action)) return Tr.t("REMOVE");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_REMOVE.equals(action)) {
			remove(hero, power);
		} else if (AC_USE.equals(action)) {
			Fists book = Fists.of(hero);
			//como a varinha: o primeiro toque marca o inimigo, o segundo dispara nele
			usesTargeting = false;
			if (book == null) {
				GLog.w(Tr.t("This power hasn't been unlocked in the talents yet."));
				return;
			}
			if (Fists.aims(power) && Fists.unlocked(power) && book.canPay(power)) {
				Char enemy = bestTarget(hero, power);
				if (enemy != null) {
					QuickSlotButton.target(enemy);
					usesTargeting = true;
				}
			}
			book.choose(hero, power);
		}
	}

	/** o último alvo se ainda servir; senão o inimigo visível mais próximo */
	static Char bestTarget(Hero hero, int power) {
		Char best = null;
		int bestDistance = Integer.MAX_VALUE;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.alignment != Char.Alignment.ENEMY || !mob.isAlive() || mob.invisible > 0
					|| !Dungeon.level.heroFOV[mob.pos]) continue;
			if (Fists.melee(power) && !Dungeon.level.adjacent(hero.pos, mob.pos)) continue;
			int distance = Dungeon.level.distance(hero.pos, mob.pos);
			if (mob == QuickSlotButton.lastTarget) distance = -1;
			if (distance < bestDistance) {
				best = mob;
				bestDistance = distance;
			}
		}
		return best;
	}

	//os poderes não são projéteis: miram direto na casa do inimigo
	@Override
	public int targetingPos(Hero user, int dst) {
		return dst;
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
			GLog.w(Tr.t("Your backpack is full."));
			return;
		}
		for (int slot = 0; slot < QuickSlot.SIZE; slot++) {
			if (Dungeon.quickslot.contains(shortcut)) break;
			if (Dungeon.quickslot.getItem(slot) == null) Dungeon.quickslot.setSlot(slot, shortcut);
		}
		if (Dungeon.quickslot.contains(shortcut)) {
			GLog.p(shortcut.name() + Tr.t(" was added to the bar."));
		} else {
			GLog.w(Tr.t("Bar full. Hold a slot and choose ") + shortcut.name() + Tr.t(" in your backpack."));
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
