package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.actors.hero.Belongings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.IconTitle;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndBlacksmith;
import com.qsr.customspd.windows.WndInfoItem;

import java.util.ArrayList;

/** Janela de juntar itens repetidos: os dois que entram, o que sai, o preço e o botão. As regras ficam em {@link Merge}. */
public class WndMerge extends Window {

	private static final int WIDTH = 132;
	private static final int SLOT = 30, SIGN = 14;
	private static final int GREY = 0x999999;

	private final Hero hero;
	private final Item a, b;

	public WndMerge(final Hero hero, Item first, Item second) {
		super();
		this.hero = hero;
		this.a = first;
		this.b = second;

		IconTitle title = new IconTitle(new VillagerSprite.Smith(), Tr.t("Merge items"));
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		float pos = text(Tr.t("Hand over two equal items and some gold, and get one back, improved."), title.bottom() + 4, 0xFFFFFF) + 1;

		final String why = Merge.blocked(a, b);
		final Item result = why == null ? Merge.result(a, b) : null;

		final boolean poor = why == null && Dungeon.gold < Merge.price(a, b);

		float x = (WIDTH - 3 * SLOT - 2 * SIGN) / 2f;
		slot(x, pos, a, new Runnable() { @Override public void run() { chooseFirst(); } });
		sign("+", x + SLOT, pos);
		slot(x + SLOT + SIGN, pos, b, new Runnable() { @Override public void run() { chooseSecond(); } });
		sign("=", x + 2 * SLOT + SIGN, pos);
		slot(x + 2 * (SLOT + SIGN), pos, result, new Runnable() {
			@Override public void run() { if (result != null) GameScene.show(new WndInfoItem(result)); }
		});
		pos += SLOT + 5;

		if (a == null) pos = text(Tr.t("You don't have two equal items."), pos, GREY);
		else if (result != null) {
			pos = text(Messages.titleCase(a.trueName()), pos, TITLE_COLOR);
			pos = row(Tr.t("Level"), "+" + result.trueLevel(), pos);
			if (Rarity.gradable(a)) pos = row(Tr.t("Grade"), Rarity.nameOf(Math.min(Rarity.MAX, result.rarity)), pos);
			if (result instanceof Weapon && ((Weapon) result).enchantment != null) pos = row(Tr.t("Enchantment"), ((Weapon) result).enchantment.name(), pos);
			int back = Merge.leftover(a, b);
			if (back > 0) pos = row(Tr.t("Returned"), back + " " + Fragments.nameOf(Fragments.kindOf(a)), pos);
			pos = row(Tr.t("Price"), Tr.t("%d gold (you have %d)", Merge.price(a, b), Dungeon.gold), pos, poor ? 0xFF6666 : 0x66EE66);
			if (clash()) pos = text(Tr.t("Only the first weapon's enchantment stays."), pos + 1, GREY);
			pos = text(Tr.t("Tap an item to change it."), pos + 1, GREY);
		} else pos = text(Tr.t("Tap an item to change it."), pos, GREY);

		RedButton merge = new RedButton(why != null ? why : poor ? Tr.t("Not enough gold.") : Tr.t("Merge"), 7) {
			@Override protected void onClick() {
				if (Merge.merge(hero, a, b) != null) {
					hide();
					//ainda há outra dupla: a janela volta com ela
					if (Merge.first(hero) != null) Merge.open(hero);
				}
			}
		};
		merge.enable(why == null && !poor);
		merge.setRect(0, pos, WIDTH, 18);
		add(merge);
		resize(WIDTH, (int) merge.bottom());
	}

	/** as duas têm encantamentos bons e diferentes: um deles se perde */
	private boolean clash() {
		if (!(a instanceof Weapon)) return false;
		Weapon x = (Weapon) a, y = (Weapon) b;
		return x.hasGoodEnchant() && y.hasGoodEnchant() && x.enchantment.getClass() != y.enchantment.getClass();
	}

	private void slot(float x, float y, Item item, final Runnable click) {
		WndBlacksmith.ItemButton slot = new WndBlacksmith.ItemButton() {
			@Override protected void onClick() { click.run(); }
		};
		slot.setRect(x, y, SLOT, SLOT);
		add(slot);
		if (item != null) slot.item(item);
	}

	private void sign(String s, float x, float y) {
		RenderedTextBlock t = PixelScene.renderTextBlock(s, 10);
		t.hardlight(TITLE_COLOR);
		t.setPos(x + (SIGN - t.width()) / 2f, y + (SLOT - t.height()) / 2f);
		PixelScene.align(t);
		add(t);
	}

	private float row(String label, String value, float pos) { return row(label, value, pos, TITLE_COLOR); }

	private float row(String label, String value, float pos, int color) {
		RenderedTextBlock l = PixelScene.renderTextBlock(label, 6);
		l.setPos(0, pos);
		add(l);
		RenderedTextBlock v = PixelScene.renderTextBlock(value, 6);
		v.maxWidth((int) (WIDTH - l.width() - 4));
		v.hardlight(color);
		v.setPos(WIDTH - v.width(), pos);
		PixelScene.align(v);
		add(v);
		return Math.max(l.bottom(), v.bottom()) + 2;
	}

	private float text(String s, float pos, int color) {
		RenderedTextBlock t = PixelScene.renderTextBlock(s, 6);
		t.maxWidth(WIDTH);
		t.hardlight(color);
		t.setPos(0, pos);
		add(t);
		return t.bottom() + 3;
	}

	private void chooseFirst() {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Merge which item?"); }
			@Override public Class<? extends Bag> preferredBag() { return Belongings.Backpack.class; }
			@Override public boolean itemSelectable(Item i) { return !Merge.mates(hero, i).isEmpty(); }
			@Override public void onSelect(Item i) {
				if (i == null) return;
				ArrayList<Item> mates = Merge.mates(hero, i);
				reopen(i, mates.contains(b) ? b : mates.get(0));
			}
		});
	}

	private void chooseSecond() {
		if (a == null) return;
		final ArrayList<Item> mates = Merge.mates(hero, a);
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Merge with which one?"); }
			@Override public Class<? extends Bag> preferredBag() { return Belongings.Backpack.class; }
			@Override public boolean itemSelectable(Item i) { return mates.contains(i); }
			@Override public void onSelect(Item i) { if (i != null) reopen(a, i); }
		});
	}

	private void reopen(Item first, Item second) {
		hide();
		GameScene.show(new WndMerge(hero, first, second));
	}
}
