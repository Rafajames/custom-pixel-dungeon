package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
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
		@Override public String desc() { return text() + "\n\n" + Tr.t(StaffSpecial.INFO); }
		@Override public String statsDesc() {
			int lvl = levelKnown ? buffedLvl() : 0;
			return Tr.t("Damage: ") + Rarity.visible(this, low(lvl)) + Tr.t(" to ") + Rarity.visible(this, max(lvl)) + ".";
		}
		@Override public int min(int lvl) { return 3 + lvl; }
		@Override public int max(int lvl) { return 9 + 3 * lvl; }

		/** no Cajado do Mago, usa o desenho próprio se a varinha tiver um */
		@Override
		public void fx(Ballistica bolt, com.watabou.utils.Callback callback) {
			if (StaffFx.shoot(this, false, 2, curUser.sprite.parent, curUser, bolt.collisionPos, callback)) Sample.INSTANCE.play(Assets.Sounds.ZAP);
			else super.fx(bolt, callback);
		}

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
		String label() { return Tr.t("wand of meteors"); }
		String text()  { return Tr.t("Brings down a meteor: wounds the target and the enemies around it."); }

		@Override
		public void onZap(Ballistica bolt) {
			if (StaffFx.style(this, false) < 0) {
				Fx.burst(bolt.collisionPos, 0xFF6622, 30);
				Fx.ring(bolt.collisionPos, 0xFFAA33, 1.5f);
			}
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
		String label() { return Tr.t("vampiric wand"); }
		String text()  { return Tr.t("Wounds the target and returns part of the damage as health."); }

		void hit(Char ch) {
			int dmg = damageRoll();
			ch.damage(dmg, this);
			Fx.burst(ch.pos, 0xCC1133, 12);
			int heal = Math.min(curUser.HT - curUser.HP, Math.max(1, dmg / 3));
			if (heal > 0) {
				curUser.HP += heal;
				curUser.sprite.showStatusWithIcon(0x00FF00, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
			}
		}
	}

	public static class Storm extends Base {
		{ image = GeneralAsset.JAMES_STAFF_STORM; }
		String label() { return Tr.t("wand of storms"); }
		String text()  { return Tr.t("Lightning strikes the target, jumps to those nearby and can stun."); }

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
		String label() { return Tr.t("wand of the void"); }
		String text()  { return Tr.t("Opens a void on the target: pulls in nearby enemies, which collide at its center (more damage the more enemies there are), and erases their beneficial magic. It also sucks in every poisonous gas in sight, and hits harder the more gas it swallows. At +10, with a full wand, it can spend 10 charges to swallow a locked door or a locked chest, leaving only the passage and the items. The hole stays open for 2 turns, pulling in anyone who gets close."); }

		//mais forte que os outros cajados novos (pedido do James)
		@Override public int min(int lvl) { return 4 + lvl; }
		@Override public int max(int lvl) { return 12 + 4 * lvl; }

		/** tiro de sombra (o mesmo da varinha de corrupção) */
		@Override
		public void fx(Ballistica bolt, com.watabou.utils.Callback callback) {
			com.qsr.customspd.effects.MagicMissile.boltFromChar(curUser.sprite.parent,
					com.qsr.customspd.effects.MagicMissile.SHADOW, curUser.sprite, bolt.collisionPos, callback);
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onZap(Ballistica bolt) {
			int center = bolt.collisionPos;
			//engolir cadeados só do +10 em diante
			boolean door = StaffSpecial.extraShot && VoidHole.breakLocks(center);
			VoidHole.suck(center, 2.5f, 45);
			float gas = VoidHole.feed(center, 2);
			Sample.INSTANCE.play(Assets.Sounds.DEGRADE);
			java.util.ArrayList<Char> near = Hit.enemiesNear(center, 2);
			java.util.ArrayList<Char> moved = VoidHole.pull(new java.util.ArrayList<>(near), center, 2);
			//implosão: quem foi puxado bate nos outros; cada inimigo a mais soma 25% (até +100%)
			int bonus = Math.min(4, Math.max(0, near.size() - 1));
			if (bonus > 0 && !moved.isEmpty()) Camera.main.shake(1f, 0.2f);
			for (Char ch : near) {
				wandProc(ch, chargesPerCast());
				int dmg = Math.round(damageRoll() * gas);
				if (moved.contains(ch) || ch.pos == center) dmg = Math.round(dmg * (1f + 0.25f * bonus));
				ch.damage(dmg, this);
				VoidHole.erase(ch, 3f);
			}
			Dungeon.level.pressCell(center);
			if (!door && !Dungeon.level.solid[center]) VoidHole.open(center, 2, 2, 0);
		}

		void hit(Char ch) { ch.damage(damageRoll(), this); }
	}
}
