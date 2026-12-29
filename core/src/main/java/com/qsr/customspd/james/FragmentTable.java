package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.ClothArmor;
import com.qsr.customspd.items.armor.LeatherArmor;
import com.qsr.customspd.items.armor.MailArmor;
import com.qsr.customspd.items.armor.PlateArmor;
import com.qsr.customspd.items.armor.ScaleArmor;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.ItemSlot;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.ScrollPane;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Tabela de quantos fragmentos cada item rende: um botão por tipo e, embaixo, o que o herói carrega
 * e todos os itens do tipo. Aparece no diário, na bancada, na forja e no próprio fragmento.
 */
public class FragmentTable extends Component {

	private static final int BTN = 18, ROW = 18, GREY = 0x999999;

	private static int last = Fragments.WEAPON;

	private RedButton[] tabs;
	private ScrollPane list;
	private float y0;

	public static void select(int kind) { last = kind; }

	/** mostra o tipo pedido (quando a tabela já está aberta) */
	public void show(int kind) {
		last = kind;
		if (list != null && list.content() != null) fill();
	}

	@Override
	protected void createChildren() {
		tabs = new RedButton[Fragments.KINDS];
		for (int k = 0; k < tabs.length; k++) {
			final int kind = k;
			tabs[k] = new RedButton("") {
				@Override protected void onClick() {
					last = kind;
					list.scrollTo(0, 0);
					FragmentTable.this.fill();
				}
			};
			tabs[k].icon(new ItemSprite(Fragments.imageOf(k), null));
			add(tabs[k]);
		}
		list = new ScrollPane(new Component());
		add(list);
	}

	@Override
	protected void layout() {
		super.layout();
		float w = width / tabs.length;
		for (int k = 0; k < tabs.length; k++) {
			tabs[k].setRect(x + k * w, y, w, BTN);
			PixelScene.align(tabs[k]);
		}
		list.setRect(x, y + BTN + 1, width, height - BTN - 1);
		fill();
	}

	private void fill() {
		for (int k = 0; k < tabs.length; k++) tabs[k].alpha(k == last ? 1f : 0.45f);
		Component c = list.content();
		c.clear();
		y0 = 3;
		int have = Dungeon.hero == null ? 0 : Fragments.count(Dungeon.hero, last);
		title(c, Messages.titleCase(Fragments.nameOf(last)) + ": " + have);
		text(c, Fragments.useOf(last) + " " + Tr.t("%d of them give +1 to an item, anywhere.", Fragments.PER_UPGRADE) + " " + Tr.t("When dismantling, each +1 of the item adds %d.", SalvageBench.PER_LEVEL));
		if (last != Fragments.RING) {
			title(c, Tr.t("Extra by grade"));
			for (int g = 1; g <= Rarity.MAX; g++) row(c, new ItemSprite(Fragments.imageOf(last), new ItemSprite.Glowing(Rarity.color(g))), Rarity.nameOf(g), "+" + SalvageBench.GRADE[g], Rarity.color(g));
			line(c, y0);
			y0 += 4;
			text(c, Tr.t("Items you forged also return half of the fragments spent."));
		}

		ArrayList<Item> mine = new ArrayList<>();
		if (Dungeon.hero != null) for (Item i : Dungeon.hero.belongings.backpack) {
			if (Fragments.kindOf(i) == last && SalvageBench.canSalvage(i)) mine.add(i);
		}
		if (!mine.isEmpty()) {
			title(c, Tr.t("In your backpack"));
			for (Item i : mine) row(c, new ItemSprite(i), i.title(), SalvageBench.shown(i), ItemSlot.UPGRADED);
		}

		title(c, Tr.t("All, without improvements"));
		if (last == Fragments.WAND) {
			row(c, new ItemSprite(GeneralAsset.WAND_HOLDER, null), Tr.t("any wand"), SalvageBench.WAND + "", 0xFFFFFF);
		} else if (last == Fragments.RING) {
			row(c, new ItemSprite(GeneralAsset.RING_HOLDER, null), Tr.t("any ring"), SalvageBench.RING + "", 0xFFFFFF);
		} else {
			for (Item i : last == Fragments.ARMOR ? armors() : weapons()) row(c, new ItemSprite(i), i.name(), SalvageBench.value(i) + "", 0xFFFFFF);
			if (last == Fragments.WEAPON) row(c, new ItemSprite(GeneralAsset.MISSILE_HOLDER, null), Tr.t("thrown weapons (the whole stack)"), "1", 0xFFFFFF);
		}
		c.setSize(width, y0);
		list.setRect(list.left(), list.top(), list.width(), list.height()); //refaz a barra de rolagem
	}

	private static ArrayList<Item> weapons() {
		ArrayList<Item> out = new ArrayList<>();
		for (Generator.Category tier : Generator.wepTiers) {
			for (Class<?> type : tier.classes) if (type != MagesStaff.class) addNew(out, type);
		}
		for (Class<?> type : Weapons.ALL) addNew(out, type);
		//da que rende menos para a que rende mais; dentro disso, na ordem da categoria
		Collections.sort(out, new Comparator<Item>() {
			@Override public int compare(Item a, Item b) { return SalvageBench.value(a) - SalvageBench.value(b); }
		});
		return out;
	}

	private static void addNew(ArrayList<Item> out, Class<?> type) {
		for (Item i : out) if (i.getClass() == type) return;
		Object item = Reflection.newInstance(type);
		if (item instanceof MeleeWeapon && !((Item) item).unique) out.add((Item) item);
	}

	private static ArrayList<Item> armors() {
		ArrayList<Item> out = new ArrayList<>();
		Collections.addAll(out, new ClothArmor(), new LeatherArmor(), new MailArmor(), new ScaleArmor(), new PlateArmor(),
				new FrostArmor(), new AncestralArmor(), new StormArmor(), new VampireArmor());
		return out;
	}

	private void line(Component c, float at) {
		ColorBlock line = new ColorBlock(width, 1, 0xFF222222);
		line.y = at;
		c.add(line);
	}

	private void title(Component c, String s) {
		if (y0 > 3) line(c, y0);
		RenderedTextBlock t = PixelScene.renderTextBlock(s, 9);
		t.maxWidth((int) width);
		t.hardlight(Window.TITLE_COLOR);
		t.setPos((width - t.width()) / 2f, y0 + 5);
		PixelScene.align(t);
		c.add(t);
		y0 = t.bottom() + 5;
	}

	private void text(Component c, String s) {
		RenderedTextBlock t = PixelScene.renderTextBlock(s, 6);
		t.maxWidth((int) width - 4);
		t.hardlight(GREY);
		t.setPos(2, y0);
		c.add(t);
		y0 = t.bottom() + 6;
	}

	private void row(Component c, ItemSprite icon, String name, String value, int color) {
		line(c, y0);
		icon.x = (16 - icon.width()) / 2f;
		icon.y = y0 + 1 + (ROW - 1 - icon.height()) / 2f;
		PixelScene.align(icon);
		c.add(icon);
		RenderedTextBlock v = PixelScene.renderTextBlock(value, 7);
		v.hardlight(color);
		v.setPos(width - v.width() - 5, y0 + (ROW - v.height()) / 2f);
		PixelScene.align(v);
		c.add(v);
		RenderedTextBlock n = PixelScene.renderTextBlock(Messages.titleCase(name), 7);
		n.maxWidth((int) (v.left() - 20));
		n.setPos(18, y0 + Math.max(1, (ROW - n.height()) / 2f));
		PixelScene.align(n);
		c.add(n);
		y0 += Math.max(ROW, n.height() + 3);
	}
}
