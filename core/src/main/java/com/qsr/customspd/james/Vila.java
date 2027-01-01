package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.levels.CustomLevel;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.PovoadoLevel;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.modding.ModManager;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * As cinco vilas grandes: casas vistas de fora, com telhado, que se abrem quando o herói passa da porta.
 * A inicial (James, 31/12) vem de tools/make_vila_maior.py; as outras quatro (01/01), de tools/vilas/jogo.py. Cada uma tem
 * em assets/dungeon/ os arquivos _tiles (chão), _walls (por cima do herói), _telhados e _mapa.txt (uma letra por casa do
 * mapa e, nas quatro, também as casas, os moradores e as saídas).
 */
public class Vila {

	public static final int WIDTH = 54, HEIGHT = 49;

	/** onde o herói chega na vila inicial (na praça, ao lado do portal) */
	public static final int ARRIVE_X = 24, ARRIVE_Y = 20;

	/** casas da vila inicial: x, y, largura e altura no mapa, e onde o desenho de fora começa na folha Vila_telhados.png */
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
	/** na vila inicial o telhado passa 4 pixels de cada lado e 22 acima da casa */
	private static final int SIDE = 4, ABOVE = 22, TILE = 16;

	/** uma vila: o mapa de letras e o que há nele */
	public static class Plan {
		public final String art;
		public final int w, h;
		final String[] map;
		/** x, y, largura, altura, coluna da porta, desenho na folha (x, y, largura, altura) e onde ele fica em pixels */
		final ArrayList<int[]> houses = new ArrayList<>();
		/** moradores (1-7), mercador M, portal P, quadro Q, escadas E e X, anciã A */
		private final HashMap<Character, Integer> spots = new HashMap<>();
		/** fim das estradas: dali ainda não dá para sair */
		public final ArrayList<Integer> roads = new ArrayList<>();
		/** fogo aceso, em pixels: x, y, largura, altura */
		public final ArrayList<int[]> fires = new ArrayList<>();

		private Plan(String art) {
			this.art = art;
			String[] lines = Gdx.files.internal("dungeon/" + art + "_mapa.txt").readString("UTF-8").split("\\r?\\n");
			if (!Character.isDigit(lines[0].charAt(0))) {
				w = WIDTH;
				h = HEIGHT;
				map = lines;
				for (int[] r : HOUSES) houses.add(new int[]{r[0], r[1], r[2], r[3], r[0] + r[2] / 2, r[4], r[5], r[2] * TILE + 2 * SIDE, r[3] * TILE + ABOVE,
						r[0] * TILE - SIDE, r[1] * TILE - ABOVE});
				return;
			}
			String[] size = lines[0].split(" ");
			w = Integer.parseInt(size[0]);
			h = Integer.parseInt(size[1]);
			map = Arrays.copyOfRange(lines, 1, h + 1);
			for (int i = h + 1; i < lines.length; i++) {
				String[] p = lines[i].split(" ");
				if (p[0].equals("lugar")) {
					spots.put(p[1].charAt(0), Integer.parseInt(p[2]) + Integer.parseInt(p[3]) * w);
					continue;
				}
				int[] n = new int[p.length - 1];
				for (int j = 0; j < n.length; j++) n[j] = Integer.parseInt(p[j + 1]);
				if (p[0].equals("casa")) houses.add(n);
				else if (p[0].equals("estrada")) roads.add(n[0] + n[1] * w);
				else if (p[0].equals("fogo")) fires.add(n);
			}
		}

		/** só para as conferências */
		public ArrayList<int[]> houses() {
			return houses;
		}

		/** '.' livre, 'd' porta; as outras letras dizem o que há ali */
		public char at(int x, int y) {
			return x < 0 || y < 0 || x >= w || y >= h ? 'a' : map[y].charAt(x);
		}

		/** casa do mapa onde fica esta letra de morador, ou -1 */
		public int spot(char c) {
			Integer cell = spots.get(c);
			return cell == null ? -1 : cell;
		}

		/** número da casa que cobre esta posição; -1 na rua */
		int house(int cell) {
			int x = cell % w, y = cell / w;
			for (int i = 0; i < houses.size(); i++) {
				int[] r = houses.get(i);
				if (x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3]) return i;
			}
			return -1;
		}

		/** casa cujo telhado cobre esta posição, mesmo acima das paredes dela */
		int roof(int cell) {
			int i = house(cell);
			if (i >= 0 || at(cell % w, cell / w) != 'o') return i;
			int x = cell % w * TILE + TILE / 2, y = cell / w * TILE + TILE / 2;
			for (i = 0; i < houses.size(); i++) {
				int[] r = houses.get(i);
				if (x >= r[9] && x < r[9] + r[7] && y >= r[10] && y < r[10] + r[8]) return i;
			}
			return -1;
		}
	}

	private static final HashMap<String, Plan> plans = new HashMap<>();

	/** o mapa da vila deste povoado (nome do andar) */
	public static synchronized Plan plan(String art) {
		Plan p = plans.get(art);
		if (p == null) plans.put(art, p = new Plan(art));
		return p;
	}

	private static Plan plan(Level level) {
		if (level instanceof PovoadoLevel) return ((PovoadoLevel) level).plan();
		return on(level) ? plan("Vila") : null;
	}

	/** o andar é a vila inicial grande do jogo (e não a de um mod) */
	public static boolean on(Level level) {
		return level instanceof CustomLevel && level.width() == WIDTH && level.height() == HEIGHT && "Town".equals(Dungeon.levelName);
	}

	/** qualquer uma das cinco vilas grandes */
	public static boolean any(Level level) {
		return level instanceof PovoadoLevel || on(level);
	}

	/** posição na vila inicial */
	public static int cell(int x, int y) {
		return x + y * WIDTH;
	}

	/** tocar na parede ou no telhado de uma casa fechada leva até a porta dela */
	public static int doorFor(int cell, int heroPos) {
		Plan p = plan(Dungeon.level);
		if (p == null || cell < 0 || Dungeon.level.passable[cell]) return cell;
		//a última casa da estrada é a borda do mapa, que não se pisa: vale a saída, logo antes dela
		int x = cell % p.w, y = cell / p.w;
		if (p.at(x, y) == '.' && y == p.h - 1) return cell - p.w;
		if (p.at(x, y) == '.' && x == p.w - 1) return cell - 1;
		int h = p.roof(cell);
		if (h < 0 || h == p.house(heroPos)) return cell;
		int[] r = p.houses.get(h);
		return r[4] + (r[1] + r[3] - 1) * p.w;
	}

	/** porta, portão ou passagem apertada: morador que passeia não para aqui, para não fechar o caminho */
	static boolean narrow(int cell) {
		Plan p = plan(Dungeon.level);
		if (p == null) return false;
		int x = cell % p.w, y = cell / p.w;
		if (p.at(x, y) == 'd' || p.at(x, y - 1) == 'd') return true;
		if (on(Dungeon.level)) return y >= 41 || x >= 46 || y <= 11 && x >= 34;
		for (int exit : p.roads) if (Dungeon.level.distance(exit, cell) < 7) return true;
		int free = 0;
		for (int i : PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[cell + i]) free++;
		return free < 5 || Dungeon.level.adjacent(cell, p.spot('P')) || Dungeon.level.distance(cell, p.spot('E')) < 4 || Dungeon.level.distance(cell, p.spot('X')) < 4;
	}

	/** encostar neste sólido abre a descrição? Árvore, cerca e parede não: só atrapalharia */
	public static boolean readable(int cell) {
		Plan p = plan(Dungeon.level);
		if (p == null) return true;
		char c = p.at(cell % p.w, cell / p.w);
		return c == 'm' || c == 's' || c == 't' || c == 'n' || c == 'k';
	}

	private static boolean closed(Plan p, int cell) {
		int h = p.roof(cell);
		return h >= 0 && h != p.house(Dungeon.hero.pos);
	}

	public static String name(int x, int y) {
		Plan p = plan(Dungeon.level);
		if (closed(p, x + y * p.w)) return Tr.t("House");
		boolean first = on(Dungeon.level);
		switch (p.at(x, y)) {
			case 'a': return first ? Tr.t("Pine trees") : Tr.t("Trees");
			case 'p': return first ? Tr.t("Palisade") : Tr.t("Town wall");
			case 'w': case 'o': return Tr.t("Wall");
			case 'r': return first ? Tr.t("Wall") : Tr.t("Rock face");
			case 'm': return Tr.t("Furniture");
			case 'h': return Tr.t("Vegetable garden");
			case 'f': return Tr.t("Campfire");
			case 'g': return Tr.t("Hole in the ice");
			case 's': return first ? Tr.t("Carved stone") : Tr.t("Statue");
			case 'b': return Tr.t("Village things");
			case 't': return Tr.t("Grave");
			case 'n': return Tr.t("Stone cairn");
			case 'k': return p.art.equals("Camulodun") ? Tr.t("Fountain") : Tr.t("Well");
			case 'j': return Tr.t("Iron fence");
			case 'l': return Tr.t("Water");
			case 'v': return Tr.t("The edge of the world");
			default: return null;
		}
	}

	public static String desc(int x, int y) {
		Plan p = plan(Dungeon.level);
		if (closed(p, x + y * p.w)) return Tr.t("Someone lives here. Go through the door to see the inside.");
		boolean first = on(Dungeon.level);
		switch (p.at(x, y)) {
			case 'a': return first ? Tr.t("The forest around the village, covered in snow.") : Tr.t("Old trees with thick trunks. They were here before the town.");
			case 'p': return first ? Tr.t("Sharpened logs that keep the village safe. The gates are to the south, to the east and at the dungeon.") : Tr.t("It keeps the town safe from whatever climbs out of the dungeon.");
			case 'w': case 'o': case 'r': return Tr.t("Solid. There is no way through here.");
			case 'm': return Tr.t("It belongs to whoever lives here. Better not touch anything.");
			case 'h': return first ? Tr.t("The Farmer insists on planting even in this cold.") : Tr.t("Under the glass it is always spring.");
			case 'f': return Tr.t("The villagers warm themselves here at night.");
			case 'g': return first ? Tr.t("The Fisherman opens it again every morning.") : Tr.t("The water below is dark and very cold.");
			case 's': return first ? Tr.t("Master Teobaldo practices his runes on these stones.") : Tr.t("A king of the old days. The ice has worn his face away.");
			case 'b': return Tr.t("It belongs to the villagers. Better not touch anything.");
			case 't': return Tr.t("The name is almost gone, but someone still brings candles.");
			case 'n': return Tr.t("Black stones piled up one by one, each for someone who went down and did not return.");
			case 'k': return Tr.t("Coins shine at the bottom. Each one is somebody's wish.");
			case 'j': return Tr.t("Cold and rusty. The gate is open, go around.");
			case 'l': return Tr.t("Calm and clear. Nobody here swims in it.");
			case 'v': return Tr.t("Below there are only clouds, and below the clouds nobody knows.");
			default: return null;
		}
	}

	/**
	 * Os telhados, por cima dos moradores e das paredes; some o da casa em que o herói está. A soleira da casa (os últimos
	 * pixels) fica num grupo à parte, por baixo dos moradores: senão ela cortaria a cabeça de quem está parado na frente.
	 */
	public static class Roofs extends Group {

		private static final int SILL = 6;

		private final Plan plan = plan(Dungeon.level);
		private final Image[] roofs = new Image[plan.houses.size()];

		public Roofs(boolean sill) {
			String sheet = ModManager.INSTANCE.getModdedAssetFilePath("dungeon/" + plan.art + "_telhados.png");
			int inside = plan.house(Dungeon.hero.pos);
			for (int i = 0; i < roofs.length; i++) {
				int[] h = plan.houses.get(i);
				int top = sill ? h[8] - SILL : 0;
				Image r = new Image(sheet, h[5], h[6] + top, h[7], sill ? SILL : h[8] - SILL);
				r.x = h[9];
				r.y = h[10] + top;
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
			int inside = plan.house(Dungeon.hero.pos);
			for (int i = 0; i < roofs.length; i++) {
				float a = roofs[i].alpha() + (i == inside ? -4 : 4) * Game.elapsed;
				a = Math.max(0, Math.min(1, a));
				roofs[i].alpha(a);
				roofs[i].visible = a > 0;
			}
		}
	}
}
