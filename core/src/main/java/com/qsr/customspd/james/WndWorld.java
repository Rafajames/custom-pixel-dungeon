package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.util.ArrayList;

/** Menu dos andares, nível 1: o mapa-múndi com os 5 povoados; o herói anda até a região escolhida. */
public class WndWorld extends MapWnd {

	private static final float MAP_W = 832, MAP_H = 1248;

	private final int start;
	private int chosen;
	private RenderedTextBlock info;
	private RedButton back, go;


	/** start: região onde o herói está no mapa (0 = vila inicial) */
	public WndWorld(int start) {
		super();
		this.start = start;
		chosen = Regions.frontier();

		boolean landscape = screenW() > screenH() * 1.1f;
		int panel = 112;
		int width = landscape ? 0 : Math.min(screenW(), 140);
		float top = 13;
		float mapH, mapW;
		if (landscape) {
			mapH = screenH() - top - 2;
			mapW = mapH * MAP_W / MAP_H;
			width = (int) Math.min(screenW(), mapW + 6 + panel);
		} else {
			mapH = Math.min(screenH() - top - 62, width * MAP_H / MAP_W);
			mapW = mapH * MAP_W / MAP_H;
		}
		float mx = landscape ? 0 : (width - mapW) / 2f;
		title(Tr.t("WORLD"), landscape ? (int) mapW : width);
		map(0, 0, MAP_W, MAP_H, mx, top, mapW, mapH, true);

		//caminho: aceso até a região mais funda aberta
		for (int r = 0; r + 1 < Regions.COUNT; r++) {
			ArrayList<float[]> seg = new ArrayList<>();
			seg.add(Regions.TOWN_AT[r]);
			for (float[] p : Regions.WORLD_PATH[r]) seg.add(p);
			seg.add(Regions.TOWN_AT[r + 1]);
			dots(seg, Regions.open(r + 1));
		}
		for (int r = 0; r < Regions.COUNT; r++) {
			int color = Regions.beaten(r) ? DONE : Regions.open(r) ? OPEN : LOCKED;
			node(Regions.TOWN_AT[r], color, String.valueOf(r + 1), !Regions.open(r), false);
		}
		select(Regions.TOWN_AT[chosen]);
		hero(Regions.TOWN_AT[start]);

		float px = landscape ? mapW + 6 : 0, pw = landscape ? width - px : width;
		float y = landscape ? top : top + mapH + 3;

		RenderedTextBlock head = PixelScene.renderTextBlock(Tr.t("Choose the destination region"), 8);
		head.hardlight(TITLE_COLOR);
		head.maxWidth((int) pw);
		head.setPos(px, y);
		add(head);
		y = head.bottom() + 1;

		RenderedTextBlock status = PixelScene.renderTextBlock(status(), 6);
		status.hardlight(0xBBBBBB);
		status.maxWidth((int) pw);
		status.setPos(px, y);
		add(status);
		y = status.bottom() + 2;

		info = PixelScene.renderTextBlock(6);
		info.maxWidth((int) pw);
		info.setPos(px, y);
		add(info);
		y += 14;

		back = new RedButton(Tr.t("Back"), 7) {
			@Override
			protected void onClick() {
				hide();
			}
		};
		go = new RedButton(Tr.t("Go to the region"), 7) {
			@Override
			protected void onClick() {
				travel();
			}
		};
		back.setRect(px, y, 34, 16);
		go.setRect(px + 36, y, pw - 36, 16);
		add(back);
		add(go);
		describe(chosen);

		resize(width, (int) Math.max(go.bottom(), top + mapH) + 1);
	}

	private static String status() {
		int f = Regions.frontier();
		if (f == 0) return Tr.t("Defeat the boss of floor ") + Regions.BOSS[0] + Tr.t(" to open Region 2.");
		if (f == 1) return Tr.t("Region 1 cleared. Region 2 open.");
		if (f == 2) return Tr.t("Regions 1 and 2 cleared. Region 3 open.");
		if (f == Regions.COUNT - 1) return Tr.t("Regions 1 to ") + f + Tr.t(" cleared. All open.");
		return Tr.t("Regions 1 to ") + f + Tr.t(" cleared. Region ") + (f + 1) + Tr.t(" open.");
	}

	private void describe(int r) {
		info.text(Tr.t("Region ") + (r + 1) + " · " + Tr.t(Regions.NAMES[r]) + Tr.t("\nFloors ") + Regions.FIRST[r][0] + "–" + Regions.BOSS[r]);
		info.hardlight(0xFFFFFF);
	}

	@Override
	public void onMapClick(float x, float y) {
		int best = -1;
		float bestD = 16;
		for (int r = 0; r < Regions.COUNT; r++) {
			PointF p = at(Regions.TOWN_AT[r]);
			float d = (float) Math.hypot(p.x - x, p.y - y);
			if (d < bestD) {
				bestD = d;
				best = r;
			}
		}
		if (best < 0) return;
		if (!Regions.open(best)) {
			info.text(Tr.t("Region ") + (best + 1) + Tr.t(" closed.\nDefeat the boss of floor ") + Regions.BOSS[best - 1] + ".");
			info.hardlight(0xFF8866);
			return;
		}
		chosen = best;
		select(Regions.TOWN_AT[chosen]);
		describe(chosen);
	}

	public void travel() {
		if (walking()) return;
		back.enable(false);
		go.enable(false);
		ArrayList<float[]> route = new ArrayList<>();
		if (chosen > start) {
			for (int r = start; r < chosen; r++) {
				for (float[] p : Regions.WORLD_PATH[r]) route.add(p);
				route.add(Regions.TOWN_AT[r + 1]);
			}
		} else {
			for (int r = start; r > chosen; r--) {
				float[][] mid = Regions.WORLD_PATH[r - 1];
				for (int i = mid.length - 1; i >= 0; i--) route.add(mid[i]);
				route.add(Regions.TOWN_AT[r - 1]);
			}
		}
		final int target = chosen;
		walk(route, new Callback() {
			@Override
			public void call() {
				hide();
				GameScene.show(new WndRegion(target));
			}
		});
	}
}
