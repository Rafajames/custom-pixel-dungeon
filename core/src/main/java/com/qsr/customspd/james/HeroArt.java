package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.HeroClass;

/**
 * Heróis redesenhados no estilo do Mago que o James escolheu (23/12): quadro 16x15, 32 quadros por armadura,
 * roupa e arma da arte grande. Publicado em 23/12, sem armas na mão. ON = false volta aos desenhos antigos.
 * Folhas james_hero_*.png: geradores em /mnt/project-files/herois/ e /mnt/project-files/mago/.
 * Mãos fechadas junto do corpo (1/1/2027): /mnt/project-files/maos-herois/maos.py, parado, andando e mão de trás no ataque.
 * Quadros: parado 0-3, anda 4-11, morre 12-16, ataca 17-22, mexe 23-26, no ar 27-28, lê 29-31.
 */
public class HeroArt {

	public static boolean ON = true;

	public static final int[] IDLE = {0, 0, 1, 1, 0, 0, 2, 2, 0, 0, 1, 1, 0, 3, 2, 2};
	public static final int[] RUN = {4, 5, 6, 7, 8, 9, 10, 11};
	public static final int[] DIE = {12, 13, 14, 15, 16, 15};
	public static final int[] ATTACK = {17, 18, 19, 20, 21, 22, 0};
	public static final int[] OPERATE = {23, 24, 25, 26};
	public static final int[] FLY = {27, 28};
	public static final int[] READ = {29, 30, 31, 31, 31, 31, 31, 31, 30, 29};
	public static final int CAST_UP = 19, CAST_OUT = 20;

	/** o desenho do Clérigo fica igual ao do Shattered (os golpes por arma ele tem: Strike) */
	public static boolean is(HeroClass cl) {
		return ON && cl != HeroClass.CLERIC;
	}

	/** form: nome da forma da Druida Elemental, ou null */
	public static String sheet(HeroClass cl, String form) {
		return "sprites/chars/james_hero_" + cl.name().toLowerCase(java.util.Locale.ENGLISH) + (form == null ? "" : "_" + form) + ".png";
	}
}
