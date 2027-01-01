package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Belongings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.rings.Ring;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * Sobra dos itens desmontados. Cada tipo de item tem o seu fragmento, que só serve em itens do mesmo
 * tipo: 10 dão +1 (ação MELHORAR, em qualquer lugar), e a Forja cobra o tipo do item forjado.
 */
public class Fragments extends Item {

	/** quantos fragmentos custa cada +1 (o mesmo que valia o Pergaminho de Melhoria) */
	public static final int PER_UPGRADE = 10;

	/** tipos; o número vai gravado na partida */
	public static final int WEAPON = 0, ARMOR = 1, WAND = 2, RING = 3;
	public static final int KINDS = 4;

	private static final String[] NAMES = {Tr.n("weapon fragments"), Tr.n("armor fragments"), Tr.n("wand fragments"), Tr.n("ring fragments")};
	private static final String[] USES = {
			Tr.n("They only work on weapons, bows and slingshots."),
			Tr.n("They only work on armor."),
			Tr.n("They only work on wands and staves."),
			Tr.n("They only work on rings.")};
	private static final GeneralAsset[] IMAGES = {GeneralAsset.JAMES_FRAGMENT, GeneralAsset.JAMES_FRAGMENT_ARMOR,
			GeneralAsset.JAMES_FRAGMENT_WAND, GeneralAsset.JAMES_FRAGMENT_RING};

	private static final String AC_IMPROVE = "IMPROVE";
	private static final String AC_TABLE = "TABLE";

	private int kind;

	{
		stackable = true;
		levelKnown = true;
		cursedKnown = true;
	}

	/** sem tipo: de arma */
	public Fragments() { this(WEAPON); }

	public Fragments(int kind) { setKind(kind); }

	private void setKind(int kind) {
		this.kind = kind < 0 || kind >= KINDS ? WEAPON : kind;
		image = IMAGES[this.kind];
	}

	public int kind() { return kind; }

	/** o tipo de fragmento que o item rende e aceita; -1 se nenhum */
	public static int kindOf(Item item) {
		if (item instanceof Wand || item instanceof MagesStaff) return WAND;
		if (item instanceof Armor) return ARMOR;
		if (item instanceof Ring) return RING;
		return item instanceof Weapon || item instanceof Fists ? WEAPON : -1;
	}

	public static String nameOf(int kind) { return Tr.t(NAMES[kind]); }
	public static String useOf(int kind) { return Tr.t(USES[kind]); }
	public static GeneralAsset imageOf(int kind) { return IMAGES[kind]; }

	/** quantos fragmentos deste tipo o herói tem */
	public static int count(Hero hero, int kind) {
		int have = 0;
		for (Item i : hero.belongings.backpack) {
			if (i instanceof Fragments && ((Fragments) i).kind == kind) have += i.quantity();
		}
		return have;
	}

	/** gasta n fragmentos deste tipo; sem o bastante, não gasta nada e devolve false */
	public static boolean spend(Hero hero, int kind, int n) {
		if (count(hero, kind) < n) return false;
		for (Item i : new ArrayList<Item>(hero.belongings.backpack.items)) {
			if (!(i instanceof Fragments) || ((Fragments) i).kind != kind || n <= 0) continue;
			int part = Math.min(n, i.quantity());
			n -= part;
			if (part == i.quantity()) i.detachAll(hero.belongings.backpack);
			else i.quantity(i.quantity() - part);
		}
		updateQuickslot();
		return true;
	}

	/** o item aceita +1 pago com fragmentos */
	public static boolean improvable(Item item) {
		return kindOf(item) >= 0 && item.isUpgradable();
	}

	/** +1 no item, pago com 10 fragmentos do tipo dele; o efeito é o do Pergaminho de Melhoria */
	public static boolean improve(Hero hero, Item item) {
		if (!improvable(item) || !spend(hero, kindOf(item), PER_UPGRADE)) return false;
		ScrollOfUpgrade.apply(hero, item);
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		GLog.p(Tr.t("You used %d %s: %s.", PER_UPGRADE, nameOf(kindOf(item)), item.title()));
		updateQuickslot();
		return true;
	}

	@Override public String name() { return nameOf(kind); }

	@Override public String desc() {
		return Tr.t("Remains of dismantled items.") + " " + useOf(kind) + "\n\n"
				+ Tr.t("%d of them give +1 to an item, anywhere.", PER_UPGRADE)
				+ (kind == RING ? "" : " " + Tr.t("They also pay for the Blacksmith's Forge, which raises the item's grade."));
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (count(hero, kind) >= PER_UPGRADE) actions.add(AC_IMPROVE);
		actions.add(AC_TABLE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_IMPROVE.equals(action)) return Tr.t("IMPROVE ITEM");
		return AC_TABLE.equals(action) ? Tr.t("TABLE") : super.actionName(action, hero);
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (AC_TABLE.equals(action)) GameScene.show(new WndFragments(kind));
		else if (AC_IMPROVE.equals(action)) GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Improve what? (%d fragments)", PER_UPGRADE); }
			@Override public Class<? extends Bag> preferredBag() { return Belongings.Backpack.class; }
			@Override public boolean itemSelectable(Item item) { return improvable(item) && kindOf(item) == kind; }
			@Override public void onSelect(final Item item) {
				if (item == null) return;
				GameScene.show(new com.qsr.customspd.windows.WndUpgrade(Fragments.this, item, 1,
						new com.watabou.utils.Callback() { @Override public void call() { improve(hero, item); } },
						new com.watabou.utils.Callback() { @Override public void call() { } }));
			}
		});
	}

	@Override public boolean isSimilar(Item item) { return super.isSimilar(item) && ((Fragments) item).kind == kind; }
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }

	private static final String KIND = "kind";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		setKind(bundle.getInt(KIND));
	}

	/** entrega os fragmentos, juntando com os que o herói já tem do mesmo tipo */
	public static void give(Hero hero, int kind, int amount) {
		if (amount <= 0) return;
		Item item = new Fragments(kind).quantity(amount);
		if (!item.collect(hero.belongings.backpack)) Dungeon.level.drop(item, hero.pos).sprite.drop();
		GLog.p("+" + amount + " " + nameOf(kind) + ".");
		updateQuickslot();
	}
}
