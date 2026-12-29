package com.qsr.customspd.levels;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.james.Sim;
import com.qsr.customspd.levels.features.LevelTransition;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;

import java.util.Arrays;

/**
 * A sala de simulação (james/Sim.java): um salão aberto com um lago, um mato, colunas, um canto apertado com porta e um
 * trecho de grama seca, para testar golpe, tiro, poder e varinha em todo tipo de chão. O piso é o do andar simulado.
 */
public class SimLevel extends Level {

	// # parede  . chão  ~ água  ^ mato alto  , grama  | estátua  : enfeite  + porta  H chegada
	private static final String[] MAP = {
			"###################################",
			"#^^^^^^,,.................,~~~~~~~#",
			"#^^^^^,,...................~~~~~~~#",
			"#^^^^,,.....................~~~~~~#",
			"#^^^,,.......................~~~~~#",
			"#,,,..........................~~~~#",
			"#..............:...:...........~~.#",
			"#.................................#",
			"#.....|.....................|.....#",
			"#.................................#",
			"#.................................#",
			"#..........:...........:..........#",
			"#.................................#",
			"#.................................#",
			"#.....|.....................|.....#",
			"#.................................#",
			"#..............:...:..............#",
			"###+####.................####.....#",
			"#......#.................#........#",
			"#......#.................#..,,,,..#",
			"#......+.................+..,,,,..#",
			"#......#.................#..,,,,..#",
			"#......#........H........#........#",
			"###################################",
	};
	public static final int W = MAP[0].length(), H = MAP.length;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override public String tilesTex() { return Sim.scenery().tilesTex(); }
	@Override public String waterTex() { return Sim.scenery().waterTex(); }

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.CITY_1, true);
	}

	@Override
	protected boolean build() {
		setSize(W, H);
		feeling = Feeling.NONE;
		viewDistance = 16;
		transitions.clear();
		for (int y = 0; y < H; y++) {
			for (int x = 0; x < W; x++) {
				int c = x + y * W, t;
				switch (MAP[y].charAt(x)) {
					case '#': t = Terrain.WALL; break;
					case '~': t = Terrain.WATER; break;
					case '^': t = Terrain.HIGH_GRASS; break;
					case ',': t = Terrain.GRASS; break;
					case '|': t = Terrain.STATUE; break;
					case ':': t = Terrain.EMPTY_DECO; break;
					case '+': t = Terrain.DOOR; break;
					case 'H':
						t = Terrain.ENTRANCE;
						transitions.add(new LevelTransition(this, c, LevelTransition.Type.REGULAR_ENTRANCE, 0));
						break;
					default: t = Terrain.EMPTY; break;
				}
				map[c] = t;
			}
		}
		return true;
	}

	/** a sala inteira já aparece no mapa */
	@Override
	public void create() {
		super.create();
		for (int i = 0; i < length(); i++) mapped[i] = discoverable[i];
		Arrays.fill(visited, false);
	}

	@Override protected void createMobs() {}
	@Override protected void createItems() {}
	@Override public Actor addRespawner() { return null; }

	@Override
	public int randomRespawnCell(Char ch) {
		for (int i = 0; i < 500; i++) {
			int c = Random.Int(length());
			if (passable[c] && map[c] != Terrain.ENTRANCE && Actor.findChar(c) == null
					&& (ch == null || !Char.hasProp(ch, Char.Property.LARGE) || openSpace[c])) return c;
		}
		return -1;
	}
}
