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

package com.qsr.customspd.ui;

import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.abilities.ArmorAbility;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.watabou.noosa.Image;

//icons for hero subclasses and abilities atm, maybe add classes?
public class HeroIcon extends Image {

	//transparent icon
	public static final Asset NONE    = GeneralAsset.BLANK;

	//subclasses
	public static final Asset BERSERKER   = GeneralAsset.HERO_ICON_BERSERKER;
	public static final Asset GLADIATOR   = GeneralAsset.HERO_ICON_GLADIATOR;
	public static final Asset BATTLEMAGE  = GeneralAsset.HERO_ICON_BATTLEMAGE;
	public static final Asset WARLOCK     = GeneralAsset.HERO_ICON_WARLOCK;
	public static final Asset ASSASSIN    = GeneralAsset.HERO_ICON_ASSASSIN;
	public static final Asset FREERUNNER  = GeneralAsset.HERO_ICON_FREERUNNER;
	public static final Asset SNIPER      = GeneralAsset.HERO_ICON_SNIPER;
	public static final Asset WARDEN      = GeneralAsset.HERO_ICON_WARDEN;
	public static final Asset CHAMPION    = GeneralAsset.HERO_ICON_CHAMPION;
	public static final Asset MONK        = GeneralAsset.HERO_ICON_MONK;

	//abilities
	public static final Asset HEROIC_LEAP     = GeneralAsset.HERO_ICON_HEROIC_LEAP;
	public static final Asset SHOCKWAVE       = GeneralAsset.HERO_ICON_SHOCKWAVE;
	public static final Asset ENDURE          = GeneralAsset.HERO_ICON_ENDURE;
	public static final Asset ELEMENTAL_BLAST = GeneralAsset.HERO_ICON_ELEMENTAL_BLAST;
	public static final Asset WILD_MAGIC      = GeneralAsset.HERO_ICON_WILD_MAGIC;
	public static final Asset WARP_BEACON     = GeneralAsset.HERO_ICON_WARP_BEACON;
	public static final Asset SMOKE_BOMB      = GeneralAsset.HERO_ICON_SMOKE_BOMB;
	public static final Asset DEATH_MARK      = GeneralAsset.HERO_ICON_DEATH_MARK;
	public static final Asset SHADOW_CLONE    = GeneralAsset.HERO_ICON_SHADOW_CLONE;
	public static final Asset SPECTRAL_BLADES = GeneralAsset.HERO_ICON_SPECTRAL_BLADES;
	public static final Asset NATURES_POWER   = GeneralAsset.HERO_ICON_NATURES_POWER;
	public static final Asset SPIRIT_HAWK     = GeneralAsset.HERO_ICON_SPIRIT_HAWK;
	public static final Asset CHALLENGE       = GeneralAsset.HERO_ICON_CHALLENGE;
	public static final Asset ELEMENTAL_STRIKE= GeneralAsset.HERO_ICON_ELEMENTAL_STRIKE;
	public static final Asset FEINT           = GeneralAsset.HERO_ICON_FEINT;
	public static final Asset RATMOGRIFY      = GeneralAsset.HERO_ICON_RATMOGRIFY;

	//action indicator visuals
	public static final Asset BERSERK         = GeneralAsset.HERO_ICON_BERSERK;
	public static final Asset COMBO           = GeneralAsset.HERO_ICON_COMBO;
	public static final Asset PREPARATION     = GeneralAsset.HERO_ICON_PREPARATION;
	public static final Asset MOMENTUM        = GeneralAsset.HERO_ICON_MOMENTUM;
	public static final Asset SNIPERS_MARK    = GeneralAsset.HERO_ICON_SNIPERS_MARK;
	public static final Asset WEAPON_SWAP     = GeneralAsset.HERO_ICON_WEAPON_SWAP;
	public static final Asset MONK_ABILITIES  = GeneralAsset.HERO_ICON_MONK_ABILITIES;


	//Clérigo do Shattered (subclasses, habilidades e feitiços)
	public static final Asset PRIEST = GeneralAsset.HERO_ICON_SPD_PRIEST;
	public static final Asset PALADIN = GeneralAsset.HERO_ICON_SPD_PALADIN;
	public static final Asset ASCENDED_FORM = GeneralAsset.HERO_ICON_SPD_ASCENDED_FORM;
	public static final Asset TRINITY = GeneralAsset.HERO_ICON_SPD_TRINITY;
	public static final Asset POWER_OF_MANY = GeneralAsset.HERO_ICON_SPD_POWER_OF_MANY;
	public static final Asset GUIDING_LIGHT = GeneralAsset.HERO_ICON_SPD_GUIDING_LIGHT;
	public static final Asset HOLY_WEAPON = GeneralAsset.HERO_ICON_SPD_HOLY_WEAPON;
	public static final Asset HOLY_WARD = GeneralAsset.HERO_ICON_SPD_HOLY_WARD;
	public static final Asset HOLY_INTUITION = GeneralAsset.HERO_ICON_SPD_HOLY_INTUITION;
	public static final Asset SHIELD_OF_LIGHT = GeneralAsset.HERO_ICON_SPD_SHIELD_OF_LIGHT;
	public static final Asset RECALL_GLYPH = GeneralAsset.HERO_ICON_SPD_RECALL_GLYPH;
	public static final Asset SUNRAY = GeneralAsset.HERO_ICON_SPD_SUNRAY;
	public static final Asset DIVINE_SENSE = GeneralAsset.HERO_ICON_SPD_DIVINE_SENSE;
	public static final Asset BLESS = GeneralAsset.HERO_ICON_SPD_BLESS;
	public static final Asset CLEANSE = GeneralAsset.HERO_ICON_SPD_CLEANSE;
	public static final Asset RADIANCE = GeneralAsset.HERO_ICON_SPD_RADIANCE;
	public static final Asset HOLY_LANCE = GeneralAsset.HERO_ICON_SPD_HOLY_LANCE;
	public static final Asset HALLOWED_GROUND = GeneralAsset.HERO_ICON_SPD_HALLOWED_GROUND;
	public static final Asset MNEMONIC_PRAYER = GeneralAsset.HERO_ICON_SPD_MNEMONIC_PRAYER;
	public static final Asset SMITE = GeneralAsset.HERO_ICON_SPD_SMITE;
	public static final Asset LAY_ON_HANDS = GeneralAsset.HERO_ICON_SPD_LAY_ON_HANDS;
	public static final Asset AURA_OF_PROTECTION = GeneralAsset.HERO_ICON_SPD_AURA_OF_PROTECTION;
	public static final Asset WALL_OF_LIGHT = GeneralAsset.HERO_ICON_SPD_WALL_OF_LIGHT;
	public static final Asset DIVINE_INTERVENTION = GeneralAsset.HERO_ICON_SPD_DIVINE_INTERVENTION;
	public static final Asset JUDGEMENT = GeneralAsset.HERO_ICON_SPD_JUDGEMENT;
	public static final Asset FLASH = GeneralAsset.HERO_ICON_SPD_FLASH;
	public static final Asset BODY_FORM = GeneralAsset.HERO_ICON_SPD_BODY_FORM;
	public static final Asset MIND_FORM = GeneralAsset.HERO_ICON_SPD_MIND_FORM;
	public static final Asset SPIRIT_FORM = GeneralAsset.HERO_ICON_SPD_SPIRIT_FORM;
	public static final Asset BEAMING_RAY = GeneralAsset.HERO_ICON_SPD_BEAMING_RAY;
	public static final Asset LIFE_LINK = GeneralAsset.HERO_ICON_SPD_LIFE_LINK;
	public static final Asset STASIS = GeneralAsset.HERO_ICON_SPD_STASIS;

	private static final java.util.HashMap<Asset, Asset> ACTION = new java.util.HashMap<>();
	static {
		ACTION.put(GUIDING_LIGHT, GeneralAsset.HERO_ICON_SPD_GUIDING_LIGHT_ACTION);
		ACTION.put(HOLY_WEAPON, GeneralAsset.HERO_ICON_SPD_HOLY_WEAPON_ACTION);
		ACTION.put(HOLY_WARD, GeneralAsset.HERO_ICON_SPD_HOLY_WARD_ACTION);
		ACTION.put(HOLY_INTUITION, GeneralAsset.HERO_ICON_SPD_HOLY_INTUITION_ACTION);
		ACTION.put(SHIELD_OF_LIGHT, GeneralAsset.HERO_ICON_SPD_SHIELD_OF_LIGHT_ACTION);
		ACTION.put(RECALL_GLYPH, GeneralAsset.HERO_ICON_SPD_RECALL_GLYPH_ACTION);
		ACTION.put(SUNRAY, GeneralAsset.HERO_ICON_SPD_SUNRAY_ACTION);
		ACTION.put(DIVINE_SENSE, GeneralAsset.HERO_ICON_SPD_DIVINE_SENSE_ACTION);
		ACTION.put(BLESS, GeneralAsset.HERO_ICON_SPD_BLESS_ACTION);
		ACTION.put(CLEANSE, GeneralAsset.HERO_ICON_SPD_CLEANSE_ACTION);
		ACTION.put(RADIANCE, GeneralAsset.HERO_ICON_SPD_RADIANCE_ACTION);
		ACTION.put(HOLY_LANCE, GeneralAsset.HERO_ICON_SPD_HOLY_LANCE_ACTION);
		ACTION.put(HALLOWED_GROUND, GeneralAsset.HERO_ICON_SPD_HALLOWED_GROUND_ACTION);
		ACTION.put(MNEMONIC_PRAYER, GeneralAsset.HERO_ICON_SPD_MNEMONIC_PRAYER_ACTION);
		ACTION.put(SMITE, GeneralAsset.HERO_ICON_SPD_SMITE_ACTION);
		ACTION.put(LAY_ON_HANDS, GeneralAsset.HERO_ICON_SPD_LAY_ON_HANDS_ACTION);
		ACTION.put(AURA_OF_PROTECTION, GeneralAsset.HERO_ICON_SPD_AURA_OF_PROTECTION_ACTION);
		ACTION.put(WALL_OF_LIGHT, GeneralAsset.HERO_ICON_SPD_WALL_OF_LIGHT_ACTION);
		ACTION.put(DIVINE_INTERVENTION, GeneralAsset.HERO_ICON_SPD_DIVINE_INTERVENTION_ACTION);
		ACTION.put(JUDGEMENT, GeneralAsset.HERO_ICON_SPD_JUDGEMENT_ACTION);
		ACTION.put(FLASH, GeneralAsset.HERO_ICON_SPD_FLASH_ACTION);
		ACTION.put(BODY_FORM, GeneralAsset.HERO_ICON_SPD_BODY_FORM_ACTION);
		ACTION.put(MIND_FORM, GeneralAsset.HERO_ICON_SPD_MIND_FORM_ACTION);
		ACTION.put(SPIRIT_FORM, GeneralAsset.HERO_ICON_SPD_SPIRIT_FORM_ACTION);
		ACTION.put(BEAMING_RAY, GeneralAsset.HERO_ICON_SPD_BEAMING_RAY_ACTION);
		ACTION.put(LIFE_LINK, GeneralAsset.HERO_ICON_SPD_LIFE_LINK_ACTION);
		ACTION.put(STASIS, GeneralAsset.HERO_ICON_SPD_STASIS_ACTION);
	}

	/** ícone sem fundo do feitiço, para o botão de ação rápida */
	public static Asset action(Asset spellIcon){
		Asset a = ACTION.get(spellIcon);
		return a != null ? a : spellIcon;
	}

	public HeroIcon(HeroSubClass subCls) {
		super( Asset.getAssetFilePath(subCls.icon()) );
	}

	public HeroIcon(com.qsr.customspd.actors.hero.spells.ClericSpell spell) {
		super( Asset.getAssetFilePath(spell.icon()) );
	}

	public HeroIcon(ArmorAbility ability) {
		super( Asset.getAssetFilePath(ability.icon()) );
	}

	public HeroIcon(ActionIndicator.Action action){
		super( Asset.getAssetFilePath(action.actionIcon()) );
	}
}
