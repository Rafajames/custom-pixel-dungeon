package com.qsr.customspd.james;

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

	@Override public String name() { return "Núcleo Arcano"; }
	@Override public String desc() {
		return "Uma esfera de energia presa numa gaiola de metal. O Ferreiro da aldeia precisa dela para forjar o Grande Cajado Arcano.";
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
}
