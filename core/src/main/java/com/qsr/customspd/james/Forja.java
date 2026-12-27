package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/**
 * Forja do Ferreiro: o único jeito de subir o grau (Comum, Raro, Épico, Lendário) de uma arma,
 * armadura, varinha ou arma exclusiva. Paga com fragmentos (da Bancada de Desmonte) e pede um
 * andar mínimo já alcançado. Junta a antiga evolução da bancada (+I/+II/+III com duas peças
 * iguais) e a antiga forja de raridade das armas exclusivas. A janela ({@link WndForja}) também
 * mostra de onde vem o dano da arma.
 */
public class Forja {

	/** armas e armaduras: fragmentos e andar mínimo para Raro, Épico e Lendário */
	static final int[] GEAR_COST = {15, 30, 60};
	static final int[] GEAR_DEPTH = {5, 25, 50};
	/** mágicas (varinhas, cajados, arco, livro): bônus maior, custo maior (como a forja antiga) */
	static final int[] MAGIC_COST = {40, 80, 150};
	static final int[] MAGIC_DEPTH = {30, 60, 100};
	/** cajados voltam com 30% do nível ao subir de grau */
	static final float STAFF_KEEP = 0.3f;

	public static int cost(Item item) {
		return item.rarity >= Rarity.MAX ? 0 : (Rarity.magic(item) ? MAGIC_COST : GEAR_COST)[item.rarity];
	}

	public static int depth(Item item) {
		return item.rarity >= Rarity.MAX ? 0 : (Rarity.magic(item) ? MAGIC_DEPTH : GEAR_DEPTH)[item.rarity];
	}

	/** fragmentos já gastos na forja deste item (a bancada devolve metade) */
	public static int spent(Item item) {
		return spent(Rarity.magic(item), item.giftRarity, item.rarity);
	}

	/** o que se paga para ir de um grau ao outro; o grau que veio de presente numa missão não conta */
	private static int spent(boolean magic, int from, int rarity) {
		int[] table = magic ? MAGIC_COST : GEAR_COST;
		int sum = 0;
		for (int r = from; r < Math.min(Rarity.MAX, rarity); r++) sum += table[r];
		return sum;
	}

	/** o que a bancada devolve pelo grau: metade do que foi gasto */
	static int refund(boolean magic, int rarity) {
		return spent(magic, 0, rarity) / 2;
	}

	/** fragmentos que o herói tem do tipo que este item aceita */
	public static int fragments(Hero hero, Item item) {
		int kind = Fragments.kindOf(item);
		return kind < 0 ? 0 : Fragments.count(hero, kind);
	}

	/** por que não dá para forjar agora; null se dá */
	public static String blocked(Hero hero, Item item) {
		if (item == null) return Tr.t("Choose a weapon, armor or wand.");
		if (!Rarity.gradable(item)) return Tr.t("This item can't be forged.");
		if (!Rarity.known(item)) return Tr.t("Identify it first.");
		if (item.rarity >= Rarity.MAX) return Tr.t("It is already at the highest grade.");
		if (item.cursed && item.cursedKnown) return Tr.t("Remove the curse before forging.");
		if (Dungeon.deepestNumber() < depth(item)) return Tr.t("Reach floor ") + depth(item) + Tr.t(" first.");
		if (fragments(hero, item) < cost(item)) return Tr.t("Missing ") + (cost(item) - fragments(hero, item)) + " " + Fragments.nameOf(Fragments.kindOf(item)) + ".";
		return null;
	}

	/** itens do herói que a forja aceita (equipados primeiro) */
	public static ArrayList<Item> candidates(Hero hero) {
		ArrayList<Item> list = new ArrayList<>();
		for (Item i : new Item[]{hero.belongings.weapon(), hero.belongings.armor(), hero.belongings.secondWep()}) {
			if (Rarity.gradable(i) && !list.contains(i)) list.add(i);
		}
		for (Item i : hero.belongings) if (Rarity.gradable(i) && !list.contains(i)) list.add(i);
		return list;
	}

	/** os itens da janela: os que têm grau e os que só ganham +1 (anéis) */
	static boolean accepts(Item item) {
		return Rarity.gradable(item) || Fragments.improvable(item);
	}

	/** abre a forja (pode ser chamada fora da linha de desenho) */
	public static void open(final Hero hero) {
		Game.runOnRenderThread(new Callback() {
			@Override public void call() {
				ArrayList<Item> list = candidates(hero);
				Item first = list.isEmpty() ? null : list.get(0);
				if (first == null) for (Item i : hero.belongings) if (accepts(i)) { first = i; break; }
				GameScene.show(new WndForja(hero, first));
			}
		});
	}

	/** por que o grau não aparece */
	static String unknown(Item item) {
		return Rarity.hidden(item) ? Tr.t("This item hides something. Use it, read a Scroll of Identify or pay for the appraiser's deeper look to see its grade.")
				: Tr.t("Identify it first to see its grade.");
	}

	/** sobe um grau; devolve true se forjou */
	public static boolean forge(Hero hero, Item item) {
		if (blocked(hero, item) != null) return false;
		if (!Fragments.spend(hero, Fragments.kindOf(item), cost(item))) return false;
		item.rarity++;
		item.gradeKnown = true;
		if (item instanceof MagesStaff) {
			MagesStaff staff = (MagesStaff) item;
			staff.level(Math.round(staff.trueLevel() * STAFF_KEEP));
			staff.updateWand(false);
			//a varinha começa a nova raridade carregada
			if (staff.heldWand() != null) staff.heldWand().curCharges = staff.heldWand().maxCharges;
		} else if (item instanceof Wand) {
			((Wand) item).updateLevel();
			((Wand) item).curCharges = ((Wand) item).maxCharges;
		}
		item.identify();
		if (hero.sprite != null) {
			Fx.burst(hero.pos, Rarity.color(item.rarity), 14);
			hero.sprite.operate(hero.pos);
		}
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		GLog.p(Tr.t("The Blacksmith forged: ") + item.title() + Tr.t(" is now ") + Rarity.nameOf(item.rarity) + "!");
		Item.updateQuickslot();
		return true;
	}

	// ---------- de onde vem o dano

	/** uma linha da explicação: rótulo à esquerda, valor à direita */
	public static class Line {
		public final String label, value;
		public final boolean total;
		Line(String label, String value, boolean total) { this.label = label; this.value = value; this.total = total; }
	}

	private static String pct(float m) {
		return "x" + Tr.num(m, 2);
	}

	private static String range(int a, int b) {
		return a + Tr.t(" to ") + b;
	}

	/** dano (ou defesa) do item, peça por peça */
	public static ArrayList<Line> explain(Hero hero, Item item) {
		ArrayList<Line> out = new ArrayList<>();
		if (item == null) return out;
		float m = Rarity.mult(item);
		String grade = Tr.t("Grade ") + Rarity.nameOf(Math.min(Rarity.MAX, item.rarity));
		if (item instanceof MagesStaff) {
			MagesStaff staff = (MagesStaff) item;
			MeleeWeapon w = staff;
			out.add(new Line(Tr.t("Staff strike"), range(w.min(), w.max()), false));
			if (staff.sharpened) out.add(new Line(Tr.t("Sharpened"), Tr.t("minimum = half"), false));
			Wand wand = staff.heldWand();
			if (wand instanceof DamageWand) {
				DamageWand d = (DamageWand) wand;
				out.add(new Line(Tr.t("Wand inside (+") + d.buffedLvl() + ")", range(d.min(), d.max()), false));
				out.add(new Line(grade, pct(Rarity.mult(d)), false));
				out.add(new Line(Tr.t("Magic damage"), range(Rarity.apply(d, d.min()), Rarity.apply(d, d.max())), true));
			} else if (wand != null) {
				out.add(new Line(Tr.t("Wand inside"), Tr.t("no direct damage"), false));
			}
			if (wand != null) out.add(new Line(Tr.t("Charges"), wand.maxCharges + "", false));
		} else if (item instanceof SpiritBow) {
			SpiritBow bow = (SpiritBow) item;
			int old = bow.rarity;
			bow.rarity = 0;
			int a = bow.min(), b = bow.max();
			bow.rarity = old;
			out.add(new Line((com.qsr.customspd.items.weapon.SpiritBow.besteiro() ? Tr.t("Crossbow") : Tr.t("Bow")) + Tr.t(" (hero lvl ") + hero.lvl + ", +" + Math.max(0, bow.trueLevel()) + ")", range(a, b), false));
			out.add(new Line(grade, pct(m), false));
			if (bow.sharpened) out.add(new Line(Tr.t("Sharpened"), Tr.t("minimum = half"), false));
			out.add(new Line(Tr.t("Regular shot bonus"), "+" + SpiritBow.growth(), false));
			out.add(new Line(com.qsr.customspd.items.weapon.SpiritBow.besteiro() ? Tr.t("Bolt damage") : Tr.t("Arrow damage"), range(bow.shotMin(), bow.shotMax()), true));
		} else if (item instanceof Slingshot) {
			Slingshot sling = (Slingshot) item;
			int old = sling.rarity;
			sling.rarity = 0;
			int a = sling.min(), b = sling.max();
			sling.rarity = old;
			out.add(new Line(Tr.t("Slingshot (hero lvl ") + hero.lvl + ", +" + Math.max(0, sling.trueLevel()) + ")", range(a, b), false));
			out.add(new Line(grade, pct(m), false));
			float f = Slingshot.force(hero);
			out.add(new Line(Tr.t("Slingshot force (strength ") + hero.STR() + ")", "x" + Tr.num(f, 1), false));
			out.add(new Line(Tr.t("Damage per shot"), range(Math.round(sling.min() * f), Math.round(sling.max() * f)), true));
		} else if (item instanceof DamageWand) {
			DamageWand d = (DamageWand) item;
			out.add(new Line(Tr.t("Wand (+") + d.buffedLvl() + ")", range(d.min(), d.max()), false));
			out.add(new Line(grade, pct(m), false));
			out.add(new Line(Tr.t("Magic damage"), range(Rarity.apply(d, d.min()), Rarity.apply(d, d.max())), true));
			out.add(new Line(Tr.t("Charges"), d.maxCharges + "", false));
		} else if (item instanceof Wand) {
			out.add(new Line(Tr.t("Wand"), Tr.t("no direct damage"), false));
			out.add(new Line(Tr.t("Charges"), ((Wand) item).maxCharges + "", false));
		} else if (item instanceof Fists) {
			out.add(new Line(Tr.t("Powers"), Tr.t("damage of each power"), false));
			out.add(new Line(grade, pct(m), false));
		} else if (item instanceof MeleeWeapon) {
			MeleeWeapon w = (MeleeWeapon) item;
			int a = w.augment.damageFactor(w.min()), b = w.augment.damageFactor(w.max());
			out.add(new Line(Tr.t("Weapon (tier ") + w.tier + ", +" + w.buffedLvl() + ")", range(a, b), false));
			if (w.sharpened) out.add(new Line(Tr.t("Sharpened"), Tr.t("minimum = half"), false));
			int ex = hero.STR() - w.STRReq();
			if (ex > 0) {
				out.add(new Line(Tr.t("Excess strength (") + hero.STR() + Tr.t(" of ") + w.STRReq() + ")", Tr.t("+0 to +") + ex, false));
				b += ex;
			} else if (ex < 0) {
				out.add(new Line(Tr.t("Too heavy (") + hero.STR() + Tr.t(" of ") + w.STRReq() + ")", Tr.t("misses more often"), false));
			}
			out.add(new Line(grade, pct(m), false));
			out.add(new Line(Tr.t("Damage per hit"), range(Math.round(a * m), Math.round(b * m)), true));
			if (w.enchantment != null && w.isIdentified()) out.add(new Line(Tr.t("Enchantment"), w.enchantment.name(), false));
			if (item.rarity >= 2) out.add(new Line(Tr.t("Power (") + (item.rarity == 2 ? 25 : 50) + "%)", Rarity.powerText(item), false));
		} else if (item instanceof Armor) {
			Armor arm = (Armor) item;
			out.add(new Line(Tr.t("Armor (tier ") + arm.tier + ", +" + arm.buffedLvl() + ")", range(arm.DRMin(), arm.DRMax()), false));
			out.add(new Line(grade, pct(m), false));
			out.add(new Line(Tr.t("Blocks per hit"), range(Math.round(arm.DRMin() * m), Math.round(arm.DRMax() * m)), true));
			if (item.rarity >= 2) out.add(new Line(Tr.t("Power (") + (item.rarity == 2 ? 25 : 50) + "%)", Rarity.powerText(item), false));
		}
		return out;
	}

	/** ainda dá para pedir a explicação do dano deste item (pergaminho de identificação ou avaliador) */
	public static boolean canStudy(Item item) {
		return Rarity.gradable(item) && !item.studied;
	}

	/** a explicação em texto corrido, para a ficha do item; sem estudo (James, 27/12) a ficha é a do jogo original */
	public static String info(Item item) {
		if (!item.studied) return "";
		if (!Rarity.gradable(item) || Dungeon.hero == null || !item.isIdentified() || !Rarity.known(item)) return Rarity.info(item);
		StringBuilder sb = new StringBuilder(Rarity.info(item));
		sb.append(Tr.t("\n\nWhere it comes from: ")).append(item instanceof Armor ? Tr.t("blocking") : Tr.t("damage##forja")).append(":");
		for (Line l : explain(Dungeon.hero, item)) sb.append("\n- ").append(l.label).append(": ").append(l.value);
		return sb.toString();
	}
}
