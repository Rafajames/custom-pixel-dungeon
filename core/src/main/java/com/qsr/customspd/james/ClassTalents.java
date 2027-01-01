package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.actors.buffs.Daze;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.buffs.Weakness;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.LinkedHashMap;
import java.util.Map;

/** Talentos próprios dos personagens novos: cada um é um efeito com um valor por ponto. */
public class ClassTalents {

	private enum E { ALLY, ALLY_BONES, ALLY_DAMAGE, ALLY_GUARD, ALLY_PACK, CAST_HASTE, CAST_HEAL, CAST_SHIELD, DEF_BLIND, DEF_DAZE, DEF_EVADE, DEF_HIDE, DEF_REDUCE, DEF_REFLECT, DEF_SHIELD, FURY, HIT_BLEED, HIT_BLIND, HIT_BONUS, HIT_BURN, HIT_ENERGY, HIT_LEECH, HIT_LOW, HIT_POISON, HIT_SLOW, HIT_SURPRISE, HIT_WEAK, KILL_ENERGY, KILL_HASTE, KILL_HEAL, KILL_SHIELD, MEAL_ENERGY, MEAL_HEAL, MEAL_POWER, POWER }

	private static final Map<Talent, E> EFFECT = new LinkedHashMap<>();
	private static final Map<Talent, Integer> VALUE = new LinkedHashMap<>();

	private static void add(Talent talent, E effect, int value) {
		EFFECT.put(talent, effect);
		VALUE.put(talent, value);
	}

	/** bônus fixos de cada subclasse nova */
	private static Object[][] innate(com.qsr.customspd.actors.hero.HeroSubClass sub) {
		switch (sub) {
			//Pugilista: o atordoar de 15% fica em FighterTalents
			case PUGILIST: return new Object[][]{{E.HIT_BONUS, 10}};
			case MARTIAL: return new Object[][]{{E.DEF_REDUCE, 2}, {E.DEF_REFLECT, 4}};
			//Metamorfa e Elemental (Druida): efeitos próprios em MetaForm.java e ElementalForm.java
			case REAPER: return new Object[][]{{E.FURY, 35}, {E.KILL_SHIELD, 6}};
			case VEILWALKER: return new Object[][]{{E.DEF_DAZE, 25}, {E.CAST_HASTE, 2}};
			case DOPPELGANGER: return new Object[][]{{E.ALLY, 25}, {E.KILL_ENERGY, 3}};
			case NECROMANCER: return new Object[][]{{E.POWER, 25}, {E.KILL_ENERGY, 5}};
			default: return new Object[0][];
		}
	}

	static {
		//Pugilista e Mestre Marcial: só a Postura de Ferro é efeito simples; o resto está em FighterTalents
		add(Talent.SC_MARTIAL_1, E.DEF_REDUCE, 1);
		add(Talent.SC_REAPER_1, E.HIT_LOW, 15);
		add(Talent.SC_REAPER_2, E.KILL_HEAL, 3);
		add(Talent.SC_REAPER_3, E.KILL_ENERGY, 5);
		add(Talent.SC_VEILWALKER_1, E.DEF_HIDE, 5);
		add(Talent.SC_VEILWALKER_2, E.HIT_SURPRISE, 15);
		add(Talent.SC_VEILWALKER_3, E.DEF_EVADE, 6);
		//Sentinela e Artífice (Besteiro): efeitos próprios em Besteiro.java
		add(Talent.SC_DOPPELGANGER_1, E.ALLY_GUARD, 8);
		add(Talent.SC_DOPPELGANGER_2, E.ALLY_DAMAGE, 10);
		add(Talent.SC_DOPPELGANGER_3, E.KILL_ENERGY, 3);
		add(Talent.SC_NECROMANCER_1, E.ALLY_DAMAGE, 10);
		add(Talent.SC_NECROMANCER_3, E.KILL_SHIELD, 2);
		add(Talent.SC_NECROMANCER_2, E.ALLY_BONES, 1);
		add(Talent.FT_QUICK_HANDS, E.HIT_ENERGY, 4);

		add(Talent.FT_PROTEIN, E.MEAL_POWER, 30);
		add(Talent.FT_BREATH, E.CAST_SHIELD, 3);
		add(Talent.FT_HEAVY_FIST, E.HIT_BONUS, 12);

		add(Talent.FT_KNOCKOUT, E.KILL_HASTE, 2);

		add(Talent.FT_LAST_ROUND, E.FURY, 25);
		add(Talent.AR_BARBED, E.HIT_SLOW, 15);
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
		add(Talent.SU_RUNE_WARD, E.CAST_SHIELD, 2);
		add(Talent.SU_MARK, E.HIT_WEAK, 15);
		add(Talent.SU_PACK, E.ALLY_PACK, 10);
		add(Talent.SU_TRIBUTE, E.KILL_HEAL, 3);
		add(Talent.SU_CHANNEL, E.HIT_ENERGY, 3);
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
	}

	/** 4 de tier 1 seguidos de 5 de tier 2; null = a classe usa os talentos de sempre */
	public static Talent[] of(HeroClass cls) {
		switch (cls) {
			case FIGHTER: return new Talent[]{Talent.FT_QUICK_HANDS, Talent.FT_GUARD, Talent.FT_PROTEIN, Talent.FT_BREATH, Talent.FT_HEAVY_FIST, Talent.FT_COUNTER, Talent.FT_KNOCKOUT, Talent.FT_COMBO, Talent.FT_LAST_ROUND};
			//Arqueiro: faixa 1 e faixa 2 com 4 cada (os poderes vêm do arco, não ocupam vaga)
			case ARCHER: return new Talent[]{Talent.AR_STEADY, Talent.AR_HUNTER_MEAL, Talent.AR_FOCUS, Talent.AR_BARBED, Talent.AR_LIGHT_STEP, Talent.AR_VENOM, Talent.AR_ARCANE_RELOAD, Talent.AR_SHARP_EYE};
			case SPECTRAL: return new Talent[]{Talent.SP_COLD_TOUCH, Talent.SP_ETHEREAL, Talent.SP_SPIRIT_STEP, Talent.SP_OFFERING, Talent.SP_HAUNT, Talent.SP_SOUL_CUT, Talent.SP_ECHO, Talent.SP_PHASE, Talent.SP_VENGEFUL};
			case SUMMONER: return new Talent[]{Talent.SU_BOND, Talent.SU_SHARED_MEAL, Talent.SU_RUNE_WARD, Talent.SU_MARK, Talent.SU_PACK, Talent.SU_TRIBUTE, Talent.SU_CHANNEL, Talent.SU_CIRCLE, Talent.SU_MASTERY};
			//o Clérigo agora usa os talentos do Shattered (Talent.initClassTalents)
			case CLERIC: return null;
			//Druida: faixa 1 e faixa 2 com 4 cada (os poderes liberam pelo nível)
			case DRUID: return DruidTalents.OWN;
			case ALCHEMIST: return Alchemist.OWN;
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
		if (hero.subClass != null) {
			for (Object[] bonus : innate(hero.subClass)) if (bonus[0] == effect) total += (Integer) bonus[1];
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
		hero.sprite.showStatusWithIcon(0x00FF00, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
	}

	private static void shield(Char ch, int amount) {
		Barrier barrier = Buff.affect(ch, Barrier.class);
		if (barrier.shielding() < amount) barrier.setShield(amount);
	}

	private static void energy(Hero hero, int amount) {
		Fists book = Fists.of(hero);
		if (book != null && amount > 0 && !MetaForm.active(hero)) book.gain(amount);
	}

	/** golpe comum do herói; devolve o dano já com o bônus */
	public static int onHit(Hero hero, Char enemy, int damage) {
		int bonus = get(E.HIT_BONUS);
		if (enemy.HP * 2 < enemy.HT) bonus += get(E.HIT_LOW);
		if (get(E.HIT_SURPRISE) > 0 && enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) bonus += get(E.HIT_SURPRISE);
		if (get(E.ALLY_PACK) > 0 && allyBeside(enemy)) bonus += get(E.ALLY_PACK);
		damage += Math.round(damage * bonus / 100f);
		energy(hero, get(E.HIT_ENERGY));
		if (roll(E.HIT_BURN)) Buff.affect(enemy, com.qsr.customspd.actors.buffs.Burning.class).reignite(enemy);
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
		if (roll(E.DEF_SHIELD)) shield(hero, hero.heroClass == HeroClass.SUMMONER ? 2 + hero.lvl / 4 : 3 + hero.lvl / 2);
		if (damage > 0 && roll(E.DEF_HIDE)) Buff.prolong(hero, Invisibility.class, 2f);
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
		if (get(E.CAST_SHIELD) > 0) shield(hero, get(E.CAST_SHIELD) + hero.lvl / (hero.heroClass == HeroClass.SUMMONER ? 4 : 2));
		if (get(E.CAST_HEAL) > 0) heal(hero, get(E.CAST_HEAL) + hero.lvl / 5);
		if (get(E.CAST_HASTE) > 0) Buff.prolong(hero, Haste.class, get(E.CAST_HASTE));
	}

	public static void onKill() {
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		heal(hero, get(E.KILL_HEAL));
		if (get(E.KILL_SHIELD) > 0) shield(hero, get(E.KILL_SHIELD));
		energy(hero, get(E.KILL_ENERGY));
		if (get(E.KILL_HASTE) > 0) Buff.prolong(hero, Haste.class, get(E.KILL_HASTE));
	}

	/** multiplicador extra de dano dos poderes */
	static float powerBonus(Hero hero, boolean feast) {
		float f = get(E.POWER) / 100f;
		if (feast) f += get(E.MEAL_POWER) / 100f;
		if (hero.HP < hero.HT * 0.4f) f += get(E.FURY) / 100f;
		return f;
	}

	/** Corpo Ausente: desvia mais */
	public static float evasion(float evasion) {
		return evasion * (1f + get(E.DEF_EVADE) / 100f);
	}

	/** Ordem de Ataque (cópias) e Magia Morta (esqueletos e Cavaleiro): dano a mais dos aliados */
	static int allyDamage(int damage) {
		return Math.round(damage * (1f + get(E.ALLY_DAMAGE) / 100f));
	}

	/** Estandarte: a cópia recebe menos dano */
	static int allyGuard(int damage) {
		return Math.round(damage * (1f - get(E.ALLY_GUARD) / 100f));
	}

	/** Ossada: os ossos do morto-vivo que caiu prendem os inimigos em volta */
	static void onBones(int pos) {
		int turns = get(E.ALLY_BONES);
		if (turns == 0) return;
		for (int step : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar(pos + step);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) Buff.prolong(ch, Roots.class, turns);
		}
	}

	private static boolean allyBeside(Char enemy) {
		for (int step : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar(enemy.pos + step);
			if (ch != null && ch != Dungeon.hero && ch.alignment == Char.Alignment.ALLY) return true;
		}
		return false;
	}

	static void onAlly(Char ally) {
		if (get(E.ALLY) > 0) shield(ally, get(E.ALLY));
	}
}
