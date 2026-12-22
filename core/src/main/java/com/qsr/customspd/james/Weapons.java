package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/** Armas novas. Usam desenhos existentes com um brilho próprio. */
public class Weapons {

	public static abstract class Base extends MeleeWeapon {
		{ tier = 1; levelKnown = true; cursedKnown = true; }
		abstract String label();
		abstract String text();
		abstract int color();

		@Override public String name() { return enchantment != null ? enchantment.name(label()) : label(); }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(color()); }

		//equilíbrio (12/12): começa no topo do tier 2 (2–15, +1/+3 por nível).
		//equilíbrio (16/12): cresce com a força do herói (Strength): com 14 de força bate como tier 3,
		//16 como tier 4 e 18 como tier 5, igual às armas achadas que essa força aguentaria.
		/** tier da arma com força 10 */
		int baseTier() { return 2; }
		/** quanto o máximo fica abaixo de uma arma comum do mesmo tier */
		int maxCut() { return 0; }
		/** armas que crescem com a força */
		boolean grows() { return true; }

		public int strTier() {
			if (!grows()) return baseTier();
			tier = Strength.tier(baseTier()); //a ficha mostra o tier de agora
			return tier;
		}

		@Override public int STRReq(int lvl) {
			int t = strTier();
			return t > baseTier() ? STRReq(t, lvl) : 10;
		}
		@Override public int min(int lvl) { return strTier() + lvl; }
		@Override public int max(int lvl) { int t = strTier(); return 5*(t+1) + lvl*(t+1) - maxCut(); }

		@Override public String desc() {
			if (!grows()) return text();
			int t = strTier();
			String s = Tr.t("\n\nGrows with your strength: ");
			s += t > baseTier() ? Tr.t("today it hits like a tier ") + t + "." : Tr.t("for now it still hits like a tier ") + t + ".";
			if (t < 5) s += Tr.t(" With ") + Strength.next(t) + Tr.t(" strength it moves up to tier ") + (t + 1) + ".";
			return text() + s;
		}

		//essas armas não têm a habilidade especial da classe Duelista
		@Override
		public java.util.ArrayList<String> actions(com.qsr.customspd.actors.hero.Hero hero) {
			java.util.ArrayList<String> actions = super.actions(hero);
			actions.remove(AC_ABILITY);
			return actions;
		}

		@Override
		public String defaultAction() {
			String action = super.defaultAction();
			return AC_ABILITY.equals(action) ? null : action;
		}

		@Override
		public String info() {
			return super.info().replace("\n\n" + com.qsr.customspd.messages.Messages.get(this, "ability_desc"), "");
		}

		static int extra(int damage){ return Math.max(1, damage / 2); }
	}

	public static class ThunderBlade extends Base {
		{ image = GeneralAsset.JAMES_THUNDER_BLADE; hitSound = Assets.Sounds.HIT_SLASH; }
		String label() { return Tr.t("Thundering Blade"); }
		String text()  { return Tr.t("Lightning jumps from the target to nearby enemies."); }
		int color()    { return 0xFFFF33; }

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			for (Char ch : Hit.enemiesNear(defender.pos, 3)){
				if (ch == defender || !Dungeon.level.heroFOV[ch.pos]) continue;
				attacker.sprite.parent.addToFront(new Lightning(defender.pos, ch.pos, null));
				Fx.burst(ch.pos, 0xFFFF66, 8);
				ch.damage(extra(damage), this);
			}
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			return super.proc(attacker, defender, damage);
		}
	}

	public static class VampireScythe extends Base {
		{ image = GeneralAsset.JAMES_VAMPIRE_SCYTHE; hitSound = Assets.Sounds.HIT_SLASH; hitSoundPitch = 0.8f; }
		String label() { return Tr.t("Vampiric Scythe"); }
		String text()  { return Tr.t("Steals part of the damage as health."); }
		int color()    { return 0xCC0033; }

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			int heal = Math.min(Math.max(1, damage / 3), attacker.HT - attacker.HP);
			if (heal > 0){
				attacker.HP += heal;
				attacker.sprite.showStatus(CharSprite.POSITIVE, Integer.toString(heal));
			}
			Fx.vortex(attacker.pos, 0xDD1144, 1f);
			return super.proc(attacker, defender, damage);
		}
	}

	public static class SeismicHammer extends Base {
		{ image = GeneralAsset.JAMES_SEISMIC_HAMMER; hitSound = Assets.Sounds.HIT_CRUSH; }
		String label() { return Tr.t("Seismic Hammer"); }
		String text()  { return Tr.t("Shakes the ground, wounding and sometimes stunning those around you."); }
		int color()    { return 0xCC8833; }

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			Fx.ring(defender.pos, 0xCC9955, 1.8f);
			Camera.main.shake(4f, 0.3f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			for (Char ch : Hit.enemiesNear(defender.pos, 1)){
				if (Random.Int(4) == 0) Buff.affect(ch, Paralysis.class, 2f);
				if (ch != defender) ch.damage(extra(damage), this);
			}
			return super.proc(attacker, defender, damage);
		}
	}

	public static class IceKatana extends Base {
		{ image = GeneralAsset.JAMES_ICE_KATANA;; hitSound = Assets.Sounds.HIT_SLASH; hitSoundPitch = 1.3f; }
		String label() { return Tr.t("Ice Katana"); }
		String text()  { return Tr.t("Chills the target, can freeze it and deals more damage to frozen enemies."); }
		int color()    { return 0x66DDFF; }

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			Fx.slash(defender.pos, 0x99EEFF);
			Fx.burst(defender.pos, 0xCCF4FF, 10);
			if (defender.buff(Frost.class) != null){
				damage *= 2;
				Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			} else if (Random.Int(4) == 0){
				Buff.affect(defender, Frost.class, 4f);
			} else {
				Buff.affect(defender, Chill.class, 3f);
			}
			return super.proc(attacker, defender, damage);
		}
	}

	/** Luvas do Lutador: com ele, o dano é o dos punhos mais o nível das luvas. */
	public static class CombatGloves extends Base {
		{ image = GeneralAsset.JAMES_GLOVES; hitSound = Assets.Sounds.HIT; }
		String label() { return Tr.t("Combat Gloves"); }
		String text()  { return Tr.t("They strengthen the Fighter's punches. Each level adds 3 damage to every punch, powers included."); }
		int color()    { return 0xFF6644; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		//o soco do Lutador já usa a força (Fists.might)
		@Override boolean grows() { return false; }
		@Override public int STRReq(int lvl) { return 10; }
		@Override public int min(int lvl) { return 2 + lvl; }
		@Override public int max(int lvl) { return 8 + 2*lvl; }
	}

	/** Foice do Necromante. */
	public static class SoulScythe extends Base {
		{ image = GeneralAsset.JAMES_VAMPIRE_SCYTHE; hitSound = Assets.Sounds.HIT_SLASH; hitSoundPitch = 0.8f; }
		String label() { return Tr.t("Reaper's Scythe"); }
		String text()  { return Tr.t("The Necromancer's weapon. The more upgraded it is, the stronger the servants."); }
		int color()    { return 0x55FF99; }
		@Override int maxCut() { return 5; } //2–10 com força 10
	}

	/** Maça do Clérigo, com os números do jogo oficial. */
	public static class Cudgel extends Base {
		{ image = GeneralAsset.JAMES_CUDGEL; hitSound = Assets.Sounds.HIT_CRUSH; ACC = 1.4f; }
		String label() { return Tr.t("Mace"); }
		String text()  { return Tr.t("The Cleric's light weapon: hits more easily."); }
		int color()    { return 0xFFDD88; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		@Override int baseTier() { return 1; }
		@Override int maxCut() { return 2; } //1–8 com força 10
	}

	/** adaga do Arqueiro, para quando o inimigo encosta */
	/** Druida: foice pequena de colher ervas (James 21/12), arma de reserva, mais fraca que a adaga */
	public static class DruidSickle extends Base {
		{ image = GeneralAsset.SICKLE; hitSound = Assets.Sounds.HIT_SLASH; }
		String label() { return Tr.t("Small Sickle"); }
		String text()  { return Tr.t("The Druid's herb-gathering sickle. Weak: it's for when an enemy gets close."); }
		int color()    { return 0x66BB44; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		@Override int maxCut() { return 4; } //2–11 com força 10
	}

	public static class HunterDagger extends Base {
		{ image = GeneralAsset.JAMES_HUNTER_DAGGER; hitSound = Assets.Sounds.HIT_STAB; }
		String label() { return Tr.t("Hunting Dagger"); }
		String text()  { return Tr.t("The Crossbowman's short blade: hits more easily."); }
		int color()    { return 0x88CC55; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		{ ACC = 1.2f; }
		@Override int maxCut() { return 3; } //2–12 com força 10
	}
}
