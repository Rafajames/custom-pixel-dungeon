package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.sprites.CharSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.RectF;

import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * Transformação da Druida Elemental (James, 23/12): o elemento gira nos pés e uma linha acesa sobe pelo corpo.
 * Abaixo da linha ela já é o elemental; acima, ainda é como estava. Pintado ponto a ponto em volta do boneco,
 * usando o contorno dele para o fogo, o gelo, o ar e o raio nascerem do corpo. O rosto fica livre.
 */
public class FormFx extends Image {

	private static final int FIRE = 0, ICE = 1, AIR = 2, BOLT = 3;
	/** cores de cada forma, da borda para o miolo: as mesmas do boneco dela em cada elemento */
	private static final int[][] COLORS = {
			{0x9E0B0F, 0xCE3008, 0xFF5500, 0xFF881A, 0xFFBB33, 0xFFDD4C, 0xFFFFC8},
			{0x1D5F8A, 0x2887BC, 0x34AFED, 0x61C9F6, 0x8EE3FF, 0xB9F1FF, 0xFFFFFF},
			{0x848484, 0x9E9E9E, 0xB6B6B6, 0xCCCCCC, 0xE3E3E3, 0xF0F0F0, 0xFFFFFF},
			{0x585800, 0xA2A200, 0xEBEB00, 0xF5F542, 0xFFFF85, 0xFFFFB8, 0xFFFFFF}};

	private static final int SIDE = 16, TOP = 24, BOTTOM = 7;
	private static final float STEP = 1 / 30f, START = 0.25f, CLIMB = 0.75f, FULL = START + CLIMB, CALM = 1.5f, END = 1.95f;

	private static class Bit {
		float x, y, vx, vy, r, age, life, phase;
		boolean spark;
	}

	private final CharSprite who;
	private final Image old;
	private final int element, fw, fh, w, h;
	private final Pixmap map;
	private final int[] px;
	private final float[] heat;
	private final boolean[] body;
	private final ArrayList<Bit> bits = new ArrayList<>();
	/** pontos do contorno que já acenderam */
	private final ArrayList<int[]> edge = new ArrayList<>();
	private final Random rnd = new Random();
	private float time = 0, clock = 0, owed = 0;
	private boolean freed = false;

	/** toca a transformação; `before` é o desenho que ela tinha antes de trocar de forma */
	public static void play(CharSprite who, SmartTexture before, int element) {
		if (who == null || who.parent == null || !who.visible || before == null || element < 0 || element > 3) return;
		FormFx f = new FormFx(who, before, element);
		who.parent.addToFront(f.old);
		who.parent.addToFront(f);
	}

	private FormFx(CharSprite who, SmartTexture before, int element) {
		super();
		this.who = who;
		this.element = element;
		fw = Math.round(who.width);
		fh = Math.round(who.height);
		w = fw + SIDE * 2;
		h = fh + TOP + BOTTOM;
		px = new int[w * h];
		heat = new float[w * h];
		body = new boolean[w * h];
		map = new Pixmap(w, h, Pixmap.Format.RGBA8888);
		texture(new SmartTexture(map));
		old = new Image();
		old.texture(before);
		follow();
	}

	private float rand(float a, float b) {
		return a + rnd.nextFloat() * (b - a);
	}

	/** altura da linha acesa, em pontos a partir dos pés */
	private float line() {
		return Math.max(0, Math.min(1, (time - START) / CLIMB)) * (fh + 1);
	}

	/** cola tudo no boneco: posição, lado e quadro da animação */
	private void follow() {
		x = who.x - SIDE;
		y = who.y - TOP;
		RectF f = who.frame();
		int top = Math.max(0, fh - (int) line());
		old.visible = who.visible && top > 0;
		visible = who.visible;
		if (old.visible) {
			old.flipHorizontal = who.flipHorizontal;
			old.frame(new RectF(f.left, f.top, f.right, f.top + f.height() * top / fh));
			old.x = who.x;
			old.y = who.y;
		}
		//contorno do quadro de agora
		Arrays.fill(body, false);
		int fx = Math.round(f.left * who.texture.width), fy = Math.round(f.top * who.texture.height);
		for (int j = 0; j < fh; j++) for (int i = 0; i < fw; i++) {
			int sx = who.flipHorizontal ? fw - 1 - i : i;
			body[SIDE + i + (TOP + j) * w] = (who.texture.getPixel(fx + sx, fy + j) & 0xFF) > 127;
		}
		edge.clear();
		int lit = TOP + fh - (int) line();
		for (int j = Math.max(TOP, lit); j < TOP + fh; j++) for (int i = SIDE; i < SIDE + fw; i++) {
			if (!body[i + j * w]) continue;
			if (!body[i - 1 + j * w] || !body[i + 1 + j * w] || !body[i + (j - 1) * w]) edge.add(new int[]{i, j});
		}
	}

	@Override
	public void update() {
		super.update();
		if (who.parent == null || time >= END) {
			old.killAndErase();
			old.destroy();
			killAndErase();
			destroy();
			return;
		}
		clock = Math.min(clock + Game.elapsed, 0.2f);
		boolean changed = false;
		while (clock >= STEP - 0.0001f) {
			clock -= STEP;
			step(STEP);
			changed = true;
		}
		follow();
		if (!changed) return;
		paint();
		map.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(px);
		texture.bitmap(map);
	}

	// ------------------------------------------------------------------ passo

	private void step(float dt) {
		time += dt;
		for (int i = bits.size() - 1; i >= 0; i--) {
			Bit b = bits.get(i);
			b.age += dt;
			if (b.age >= b.life) {
				bits.remove(i);
				continue;
			}
			b.x += b.vx * dt;
			b.y += b.vy * dt;
			if (element == FIRE) {
				b.vy -= 45 * dt;
				b.x += (float) Math.sin(time * 9 + b.phase) * (b.spark ? 6 : 9) * dt;
			} else if (element == ICE && b.spark) b.x += (float) Math.sin(time * 5 + b.phase) * 8 * dt;
		}
		if (time > CALM) return;
		//giro nos pés antes de acender
		if (time < START + 0.2f && element != AIR) {
			float o = time * 14;
			for (int i = 0; i < 2; i++) bit(w / 2f + (float) Math.cos(o + i * Math.PI) * 9, TOP + fh - 1 + (float) Math.sin(o + i * Math.PI) * 3, element == FIRE ? -12 : -5, true);
		}
		if (edge.isEmpty()) return;
		if (element == FIRE) {
			//a chama nasce no contorno; mais forte quando o corpo todo acendeu
			owed += dt * (90 + 6 * edge.size()) * (time > FULL ? 1.3f : 1);
			while (owed >= 1) {
				owed--;
				int[] e = edge.get(rnd.nextInt(edge.size()));
				bit(e[0] + 0.5f, e[1] + 0.5f, -rand(14, 34), rnd.nextInt(9) == 0);
			}
		} else if (element == ICE) {
			//floquinhos que caem devagar
			if (rnd.nextInt(2) == 0) {
				int[] e = edge.get(rnd.nextInt(edge.size()));
				bit(e[0] + rand(-6, 6), e[1] + rand(-9, 0), rand(6, 14), true);
			}
		}
	}

	private void bit(float x, float y, float vy, boolean spark) {
		Bit b = new Bit();
		b.x = x;
		b.y = y;
		b.vy = spark && element == FIRE ? vy * 1.6f : vy;
		b.vx = rand(-4, 4);
		b.spark = spark;
		b.r = rand(1.9f, 3.1f);
		b.life = spark ? rand(0.4f, 0.8f) : rand(0.25f, 0.55f);
		b.phase = rand(0, 6.28f);
		bits.add(b);
	}

	// ------------------------------------------------------------------ pintura

	private void dot(int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < w && y < h) px[x + y * w] = (color << 8) | 0xFF;
	}

	/** só fora do corpo, para não tapar o rosto nem a roupa */
	private void around(int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < w && y < h && !body[x + y * w]) dot(x, y, color);
	}

	private static float noise(int x, int y) {
		int n = x * 374761393 + y * 668265263;
		n = (n ^ (n >>> 13)) * 1274126177;
		return ((n ^ (n >>> 16)) & 1023) / 1023f;
	}

	private void paint() {
		Arrays.fill(px, 0);
		int[] col = COLORS[element];
		if (element == FIRE) flames(col);
		else if (element == ICE) crystals(col);
		else if (element == AIR) ribbons(col);
		else arcs(col);
		for (Bit b : bits) if (b.spark) {
			float p = b.age / b.life;
			around((int) b.x, (int) b.y, col[p < 0.4f ? 6 : p < 0.7f ? 4 : 2]);
		}
		veins(col);
		front(col);
	}

	/** a linha acesa, irregular, na altura em que a transformação está */
	private void front(int[] col) {
		if (time < START || time > FULL) return;
		int at = TOP + fh - (int) line();
		for (int i = SIDE; i < SIDE + fw; i++) {
			int y = at + (noise(i, (int) (time * 12)) > 0.5f ? 1 : 0);
			for (int k = 0; k < 3; k++) if (y + k >= 0 && y + k < h && body[i + (y + k) * w]) dot(i, y + k, col[k == 0 ? 6 : k == 1 ? 5 : 3]);
		}
	}

	/** veios que acendem e apagam no corpo já transformado, sempre nos mesmos pontos */
	private void veins(int[] col) {
		float fade = time < CALM ? 1 : Math.max(0, (END - time) / (END - CALM));
		int at = TOP + fh - (int) line();
		//abaixo do pescoço: o rosto continua limpo
		for (int j = Math.max(at, TOP + fh / 2 + 1); j < TOP + fh; j++) for (int i = SIDE; i < SIDE + fw; i++) {
			if (!body[i + j * w] || noise(i - SIDE + 3, j) < 0.8f) continue;
			float glow = 0.5f + 0.5f * (float) Math.sin(time * 9 + noise(j, i) * 6.28f);
			if (glow * fade > 0.45f) dot(i, j, col[glow > 0.8f ? 6 : 5]);
		}
	}

	private void flames(int[] col) {
		Arrays.fill(heat, 0);
		for (Bit b : bits) {
			if (b.spark) continue;
			float p = b.age / b.life, r = b.r * (1 - 0.75f * p), tall = r * 1.5f;
			for (int y = Math.max(0, (int) (b.y - tall)); y <= b.y + tall && y < h; y++)
				for (int x = Math.max(0, (int) (b.x - r)); x <= b.x + r && x < w; x++) {
					float dx = (x + 0.5f - b.x) / r, dy = (y + 0.5f - b.y) / tall, d = dx * dx + dy * dy;
					if (d < 1) heat[x + y * w] += (1 - d) * (0.75f - 0.45f * p);
				}
		}
		for (int i = 0; i < px.length; i++) {
			if (heat[i] < 0.14f || body[i]) continue;
			float v = 1 - (float) Math.exp(-heat[i] * 0.6f);
			px[i] = (col[Math.min(6, (int) (v * 7))] << 8) | 0xFF;
		}
	}

	/** pontas de gelo que crescem do corpo para fora e no chão em volta dos pés */
	private void crystals(int[] col) {
		float melt = time < CALM ? 1 : Math.max(0, (END - time) / (END - CALM));
		float cx = w / 2f, feet = TOP + fh;
		//no chão, em meia-lua
		for (int i = 0; i < 7; i++) {
			float o = (i - 3) / 3f, g = grow(START + 0.05f * Math.abs(i - 3)) * melt;
			shard(cx + o * 10, feet + 1 - Math.abs(o) * 2, o * 0.55f, -1, (3 + 4 * (1 - Math.abs(o) * 0.4f)) * g, 1.6f, col);
		}
		//ombros, costas e cabeça
		float[][] at = {{-0.5f, 0.35f, -0.9f}, {0.5f, 0.35f, 0.9f}, {-0.45f, 0.55f, -0.7f}, {0.45f, 0.55f, 0.7f}, {-0.35f, 0.8f, -0.5f}, {0.35f, 0.8f, 0.5f}, {0, 1f, 0.05f}};
		for (float[] a : at) {
			float g = grow(START + CLIMB * a[1]) * melt;
			shard(cx + a[0] * fw * 0.8f, feet - a[1] * fh, a[2], -0.8f, 7.5f * g, 1.5f, col);
		}
	}

	private float grow(float at) {
		float p = Math.max(0, Math.min(1, (time - at) / 0.16f));
		return p < 1 ? p * 1.15f : 1;
	}

	private void shard(float bx, float by, float ax, float ay, float l, float half, int[] col) {
		if (l < 1.2f) return;
		float n = (float) Math.hypot(ax, ay);
		ax /= n;
		ay /= n;
		for (int y = (int) (by - l - 2); y <= by + 2; y++) for (int x = (int) (bx - l - 2); x <= bx + l + 2; x++) {
			float dx = x + 0.5f - bx, dy = y + 0.5f - by, a = dx * ax + dy * ay, s = dx * -ay + dy * ax;
			if (a < 0 || a > l) continue;
			float r = Math.max(0.5f, half * (1 - a / l));
			if (Math.abs(s) > r + 0.8f) continue;
			around(x, y, Math.abs(s) > r ? col[1] : s < 0 ? col[6] : a > l * 0.6f ? col[5] : col[3]);
		}
	}

	/** fitas de vento em espiral: passam por trás do corpo e voltam pela frente */
	private void ribbons(int[] col) {
		float fade = time < CALM ? Math.min(1, time / 0.2f) : Math.max(0, (END - time) / (END - CALM));
		float top = Math.max(5, line() + 1), cx = w / 2f, feet = TOP + fh;
		for (int k = 0; k < 3; k++) for (float q = 0; q <= 1; q += 0.004f) {
			float z = q * top, turn = z * 0.32f - time * 13 + k * 2.094f;
			//cada fita é um pedaço da espiral, com vãos que sobem
			float gap = (q * 2.2f - time * 1.6f + k * 0.37f) % 1f;
			if (gap < 0) gap += 1;
			if (gap > 0.62f * fade) continue;
			float r = 7.5f + 3.5f * q + 1.5f * (float) Math.sin(time * 6 + k), sin = (float) Math.sin(turn);
			int x = Math.round(cx - 0.5f + (float) Math.cos(turn) * r), y = Math.round(feet - 1 - z + sin * 2.6f);
			int thick = gap > 0.12f && gap < 0.45f ? 2 : 1;
			for (int t = 0; t < thick; t++) {
				int c = col[sin > 0 ? (t == 0 ? 6 : 4) : (t == 0 ? 3 : 1)];
				//na frente só cruza o corpo abaixo do rosto
				if (sin > 0.2f && z < fh * 0.45f) dot(x, y + t, c);
				else around(x, y + t, c);
			}
		}
	}

	/** raios curtos que pulam de um ponto a outro do contorno e do corpo para o chão */
	private void arcs(int[] col) {
		if (time > CALM + 0.25f) return;
		int tick = (int) (time * 15);
		Random jag = new Random(tick * 7919L + 13);
		float cx = w / 2f, feet = TOP + fh;
		int n = time < START ? 2 : time < FULL ? 4 : time < CALM ? 5 : 2;
		for (int i = 0; i < n; i++) {
			float x0, y0, x1, y1;
			if (edge.isEmpty() || i == 0) {
				double o = jag.nextFloat() * 6.28;
				x0 = cx + (float) Math.cos(o) * 11;
				y0 = feet + (float) Math.sin(o) * 3;
				x1 = cx + (float) Math.cos(o + 1.6) * 8;
				y1 = feet + (float) Math.sin(o + 1.6) * 3;
			} else {
				int[] e = edge.get(jag.nextInt(edge.size()));
				x0 = e[0];
				y0 = e[1];
				float out = x0 < cx ? -1 : 1;
				x1 = x0 + out * (5 + jag.nextFloat() * 8);
				y1 = y0 - 9 + jag.nextFloat() * 14;
			}
			bolt(x0, y0, x1, y1, jag, col);
		}
		//descarga que vem do alto quando a linha chega à cabeça
		if (time > FULL - 0.05f && time < FULL + 0.2f) {
			bolt(cx + jag.nextFloat() * 10 - 5, 0, cx, TOP + 1, jag, col);
			bolt(cx, TOP + 1, cx - 13, feet, jag, col);
			bolt(cx, TOP + 1, cx + 13, feet, jag, col);
		}
	}

	private void bolt(float x0, float y0, float x1, float y1, Random jag, int[] col) {
		float len = (float) Math.hypot(x1 - x0, y1 - y0), ox = -(y1 - y0) / Math.max(1, len), oy = (x1 - x0) / Math.max(1, len);
		int parts = Math.max(2, Math.round(len / 4));
		float px = x0, py = y0;
		for (int p = 1; p <= parts; p++) {
			float q = p / (float) parts, off = p == parts ? 0 : (jag.nextFloat() - 0.5f) * 5;
			float nx = x0 + (x1 - x0) * q + ox * off, ny = y0 + (y1 - y0) * q + oy * off;
			for (float t = 0; t <= 1; t += 0.12f) {
				int x = Math.round(px + (nx - px) * t), y = Math.round(py + (ny - py) * t);
				around(x + 1, y, col[2]);
				around(x, y, col[6]);
			}
			px = nx;
			py = ny;
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (freed) return;
		freed = true;
		texture.delete();
	}
}
