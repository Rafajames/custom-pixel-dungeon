package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.util.ArrayList;

/**
 * Menu dos andares, nível 2: o mapa da região (recorte ampliado do mapa-múndi) com as mini regiões
 * numeradas no caminho. O herói sai do povoado, anda até a mini região escolhida e desce para o andar.
 */
public class WndRegion extends MapWnd {

	private static final int ROW = 13;

	private final int region;
	private int chosen;
	private final ArrayList<RedButton> rows = new ArrayList<>();
	private RedButton back, go, homeButton;

	public WndRegion(int region) {
		super();
		this.region = region;
		int count = Regions.MINI[region].length;
		chosen = region == Regions.frontier() ? Regions.miniFrontier(region) : 0;

		float[] crop = Regions.CROP[region];
		float aspect = crop[3] / crop[2];
		boolean landscape = screenW() > screenH() * 1.1f;
		float top = 13;
		float listH = 20 + (count + 1) * (ROW + 1) + 2 + 32;
		int panel = 112;
		int width;
		float mapW, mapH;
		if (landscape) {
			mapH = Math.min(screenH() - top - 2, (screenW() - panel - 6) * aspect);
			mapW = mapH / aspect;
			width = (int) (mapW + 6 + panel);
		} else {
			width = Math.min(screenW(), 140);
			mapW = width;
			mapH = mapW * aspect;
			if (top + mapH + 3 + listH > screenH()) {
				mapH = Math.max(40, screenH() - top - 3 - listH);
				mapW = mapH / aspect;
			}
		}
		title(Tr.t("REGION ") + (region + 1), landscape ? (int) mapW : width);
		map(crop[0], crop[1], crop[2], crop[3], landscape ? 0 : (width - mapW) / 2f, top, mapW, mapH, false);

		//caminho: povoado -> 1 -> 2 -> ...
		for (int m = 0; m < count; m++) {
			ArrayList<float[]> seg = new ArrayList<>();
			seg.add(m == 0 ? Regions.TOWN_AT[region] : Regions.MINI_AT[region][m - 1]);
			seg.add(Regions.MINI_AT[region][m]);
			dots(seg, Regions.miniOpen(region, m));
		}
		town(Regions.TOWN_AT[region]);
		for (int m = 0; m < count; m++) {
			boolean open = Regions.miniOpen(region, m);
			boolean passed = Regions.deepest() > Regions.last(region, m);
			node(Regions.MINI_AT[region][m], passed ? DONE : open ? OPEN : LOCKED, String.valueOf(m + 1), !open, m == count - 1);
		}
		select(Regions.MINI_AT[region][chosen]);
		hero(Regions.TOWN_AT[region]);

		float px = landscape ? mapW + 6 : 0, pw = landscape ? width - px : width;
		float y = landscape ? top : top + mapH + 3;

		RenderedTextBlock name = PixelScene.renderTextBlock(Tr.t(Regions.NAMES[region]), 8);
		name.hardlight(TITLE_COLOR);
		name.maxWidth((int) pw);
		name.setPos(px, y);
		add(name);
		y = name.bottom() + 1;
		RenderedTextBlock town = PixelScene.renderTextBlock((region == 0 ? Tr.t("Starting village") : Tr.t(Regions.TOWNS[region]) + Tr.t(" of ") + Tr.t(Towns.NAMES[region])) + Tr.t(" · choose your destination"), 6);
		town.hardlight(0xBBBBBB);
		town.maxWidth((int) pw);
		town.setPos(px, y);
		add(town);
		y = town.bottom() + 2;

		//o povoado da região (a vila inicial na Região 1)
		final boolean here = Towns.KEYS[region].equals(Dungeon.levelName);
		RedButton home = new RedButton(Tr.t("Town: ") + Tr.t(Towns.NAMES[region]), 7) {
			@Override
			protected void onClick() {
				if (walking()) return;
				hide();
				Portal.travel(Towns.KEYS[region]);
			}
		};
		home.leftJustify = true;
		home.setRect(px, y, pw, ROW);
		home.enable(Towns.open(region) && !here);
		home.textColor(0x9FD8FF);
		add(home);
		homeButton = home;
		y += ROW + 1;

		for (int m = 0; m < count; m++) {
			final int index = m;
			boolean open = Regions.miniOpen(region, m);
			RedButton row = new RedButton((m + 1) + ". " + Tr.t(Regions.MINI[region][m]), 7) {
				@Override
				protected void onClick() {
					choose(index);
				}
			};
			row.leftJustify = true;
			row.setRect(px, y, pw, ROW);
			row.enable(open && !walking());
			add(row);
			rows.add(row);
			String floors = Regions.FIRST[region][m] + "–" + Regions.last(region, m);
			RenderedTextBlock range = PixelScene.renderTextBlock(floors, 6);
			range.hardlight(open ? 0xCCCCCC : 0x777777);
			range.setPos(px + pw - range.width() - (open ? 3 : 11), y + (ROW - range.height()) / 2f);
			PixelScene.align(range);
			add(range);
			if (!open) {
				Image lock = new Image(Asset.getAssetFilePath(GeneralAsset.BUFF_LOCKED_FLOOR));
				lock.x = px + pw - lock.width - 3;
				lock.y = y + (ROW - lock.height) / 2f;
				add(lock);
			}
			y += ROW + 1;
		}
		y += 2;

		back = new RedButton(Tr.t("Back"), 7) {
			@Override
			protected void onClick() {
				hide();
				GameScene.show(new WndWorld(WndRegion.this.region));
			}
		};
		go = new RedButton("", 7) {
			@Override
			protected void onClick() {
				travel();
			}
		};
		//o nome da mini região pode ser comprido: "Ir para" ocupa a linha toda e "Voltar" vem embaixo
		go.setRect(px, y, pw, 16);
		back.setRect(px, y + 17, 40, 14);
		add(back);
		add(go);
		choose(chosen);

		resize(width, (int) Math.max(back.bottom(), top + mapH) + 1);
	}

	/** o povoado: quadradinho azul como na prévia */
	private void town(float[] where) {
		PointF p = at(where);
		com.watabou.noosa.ColorBlock edge = new com.watabou.noosa.ColorBlock(7, 7, 0xFF1A1408);
		edge.x = p.x - 3.5f;
		edge.y = p.y - 3.5f;
		add(edge);
		com.watabou.noosa.ColorBlock fill = new com.watabou.noosa.ColorBlock(5, 5, 0xFF4FA3C7);
		fill.x = p.x - 2.5f;
		fill.y = p.y - 2.5f;
		add(fill);
	}

	public void choose(int m) {
		if (walking() || !Regions.miniOpen(region, m)) return;
		chosen = m;
		for (int i = 0; i < rows.size(); i++) rows.get(i).textColor(i == m ? TITLE_COLOR : 0xFFFFFF);
		select(Regions.MINI_AT[region][m]);
		go.text(Tr.t("Go to ") + Tr.t(Regions.MINI[region][m]) + Tr.t(" (floor ") + target(m) + ")");
	}

	/** primeiro andar da mini região; se o herói já desceu mais nela, o andar mais fundo alcançado */
	private int target(int m) {
		int deepest = Regions.deepest();
		if (deepest > Regions.FIRST[region][m] && deepest <= Regions.last(region, m)) return deepest;
		return Regions.FIRST[region][m];
	}

	@Override
	public void onMapClick(float x, float y) {
		int best = -1;
		float bestD = 14;
		for (int m = 0; m < Regions.MINI[region].length; m++) {
			PointF p = at(Regions.MINI_AT[region][m]);
			float d = (float) Math.hypot(p.x - x, p.y - y);
			if (d < bestD) {
				bestD = d;
				best = m;
			}
		}
		if (best >= 0) choose(best);
	}

	public void travel() {
		if (walking()) return;
		final String floor = Regions.floor(target(chosen));
		if (floor == null) return;
		back.enable(false);
		go.enable(false);
		for (RedButton b : rows) b.enable(false);
		if (homeButton != null) homeButton.enable(false);
		ArrayList<float[]> route = new ArrayList<>();
		for (int m = 0; m <= chosen; m++) route.add(Regions.MINI_AT[region][m]);
		walk(route, new Callback() {
			@Override
			public void call() {
				hide();
				Portal.travel(floor);
			}
		});
	}

	public static void go(String floor) {
		if (Dungeon.hero == null || floor == null) return;
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = floor;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}
}
