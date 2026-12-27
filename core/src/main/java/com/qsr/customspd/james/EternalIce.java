package com.qsr.customspd.james;

import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;

/** Visual do Gelo Eterno (Espectral): bloco de gelo em volta do congelado; racha e fecha quando o gelo não quebra. */
public class EternalIce extends Group {

	private final Char ch;
	private final CharSprite target;
	private final NinePatch block;
	private final Image crack;
	private float grow = 0, cracked = 0;

	private EternalIce(Char ch) {
		this.ch = ch;
		target = ch.sprite;
		add(block = new NinePatch(Asset.getAssetFilePath(GeneralAsset.JAMES_ICE_BLOCK), 6, 6, 6, 6));
		add(crack = new Image(Asset.getAssetFilePath(GeneralAsset.JAMES_ICE_CRACK)));
		place();
	}

	public static void show(Char ch) {
		if (ch.sprite == null || ch.sprite.parent == null || of(ch) != null) return;
		ch.sprite.parent.addToFront(new EternalIce(ch));
	}

	/** o bloco que está em volta de quem está congelado, ou null */
	public static EternalIce of(Char ch) {
		if (ch.sprite == null || ch.sprite.parent == null) return null;
		for (Gizmo g : ch.sprite.parent.snapshot()) {
			if (g instanceof EternalIce && g.alive && ((EternalIce) g).target == ch.sprite) return (EternalIce) g;
		}
		return null;
	}

	/** o golpe que não quebrou o gelo: o bloco treme, racha e se fecha */
	public static void hold(Char ch) {
		EternalIce ice = of(ch);
		if (ice != null) ice.cracked = 0.7f;
	}

	private void place() {
		float w = Math.round(target.width()) + 4, full = Math.round(target.height()) + 4;
		float h = Math.max(12, Math.round(full * Math.min(1f, grow)));
		block.size(w, h);
		//o golpe sacode o bloco um pixel para cada lado
		float shake = cracked > 0.5f ? (((int) (cracked * 30)) % 2 == 0 ? 1 : -1) : 0;
		block.x = Math.round(target.x) - 2 + shake;
		block.y = Math.round(target.y + target.height()) + 2 - h;
		crack.visible = cracked > 0 && target.visible;
		crack.x = block.x + Math.round((w - crack.width) / 2);
		crack.y = block.y + Math.round((h - crack.height) / 2);
		crack.alpha(Math.min(1f, cracked / 0.35f));
		block.visible = target.visible;
	}

	@Override
	public void update() {
		super.update();
		grow += Game.elapsed / 0.3f;
		if (cracked > 0) cracked -= Game.elapsed;
		if (ch.buff(Frost.class) == null || target.parent == null) {
			if (target.visible && target.parent != null) Fx.iceShatter(ch.pos);
			killAndErase();
			return;
		}
		place();
	}
}
