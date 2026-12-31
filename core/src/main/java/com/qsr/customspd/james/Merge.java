package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Badges;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.EquipableItem;
import com.qsr.customspd.items.Item;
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
 * Juntar armas repetidas (James, 30/12): duas armas iguais viram uma, com o maior nível das duas +1, o maior grau e o
 * encantamento da primeira (ou o da segunda, se a primeira não tiver). O +1 vale {@link Fragments#PER_UPGRADE} fragmentos: se a arma
 * gasta renderia mais do que isso na Bancada, a diferença volta em fragmentos. Assim juntar nunca é pior do que desmontar.
 */
public class Merge {

	/** armas de corpo a corpo comuns; as exclusivas e as mágicas não se repetem */
	public static boolean accepts(Item item) {
		return item instanceof MeleeWeapon && Rarity.gradable(item) && !Rarity.magic(item);
	}

	/** as outras armas do herói iguais a esta, a mais fraca primeiro e as que estão em uso por último */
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

	/** a primeira arma repetida do herói (a que está em uso vem antes); null se não há */
	public static Item first(Hero hero) {
		for (Item i : new Item[]{hero.belongings.weapon(), hero.belongings.secondWep()}) if (!mates(hero, i).isEmpty()) return i;
		for (Item i : hero.belongings) {
			ArrayList<Item> mates = mates(hero, i);
			if (mates.isEmpty()) continue;
			//a mais forte fica em primeiro lugar
			Item last = mates.get(mates.size() - 1);
			return before(hero, i, last) ? last : i;
		}
		return null;
	}

	/** por que não dá para juntar agora; null se dá */
	public static String blocked(Item a, Item b) {
		if (a == null || b == null) return Tr.t("Choose two equal weapons.");
		if (a == b || !accepts(a) || a.getClass() != b.getClass()) return Tr.t("The two weapons must be equal.");
		if (!known(a) || !known(b)) return Tr.t("Identify both first.");
		if (cursed(a) || cursed(b)) return Tr.t("Remove the curse before forging.");
		return null;
	}

	private static boolean known(Item item) { return item.isIdentified() && Rarity.known(item); }

	private static boolean cursed(Item item) { return item.cursed || ((Weapon) item).hasCurseEnchant(); }

	/** como a arma fica; é uma cópia, só para mostrar */
	public static Weapon result(Item a, Item b) {
		Weapon out = blank(a);
		write(out, (Weapon) a, (Weapon) b);
		return out;
	}

	private static Weapon blank(Item item) {
		Weapon w = (Weapon) Reflection.newInstance(item.getClass());
		w.levelKnown = w.cursedKnown = w.gradeKnown = true;
		return w;
	}

	private static void write(Weapon out, Weapon a, Weapon b) {
		Item level = b.trueLevel() > a.trueLevel() ? b : a, grade = b.rarity > a.rarity ? b : a;
		int lvl = level.trueLevel() + 1, giftLevel = level.giftLevel, rarity = grade.rarity, giftRarity = grade.giftRarity;
		Weapon.Enchantment ench = a.hasGoodEnchant() ? a.enchantment : b.hasGoodEnchant() ? b.enchantment : null;
		Weapon.Augment augment = a.augment != Weapon.Augment.NONE ? a.augment : b.augment;
		out.sharpened = a.sharpened || b.sharpened;
		out.masteryPotionBonus = a.masteryPotionBonus || b.masteryPotionBonus;
		out.studied = a.studied || b.studied;
		out.giftLevel = giftLevel;
		out.rarity = rarity;
		out.giftRarity = giftRarity;
		out.augment = augment;
		out.enchant(ench);
		out.level(lvl);
	}

	/** fragmentos que voltam: o que a parte gasta (menor nível e menor grau) renderia na Bancada, menos o preço do +1 */
	public static int leftover(Item a, Item b) {
		Item level = b.trueLevel() > a.trueLevel() ? a : b, grade = b.rarity > a.rarity ? a : b;
		Weapon gone = blank(a);
		gone.level(level.trueLevel());
		gone.giftLevel = level.giftLevel;
		gone.rarity = grade.rarity;
		gone.giftRarity = grade.giftRarity;
		return Math.max(0, SalvageBench.value(gone) - Fragments.PER_UPGRADE);
	}

	/** junta as duas; devolve a arma que ficou, ou null se não juntou */
	public static Item merge(Hero hero, Item a, Item b) {
		if (blocked(a, b) != null) return null;
		int back = leftover(a, b);
		//quem está na mão continua na mão, seja qual for a ordem escolhida
		boolean second = b == hero.belongings.weapon() || b.isEquipped(hero) && !a.isEquipped(hero);
		Weapon kept = (Weapon) (second ? b : a), gone = (Weapon) (second ? a : b);
		if (gone.isEquipped(hero)) {
			if (!((EquipableItem) gone).doUnequip(hero, false)) return null;
		} else gone.detachAll(hero.belongings.backpack);
		write(kept, (Weapon) a, (Weapon) b);
		Fragments.give(hero, Fragments.WEAPON, back);
		if (hero.sprite != null) {
			Fx.burst(hero.pos, Rarity.color(Math.min(Rarity.MAX, kept.rarity)), 14);
			hero.sprite.operate(hero.pos);
		}
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		GLog.p(Tr.t("The Blacksmith merged the two weapons: %s.", kept.title()));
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
