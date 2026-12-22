package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;

/** Item da missão do Grande Cajado: cai de um mini-chefe das cavernas em diante. */
public class ArcaneCore extends Item {

	{
		image = GeneralAsset.JAMES_ARCANE_CORE;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override public String name() { return Tr.t("Arcane Core"); }
	@Override public String desc() {
		return Tr.t("A sphere of energy trapped in a metal cage. The village Blacksmith needs it to forge the Great Arcane Staff.");
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
}
