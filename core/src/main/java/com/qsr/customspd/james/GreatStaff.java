package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.weapon.melee.MagesStaff;

/**
 * Grande Cajado Arcano: versão maior do cajado do Mago (forjada pelo Ferreiro).
 * Arma de nível 4; a varinha dentro ganha +1 nível e +1 carga além do cajado comum.
 */
public class GreatStaff extends MagesStaff {

	{
		image = GeneralAsset.JAMES_GREAT_STAFF;
		tier = 4;
	}

	@Override
	protected int baseTier() {
		return 4;
	}

	@Override
	public int max(int lvl) {
		int t = strTier();
		return 5*(t+1) + lvl*(t+1);
	}

	@Override
	public void updateWand(boolean levelled) {
		sharpenWand();
		if (wand != null) {
			int curCharges = wand.curCharges;
			//o grau que a varinha ganha do cajado foi pago no cajado: fora dele, não rende fragmentos
			if (rarity > wand.rarity) {
				wand.rarity = wand.giftRarity = rarity;
				wand.lentGrade = true;
			}
			wand.level(level() + 1);
			wand.maxCharges = Math.min(wand.maxCharges + 1, 10);
			wand.curCharges = Math.min(curCharges + (levelled ? 1 : 0), wand.maxCharges);
			updateQuickslot();
		}
	}

	@Override
	public String name() {
		String n = Tr.t("great arcane staff");
		return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name(n) : n;
	}

	@Override
	public String desc() {
		return Tr.t("A long staff of dark wood with gold rings, forged by the village Blacksmith. The stone at its tip amplifies the wand stored in it: the wand gains one level and one extra charge.");
	}

	/** troca o cajado do Mago pelo grande, mantendo varinha, nível e encantamento */
	public static void forge(Hero hero, MagesStaff old) {
		GreatStaff g = new GreatStaff();
		g.level(old.trueLevel());
		g.enchantment = old.enchantment;
		g.sharpened = old.sharpened;
		g.levelKnown = true;
		g.cursedKnown = true;
		g.cursed = false;
		boolean equipped = old.isEquipped(hero);
		if (equipped) {
			old.doUnequip(hero, false, false);
		} else {
			old.detach(hero.belongings.backpack);
		}
		g.wand = takeWand(old);
		if (g.wand != null) {
			int c = g.wand.curCharges;
			g.updateWand(false);
			g.wand.curCharges = Math.min(c, g.wand.maxCharges);
		}
		g.identify();
		if (equipped) {
			g.doEquip(hero);
		} else if (!g.collect()) {
			Dungeon.level.drop(g, hero.pos).sprite.drop();
		}
	}

	private static com.qsr.customspd.items.wands.Wand takeWand(MagesStaff old) {
		return old.heldWand();
	}
}
