package com.qsr.customspd.james;

import com.qsr.customspd.Chrome;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.stones.Runestone;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.InventorySlot;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndInfoItem;
import com.qsr.customspd.windows.WndBag;
import com.watabou.noosa.Game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Menuzinho do próprio estilingue (James 22/12): tocar no estilingue abre só a munição, sem a mochila.
 * Primeiro a pedrinha (não gasta nada), depois as sementes e as pedras rúnicas que a Druida carrega.
 * Toque escolhe e depois o alvo; segure mostra o que a munição faz.
 * Feito no molde da janela da bolsa rápida do Shattered (WndQuickBag): fica logo acima da barra.
 */
public class WndSlingshot extends Window {

	private static final int BTN_W = 16, BTN_H = 20;

	private final Slingshot sling;
	private final Hero hero;

	public WndSlingshot(final Slingshot sling, final Hero hero) {
		super(0, 0, Chrome.get(Chrome.Type.TOAST_TR));
		this.sling = sling;
		this.hero = hero;
		if (WndBag.INSTANCE != null) WndBag.INSTANCE.hide();

		int maxWidth = PixelScene.landscape() ? 240 : 135;
		ArrayList<Item> ammo = ammoOf(hero);
		ArrayList<Item> slots = new ArrayList<>();
		slots.add(sling.new Pebble());
		slots.addAll(ammo);

		float width = 0, height = 0;
		int left = 0, top = 10;
		for (final Item item : slots) {
			InventorySlot slot = new InventorySlot(item) {
				@Override
				protected void onClick() {
					choose(item);
				}

				//a pedrinha não acaba: sem número nem força no canto
				@Override
				public void updateText() {
					super.updateText();
					if (this.item instanceof Slingshot.Pebble) {
						status.text("");
						extra.visible = false;
						level.visible = false;
					}
				}

				@Override
				protected boolean onLongClick() {
					Game.scene().addToFront(new WndInfoItem(item));
					return true;
				}

				@Override
				protected String hoverText() {
					return item.name();
				}
			};
			slot.showExtraInfo(false);
			slot.setRect(left, top, BTN_W, BTN_H);
			add(slot);
			width = Math.max(width, slot.right());
			height = Math.max(height, slot.bottom());
			left += BTN_W + 1;
			if (left + BTN_W > maxWidth) {
				left = 0;
				top += BTN_H + 1;
			}
		}

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(sling.name()), 8);
		title.hardlight(TITLE_COLOR);
		width = Math.max(width, title.width());
		title.setPos((width - title.width()) / 2f, (10 - title.height()) / 2f - 1);
		PixelScene.align(title);
		add(title);

		if (ammo.isEmpty()) {
			RenderedTextBlock none = PixelScene.renderTextBlock(Tr.t("No seeds or runestones."), 6);
			none.maxWidth((int) Math.max(width, 80));
			none.setPos(0, height + 2);
			add(none);
			width = Math.max(width, none.width());
			height = none.bottom();
		}

		resize((int) width, (int) height);
		//logo acima da barra, como a bolsa rápida
		offset(0, (int) (GameScene.uiCamera.height / 2 - 30 - height / 2));
	}

	/** escolheu a munição: fecha o menu e pede o alvo */
	public void choose(final Item item) {
		hide();
		if (item instanceof Slingshot.Pebble) {
			sling.execute(hero, Slingshot.AC_SHOOT);
		} else if (hero.belongings.contains(item)) {
			GameScene.selectCell(new CellSelector.Listener() {
				@Override public void onSelect(Integer target) {
					if (target != null) sling.shootAmmo(hero, item, target);
				}
				@Override public String prompt() { return Tr.t("Choose where to shoot"); }
			});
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
