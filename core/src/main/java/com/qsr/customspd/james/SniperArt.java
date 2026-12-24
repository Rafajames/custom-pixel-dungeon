package com.qsr.customspd.james;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * Desenho do Tiro Espiritual da Atiradora (Caçadora), ponto a ponto, seguindo a arte do Gemini que o James trouxe (23/12):
 * flecha de energia com penas, riscos de velocidade, estrela no impacto, anel de runas e faíscas que somem.
 * Só faz a conta das cores: serve para qualquer direção sem girar imagem, e o pixel fica sempre reto.
 */
class SniperArt {

	/** tamanho da flecha, da ponta ao fim da cauda, em pixels do jogo */
	static final float LENGTH = 30;
	/** só a flecha, sem os riscos de velocidade */
	private static final float BODY = 19, HEAD = 6;
	/** folga em volta do caminho: a onda e as faíscas */
	static final int MARGIN = 18;

	static final int WHITE = 0xF4FFFD, PALE = 0xB4FFF6, CYAN = 0x62EAE2, SKY = 0x35B4B8, BLUE = 0x1F7F8A, DEEP = 0x155560;

	private static class Spark {
		float x, y, vx, vy, life;
		int color;
	}

	final int w, h;
	/** RGBA de cada ponto */
	final int[] px;

	private final float sx, sy, ux, uy, nx, ny, len;
	/** segundos desde a batida; -1 = ainda voando */
	private float landed = -1;
	private final ArrayList<Spark> sparks = new ArrayList<>();
	private final Random rnd = new Random();

	SniperArt(int w, int h, float sx, float sy, float ex, float ey) {
		this.w = w;
		this.h = h;
		//no meio do pixel, para a haste ter sempre um ponto de grossura
		this.sx = sx = (float) Math.floor(sx) + 0.5f;
		this.sy = sy = (float) Math.floor(sy) + 0.5f;
		px = new int[w * h];
		float dx = (float) Math.floor(ex) + 0.5f - sx, dy = (float) Math.floor(ey) + 0.5f - sy;
		len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		ux = dx / len;
		uy = dy / len;
		//o lado "de cima" da flecha, onde bate a luz
		boolean flip = ux < 0 || (ux == 0 && uy > 0);
		nx = flip ? -uy : uy;
		ny = flip ? ux : -ux;
	}

	/** `tip` = quanto a ponta já andou desde o herói (passa do alvo no fim: a cauda entra nele e some) */
	void paint(float tip, float time, float dt) {
		Arrays.fill(px, 0);
		float from = Math.max(0, tip - LENGTH), to = Math.min(tip, len);
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				float dx = x + 0.5f - sx, dy = y + 0.5f - sy;
				float a = dx * ux + dy * uy;
				if (a < from || a > to) continue;
				float s = dx * nx + dy * ny;
				if (Math.abs(s) > 5) continue;
				int c = color(tip - a, s, tip, (int) (time * 24));
				if (c >= 0) px[x + y * w] = (c << 8) | 0xFF;
			}
		}
		if (landed >= 0) star(landed += dt);
		sparks(tip, dt);
	}

	/** batida: estrela de oito pontas, depois o anel de runas que abre e se desfaz */
	private void star(float t) {
		int cx = (int) Math.floor(sx + ux * len), cy = (int) Math.floor(sy + uy * len);
		if (t < 0.14f) {
			int r = t < 0.04f ? 5 : t < 0.1f ? 9 : 6;
			for (int y = -r; y <= r; y++) for (int x = -r; x <= r; x++) {
				int ax = Math.abs(x), ay = Math.abs(y), d = Math.max(ax, ay);
				boolean ray = x == 0 || y == 0 || (ax == ay && d <= r * 0.6f) || ax + ay < 4;
				if (ray) dot(cx + x, cy + y, d < 3 ? WHITE : d < r * 0.6f ? PALE : CYAN);
			}
		}
		if (t > 0.08f && t < 0.4f) {
			float k = (t - 0.08f) / 0.32f, r = 5 + 6 * (float) Math.sqrt(k);
			int m = (int) r + 3;
			for (int y = -m; y <= m; y++) for (int x = -m; x <= m; x++) {
				float d = (float) Math.sqrt(x * x + y * y);
				//no fim o anel vai se abrindo em pedaços
				if (Math.abs(d - r) < 0.55f && noise(x, y, 3) >= (k - 0.45f) * 180) dot(cx + x, cy + y, k < 0.4f ? PALE : k < 0.7f ? CYAN : SKY);
			}
			//quatro runas pequenas por dentro e quatro raios curtos por fora
			if (k < 0.75f) for (int i = 0; i < 4; i++) {
				int qx = i == 0 || i == 3 ? 1 : -1, qy = i < 2 ? 1 : -1, o = Math.round((r - 3) * 0.7f);
				for (int j = 0; j < 4; j++) dot(cx + qx * o + RUNES[i][j][0], cy + qy * o + RUNES[i][j][1], k < 0.4f ? WHITE : CYAN);
				for (int j = 2; j < 4; j++) dot(cx + (i % 2 == 0 ? (i - 1) * (int) (r + j) : 0), cy + (i % 2 == 0 ? 0 : (i - 2) * (int) (r + j)), SKY);
			}
		}
	}

	private static final int[][][] RUNES = {{{0, -1}, {0, 0}, {0, 1}, {1, 0}}, {{-1, -1}, {0, 0}, {1, -1}, {0, 1}},
			{{-1, 1}, {0, 0}, {1, 1}, {0, -1}}, {{0, -1}, {0, 0}, {0, 1}, {-1, 1}}};

	private void dot(int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < w && y < h) px[x + y * w] = (color << 8) | 0xFF;
	}

	/** cor do ponto a `b` pixels atrás da ponta e `s` para o lado da luz; -1 = vazio */
	private static int color(float b, float s, float tip, int tick) {
		int row = Math.round(s), side = Math.abs(row);
		//ponta de flecha com farpas
		if (b < HEAD + 1.5f) {
			float half = b * 0.55f;
			if (side <= half && !(b > HEAD - 1 && side > 0 && side < (b - HEAD + 1) * 1.6f)) return side == 0 || b < 3 ? WHITE : side >= half - 1 ? CYAN : PALE;
		}
		//haste
		if (row == 0 && b < BODY) return b < 10 ? WHITE : PALE;
		//penas inclinadas para trás
		if (b > BODY - 6 && b < BODY + 2 && side > 0 && side < 4) {
			int slot = (int) (b - side - (BODY - 6));
			if (slot >= 0 && slot < 5 && slot % 2 == 0) return side == 3 ? SKY : CYAN;
		}
		//riscos de velocidade: só depois que a flecha embala; fios soltos, com vão entre eles
		float speed = Math.min(1f, Math.max(0, (tip - 24) / 24f));
		if (speed > 0 && side <= 4 && side % 2 == 0) {
			int seed = noise(row, 7, tick / 3);
			float start = side == 0 ? BODY : side == 2 ? BODY + 1 : 9 + seed % 4;
			float end = start + speed * (side == 0 ? 11 : side == 2 ? 3 + seed % 6 : 7 + seed % 6);
			if (b > start && b < end) return b > start + (end - start) * 0.55f ? BLUE : side == 0 ? CYAN : SKY;
		}
		return -1;
	}

	static int noise(int x, int y, int tick) {
		int n = x * 374761393 + y * 668265263 + tick * 1274126177;
		n = (n ^ (n >>> 13)) * 1103515245;
		return ((n ^ (n >>> 16)) & 0x7FFFFFFF) % 100;
	}

	/** poucas faíscas soltas, douradas e azuis, como no vídeo */
	private void sparks(float tip, float dt) {
		if (tip < len && tip > 6 && rnd.nextFloat() < dt * 12) spark(tip - 6 - rnd.nextFloat() * 14, 12);
		for (int i = sparks.size() - 1; i >= 0; i--) {
			Spark p = sparks.get(i);
			p.life -= dt;
			if (p.life <= 0) {
				sparks.remove(i);
				continue;
			}
			p.x += p.vx * dt;
			p.y += p.vy * dt;
			int x = (int) Math.floor(p.x), y = (int) Math.floor(p.y);
			if (x >= 0 && y >= 0 && x < w && y < h) px[x + y * w] = (p.color << 8) | 0xFF;
		}
	}

	private void spark(float a, float speed) {
		a = Math.max(0, a);
		Spark p = new Spark();
		float side = rnd.nextBoolean() ? 1 : -1;
		p.x = sx + ux * a + nx * side * 3;
		p.y = sy + uy * a + ny * side * 3;
		p.vx = nx * side * speed + ux * 20;
		p.vy = ny * side * speed + uy * 20;
		p.life = (landed >= 0 ? 0.25f : 0.12f) + rnd.nextFloat() * 0.2f;
		p.color = rnd.nextInt(3) == 0 ? PALE : CYAN;
		sparks.add(p);
	}

	/** batida no alvo: algumas faíscas para os lados */
	void burst() {
		landed = 0;
		for (int i = 0; i < 9; i++) spark(len - rnd.nextFloat() * 4, 15 + rnd.nextFloat() * 25);
	}

	boolean done(float tip) {
		return landed > 0.42f && tip - LENGTH > len && sparks.isEmpty();
	}
}
