package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Arcos que caem como drop, só para o Arqueiro. */
public class Bows {

	public static abstract class Base extends SpiritBow {
		{ unique = false; levelKnown = true; cursedKnown = true; }

		abstract String label();
		abstract String text();

		@Override public String name() { return label(); }
		@Override public String desc() { return text(); }
		@Override public com.qsr.customspd.sprites.ItemSprite.Glowing glowing() { return Rarity.glow(this); }

		@Override
		public Item random() {
			rarity = Rarity.roll();
			return this;
		}

		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> actions = super.actions(hero);
			if (hero.heroClass != HeroClass.ARCHER) actions.remove(AC_SHOOT);
			return actions;
		}

		@Override
		public void execute(Hero hero, String action) {
			if (AC_SHOOT.equals(action) && hero.heroClass != HeroClass.ARCHER) {
				com.qsr.customspd.utils.GLog.w("Só o Arqueiro sabe usar este arco.");
				return;
			}
			super.execute(hero, action);
		}

		@Override
		public int damageRoll(Char owner) {
			return Rarity.apply(this, super.damageRoll(owner));
		}

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			if (Rarity.proc(this)) {
				for (Char ch : Hit.enemiesNear(defender.pos, 1)) {
					if (ch == defender) continue;
					Fx.slash(ch.pos, 0xFFDD66);
					ch.damage(Math.max(1, damage / 2), this);
					break;
				}
			}
			return super.proc(attacker, defender, damage);
		}
	}

	public static class Short extends Base {
		{ image = GeneralAsset.JAMES_BOW_SHORT; }
		String label() { return "Arco curto"; }
		String text()  { return "Leve: atira bem mais rápido, com menos dano."; }

		@Override public int damageRoll(Char owner) { return Math.round(super.damageRoll(owner) * 0.75f); }
		@Override protected float baseDelay(Char owner) { return super.baseDelay(owner) * 0.6f; }
	}

	public static class Long extends Base {
		{ image = GeneralAsset.JAMES_BOW_LONG; }
		String label() { return "Arco longo"; }
		String text()  { return "Pesado: atira mais devagar e causa mais dano quanto mais longe estiver o alvo."; }

		@Override protected float baseDelay(Char owner) { return super.baseDelay(owner) * 1.25f; }

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			int distance = Math.min(8, Dungeon.level.distance(attacker.pos, defender.pos));
			return super.proc(attacker, defender, Math.round(damage * (1f + 0.1f * distance)));
		}
	}

	public static class Elven extends Base {
		{ image = GeneralAsset.JAMES_BOW_ELVEN; }
		String label() { return "Arco élfico"; }
		String text()  { return "Às vezes a flecha acerta uma segunda vez."; }

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			if (Random.Int(100) < 40 && defender.isAlive()) {
				Fx.burst(defender.pos, 0x66FF99, 10);
				defender.damage(Math.max(1, damage / 2), this);
			}
			return super.proc(attacker, defender, damage);
		}
	}

	public static class Dragon extends Base {
		{ image = GeneralAsset.JAMES_BOW_DRAGON; }
		String label() { return "Arco do dragão"; }
		String text()  { return "Forjado com escamas: as flechas incendeiam o alvo."; }

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			Buff.affect(defender, Burning.class).reignite(defender);
			return super.proc(attacker, defender, damage);
		}
	}

	public static Item random() {
		Class<?>[] all = {Short.class, Long.class, Elven.class, Dragon.class};
		return ((Item) com.watabou.utils.Reflection.newInstance((Class<?>) all[Random.Int(all.length)])).random();
	}
}
