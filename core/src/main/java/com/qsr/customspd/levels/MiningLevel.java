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
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.mobs.CrystalWisp;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.levels.builders.Builder;
import com.qsr.customspd.levels.builders.FigureEightBuilder;
import com.qsr.customspd.levels.painters.MiningLevelPainter;
import com.qsr.customspd.levels.painters.Painter;
import com.qsr.customspd.levels.rooms.Room;
import com.qsr.customspd.levels.rooms.quest.MineEntrance;
import com.qsr.customspd.levels.rooms.quest.MineGiantRoom;
import com.qsr.customspd.levels.rooms.quest.MineLargeRoom;
import com.qsr.customspd.levels.rooms.quest.MineSecretRoom;
import com.qsr.customspd.levels.rooms.quest.MineSmallRoom;
import com.qsr.customspd.levels.rooms.standard.StandardRoom;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.tiles.CustomTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * a mina do Ferreiro, como a do Shattered: rocha que se cava, ouro escuro nas paredes e cristais (missão em james/Mines).
 * A mina dos gnolls é a GnollMiningLevel.
 */
public class MiningLevel extends CavesLevel {

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_crystal_mine.png";
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.CAVES_TENSE, true);
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();
		initRooms.add ( roomEntrance = new MineEntrance());

		//spawns 1 giant, 3 large, 6-8 small, and 2 secret cave rooms
		StandardRoom s;
		s = new MineGiantRoom();
		s.setSizeCat();
		initRooms.add(s);

		int rooms = 3;
		for (int i = 0; i < rooms; i++){
			s = new MineLargeRoom();
			s.setSizeCat();
			initRooms.add(s);
		}

		rooms = Random.NormalIntRange(6, 8);
		for (int i = 0; i < rooms; i++){
			s = new MineSmallRoom();
			s.setSizeCat();
			initRooms.add(s);
		}

		rooms = 2;
		for (int i = 0; i < rooms; i++){
			initRooms.add(new MineSecretRoom());
		}

		return initRooms;
	}

	@Override
	protected Builder builder() {
		return new FigureEightBuilder().setPathLength(0.8f, new float[]{1}).setTunnelLength(new float[]{1}, new float[]{1});
	}

	@Override
	protected boolean build() {
		if (super.build()){
			CustomTilemap vis = new BorderTopDarken();
			vis.setRect(0, 0, width, 1);
			customTiles.add(vis);

			vis = new BorderWallsDarken();
			vis.setRect(0, 0, width, height);
			customWalls.add(vis);

			return true;
		}
		return false;
	}

	@Override
	protected Painter painter() {
		return new MiningLevelPainter()
				.setGold(Random.NormalIntRange(45, 47))
				.setWater(0.35f, 6)
				.setGrass(0.10f, 3);
	}

	@Override
	public int mobLimit() {
		int mobs = 4 + Random.Int(3);
		//como nos outros andares: Difícil, metade a mais; Pesadelo, o dobro
		if (Cheats.nightmare()) mobs *= 2;
		else if (Cheats.challenge()) mobs = Math.round(mobs * 1.5f);
		return mobs;
	}

	//aqui só nascem as criaturas da mina, sem campeões
	@Override
	public Mob createMob() {
		return new CrystalWisp();
	}

	@Override
	public float respawnCooldown() {
		//normal enemies respawn much more slowly here
		return 3*super.respawnCooldown();
	}

	@Override
	protected void createItems() {
		//a comida e o que mais o andar já tinha separado
		for (int i = 0; i < rations(); i++) addItemToSpawn(Generator.randomUsingDefaults(Generator.Category.FOOD));
		for (Item item : itemsToSpawn) {
			int cell = randomDropCell();
			if (cell < 0) continue;
			if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
				map[cell] = Terrain.GRASS;
				losBlocking[cell] = false;
			}
			drop(item, cell);
		}
	}

	protected int rations() {
		return 1;
	}

	@Override
	protected int randomDropCell() {
		//longe dos guardiões e do chefe da mina
		return randomDropCell(MineSmallRoom.class);
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.MINE_CRYSTAL:
				return Messages.get(MiningLevel.class, "crystal_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WALL:
				return Messages.get(MiningLevel.class, "wall_desc");
			case Terrain.WALL_DECO:
				return super.tileDesc(tile) + "\n\n" +  Messages.get(MiningLevel.class, "gold_extra_desc");
			case Terrain.MINE_CRYSTAL:
				return Messages.get(MiningLevel.class, "crystal_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		visuals.clear(); //o brilho do ouro fica por cima das paredes (addWallVisuals)
		return visuals;
	}

	@Override
	public Group addWallVisuals() {
		Group group = new Group();
		CavesLevel.addCavesVisuals(this, group, true);
		return group;
	}

	public static class BorderTopDarken extends CustomTilemap {

		{
			texture = Asset.getAssetFilePath(GeneralAsset.CAVES_QUEST);
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			Arrays.fill(data, 1);
			v.map( data, tileW );
			return v;
		}

		@Override
		public Image image(int tileX, int tileY) {
			return null;
		}
	}

	public static class BorderWallsDarken extends CustomTilemap {

		{
			texture = Asset.getAssetFilePath(GeneralAsset.CAVES_QUEST);
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++){
				if (i % tileW == 0 || i % tileW == tileW-1){
					data[i] = 1;
				} else if (i + 2*tileW > data.length) {
					data[i] = 2;
				} else {
					data[i] = -1;
				}
			}
			v.map( data, tileW );
			return v;
		}

		@Override
		public Image image(int tileX, int tileY) {
			return null;
		}
	}
}
