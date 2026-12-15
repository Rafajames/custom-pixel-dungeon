package com.qsr.customspd.james;

import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Flecha cravada no inimigo: acompanha o desenho dele e some quando ele morre (só visual). */
public class StuckArrow extends Image {

	/** no máximo tantas flechas visíveis em cada inimigo */
	private static final int MAX = 3;
	private static final ArrayList<StuckArrow> ALL = new ArrayList<>();

	private final Char target;
	private final float ox, oy;

	private StuckArrow(Char attacker, Char target, int color) {
		super(Asset.getAssetFilePath(GeneralAsset.SPIRIT_ARROW));
		this.target = target;
		origin.set(width / 2f, height / 2f);
		scale.set(0.8f);
		//mesma conta de ângulo da flecha voando (MissileSprite), para ela ficar apontada para onde veio
		float dx = target.sprite.x - attacker.sprite.x, dy = target.sprite.y - attacker.sprite.y;
		if (dx == 0 && dy == 0) dx = 1;
		angle = 135 - (float) (Math.atan2(dx, dy) / Math.PI * 180);
		if (dx < 0) {
			angle += 90;
			flipHorizontal = true;
			updateFrame();
		}
		//um pouco recuada, como se a ponta tivesse entrado no corpo
		float len = (float) Math.sqrt(dx * dx + dy * dy);
		ox = target.sprite.width / 2f - width / 2f + Random.Float(-3, 3) - dx / len * 3;
		oy = target.sprite.height / 2f - height / 2f + Random.Float(-3, 2) - dy / len * 3;
		if (color != 0) hardlight(color);
		follow();
	}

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
		StuckArrow a = new StuckArrow(attacker, target, color);
		target.sprite.parent.add(a);
		ALL.add(a);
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
		if (!target.isAlive() || target.sprite == null || target.sprite.parent == null) {
			unstick();
			return;
		}
		follow();
		super.update();
	}
}
