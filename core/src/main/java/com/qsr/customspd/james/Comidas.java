package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.ArtifactRecharge;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Charm;
import com.qsr.customspd.actors.buffs.Hunger;
import com.qsr.customspd.actors.buffs.Recharging;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.RainbowParticle;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.food.Food;
import com.qsr.customspd.items.potions.PotionOfExperience;
import com.qsr.customspd.items.scrolls.ScrollOfRecharging;
import com.qsr.customspd.sprites.CharSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * Comidas do Shattered que o jogo não tinha. Bolos e torta de abóbora: sempre à venda (loja e mercador), sem texto
 * de festa. Comidas de festa: só nas datas do Shattered (Festas.java), além das comidas normais.
 * Ração de suprimento: cai no chão e também é vendida. Desenhos originais: tools/make_comidas.py.
 */
public class Comidas {

	/** sempre à venda (loja e mercador): os bolos e as tortas */
	public static Item permanentTreat() {
		switch (Random.Int(3)) {
			case 0: return new GreenCake();
			case 1: return new BlueCake();
			default: return new PumpkinPie();
		}
	}

	/** comida da festa de hoje (só nas datas do Shattered), ou null fora delas. Não substitui nenhuma comida do jogo. */
	public static Item holidayTreat() {
		switch (Festas.hoje()) {
			case ANO_NOVO_LUNAR: return new SteamedFish();
			case PRIMEIRO_DE_ABRIL: return new ChocAmulet();
			case PASCOA: return new EasterEgg();
			case ORGULHO: return new RainbowPotion();
			case NATAL: return new CandyCane();
			case ANO_NOVO: return new SparklingPotion();
			default: return null;
		}
	}

	/** põe na lista da loja um bolo ou torta e, se for dia de festa, a comida da festa */
	public static void addTreats(java.util.List<Item> stock) {
		stock.add(permanentTreat());
		Item h = holidayTreat();
		if (h != null) stock.add(h);
	}

	/** base dos bolos, tortas e comidas de festa: sacia por completo, como o pastel */
	public static abstract class Treat extends Food {
		{
			energy = Hunger.STARVING;
			bones = false;
		}
		@Override public int value() { return 20 * quantity; }
		@Override public boolean isIdentified() { return true; }
	}

	public static class SteamedFish extends Treat {
		{
			image = GeneralAsset.JAMES_FOOD_STEAMED_FISH;
			energy = Hunger.HUNGRY; //o resto fica para depois
		}
		@Override public String name() { return Tr.t("steamed fish"); }
		@Override public String desc() { return Tr.t("A whole steamed fish, magically preserved on a bed of greens. It's traditional to save some fish for later at this time of year, so you'll keep some leftovers instead of eating it all at once.\n\nHappy Lunar New Year!"); }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			FishLeftover left = new FishLeftover();
			if (!left.collect()) Dungeon.level.drop(left, hero.pos).sprite.drop();
		}
	}

	public static class FishLeftover extends Food {
		{
			image = GeneralAsset.JAMES_FOOD_FISH_LEFTOVER;
			energy = Hunger.HUNGRY / 2f;
			bones = false;
		}
		@Override public String name() { return Tr.t("leftover fish"); }
		@Override public String desc() { return Tr.t("Some fish left over from your earlier meal. You can eat it at any time to satisfy a bit of hunger."); }
		@Override public int value() { return 10 * quantity; }
		@Override public boolean isIdentified() { return true; }
	}

	/** carga de artefato e de varinha, como o ovo de Páscoa do Shattered */
	static void chargeArtifacts(Hero hero) {
		Buff.affect(hero, ArtifactRecharge.class).prolong(2f);
		ScrollOfRecharging.charge(hero);
	}

	public static class ChocAmulet extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_CHOC_AMULET; }
		@Override public String name() { return Tr.t("chocolate amulet"); }
		@Override public String desc() { return Tr.t("You've finally found it, the magical amulet of... wait a minute, this is just chocolate wrapped in foil made to look like the amulet! It won't grant you unlimited power, but at least it will fill you up and give your artifacts a little charge.\n\nHappy April Fools!"); }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			Sample.INSTANCE.play(Assets.Sounds.MIMIC);
			chargeArtifacts(hero);
		}
	}

	public static class EasterEgg extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_EASTER_EGG; }
		@Override public String name() { return Tr.t("easter egg"); }
		@Override public String desc() { return Tr.t("A rather large chocolate egg, wrapped in colorful yellow foil. There's plenty of chocolate here to fill you up, and the sugar may give your artifacts a little extra charge.\n\nHappy Easter!"); }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			chargeArtifacts(hero);
		}
	}

	public static class RainbowPotion extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_RAINBOW_POTION; }
		@Override public String name() { return Tr.t("rainbow potion"); }
		@Override public String desc() { return Tr.t("This colorful potion is a sort of liquid food. As well as satisfying your hunger, it contains a bit of magic that will calm one adjacent non-boss enemy, making it temporarily hesitant to fight you.\n\nHappy Pride!"); }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			//acalma um inimigo vizinho que não seja chefe
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.adjacent(hero.pos, m.pos)
						&& !Char.hasProp(m, Char.Property.BOSS) && !Char.hasProp(m, Char.Property.MINIBOSS)) {
					Buff.affect(m, Charm.class, 5f).object = hero.id();
					break;
				}
			}
			hero.sprite.emitter().burst(RainbowParticle.BURST, 15);
		}
	}

	/** bolos de aniversário: 10% da experiência do nível (mínimo 2) */
	static void cakeExp(Hero hero) {
		int exp = Math.max(2, hero.maxExp() / 10);
		hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(exp), com.qsr.customspd.effects.FloatingText.EXPERIENCE);
		hero.earnExp(exp, PotionOfExperience.class);
	}

	public static class GreenCake extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_GREEN_CAKE; }
		@Override public String name() { return Tr.t("green cake"); }
		@Override public String desc() { return Tr.t("This big slice of vanilla cake has colorful sprinkles and green frosting. The cake was made to celebrate years of experience, and will grant you a bit of that experience when eaten."); }
		@Override protected void satisfy(Hero hero) { super.satisfy(hero); cakeExp(hero); }
	}

	public static class BlueCake extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_BLUE_CAKE; }
		@Override public String name() { return Tr.t("blue cake"); }
		@Override public String desc() { return Tr.t("This big slice of vanilla cake has colorful sprinkles and blue frosting. The cake was made to celebrate years of experience, and will grant you a bit of that experience when eaten."); }
		@Override protected void satisfy(Hero hero) { super.satisfy(hero); cakeExp(hero); }
	}

	public static class PumpkinPie extends Treat {
		{ image = GeneralAsset.PUMPKIN_PIE; }
		@Override public String name() { return Tr.t("pumpkin pie"); }
		@Override public String desc() { return Tr.t("A rather large slice of pumpkin pie! Its sweet and spicy flavor will fill you up and give you a bit of healing."); }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			int heal = Math.max(3, hero.HT / 20);
			hero.HP = Math.min(hero.HP + heal, hero.HT);
			hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
		}
	}

	public static class CandyCane extends Treat {
		{ image = GeneralAsset.CANDY_CANE; }
		@Override public String name() { return Tr.t("candy cane"); }
		@Override public String desc() { return Tr.t("A huge, sugary candy cane! It's big enough to satisfy your hunger, and the sugar may give your wands a little extra charge too.\n\nHappy Holidays!"); }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			Buff.affect(hero, Recharging.class, 2f);
			ScrollOfRecharging.charge(hero);
		}
	}

	public static class SparklingPotion extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_SPARKLING_POTION; }
		@Override public String name() { return Tr.t("sparkling potion"); }
		@Override public String desc() { return Tr.t("This sparkling potion is a sort of liquid food. It satisfies hunger and imitates sparkling wine, but isn't actually alcoholic. The warm feeling in your belly will give you a bit of shielding.\n\nHappy New Year!"); }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			int shield = Math.max(5, hero.HT / 10);
			Buff.affect(hero, Barrier.class).setShield(shield);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shield), com.qsr.customspd.effects.FloatingText.SHIELDING);
		}
	}

	/** ração de suprimento: sacia menos, come em 1 turno e cura 5 */
	public static class SupplyRation extends Food {
		{
			image = GeneralAsset.JAMES_FOOD_SUPPLY_RATION;
			energy = 2 * Hunger.HUNGRY / 3f;
		}
		@Override public String name() { return Tr.t("supply ration"); }
		@Override public String desc() { return Tr.t("This ration was left in the dungeon by members of the thieves' guild, for members of the thieves' guild. It is specifically designed to be eaten on the go and to help with trickery in general.\n\nWhile it isn't as filling as a regular ration, it can be eaten quickly and provides a bit of direct healing."); }
		@Override protected float eatingTime() { return 1f; }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			hero.HP = Math.min(hero.HP + 5, hero.HT);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, "5", com.qsr.customspd.effects.FloatingText.HEALING);
		}
		@Override public int value() { return 10 * quantity; }
		@Override public boolean isIdentified() { return true; }
	}

	// ---------- frutas e tortas de fruta: caem do mato alto e são vendidas na loja da vila (não no mercador) ----------

	public static Item randomFruit() {
		switch (Random.chances(new float[]{4, 3, 2, 1})) {
			case 0: return new GreenApple();
			case 1: return new Banana();
			case 2: return new Pineapple();
			default: return new Watermelon();
		}
	}

	public static Item randomFruitPie() {
		return Random.Int(2) == 0 ? new ApplePie() : new BerryPie();
	}

	/** loja da vila: duas frutas e uma torta de fruta */
	public static void addVillageFood(java.util.List<Item> stock) {
		stock.add(randomFruit());
		stock.add(randomFruit());
		stock.add(randomFruitPie());
	}

	public static abstract class Fruit extends Food {
		{ bones = false; }
		@Override public boolean isIdentified() { return true; }
	}

	public static class GreenApple extends Fruit {
		{ image = GeneralAsset.JAMES_FOOD_GREEN_APPLE; energy = Hunger.HUNGRY / 3f; }
		@Override public String name() { return Tr.t("green apple"); }
		@Override public String desc() { return Tr.t("A tart green apple, picked from the tall grass. It only satisfies a little hunger, but it's easy to find."); }
		@Override public int value() { return 5 * quantity; }
	}

	public static class Banana extends Fruit {
		{ image = GeneralAsset.JAMES_FOOD_BANANA; energy = Hunger.HUNGRY / 2f; }
		@Override public String name() { return "banana"; }
		@Override public String desc() { return Tr.t("A ripe, sweet banana. Worth half a ration."); }
		@Override public int value() { return 8 * quantity; }
	}

	public static class Pineapple extends Fruit {
		{ image = GeneralAsset.JAMES_FOOD_PINEAPPLE; energy = 2 * Hunger.HUNGRY / 3f; }
		@Override public String name() { return Tr.t("pineapple"); }
		@Override public String desc() { return Tr.t("A whole pineapple, prickly on the outside and juicy on the inside. Satisfies hunger well."); }
		@Override public int value() { return 10 * quantity; }
	}

	public static class Watermelon extends Fruit {
		{ image = GeneralAsset.JAMES_FOOD_WATERMELON; energy = Hunger.HUNGRY; }
		@Override public String name() { return Tr.t("watermelon"); }
		@Override public String desc() { return Tr.t("A huge, heavy watermelon. On its own, it is worth a whole ration."); }
		@Override public int value() { return 15 * quantity; }
	}

	public static class ApplePie extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_APPLE_PIE; }
		@Override public String name() { return Tr.t("apple pie"); }
		@Override public String desc() { return Tr.t("A big slice of apple pie with cinnamon, still warm. It will fill you up."); }
	}

	public static class BerryPie extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_BERRY_PIE; }
		@Override public String name() { return Tr.t("berry pie"); }
		@Override public String desc() { return Tr.t("A slice of pie filled with red berries from the dungeon. Sweet and tart, it will fill you up."); }
	}
}
