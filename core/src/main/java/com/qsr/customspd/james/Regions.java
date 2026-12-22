package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.modding.LevelScheme;

import java.util.List;

/**
 * As 5 regiões e as 26 mini regiões do mapa (docs/regioes/plano-regioes-decisoes.md), com os pontos
 * no mapa-múndi (interfaces/james_mapa_mundo.jpg, 832x1248) usados pelo menu dos andares.
 * Andares são os números mostrados na tela (a aldeia é o 1).
 *
 * Trava: a região seguinte só abre depois de vencer o chefe da anterior. Dentro de uma região,
 * só dá para ir até a mini região mais funda já alcançada (as das regiões vencidas ficam todas abertas).
 */
public class Regions {

	public static final int COUNT = 5;

	public static final String[] NAMES = {Tr.n("Sewers and nature"), Tr.n("Prison and terror"), Tr.n("Caves and ice"),
			Tr.n("City and tower"), Tr.n("Halls, abyss and space")};
	public static final String[] TOWNS = {Tr.n("Starting village"), Tr.n("Hamlet"), Tr.n("Small town"), Tr.n("City"), "Capital"};

	public static final String[][] MINI = {
			{Tr.n("Sewers"), Tr.n("Hive and spiders"), Tr.n("Beach"), Tr.n("Forest"), Tr.n("Gardens")},
			{Tr.n("Prison"), Tr.n("Crypt"), Tr.n("Cursed Temple"), Tr.n("Haunting"), Tr.n("Cold and orient")},
			{Tr.n("Caves"), Tr.n("Ice"), Tr.n("Gnolls and kobolds"), Tr.n("Lava and Dragon"), Tr.n("Gems")},
			{Tr.n("City"), Tr.n("Towers"), Tr.n("Temples"), Tr.n("Castles"), Tr.n("Villages")},
			{Tr.n("Halls"), Tr.n("Abyss"), Tr.n("Void"), Tr.n("Space lab"), Tr.n("Alien contain."), Tr.n("Ice and poison")}};

	/** primeiro andar de cada mini região */
	public static final int[][] FIRST = {
			{2, 8, 13, 18, 23},
			{28, 33, 38, 43, 48},
			{53, 59, 64, 69, 74},
			{79, 85, 91, 96, 101},
			{106, 112, 117, 122, 127, 132}};

	/** andar do chefe que fecha cada região */
	public static final int[] BOSS = {27, 52, 78, 105, 136};

	// ---- pontos no mapa (pixels do mapa-múndi) ----

	/** povoado de cada região */
	public static final float[][] TOWN_AT = {{305, 1095}, {570, 990}, {580, 712}, {300, 482}, {500, 232}};

	/** caminho do mapa-múndi entre o povoado i e o i+1 (pontos do meio) */
	public static final float[][][] WORLD_PATH = {
			{{380, 1080}, {450, 1040}, {520, 1010}},
			{{610, 930}, {600, 860}, {575, 790}},
			{{500, 690}, {440, 650}, {380, 580}, {330, 520}},
			{{340, 420}, {400, 370}, {450, 310}, {480, 260}}};

	/** recorte do mapa para a tela de cada região: x, y, largura, altura */
	public static final float[][] CROP = {
			{50, 780, 420, 400},
			{410, 790, 360, 330},
			{440, 560, 330, 300},
			{50, 350, 430, 330},
			{80, 60, 690, 320}};

	/** ponto de cada mini região no mapa */
	public static final float[][][] MINI_AT = {
			{{270, 975}, {225, 905}, {112, 1100}, {128, 885}, {320, 832}},
			{{470, 928}, {497, 1070}, {660, 1062}, {680, 905}, {620, 832}},
			{{495, 690}, {525, 640}, {600, 645}, {715, 690}, {535, 808}},
			{{392, 420}, {192, 412}, {108, 492}, {140, 628}, {330, 602}},
			{{140, 272}, {240, 215}, {315, 238}, {392, 125}, {690, 282}, {620, 322}}};

	/** o mapa atual é o do jogo (137 andares com os chefes no lugar); mods com outro mapa usam o portal antigo */
	public static boolean fits() {
		if (Dungeon.layout == null) return false;
		List<String> path = Floors.path();
		if (path.size() < BOSS[COUNT - 1]) return false;
		for (int b : BOSS) {
			LevelScheme s = Dungeon.layout.getDungeon().get(path.get(b - 1));
			if (s == null || !s.getBoss()) return false;
		}
		return true;
	}

	/** andar mais fundo alcançado (número mostrado) */
	public static int deepest() {
		if (Dungeon.hero == null) return 0;
		return Ending.state(Dungeon.hero).deepestDepth;
	}

	/** chefe da região vencido: morreu (Towns.onDeath) ou o herói já chegou num andar depois dele (o chefe tranca a saída) */
	public static boolean beaten(int region) {
		if (Dungeon.hero != null && (Ending.state(Dungeon.hero).bossDown & (1 << region)) != 0) return true;
		return deepest() > BOSS[region];
	}

	public static boolean open(int region) {
		return region == 0 || beaten(region - 1);
	}

	public static boolean miniOpen(int region, int mini) {
		if (!open(region)) return false;
		return mini == 0 || deepest() >= FIRST[region][mini];
	}

	/** região mais funda já aberta */
	public static int frontier() {
		int r = 0;
		while (r + 1 < COUNT && open(r + 1)) r++;
		return r;
	}

	/** mini região mais funda aberta dentro da região */
	public static int miniFrontier(int region) {
		int m = 0;
		while (m + 1 < MINI[region].length && miniOpen(region, m + 1)) m++;
		return m;
	}

	public static int last(int region, int mini) {
		return mini + 1 < FIRST[region].length ? FIRST[region][mini + 1] - 1 : BOSS[region];
	}

	/** nome do andar (chave do dungeon.json) para o número mostrado */
	public static String floor(int number) {
		List<String> path = Floors.path();
		if (number < 1 || number > path.size()) return null;
		return path.get(number - 1);
	}
}
