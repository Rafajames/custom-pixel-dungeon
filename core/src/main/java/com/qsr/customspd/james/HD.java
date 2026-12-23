package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.HeroClass;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

/**
 * Personagens novos (tools/make_sprites.py): mesmo tamanho de pixel dos originais, mas com
 * quadro de 16x15 (em vez de 12x15) para caber chapéu, capa e arma.
 */
public class HD {

	public static final int FRAME_W = 16, FRAME_H = 15;
	public static final float WIDTH = 16, HEIGHT = 15;

	public static boolean is(HeroClass cl){
		return cl.isNew() && cl != HeroClass.CLERIC || MageArt.is(cl);
	}

	public static TextureFilm film(HeroClass cl, int tier){
		Object sheet = cl.spritesheet();
		TextureFilm rows = new TextureFilm(sheet, 512 * MageArt.scale(cl), FRAME_H * MageArt.scale(cl));
		return new TextureFilm(rows, tier, FRAME_W * MageArt.scale(cl), FRAME_H * MageArt.scale(cl));
	}

	/** retrato: o primeiro quadro parado */
	public static Image avatar(HeroClass cl, int tier){
		//o desenho em dobro ocupa o mesmo espaço que os outros
		Image avatar = new Image(cl.spritesheet()) {
			@Override
			public void frame(com.watabou.utils.RectF frame) {
				super.frame(frame);
				width = WIDTH;
				height = HEIGHT;
				updateVertices();
			}
		};
		int k = MageArt.scale(cl), top = tier * FRAME_H * k;
		avatar.frame(avatar.texture.uvRect(0, top, FRAME_W * k, top + FRAME_H * k));
		return avatar;
	}
}
