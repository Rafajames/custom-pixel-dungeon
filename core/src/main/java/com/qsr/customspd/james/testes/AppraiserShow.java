package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.weapon.melee.Longsword;
import com.qsr.customspd.james.Appraiser;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndInfoItem;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

/**
 * Prévia do Avaliador (JAMES_VITRINE=avaliador): a conversa de avaliar. Mostra o aviso da opção oculta,
 * a ficha depois da 1ª avaliação (sem grau) e a ficha depois de a 2ª revelar o grau.
 */
public class AppraiserShow {

	public static final boolean ON = "avaliador".equals(System.getenv("JAMES_VITRINE"));

	private static int step = 0;

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static Longsword rareSword(Hero hero) {
		Longsword s = new Longsword();
		s.rarity = 2;
		s.collect();
		return s;
	}

	public static void frame(String dir) {
		Game.fixedStep = 1 / 30f;
		Hero hero = Dungeon.hero;
		step++;
		try {
			if (step == 1) {
				closeAll();
				Dungeon.gold = 500;
			}
			if (step == 3) {
				Longsword first = rareSword(hero);
				AutoTest.log("AVALIADOR primeira hint=" + Appraiser.firstAppraisal(first));
				Appraiser.askDeep(first);
			}
			if (step == 20) capture(dir + "/avaliador_4_aviso.png");
			if (step == 22) {
				closeAll();
				for (Item i : hero.belongings.backpack.items) {
					if (i instanceof Longsword && i.levelKnown && !i.gradeKnown) {
						GameScene.show(new WndInfoItem(i));
						break;
					}
				}
			}
			if (step == 40) capture(dir + "/avaliador_5_depois_da_primeira.png");
			if (step == 42) {
				closeAll();
				Longsword rare = rareSword(hero);
				Appraiser.firstAppraisal(rare);
				boolean rareOk = Appraiser.deepAppraisal(rare, hero);
				AutoTest.log("AVALIADOR raro revelado=" + rareOk + " grau=" + rare.rarity);
				Longsword common = new Longsword();
				common.collect();
				Appraiser.firstAppraisal(common);
				common.hint = 1; //alarme falso: a 2ª avaliação não acha nada e dá brinde
				int before = 0;
				for (Item i : hero.belongings.backpack.items) before += i.quantity();
				boolean commonOk = Appraiser.deepAppraisal(common, hero);
				AutoTest.log("AVALIADOR comum revelado=" + commonOk + " brinde=" + (sumItems(hero) > before));
				GameScene.show(new WndInfoItem(rare));
			}
			if (step == 60) capture(dir + "/avaliador_6_depois_da_segunda.png");
			if (step == 62) {
				closeAll();
				Game.fixedStep = 0;
				AutoTest.log("OK previa avaliador");
				AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa avaliador: " + e);
			AutoTest.finish();
		}
	}

	private static int sumItems(Hero hero) {
		int n = 0;
		for (Item i : hero.belongings.backpack.items) n += i.quantity();
		return n;
	}

	private static void capture(String path) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
