package com.qsr.customspd.james;

import java.util.Arrays;
import java.util.Random;

/**
 * Efeitos da Druida na forma Elemental, além do fogo (James 23/12): cada um tem forma e movimento próprios.
 * 1 gelo: uma crosta de gelo corre pelo chão em linha e cristais altos nascem nela e ficam parados.
 * 2 ar: um redemoinho de vento sobe pela linha, com fitas que giram e levantam poeira, e se desfaz.
 * 3 raio: um raio cai do céu até o ponto, arcos de luz saltam pelo chão em volta, com clarões.
 * Pintado ponto a ponto como o StaffArt; o espinho de lava é o LavaSpikes.
 */
public class ElementArt extends StaffArt {

	public static final float END = 2.35f;
	/** gelo: azul-gelo, da borda para o miolo */
	private static final int[] ICE = {0x2A6A9A, 0x5EA8D6, 0x9FD8F0, 0xCFEFFF, 0xFFFFFF};
	/** ar: verde-claro, da sombra para a luz */
	private static final int[] AIR = {0x3E9E80, 0x7ED6B0, 0xB5F0D6, 0xE8FFF4};
	/** raio: contorno escuro, amarelo, branco */
	private static final int RAIO_EDGE = 0xB88A10, RAIO_GLOW = 0xFFE14A, RAIO_CORE = 0xFFFFFF;

	private final int kind;
	private final float sx, sy, ex, ey, dx, dy, len;
	private final Random rnd;
	private float time = 0;
	/** raio: o caminho do raio do céu e os arcos do chão */
	private final float[][] bolt;
	private final float[][][] arcs;
	/** ar: posição fixa de cada fita ao longo da linha */
	private final float[] swirlAt = new float[90], swirlPhase = new float[90];

	public ElementArt(int w, int h, int kind, float sx, float sy, float ex, float ey) {
		super(w, h, FIRE, sx, sy, ex, ey, 1);
		this.kind = kind;
		this.sx = sx;
		this.sy = sy;
		this.ex = ex;
		this.ey = ey;
		len = Math.max(1f, (float) Math.hypot(ex - sx, ey - sy));
		dx = (ex - sx) / len;
		dy = (ey - sy) / len;
		rnd = new Random(kind * 977 + 31);
		for (int i = 0; i < swirlAt.length; i++) {
			swirlAt[i] = rnd.nextFloat();
			swirlPhase[i] = rnd.nextFloat() * 6.28f;
		}
		//raio: do alto da tela até o ponto, em zigue-zague
		bolt = jagged(ex, ey - 62, ex, ey, 9, 4f);
		arcs = new float[8][][];
		for (int a = 0; a < arcs.length; a++) {
			double ang = Math.PI * 2 * a / arcs.length + 0.3;
			float r = 12 + 5 * rnd.nextFloat();
			arcs[a] = jagged(ex, ey, ex + (float) Math.cos(ang) * r, ey + (float) Math.sin(ang) * r * 0.5f, 4, 2.5f);
		}
	}

	/** pontos de um caminho quebrado entre dois pontos, com desvio aleatório */
	private float[][] jagged(float x0, float y0, float x1, float y1, int parts, float jitter) {
		float[][] p = new float[parts + 1][2];
		for (int i = 0; i <= parts; i++) {
			float t = i / (float) parts;
			p[i][0] = x0 + (x1 - x0) * t + (i == 0 || i == parts ? 0 : rnd.nextFloat() * 2 * jitter - jitter);
			p[i][1] = y0 + (y1 - y0) * t;
		}
		return p;
	}

	private static float clamp(float v) {
		return v < 0 ? 0 : v > 1 ? 1 : v;
	}

	/** quando o golpe chega: no gelo a crosta chega ao fim, no ar o redemoinho cruza a linha, no raio cai do céu */
	@Override
	public float arrival() {
		return kind == 1 ? 0.5f : kind == 2 ? 0.8f : 0.12f;
	}

	@Override
	public boolean done() {
		return time >= END;
	}

	@Override
	public void step(float dt) {
		time += dt;
	}

	@Override
	public void paint() {
		Arrays.fill(px, 0);
		if (kind == 1) ice();
		else if (kind == 2) air();
		else lightning();
	}

	private void line(float x0, float y0, float x1, float y1, int color) {
		int ax = Math.round(x0), ay = Math.round(y0), bx = Math.round(x1), by = Math.round(y1);
		int n = Math.max(Math.abs(bx - ax), Math.abs(by - ay));
		for (int i = 0; i <= n; i++) {
			int x = n == 0 ? ax : ax + (bx - ax) * i / n, y = n == 0 ? ay : ay + (by - ay) * i / n;
			dot(x, y, color);
		}
	}

	private void dot(int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < w && y < h) px[x + y * w] = (color << 8) | 0xFF;
	}

	// ------------------------------------------------------------------ gelo

	/** lascas de gelo inclinadas para trás que saem do chão em sequência rápida, e uma névoa gelada que cobre o alvo */
	private void ice() {
		int count = 9;
		for (int k = 0; k < count; k++) {
			float at = 0.05f + k * 0.06f;
			if (time < at) continue;
			float f = k / (count - 1f);
			float s = 4 + (len - 6) * f;
			float x = sx + dx * s, y = sy + dy * s;
			float grow = clamp((time - at) / 0.14f);
			float L = (7 + 6 * (k % 3 == 1 ? 1 : 0.4f)) * grow;
			//inclinada para trás, em direção à Druida
			float ux = -dx * 0.55f, uy = -0.85f;
			float tx = x + ux * L, ty = y + uy * L;
			line(x - 1, y, tx, ty, ICE[1]);
			line(x + 1, y, tx, ty, ICE[2]);
			line(x, y, tx, ty, ICE[3]);
			if (grow >= 1) dot(Math.round(tx), Math.round(ty), ICE[4]);
		}
		//névoa gelada que nasce no alvo, cresce, cobre o inimigo e some devagar
		if (time >= 0.5f && time < END) {
			float grow = clamp((time - 0.5f) / 0.5f);
			float fade = clamp(1 - (time - 1.6f) / 0.7f);
			int r = Math.round(3 + 9 * grow);
			for (int i = -r; i <= r; i++) for (int j = -r / 2; j <= r / 2; j++) {
				float d = (float) Math.hypot(i, j * 2) / (r + 0.5f);
				if (d > 1 || noise(i, j) > 0.45f + 0.5f * d) continue;
				if (fade < 0.4f && noise(j, i) > 0.5f) continue;
				dot(Math.round(ex) + i, Math.round(ey) + j - 2, d < 0.5f ? ICE[4] : d < 0.8f ? ICE[3] : ICE[2]);
			}
		}
	}

	private float noise(int x, int y) {
		int n = x * 374761393 + y * 668265263;
		n = (n ^ (n >>> 13)) * 1274126177;
		return ((n ^ (n >>> 16)) & 1023) / 1023f;
	}

	// ------------------------------------------------------------------ ar

	/** funil de vento no alvo: fitas em espiral que sobem, base estreita e topo largo, e uma curva que varre a linha */
	private void air() {
		float sweep = clamp(time / 0.5f);
		float fade = clamp(1 - (time - 1.3f) / 0.9f);
		//curva que varre a linha, da Druida ao alvo
		if (time < 0.6f) {
			int n = (int) (len * sweep);
			for (int i = 0; i <= n; i++) {
				float t = i / (len + 0.01f);
				float off = (float) Math.sin(t * Math.PI) * 7;
				float x = sx + dx * i - dy * off, y = sy + dy * i + dx * off - 3;
				dot(Math.round(x), Math.round(y), AIR[2]);
				if (i % 2 == 0) dot(Math.round(x), Math.round(y) - 1, AIR[3]);
			}
		}
		if (fade <= 0) return;
		//funil de vento no alvo
		float start = Math.max(0, time - 0.4f);
		for (int p = 0; p < 60; p++) {
			float f = swirlAt[p % swirlAt.length];
			float h = (f * 30) * clamp(start * 2.2f);
			float r = 2 + h * 0.32f;
			float ang = time * 12 + swirlPhase[p % swirlPhase.length] + h * 0.35f;
			float x0 = ex + (float) Math.cos(ang - 0.6f) * r, y0 = ey - h + (float) Math.sin(ang - 0.6f) * r * 0.35f;
			float x1 = ex + (float) Math.cos(ang) * r, y1 = ey - h + (float) Math.sin(ang) * r * 0.35f;
			if (fade < 0.5f && p % 2 == 0) continue;
			line(x0, y0, x1, y1, AIR[p % 3 + 1]);
		}
		//folhinhas e poeira subindo do funil
		for (int p = 0; p < 10; p++) {
			float f = (time * 0.9f + p * 0.13f) % 1f;
			dot(Math.round(ex + (p % 2 == 0 ? -1 : 1) * (4 + 8 * f) + (float) Math.sin(time * 9 + p) * 2), Math.round(ey - 6 - 26 * f), AIR[3]);
		}
	}

	// ------------------------------------------------------------------ raio

	/** raio em área, como um meteoro: desce do céu até o ponto, explode com um anel e arcos saltam em volta (alcance menor) */
	private void lightning() {
		if (time < 0.2f) {
			float y = ey - 62 + 62 * (time / 0.2f);
			line(ex - 1, ey - 62, ex - 1, y, RAIO_EDGE);
			line(ex + 1, ey - 62, ex + 1, y, RAIO_GLOW);
			line(ex, ey - 62, ex, y, RAIO_CORE);
			for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) if (Math.abs(i) + Math.abs(j) <= 3) dot(Math.round(ex) + i, Math.round(y) + j, RAIO_CORE);
			return;
		}
		//impacto: anel de luz que cresce e some
		float grow = clamp((time - 0.2f) / 0.45f);
		if (time < 0.3f) for (int i = -4; i <= 4; i++) for (int j = -3; j <= 3; j++) if (Math.abs(i) + Math.abs(j) <= 5) dot(Math.round(ex) + i, Math.round(ey) + j, RAIO_CORE);
		if (time < 0.9f) {
			int r = Math.round(4 + 18 * grow);
			ring(ex, ey, r, RAIO_CORE);
			ring(ex, ey, r - 1, RAIO_GLOW);
			ring(ex, ey, r - 2, RAIO_EDGE);
		}
		//arcos da área, que piscam enquanto o anel dura
		if (time < 0.9f) for (int a = 0; a < arcs.length; a++) {
			if (((int) ((time - 0.2f) / 0.1f) + a) % 3 == 0) continue;
			for (int i = 0; i + 1 < arcs[a].length; i++) bolt(arcs[a][i], arcs[a][i + 1]);
		}
		//faíscas que voam para fora do ponto
		if (time < 1.2f) for (int p = 0; p < 12; p++) {
			float f = (time * 2 + p * 0.37f) % 1f;
			double t = p * Math.PI * 2 / 12;
			int x = Math.round(ex + (float) Math.cos(t) * (4 + 20 * f)), y = Math.round(ey + (float) Math.sin(t) * (4 + 20 * f) * 0.5f);
			dot(x, y, RAIO_GLOW);
			dot(x + 1, y, RAIO_CORE);
		}
	}

	private void bolt(float[] a, float[] b) {
		int x0 = Math.round(a[0]), y0 = Math.round(a[1]), x1 = Math.round(b[0]), y1 = Math.round(b[1]);
		line(x0 - 2, y0, x1 - 2, y1, RAIO_EDGE);
		line(x0 - 1, y0, x1 - 1, y1, RAIO_GLOW);
		line(x0 + 1, y0, x1 + 1, y1, RAIO_GLOW);
		line(x0, y0, x1, y1, RAIO_CORE);
	}

	private void ring(float x, float y, int r, int color) {
		for (int a = 0; a < 24; a++) {
			double t = a * Math.PI * 2 / 24;
			dot(Math.round(x + (float) Math.cos(t) * r), Math.round(y + (float) Math.sin(t) * r * 0.5f), color);
		}
	}
}
