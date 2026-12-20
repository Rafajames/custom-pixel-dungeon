package com.qsr.customspd.james;

import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Flecha cravada no inimigo (só a metade de trás aparece): acompanha o desenho dele e some quando ele morre (só visual). */
public class StuckArrow extends Image {

	/** no máximo tantas flechas visíveis em cada inimigo */
	private static final int MAX = 3;
	private static final ArrayList<StuckArrow> ALL = new ArrayList<>();

	/** flecha cravada no chão: fica tanto tempo e depois some aos poucos */
	private static final float GROUND_LIFE = 3f, GROUND_FADE = 1f;

	private Char target;
	private float ox, oy;
	private float life = -1;

	private StuckArrow(Char attacker, Char target, int color) {
		this(target.sprite.x - attacker.sprite.x, target.sprite.y - attacker.sprite.y, color);
		//só a metade de trás da flecha aparece: o meio dela fica no corpo, a ponta entrou
		ox = target.sprite.width / 2f - width / 2f + Random.Float(-2, 2);
		oy = target.sprite.height / 2f - height / 2f + Random.Float(-2, 2);
	}

	private StuckArrow(Char target, float dx, float dy, int color) {
		this(dx, dy, color);
		ox = target.sprite.width / 2f - width / 2f + Random.Float(-2, 2);
		oy = target.sprite.height / 2f - height / 2f + Random.Float(-3, 0);
	}

	/** desenho e ângulo; dx/dy = direção em que a flecha vinha */
	private StuckArrow(float dx, float dy, int color) {
		super(Asset.getAssetFilePath(com.qsr.customspd.items.weapon.SpiritBow.besteiro() ? GeneralAsset.JAMES_BOLT_HALF : GeneralAsset.JAMES_ARROW_HALF));
		origin.set(width / 2f, height / 2f);
		scale.set(0.8f);
		//mesma conta de ângulo da flecha voando (MissileSprite), para ela ficar apontada para onde veio
		if (dx == 0 && dy == 0) dx = 1;
		angle = 135 - (float) (Math.atan2(dx, dy) / Math.PI * 180);
		if (dx < 0) {
			angle += 90;
			flipHorizontal = true;
			updateFrame();
		}
		if (color != 0) paint(this, color);
	}

	/** pinta a flecha com a cor do elemento. O dourado da Chuva vai por cima do verde do desenho
	 *  (misturado ele virava verde-oliva); as outras cores multiplicam o desenho, como antes. */
	public static void paint(com.watabou.noosa.Visual v, int color) {
		if (color == GOLD) v.tint(color, 0.85f);
		else v.hardlight(color);
	}

	public static final int GOLD = 0xFFE066;

	/** crava uma flecha no alvo (chamado quando a flecha acerta) */
	public static void stick(Char attacker, Char target, int color) {
		if (attacker == null || target == null || !target.isAlive() || attacker.sprite == null
				|| target.sprite == null || target.sprite.parent == null) return;
		int n = 0;
		StuckArrow oldest = null;
		for (StuckArrow a : ALL) {
			if (a.target != target) continue;
			if (oldest == null) oldest = a;
			n++;
		}
		if (n >= MAX && oldest != null) oldest.unstick();
		add(target, new StuckArrow(attacker, target, color));
	}

	private static void add(Char target, StuckArrow a) {
		a.target = target;
		a.follow();
		target.sprite.parent.add(a);
		ALL.add(a);
	}

	private static boolean limit(Char target) {
		if (target == null || !target.isAlive() || target.sprite == null || target.sprite.parent == null) return false;
		int n = 0;
		StuckArrow oldest = null;
		for (StuckArrow a : ALL) {
			if (a.target != target) continue;
			if (oldest == null) oldest = a;
			n++;
		}
		if (n >= MAX && oldest != null) oldest.unstick();
		return true;
	}

	/** crava no alvo uma flecha que vinha na direção dx/dy (ex.: caindo do céu na Chuva de Flechas) */
	public static void stickFrom(Char target, float dx, float dy, int color) {
		if (!limit(target)) return;
		add(target, new StuckArrow(target, dx, dy, color));
	}

	/** crava no chão, com a ponta em (x, y), uma flecha que vinha na direção dx/dy; some depois de um tempo */
	public static void ground(com.watabou.noosa.Group parent, float x, float y, float dx, float dy, int color) {
		if (parent == null) return;
		StuckArrow a = new StuckArrow(dx, dy, color);
		a.x = x - a.width / 2f + Random.Float(-3, 3);
		a.y = y - a.height / 2f + Random.Float(-3, 1);
		a.life = GROUND_LIFE + GROUND_FADE + Random.Float(0.4f);
		parent.add(a);
	}

	private void follow() {
		x = target.sprite.x + ox;
		y = target.sprite.y + oy;
		visible = target.sprite.visible;
	}

	private void unstick() {
		ALL.remove(this);
		killAndErase();
	}

	@Override
	public void update() {
		if (life >= 0) {
			life -= com.watabou.noosa.Game.elapsed;
			if (life <= 0) { killAndErase(); return; }
			if (life < GROUND_FADE) alpha(life / GROUND_FADE);
			super.update();
			return;
		}
		if (!target.isAlive() || target.sprite == null || target.sprite.parent == null) {
			unstick();
			return;
		}
		follow();
		super.update();
	}
}
