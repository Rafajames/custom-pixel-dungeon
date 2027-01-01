package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.items.weapon.melee.Dagger;
import com.qsr.customspd.items.weapon.melee.Mace;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.melee.Rapier;
import com.qsr.customspd.items.weapon.melee.Sai;
import com.qsr.customspd.items.weapon.melee.Sickle;
import com.qsr.customspd.items.weapon.melee.Sword;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/** Armas novas. Usam desenhos existentes com um brilho próprio. */
public class Weapons {

	/** as armas novas que podem ser desmontadas (tabela de fragmentos) */
	static final Class<?>[] ALL = {ThunderBlade.class, VampireScythe.class, SeismicHammer.class, IceKatana.class,
			CombatGloves.class, Cudgel.class, DruidSickle.class, HunterDagger.class, AldricBlade.class};

	/** habilidades da Duelista, com a força em cada tier (1 a 5) tirada das armas originais daquele tier; o furtivo não encurta quando a arma cresce */
	enum Skill {
		CLEAVE(Tr.n("cleave"), Tr.n("The Duelist can _cleave_ an enemy with this weapon. This deals +%d%% damage and is guaranteed to hit. If cleave kills an enemy the Duelist can use cleave again within 5 turns for free."), 33, 30, 27, 23, 20),
		HEAVY(Tr.n("heavy blow"), Tr.n("The Duelist can perform a _heavy blow_ with this weapon. This concentrated attack deals +%d%% damage and dazes for 5 turns, reducing accuracy and evasion by 50%%. This ability costs 2 charges unless it surprises the enemy."), 50, 45, 40, 35, 30),
		LUNGE(Tr.n("lunge"), Tr.n("The Duelist can _lunge_ with this weapon at an enemy 1 tile away. This moves toward the enemy, deals +%d%% damage, and is guaranteed to hit."), 67, 55, 45, 35, 25),
		HARVEST(Tr.n("harvest"), Tr.n("The Duelist can _harvest_ an enemy with this weapon. This devastating attack inflicts bleed equal to %d%% of damage and is guaranteed to hit, but costs 2 charges."), 100, 100, 93, 87, 80),
		SNEAK(Tr.n("sneak"), Tr.n("The Duelist can _sneak_ while wielding this weapon. This ability grants the Duelist %d turns of invisibility, but costs 2 charges."), 10, 8, 8, 8, 8),
		COMBO(Tr.n("combo strike"), Tr.n("The Duelist can perform a _combo strike_ with this weapon. This attack is guaranteed to hit and deals +%d%% damage for each time the Duelist has already successfully attacked with melee or thrown weapons in the last 5 turns."), 45, 43, 40, 38, 35);

		final String label, text;
		final int[] power;

		Skill(String label, String text, int... power) {
			this.label = label;
			this.text = text;
			this.power = power;
		}
	}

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

		// ---------- habilidade da Duelista (James, 27/12): a mesma da arma original mais parecida

		/** qual habilidade a arma dá à Duelista */
		abstract Skill skill();

		/** o Espectral conta como Duelista nas armas comuns, mas nestas a habilidade é só da Duelista */
		private static boolean duelist(Hero hero) {
			return hero != null && hero.heroClass == HeroClass.DUELIST;
		}

		/** força da habilidade no tier de agora: % de dano a mais, % de sangramento ou turnos invisível */
		private int power() {
			strTier();
			return skill().power[Math.min(5, Math.max(1, tier)) - 1];
		}

		@Override
		public java.util.ArrayList<String> actions(Hero hero) {
			java.util.ArrayList<String> actions = super.actions(hero);
			if (!duelist(hero)) actions.remove(AC_ABILITY);
			return actions;
		}

		@Override
		public String defaultAction() {
			String action = super.defaultAction();
			return AC_ABILITY.equals(action) && !duelist(Dungeon.hero) ? null : action;
		}

		@Override protected String abilityName() { return Tr.t(skill().label); }

		@Override
		protected String abilityDesc() {
			return duelist(Dungeon.hero) ? Tr.t(skill().text, power()) : null;
		}

		@Override
		public boolean useTargeting() {
			return skill() != Skill.SNEAK;
		}

		@Override
		public String targetingPrompt() {
			return Messages.get(this, skill() == Skill.SNEAK ? "prompt_spot" : "prompt");
		}

		@Override
		public float abilityChargeUse(Hero hero, Char target) {
			float use = super.abilityChargeUse(hero, target);
			switch (skill()) {
				case CLEAVE: return hero.buff(Sword.CleaveTracker.class) != null ? 0 : use;
				case HEAVY: return target == null || (target instanceof Mob && ((Mob) target).surprisedBy(hero)) ? use : 2 * use;
				case HARVEST: return 2 * use;
				default: return use;
			}
		}

		@Override
		protected void duelistAbility(Hero hero, Integer target) {
			float power = power() / 100f;
			switch (skill()) {
				case CLEAVE: Sword.cleaveAbility(hero, target, 1 + power, 0, this); break;
				case HEAVY: Mace.heavyBlowAbility(hero, target, 1 + power, 0, this); break;
				case LUNGE: Rapier.lungeAbility(hero, target, 1 + power, 0, this); break;
				case HARVEST: Sickle.harvestAbility(hero, target, power, this); break;
				case COMBO: Sai.comboStrikeAbility(hero, target, power, 0, this); break;
				case SNEAK: Dagger.sneakAbility(hero, target, 3, power(), this); break;
			}
		}

		static int extra(int damage){ return Math.max(1, damage / 2); }
	}

	public static class ThunderBlade extends Base {
		{ image = GeneralAsset.JAMES_THUNDER_BLADE; hitSound = Assets.Sounds.HIT_SLASH; }
		String label() { return Tr.t("thundering blade"); }
		String text()  { return Tr.t("Lightning jumps from the target to nearby enemies."); }
		int color()    { return 0xFFFF33; }
		Skill skill()  { return Skill.CLEAVE; }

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
		String label() { return Tr.t("vampiric scythe"); }
		String text()  { return Tr.t("Steals part of the damage as health."); }
		int color()    { return 0xCC0033; }
		Skill skill()  { return Skill.HARVEST; }

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			//um décimo (27/12): com um terço, qualquer personagem quase não morria do 28 em diante (docs/notas/equilibrio.md)
			int heal = Math.min(Math.max(1, damage / 10), attacker.HT - attacker.HP);
			if (heal > 0){
				attacker.HP += heal;
				attacker.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
			}
			Fx.vortex(attacker.pos, 0xDD1144, 1f);
			return super.proc(attacker, defender, damage);
		}
	}

	public static class SeismicHammer extends Base {
		{ image = GeneralAsset.JAMES_SEISMIC_HAMMER; hitSound = Assets.Sounds.HIT_CRUSH; }
		String label() { return Tr.t("seismic hammer"); }
		String text()  { return Tr.t("Shakes the ground, wounding and sometimes stunning those around you."); }
		int color()    { return 0xCC8833; }
		Skill skill()  { return Skill.HEAVY; }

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
		String label() { return Tr.t("ice katana"); }
		String text()  { return Tr.t("Chills the target, can freeze it and deals more damage to frozen enemies."); }
		int color()    { return 0x66DDFF; }
		Skill skill()  { return Skill.LUNGE; }

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			Fx.slash(defender.pos, 0x99EEFF);
			Fx.burst(defender.pos, 0xCCF4FF, 10);
			if (defender.buff(Frost.class) != null){
				damage *= 2;
				Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			} else if (Random.Int(4) == 0){
				ExclusiveTalents.freeze(attacker, defender, 4f);
			} else {
				Buff.affect(defender, Chill.class, 3f);
			}
			return super.proc(attacker, defender, damage);
		}
	}

	/** Luvas do Lutador: com ele, o dano é o dos punhos mais o nível das luvas. */
	public static class CombatGloves extends Base {
		{ image = GeneralAsset.JAMES_GLOVES; hitSound = Assets.Sounds.HIT; }
		String label() { return Tr.t("combat gloves"); }
		String text()  { return Tr.t("They strengthen the Fighter's punches. Each level makes every punch stronger; the powers get part of it."); }
		int color()    { return 0xFF6644; }
		Skill skill()  { return Skill.COMBO; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		//o soco do Lutador já usa a força (Fists.might)
		@Override boolean grows() { return false; }
		@Override public int STRReq(int lvl) { return 10; }
		@Override public int min(int lvl) { return 2 + lvl; }
		@Override public int max(int lvl) { return 8 + 2*lvl; }
	}

	/** Maça do Clérigo, com os números do jogo oficial. */
	public static class Cudgel extends Base {
		{ image = GeneralAsset.JAMES_CUDGEL; hitSound = Assets.Sounds.HIT_CRUSH; ACC = 1.4f; }
		String label() { return Tr.t("cudgel"); }
		String text()  { return Tr.t("The Cleric's light weapon: hits more easily."); }
		int color()    { return 0xFFDD88; }
		Skill skill()  { return Skill.HEAVY; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		@Override int baseTier() { return 1; }
		@Override int maxCut() { return 2; } //1–8 com força 10
	}

	/** adaga do Arqueiro, para quando o inimigo encosta */
	/** Druida: foice pequena de colher ervas (James 21/12), arma de reserva, mais fraca que a adaga */
	public static class DruidSickle extends Base {
		{ image = GeneralAsset.SICKLE; hitSound = Assets.Sounds.HIT_SLASH; }
		String label() { return Tr.t("small sickle"); }
		String text()  { return Tr.t("The Druid's herb-gathering sickle. Weak: it's for when an enemy gets close."); }
		int color()    { return 0x66BB44; }
		Skill skill()  { return Skill.HARVEST; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		@Override int maxCut() { return 4; } //2–11 com força 10
	}

	public static class HunterDagger extends Base {
		{ image = GeneralAsset.JAMES_HUNTER_DAGGER; hitSound = Assets.Sounds.HIT_STAB; }
		String label() { return Tr.t("hunting dagger"); }
		String text()  { return Tr.t("The Crossbowman's short blade: hits more easily."); }
		int color()    { return 0x88CC55; }
		Skill skill()  { return Skill.SNEAK; }
		@Override public ItemSprite.Glowing glowing() { return null; }
		{ ACC = 1.2f; }
		@Override int maxCut() { return 3; } //2–12 com força 10
	}
}
