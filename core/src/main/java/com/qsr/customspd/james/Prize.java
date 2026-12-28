package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfLightning;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.*;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Arma de recompensa das missões (James, 26/12: menos Pergaminhos de Melhoria e, no lugar, "uma arma rara,
 * lendária ou coisa parecida"). Combina com a classe (para o Mago, uma varinha, que pode ir para o cajado) e chega
 * com o mesmo nível da melhor arma que o herói tem: sem isso, no fim do jogo, ela já viria mais fraca que a dele.
 * O nível de presente não rende fragmentos na Bancada, nem o da arma antiga, para ninguém ganhar o nível duas vezes.
 */
public class Prize {

	public static final int RARE = 1, EPIC = 2, LEGENDARY = 3;
	/** nível mínimo por grau, para quem não melhorou nenhuma arma */
	private static final int[] LEAST = {0, 3, 6, 10};

	public static Item forHero(Hero hero, int grade) {
		Item prize = pick(hero, grade);
		Item best = null;
		for (Item i : hero.belongings) {
			//a arma na mão, e o cajado ou o arco mesmo guardados
			if (!(i instanceof Weapon) || (i != hero.belongings.weapon && !Rarity.magic(i))) continue;
			if (best == null || i.trueLevel() > best.trueLevel()) best = i;
		}
		int level = LEAST[grade];
		if (best != null && best.trueLevel() >= level) {
			level = best.trueLevel();
			best.giftLevel = level;
		}
		return finish(prize, level, grade);
	}

	private static Item finish(Item prize, int level, int grade) {
		prize.upgrade(level);
		prize.rarity = grade;
		prize.giftLevel = prize.trueLevel();
		prize.giftRarity = grade;
		if (prize instanceof com.qsr.customspd.items.wands.Wand) ((com.qsr.customspd.items.wands.Wand) prize).updateLevel(); //as cargas a mais do grau
		prize.cursed = false;
		prize.identify(false);
		return prize;
	}

	/** armadura de malha com o grau pedido e o nível da que o herói veste (mínimo +1) */
	public static Item armor(Hero hero, int grade) {
		Item prize = new com.qsr.customspd.items.armor.MailArmor();
		Item worn = hero.belongings.armor;
		int level = 1;
		if (worn != null && worn.trueLevel() >= level) level = worn.giftLevel = worn.trueLevel();
		return finish(prize, level, grade);
	}

	/** a peça do herói que se compara com o prêmio: a melhor arma, a armadura vestida ou a melhor varinha */
	private static Item rival(Hero hero, Item prize) {
		if (prize instanceof Armor) return hero.belongings.armor;
		Item best = null;
		for (Item i : hero.belongings) {
			boolean same = prize instanceof Wand ? i instanceof Wand || i instanceof MagesStaff : i == hero.belongings.weapon;
			if (same && (best == null || i.trueLevel() > best.trueLevel())) best = i;
		}
		return best;
	}

	/** peças para o herói escolher uma (Ferreiro, WndMineRewards): duas armas, uma varinha e uma armadura do mesmo grau */
	public static ArrayList<Item> workshop(Hero hero, int grade) {
		Item first = Generator.randomWeapon(2, true), second;
		do {
			second = Generator.randomWeapon(2, true);
		} while (second.getClass() == first.getClass());
		Item[] models = {first, second, Generator.randomUsingDefaults(Generator.Category.WAND), Generator.randomArmor(2)};
		ArrayList<Item> out = new ArrayList<>();
		for (Item model : models) {
			//uma peça nova: a sorteada pode vir com nível, maldição ou encantamento
			Item prize = Reflection.newInstance(model.getClass());
			Item mine = rival(hero, prize);
			out.add(finish(prize, Math.max(LEAST[grade], mine == null ? 0 : mine.trueLevel()), grade));
		}
		return out;
	}

	/** o herói ficou com a peça: o nível da antiga, repetido na nova, deixa de render fragmentos */
	public static void claim(Hero hero, Item prize) {
		Item mine = rival(hero, prize);
		if (mine != null && mine.trueLevel() >= prize.trueLevel()) mine.giftLevel = mine.trueLevel();
	}

	private static Item pick(Hero hero, int grade) {
		switch (hero.heroClass) {
			case MAGE:      return of(grade, new WandOfLightning(), new WandOfFireblast(), new Staves.Meteor());
			case WARRIOR:   return of(grade, new BattleAxe(), new WarHammer(), new Weapons.SeismicHammer());
			case ROGUE:     return of(grade, new Scimitar(), new AssassinsBlade(), new Weapons.VampireScythe());
			case DUELIST:   return of(grade, new Katana(), new Glaive(), new Weapons.IceKatana());
			case HUNTRESS:  return of(grade, new Whip(), new Glaive(), new Weapons.IceKatana());
			case ARCHER:    return of(grade, new Whip(), new Glaive(), new Weapons.ThunderBlade());
			case CLERIC:    return of(grade, new Flail(), new WarHammer(), new Weapons.SeismicHammer());
			case DRUID:     return of(grade, new Sickle(), new WarScythe(), new Weapons.VampireScythe());
			case SUMMONER:  return of(grade, new AssassinsBlade(), new WarScythe(), new Weapons.VampireScythe());
			case ALCHEMIST: return of(grade, new Sai(), new AssassinsBlade(), new AssassinsBlade()); //só arma leve (Melting)
			case FIGHTER:   return of(grade, new Sai(), new Gauntlet(), new Gauntlet());
			default:        return of(grade, new Longsword(), new Greatsword(), new Weapons.ThunderBlade());
		}
	}

	private static Item of(int grade, Item rare, Item epic, Item legendary) {
		return grade == RARE ? rare : grade == EPIC ? epic : legendary;
	}
}
