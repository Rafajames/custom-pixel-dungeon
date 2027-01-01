package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.levels.CustomLevel;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.modding.ModManager;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

/**
 * A vila inicial grande (James, 31/12): casas vistas de fora, com telhado, que se abrem quando o herói passa da porta.
 * Mapa e desenhos: tools/make_vila_maior.py. As posições abaixo são as mesmas dele; a tabela de casas também.
 */
public class Vila {

	public static final int WIDTH = 54, HEIGHT = 49;

	/** onde o herói chega (na praça, ao lado do portal) */
	public static final int ARRIVE_X = 24, ARRIVE_Y = 20;

	/** cada casa: x, y, largura e altura no mapa, e onde o desenho de fora começa na folha Vila_telhados.png */
	private static final int[][] HOUSES = {
		{23, 5, 9, 8, 0, 0}, //taverna
		{8, 6, 6, 8, 152, 0}, //alquimista
		{19, 29, 8, 8, 256, 0}, //templo
		{35, 21, 8, 7, 392, 0}, //loja
		{6, 29, 7, 6, 0, 150}, //runista
		{40, 12, 6, 6, 120, 150}, //padaria
		{28, 31, 6, 6, 224, 150}, //família do Velho Anselmo
		{10, 18, 6, 5, 328, 150}, //pescador
		{41, 30, 5, 5, 432, 150}, //fazendeiro
	};
	/** o telhado passa 4 pixels de cada lado e 22 acima da casa */
	private static final int SIDE = 4, ABOVE = 22, TILE = 16;

	private static String[] map;

	/** o andar é a vila grande do jogo (e não a de um mod) */
	public static boolean on(Level level) {
		return level instanceof CustomLevel && level.width() == WIDTH && level.height() == HEIGHT && "Town".equals(Dungeon.levelName);
	}

	public static int cell(int x, int y) {
		return x + y * WIDTH;
	}

	/** letra da casa do mapa (Vila_mapa.txt): '.' livre, 'd' porta; as outras dizem o que há ali */
	private static char at(int x, int y) {
		if (map == null) map = Gdx.files.internal("dungeon/Vila_mapa.txt").readString("UTF-8").split("\\r?\\n");
		return x < 0 || y < 0 || x >= WIDTH || y >= HEIGHT ? 'a' : map[y].charAt(x);
	}

	/** número da casa que cobre esta posição; -1 na rua */
	private static int house(int cell) {
		int x = cell % WIDTH, y = cell / WIDTH;
		for (int i = 0; i < HOUSES.length; i++) {
			int[] h = HOUSES[i];
			if (x >= h[0] && x < h[0] + h[2] && y >= h[1] && y < h[1] + h[3]) return i;
		}
		return -1;
	}

	/** tocar na parede ou no telhado de uma casa fechada leva até a porta dela */
	public static int doorFor(int cell, int heroPos) {
		if (!on(Dungeon.level) || cell < 0 || Dungeon.level.passable[cell]) return cell;
		//a última casa da estrada é a borda do mapa, que não se pisa: vale a saída, logo antes dela
		int x = cell % WIDTH, y = cell / WIDTH;
		if (at(x, y) == '.' && y == HEIGHT - 1) return cell - WIDTH;
		if (at(x, y) == '.' && x == WIDTH - 1) return cell - 1;
		int h = house(cell);
		return h < 0 || h == house(heroPos) ? cell : cell(HOUSES[h][0] + HOUSES[h][2] / 2, HOUSES[h][1] + HOUSES[h][3] - 1);
	}

	/** porta ou portão: morador que passeia não para aqui, para não fechar a passagem */
	static boolean narrow(int cell) {
		if (!on(Dungeon.level)) return false;
		int x = cell % WIDTH, y = cell / WIDTH;
		return at(x, y) == 'd' || at(x, y - 1) == 'd' || y >= 41 || x >= 46 || y <= 11 && x >= 34;
	}

	/** encostar neste sólido abre a descrição? Árvore, cerca e parede não: só atrapalharia */
	public static boolean readable(int cell) {
		if (!on(Dungeon.level)) return true;
		char c = at(cell % WIDTH, cell / WIDTH);
		return c == 'm' || c == 's';
	}

	public static String name(int x, int y) {
		int h = house(cell(x, y));
		if (h >= 0 && h != house(Dungeon.hero.pos)) return Tr.t("House");
		switch (at(x, y)) {
			case 'a': return Tr.t("Pine trees");
			case 'p': return Tr.t("Palisade");
			case 'w': case 'r': return Tr.t("Wall");
			case 'm': return Tr.t("Furniture");
			case 'h': return Tr.t("Vegetable garden");
			case 'f': return Tr.t("Campfire");
			case 'g': return Tr.t("Hole in the ice");
			case 's': return Tr.t("Carved stone");
			case 'b': return Tr.t("Village things");
			default: return null;
		}
	}

	public static String desc(int x, int y) {
		int h = house(cell(x, y));
		if (h >= 0 && h != house(Dungeon.hero.pos)) return Tr.t("Someone lives here. Go through the door to see the inside.");
		switch (at(x, y)) {
			case 'a': return Tr.t("The forest around the village, covered in snow.");
			case 'p': return Tr.t("Sharpened logs that keep the village safe. The gates are to the south, to the east and at the dungeon.");
			case 'w': case 'r': return Tr.t("Solid. There is no way through here.");
			case 'm': return Tr.t("It belongs to whoever lives here. Better not touch anything.");
			case 'h': return Tr.t("The Farmer insists on planting even in this cold.");
			case 'f': return Tr.t("The villagers warm themselves here at night.");
			case 'g': return Tr.t("The Fisherman opens it again every morning.");
			case 's': return Tr.t("Master Teobaldo practices his runes on these stones.");
			case 'b': return Tr.t("It belongs to the villagers. Better not touch anything.");
			default: return null;
		}
	}

	/** os telhados, por cima dos moradores e das paredes; some o da casa em que o herói está */
	public static class Roofs extends Group {

		private final Image[] roofs = new Image[HOUSES.length];

		public Roofs() {
			String sheet = ModManager.INSTANCE.getModdedAssetFilePath("dungeon/Vila_telhados.png");
			int inside = house(Dungeon.hero.pos);
			for (int i = 0; i < roofs.length; i++) {
				int[] h = HOUSES[i];
				Image r = new Image(sheet, h[4], h[5], h[2] * TILE + 2 * SIDE, h[3] * TILE + ABOVE);
				r.x = h[0] * TILE - SIDE;
				r.y = h[1] * TILE - ABOVE;
				r.alpha(i == inside ? 0 : 1);
				r.visible = i != inside;
				roofs[i] = r;
				add(r);
			}
		}

		@Override
		public void update() {
			super.update();
			if (Dungeon.hero == null) return;
			int inside = house(Dungeon.hero.pos);
			for (int i = 0; i < roofs.length; i++) {
				float a = roofs[i].alpha() + (i == inside ? -4 : 4) * Game.elapsed;
				a = Math.max(0, Math.min(1, a));
				roofs[i].alpha(a);
				roofs[i].visible = a > 0;
			}
		}
	}
}
