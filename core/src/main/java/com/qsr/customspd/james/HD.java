package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.HeroClass;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

/**
 * Personagens novos (tools/make_sprites.py): mesmo tamanho de pixel dos originais, mas com
 * quadro de 16x15 (em vez de 12x15) para caber chapéu, capa e arma.
 */
public class HD {

	/** tamanho no mundo; a folha tem dots() pontos para cada um destes */
	public static final float WIDTH = 16, HEIGHT = 15;

	/** 2 nos heróis detalhados (quadro de 32x30), 1 nos outros */
	public static int dots(){
		return HeroArt.fine() ? 2 : 1;
	}

	public static boolean is(HeroClass cl){
		return cl.isNew() && cl != HeroClass.CLERIC || HeroArt.is(cl);
	}

	public static TextureFilm film(HeroClass cl, int tier){
		return film(cl.spritesheet(), tier);
	}

	/** quadros de uma folha qualquer (a cópia do Invocador usa a folha com olhos vermelhos) */
	public static TextureFilm film(String sheet, int tier){
		TextureFilm rows = new TextureFilm(sheet, 512 * dots(), 15 * dots());
		return new TextureFilm(rows, tier, 16 * dots(), 15 * dots());
	}

	/** retrato: o primeiro quadro parado */
	public static Image avatar(HeroClass cl, int tier){
		Image avatar = new Image(cl.spritesheet());
		int top = tier * 15 * dots();
		avatar.frame(avatar.texture.uvRect(0, top, 16 * dots(), top + 15 * dots()));
		avatar.scale.set(1f / dots());
		return avatar;
	}
}
