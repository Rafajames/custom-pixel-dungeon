package com.qsr.customspd.james;

import com.qsr.customspd.actors.blobs.Electricity;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.Freezing;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.items.armor.Armor;

/** armaduras especiais: imunidade ao próprio elemento (dano, efeito e terreno) */
public class ElementArmor {

	public static boolean immune(Armor a, Class<?> effect) {
		if (a instanceof AncestralArmor) return is(effect, Burning.class, Fire.class);
		if (a instanceof FrostArmor) return is(effect, Frost.class, Chill.class, Freezing.class);
		if (a instanceof StormArmor) return is(effect, Electricity.class);
		if (a instanceof VampireArmor) return is(effect, Bleeding.class);
		return false;
	}

	/** o herói está imune ao fogo (para o dano direto do cajado) */
	public static boolean fireproof(com.qsr.customspd.actors.hero.Hero h) {
		return h.belongings.armor() instanceof AncestralArmor;
	}

	private static boolean is(Class<?> effect, Class<?>... of) {
		for (Class<?> c : of) if (c.isAssignableFrom(effect)) return true;
		return false;
	}
}
