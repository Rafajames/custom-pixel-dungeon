package com.qsr.customspd.james;

import java.util.Arrays;
import java.util.Random;

/**
 * Desenho da Chuva de Meteoros (vídeo do James, 28/12), ponto a ponto: miras douradas no chão, meteoros que caem
 * um depois do outro, clarão em raios, fogo, fumaça e rachaduras em brasa. Só faz a conta das cores, não usa a tela.
 * Duas camadas: `ground` fica por baixo dos personagens e `front` por cima.
 */
public class StormArt {

	/** quanto a mira aparece antes do impacto, quanto dura a queda e o que sobra depois */
	public static final float AIM = 0.7f, FALL = 0.42f, AFTER = 0.95f, EMBERS = 1.5f;

	private static final int[] FIRE = {0x7A1D12, 0xC8321A, 0xE8501A, 0xFF7A22, 0xFFA62E, 0xFFD060, 0xFFF3A0, 0xFFFFFF};
	private static final int GOLD = 0xE0AC40, GOLD_LIGHT = 0xFFE088, CREAM = 0xFFF6D0;
	private static final int[] STONE = {0x2B2424, 0x4A4442, 0x6B6460, 0x8A827A};
	private static final int[] SMOKE = {0x5A5450, 0x746C66, 0x8E867E};

	public static class Hit {
		/** centro, tamanho (1 = comum), quando bate e até onde vai a onda branca */
		public final float x, y, k, at, wave;
		private final int seed;
		private final float turn;

		public Hit(float x, float y, float k, float at, float wave, int seed) {
			this.x = x;
			this.y = y;
			this.k = k;
			this.at = at;
			this.wave = wave;
			this.seed = seed;
			turn = (seed * 0.37f) % 0.5f;
		}
	}

	public final int w, h;
	public final int[] ground, front;
	private final Hit[] hits;
	/** 1 = o meteoro vem da direita, -1 = da esquerda */
	private final float side;
	private float time = 0;
	private int[] px;

	public StormArt(int w, int h, Hit[] hits, boolean fromRight) {
		this.w = w;
		this.h = h;
		this.hits = hits;
		side = fromRight ? 1 : -1;
		ground = new int[w * h];
		front = new int[w * h];
	}

	public void step(float dt) {
		time += dt;
	}

	public boolean done() {
		return time >= hits[hits.length - 1].at + EMBERS;
	}

	public void paint() {
		Arrays.fill(ground, 0);
		Arrays.fill(front, 0);
		px = ground;
		for (Hit i : hits) glow(i);
		for (Hit i : hits) cracks(i);
		for (Hit i : hits) aim(i);
		px = front;
		for (Hit i : hits) smoke(i);
		for (Hit i : hits) blast(i);
		for (Hit i : hits) falling(i);
	}

	// ------------------------------------------------------------------ pontos

	private void dot(float fx, float fy, int color, int alpha) {
		int x = (int) Math.floor(fx), y = (int) Math.floor(fy);
		if (x >= 0 && y >= 0 && x < w && y < h) px[x + y * w] = (color << 8) | alpha;
	}

	private void dot(float x, float y, int color) {
		dot(x, y, color, 0xFF);
	}

	private void disc(float cx, float cy, float r, int color) {
		for (int y = (int) (cy - r); y <= cy + r; y++)
			for (int x = (int) (cx - r); x <= cx + r; x++)
				if ((x + 0.5f - cx) * (x + 0.5f - cx) + (y + 0.5f - cy) * (y + 0.5f - cy) <= r * r) dot(x, y, color);
	}

	/** contorno de um ponto; flat achata o círculo (deitado no chão) */
	private void ring(float cx, float cy, float r, float flat, int color, int alpha) {
		int n = Math.max(12, (int) (r * 9));
		for (int i = 0; i < n; i++) {
			double o = i * Math.PI * 2 / n;
			dot(cx + r * (float) Math.cos(o), cy + r * flat * (float) Math.sin(o), color, alpha);
		}
	}

	/** ruído suave de 0 a 1 */
	private static float noise(float x, float y, int seed) {
		int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y);
		float fx = x - x0, fy = y - y0;
		fx = fx * fx * (3 - 2 * fx);
		fy = fy * fy * (3 - 2 * fy);
		float a = hash(x0, y0, seed), b = hash(x0 + 1, y0, seed), c = hash(x0, y0 + 1, seed), d = hash(x0 + 1, y0 + 1, seed);
		return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
	}

	private static float hash(int x, int y, int seed) {
		int n = x * 374761393 + y * 668265263 + seed * 1274126177;
		n = (n ^ (n >>> 13)) * 1274126177;
		return ((n ^ (n >>> 16)) & 0xFFFF) / 65535f;
	}

	// ------------------------------------------------------------------ chão

	/** o chão fica alaranjado enquanto o meteoro chega, em degraus */
	private void glow(Hit i) {
		float t = time - i.at;
		if (t < -FALL || t > 0.5f) return;
		float s = t < 0 ? 1 + t / FALL : 1 - t / 0.5f, r = 24 * i.k;
		for (int y = (int) (i.y - r); y <= i.y + r; y++) {
			for (int x = (int) (i.x - r); x <= i.x + r; x++) {
				if (x < 0 || y < 0 || x >= w || y >= h) continue;
				float d = (float) Math.hypot(x + 0.5f - i.x, y + 0.5f - i.y) / r;
				int a = (int) ((1 - d) * s * 5) * 24;
				if (a > (px[x + y * w] & 0xFF)) dot(x, y, 0xF07818, a);
			}
		}
	}

	/** rachaduras escuras com brasas, que se apagam */
	private void cracks(Hit i) {
		float t = time - i.at;
		if (t < 0.04f || t > EMBERS) return;
		Random r = new Random(i.seed);
		float left = 1 - t / EMBERS;
		int n = 7 + (int) (3 * i.k);
		for (int k = 0; k < n; k++) {
			double o = (k + r.nextFloat() * 0.7f) * Math.PI * 2 / n;
			float len = i.k * (7 + 8 * r.nextFloat()), x = i.x, y = i.y + 3;
			boolean hot = r.nextInt(3) > 0;
			for (float a = 0; a < len; a++) {
				o += (r.nextFloat() - 0.5f) * 0.9f;
				x += Math.cos(o);
				y += Math.sin(o) * 0.7f;
				float cold = r.nextFloat();
				if (a < 2) continue;
				if (hot && cold < left * 1.3f && a < len * (0.3f + left)) dot(x, y, t < 0.7f && cold < 0.4f ? 0xFFA62E : 0xE8501A, 0xFF);
				else if (left > 0.25f || cold < left * 4) dot(x, y, 0x241A18, 0xC0);
			}
		}
	}

	/** mira dourada: abre, gira devagar e o círculo de dentro fecha até a hora do impacto */
	private void aim(Hit i) {
		float t = time - (i.at - AIM);
		if (t < 0 || time >= i.at) return;
		float full = 17 * i.k, open = Math.min(1f, t / 0.13f), r = full * (0.45f + 0.55f * open);
		if (t < 0.2f) ring(i.x, i.y, full * (1.25f - 0.25f * open), 1, GOLD, 0x70);
		float in = full * Math.max(0, 1 - t / (AIM * 0.92f));
		if (open >= 1 && in > 3) ring(i.x, i.y, in, 1, GOLD, 0xA0);
		ring(i.x, i.y, r, 1, GOLD, 0xFF);
		ring(i.x, i.y, r - 0.8f, 1, GOLD_LIGHT, 0xD0);
		float spin = i.turn + t * 0.5f;
		for (int k = 0; k < 4; k++) {
			double o = spin + k * Math.PI / 2;
			float c = (float) Math.cos(o), s = (float) Math.sin(o);
			for (float a = r - 5; a <= r + 1; a += 0.5f) {
				dot(i.x + c * a, i.y + s * a, GOLD_LIGHT);
				if (a > r - 2) dot(i.x + c * a - s, i.y + s * a + c, GOLD);
			}
		}
	}

	// ------------------------------------------------------------------ meteoro

	/** pedra cinza com veios em brasa, fio claro na frente e cauda de fogo que afina */
	private void falling(Hit i) {
		float t = time - (i.at - FALL);
		if (t < 0 || time >= i.at) return;
		float ux = -0.64f * side, uy = 0.768f, big = 0.75f + 0.25f * i.k;
		float back = (1 - t / FALL) * 112, r = 5.6f * big, tail = 30 * big;
		float cx = i.x - ux * back, cy = i.y - 3 - uy * back;
		int beat = (int) (time * 18);
		for (int y = (int) (cy - tail - r); y <= cy + r + 2; y++) {
			for (int x = (int) (cx - tail - r); x <= cx + tail + r; x++) {
				float dx = x + 0.5f - cx, dy = y + 0.5f - cy;
				float a = -(dx * ux + dy * uy), s = -dx * uy + dy * ux;
				//cauda: larga atrás da pedra e em ponta no fim, com a borda em línguas
				if (a > 0 && a < tail) {
					float p = a / tail, n = noise(a * 0.3f - beat * 1.3f, s * 0.3f + 9, i.seed);
					float half = r * 1.05f * (float) Math.pow(1 - p, 0.75f) * (0.65f + 0.6f * n);
					float v = 1 - Math.abs(s) / Math.max(0.6f, half);
					if (v > 0) {
						int c = (int) ((0.35f + 0.65f * v) * (1.15f - 0.75f * p) * FIRE.length);
						dot(x, y, FIRE[Math.max(1, Math.min(FIRE.length - 1, c))]);
					}
				}
				float d = a * a / (r * 1.15f * r * 1.15f) + s * s / (r * r);
				float rim = (a + 1.6f) * (a + 1.6f) / (r * 1.15f * r * 1.15f) + s * s / (r * r);
				if (rim <= 1 && d > 1 && a < 0) dot(x, y, CREAM);
				if (d > 1) continue;
				//luz por trás (do fogo), sombra embaixo
				int c = d > 0.82f ? 0 : a > r * 0.35f ? 3 : a > -r * 0.3f ? 2 : 1;
				if (hash((int) (a + 40), (int) (s + 40), i.seed) > 0.8f && d < 0.8f) dot(x, y, 0xFFA62E);
				else dot(x, y, STONE[c]);
			}
		}
	}

	// ------------------------------------------------------------------ impacto

	private void blast(Hit i) {
		float t = time - i.at, k = i.k, cy = i.y - 2;
		if (t < 0 || t > AFTER) return;
		//onda branca deitada no chão
		if (t > 0.1f && t < 0.36f) {
			float p = (t - 0.1f) / 0.26f, r = 13 * k + (i.wave - 13 * k) * (float) Math.sqrt(p);
			ring(i.x, i.y + 3, r, 0.7f, t < 0.2f ? 0xFFF3A0 : 0xFFFFFF, p < 0.6f ? 0xFF : 0x90);
			if (t < 0.22f) ring(i.x, i.y + 3, r - 1, 0.7f, 0xFFD060, 0xFF);
		}
		if (t > 0.07f) {
			chunks(i, t);
			flames(i, t);
		}
		if (t < 0.2f) star(i, cy, t);
		if (t < 0.05f) disc(i.x, cy, 14 * k, 0xFFFFFF);
	}

	/** doze raios que saem do clarão, afinam e se soltam do centro */
	private void star(Hit i, float cy, float t) {
		float out = i.k * (17 + 19 * Math.min(1f, t / 0.12f)), in = t < 0.1f ? 0 : out * (t - 0.1f) / 0.1f;
		float thick = t < 0.05f ? 3f : t < 0.1f ? 2.4f : 1f;
		for (int n = 0; n < 12; n++) {
			double o = i.turn + n * Math.PI / 6;
			float c = (float) Math.cos(o), s = (float) Math.sin(o), l = out * (n % 2 == 0 ? 1f : 0.82f);
			for (float a = in; a < l; a += 0.5f) {
				float half = thick * i.k * (1 - a / l);
				for (float q = -half; q <= half; q += 0.5f)
					dot(i.x + c * a - s * q, cy + s * a + c * q, Math.abs(q) > half * 0.6f && half > 1 ? 0xFFD060 : CREAM);
			}
		}
		if (t < 0.1f) disc(i.x, cy, 6 * i.k, CREAM);
	}

	/** bola de fogo com dois miolos claros embaixo; sobe em línguas e vai se abrindo em buracos */
	private void flames(Hit i, float t) {
		float k = i.k, p = (t - 0.07f) / 0.55f;
		if (p >= 1) return;
		float grow = Math.min(1f, 0.6f + p * 2.4f), rx = 17 * k * grow, ry = 15 * k * grow, cy = i.y - 5 * k - 5 * p * k;
		for (int y = (int) (cy - ry * 1.5f); y <= cy + ry * 1.2f; y++) {
			for (int x = (int) (i.x - rx * 1.3f); x <= i.x + rx * 1.3f; x++) {
				float dx = (x + 0.5f - i.x) / rx, dy = (y + 0.5f - cy) / ry;
				if (dy < 0) dy *= 0.8f;
				float d = (float) Math.sqrt(dx * dx + dy * dy);
				float n = noise(x * 0.24f / k, y * 0.17f / k + time * 7, i.seed), f = noise(x * 0.5f, y * 0.36f + time * 11, i.seed + 5);
				float v = 1.22f - d + (n - 0.5f) * 0.95f + (f - 0.5f) * 0.4f;
				//os dois miolos
				float l = lobe(dx + 0.3f + 0.3f * (n - 0.5f), dy - 0.3f) + 0.5f * lobe(dx - 0.4f, dy - 0.45f - 0.3f * (f - 0.5f));
				float edge = 0.12f + p * p * 1.05f;
				if (v < edge) continue;
				float heat = 0.22f + (v - edge) * 0.42f + l * 0.5f * (1 - p) * (1 - p * 0.6f) + 0.12f * (1 - p);
				dot(x, y, FIRE[Math.max(1, Math.min(FIRE.length - 1, (int) (heat * FIRE.length)))]);
			}
		}
	}

	private static float lobe(float dx, float dy) {
		return Math.max(0, 1 - (dx * dx + dy * dy) * 5);
	}

	/** lascas da pedra que pulam e caem em volta */
	private void chunks(Hit i, float t) {
		if (t > 0.6f) return;
		Random r = new Random(i.seed + 3);
		for (int n = 0; n < 7 + 4 * i.k; n++) {
			double o = r.nextFloat() * Math.PI * 2;
			float far = i.k * (10 + 10 * r.nextFloat()), p = Math.min(1f, t / 0.35f), up = 9 * i.k * r.nextFloat() * 4 * p * (1 - p);
			float x = i.x + (float) Math.cos(o) * far * p, y = i.y + 3 + (float) Math.sin(o) * far * 0.6f * p - up;
			int s = 1 + r.nextInt(3);
			if (t > 0.48f && s > 1) s--;
			for (int b = 0; b < s; b++) for (int a = 0; a < s; a++) dot(x + a, y + b, STONE[b == 0 ? 3 : b == s - 1 ? 1 : 2]);
		}
	}

	/** fumaça baixa que aparece quando o fogo abre e some aos pedaços */
	private void smoke(Hit i) {
		float t = time - i.at;
		if (t < 0.22f || t > AFTER) return;
		float k = i.k, p = (t - 0.22f) / (AFTER - 0.22f), rx = 19 * k * (0.85f + 0.25f * p), ry = 11 * k, cy = i.y - 1 - 7 * p * k;
		for (int y = (int) (cy - ry * 1.3f); y <= cy + ry * 1.3f; y++) {
			for (int x = (int) (i.x - rx * 1.2f); x <= i.x + rx * 1.2f; x++) {
				float dx = (x + 0.5f - i.x) / rx, dy = (y + 0.5f - cy) / ry, d = dx * dx + dy * dy;
				float v = noise(x * 0.2f, y * 0.3f + time * 2.5f, i.seed + 11) + 0.25f * noise(x * 0.6f, y * 0.7f, i.seed + 12);
				//mais cheia na borda do que no meio, como a poeira do impacto
				v -= Math.abs(d - 0.6f) * 0.5f;
				float edge = 0.3f + 0.65f * p;
				if (v < edge) continue;
				dot(x, y, SMOKE[Math.min(2, (int) ((v - edge) * 9))], 0xB0);
			}
		}
	}
}
