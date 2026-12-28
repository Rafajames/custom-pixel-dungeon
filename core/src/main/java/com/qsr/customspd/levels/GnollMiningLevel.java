package com.qsr.customspd.levels;

import com.qsr.customspd.actors.mobs.GnollGuard;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.levels.painters.Painter;
import com.qsr.customspd.levels.rooms.Room;
import com.qsr.customspd.levels.rooms.secret.SecretRoom;
import com.qsr.customspd.messages.Messages;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * a mina dos gnolls, como a do Shattered: as passagens estão desmoronadas (parede com pedras soltas na frente), três
 * sapadores e os guardas deles atiram e derrubam pedras, e o Geomante dorme no salão grande (missão em james/Mines)
 */
public class GnollMiningLevel extends MiningLevel {

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_gnoll_mine.png";
	}

	@Override
	public Mob createMob() {
		return new GnollGuard();
	}

	//aqui se cava mais: uma comida a mais
	@Override
	protected int rations() {
		return 2;
	}

	@Override
	public String tileName( int tile ) {
		return tile == Terrain.MINE_BOULDER ? Messages.get(MiningLevel.class, "boulder_name") : super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.MINE_BOULDER:
				return Messages.get(MiningLevel.class, "boulder_desc");
			case Terrain.BARRICADE:
				return Messages.get(MiningLevel.class, "barricade_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	/**
	 * fecha nove em cada dez passagens da sala e espalha pedras e cascalho, mais fechados perto das passagens tapadas:
	 * é a pista de onde cavar
	 * @param nearer   quanto a distância até a passagem encolhe na conta
	 * @param far      distância máxima da conta: quanto maior, menos pedras longe das passagens
	 * @param rubble   até que distância da passagem há cascalho
	 * @param entrance casa da escada, que fica livre em volta, ou -1
	 * @param keep     casas que ficam livres
	 */
	public static void boulders( Level level, Room room, float nearer, float far, int rubble, int entrance, int... keep ) {
		ArrayList<Room.Door> doors = new ArrayList<>();
		for (Room n : room.connected.keySet()) {
			Room.Door d = room.connected.get(n);
			if (!(n instanceof SecretRoom) && d.type == Room.Door.Type.REGULAR) {
				d.set(Random.Int(10) == 0 ? Room.Door.Type.EMPTY : Room.Door.Type.WALL);
				d.lockTypeChanges(true);
			}
			if (d.type == Room.Door.Type.WALL) doors.add(d);
		}

		cells:
		for (Point p : room.getPoints()) {
			int cell = level.pointToCell(p);
			if (level.map[cell] != Terrain.EMPTY || entrance >= 0 && level.distance(cell, entrance) <= 1) continue;
			for (int k : keep) if (k == cell) continue cells;

			float dist = 1000;
			for (Room.Door d : doors) dist = Math.min(dist, (float) Math.sqrt((p.x - d.x) * (p.x - d.x) + (p.y - d.y) * (p.y - d.y)));
			dist = GameMath.gate(1f, dist - nearer, far);
			float val = Random.Float((float) Math.pow(dist, 2));
			if (val <= 0.75f || dist <= 1) {
				Painter.set(level, cell, Terrain.MINE_BOULDER);
			} else if (val <= 5f && dist <= rubble) {
				Painter.set(level, cell, Terrain.EMPTY_DECO);
			}
		}
	}
}
