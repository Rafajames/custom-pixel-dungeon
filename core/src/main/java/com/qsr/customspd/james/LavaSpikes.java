package com.qsr.customspd.james;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

/**
 * Espinhos de lava da Druida (James, 23/12): a rachadura acende e corre até o alvo, seis grupos de pedra
 * brotam em sequência e o sétimo, o maior, sai por último em cima do alvo. Depois esfriam e afundam.
 * Pintado ponto a ponto como o StaffArt; as pedras sobem sempre para o alto da tela, em qualquer direção.
 */
public class LavaSpikes extends StaffArt {

	/** cores por tipo: 0 lava (a Druida, fogo), 1 gelo, 2 ar, 3 raio. Pedra e brilho trocam; o desenho é o mesmo */
	private static final int[][] ROCKS = {
		{0x1E1418, 0x3B2A30, 0x5A444A, 0x7D6468, 0xA58C8C},
		{0x14232E, 0x2A4A5C, 0x4D7A90, 0x8DBCD4, 0xD0F0FF},
		{0x1E2B26, 0x3A5248, 0x5C7A6A, 0x8AAE98, 0xC2DCC8},
		{0x1C1A2A, 0x332E50, 0x52497A, 0x7A70A8, 0xB0A8D8}};
	/** brilho, da borda para o miolo */
	private static final int[][] GLOWS = {
		{0x7A1D12, 0xB8321A, 0xE8501A, 0xFF8822, 0xFFB02E, 0xFFE070, 0xFFF3A0},
		{0x1C3F63, 0x2F6FA8, 0x4FA6DE, 0x8FD8FF, 0xC0EEFF, 0xE6F9FF, 0xFFFFFF},
		{0x2B5E55, 0x3F8F82, 0x63BDAE, 0x94DDCB, 0xBCEEDF, 0xDDF8EE, 0xF6FFFB},
		{0x4A3A00, 0x8A7000, 0xC9A800, 0xF5D400, 0xFFF060, 0xFFFBB0, 0xFFFFFF}};
	private static final int[] ASH = {0x2A2226, 0x40353A, 0x574A4E};

	private static final int GROUPS = 7;
	/** quando cada grupo sai do chão: os seis primeiros aceleram, o último espera o segundo empurrão */
	private static final float[] AT = {0.20f, 0.30f, 0.39f, 0.47f, 0.54f, 0.60f, 0.86f};
	/** a rachadura acende um pouco antes da pedra */
	private static final float AHEAD = 0.12f, RISE = 0.10f, SINK = 1.75f, SINK_TIME = 0.35f, END = 2.35f;

	private static class Spike {
		float x, y, height, width, lean, at, seed, sink;
		int group;
	}

	/** lasca, faísca ou fumaça que voa: z é a altura do chão */
	private static class Chip {
		float x, y, z, vx, vy, vz, age, life, r;
		int kind; //0 pedra, 1 gota de lava, 2 fumaça
		boolean bounced;
	}

	private final int[] rock, lava;
	private final ArrayList<Spike> spikes = new ArrayList<>();
	private final ArrayList<Chip> chips = new ArrayList<>();
	private final Random rnd = new Random(23);
	private final float[] gx = new float[GROUPS], gy = new float[GROUPS];
	private final float sx, sy, ex, ey, dx, dy, len;
	private float time = 0;
	private int out = 0;

	public LavaSpikes(int w, int h, float sx, float sy, float ex, float ey, int kind) {
		super(w, h, FIRE, sx, sy, ex, ey, 1);
		int tipo = Math.max(0, Math.min(3, kind));
		rock = ROCKS[tipo];
		lava = GLOWS[tipo];
		this.sx = sx;
		this.sy = sy;
		this.ex = ex;
		this.ey = ey;
		len = Math.max(1f, (float) Math.hypot(ex - sx, ey - sy));
		dx = (ex - sx) / len;
		dy = (ey - sy) / len;
		for (int g = 0; g < GROUPS; g++) {
			float k = g / (GROUPS - 1f), a = 9 + (len - 9) * k, big = g == GROUPS - 1 ? 1 : 0.2f + 0.45f * k;
			float side = g == GROUPS - 1 ? 0 : (g % 2 == 0 ? 2f : -2f);
			gx[g] = sx + dx * a - dy * side;
			gy[g] = sy + dy * a + dx * side;
			//a principal e as laterais, menores, abrindo em volta
			add(g, gx[g], gy[g], 40 * big, 5 + 8 * big, 0.42f, 0);
			int n = g < 2 ? 2 : g < 6 ? 3 : 7;
			for (int i = 0; i < n; i++) {
				double o = Math.PI * 2 * (i + 0.5) / n + rand(-0.3f, 0.3f);
				float d = (g == 6 ? 11 : 4 + 4 * big) * rand(0.8f, 1.15f), ox = (float) Math.cos(o) * d, oy = (float) Math.sin(o) * d * 0.7f;
				add(g, gx[g] + ox, gy[g] + oy, 40 * big * rand(0.3f, 0.6f), 3 + 5 * big, 0.3f + ox / d * 0.35f, rand(0, 0.06f));
			}
		}
		Collections.sort(spikes, (a, b) -> Float.compare(a.y, b.y));
	}

	private void add(int g, float x, float y, float height, float width, float lean, float late) {
		Spike s = new Spike();
		s.group = g;
		s.x = x;
		s.y = y;
		s.height = height;
		s.width = width;
		//inclina para a frente; atirando na vertical, só um pouco para o lado
		float ahead = Math.abs(dx) < 0.3f ? 0 : Math.signum(dx);
		s.lean = height * (ahead == 0 ? (lean - 0.3f) : ahead > 0 ? lean : lean - 0.6f);
		if (ahead < 0 && late == 0) s.lean = -height * lean;
		s.at = AT[g] + late;
		s.seed = rnd.nextInt(1000);
		s.sink = SINK + rand(0, 0.12f);
		spikes.add(s);
	}

	private float rand(float a, float b) {
		return a + rnd.nextFloat() * (b - a);
	}

	/** o golpe acontece quando sai a pedra grande */
	@Override
	public float arrival() {
		return AT[GROUPS - 1];
	}

	/** quando a Druida empurra de novo para a pedra grande */
	public static float secondPush() {
		return AT[GROUPS - 1] - 0.12f;
	}

	@Override
	public boolean done() {
		return time >= END;
	}

	// ------------------------------------------------------------------ passo

	@Override
	public void step(float dt) {
		time += dt;
		for (int i = chips.size() - 1; i >= 0; i--) {
			Chip c = chips.get(i);
			c.age += dt;
			if (c.age >= c.life) {
				chips.remove(i);
				continue;
			}
			c.x += c.vx * dt;
			c.y += c.vy * dt;
			c.z += c.vz * dt;
			if (c.kind == 2) {
				c.vx *= 1 - 2 * dt;
				continue;
			}
			c.vz -= 260 * dt;
			if (c.z < 0) {
				c.z = 0;
				//a pedra quica uma vez; a gota se apaga onde cai
				if (c.kind == 0 && !c.bounced) {
					c.bounced = true;
					c.vz = -c.vz * 0.35f;
					c.vx *= 0.5f;
					c.vy *= 0.5f;
				} else {
					c.vx = c.vy = c.vz = 0;
					if (c.kind == 1) c.life = Math.min(c.life, c.age + 0.08f);
				}
			}
		}
		while (out < GROUPS && time >= AT[out]) {
			boolean last = out == GROUPS - 1;
			int stones = last ? 14 : 3 + out / 2, drops = last ? 34 : 5 + out;
			for (int i = 0; i < stones; i++) chip(out, 0, last ? 95 : 60);
			for (int i = 0; i < drops; i++) chip(out, 1, last ? 140 : 90);
			for (int i = 0; i < (last ? 9 : 1); i++) chip(out, 2, 10);
			out++;
		}
		//brasas subindo enquanto a pedra está quente
		if (out > 0 && time < SINK && rnd.nextInt(3) == 0) chip(rnd.nextInt(out), 1, 55);
		//ao afundar, um pouco de pedrinha
		if (time > SINK && time < SINK + 0.25f && rnd.nextInt(2) == 0) chip(rnd.nextInt(GROUPS), 0, 25);
	}

	private void chip(int g, int kind, float up) {
		Chip c = new Chip();
		double o = rnd.nextFloat() * Math.PI * 2;
		float v = kind == 0 ? rand(12, 38) : kind == 1 ? rand(8, 45) : rand(10, 34);
		if (g == GROUPS - 1) v *= 1.3f;
		c.kind = kind;
		c.x = gx[g] + rand(-3, 3);
		c.y = gy[g] + rand(-2, 2);
		c.vx = (float) Math.cos(o) * v + dx * (kind == 2 ? 6 : 14);
		c.vy = (float) Math.sin(o) * v * 0.6f;
		c.vz = up * rand(0.5f, 1.1f);
		c.r = kind == 0 ? rand(1f, g == GROUPS - 1 ? 2.6f : 1.8f) : kind == 1 ? 0.5f : rand(3f, 6f);
		c.life = kind == 0 ? rand(0.7f, 1.2f) : kind == 1 ? rand(0.4f, 1.0f) : rand(0.35f, 0.7f);
		chips.add(c);
	}

	// ------------------------------------------------------------------ pintura

	private void dot(int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < w && y < h) px[x + y * w] = (color << 8) | 0xFF;
	}

	/** número fixo de 0 a 1 para um ponto: a textura não treme */
	private static float noise(int x, int y, float seed) {
		int n = x * 374761393 + y * 668265263 + (int) seed * 1274126177;
		n = (n ^ (n >>> 13)) * 1274126177;
		return ((n ^ (n >>> 16)) & 1023) / 1023f;
	}

	/** 1 = acabou de sair, 0 = fria */
	private float warm(float since) {
		return Math.max(0, Math.min(1, 1.25f - since * 0.75f));
	}

	@Override
	public void paint() {
		Arrays.fill(px, 0);
		for (Chip c : chips) if (c.kind == 2) smoke(c);
		crack();
		for (Spike s : spikes) if (time >= s.at) spike(s);
		for (Chip c : chips) if (c.kind != 2) fly(c);
	}

	/** a rachadura acesa no chão, com a lava espalhada na base de cada grupo */
	private void crack() {
		float close = Math.max(0, Math.min(1, (END - time) / 0.5f));
		for (int g = 0; g < GROUPS; g++) {
			float t = time - AT[g] + AHEAD;
			if (t < 0) continue;
			float open = Math.min(1, t / AHEAD), last = g == GROUPS - 1 ? 1 : 0;
			float r = (3.5f + g * 0.7f + last * 7) * (time < AT[g] ? 0.55f * open : 1) * close;
			//mancha de lava com borda irregular
			for (int y = (int) (gy[g] - r); y <= gy[g] + r; y++) for (int x = (int) (gx[g] - r * 1.5f); x <= gx[g] + r * 1.5f; x++) {
				float ax = (x - gx[g]) / (r * 1.5f), ay = (y - gy[g]) / (r * 0.75f), d = ax * ax + ay * ay + 0.55f * noise(x / 2, y / 2, g);
				if (d > 1) continue;
				float v = (1.1f - d) * (0.35f + 0.65f * warm(time - AT[g]));
				dot(x, y, lava[Math.max(0, Math.min(6, (int) (v * 7)))]);
			}
			//o trecho que liga ao grupo anterior
			float px = g == 0 ? sx + dx * 4 : gx[g - 1], py = g == 0 ? sy + dy * 4 : gy[g - 1];
			for (float q = 0; q <= open; q += 0.04f) {
				int x = Math.round(px + (gx[g] - px) * q + (noise((int) (q * 9), g, 5) - 0.5f) * 3 * Math.abs(dy)),
						y = Math.round(py + (gy[g] - py) * q + (noise((int) (q * 9), g, 7) - 0.5f) * 3 * Math.abs(dx));
				if (close < 0.35f) continue;
				dot(x, y + 1, lava[0]);
				dot(x, y, lava[time < AT[g] + 0.3f ? 5 : 3]);
				dot(x + 1, y, lava[time < AT[g] + 0.3f ? 4 : 2]);
			}
		}
	}

	private void spike(Spike s) {
		float since = time - s.at, up = Math.min(1, since / RISE);
		//passa um pouco do ponto e assenta
		if (up >= 1) up = 1 + 0.12f * Math.max(0, 1 - (since - RISE) / 0.08f);
		if (time > s.sink) up *= Math.max(0, 1 - (time - s.sink) / SINK_TIME);
		float height = s.height, show = height * up;
		if (show < 1.5f) return;
		float warm = warm(since);
		int bx = Math.round(s.x), by = Math.round(s.y);
		//a pedra sai inteira de dentro do chão: o que aparece é a parte de cima, inclinada
		float shift = height - show;
		for (int pass = 0; pass < 2; pass++) for (int i = 0; i <= show; i++) {
			float z = i + shift, v = Math.max(0, z / height); //0 = raiz, 1 = ponta
			//lados em degraus, como pedra quebrada
			float notch = (noise((int) (z / 4), 1, s.seed) - 0.5f) * 1.6f * (1 - v);
			float half = Math.max(0.5f, s.width / 2 * (float) Math.pow(1 - v, 0.75f) + notch);
			float cx = bx + s.lean * (v - shift / height);
			int l = Math.round(cx - half), r = Math.round(cx + half), y = by - i;
			if (pass == 0) {
				for (int x = l - 1; x <= r + 1; x++) dot(x, y, rock[0]);
				if (i == (int) show) dot(Math.round(cx), y - 1, rock[0]);
				continue;
			}
			//quina no meio: luz à esquerda, sombra à direita
			float edge = cx - half * 0.15f + (noise((int) (z / 5), 2, s.seed) - 0.5f) * half * 0.7f;
			//linha da rachadura que sobe pela pedra
			int vein = Math.round(edge + (float) Math.sin(z * 0.9f + s.seed) * half * 0.35f);
			for (int x = l; x <= r; x++) {
				int c = x < edge - half * 0.45f ? rock[3] : x < edge ? rock[2] : rock[1];
				if (x == Math.round(edge) && v > 0.35f) c = rock[4];
				else if (noise((int) (x - cx), (int) z / 2, s.seed) > 0.86f) c = c == rock[1] ? rock[2] : rock[1];
				//calor: forte na raiz, some na ponta, e a ponta esfria primeiro
				float hot = warm * 1.15f - v * 1.7f + 0.22f * (noise(x - bx, (int) z, s.seed) - 0.5f) + (0.25f - 0.25f * v);
				if (hot > 0.95f) c = lava[4];
				else if (hot > 0.75f) c = lava[3];
				else if (hot > 0.52f) c = lava[2];
				else if (hot > 0.32f) c = lava[1];
				else if (hot > 0.16f) c = lava[0];
				//a lava desce pela rachadura
				if (half > 1.6f && x == vein && v < 0.25f + 0.6f * warm)
					c = lava[((int) (z + time * 24) % 7) < 3 ? 5 : 3];
				dot(x, y, c);
			}
		}
	}

	private void fly(Chip c) {
		int x = Math.round(c.x), y = Math.round(c.y - c.z);
		if (c.kind == 1) {
			float p = c.age / c.life;
			//risco de duas casas na direção em que anda
			dot(x, y, lava[p < 0.35f ? 6 : p < 0.7f ? 4 : 2]);
			dot(Math.round(c.x - c.vx * 0.025f), Math.round(c.y - c.z + c.vz * 0.018f), lava[p < 0.5f ? 3 : 1]);
			return;
		}
		float r = c.age > c.life - 0.15f ? c.r * 0.6f : c.r;
		int n = Math.max(1, Math.round(r * 2));
		for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
			if (n > 2 && (i == 0 || i == n - 1) && (j == 0 || j == n - 1)) continue;
			dot(x + i - n / 2, y + j - n / 2, j == n - 1 && c.age < 0.6f ? lava[2] : i + j < n - 1 ? rock[3] : rock[1]);
		}
	}

	private void smoke(Chip c) {
		float p = c.age / c.life, r = c.r * (0.6f + 0.6f * p);
		for (int y = (int) (-r); y <= r; y++) for (int x = (int) (-r); x <= r; x++) {
			if (x * x + y * y > r * r) continue;
			int ax = Math.round(c.x) + x, ay = Math.round(c.y - c.z) + y;
			//vai ficando furada até sumir
			if (((ax + ay) & 1) == 0 && p > 0.45f || noise(ax, ay, 3) < p - 0.35f) continue;
			dot(ax, ay, ASH[y < -r * 0.3f ? 2 : y < r * 0.4f ? 1 : 0]);
		}
	}
}
