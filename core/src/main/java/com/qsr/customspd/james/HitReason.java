package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Electricity;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.StormCloud;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.buffs.AscensionChallenge;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Bless;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Corrosion;
import com.qsr.customspd.actors.buffs.Corruption;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Hunger;
import com.qsr.customspd.actors.buffs.MonkEnergy;
import com.qsr.customspd.actors.buffs.Ooze;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.items.armor.glyphs.AntiMagic;
import com.qsr.customspd.items.armor.glyphs.Viscosity;
import com.qsr.customspd.items.quest.Pickaxe;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.levels.traps.GeyserTrap;
import com.qsr.customspd.actors.buffs.ChampionEnemy;
import com.qsr.customspd.actors.buffs.Daze;
import com.qsr.customspd.actors.buffs.Hex;
import com.qsr.customspd.actors.buffs.Momentum;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.hero.spells.GuidingLight;
import com.qsr.customspd.actors.mobs.ArmoredStatue;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Statue;
import com.qsr.customspd.actors.mobs.npcs.MirrorImage;
import com.qsr.customspd.actors.mobs.npcs.PrismaticImage;
import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.armor.glyphs.Stone;
import com.qsr.customspd.items.rings.RingOfAccuracy;
import com.qsr.customspd.items.rings.RingOfEvasion;
import com.qsr.customspd.items.trinkets.FerretTuft;
import com.qsr.customspd.items.weapon.melee.Quarterstaff;
import com.qsr.customspd.items.weapon.melee.Scimitar;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import com.qsr.customspd.effects.FloatingText;

/** por que o golpe acertou ou errou: o ícone ao lado do número (igual ao Shattered 4.0) */
public class HitReason {

	/** motivo do último golpe sorteado em Char.hit; -1 = nada de especial */
	private static int last = -1;

	public static boolean mark(boolean hit, Char attacker, float acc, Char defender, float def) {
		last = Dungeon.hero == null ? -1 : hit ? hitReason(attacker, acc, defender, def) : missReason(attacker, acc, defender, def);
		return hit;
	}

	/** lê e apaga o motivo do último golpe */
	public static int take() {
		int r = last;
		last = -1;
		return r;
	}

	/** ícone do dano: de onde ele veio */
	public static int damageIcon(Char target, Object src) {
		int reason = take();
		Class<?> type = src.getClass();
		if (src instanceof Hunger)                                  return FloatingText.HUNGER;
		if (src instanceof Burning || src instanceof Fire)          return FloatingText.BURNING;
		if (src instanceof Electricity)                             return FloatingText.SHOCKING;
		if (src instanceof Chill || src instanceof Frost)           return FloatingText.FROST;
		if (src instanceof GeyserTrap || src instanceof StormCloud) return FloatingText.WATER;
		if (src instanceof Bleeding)                                return FloatingText.BLEEDING;
		if (src instanceof ToxicGas)                                return FloatingText.TOXIC;
		if (src instanceof Corrosion)                               return FloatingText.CORROSION;
		if (src instanceof Poison)                                  return FloatingText.POISON;
		if (src instanceof Ooze)                                    return FloatingText.OOZE;
		if (src instanceof Viscosity.DeferedDamage)                 return FloatingText.DEFERRED;
		if (src instanceof Corruption)                              return FloatingText.CORRUPTION;
		if (src instanceof AscensionChallenge)                      return FloatingText.AMULET;
		if (AntiMagic.RESISTS.contains(type) || src instanceof Wand) return FloatingText.MAGIC_DMG;
		if (src instanceof Pickaxe)                                 return FloatingText.PICK_DMG;

		//sem armadura: o que não vem de um golpe, o Atirador de longe e os golpes de mão do Monge
		boolean noBlock = !(src instanceof Char);
		if (src == Dungeon.hero) {
			Hero hero = Dungeon.hero;
			noBlock = hero.subClass == HeroSubClass.SNIPER && !Dungeon.level.adjacent(hero.pos, target.pos)
						&& hero.belongings.attackingWeapon() instanceof MissileWeapon
					|| hero.buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) != null;
		}
		if (reason != -1) return noBlock ? reason + 18 : reason;
		return noBlock ? FloatingText.PHYS_DMG_NO_BLOCK : FloatingText.PHYS_DMG;
	}

	public static int hitReason(Char attacker, float accRoll, Char defender, float defRoll){
		HashMap<Integer, Float> hitReasons = new HashMap<>();

		//go through some guaranteed hit interactions first
		if (defRoll == 0 && defender.buff(GuidingLight.Illuminated.class) != null){
			return FloatingText.HIT_BLS;
		}
		if (accRoll == Char.INFINITE_ACCURACY && attacker.invisible > 0){
			return FloatingText.HIT_SUPR;
		}
		if (defRoll == 0 && defender instanceof Mob && ((Mob) defender).surprisedBy(attacker)){
			return FloatingText.HIT_SUPR;
		}
		if (accRoll == Char.INFINITE_ACCURACY
				&& attacker.buff(Talent.PreciseAssaultTracker.class) != null){
			return FloatingText.HIT_PRES;
		}

		KindOfWeapon wep = null;
		if (attacker instanceof Hero) wep = ((Hero) attacker).belongings.attackingWeapon();
		if (attacker instanceof MirrorImage) wep = Dungeon.hero.belongings.weapon();
		if (attacker instanceof Statue) wep = ((Statue)attacker).weapon();

		Armor arm = null;
		if (defender instanceof Hero) arm = ((Hero) defender).belongings.armor();
		if (defender instanceof PrismaticImage) arm = Dungeon.hero.belongings.armor();
		if (defender instanceof ArmoredStatue) arm = ((ArmoredStatue)defender).armor();

		//one last check
		if (defRoll == 0 && arm != null && arm.hasGlyph(Stone.class, defender)){
			return FloatingText.HIT_ARM;
		}

		//accuracy boosts (always > 1)
		if (wep != null && wep.accuracyFactor(attacker, defender) > 1){
			hitReasons.put( FloatingText.HIT_WEP, wep.accuracyFactor(attacker, defender));
		}
		float blessBoost = 1; //a few different sources contribute to this icon
		if (attacker.buff(ChampionEnemy.class) != null
			&& attacker.buff(ChampionEnemy.class).evasionAndAccuracyFactor() > 1){
			blessBoost *= attacker.buff(ChampionEnemy.class).evasionAndAccuracyFactor();
		}
		if (attacker.buff(Bless.class) != null) blessBoost *= 1.25f;
		if (Dungeon.hero.heroClass.base() != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.BLESS)
				&& attacker.alignment == Char.Alignment.ALLY){
			// + 3%/5%
			blessBoost *= 1.01f + 0.02f*Dungeon.hero.pointsInTalent(Talent.BLESS);
		}
		if (blessBoost > 1f) hitReasons.put(FloatingText.HIT_BLS, blessBoost);
		if (RingOfAccuracy.accuracyMultiplier(attacker) > 1)    hitReasons.put(FloatingText.HIT_ACC, RingOfAccuracy.accuracyMultiplier(attacker));
		if (attacker.buff(Scimitar.SwordDance.class) != null)   hitReasons.put(FloatingText.HIT_DANCE, 1.5f);
		if (!(wep instanceof MissileWeapon)) {
			if (attacker instanceof Hero && ((Hero) attacker).hasTalent(Talent.PRECISE_ASSAULT) && ((Hero) attacker).heroClass.base() != HeroClass.DUELIST){
				hitReasons.put(FloatingText.HIT_PRES, 1f + 0.1f * Dungeon.hero.pointsInTalent(Talent.PRECISE_ASSAULT));
			}
			if (attacker.buff(Talent.PreciseAssaultTracker.class) != null){
				hitReasons.put(FloatingText.HIT_PRES, Dungeon.hero.pointsInTalent(Talent.PRECISE_ASSAULT) == 2 ? 5f : 2f);
			}
		} else {
			if (attacker.buff(Momentum.class) != null
					&& attacker.buff(Momentum.class).freerunning()
					&& ((Hero)attacker).hasTalent(Talent.PROJECTILE_MOMENTUM)) {
				hitReasons.put(FloatingText.HIT_MOMEN, 1f + ((Hero) attacker).pointsInTalent(Talent.PROJECTILE_MOMENTUM) / 2f);
			}
		}

		//evasion reductions (always < 1)
		if (defender.buff(Hex.class) != null)                   hitReasons.put(FloatingText.HIT_HEX, 0.8f);
		if (defender.buff(Daze.class) != null)                  hitReasons.put(FloatingText.HIT_DAZE, 0.5f);
		if (RingOfEvasion.evasionMultiplier(defender) < 1)      hitReasons.put(FloatingText.HIT_EVA, RingOfEvasion.evasionMultiplier(defender));
		if (arm != null && arm.evasionFactor(defender, 100) < 100) {
			hitReasons.put(FloatingText.HIT_ARM, arm.evasionFactor(defender, 100) / 100f);
		}
		//hero specifically gets 1/2 eva when stunned, for mobs its a guaranteed hit
		if (defender.paralysed > 0)  {
			if (defender instanceof Hero)   hitReasons.put(FloatingText.HIT_SUPR, 0.5f);
			else                            return FloatingText.HIT_SUPR;
		}

		//sort from largest modifier to smallest one
		ArrayList<Integer> sortedReasons = new ArrayList<>(hitReasons.keySet());
		Collections.sort(sortedReasons, new Comparator<Integer>() {
			@Override
			public int compare(Integer a, Integer b) {
				float a1 = hitReasons.get(a) >= 1f ? hitReasons.get(a) : 1 / hitReasons.get(a);
				float b1 = hitReasons.get(b) >= 1f ? hitReasons.get(b) : 1 / hitReasons.get(b);
				return (int)Math.signum(b1 - a1);
			}
		});

		for (Integer reason : sortedReasons){
			if (hitReasons.get(reason) >= 1f) {
				accRoll /= hitReasons.get(reason);
			} else {
				defRoll /= hitReasons.get(reason);
			}
			if (accRoll < defRoll){
				return reason;
			}
		}
		return -1;
	}

	public static int missReason(Char attacker, float accRoll, Char defender, float defRoll){
		HashMap<Integer, Float> missReasons = new HashMap<>();

		//some guaranteed dodged first

		KindOfWeapon wep = null;
		if (attacker instanceof Hero) wep = ((Hero) attacker).belongings.attackingWeapon();
		if (attacker instanceof MirrorImage) wep = Dungeon.hero.belongings.weapon();
		if (attacker instanceof Statue) wep = ((Statue)attacker).weapon();

		Armor arm = null;
		if (defender instanceof Hero) arm = ((Hero) defender).belongings.armor();
		if (defender instanceof PrismaticImage) arm = Dungeon.hero.belongings.armor();
		if (defender instanceof ArmoredStatue) arm = ((ArmoredStatue)defender).armor();

		//evasion boosts (always > 1)
		float blessBoost = 1; //a few different sources contribute to this icon
		if (defender.buff(ChampionEnemy.class) != null
				&& defender.buff(ChampionEnemy.class).evasionAndAccuracyFactor() > 1){
			blessBoost *= defender.buff(ChampionEnemy.class).evasionAndAccuracyFactor();
		}
		if (defender.buff(Bless.class) != null) blessBoost *= 1.25f;
		if (Dungeon.hero.heroClass.base() != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.BLESS)
				&& defender.alignment == Char.Alignment.ALLY){
			// + 3%/5%
			blessBoost *= 1.01f + 0.02f*Dungeon.hero.pointsInTalent(Talent.BLESS);
		}
		if (blessBoost > 1f)                                    missReasons.put(FloatingText.MISS_BLS, blessBoost);
		if (FerretTuft.evasionMultiplier() > 1)                 missReasons.put(FloatingText.MISS_TUFT, FerretTuft.evasionMultiplier());
		if (RingOfEvasion.evasionMultiplier(defender) > 1)      missReasons.put(FloatingText.MISS_EVA, RingOfEvasion.evasionMultiplier(defender));
		if (defender.buff(Quarterstaff.DefensiveStance.class) != null)  missReasons.put(FloatingText.MISS_DEF, 3f);
		if (arm != null && arm.evasionFactor(defender, 100) > 100) {
			if (defender.buff(Momentum.class) != null){
				//this is cheating a little, as evasion aug gets wrapped into this too
				missReasons.put(FloatingText.MISS_RUN, arm.evasionFactor(defender, 100) / 100f);
			} else {
				missReasons.put(FloatingText.MISS_ARM, arm.evasionFactor(defender, 100) / 100f);
			}
		}

		//accuracy reductions (always < 1)
		if (wep != null && wep.accuracyFactor(attacker, defender) < 1){
			missReasons.put( FloatingText.MISS_WEP, wep.accuracyFactor(attacker, defender));
		}
		if (attacker.buff(Hex.class) != null)                   missReasons.put(FloatingText.MISS_HEX, 0.8f);
		if (attacker.buff(Daze.class) != null)                  missReasons.put(FloatingText.MISS_DAZE, 0.5f);
		if (RingOfAccuracy.accuracyMultiplier(attacker) < 1)    missReasons.put(FloatingText.MISS_ACC, RingOfAccuracy.accuracyMultiplier(attacker));

		//sort from largest modifier to smallest one
		ArrayList<Integer> sortedReasons = new ArrayList<>(missReasons.keySet());
		Collections.sort(sortedReasons, new Comparator<Integer>() {
			@Override
			public int compare(Integer a, Integer b) {
				float a1 = missReasons.get(a) >= 1f ? missReasons.get(a) : 1 / missReasons.get(a);
				float b1 = missReasons.get(b) >= 1f ? missReasons.get(b) : 1 / missReasons.get(b);
				return (int)Math.signum(b1 - a1);
			}
		});

		for (Integer reason : sortedReasons){
			if (missReasons.get(reason) >= 1f) {
				defRoll /= missReasons.get(reason);
			} else {
				accRoll /= missReasons.get(reason);
			}
			if (defRoll < accRoll){
				return reason;
			}
		}
		return -1;
	}
}
