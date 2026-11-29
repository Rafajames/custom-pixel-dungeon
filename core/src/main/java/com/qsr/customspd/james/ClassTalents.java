package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.actors.buffs.Daze;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Weakness;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.watabou.utils.Random;

import java.util.LinkedHashMap;
import java.util.Map;

/** Talentos próprios dos personagens novos: cada um é um efeito com um valor por ponto. */
public class ClassTalents {

	private enum E { ALLY, CAST_HASTE, CAST_HEAL, CAST_SHIELD, DEF_BLIND, DEF_DAZE, DEF_REDUCE, DEF_REFLECT, DEF_SHIELD, FURY, HIT_BLEED, HIT_BLIND, HIT_BONUS, HIT_ENERGY, HIT_LEECH, HIT_POISON, HIT_SLOW, HIT_WEAK, KILL_ENERGY, KILL_HEAL, KILL_SHIELD, MEAL_ENERGY, MEAL_HEAL, MEAL_POWER, POWER }

	private static final Map<Talent, E> EFFECT = new LinkedHashMap<>();
	private static final Map<Talent, Integer> VALUE = new LinkedHashMap<>();

	private static void add(Talent talent, E effect, int value) {
		EFFECT.put(talent, effect);
		VALUE.put(talent, value);
	}

	static {
		add(Talent.FT_QUICK_HANDS, E.HIT_ENERGY, 4);
		add(Talent.FT_GUARD, E.DEF_REDUCE, 1);
		add(Talent.FT_PROTEIN, E.MEAL_POWER, 30);
		add(Talent.FT_BREATH, E.CAST_SHIELD, 3);
		add(Talent.FT_HEAVY_FIST, E.HIT_BONUS, 12);
		add(Talent.FT_COUNTER, E.DEF_REFLECT, 3);
		add(Talent.FT_KNOCKOUT, E.KILL_ENERGY, 8);
		add(Talent.FT_COMBO, E.POWER, 12);
		add(Talent.FT_LAST_ROUND, E.FURY, 25);
		add(Talent.AR_BARBED, E.HIT_BLEED, 15);
		add(Talent.AR_HUNTER_MEAL, E.MEAL_HEAL, 4);
		add(Talent.AR_FOCUS, E.HIT_ENERGY, 4);
		add(Talent.AR_LEAF_CLOAK, E.DEF_SHIELD, 15);
		add(Talent.AR_VENOM, E.HIT_POISON, 15);
		add(Talent.AR_FLASH_ARROW, E.HIT_BLIND, 8);
		add(Talent.AR_RECOVER, E.KILL_ENERGY, 8);
		add(Talent.AR_SHARP_EYE, E.POWER, 12);
		add(Talent.AR_LAST_ARROW, E.FURY, 25);
		add(Talent.SP_COLD_TOUCH, E.HIT_SLOW, 15);
		add(Talent.SP_ETHEREAL, E.DEF_REDUCE, 1);
		add(Talent.SP_SPIRIT_STEP, E.CAST_HASTE, 2);
		add(Talent.SP_OFFERING, E.MEAL_ENERGY, 25);
		add(Talent.SP_HAUNT, E.DEF_DAZE, 15);
		add(Talent.SP_SOUL_CUT, E.HIT_BONUS, 12);
		add(Talent.SP_ECHO, E.KILL_SHIELD, 4);
		add(Talent.SP_PHASE, E.POWER, 12);
		add(Talent.SP_VENGEFUL, E.FURY, 25);
		add(Talent.SU_BOND, E.ALLY, 8);
		add(Talent.SU_SHARED_MEAL, E.MEAL_ENERGY, 25);
		add(Talent.SU_RUNE_WARD, E.CAST_SHIELD, 3);
		add(Talent.SU_MARK, E.HIT_WEAK, 15);
		add(Talent.SU_PACK, E.ALLY, 10);
		add(Talent.SU_TRIBUTE, E.KILL_HEAL, 3);
		add(Talent.SU_CHANNEL, E.HIT_ENERGY, 5);
		add(Talent.SU_CIRCLE, E.DEF_SHIELD, 20);
		add(Talent.SU_MASTERY, E.POWER, 15);
		add(Talent.CL_FAITH, E.HIT_ENERGY, 4);
		add(Talent.CL_BLESSED_BREAD, E.MEAL_HEAL, 5);
		add(Talent.CL_HALO, E.DEF_BLIND, 12);
		add(Talent.CL_PRAYER, E.CAST_HEAL, 2);
		add(Talent.CL_ZEAL, E.HIT_BONUS, 12);
		add(Talent.CL_MARTYR, E.DEF_SHIELD, 18);
		add(Talent.CL_MERCY, E.KILL_HEAL, 3);
		add(Talent.CL_DEVOTION, E.POWER, 12);
		add(Talent.CL_MIRACLE, E.FURY, 25);
		add(Talent.NE_GRAVE_CHILL, E.HIT_SLOW, 15);
		add(Talent.NE_BONE_SKIN, E.DEF_REDUCE, 1);
		add(Talent.NE_SIP, E.HIT_LEECH, 10);
		add(Talent.NE_DARK_FEAST, E.MEAL_POWER, 30);
		add(Talent.NE_REINFORCED, E.ALLY, 10);
		add(Talent.NE_HARVEST, E.KILL_HEAL, 3);
		add(Talent.NE_SOUL_JAR, E.KILL_ENERGY, 8);
		add(Talent.NE_PLAGUE, E.HIT_POISON, 18);
		add(Talent.NE_DARK_ARTS, E.POWER, 15);
	}

	/** 4 de tier 1 seguidos de 5 de tier 2; null = a classe usa os talentos de sempre */
	public static Talent[] of(HeroClass cls) {
		switch (cls) {
			case FIGHTER: return new Talent[]{Talent.FT_QUICK_HANDS, Talent.FT_GUARD, Talent.FT_PROTEIN, Talent.FT_BREATH, Talent.FT_HEAVY_FIST, Talent.FT_COUNTER, Talent.FT_KNOCKOUT, Talent.FT_COMBO, Talent.FT_LAST_ROUND};
			case ARCHER: return new Talent[]{Talent.AR_BARBED, Talent.AR_HUNTER_MEAL, Talent.AR_FOCUS, Talent.AR_LEAF_CLOAK, Talent.AR_VENOM, Talent.AR_FLASH_ARROW, Talent.AR_RECOVER, Talent.AR_SHARP_EYE, Talent.AR_LAST_ARROW};
			case SPECTRAL: return new Talent[]{Talent.SP_COLD_TOUCH, Talent.SP_ETHEREAL, Talent.SP_SPIRIT_STEP, Talent.SP_OFFERING, Talent.SP_HAUNT, Talent.SP_SOUL_CUT, Talent.SP_ECHO, Talent.SP_PHASE, Talent.SP_VENGEFUL};
			case SUMMONER: return new Talent[]{Talent.SU_BOND, Talent.SU_SHARED_MEAL, Talent.SU_RUNE_WARD, Talent.SU_MARK, Talent.SU_PACK, Talent.SU_TRIBUTE, Talent.SU_CHANNEL, Talent.SU_CIRCLE, Talent.SU_MASTERY};
			case CLERIC: return new Talent[]{Talent.CL_FAITH, Talent.CL_BLESSED_BREAD, Talent.CL_HALO, Talent.CL_PRAYER, Talent.CL_ZEAL, Talent.CL_MARTYR, Talent.CL_MERCY, Talent.CL_DEVOTION, Talent.CL_MIRACLE};
			case NECROMANCER: return new Talent[]{Talent.NE_GRAVE_CHILL, Talent.NE_BONE_SKIN, Talent.NE_SIP, Talent.NE_DARK_FEAST, Talent.NE_REINFORCED, Talent.NE_HARVEST, Talent.NE_SOUL_JAR, Talent.NE_PLAGUE, Talent.NE_DARK_ARTS};
			default: return null;
		}
	}

	private static int get(E effect) {
		Hero hero = Dungeon.hero;
		if (hero == null) return 0;
		int total = 0;
		for (Map.Entry<Talent, E> entry : EFFECT.entrySet()) {
			if (entry.getValue() == effect) total += hero.pointsInTalent(entry.getKey()) * VALUE.get(entry.getKey());
		}
		return total;
	}

	private static boolean roll(E effect) {
		return Random.Int(100) < get(effect);
	}

	private static void heal(Hero hero, int amount) {
		int heal = Math.min(hero.HT - hero.HP, amount);
		if (heal <= 0) return;
		hero.HP += heal;
		hero.sprite.showStatus(0x00FF00, "+" + heal);
	}

	private static void shield(Char ch, int amount) {
		Barrier barrier = Buff.affect(ch, Barrier.class);
		if (barrier.shielding() < amount) barrier.setShield(amount);
	}

	private static void energy(Hero hero, int amount) {
		Fists book = Fists.of(hero);
		if (book != null && amount > 0) book.gain(amount);
	}

	/** golpe comum do herói; devolve o dano já com o bônus */
	public static int onHit(Hero hero, Char enemy, int damage) {
		damage += Math.round(damage * get(E.HIT_BONUS) / 100f);
		energy(hero, get(E.HIT_ENERGY));
		if (roll(E.HIT_BLEED)) Buff.affect(enemy, Bleeding.class).set(2 + hero.lvl / 4f);
		if (roll(E.HIT_POISON)) Buff.affect(enemy, Poison.class).set(3 + hero.lvl / 3);
		if (roll(E.HIT_BLIND)) Buff.prolong(enemy, Blindness.class, 3f);
		if (roll(E.HIT_SLOW)) Buff.prolong(enemy, Cripple.class, 4f);
		if (roll(E.HIT_WEAK)) Buff.prolong(enemy, Weakness.class, 5f);
		if (roll(E.HIT_LEECH)) heal(hero, 2 + hero.lvl / 6);
		return damage;
	}

	/** herói atingido; devolve o dano já reduzido */
	public static int onDefend(Hero hero, Char enemy, int damage) {
		boolean near = Dungeon.level.adjacent(hero.pos, enemy.pos);
		if (roll(E.DEF_SHIELD)) shield(hero, 3 + hero.lvl / 2);
		if (near && roll(E.DEF_DAZE)) Buff.prolong(enemy, Daze.class, 4f);
		if (near && roll(E.DEF_BLIND)) Buff.prolong(enemy, Blindness.class, 3f);
		if (near && get(E.DEF_REFLECT) > 0) enemy.damage(get(E.DEF_REFLECT), hero);
		return Math.max(0, damage - get(E.DEF_REDUCE));
	}

	public static void onFood(Hero hero) {
		if (get(E.MEAL_POWER) > 0) Buff.affect(hero, Fists.Feast.class);
		heal(hero, get(E.MEAL_HEAL));
		energy(hero, get(E.MEAL_ENERGY));
	}

	static void onCast(Hero hero) {
		if (get(E.CAST_SHIELD) > 0) shield(hero, get(E.CAST_SHIELD) + hero.lvl / 2);
		if (get(E.CAST_HEAL) > 0) heal(hero, get(E.CAST_HEAL) + hero.lvl / 5);
		if (get(E.CAST_HASTE) > 0) Buff.prolong(hero, Haste.class, get(E.CAST_HASTE));
	}

	public static void onKill() {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		heal(hero, get(E.KILL_HEAL));
		if (get(E.KILL_SHIELD) > 0) shield(hero, get(E.KILL_SHIELD));
		energy(hero, get(E.KILL_ENERGY));
	}

	/** multiplicador extra de dano dos poderes */
	static float powerBonus(Hero hero, boolean feast) {
		float f = get(E.POWER) / 100f;
		if (feast) f += get(E.MEAL_POWER) / 100f;
		if (hero.HP < hero.HT * 0.4f) f += get(E.FURY) / 100f;
		return f;
	}

	static void onAlly(Char ally) {
		if (get(E.ALLY) > 0) shield(ally, get(E.ALLY));
	}
}
