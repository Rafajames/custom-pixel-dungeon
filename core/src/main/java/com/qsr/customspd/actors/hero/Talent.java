/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2023 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.qsr.customspd.actors.hero;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.GamesInProgress;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.ArtifactRecharge;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.CounterBuff;
import com.qsr.customspd.actors.buffs.EnhancedRings;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.LostInventory;
import com.qsr.customspd.actors.buffs.PhysicalEmpower;
import com.qsr.customspd.actors.buffs.Recharging;
import com.qsr.customspd.actors.buffs.RevealedArea;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.buffs.WandEmpower;
import com.qsr.customspd.actors.hero.abilities.ArmorAbility;
import com.qsr.customspd.actors.hero.abilities.Ratmogrify;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.SpellSprite;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.items.BrokenSeal;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.armor.ClothArmor;
import com.qsr.customspd.items.artifacts.CloakOfShadows;
import com.qsr.customspd.items.artifacts.HornOfPlenty;
import com.qsr.customspd.items.rings.Ring;
import com.qsr.customspd.items.scrolls.ScrollOfRecharging;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.Gloves;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

import kotlin.Pair;

public enum Talent {

	//Warrior T1
	HEARTY_MEAL(GeneralAsset.TALENT_ICON_HEARTY_MEAL), VETERANS_INTUITION(GeneralAsset.TALENT_ICON_VETERANS_INTUITION), TEST_SUBJECT(GeneralAsset.TALENT_ICON_TEST_SUBJECT), IRON_WILL(GeneralAsset.TALENT_ICON_IRON_WILL),
	//Warrior T2
	IRON_STOMACH(GeneralAsset.TALENT_ICON_IRON_STOMACH), RESTORED_WILLPOWER(GeneralAsset.TALENT_ICON_RESTORED_WILLPOWER), RUNIC_TRANSFERENCE(GeneralAsset.TALENT_ICON_RUNIC_TRANSFERENCE), LETHAL_MOMENTUM(GeneralAsset.TALENT_ICON_LETHAL_MOMENTUM), IMPROVISED_PROJECTILES(GeneralAsset.TALENT_ICON_IMPROVISED_PROJECTILES),
	//Warrior T3
	HOLD_FAST(GeneralAsset.TALENT_ICON_HOLD_FAST, 3), STRONGMAN(GeneralAsset.TALENT_ICON_STRONGMAN, 3),
	//Berserker T3
	ENDLESS_RAGE(GeneralAsset.TALENT_ICON_ENDLESS_RAGE, 3), DEATHLESS_FURY(GeneralAsset.TALENT_ICON_DEATHLESS_FURY, 3), ENRAGED_CATALYST(GeneralAsset.TALENT_ICON_ENRAGED_CATALYST, 3),
	//Gladiator T3
	CLEAVE(GeneralAsset.TALENT_ICON_CLEAVE, 3), LETHAL_DEFENSE(GeneralAsset.TALENT_ICON_LETHAL_DEFENSE, 3), ENHANCED_COMBO(GeneralAsset.TALENT_ICON_ENHANCED_COMBO, 3),
	//Heroic Leap T4
	BODY_SLAM(GeneralAsset.TALENT_ICON_BODY_SLAM, 4), IMPACT_WAVE(GeneralAsset.TALENT_ICON_IMPACT_WAVE, 4), DOUBLE_JUMP(GeneralAsset.TALENT_ICON_DOUBLE_JUMP, 4),
	//Shockwave T4
	EXPANDING_WAVE(GeneralAsset.TALENT_ICON_EXPANDING_WAVE, 4), STRIKING_WAVE(GeneralAsset.TALENT_ICON_STRIKING_WAVE, 4), SHOCK_FORCE(GeneralAsset.TALENT_ICON_SHOCK_FORCE, 4),
	//Endure T4
	SUSTAINED_RETRIBUTION(GeneralAsset.TALENT_ICON_SUSTAINED_RETRIBUTION, 4), SHRUG_IT_OFF(GeneralAsset.TALENT_ICON_SHRUG_IT_OFF, 4), EVEN_THE_ODDS(GeneralAsset.TALENT_ICON_EVEN_THE_ODDS, 4),

	//Mage T1
	EMPOWERING_MEAL(GeneralAsset.TALENT_ICON_EMPOWERING_MEAL), SCHOLARS_INTUITION(GeneralAsset.TALENT_ICON_SCHOLARS_INTUITION), TESTED_HYPOTHESIS(GeneralAsset.TALENT_ICON_TESTED_HYPOTHESIS), BACKUP_BARRIER(GeneralAsset.TALENT_ICON_BACKUP_BARRIER),
	//Mage T2
	ENERGIZING_MEAL(GeneralAsset.TALENT_ICON_ENERGIZING_MEAL), ENERGIZING_UPGRADE(GeneralAsset.TALENT_ICON_ENERGIZING_UPGRADE), WAND_PRESERVATION(GeneralAsset.TALENT_ICON_WAND_PRESERVATION), ARCANE_VISION(GeneralAsset.TALENT_ICON_ARCANE_VISION), SHIELD_BATTERY(GeneralAsset.TALENT_ICON_SHIELD_BATTERY),
	//Mage T3
	EMPOWERING_SCROLLS(GeneralAsset.TALENT_ICON_EMPOWERING_SCROLLS, 3), DESPERATE_POWER(GeneralAsset.TALENT_ICON_DESPERATE_POWER, 3), ALLY_WARP(GeneralAsset.TALENT_ICON_ALLY_WARP, 3),
	//Battlemage T3
	EMPOWERED_STRIKE(GeneralAsset.TALENT_ICON_EMPOWERED_STRIKE, 3), MYSTICAL_CHARGE(GeneralAsset.TALENT_ICON_MYSTICAL_CHARGE, 3), EXCESS_CHARGE(GeneralAsset.TALENT_ICON_EXCESS_CHARGE, 3),
	//Warlock T3
	SOUL_EATER(GeneralAsset.TALENT_ICON_SOUL_EATER, 3), SOUL_SIPHON(GeneralAsset.TALENT_ICON_SOUL_SIPHON, 3), NECROMANCERS_MINIONS(GeneralAsset.TALENT_ICON_NECROMANCERS_MINIONS, 3),
	//Elemental Blast T4
	BLAST_RADIUS(GeneralAsset.TALENT_ICON_BLAST_RADIUS, 4), ELEMENTAL_POWER(GeneralAsset.TALENT_ICON_ELEMENTAL_POWER, 4), REACTIVE_BARRIER(GeneralAsset.TALENT_ICON_REACTIVE_BARRIER, 4),
	//Wild Magic T4
	WILD_POWER(GeneralAsset.TALENT_ICON_WILD_POWER, 4), FIRE_EVERYTHING(GeneralAsset.TALENT_ICON_FIRE_EVERYTHING, 4), CONSERVED_MAGIC(GeneralAsset.TALENT_ICON_CONSERVED_MAGIC, 4),
	//Warp Beacon T4
	TELEFRAG(GeneralAsset.TALENT_ICON_TELEFRAG, 4), REMOTE_BEACON(GeneralAsset.TALENT_ICON_REMOTE_BEACON, 4), LONGRANGE_WARP(GeneralAsset.TALENT_ICON_LONGRANGE_WARP, 4),

	//Rogue T1
	CACHED_RATIONS(GeneralAsset.TALENT_ICON_CACHED_RATIONS), THIEFS_INTUITION(GeneralAsset.TALENT_ICON_THIEFS_INTUITION), SUCKER_PUNCH(GeneralAsset.TALENT_ICON_SUCKER_PUNCH), PROTECTIVE_SHADOWS(GeneralAsset.TALENT_ICON_PROTECTIVE_SHADOWS),
	//Rogue T2
	MYSTICAL_MEAL(GeneralAsset.TALENT_ICON_MYSTICAL_MEAL), MYSTICAL_UPGRADE(GeneralAsset.TALENT_ICON_MYSTICAL_UPGRADE), WIDE_SEARCH(GeneralAsset.TALENT_ICON_WIDE_SEARCH), SILENT_STEPS(GeneralAsset.TALENT_ICON_SILENT_STEPS), ROGUES_FORESIGHT(GeneralAsset.TALENT_ICON_ROGUES_FORESIGHT),
	//Rogue T3
	ENHANCED_RINGS(GeneralAsset.TALENT_ICON_ENHANCED_RINGS, 3), LIGHT_CLOAK(GeneralAsset.TALENT_ICON_LIGHT_CLOAK, 3),
	//Assassin T3
	ENHANCED_LETHALITY(GeneralAsset.TALENT_ICON_ENHANCED_LETHALITY, 3), ASSASSINS_REACH(GeneralAsset.TALENT_ICON_ASSASSINS_REACH, 3), BOUNTY_HUNTER(GeneralAsset.TALENT_ICON_BOUNTY_HUNTER, 3),
	//Freerunner T3
	EVASIVE_ARMOR(GeneralAsset.TALENT_ICON_EVASIVE_ARMOR, 3), PROJECTILE_MOMENTUM(GeneralAsset.TALENT_ICON_PROJECTILE_MOMENTUM, 3), SPEEDY_STEALTH(GeneralAsset.TALENT_ICON_SPEEDY_STEALTH, 3),
	//Smoke Bomb T4
	HASTY_RETREAT(GeneralAsset.TALENT_ICON_HASTY_RETREAT, 4), BODY_REPLACEMENT(GeneralAsset.TALENT_ICON_BODY_REPLACEMENT, 4), SHADOW_STEP(GeneralAsset.TALENT_ICON_SHADOW_STEP, 4),
	//Death Mark T4
	FEAR_THE_REAPER(GeneralAsset.TALENT_ICON_FEAR_THE_REAPER, 4), DEATHLY_DURABILITY(GeneralAsset.TALENT_ICON_DEATHLY_DURABILITY, 4), DOUBLE_MARK(GeneralAsset.TALENT_ICON_DOUBLE_MARK, 4),
	//Shadow Clone T4
	SHADOW_BLADE(GeneralAsset.TALENT_ICON_SHADOW_BLADE, 4), CLONED_ARMOR(GeneralAsset.TALENT_ICON_CLONED_ARMOR, 4), PERFECT_COPY(GeneralAsset.TALENT_ICON_PERFECT_COPY, 4),

	//Huntress T1
	NATURES_BOUNTY(GeneralAsset.TALENT_ICON_NATURES_BOUNTY), SURVIVALISTS_INTUITION(GeneralAsset.TALENT_ICON_SURVIVALISTS_INTUITION), FOLLOWUP_STRIKE(GeneralAsset.TALENT_ICON_FOLLOWUP_STRIKE), NATURES_AID(GeneralAsset.TALENT_ICON_NATURES_AID),
	//Huntress T2
	INVIGORATING_MEAL(GeneralAsset.TALENT_ICON_INVIGORATING_MEAL), RESTORED_NATURE(GeneralAsset.TALENT_ICON_RESTORED_NATURE), REJUVENATING_STEPS(GeneralAsset.TALENT_ICON_REJUVENATING_STEPS), HEIGHTENED_SENSES(GeneralAsset.TALENT_ICON_HEIGHTENED_SENSES), DURABLE_PROJECTILES(GeneralAsset.TALENT_ICON_DURABLE_PROJECTILES),
	//Huntress T3
	POINT_BLANK(GeneralAsset.TALENT_ICON_POINT_BLANK, 3), SEER_SHOT(GeneralAsset.TALENT_ICON_SEER_SHOT, 3),
	//Sniper T3
	FARSIGHT(GeneralAsset.TALENT_ICON_FARSIGHT, 3), SHARED_ENCHANTMENT(GeneralAsset.TALENT_ICON_SHARED_ENCHANTMENT, 3), SHARED_UPGRADES(GeneralAsset.TALENT_ICON_SHARED_UPGRADES, 3),
	//Warden T3
	DURABLE_TIPS(GeneralAsset.TALENT_ICON_DURABLE_TIPS, 3), BARKSKIN(GeneralAsset.TALENT_ICON_BARKSKIN, 3), SHIELDING_DEW(GeneralAsset.TALENT_ICON_SHIELDING_DEW, 3),
	//Spectral Blades T4
	FAN_OF_BLADES(GeneralAsset.TALENT_ICON_FAN_OF_BLADES, 4), PROJECTING_BLADES(GeneralAsset.TALENT_ICON_PROJECTING_BLADES, 4), SPIRIT_BLADES(GeneralAsset.TALENT_ICON_SPIRIT_BLADES, 4),
	//Natures Power T4
	GROWING_POWER(GeneralAsset.TALENT_ICON_GROWING_POWER, 4), NATURES_WRATH(GeneralAsset.TALENT_ICON_NATURES_WRATH, 4), WILD_MOMENTUM(GeneralAsset.TALENT_ICON_WILD_MOMENTUM, 4),
	//Spirit Hawk T4
	EAGLE_EYE(GeneralAsset.TALENT_ICON_EAGLE_EYE, 4), GO_FOR_THE_EYES(GeneralAsset.TALENT_ICON_GO_FOR_THE_EYES, 4), SWIFT_SPIRIT(GeneralAsset.TALENT_ICON_SWIFT_SPIRIT, 4),

	//Duelist T1
	STRENGTHENING_MEAL(GeneralAsset.TALENT_ICON_STRENGTHENING_MEAL), ADVENTURERS_INTUITION(GeneralAsset.TALENT_ICON_ADVENTURERS_INTUITION), PATIENT_STRIKE(GeneralAsset.TALENT_ICON_PATIENT_STRIKE), AGGRESSIVE_BARRIER(GeneralAsset.TALENT_ICON_AGGRESSIVE_BARRIER),
	//Duelist T2
	FOCUSED_MEAL(GeneralAsset.TALENT_ICON_FOCUSED_MEAL), RESTORED_AGILITY(GeneralAsset.TALENT_ICON_RESTORED_AGILITY), WEAPON_RECHARGING(GeneralAsset.TALENT_ICON_WEAPON_RECHARGING), LETHAL_HASTE(GeneralAsset.TALENT_ICON_LETHAL_HASTE), SWIFT_EQUIP(GeneralAsset.TALENT_ICON_SWIFT_EQUIP),
	//Duelist T3
    PRECISE_ASSAULT(GeneralAsset.TALENT_ICON_PRECISE_ASSAULT, 3), DEADLY_FOLLOWUP(GeneralAsset.TALENT_ICON_DEADLY_FOLLOWUP, 3),
	//Champion T3
	SECONDARY_CHARGE(GeneralAsset.TALENT_ICON_SECONDARY_CHARGE, 3), TWIN_UPGRADES(GeneralAsset.TALENT_ICON_TWIN_UPGRADES, 3), COMBINED_LETHALITY(GeneralAsset.TALENT_ICON_COMBINED_LETHALITY, 3),
	//Monk T3
	UNENCUMBERED_SPIRIT(GeneralAsset.TALENT_ICON_UNENCUMBERED_SPIRIT, 3), MONASTIC_VIGOR(GeneralAsset.TALENT_ICON_MONASTIC_VIGOR, 3), COMBINED_ENERGY(GeneralAsset.TALENT_ICON_COMBINED_ENERGY, 3),
	//Challenge T4
	CLOSE_THE_GAP(GeneralAsset.TALENT_ICON_CLOSE_THE_GAP, 4), INVIGORATING_VICTORY(GeneralAsset.TALENT_ICON_INVIGORATING_VICTORY, 4), ELIMINATION_MATCH(GeneralAsset.TALENT_ICON_ELIMINATION_MATCH, 4),
	//Elemental Strike T4
	ELEMENTAL_REACH(GeneralAsset.TALENT_ICON_ELEMENTAL_REACH, 4), STRIKING_FORCE(GeneralAsset.TALENT_ICON_STRIKING_FORCE, 4), DIRECTED_POWER(GeneralAsset.TALENT_ICON_DIRECTED_POWER, 4),
	//Duelist A3 T4
	FEIGNED_RETREAT(GeneralAsset.TALENT_ICON_FEIGNED_RETREAT, 4), EXPOSE_WEAKNESS(GeneralAsset.TALENT_ICON_EXPOSE_WEAKNESS, 4), COUNTER_ABILITY(GeneralAsset.TALENT_ICON_COUNTER_ABILITY, 4),

	//Elemental T1 e T2
	FIRE_TOUCH(GeneralAsset.TALENT_ICON_JAMES_FIRE_TOUCH), COLD_SKIN(GeneralAsset.TALENT_ICON_JAMES_COLD_SKIN), ELEMENTAL_FEAST(GeneralAsset.TALENT_ICON_JAMES_ELEMENTAL_FEAST), RESILIENT_CORE(GeneralAsset.TALENT_ICON_JAMES_RESILIENT_CORE), THUNDER_DOMAIN(GeneralAsset.TALENT_ICON_JAMES_THUNDER_DOMAIN), DEEP_WINTER(GeneralAsset.TALENT_ICON_JAMES_DEEP_WINTER), LIVING_FLAMES(GeneralAsset.TALENT_ICON_JAMES_LIVING_FLAMES), ABSORPTION(GeneralAsset.TALENT_ICON_JAMES_ABSORPTION), ELEMENT_FURY(GeneralAsset.TALENT_ICON_JAMES_ELEMENT_FURY),

	//personagens novos, T1 e T2
	FT_QUICK_HANDS(GeneralAsset.TALENT_ICON_JAMES_FT_QUICK_HANDS), FT_GUARD(GeneralAsset.TALENT_ICON_JAMES_FT_BELT), FT_PROTEIN(GeneralAsset.TALENT_ICON_JAMES_FT_PROTEIN), FT_BREATH(GeneralAsset.TALENT_ICON_JAMES_FT_BREATH), FT_HEAVY_FIST(GeneralAsset.TALENT_ICON_JAMES_FT_HEAVY_FIST), FT_COUNTER(GeneralAsset.TALENT_ICON_JAMES_FT_COUNTER), FT_KNOCKOUT(GeneralAsset.TALENT_ICON_JAMES_FT_KNOCKOUT), FT_COMBO(GeneralAsset.TALENT_ICON_JAMES_FT_COMBO), FT_LAST_ROUND(GeneralAsset.TALENT_ICON_JAMES_FT_LAST_ROUND), AR_BARBED(GeneralAsset.TALENT_ICON_JAMES_AR_BARBED), AR_HUNTER_MEAL(GeneralAsset.TALENT_ICON_JAMES_AR_HUNTER_MEAL), AR_FOCUS(GeneralAsset.TALENT_ICON_JAMES_AR_FOCUS), AR_LEAF_CLOAK(GeneralAsset.TALENT_ICON_JAMES_AR_LEAF_CLOAK), AR_VENOM(GeneralAsset.TALENT_ICON_JAMES_AR_VENOM), AR_FLASH_ARROW(GeneralAsset.TALENT_ICON_JAMES_AR_FLASH_ARROW), AR_RECOVER(GeneralAsset.TALENT_ICON_JAMES_AR_RECOVER), AR_SHARP_EYE(GeneralAsset.TALENT_ICON_JAMES_AR_SHARP_EYE), AR_LAST_ARROW(GeneralAsset.TALENT_ICON_JAMES_AR_LAST_ARROW), AR_STEADY(GeneralAsset.TALENT_ICON_JAMES_AR_STEADY), AR_LIGHT_STEP(GeneralAsset.TALENT_ICON_JAMES_AR_LIGHT_STEP), AR_ARCANE_RELOAD(GeneralAsset.TALENT_ICON_JAMES_AR_ARCANE_RELOAD), AR_RECOIL(GeneralAsset.TALENT_ICON_JAMES_AR_RECOIL, 3), SP_COLD_TOUCH(GeneralAsset.TALENT_ICON_JAMES_SP_COLD_TOUCH), SP_ETHEREAL(GeneralAsset.TALENT_ICON_JAMES_SP_ETHEREAL), SP_SPIRIT_STEP(GeneralAsset.TALENT_ICON_JAMES_SP_SPIRIT_STEP), SP_OFFERING(GeneralAsset.TALENT_ICON_JAMES_SP_OFFERING), SP_HAUNT(GeneralAsset.TALENT_ICON_JAMES_SP_HAUNT), SP_SOUL_CUT(GeneralAsset.TALENT_ICON_JAMES_SP_SOUL_CUT), SP_ECHO(GeneralAsset.TALENT_ICON_JAMES_SP_ECHO), SP_PHASE(GeneralAsset.TALENT_ICON_JAMES_SP_PHASE), SP_VENGEFUL(GeneralAsset.TALENT_ICON_JAMES_SP_VENGEFUL), SU_BOND(GeneralAsset.TALENT_ICON_JAMES_SU_BOND), SU_SHARED_MEAL(GeneralAsset.TALENT_ICON_JAMES_SU_SHARED_MEAL), SU_RUNE_WARD(GeneralAsset.TALENT_ICON_JAMES_SU_RUNE_WARD), SU_MARK(GeneralAsset.TALENT_ICON_JAMES_SU_MARK), SU_PACK(GeneralAsset.TALENT_ICON_JAMES_SU_PACK), SU_TRIBUTE(GeneralAsset.TALENT_ICON_JAMES_SU_TRIBUTE), SU_CHANNEL(GeneralAsset.TALENT_ICON_JAMES_SU_CHANNEL), SU_CIRCLE(GeneralAsset.TALENT_ICON_JAMES_SU_CIRCLE), SU_MASTERY(GeneralAsset.TALENT_ICON_JAMES_SU_MASTERY), CL_FAITH(GeneralAsset.TALENT_ICON_JAMES_CL_FAITH), CL_BLESSED_BREAD(GeneralAsset.TALENT_ICON_JAMES_CL_BLESSED_BREAD), CL_HALO(GeneralAsset.TALENT_ICON_JAMES_CL_HALO), CL_PRAYER(GeneralAsset.TALENT_ICON_JAMES_CL_PRAYER), CL_ZEAL(GeneralAsset.TALENT_ICON_JAMES_CL_ZEAL), CL_MARTYR(GeneralAsset.TALENT_ICON_JAMES_CL_MARTYR), CL_MERCY(GeneralAsset.TALENT_ICON_JAMES_CL_MERCY), CL_DEVOTION(GeneralAsset.TALENT_ICON_JAMES_CL_DEVOTION), CL_MIRACLE(GeneralAsset.TALENT_ICON_JAMES_CL_MIRACLE),
	//Druida (James 22/12): faixas 1 e 2, e o Jardim Vivo na faixa 3
	DR_PEBBLE_STUN(GeneralAsset.TALENT_ICON_JAMES_DR_PEBBLE_STUN), DR_SICKLE_HARVEST(GeneralAsset.TALENT_ICON_JAMES_DR_SICKLE_HARVEST), DR_HERBAL_TEA(GeneralAsset.TALENT_ICON_JAMES_DR_HERBAL_TEA), DR_PLANT_FRIEND(GeneralAsset.TALENT_ICON_JAMES_DR_PLANT_FRIEND), DR_TWIN_SEED(GeneralAsset.TALENT_ICON_JAMES_DR_TWIN_SEED), DR_SAP(GeneralAsset.TALENT_ICON_JAMES_DR_SAP), DR_ROOTS(GeneralAsset.TALENT_ICON_JAMES_DR_ROOTS), DR_TRAP_SENSE(GeneralAsset.TALENT_ICON_JAMES_DR_TRAP_SENSE), DR_LIVING_GARDEN(GeneralAsset.TALENT_ICON_JAMES_DR_LIVING_GARDEN, 3),
	//Druida, faixa 4 passiva por subclasse (James 22/12), aberta pelo Bosque Escondido
	TR_GLADIATOR_BLOOD(GeneralAsset.TALENT_ICON_INVIGORATING_VICTORY, 3), TR_CHEER(GeneralAsset.TALENT_ICON_SHOCK_FORCE, 3), TR_STAND_FAST(GeneralAsset.TALENT_ICON_SHRUG_IT_OFF, 3), TR_PIERCING_BOLT(GeneralAsset.TALENT_ICON_POINT_BLANK, 3), TR_IRON_GATE(GeneralAsset.TALENT_ICON_BACKUP_BARRIER, 3), TR_SIEGE_AIM(GeneralAsset.TALENT_ICON_SHARED_UPGRADES, 3), TR_COLD_BLOOD(GeneralAsset.TALENT_ICON_SPIRIT_BLADES, 3), TR_SNOW_FADE(GeneralAsset.TALENT_ICON_SHADOW_STEP, 3), TR_HEADSMAN_SOUL(GeneralAsset.TALENT_ICON_SOUL_SIPHON, 3),
	DR_HEART_FIRE(GeneralAsset.TALENT_ICON_JAMES_DR_HEART_FIRE, 4), DR_HEART_ICE(GeneralAsset.TALENT_ICON_JAMES_DR_HEART_ICE, 4), DR_HEART_WIND(GeneralAsset.TALENT_ICON_JAMES_DR_HEART_WIND, 4), DR_HEART_STORM(GeneralAsset.TALENT_ICON_JAMES_DR_HEART_STORM, 4), DR_SOUL_WOLF(GeneralAsset.TALENT_ICON_JAMES_DR_SOUL_WOLF, 4), DR_SOUL_BEAR(GeneralAsset.TALENT_ICON_JAMES_DR_SOUL_BEAR, 4), DR_SOUL_FALCON(GeneralAsset.TALENT_ICON_JAMES_DR_SOUL_FALCON, 4), DR_WILD_INSTINCT(GeneralAsset.TALENT_ICON_JAMES_DR_WILD_INSTINCT, 4),

	//personagens novos: subclasses (T3) e poderes (T4)
	SC_PUGILIST_1(GeneralAsset.TALENT_ICON_JAMES_SC_PUGILIST_1, 3),
	SC_PUGILIST_2(GeneralAsset.TALENT_ICON_JAMES_SC_PUGILIST_2, 3),
	SC_PUGILIST_3(GeneralAsset.TALENT_ICON_JAMES_SC_PUGILIST_3, 3),
	SC_MARTIAL_1(GeneralAsset.TALENT_ICON_JAMES_SC_MARTIAL_1, 3),
	SC_MARTIAL_2(GeneralAsset.TALENT_ICON_JAMES_SC_MARTIAL_2, 3),
	SC_MARTIAL_3(GeneralAsset.TALENT_ICON_JAMES_SC_MARTIAL_3, 3),
	AB_CAULDRON_A(GeneralAsset.TALENT_ICON_JAMES_AB_CAULDRON_A, 4),
	AB_CAULDRON_B(GeneralAsset.TALENT_ICON_JAMES_AB_CAULDRON_B, 4),
	AB_CAULDRON_C(GeneralAsset.TALENT_ICON_JAMES_AB_CAULDRON_C, 4),
	AB_FLASKS_A(GeneralAsset.TALENT_ICON_JAMES_AB_FLASKS_A, 4),
	AB_FLASKS_B(GeneralAsset.TALENT_ICON_JAMES_AB_FLASKS_B, 4),
	AB_FLASKS_C(GeneralAsset.TALENT_ICON_JAMES_AB_FLASKS_C, 4),
	AB_DISTILL_A(GeneralAsset.TALENT_ICON_JAMES_AB_DISTILL_A, 4),
	AB_DISTILL_B(GeneralAsset.TALENT_ICON_JAMES_AB_DISTILL_B, 4),
	AB_DISTILL_C(GeneralAsset.TALENT_ICON_JAMES_AB_DISTILL_C, 4),
	AB_QUAKESTOMP_A(GeneralAsset.TALENT_ICON_JAMES_AB_QUAKESTOMP_A, 4),
	AB_QUAKESTOMP_B(GeneralAsset.TALENT_ICON_JAMES_AB_QUAKESTOMP_B, 4),
	AB_QUAKESTOMP_C(GeneralAsset.TALENT_ICON_JAMES_AB_QUAKESTOMP_C, 4),
	AB_METEOR_A(GeneralAsset.TALENT_ICON_JAMES_AB_METEOR_A, 4),
	AB_METEOR_B(GeneralAsset.TALENT_ICON_JAMES_AB_METEOR_B, 4),
	AB_METEOR_C(GeneralAsset.TALENT_ICON_JAMES_AB_METEOR_C, 4),
	AB_ADRENALINE_A(GeneralAsset.TALENT_ICON_JAMES_AB_ADRENALINE_A, 4),
	AB_ADRENALINE_B(GeneralAsset.TALENT_ICON_JAMES_AB_ADRENALINE_B, 4),
	AB_ADRENALINE_C(GeneralAsset.TALENT_ICON_JAMES_AB_ADRENALINE_C, 4),
	//Metamorfa (Druida): Forma de Lobo, de Urso e de Pássaro (MetaForm.java), com o desenho de cada animal
	SC_FLAMELORD_1(GeneralAsset.JAMES_POWER_49, 3),
	SC_FLAMELORD_2(GeneralAsset.JAMES_POWER_50, 3),
	SC_FLAMELORD_3(GeneralAsset.JAMES_POWER_51, 3),
	SC_FROSTLORD_1(GeneralAsset.TALENT_ICON_JAMES_DR_ELEMENTAL_HUNGER, 3),
	SC_FROSTLORD_2(GeneralAsset.TALENT_ICON_JAMES_DR_LIVING_TRAIL, 3),
	SC_FROSTLORD_3(GeneralAsset.TALENT_ICON_JAMES_DR_BACK_TO_EARTH, 3),
	AB_SUPERNOVA_A(GeneralAsset.TALENT_ICON_JAMES_FT_HEAVY_FIST, 4),
	AB_SUPERNOVA_B(GeneralAsset.TALENT_ICON_JAMES_FT_BREATH, 4),
	AB_SUPERNOVA_C(GeneralAsset.TALENT_ICON_JAMES_FT_LAST_ROUND, 4),
	AB_ZERO_A(GeneralAsset.TALENT_ICON_JAMES_FT_HEAVY_FIST, 4),
	AB_ZERO_B(GeneralAsset.TALENT_ICON_JAMES_FT_BREATH, 4),
	AB_ZERO_C(GeneralAsset.TALENT_ICON_JAMES_FT_LAST_ROUND, 4),
	AB_THUNDER_A(GeneralAsset.TALENT_ICON_JAMES_FT_HEAVY_FIST, 4),
	AB_THUNDER_B(GeneralAsset.TALENT_ICON_JAMES_FT_BREATH, 4),
	AB_THUNDER_C(GeneralAsset.TALENT_ICON_JAMES_FT_LAST_ROUND, 4),
	SC_REAPER_1(GeneralAsset.TALENT_ICON_JAMES_SC_REAPER_1, 3),
	SC_REAPER_2(GeneralAsset.TALENT_ICON_JAMES_SC_REAPER_2, 3),
	SC_REAPER_3(GeneralAsset.TALENT_ICON_JAMES_SC_REAPER_3, 3),
	SC_VEILWALKER_1(GeneralAsset.TALENT_ICON_JAMES_SC_VEILWALKER_1, 3),
	SC_VEILWALKER_2(GeneralAsset.TALENT_ICON_JAMES_SC_VEILWALKER_2, 3),
	SC_VEILWALKER_3(GeneralAsset.TALENT_ICON_JAMES_SC_VEILWALKER_3, 3),
	AB_BLADES_A(GeneralAsset.TALENT_ICON_JAMES_AB_BLADES_A, 4),
	AB_BLADES_B(GeneralAsset.TALENT_ICON_JAMES_AB_BLADES_B, 4),
	AB_BLADES_C(GeneralAsset.TALENT_ICON_JAMES_AB_BLADES_C, 4),
	AB_EXECUTION_A(GeneralAsset.TALENT_ICON_JAMES_AB_EXECUTION_A, 4),
	AB_EXECUTION_B(GeneralAsset.TALENT_ICON_JAMES_AB_EXECUTION_B, 4),
	AB_EXECUTION_C(GeneralAsset.TALENT_ICON_JAMES_AB_EXECUTION_C, 4),
	AB_VEIL_A(GeneralAsset.TALENT_ICON_JAMES_AB_VEIL_A, 4),
	AB_VEIL_B(GeneralAsset.TALENT_ICON_JAMES_AB_VEIL_B, 4),
	AB_VEIL_C(GeneralAsset.TALENT_ICON_JAMES_AB_VEIL_C, 4),
	SC_MARKSMAN_1(GeneralAsset.TALENT_ICON_JAMES_BS_VIGIA, 3),
	SC_MARKSMAN_2(GeneralAsset.TALENT_ICON_JAMES_BS_PACIENTE, 3),
	SC_MARKSMAN_3(GeneralAsset.TALENT_ICON_JAMES_BS_FALCAO, 3),
	SC_HUNTER_1(GeneralAsset.TALENT_ICON_JAMES_BS_REAPROVEITAR, 3),
	SC_HUNTER_2(GeneralAsset.TALENT_ICON_JAMES_BS_REPETICAO, 3),
	SC_HUNTER_3(GeneralAsset.TALENT_ICON_JAMES_BS_PLACAS, 3),
	AB_RAIN_A(GeneralAsset.TALENT_ICON_JAMES_AB_RAIN_A, 4),
	AB_RAIN_B(GeneralAsset.TALENT_ICON_JAMES_AB_RAIN_B, 4),
	AB_RAIN_C(GeneralAsset.TALENT_ICON_JAMES_AB_RAIN_C, 4),
	AB_PIERCER_A(GeneralAsset.TALENT_ICON_JAMES_AB_PIERCER_A, 4),
	AB_PIERCER_B(GeneralAsset.TALENT_ICON_JAMES_AB_PIERCER_B, 4),
	AB_PIERCER_C(GeneralAsset.TALENT_ICON_JAMES_AB_PIERCER_C, 4),
	AB_THORNS_A(GeneralAsset.TALENT_ICON_JAMES_AB_THORNS_A, 4),
	AB_THORNS_B(GeneralAsset.TALENT_ICON_JAMES_AB_THORNS_B, 4),
	AB_THORNS_C(GeneralAsset.TALENT_ICON_JAMES_AB_THORNS_C, 4),
	SC_DOPPELGANGER_1(GeneralAsset.TALENT_ICON_JAMES_SC_DOPPELGANGER_1, 3),
	SC_DOPPELGANGER_2(GeneralAsset.TALENT_ICON_JAMES_SC_DOPPELGANGER_2, 3),
	SC_DOPPELGANGER_3(GeneralAsset.TALENT_ICON_JAMES_SC_DOPPELGANGER_3, 3),
	AB_LEGION_A(GeneralAsset.TALENT_ICON_JAMES_AB_LEGION_A, 4),
	AB_LEGION_B(GeneralAsset.TALENT_ICON_JAMES_AB_LEGION_B, 4),
	AB_LEGION_C(GeneralAsset.TALENT_ICON_JAMES_AB_LEGION_C, 4),
	AB_WARCRY_A(GeneralAsset.TALENT_ICON_JAMES_AB_WARCRY_A, 4),
	AB_WARCRY_B(GeneralAsset.TALENT_ICON_JAMES_AB_WARCRY_B, 4),
	AB_WARCRY_C(GeneralAsset.TALENT_ICON_JAMES_AB_WARCRY_C, 4),
	AB_SHOCK_A(GeneralAsset.TALENT_ICON_JAMES_AB_SHOCK_A, 4),
	AB_SHOCK_B(GeneralAsset.TALENT_ICON_JAMES_AB_SHOCK_B, 4),
	AB_SHOCK_C(GeneralAsset.TALENT_ICON_JAMES_AB_SHOCK_C, 4),
	SC_NECROMANCER_1(GeneralAsset.TALENT_ICON_JAMES_SC_NECROMANCER_1, 3),
	SC_NECROMANCER_3(GeneralAsset.TALENT_ICON_JAMES_SC_NECROMANCER_3, 3),
	SC_NECROMANCER_2(GeneralAsset.TALENT_ICON_JAMES_SC_NECROMANCER_2, 3),
	AB_HARVEST_A(GeneralAsset.TALENT_ICON_JAMES_AB_HARVEST_A, 4),
	AB_HARVEST_B(GeneralAsset.TALENT_ICON_JAMES_AB_HARVEST_B, 4),
	AB_HARVEST_C(GeneralAsset.TALENT_ICON_JAMES_AB_HARVEST_C, 4),
	AB_UNDEAD_A(GeneralAsset.TALENT_ICON_JAMES_AB_UNDEAD_A, 4),
	AB_UNDEAD_B(GeneralAsset.TALENT_ICON_JAMES_AB_UNDEAD_B, 4),
	AB_UNDEAD_C(GeneralAsset.TALENT_ICON_JAMES_AB_UNDEAD_C, 4),
	AB_PLAGUE_A(GeneralAsset.TALENT_ICON_JAMES_AB_PLAGUE_A, 4),
	AB_PLAGUE_B(GeneralAsset.TALENT_ICON_JAMES_AB_PLAGUE_B, 4),
	AB_PLAGUE_C(GeneralAsset.TALENT_ICON_JAMES_AB_PLAGUE_C, 4),

	//faixa 5
	LG_FORCE(GeneralAsset.TALENT_ICON_JAMES_LG_FORCE, 3), LG_LIFE(GeneralAsset.TALENT_ICON_JAMES_LG_LIFE, 3),
	LG_CHARGE(GeneralAsset.TALENT_ICON_JAMES_LG_CHARGE, 3), LG_LUCK(GeneralAsset.TALENT_ICON_JAMES_LG_LUCK, 3),

	//faixas 5 e 6: só um personagem tem (ExclusiveTalents.java)
	SP_ETERNAL_ICE(GeneralAsset.TALENT_ICON_JAMES_SP_ETERNAL_ICE, 3), SP_SHATTER(GeneralAsset.TALENT_ICON_JAMES_SP_SHATTER, 3),
	WR_BULWARK(GeneralAsset.TALENT_ICON_JAMES_WR_BULWARK, 3), WR_LAST_STAND(GeneralAsset.TALENT_ICON_JAMES_WR_LAST_STAND, 3),

	//faixa 6, Mítica (nível 40)
	MT_SKIN(GeneralAsset.TALENT_ICON_JAMES_MT_SKIN, 3), MT_CRIT(GeneralAsset.TALENT_ICON_JAMES_MT_CRIT, 3),
	MT_THIRST(GeneralAsset.TALENT_ICON_JAMES_MT_THIRST, 3), MT_SWIFT(GeneralAsset.TALENT_ICON_JAMES_MT_SWIFT, 3),

	//Alquimista
	AL_HERB_MEAL(GeneralAsset.TALENT_ICON_JAMES_AL_HERB_MEAL, 2),
	AL_NOSE(GeneralAsset.TALENT_ICON_JAMES_AL_NOSE, 2),
	AL_STICKY_ACID(GeneralAsset.TALENT_ICON_JAMES_AL_STICKY_ACID, 2),
	AL_EMERGENCY(GeneralAsset.TALENT_ICON_JAMES_AL_EMERGENCY, 2),
	AL_MANIFEST(GeneralAsset.TALENT_ICON_JAMES_AL_MANIFEST, 2),
	AL_HARVEST(GeneralAsset.TALENT_ICON_JAMES_AL_HARVEST, 2),
	AL_STEADY_HAND(GeneralAsset.TALENT_ICON_JAMES_AL_STEADY_HAND, 2),
	AL_TANNED(GeneralAsset.TALENT_ICON_JAMES_AL_TANNED, 2),
	AL_BIG_ALEMBIC(GeneralAsset.TALENT_ICON_JAMES_AL_BIG_ALEMBIC, 3),
	AL_DOUBLE_SIP(GeneralAsset.TALENT_ICON_JAMES_AL_DOUBLE_SIP, 3),
	AL_GOOD_DRAUGHT(GeneralAsset.TALENT_ICON_JAMES_AL_GOOD_DRAUGHT, 3),
	AL_LIVING_ELEMENT(GeneralAsset.TALENT_ICON_JAMES_AL_LIVING_ELEMENT, 3),
	AL_UNSTABLE(GeneralAsset.TALENT_ICON_JAMES_AL_UNSTABLE, 3),
	AL_REINFORCED(GeneralAsset.TALENT_ICON_JAMES_AL_REINFORCED, 3),
	AL_NO_WASTE(GeneralAsset.TALENT_ICON_JAMES_AL_NO_WASTE, 3),

	//poderes dos personagens novos (antes ficavam no livro): um ponto libera
	PW_0(GeneralAsset.JAMES_POWER_0, 1, 0), PW_1(GeneralAsset.JAMES_POWER_1, 1, 1), PW_3(GeneralAsset.JAMES_POWER_3, 1, 3), PW_6(GeneralAsset.JAMES_POWER_6, 1, 6), PW_8(GeneralAsset.JAMES_POWER_8, 1, 8), PW_31(GeneralAsset.JAMES_POWER_31, 1, 31), PW_35(GeneralAsset.JAMES_POWER_35, 1, 35), PW_36(GeneralAsset.JAMES_POWER_36, 1, 36), PW_37(GeneralAsset.JAMES_POWER_37, 1, 37), PW_5(GeneralAsset.JAMES_POWER_5, 1, 5), PW_7(GeneralAsset.JAMES_POWER_7, 1, 7), PW_39(GeneralAsset.JAMES_POWER_39, 1, 39), PW_40(GeneralAsset.JAMES_POWER_40, 1, 40), PW_9(GeneralAsset.JAMES_POWER_9, 1, 9), PW_4(GeneralAsset.JAMES_POWER_4, 1, 4), PW_10(GeneralAsset.JAMES_POWER_10, 1, 10), PW_33(GeneralAsset.JAMES_POWER_33, 1, 33), PW_27(GeneralAsset.JAMES_POWER_27, 1, 27), PW_28(GeneralAsset.JAMES_POWER_28, 1, 28), PW_30(GeneralAsset.JAMES_POWER_30, 1, 30), PW_29(GeneralAsset.JAMES_POWER_29, 1, 29), PW_34(GeneralAsset.JAMES_POWER_34, 1, 34), PW_38(GeneralAsset.JAMES_POWER_38, 1, 38), PW_2(GeneralAsset.JAMES_POWER_2, 1, 2), PW_11(GeneralAsset.JAMES_POWER_11, 1, 11), PW_14(GeneralAsset.JAMES_POWER_14, 1, 14), PW_41(GeneralAsset.JAMES_POWER_41, 1, 41), PW_12(GeneralAsset.JAMES_POWER_12, 1, 12), PW_25(GeneralAsset.JAMES_POWER_25, 1, 25), PW_13(GeneralAsset.JAMES_POWER_13, 1, 13), PW_54(GeneralAsset.JAMES_POWER_54, 1, 54), PW_55(GeneralAsset.JAMES_POWER_11, 1, 55), PW_56(GeneralAsset.JAMES_POWER_56, 1, 56), PW_57(GeneralAsset.JAMES_POWER_57, 1, 57),

	//universal T4
	HEROIC_ENERGY(GeneralAsset.BLANK, 4),
	//Ratmogrify T4
	//Clérigo do Shattered
	SATIATED_SPELLS(GeneralAsset.TALENT_ICON_SPD_SATIATED_SPELLS), HOLY_INTUITION(GeneralAsset.TALENT_ICON_SPD_HOLY_INTUITION), SEARING_LIGHT(GeneralAsset.TALENT_ICON_SPD_SEARING_LIGHT), SHIELD_OF_LIGHT(GeneralAsset.TALENT_ICON_SPD_SHIELD_OF_LIGHT), ENLIGHTENING_MEAL(GeneralAsset.TALENT_ICON_SPD_ENLIGHTENING_MEAL), RECALL_INSCRIPTION(GeneralAsset.TALENT_ICON_SPD_RECALL_INSCRIPTION), SUNRAY(GeneralAsset.TALENT_ICON_SPD_SUNRAY), DIVINE_SENSE(GeneralAsset.TALENT_ICON_SPD_DIVINE_SENSE), BLESS(GeneralAsset.TALENT_ICON_SPD_BLESS), CLEANSE(GeneralAsset.TALENT_ICON_SPD_CLEANSE, 3), LIGHT_READING(GeneralAsset.TALENT_ICON_SPD_LIGHT_READING, 3), HOLY_LANCE(GeneralAsset.TALENT_ICON_SPD_HOLY_LANCE, 3), HALLOWED_GROUND(GeneralAsset.TALENT_ICON_SPD_HALLOWED_GROUND, 3), MNEMONIC_PRAYER(GeneralAsset.TALENT_ICON_SPD_MNEMONIC_PRAYER, 3), LAY_ON_HANDS(GeneralAsset.TALENT_ICON_SPD_LAY_ON_HANDS, 3), AURA_OF_PROTECTION(GeneralAsset.TALENT_ICON_SPD_AURA_OF_PROTECTION, 3), WALL_OF_LIGHT(GeneralAsset.TALENT_ICON_SPD_WALL_OF_LIGHT, 3), DIVINE_INTERVENTION(GeneralAsset.TALENT_ICON_SPD_DIVINE_INTERVENTION, 4), JUDGEMENT(GeneralAsset.TALENT_ICON_SPD_JUDGEMENT, 4), FLASH(GeneralAsset.TALENT_ICON_SPD_FLASH, 4), BODY_FORM(GeneralAsset.TALENT_ICON_SPD_BODY_FORM, 4), MIND_FORM(GeneralAsset.TALENT_ICON_SPD_MIND_FORM, 4), SPIRIT_FORM(GeneralAsset.TALENT_ICON_SPD_SPIRIT_FORM, 4), BEAMING_RAY(GeneralAsset.TALENT_ICON_SPD_BEAMING_RAY, 4), LIFE_LINK(GeneralAsset.TALENT_ICON_SPD_LIFE_LINK, 4), STASIS(GeneralAsset.TALENT_ICON_SPD_STASIS, 4),
	RATSISTANCE(GeneralAsset.TALENT_ICON_RATSISTANCE, 4), RATLOMACY(GeneralAsset.TALENT_ICON_RATLOMACY, 4), RATFORCEMENTS(GeneralAsset.TALENT_ICON_RATFORCEMENTS, 4);

	public static class ImprovisedProjectileCooldown extends FlavourBuff{
		public Pair<Asset, Asset> icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.15f, 0.2f, 0.5f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
	};
	public static class LethalMomentumTracker extends FlavourBuff{};
	public static class StrikingWaveTracker extends FlavourBuff{};
	public static class WandPreservationCounter extends CounterBuff{{revivePersists = true;}};
	public static class EmpoweredStrikeTracker extends FlavourBuff{};
	public static class ProtectiveShadowsTracker extends Buff {
		float barrierInc = 0.5f;

		@Override
		public boolean act() {
			//barrier every 2/1 turns, to a max of 3/5
			if (((Hero)target).hasTalent(Talent.PROTECTIVE_SHADOWS) && target.invisible > 0){
				Barrier barrier = Buff.affect(target, Barrier.class);
				if (barrier.shielding() < 1 + 2*((Hero)target).pointsInTalent(Talent.PROTECTIVE_SHADOWS)) {
					barrierInc += 0.5f * ((Hero) target).pointsInTalent(Talent.PROTECTIVE_SHADOWS);
				}
				if (barrierInc >= 1){
					barrierInc = 0;
					barrier.incShield(1);
				} else {
					barrier.incShield(0); //resets barrier decay
				}
			} else {
				detach();
			}
			spend( TICK );
			return true;
		}

		private static final String BARRIER_INC = "barrier_inc";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( BARRIER_INC, barrierInc);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			barrierInc = bundle.getFloat( BARRIER_INC );
		}
	}
	public static class BountyHunterTracker extends FlavourBuff{};
	public static class RejuvenatingStepsCooldown extends FlavourBuff{
		public Pair<Asset, Asset> icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0f, 0.35f, 0.15f); }
		public float iconFadePercent() { return GameMath.gate(0, visualcooldown() / (15 - 5*Dungeon.hero.pointsInTalent(REJUVENATING_STEPS)), 1); }
	};
	public static class RejuvenatingStepsFurrow extends CounterBuff{{revivePersists = true;}};
	public static class SeerShotCooldown extends FlavourBuff{
		public Pair<Asset, Asset> icon() { return target.buff(RevealedArea.class) != null ? BuffIndicator.NONE : BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.7f, 0.4f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 20); }
	};
	public static class SpiritBladesTracker extends FlavourBuff{};
	public static class PatientStrikeTracker extends Buff {
		public int pos;
		{ type = Buff.buffType.POSITIVE; }
		public Pair<Asset, Asset> icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		@Override
		public boolean act() {
			if (pos != target.pos) {
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}
		private static final String POS = "pos";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(POS, pos);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			pos = bundle.getInt(POS);
		}
	};
	public static class AggressiveBarrierCooldown extends FlavourBuff{
		public Pair<Asset, Asset> icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.35f, 0f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
	};
	public static class RestoredAgilityTracker extends FlavourBuff{};
	/** depois de uma poção, os próximos golpes de perto acertam mais (Duelista) */
	public static class PotionAccuracyTracker extends FlavourBuff{
		public int uses = 1;
		{ type = buffType.POSITIVE; }
		public Pair<Asset, Asset> icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		public float iconFadePercent() { return GameMath.gate(0, 1f - (visualcooldown() / 5), 1); }

		public static void use( Hero hero ){
			PotionAccuracyTracker t = hero.buff(PotionAccuracyTracker.class);
			if (t != null && --t.uses <= 0) t.detach();
		}

		private static final String USES = "uses";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(USES, uses);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			uses = bundle.getInt(USES);
		}
	};
	public static class LethalHasteCooldown extends FlavourBuff{
		public Pair<Asset, Asset> icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.35f, 0f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 100); }
	};
	public static class SwiftEquipCooldown extends FlavourBuff{
		public boolean secondUse;
		public boolean hasSecondUse(){
			return secondUse && cooldown() > 14f;
		}

		public Pair<Asset, Asset> icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) {
			if (hasSecondUse()) icon.hardlight(0.85f, 0f, 1.0f);
			else                icon.hardlight(0.35f, 0f, 0.7f);
		}
		public float iconFadePercent() { return GameMath.gate(0, visualcooldown() / 20f, 1); }

		private static final String SECOND_USE = "second_use";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(SECOND_USE, secondUse);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			secondUse = bundle.getBoolean(SECOND_USE);
		}
	};
	public static class DeadlyFollowupTracker extends FlavourBuff{
		public int object;
		{ type = Buff.buffType.POSITIVE; }
		public Pair<Asset, Asset> icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		private static final String OBJECT    = "object";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(OBJECT, object);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			object = bundle.getInt(OBJECT);
		}
	}
	public static class PreciseAssaultTracker extends FlavourBuff{
		{ type = buffType.POSITIVE; }
		public Pair<Asset, Asset> icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(1f, 1f, 0.0f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
	};
	public static class VariedChargeTracker extends Buff{
		public Class weapon;
		private static final String WEAPON = "weapon";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(WEAPON, weapon);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (bundle.contains(WEAPON)) weapon = bundle.getClass(WEAPON);
		}
	};
	public static class CombinedLethalityAbilityTracker extends FlavourBuff{
		public MeleeWeapon weapon;
	};
	public static class CombinedLethalityTriggerTracker extends FlavourBuff{
		{ type = buffType.POSITIVE; }
		public Pair<Asset, Asset> icon() { return BuffIndicator.CORRUPT; }
		public void tintIcon(Image icon) { icon.hardlight(0.6f, 0.15f, 0.6f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
	};
	public static class CombinedEnergyAbilityTracker extends FlavourBuff{
		public int energySpent = -1;
		public boolean wepAbilUsed = false;
	}
	public static class CounterAbilityTacker extends FlavourBuff{};

	Asset asset;
	public int maxPoints;

	// tiers 1/2/3/4 start at levels 2/7/13/21
	public static int[] tierLevelThresholds = new int[]{0, 2, 7, 13, 21, 31, 41}; //faixa 5 no nível 30, faixa 6 no 40

	Talent( Asset asset){
		this(asset, 2);
	}

	Talent(Asset asset, int maxPoints ){
		this.asset = asset;
		this.maxPoints = maxPoints;
	}

	/** poder (índice do Fists) que este talento libera; -1 = talento comum */
	int power = -1;

	Talent(Asset asset, int maxPoints, int power ){
		this(asset, maxPoints);
		this.power = power;
	}

	public int power(){
		return power;
	}

	/** o talento que libera o poder, ou null */
	public static Talent ofPower(int power){
		for (Talent t : values()) if (t.power == power && power >= 0) return t;
		return null;
	}

	public Asset icon(){
		if (this == HEROIC_ENERGY){
			if (Ratmogrify.useRatroicEnergy){
				return GeneralAsset.TALENT_ICON_HEROIC_ENERGY_RAT;
			}
			HeroClass cls = Dungeon.hero != null ? Dungeon.hero.heroClass : GamesInProgress.selectedClass;
			switch (cls.base()){
				case WARRIOR: default:
					return GeneralAsset.TALENT_ICON_HEROIC_ENERGY_WARRIOR;
				case MAGE:
					return GeneralAsset.TALENT_ICON_HEROIC_ENERGY_MAGE;
				case ROGUE:
					return GeneralAsset.TALENT_ICON_HEROIC_ENERGY_ROGUE;
				case HUNTRESS:
					return GeneralAsset.TALENT_ICON_HEROIC_ENERGY_HUNTRESS;
				case DUELIST:
					return GeneralAsset.TALENT_ICON_HEROIC_ENERGY_DUELIST;
			}
		} else {
			return asset;
		}
	}

	public int maxPoints(){
		return maxPoints;
	}

	public String title(){
		if (power >= 0) return com.qsr.customspd.james.Fists.title(power).toLowerCase();
		if (this == HEROIC_ENERGY && Ratmogrify.useRatroicEnergy){
			return Messages.get(this, name() + ".rat_title");
		}
		return Messages.get(this, name() + ".title");
	}

	public final String desc(){
		return desc(false);
	}

	public String desc(boolean metamorphed){
		if (power >= 0) return com.qsr.customspd.james.Fists.talentDesc(power);
		if (metamorphed){
			String metaDesc = Messages.get(this, name() + ".meta_desc");
			if (!metaDesc.equals(Messages.NO_TEXT_FOUND)){
				return Messages.get(this, name() + ".desc") + "\n\n" + metaDesc;
			}
		}
		return Messages.get(this, name() + ".desc");
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		if (talent.power >= 0) com.qsr.customspd.james.Fists.onUnlock(hero, talent);
		com.qsr.customspd.james.MetaForm.onTalent(hero, talent);
		if (talent == LG_LIFE) hero.updateHT(true);
		//for metamorphosis
		if (talent == IRON_WILL && hero.heroClass.base() != HeroClass.WARRIOR){
			Buff.affect(hero, BrokenSeal.WarriorShield.class);
		}

		if (talent == VETERANS_INTUITION && hero.pointsInTalent(VETERANS_INTUITION) == 2){
			if (hero.belongings.armor() != null)  hero.belongings.armor.identify();
		}
		if (talent == THIEFS_INTUITION && hero.pointsInTalent(THIEFS_INTUITION) == 2){
			if (hero.belongings.ring instanceof Ring) hero.belongings.ring.identify();
			if (hero.belongings.misc instanceof Ring) hero.belongings.misc.identify();
			for (Item item : Dungeon.hero.belongings){
				if (item instanceof Ring){
					((Ring) item).setKnown();
				}
			}
		}
		if (talent == THIEFS_INTUITION && hero.pointsInTalent(THIEFS_INTUITION) == 1){
			if (hero.belongings.ring instanceof Ring) hero.belongings.ring.setKnown();
			if (hero.belongings.misc instanceof Ring) ((Ring) hero.belongings.misc).setKnown();
		}
		if (talent == ADVENTURERS_INTUITION && hero.pointsInTalent(ADVENTURERS_INTUITION) == 2){
			if (hero.belongings.weapon() != null) hero.belongings.weapon().identify();
		}

		if (talent == PROTECTIVE_SHADOWS && hero.invisible > 0){
			Buff.affect(hero, Talent.ProtectiveShadowsTracker.class);
		}

		if (talent == LIGHT_CLOAK && hero.heroClass.base() == HeroClass.ROGUE){
			for (Item item : Dungeon.hero.belongings.backpack){
				if (item instanceof CloakOfShadows){
					if (hero.buff(LostInventory.class) == null || item.keptThoughLostInvent) {
						((CloakOfShadows) item).activate(Dungeon.hero);
					}
				}
			}
		}

		if (talent == HEIGHTENED_SENSES || talent == FARSIGHT){
			Dungeon.observe();
		}

		if (talent == SECONDARY_CHARGE || talent == TWIN_UPGRADES || talent == DESPERATE_POWER){
			Item.updateQuickslot();
		}

		if (talent == UNENCUMBERED_SPIRIT && hero.pointsInTalent(talent) == 3){
			Item toGive = new ClothArmor().identify();
			if (!toGive.collect()){
				Dungeon.level.drop(toGive, hero.pos).sprite.drop();
			}
			toGive = new Gloves().identify();
			if (!toGive.collect()){
				Dungeon.level.drop(toGive, hero.pos).sprite.drop();
			}
		}
	}

	public static class CachedRationsDropped extends CounterBuff{{revivePersists = true;}};
	public static class NatureBerriesAvailable extends CounterBuff{{revivePersists = true;}}; //for pre-1.3.0 saves
	public static class NatureBerriesDropped extends CounterBuff{{revivePersists = true;}};

	public static void onFoodEaten( Hero hero, float foodVal, Item foodSource ){
		com.qsr.customspd.james.ClassTalents.onFood(hero);
		com.qsr.customspd.james.DruidTalents.onFood(hero); //Druida: Chá de Ervas
		com.qsr.customspd.james.Alchemist.onFood(hero); //Alquimista: Refeição de Ervas
		//Clérigo (Shattered 3.0)
		if (hero.hasTalent(SATIATED_SPELLS)){
			if (hero.heroClass == HeroClass.CLERIC) {
				Buff.affect(hero, SatiatedSpellsTracker.class);
			} else {
				int amount = 1 + 2*hero.pointsInTalent(SATIATED_SPELLS);
				com.qsr.customspd.actors.buffs.Barrier b = Buff.affect(hero, com.qsr.customspd.actors.buffs.Barrier.class);
				if (b.shielding() <= amount){
					b.setShield(amount);
				}
			}
		}
		if (hero.hasTalent(ENLIGHTENING_MEAL)){
			if (hero.heroClass == HeroClass.CLERIC) {
				com.qsr.customspd.items.artifacts.HolyTome tome = hero.belongings.getItem(com.qsr.customspd.items.artifacts.HolyTome.class);
				if (tome != null) {
					tome.directCharge( (1+hero.pointsInTalent(ENLIGHTENING_MEAL))/3f );
					com.qsr.customspd.items.scrolls.ScrollOfRecharging.charge(hero);
				}
			} else {
				Buff.affect(hero, com.qsr.customspd.actors.buffs.Recharging.class, 1 + hero.pointsInTalent(ENLIGHTENING_MEAL));
				Buff.affect(hero, com.qsr.customspd.actors.buffs.ArtifactRecharge.class).prolong(1 + hero.pointsInTalent(ENLIGHTENING_MEAL));
			}
		}
		if (hero.hasTalent(ELEMENTAL_FEAST)){
			Buff.affect(hero, com.qsr.customspd.james.Fists.Feast.class);
		}
		if (hero.hasTalent(HEARTY_MEAL)){
			//3/5 HP healed, when hero is below 25% health
			if (hero.HP <= hero.HT/4) {
				hero.HP = Math.min(hero.HP + 1 + 2 * hero.pointsInTalent(HEARTY_MEAL), hero.HT);
				hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1+hero.pointsInTalent(HEARTY_MEAL));
			//2/3 HP healed, when hero is below 50% health
			} else if (hero.HP <= hero.HT/2){
				hero.HP = Math.min(hero.HP + 1 + hero.pointsInTalent(HEARTY_MEAL), hero.HT);
				hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), hero.pointsInTalent(HEARTY_MEAL));
			}
		}
		if (hero.hasTalent(IRON_STOMACH)){
			if (hero.cooldown() > 0) {
				Buff.affect(hero, WarriorFoodImmunity.class, hero.cooldown());
			}
		}
		if (hero.hasTalent(EMPOWERING_MEAL)){
			//2/3 bonus wand damage for next 3 zaps
			Buff.affect( hero, WandEmpower.class).set(1 + hero.pointsInTalent(EMPOWERING_MEAL), 3);
			ScrollOfRecharging.charge( hero );
		}
		if (hero.hasTalent(ENERGIZING_MEAL)){
			//5/8 turns of recharging
			Buff.prolong( hero, Recharging.class, 2 + 3*(hero.pointsInTalent(ENERGIZING_MEAL)) );
			ScrollOfRecharging.charge( hero );
			SpellSprite.show(hero, GeneralAsset.CHARGE);
		}
		if (hero.hasTalent(MYSTICAL_MEAL)){
			//3/5 turns of recharging
			ArtifactRecharge buff = Buff.affect( hero, ArtifactRecharge.class);
			if (buff.left() < 1 + 2*(hero.pointsInTalent(MYSTICAL_MEAL))){
				Buff.affect( hero, ArtifactRecharge.class).set(1 + 2*(hero.pointsInTalent(MYSTICAL_MEAL))).ignoreHornOfPlenty = foodSource instanceof HornOfPlenty;
			}
			ScrollOfRecharging.charge( hero );
			SpellSprite.show(hero, GeneralAsset.CHARGE, 0, 1, 1);
		}
		if (hero.hasTalent(INVIGORATING_MEAL)){
			//effectively 1/2 turns of haste
			Buff.prolong( hero, Haste.class, 0.67f+hero.pointsInTalent(INVIGORATING_MEAL));
		}
		if (hero.hasTalent(STRENGTHENING_MEAL)){
			//3 bonus physical damage for next 2/3 attacks
			Buff.affect( hero, PhysicalEmpower.class).set(3, 1 + hero.pointsInTalent(STRENGTHENING_MEAL));
		}
		if (hero.hasTalent(FOCUSED_MEAL)){
			if (hero.heroClass.base() == HeroClass.DUELIST){
				//1/1.5 charge for the duelist
				Buff.affect( hero, MeleeWeapon.Charger.class ).gainCharge(0.5f*(hero.pointsInTalent(FOCUSED_MEAL)+1));
			} else {
				// lvl/3 / lvl/2 bonus dmg on next hit for other classes
				Buff.affect( hero, PhysicalEmpower.class).set(Math.round(hero.lvl / (4f - hero.pointsInTalent(FOCUSED_MEAL))), 1);
			}
		}
	}

	public static class WarriorFoodImmunity extends FlavourBuff{
		{ actPriority = HERO_PRIO+1; }
	}

	public static float itemIDSpeedFactor( Hero hero, Item item ){
		// 1.75x/2.5x speed with Huntress talent
		float factor = 1f + 0.75f*hero.pointsInTalent(SURVIVALISTS_INTUITION);

		// Affected by both Warrior(1.75x/2.5x) and Duelist(2.5x/inst.) talents
		if (item instanceof MeleeWeapon){
			factor *= 1f + 1.5f*hero.pointsInTalent(ADVENTURERS_INTUITION); //instant at +2 (see onItemEquipped)
			factor *= 1f + 0.75f*hero.pointsInTalent(VETERANS_INTUITION);
		}
		// Affected by both Warrior(2.5x/inst.) and Duelist(1.75x/2.5x) talents
		if (item instanceof Armor){
			factor *= 1f + 0.75f*hero.pointsInTalent(ADVENTURERS_INTUITION);
			factor *= 1f + hero.pointsInTalent(VETERANS_INTUITION); //instant at +2 (see onItemEquipped)
		}
		// 3x/instant for Mage (see Wand.wandUsed())
		if (item instanceof Wand){
			factor *= 1f + 2.0f*hero.pointsInTalent(SCHOLARS_INTUITION);
		}
		// 2x/instant for Rogue (see onItemEqupped), also id's type on equip/on pickup
		if (item instanceof Ring){
			factor *= 1f + hero.pointsInTalent(THIEFS_INTUITION);
		}
		return factor;
	}

	//a cura já dá o efeito maior destes talentos: onPotionUsed não repete
	private static boolean healingUsed = false;

	public static void onHealingPotionUsed( Hero hero ){
		healingUsed = true;
		if (hero.hasTalent(RESTORED_WILLPOWER)){
			if (hero.heroClass.base() == HeroClass.WARRIOR) {
				BrokenSeal.WarriorShield shield = hero.buff(BrokenSeal.WarriorShield.class);
				if (shield != null) {
					int shieldToGive = Math.round(shield.maxShield() * 0.33f * (1 + hero.pointsInTalent(RESTORED_WILLPOWER)));
					shield.supercharge(shieldToGive);
				}
				potionShield(hero, 1f);
			} else {
				int shieldToGive = Math.round( hero.HT * (0.025f * (1+hero.pointsInTalent(RESTORED_WILLPOWER))));
				Buff.affect(hero, Barrier.class).setShield(shieldToGive);
			}
		}
		if (hero.hasTalent(RESTORED_NATURE)){
			//5/8 cells, 2/3 turns
			growGrass(hero, hero.pos, hero.pointsInTalent(RESTORED_NATURE) == 1 ? 5 : 8, 1f + hero.pointsInTalent(RESTORED_NATURE));
		}
		if (hero.hasTalent(RESTORED_AGILITY)){
			potionAgility(hero, 1f);
		}
	}

	/** qualquer poção bebida ou jogada (Shattered 2.5); factor 2 nas raras: Força, Experiência e as feitas delas */
	public static void onPotionUsed( Hero hero, int cell, float factor ){
		boolean heal = healingUsed;
		healingUsed = false;
		if (hero == null || heal) return;
		if (hero.hasTalent(RESTORED_WILLPOWER)) potionShield(hero, factor);
		if (hero.hasTalent(RESTORED_NATURE)){
			//4/6 cells, 1/2 turns
			int points = hero.pointsInTalent(RESTORED_NATURE);
			growGrass(hero, cell, (int)(factor * (2 + 2*points)), factor * points);
		}
		if (hero.hasTalent(RESTORED_AGILITY)) potionAgility(hero, factor);
	}

	// 6.5/10% of max HP
	private static void potionShield( Hero hero, float factor ){
		int shield = Math.round( factor * hero.HT * (0.03f + 0.035f*hero.pointsInTalent(RESTORED_WILLPOWER)));
		Buff.affect(hero, Barrier.class).setShield(shield);
	}

	private static void potionAgility( Hero hero, float factor ){
		//bebendo, o turno já foi gasto; jogando, ele só é gasto depois daqui
		Buff.prolong(hero, RestoredAgilityTracker.class, Math.max(1f, hero.cooldown()) + factor - 1f);
		Buff.prolong(hero, PotionAccuracyTracker.class, 5f).uses = Math.round(factor);
	}

	private static void growGrass( Hero hero, int center, int amount, float roots ){
		ArrayList<Integer> grassCells = new ArrayList<>();
		for (int i : center == hero.pos ? PathFinder.NEIGHBOURS8 : PathFinder.NEIGHBOURS9){
			if (Dungeon.level.insideMap(center+i)) grassCells.add(center+i);
		}
		Random.shuffle(grassCells);
		for (int cell : grassCells){
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY){
				Buff.affect(ch, Roots.class, roots);
			}
			if (Dungeon.level.map[cell] == Terrain.EMPTY ||
					Dungeon.level.map[cell] == Terrain.EMBERS ||
					Dungeon.level.map[cell] == Terrain.EMPTY_DECO){
				Level.set(cell, Terrain.GRASS);
				GameScene.updateMap(cell);
			}
			CellEmitter.get(cell).burst(LeafParticle.LEVEL_SPECIFIC, 4);
		}
		while (grassCells.size() > amount) grassCells.remove(0);
		for (int cell : grassCells){
			int t = Dungeon.level.map[cell];
			if ((t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS
					|| t == Terrain.GRASS || t == Terrain.FURROWED_GRASS)
					&& Dungeon.level.plants.get(cell) == null){
				Level.set(cell, Terrain.HIGH_GRASS);
				GameScene.updateMap(cell);
			}
		}
		Dungeon.observe();
	}

	/** qualquer pergaminho lido ou feitiço usado (Shattered 2.5); factor 2 em Melhoria, Transmutação e os feitos deles */
	public static void onMagicUsed( Hero hero, float factor ){
		if (hero == null) return;
		if (hero.hasTalent(ENERGIZING_UPGRADE)){
			// 2/3 zaps with +2 levels
			Buff.affect(hero, com.qsr.customspd.actors.buffs.ScrollEmpower.class).inscribe((int)(factor * (1 + hero.pointsInTalent(ENERGIZING_UPGRADE))));
		}
		if (hero.hasTalent(MYSTICAL_UPGRADE)){
			// 3/5 turns
			Buff.affect(hero, com.qsr.customspd.actors.buffs.Invisibility.class, factor * (1 + 2*hero.pointsInTalent(MYSTICAL_UPGRADE)));
			Sample.INSTANCE.play( com.qsr.customspd.Assets.Sounds.MELD );
		}
	}

	public static void onUpgradeScrollUsed( Hero hero ){
		if (hero.hasTalent(ENERGIZING_UPGRADE)){
			if (hero.heroClass.base() == HeroClass.MAGE) {
				MagesStaff staff = hero.belongings.getItem(MagesStaff.class);
				if (staff != null) {
					staff.gainCharge(2 + 2 * hero.pointsInTalent(ENERGIZING_UPGRADE), true);
					ScrollOfRecharging.charge(Dungeon.hero);
					SpellSprite.show(hero, GeneralAsset.CHARGE);
				}
			} else {
				Buff.affect(hero, Recharging.class, 4 + 8 * hero.pointsInTalent(ENERGIZING_UPGRADE));
			}
		}
		if (hero.hasTalent(MYSTICAL_UPGRADE)){
			if (hero.heroClass.base() == HeroClass.ROGUE) {
				CloakOfShadows cloak = hero.belongings.getItem(CloakOfShadows.class);
				if (cloak != null) {
					cloak.overCharge(1 + hero.pointsInTalent(MYSTICAL_UPGRADE));
					ScrollOfRecharging.charge(Dungeon.hero);
					SpellSprite.show(hero, GeneralAsset.CHARGE, 0, 1, 1);
				}
			} else {
				Buff.affect(hero, ArtifactRecharge.class).set( 2 + 4*hero.pointsInTalent(MYSTICAL_UPGRADE) ).ignoreHornOfPlenty = false;
				ScrollOfRecharging.charge(Dungeon.hero);
				SpellSprite.show(hero, GeneralAsset.CHARGE, 0, 1, 1);
			}
		}
	}

	public static void onArtifactUsed( Hero hero ){
		if (hero.hasTalent(ENHANCED_RINGS)){
			Buff.prolong(hero, EnhancedRings.class, 3f*hero.pointsInTalent(ENHANCED_RINGS));
		}

		if (hero.heroClass != HeroClass.CLERIC && hero.hasTalent(DIVINE_SENSE)){
			Buff.prolong(hero, com.qsr.customspd.actors.hero.spells.DivineSense.DivineSenseTracker.class, hero.cooldown()+1);
		}

		// 10/20/30%
		if (hero.heroClass != HeroClass.CLERIC && hero.hasTalent(CLEANSE)
				&& Random.Int(10) < hero.pointsInTalent(CLEANSE)){
			for (Buff b : hero.buffs()) {
				if (b.type == Buff.buffType.NEGATIVE && !(b instanceof com.qsr.customspd.actors.buffs.LostInventory)) {
					b.detach();
				}
			}
		}
	}

	//Clérigo: o feitiço Inscrição Lembrada repete o último pergaminho ou runa usado
	public static void onScrollUsed( Hero hero, Class<? extends Item> cls ){
		if (hero.hasTalent(RECALL_INSCRIPTION) && com.qsr.customspd.items.scrolls.Scroll.class.isAssignableFrom(cls)
				&& cls != com.qsr.customspd.items.scrolls.ScrollOfUpgrade.class){
			if (hero.heroClass == HeroClass.CLERIC){
				Buff.prolong(hero, com.qsr.customspd.actors.hero.spells.RecallInscription.UsedItemTracker.class, hero.pointsInTalent(RECALL_INSCRIPTION) == 2 ? 300 : 10).item = cls;
			} else if (Random.Int(20) < 1 + hero.pointsInTalent(RECALL_INSCRIPTION)){
				com.watabou.utils.Reflection.newInstance(cls).collect();
				com.qsr.customspd.utils.GLog.p(Messages.get(Talent.class, RECALL_INSCRIPTION.name() + ".refunded"));
			}
		}
	}

	public static void onRunestoneUsed( Hero hero, Class<? extends Item> cls ){
		if (hero.hasTalent(RECALL_INSCRIPTION) && com.qsr.customspd.items.stones.Runestone.class.isAssignableFrom(cls)){
			if (hero.heroClass == HeroClass.CLERIC){
				Buff.prolong(hero, com.qsr.customspd.actors.hero.spells.RecallInscription.UsedItemTracker.class, hero.pointsInTalent(RECALL_INSCRIPTION) == 2 ? 300 : 10).item = cls;
			} else if (Random.Int(20) < 1 + hero.pointsInTalent(RECALL_INSCRIPTION)){
				com.watabou.utils.Reflection.newInstance(cls).collect();
				com.qsr.customspd.utils.GLog.p(Messages.get(Talent.class, RECALL_INSCRIPTION.name() + ".refunded"));
			}
		}
	}

	public static void onItemEquipped( Hero hero, Item item ){
		if (hero.pointsInTalent(VETERANS_INTUITION) == 2 && item instanceof Armor){
			item.identify();
		}
		if (hero.hasTalent(THIEFS_INTUITION) && item instanceof Ring){
			if (hero.pointsInTalent(THIEFS_INTUITION) == 2){
				item.identify();
			} else {
				((Ring) item).setKnown();
			}
		}
		if (hero.pointsInTalent(ADVENTURERS_INTUITION) == 2 && item instanceof Weapon){
			item.identify();
		}
	}

	public static void onItemCollected( Hero hero, Item item ){
		if (hero.pointsInTalent(THIEFS_INTUITION) == 2){
			if (item instanceof Ring) ((Ring) item).setKnown();
		}
	}

	//note that IDing can happen in alchemy scene, so be careful with VFX here
	public static void onItemIdentified( Hero hero, Item item ){
		if (hero.hasTalent(TEST_SUBJECT)){
			//heal for 2/3 HP
			hero.HP = Math.min(hero.HP + 1 + hero.pointsInTalent(TEST_SUBJECT), hero.HT);
			if (hero.sprite != null) {
				Emitter e = hero.sprite.emitter();
				if (e != null) e.burst(Speck.factory(Speck.HEALING), hero.pointsInTalent(TEST_SUBJECT));
			}
		}
		if (hero.hasTalent(TESTED_HYPOTHESIS)){
			//2/3 turns of wand recharging
			Buff.affect(hero, Recharging.class, 1f + hero.pointsInTalent(TESTED_HYPOTHESIS));
			ScrollOfRecharging.charge(hero);
		}
	}

	public static int onAttackProc( Hero hero, Char enemy, int dmg ){
		if (hero.hasTalent(Talent.SUCKER_PUNCH)
				&& enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)
				&& enemy.buff(SuckerPunchTracker.class) == null){
			dmg += Random.IntRange(hero.pointsInTalent(Talent.SUCKER_PUNCH) , 2);
			Buff.affect(enemy, SuckerPunchTracker.class);
		}

		if (hero.hasTalent(Talent.FOLLOWUP_STRIKE) && enemy.alignment == Char.Alignment.ENEMY) {
			if (hero.belongings.attackingWeapon() instanceof MissileWeapon) {
				Buff.prolong(hero, FollowupStrikeTracker.class, 5f).object = enemy.id();
			} else if (hero.buff(FollowupStrikeTracker.class) != null
					&& hero.buff(FollowupStrikeTracker.class).object == enemy.id()){
				dmg += 1 + hero.pointsInTalent(FOLLOWUP_STRIKE);
				hero.buff(FollowupStrikeTracker.class).detach();
			}
		}

		if (hero.buff(Talent.SpiritBladesTracker.class) != null
				&& Random.Int(10) < 3*hero.pointsInTalent(Talent.SPIRIT_BLADES)){
			SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
			if (bow != null) dmg = bow.proc( hero, enemy, dmg );
			hero.buff(Talent.SpiritBladesTracker.class).detach();
		}

		if (hero.hasTalent(PATIENT_STRIKE)){
			if (hero.buff(PatientStrikeTracker.class) != null
					&& !(hero.belongings.attackingWeapon() instanceof MissileWeapon)){
				hero.buff(PatientStrikeTracker.class).detach();
				dmg += Random.IntRange(hero.pointsInTalent(Talent.PATIENT_STRIKE), 2);
			}
		}

		if (hero.hasTalent(DEADLY_FOLLOWUP) && enemy.alignment == Char.Alignment.ENEMY) {
			if (hero.belongings.attackingWeapon() instanceof MissileWeapon) {
				if (!(hero.belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow)) {
					Buff.prolong(hero, DeadlyFollowupTracker.class, 5f).object = enemy.id();
				}
			} else if (hero.buff(DeadlyFollowupTracker.class) != null
					&& hero.buff(DeadlyFollowupTracker.class).object == enemy.id()){
				dmg = Math.round(dmg * (1.0f + .1f*hero.pointsInTalent(DEADLY_FOLLOWUP)));
			}
		}

		return dmg;
	}

	public static class SuckerPunchTracker extends Buff{};
	public static class FollowupStrikeTracker extends FlavourBuff{
		public int object;
		{ type = Buff.buffType.POSITIVE; }
		public Pair<Asset, Asset> icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0f, 0.75f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		private static final String OBJECT    = "object";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(OBJECT, object);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			object = bundle.getInt(OBJECT);
		}
	};

	public static final int MAX_TALENT_TIERS = 6;

	public static void initClassTalents( Hero hero ){
		initClassTalents( hero.heroClass, hero.talents, hero.metamorphedTalents );
	}

	public static void initClassTalents( HeroClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents){
		initClassTalents( cls, talents, new LinkedHashMap<>());
	}

	public static void initClassTalents( HeroClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents, LinkedHashMap<Talent, Talent> replacements ){
		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		//os poderes da classe vêm primeiro em cada faixa
		for (int i = 0; i < MAX_TALENT_TIERS; i++){
			for (Talent talent : com.qsr.customspd.james.Fists.powerTalents(cls, i + 1)){
				talents.get(i).put(talent, 0);
			}
		}

		ArrayList<Talent> tierTalents = new ArrayList<>();

		Talent[] own = com.qsr.customspd.james.ClassTalents.of(cls);

		//o Clérigo usa os talentos do Shattered
		boolean cleric = cls == HeroClass.CLERIC;

		//tier 1
		if (cleric) Collections.addAll(tierTalents, SATIATED_SPELLS, HOLY_INTUITION, SEARING_LIGHT, SHIELD_OF_LIGHT);
		else if (own != null) for (int i = 0; i < 4; i++) tierTalents.add(own[i]);
		else switch (cls.base()){
			case WARRIOR: default:
				Collections.addAll(tierTalents, HEARTY_MEAL, VETERANS_INTUITION, TEST_SUBJECT, IRON_WILL);
				break;
			case MAGE:
				Collections.addAll(tierTalents, EMPOWERING_MEAL, SCHOLARS_INTUITION, TESTED_HYPOTHESIS, BACKUP_BARRIER);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, CACHED_RATIONS, THIEFS_INTUITION, SUCKER_PUNCH, PROTECTIVE_SHADOWS);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, NATURES_BOUNTY, SURVIVALISTS_INTUITION, FOLLOWUP_STRIKE, NATURES_AID);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, STRENGTHENING_MEAL, ADVENTURERS_INTUITION, PATIENT_STRIKE, AGGRESSIVE_BARRIER);
				break;
		}
		for (Talent talent : tierTalents){
			if (replacements.containsKey(talent)){
				talent = replacements.get(talent);
			}
			talents.get(0).put(talent, 0);
		}
		tierTalents.clear();

		//tier 2
		if (cleric) Collections.addAll(tierTalents, ENLIGHTENING_MEAL, RECALL_INSCRIPTION, SUNRAY, DIVINE_SENSE, BLESS);
		else if (own != null) for (int i = 4; i < own.length; i++) tierTalents.add(own[i]);
		else switch (cls.base()){
			case WARRIOR: default:
				Collections.addAll(tierTalents, IRON_STOMACH, RESTORED_WILLPOWER, RUNIC_TRANSFERENCE, LETHAL_MOMENTUM, IMPROVISED_PROJECTILES);
				break;
			case MAGE:
				Collections.addAll(tierTalents, ENERGIZING_MEAL, ENERGIZING_UPGRADE, WAND_PRESERVATION, ARCANE_VISION, SHIELD_BATTERY);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, MYSTICAL_MEAL, MYSTICAL_UPGRADE, WIDE_SEARCH, SILENT_STEPS, ROGUES_FORESIGHT);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, INVIGORATING_MEAL, RESTORED_NATURE, REJUVENATING_STEPS, HEIGHTENED_SENSES, DURABLE_PROJECTILES);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, FOCUSED_MEAL, RESTORED_AGILITY, WEAPON_RECHARGING, LETHAL_HASTE, SWIFT_EQUIP);
				break;
		}
		for (Talent talent : tierTalents){
			if (replacements.containsKey(talent)){
				talent = replacements.get(talent);
			}
			talents.get(1).put(talent, 0);
		}
		tierTalents.clear();

		//tier 3: os personagens novos ficam só com o poder e os 3 da subclasse
		boolean ownPowers = com.qsr.customspd.james.Fists.powersOf(cls) != null;
		if (cleric) Collections.addAll(tierTalents, CLEANSE, LIGHT_READING);
		else if (cls == HeroClass.ALCHEMIST) tierTalents.add(AL_BIG_ALEMBIC);
		else if (ownPowers) { /* nada */ }
		else switch (cls.base()){
			case WARRIOR: default:
				Collections.addAll(tierTalents, HOLD_FAST, STRONGMAN);
				break;
			case MAGE:
				Collections.addAll(tierTalents, EMPOWERING_SCROLLS, DESPERATE_POWER, ALLY_WARP);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, ENHANCED_RINGS, LIGHT_CLOAK);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, POINT_BLANK, SEER_SHOT);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, PRECISE_ASSAULT, DEADLY_FOLLOWUP);
				break;
		}
		for (Talent talent : tierTalents){
			if (replacements.containsKey(talent)){
				talent = replacements.get(talent);
			}
			talents.get(2).put(talent, 0);
		}
		tierTalents.clear();

		//Arqueiro: os poderes saíram da árvore (vêm do arco); as vagas viram talentos de arqueiro
		//Lutador: o Último Assalto sai da faixa 2 (cheia) e vai para a 3
		if (cls == HeroClass.FIGHTER){
			talents.get(2).put(FT_LAST_ROUND, 0);
		}
		//Espectral e Invocador: o quinto talento da faixa 2 também não cabia nela e nunca aparecia
		if (cls == HeroClass.SPECTRAL){
			talents.get(2).put(SP_VENGEFUL, 0);
		}
		if (cls == HeroClass.SUMMONER){
			talents.get(2).put(SU_MASTERY, 0);
		}
		//Druida: o Jardim Vivo vale para as duas subclasses
		if (cls == HeroClass.DRUID){
			talents.get(2).put(DR_LIVING_GARDEN, 0);
		}
		if (cls == HeroClass.ARCHER){
			talents.get(2).put(AR_RECOIL, 0);
			talents.get(3).put(AR_LAST_ARROW, 0);
		}
		//fases próprias (James 29/12): a faixa 4 deles é a da fase
		for (Talent talent : com.qsr.customspd.james.TrialTalents.of(cls)){
			talents.get(3).put(talent, 0);
		}

		//faixa 5, Lendária: três iguais para todos e o próprio de quem tem (ExclusiveTalents)
		for (Talent talent : new Talent[]{LG_FORCE, LG_LIFE, LG_CHARGE, com.qsr.customspd.james.ExclusiveTalents.legendary(cls)}){
			talents.get(4).put(talent, 0);
		}
		//faixa 6, Mítica: o mesmo
		for (Talent talent : new Talent[]{MT_SKIN, MT_CRIT, MT_THIRST, com.qsr.customspd.james.ExclusiveTalents.mythic(cls)}){
			talents.get(5).put(talent, 0);
		}
		if (ownPowers) for (int i : new int[]{0, 1, 4, 5}) limitTier(talents.get(i));
	}

	/** personagens novos: no máximo 4 talentos por faixa, o poder primeiro */
	public static final int TIER_LIMIT = 4;

	private static boolean hasPower(LinkedHashMap<Talent, Integer> tier){
		for (Talent t : tier.keySet()) if (t.power >= 0) return true;
		return false;
	}

	private static void limitTier(LinkedHashMap<Talent, Integer> tier){
		java.util.Iterator<Talent> it = tier.keySet().iterator();
		int kept = 0;
		while (it.hasNext()){
			it.next();
			if (++kept > TIER_LIMIT) it.remove();
		}
	}

	public static void initSubclassTalents( Hero hero ){
		initSubclassTalents( hero.subClass, hero.talents );
	}

	public static void initSubclassTalents( HeroSubClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents ){
		if (cls == HeroSubClass.NONE) return;

		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		ArrayList<Talent> tierTalents = new ArrayList<>();

		//tier 3
		switch (cls){
			case PUGILIST:
				Collections.addAll(tierTalents, SC_PUGILIST_1, SC_PUGILIST_2, SC_PUGILIST_3);
				break;
			case MARTIAL:
				Collections.addAll(tierTalents, SC_MARTIAL_1, SC_MARTIAL_2, SC_MARTIAL_3);
				break;
			case FLAMELORD:
				Collections.addAll(tierTalents, SC_FLAMELORD_1, SC_FLAMELORD_2, SC_FLAMELORD_3);
				for (Talent t : com.qsr.customspd.james.DruidTalents.META4) talents.get(3).put(t, 0);
				break;
			case FROSTLORD:
				Collections.addAll(tierTalents, SC_FROSTLORD_1, SC_FROSTLORD_2, SC_FROSTLORD_3);
				for (Talent t : com.qsr.customspd.james.DruidTalents.ELEMENTAL4) talents.get(3).put(t, 0);
				break;
			case REAPER:
				Collections.addAll(tierTalents, SC_REAPER_1, SC_REAPER_2, SC_REAPER_3);
				break;
			case VEILWALKER:
				Collections.addAll(tierTalents, SC_VEILWALKER_1, SC_VEILWALKER_2, SC_VEILWALKER_3);
				break;
			case MARKSMAN:
				Collections.addAll(tierTalents, SC_MARKSMAN_1, SC_MARKSMAN_2, SC_MARKSMAN_3);
				break;
			case HUNTER:
				Collections.addAll(tierTalents, SC_HUNTER_1, SC_HUNTER_2, SC_HUNTER_3);
				break;
			case DOPPELGANGER:
				Collections.addAll(tierTalents, SC_DOPPELGANGER_1, SC_DOPPELGANGER_2, SC_DOPPELGANGER_3);
				break;
			case NECROMANCER:
				Collections.addAll(tierTalents, SC_NECROMANCER_1, SC_NECROMANCER_2, SC_NECROMANCER_3);
				break;
			case BERSERKER: default:
				Collections.addAll(tierTalents, ENDLESS_RAGE, DEATHLESS_FURY, ENRAGED_CATALYST);
				break;
			case ELIXIRIST:
				Collections.addAll(tierTalents, AL_DOUBLE_SIP, AL_GOOD_DRAUGHT, AL_LIVING_ELEMENT);
				break;
			case MIXER:
				Collections.addAll(tierTalents, AL_UNSTABLE, AL_REINFORCED, AL_NO_WASTE);
				break;
			case PRIEST:
				Collections.addAll(tierTalents, HOLY_LANCE, HALLOWED_GROUND, MNEMONIC_PRAYER);
				break;
			case PALADIN:
				Collections.addAll(tierTalents, LAY_ON_HANDS, AURA_OF_PROTECTION, WALL_OF_LIGHT);
				break;
			case GLADIATOR:
				Collections.addAll(tierTalents, CLEAVE, LETHAL_DEFENSE, ENHANCED_COMBO);
				break;
			case BATTLEMAGE:
				Collections.addAll(tierTalents, EMPOWERED_STRIKE, MYSTICAL_CHARGE, EXCESS_CHARGE);
				break;
			case WARLOCK:
				Collections.addAll(tierTalents, SOUL_EATER, SOUL_SIPHON, NECROMANCERS_MINIONS);
				break;
			case ASSASSIN:
				Collections.addAll(tierTalents, ENHANCED_LETHALITY, ASSASSINS_REACH, BOUNTY_HUNTER);
				break;
			case FREERUNNER:
				Collections.addAll(tierTalents, EVASIVE_ARMOR, PROJECTILE_MOMENTUM, SPEEDY_STEALTH);
				break;
			case SNIPER:
				Collections.addAll(tierTalents, FARSIGHT, SHARED_ENCHANTMENT, SHARED_UPGRADES);
				break;
			case WARDEN:
				Collections.addAll(tierTalents, DURABLE_TIPS, BARKSKIN, SHIELDING_DEW);
				break;
			case CHAMPION:
				Collections.addAll(tierTalents, SECONDARY_CHARGE, TWIN_UPGRADES, COMBINED_LETHALITY);
				break;
			case MONK:
				Collections.addAll(tierTalents, UNENCUMBERED_SPIRIT, MONASTIC_VIGOR, COMBINED_ENERGY);
				break;
		}
		for (Talent talent : tierTalents){
			talents.get(2).put(talent, 0);
		}
		tierTalents.clear();

	}

	public static void initArmorTalents( Hero hero ){
		//com fase própria, a coroa dá a armadura e o poder, sem talentos (James 28/12)
		if (com.qsr.customspd.james.Trials.of(hero.heroClass) != null) return;
		initArmorTalents( hero.armorAbility, hero.talents);
	}

	public static void initArmorTalents(ArmorAbility abil, ArrayList<LinkedHashMap<Talent, Integer>> talents ){
		if (abil == null) return;

		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		//com poder na faixa 4 não cabe a Energia Heroica: fica o poder e os 3 da habilidade
		boolean power = hasPower(talents.get(3)) || talents.get(3).containsKey(AR_LAST_ARROW);
		for (Talent t : abil.talents()){
			if (power && t == HEROIC_ENERGY) continue;
			talents.get(3).put(t, 0);
		}
	}

	public static class SatiatedSpellsTracker extends Buff{
		@Override
		public kotlin.Pair<com.qsr.customspd.assets.Asset, com.qsr.customspd.assets.Asset> icon() {
			return com.qsr.customspd.ui.BuffIndicator.HOLY_SIGHT;
		}
	}

	private static final String TALENT_TIER = "talents_tier_";

	public static void storeTalentsInBundle( Bundle bundle, Hero hero ){
		for (int i = 0; i < MAX_TALENT_TIERS; i++){
			LinkedHashMap<Talent, Integer> tier = hero.talents.get(i);
			Bundle tierBundle = new Bundle();

			for (Talent talent : tier.keySet()){
				if (tier.get(talent) > 0){
					tierBundle.put(talent.name(), tier.get(talent));
				}
				if (tierBundle.contains(talent.name())){
					tier.put(talent, Math.min(tierBundle.getInt(talent.name()), talent.maxPoints()));
				}
			}
			bundle.put(TALENT_TIER+(i+1), tierBundle);
		}

		Bundle replacementsBundle = new Bundle();
		for (Talent t : hero.metamorphedTalents.keySet()){
			replacementsBundle.put(t.name(), hero.metamorphedTalents.get(t));
		}
		bundle.put("replacements", replacementsBundle);
	}

	private static final HashMap<String, String> renamedTalents = new HashMap<>();
	static{
		//v2.0.0
		renamedTalents.put("ARMSMASTERS_INTUITION",     "VETERANS_INTUITION");
		//v2.0.0 BETA
		renamedTalents.put("LIGHTLY_ARMED",             "UNENCUMBERED_SPIRIT");
		//v2.1.0
		renamedTalents.put("LIGHTWEIGHT_CHARGE",             "PRECISE_ASSAULT");
	}

	public static void restoreTalentsFromBundle( Bundle bundle, Hero hero ){
		if (bundle.contains("replacements")){
			Bundle replacements = bundle.getBundle("replacements");
			for (String key : replacements.getKeys()){
				String value = replacements.getString(key);
				if (renamedTalents.containsKey(key)) key = renamedTalents.get(key);
				if (renamedTalents.containsKey(value)) value = renamedTalents.get(value);
				hero.metamorphedTalents.put(Talent.valueOf(key), Talent.valueOf(value));
			}
		}

		if (hero.heroClass != null)     initClassTalents(hero);
		if (hero.subClass != null)      initSubclassTalents(hero);
		if (hero.armorAbility != null)  initArmorTalents(hero);

		for (int i = 0; i < MAX_TALENT_TIERS; i++){
			LinkedHashMap<Talent, Integer> tier = hero.talents.get(i);
			Bundle tierBundle = bundle.contains(TALENT_TIER+(i+1)) ? bundle.getBundle(TALENT_TIER+(i+1)) : null;

			if (tierBundle != null){
				for (String tName : tierBundle.getKeys()){
					int points = tierBundle.getInt(tName);
					if (renamedTalents.containsKey(tName)) tName = renamedTalents.get(tName);
					try {
						Talent talent = Talent.valueOf(tName);
						if (tier.containsKey(talent)) {
							tier.put(talent, Math.min(points, talent.maxPoints()));
						}
					} catch (Exception e){
						ShatteredPixelDungeon.reportException(e);
					}
				}
			}
		}
	}

}
