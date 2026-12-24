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
		return cl.isNew() && cl != HeroClass.CLERIC || HeroArt.is(cl);
	}

	public static TextureFilm film(HeroClass cl, int tier){
		return film(cl.spritesheet(), tier);
	}

	/** quadros de uma folha qualquer (a cópia do Invocador usa a folha com olhos vermelhos) */
	public static TextureFilm film(String sheet, int tier){
		TextureFilm rows = new TextureFilm(sheet, 512, FRAME_H);
		return new TextureFilm(rows, tier, FRAME_W, FRAME_H);
	}

	/** retrato: o primeiro quadro parado */
	public static Image avatar(HeroClass cl, int tier){
		Image avatar = new Image(cl.spritesheet());
		int top = tier * FRAME_H;
		avatar.frame(avatar.texture.uvRect(0, top, FRAME_W, top + FRAME_H));
		return avatar;
	}
}
