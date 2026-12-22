package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.IconTitle;
import com.qsr.customspd.windows.WndBlacksmith;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/** Janela de compra das lojas e do mercador viajante: itens com ícone e preço; fica aberta após comprar. */
public class WndShop extends Window {

	public static class Entry {
		public final Item item;
		public final int price;
		public final boolean exclusive;
		public final Runnable bought;
		public Entry(Item item, int price, boolean exclusive, Runnable bought) {
			this.item = item; this.price = price; this.exclusive = exclusive; this.bought = bought;
		}
	}

	public interface Shop {
		String title();
		Image icon();
		ArrayList<Entry> entries();
		/** abre a venda de itens do jogador; null se não compra */
		void sell();
		/** pego roubando: o vendedor foge */
		void caught();
	}

	/** multiplicador do jogo original: sobe a cada chefe (a cada 5 andares) */
	public static int regionMultiplier() {
		int layout = 1;
		try {
			layout = Dungeon.layout.getDungeon().get(Dungeon.levelName).getPriceMultiplier();
		} catch (Exception e) {
			com.watabou.noosa.Game.reportException(e);
		}
		return Math.max(layout, Dungeon.depth / 5 + 1);
	}

	/** preço pela região, como as lojas do jogo original */
	public static int scale(int price) {
		return price * regionMultiplier();
	}

	private static final int COLS = 5, ROWS = 3, SLOT = 22, GAP = 2;
	private static final int WIDTH = COLS * (SLOT + GAP) - GAP;

	/** a loja desta janela (o jogador de testes compra por aqui) */
	public final Shop shop;

	public WndShop(final Shop shop, final int page, final int selected) {
		super();
		this.shop = shop;
		final ArrayList<Entry> list = shop.entries();

		IconTitle title = new IconTitle(shop.icon(), shop.title());
		title.setRect(0, 0, WIDTH, 0);
		add(title);

		RenderedTextBlock gold = PixelScene.renderTextBlock(Tr.t("Your gold: ") + Dungeon.gold, 6);
		gold.hardlight(0xFFE680);
		gold.setPos(0, title.bottom() + 2);
		add(gold);

		float top = gold.bottom() + 3;
		RedButton buyTab = new RedButton(Tr.t("Buy"), 7);
		buyTab.textColor(TITLE_COLOR);
		buyTab.setRect(0, top, WIDTH / 2f - 1, 14);
		add(buyTab);
		RedButton sellTab = new RedButton(Tr.t("Sell"), 7) {
			@Override
			protected void onClick() {
				hide();
				shop.sell();
			}
		};
		sellTab.setRect(WIDTH / 2f + 1, top, WIDTH / 2f - 1, 14);
		add(sellTab);
		top = sellTab.bottom() + 3;

		int perPage = COLS * ROWS;
		int pages = Math.max(1, (list.size() + perPage - 1) / perPage);
		final int pg = Math.min(page, pages - 1);

		if (list.isEmpty()) {
			RenderedTextBlock none = PixelScene.renderTextBlock(Tr.t("You have nothing left to sell."), 6);
			none.maxWidth(WIDTH);
			none.setPos(0, top + 4);
			add(none);
			resize(WIDTH, (int) none.bottom() + 4);
			return;
		}

		for (int i = pg * perPage; i < Math.min(list.size(), (pg + 1) * perPage); i++) {
			final int idx = i;
			final Entry e = list.get(i);
			int k = i - pg * perPage;
			float x = (k % COLS) * (SLOT + GAP);
			float y = top + (k / COLS) * (SLOT + 9);
			WndBlacksmith.ItemButton b = new WndBlacksmith.ItemButton() {
				@Override
				protected void onClick() {
					hide();
					GameScene.show(new WndShop(shop, pg, idx));
				}
			};
			b.setRect(x, y, SLOT, SLOT);
			add(b);
			b.item(e.item);
			RenderedTextBlock price = PixelScene.renderTextBlock(String.valueOf(e.price), 5);
			price.hardlight(e.exclusive ? 0xC880FF : (Dungeon.gold >= e.price ? 0xFFE680 : 0xCC6666));
			price.setPos(x + (SLOT - price.width()) / 2f, y + SLOT + 1);
			add(price);
		}
		int rows = Math.min(ROWS, (list.size() - pg * perPage + COLS - 1) / COLS);
		top += rows * (SLOT + 9);

		if (pages > 1) {
			RedButton prev = new RedButton("<", 7) {
				@Override protected void onClick() { hide(); GameScene.show(new WndShop(shop, Math.max(0, pg - 1), -1)); }
			};
			prev.setRect(0, top, 20, 12);
			prev.enable(pg > 0);
			add(prev);
			RedButton next = new RedButton(">", 7) {
				@Override protected void onClick() { hide(); GameScene.show(new WndShop(shop, pg + 1, -1)); }
			};
			next.setRect(WIDTH - 20, top, 20, 12);
			next.enable(pg < pages - 1);
			add(next);
			RenderedTextBlock pl = PixelScene.renderTextBlock((pg + 1) + "/" + pages, 6);
			pl.setPos((WIDTH - pl.width()) / 2f, top + 2);
			add(pl);
			top += 14;
		}

		if (selected >= 0 && selected < list.size()) {
			final Entry e = list.get(selected);
			String d = e.item.desc();
			if (d.length() > 180) d = d.substring(0, 177) + "...";
			RenderedTextBlock info = PixelScene.renderTextBlock(6);
			info.text("_" + e.item.title() + "_ - " + e.price + Tr.t(" gold##ouro") + (e.exclusive ? Tr.t("\nExclusive to the traveling merchant.") : "") + "\n" + d);
			info.maxWidth(WIDTH);
			info.setPos(0, top + 2);
			add(info);
			top = info.bottom() + 3;
			RedButton buy = new RedButton(Tr.t("Buy for ") + e.price, 7) {
				@Override
				protected void onClick() {
					if (Dungeon.gold < e.price) {
						GLog.w(Tr.t("Not enough gold."));
						return;
					}
					Dungeon.gold -= e.price;
					e.bought.run();
					if (!e.item.collect()) Dungeon.level.drop(e.item, Dungeon.hero.pos).sprite.drop();
					Sample.INSTANCE.play(Assets.Sounds.GOLD);
					GLog.p(Tr.t("You bought: ") + e.item.title());
					Item.updateQuickslot();
					hide();
					GameScene.show(new WndShop(shop, pg, -1));
				}
			};
			buy.setRect(0, top, WIDTH, 16);
			buy.enable(Dungeon.gold >= e.price);
			add(buy);
			top = buy.bottom();
			//Bracelete do Mestre Ladrão: roubar pelo valor do item (preço sem o aumento da região)
			final com.qsr.customspd.items.artifacts.MasterThievesArmband.Thievery thievery =
					Dungeon.hero.buff(com.qsr.customspd.items.artifacts.MasterThievesArmband.Thievery.class);
			final int value = Math.max(1, e.price / (5 * regionMultiplier()));
			if (thievery != null && !thievery.isCursed() && thievery.chargesToUse(value) > 0) {
				int chance = Math.min(100, Math.round(thievery.stealChance(value) * 100));
				RedButton steal = new RedButton(Tr.t("Steal: ") + chance + "% (" + thievery.chargesToUse(value) + Tr.t(" charges)"), 7) {
					@Override
					protected void onClick() {
						hide();
						if (thievery.steal(e.item, value)) {
							e.bought.run();
							if (!e.item.collect()) Dungeon.level.drop(e.item, Dungeon.hero.pos).sprite.drop();
							Item.updateQuickslot();
							GameScene.show(new WndShop(shop, pg, -1));
						} else {
							GLog.n(Tr.t("Caught stealing! The seller runs away with their goods."));
							shop.caught();
						}
					}
				};
				steal.setRect(0, top + 2, WIDTH, 16);
				add(steal);
				top = steal.bottom();
			}
		} else {
			RenderedTextBlock hint = PixelScene.renderTextBlock(Tr.t("Tap an item to see it and buy it."), 6);
			hint.maxWidth(WIDTH);
			hint.setPos(0, top + 2);
			add(hint);
			top = hint.bottom();
		}
		resize(WIDTH, (int) top + 2);
	}
}
