package com.qsr.customspd.james;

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
		@Override public String desc() { return text(); }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(color()); }
		@Override public int STRReq(int lvl) { return 10; }
		//equilíbrio (12/12): era 4–16 (+4 por nível), forte como uma arma tier 3; agora fica no topo do tier 2
		@Override public int min(int lvl) { return 2 + lvl; }
		@Override public int max(int lvl) { return 15 + 3*lvl; }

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
		String label() { return "Lâmina Trovejante"; }
		String text()  { return "Um raio salta do alvo para os inimigos próximos."; }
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
		String label() { return "Foice Vampírica"; }
		String text()  { return "Rouba parte do dano como vida."; }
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
		String label() { return "Martelo Sísmico"; }
		String text()  { return "Abala o chão, ferindo e às vezes atordoando quem está ao redor."; }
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
		String label() { return "Katana de Gelo"; }
		String text()  { return "Resfria o alvo, pode congelar e causa mais dano em congelados."; }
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
		String label() { return "Luvas de Combate"; }
		String text()  { return "Reforçam os socos do Lutador. Cada nível soma 3 de dano em cada soco, também nos poderes."; }
		int color()    { return 0xFF6644; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		@Override public int min(int lvl) { return 2 + lvl; }
		@Override public int max(int lvl) { return 8 + 2*lvl; }
	}

	/** Foice do Necromante. */
	public static class SoulScythe extends Base {
		{ image = GeneralAsset.JAMES_VAMPIRE_SCYTHE; hitSound = Assets.Sounds.HIT_SLASH; hitSoundPitch = 0.8f; }
		String label() { return "Foice do Ceifador"; }
		String text()  { return "Arma do Necromante. Quanto mais melhorada, mais fortes os servos."; }
		int color()    { return 0x55FF99; }
		@Override public int min(int lvl) { return 2 + lvl; }
		@Override public int max(int lvl) { return 10 + 3*lvl; }
	}

	/** Maça do Clérigo, com os números do jogo oficial. */
	public static class Cudgel extends Base {
		{ image = GeneralAsset.JAMES_CUDGEL; hitSound = Assets.Sounds.HIT_CRUSH; ACC = 1.4f; }
		String label() { return "Maça"; }
		String text()  { return "Arma leve do Clérigo: acerta com mais facilidade."; }
		int color()    { return 0xFFDD88; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		@Override public int min(int lvl) { return 1 + lvl; }
		@Override public int max(int lvl) { return 8 + 2*lvl; }
	}

	/** adaga do Arqueiro, para quando o inimigo encosta */
	public static class HunterDagger extends Base {
		{ image = GeneralAsset.JAMES_HUNTER_DAGGER; hitSound = Assets.Sounds.HIT_STAB; }
		String label() { return "Adaga de Caça"; }
		String text()  { return "Lâmina curta do Arqueiro: acerta com mais facilidade."; }
		int color()    { return 0x88CC55; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		{ ACC = 1.2f; }
		@Override public int min(int lvl) { return 2 + lvl; }
		@Override public int max(int lvl) { return 12 + 3*lvl; }
	}
}
