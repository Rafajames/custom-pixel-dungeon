package com.qsr.customspd.james;

import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.rings.RingOfForce;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.messages.Tr;

/**
 * Os números que deixam os personagens parelhos (James, 24/12: "o mais equilibrado possível"). Medidos na vitrine
 * "equilibrio" (testes/Duelo). O Clérigo é igual ao do Shattered e serve de régua: nada aqui mexe nele.
 */
public class ClassEdge {

	/** poderes do Lutador batem metade do soco (o soco comum fica inteiro) */
	public static final float FIGHTER_POWER = 0.5f;
	/** golpe e varinha do Invocador: quem luta por ele são os aliados (James, 24/12) */
	public static final float SUMMONER_BLOW = 0.75f;
	/** Invocador: cada golpe devolve metade da energia dos poderes (James, 26/12: invocações demais) */
	public static final float SUMMONER_HIT_ENERGY = 0.5f;
	/** aliados invocados (esqueleto, Cavaleiro, companheiro do Sino): metade da vida de antes */
	public static final float SERVANT_HP = 0.5f;
	/** Invocar Aliado e Erguer Mortos custam 1,5 vez mais */
	public static final float SUMMON_COST = 1.5f;
	/** Cavaleiro de Osso: 30% do que batia */
	public static final float KNIGHT = 0.3f;

	/** quanto vale o soco de cada um: no Lutador é o golpe comum e os poderes; nos outros, só os poderes */
	public static float punch(Hero hero) {
		return hero.heroClass == null ? 1f : punch(hero.heroClass);
	}

	public static float punch(HeroClass cls) {
		switch (cls) {
			case FIGHTER: return 0.62f;
			case SPECTRAL: return 0.45f;
			case SUMMONER: return 0.55f;
			default: return 1f;
		}
	}
	/** Aura de Batalha: +25% nos golpes */
	public static final float AURA = 1.25f;
	/** tiros de poder do Besteiro e a torre batem 35% do virote comum */
	public static final float BOLT_POWER = 0.35f;
	/** aliados que o Necromante mantém ao mesmo tempo: esqueletos, Cavaleiro, cópia e companheiro do Sino juntos */
	public static final int NECRO_ALLIES = 3;

	/** a Cópia do Pacto bate 80% do herói (James, 24/12), com a arma dele ou com a que ela achou */
	public static final float COPY = 0.8f;

	/** bônus de dano por nível das classes que ficavam para trás; as outras não têm */
	private static int percentPerLevel(HeroClass cls) {
		switch (cls) {
			case MAGE: case ROGUE: case DUELIST: return 3;
			case WARRIOR: return 2;
			default: return 0;
		}
	}

	/** dano de um golpe, flecha ou varinha com o bônus da classe */
	public static int damage(Hero hero, int dmg) {
		if (hero == null || hero.heroClass == null) return dmg;
		if (hero.heroClass == HeroClass.SUMMONER) return Math.round(dmg * SUMMONER_BLOW);
		//Duelista: só no golpe comum. Com o bônus também na habilidade da arma ela batia o dobro dos outros (docs/notas/equilibrio.md)
		if (hero.heroClass == HeroClass.DUELIST && hero.belongings.abilityWeapon != null) return dmg;
		int percent = percentPerLevel(hero.heroClass) * hero.lvl;
		return percent == 0 ? dmg : Math.round(dmg * (100 + percent) / 100f);
	}

	/** varinhas: só o Mago leva o bônus nelas, e o Invocador o corte */
	public static int wand(Hero hero, int dmg) {
		return hero != null && (hero.heroClass == HeroClass.MAGE || hero.heroClass == HeroClass.SUMMONER) ? damage(hero, dmg) : dmg;
	}

	/** base do dano dos poderes que usam o soco: só o Lutador bate menos neles do que no soco comum */
	static int strike(Hero hero) {
		return power(hero, Fists.punch(hero));
	}

	/**
	 * Quanto do golpe da arma vale a habilidade da coroa (James, 27/12): acerta a média com o que elas batiam quando usavam
	 * o soco, com a arma que o robô costuma ter (vitrine "coroa"). O Lutador já bate com o soco e as luvas dele.
	 */
	static float crown(HeroClass cls) {
		switch (cls) {
			case ARCHER: return 1.35f;
			case SPECTRAL: return 0.6f;
			case SUMMONER: return 1.1f;
			default: return 1f;
		}
	}

	/** base do dano da coroa: um golpe da arma equipada; no Besteiro, um virote da besta; no Alquimista, um frasco ácido */
	public static int crownBlow(Hero hero) {
		KindOfWeapon weapon = hero.belongings.weapon();
		if (hero.heroClass == HeroClass.FIGHTER && (weapon == null || Fists.isGlove(weapon))) return Fists.punch(hero);
		Alembic alembic = hero.heroClass == HeroClass.ALCHEMIST ? Alchemist.alembic(hero) : null;
		if (alembic != null) return Math.max(1, Tonic.damage(hero, alembic.acidRoll(hero)));
		if (hero.heroClass == HeroClass.ARCHER) {
			SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
			if (bow != null) weapon = bow;
		}
		int dmg = weapon == null ? RingOfForce.damageRoll(hero) : weapon.damageRoll(hero);
		if (weapon != null) {
			if (!(weapon instanceof SpiritBow)) dmg += RingOfForce.armedDamageBonus(hero, weapon);
			dmg = Rarity.applyGear(weapon, dmg);
		}
		return Math.max(1, Math.round(damage(hero, dmg) * crown(hero.heroClass)));
	}

	static int power(Hero hero, int punch) {
		return hero.heroClass == HeroClass.FIGHTER ? Math.max(1, Math.round(punch * FIGHTER_POWER)) : punch;
	}

	/**
	 * Quanto do dano o herói recebe, em % (James, 24/12): quem luta com invocação ou de longe aguenta menos, quem luta
	 * de perto aguenta mais. Lutador e Espectral ficam em 100 porque já são os que mais batem de perto.
	 */
	public static int takenPercent(HeroClass cls) {
		switch (cls) {
			case SUMMONER: return 150;
			case MAGE: case HUNTRESS: case DRUID: case ALCHEMIST: return 120;
			case ARCHER: return 110; //01/01/2027: os inimigos novos pesaram mais nele (docs/notas/shattered-4.md)
			case DUELIST: case ROGUE: return 90;
			case WARRIOR: return 80;
			default: return 100;
		}
	}

	/** dano que o herói recebe; Mago de Batalha e Metamorfa em forma de animal lutam de perto e não levam o aumento */
	public static int taken(Hero hero, int dmg) {
		if (hero.heroClass == null || dmg <= 0) return dmg;
		if (hero.subClass == HeroSubClass.BATTLEMAGE || MetaForm.current(hero) >= 0) return dmg;
		return Math.max(1, Math.round(dmg * takenPercent(hero.heroClass) / 100f));
	}

	/** um golpe só tira do herói no máximo esta parte da vida máxima (James, 27/12) */
	public static final int BLOW_CAP = 80;

	/** dano de um golpe já com o teto; vale só para o herói, e com 80% da vida ou menos ele continua podendo morrer */
	public static int blow(Char target, int dmg) {
		return target instanceof Hero ? Math.min(dmg, Math.max(1, target.HT * BLOW_CAP / 100)) : dmg;
	}

	/** linha do dano recebido na descrição da classe */
	public static String aboutTaken(HeroClass cls) {
		int percent = takenPercent(cls) - 100;
		if (percent == 0) return "";
		return "\n\n" + (percent > 0 ? Tr.t("Fights from a distance: takes _+") + percent + Tr.t("%_ damage.")
				: Tr.t("Fights up close: takes _") + percent + Tr.t("%_ damage."));
	}

	/** linha para a descrição da classe; vazia em quem não tem bônus */
	public static String about(HeroClass cls) {
		int percent = percentPerLevel(cls);
		if (percent == 0) return "";
		String each = "\n\n" + Tr.t("Each level adds _+") + percent + "%_";
		if (cls == HeroClass.DUELIST) return each + Tr.t(" damage to normal attacks. Weapon abilities stay the same.");
		return each + (cls == HeroClass.MAGE ? Tr.t(" damage to blows and wands.") : Tr.t(" damage to every attack."));
	}
}
