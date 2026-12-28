package com.qsr.customspd.levels;

import com.qsr.customspd.Assets;
import com.qsr.customspd.levels.features.LevelTransition;
import com.watabou.noosa.audio.Music;

/**
 * As fases próprias da 4ª região (james/Trials.java): um mapa fixo para cada personagem. A entrada (H) volta
 * para a passagem no andar da Cidade.
 */
public abstract class TrialLevel extends Level {

	// # parede  . chão  , chão enfeitado  = piso especial  ~ água  | estátua  b barricada  p pedestal
	// * brasas  o fosso  + porta  ^ mato alto  s de onde saem os inimigos  H chegada e saída
	// G portão  K rei  v torcida  X chefe  c centro
	protected abstract String[] map();

	protected int sight() { return 12; }

	public int w() { return map()[0].length(); }
	public int h() { return map().length; }

	public int cellOf(char c) {
		String[] m = map();
		for (int y = 0; y < m.length; y++) {
			int x = m[y].indexOf(c);
			if (x >= 0) return x + y * m[0].length();
		}
		return -1;
	}

	/** todas as casas marcadas com a letra */
	public java.util.ArrayList<Integer> cellsOf(char c) {
		java.util.ArrayList<Integer> out = new java.util.ArrayList<>();
		String[] m = map();
		for (int y = 0; y < m.length; y++) {
			for (int x = 0; x < m[y].length(); x++) {
				if (m[y].charAt(x) == c) out.add(x + y * m[0].length());
			}
		}
		return out;
	}

	@Override
	protected boolean build() {
		String[] m = map();
		int w = m[0].length(), h = m.length;
		setSize(w, h);
		feeling = Feeling.NONE;
		viewDistance = sight();
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int t;
				switch (m[y].charAt(x)) {
					case '#': t = Terrain.WALL; break;
					case ',': t = Terrain.EMPTY_DECO; break;
					case '=': case 'K': case 'G': t = Terrain.EMPTY_SP; break;
					case '~': t = Terrain.WATER; break;
					case '|': t = Terrain.STATUE; break;
					case 'b': t = Terrain.BARRICADE; break;
					case 'p': t = Terrain.PEDESTAL; break;
					case '*': t = Terrain.EMBERS; break;
					case 'o': t = Terrain.CHASM; break;
					case '+': t = Terrain.DOOR; break;
					case '^': t = Terrain.HIGH_GRASS; break;
					case 'H': t = Terrain.ENTRANCE; break;
					default: t = Terrain.EMPTY; break;
				}
				map[x + y * w] = t;
			}
		}
		transitions.clear();
		transitions.add(new LevelTransition(this, cellOf('H'), LevelTransition.Type.REGULAR_ENTRANCE, 0));
		return true;
	}

	//tudo entra na chegada (Trials.onArrive), para a fase recomeçar do mesmo jeito
	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
	}

	@Override
	public int randomRespawnCell(com.qsr.customspd.actors.Char ch) {
		return -1;
	}

	/** Guerreiro: a arena do rei, com a torcida do outro lado do fosso */
	public static class Arena extends TrialLevel {
		private static final String[] MAP = {
				"###################",
				"######.v.K.v.######",
				"###.v..v===v..v.###",
				"##v.ooooooooooo.v##",
				"##.oo.........oo.##",
				"#v.o..|.....|..o.v#",
				"#..o...........o..#",
				"#v.os....c....so.v#",
				"#..o...........o..#",
				"#v.o..|.....|..o.v#",
				"##.oo.........oo.##",
				"##v.oooo.s.oooo.v##",
				"####..oo...oo..####",
				"########.H.########",
				"###################",
		};
		@Override protected String[] map() { return MAP; }
		{ color1 = 0x9a7b4f; color2 = 0xd8b878; }

		@Override public String tilesTex() { return "environment/worlds/tiles_sand_prison.png"; }
		@Override public String waterTex() { return "environment/worlds/water_sand_prison.png"; }
		@Override public void playLevelMusic() { Music.INSTANCE.play(Assets.Music.CITY_1, true); }
	}

	/** Besteiro: a muralha, o fosso e o portão */
	public static class Fortress extends TrialLevel {
		private static final String[] MAP = {
				"#####################",
				"########..H..########",
				"###.......,.......###",
				"###...............###",
				"###..|.........|..###",
				"###...............###",
				"#ooooooooo.ooooooooo#",
				"#oooooooooGooooooooo#",
				"#oooooooo...oooooooo#",
				"#...................#",
				"#....#.........#....#",
				"#..,...............,#",
				"#......#.....#......#",
				"#...................#",
				"#...................#",
				"#...s.....s.....s...#",
				"#...................#",
				"#####################",
		};
		@Override protected String[] map() { return MAP; }
		{ color1 = 0x6a6a72; color2 = 0x9a9aa6; }

		@Override public String tilesTex() { return "environment/worlds/tiles_fortress.png"; }
		@Override public String waterTex() { return "environment/worlds/water_citadel.png"; }
		@Override public void playLevelMusic() { Music.INSTANCE.play(Assets.Music.PRISON_1, true); }
	}

	/** Espectral: a vila na neve onde ele morreu, sob a nevasca */
	public static class Snow extends TrialLevel {
		private static final String[] MAP = {
				"#################",
				"#####...*...#####",
				"###.....X.....###",
				"###..*.....*..###",
				"#####.......#####",
				"######.....######",
				"#.....,...,.....#",
				"#.###.......###.#",
				"#.#s+..,....+s#.#",
				"#.###.......###.#",
				"#.......*.......#",
				"#..,...###...,..#",
				"#.....#####.....#",
				"#.###.......###.#",
				"#.#.+s.....s+.#.#",
				"#.###...,...###.#",
				"#.......*.......#",
				"#...,.......,...#",
				"#.###..###..###.#",
				"#.#s+..#.#..+s#.#",
				"#.###..###..###.#",
				"#...............#",
				"#..,....H....,..#",
				"#################",
		};
		@Override protected String[] map() { return MAP; }
		@Override protected int sight() { return 5; }
		{ color1 = 0x8fa8c0; color2 = 0xe0ecf8; }

		@Override public String tilesTex() { return "environment/worlds/tiles_snow_town.png"; }
		@Override public String waterTex() { return "environment/worlds/water_snow_town.png"; }
		@Override public void playLevelMusic() { Music.INSTANCE.play(Assets.Music.HALLS_1, true); }
	}
}
