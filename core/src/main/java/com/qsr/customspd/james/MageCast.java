package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.nio.ByteOrder;
import java.util.Arrays;

/**
 * Movimento do Mago ao atacar com o cajado (vídeo do James, 28/12): encolhe com o cajado em pé, gira o cajado para a
 * frente deixando um arco de brasas e fica apontando. No especial e na Chuva de Meteoros, um círculo de runas abre
 * nos pés, pisca branco na hora do disparo e se desfaz no fim. Só o Cajado do Mago; varinha solta segue como era.
 */
public class MageCast extends Image {

	private static final int SIZE = 56, CX = 28, FOOT = 40;
	private static final float OFF = 0.25f, MAX = 8f;
	/** da mão até a ponta do cajado */
	private static final int REACH = 12;

	private final CharSprite body;
	private final Hero hero;
	private final int start, color, dark, light;
	private final float dir, wind, aim;
	private final boolean circle;
	private float end, time = 0, shift = 0;
	private int pose = -1;
	private final int[] low = new int[SIZE * SIZE], high = new int[SIZE * SIZE];
	private int[] px;
	private final Pixmap lowMap, highMap;
	private final Image floor;
	/** o desenho do Cajado do Mago do jogo (a diagonal da imagem) e as partículas da varinha guardada nele */
	private final Pixmap stick;
	private final Emitter glow;
	private boolean freed = false;
	private final float[][] runes = new float[5][];

	/** só o cajado, nas mãos de um herói com os quadros novos e que não virou animal */
	public static boolean can(com.qsr.customspd.items.wands.Wand w, Hero hero) {
		return StaffSpecial.inStaff(w) && HeroArt.is(hero.heroClass) && !MetaForm.active(hero) && hero.sprite instanceof HeroSprite;
	}

	/** tiro comum: só o giro do cajado, junto com o disparo (não atrasa nada) */
	public static void quick(Hero hero, MagesStaff staff, int target, int color) {
		new MageCast(hero, staff, target, color, 0.12f, 0.45f, false, false);
	}

	/** para onde o cajado aponta: 0 = reto para a frente, positivo = para cima (em radianos) */
	private static float angle(Hero hero, PointF to) {
		PointF c = hero.sprite.center();
		float a = (float) Math.atan2(c.y - to.y, Math.max(1f, Math.abs(to.x - c.x)));
		return Math.max(-1.2f, Math.min(1.3f, a));
	}

	/** de onde sai o disparo: a ponta do cajado apontado para o alvo */
	public static PointF tip(Hero hero, PointF to) {
		PointF c = hero.sprite.center();
		float a = angle(hero, to), d = to.x < c.x ? -1 : 1, l = REACH + 1;
		return new PointF(c.x + d * (7.5f + l * (float) Math.cos(a)), c.y + 1.5f - l * (float) Math.sin(a));
	}

	/** com o círculo: `wind` segundos até disparar; continua apontando até `end` (ver hold).
	 *  sky: aponta para o alto, e não para o alvo (Chuva de Meteoros) */
	public static MageCast ritual(Hero hero, MagesStaff staff, int target, int color, float wind, float end, boolean sky) {
		return new MageCast(hero, staff, target, color, wind, end, true, sky);
	}

	/** segue apontando por mais `s` segundos a partir de agora */
	public void hold(float s) {
		end = Math.min(MAX, time + s);
	}

	private MageCast(Hero hero, MagesStaff staff, int target, int color, float wind, float end, boolean circle, boolean sky) {
		super();
		this.hero = hero;
		this.color = color;
		this.wind = wind;
		this.end = end;
		this.circle = circle;
		body = hero.sprite;
		start = hero.pos;
		body.turnTo(hero.pos, target);
		dir = body.flipHorizontal ? -1 : 1;
		aim = sky ? 12 : (float) Math.toDegrees(angle(hero, com.qsr.customspd.tiles.DungeonTilemap.raisedTileCenterToWorld(target)));
		dark = com.watabou.utils.ColorMath.interpolate(color, 0x201030, 0.6f);
		light = com.watabou.utils.ColorMath.interpolate(color, 0xFFFFFF, 0.6f);
		stick = TextureCache.get(Asset.getAssetFilePath(staff.image())).bitmap;
		glow = staff.wandGlow();
		lowMap = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
		highMap = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
		texture(new SmartTexture(highMap));
		floor = new Image();
		floor.texture(new SmartTexture(lowMap));
		GameScene.floorEffect(floor);
		GameScene.effect(this);
		if (parent != null) parent.add(glow);
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		//o herói saiu do lugar, morreu ou acabou: larga a pose
		if (time >= end + OFF || hero.pos != start || !hero.isAlive() || body.parent == null) {
			finish();
			return;
		}
		boolean aiming = time >= wind * 0.85f && time < end;
		if (circle) {
			//encolhe para trás, ergue o cajado e aponta com o corpo para a frente
			if (HeroArt.fine()) set(aiming ? HeroArt.CAST_OUT : time < end ? HeroArt.CAST_UP : 22);
			else set(time < wind * 0.25f ? 17 : time < wind * 0.62f ? 2 : aiming ? HeroArt.CAST_OUT : time < end ? HeroArt.CAST_UP : 22);
			lean(time < wind * 0.25f ? 0 : time < wind * 0.62f ? -1 : aiming ? 1 : 0);
		}
		//o desenho acompanha o corpo, sempre no ponto certo da grade
		x = Math.round(body.x - shift * dir + body.width() / 2f) - CX;
		y = Math.round(body.y + body.height()) - FOOT;
		floor.x = x;
		floor.y = y;
		Arrays.fill(low, 0);
		Arrays.fill(high, 0);
		px = low;
		if (circle) circle();
		px = high;
		if (circle) runes();
		staff();
		show(lowMap, low, floor.texture);
		show(highMap, high, texture);
	}

	private static void show(Pixmap map, int[] px, SmartTexture t) {
		map.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(px);
		t.bitmap(map);
	}

	private void set(int frame) {
		if (pose == frame) return;
		pose = frame;
		((HeroSprite) body).pose(frame);
	}

	private void lean(float to) {
		body.x += (to - shift) * dir;
		shift = to;
	}

	private void finish() {
		if (circle) {
			if (hero.pos == start) lean(0);
			if (hero.isAlive() && ((HeroSprite) body).casting()) body.idle();
		}
		glow.killAndErase();
		floor.killAndErase();
		floor.destroy();
		killAndErase();
		destroy();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (freed) return;
		freed = true;
		texture.delete();
		floor.texture.delete();
	}

	// ------------------------------------------------------------------ desenho

	private void dot(float fx, float fy, int c, int alpha) {
		int x = (int) Math.floor(fx), y = (int) Math.floor(fy);
		if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) px[x + y * SIZE] = (c << 8) | alpha;
	}

	/** círculo de runas deitado no chão */
	private void circle() {
		float open = Math.min(1f, 0.6f + 0.4f * time / (wind * 0.8f)), rx = 15.5f * open, ry = 6.5f * open, cy = FOOT - 2;
		boolean blink = time >= wind && time < wind + 0.09f, second = (int) (time * 8) % 2 == 0;
		float gone = Math.max(0, (time - end) / OFF);
		int spin = (int) (time * 14);
		for (int i = 0; i < 160; i++) {
			//no fim o traço se desfaz em pontos
			if (gone > 0 && (i * 7919 % 100) / 100f < gone * 1.2f) continue;
			double o = i * Math.PI * 2 / 160;
			float c = (float) Math.cos(o), s = (float) Math.sin(o);
			dot(CX + c * rx, cy + s * ry, blink ? 0xFFFFFF : color, 0xFF);
			if ((i + spin) / 7 % 3 != 0) dot(CX + c * (rx - 1.6f), cy + s * (ry - 1.2f), second ? dark : light, 0xFF);
			if ((i + spin) % 27 < 2) dot(CX + c * (rx - 0.8f), cy + s * (ry - 0.6f), 0xFFFFFF, 0xFF);
		}
	}

	/** poucas runas pequenas, em forma de L, que sobem do círculo */
	private void runes() {
		if (time > end) return;
		for (int i = 0; i < runes.length; i++) {
			float[] r = runes[i];
			if (r == null || time > r[2] + 0.8f) {
				if (r == null && time < i * 0.16f) continue;
				float o = Random.Float(6.283f);
				runes[i] = r = new float[]{CX + 14 * (float) Math.cos(o), FOOT - 3 + 5 * (float) Math.sin(o), time, Random.Int(3)};
			}
			float p = (time - r[2]) / 0.8f, y = r[1] - 20 * p;
			int c = p > 0.75f ? dark : r[3] == 0 ? light : r[3] == 1 ? 0xFFFFFF : color;
			dot(r[0], y, c, 0xFF);
			dot(r[0] + 1, y, c, 0xFF);
			dot(r[0] + 1, y - 1, c, 0xFF);
		}
	}

	/** inclinação do cajado: 90 = em pé, 12 = apontado para a frente */
	private float tilt(float t) {
		float from = wind * 0.55f, to = wind;
		if (t < from) return 90;
		if (t < to) {
			float p = (t - from) / (to - from);
			return 90 - (90 - aim) * p * p * (3 - 2 * p);
		}
		if (t < end) return aim + (circle && (int) (t * 3) % 2 == 0 ? 2 : 0);
		return aim + (80 - aim) * Math.min(1f, (t - end) / OFF);
	}

	private void staff() {
		//tiro comum: o cajado some assim que o braço volta
		if (!circle && time > end) return;
		float t = time, a = (float) Math.toRadians(tilt(t));
		boolean down = circle && !HeroArt.fine() && t > wind * 0.25f && t < wind * 0.62f;
		float hx = CX + dir * (tilt(t) > 60 ? 6.5f - (down ? 1 : 0) : 7.5f), hy = FOOT - (down ? 4 : 5) - (tilt(t) < 60 ? 0.5f : 0);
		float c = (float) Math.cos(a) * dir, s = -(float) Math.sin(a);
		//brasas de fogo, ou na cor da magia do cajado
		int[] hot = color == 0xFF8822 ? new int[]{0xFFF3A0, 0xFFA62E, 0xE8501A} : new int[]{0xFFFFFF, color, dark};
		//arco de brasas por onde a ponta passou
		float from = wind * 0.55f;
		for (int i = 1; i <= 14; i++) {
			float ago = t - i * 0.02f;
			if (ago < from || ago > wind) continue;
			float o = (float) Math.toRadians(tilt(ago)), l = REACH + (i * 5 % 3) - 1;
			int e = i < 4 ? hot[0] : i < 8 ? hot[1] : hot[2];
			dot(hx + (float) Math.cos(o) * l * dir, hy - (float) Math.sin(o) * l, e, 0xFF);
			if (i % 2 == 0) dot(hx + (float) Math.cos(o) * (l + 2) * dir, hy - (float) Math.sin(o) * (l + 2), hot[2], 0xFF);
		}
		//o próprio desenho do item, girado ponto a ponto; na imagem ele vai do canto de baixo à esquerda ao de cima à direita
		int w = stick.getWidth(), h = stick.getHeight();
		float half = (float) Math.hypot(w, h) / 2 - 2, k = 0.70711f;
		for (int y = (int) hy - 24; y <= hy + 24; y++) {
			for (int x = (int) hx - 24; x <= hx + 24; x++) {
				float dx = x + 0.5f - hx, dy = y + 0.5f - hy;
				//ao longo do cajado (a partir do meio dele) e para o lado (os dois tons do miolo sempre aparecem)
				float q = dx * c + dy * s - REACH + half, v = (-dx * s + dy * c) * dir * 0.72f;
				//a cor vem da diagonal da imagem: assim os fios do cajado ficam retos em qualquer inclinação
				int n = Math.round((w + h) / 2f + 2 * v * k - 1), m = Math.round((w - h) / 2f + 2 * q * k);
				if (((n + m) & 1) != 0) m += q > 0 ? -1 : 1;
				int ix = (n + m) >> 1, iy = (n - m) >> 1;
				if (ix < 0 || iy < 0 || ix >= w || iy >= h) continue;
				int rgba = stick.getPixel(ix, iy);
				//o contorno do item é uma sombra transparente: não apaga as brasas que já estão ali
				if ((rgba & 0xFF) == 0 || (rgba & 0xFF) < 128 && x >= 0 && y >= 0 && x < SIZE && y < SIZE && px[x + y * SIZE] != 0) continue;
				dot(x, y, rgba >>> 8, rgba & 0xFF);
			}
		}
		//a mão, e na ponta o brilho da varinha
		dot(hx, hy, 0xFFDABF, 0xFF);
		dot(hx + 1, hy, 0xFFDABF, 0xFF);
		float tx = hx + c * REACH, ty = hy + s * REACH;
		for (int y = -2; y <= 2; y++) for (int x = -2; x <= 2; x++) {
			int d = x * x + y * y;
			if (d <= 5) dot(tx + x, ty + y, d == 0 ? 0xFFFFFF : d <= 2 ? light : color, d <= 1 ? 0xFF : d <= 2 ? 0xC0 : 0x60);
		}
		glow.pos(this.x + tx, this.y + ty);
		//faísca em cruz logo antes de girar
		if (circle && t > wind * 0.45f && t < wind * 0.65f)
			for (int i = 2; i <= 3; i++) {
				dot(tx + i, ty, 0xFFF6D0, 0xFF);
				dot(tx - i, ty, 0xFFF6D0, 0xFF);
				dot(tx, ty + i, 0xFFF6D0, 0xFF);
				dot(tx, ty - i, 0xFFF6D0, 0xFF);
			}
	}
}
