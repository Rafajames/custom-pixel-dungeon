package com.qsr.customspd.items.rings;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.messages.Messages;
import com.watabou.utils.Random;

/** Anel do Conjurador (James): magias custam menos e ficam maiores. */
public class RingOfSorcery extends Ring {

	{
		image = GeneralAsset.JAMES_RING_SORCERY;
		icon = GeneralAsset.ITEM_ICON_RING_SORCERY;
	}

	@Override public void reset() { super.reset(); image = GeneralAsset.JAMES_RING_SORCERY; }
	@Override public boolean isKnown() { return true; }

	public static float freeChance(int lvl){ return Math.max(0f, Math.min(0.5f, 0.05f * lvl)); }

	public String statsInfo() {
		int lvl = isIdentified() ? soloBuffedBonus() : 1;
		if (lvl <= 0) return Messages.get(this, lvl < 0 ? "cursed_stats" : "no_effect");
		return Messages.get(this, isIdentified() ? "stats" : "typical_stats",
				Messages.decimalFormat("#.##", 100f * freeChance(lvl)), Math.max(0, lvl / 2));
	}

	@Override protected RingBuff buff() { return new Sorcery(); }

	public static int bonus(Char ch){
		return ch == null || ch != Dungeon.hero ? 0 : getBuffedBonus(ch, Sorcery.class);
	}

	/** custo real de uma magia que custaria 'cost' cargas (0 = de graça) */
	public static int cost(Char ch, int cost){
		int b = bonus(ch);
		if (cost <= 0) return cost;
		if (b < 0) return cost + 1;
		if (b == 0) return cost;
		if (Random.Float() < freeChance(b)) return 0;
		return cost > 1 ? cost - 1 : cost;
	}
	public static float cost(Char ch, float cost){
		return cost(ch, Math.round(cost));
	}
	/** custo exibido / exigido para lançar (sem a chance de graça) */
	public static int need(Char ch, int cost){
		int b = bonus(ch);
		if (b > 0 && cost > 1) return cost - 1;
		if (b < 0 && cost > 0) return cost + 1;
		return cost;
	}
	/** energia dos poderes de classe: -5% por nível, até -50% */
	public static int energy(Char ch, int cost){
		int b = bonus(ch);
		return Math.max(1, Math.round(cost * (1f - Math.max(-0.5f, Math.min(0.5f, 0.05f * b)))));
	}

	public class Sorcery extends RingBuff {}
}
