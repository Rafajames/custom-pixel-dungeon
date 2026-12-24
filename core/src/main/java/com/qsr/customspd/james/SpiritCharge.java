package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

import java.nio.ByteOrder;
import java.util.Arrays;

/**
 * Arco do Tiro Espiritual nas mãos da Caçadora (arte do Gemini, James 23/12): ela puxa a corda, a energia junta,
 * o contorno dela acende e a flecha sai. Só aparece no especial: fora dele a heroína segue sem arma na mão.
 */
public class SpiritCharge extends Image {

	/** puxar, carregar e brilhar; depois do disparo o arco ainda treme um instante e some */
	private static final float CHARGE = 0.6f, AFTER = 0.26f;
	private static final int SIZE = 48, MID = SIZE / 2;
	private static final int PALE = 0xB4FFF6, CYAN = 0x62EAE2, SKY = 0x35B4B8;
	private static final int /* as cores do arco do jogo (spirit_bow.png) */ LIMB = 0xCDB573, SHADE = 0x9A8656, GRIP = 0x5F4716, WOOD = 0x86662A, STRING = 0x3A9CA0;

	private final HeroSprite hero;
	private final boolean release;
	private final int[] px = new int[SIZE * SIZE];
	private final Pixmap map = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
	private final float ux, uy;
	/** a flecha do Gemini, encaixada enquanto carrega */
	private final SniperFx arrow;
	private Callback ready;
	private float time = 0;
	private boolean freed = false;

	private SpiritCharge(HeroSprite hero, int cell, boolean release, Callback ready) {
		super();
		this.hero = hero;
		this.release = release;
		this.ready = ready;
		PointF c = hero.center(), to = DungeonTilemap.raisedTileCenterToWorld(cell);
		float dx = to.x - c.x, dy = to.y - c.y, len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		ux = dx / len;
		uy = dy / len;
		texture(new SmartTexture(map));
		arrow = release ? null : SniperFx.still(c, to);
	}

	/** ela carrega o tiro; `ready` é chamado na hora de soltar a flecha */
	public static void charge(HeroSprite hero, int cell, Callback ready) {
		hero.turnTo(Dungeon.hero.pos, cell);
		hero.castPose(false);
		SpiritCharge bow = new SpiritCharge(hero, cell, false, ready);
		hero.parent.addToFront(bow);
		hero.parent.addToFront(bow.arrow);
	}

	/** o arco logo depois de soltar */
	public static void release(HeroSprite hero, int cell) {
		hero.parent.addToFront(new SpiritCharge(hero, cell, true, null));
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		PointF c = hero.center();
		x = (float) Math.floor(c.x) - MID;
		y = (float) Math.floor(c.y) - MID;
		if (time >= (release ? AFTER : CHARGE)) {
			if (arrow != null) arrow.killAndErase();
			killAndErase();
			destroy();
			Callback go = ready;
			ready = null;
			if (go != null) go.call();
			return;
		}
		Arrays.fill(px, 0);
		if (release) paint(0, 1 - time / AFTER);
		else {
			float k = time / CHARGE;
			paint(Math.min(1f, k / 0.35f), k);
			if (k > 0.55f) outline(k > 0.75f);
			gather(k);
		}
		map.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(px);
		texture.bitmap(map);
	}

	private void dot(int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) px[x + y * SIZE] = (color << 8) | 0xFF;
	}

	/** arco, corda e flecha, virados para o alvo; `pull` = quanto a corda está puxada, `glow` = quanta energia tem */
	private void paint(float pull, float glow) {
		float shake = release ? (float) Math.sin(time * 90) * 1.2f * glow : 0;
		float tipA = 4f - pull, hand = tipA - 4f * pull + shake;
		//a cauda da flecha fica na corda; a ponta passa um pouco do arco
		if (arrow != null) arrow.nock(new PointF(x + MID + 0.5f + ux * (hand + 18), y + MID + 1 + uy * (hand + 18)));
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				float dx = x - MID, dy = y - MID;
				float a = dx * ux + dy * uy - 2, s = dx * -uy + dy * ux, side = Math.abs(s);
				if (side > 7f || a > 18 || a < -8) continue;
				if (release && noise(x, y, 5) > glow * 160) continue; //some em pedaços
				//arco recurvo: punho na frente, braços para trás e pontas viradas para a frente
				float bow = 7.5f - (7.5f - tipA) * side * side / 36f + (side > 5.5f ? (side - 5.5f) * 1.5f : 0);
				float slope = 2 * (7.5f - tipA) * side / 36f, d = (a - bow) / (float) Math.sqrt(1 + slope * slope);
				if (Math.abs(d) < 0.65f) {
					dot(x, y, side < 2.6f ? WOOD : LIMB);
					continue;
				}
				if (d <= -0.65f && d > -1.4f && side < 4.5f && side > 0.6f) {
					dot(x, y, side < 2.6f ? GRIP : SHADE);
					continue;
				}
				//corda, das pontas até a mão
				float line = hand + (tipA - hand) * side / 6f, bend = (tipA - hand) / 6f;
				if (side < 6 && Math.abs(a - line) / (float) Math.sqrt(1 + bend * bend) < 0.5f) dot(x, y, glow > 0.7f ? PALE : STRING);
			}
		}
		edge(px, SIZE, SIZE);
		//aro de energia no lugar por onde a flecha saiu
		if (release) {
			float r = 2.5f + 4.5f * (1 - glow);
			for (int i = 0; i < 24; i++) {
				if (noise(i, 1, 9) > glow * 130) continue;
				double o = i * Math.PI / 12;
				float a = 12 + (float) Math.cos(o) * r * 0.4f, s = (float) Math.sin(o) * r;
				dot(Math.round(MID + a * ux - s * uy), Math.round(MID + a * uy + s * ux), glow > 0.5f ? PALE : CYAN);
			}
		}
	}

	/** fagulhas que vêm de fora e se juntam na ponta da flecha */
	private void gather(float k) {
		if (k < 0.25f) return;
		for (int i = 0; i < 9; i++) {
			float p = (time * 2.6f + i / 9f) % 1f, r = 11 * (1 - p);
			double o = i * 2.4 + p * 1.6;
			dot(Math.round(MID + ux * 9 + (float) Math.cos(o) * r), Math.round(MID + uy * 9 + (float) Math.sin(o) * r), p > 0.6f ? PALE : i % 2 == 0 ? CYAN : SKY);
		}
	}

	/** contorno aceso em volta da heroína, tirado do próprio desenho dela */
	private void outline(boolean full) {
		if (hero.texture == null || hero.texture.bitmap == null) return;
		RectF f = hero.frame();
		int fx = Math.round(f.left * hero.texture.width), fy = Math.round(f.top * hero.texture.height);
		int fw = Math.round(f.width() * hero.texture.width), fh = Math.round(f.height() * hero.texture.height);
		int left = MID - fw / 2, top = MID - fh / 2;
		for (int y = -1; y <= fh; y++) {
			for (int x = -1; x <= fw; x++) {
				if (solid(fx, fy, fw, fh, x, y) || free(left + x, top + y)) continue;
				if (solid(fx, fy, fw, fh, x - 1, y) || solid(fx, fy, fw, fh, x + 1, y) || solid(fx, fy, fw, fh, x, y - 1) || solid(fx, fy, fw, fh, x, y + 1))
					dot(left + x, top + y, full ? PALE : SKY);
			}
		}
	}

	/** o arco e a flecha passam na frente do contorno */
	private boolean free(int x, int y) {
		return (px[x + y * SIZE] & 0xFF) == 0xFF;
	}

	private boolean solid(int fx, int fy, int fw, int fh, int x, int y) {
		if (x < 0 || y < 0 || x >= fw || y >= fh) return false;
		return (hero.texture.bitmap.getPixel(fx + (hero.flipHorizontal ? fw - 1 - x : x), fy + y) & 0xFF) > 127;
	}

	/** contorno em volta de tudo o que já foi pintado */
	private static void edge(int[] px, int w, int h) {
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
			int i = x + y * w;
			if (px[i] != 0) continue;
			if (x > 0 && full(px[i - 1]) || x < w - 1 && full(px[i + 1]) || y > 0 && full(px[i - w]) || y < h - 1 && full(px[i + w])) px[i] = EDGE;
		}
	}

	/** contorno escuro e meio transparente, como o dos itens do Shattered */
	private static final int EDGE = 0x00000090;

	private static boolean full(int c) {
		return (c & 0xFF) == 0xFF;
	}

	private static int noise(int x, int y, int tick) {
		int n = x * 374761393 + y * 668265263 + tick * 1274126177;
		n = (n ^ (n >>> 13)) * 1103515245;
		return ((n ^ (n >>> 16)) & 0x7FFFFFFF) % 100;
	}

	/** a imagem é só deste tiro: devolve a memória quando acaba (ou quando a tela fecha) */
	@Override
	public void destroy() {
		super.destroy();
		if (freed) return;
		freed = true;
		texture.delete();
	}
}
