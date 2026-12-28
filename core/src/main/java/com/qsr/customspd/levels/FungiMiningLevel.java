/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.qsr.customspd.levels;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.mobs.FungalCore;
import com.qsr.customspd.actors.mobs.FungalSpinner;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.levels.painters.MiningLevelPainter;
import com.qsr.customspd.levels.painters.Painter;
import com.qsr.customspd.levels.rooms.Room;
import com.qsr.customspd.levels.rooms.quest.MineEntrance;
import com.qsr.customspd.levels.rooms.quest.MineGiantRoom;
import com.qsr.customspd.levels.rooms.quest.MineSecretRoom;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.tiles.CustomTilemap;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * a mina dos fungos, que o Shattered deixou pela metade: cogumelos altos escondem o herói das sentinelas, que atiram
 * veneno em quem veem, e aranhas tomadas pelo fungo andam pelo mato. O que lá era só promessa e aqui existe: os nós de
 * micélio nas paredes, que alimentam o cogumelo gigante (missão em james/Mines)
 */
public class FungiMiningLevel extends MiningLevel {

	public static final int NODES = 6;

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_fungi_mine.png";
	}

	@Override
	protected Painter painter() {
		return new MiningLevelPainter()
				.setGold(Random.NormalIntRange(45, 47))
				.setWater(0.1f, 6)
				.setGrass(0.65f, 3);
	}

	@Override
	public Mob createMob() {
		return new FungalSpinner();
	}

	@Override
	protected boolean build() {
		if (!super.build()) return false;

		//um nó por sala, num trecho de rocha virado para quem anda (chão embaixo dele)
		ArrayList<Room> order = new ArrayList<>();
		for (Room r : rooms) if (!(r instanceof MineEntrance || r instanceof MineGiantRoom || r instanceof MineSecretRoom)) order.add(r);
		Random.shuffle(order);
		int placed = 0;
		for (int pass = 0; pass < 3 && placed < NODES; pass++) {
			for (Room r : order) {
				if (placed == NODES) break;
				ArrayList<Integer> cells = new ArrayList<>();
				for (Point p : r.getPoints()) {
					int c = pointToCell(p);
					if (nodeSpot(c)) cells.add(c);
				}
				if (cells.isEmpty()) continue;
				int c = Random.element(cells);
				Node n = new Node();
				n.pos(c % width(), c / width());
				customTiles.add(n);
				placed++;
			}
		}
		return placed == NODES;
	}

	private boolean nodeSpot(int c) {
		if (!insideMap(c) || map[c] != Terrain.WALL || !insideMap(c + width()) || node(c) != null) return false;
		int below = map[c + width()];
		if (below != Terrain.EMPTY && below != Terrain.EMPTY_DECO && below != Terrain.GRASS) return false;
		return rock(c - 1) && rock(c + 1) && node(c - 1) == null && node(c + 1) == null;
	}

	private boolean rock(int c) {
		return map[c] == Terrain.WALL || map[c] == Terrain.WALL_DECO;
	}

	private Node node(int cell) {
		for (CustomTilemap t : customTiles) if (t instanceof Node && t.tileX + t.tileY * width() == cell) return (Node) t;
		return null;
	}

	/** onde estão os nós vivos */
	public ArrayList<Integer> nodeCells() {
		ArrayList<Integer> cells = new ArrayList<>();
		for (CustomTilemap t : customTiles) if (t instanceof Node) cells.add(t.tileX + t.tileY * width());
		return cells;
	}

	/** nós ainda vivos */
	public int nodes() {
		return nodeCells().size();
	}

	/** a rocha desta casa foi cavada (james/Mines): se havia um nó, ele morre e as aranhas vêm ver */
	public void onDig(int cell) {
		Node n = node(cell);
		if (n == null) return;
		customTiles.remove(n);
		n.erase();

		CellEmitter.center(cell).burst(LeafParticle.LEVEL_SPECIFIC, 20);
		Sample.INSTANCE.play(Assets.Sounds.PLANT);

		boolean core = false;
		for (Mob m : mobs) {
			if (m instanceof FungalSpinner) m.beckon(cell);
			if (m instanceof FungalCore) core = true;
		}
		int left = nodes();
		if (!core) return;
		if (left >= FungalCore.SAFE) GLog.i(Messages.get(this, "node_broken", left, left - FungalCore.SAFE + 1));
		else if (left == FungalCore.SAFE - 1) GLog.p(Messages.get(this, "core_weak"));
		else GLog.p(Messages.get(this, left > 0 ? "node_extra" : "node_last"));
	}

	@Override
	public String tileDesc( int tile ) {
		return tile == Terrain.HIGH_GRASS ? super.tileDesc( tile ) + "\n\n" + Messages.get(this, "hide") : super.tileDesc( tile );
	}

	/** cogumelos e fios de micélio que saem da rocha */
	public static class Node extends CustomTilemap {

		{
			texture = Asset.getAssetFilePath(GeneralAsset.FUNGAL_NODE);
			tileW = tileH = 1;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(new int[]{0}, 1);
			return v;
		}

		void erase() {
			if (vis != null) vis.killAndErase();
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(this, "name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(this, "desc");
		}
	}
}
