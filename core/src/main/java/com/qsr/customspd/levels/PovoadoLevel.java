package com.qsr.customspd.levels;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.particles.FlameParticle;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.Vila;
import com.qsr.customspd.levels.features.LevelTransition;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.particles.Emitter;

/**
 * Povoados das regiões 2 a 5 (Carn Dubh, Caer Rhew, Camulodun, Emain Ard): lugar seguro entre o chefe de uma
 * região e a seguinte. A escada de cima volta ao andar do chefe, a de baixo desce para a região; o Portal Arcano
 * abre o mapa. O mapa, as casas e as posições vêm de dungeon/[vila]_mapa.txt (tools/vilas/jogo.py) e o jeito das casas
 * está em james/Vila.java. Moradores, missões e mercador: james/Towns.java.
 */
public abstract class PovoadoLevel extends Level {

	/** 1 Carn Dubh, 2 Caer Rhew, 3 Camulodun, 4 Emain Ard (é a região do mapa, contando de 0) */
	abstract int region();

	public Vila.Plan plan() {
		return Vila.plan(Towns.KEYS[region()]);
	}

	/** 1-7 moradores, M mercador, P portal, Q quadro de avisos, E chegada (escada de cima), X escada para a região, A anciã */
	public int cellOf(char c) {
		return plan().spot(c);
	}

	@Override
	public void playLevelMusic() {
		String[] tracks = {Assets.Music.PRISON_1, Assets.Music.CAVES_1, Assets.Music.CITY_1, Assets.Music.HALLS_1};
		Music.INSTANCE.play(tracks[region() - 1], true);
	}

	@Override
	protected boolean build() {
		Vila.Plan p = plan();
		setSize(p.w, p.h);
		feeling = Feeling.NONE;
		viewDistance = 20;
		//o desenho cobre tudo: aqui só importa onde se pisa (placa é sólida e não tampa a vista)
		for (int i = 0; i < length(); i++) {
			char c = p.at(i % p.w, i / p.w);
			map[i] = c == '.' || c == 'd' ? Terrain.EMPTY : Terrain.SIGN;
		}
		map[cellOf('E')] = Terrain.ENTRANCE;
		map[cellOf('X')] = Terrain.EXIT;
		customTiles.add(new CustomLevel.CustomLevelTiles(p.art, p.w, p.h));
		customWalls.add(new CustomLevel.CustomLevelWalls(p.art, p.w, p.h));
		transitions.clear();
		transitions.add(new LevelTransition(this, cellOf('E'), LevelTransition.Type.REGULAR_ENTRANCE, 0));
		transitions.add(new LevelTransition(this, cellOf('X'), LevelTransition.Type.REGULAR_EXIT, 0));
		//portões e pontes: dali ainda não se sai, o herói só recebe o aviso (Hero)
		for (int road : p.roads) transitions.add(new LevelTransition(this, road, LevelTransition.Type.SURFACE, 0));
		return true;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		for (int[] f : plan().fires) {
			Emitter fire = new Emitter();
			fire.pos(f[0], f[1], f[2], f[3]);
			fire.pour(FlameParticle.FACTORY, 0.15f);
			visuals.add(fire);
		}
		return visuals;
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
