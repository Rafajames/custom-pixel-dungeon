package com.qsr.customspd.james;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * Desenho da flecha de energia do especial da Atiradora (Caçadora), ponto a ponto, copiando o vídeo do James (23/12):
 * ponta clara, haste reta e um fio de luz ondulando em volta, do creme e dourado (na ponta) ao azul (na cauda).
 * Só faz a conta das cores: serve para qualquer direção sem girar imagem, e o pixel fica sempre reto.
 */
class SniperArt {

	/** tamanho da flecha, da ponta ao fim da cauda, em pixels do jogo */
	static final float LENGTH = 46;
	/** folga em volta do caminho: a onda e as faíscas */
	static final int MARGIN = 14;

	private static final int WHITE = 0xFFFFFF, CREAM = 0xFFF6D0, GOLD = 0xFFE9A0, TAN = 0xE0BC80,
			PALE = 0xA0F8F0, CYAN = 0x48D8F8, SKY = 0x30A8E8, BLUE = 0x2C7CD0, DEEP = 0x1C50B0;

	private static class Spark {
		float x, y, vx, vy, life;
		int color;
	}

	final int w, h;
	/** RGBA de cada ponto */
	final int[] px;

	private final float sx, sy, ux, uy, nx, ny, len;
	private final ArrayList<Spark> sparks = new ArrayList<>();
	private final Random rnd = new Random();

	SniperArt(int w, int h, float sx, float sy, float ex, float ey) {
		this.w = w;
		this.h = h;
		this.sx = sx;
		this.sy = sy;
		px = new int[w * h];
		float dx = ex - sx, dy = ey - sy;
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
		int tick = (int) (time * 15);
		float from = Math.max(0, tip - LENGTH), to = Math.min(tip, len);
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				float dx = x + 0.5f - sx, dy = y + 0.5f - sy;
				float a = dx * ux + dy * uy;
				if (a < from || a > to) continue;
				float s = dx * nx + dy * ny;
				if (Math.abs(s) > 8) continue;
				int c = color(tip - a, s, time, tick, x, y);
				if (c >= 0) px[x + y * w] = (c << 8) | 0xFF;
			}
		}
		sparks(tip, dt);
	}

	/** cor do ponto a `b` pixels atrás da ponta e `s` para o lado da luz; -1 = vazio */
	private static int color(float b, float s, float time, int tick, int x, int y) {
		int head = head(b, s);
		//manchas de luz na ponta, que piscam
		if (head == CREAM && b > 3 && noise(x, y, tick) < 28) return PALE;
		if (head == WHITE && noise(x, y, tick) < 20) return TAN;
		if (head >= 0) return head;
		if (b < 9) return -1;

		float k = (b - 9) / (LENGTH - 9); //0 junto da ponta, 1 no fim da cauda
		//fio que ondula em volta da haste: nasce na ponta, abre no meio e morre na cauda
		float open = 5f * Math.min(1f, k * 5f) * Math.min(1f, (1 - k) * 3f);
		float turn = b * 0.27f - time * 16f;
		float wave = open * (float) Math.sin(turn);
		float slant = open * 0.27f * (float) Math.cos(turn);
		float d = Math.abs(s - wave) / (float) Math.sqrt(1 + slant * slant);
		if (open > 0.6f) {
			if (d < 0.6f) return k < 0.3f ? CREAM : k < 0.6f ? PALE : k < 0.8f ? CYAN : SKY;
			if (d < 1.4f) return k < 0.3f ? CYAN : k < 0.65f ? SKY : BLUE;
		}
		//haste reta, em pedaços de cor; a cauda fica fina e picotada
		int bit = noise(x, y, tick);
		if (Math.abs(s) < (k < 0.7f ? 1f : 0.6f)) {
			if (k > 0.85f && bit < 45) return -1;
			if (k < 0.25f) return bit < 25 ? TAN : bit < 60 ? GOLD : CREAM;
			if (k < 0.5f) return bit < 20 ? GOLD : bit < 40 ? PALE : SKY;
			return bit < 15 ? CYAN : bit < 55 ? BLUE : DEEP;
		}
		if (Math.abs(s) < 1.8f && k > 0.1f && k < 0.75f && bit < 55) return k < 0.4f ? BLUE : DEEP;
		return -1;
	}

	/** ponta larga com duas farpas para trás: branca no meio, creme no lado da luz, azul embaixo */
	private static int head(float b, float s) {
		float side = Math.abs(s);
		boolean light = s > 0;
		if (b < 9) {
			float half = 0.8f + b * 0.52f;
			if (side > half) return -1;
			if (side < 0.9f) return b < 5 ? CREAM : WHITE;
			if (half - side < 1.1f) return light ? CREAM : SKY;
			return b > 5 ? (light ? WHITE : PALE) : light ? GOLD : PALE;
		}
		if (b < 13.5f) {
			//farpas: só a borda de fora continua para trás
			float out = 5.4f + (b - 9) * 0.45f, in = 1.2f + (b - 9) * 1.15f;
			if (side <= out && side >= in) return light ? (out - side < 1f ? PALE : CREAM) : out - side < 1f ? SKY : CYAN;
			if (side < in && side < 2f && b < 11) return light ? TAN : CREAM;
		}
		return -1;
	}

	private static int noise(int x, int y, int tick) {
		int n = x * 374761393 + y * 668265263 + tick * 1274126177;
		n = (n ^ (n >>> 13)) * 1103515245;
		return ((n ^ (n >>> 16)) & 0x7FFFFFFF) % 100;
	}

	/** poucas faíscas soltas, douradas e azuis, como no vídeo */
	private void sparks(float tip, float dt) {
		if (tip < len && tip > 6 && rnd.nextFloat() < dt * 24) spark(tip - 6 - rnd.nextFloat() * 26, 18);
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
		p.x = sx + ux * a + nx * side * 5;
		p.y = sy + uy * a + ny * side * 5;
		p.vx = nx * side * speed + ux * 20;
		p.vy = ny * side * speed + uy * 20;
		p.life = 0.12f + rnd.nextFloat() * 0.15f;
		p.color = rnd.nextInt(3) == 0 ? CYAN : GOLD;
		sparks.add(p);
	}

	/** batida no alvo: algumas faíscas para os lados */
	void burst() {
		for (int i = 0; i < 9; i++) spark(len - rnd.nextFloat() * 5, 20 + rnd.nextFloat() * 35);
	}

	boolean done(float tip) {
		return tip - LENGTH > len && sparks.isEmpty();
	}
}
