package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

/**
 * TESTE (James, 29/12): Lutador com desenho detalhado, da folha que ele trouxe do Gemini. Desligado no jogo; só a vitrine liga.
 * 24 poses em quadros de 112x104, seis pontos do desenho para cada ponto do jogo. Folha: tools/visualizador/grande/recorta.py.
 * Os golpes são os mesmos de tools/visualizador/grande/grande.js: ao mudar um, mudar o outro.
 */
public class BigArt extends Image {

	public static boolean ON = false;
	/** tamanho na tela: 1 é a altura de hoje */
	public static float size = 1f;

	private static final int W = 112, H = 104, FLOOR = 101, WAIST = 58;
	private static final float DOTS = 6f;

	/** preparar, contato, voltar, avanço: cinco golpes de cada luta */
	private static final int[][] BRAWL = {{4, 7, 0, 14}, {6, 8, 4, 16}, {3, 12, 0, 22}, {6, 9, 4, 14}, {11, 10, 0, 18}};
	private static final int[][] BOXING = {{5, 7, 5, 14}, {5, 11, 5, 14}, {6, 9, 5, 14}, {5, 8, 5, 16}, {11, 10, 0, 18}};
	private static final int[][] MARTIAL = {{4, 17, 0, 12}, {13, 14, 13, 6}, {3, 12, 13, 22}, {13, 15, 13, 8}, {13, 16, 17, 14}};

	private static BigArt one;

	public static boolean is(Hero hero) {
		return ON && hero != null && hero.heroClass == HeroClass.FIGHTER;
	}

	private BigArt() {
		super();
		SmartTexture t = new SmartTexture(new Pixmap(Gdx.files.internal("sprites/chars/james_big_fighter.png")));
		//a câmera quase nunca dá um número inteiro de pontos da tela por ponto do desenho
		t.filter(Texture.LINEAR, Texture.LINEAR);
		texture(t);
	}

	private static BigArt get() {
		if (one == null) one = new BigArt();
		return one;
	}

	/** golpe: `part` de 0 a 4; `phase` 0 prepara, 1 contato, 2 volta */
	static void strike(HeroSprite body, Hero hero, int part, int phase, float stepX, float stepY) {
		int[] m = (hero.subClass == HeroSubClass.PUGILIST ? BOXING : hero.subClass == HeroSubClass.MARTIAL ? MARTIAL : BRAWL)[part];
		float go = phase == 0 ? 0 : phase == 1 ? m[3] : m[3] / 2f;
		get().show(body, m[phase], go * stepX, go * stepY - (m[phase] == 16 ? 6 : 0), false);
	}

	/** parado, andando, ajoelhado ou caído, conforme o movimento de hoje */
	public static void body(HeroSprite body, boolean running, boolean dying, boolean busy) {
		float t = Game.timeTotal;
		if (dying) get().show(body, 22, 0, 0, false);
		else if (busy) get().show(body, 21, 0, 0, false);
		else if (running) {
			int i = (int) (t * 9) % 4;
			get().show(body, i < 2 ? 18 : i == 2 ? 13 : 3, 0, i == 1 ? -3 : 0, false);
		} else get().show(body, 0, 0, 0, t % 0.9f > 0.45f);
	}

	private void show(HeroSprite body, int pose, float ox, float oy, boolean breath) {
		if (breath) {
			//o peito desce um ponto
			part(body, pose, WAIST, H - WAIST, ox, oy);
			part(body, pose, 0, WAIST, ox, oy + 1);
		} else part(body, pose, 0, H, ox, oy);
	}

	private void part(HeroSprite body, int pose, int top, int h, float ox, float oy) {
		int left = pose % 6 * W, y0 = pose / 6 * H + top;
		frame(texture.uvRect(left, y0, left + W, y0 + h));
		flipHorizontal = body.flipHorizontal;
		updateFrame();
		float s = size / DOTS;
		scale.set(s);
		x = body.x + 8 + ((flipHorizontal ? -ox : ox) - W / 2f) * s;
		y = body.y + 15 + (top - FLOOR + oy) * s;
		camera = body.camera();
		parent = body.parent;
		rm = body.rm; gm = body.gm; bm = body.bm; am = body.am;
		ra = body.ra; ga = body.ga; ba = body.ba; aa = body.aa;
		updateMatrix();
		draw();
		parent = null;
	}
}
