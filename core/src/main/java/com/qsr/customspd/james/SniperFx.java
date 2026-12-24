package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.sprites.MissileSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

import java.nio.ByteOrder;

/**
 * Flecha de energia do especial da Atiradora (James, 23/12). Acompanha a flecha comum, que voa escondida:
 * o acerto, o dano e o tempo do tiro continuam sendo os dela.
 */
public class SniperFx extends Image {

	/** velocidade do especial, em pixels por segundo (a flecha comum voa a 360): dá tempo de ver o desenho */
	public static final float SPEED = 260f;

	private final SniperArt art;
	private final Pixmap map;
	private final MissileSprite arrow;
	private final PointF from;
	private final float len;
	private float tip = 0, time = 0;
	private boolean landed = false, freed = false;

	/** `from` e `to` são os centros do caminho */
	public SniperFx(MissileSprite arrow, PointF from, PointF to) {
		super();
		this.arrow = arrow;
		this.from = from;
		len = PointF.distance(from, to);
		int m = SniperArt.MARGIN;
		int x0 = (int) Math.floor(Math.min(from.x, to.x)) - m, y0 = (int) Math.floor(Math.min(from.y, to.y)) - m;
		int w = (int) Math.ceil(Math.max(from.x, to.x)) + m - x0, h = (int) Math.ceil(Math.max(from.y, to.y)) + m - y0;
		art = new SniperArt(w, h, from.x - x0, from.y - y0, to.x - x0, to.y - y0);
		map = new Pixmap(w, h, Pixmap.Format.RGBA8888);
		texture(new SmartTexture(map));
		x = x0;
		y = y0;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (!landed) {
			tip = PointF.distance(from, arrow.center());
			if (!arrow.alive || tip >= len - 0.5f) {
				landed = true;
				tip = len;
				art.burst();
			}
		} else tip += SPEED * Game.elapsed; //a cauda termina de entrar no alvo
		art.paint(tip, time, Game.elapsed);
		map.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(art.px);
		texture.bitmap(map);
		if (landed && art.done(tip)) {
			killAndErase();
			destroy();
		}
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
