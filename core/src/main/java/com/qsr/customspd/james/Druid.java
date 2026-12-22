package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.ClothArmor;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.bags.VelvetPouch;
import com.qsr.customspd.items.stones.InventoryStone;
import com.qsr.customspd.items.stones.Runestone;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.plants.Icecap;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.plants.Sungrass;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.watabou.utils.Random;

/**
 * Druida (James 20-21/12): personagem das sementes, no lugar do Elemental. Ataca de longe com o
 * estilingue: pedrinhas sem fim, sementes e pedras rúnicas, e o efeito sai na hora onde caem.
 * Arma de reserva: a foice pequena. O mato alto dá mais sementes e algumas pedras rúnicas para ela
 * (as runas caem menos que as sementes).
 */
public final class Druid {

	private Druid() {}

	public static boolean is(Hero hero) {
		return hero != null && hero.heroClass == HeroClass.DRUID;
	}

	/** kit inicial; devolve o estilingue para ir à barra rápida */
	public static Slingshot setUp(Hero hero) {
		if (hero.belongings.weapon != null) Dungeon.quickslot.clearItem(hero.belongings.weapon);
		Weapons.DruidSickle sickle = new Weapons.DruidSickle();
		sickle.identify();
		hero.belongings.weapon = sickle;
		sickle.activate(hero);
		//roupa de pano sem o selo do Guerreiro
		if (hero.belongings.armor != null) Dungeon.quickslot.clearItem(hero.belongings.armor);
		hero.belongings.armor = new ClothArmor();
		hero.belongings.armor.identify();

		//bolsa de sementes normal do jogo, sempre (com ou sem as bolsas do início ligadas)
		if (hero.belongings.getItem(VelvetPouch.class) == null) {
			new VelvetPouch().collect(hero.belongings.backpack);
			Dungeon.LimitedDrops.VELVET_POUCH.drop();
		}

		Slingshot sling = new Slingshot();
		sling.identify();
		sling.collect(hero.belongings.backpack);
		new Firebloom.Seed().collect(hero.belongings.backpack);
		new Icecap.Seed().collect(hero.belongings.backpack);
		new Sungrass.Seed().collect(hero.belongings.backpack);
		return sling;
	}

	/**
	 * Faixa 4 conforme a subclasse (James 22/12): a Elemental fica com as 3 de elemento, a Metamorfa com as 3
	 * dos animais. Fora de uma partida (tela de informação) ou sem subclasse, aparecem as 6.
	 */
	public static com.qsr.customspd.actors.hero.abilities.ArmorAbility[] abilities() {
		com.qsr.customspd.actors.hero.abilities.ArmorAbility[] elemental = {new Powers.Supernova(), new Powers.Zero(), new Powers.Thunder()};
		com.qsr.customspd.actors.hero.abilities.ArmorAbility[] meta = {new Powers.WolfCharge(), new Powers.BearRoar(), new Powers.FalconDive()};
		Hero hero = Dungeon.hero;
		if (is(hero) && hero.subClass == ElementalForm.SUBCLASS) return elemental;
		if (is(hero) && hero.subClass == MetaForm.SUBCLASS) return meta;
		return new com.qsr.customspd.actors.hero.abilities.ArmorAbility[]{elemental[0], elemental[1], elemental[2], meta[0], meta[1], meta[2]};
	}

	/** o que o estilingue da Druida atira além da pedrinha */
	public static boolean isAmmo(Item item) {
		return item instanceof Plant.Seed
				|| (item instanceof Runestone && !(item instanceof InventoryStone));
	}

	/** estilingue (SEMENTE): escolher a semente ou a pedra rúnica e depois o lugar */
	public static void pickAmmo(final Hero hero) {
		if (MetaForm.blocks(hero)) return;
		final Slingshot sling = hero.belongings.getItem(Slingshot.class);
		if (sling == null) {
			GLog.w(Tr.t("You need the slingshot to shoot."));
			return;
		}
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Choose a seed or runestone"); }
			//abre direto na bolsa de sementes: na mochila a bolsa aparece apagada e parecia que o
			//estilingue não deixava escolher nada (James 22/12)
			@Override public Class<? extends Bag> preferredBag() { return VelvetPouch.class; }
			@Override public boolean itemSelectable(Item item) { return isAmmo(item); }
			@Override public void onSelect(final Item item) {
				if (item == null || !isAmmo(item)) return;
				GameScene.selectCell(new CellSelector.Listener() {
					@Override public void onSelect(Integer target) {
						if (target != null) sling.shootAmmo(hero, item, target);
					}
					@Override public String prompt() { return Tr.t("Choose where to shoot"); }
				});
			}
		});
	}

	/**
	 * Mato alto da Druida (James 21/12): o dobro de sementes e, à parte, pedras rúnicas
	 * na metade da chance das sementes. Devolve a chance de semente já dobrada.
	 */
	public static float grass(Level level, int pos, float seedChance) {
		if (!is(Dungeon.hero)) return seedChance;
		if (Random.Float() < seedChance / 2f) {
			level.drop(Generator.randomUsingDefaults(Generator.Category.STONE), pos).sprite.drop();
		}
		return seedChance * 2f;
	}
}
