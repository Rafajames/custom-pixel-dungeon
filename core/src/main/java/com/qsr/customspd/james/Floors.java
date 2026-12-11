package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.modding.DungeonLayout;
import com.qsr.customspd.modding.LevelScheme;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Posição dos andares no caminho principal (a cidade é o 1), seguindo a primeira saída de cada andar.
 * Muitos andares têm a mesma profundidade (4, 4a ... 4t são todos 4): para saber qual é mais fundo, use number().
 * O caminho é montado uma vez por mapa e guardado.
 */
public class Floors {

	private static DungeonLayout built = null;
	private static List<String> path = Collections.emptyList();
	private static HashMap<String, Integer> numbers = new HashMap<>();

	private static String progressFor = null;
	private static float progress = 0;

	private static synchronized void build() {
		DungeonLayout layout = Dungeon.layout;
		if (layout == built) return;
		ArrayList<String> list = new ArrayList<>();
		HashMap<String, Integer> index = new HashMap<>();
		if (layout != null) {
			String name = layout.getStart();
			while (name != null && !index.containsKey(name) && layout.getDungeon().containsKey(name)) {
				list.add(name);
				index.put(name, list.size());
				if (layout.getDungeon().get(name).getExits().isEmpty()) break;
				name = layout.getDungeon().get(name).getExits().get(0);
			}
		}
		path = Collections.unmodifiableList(list);
		numbers = index;
		progressFor = null;
		built = layout;
	}

	public static List<String> path() {
		build();
		return path;
	}

	/** número mostrado do andar (a cidade é o 1); 0 se estiver fora do caminho */
	public static int number(String level) {
		if (level == null) return 0;
		build();
		Integer n = numbers.get(level);
		return n == null ? 0 : n;
	}

	/** andar comum: nem cidade, nem chefe, nem o último */
	public static boolean common(String level) {
		if (Dungeon.layout == null || level == null) return false;
		LevelScheme s = Dungeon.layout.getDungeon().get(level);
		return s != null && s.getDepth() > 0 && s.getDepth() < 26 && !s.getBoss();
	}

	/** Quanto o herói já avançou dentro da região do andar: 0 no primeiro andar, perto de 1 antes do chefe. */
	public static synchronized float regionProgress(String level) {
		build();
		if (level == null) return 0;
		if (level.equals(progressFor)) return progress;
		LevelScheme here = Dungeon.layout == null ? null : Dungeon.layout.getDungeon().get(level);
		float result = 0;
		if (here != null) {
			int region = (here.getDepth() - 1) / 5, count = 0, at = -1;
			for (String name : path) {
				int d = Dungeon.layout.getDungeon().get(name).getDepth();
				if ((d - 1) / 5 == region && d % 5 != 0) {
					if (name.equals(level)) at = count;
					count++;
				}
			}
			result = at <= 0 || count < 2 || region > 4 ? 0 : at / (float) (count - 1);
		}
		progressFor = level;
		progress = result;
		return result;
	}
}
