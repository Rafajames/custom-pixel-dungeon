package com.qsr.customspd.james;

import java.util.Arrays;

/**
 * Efeitos da Druida na forma Elemental, além do fogo (James 23/12): cada um tem forma e movimento próprios.
 * 1 gelo: jato de névoa gelada rente ao chão, que abre em cone; 4 é o chão congelado que ele deixa.
 * 2 ar: um redemoinho de vento sobe pela linha, com fitas que giram e levantam poeira, e se desfaz.
 * Pintado ponto a ponto como o StaffArt; o espinho de lava é o LavaSpikes.
 */
public class ElementArt extends StaffArt {

	public static final float END = 2.35f;
	/** gelo: os cinco tons da imagem do James, da borda para o miolo, e o chão congelado */
	private static final int[] MIST = {0x8C99CB, 0xB1B4FA, 0xBED3FF, 0xD9ECFF, 0xFFFFFF}, FLOOR = {0x7FB4DC, 0xA9D6F2};
	private static final int PUFFS = 170;
	/** abertura do cone: quanto ele alarga para cada lado a cada ponto que avança */
	private static final float SPREAD = (float) Math.tan(Math.toRadians(StaffFx.ICE_ANGLE / 2f));
	/** por quanto tempo ela sopra, quanto cada bolha leva até o alvo e quanto leva para sumir */
	private static final float BLOW = 0.95f, FLY = 0.36f, FADE = 0.55f;
	/** ar: verde-claro, da sombra para a luz */
	private static final int[] AIR = {0x3E9E80, 0x7ED6B0, 0xB5F0D6, 0xE8FFF4};

	private final int kind;
	private final float sx, sy, ex, ey, dx, dy, len;
	private float time = 0;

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
	}

	private static float clamp(float v) {
		return v < 0 ? 0 : v > 1 ? 1 : v;
	}

	/** quando o golpe chega: no gelo o jato chega à ponta do cone, no ar o redemoinho cruza a linha */
	@Override
	public float arrival() {
		return kind == 2 ? 0.45f : FLY;
	}

	@Override
	public boolean done() {
		return time >= (kind == 2 ? END : 2.6f);
	}

	@Override
	public void step(float dt) {
		time += dt;
	}

	@Override
	public void paint() {
		Arrays.fill(px, 0);
		if (kind == 1) ice();
		else if (kind == 4) frozen();
		else air();
	}

	private void dot(int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < w && y < h) px[x + y * w] = (color << 8) | 0xFF;
	}

	// ------------------------------------------------------------------ gelo

	/**
	 * gelo (imagem que o James mandou em 23/12): o jato sai fino dos pés da Druida, rente ao chão, e abre em cone.
	 * O cone desenhado é o mesmo que congela (StaffFx.ICE_ANGLE), para o jogador ver quem vai pegar.
	 */
	private void ice() {
		//a nuvem é feita de bolhas; cada tom é pintado inteiro antes do seguinte, para elas se juntarem numa forma só
		for (int tone = 0; tone < 5; tone++) for (int n = 0; n < PUFFS; n++) puff(n, tone);
		//pedacinhos quadrados que se soltam das bordas
		for (int n = 0; n < 22; n++) {
			float age = time - 0.2f - n * 0.045f;
			if (age < 0 || age > 0.45f) continue;
			float far = (0.35f + 0.6f * noise(n, 8)) * len + age * 14, lat = far * SPREAD * (n % 2 == 0 ? -1 : 1);
			int size = age < 0.2f ? 2 : 1;
			int x = Math.round(sx + dx * far - dy * lat), y = Math.round(sy + dy * far + dx * lat - 3 - age * 16);
			for (int i = 0; i < size; i++) for (int j = 0; j < size; j++) dot(x + i, y + j, n % 3 == 0 ? MIST[0] : MIST[1]);
		}
	}

	/** o chão congelado, no mesmo cone; vai numa camada por baixo dos personagens */
	private void frozen() {
		float front = Math.min(1, time / FLY) * len, melt = clamp((time - 1.9f) / 0.7f);
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
			float rx = x - sx, ry = y - sy, along = rx * dx + ry * dy, far = (float) Math.hypot(rx, ry);
			if (along <= 0 || far > front - 5 * noise(x / 3, y / 2 + 40)) continue;
			float q = noise(x / 3 + 7, y / 2 + 90), e = Math.abs(ry * dx - rx * dy) / (along * SPREAD + 2);
			if (e > 0.75f + 0.35f * q || noise(x / 2, y / 2 + 300) < melt) continue;
			dot(x, y, noise(x, y + 50) > 0.95f ? MIST[4] : e > 0.45f + 0.5f * q ? FLOOR[0] : FLOOR[1]);
		}
	}

	private void puff(int n, int tone) {
		float age = time - n * BLOW / PUFFS;
		if (age < 0 || age > FLY + FADE) return;
		float out = Math.max(0, age - FLY) / FADE;
		float k = (1 - (float) Math.pow(1 - Math.min(1, age / FLY), 1.5)) * (0.72f + 0.24f * noise(n, 1)) + out * 0.05f;
		float r = (1.6f + 4.4f * k * (0.45f + 0.75f * noise(n, 2))) * (1 - (float) Math.pow(out, 1.3));
		if (r <= 0.5f) return;
		float off = noise(n, 3) * 2 - 1, edge = Math.abs(off), lat = off * SPREAD * 0.9f * k * len;
		float x = sx + dx * k * len - dy * lat, y = sy + dy * k * len + dx * lat - 3 * k - out * 3 - 1;
		if (tone == 0) disc(x - dx * (1 + 4 * edge) * k, y - dy * (1 + 4 * edge) * k + k, r * (0.8f + 0.3f * edge) + k, MIST[0]);
		else if (tone == 1) disc(x - dx * (1 + 2 * edge) * k, y - dy * (1 + 2 * edge) * k + 0.5f * k, r * 0.95f + 0.5f * k, MIST[1]);
		else if (tone == 2 && edge < 0.85f) disc(x, y, r * 0.9f, MIST[2]);
		else if (tone == 3 && out < 0.7f && edge < 0.65f) disc(x, y - 0.6f * k, r * 0.8f, MIST[3]);
		else if (tone == 4 && out < 0.3f && edge < (k < 0.35f ? 1 : 0.38f - 0.1f * k) && (k < 0.7f || n % 3 != 0))
			disc(x, y - 0.4f * k, r * (k < 0.5f ? 0.85f : 0.65f), MIST[4]);
	}

	private void disc(float x, float y, float r, int color) {
		int cx = Math.round(x), cy = Math.round(y), n = (int) r + 1;
		for (int j = -n; j <= n; j++) for (int i = -n; i <= n; i++) if (i * i + j * j <= r * r) dot(cx + i, cy + j, color);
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
