package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;

import java.util.ArrayList;

/** Posição dos andares no caminho principal. */
class Floors {

	/** número mostrado do andar (a cidade é o 1); 0 se estiver fora do caminho */
	static int number(String level) {
		try {
			return Integer.parseInt(Dungeon.floorLabel(level));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	static ArrayList<String> path() {
		ArrayList<String> path = new ArrayList<>();
		String name = Dungeon.layout.getStart();
		while (name != null && !path.contains(name) && Dungeon.layout.getDungeon().containsKey(name)) {
			path.add(name);
			if (Dungeon.layout.getDungeon().get(name).getExits().isEmpty()) break;
			name = Dungeon.layout.getDungeon().get(name).getExits().get(0);
		}
		return path;
	}

	/** andar comum: nem cidade, nem chefe, nem o último */
	static boolean common(String level) {
		return Dungeon.layout.getDungeon().get(level).getDepth() > 0
				&& Dungeon.layout.getDungeon().get(level).getDepth() < 26
				&& !Dungeon.layout.getDungeon().get(level).getBoss();
	}
}
