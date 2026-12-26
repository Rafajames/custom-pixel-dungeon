package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.weapon.melee.Longsword;
import com.qsr.customspd.james.Appraiser;
import com.qsr.customspd.james.Rarity;
import com.qsr.customspd.james.WndShop;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ShopkeeperSprite;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndInfoItem;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

import java.util.ArrayList;

/**
 * Prévia do Avaliador (teste automático com JAMES_VITRINE=avaliador): fotografa a janela da loja com os
 * preços, o menu do avaliador e a ficha de uma espada ainda não identificada (sem o grau).
 */
public class AppraiserShow {

	public static final boolean ON = "avaliador".equals(System.getenv("JAMES_VITRINE"));

	private static int step = 0;
	private static Appraiser appraiser;

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static <T extends Item> T give(T item, int rarity, boolean known) {
		if (known) item.identify();
		item.rarity = rarity;
		item.collect();
		return item;
	}

	public static void frame(String dir) {
		Game.fixedStep = 1 / 30f;
		Hero hero = Dungeon.hero;
		step++;
		try {
			if (step == 1) {
				closeAll();
				Dungeon.gold = 500;
				appraiser = Appraiser.resident();
				give(new Longsword(), 2, true);
				give(new Longsword(), 2, false);
			}
			if (step == 5) {
				closeAll();
				final ArrayList<WndShop.Entry> list = new ArrayList<>();
				for (final Item item : new ArrayList<>(appraiser.stockList())) {
					list.add(new WndShop.Entry(item, Appraiser.sellPrice(item), false, () -> {}));
				}
				GameScene.show(new WndShop(new WndShop.Shop() {
					@Override public String title() { return Tr.t("Appraiser"); }
					@Override public com.watabou.noosa.Image icon() { return new ShopkeeperSprite(); }
					@Override public ArrayList<WndShop.Entry> entries() { return list; }
					@Override public void sell() {}
					@Override public void caught() {}
				}, 0, -1));
			}
			if (step == 30) capture(dir + "/avaliador_1_loja.png");
			if (step == 32) {
				closeAll();
				GameScene.show(new WndOptions(Tr.t("Appraiser"), Tr.t("What do you need?"),
						Tr.t("Appraise an item"), Tr.t("Buy"), Tr.t("Sell"), Tr.t("Nothing")));
			}
			if (step == 50) capture(dir + "/avaliador_2_menu.png");
			if (step == 52) {
				closeAll();
				for (Item i : new ArrayList<>(hero.belongings.backpack.items)) {
					if (i instanceof Longsword && !i.isIdentified()) {
						GameScene.show(new WndInfoItem(i));
						break;
					}
				}
			}
			if (step == 70) capture(dir + "/avaliador_3_sem_grau.png");
			if (step == 72) {
				closeAll();
				AutoTest.log("OK previa avaliador");
				Game.fixedStep = 0;
				AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa avaliador: " + e);
			AutoTest.finish();
		}
	}

	private static void capture(String path) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
