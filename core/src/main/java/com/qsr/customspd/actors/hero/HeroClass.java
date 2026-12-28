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

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Badges;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.SPDSettings;
import com.qsr.customspd.actors.hero.abilities.ArmorAbility;
import com.qsr.customspd.actors.hero.abilities.duelist.Challenge;
import com.qsr.customspd.actors.hero.abilities.duelist.ElementalStrike;
import com.qsr.customspd.actors.hero.abilities.duelist.Feint;
import com.qsr.customspd.actors.hero.abilities.huntress.NaturesPower;
import com.qsr.customspd.actors.hero.abilities.huntress.SpectralBlades;
import com.qsr.customspd.actors.hero.abilities.huntress.SpiritHawk;
import com.qsr.customspd.actors.hero.abilities.mage.ElementalBlast;
import com.qsr.customspd.actors.hero.abilities.mage.WarpBeacon;
import com.qsr.customspd.actors.hero.abilities.mage.WildMagic;
import com.qsr.customspd.actors.hero.abilities.rogue.DeathMark;
import com.qsr.customspd.actors.hero.abilities.rogue.ShadowClone;
import com.qsr.customspd.actors.hero.abilities.rogue.SmokeBomb;
import com.qsr.customspd.actors.hero.abilities.warrior.Endure;
import com.qsr.customspd.actors.hero.abilities.warrior.HeroicLeap;
import com.qsr.customspd.actors.hero.abilities.warrior.Shockwave;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.BrokenSeal;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.KindofMisc;
import com.qsr.customspd.items.Waterskin;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.artifacts.Artifact;
import com.qsr.customspd.items.bags.MagicalHolster;
import com.qsr.customspd.items.bags.PotionBandolier;
import com.qsr.customspd.items.bags.ScrollHolder;
import com.qsr.customspd.items.bags.VelvetPouch;
import com.qsr.customspd.items.keys.Key;
import com.qsr.customspd.items.rings.Ring;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.missiles.darts.TippedDart;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.modding.HeroConfig;
import com.qsr.customspd.modding.ItemDescription;
import com.qsr.customspd.modding.JsonConfigRetriever;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Reflection;

public enum HeroClass {

	WARRIOR( HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR ),
	MAGE( HeroSubClass.BATTLEMAGE, HeroSubClass.WARLOCK ),
	ROGUE( HeroSubClass.ASSASSIN, HeroSubClass.FREERUNNER ),
	HUNTRESS( HeroSubClass.SNIPER, HeroSubClass.WARDEN ),
	DUELIST( HeroSubClass.CHAMPION, HeroSubClass.MONK ),
	//personagens novos: herdam talentos, visual e regras de uma classe base
	FIGHTER( HeroSubClass.PUGILIST, HeroSubClass.MARTIAL ),
	ARCHER( HeroSubClass.MARKSMAN, HeroSubClass.HUNTER ),
	SPECTRAL( HeroSubClass.REAPER, HeroSubClass.VEILWALKER ),
	SUMMONER( HeroSubClass.NECROMANCER, HeroSubClass.DOPPELGANGER ),
	DRUID( HeroSubClass.FLAMELORD, HeroSubClass.FROSTLORD ),
	CLERIC( HeroSubClass.PRIEST, HeroSubClass.PALADIN ),
	//as poções são a arma dele (James, 27/12)
	ALCHEMIST( HeroSubClass.ELIXIRIST, HeroSubClass.MIXER );

	public HeroClass base(){
		switch (this) {
			case FIGHTER: case DRUID: case CLERIC: return WARRIOR;
			case ARCHER: return HUNTRESS;
			case SPECTRAL: return DUELIST;
			case SUMMONER: case ALCHEMIST: return MAGE;
			default: return this;
		}
	}

	public boolean isNew(){
		return base() != this;
	}

	private String[] texts(){
		switch (this) {
			case FIGHTER: return new String[]{Tr.t("fighter"),
					Tr.t("Fights bare-handed, with strikes that are powers."), Tr.t("The Fighter starts with the _Champion's Sash_, which opens the powers menu: Fire Fist, Flurry, Tornado Kick, Counterattack, Throw and Supreme Aura.\n\nThe Fighter also starts with _combat gloves_, _three throwing stones_, cloth armor with the _Broken Seal_, a waterskin and a velvet pouch.\n\nThe Fighter automatically identifies:\n_-_ Scrolls of Identify\n_-_ Potions of Healing\n_-_ Scrolls of Rage")};
			case ARCHER: return new String[]{Tr.t("crossbowman"),
					Tr.t("A mechanical dwarven crossbow that evolves with each tier and unlocks powers that spend bolts."), Tr.t("The Crossbowman starts with a _unique dwarven crossbow_, whose regular shots never run out, and the _Bolt Quiver_ with _10 bolts_: it opens the powers menu, and each power spends a bolt. They walk through high grass _without trampling it_.\n\nThe Crossbowman also starts with a _hunting dagger_, cloth armor, a waterskin and a velvet pouch.\n\nThe Crossbowman automatically identifies:\n_-_ Scrolls of Identify\n_-_ Potions of Mind Vision\n_-_ Scrolls of Lullaby")};
			case SPECTRAL: return new String[]{Tr.t("spectral blade"),
					Tr.t("Ice katana, shadow steps and ranged slashes."), Tr.t("The Spectral Blade starts with the _Spectral Mask_, which opens the powers menu: Shadow Step, Emerald Blade, Touch of the Beyond and Spectral Double. Like the Duelist, the Spectral Blade can also use the _special ability_ of ordinary melee weapons.\n\nThe Spectral Blade also starts with an _ice katana_, _two throwing spikes_, cloth armor, a waterskin and a velvet pouch.\n\nThe Spectral Blade automatically identifies:\n_-_ Scrolls of Identify\n_-_ Potions of Strength\n_-_ Scrolls of Mirror Image")};
			case SUMMONER: return new String[]{Tr.t("summoner"),
					Tr.t("Fights with allies of their own summoning."), Tr.t("The Summoner starts with the _Bell of Pacts_, which opens the powers menu: Summon Ally, Shockwave and Blood Pact. The Necromancer subclass raises the dead and the Doppelganger multiplies.\n\nThe Summoner also starts with a _mage's staff_ holding a _wand of magic missile_, cloth armor, a waterskin and a velvet pouch.\n\nThe Summoner automatically identifies:\n_-_ Scrolls of Identify\n_-_ Potions of Liquid Flame\n_-_ Scrolls of Upgrade")};
			case DRUID: return new String[]{Tr.t("druid"),
					Tr.t("Shoots pebbles, seeds and runestones with the slingshot; the effect triggers right where they land."), Tr.t("The Druid starts with a _unique slingshot_: tap it to choose a pebble, a seed or a runestone. The pebbles never run out. She _sees through high grass_, and roots and plants never hold or blind her.\n\nThe Druid also starts with a _small sickle_, _three seeds_ (firebloom, icecap and sungrass), _three throwing stones_, cloth armor, a waterskin and a velvet pouch.\n\nThe Druid automatically identifies:\n_-_ Scrolls of Identify\n_-_ Potions of Healing\n_-_ Scrolls of Rage")};
			case ALCHEMIST: return new String[]{Tr.t("alchemist"),
					Tr.t("Potions are his weapon: he drinks them to grow stronger or throws them to attack."), Tr.t("The Alchemist starts with the _pocket alembic_, which brews potions anywhere with the essence of slain enemies. Two equal seeds also become a potion. He uses _few weapons_: his regular attack is a _surprise flask_ that never runs out, with a random effect on each throw.\n\nThe Alchemist also starts with a _dagger_, two ready flasks (fire and frost), three seeds, cloth armor, a waterskin and a velvet pouch.\n\nThe Alchemist automatically identifies:\n_-_ Scrolls of Identify\n_-_ Potions of Healing\n_-_ Potions of Liquid Flame\n_-_ Potions of Frost")};
			case CLERIC: return new String[]{Tr.t("cleric"),
					Tr.t("A servant of the light who casts spells with the Holy Tome, as in Shattered."), Tr.t("The Cleric starts with a _unique Holy Tome_, which casts the spells.\n\nThe Cleric also starts with a _cudgel_, cloth armor, a waterskin and a velvet pouch.\n\nThe Cleric automatically identifies:\n_-_ Scrolls of Identify\n_-_ Potions of Purity\n_-_ Scrolls of Remove Curse")};
			default: return null;
		}
	}

	//monta o personagem a partir da classe base
	private void setUpNew( Hero hero ){
		if (this == CLERIC) {
			//como no Shattered: sem as pedras do Guerreiro, e conhece outra poção e outro pergaminho
			new com.qsr.customspd.items.potions.PotionOfPurity().identify();
			new com.qsr.customspd.items.scrolls.ScrollOfRemoveCurse().identify();
		} else if (this != ALCHEMIST) {
			String base = base().name().toLowerCase(java.util.Locale.ENGLISH);
			setUp(JsonConfigRetriever.INSTANCE.retrieveHeroConfig(base), hero);
		}
		if (this == FIGHTER || this == SPECTRAL) {
			if (hero.belongings.weapon != null) {
				Dungeon.quickslot.clearItem(hero.belongings.weapon);
				hero.belongings.weapon = null;
			}
		}
		if (this == SPECTRAL) {
			com.qsr.customspd.james.Weapons.IceKatana katana = new com.qsr.customspd.james.Weapons.IceKatana();
			hero.belongings.weapon = katana;
			katana.activate(hero);
		}
		if (this == FIGHTER) equipWeapon(hero, new com.qsr.customspd.james.Weapons.CombatGloves());
		if (this == ARCHER) {
			equipWeapon(hero, new com.qsr.customspd.james.Weapons.HunterDagger());
		}
		if (this == ALCHEMIST) Dungeon.quickslot.setSlot(curQuickslot++, com.qsr.customspd.james.Alchemist.setUp(hero));
		if (this == DRUID) Dungeon.quickslot.setSlot(curQuickslot++, com.qsr.customspd.james.Druid.setUp(hero));

		com.qsr.customspd.items.artifacts.Artifact treasure = null;
		switch (this) {
			case FIGHTER:     treasure = new com.qsr.customspd.james.Treasure.ChampionBelt(); break;
			case ARCHER:      treasure = new com.qsr.customspd.james.Treasure.Quiver(); break;
			case SPECTRAL:    treasure = new com.qsr.customspd.james.Treasure.SpectralMask(); break;
			case SUMMONER:    treasure = new com.qsr.customspd.james.Treasure.PactBell(); break;
			case CLERIC:      treasure = new com.qsr.customspd.items.artifacts.HolyTome(); break;
			default: break;
		}
		if (treasure != null) {
			treasure.identify();
			hero.belongings.artifact = treasure;
			treasure.activate(hero);
			Dungeon.quickslot.setSlot(curQuickslot++, treasure);
		}
		//munição dos poderes do arco: começa com 10 flechas na aljava
		if (treasure instanceof com.qsr.customspd.james.Treasure.Quiver) ((com.qsr.customspd.james.Treasure.Quiver) treasure).arrows = 10;
		if (this == CLERIC) {
			//maça no lugar da espada e armadura sem o selo do Guerreiro
			if (hero.belongings.weapon != null) Dungeon.quickslot.clearItem(hero.belongings.weapon);
			com.qsr.customspd.james.Weapons.Cudgel cudgel = new com.qsr.customspd.james.Weapons.Cudgel();
			hero.belongings.weapon = cudgel;
			cudgel.activate(hero);
			if (hero.belongings.armor != null) Dungeon.quickslot.clearItem(hero.belongings.armor);
			hero.belongings.armor = new com.qsr.customspd.items.armor.ClothArmor();
			hero.belongings.armor.identify();
		}
	}

	private static void equipWeapon(Hero hero, com.qsr.customspd.items.weapon.melee.MeleeWeapon weapon) {
		if (hero.belongings.weapon != null) Dungeon.quickslot.clearItem(hero.belongings.weapon);
		hero.belongings.weapon = weapon;
		weapon.activate(hero);
	}

	private HeroSubClass[] subClasses;

	HeroClass( HeroSubClass...subClasses ) {
		this.subClasses = subClasses;
	}

	private static int curQuickslot;

	public void initHero( Hero hero ) {

		hero.heroClass = this;
		Talent.initClassTalents(hero);

		HeroConfig any = JsonConfigRetriever.INSTANCE.retrieveHeroConfig("any");

		curQuickslot = 0;
		setUp(any, hero);

		if (isNew()) {
			setUpNew(hero);
			return;
		}

		switch (this) {
			case WARRIOR:
				setUp(JsonConfigRetriever.INSTANCE.retrieveHeroConfig("warrior"), hero);
				break;

			case MAGE:
				setUp(JsonConfigRetriever.INSTANCE.retrieveHeroConfig("mage"), hero);
				break;

			case ROGUE:
				setUp(JsonConfigRetriever.INSTANCE.retrieveHeroConfig("rogue"), hero);
				break;

			case HUNTRESS:
				setUp(JsonConfigRetriever.INSTANCE.retrieveHeroConfig("huntress"), hero);
				break;

			case DUELIST:
				setUp(JsonConfigRetriever.INSTANCE.retrieveHeroConfig("duelist"), hero);
				break;
		}

	}

	public Badges.Badge masteryBadge() {
		switch (base()) {
			case WARRIOR:
				return Badges.Badge.MASTERY_WARRIOR;
			case MAGE:
				return Badges.Badge.MASTERY_MAGE;
			case ROGUE:
				return Badges.Badge.MASTERY_ROGUE;
			case HUNTRESS:
				return Badges.Badge.MASTERY_HUNTRESS;
			case DUELIST:
				return Badges.Badge.MASTERY_DUELIST;
		}
		return null;
	}

	private static void setUp(HeroConfig config, Hero hero) {
		if (config.getArmor() != null) {
			Armor armor = (Armor) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items." + config.getArmor().getType()));
			if (config.getArmor().getSeal()) armor.affixSeal(new BrokenSeal());
			armor.level(config.getArmor().getLevel());
			if (config.getArmor().getIdentified()) armor.identify();
			if (config.getArmor().getCursed()) armor.cursed = true;
			if (config.getArmor().getEnchantment() != null) {
				armor.inscribe((Armor.Glyph) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items.armor." + config.getArmor().getEnchantment())));
			}
			hero.belongings.armor = armor;
			if (config.getArmor().getQuickslot()) Dungeon.quickslot.setSlot(curQuickslot++, armor);
		}

		if (config.getWeapon() != null) {
			MeleeWeapon weapon = (MeleeWeapon) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items." + config.getWeapon().getType()));
			if (config.getWeapon().getCoreWand() != null && weapon instanceof MagesStaff) weapon = new MagesStaff((Wand) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items." + config.getWeapon().getCoreWand())));
			weapon.level(config.getWeapon().getLevel());
			if (config.getWeapon().getIdentified()) weapon.identify();
			if (config.getWeapon().getCursed()) weapon.cursed = true;
			if (config.getWeapon().getEnchantment() != null) {
				weapon.enchant((Weapon.Enchantment) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items.weapon." + config.getWeapon().getEnchantment())));
			}
			hero.belongings.weapon = weapon;
			hero.belongings.weapon.activate(hero);
			if (config.getWeapon().getQuickslot()) Dungeon.quickslot.setSlot(curQuickslot++, weapon);
		}

		if (config.getArtifact() != null) {
			Artifact artifact = (Artifact) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items." + config.getArtifact().getType()));
			artifact.level(config.getArtifact().getLevel());
			if (config.getArtifact().getIdentified()) artifact.identify();
			if (config.getArtifact().getCursed()) artifact.cursed = true;
			hero.belongings.artifact = artifact;
			hero.belongings.artifact.activate(hero);
			if (config.getArtifact().getQuickslot()) Dungeon.quickslot.setSlot(curQuickslot++, artifact);
		}

		if (config.getMisc() != null) {
			KindofMisc misc = (KindofMisc) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items." + config.getMisc().getType()));
			misc.level(config.getMisc().getLevel());
			if (config.getMisc().getIdentified()) misc.identify();
			if (config.getMisc().getCursed()) misc.cursed = true;
			hero.belongings.misc = misc;
			hero.belongings.misc.activate(hero);
			if (config.getMisc().getQuickslot()) Dungeon.quickslot.setSlot(curQuickslot++, misc);
		}

		if (config.getRing() != null) {
			Ring ring = (Ring) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items." + config.getRing().getType()));
			ring.level(config.getRing().getLevel());
			if (config.getRing().getIdentified()) ring.identify();
			if (config.getRing().getCursed()) ring.cursed = true;
			hero.belongings.ring = ring;
			if (config.getRing().getQuickslot()) Dungeon.quickslot.setSlot(curQuickslot++, ring);
		}

		for (ItemDescription itemDesc : config.getItems()) {
			Item item;
			if (itemDesc.getType().equals("weapon.missiles.darts.TippedDart")) {
				item = TippedDart.randomTipped(1);
			} else {
				item = (Item) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items." + itemDesc.getType()));
			}
			if (itemDesc.getSeal() && item instanceof Armor) ((Armor)item).affixSeal(new BrokenSeal());
			if (itemDesc.getCoreWand() != null && item instanceof MagesStaff) item = new MagesStaff((Wand) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items." + itemDesc.getCoreWand())));
			item.quantity(itemDesc.getQuantity());
			item.level(itemDesc.getLevel());
			if (itemDesc.getIdentified()) item.identify();
			if (itemDesc.getCursed()) item.cursed = true;
			if (itemDesc.getEnchantment() != null) {
				if (item instanceof Armor) {
					if (itemDesc.getEnchantment().equals("none")) {
						((Armor) item).inscribe(null);
					} else {
						((Armor) item).inscribe((Armor.Glyph) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items.armor." + itemDesc.getEnchantment())));
					}
				} else if (item instanceof Weapon) {
					if (itemDesc.getEnchantment().equals("none")) {
						((Weapon) item).enchant(null);
					} else {
						((Weapon) item).enchant((Weapon.Enchantment) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items.weapon." + itemDesc.getEnchantment())));
					}
				}
			}
			if (item instanceof Key) {
				if (itemDesc.getLevelName() == null) {
					((Key) item).levelName = Dungeon.levelName;
				} else {
					((Key) item).levelName = itemDesc.getLevelName();
				}
			}
			item.collect();
			if (item instanceof VelvetPouch) Dungeon.LimitedDrops.VELVET_POUCH.drop();
			else if (item instanceof PotionBandolier) Dungeon.LimitedDrops.POTION_BANDOLIER.drop();
			else if (item instanceof ScrollHolder) Dungeon.LimitedDrops.SCROLL_HOLDER.drop();
			else if (item instanceof MagicalHolster) Dungeon.LimitedDrops.MAGICAL_HOLSTER.drop();
			if (itemDesc.getQuickslot()) Dungeon.quickslot.setSlot(curQuickslot++, item);
			else if (SPDSettings.quickslotWaterskin() && item instanceof Waterskin) {
				Dungeon.quickslot.setSlot(curQuickslot++, item);
			}
		}

		for (String itemType : config.getIdentified()) {
			((Item) Reflection.newInstance(Reflection.forName("com.qsr.customspd.items." + itemType))).identify();
		}
	}

	public String title() {
		return isNew() ? texts()[0] : Messages.get(HeroClass.class, name());
	}

	/** nome que cabe embaixo do boneco na escolha de personagem */
	public String shortTitle() {
		switch (this) {
			case ARCHER: return Tr.t("Crossbow##short name");
			case SPECTRAL: return Tr.t("Spectral##short name");
			default: return Messages.titleCase(title());
		}
	}

	public String desc(){
		return ownDesc() + com.qsr.customspd.james.ClassEdge.about(this)
				+ com.qsr.customspd.james.ClassSpecial.sheet(this) + com.qsr.customspd.james.ClassEdge.aboutTaken(this) + com.qsr.customspd.james.Snare.about(this);
	}

	/** só a apresentação do personagem, sem as linhas de bônus, especial e golpe que prende (WndHeroInfo põe um ícone em cada uma) */
	public String ownDesc(){
		return isNew() ? texts()[1] + "\n\n" + texts()[2] : Messages.get(HeroClass.class, name()+"_desc");
	}

	public String shortDesc(){
		return isNew() ? texts()[1] : Messages.get(HeroClass.class, name()+"_desc_short");
	}

	public HeroSubClass[] subClasses() {
		return subClasses;
	}

	public ArmorAbility[] armorAbilities(){
		switch (this) {
			case FIGHTER: return new ArmorAbility[]{new com.qsr.customspd.james.Powers.QuakeStomp(), new com.qsr.customspd.james.Powers.Meteor(), new com.qsr.customspd.james.Powers.Adrenaline()};
			//Druida: a faixa 4 é passiva e vem do Bosque Escondido (James 22/12), sem habilidade de coroa
			case DRUID: return new ArmorAbility[0];
			case SPECTRAL: return new ArmorAbility[]{new com.qsr.customspd.james.Powers.Blades(), new com.qsr.customspd.james.Powers.Execution(), new com.qsr.customspd.james.Powers.Veil()};
			case ALCHEMIST: return new ArmorAbility[]{new com.qsr.customspd.james.Powers.Cauldron(), new com.qsr.customspd.james.Powers.FlaskRain(), new com.qsr.customspd.james.Powers.Distillation()};
			case ARCHER: return new ArmorAbility[]{new com.qsr.customspd.james.Powers.Rain(), new com.qsr.customspd.james.Powers.Piercer(), new com.qsr.customspd.james.Powers.Thorns()};
			case SUMMONER:
				//o Necromante traz as habilidades que tinha como personagem
				if (Dungeon.hero != null && Dungeon.hero.heroClass == SUMMONER && Dungeon.hero.subClass == HeroSubClass.NECROMANCER)
					return new ArmorAbility[]{new com.qsr.customspd.james.Powers.Harvest(), new com.qsr.customspd.james.Powers.Undead(), new com.qsr.customspd.james.Powers.Plague()};
				return new ArmorAbility[]{new com.qsr.customspd.james.Powers.Legion(), new com.qsr.customspd.james.Powers.Warcry(), new com.qsr.customspd.james.Powers.Shock()};
			default: break;
		}
		if (this == CLERIC) {
			return new ArmorAbility[]{new com.qsr.customspd.actors.hero.abilities.cleric.AscendedForm(),
					new com.qsr.customspd.actors.hero.abilities.cleric.Trinity(),
					new com.qsr.customspd.actors.hero.abilities.cleric.PowerOfMany()};
		}
		switch (base()) {
			case WARRIOR: default:
				return new ArmorAbility[]{new HeroicLeap(), new Shockwave(), new Endure()};
			case MAGE:
				return new ArmorAbility[]{new ElementalBlast(), new WildMagic(), new WarpBeacon()};
			case ROGUE:
				return new ArmorAbility[]{new SmokeBomb(), new DeathMark(), new ShadowClone()};
			case HUNTRESS:
				return new ArmorAbility[]{new SpectralBlades(), new NaturesPower(), new SpiritHawk()};
			case DUELIST:
				return new ArmorAbility[]{new Challenge(), new ElementalStrike(), new Feint()};
		}
	}

	public String spritesheet() {
		//personagens novos têm desenho próprio (tools/make_sprites.py)
		if (this == DRUID && Dungeon.hero != null && Dungeon.hero.heroClass == DRUID) {
			int el = com.qsr.customspd.james.ElementalForm.current(Dungeon.hero);
			if (el >= 0 && com.qsr.customspd.james.HeroArt.is(this)) return com.qsr.customspd.james.HeroArt.sheet(this, com.qsr.customspd.james.ElementalForm.NAMES[el]);
			if (el >= 0) return "sprites/chars/james_druid_" + com.qsr.customspd.james.ElementalForm.NAMES[el] + ".png";
		}
		if (com.qsr.customspd.james.HeroArt.is(this)) return com.qsr.customspd.james.HeroArt.sheet(this, null);
		if (isNew()) return "sprites/chars/james_" + name().toLowerCase(java.util.Locale.ENGLISH) + ".png";
		switch (base()) {
			case WARRIOR: default:
				return Asset.getAssetFilePath(GeneralAsset.WARRIOR);
			case MAGE:
				return Asset.getAssetFilePath(GeneralAsset.MAGE);
			case ROGUE:
				return Asset.getAssetFilePath(GeneralAsset.ROGUE);
			case HUNTRESS:
				return Asset.getAssetFilePath(GeneralAsset.HUNTRESS);
			case DUELIST:
				return Asset.getAssetFilePath(GeneralAsset.DUELIST);
		}
	}

	public GeneralAsset asset() {
		switch (base()) {
			case WARRIOR: default:
				return GeneralAsset.WARRIOR;
			case MAGE:
				return GeneralAsset.MAGE;
			case ROGUE:
				return GeneralAsset.ROGUE;
			case HUNTRESS:
				return GeneralAsset.HUNTRESS;
			case DUELIST:
				return GeneralAsset.DUELIST;
		}
	}

	public String splashArt(){
		if (isNew()) {
			String own = "splashes/james_" + name().toLowerCase(java.util.Locale.ENGLISH) + ".jpg";
			if (com.badlogic.gdx.Gdx.files.internal(own).exists()) return own;
			//sem a arte própria, usa a da classe base: arquivo faltando fecharia o jogo
		}
		switch (base()) {
			case WARRIOR: default:
				return Asset.getAssetFilePath(GeneralAsset.WARRIOR_SPLASH);
			case MAGE:
				return Asset.getAssetFilePath(GeneralAsset.MAGE_SPLASH);
			case ROGUE:
				return Asset.getAssetFilePath(GeneralAsset.ROGUE_SPLASH);
			case HUNTRESS:
				return Asset.getAssetFilePath(GeneralAsset.HUNTRESS_SPLASH);
			case DUELIST:
				return Asset.getAssetFilePath(GeneralAsset.DUELIST_SPLASH);
		}
	}
	
	public boolean isUnlocked(){
		//always unlock on debug builds
		if (DeviceCompat.isDebug()) return true;
		// actually... always unlock!
		return true;

//		switch (this){
//			case WARRIOR: default:
//				return true;
//			case MAGE:
//				return Badges.isUnlocked(Badges.Badge.UNLOCK_MAGE);
//			case ROGUE:
//				return Badges.isUnlocked(Badges.Badge.UNLOCK_ROGUE);
//			case HUNTRESS:
//				return Badges.isUnlocked(Badges.Badge.UNLOCK_HUNTRESS);
//			case DUELIST:
//				return Badges.isUnlocked(Badges.Badge.UNLOCK_DUELIST);
//		}
	}
	
	public String unlockMsg() {
		return shortDesc() + "\n\n" + Messages.get(HeroClass.class, name()+"_unlock");
	}

}
