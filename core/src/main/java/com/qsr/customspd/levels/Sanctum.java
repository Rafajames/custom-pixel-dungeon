package com.qsr.customspd.levels;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.james.Ending;
import com.qsr.customspd.james.Guardian;
import com.qsr.customspd.james.Story;
import com.qsr.customspd.levels.features.LevelTransition;
import com.watabou.noosa.audio.Music;

/**
 * O Santuário Partido: a dimensão para onde o amuleto puxa o herói e a Sacerdotisa no ritual.
 * Sala fechada; a Sacerdotisa fica presa no altar atrás de uma barreira de cristais que só cai
 * quando o Cavaleiro Caído morre. Não há saída: depois da escolha final o jogo leva de volta à vila.
 */
public class Sanctum extends Level {

	public static final String NAME = "Santuario";

	// # parede  , chão com detalhe  = chão especial  | estátua  A altar (Sacerdotisa)
	// x cristal da barreira  G Cavaleiro Caído  H chegada do herói
	private static final String[] MAP = {
			"###############",
			"###############",
			"#,,,,,=A=,,,,,#",
			"#,,,,=====,,,,#",
			"#.............#",
			"#|...........|#",
			"#xxxxxxxxxxxxx#",
			"#.............#",
			"#.............#",
			"#..|.......|..#",
			"#.............#",
			"#......G......#",
			"#.............#",
			"#..|.......|..#",
			"#.............#",
			"#.............#",
			"#......H......#",
			"###############",
	};
	public static final int W = 15, H = MAP.length;
	/** primeira linha de chão abaixo da barreira: o Cavaleiro e o que ele chama só ficam daqui para baixo */
	public static final int FIGHT_TOP = 7;

	{
		color1 = 0x3b116c;
		color2 = 0x662d91;
	}

	public static int cell(char c) {
		for (int y = 0; y < H; y++) {
			int x = MAP[y].indexOf(c);
			if (x >= 0) return x + y * W;
		}
		return -1;
	}

	public static int start() {
		return cell('H');
	}

	/** casa onde a luta acontece (abaixo da barreira) */
	public static boolean fightCell(int cell) {
		return cell / W >= FIGHT_TOP;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_HALLS;
	}

	@Override
	public String waterTex() {
		return Asset.getAssetFilePath(GeneralAsset.WATER_HALLS);
	}

	@Override
	public void playLevelMusic() {
		boolean fight = false;
		for (Mob m : mobs) if (m instanceof Guardian) fight = true;
		Music.INSTANCE.play(fight ? Assets.Music.HALLS_BOSS : Assets.Music.HALLS_1, true);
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
					case ',': t = Terrain.EMPTY_DECO; break;
					case '=': case 'A': t = Terrain.EMPTY_SP; break;
					case '|': t = Terrain.STATUE; break;
					default: t = Terrain.EMPTY; break;
				}
				map[x + y * W] = t;
			}
		}
		//a chegada é a "entrada", mas ela não leva a lugar nenhum (Bosses.blockTransition): daqui não se volta a pé
		transitions.clear();
		transitions.add(new LevelTransition(this, start(), LevelTransition.Type.REGULAR_ENTRANCE, 0));
		return true;
	}

	@Override
	protected void createMobs() {
		Story.Bound priestess = new Story.Bound();
		priestess.pos = cell('A');
		mobs.add(priestess);
		for (int x = 0; x < W; x++) {
			if (MAP[6].charAt(x) != 'x') continue;
			Story.Barrier b = new Story.Barrier();
			b.pos = x + 6 * W;
			mobs.add(b);
		}
		boolean beaten = Dungeon.hero != null && Ending.state(Dungeon.hero).defeated;
		if (!beaten && Dungeon.hero != null) {
			Guardian g = Guardian.create(Dungeon.hero);
			g.pos = cell('G');
			mobs.add(g);
		}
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
		for (int c = W * FIGHT_TOP; c < length(); c++) {
			if (passable[c] && Actor.findChar(c) == null) return c;
		}
		return -1;
	}
}
