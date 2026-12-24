package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.messages.Tr;

/**
 * Os números que deixam os personagens parelhos (James, 24/12: "o mais equilibrado possível"). Medidos na vitrine
 * "equilibrio" (testes/Duelo). O Clérigo é igual ao do Shattered e serve de régua: nada aqui mexe nele.
 */
public class ClassEdge {

	/** poderes do Lutador batem metade do soco (o soco comum fica inteiro) */
	public static final float FIGHTER_POWER = 0.5f;
	/** Aura de Batalha: +25% nos golpes */
	public static final float AURA = 1.25f;
	/** tiros de poder do Besteiro e a torre batem 55% do virote comum */
	public static final float BOLT_POWER = 0.55f;
	/** aliados que o Necromante mantém ao mesmo tempo: esqueletos, Cavaleiro, cópia e companheiro do Sino juntos */
	public static final int NECRO_ALLIES = 3;

	/** a Cópia do Pacto bate 80% do herói (James, 24/12), com a arma dele ou com a que ela achou */
	public static final float COPY = 0.8f;

	/** bônus de dano por nível das classes que ficavam para trás; as outras não têm */
	private static int percentPerLevel(HeroClass cls) {
		switch (cls) {
			case MAGE: case ROGUE: return 3;
			case WARRIOR: return 2;
			case HUNTRESS: return 1;
			default: return 0;
		}
	}

	/** dano de um golpe, flecha ou varinha com o bônus da classe */
	public static int damage(Hero hero, int dmg) {
		if (hero == null || hero.heroClass == null) return dmg;
		int percent = percentPerLevel(hero.heroClass) * hero.lvl;
		return percent == 0 ? dmg : Math.round(dmg * (100 + percent) / 100f);
	}

	/** varinhas: só o Mago leva o bônus nelas */
	public static int wand(Hero hero, int dmg) {
		return hero != null && hero.heroClass == HeroClass.MAGE ? damage(hero, dmg) : dmg;
	}

	/** base do dano dos poderes que usam o soco: só o Lutador bate menos neles do que no soco comum */
	static int strike(Hero hero) {
		return power(hero, Fists.punch(hero));
	}

	static int power(Hero hero, int punch) {
		return hero.heroClass == HeroClass.FIGHTER ? Math.max(1, Math.round(punch * FIGHTER_POWER)) : punch;
	}

	/** linha para a descrição da classe; vazia em quem não tem bônus */
	public static String about(HeroClass cls) {
		int percent = percentPerLevel(cls);
		if (percent == 0) return "";
		String each = "\n\n" + Tr.t("Each level adds _+") + percent + "%_";
		return each + (cls == HeroClass.MAGE ? Tr.t(" damage to blows and wands.") : Tr.t(" damage to every attack."));
	}
}
