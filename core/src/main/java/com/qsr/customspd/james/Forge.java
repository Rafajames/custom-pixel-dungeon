package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;

import java.util.ArrayList;

/**
 * Forja de raridade do Ferreiro: sobe a arma exclusiva do herói (cajado, Grande Cajado, arcos
 * e livro de poderes) de comum a raro, épico e lendário. Pede fragmentos e um andar mínimo já
 * alcançado. Cajados voltam com 30% do nível que tinham.
 */
public class Forge {

	/** andar mais fundo exigido para chegar a raro, épico e lendário */
	static final int[] DEPTH = {30, 60, 100};
	static final int[] COST = {40, 80, 150};
	static final float KEEP = 0.3f;

	static boolean eligible(Item i) {
		return i instanceof MagesStaff || i instanceof SpiritBow || i instanceof Fists;
	}

	/** o herói tem alguma arma exclusiva que ainda pode subir */
	public static boolean hasAny(Hero hero) {
		for (Item i : hero.belongings) if (eligible(i) && i.rarity < 3) return true;
		return false;
	}

	public static void open(final Hero hero) {
		final ArrayList<Item> list = new ArrayList<>();
		ArrayList<String> labels = new ArrayList<>();
		for (Item i : hero.belongings) {
			if (!eligible(i) || i.rarity >= 3 || list.contains(i)) continue;
			list.add(i);
			labels.add(i.name() + " (" + Rarity.nameOf(i.rarity) + " > " + Rarity.nameOf(i.rarity + 1) + ")");
		}
		if (list.isEmpty()) {
			GameScene.show(new WndMessage("Ferreiro: Sua arma já está no auge, ou você não tem uma que eu possa forjar."));
			return;
		}
		labels.add("Voltar");
		String info = "Forjo a arma exclusiva num degrau acima.\n"
				+ "Raro: andar " + DEPTH[0] + ", " + COST[0] + " fragmentos.\n"
				+ "Épico: andar " + DEPTH[1] + ", " + COST[1] + " fragmentos.\n"
				+ "Lendário: andar " + DEPTH[2] + ", " + COST[2] + " fragmentos.\n"
				+ "Cajados voltam com 30% do nível. Seu andar mais fundo: " + Statistics.deepestFloor + ".";
		GameScene.show(new WndOptions("Forja de raridade", info, labels.toArray(new String[0])) {
			@Override protected void onSelect(int index) {
				if (index < list.size()) forge(hero, list.get(index));
			}
		});
	}

	static void forge(Hero hero, Item item) {
		int r = item.rarity;
		if (r >= 3) return;
		if (Statistics.deepestFloor < DEPTH[r]) {
			GLog.w("Você precisa ter chegado ao andar " + DEPTH[r] + " para forjar " + Rarity.nameOf(r + 1) + ".");
			return;
		}
		int have = 0;
		for (Item i : hero.belongings.backpack) if (i instanceof Fragments) have += i.quantity();
		if (have < COST[r]) {
			GLog.w("Faltam fragmentos: precisa de " + COST[r] + ", você tem " + have + ".");
			return;
		}
		int left = COST[r];
		for (Item i : new ArrayList<Item>(hero.belongings.backpack.items)) {
			if (!(i instanceof Fragments) || left <= 0) continue;
			int n = Math.min(left, i.quantity());
			left -= n;
			if (n == i.quantity()) i.detachAll(hero.belongings.backpack);
			else i.quantity(i.quantity() - n);
		}
		item.rarity = r + 1;
		if (item instanceof MagesStaff) {
			item.level(Math.round(item.trueLevel() * KEEP));
			((MagesStaff) item).updateWand(false);
			if (((MagesStaff) item).heldWand() != null) {
				//a varinha começa a nova raridade carregada
				((MagesStaff) item).heldWand().curCharges = ((MagesStaff) item).heldWand().maxCharges;
			}
		}
		Fx.burst(hero.pos, 0xFFCC33, 14);
		GLog.p("O Ferreiro forjou: " + item.name() + " agora é " + Rarity.nameOf(item.rarity) + "!");
		item.updateQuickslot();
	}
}
