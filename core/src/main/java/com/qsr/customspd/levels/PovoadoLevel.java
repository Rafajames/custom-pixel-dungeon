package com.qsr.customspd.levels;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.WndQuestBoard;
import com.qsr.customspd.levels.features.LevelTransition;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;

/**
 * Povoados das regiões 2 a 5 (Carn Dubh, Caer Rhew, Camulodún, Emain Ard): lugar seguro entre o chefe de uma
 * região e a seguinte. A escada de cima volta ao andar do chefe, a de baixo desce para a região; o Portal Arcano
 * abre o mapa. Moradores, missões e mercador: james/Towns.java.
 *
 * # parede  . chão  , chão com detalhe  = chão especial  " grama  ^ grama alta  % plantação  ~ água
 * | estátua  T túmulo  B estante  o poço seco  p pedestal  * brasas  b barricada  + porta
 * Q quadro de avisos (2x2, desenho em WndQuestBoard.Tiles)
 * E chegada (escada de cima)  X escada para a região  P portal  M mercador  1-7 moradores
 */
public abstract class PovoadoLevel extends Level {

	public static final String[][] MAPS = {
		{
			"##############################",
			"#,,,,,,,,,,,,,,,,,,,,,,,,,,,,#",
			"#,.E......,,,,,,,\"\"\"\"\"\"\"\"\"\"\",#",
			"#,........,,,,,,,\"T\"T\"T\"T\"T\",#",
			"#,........,,,,,,,\"\"\"\"\"\"\"\"\"\"\",#",
			"#,,,,,,,,,,,,,,,,\"T\"T\"T\"T\"T\",#",
			"#,########,,,,,,,\"\"\"\"\"\"\"\"\"\"\",#",
			"#,#BBBBBB#,,,,,,,\"T\"T\"T\"T\"T\",#",
			"#,#======#,,QQ,,,\"\"\"\"\"\"\"\"\"\"\",#",
			"#,#==|=|=#,,QQ,P,\"\"\"\"1\"\"\"\"\"\",#",
			"#,#===2==#,,,,,,,^^^^^^^^^^^,#",
			"#,#======#,|======|,,,,,,,,,,#",
			"#,####+###,==5=====,,,,,,,,,,#",
			"#,,,,,,,,,,===o====,,,,,,,,,,#",
			"#,,*7*,,,,,========,###+####,#",
			"#,####+###,|======|,#B....B#,#",
			"#,#b....b#,,,,,,,,,,#......#,#",
			"#,#......#,,,,,,,,,,#..M...#,#",
			"#,...3...#,,6,,,4,,,#......#,#",
			"#,#.......,,,,,,,,,,#......#,#",
			"#,#bb....#,\"\"\"\"\"\"\"\",########,#",
			"#,########,\"^^^^^^\",,,,,,,X,,#",
			"#,,,,,,,,,,,,,,,,,,,,,,,,,,,,#",
			"##############################"
		},
		{
			"##############################",
			"#............................#",
			"#.E................~~~~~~~~~.#",
			"#................~~~~~~~~~~~.#",
			"#................~~~~~~~~~~~.#",
			"#.########......5~~~~~~~~~~~.#",
			"#.#**,,,|#.......~~~~~~~~~~~.#",
			"#.#,,,,,,#.....QQ.~~~~~~~~~..#",
			"#.#,,1,,,#...P.QQ............#",
			"#.#,,,,,,#.,,,,,,,...........#",
			"#.#,,,,,,#.,,,,,,,..########.#",
			"#.####+###.,,,|,,,..#.b...b#.#",
			"#..........,,,,,,,..+......#.#",
			"#..........,6,,4,,..#...2..#.#",
			"#..........,,,,,,,..#......#.#",
			"#.#######...........########.#",
			"#.#^\"\"\"\"#....................#",
			"#.#\"\"\"\"\"#.\"\"\"\".....###+####..#",
			"#.#\"\"3\"\"+.\"\"\"\".....#......#..#",
			"#.#\"\"\"\"\"#.\"\"\"\"...7.#..M...#..#",
			"#.#\"\"\"\"^#.\"\"\"\".....#......#..#",
			"#.#######.\"\"\"\".....########X.#",
			"#............................#",
			"##############################"
		},
		{
			"##############################",
			"#............................#",
			"#.............E..............#",
			"#.........................X..#",
			"#....|....|........|....|....#",
			"##############++##############",
			"#............................#",
			"#.#########........#########.#",
			"#.#|=====|#........#BBBBBBB#.#",
			"#.#===1===#........#.......#.#",
			"#.#=======#.....QQ.#B..2..B#.#",
			"#.#=======#...P.QQ.#.......#.#",
			"#.####+####........####+####.#",
			"#..A.......|======|..........#",
			"#..........========..........#",
			"#.########.==~~~~==.########.#",
			"#.#,,,,,,#.==~~~~==.#......#.#",
			"#.#,B,,,,#.=5======.#...M..#.#",
			"#.#,,,,,,+.|======|.+......#.#",
			"#.#,,3,,,#..........#......#.#",
			"#.#|,,,,,#...7..6...#.b..4.#.#",
			"#.########..........########.#",
			"#............................#",
			"##############################"
		},
		{
			"##############################",
			"#,,,,,,,,,,,,,,,,,,,,,,,,,,,,#",
			"#,X,,,,,##############,,,,,,,#",
			"#,,,,,,,#B====p=====B#,,,,,,,#",
			"#,,,,,,,#=|===1====|=#,,,,,,,#",
			"#,,,,,,,#============#,,,,,,,#",
			"#,,,,,,,#============#,,,,,,,#",
			"#,,,,,,,#=|========|=#,,,,,,,#",
			"#,,,,,,,#============#,,,,,,,#",
			"#,,,,,,,######+#######,,,,,,,#",
			"#,,,,,,,,,,,,,,,,,,QQ,########",
			"#\"\"\"\"\"\"\"\",,,,,,,,P,QQ,#....b##",
			"#\"^^^\"\"\"\",|========|,,#.....##",
			"#\"^^^\"o\"\",==========,,+..3..##",
			"#\"^^^\"\"\"\",====o=====,,#.....##",
			"#\"\"\"\"\"\"\"\",==4=======,,#....b##",
			"#\"\"\"2\"\"\"\",==========,,########",
			"#\"\"\"\"\"\"\"\",|========|,,,,,,,,,#",
			"#\"\"\"\"^^^\",,,,,,,,,,,,###+#####",
			"#\"\"\"\"^^^\",,,,,,,5,,,,#......##",
			"#\"\"\"\"^^^\",6,,,,,,,,,,#..M...##",
			"#\"\"\"\"\"\"\"\",,,,,E,,,,,,#......##",
			"#,,,,,,,,,,,,,,,,,,,,#########",
			"##############################"
		}};

	/** 1 Carn Dubh, 2 Caer Rhew, 3 Camulodún, 4 Emain Ard (é a região do mapa, contando de 0) */
	abstract int region();

	private String[] map() {
		return MAPS[region() - 1];
	}

	public int cellOf(char c) {
		String[] m = map();
		for (int y = 0; y < m.length; y++) {
			int x = m[y].indexOf(c);
			if (x >= 0) return x + y * m[0].length();
		}
		return -1;
	}

	@Override
	public void playLevelMusic() {
		String[] tracks = {Assets.Music.PRISON_1, Assets.Music.CAVES_1, Assets.Music.CITY_1, Assets.Music.HALLS_1};
		Music.INSTANCE.play(tracks[region() - 1], true);
	}

	@Override
	protected boolean build() {
		String[] m = map();
		int w = m[0].length(), h = m.length;
		setSize(w, h);
		feeling = Feeling.NONE;
		viewDistance = 24;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int t;
				char ch = m[y].charAt(x);
				//moradores, mercador e portal ficam no mesmo chão do lado
				if (Character.isDigit(ch) || ch == 'M' || ch == 'P' || ch == 'Q') {
					char side = m[y].charAt(x - 1);
					if (side == 'Q') side = m[y].charAt(x - 2);
					if (side == ',' || side == '=' || side == '"' || side == '.') ch = side;
					else ch = '.';
				}
				switch (ch) {
					case '#': t = Terrain.WALL; break;
					case ',': t = Terrain.EMPTY_DECO; break;
					case '=': t = Terrain.EMPTY_SP; break;
					case '"': t = Terrain.GRASS; break;
					case '^': t = Terrain.HIGH_GRASS; break;
					case '%': t = Terrain.FURROWED_GRASS; break;
					case '~': t = Terrain.WATER; break;
					case '|': t = Terrain.STATUE; break;
					case 'T': t = Terrain.STATUE_SP; break;
					case 'B': t = Terrain.BOOKSHELF; break;
					case 'o': t = Terrain.EMPTY_WELL; break;
					case 'p': t = Terrain.PEDESTAL; break;
					case '*': t = Terrain.EMBERS; break;
					case 'b': t = Terrain.BARRICADE; break;
					case '+': t = Terrain.DOOR; break;
					case 'E': t = Terrain.ENTRANCE; break;
					case 'X': t = Terrain.EXIT; break;
					default: t = Terrain.EMPTY; break;
				}
				map[x + y * w] = t;
			}
		}
		int board = cellOf('Q');
		WndQuestBoard.Tiles tiles = new WndQuestBoard.Tiles();
		tiles.pos(board % w, board / w);
		customTiles.add(tiles);
		transitions.clear();
		transitions.add(new LevelTransition(this, cellOf('E'), LevelTransition.Type.REGULAR_ENTRANCE, 0));
		transitions.add(new LevelTransition(this, cellOf('X'), LevelTransition.Type.REGULAR_EXIT, 0));
		return true;
	}

	/** o quadro de avisos é sólido, mas o chão continua aparecendo por baixo dele */
	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		int board = cellOf('Q');
		for (int c : new int[]{board, board + 1, board + width(), board + width() + 1}) {
			passable[c] = avoid[c] = false;
			solid[c] = true;
		}
	}

	@Override
	protected void createMobs() {
		Towns.populate(this, region());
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
		return -1;
	}

	public static class CarnDubh extends PovoadoLevel {
		{ color1 = 0x4b5a3a; color2 = 0x6f7f53; }
		@Override int region() { return 1; }
		@Override public String tilesTex() { return Assets.Environment.TILES_PRISON; }
		@Override public String waterTex() { return Asset.getAssetFilePath(GeneralAsset.WATER_PRISON); }
	}

	public static class CaerRhew extends PovoadoLevel {
		{ color1 = 0x8aa4b8; color2 = 0xc8d8e4; }
		@Override int region() { return 2; }
		@Override public String tilesTex() { return "environment/worlds/tiles_snow_town.png"; }
		@Override public String waterTex() { return "environment/worlds/water_snow_town.png"; }
	}

	public static class Camulodun extends PovoadoLevel {
		{ color1 = 0x8a6a5a; color2 = 0xb08a78; }
		@Override int region() { return 3; }
		@Override public String tilesTex() { return "environment/worlds/tiles_citadel.png"; }
		@Override public String waterTex() { return Asset.getAssetFilePath(GeneralAsset.WATER_CITY); }
	}

	public static class EmainArd extends PovoadoLevel {
		{ color1 = 0x6a6a6a; color2 = 0x9a9a9a; }
		@Override int region() { return 4; }
		@Override public String tilesTex() { return "environment/worlds/tiles_stone_temple.png"; }
		@Override public String waterTex() { return Asset.getAssetFilePath(GeneralAsset.WATER_CITY); }
	}
}
