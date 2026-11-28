package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.items.weapon.Weapon;

/** Itens e ouro do começo de cada jogo novo. */
public class StartKit {

	public static void give(){
		HeroClass cls = Dungeon.hero.heroClass;
		boolean noWeapons = cls == HeroClass.FIGHTER;
		if (!Cheats.startKit()) return;
		Dungeon.gold += 1000;

		Weapon[] weapons = {new Weapons.ThunderBlade(), new Weapons.VampireScythe(),
				new Weapons.SeismicHammer(), new Weapons.IceKatana()};
		Weapon.Enchantment[] enchants = {new Enchants.Venomous(), new Enchants.Vorpal(),
				new Enchants.Eldritch(), new Enchants.Crystal()};
		for (int i = 0; i < weapons.length && !noWeapons; i++){
			weapons[i].enchant(enchants[i]);
			weapons[i].collect();
		}

		//o Arqueiro Arcano já começa com as flechas e o grimório
		if (cls != HeroClass.ARCHER) {
			for (Item item : new Item[]{new Grimoire(), new Arrows.Explosive(), new Arrows.Piercing(),
					new Arrows.Triple(), new Arrows.Homing()}){
				item.collect();
			}
		}

		new PotionOfHealing().identify().quantity(5).collect();
		new ScrollOfUpgrade().identify().quantity(3).collect();
	}
}
