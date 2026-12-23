package com.qsr.customspd.james;

import java.util.Arrays;
import java.util.Random;

/**
 * Efeitos da Druida na forma Elemental, além do fogo (James 23/12): cada um tem forma e movimento próprios.
 * 1 gelo: uma crosta de gelo corre pelo chão em linha e cristais altos nascem nela e ficam parados.
 * 2 ar: um redemoinho de vento sobe pela linha, com fitas que giram e levantam poeira, e se desfaz.
 * Pintado ponto a ponto como o StaffArt; o espinho de lava é o LavaSpikes.
 */
public class ElementArt extends StaffArt {

	public static final float END = 2.35f;
	/** gelo: azul-gelo, da borda para o miolo */
	private static final int[] ICE = {0x2A6A9A, 0x5EA8D6, 0x9FD8F0, 0xCFEFFF, 0xFFFFFF};
	/** ar: verde-claro, da sombra para a luz */
	private static final int[] AIR = {0x3E9E80, 0x7ED6B0, 0xB5F0D6, 0xE8FFF4};

	private final int kind;
	private final float sx, sy, ex, ey, dx, dy, len;
	private final Random rnd;
	private float time = 0;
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
	}

	private static float clamp(float v) {
		return v < 0 ? 0 : v > 1 ? 1 : v;
	}

	/** quando o golpe chega: no gelo a crosta chega ao fim, no ar o redemoinho cruza a linha, no raio cai do céu */
	@Override
	public float arrival() {
		return kind == 1 ? 0.5f : 0.45f;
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
		else air();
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

	/** gelo: labaredas de gelo, pontudas e inclinadas para trás, correm rentes ao chão em linha reta, soltam pedacinhos e deixam gelo no chão */
	private void ice() {
		float front = clamp(time / 0.5f) * len;
		//gelo no chão: fica depois que as labaredas passam
		for (int i = 0; i <= (int) front; i++) {
			for (int j = -2; j <= 2; j++) {
				if (Math.abs(j) == 2 && noise(i, j) > 0.4f) continue;
				dot(Math.round(sx + dx * i - dy * j), Math.round(sy + dy * i + dx * j), j == 0 ? ICE[3] : ICE[2]);
			}
		}
		float fade = clamp(1 - (time - 1.2f) / 0.9f);
		//labaredas: pontas altas inclinadas para trás, uma atrás da outra
		for (int k = 0; k < 10; k++) {
			float s = front - 2 - k * 3.4f;
			if (s < 0) continue;
			float h = (9 + 7 * noise(k, 5)) * (k < 3 ? 1.2f : 1f);
			float x = sx + dx * s, y = sy + dy * s;
			for (int t = 0; t <= h; t++) {
				float f = t / h;
				float w = 2.2f * (1 - f) + 0.5f;
				float cx = x - dx * 0.6f * t, cy = y - t;
				for (int u = -Math.round(w); u <= Math.round(w); u++) {
					int c = f > 0.7f ? ICE[4] : (Math.abs(u) >= Math.round(w) ? ICE[2] : ICE[3]);
					if (fade < 0.5f && f > 0.6f) continue;
					dot(Math.round(cx + u), Math.round(cy), c);
				}
			}
			//pedacinhos que se soltam do alto da labareda
			float f2 = (time * 1.5f + k * 0.21f) % 1f;
			dot(Math.round(x - dx * 0.6f * h + (noise(k, 9) - 0.5f) * 6), Math.round(y - h - 6 * f2), ICE[4]);
		}
	}

	private float noise(int x, int y) {
		int n = x * 374761393 + y * 668265263;
		n = (n ^ (n >>> 13)) * 1274126177;
		return ((n ^ (n >>> 16)) & 1023) / 1023f;
	}

	// ------------------------------------------------------------------ ar

	/** vento: curvas verdes grandes que correm em linha reta, um corpo de vento atrás delas, e fitas no chão */
	private void air() {
		float front = clamp(time / 0.45f) * len;
		float fade = clamp(1 - (time - 1.0f) / 0.9f);
		if (fade <= 0) return;
		//corpo do vento: faixa de três pixels que vai atrás da frente
		for (int i = 0; i <= (int) front; i++) {
			for (int j = -3; j <= 2; j++) {
				if (fade < 0.6f && noise(i, j) > 0.5f) continue;
				dot(Math.round(sx + dx * i - dy * j), Math.round(sy + dy * i + dx * j - 4), j >= -1 && j <= 0 ? AIR[3] : j == -2 ? AIR[2] : AIR[1]);
			}
		}
		//curvas em espiral, grandes, uma atrás da outra
		for (int k = 0; k < 7; k++) {
			float s = front - 3 - k * 5f;
			if (s < 0) continue;
			float spin = time * 14 + k * 0.9f;
			for (int i = 0; i < 22; i++) {
				float t = i / 21f;
				float ang = spin + (t - 0.5f) * 2.6f;
				float r = 9f * (0.55f + 0.45f * (float) Math.sin(t * Math.PI));
				float cx = sx + dx * s, cy = sy + dy * s - 5;
				if (fade < 0.5f && i % 2 == 0) continue;
				int x = Math.round(cx + (float) Math.cos(ang) * r), y = Math.round(cy + (float) Math.sin(ang) * r * 0.5f);
				dot(x, y, AIR[1 + i % 3]);
				dot(x + 1, y, AIR[1 + (i + 1) % 3]);
				dot(x, y + 1, AIR[2]);
			}
		}
	}
}
