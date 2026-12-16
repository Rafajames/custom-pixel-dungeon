package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;

/**
 * Força do herói nas armas da classe (equilíbrio 16/12): a arma inicial cresce junto com a força,
 * batendo como a arma de tier mais alto que aquela força aguentaria (10 -> tier 1, 12 -> 2,
 * 14 -> 3, 16 -> 4, 18 ou mais -> 5). Acima disso a força sobrando soma dano como no Shattered.
 */
public class Strength {

	/** tier que a força do herói aguenta, nunca abaixo do tier próprio da arma */
	public static int tier(int base) {
		Hero hero = Dungeon.hero;
		if (hero == null) return base;
		return Math.max(base, Math.min(5, (hero.STR() - 8) / 2));
	}

	/** força que leva a arma de tier base ao próximo tier */
	public static int next(int tier) {
		return 8 + 2 * (tier + 1);
	}
}
