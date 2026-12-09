package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Marca de fuligem da explosão do cajado de fogo (piso e paredes). Some depois de ~20 turnos. */
public class ScorchMark extends CustomTilemap {

	public static final int TURNS = 20;
	private int variant = 0;

	{
		texture = Asset.getAssetFilePath(GeneralAsset.JAMES_SCORCH);
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		v.map(new int[]{variant}, tileW);
		return v;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("variant", variant);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		variant = bundle.getInt("variant");
	}

	private boolean at(int cell) {
		int w = Dungeon.level.width();
		return tileX == cell % w && tileY == cell / w;
	}

	/** marca a casa; strength 0 fraca, 1 média, 2 forte (pela distância ao centro) */
	public static void add(int cell, int strength) {
		if (Dungeon.level == null) return;
		boolean wall = Dungeon.level.solid[cell];
		removeAt(cell);
		ScorchMark m = new ScorchMark();
		m.variant = (wall ? 3 : 0) + Math.max(0, Math.min(2, strength));
		m.pos(cell);
		java.util.Collection<CustomTilemap> list = wall ? Dungeon.level.customWalls : Dungeon.level.customTiles;
		list.add(m);
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			if (wall) ((GameScene) ShatteredPixelDungeon.scene()).addCustomWall(m);
			else ((GameScene) ShatteredPixelDungeon.scene()).addCustomTile(m);
		}
		Blob clock = Dungeon.level.blobs.get(Clock.class);
		if (clock != null) clock.clear(cell);
		GameScene.add(Blob.seed(cell, TURNS + Random.Int(3), Clock.class));
	}

	public static void removeAt(int cell) {
		for (java.util.Collection<CustomTilemap> list : java.util.Arrays.asList(Dungeon.level.customTiles, Dungeon.level.customWalls)) {
			for (CustomTilemap c : new ArrayList<>(list)) {
				if (c instanceof ScorchMark && ((ScorchMark) c).at(cell)) {
					list.remove(c);
					ScorchMark m = (ScorchMark) c;
					if (m.vis != null && m.vis.alive) m.vis.killAndErase();
				}
			}
		}
	}

	/** conta os turnos de cada marca; ao zerar, a marca some */
	public static class Clock extends Blob {
		{
			alwaysVisible = true;
		}

		@Override
		protected void evolve() {
			int w = Dungeon.level.width(), h = Dungeon.level.height();
			for (int i = area.left - 1; i <= area.right; i++) {
				for (int j = area.top - 1; j <= area.bottom; j++) {
					if (i < 0 || j < 0 || i >= w || j >= h) continue;
					int cell = i + j * w;
					if (cur[cell] > 0) {
						off[cell] = cur[cell] - 1;
						if (off[cell] == 0) removeAt(cell);
						volume += off[cell];
					} else {
						off[cell] = 0;
					}
				}
			}
		}
	}
}
