package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Parede em escombros: só o desenho muda, o terreno continua parede (sólido). */
public class RubbleWall extends CustomTilemap {

	private int variant = 0;

	{
		texture = Asset.getAssetFilePath(GeneralAsset.JAMES_RUBBLE_0);
	}

	private static GeneralAsset sheet(int region) {
		switch (region) {
			case 1: return GeneralAsset.JAMES_RUBBLE_1;
			case 2: return GeneralAsset.JAMES_RUBBLE_2;
			case 3: return GeneralAsset.JAMES_RUBBLE_3;
			case 4: return GeneralAsset.JAMES_RUBBLE_4;
			default: return GeneralAsset.JAMES_RUBBLE_0;
		}
	}

	/** região pelo conjunto de tiles do andar; desconhecido = esgoto */
	private static int region() {
		String t = Dungeon.level == null ? null : Dungeon.level.tilesTex();
		if (Assets.Environment.TILES_PRISON.equals(t)) return 1;
		if (Assets.Environment.TILES_CAVES.equals(t)) return 2;
		if (Assets.Environment.TILES_CITY.equals(t)) return 3;
		if (Assets.Environment.TILES_HALLS.equals(t)) return 4;
		return 0;
	}

	@Override
	public Tilemap create() {
		texture = Asset.getAssetFilePath(sheet(region()));
		Tilemap v = super.create();
		v.map(new int[]{variant}, tileW);
		return v;
	}

	private static final String VARIANT = "variant";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(VARIANT, variant);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		variant = bundle.getInt(VARIANT);
	}

	private static RubbleWall at(int cell) {
		int w = Dungeon.level.width();
		for (CustomTilemap c : Dungeon.level.customWalls) {
			if (c instanceof RubbleWall && c.tileX == cell % w && c.tileY == cell / w) return (RubbleWall) c;
		}
		return null;
	}

	/** destrói o desenho da parede nessa casa (a parede segue sólida) */
	public static void add(int cell) {
		if (at(cell) != null) return;
		RubbleWall r = new RubbleWall();
		r.variant = Random.Int(2);
		r.pos(cell);
		Dungeon.level.customWalls.add(r);
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			((GameScene) ShatteredPixelDungeon.scene()).addCustomWall(r);
		}
	}

	/** se a casa deixou de ser parede (aberta por outro meio), o escombro some */
	public static void onSet(int cell, int terrain) {
		if (terrain == Terrain.WALL || terrain == Terrain.WALL_DECO) return;
		if (Dungeon.level == null || Dungeon.level.customWalls == null) return;
		RubbleWall r = at(cell);
		if (r == null) return;
		Dungeon.level.customWalls.remove(r);
		if (r.vis != null && r.vis.alive) r.vis.killAndErase();
	}
}
