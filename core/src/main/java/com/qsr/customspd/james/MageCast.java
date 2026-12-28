package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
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

	/** roxo do círculo da Chuva de Meteoros, como no vídeo */
	public static final int PURPLE = 0xC080E0;

	private static final int SIZE = 56, CX = 28, FOOT = 40;
	private static final float LENGTH = 13, OFF = 0.25f, MAX = 8f;
	private static final int DARK = 0x2A1C16, WOOD = 0x5D4A3C, LIGHT = 0x8A7360;

	private final CharSprite body;
	private final Hero hero;
	private final int start, color, dark;
	private final float dir, wind, aim;
	private final boolean circle;
	private float end, time = 0, shift = 0;
	private int pose = -1;
	private final int[] low = new int[SIZE * SIZE], high = new int[SIZE * SIZE];
	private int[] px;
	private final Pixmap lowMap, highMap;
	private final Image floor;
	private boolean freed = false;
	private final float[][] runes = new float[5][];

	/** só o cajado, nas mãos de um herói com os quadros novos e que não virou animal */
	public static boolean can(com.qsr.customspd.items.wands.Wand w, Hero hero) {
		return StaffSpecial.inStaff(w) && HeroArt.is(hero.heroClass) && !MetaForm.active(hero) && hero.sprite instanceof HeroSprite;
	}

	/** tiro comum: só o giro do cajado, junto com o disparo (não atrasa nada) */
	public static void quick(Hero hero, int target, int color) {
		new MageCast(hero, target, color, 0.12f, 0.45f, false);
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
		float a = angle(hero, to), d = to.x < c.x ? -1 : 1, l = LENGTH - 2;
		return new PointF(c.x + d * (7.5f + l * (float) Math.cos(a)), c.y + 1.5f - l * (float) Math.sin(a));
	}

	/** com o círculo: `wind` segundos até disparar; continua apontando até `end` (ver hold) */
	public static MageCast ritual(Hero hero, int target, int color, float wind, float end) {
		return new MageCast(hero, target, color, wind, end, true);
	}

	/** segue apontando por mais `s` segundos a partir de agora */
	public void hold(float s) {
		end = Math.min(MAX, time + s);
	}

	private MageCast(Hero hero, int target, int color, float wind, float end, boolean circle) {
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
		aim = color == PURPLE ? 12 : (float) Math.toDegrees(angle(hero, com.qsr.customspd.tiles.DungeonTilemap.raisedTileCenterToWorld(target)));
		dark = com.watabou.utils.ColorMath.interpolate(color, 0x201030, 0.6f);
		lowMap = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
		highMap = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
		texture(new SmartTexture(highMap));
		floor = new Image();
		floor.texture(new SmartTexture(lowMap));
		GameScene.floorEffect(floor);
		GameScene.effect(this);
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
			set(time < wind * 0.25f ? 17 : time < wind * 0.62f ? 2 : aiming ? HeroArt.CAST_OUT : time < end ? HeroArt.CAST_UP : 22);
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
			if ((i + spin) / 7 % 3 != 0) dot(CX + c * (rx - 1.6f), cy + s * (ry - 1.2f), second ? dark : 0x7ADCE8, 0xFF);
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
			int c = p > 0.75f ? dark : r[3] == 0 ? 0x7ADCE8 : r[3] == 1 ? 0xFFFFFF : color;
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
		boolean down = circle && t > wind * 0.25f && t < wind * 0.62f;
		float hx = CX + dir * (tilt(t) > 60 ? 6.5f - (down ? 1 : 0) : 7.5f), hy = FOOT - (down ? 4 : 5) - (tilt(t) < 60 ? 0.5f : 0);
		float c = (float) Math.cos(a) * dir, s = -(float) Math.sin(a), back = tilt(t) > 60 ? 4 : 3;
		//brasas de fogo, ou na cor da magia do cajado
		int[] hot = color == PURPLE || color == 0xFF8822 ? new int[]{0xFFF3A0, 0xFFA62E, 0xE8501A} : new int[]{0xFFFFFF, color, dark};
		//arco de brasas por onde a ponta passou
		float from = wind * 0.55f;
		for (int i = 1; i <= 14; i++) {
			float ago = t - i * 0.02f;
			if (ago < from || ago > wind) continue;
			float o = (float) Math.toRadians(tilt(ago)), l = LENGTH - back + (i * 5 % 3) - 1;
			int e = i < 4 ? hot[0] : i < 8 ? hot[1] : hot[2];
			dot(hx + (float) Math.cos(o) * l * dir, hy - (float) Math.sin(o) * l, e, 0xFF);
			if (i % 2 == 0) dot(hx + (float) Math.cos(o) * (l + 2) * dir, hy - (float) Math.sin(o) * (l + 2), hot[2], 0xFF);
		}
		for (int pass = 0; pass < 2; pass++) {
			for (float q = -back; q <= LENGTH - back; q += 0.5f) {
				float x = hx + c * q, y = hy + s * q;
				if (pass == 0) {
					dot(x + 1, y, DARK, 0xFF);
					dot(x - 1, y, DARK, 0xFF);
					dot(x, y + 1, DARK, 0xFF);
					dot(x, y - 1, DARK, 0xFF);
				} else dot(x, y, ((int) (q + 20)) % 4 == 0 ? WOOD : LIGHT, 0xFF);
			}
		}
		//a mão e a pedra da ponta, na cor do poder
		dot(hx, hy, 0xFFDABF, 0xFF);
		float tx = hx + c * (LENGTH - back), ty = hy + s * (LENGTH - back);
		dot(tx, ty, 0xFFFFFF, 0xFF);
		dot(tx + 1, ty, color, 0xFF);
		dot(tx - 1, ty, color, 0xFF);
		dot(tx, ty + 1, color, 0xFF);
		dot(tx, ty - 1, color, 0xFF);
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
