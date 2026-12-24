package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Random;

/**
 * O arco do Arqueiro Arcano: a cada faixa de talento ele ganha uma propriedade
 * e libera um poder novo (Fists), sem gastar ponto de talento.
 */
public class ArcaneBow {

	public static final String[] PROPS = {Tr.n("Homing Bolt"), Tr.n("Frozen Tip"), Tr.n("Light Trigger"),
			Tr.n("Dragon Scale"), Tr.n("Eagle Eye"), Tr.n("Twin Bolt")};
	public static final String[] PROP_INFO = {
			Tr.n("the bolt chases the target and almost never misses"),
			Tr.n("1 in 4 bolts slows the target"),
			Tr.n("shoots 20% faster"),
			Tr.n("1 in 5 bolts sets the target on fire"),
			Tr.n("+5% damage per tile of distance (up to +40%)"),
			Tr.n("1 in 4 bolts hits a second time")};
	/** brilho do arco em cada faixa */
	private static final int[] GLOW = {0x66CCFF, 0x99EEFF, 0x66FF99, 0xFF7722, 0xFFDD44, 0xCC66FF};

	/** o poder que cada faixa libera (índice do Fists) */
	public static final int[] POWERS = {31, 35, 36, 37, 43, 44};

	public static boolean archer(Char ch) {
		return ch instanceof Hero && ((Hero) ch).heroClass == HeroClass.ARCHER;
	}

	/** quantas faixas o arco já liberou (0 a 6), pelo nível do herói */
	public static int tier(Hero hero) {
		if (hero == null) return 0;
		int t = 0;
		for (int i = 1; i <= 6; i++) if (hero.lvl >= Talent.tierLevelThresholds[i]) t = i;
		return t;
	}

	public static int tier(Char ch) {
		return archer(ch) ? tier((Hero) ch) : 0;
	}

	/** nível em que a faixa (1 a 6) libera */
	public static int level(int tier) {
		return Talent.tierLevelThresholds[tier];
	}

	public static ItemSprite.Glowing glow(Hero hero) {
		int t = tier(hero);
		return t == 0 ? null : new ItemSprite.Glowing(GLOW[t - 1]);
	}

	/** Mira Firme: parado no turno anterior, mais acerto e dano */
	private static float steady(Hero hero) {
		return hero.justMoved ? 0f : 0.1f * hero.pointsInTalent(Talent.AR_STEADY);
	}

	public static float accuracy(Char owner) {
		if (!archer(owner)) return 1f;
		float f = 1f + steady((Hero) owner);
		if (tier(owner) >= 1) f *= 2.5f;
		return f;
	}

	public static float delay(Char owner) {
		return tier(owner) >= 3 ? 0.8f : 1f;
	}

	/** dano do tiro do arco com as propriedades de distância e mira */
	public static int damage(Char owner, Char target, int dmg) {
		if (!archer(owner)) return dmg;
		return Math.round(dmg * factor((Hero) owner, target == null ? 0 : Dungeon.level.distance(owner.pos, target.pos), true));
	}

	/** multiplicador do tiro a essa distância; aim = conta a Mira Firme, se o herói está parado */
	static float factor(Hero hero, int distance, boolean aim) {
		float f = aim ? 1f + steady(hero) : 1f;
		if (tier(hero) >= 5) f += 0.05f * Math.min(8, distance);
		return f;
	}

	/** efeitos de cada flechada do arco */
	public static void proc(Char attacker, Char defender, int damage) {
		if (!archer(attacker)) return;
		Hero hero = (Hero) attacker;
		int t = tier(hero);
		if (t >= 2 && defender.isAlive() && Random.Int(4) == 0) Buff.prolong(defender, Chill.class, 3f);
		if (t >= 4 && defender.isAlive() && Random.Int(5) == 0) Buff.affect(defender, Burning.class).reignite(defender);
		if (t >= 6 && defender.isAlive() && Random.Int(4) == 0) {
			Fx.burst(defender.pos, 0xCC66FF, 10);
			defender.damage(Math.max(1, damage / 2), hero);
		}
		afterShot(hero, defender);
	}

	/** talentos que valem depois de qualquer flechada (arco ou poder) */
	public static void afterShot(Hero hero, Char target) {
		int step = hero.pointsInTalent(Talent.AR_LIGHT_STEP);
		if (step > 0 && Random.Int(4) < step) Buff.prolong(hero, LightStep.class, 2f);
		int recoil = hero.pointsInTalent(Talent.AR_RECOIL);
		if (recoil > 0 && target != null && target.isAlive()
				&& Dungeon.level.adjacent(hero.pos, target.pos) && Random.Int(3) < recoil) {
			Fists.knock(target, hero.pos, 1);
		}
	}

	/** Passo Leve: o próximo passo não gasta turno */
	public static class LightStep extends FlavourBuff {}

	/** Recarga Arcana: matar com um poder devolve energia e às vezes a flecha */
	public static void onPowerKill(Hero hero) {
		int pts = hero.pointsInTalent(Talent.AR_ARCANE_RELOAD);
		if (pts == 0) return;
		Fists book = Fists.of(hero);
		if (book != null) book.gain(10 * pts);
		if (Random.Int(4) < pts) Arrows.give(hero, 1);
	}

	/** ao subir de nível: avisa quando o arco evolui */
	public static void onLevelUp(Hero hero) {
		if (hero.heroClass != HeroClass.ARCHER) return;
		for (int t = 1; t <= 6; t++) {
			if (hero.lvl == level(t)) {
				GLog.p(Tr.t("Your crossbow evolved! ") + Tr.t(PROPS[t - 1]) + ": " + Tr.t(PROP_INFO[t - 1]) + ".");
				GLog.p(Tr.t("New crossbow power: ") + Fists.title(POWERS[t - 1]) + ".");
				if (hero.sprite != null) Fx.burst(hero.pos, GLOW[t - 1], 20);
				//a aljava ganha a pena do tipo novo
				com.qsr.customspd.items.Item.updateQuickslot();
			}
		}
	}

	/** texto do arco: o que ele já ganhou e o que vem */
	public static String info(Hero hero) {
		StringBuilder sb = new StringBuilder(Tr.t("\n\nThe crossbow evolves with each talent tier:"));
		int t = tier(hero);
		for (int i = 1; i <= 6; i++) {
			sb.append("\n").append(i <= t ? "_" : "").append(Tr.t(PROPS[i - 1])).append(i <= t ? "_" : "")
					.append(i <= t ? ": " + Tr.t(PROP_INFO[i - 1]) : Tr.t(" (level ") + level(i) + ")");
		}
		sb.append(Tr.t("\n\nBolts in the quiver: ")).append(Arrows.count(hero)).append(Tr.t(". Each power spends one."));
		return sb.toString();
	}
}
