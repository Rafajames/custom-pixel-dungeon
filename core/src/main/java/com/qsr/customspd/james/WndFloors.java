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

	private static final String[] REGIONS = {Tr.n("Sewers (1-5)"), Tr.n("Prison (6-10)"), Tr.n("Caves (11-15)"),
			Tr.n("City (16-20)"), Tr.n("Halls (21-26)")};

	public static void open() {
		GameScene.show(new WndOptions(Tr.t("Go to floor"), Tr.t("Choose the region:"), Tr.all(REGIONS)) {
			@Override
			protected void onSelect(int index) {
				GameScene.show(new WndFloors(index));
			}
		});
	}

	public WndFloors(int region) {
		ArrayList<String> floors = new ArrayList<>();
		for (String name : Dungeon.layout.getDungeon().keySet()) {
			if (name.startsWith("missao") || name.equals(com.qsr.customspd.levels.Sanctum.NAME) || name.equals(Grove.LEVEL) || Towns.index(name) > 0) continue;
			int depth = Dungeon.layout.getDungeon().get(name).getDepth();
			if (Math.min(4, (depth - 1) / 5) == region) floors.add(name);
		}
		java.util.Collections.sort(floors, (a, b) -> {
			int d = Dungeon.layout.getDungeon().get(a).getDepth() - Dungeon.layout.getDungeon().get(b).getDepth();
			return d != 0 ? d : Integer.parseInt(Dungeon.floorLabel(a).replaceAll("\\D", ""))
					- Integer.parseInt(Dungeon.floorLabel(b).replaceAll("\\D", ""));
		});

		int width = 130;
		RenderedTextBlock title = PixelScene.renderTextBlock(Tr.t(REGIONS[region]), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((width - title.width()) / 2, 2);
		add(title);

		float top = title.bottom() + 4;
		for (int i = 0; i < floors.size(); i++) {
			final String name = floors.get(i);
			String scenery = Dungeon.layout.getDungeon().get(name).getLayout();
			scenery = scenery == null ? "" : " " + SceneryNames.of(scenery);
			RedButton button = new RedButton(Dungeon.floorLabel(name) + scenery, 5) {
				@Override
				protected void onClick() {
					InterlevelScene.mode = InterlevelScene.Mode.RETURN;
					InterlevelScene.returnLevel = name;
					InterlevelScene.returnPos = -1;
					Game.switchScene(InterlevelScene.class);
				}
			};
			button.setRect((i % 2) * (width / 2 + 1), top + (i / 2) * 11, width / 2 - 1, 10);
			add(button);
		}
		resize(width, (int) (top + ((floors.size() + 1) / 2) * 11));
	}
}
