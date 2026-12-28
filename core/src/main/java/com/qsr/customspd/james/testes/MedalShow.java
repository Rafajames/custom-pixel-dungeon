package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Badges;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.items.armor.ClassArmor;
import com.qsr.customspd.items.armor.ClothArmor;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.BadgesGrid;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndInfoItem;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Bundle;

import java.util.HashSet;

/**
 * Armadura da coroa e medalha de vitória de cada personagem (27/12). A conferência roda em todo teste; a vitrine
 * "medalhas" grava a ficha das cinco armaduras novas e a tela de medalhas.
 */
public class MedalShow {

	public static final boolean ON = "medalhas".equals(System.getenv("JAMES_VITRINE"));
	private static final HeroClass[] NEW = {HeroClass.FIGHTER, HeroClass.ARCHER, HeroClass.SPECTRAL, HeroClass.SUMMONER, HeroClass.DRUID, HeroClass.ALCHEMIST};

	private static int step = 0;

	private static void log(boolean good, String what) {
		AutoTest.log((good ? "OK" : "FALHA") + " medalhas: " + what);
	}

	/** cada personagem recebe só a medalha dele, e a armadura da coroa tem desenho e nome próprios, também depois de gravada */
	public static void check(boolean keep) {
		Hero hero = Dungeon.hero;
		HeroClass before = hero.heroClass;
		HashSet<Badges.Badge> had = Badges.allUnlocked();
		HashSet<Asset> images = new HashSet<>();
		HashSet<String> names = new HashSet<>();
		int armors = 0;
		try {
			for (HeroClass c : HeroClass.values()) {
				hero.heroClass = c;
				if (c != HeroClass.CLERIC) {
					armors++;
					ClassArmor armor = ClassArmor.upgrade(hero, new ClothArmor());
					Bundle b = new Bundle();
					b.put("a", armor);
					ClassArmor back = (ClassArmor) b.get("a");
					images.add(back.image());
					names.add(back.name());
					if (back.image() != armor.image()) log(false, "armor changes after saving " + c);
				}
				HashSet<Badges.Badge> old = Badges.allUnlocked();
				for (Badges.Badge x : old) if (x.name().startsWith("VICTORY_")) Badges.disown(x);
				Badges.validateVictory();
				String got = "";
				for (Badges.Badge x : Badges.allUnlocked()) if (x.name().startsWith("VICTORY_")) got += x.name();
				String want = c == HeroClass.CLERIC ? "" : "VICTORY_" + c.name();
				if (!got.equals(want)) log(false, c + " got '" + got + "'");
				for (Badges.Badge x : old) Badges.unlock(x);
			}
			log(images.size() == armors, "armors with their own art " + images.size() + "/" + armors);
			log(names.size() == armors, "armors with their own name " + names);
			log(Badges.isUnlocked(Badges.Badge.VICTORY_ALCHEMIST), "last medal granted");
		} finally {
			hero.heroClass = before;
			if (!keep) for (Badges.Badge x : Badges.allUnlocked()) if (!had.contains(x)) Badges.disown(x);
		}
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void grid() {
		int w = PixelScene.uiCamera.width - 12, h = PixelScene.uiCamera.height - 30;
		Window win = new Window();
		win.resize(w, h);
		BadgesGrid g = new BadgesGrid(true);
		win.add(g);
		g.setRect(0, 0, w, h);
		GameScene.show(win);
	}

	public static void frame(String dir) {
		step++;
		Hero hero = Dungeon.hero;
		try {
			if (step == 1) check(false);
			int i = (step - 2) / 20, at = (step - 2) % 20;
			if (step >= 2 && i < NEW.length) {
				if (at == 0) {
					closeAll();
					hero.heroClass = NEW[i];
					GameScene.show(new WndInfoItem(ClassArmor.upgrade(hero, new ClothArmor())));
				}
				if (at == 15) capture(dir + "/armadura_" + NEW[i] + ".png");
			}
			if (step == 130) { closeAll(); grid(); }
			if (step == 145) capture(dir + "/medalhas_apagadas.png");
			if (step == 150) { closeAll(); check(true); }
			if (step == 400) grid();
			if (step == 415) {
				capture(dir + "/medalhas_ganhas.png");
				AutoTest.log("OK previa medalhas");
				AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa medalhas: " + e);
			AutoTest.finish();
		}
	}

	private static void capture(String path) {
		Pixmap p = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(path), p, -1, true);
		p.dispose();
	}
}
