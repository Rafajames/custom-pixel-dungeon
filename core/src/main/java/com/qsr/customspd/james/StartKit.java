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
		boolean fighter = Cheats.fighter() && Dungeon.hero.heroClass == HeroClass.DUELIST;
		if (fighter) {
			//sem arma: o Lutador usa os punhos
			if (Dungeon.hero.belongings.weapon != null) {
				Dungeon.quickslot.clearItem(Dungeon.hero.belongings.weapon);
				Dungeon.hero.belongings.weapon = null;
			}
			Fists fists = new Fists();
			fists.collect();
			Dungeon.quickslot.setSlot(0, fists);
		}
		if (!Cheats.startKit()) return;
		Dungeon.gold += 1000;

		Weapon[] weapons = {new Weapons.ThunderBlade(), new Weapons.VampireScythe(),
				new Weapons.SeismicHammer(), new Weapons.IceKatana()};
		Weapon.Enchantment[] enchants = {new Enchants.Venomous(), new Enchants.Vorpal(),
				new Enchants.Eldritch(), new Enchants.Crystal()};
		for (int i = 0; i < weapons.length && !fighter; i++){
			weapons[i].enchant(enchants[i]);
			weapons[i].collect();
		}

		for (Item item : new Item[]{new Grimoire(), new Arrows.Explosive(), new Arrows.Piercing(),
				new Arrows.Triple(), new Arrows.Homing()}){
			item.collect();
		}

		new PotionOfHealing().identify().quantity(5).collect();
		new ScrollOfUpgrade().identify().quantity(3).collect();
	}
}
