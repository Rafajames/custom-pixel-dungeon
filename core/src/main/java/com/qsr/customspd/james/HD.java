package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.HeroClass;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.RectF;

/**
 * Personagens com desenho em resolução maior (tools/make_sprites.py): cada quadro tem
 * 66x48 pixels na folha, mas ocupa 22x16 no mundo do jogo.
 */
public class HD {

	public static final int FRAME_W = 66, FRAME_H = 48;
	public static final float WIDTH = 22, HEIGHT = 16;

	public static boolean is(HeroClass cl){
		return cl.isNew() && cl != HeroClass.CLERIC;
	}

	public static TextureFilm film(HeroClass cl, int tier){
		Object sheet = cl.spritesheet();
		TextureFilm rows = new TextureFilm(sheet, 2048, FRAME_H);
		return new TextureFilm(rows, tier, FRAME_W, FRAME_H);
	}

	/** retrato do mesmo tamanho dos originais (12x15), recortado do meio do quadro */
	public static Image avatar(HeroClass cl, int tier){
		Image avatar = new Image(cl.spritesheet()){
			@Override
			public void frame(RectF frame) {
				super.frame(frame);
				width = 12;
				height = 15;
				updateVertices();
			}
		};
		int top = tier * FRAME_H;
		avatar.frame(avatar.texture.uvRect(15, top + 3, 51, top + FRAME_H));
		return avatar;
	}
}
