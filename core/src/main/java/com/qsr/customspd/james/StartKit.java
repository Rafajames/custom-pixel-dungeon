package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.QuickSlot;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.potions.PotionOfStrength;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.items.weapon.Weapon;

/** Itens do começo de cada jogo novo. */
public class StartKit {

	public static void give(){
		HeroClass cls = Dungeon.hero.heroClass;

		//a runa é de todos; o livro só de quem tem poderes próprios
		new TeleportRune().collect();
		if (Fists.powersOf(cls) != null) new Fists().collect();

		//SÓ NO APK DE TESTE (sai antes de ir para o main): varinha do vento +3 e cajado do vento +6
		{
			WindWand w = new WindWand();
			w.level(3);
			w.identify();
			w.collect();
			com.qsr.customspd.items.weapon.melee.MagesStaff staff =
					new com.qsr.customspd.items.weapon.melee.MagesStaff(new WindWand());
			staff.level(6);
			staff.updateWand(false);
			staff.identify();
			staff.collect();
		}

		if (Cheats.startKit()) {
			Dungeon.gold += 1000;
			if (Cheats.fullKit()) everything(cls);
			else themedWeapon(cls);
			//a armadura exige força 18; as 8 poções levam de 10 até lá
			new AncestralArmor().collect();
			new PotionOfStrength().identify().quantity(8).collect();
			new PotionOfHealing().identify().quantity(3).collect();
			new ScrollOfUpgrade().identify().quantity(3).collect();
		}

		//atalhos nas vagas livres
		for (Class<? extends Item> type : java.util.Arrays.<Class<? extends Item>>asList(TeleportRune.class, Fists.class,
				Arrows.Explosive.class, Arrows.Piercing.class, Arrows.Triple.class, Arrows.Homing.class)){
			Item item = Dungeon.hero.belongings.getItem(type);
			if (item == null || Dungeon.quickslot.contains(item)) continue;
			for (int slot = 0; slot < QuickSlot.SIZE; slot++){
				if (Dungeon.quickslot.getItem(slot) == null){
					Dungeon.quickslot.setSlot(slot, item);
					break;
				}
			}
		}
	}

	/** uma arma nova que combina com a classe; Lutador, Espadachim e Clérigo já têm a sua */
	private static void themedWeapon(HeroClass cls){
		Weapon weapon;
		Weapon.Enchantment enchant;
		switch (cls){
			case WARRIOR: case ELEMENTAL:
				weapon = new Weapons.SeismicHammer(); enchant = new Enchants.Crystal(); break;
			case MAGE: case ARCHER:
				weapon = new Weapons.ThunderBlade(); enchant = new Enchants.Eldritch(); break;
			case ROGUE: case SUMMONER:
				weapon = new Weapons.VampireScythe(); enchant = new Enchants.Venomous(); break;
			case HUNTRESS: case DUELIST:
				weapon = new Weapons.IceKatana(); enchant = new Enchants.Vorpal(); break;
			default:
				return;
		}
		weapon.enchant(enchant);
		weapon.collect();
	}

	private static void everything(HeroClass cls){
		Weapon[] weapons = {new Weapons.ThunderBlade(), new Weapons.VampireScythe(),
				new Weapons.SeismicHammer(), new Weapons.IceKatana()};
		Weapon.Enchantment[] enchants = {new Enchants.Venomous(), new Enchants.Vorpal(),
				new Enchants.Eldritch(), new Enchants.Crystal()};
		for (int i = 0; i < weapons.length; i++){
			weapons[i].enchant(enchants[i]);
			weapons[i].collect();
		}
		//o Arqueiro Arcano já começa com as flechas
		if (cls != HeroClass.ARCHER) {
			for (Item item : new Item[]{new Arrows.Explosive(), new Arrows.Piercing(),
					new Arrows.Triple(), new Arrows.Homing()}){
				item.collect();
			}
		}
	}
}
