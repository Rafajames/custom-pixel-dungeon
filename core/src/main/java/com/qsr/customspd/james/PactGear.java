package com.qsr.customspd.james;

import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

/**
 * O que o herói deu para as cópias dele usarem. Fica com o herói, e não com a cópia, como a Rosa Seca guarda o
 * equipamento do Fantasminha: a cópia cai e a próxima já nasce equipada. Não aparece na tela.
 */
public class PactGear extends Buff {

	/** Ataque anda com o herói e luta; Defesa fica perto dele; Exploração anda sozinha */
	public enum Posture { ATTACK, DEFENSE, EXPLORE }

	/** o equipamento de uma cópia: arma OU varinha, e armadura */
	public static class Build implements Bundlable {
		MeleeWeapon weapon;
		DamageWand wand;
		Armor armor;
		Posture posture = Posture.EXPLORE;
		private float charging = 0;

		public MeleeWeapon weapon() { return weapon; }
		public DamageWand wand() { return wand; }
		public Armor armor() { return armor; }
		public Posture posture() { return posture; }

		public void weapon(MeleeWeapon w) { weapon = w; wand = null; }
		/** as cargas são as da própria varinha: enquanto está com a cópia, só ela gasta */
		public void wand(DamageWand w) { wand = w; weapon = null; charging = 0; }
		public void armor(Armor a) { armor = a; }
		public void posture(Posture p) { posture = p; }

		boolean canZap() { return wand != null && (wand.curCharges > 0 || Cheats.charges()); }
		void spendCharge() { if (!Cheats.charges()) wand.curCharges--; }

		private void recharge() {
			if (wand == null || wand.curCharges >= wand.maxCharges) return;
			charging++;
			if (charging < RECHARGE) return;
			charging = 0;
			wand.curCharges++;
		}

		private static final String WEAPON = "weapon", WAND = "wand", ARMOR = "armor", POSTURE = "posture", CHARGING = "charging";

		@Override
		public void storeInBundle(Bundle bundle) {
			if (weapon != null) bundle.put(WEAPON, weapon);
			if (wand != null) bundle.put(WAND, wand);
			if (armor != null) bundle.put(ARMOR, armor);
			bundle.put(POSTURE, posture.name());
			bundle.put(CHARGING, charging);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			if (bundle.contains(WEAPON)) weapon = (MeleeWeapon) bundle.get(WEAPON);
			if (bundle.contains(WAND)) wand = (DamageWand) bundle.get(WAND);
			if (bundle.contains(ARMOR)) armor = (Armor) bundle.get(ARMOR);
			posture = Posture.valueOf(bundle.getString(POSTURE));
			charging = bundle.getFloat(CHARGING);
		}
	}

	/** turnos para voltar uma carga da varinha que está com a cópia */
	static final int RECHARGE = 10;

	private final Build[] builds = new Build[PactCopy.MAX];

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
		for (int i = 0; i < builds.length; i++) builds[i] = new Build();
	}

	/** equipamento da cópia número i (0 ou 1) */
	public static Build of(Hero hero, int i) {
		PactGear gear = hero.buff(PactGear.class);
		if (gear == null) gear = Buff.affect(hero, PactGear.class);
		return gear.builds[i];
	}

	/** quantas cópias este herói pode ter equipadas: só o Doppelgänger chama duas */
	public static int slots(Hero hero) {
		return hero.subClass == HeroSubClass.DOPPELGANGER ? PactCopy.MAX : 1;
	}

	//nada tira o equipamento do herói
	@Override
	public void detach() {}

	@Override
	public boolean act() {
		for (Build b : builds) b.recharge();
		spend(TICK);
		return true;
	}

	private static final String BUILD = "build";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		for (int i = 0; i < builds.length; i++) bundle.put(BUILD + i, builds[i]);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		for (int i = 0; i < builds.length; i++) {
			if (bundle.contains(BUILD + i)) builds[i] = (Build) bundle.get(BUILD + i);
		}
	}
}
