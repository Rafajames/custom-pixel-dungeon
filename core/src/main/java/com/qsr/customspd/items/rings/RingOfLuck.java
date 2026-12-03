package com.qsr.customspd.items.rings;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.messages.Messages;
import com.watabou.utils.Random;

/** Anel da Sorte (James): anel normal, dourado, que cresce com o nível. */
public class RingOfLuck extends Ring {

	{
		image = GeneralAsset.JAMES_RING_LUCK;
		icon = GeneralAsset.ITEM_ICON_RING_EVASION;
	}

	@Override public void reset() { super.reset(); image = GeneralAsset.JAMES_RING_LUCK; }
	@Override public boolean isKnown() { return true; }

	/** chance (0..0.95) de esquivar/acertar com certeza; negativo = maldição */
	private static float chance(int lvl){ return Math.max(-0.95f, Math.min(0.95f, 0.09f * lvl)); }

	public String statsInfo() {
		int lvl = isIdentified() ? soloBuffedBonus() : 1;
		return Messages.get(this, isIdentified() ? "stats" : "typical_stats",
				Messages.decimalFormat("#.##", 100f * chance(lvl)),
				Messages.decimalFormat("#.##", enchantMulti(lvl)));
	}

	private static float enchantMulti(int lvl){
		return lvl >= 0 ? 1f + 0.4f * lvl : Math.max(0.2f, 1f + 0.1f * lvl);
	}

	@Override protected RingBuff buff() { return new Luck(); }

	private static int bonus(Char ch){
		return ch == null || ch != Dungeon.hero ? 0 : getBuffedBonus(ch, Luck.class);
	}

	/** null = sem efeito; true = acerta com certeza; false = erra com certeza */
	public static Boolean forceHit(Char attacker, Char defender){
		int d = bonus(defender);
		if (d != 0 && Random.Float() < Math.abs(chance(d))) return d < 0;
		int a = bonus(attacker);
		if (a != 0 && Random.Float() < Math.abs(chance(a))) return a > 0;
		return null;
	}

	public static float enchantMultiplier(Char attacker){
		int a = bonus(attacker);
		return a == 0 ? 1f : enchantMulti(a);
	}

	public class Luck extends RingBuff {}
}
