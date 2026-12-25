package com.qsr.customspd.james;

import com.qsr.customspd.Chrome;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.SPDSettings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.stones.Runestone;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.IconButton;
import com.qsr.customspd.ui.QuickSlotButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.IconTitle;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndInfoItem;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Menuzinho do próprio estilingue (James 22/12), com as mesmas funções do Livro Sagrado do Clérigo:
 * um botão por munição (a pedrinha, as sementes e as pedras rúnicas, cada tipo na sua linha).
 * Toque atira; segure põe a munição no botão de ação do canto direito, para atirar de novo com um toque.
 * O botão "i" do canto troca para o modo que mostra o que cada munição faz.
 */
public class WndSlingshot extends Window {

	private static final int WIDTH = 120;
	private static final int BTN_SIZE = 20;
	private static final int PER_ROW = 5;

	private final Slingshot sling;
	private final Hero hero;

	public WndSlingshot(final Slingshot sling, final Hero hero) {
		this(sling, hero, false);
	}

	public WndSlingshot(final Slingshot sling, final Hero hero, final boolean info) {
		this.sling = sling;
		this.hero = hero;
		if (WndBag.INSTANCE != null) WndBag.INSTANCE.hide();

		IconTitle title;
		if (!info) title = new IconTitle(new ItemSprite(sling), Tr.t("Ammo: ") + sling.name());
		else title = new IconTitle(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO)), Tr.t("What each ammo does"));
		title.setRect(0, 0, WIDTH - 18, 0); //o botão "i" fica no canto
		add(title);

		IconButton btnInfo = new IconButton(info ? new ItemSprite(sling) : new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO))) {
			@Override
			protected void onClick() {
				GameScene.show(new WndSlingshot(sling, hero, !info));
				hide();
			}
		};
		btnInfo.setRect(WIDTH - 16, 0, 16, 16);
		add(btnInfo);

		ArrayList<Item> ammo = ammoOf(hero);
		String text = info ? Tr.t("Tap an ammo to see what it does.")
				: Tr.t("Tap an ammo to shoot it. Hold it to place it on the action button, in the right corner.");
		if (ammo.isEmpty()) text += "\n" + Tr.t("No seeds or runestones.");
		RenderedTextBlock msg = PixelScene.renderTextBlock(text, 6);
		msg.maxWidth(WIDTH);
		msg.setPos(0, title.bottom() + 4);
		add(msg);

		//uma linha para a pedrinha, depois as sementes e as pedras rúnicas (até 5 por linha)
		ArrayList<ArrayList<Item>> rows = new ArrayList<>();
		ArrayList<Item> first = new ArrayList<>();
		first.add(sling.new Pebble());
		rows.add(first);
		ArrayList<Item> seeds = new ArrayList<>(), stones = new ArrayList<>();
		for (Item i : ammo) (i instanceof Plant.Seed ? seeds : stones).add(i);
		addRows(rows, seeds);
		addRows(rows, stones);

		int top = (int) msg.bottom() + 4;
		for (int row = 0; row < rows.size(); row++) {
			if (row > 0) {
				top += BTN_SIZE + 2;
				ColorBlock sep = new ColorBlock(WIDTH, 1, 0xFF000000);
				sep.y = top;
				add(sep);
				top += 3;
			}
			ArrayList<Item> line = rows.get(row);
			int left = 2 + (WIDTH - line.size() * (BTN_SIZE + 4)) / 2;
			for (Item item : line) {
				AmmoButton btn = new AmmoButton(item, info);
				add(btn);
				btn.setRect(left, top, BTN_SIZE, BTN_SIZE);
				left += BTN_SIZE + 4;
			}
		}

		resize(WIDTH, top + BTN_SIZE);

		//no celular, a janela fica logo acima da barra, como a do Clérigo
		if (SPDSettings.interfaceSize() != 2) {
			offset(0, (int) (GameScene.uiCamera.height / 2 - 30 - height / 2));
		}
	}

	private static void addRows(ArrayList<ArrayList<Item>> rows, ArrayList<Item> kind) {
		for (int i = 0; i < kind.size(); i += PER_ROW)
			rows.add(new ArrayList<>(kind.subList(i, Math.min(kind.size(), i + PER_ROW))));
	}

	/** tocou na munição: fecha o menu e pede o alvo (a mira já aparece no último alvo, como no Livro Sagrado) */
	public void choose(final Item item) {
		hide();
		if (item instanceof Slingshot.Pebble) {
			sling.execute(hero, Slingshot.AC_SHOOT);
		} else if (hero.belongings.contains(item)) {
			Druid.aim(hero, item);
		} else {
			return;
		}
		if (GameScene.isCellSelecting() && Dungeon.quickslot.contains(sling)) {
			QuickSlotButton.useTargeting(Dungeon.quickslot.getSlot(sling));
		}
	}

	/** segurou a munição: ela vai para o botão de ação do canto direito (segurar a mesma de novo tira) */
	public void hold(final Item item) {
		hide();
		SlingQuick.of(hero).set(item);
	}

	private class AmmoButton extends IconButton {

		private final Item item;
		private final boolean info;
		private NinePatch bg;
		private BitmapText count;

		AmmoButton(Item item, boolean info) {
			super(new ItemSprite(item));
			this.item = item;
			this.info = info;
			bg = Chrome.get(Chrome.Type.TOAST);
			addToBack(bg);
			//a pedrinha não acaba: sem número
			if (!(item instanceof Slingshot.Pebble)) {
				count = new BitmapText(Integer.toString(item.quantity()), PixelScene.pixelFont);
				count.measure();
				add(count);
			}
			//a munição que já está no botão de ação fica mais clara
			SlingQuick q = hero.buff(SlingQuick.class);
			if (q != null && q.holds(item)) icon.brightness(1.5f);
		}

		@Override
		protected void layout() {
			super.layout();
			if (bg != null) {
				bg.size(width, height);
				bg.x = x;
				bg.y = y;
			}
			if (count != null) {
				count.x = x + width - count.width() - 1;
				count.y = y + height - count.baseLine() - 1;
				PixelScene.align(count);
			}
		}

		@Override
		protected void onClick() {
			if (info) {
				GameScene.show(new WndInfoItem(item));
				return;
			}
			choose(item);
		}

		@Override
		protected boolean onLongClick() {
			if (info) return false;
			hold(item);
			return true;
		}

		@Override
		protected String hoverText() {
			return "_" + item.name() + "_";
		}
	}

	/** as sementes e as pedras rúnicas da mochila e da bolsa de sementes, sementes primeiro */
	public static ArrayList<Item> ammoOf(Hero hero) {
		ArrayList<Item> list = new ArrayList<>();
		if (hero == null) return list;
		for (Item i : hero.belongings) {
			if (!(i instanceof Bag) && Druid.isAmmo(i)) list.add(i);
		}
		Collections.sort(list, new Comparator<Item>() {
			@Override
			public int compare(Item a, Item b) {
				int ka = a instanceof Plant.Seed ? 0 : a instanceof Runestone ? 1 : 2;
				int kb = b instanceof Plant.Seed ? 0 : b instanceof Runestone ? 1 : 2;
				if (ka != kb) return ka - kb;
				return a.name().compareTo(b.name());
			}
		});
		return list;
	}
}
