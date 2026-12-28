package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;

import java.util.ArrayList;

/** Atalho de teste: escolher a região e depois o andar. */
public class WndFloors extends Window {

	private static final String[] REGIONS = {Tr.n("Sewers##region"), Tr.n("Prison##region"), Tr.n("Caves##region"),
			Tr.n("City##region"), Tr.n("Halls##region")};

	/** nome da região com o primeiro e o último andar, no número que o jogador vê */
	private static String title(int region) {
		ArrayList<String> floors = floors(region);
		if (floors.isEmpty()) return Tr.t(REGIONS[region]);
		return Tr.t(REGIONS[region]) + " (" + number(floors.get(0)) + "-" + number(floors.get(floors.size() - 1)) + ")";
	}

	private static int number(String floor) {
		return Integer.parseInt(Dungeon.floorLabel(floor).replaceAll("\\D", ""));
	}

	public static void open() {
		String[] titles = new String[REGIONS.length];
		for (int i = 0; i < titles.length; i++) titles[i] = title(i);
		GameScene.show(new WndOptions(Tr.t("Go to floor"), Tr.t("Choose the region:"), titles) {
			@Override
			protected void onSelect(int index) {
				GameScene.show(new WndFloors(index));
			}
		});
	}

	/** os andares da região, em ordem */
	private static ArrayList<String> floors(int region) {
		ArrayList<String> floors = new ArrayList<>();
		for (String name : Dungeon.layout.getDungeon().keySet()) {
			if (name.startsWith("missao") || name.equals(com.qsr.customspd.levels.Sanctum.NAME) || name.equals(Grove.LEVEL) || Trials.at(name) != null || Mines.kind(name) != null || Towns.index(name) > 0) continue;
			int depth = Dungeon.layout.getDungeon().get(name).getDepth();
			if (Math.min(4, (depth - 1) / 5) == region) floors.add(name);
		}
		java.util.Collections.sort(floors, (a, b) -> {
			int d = Dungeon.layout.getDungeon().get(a).getDepth() - Dungeon.layout.getDungeon().get(b).getDepth();
			return d != 0 ? d : number(a) - number(b);
		});
		return floors;
	}

	public WndFloors(int region) {
		ArrayList<String> floors = floors(region);

		int width = 130;
		RenderedTextBlock title = PixelScene.renderTextBlock(title(region), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((width - title.width()) / 2, 2);
		add(title);

		float top = title.bottom() + 4;
		//botões do tamanho do dedo quando a tela tem altura para isso
		int row = PixelScene.landscape() ? 11 : 17;
		for (int i = 0; i < floors.size(); i++) {
			final String name = floors.get(i);
			String scenery = Dungeon.layout.getDungeon().get(name).getLayout();
			scenery = scenery == null ? "" : " " + SceneryNames.of(scenery);
			RedButton button = new RedButton(Dungeon.floorLabel(name) + scenery, PixelScene.landscape() ? 5 : 6) {
				@Override
				protected void onClick() {
					InterlevelScene.mode = InterlevelScene.Mode.RETURN;
					InterlevelScene.returnLevel = name;
					InterlevelScene.returnPos = -1;
					Game.switchScene(InterlevelScene.class);
				}
			};
			button.setRect((i % 2) * (width / 2 + 1), top + (i / 2) * row, width / 2 - 1, row - 1);
			add(button);
		}
		resize(width, (int) (top + ((floors.size() + 1) / 2) * row));
	}
}
