package com.qsr.customspd.james;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * Desenho dos disparos do Cajado do Mago, ponto a ponto, num quadro do tamanho do mundo (1 ponto = 1 pixel do jogo).
 * Só faz a conta das cores (não usa nada da tela), por isso serve para qualquer direção sem girar imagem:
 * o pixel fica sempre reto, como nos desenhos do Shattered.
 * Cores chapadas em faixas, sem brilho: do miolo claro até a borda escura.
 */
public class StaffArt {

	public static final int FIRE = 0, BLUE_FIRE = 1, WIND = 2, MIST = 3, LIGHTNING = 4, ACID = 5, RAY = 6, METEOR = 7, SHADOW = 8, FALL = 9;

	/** cores de cada estilo, da borda para o miolo */
	private static final int[][] COLORS = {
			{0x7A1D12, 0xE8501A, 0xEE7722, 0xFFB02E, 0xFFD060, 0xFFF3A0, 0xFFFFFF}, //as cores da bola de fogo (Fx.FIRE)
			{0x1B2A8C, 0x2448CC, 0x3A7BFF, 0x5AA9FF, 0x93D4FF, 0xD0F0FF, 0xFFFFFF},
			{0x5FB5A0, 0x8FD9C4, 0xBFEDE0, 0xFFFFFF}, //as cores da Varinha do Vento
			{0x5AA9E6, 0x88CCFF, 0x9FDCFF, 0xE6F8FF},
			{0xFFE94D, 0x4488FF, 0xFFFFFF},
			{0xA85800, 0xFF8800, 0xD4924A, 0xAAAAAA, 0xCCCCCC, 0xEEEEEE},
			{0x8000FF, 0xFF0000, 0xFF0044, 0xFFFFFF},
			{0x7A1D12, 0xE8501A, 0xFF6622, 0xFFAA33, 0xFFD060, 0xFFF3A0, 0xFFFFFF},
			{0x000000, 0x220022, 0x440044, 0x660066},
			{0x7A1D12, 0xE8501A, 0xFF6622, 0xFFAA33, 0xFFD060, 0xFFF3A0, 0xFFFFFF}};

	private static class Bit {
		float x, y, vx, vy, r0, r1, age, life, heat, hot = 1f, far, phase;
		boolean loose;
	}

	public final int w, h;
	/** RGBA de cada ponto */
	public final int[] px;
	/** calor de cada ponto (fogo e ácido) */
	private final float[] heat;

	private final int style, power;
	private final float sx, sy, ex, ey, ux, uy, nx, ny, len, speed;
	/** casas da área (centro de cada uma, em pontos do quadro); null = disparo em linha */
	private final float[][] cells;
	private final ArrayList<Bit> bits = new ArrayList<>();
	private final Random rnd = new Random();

	private float time = 0, owed = 0;
	private int landed = 0;
	/** quanto tempo o jato continua saindo e quando tudo acabou */
	private float emit, total;

	/** o jato continua saindo por mais `s` segundos */
	public void hold(float s) { emit += s; total += s; }

	/** disparo em linha do ponto (sx,sy) ao ponto (ex,ey); força 1 a 4 */
	public StaffArt(int w, int h, int style, float sx, float sy, float ex, float ey, int power) {
		this(w, h, style, sx, sy, ex, ey, power, null);
	}

	/** efeito que toma as casas `cells`, abrindo a partir de (cx,cy) */
	public StaffArt(int w, int h, int style, float cx, float cy, float[][] cells, int power) {
		this(w, h, style, cx, cy, cx, cy, power, cells);
	}

	private StaffArt(int w, int h, int style, float sx, float sy, float ex, float ey, int power, float[][] cells) {
		this.w = w;
		this.h = h;
		this.style = style;
		this.power = Math.max(1, power);
		this.cells = cells;
		px = new int[w * h];
		heat = new float[w * h];
		this.sx = sx;
		this.sy = sy;
		this.ex = ex;
		this.ey = ey;
		float dx = ex - sx, dy = ey - sy;
		len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		ux = dx / len;
		uy = dy / len;
		//o lado "de cima" do jato, para as lascas inclinarem sempre para o alto
		float px = -uy, py = ux;
		if (py > 0 || (py == 0 && px < 0)) {
			px = -px;
			py = -py;
		}
		nx = px;
		ny = py;
		speed = style == LIGHTNING || style == RAY ? 3000f : style == METEOR ? 170f : style == FALL ? 260f : 210f;
		if (cells != null) {
			emit = style == FIRE || style == BLUE_FIRE ? 0.45f : 0.25f;
			total = emit + 0.95f;
		} else if (style == LIGHTNING || style == RAY) {
			emit = arrival() + 0.22f;
			total = emit + 0.16f;
		} else if (style == METEOR || style == FALL) {
			emit = arrival();
			total = emit + 0.95f;
		} else {
			emit = arrival() + 0.16f;
			total = emit + 0.8f;
		}
	}

	/** segundos até o disparo encostar no alvo */
	public float arrival() {
		return cells != null ? 0 : len / speed;
	}

	public boolean done() {
		return time >= total;
	}

	private float rand(float a, float b) {
		return a + rnd.nextFloat() * (b - a);
	}

	// ------------------------------------------------------------------ passo

	public void step(float dt) {
		time += dt;
		if (style == LIGHTNING || style == RAY) return;
		for (int i = bits.size() - 1; i >= 0; i--) {
			Bit b = bits.get(i);
			b.age += dt;
			if (b.age >= b.life) {
				bits.remove(i);
				continue;
			}
			move(b, dt);
		}
		if (style == FALL) {
			falling(dt);
			return;
		}
		if (style == METEOR && cells == null) {
			//cada bola que bate se espatifa em labaredas
			while (landed < 3 && time * speed - landed * 26 >= len) {
				for (int i = 0; i < 16; i++) {
					Bit b = new Bit();
					double o = rnd.nextFloat() * Math.PI * 2;
					float v = rand(12, 62) * (landed == 0 ? 1f : 0.75f);
					b.loose = true;
					b.x = ex;
					b.y = ey;
					b.vx = (float) Math.cos(o) * v - ux * 8;
					b.vy = (float) Math.sin(o) * v * 0.8f - 14;
					b.r0 = rand(2.5f, 6f);
					b.r1 = 0.4f;
					b.heat = rand(0.55f, 0.95f);
					b.life = rand(0.25f, 0.6f);
					bits.add(b);
				}
				landed++;
			}
			return;
		}
		if (time > emit) return;
		if (cells != null) spawnArea(dt);
		else if (style == METEOR) return;
		else spawnJet(dt);
	}

	private void move(Bit b, float dt) {
		b.x += b.vx * dt;
		b.y += b.vy * dt;
		if (cells != null || b.loose) {
			if (style == FIRE || style == BLUE_FIRE || style == METEOR || style == FALL) b.vy -= 40 * dt;
			else {
				float k = Math.max(0, 1 - 3.5f * dt);
				b.vx *= k;
				b.vy *= k;
			}
			return;
		}
		float gone = (b.x - sx) * ux + (b.y - sy) * uy;
		if (gone > len - 5 - b.far) {
			//chegou: freia e abre; o fogo sobe e se enrola para trás, o resto só incha
			float k = Math.max(0, 1 - 11f * dt);
			b.vx *= k;
			b.vy *= k;
			if (style == FIRE || style == BLUE_FIRE) {
				b.vy -= (520 + 130 * power) * dt;
				//sobe serpenteando e volta um pouco, como na referência
				b.vx += (-ux * 260 * Math.min(1f, b.age - arrival() * 0.8f) + 190 * (float) Math.sin(b.phase + time * 7)) * dt;
			}
		}
	}

	private void spawnJet(float dt) {
		owed += dt * (style == WIND ? 60 + 10 * power : style == MIST || style == SHADOW ? 230 : 400);
		while (owed >= 1) {
			owed--;
			float s = speed * rand(0.92f, 1.05f), side = rand(-1, 1);
			boolean flame = style == FIRE || style == BLUE_FIRE, liquid = flame || style == ACID;
			boolean core = liquid && rnd.nextInt(5) < 3; //fio fino que alimenta a chama
			Bit b = new Bit();
			float back = owed / (dt * 400f) * dt * speed + rand(0, 1); //espalha dentro do quadro, para o jato não sair picotado
			b.x = sx + ux * back;
			b.y = sy + uy * back;
			float spread = (style == WIND ? 7 : style == MIST || style == SHADOW ? 12 : 11) * (0.8f + 0.2f * power);
			b.vx = ux * s - uy * side * spread;
			b.vy = uy * s + ux * side * spread;
			b.far = rand(0, 5 + 2 * power);
			b.heat = 1.12f - Math.abs(side) * 0.3f;
			b.hot = core ? 1.5f : 0.75f - 0.4f * Math.abs(side);
			b.r0 = style == WIND ? 2.5f : liquid ? 1.1f : 1.7f;
			b.r1 = (style == WIND ? rand(7f, 10.5f) : style == FIRE || style == BLUE_FIRE ? rand(4f, 7f) : rand(3f, 8f)) * (0.75f + 0.15f * power);
			b.life = arrival() + (style == WIND ? rand(0.12f, 0.3f) : rand(0.25f, 0.62f));
			if (core) {
				b.r1 = 2.2f + 0.3f * power;
				b.vx = ux * s - uy * side * 2;
				b.vy = uy * s + ux * side * 2;
				b.life = arrival() + rand(-0.12f, 0.1f);
				b.far = 0;
			} else if (flame) b.life = arrival() + rand(0.2f, 0.62f + 0.07f * power);
			else if (style == ACID) b.life = arrival() + rand(0.1f, 0.55f);
			else if (style != WIND) b.life = arrival() + rand(0.15f, 0.7f);
			b.far = core ? 0 : rand(0, 12 + 4 * power);
			b.phase = rand(0, 6.28f);
			bits.add(b);
			//poucas brasas soltas (fogo) e gotas (ácido)
			if ((style == FIRE || style == BLUE_FIRE || style == ACID || style == SHADOW || style == MIST) && time > arrival() + 0.12f && rnd.nextInt(style == MIST || style == SHADOW ? 22 : 48) == 0) {
				Bit e = new Bit();
				e.loose = true;
				e.x = ex + rand(-5, 5);
				e.y = ey + rand(-6, 2);
				e.vx = -ux * rand(0, 25) + rand(-14, 14);
				e.vy = style == FIRE || style == BLUE_FIRE ? -rand(25, 50) : rand(-22, 8);
				e.r0 = 1.5f;
				e.r1 = 0.6f;
				e.heat = 0.32f;
				e.life = rand(0.45f, 0.8f);
				bits.add(e);
			}
		}
	}

	private void spawnArea(float dt) {
		boolean fire = style == FIRE || style == BLUE_FIRE;
		float reach = 0;
		for (float[] c : cells) reach = Math.max(reach, (float) Math.sqrt((c[0] - sx) * (c[0] - sx) + (c[1] - sy) * (c[1] - sy)));
		//abre do centro para fora
		float open = (reach + 8) * Math.min(1f, 0.25f + time / (emit * 0.55f));
		owed += dt * cells.length * (fire ? 11f : 8f);
		while (owed >= 1) {
			owed--;
			float[] c = cells[rnd.nextInt(cells.length)];
			float dx = c[0] - sx, dy = c[1] - sy, d = (float) Math.sqrt(dx * dx + dy * dy);
			if (d > open) continue;
			Bit b = new Bit();
			b.x = c[0] + rand(-7, 7);
			b.y = c[1] + rand(-5, 7);
			float mid = 1 - 0.55f * d / (reach + 8);
			if (fire) {
				b.vx = rand(-5, 5);
				b.vy = -rand(18, 42) * (0.6f + 0.6f * mid);
				b.r0 = rand(3.6f, 5.6f) * (0.7f + 0.4f * mid);
				b.r1 = 0.4f;
				b.heat = 0.62f + 0.5f * mid;
				b.life = rand(0.3f, 0.75f);
			} else if (style == WIND) {
				b.vx = dx * 0.5f;
				b.vy = dy * 0.5f;
				b.r0 = 3;
				b.r1 = 7;
				b.life = rand(0.25f, 0.5f);
			} else {
				b.vx = dx * 0.7f + rand(-8, 8);
				b.vy = dy * 0.7f + rand(-8, 4);
				b.r0 = 2.5f;
				b.r1 = rand(5f, 8.5f) * (0.7f + 0.3f * mid);
				b.heat = 0.35f + 0.5f * mid;
				b.life = rand(0.45f, 0.95f);
			}
			bits.add(b);
		}
	}

	// ------------------------------------------------------------------ pintura

	private void dot(int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < w && y < h) px[x + y * w] = (color << 8) | 0xFF;
	}

	public void paint() {
		Arrays.fill(px, 0);
		int[] col = COLORS[style];
		if (style == LIGHTNING) lightning(col);
		else if (style == RAY) ray(col);
		else if (style == WIND) for (Bit b : bits) shard(b, col);
		else if (style == MIST || style == SHADOW) cloud(col);
		else {
			Arrays.fill(heat, 0);
			for (Bit b : bits) hot(b);
			if (style == METEOR && cells == null) balls();
			if (style == FALL && time < arrival()) glow();
			for (int i = 0; i < px.length; i++) {
				if (heat[i] < 0.07f) continue;
				//a soma satura: a borda fica fina e o branco só aparece onde o jato é mais denso
				float v = (style == METEOR || style == FALL) && cells == null ? heat[i] : 1.04f * (1f - (float) Math.exp(-heat[i] * 1.15f));
				px[i] = (col[Math.min(col.length - 1, (int) (v * col.length))] << 8) | 0xFF;
			}
			if (style == FALL && time < arrival()) stone();
		}
	}

	/** tamanho agora: cresce na viagem e encolhe no fim da vida */
	private float size(Bit b) {
		float p = b.age / b.life;
		if (cells != null || b.loose) {
			if (b.r1 < b.r0) return b.r0 + (b.r1 - b.r0) * p;
			return p < 0.35f ? b.r0 + (b.r1 - b.r0) * p / 0.35f : b.r1 * (float) Math.sqrt((1 - p) / 0.65f);
		}
		float gone = Math.min(1f, b.age / Math.max(0.05f, arrival()));
		float r = b.r0 + (b.r1 - b.r0) * gone * gone;
		float rest = (b.life - b.age) / Math.max(0.15f, b.life - arrival());
		return rest < 0.6f ? r * (float) Math.sqrt(Math.max(0, rest / 0.6f)) : r;
	}

	/** labareda: cada pedaço soma calor com os vizinhos, então o jato fica inteiro e o miolo clareia sozinho */
	private void hot(Bit b) {
		float r = Math.max(0.6f, size(b)), p = b.age / b.life;
		if (b.loose) {
			disc(b.x, b.y, r, -1, b.heat * (1 - 0.7f * p));
			return;
		}
		r *= 1.25f;
		//esticado na direção em que anda, para parecer língua de fogo e não bolha
		float v = (float) Math.sqrt(b.vx * b.vx + b.vy * b.vy);
		float vx = v < 1 ? 1 : b.vx / v, vy = v < 1 ? 0 : b.vy / v;
		float lengthen = 1f + Math.min(0.7f, v / 90f), l = r * lengthen;
		float gain;
		if (cells != null) gain = b.heat * (1 - 0.65f * p) * 0.75f;
		else {
			float trip = Math.min(1f, b.age / Math.max(0.05f, arrival()));
			gain = b.hot * (0.42f - (style == ACID ? 0.24f : 0.16f) * trip * trip) * (1 - 0.85f * p * p);
		}
		for (int y = Math.max(0, (int) Math.floor(b.y - l)); y <= b.y + l && y < h; y++) {
			for (int x = Math.max(0, (int) Math.floor(b.x - l)); x <= b.x + l && x < w; x++) {
				float dx = x + 0.5f - b.x, dy = y + 0.5f - b.y;
				float a = (dx * vx + dy * vy) / l, c = (dx * -vy + dy * vx) / r, d = a * a + c * c;
				if (d < 1) heat[x + y * w] += gain * (1 - d) * (1 - d);
			}
		}
	}

	/** nuvem: as bolas se juntam; luz em cima, sombra embaixo */
	private void cloud(int[] col) {
		for (int k = 0; k < col.length; k++) {
			for (Bit b : bits) {
				float r = size(b);
				if (b.loose) {
					if (k == 1) disc(b.x, b.y, Math.max(0.6f, r), col[1]);
					continue;
				}
				float rr = r * (1 - 0.2f * k) - (k == 3 ? 0.6f : 0);
				if (rr < 0.5f) continue;
				//as que já estão sumindo não têm mais a parte clara
				if (k == 3 && b.age / b.life > 0.7f) continue;
				disc(b.x - k * 0.05f * r, b.y - k * 0.17f * r, rr, col[k]);
			}
		}
	}

	private void disc(float cx, float cy, float r, int color) {
		disc(cx, cy, r, color, 0);
	}

	private void disc(float cx, float cy, float r, int color, float warm) {
		for (int y = (int) Math.floor(cy - r); y <= cy + r; y++) {
			for (int x = (int) Math.floor(cx - r); x <= cx + r; x++) {
				float dx = x + 0.5f - cx, dy = y + 0.5f - cy;
				if (dx * dx + dy * dy > r * r) continue;
				if (color >= 0) dot(x, y, color);
				else if (x >= 0 && y >= 0 && x < w && y < h) heat[x + y * w] = Math.max(heat[x + y * w], r < 2 ? warm : warm * (1.05f - 0.6f * (dx * dx + dy * dy) / (r * r)));
			}
		}
	}

	/** risco de vento comprido e pontudo, deitado para trás; gira em volta do jato e, no alvo, vira redemoinho */
	private void shard(Bit b, int[] col) {
		//o giro: o risco vai para um lado e para o outro e fica mais curto quando passa na frente
		float turn = b.phase * 0.25f + time * 22 - ((b.x - sx) * ux + (b.y - sy) * uy) * 0.16f;
		float l = size(b) * (0.72f + 0.28f * Math.abs((float) Math.cos(turn))), swing = (float) Math.sin(turn) * l * 0.3f;
		float px = b.x + nx * swing, py = b.y + ny * swing, t = Math.max(0.8f, l * 0.27f);
		float ax, ay;
		if (cells != null) { ax = 0.35f; ay = -0.94f; }
		else { ax = nx * 0.86f - ux * 0.5f; ay = ny * 0.86f - uy * 0.5f; }
		int c = b.heat > 1.02f ? col[3] : b.heat > 0.94f ? col[2] : b.heat > 0.88f ? col[1] : col[0];
		for (int y = (int) Math.floor(py - l); y <= py + l; y++) {
			for (int x = (int) Math.floor(px - l); x <= px + l; x++) {
				float dx = x + 0.5f - px, dy = y + 0.5f - py;
				float a = dx * ax + dy * ay, s = dx * -ay + dy * ax;
				if (Math.abs(a) / l + Math.abs(s) / t <= 1) dot(x, y, s * ux > 0.3f && c == col[3] ? col[2] : c);
			}
		}
	}

	/** quanto do feixe já saiu e como ele se apaga: {comprimento, grossura 0..1} */
	private float grown() {
		return Math.min(len, time * speed);
	}

	private float fade() {
		return time <= emit ? 1f : Math.max(0f, 1 - (time - emit) / (total - emit));
	}

	private void block(float a, float s, float r, int color) {
		float cx = sx + ux * a + nx * s, cy = sy + uy * a + ny * s;
		int size = Math.max(1, Math.round(r * 2));
		int x0 = Math.round(cx - size / 2f), y0 = Math.round(cy - size / 2f);
		for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) dot(x0 + x, y0 + y, color);
	}

	/** feixe branco que engrossa em degraus, com o raio azul enrolado em zigue-zague */
	private void lightning(int[] col) {
		//raio forte (especial): o amarelo toma conta, como no raio forte do jogo
		if (power >= 3) col = new int[]{col[1], col[0], col[2]};
		float end = grown(), f = fade(), tick = (float) Math.floor(time * 20);
		float big = 0.75f + 0.2f * power;
		//pontas do zigue-zague: a cada quadro o raio muda um pouco
		Random jag = new Random((long) tick * 31 + 7);
		float a0 = 0, s0 = 0;
		int side = ((int) tick & 1) == 0 ? 1 : -1;
		for (float a = 0; a < end; ) {
			float k = a / len, step = 6 + 9 * k + jag.nextFloat() * 4;
			float a1 = Math.min(end, a + step), s1 = side * (2 + 5.5f * k * big) * (0.7f + 0.5f * jag.nextFloat()) * f;
			for (float q = 0; q <= 1; q += 0.5f / Math.max(1f, a1 - a0)) {
				float aa = a0 + (a1 - a0) * q, ss = s0 + (s1 - s0) * q;
				block(aa, ss, k > 0.55f && f > 0.6f ? 1f : 0.5f, col[k > 0.4f && side > 0 ? 0 : 1]);
			}
			a0 = a1;
			s0 = s1;
			side = -side;
			a = a1;
		}
		for (int pass = 0; pass < 2; pass++) {
			for (float a = 0; a < end; a += 0.5f) {
				float k = a / len;
				float r = (k < 0.3f ? 0.5f : k < 0.62f ? 1f : 1.5f) * (k < 0.3f ? 1 : big) * f;
				float wob = (float) Math.sin(a * 0.22f + tick * 1.7f) * 0.7f;
				if (pass == 0 && k >= 0.62f) block(a, wob, r + 1, col[1]);
				if (pass == 1 && f > 0.15f) block(a, wob, r, col[2]);
			}
		}
		if (end >= len && f > 0.4f) star(end, 5 + 2 * big, tick, col[1], col[2]);
	}

	/** estouro no alvo: riscos curtos */
	private void star(float a, float r, float tick, int out, int in) {
		float cx = sx + ux * a, cy = sy + uy * a;
		for (int i = 0; i < 6; i++) {
			double o = i * Math.PI / 3 + tick * 0.9;
			float l = r * (i % 2 == 0 ? 1f : 0.65f);
			for (float d = 0; d < l; d += 0.5f)
				dot(Math.round(cx + d * (float) Math.cos(o)), Math.round(cy + d * (float) Math.sin(o)), out);
		}
		disc(cx, cy, 2.2f, in);
	}

	/** feixe grosso e reto, com o fio quadrado enrolado no começo */
	private void ray(int[] col) {
		float end = grown(), f = fade();
		float big = 0.85f + 0.2f * power;
		for (int pass = 0; pass < 3; pass++) {
			for (float a = 0; a < end; a += 0.5f) {
				float k = a / len;
				float r = (k < 0.18f ? 0.5f : k < 0.42f ? 1f : 2f * big) * f;
				if (pass == 0 && k >= 0.42f) block(a, 0, r + 1.5f, col[0]);
				if (pass == 1 && k >= 0.42f) block(a, 0, r + 0.5f, col[1]);
				if (pass == 2 && r > 0.3f) block(a, 0, r, col[3]);
			}
		}
		//fio em degraus quadrados que corre para o alvo
		float shift = time * 60, last = 0;
		for (float a = 2; a < end; a += 0.5f) {
			float k = a / len, amp = (2.5f + 5f * k * big) * f;
			float s = ((int) Math.floor((a - shift) / (k < 0.42f ? 6f : 12f)) & 1) == 0 ? amp : -amp;
			if (last * s < 0) for (float q = -amp; q <= amp; q += 0.5f) if (Math.abs(q) > 2.5f * big * f || k < 0.42f) block(a, q, 0.5f, col[2]);
			block(a, s, 0.5f, col[k < 0.42f ? 2 : 1]);
			last = s;
		}
		if (end >= len && f > 0.4f) star(len, 5 + 2 * big, (float) Math.floor(time * 20), col[1], col[3]);
	}

	/** tamanho da pedra do meteoro */
	private float rock() {
		return 3.2f + 1.1f * power;
	}

	/** meteoro caindo: deixa um rastro de chamas e, ao bater, se espatifa */
	private void falling(float dt) {
		float r = rock();
		if (time < arrival()) {
			owed += dt * 150;
			while (owed >= 1) {
				owed--;
				float a = time * speed - rand(0, dt * speed), o = rand(-1, 1);
				Bit b = new Bit();
				b.loose = true;
				b.x = sx + ux * a + nx * o * r * 0.7f;
				b.y = sy + uy * a + ny * o * r * 0.7f;
				b.vx = ux * rand(10, 40) + nx * o * 6;
				b.vy = uy * rand(10, 40) + ny * o * 6;
				b.r0 = r * rand(0.45f, 0.85f) * (1.1f - 0.5f * Math.abs(o));
				b.r1 = 0.3f;
				b.heat = 0.88f - 0.4f * Math.abs(o);
				b.life = rand(0.14f, 0.34f);
				bits.add(b);
			}
		} else if (landed == 0) {
			landed = 1;
			int n = 18 + 7 * power;
			for (int i = 0; i < n; i++) {
				Bit b = new Bit();
				double o = rnd.nextFloat() * Math.PI * 2;
				float v = rand(15, 50 + 14 * power);
				b.loose = true;
				b.x = ex;
				b.y = ey;
				b.vx = (float) Math.cos(o) * v;
				b.vy = (float) Math.sin(o) * v * 0.65f - 12;
				b.r0 = r * rand(0.45f, 1.05f);
				b.r1 = 0.4f;
				b.heat = rand(0.45f, 0.9f);
				b.life = rand(0.28f, 0.72f);
				bits.add(b);
			}
		}
	}

	/** frente em brasa da pedra */
	private void glow() {
		float a = time * speed, r = rock() + 1.5f;
		disc(sx + ux * a + ux, sy + uy * a + uy, r, -1, 0.72f);
	}

	private static final int[] ROCK = {0x2B1B1B, 0x553329, 0x80523A};

	/** a pedra em si, escura, com a luz do lado de cima */
	private void stone() {
		float a = time * speed, r = rock(), cx = sx + ux * a, cy = sy + uy * a;
		disc(cx, cy, r, ROCK[0]);
		disc(cx - 0.6f, cy - 0.8f, r - 1, ROCK[1]);
		disc(cx - 1.4f, cy - 1.6f, r - 2.6f, ROCK[2]);
		//rachaduras em brasa
		for (float q = -0.6f; q < 0.7f; q += 0.12f) dot(Math.round(cx + q * r), Math.round(cy + (Math.abs(q * 5 % 1) - 0.3f) * r * 0.7f), 0xFFAA33);
	}

	/** bolas de fogo em fila: cada uma nasce pequena e clara e cresce até bater, com a cauda rasgada */
	private void balls() {
		float gap = 26;
		for (int i = 0; i < 4; i++) {
			float a = time * speed - i * gap;
			if (a < 0 || i > 2) continue;
			float k = Math.min(1f, a / len), after = Math.max(0, a - len) / speed;
			if (after > 0.06f) continue;
			float r = (2f + 6f * k) * (0.85f + 0.15f * power) * (i == 0 ? 1f : 0.8f) * (1 + after * 2.5f);
			float cx = sx + ux * Math.min(a, len), cy = sy + uy * Math.min(a, len);
			float hot = 1.15f - 0.5f * k - after * 2.6f;
			int seed = (int) (time * 15) + i * 3;
			for (int y = (int) (cy - r * 2); y <= cy + r * 2; y++) {
				if (y < 0 || y >= h) continue;
				for (int x = (int) (cx - r * 2); x <= cx + r * 2; x++) {
					if (x < 0 || x >= w) continue;
					float dx = x + 0.5f - cx, dy = y + 0.5f - cy;
					float f = dx * ux + dy * uy, s = dx * nx + dy * ny;
					//atrás, a borda é rasgada em pontas
					float lim = r;
					if (f < 0 && after == 0) {
						int tooth = Math.abs((int) Math.floor((s + 40) / 2f) * 7 + seed) % 5;
						lim = r * (0.75f + 0.17f * tooth);
					}
					float d = (f * f + s * s) / (lim * lim);
					if (d > 1) continue;
					float v = Math.max(0.02f, hot * (1 - 0.5f * d) + 0.12f * f / r);
					if (v > heat[x + y * w]) heat[x + y * w] = v;
				}
			}
		}
	}
}
