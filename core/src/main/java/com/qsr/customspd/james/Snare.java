package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.ui.BuffIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import kotlin.Pair;

/**
 * Quem luta de longe prende o inimigo que encosta (James, 24/12): veneno na arma da Caçadora, vinhas da Druida, escudo do
 * Mago que passa para o inimigo e armadilha do Besteiro (BearTrap). Vale no mínimo TURNS turnos, também nos chefes.
 */
public final class Snare {

	public static final int POISON = 0, VINES = 1, SHIELD = 2, TRAP = 3;

	/** turnos presos; FULL = escudo do Mago ainda inteiro */
	public static final int TURNS = 3, FULL = 5;
	/** chance por golpe da Caçadora e da Druida, em % */
	public static final int CHANCE = 25;
	/** depois de solto, o inimigo fica estes turnos sem poder ser preso de novo */
	public static final int REST = 5;

	/** só para os testes: 0 a 99 fixa o sorteio, -1 = normal */
	public static int forced = -1;

	private Snare() {}

	public static boolean can(Char ch) {
		return ch != null && ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && ch.buff(Held.class) == null
				&& ch.buff(Loose.class) == null && !ch.isImmune(Paralysis.class);
	}

	public static boolean hold(Char ch, int kind, int turns) {
		if (!can(ch)) return false;
		Held h = new Held();
		h.kind = kind;
		return h.start(ch, turns);
	}

	/** golpe do herói que acertou e não matou */
	public static void onBlow(Hero hero, Char enemy) {
		if (!enemy.isAlive()) return;
		KindOfWeapon wep = hero.belongings.attackingWeapon();
		if (wep instanceof MissileWeapon) return;
		if (hero.heroClass == HeroClass.HUNTRESS && wep instanceof Weapon) {
			SnareFx.drops(enemy);
			if (lucky()) hold(enemy, POISON, TURNS);
		} else if (hero.heroClass == HeroClass.DRUID && MetaForm.current(hero) < 0 && ElementalForm.current(hero) < 0) {
			if (lucky()) hold(enemy, VINES, TURNS);
		}
	}

	private static boolean lucky() {
		return (forced >= 0 ? forced : Random.Int(100)) < CHANCE;
	}

	/** antes do golpe de um inimigo: quantos turnos o escudo do Mago vai prendê-lo; 0 = nada */
	public static int shielded(Char attacker, Char victim) {
		if (!(victim instanceof Hero) || ((Hero) victim).heroClass != HeroClass.MAGE) return 0;
		Hero hero = (Hero) victim;
		if (!hero.hasTalent(Talent.BACKUP_BARRIER) && !hero.hasTalent(Talent.SHIELD_BATTERY)) return 0;
		Barrier b = hero.buff(Barrier.class);
		if (b == null || b.shielding() <= 0 || !Dungeon.level.adjacent(attacker.pos, hero.pos) || !can(attacker)) return 0;
		return b.whole() ? FULL : TURNS;
	}

	/** depois do golpe, que o escudo ainda segurou: o escudo passa para o inimigo */
	public static void pass(Char attacker, Char hero, int turns) {
		if (turns > 0 && hero.isAlive() && hold(attacker, SHIELD, turns)) Buff.detach(hero, Barrier.class);
	}

	/** linha para a descrição da classe */
	public static String about(HeroClass cls) {
		switch (cls) {
			case HUNTRESS: return "\n\n" + Tr.t("She coats her melee weapon in poison: each blow has a _%1$d%%_ chance to paralyze the enemy for _%2$d turns_.", CHANCE, TURNS);
			case DRUID: return "\n\n" + Tr.t("In her normal form, each melee blow has a _%1$d%%_ chance to raise vines that hold the enemy for _%2$d turns_.", CHANCE, TURNS);
			case MAGE: return "\n\n" + Tr.t("With the _Backup Barrier_ or _Shield Battery_ talent, his shield passes to whoever strikes him up close and holds them for _%1$d turns_, or _%2$d_ if the shield was still whole.", TURNS, FULL);
			case ARCHER: return "\n\n" + Tr.t("When an enemy gets close, the _action button_ makes him leap back and leave a bear trap that holds the enemy for _%1$d turns_. Ready again after %2$d turns.", TURNS, BearTrap.COOLDOWN);
			default: return "";
		}
	}

	/** o inimigo preso. Pelo pé (armadilha) ele não anda; nos outros não faz nada */
	public static class Held extends FlavourBuff {

		private static final String KIND = "kind", TOTAL = "total";

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		public int kind = POISON;
		private float total = TURNS;

		private boolean start(Char ch, int turns) {
			total = turns;
			if (!attachTo(ch)) return false;
			spend(turns);
			return true;
		}

		@Override
		public boolean attachTo(Char target) {
			if (!super.attachTo(target)) return false;
			if (kind == TRAP) target.rooted = true;
			else target.paralysed++;
			return true;
		}

		@Override
		public boolean act() {
			Char ch = target;
			detach();
			if (ch.isAlive()) Buff.affect(ch, Loose.class, REST);
			return true;
		}

		@Override
		public void detach() {
			Char ch = target;
			super.detach();
			if (kind == TRAP) ch.rooted = ch.buff(Roots.class) != null;
			else if (ch.paralysed > 0) ch.paralysed--;
		}

		@Override
		public void fx(boolean on) {
			if (on) {
				if (kind != TRAP) target.sprite.add(CharSprite.State.PARALYSED);
				SnareFx.hold(this);
			} else if (kind != TRAP && target.paralysed <= 1) {
				target.sprite.remove(CharSprite.State.PARALYSED);
			}
		}

		@Override
		public Pair<Asset, Asset> icon() {
			return kind == POISON ? BuffIndicator.PARALYSIS : kind == SHIELD ? BuffIndicator.ARMOR : BuffIndicator.ROOTS;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (total - visualcooldown()) / total);
		}

		@Override
		public String name() {
			switch (kind) {
				case VINES: return Tr.t("Held by vines");
				case SHIELD: return Tr.t("Trapped in the shield");
				case TRAP: return Tr.t("Caught in the trap");
				default: return Tr.t("Paralyzing poison");
			}
		}

		@Override
		public String desc() {
			return (kind == TRAP ? Tr.t("The bear trap holds its foot: it can't leave the spot, but it can still attack.") : Tr.t("It can't move or attack."))
					+ Tr.t("\n\nTurns left: ") + dispTurns() + ".";
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(KIND, kind);
			bundle.put(TOTAL, total);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			kind = bundle.getInt(KIND);
			total = Math.max(1f, bundle.getFloat(TOTAL));
		}
	}

	/** acabou de se soltar */
	public static class Loose extends FlavourBuff {
	}

	static void sound(int kind) {
		Sample.INSTANCE.play(kind == VINES ? Assets.Sounds.PLANT : kind == SHIELD ? Assets.Sounds.MELD : kind == TRAP ? Assets.Sounds.HIT_CRUSH : Assets.Sounds.DEBUFF);
	}
}
