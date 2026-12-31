package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Badges;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.EquipableItem;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.rings.Ring;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Juntar itens repetidos (James, 30 e 31/12): duas armas, anéis, varinhas ou cajados iguais viram um só, com o maior nível dos dois +1, o
 * maior grau e o encantamento da primeira arma (ou o da segunda, se a primeira não tiver). Os níveis e o grau da
 * peça gasta valem os fragmentos que renderiam na Bancada: cada 10 dão mais +1 e o resto volta em fragmentos (+5 com +5 dá +8 e
 * 5 fragmentos). Assim juntar nunca rende menos do que desmontar. Custa ouro ({@link #price}).
 */
public class Merge {

	/** armas de corpo a corpo comuns, anéis, varinhas e cajados; as peças exclusivas (como o Cajado do Mago) não se repetem */
	public static boolean accepts(Item item) {
		if (item instanceof Wand || item instanceof Ring) return !item.unique;
		return item instanceof MeleeWeapon && Rarity.gradable(item) && !Rarity.magic(item);
	}

	/** ouro: 25 por nível do resultado, mais 25; anel, varinha e cajado custam o dobro */
	public static int price(Item a, Item b) {
		int gold = 25 * (Math.max(0, level(a, b)) + 1);
		return a instanceof MeleeWeapon ? gold : 2 * gold;
	}

	/** os outros itens do herói iguais a este, o mais fraco primeiro e os que estão em uso por último */
	public static ArrayList<Item> mates(Hero hero, Item item) {
		ArrayList<Item> list = new ArrayList<>();
		if (!accepts(item)) return list;
		for (Item i : hero.belongings) {
			if (i == item || i.getClass() != item.getClass() || !accepts(i) || list.contains(i)) continue;
			int at = 0;
			while (at < list.size() && before(hero, list.get(at), i)) at++;
			list.add(at, i);
		}
		return list;
	}

	private static boolean before(Hero hero, Item a, Item b) {
		if (a.isEquipped(hero) != b.isEquipped(hero)) return !a.isEquipped(hero);
		//nível escondido não pode mudar a ordem
		int la = a.levelKnown ? a.trueLevel() : 0, lb = b.levelKnown ? b.trueLevel() : 0;
		return la != lb ? la < lb : Rarity.shown(a) <= Rarity.shown(b);
	}

	/** o primeiro item repetido do herói (o que está em uso vem antes); null se não há */
	public static Item first(Hero hero) {
		for (Item i : new Item[]{hero.belongings.weapon(), hero.belongings.secondWep(), hero.belongings.ring(), hero.belongings.misc()}) if (!mates(hero, i).isEmpty()) return i;
		for (Item i : hero.belongings) {
			ArrayList<Item> mates = mates(hero, i);
			if (mates.isEmpty()) continue;
			//o mais forte fica em primeiro lugar
			Item last = mates.get(mates.size() - 1);
			return before(hero, i, last) ? last : i;
		}
		return null;
	}

	/** por que estes dois não se juntam; null se podem (o ouro é conferido à parte) */
	public static String blocked(Item a, Item b) {
		if (a == null || b == null) return Tr.t("Choose two equal items.");
		if (a == b || !accepts(a) || a.getClass() != b.getClass()) return Tr.t("The two items must be equal.");
		if (!known(a) || !known(b)) return Tr.t("Identify both first.");
		if (cursed(a) || cursed(b)) return Tr.t("Remove the curse before forging.");
		return null;
	}

	/** nível do resultado: o maior dos dois, +1 pela peça e +1 a cada 10 fragmentos que os níveis e o grau da outra valem */
	public static int level(Item a, Item b) {
		return Math.max(a.trueLevel(), b.trueLevel()) + 1 + worth(a, b) / Fragments.PER_UPGRADE;
	}

	private static boolean known(Item item) { return item.isIdentified() && Rarity.known(item); }

	private static boolean cursed(Item item) { return item.cursed || item instanceof Weapon && ((Weapon) item).hasCurseEnchant(); }

	/** como o item fica; é uma cópia, só para mostrar */
	public static Item result(Item a, Item b) {
		Item out = blank(a);
		write(out, a, b);
		return out;
	}

	private static Item blank(Item item) {
		Item w = Reflection.newInstance(item.getClass());
		w.levelKnown = w.cursedKnown = w.gradeKnown = true;
		if (w instanceof Wand) ((Wand) w).curChargeKnown = true;
		return w;
	}

	private static void write(Item out, Item a, Item b) {
		Item level = b.trueLevel() > a.trueLevel() ? b : a, grade = b.rarity > a.rarity ? b : a;
		int lvl = level(a, b), giftLevel = level.giftLevel, rarity = grade.rarity, giftRarity = grade.giftRarity;
		boolean lent = grade.lentGrade;
		if (out instanceof Weapon) {
			Weapon w = (Weapon) out, x = (Weapon) a, y = (Weapon) b;
			Weapon.Enchantment ench = x.hasGoodEnchant() ? x.enchantment : y.hasGoodEnchant() ? y.enchantment : null;
			w.augment = x.augment != Weapon.Augment.NONE ? x.augment : y.augment;
			w.sharpened = x.sharpened || y.sharpened;
			w.masteryPotionBonus = x.masteryPotionBonus || y.masteryPotionBonus;
			w.enchant(ench);
		}
		int charges = 0;
		if (out instanceof Wand) {
			Wand w = (Wand) out, x = (Wand) a, y = (Wand) b;
			w.resinBonus = Math.max(x.resinBonus, y.resinBonus);
			charges = Math.max(x.curCharges, y.curCharges) + 1;
		}
		out.studied = a.studied || b.studied;
		out.giftLevel = giftLevel;
		out.rarity = rarity;
		out.giftRarity = giftRarity;
		out.lentGrade = lent;
		out.level(lvl);
		if (out instanceof Wand) ((Wand) out).curCharges = Math.min(charges, ((Wand) out).maxCharges);
	}

	/** fragmentos que voltam: o que não chegou a completar mais um nível */
	public static int leftover(Item a, Item b) { return worth(a, b) % Fragments.PER_UPGRADE; }

	/** o que os níveis e o grau da parte gasta (menor nível e menor grau) renderiam na Bancada */
	private static int worth(Item a, Item b) {
		Item level = b.trueLevel() > a.trueLevel() ? a : b, grade = b.rarity > a.rarity ? a : b;
		Item gone = blank(a);
		int piece = SalvageBench.value(gone);
		gone.level(level.trueLevel());
		gone.giftLevel = level.giftLevel;
		gone.rarity = grade.rarity;
		gone.giftRarity = grade.giftRarity;
		gone.lentGrade = grade.lentGrade;
		return SalvageBench.value(gone) - piece;
	}

	/** junta os dois e cobra o ouro; devolve o item que ficou, ou null se não juntou */
	public static Item merge(Hero hero, Item a, Item b) {
		if (blocked(a, b) != null) return null;
		int back = leftover(a, b), price = price(a, b);
		if (Dungeon.gold < price) return null;
		//quem está na mão continua na mão, seja qual for a ordem escolhida
		boolean second = b == hero.belongings.weapon() || b.isEquipped(hero) && !a.isEquipped(hero);
		Item kept = second ? b : a, gone = second ? a : b;
		if (gone.isEquipped(hero)) {
			if (!((EquipableItem) gone).doUnequip(hero, false)) return null;
		} else gone.detachAll(hero.belongings.backpack);
		Dungeon.gold -= price;
		write(kept, a, b);
		Fragments.give(hero, Fragments.kindOf(kept), back);
		if (hero.sprite != null) {
			Fx.burst(hero.pos, Rarity.color(Math.min(Rarity.MAX, kept.rarity)), 14);
			hero.sprite.operate(hero.pos);
		}
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		GLog.p(Tr.t("The Blacksmith merged the two items: %s.", kept.title()));
		Badges.validateItemLevelAquired(kept);
		Item.updateQuickslot();
		return kept;
	}

	/** abre a janela, já com a primeira dupla no lugar (pode ser chamada fora da linha de desenho) */
	public static void open(final Hero hero) {
		Game.runOnRenderThread(new Callback() {
			@Override public void call() {
				Item a = first(hero);
				GameScene.show(new WndMerge(hero, a, a == null ? null : mates(hero, a).get(0)));
			}
		});
	}
}
