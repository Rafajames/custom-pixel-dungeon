package com.qsr.customspd.james.boss;

import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Mapas dos andares de chefe (texto). Legenda:
 * # parede, espaço = parede, . chão, ~ água (lava nos Salões), = chão especial, , chão com detalhes, | estátua/coluna,
 * E entrada, B porta da sala do chefe, d porta, Z placa, k chave, g engrenagem, C baú, M mímico, T túmulo, R teto rachado,
 * O toca, I isca, m capataz/oficial, t torreta, p placa de runa, A altar, v fenda de fogo, h capim alto.
 * Arena: X chefe, H herói, x saída, L alavanca, V válvula, N fornalha, b braseiro, P portal, Q círculo, K cristal,
 * c baú falso, F fogueira, u lugar possível da urna, S estandarte, s soldado, W tomada de vapor.
 */
public class Maps {

	public static final java.util.HashMap<String, String[]> FIXED = new java.util.HashMap<>();
	public static final java.util.HashMap<String, String[]> ARENA = new java.util.HashMap<>();
	static {
		FIXED.put("dragaoprof", new String[]{
			"##########################",
			"#E....#..................#",
			"#.Z...#..~~~......~~~....#",
			"#.....#..~~~......~~~....#",
			"#..,..======RR======.....#",
			"###.###..........#.......#",
			"  #.#  #########.#.......#",
			"  #.#  #.......#.#####.###",
			"  #.====RR====.#.....#.#  ",
			"  #.#  #.......#####.#.#  ",
			"  #.#  #.,.....=====.#.#  ",
			"  #.#  ##.###########.#   ",
			"  #.====R====...,.....#   ",
			"  #.#  #..............#   ",
			"  #.#  #......|....|..#   ",
			"  #.#  #..|...........#   ",
			"  #....#..............#   ",
			"  ######..............#   ",
			"       ######B#########   "});
		FIXED.put("trevas", new String[]{
			"#########################",
			"#.......................#",
			"#.|...|...|...|...|...|.#",
			"#.......................#",
			"#.......,.......,.......#",
			"#.|...|...|...|...|...|.#",
			"#.......................#",
			"#######.....=====....####",
			"      #.....=====....#   ",
			"      #.,...=====..,.#   ",
			"      #######B########   ",
			"            #.#          ",
			"            #.#          ",
			"      #######.#######    ",
			"      #.............#    ",
			"      #Z....A......,#    ",
			"      #......E......#    ",
			"      ###############    "});
		FIXED.put("diamante", new String[]{
			"#########################",
			"#.......................#",
			"#..|....|.......|....|..#",
			"#.......................#",
			"############B############",
			"        #.......#        ",
			"        #..===..#        ",
			"   ######..===..######   ",
			"   #.k......===.......#  ",
			"   #.......===.....,..#  ",
			"   #..|....===....|...#  ",
			"   ######..===..######   ",
			"        #..===..#        ",
			"        #..===..#        ",
			"        #Z.===.,#        ",
			"        #...E...#        ",
			"        #########        "});
		FIXED.put("demonio", new String[]{
			"############B############",
			"#~~~~~~~~~~~.~~~~~~~~~~~#",
			"#~~~~~~~.........~~~~~~~#",
			"#~~~~~.....,.,.....~~~~~#",
			"#~~~~...............~~~~#",
			"#~~~~...............~~~~#",
			"#~~~~~.............~~~~~#",
			"#~~~~~~~~~.....~~~~~~~~~#",
			"#~~~~~~~~~.===.~~~~~~~~~#",
			"#~~~~~~~~~.===.~~~~~~~~~#",
			"#~~~~~~~~~.===.~~~~~~~~~#",
			"#~~~~~~~~~.===.~~~~~~~~~#",
			"#########..===..#########",
			"        #Z..E..,#        ",
			"        #########        "});
		FIXED.put("elemental", new String[]{
			"#####################",
			"#..p...........p....#",
			"#...................#",
			"#.....###B###.......#",
			"#.....#.....#.......#",
			"#.....#.....#...,...#",
			"#.....#######.......#",
			"#...................#",
			"#.,......p..........#",
			"#...................#",
			"#########...#########",
			"        #ZE.#        ",
			"        #####        "});
		FIXED.put("troll", new String[]{
			"###########B##############",
			"#........................#",
			"#..|....|........|....|..#",
			"#........................#",
			"#........................#",
			"#........................#",
			"#~~~~~~~~~~====~~~~~~~~~~#",
			"#~~~~~~~~~~====~~~~~~~~~~#",
			"#~~~~~~~~~~====~~~~~~~~~~#",
			"#........................#",
			"#..|....,........,....|..#",
			"#........................#",
			"#..........ZE............#",
			"##########################"});
		FIXED.put("bruxa", new String[]{
			"#########################",
			"#.....#.....#.....#.....#",
			"#.....d.....d.....d.....#",
			"#.....#.....#.....#.....#",
			"###d#####d##B##d#####d###",
			"#.....#...........#.....#",
			"#..,..d...........d.....#",
			"#.....#...........#.....#",
			"###d#####d#####d#####d###",
			"#.....#.....#.....#.....#",
			"#.....d.....d..,..d.....#",
			"#.Z...#.E...#.....#.....#",
			"#########################"});
		FIXED.put("general", new String[]{
			"#############B#############",
			"#.........................#",
			"#.........................#",
			"#..====.............====..#",
			"#..====.............====..#",
			"###########d###############",
			"  #..........#..........#  ",
			"  #...k..m...d....,.....#  ",
			"  #..........#..........#  ",
			"  ######d#########d######  ",
			"       #.....Z.....#       ",
			"       #.....E.....#       ",
			"       #############       "});
		FIXED.put("sombrio", new String[]{
			"######B######",
			"#...........#",
			"#...........#",
			"#...........#",
			"######=######",
			"     #=#     ",
			"     #=#     ",
			"     #=#     ",
			"     #=#     ",
			"######=######",
			"#,....E....Z#",
			"#############"});
		ARENA.put("lagarto", new String[]{
			"#########################",
			"#L........,............L#",
			"#...~~~~~.......~~~~~...#",
			"#..~~~~~~~..X..~~~~~~~..#",
			"#..~~~~~~~.....~~~~~~~..#",
			"#..~~~~~~~.....~~~~~~~..#",
			"#...~~~~~.......~~~~~...#",
			"#.......................#",
			"#.,........===..........#",
			"#..........===..........#",
			"#..........===........,.#",
			"#.......................#",
			"#...~~~~~.......~~~~~...#",
			"#..~~~~~~~.....~~~~~~~..#",
			"#..~~~~~~~.....~~~~~~~..#",
			"#..~~~~~~~.....~~~~~~~..#",
			"#...~~~~~..xH...~~~~~...#",
			"#L............,........L#",
			"#########################"});
		ARENA.put("mimico", new String[]{
			"###############",
			"#.............#",
			"#..c...c...c..#",
			"#.............#",
			"#.c...c.X...c.#",
			"#.............#",
			"#..c...c...c..#",
			"#.............#",
			"#.c...xH....c.#",
			"#.............#",
			"###############"});
		ARENA.put("dragaoprof", new String[]{
			"###############",
			"##...........##",
			"#.............#",
			"#..|...X...|..#",
			"#.............#",
			"#....|...|....#",
			"#.............#",
			"#..|.......|..#",
			"#......|......#",
			"##....xH.....##",
			"###############"});
		ARENA.put("maquina", new String[]{
			"###########################",
			"#W.......................W#",
			"#.........................#",
			"#...##......===......##...#",
			"#...##......=X=......##...#",
			"#.....,.....===.....,.....#",
			"#.........................#",
			"#..##.....##...##.....##..#",
			"#..##.....##...##.....##..#",
			"#.........................#",
			"#.......,.........,.......#",
			"#.........................#",
			"#..##.....##...##.....##..#",
			"#..##.....##...##.....##..#",
			"#.........................#",
			"#...........,.............#",
			"#...##...............##...#",
			"#...##......xH.......##...#",
			"#.........................#",
			"#W.......................W#",
			"###########################"});
		ARENA.put("trevas", new String[]{
			"###############",
			"#b...........b#",
			"#.............#",
			"#....|...|....#",
			"#......X......#",
			"#.............#",
			"#....|...|....#",
			"#.............#",
			"#.....xH......#",
			"#b...........b#",
			"###############"});
		ARENA.put("dragaov", new String[]{
			"###############",
			"#~~~.......~~~#",
			"#~~~.......~~~#",
			"#~~....X....~~#",
			"#.............#",
			"#...##...##...#",
			"#.............#",
			"#~~.........~~#",
			"#~~~..xH...~~~#",
			"#~~~.......~~~#",
			"###############"});
		ARENA.put("diamante", new String[]{
			"###############",
			"#.............#",
			"#..K.......K..#",
			"#......X......#",
			"#.....===.....#",
			"#.K...===...K.#",
			"#.....===.....#",
			"#.....===.....#",
			"#..K..xH...K..#",
			"#.............#",
			"###############"});
		ARENA.put("fornalha", new String[]{
			"###############",
			"#V...........V#",
			"#.N.........N.#",
			"#.............#",
			"#......X......#",
			"#.............#",
			"#.............#",
			"#.............#",
			"#.N...xH....N.#",
			"#V...........V#",
			"###############"});
		ARENA.put("demonio", new String[]{
			"###############",
			"#~~.........~~#",
			"#~.P.......P.~#",
			"#.............#",
			"#......X......#",
			"#.............#",
			"#.....===.....#",
			"#.............#",
			"#~.P..xH...P.~#",
			"#~~.........~~#",
			"###############"});
		ARENA.put("elemental", new String[]{
			"###############",
			"#.............#",
			"#.~~.......~~.#",
			"#.~.........~.#",
			"#......X......#",
			"#.............#",
			"#.............#",
			"#.~.........~.#",
			"#.~~..xH...~~.#",
			"#.............#",
			"###############"});
		ARENA.put("troll", new String[]{
			"###############",
			"#.............#",
			"#.F.........F.#",
			"#.............#",
			"#....#.X.#....#",
			"#......F......#",
			"#....#...#....#",
			"#.............#",
			"#.F...xH....F.#",
			"#.............#",
			"###############"});
		ARENA.put("bruxa", new String[]{
			"###############",
			"#.............#",
			"#.Q....X....Q.#",
			"#.............#",
			"#...|.....|...#",
			"#......Q......#",
			"#...|.....|...#",
			"#.............#",
			"#.Q...xH....Q.#",
			"#.............#",
			"###############"});
		ARENA.put("ratazana", new String[]{
			"###############",
			"#O....~~~....O#",
			"#.....~~~.....#",
			"#..##.....##..#",
			"#......X......#",
			"#O...........O#",
			"#.............#",
			"#..##.....##..#",
			"#.....xH......#",
			"#O....~~~....O#",
			"###############"});
		ARENA.put("lich", new String[]{
			"###############",
			"#.............#",
			"#.|.|.....|.|.#",
			"#..u...X...u..#",
			"#.|.|.....|.|.#",
			"#.............#",
			"#.|.|.....|.|.#",
			"#..u.......u..#",
			"#.|.|xH...|.|.#",
			"#.............#",
			"###############"});
		ARENA.put("golem", new String[]{
			"###############",
			"##.....R.....##",
			"#..R.......R..#",
			"#......X......#",
			"#...##...##...#",
			"#......R......#",
			"#...##...##...#",
			"#..R.......R..#",
			"#.............#",
			"##....xH.....##",
			"###############"});
		ARENA.put("general", new String[]{
			"###############",
			"#......S......#",
			"#......X......#",
			"#...s.s.s.s...#",
			"#.............#",
			"#.............#",
			"#.##.......##.#",
			"#.............#",
			"#.....xH......#",
			"#.............#",
			"###############"});
		ARENA.put("sombrio", new String[]{
			"###############",
			"#~~.........~~#",
			"#~...........~#",
			"#......X......#",
			"#.....===.....#",
			"#.....===.....#",
			"#.............#",
			"#~....xH.....~#",
			"#~~.........~~#",
			"###############"});
	}
	static final int GW = 28, GH = 22;

	static char[][] blank(int w, int h, char c) {
		char[][] g = new char[h][w];
		for (char[] r : g) java.util.Arrays.fill(r, c);
		return g;
	}

	static String[] rows(char[][] g) {
		String[] r = new String[g.length];
		for (int i = 0; i < g.length; i++) r[i] = new String(g[i]);
		return r;
	}

	/** espaço vazio vira parede quando encosta em algo andável */
	static void walls(char[][] g) {
		int h = g.length, w = g[0].length;
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
			if (g[y][x] != ' ') continue;
			boolean near = false;
			for (int dy = -1; dy <= 1 && !near; dy++) for (int dx = -1; dx <= 1; dx++) {
				int yy = y + dy, xx = x + dx;
				if (yy >= 0 && yy < h && xx >= 0 && xx < w && g[yy][xx] != ' ' && g[yy][xx] != '#') { near = true; break; }
			}
			if (near) g[y][x] = '#';
		}
	}

	static void rect(char[][] g, int x0, int y0, int w, int h, char c) {
		for (int y = y0; y < y0 + h; y++) for (int x = x0; x < x0 + w; x++) g[y][x] = c;
	}

	static void carve(char[][] g, int x, int y) {
		if (g[y][x] == ' ' || g[y][x] == '#') g[y][x] = '.';
	}

	static void corridor(char[][] g, int x0, int y0, int x1, int y1) {
		if (Random.Int(2) == 0) {
			for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) carve(g, x, y0);
			for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) carve(g, x1, y);
		} else {
			for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) carve(g, x0, y);
			for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) carve(g, x, y1);
		}
	}

	/** casas de chão (só '.') dentro do retângulo */
	static ArrayList<int[]> floor(char[][] g, int[] r) {
		ArrayList<int[]> out = new ArrayList<>();
		for (int y = r[1]; y < r[1] + r[3]; y++) for (int x = r[0]; x < r[0] + r[2]; x++) if (g[y][x] == '.') out.add(new int[]{x, y});
		return out;
	}

	static ArrayList<int[]> floorAll(char[][] g) {
		return floor(g, new int[]{0, 0, g[0].length, g.length});
	}

	static boolean put(char[][] g, int[] r, char c) {
		ArrayList<int[]> f = floor(g, r);
		if (f.isEmpty()) return false;
		int[] p = Random.element(f);
		g[p[1]][p[0]] = c;
		return true;
	}

	static void putAny(char[][] g, char c, int n) {
		for (int i = 0; i < n; i++) {
			ArrayList<int[]> f = floorAll(g);
			if (f.isEmpty()) return;
			int[] p = Random.element(f);
			g[p[1]][p[0]] = c;
		}
	}

	/** salas ligadas por corredores; a porta do chefe fica na parede de cima */
	static String[] rooms(String kind) {
		char[][] g = blank(GW, GH, ' ');
		ArrayList<int[]> R = new ArrayList<>();
		for (int t = 0; t < 600 && R.size() < 7; t++) {
			int w = Random.IntRange(4, 7), h = Random.IntRange(3, 5);
			int x = Random.IntRange(1, GW - w - 2), y = Random.IntRange(3, GH - h - 2);
			boolean ok = true;
			for (int[] o : R) if (!(x + w + 1 < o[0] || o[0] + o[2] + 1 < x || y + h + 1 < o[1] || o[1] + o[3] + 1 < y)) { ok = false; break; }
			if (ok) { R.add(new int[]{x, y, w, h}); rect(g, x, y, w, h, '.'); }
		}
		R.sort((a, b) -> a[0] - b[0]);
		for (int i = 0; i + 1 < R.size(); i++) corridor(g, R.get(i)[0] + R.get(i)[2] / 2, R.get(i)[1] + R.get(i)[3] / 2, R.get(i + 1)[0] + R.get(i + 1)[2] / 2, R.get(i + 1)[1] + R.get(i + 1)[3] / 2);
		if (R.size() > 3 && Random.Int(3) > 0) corridor(g, R.get(0)[0] + 1, R.get(0)[1] + 1, R.get(R.size() - 1)[0] + 1, R.get(R.size() - 1)[1] + 1);
		//porta do chefe acima da sala mais alta
		int[] top = R.get(0);
		for (int[] r : R) if (r[1] < top[1]) top = r;
		int bx = top[0] + top[2] / 2;
		for (int y = 2; y < top[1]; y++) carve(g, bx, y);
		g[1][bx] = 'B';
		//entrada na sala mais longe da porta
		int[] far = top;
		for (int[] r : R) if (Math.abs(r[0] - bx) + r[1] > Math.abs(far[0] - bx) + far[1]) far = r;
		put(g, far, 'E');
		put(g, far, 'Z');
		ArrayList<int[]> others = new ArrayList<>(R);
		others.remove(far);
		if (others.isEmpty()) others.add(far);
		switch (kind) {
			case "lagarto":
				for (int[] r : R) for (int y = r[1]; y < r[1] + r[3]; y++) for (int x = r[0]; x < r[0] + r[2]; x++) if (g[y][x] == '.' && Random.Int(100) < 35) g[y][x] = '~';
				putAny(g, ',', 6);
				break;
			case "mimico":
				for (int[] r : R) { put(g, r, 'C'); put(g, r, 'C'); }
				put(g, Random.element(others), 'k');
				put(g, Random.element(others), 'M');
				put(g, Random.element(others), 'M');
				break;
			case "maquina":
				java.util.Collections.shuffle(others, new java.util.Random(Random.Long()));
				for (int i = 0; i < 3; i++) put(g, others.get(i % others.size()), 'g');
				for (int i = 0; i < 3; i++) put(g, Random.element(others), 't');
				putAny(g, ',', 4);
				break;
			case "fornalha":
				put(g, Random.element(others), 'm');
				for (int i = 0; i < 3; i++) put(g, Random.element(others), 'v');
				putAny(g, ',', 5);
				break;
			case "lich":
				for (int[] r : others) { put(g, r, 'T'); put(g, r, 'T'); }
				put(g, Random.element(others), 'k');
				bars(g, 4);
				break;
		}
		walls(g);
		return rows(g);
	}

	/** grades que nunca fecham o caminho da entrada até a porta do chefe */
	private static void bars(char[][] g, int amount) {
		for (int t = 0; amount > 0 && t < 400; t++) {
			int y = Random.IntRange(1, g.length - 2), x = Random.IntRange(1, g[0].length - 2);
			if (g[y][x] != '.') continue;
			g[y][x] = '|';
			if (pathToDoor(g)) amount--;
			else g[y][x] = '.';
		}
	}

	private static boolean pathToDoor(char[][] g) {
		int h = g.length, w = g[0].length;
		boolean[] seen = new boolean[w * h];
		ArrayList<Integer> st = new ArrayList<>();
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (g[y][x] == 'E') { st.add(x + y * w); seen[x + y * w] = true; }
		while (!st.isEmpty()) {
			int p = st.remove(st.size() - 1);
			if (g[p / w][p % w] == 'B') return true;
			int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
			for (int[] q : d) {
				int x = p % w + q[0], y = p / w + q[1];
				if (x < 0 || y < 0 || x >= w || y >= h || seen[x + y * w]) continue;
				char c = g[y][x];
				if (c == '#' || c == ' ' || c == '|') continue;
				seen[x + y * w] = true;
				st.add(x + y * w);
			}
		}
		return false;
	}

	/** caverna por autômato celular, só a maior parte ligada */
	static String[] cave(String kind) {
		int w = GW, h = GH;
		boolean[][] m = new boolean[h][w];
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) m[y][x] = x <= 1 || y <= 2 || x >= w - 2 || y >= h - 2 || Random.Float() < 0.44f;
		for (int it = 0; it < 4; it++) {
			boolean[][] n = new boolean[h][w];
			for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
				if (x <= 1 || y <= 2 || x >= w - 2 || y >= h - 2) { n[y][x] = true; continue; }
				int c = 0;
				for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) if (m[y + dy][x + dx]) c++;
				n[y][x] = c >= 5;
			}
			m = n;
		}
		//maior região
		int[][] lab = new int[h][w];
		int best = 0, bestId = 0, id = 0;
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
			if (m[y][x] || lab[y][x] != 0) continue;
			id++;
			int size = 0;
			ArrayList<int[]> st = new ArrayList<>();
			st.add(new int[]{x, y});
			lab[y][x] = id;
			while (!st.isEmpty()) {
				int[] p = st.remove(st.size() - 1);
				size++;
				int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
				for (int[] q : d) {
					int xx = p[0] + q[0], yy = p[1] + q[1];
					if (!m[yy][xx] && lab[yy][xx] == 0) { lab[yy][xx] = id; st.add(new int[]{xx, yy}); }
				}
			}
			if (size > best) { best = size; bestId = id; }
		}
		char[][] g = blank(w, h, ' ');
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (lab[y][x] == bestId && bestId != 0) g[y][x] = '.';
		if (best < 60) return rooms(kind); //caverna pequena demais: usa salas
		//porta: a casa de chão mais alta ganha uma passagem até a borda de cima
		int bx = -1, by = h;
		for (int y = 0; y < h && bx < 0; y++) for (int x = 0; x < w; x++) if (g[y][x] == '.') { bx = x; by = y; break; }
		for (int y = 2; y < by; y++) g[y][bx] = '.';
		g[1][bx] = 'B';
		//entrada: a mais longe da porta
		int ex = bx, ey = by, bd = -1;
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (g[y][x] == '.' && Math.abs(x - bx) + Math.abs(y - by) > bd) { bd = Math.abs(x - bx) + Math.abs(y - by); ex = x; ey = y; }
		g[ey][ex] = 'E';
		if (kind.equals("dragaov")) { putAny(g, 'v', 6); putAny(g, ',', 12); putAny(g, '~', 0); }
		else { putAny(g, 'R', 5); putAny(g, ',', 14); }
		putAny(g, 'Z', 1);
		walls(g);
		return rows(g);
	}

	/** labirinto com tocas nos becos */
	static String[] maze() {
		int w = 27, h = 21;
		char[][] g = blank(w, h, '#');
		int cw = (w - 1) / 2, ch = (h - 1) / 2;
		boolean[][] seen = new boolean[ch][cw];
		ArrayList<int[]> st = new ArrayList<>();
		st.add(new int[]{0, ch - 1});
		seen[ch - 1][0] = true;
		g[2 * (ch - 1) + 1][1] = '.';
		while (!st.isEmpty()) {
			int[] c = st.get(st.size() - 1);
			ArrayList<int[]> nb = new ArrayList<>();
			int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
			for (int[] q : d) {
				int nx = c[0] + q[0], ny = c[1] + q[1];
				if (nx >= 0 && ny >= 0 && nx < cw && ny < ch && !seen[ny][nx]) nb.add(new int[]{nx, ny});
			}
			if (nb.isEmpty()) { st.remove(st.size() - 1); continue; }
			int[] n = Random.element(nb);
			g[c[1] + n[1] + 1][c[0] + n[0] + 1] = '.';
			g[2 * n[1] + 1][2 * n[0] + 1] = '.';
			seen[n[1]][n[0]] = true;
			st.add(n);
		}
		//alguns atalhos
		for (int i = 0; i < 22; i++) {
			int x = Random.IntRange(1, w - 2), y = Random.IntRange(1, h - 2);
			if (g[y][x] == '#' && ((g[y][x - 1] == '.' && g[y][x + 1] == '.') || (g[y - 1][x] == '.' && g[y + 1][x] == '.'))) g[y][x] = '.';
		}
		ArrayList<int[]> dead = new ArrayList<>();
		for (int y = 1; y < h - 1; y++) for (int x = 1; x < w - 1; x++) {
			if (g[y][x] != '.') continue;
			int walls = 0;
			if (g[y][x - 1] == '#') walls++;
			if (g[y][x + 1] == '#') walls++;
			if (g[y - 1][x] == '#') walls++;
			if (g[y + 1][x] == '#') walls++;
			if (walls == 3) dead.add(new int[]{x, y});
		}
		java.util.Collections.shuffle(dead, new java.util.Random(Random.Long()));
		for (int i = 0; i < Math.min(6, dead.size()); i++) g[dead.get(i)[1]][dead.get(i)[0]] = 'O';
		g[h - 2][1] = 'E';
		if (g[h - 2][2] == '.') g[h - 2][2] = 'Z';
		//porta no alto, perto do meio
		int bx = w / 2;
		while (g[1][bx] != '.' && bx < w - 2) bx++;
		g[0][bx] = 'B';
		putAny(g, 'I', 2);
		putAny(g, ',', 8);
		//moldura de espaço para centralizar
		char[][] o = blank(w, h + 1, ' ');
		for (int y = 0; y < h; y++) System.arraycopy(g[y], 0, o[y + 1], 0, w);
		return rows(o);
	}

	public static String[] approach(String kind) {
		if (FIXED.containsKey(kind)) return FIXED.get(kind);
		switch (kind) {
			case "dragaov": case "golem": return cave(kind);
			case "ratazana": return maze();
			default: return rooms(kind);
		}
	}
}
