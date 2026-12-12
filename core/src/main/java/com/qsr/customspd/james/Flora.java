package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTileSheet;

/** Grama pisada com cogumelos/flores: alternativa, seca de vez em quando e pisada quando alguém passa (tools/make_flora2.py). */
public class Flora {

	/** marca as casas onde a grama pisada foi amassada (o terreno vira grama baixa, como no original) */
	public static class Trodden extends Blob {
		@Override
		protected void evolve() {
			for (int i = 0; i < cur.length; i++) {
				off[i] = cur[i];
				volume += off[i];
			}
		}
	}

	/** pontinhas de cima da grama seca (as outras usam FURROWED_OVERHANG e o _ALT) */
	public static final int OVERHANG_DRY = 245;

	public static boolean dry(int pos) {
		return DungeonTileSheet.tileVariance[pos] >= 85;
	}

	public static boolean trodden(int pos) {
		return Blob.volumeAt(pos, Trodden.class) > 0;
	}

	/** visual próprio ou -1 */
	public static int visual(int pos, int tile, boolean flat) {
		if (tile == Terrain.FURROWED_GRASS) {
			if (dry(pos)) return flat ? 106 : 174;
			return DungeonTileSheet.tileVariance[pos] >= 50 ? (flat ? 105 : 170) : (flat ? 102 : 166);
		}
		if (tile == Terrain.GRASS && trodden(pos)) {
			return dry(pos) ? (flat ? 107 : 175) : (flat ? 103 : 173);
		}
		return -1;
	}

	/** alguém pisou na grama pisada: fica a versão amassada */
	public static void tread(int pos) {
		GameScene.add(Blob.seed(pos, 1, Trodden.class));
		GameScene.updateMap(pos);
	}

	public static void onSet(int pos, int terrain) {
		if (terrain == Terrain.GRASS || Dungeon.level == null) return;
		Blob b = Dungeon.level.blobs.get(Trodden.class);
		if (b != null && b.volume > 0 && b.cur[pos] > 0) b.clear(pos);
	}
}
