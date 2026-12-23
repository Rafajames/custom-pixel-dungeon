package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.HeroClass;

/**
 * PRÉVIA (James 23/12): Mago redesenhado, ainda sem aprovação. Desligado no jogo normal (mode 0): só a vitrine
 * "mago" liga. 1 = versão A (quadro 16x15); 2 = versão B (32x30, mostrada na metade da escala).
 * Folhas: /mnt/project-files/mago/gerar_mago_a.py e gerar_mago_b.py. 32 quadros por armadura:
 * parado 0-3, anda 4-11, morre 12-16, ataca 17-22, mexe 23-26, no ar 27-28, lê 29-31.
 */
public class MageArt {

	public static int mode = 0;

	public static final int[] IDLE = {0, 0, 1, 1, 0, 0, 2, 2, 0, 0, 1, 1, 0, 3, 2, 2};
	public static final int[] RUN = {4, 5, 6, 7, 8, 9, 10, 11};
	public static final int[] DIE = {12, 13, 14, 15, 16, 15};
	public static final int[] ATTACK = {17, 18, 19, 20, 21, 22, 0};
	public static final int[] OPERATE = {23, 24, 25, 26};
	public static final int[] FLY = {27, 28};
	public static final int[] READ = {29, 30, 31, 31, 31, 31, 31, 31, 30, 29};
	public static final int CAST_UP = 19, CAST_OUT = 20;

	public static boolean is(HeroClass cl) {
		return mode != 0 && cl == HeroClass.MAGE;
	}

	/** pixels do desenho para cada pixel do jogo */
	public static int scale(HeroClass cl) {
		return is(cl) && mode == 2 ? 2 : 1;
	}

	public static String sheet() {
		return mode == 2 ? "sprites/chars/james_mage_b.png" : "sprites/chars/james_mage_a.png";
	}
}
