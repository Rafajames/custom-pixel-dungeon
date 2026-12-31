package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.IconTitle;

import java.util.ArrayList;

/**
 * Runa de Teleporte cheia, com as 10 cargas (James, 26/12): escolher uma vila já aberta e ir direto, só de ida, ou usar
 * uma carga neste andar. Quem foi volta a descer pelo portal da vila, que leva ao andar mais fundo já alcançado.
 */
public class WndRuneTown extends Window {

	private static final int WIDTH = 124, ROW = 15;

	public WndRuneTown(final TeleportRune rune, final Hero hero) {
		super();
		IconTitle title = new IconTitle(new ItemSprite(rune), Tr.t("Full rune"));
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		RenderedTextBlock text = PixelScene.renderTextBlock(Tr.t("Use it as always, for 1 charge. If you want, it can also take you to a town: that spends all 10 charges, one way."), 6);
		text.maxWidth(WIDTH);
		text.setPos(0, title.bottom() + 2);
		add(text);
		float y = text.bottom() + 3;
		//a ida à vila é só uma opção (James, 27/12): o uso comum vem primeiro, e fechar não gasta nada
		RedButton here = new RedButton(Tr.t("Teleport on this floor"), 7) {
			@Override
			protected void onClick() {
				hide();
				rune.choosePlace(hero);
			}
		};
		here.setRect(0, y, WIDTH, ROW);
		add(here);
		y += ROW + 1;
		for (final int town : towns()) {
			RedButton go = new RedButton(Tr.t(Towns.NAMES[town]), 7) {
				@Override
				protected void onClick() {
					hide();
					rune.toTown(hero, town);
				}
			};
			go.textColor(0x9FD8FF);
			go.setRect(0, y, WIDTH, ROW);
			add(go);
			y += ROW + 1;
		}
		RedButton close = new RedButton(Tr.t("Not now"), 7) {
			@Override
			protected void onClick() { hide(); }
		};
		close.setRect(0, y, WIDTH, ROW);
		add(close);
		resize(WIDTH, (int) close.bottom());
	}

	/** vilas abertas, menos aquela em que o herói está; nenhuma durante a luta com um chefe ou fora do caminho normal */
	public static ArrayList<Integer> towns() {
		ArrayList<Integer> open = new ArrayList<>();
		if (Dungeon.level == null || !Regions.fits() || Portal.closed()) return open;
		//a vila inicial é sempre "trancada" no mapa: ali a viagem vale, menos na luta com Sir Aldric
		if (Dungeon.level.locked && !Towns.isTown(Dungeon.levelName)) return open;
		for (com.qsr.customspd.actors.mobs.Mob m : Dungeon.level.mobs) if (m instanceof Guardian) return open;
		if (Floors.number(Dungeon.levelName) == 0 && !Towns.isTown(Dungeon.levelName)) return open;
		for (int i = 0; i < Towns.KEYS.length; i++) if (Towns.open(i) && !Towns.KEYS[i].equals(Dungeon.levelName)) open.add(i);
		return open;
	}
}
