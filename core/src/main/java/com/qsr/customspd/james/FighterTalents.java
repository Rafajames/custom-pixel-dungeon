package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Daze;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Vulnerable;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * Talentos próprios do Lutador (15/12): mexem com o soco, a Faixa do Campeão, o Contra-Ataque
 * e os empurrões, em vez dos efeitos genéricos de ClassTalents.
 */
public class FighterTalents {

	private static int pts(Hero hero, Talent t) {
		return hero == null ? 0 : hero.pointsInTalent(t);
	}

	//Sequência: socos seguidos no mesmo inimigo
	private static int streakTarget = -1, streak = 0;

	/** golpe comum do herói; devolve o dano já com os bônus do Lutador */
	public static int onHit(Hero hero, Char enemy, int damage) {
		if (hero.heroClass != HeroClass.FIGHTER) return damage;

		float share = Fists.share(hero);

		//Sequência: +6% por soco seguido no mesmo inimigo (até 3 ou 5 socos)
		int seq = pts(hero, Talent.FT_COMBO);
		if (enemy.id() == streakTarget) streak++;
		else { streakTarget = enemy.id(); streak = 0; }
		if (seq > 0) damage += Math.round(damage * 0.06f * Math.min((int) (streak * share), seq == 1 ? 3 : 5));

		//Gancho: mais dano em quem está atordoado ou paralisado
		int hook = pts(hero, Talent.SC_PUGILIST_2);
		if (hook > 0 && (enemy.buff(Paralysis.class) != null || enemy.buff(Daze.class) != null)) {
			damage += Math.round(damage * 0.25f * hook);
		}

		//Pugilista: 15% de chance de atordoar por 1 turno
		if (hero.subClass == HeroSubClass.PUGILIST && Random.Float(100) < 15 * share && !Char.hasProp(enemy, Char.Property.BOSS)) {
			Buff.prolong(enemy, Paralysis.class, 1f);
		}

		//Jab duplo: chance de um segundo soco com metade do dano
		int jab = pts(hero, Talent.SC_PUGILIST_1);
		if (jab > 0 && Random.Float(100) < 10 * jab * share && enemy.isAlive()) {
			Fx.burst(enemy.pos, 0xFFFFFF, 6);
			enemy.damage(Math.max(1, damage / 2), hero);
		}

		//Nocaute: quem fica com pouca vida cai (menos chefes)
		int ko = pts(hero, Talent.SC_PUGILIST_3);
		if (ko > 0 && enemy.isAlive() && !Char.hasProp(enemy, Char.Property.BOSS)
				&& !Char.hasProp(enemy, Char.Property.MINIBOSS)
				&& enemy.HP - damage > 0 && enemy.HP - damage <= enemy.HT * (0.05f + 0.05f * ko)) {
			enemy.sprite.showStatus(0xFFDD44, Tr.t("Knockout!"));
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
			damage = enemy.HP;
		}
		return damage;
	}

	/** herói atingido de perto: Desvio do Mestre Marcial */
	public static int onDefend(Hero hero, Char enemy, int damage) {
		if (hero.heroClass != HeroClass.FIGHTER || damage <= 0 || enemy == null) return damage;
		int dodge = pts(hero, Talent.SC_MARTIAL_2);
		if (dodge > 0 && Dungeon.level.adjacent(hero.pos, enemy.pos) && Random.Int(100) < 5 * dodge) {
			hero.sprite.showStatus(0x99CCFF, Tr.t("Dodged"));
			Buff.prolong(enemy, Daze.class, 2f);
			return 0;
		}
		return damage;
	}

	/** Faixa Apertada: quanto a mais a Faixa do Campeão enche por golpe */
	public static float beltMult(Hero hero) {
		return 1f + 0.5f * pts(hero, Talent.FT_GUARD);
	}

	/** Guarda Firme: turnos a mais do Contra-Ataque */
	public static float counterTurns(Hero hero) {
		return 6f + 3f * pts(hero, Talent.FT_COUNTER);
	}

	/** Guarda Firme: multiplicador do dano devolvido */
	public static float counterMult(Hero hero) {
		return 2f + 0.5f * pts(hero, Talent.FT_COUNTER);
	}

	/** Quebra-Guarda: inimigo empurrado ou arremessado pelos poderes fica vulnerável */
	public static void onPush(Char ch) {
		Hero hero = Dungeon.hero;
		int pts = pts(hero, Talent.SC_MARTIAL_3);
		if (pts > 0 && hero.heroClass == HeroClass.FIGHTER && ch.isAlive()) {
			Buff.prolong(ch, Vulnerable.class, 3f * pts);
		}
	}
}
