package com.qsr.customspd.james;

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
		@Override public String name() { return "peixe ao vapor"; }
		@Override public String desc() { return "Um peixe inteiro cozido ao vapor, magicamente preservado em uma cama de verduras. É tradição guardar um pouco de peixe para mais tarde nesta época do ano, então você vai guardar algumas sobras em vez de comer tudo de uma vez.\n\nFeliz Ano Novo Lunar!"; }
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
		@Override public String name() { return "sobras de peixe"; }
		@Override public String desc() { return "Algum peixe que sobrou da sua refeição anterior. Você pode comer a qualquer momento para saciar um pouco de fome."; }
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
		@Override public String name() { return "amuleto de chocolate"; }
		@Override public String desc() { return "Você finalmente o encontrou, o amuleto mágico de... espera um minuto, isto é apenas um chocolate embrulhado em papel alumínio feito para parecer o amuleto! Ele não irá dar a você poder ilimitado, mas pelo menos te deixará cheio e lhe dará uma pequena carga de artefato.\n\n1° de Abril!"; }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			Sample.INSTANCE.play(Assets.Sounds.MIMIC);
			chargeArtifacts(hero);
		}
	}

	public static class EasterEgg extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_EASTER_EGG; }
		@Override public String name() { return "ovo de páscoa"; }
		@Override public String desc() { return "Um ovo bem grande de chocolate, envolto em papel alumínio amarelo colorido. Há chocolate de sobra aqui para deixá-lo cheio e o açúcar pode dar aos seus artefatos um pouquinho de carga extra.\n\nFeliz Páscoa!"; }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			chargeArtifacts(hero);
		}
	}

	public static class RainbowPotion extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_RAINBOW_POTION; }
		@Override public String name() { return "poção arco-íris"; }
		@Override public String desc() { return "Esta poção colorida é uma espécie de alimento líquido. Além de satisfazer sua fome, contém um pouco de magia que acalmará um inimigo adjacente que não seja chefe, fazendo-o temporariamente hesitante em lutar contra você.\n\nFeliz Orgulho Gay!"; }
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
		hero.sprite.showStatus(CharSprite.POSITIVE, "+" + exp + " XP");
		hero.earnExp(exp, PotionOfExperience.class);
	}

	public static class GreenCake extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_GREEN_CAKE; }
		@Override public String name() { return "bolo verde"; }
		@Override public String desc() { return "Esta fatia grande de bolo de baunilha tem granulados coloridos e cobertura verde. O bolo foi feito para comemorar anos de experiência e vai lhe conceder um pouco dessa experiência quando comido."; }
		@Override protected void satisfy(Hero hero) { super.satisfy(hero); cakeExp(hero); }
	}

	public static class BlueCake extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_BLUE_CAKE; }
		@Override public String name() { return "bolo azul"; }
		@Override public String desc() { return "Esta fatia grande de bolo de baunilha tem granulados coloridos e cobertura azul. O bolo foi feito para comemorar anos de experiência e vai lhe conceder um pouco dessa experiência quando comido."; }
		@Override protected void satisfy(Hero hero) { super.satisfy(hero); cakeExp(hero); }
	}

	public static class PumpkinPie extends Treat {
		{ image = GeneralAsset.PUMPKIN_PIE; }
		@Override public String name() { return "torta de abóbora"; }
		@Override public String desc() { return "Um pedaço bem grande de torta de abóbora! Seu sabor doce e apimentado irá deixar você cheio e lhe dará um pouco de cura."; }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			int heal = Math.max(3, hero.HT / 20);
			hero.HP = Math.min(hero.HP + heal, hero.HT);
			hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			hero.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(heal));
		}
	}

	public static class CandyCane extends Treat {
		{ image = GeneralAsset.CANDY_CANE; }
		@Override public String name() { return "bengala doce"; }
		@Override public String desc() { return "Uma enorme e açucarada bengala doce! É grande o suficiente para matar sua fome, e o açúcar pode dar à suas varinhas um pouquinho de carga extra também.\n\nFeliz Natal!"; }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			Buff.affect(hero, Recharging.class, 2f);
			ScrollOfRecharging.charge(hero);
		}
	}

	public static class SparklingPotion extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_SPARKLING_POTION; }
		@Override public String name() { return "poção espumante"; }
		@Override public String desc() { return "Esta poção espumante é uma espécie de alimento líquido. Sacia a fome e simula vinho espumante, mas na verdade não é alcoólico.  A sensação de calor na barriga lhe dará um pouco de proteção.\n\nFeliz Ano Novo!"; }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			int shield = Math.max(5, hero.HT / 10);
			Buff.affect(hero, Barrier.class).setShield(shield);
			hero.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(shield));
		}
	}

	/** ração de suprimento: sacia menos, come em 1 turno e cura 5 */
	public static class SupplyRation extends Food {
		{
			image = GeneralAsset.JAMES_FOOD_SUPPLY_RATION;
			energy = 2 * Hunger.HUNGRY / 3f;
		}
		@Override public String name() { return "ração de suprimento"; }
		@Override public String desc() { return "Esta ração foi deixada na masmorra por membros e para membros da guilda dos ladrões. Ela foi projetada especificamente para ser consumida em viagem e para ajudar em trapaças em geral.\n\nEmbora não o sacie tanto quanto uma ração normal, pode ser comida rapidamente e fornece um pouco de cura direta."; }
		@Override protected float eatingTime() { return 1f; }
		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			hero.HP = Math.min(hero.HP + 5, hero.HT);
			hero.sprite.showStatus(CharSprite.POSITIVE, "5");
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
		@Override public String name() { return "maçã verde"; }
		@Override public String desc() { return "Uma maçã verde e azedinha, colhida no mato alto. Mata só um pouco da fome, mas é fácil de achar."; }
		@Override public int value() { return 5 * quantity; }
	}

	public static class Banana extends Fruit {
		{ image = GeneralAsset.JAMES_FOOD_BANANA; energy = Hunger.HUNGRY / 2f; }
		@Override public String name() { return "banana"; }
		@Override public String desc() { return "Uma banana madura e doce. Sacia metade de uma ração."; }
		@Override public int value() { return 8 * quantity; }
	}

	public static class Pineapple extends Fruit {
		{ image = GeneralAsset.JAMES_FOOD_PINEAPPLE; energy = 2 * Hunger.HUNGRY / 3f; }
		@Override public String name() { return "abacaxi"; }
		@Override public String desc() { return "Um abacaxi inteiro, espinhoso por fora e suculento por dentro. Sacia bem a fome."; }
		@Override public int value() { return 10 * quantity; }
	}

	public static class Watermelon extends Fruit {
		{ image = GeneralAsset.JAMES_FOOD_WATERMELON; energy = Hunger.HUNGRY; }
		@Override public String name() { return "melancia"; }
		@Override public String desc() { return "Uma melancia enorme e pesada. Sozinha, vale uma ração inteira."; }
		@Override public int value() { return 15 * quantity; }
	}

	public static class ApplePie extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_APPLE_PIE; }
		@Override public String name() { return "torta de maçã"; }
		@Override public String desc() { return "Uma fatia grande de torta de maçã com canela, ainda morna. Vai deixar você cheio."; }
	}

	public static class BerryPie extends Treat {
		{ image = GeneralAsset.JAMES_FOOD_BERRY_PIE; }
		@Override public String name() { return "torta de frutas vermelhas"; }
		@Override public String desc() { return "Uma fatia de torta recheada de frutas vermelhas da masmorra. Doce e azedinha, vai deixar você cheio."; }
	}
}
