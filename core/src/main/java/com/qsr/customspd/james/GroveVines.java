package com.qsr.customspd.james;

import java.util.Arrays;
import java.util.Random;

/**
 * Vinhas do Guardião do Bosque (James 28/12): saem de debaixo dele, correm pelo chão torcendo umas nas outras e, na
 * área marcada, brotam e chicoteiam. Depois recolhem para ele. Pintado ponto a ponto como os espinhos de lava
 * (LavaSpikes); as cores são as das raízes e folhas do golem.
 */
public class GroveVines extends StaffArt {

	/** raiz: contorno, sombra, meio, luz */
	private static final int[] ROOT = {0x1C0912, 0x4A1B28, 0x7A3038, 0xAC5A4C};
	private static final int[] LEAF = {0x5C0E1A, 0xA8202A, 0xE05040};
	private static final int THORN = 0xE4D4B0, DIRT = 0x3A2A22, DIRT_LIGHT = 0x6A5038;

	private static final int STRANDS = 3, ARMS = 9;
	private static final float START = 0.12f, REACHED = 0.72f, ARRIVE = 0.86f, BACK = 1.7f, END = 2.3f;

	private final float sx, sy, dx, dy, len;
	private final float[] ax = new float[ARMS], ay = new float[ARMS], tall = new float[ARMS], lean = new float[ARMS], late = new float[ARMS];
	private float time = 0;

	public GroveVines(int w, int h, float sx, float sy, float ex, float ey) {
		super(w, h, FIRE, sx, sy, ex, ey, 1);
		this.sx = sx;
		this.sy = sy;
		len = Math.max(1f, (float) Math.hypot(ex - sx, ey - sy));
		dx = (ex - sx) / len;
		dy = (ey - sy) / len;
		Random rnd = new Random(28);
		for (int i = 0; i < ARMS; i++) {
			double o = Math.PI * 2 * i / (ARMS - 1);
			float r = i == ARMS - 1 ? 0 : 12 + 4 * rnd.nextFloat();
			ax[i] = ex + (float) Math.cos(o) * r;
			ay[i] = ey + (float) Math.sin(o) * r * 0.75f;
			tall[i] = (i == ARMS - 1 ? 24 : 13 + 7 * rnd.nextFloat());
			//as de fora se curvam para o meio, para agarrar quem está ali
			lean[i] = i == ARMS - 1 ? 3 : -(float) Math.cos(o) * 7;
			late[i] = 0.1f * rnd.nextFloat();
		}
		//as de trás primeiro
		for (int i = 1; i < ARMS; i++) for (int j = i; j > 0 && ay[j] < ay[j - 1]; j--) for (float[] a : new float[][]{ax, ay, tall, lean, late}) {
			float t = a[j];
			a[j] = a[j - 1];
			a[j - 1] = t;
		}
	}

	@Override public float arrival() { return ARRIVE; }
	@Override public boolean done() { return time >= END; }
	@Override public void step(float dt) { time += dt; }

	private void dot(int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < w && y < h) px[x + y * w] = (color << 8) | 0xFF;
	}

	private void blob(float x, float y, float r, int color) {
		for (int j = (int) Math.floor(y - r); j <= y + r; j++) for (int i = (int) Math.floor(x - r); i <= x + r; i++)
			if ((i - x) * (i - x) + (j - y) * (j - y) <= r * r) dot(i, j, color);
	}

	private void leaf(int x, int y, int side) {
		dot(x, y, LEAF[1]);
		dot(x + side, y - 1, LEAF[2]);
		dot(x + side, y, LEAF[1]);
		dot(x + 2 * side, y - 1, LEAF[1]);
		dot(x + side, y + 1, LEAF[0]);
	}

	private float wave(int s, float q) {
		float ends = Math.min(1, Math.min(q, len - q) / 10f);
		return ends * (5.5f * (float) Math.sin(q * 0.16f + s * 2.1f) + 2f * (float) Math.sin(q * 0.41f + s));
	}

	@Override
	public void paint() {
		Arrays.fill(px, 0);
		float head = (time - START) / (REACHED - START);
		head = Math.max(0, Math.min(1, head));
		if (time > BACK) head = Math.max(0, 1 - (time - BACK) / (END - BACK));
		float far = head * len;
		//o chão que se abre embaixo dele e na ponta
		if (head > 0) for (int i = 0; i < 16; i++) {
			double o = i * 2.4;
			float r = 4 + (i * 5) % 9;
			dot(Math.round(sx + (float) Math.cos(o) * r), Math.round(sy + (float) Math.sin(o) * r * 0.5f), i % 2 == 0 ? DIRT : DIRT_LIGHT);
			float jump = time < REACHED ? (i * 7 + (int) (time * 20)) % 6 : 0;
			dot(Math.round(sx + dx * far + (float) Math.cos(o) * r * 0.7f), Math.round(sy + dy * far + (float) Math.sin(o) * r * 0.4f - jump), i % 2 == 0 ? DIRT : DIRT_LIGHT);
		}
		for (int s = 0; s < STRANDS; s++) for (int pass = 0; pass < 3; pass++) for (float q = 0; q <= far; q += 0.5f) {
			float side = wave(s, q), r = 1.7f - 0.9f * Math.max(0, 1 - (far - q) / 14f);
			float x = sx + dx * q - dy * side, y = sy + dy * q + dx * side;
			if (pass == 0) blob(x, y, r + 1, ROOT[0]);
			else if (pass == 1) {
				blob(x, y, r, ROOT[1]);
				blob(x - 0.3f, y - 0.4f, r * 0.75f, ROOT[2]);
			} else {
				if ((int) (q * 2) % 5 < 3) dot(Math.round(x - 0.4f), Math.round(y - r * 0.6f), ROOT[3]);
				int at = (int) (q * 2) + s * 17;
				if (at % 46 == 0) leaf(Math.round(x), Math.round(y - 2), s % 2 == 0 ? 1 : -1);
				if (at % 46 == 23) {
					dot(Math.round(x), Math.round(y - r - 1), THORN);
					dot(Math.round(x), Math.round(y - r - 2), THORN);
				}
			}
		}
		for (int i = 0; i < ARMS; i++) arm(i);
	}

	/** um braço: sobe do chão, balança e enrola a ponta */
	private void arm(int i) {
		float up = (time - REACHED - late[i]) / 0.12f;
		if (up <= 0) return;
		up = up >= 1 ? 1 + 0.15f * Math.max(0, 1 - (up - 1) / 1.5f) : up;
		if (time > BACK) up *= Math.max(0, 1 - (time - BACK) / 0.3f);
		float show = tall[i] * up;
		if (show < 2) return;
		int n = Math.round(show * 2);
		float sway = 1.6f * (float) Math.sin(time * 9 + i * 1.7f);
		for (int k = -4; k <= 4; k++) dot(Math.round(ax[i]) + k, Math.round(ay[i]) + (Math.abs(k) < 3 ? 1 : 0), k % 2 == 0 ? DIRT : DIRT_LIGHT);
		for (int pass = 0; pass < 3; pass++) for (int k = 0; k <= n; k++) {
			float v = k / (float) n, x, y;
			//os últimos 30% enrolam
			float b = Math.min(v, 0.7f) / 0.7f;
			x = ax[i] + lean[i] * b * b + sway * b;
			y = ay[i] - show * 0.85f * b;
			if (v > 0.7f) {
				float dir = lean[i] >= 0 ? 1 : -1, c = (v - 0.7f) / 0.3f * 4.2f, cr = 3.2f - 0.35f * c;
				x += dir * (3.2f - (float) Math.cos(c) * cr);
				y -= (float) Math.sin(c) * cr;
			}
			float r = 1.9f - 1.3f * v;
			if (pass == 0) blob(x, y, r + 1, ROOT[0]);
			else if (pass == 1) {
				blob(x, y, r, ROOT[1]);
				blob(x - 0.4f, y, r * 0.7f, ROOT[2]);
			} else {
				if (k % 5 < 3) dot(Math.round(x - r * 0.6f), Math.round(y), ROOT[3]);
				if (k % 13 == 7 && v < 0.75f) dot(Math.round(x + (k % 2 == 0 ? r + 1 : -r - 1)), Math.round(y), THORN);
				if (k == n / 2) leaf(Math.round(x + r), Math.round(y), 1);
			}
		}
	}
}
