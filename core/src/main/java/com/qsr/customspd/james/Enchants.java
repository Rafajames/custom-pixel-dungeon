package com.qsr.customspd.james;

import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Terror;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.utils.Random;

/** Encantamentos inspirados nos do Shattered 4.0, em versão simplificada. */
public class Enchants {

	public static abstract class Base extends Weapon.Enchantment {
		abstract String label();
		abstract String text();
		abstract int color();
		abstract float chance();
		abstract int apply(Char attacker, Char defender, int damage);

		@Override public String name(String weaponName) { return weaponName + " " + label(); }
		@Override public String name() { return name("arma"); }
		@Override public String desc() { return text(); }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(color()); }

		@Override
		public int proc(float probability, int strength, Char attacker, Char defender, int damage) {
			return Random.Float() < probability ? apply(attacker, defender, damage) : damage;
		}

		@Override
		public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
			return proc(chance() * procChanceMultiplier(attacker), 0, attacker, defender, damage);
		}
	}

	public static class Venomous extends Base {
		String label() { return "venenosa"; }
		String text()  { return "Pode envenenar o alvo."; }
		int color()    { return 0x66AA22; }
		float chance() { return 0.5f; }
		int apply(Char a, Char d, int damage) {
			Buff.affect(d, Poison.class).set(5f);
			Fx.burst(d.pos, 0x77CC33, 10);
			return damage;
		}
	}

	public static class Vorpal extends Base {
		String label() { return "dilacerante"; }
		String text()  { return "Pode fazer o alvo sangrar."; }
		int color()    { return 0xAA1111; }
		float chance() { return 0.35f; }
		int apply(Char a, Char d, int damage) {
			Buff.affect(d, Bleeding.class).set(Math.max(2, damage * 0.6f));
			Fx.burst(d.pos, 0xCC0000, 14);
			return damage;
		}
	}

	public static class Eldritch extends Base {
		String label() { return "sinistra"; }
		String text()  { return "Pode assustar os inimigos ao redor, menos o alvo."; }
		int color()    { return 0x7722AA; }
		float chance() { return 0.25f; }
		int apply(Char a, Char d, int damage) {
			for (Char ch : Hit.enemiesNear(a.pos, 3)){
				if (ch != d) Buff.affect(ch, Terror.class, 5f).object = a.id();
			}
			Fx.ring(a.pos, 0x9933CC, 3f);
			return damage;
		}
	}

	public static class Crystal extends Base {
		String label() { return "de cristal"; }
		String text()  { return "Causa 50% mais dano."; }
		int color()    { return 0xEEFFFF; }
		float chance() { return 1f; }
		int apply(Char a, Char d, int damage) {
			Fx.burst(d.pos, 0xDDFFFF, 6);
			return Math.round(damage * 1.5f);
		}
	}
}
