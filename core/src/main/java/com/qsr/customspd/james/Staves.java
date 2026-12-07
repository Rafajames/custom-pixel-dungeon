package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.mechanics.Ballistica;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;

/** Cajados novos: entram no sorteio normal de varinhas. */
public class Staves {

	public static abstract class Base extends DamageWand {
		abstract String label();
		abstract String text();
		/** efeito em um inimigo atingido */
		abstract void hit(Char ch);

		@Override public String name() { return label(); }
		@Override public String desc() { return text() + "\n\n" + StaffSpecial.INFO; }
		@Override public String statsDesc() {
			int lvl = levelKnown ? buffedLvl() : 0;
			return "Dano: " + Rarity.apply(this, min(lvl)) + " a " + Rarity.apply(this, max(lvl)) + ".";
		}
		@Override public int min(int lvl) { return 3 + lvl; }
		@Override public int max(int lvl) { return 9 + 3 * lvl; }

		@Override
		public void onZap(Ballistica bolt) {
			Char ch = Actor.findChar(bolt.collisionPos);
			if (ch != null) {
				wandProc(ch, chargesPerCast());
				hit(ch);
			} else {
				Dungeon.level.pressCell(bolt.collisionPos);
			}
		}

		@Override
		public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
			if (com.watabou.utils.Random.Int(4) == 0) defender.damage(Math.max(1, damage / 3), this);
		}
	}

	public static class Meteor extends Base {
		{ image = GeneralAsset.JAMES_STAFF_METEOR; }
		String label() { return "Cajado do meteoro"; }
		String text()  { return "Derruba um meteoro: fere o alvo e os inimigos ao redor."; }

		@Override
		public void onZap(Ballistica bolt) {
			Fx.burst(bolt.collisionPos, 0xFF6622, 30);
			Fx.ring(bolt.collisionPos, 0xFFAA33, 1.5f);
			Camera.main.shake(3f, 0.3f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			for (Char ch : Hit.enemiesNear(bolt.collisionPos, 1)) {
				wandProc(ch, chargesPerCast());
				hit(ch);
			}
			Dungeon.level.pressCell(bolt.collisionPos);
		}

		void hit(Char ch) { ch.damage(damageRoll(), this); }
	}

	public static class Vampire extends Base {
		{ image = GeneralAsset.JAMES_STAFF_VAMPIRE; }
		String label() { return "Varinha Vampírica"; }
		String text()  { return "Fere o alvo e devolve parte do dano como vida."; }

		void hit(Char ch) {
			int dmg = damageRoll();
			ch.damage(dmg, this);
			Fx.burst(ch.pos, 0xCC1133, 12);
			int heal = Math.min(curUser.HT - curUser.HP, Math.max(1, dmg / 3));
			if (heal > 0) {
				curUser.HP += heal;
				curUser.sprite.showStatus(0x00FF00, "+" + heal);
			}
		}
	}

	public static class Storm extends Base {
		{ image = GeneralAsset.JAMES_STAFF_STORM; }
		String label() { return "Cajado da tempestade"; }
		String text()  { return "O raio atinge o alvo, salta para quem está perto e pode atordoar."; }

		@Override public int max(int lvl) { return 8 + 2 * lvl; }

		void hit(Char target) {
			for (Char ch : Hit.enemiesNear(target.pos, 2)) {
				Fx.burst(ch.pos, 0x99DDFF, 10);
				ch.damage(damageRoll(), this);
				if (com.watabou.utils.Random.Int(4) == 0) Buff.prolong(ch, Paralysis.class, 1f);
			}
		}
	}

	public static class Void extends Base {
		{ image = GeneralAsset.JAMES_STAFF_VOID; }
		String label() { return "Varinha do Vazio"; }
		String text()  { return "Abre um vazio que puxa os inimigos próximos para o alvo e os fere."; }

		@Override
		public void onZap(Ballistica bolt) {
			int center = bolt.collisionPos;
			Fx.vortex(center, 0x8833CC, 1.5f);
			for (Char ch : Hit.enemiesNear(center, 2)) {
				wandProc(ch, chargesPerCast());
				if (!Char.hasProp(ch, Char.Property.IMMOVABLE) && Dungeon.level.distance(ch.pos, center) > 1) {
					Ballistica path = new Ballistica(ch.pos, center, Ballistica.PROJECTILE);
					if (path.dist > 0) {
						int to = path.path.get(1);
						if (Dungeon.level.passable[to] && Actor.findChar(to) == null) {
							ch.move(to);
							ch.sprite.place(to);
						}
					}
				}
				hit(ch);
			}
			Dungeon.level.pressCell(center);
		}

		void hit(Char ch) { ch.damage(damageRoll(), this); }
	}
}
