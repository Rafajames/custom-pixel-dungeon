package com.qsr.customspd.james.testes;

import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import static com.qsr.customspd.actors.hero.Talent.*;

/**
 * Builds de talentos da vitrine "equilibrio" (JAMES_BUILD=ataque ou equilibrada; James 24/12: "o cara tem que escolher
 * uma build"). Só gasta os pontos que o jogador tem no nível. As faixas 4 a 6 abrem com a coroa do Rei Anão: aqui só no
 * nível 50. JAMES_PONTOS=original usa o teto por faixa do Shattered (5, 6, 8 e 10).
 */
class Builds {

	static final String NAME = System.getenv("JAMES_BUILD") == null ? "" : System.getenv("JAMES_BUILD");
	private static final boolean ORIGINAL = "original".equals(System.getenv("JAMES_PONTOS"));

	/** o que aumenta o dano, do que mais ajuda para o que menos ajuda */
	private static Talent[] attack(HeroClass cls) {
		switch (cls) {
			case WARRIOR: return new Talent[]{ENDLESS_RAGE, ENHANCED_COMBO, STRONGMAN, ENRAGED_CATALYST, CLEAVE, LETHAL_MOMENTUM, IMPROVISED_PROJECTILES, TEST_SUBJECT, DEATHLESS_FURY, RUNIC_TRANSFERENCE};
			case MAGE: return new Talent[]{EMPOWERED_STRIKE, EXCESS_CHARGE, MYSTICAL_CHARGE, SOUL_SIPHON, NECROMANCERS_MINIONS, EMPOWERING_SCROLLS, WAND_PRESERVATION, ENERGIZING_UPGRADE, EMPOWERING_MEAL, TESTED_HYPOTHESIS, ENERGIZING_MEAL};
			case ROGUE: return new Talent[]{ENHANCED_LETHALITY, PROJECTILE_MOMENTUM, SUCKER_PUNCH, ASSASSINS_REACH, ENHANCED_RINGS, MYSTICAL_UPGRADE, LIGHT_CLOAK, SPEEDY_STEALTH};
			case HUNTRESS: return new Talent[]{POINT_BLANK, SHARED_UPGRADES, SHARED_ENCHANTMENT, FARSIGHT, FOLLOWUP_STRIKE, DURABLE_TIPS, SEER_SHOT, DURABLE_PROJECTILES};
			case DUELIST: return new Talent[]{PRECISE_ASSAULT, DEADLY_FOLLOWUP, COMBINED_LETHALITY, COMBINED_ENERGY, PATIENT_STRIKE, WEAPON_RECHARGING, SECONDARY_CHARGE, TWIN_UPGRADES, LETHAL_HASTE, STRENGTHENING_MEAL};
			case CLERIC: return new Talent[]{SEARING_LIGHT, SUNRAY, HOLY_LANCE, BLESS, LIGHT_READING, HALLOWED_GROUND};
			case FIGHTER: return new Talent[]{FT_HEAVY_FIST, FT_COMBO, SC_PUGILIST_2, SC_PUGILIST_1, FT_QUICK_HANDS, SC_MARTIAL_3, FT_LAST_ROUND, SC_PUGILIST_3, FT_PROTEIN, FT_KNOCKOUT};
			case ARCHER: return new Talent[]{AR_STEADY, AR_SHARP_EYE, SC_MARKSMAN_2, SC_HUNTER_2, AR_VENOM, AR_FOCUS, SC_HUNTER_1, SC_MARKSMAN_3, SC_MARKSMAN_1, AR_LAST_ARROW, AR_ARCANE_RELOAD, AR_RECOIL};
			case SPECTRAL: return new Talent[]{SP_SOUL_CUT, SP_PHASE, SC_REAPER_1, SC_REAPER_3, SP_VENGEFUL, SP_COLD_TOUCH, SC_VEILWALKER_2, SP_OFFERING};
			case SUMMONER: return new Talent[]{SU_MASTERY, SC_NECROMANCER_1, SU_CHANNEL, SC_DOPPELGANGER_2, SC_DOPPELGANGER_3, SU_PACK, SU_MARK, SU_SHARED_MEAL};
			case DRUID: return new Talent[]{DR_SAP, SC_FLAMELORD_2, SC_FLAMELORD_1, SC_FLAMELORD_3, SC_FROSTLORD_1, SC_FROSTLORD_2, DR_ROOTS, DR_PEBBLE_STUN, DR_HEART_FIRE, DR_HEART_STORM, DR_HEART_WIND, DR_WILD_INSTINCT, DR_SOUL_WOLF, DR_TWIN_SEED};
			case ALCHEMIST: return new Talent[]{AL_REINFORCED, AL_UNSTABLE, AL_BIG_ALEMBIC, AL_LIVING_ELEMENT, AL_STICKY_ACID, AL_STEADY_HAND, AL_MANIFEST, AL_HARVEST, AL_NO_WASTE};
			default: return new Talent[0];
		}
	}

	/** o que ajuda a aguentar */
	private static Talent[] defense(HeroClass cls) {
		switch (cls) {
			case WARRIOR: return new Talent[]{HOLD_FAST, IRON_WILL, RESTORED_WILLPOWER, LETHAL_DEFENSE, DEATHLESS_FURY, HEARTY_MEAL, IRON_STOMACH, RUNIC_TRANSFERENCE};
			case MAGE: return new Talent[]{BACKUP_BARRIER, SHIELD_BATTERY, SOUL_EATER, ALLY_WARP, ENERGIZING_MEAL, ARCANE_VISION};
			case ROGUE: return new Talent[]{EVASIVE_ARMOR, PROTECTIVE_SHADOWS, BOUNTY_HUNTER, SILENT_STEPS, MYSTICAL_MEAL, CACHED_RATIONS, ROGUES_FORESIGHT};
			case HUNTRESS: return new Talent[]{BARKSKIN, SHIELDING_DEW, NATURES_AID, REJUVENATING_STEPS, RESTORED_NATURE, NATURES_BOUNTY, HEIGHTENED_SENSES};
			case DUELIST: return new Talent[]{AGGRESSIVE_BARRIER, RESTORED_AGILITY, MONASTIC_VIGOR, UNENCUMBERED_SPIRIT, FOCUSED_MEAL, SWIFT_EQUIP, ADVENTURERS_INTUITION};
			case CLERIC: return new Talent[]{AURA_OF_PROTECTION, SHIELD_OF_LIGHT, LAY_ON_HANDS, WALL_OF_LIGHT, CLEANSE, SATIATED_SPELLS, ENLIGHTENING_MEAL, RECALL_INSCRIPTION, DIVINE_SENSE};
			case FIGHTER: return new Talent[]{SC_MARTIAL_2, SC_MARTIAL_1, FT_BREATH, FT_COUNTER, FT_GUARD};
			case ARCHER: return new Talent[]{SC_HUNTER_3, AR_RECOIL, AR_BARBED, AR_LIGHT_STEP, AR_HUNTER_MEAL};
			case SPECTRAL: return new Talent[]{SP_ETHEREAL, SC_VEILWALKER_3, SC_VEILWALKER_1, SP_HAUNT, SC_REAPER_2, SP_ECHO, SP_SPIRIT_STEP};
			case SUMMONER: return new Talent[]{SU_CIRCLE, SU_BOND, SC_NECROMANCER_2, SC_DOPPELGANGER_1, SU_RUNE_WARD, SC_NECROMANCER_3, SU_TRIBUTE};
			case DRUID: return new Talent[]{DR_LIVING_GARDEN, SC_FROSTLORD_3, DR_HEART_ICE, DR_SOUL_BEAR, DR_SOUL_FALCON, DR_HERBAL_TEA, DR_PLANT_FRIEND, DR_SICKLE_HARVEST, DR_TRAP_SENSE};
			case ALCHEMIST: return new Talent[]{AL_GOOD_DRAUGHT, AL_EMERGENCY, AL_DOUBLE_SIP, AL_TANNED, AL_HERB_MEAL, AL_NOSE};
			default: return new Talent[0];
		}
	}

	private static ArrayList<Talent> order(HeroClass cls) {
		ArrayList<Talent> hit = new ArrayList<>(), hold = new ArrayList<>(), out = new ArrayList<>();
		java.util.Collections.addAll(hit, LG_FORCE, MT_CRIT, SP_SHATTER, SP_ETERNAL_ICE);
		java.util.Collections.addAll(hit, attack(cls));
		java.util.Collections.addAll(hit, LG_CHARGE, MT_SWIFT);
		java.util.Collections.addAll(hold, LG_LIFE, MT_SKIN, WR_BULWARK, WR_LAST_STAND);
		java.util.Collections.addAll(hold, defense(cls));
		java.util.Collections.addAll(hold, MT_THIRST, LG_LUCK);
		if (NAME.equals("ataque")) {
			out.addAll(hit);
			out.addAll(hold);
		} else {
			for (int i = 0; i < Math.max(hit.size(), hold.size()); i++) {
				if (i < hit.size()) out.add(hit.get(i));
				if (i < hold.size()) out.add(hold.get(i));
			}
		}
		return out;
	}

	private static boolean open(Hero hero, int tier) {
		if (hero.lvl < Talent.tierLevelThresholds[tier] - 1) return false;
		if (tier == 3) return hero.subClass != HeroSubClass.NONE;
		return tier < 4 || hero.lvl >= 50 && !ORIGINAL;
	}

	/** gasta os pontos do nível; devolve o que entrou, para o relatório */
	static String spend(Hero hero) {
		if (NAME.isEmpty()) return "";
		int left = Math.min(Hero.MAX_TALENT_POINTS, Hero.talentPointsEarned(hero.lvl));
		int[] room = {0, 99, 99, 99, 99, 99, 99};
		if (ORIGINAL) room = new int[]{0, Math.min(5, hero.lvl - 1), gate(hero.lvl - 6, 6), gate(hero.lvl - 12, 8), 0, 0, 0};
		StringBuilder text = new StringBuilder();
		for (Talent t : order(hero.heroClass)) {
			for (int tier = 1; tier <= hero.talents.size() && tier < room.length; tier++) {
				LinkedHashMap<Talent, Integer> list = hero.talents.get(tier - 1);
				if (!list.containsKey(t) || !open(hero, tier)) continue;
				int n = Math.min(Math.min(left, room[tier]), t.maxPoints() - list.get(t));
				for (int i = 0; i < n; i++) hero.upgradeTalent(t);
				if (n <= 0) continue;
				left -= n;
				room[tier] -= n;
				text.append(t.name()).append(' ').append(n).append("; ");
			}
		}
		return text + "sobram " + left;
	}

	private static int gate(int n, int max) {
		return Math.max(0, Math.min(max, n));
	}
}
