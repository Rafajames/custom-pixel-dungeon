package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.CustomTilemap;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * Gelo de verdade (James 09/12): camada de gelo meio transparente com contorno irregular.
 * Na água, a água vira chão (anda por cima, raio não conduz) e volta a ser água ao derreter.
 * No piso derrete bem mais rápido. Abismo e lava ficam de fora.
 */
public class IceSheet extends CustomTilemap {

	private int alt = 0;
	private boolean wasWater = false;

	{
		texture = Asset.getAssetFilePath(GeneralAsset.JAMES_ICE);
	}

	private int cell() {
		return tileX + tileY * Dungeon.level.width();
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		int c = cell(), w = Dungeon.level.width(), mask = 0;
		int[] nb = {c - w, c + 1, c + w, c - 1};
		for (int k = 0; k < 4; k++) {
			int n = nb[k];
			boolean ice = n >= 0 && n < Dungeon.level.length() && (at(n) != null || Dungeon.level.solid[n]);
			if (!ice) mask |= 1 << k;
		}
		v.map(new int[]{alt * 16 + mask}, tileW);
		return v;
	}

	@Override
	public String name(int tileX, int tileY) {
		return wasWater ? Tr.t("Frozen water") : Tr.t("Ice");
	}

	@Override
	public String desc(int tileX, int tileY) {
		return Tr.t("Slippery ice. Anyone stepping on it may slide to an adjacent tile. Melts with time or fire")
				+ (wasWater ? Tr.t(", and the water returns.") : ".");
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("alt", alt);
		bundle.put("water", wasWater);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		alt = bundle.getInt("alt");
		wasWater = bundle.getBoolean("water");
	}

	//casa -> placa de gelo do andar atual, para não varrer a lista toda a cada consulta
	private static Level indexed = null;
	private static java.util.HashMap<Integer, IceSheet> index = new java.util.HashMap<>();

	private static java.util.HashMap<Integer, IceSheet> index() {
		Level l = Dungeon.level;
		if (l != indexed) {
			index = new java.util.HashMap<>();
			if (l != null) {
				for (CustomTilemap c : l.customTiles) {
					if (c instanceof IceSheet) index.put(c.tileX + c.tileY * l.width(), (IceSheet) c);
				}
			}
			indexed = l;
		}
		return index;
	}

	public static IceSheet at(int cell) {
		return index().get(cell);
	}

	public static boolean frozenWater(int cell) {
		IceSheet s = at(cell);
		return s != null && s.wasWater;
	}

	private static boolean scene() {
		return ShatteredPixelDungeon.scene() instanceof GameScene;
	}

	private static void redraw(int cell) {
		IceSheet s = at(cell);
		if (s == null || !scene()) return;
		if (s.vis != null && s.vis.alive) s.vis.killAndErase();
		((GameScene) ShatteredPixelDungeon.scene()).addCustomTile(s);
	}

	/** congela a casa por `turns` turnos (na água, o dobro já vem calculado por quem chama) */
	public static void add(int cell, int turns) {
		Level l = Dungeon.level;
		if (l == null || cell < 0 || cell >= l.length() || l.solid[cell] || l.pit[cell]) return;
		boolean water = Elements.water(cell);
		IceSheet s = at(cell);
		if (s == null) {
			s = new IceSheet();
			s.alt = Random.Int(2);
			s.wasWater = water;
			s.pos(cell);
			l.customTiles.add(s);
			index().put(cell, s);
			if (water) {
				Level.set(cell, Terrain.EMPTY);
				GameScene.updateMap(cell);
			}
			if (scene()) ((GameScene) ShatteredPixelDungeon.scene()).addCustomTile(s);
			for (int n : PathFinder.NEIGHBOURS4) redraw(cell + n);
		}
		Blob clock = l.blobs.get(Clock.class);
		int left = clock == null || clock.volume == 0 ? 0 : clock.cur[cell];
		if (turns > left) {
			if (clock != null) clock.clear(cell);
			GameScene.add(Blob.seed(cell, turns, Clock.class));
		}
	}

	/** derrete (fim do tempo ou fogo); a água volta */
	public static void melt(int cell) {
		Level l = Dungeon.level;
		if (l == null) return;
		IceSheet s = at(cell);
		if (s == null) return;
		l.customTiles.remove(s);
		index().remove(cell);
		if (s.vis != null && s.vis.alive) s.vis.killAndErase();
		if (s.wasWater && l.map[cell] == Terrain.EMPTY) {
			Level.set(cell, Terrain.WATER);
			GameScene.updateMap(cell);
		}
		Blob clock = l.blobs.get(Clock.class);
		if (clock != null) clock.clear(cell);
		if (l.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.STEAM), 1);
		for (int n : PathFinder.NEIGHBOURS4) redraw(cell + n);
	}

	public static class Clock extends CountdownBlob {
		{
			alwaysVisible = true;
		}

		@Override
		protected int step(int cell, int value) {
			if (value > 1) return value - 1;
			cur[cell] = 0;
			melt(cell);
			return 0;
		}
	}

	/** cristal branco no centro do ataque; some quando o gelo termina de se formar */
	public static void crystal(int cell) {
		if (Dungeon.hero == null || Dungeon.hero.sprite == null || Dungeon.hero.sprite.parent == null
				|| !Dungeon.level.heroFOV[cell]) return;
		Dungeon.hero.sprite.parent.add(new Crystal(cell));
	}

	private static class Crystal extends Image {
		private float t = 0;

		Crystal(int cell) {
			super(Asset.getAssetFilePath(GeneralAsset.JAMES_ICE_CRYSTAL));
			PointF p = DungeonTilemap.tileCenterToWorld(cell);
			origin.set(width / 2, height / 2);
			x = p.x - width / 2;
			y = p.y - height / 2;
			scale.set(0.2f);
		}

		@Override
		public void update() {
			super.update();
			t += Game.elapsed;
			float s = Math.min(1f, 0.2f + t * 3f);
			scale.set(s);
			alpha(t < 0.7f ? 1f : Math.max(0f, 1f - (t - 0.7f) * 2.5f));
			if (t > 1.1f) killAndErase();
		}
	}
}
