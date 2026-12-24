package com.qsr.customspd.james;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * Desenho da flecha de energia do especial da Atiradora (Caçadora), ponto a ponto, inspirada no vídeo do James (23/12):
 * ponta clara em folha, haste fina e um fio de luz dando a volta nela, do creme e dourado (na ponta) ao azul (na cauda).
 * Só faz a conta das cores: serve para qualquer direção sem girar imagem, e o pixel fica sempre reto.
 */
class SniperArt {

	/** tamanho da flecha, da ponta ao fim da cauda, em pixels do jogo */
	static final float LENGTH = 30;
	/** tamanho da ponta */
	private static final float HEAD = 8;
	/** folga em volta do caminho: a onda e as faíscas */
	static final int MARGIN = 14;

	private static final int WHITE = 0xFFFFFF, CREAM = 0xFFF6D0, GOLD = 0xFFE9A0,
			PALE = 0xA0F8F0, CYAN = 0x48D8F8, SKY = 0x30A8E8, BLUE = 0x2C7CD0, DEEP = 0x1C50B0;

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
				int c = color(tip - a, s, time);
				if (c >= 0) px[x + y * w] = (c << 8) | 0xFF;
			}
		}
		if (landed >= 0) star(landed += dt);
		sparks(tip, dt);
	}

	/** clarão curto no alvo: estrela de quatro pontas que encolhe */
	private void star(float t) {
		int r = t < 0.05f ? 3 : t < 0.1f ? 5 : t < 0.15f ? 3 : t < 0.2f ? 1 : -1;
		int cx = (int) Math.floor(sx + ux * len), cy = (int) Math.floor(sy + uy * len);
		for (int y = -r; y <= r; y++) for (int x = -r; x <= r; x++) {
			int d = Math.abs(x) + Math.abs(y);
			if (x != 0 && y != 0 && (d > 2 || r < 3)) continue;
			int px = cx + x, py = cy + y;
			if (px >= 0 && py >= 0 && px < w && py < h)
				this.px[px + py * w] = ((d < 2 ? WHITE : d < 4 ? PALE : CYAN) << 8) | 0xFF;
		}
	}

	/** cor do ponto a `b` pixels atrás da ponta e `s` para o lado da luz; -1 = vazio */
	private static int color(float b, float s, float time) {
		int head = head(b, s);
		if (head >= 0) return head;
		if (b < HEAD - 2) return -1;

		float k = Math.max(0, b - HEAD) / (LENGTH - HEAD); //0 junto da ponta, 1 no fim da cauda
		//um fio de luz dá a volta na haste: na frente é claro e grosso, atrás é escuro, fino e a haste o cobre
		float open = 3.4f * Math.min(1f, k * 4f) * Math.min(1f, (1 - k) * 2.5f);
		float turn = b * 0.38f - time * 18f, slant = open * 0.38f * (float) Math.cos(turn);
		float d = (s - open * (float) Math.sin(turn)) / (float) Math.sqrt(1 + slant * slant);
		boolean front = Math.cos(turn) > -0.25f;
		if (front && open > 0.8f) {
			if (Math.abs(d) < 0.55f) return k < 0.4f ? CREAM : k < 0.7f ? PALE : CYAN;
			if (d < 0 && d > -1.5f) return k < 0.4f ? CYAN : k < 0.7f ? SKY : BLUE;
		}
		//haste fina e inteira, do dourado ao azul
		if (Math.abs(s) < 0.55f) return k < 0.3f ? GOLD : k < 0.5f ? PALE : k < 0.7f ? CYAN : k < 0.88f ? SKY : BLUE;
		if (!front && open > 0.8f && Math.abs(d) < 0.6f) return k < 0.6f ? BLUE : DEEP;
		return -1;
	}

	/** ponta de flecha com farpas curtas: miolo branco, creme no lado da luz, sombra azul embaixo */
	private static int head(float b, float s) {
		if (b > HEAD + 1.5f) return -1;
		float side = Math.abs(s), half = 0.55f + b * 0.44f;
		if (side > half) return -1;
		if (b > HEAD - 2 && side < (b - HEAD + 2) * 1.25f) return -1; //o recorte entre as farpas
		if (b < 2 || side < 0.55f) return WHITE;
		if (half - side < 0.9f) return s > 0 ? PALE : BLUE;
		return s > 0 ? CREAM : CYAN;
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
		p.life = 0.12f + rnd.nextFloat() * 0.15f;
		p.color = rnd.nextInt(3) == 0 ? CYAN : GOLD;
		sparks.add(p);
	}

	/** batida no alvo: algumas faíscas para os lados */
	void burst() {
		landed = 0;
		for (int i = 0; i < 6; i++) spark(len - rnd.nextFloat() * 4, 20 + rnd.nextFloat() * 25);
	}

	boolean done(float tip) {
		return tip - LENGTH > len && sparks.isEmpty();
	}
}
