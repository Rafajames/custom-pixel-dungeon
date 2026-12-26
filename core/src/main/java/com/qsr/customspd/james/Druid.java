package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.ClothArmor;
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

	/**
	 * Amiga do mato (James 26/12): vale para a Druida em qualquer forma. Ela enxerga através do mato alto, e raiz
	 * ou planta nenhuma prende, cega ou aleija ela, venha da varinha dela, da poça ou de um inimigo.
	 * Teia, armadilha e gelo continuam prendendo. Fogo, gelo e veneno das sementes são do talento Amiga das Plantas.
	 */
	public static boolean plantFriend(Char ch) {
		return ch instanceof Hero && is((Hero) ch);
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

	/** o que o estilingue da Druida atira além da pedrinha */
	public static boolean isAmmo(Item item) {
		return item instanceof Plant.Seed
				|| (item instanceof Runestone && !(item instanceof InventoryStone));
	}

	/** semente na barra (James 22/12): para a Druida com estilingue, o toque atira a semente pelo estilingue */
	public static boolean slingSeed(Item item) {
		Hero hero = Dungeon.hero;
		return item instanceof Plant.Seed && is(hero) && hero.belongings.getItem(Slingshot.class) != null;
	}

	/** atira esta munição pelo estilingue: pede o alvo */
	public static void aim(final Hero hero, final Item ammo) {
		if (MetaForm.blocks(hero)) return;
		final Slingshot sling = hero.belongings.getItem(Slingshot.class);
		if (sling == null || !hero.belongings.contains(ammo)) return;
		GameScene.selectCell(new CellSelector.Listener() {
			@Override public void onSelect(Integer target) {
				if (target != null) sling.shootAmmo(hero, ammo, target);
			}
			@Override public String prompt() { return Tr.t("Choose where to shoot"); }
		});
	}

	/** escolheu a subclasse: a Elemental recebe na barra os poderes que o nível dela já liberou (James 23/12) */
	public static void onChoose(Hero hero) {
		if (!is(hero) || hero.subClass != ElementalForm.SUBCLASS) return;
		int[][] tiers = Fists.tiersOf(hero.heroClass);
		if (tiers == null) return;
		for (int t = 1; t <= tiers.length; t++) {
			if (hero.lvl < ArcaneBow.level(t)) continue;
			for (int p : tiers[t - 1]) if (PowerShortcut.find(hero, p) == null) PowerShortcut.add(hero, p);
		}
	}

	/** estilingue (SEMENTE): escolher a semente ou a pedra rúnica e depois o lugar */
	public static void pickAmmo(final Hero hero) {
		if (MetaForm.blocks(hero)) return;
		final Slingshot sling = hero.belongings.getItem(Slingshot.class);
		if (sling == null) {
			GLog.w(Tr.t("You need the slingshot to shoot."));
			return;
		}
		//James 22/12: um menuzinho do próprio estilingue, só com a munição (antes abria a bolsa inteira)
		GameScene.show(new WndSlingshot(sling, hero));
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
