package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.sprites.CharSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.RectF;

import java.nio.ByteOrder;
import java.util.Arrays;

/**
 * Invocação que vem do chão (referência em vídeo do James, 23/12): fumaça e luz saem das pedras, almas com olhos
 * brotam em roda, giram, mergulham no meio e dali sobe o aliado. Pintado ponto a ponto em duas camadas:
 * uma no chão, atrás de todos, e outra na frente. Cada subclasse tem a sua cor.
 */
public class SoulFx extends Image {

	public static final int NECRO = 0, DOUBLE = 1;
	/** da borda para o miolo da alma, e no fim os olhos */
	private static final int[][] SOUL = {
			{0x1C5A60, 0x2F8C8A, 0x4CC0B2, 0x92F2DE, 0xFFFFFF},
			{0x7A3A10, 0xB8641A, 0xE8A032, 0xFFDC82, 0xFFFFFF}};
	private static final int[][] SMOKE = {
			{0x1C1733, 0x2A2250, 0x413676},
			{0x36142A, 0x561E3C, 0x7E3450}};
	private static final int[] LIGHT = {0x5FD0A0, 0xE8B050};

	private static final int W = 128, H = 104, CX = W / 2, CY = H / 2 + 6, SOULS = 6, TAIL = 34;
	private static final float STEP = 1 / 30f, OUT = 0.35f, DIVE = 1.75f, CENTER = 2.25f, RISE = 2.2f, STAND = 2.85f, END = 3.7f;
	/** a roda é vista de cima, um pouco deitada */
	private static final float FLAT = 0.74f;

	private final CharSprite who;
	private final Image body;
	private final Layer floor;
	private final int kind;
	private final Pixmap map = new Pixmap(W, H, Pixmap.Format.RGBA8888);
	private final int[] front = new int[W * H], back = new int[W * H];
	private final float[] at = new float[3];
	private float time = 0, clock = 0;
	private boolean shaken = false, freed = false;

	/** camada do chão */
	private static class Layer extends Image {
		final Pixmap map = new Pixmap(W, H, Pixmap.Format.RGBA8888);
		boolean freed = false;

		Layer() {
			super();
			texture(new SmartTexture(map));
		}

		@Override
		public void destroy() {
			super.destroy();
			if (freed) return;
			freed = true;
			texture.delete();
		}
	}

	/** toca a invocação; o aliado fica escondido até sair do chão */
	public static void play(CharSprite who, int kind) {
		if (who == null || who.parent == null || !who.visible) return;
		SoulFx f = new SoulFx(who, kind);
		who.parent.addToBack(f.floor);
		who.parent.addToFront(f.body);
		who.parent.addToFront(f);
	}

	private SoulFx(CharSprite who, int kind) {
		super();
		this.who = who;
		this.kind = kind;
		texture(new SmartTexture(map));
		floor = new Layer();
		body = new Image();
		body.texture(who.texture);
		body.visible = false;
		follow();
	}

	private void follow() {
		x = floor.x = Math.round(who.x + who.width / 2f) - CX;
		y = floor.y = Math.round(who.y + who.height) - 2 - CY;
		//o corpo sobe do chão: primeiro só a cabeça, depois até os pés
		float p = (time - RISE) / (STAND - RISE);
		if (p >= 1) {
			who.alpha(1);
			body.visible = false;
			return;
		}
		who.alpha(0);
		int tall = Math.round(who.height * Math.max(0, p));
		body.visible = tall > 0;
		if (!body.visible) return;
		RectF f = who.frame();
		body.frame(new RectF(f.left, f.top, f.right, f.top + f.height() * tall / who.height));
		body.flipHorizontal = who.flipHorizontal;
		body.x = who.x;
		body.y = who.y + who.height - tall;
	}

	@Override
	public void update() {
		super.update();
		if (who.parent == null || time >= END) {
			who.alpha(1);
			for (Image i : new Image[]{floor, body, this}) {
				i.killAndErase();
				i.destroy();
			}
			return;
		}
		clock = Math.min(clock + Game.elapsed, 0.2f);
		boolean changed = false;
		while (clock >= STEP - 0.0001f) {
			clock -= STEP;
			time += STEP;
			changed = true;
		}
		follow();
		if (!changed) return;
		if (!shaken && time > RISE) {
			shaken = true;
			Camera.main.shake(2f, 0.5f);
		}
		Arrays.fill(front, 0);
		Arrays.fill(back, 0);
		ground();
		for (int i = 0; i < SOULS; i++) soul(i);
		hole();
		show(map, front, texture);
		show(floor.map, back, floor.texture);
	}

	private static void show(Pixmap map, int[] px, SmartTexture to) {
		map.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(px);
		to.bitmap(map);
	}

	// ------------------------------------------------------------------ contas

	private static float clamp(float v) {
		return v < 0 ? 0 : v > 1 ? 1 : v;
	}

	private static float smooth(float v) {
		v = clamp(v);
		return v * v * (3 - 2 * v);
	}

	private static float hash(int x, int y) {
		int n = x * 374761393 + y * 668265263;
		n = (n ^ (n >>> 13)) * 1274126177;
		return ((n ^ (n >>> 16)) & 1023) / 1023f;
	}

	private static float noise(float x, float y) {
		int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
		float fx = x - ix, fy = y - iy;
		fx = fx * fx * (3 - 2 * fx);
		fy = fy * fy * (3 - 2 * fy);
		float a = hash(ix, iy), b = hash(ix + 1, iy), c = hash(ix, iy + 1), d = hash(ix + 1, iy + 1);
		return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
	}

	private static void dot(int[] to, int x, int y, int color, int alpha) {
		if (x >= 0 && y >= 0 && x < W && y < H) to[x + y * W] = (color << 8) | alpha;
	}

	// ------------------------------------------------------------------ chão

	/** luz nas pedras e fumaça roxa que brota em roda e escorre para o meio */
	private void ground() {
		float on = smooth(time / 0.6f) * (1 - smooth((time - STAND) / (END - STAND)));
		float pull = smooth((time - DIVE) / (CENTER - DIVE));
		float flash = time > RISE - 0.1f ? Math.max(0, 1 - (time - RISE) / 0.7f) : 0;
		float ring = 44 - 20 * pull, wide = 13 + 3 * (1 - pull);
		for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
			float dx = x + 0.5f - CX, dy = (y + 0.5f - CY) / FLAT, d = (float) Math.sqrt(dx * dx + dy * dy);
			if (d > 62) continue;
			float n = noise(x * 0.11f - time * 0.9f, y * 0.15f + time * 0.5f) * 0.65f + noise(x * 0.27f + time, y * 0.3f) * 0.35f;
			float s = on * (1.2f - Math.abs(d - ring) / wide) * (n * 1.9f - 0.12f);
			if (s > 0.36f) {
				int c = s > 1.05f ? 2 : s > 0.68f ? 1 : 0;
				dot(back, x, y, SMOKE[kind][c], c == 0 ? 105 : c == 1 ? 150 : 165);
				continue;
			}
			//luz em degraus, sem degradê liso
			float l = on * (1 - d / 46) * (0.75f + 0.25f * pull) + flash * (1 - d / 30) * 0.7f + (n - 0.5f) * 0.3f + ((x + y & 1) == 0 ? 0.045f : -0.045f);
			int a = l > 0.95f ? 150 : l > 0.7f ? 105 : l > 0.45f ? 72 : l > 0.22f ? 40 : 0;
			if (a > 0 && d < 50) dot(back, x, y, LIGHT[kind], a);
		}
	}

	/** o buraco de onde o aliado sai: escuro no meio, borda acesa, e pedaços de alma subindo */
	private void hole() {
		float open = smooth((time - DIVE - 0.1f) / 0.35f) * (1 - smooth((time - STAND) / 0.4f));
		if (open <= 0.05f) return;
		int[] col = SOUL[kind];
		float rx = 11 * open, ry = 4.5f * open;
		for (int y = CY - 7; y <= CY + 7; y++) for (int x = CX - 14; x <= CX + 14; x++) {
			float dx = (x + 0.5f - CX) / rx, dy = (y + 0.5f - CY) / ry, d = dx * dx + dy * dy;
			if (d < 0.55f) dot(back, x, y, 0x0C1418, 230);
			else if (d < 0.85f) dot(back, x, y, col[1], 230);
			else if (d < 1.15f + 0.4f * hash(x, (int) (time * 10))) dot(back, x, y, col[3], 230);
		}
		//labaredas de alma em volta de quem sobe
		for (int i = 0; i < 22; i++) {
			float life = (time * 1.7f + hash(i, 5)) % 1f, side = hash(i, 9) * 6.283f;
			float px = CX + (float) Math.cos(side) * rx * 1.05f + (float) Math.sin(time * 7 + i) * 1.2f;
			float py = CY + (float) Math.sin(side) * ry - life * 19 * open;
			int c = life < 0.3f ? 3 : life < 0.65f ? 2 : 1, len = life < 0.5f ? 3 : 2;
			for (int k = 0; k < len; k++) {
				dot(Math.sin(side) > 0 ? front : back, (int) px, (int) py + k, col[c], 220);
				if (k > 0 && life < 0.5f) dot(Math.sin(side) > 0 ? front : back, (int) px + 1, (int) py + k, col[c - 1], 200);
			}
		}
	}

	// ------------------------------------------------------------------ almas

	/** onde a alma i está no tempo t: {x, y, altura do chão}; brota, gira e mergulha no meio */
	private void path(int i, float t) {
		float born = birth(i), age = t - born, in = smooth((t - DIVE - i * 0.03f) / (CENTER - DIVE));
		float turn = i * 6.283f / SOULS + t * 2.3f + in * 1.5f;
		float r = (37 + 4 * (float) Math.sin(i * 2.1f + t * 2)) * (1 - in);
		r += (float) Math.sin(t * 7 + i * 1.7f) * 1.6f * (1 - in);
		float z = -9 + 19 * smooth(age / 0.55f) + 3 * (float) Math.sin(t * 5 + i) * (1 - in);
		z += 9 * (float) Math.sin(in * Math.PI) - 24 * smooth((in - 0.72f) / 0.28f);
		at[0] = CX + (float) Math.cos(turn) * r;
		at[1] = CY + (float) Math.sin(turn) * r * FLAT;
		at[2] = z;
	}

	private static float birth(int i) {
		return OUT + (i * 5 % SOULS) * 0.09f;
	}

	private void soul(int i) {
		float born = birth(i);
		if (time < born || time > CENTER + 0.75f) return;
		int[] col = SOUL[kind];
		//racha acesa no lugar de onde ela brota
		float age = time - born;
		if (age < 0.6f) {
			path(i, born + 0.12f);
			float r = 7 * (1 - age / 0.6f) + 1;
			for (int x = (int) -r; x <= r; x++) for (int y = -2; y <= 2; y++) {
				float d = Math.abs(x) / r + Math.abs(y) / 2.4f;
				if (d < 1) dot(back, (int) at[0] + x, (int) at[1] + y, col[d < 0.45f ? 3 : 1], 220);
			}
		}
		//da ponta da cauda para a cabeça, para a cabeça ficar por cima
		for (int pass = 0; pass < 3; pass++) for (int k = TAIL; k >= 0; k--) {
			float q = k / (float) TAIL, t = time - q * 0.62f;
			if (t < born) continue;
			path(i, t);
			if (at[2] <= 0) continue;
			int[] to = at[1] > CY ? front : back;
			//cabeça redonda, pescoço fino, corpo largo e cauda rasgada que ondula
			float r = q < 0.1f ? 3.6f : q < 0.2f ? 2.7f : 5f * (1 - q) + 0.4f;
			float x0 = at[0], y0 = at[1] - at[2], ground = at[1];
			path(i, t + 0.04f);
			float vx = at[0] - x0, vy = at[1] - at[2] - y0, v = Math.max(0.01f, (float) Math.hypot(vx, vy));
			float wave = (float) Math.sin(k * 0.42f - time * 13 + i * 2) * 2.6f * Math.min(1, q * 2.2f);
			x0 -= vy / v * wave;
			y0 += vx / v * wave;
			r -= pass == 1 ? 1.2f : 0;
			if (pass == 2) {
				//espinha clara no meio do corpo
				if (q < 0.6f) if (q > 0.1f && hash(k, (int) (time * 9) + i) > 0.25f) dot(to, (int) x0, (int) y0, col[3], 235);
				continue;
			}
			if (r < 0.5f) continue;
			for (int y = (int) Math.floor(y0 - r); y <= y0 + r; y++) for (int x = (int) Math.floor(x0 - r); x <= x0 + r; x++) {
				float dx = x + 0.5f - x0, dy = y + 0.5f - y0;
				//borda esfarrapada: a roupa da alma muda a cada instante
				float rag = q < 0.1f ? r : r * (0.45f + 0.95f * noise(x * 0.5f + i * 7, y * 0.5f - time * 5));
				if (dx * dx + dy * dy > rag * rag) continue;
				//o que ainda está dentro do chão não aparece
				if (y > ground) continue;
				float torn = hash(x / 2 + (int) (time * 8), y / 2 + i * 13);
				if (torn < (q - 0.35f) * 1.1f) continue;
				dot(to, x, y, col[pass == 0 ? (q > 0.35f ? 0 : 1) : q > 0.45f || q < 0.09f ? 1 : 2], pass == 0 ? 165 : q > 0.1f ? 185 : 235);
			}
		}
		//olhos virados para onde ela vai
		path(i, time);
		if (at[2] <= 2) return;
		float hx = at[0], hy = at[1] - at[2];
		int[] to = at[1] > CY ? front : back;
		path(i, time + 0.05f);
		float ux = at[0] - hx, uy = at[1] - at[2] - hy, n = Math.max(0.01f, (float) Math.hypot(ux, uy));
		ux /= n;
		uy /= n;
		for (int s = -1; s <= 1; s += 2) dot(to, (int) Math.floor(hx + ux * 1.2f - uy * s * 1.3f), (int) Math.floor(hy + uy * 1.2f + ux * s * 1.3f), col[4], 255);
	}

	@Override
	public void destroy() {
		super.destroy();
		if (freed) return;
		freed = true;
		texture.delete();
	}
}
