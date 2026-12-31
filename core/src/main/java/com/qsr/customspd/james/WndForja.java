package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Belongings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.IconTitle;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndBlacksmith;
import com.watabou.noosa.ColorBlock;

/**
 * Janela da Forja: o item escolhido, de onde vem o dano dele (peça por peça), o próximo grau
 * com o que ele dá, o custo, e o botão Forjar.
 */
public class WndForja extends Window {

	private static final int WIDTH = 132;
	private static final int SLOT = 26;
	private static final int GOOD = 0x66EE66, BAD = 0xFF6666, GREY = 0x999999;

	private final Hero hero;
	private final Item item;

	public WndForja(final Hero hero, Item chosen) {
		super();
		this.hero = hero;
		this.item = chosen;

		IconTitle title = new IconTitle(new VillagerSprite.Smith(), Tr.t("Blacksmith's Forge"));
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		float pos = title.bottom() + 4;

		//o item e o botão de trocar
		WndBlacksmith.ItemButton slot = new WndBlacksmith.ItemButton() {
			@Override protected void onClick() { choose(); }
		};
		slot.setRect(0, pos, SLOT, SLOT);
		add(slot);
		if (item != null) slot.item(item);

		RenderedTextBlock name = PixelScene.renderTextBlock(item == null ? Tr.t("No item") : item.title(), 7);
		name.maxWidth(WIDTH - SLOT - 4);
		name.hardlight(item == null ? GREY : Rarity.color(Math.min(Rarity.MAX, Rarity.shown(item))));
		name.setPos(SLOT + 4, pos + 1);
		add(name);
		RenderedTextBlock hint = PixelScene.renderTextBlock(item == null ? Tr.t("Tap the square to choose.")
				: !Rarity.gradable(item) || !Rarity.known(item) ? Tr.t("Tap the item to change it.")
				: Tr.t("Grade ") + Rarity.nameOf(Math.min(Rarity.MAX, item.rarity)) + Tr.t(". Tap the item to change it."), 6);
		hint.maxWidth(WIDTH - SLOT - 4);
		hint.hardlight(GREY);
		hint.setPos(SLOT + 4, name.bottom() + 2);
		add(hint);
		pos = Math.max(pos + SLOT, hint.bottom()) + 5;

		if (item == null) {
			resize(WIDTH, (int) pos);
			return;
		}

		//anel: não tem grau nem dano próprio, só ganha +1
		if (!Rarity.gradable(item)) {
			pos = header(Tr.t("Improvement"), pos);
			pos = text(Tr.t("This item has no grade. Its fragments give it +1."), pos, 6, 0xFFFFFF);
			resize(WIDTH, (int) improvement(pos));
			return;
		}

		//grau ainda escondido: nada aqui pode entregar a resposta
		if (!Rarity.known(item)) {
			pos = text(Forja.unknown(item), pos, 6, 0xFFFFFF);
			resize(WIDTH, (int) improvement(pos));
			return;
		}

		//de onde vem o dano
		pos = header(item instanceof Armor ? Tr.t("Where the blocking comes from") : Tr.t("Where the damage comes from"), pos);
		if (!item.studied) pos = text(Tr.t("Read a Scroll of Identify or pay for an appraisal to see the details."), pos, 6, GREY);
		else for (Forja.Line l : Forja.explain(hero, item)) {
			//texto comprido (o poder do grau) vai numa linha inteira
			if (l.value.length() > 16) pos = text(l.label + ": " + l.value + ".", pos, 6, 0xFFFFFF);
			else pos = row(l.label, l.value, pos, l.total);
		}
		pos += 3;

		//próximo grau
		if (item.rarity >= Rarity.MAX) {
			pos = header(Tr.t("Highest grade"), pos);
			pos = text(Tr.t("This item is already Legendary. It can still get +1, with fragments or Scrolls of Upgrade."), pos, 6, 0xFFFFFF);
		} else {
			int next = item.rarity + 1;
			pos = header(Tr.t("Next grade: ") + Rarity.nameOf(next), pos);
			pos = text(Rarity.perk(item, next) + ".", pos, 6, 0xFFFFFF);
			int have = Forja.fragments(hero, item), cost = Forja.cost(item);
			int deep = Dungeon.deepestNumber(), need = Forja.depth(item);
			pos = row(com.qsr.customspd.messages.Messages.titleCase(Fragments.nameOf(Fragments.kindOf(item))), have + Tr.t(" (needs ") + cost + ")", pos, false, have >= cost ? GOOD : BAD);
			pos = row(Tr.t("Deepest floor"), deep + Tr.t(" (needs ") + need + ")", pos, false, deep >= need ? GOOD : BAD);
			if (item instanceof com.qsr.customspd.items.weapon.melee.MagesStaff) {
				pos = text(Tr.t("The staff returns with 30% of its level; the wand is fully charged."), pos, 6, GREY);
			}
			pos += 2;
			final String why = Forja.blocked(hero, item);
			RedButton forge = new RedButton(why == null ? Tr.t("Forge ##forjar") + Rarity.nameOf(next) : why, 7) {
				@Override protected void onClick() {
					if (Forja.forge(hero, item)) reopen(item);
				}
			};
			forge.enable(why == null);
			forge.setRect(0, pos, WIDTH, 18);
			add(forge);
			pos = forge.bottom() + 2;
		}
		resize(WIDTH, (int) improvement(pos));
	}

	/** os dois botões de baixo: +1 com fragmentos e a tabela */
	private float improvement(float pos) {
		final int kind = Fragments.kindOf(item);
		if (!Rarity.gradable(item)) {
			int have = Forja.fragments(hero, item);
			pos = row(com.qsr.customspd.messages.Messages.titleCase(Fragments.nameOf(kind)), have + Tr.t(" (needs ") + Fragments.PER_UPGRADE + ")", pos, false, have >= Fragments.PER_UPGRADE ? GOOD : BAD) + 2;
		}
		float half = (WIDTH - 2) / 2f;
		if (Fragments.improvable(item)) {
			RedButton plus = new RedButton(Tr.t("+1 (%d fragments)", Fragments.PER_UPGRADE), 6) {
				@Override protected void onClick() {
					if (Fragments.improve(hero, item)) reopen(item);
				}
			};
			plus.enable(Forja.fragments(hero, item) >= Fragments.PER_UPGRADE);
			plus.setRect(0, pos, half, 16);
			add(plus);
		}
		RedButton table = new RedButton(Tr.t("Fragment table"), 6) {
			@Override protected void onClick() { GameScene.show(new WndFragments(kind)); }
		};
		boolean alone = !Fragments.improvable(item);
		table.setRect(alone ? 0 : half + 2, pos, alone ? WIDTH : half, 16);
		add(table);
		final java.util.ArrayList<Item> mates = Merge.mates(hero, item);
		if (mates.isEmpty()) return table.bottom();
		//arma repetida: atalho para juntar as duas
		RedButton merge = new RedButton(Tr.t("Merge with an equal weapon"), 6) {
			@Override protected void onClick() {
				hide();
				GameScene.show(new WndMerge(hero, item, mates.get(0)));
			}
		};
		merge.setRect(0, table.bottom() + 2, WIDTH, 16);
		add(merge);
		return merge.bottom();
	}

	private float header(String label, float pos) {
		ColorBlock line = new ColorBlock(WIDTH, 1, 0xFF222222);
		line.y = pos;
		add(line);
		RenderedTextBlock txt = PixelScene.renderTextBlock(label, 7);
		txt.hardlight(Window.TITLE_COLOR);
		txt.setPos(0, pos + 3);
		add(txt);
		return txt.bottom() + 3;
	}

	private float row(String label, String value, float pos, boolean total) {
		return row(label, value, pos, total, total ? Window.TITLE_COLOR : 0xFFFFFF);
	}

	private float row(String label, String value, float pos, boolean total, int color) {
		RenderedTextBlock l = PixelScene.renderTextBlock(label, 6);
		l.maxWidth((int) (WIDTH * 0.58f));
		if (total) l.hardlight(Window.TITLE_COLOR);
		l.setPos(0, pos);
		add(l);
		RenderedTextBlock v = PixelScene.renderTextBlock(value, 6);
		v.maxWidth((int) (WIDTH * 0.42f) - 2);
		v.hardlight(color);
		v.setPos(WIDTH - v.width(), pos);
		PixelScene.align(v);
		add(v);
		return Math.max(l.bottom(), v.bottom()) + 2;
	}

	private float text(String s, float pos, int size, int color) {
		RenderedTextBlock t = PixelScene.renderTextBlock(s, size);
		t.maxWidth(WIDTH);
		t.hardlight(color);
		t.setPos(0, pos);
		add(t);
		return t.bottom() + 3;
	}

	private void choose() {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Forge what?"); }
			@Override public Class<? extends Bag> preferredBag() { return Belongings.Backpack.class; }
			@Override public boolean itemSelectable(Item i) { return Forja.accepts(i); }
			@Override public void onSelect(Item i) { if (i != null) reopen(i); }
		});
	}

	private void reopen(Item i) {
		hide();
		GameScene.show(new WndForja(hero, i));
	}
}
