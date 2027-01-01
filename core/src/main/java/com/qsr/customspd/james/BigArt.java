package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

/**
 * TESTE (James, 29/12 e 1/1): Lutador em meio-termo, com o dobro do detalhe de hoje. Desligado no jogo; só a vitrine liga.
 * 30 poses (as do Gemini com as pernas refeitas e as que faltavam) em quadros de 40x40, dois pontos do desenho para cada ponto do
 * jogo, um bloco para cada armadura (Hero.tier). Folha: tools/visualizador/grande/meio.py, completa.py e armaduras.py.
 * Os golpes são os mesmos de tools/visualizador/grande/grande.js: ao mudar um, mudar o outro.
 */
public class BigArt extends Image {

	public static boolean ON = false;
	/** tamanho na tela: 1 é a altura de hoje */
	public static float size = 1f;

	private static final int W = 40, H = 40, FLOOR = 37;
	/** coluna do quadril em cada pose: fica sempre no meio da casa */
	private static final int[] HIP = {20, 20, 20, 21, 20, 21, 20, 20, 20, 21, 19, 19, 19, 18, 19, 20, 21, 20, 20, 21, 20, 21, 20, 20, 20, 20, 20, 20, 20, 20};
	private static final float DOTS = 2f;

	/** preparar, contato, voltar, avanço: cinco golpes de cada luta */
	private static final int[][] BRAWL = {{4, 7, 0, 5}, {6, 8, 4, 5}, {3, 12, 0, 7}, {6, 9, 4, 5}, {11, 10, 0, 6}};
	private static final int[][] BOXING = {{5, 7, 5, 5}, {5, 11, 5, 5}, {6, 9, 5, 5}, {5, 8, 5, 5}, {11, 10, 0, 6}};
	private static final int[][] MARTIAL = {{4, 16, 0, 4}, {13, 14, 13, 2}, {3, 12, 13, 7}, {5, 11, 0, 5}, {13, 15, 13, 3}};

	private static BigArt one;

	public static boolean is(Hero hero) {
		return ON && hero != null && hero.heroClass == HeroClass.FIGHTER;
	}

	private BigArt() {
		super();
		SmartTexture t = new SmartTexture(new Pixmap(Gdx.files.internal("sprites/chars/james_mid_fighter.png")));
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
		get().show(body, m[phase], go * stepX, go * stepY);
	}

	private static final int[] IDLE = {0, 0, 0, 23, 24, 24, 24, 23}, RUN = {17, 18, 19, 20};

	/** os outros movimentos, no lugar dos de hoje */
	public enum Move { IDLE, RUN, DIE, OPERATE, READ, FLY }

	private static Move last;
	private static float since;

	public static void body(HeroSprite body, Move move) {
		float now = Game.timeTotal;
		if (move != last) {
			last = move;
			since = now;
		}
		float t = now - since;
		int pose;
		float up = 0;
		switch (move) {
			case RUN: pose = RUN[(int) (t * 10) % RUN.length]; break;
			case DIE:
				//leva o golpe e vira a caveirinha, que cai e quica uma vez, como no jogo
				pose = t < 0.15f ? 21 : t < 0.4f ? 28 : 29;
				up = t < 0.15f ? 0 : t < 0.35f ? 14 * (1 - (t - 0.15f) * (t - 0.15f) * 25) : t < 0.5f ? 3 : 0;
				break;
			case OPERATE: pose = t % 0.25f < 0.125f ? 1 : 27; break;
			case READ: pose = t < 0.12f ? 25 : 26; break;
			case FLY: pose = 0; break;
			default: pose = IDLE[(int) (now * 8) % IDLE.length];
		}
		get().show(body, pose, 0, -up);
	}

	private void show(HeroSprite body, int pose, float ox, float oy) {
		int left = pose % 6 * W, top = (pose / 6 + 5 * ((Hero) body.ch).tier()) * H;
		frame(texture.uvRect(left, top, left + W, top + H));
		flipHorizontal = body.flipHorizontal;
		updateFrame();
		float s = size / DOTS;
		scale.set(s);
		x = body.x + 8 - (flipHorizontal ? W - HIP[pose] + ox : HIP[pose] - ox) * s;
		y = body.y + 15 + (oy - FLOOR) * s;
		camera = body.camera();
		parent = body.parent;
		rm = body.rm; gm = body.gm; bm = body.bm; am = body.am;
		ra = body.ra; ga = body.ga; ba = body.ba; aa = body.aa;
		updateMatrix();
		draw();
		parent = null;
	}
}
