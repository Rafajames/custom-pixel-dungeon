package com.qsr.customspd.levels;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.james.Grove;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.plants.Plant;
import com.watabou.noosa.audio.Music;

/**
 * O Bosque Escondido (missão da Druida, james/Grove.java): uma clareira fechada por árvores, com um
 * círculo de pedras e três covas no meio. Entra-se por uma passagem de raízes num andar da Cidade; a
 * escada de volta (H) leva de novo para aquela passagem (Grove.blockTransition).
 */
public class Bosque extends Level {

	// # árvore  . chão  ^ mato alto  | pedra do círculo  a b c covas  o centro  s de onde vêm as criaturas
	// H chegada e saída
	private static final String[] MAP = {
			"#####################",
			"########s...s########",
			"#####..^^...^^..#####",
			"####.^^.......^^.####",
			"###..^....|....^..###",
			"##s....|.....|....s##",
			"##.^......a......^.##",
			"##.^.............^.##",
			"#..^..|...o...|..^..#",
			"##.^.............^.##",
			"##.^....b...c....^.##",
			"##s....|.....|....s##",
			"###..^....|....^..###",
			"####.^^.......^^.####",
			"#####..^^...^^..#####",
			"########..H..########",
			"#####################",
	};
	public static final int W = 21, H = MAP.length;

	{
		color1 = 0x4b6b2a;
		color2 = 0x8aa84a;
	}

	public static int cell(char c) {
		for (int y = 0; y < H; y++) {
			int x = MAP[y].indexOf(c);
			if (x >= 0) return x + y * W;
		}
		return -1;
	}

	/** as três covas do círculo */
	public static int[] spots() {
		return new int[]{cell('a'), cell('b'), cell('c')};
	}

	/** de onde as criaturas saem da mata */
	public static int[] dens() {
		int[] out = new int[6];
		int n = 0;
		for (int y = 0; y < H; y++) {
			for (int x = 0; x < W; x++) {
				if (MAP[y].charAt(x) == 's' && n < out.length) out[n++] = x + y * W;
			}
		}
		return out;
	}

	@Override
	public String tilesTex() {
		return "environment/worlds/tiles_forest.png";
	}

	@Override
	public String waterTex() {
		return "environment/worlds/water_forest.png";
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.SEWERS_1, true);
	}

	@Override
	protected boolean build() {
		setSize(W, H);
		feeling = Feeling.NONE;
		viewDistance = 12;
		for (int y = 0; y < H; y++) {
			for (int x = 0; x < W; x++) {
				int t;
				switch (MAP[y].charAt(x)) {
					case '#': t = Terrain.WALL; break;
					case '^': t = Terrain.HIGH_GRASS; break;
					case '|': t = Terrain.STATUE; break;
					case 'a': case 'b': case 'c': t = Terrain.EMPTY_DECO; break;
					case 'o': t = Terrain.GRASS; break;
					case 'H': t = Terrain.ENTRANCE; break;
					default: t = Terrain.EMPTY; break;
				}
				map[x + y * W] = t;
			}
		}
		transitions.clear();
		transitions.add(new LevelTransition(this, cell('H'), LevelTransition.Type.REGULAR_ENTRANCE, 0));
		return true;
	}

	@Override
	public Plant plant(Plant.Seed seed, int pos) {
		if (Grove.plantSpot(this, seed, pos)) return null;
		return super.plant(seed, pos);
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int randomRespawnCell(Char ch) {
		int[] d = dens();
		for (int i = 0; i < d.length; i++) {
			int c = d[(i + com.watabou.utils.Random.Int(d.length)) % d.length];
			if (passable[c] && Actor.findChar(c) == null) return c;
		}
		return -1;
	}
}
