package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.artifacts.Artifact;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Tesouro do Berserker Elemental: muda de elemento, ajuda nos golpes e explode quando carregado. */
public class ElementalOrb extends Artifact {

	private static final String AC_TUNE = "TUNE";
	private static final String AC_BURST = "BURST";
	private static final String ELEMENT = "element";
	private static final int COST = 50;
	private static final String[] NAMES = {Tr.n("Fire"), Tr.n("Ice"), Tr.n("Lightning")};

	private int element = 0;

	{
		image = GeneralAsset.JAMES_ORB_FIRE;
		levelCap = 10;
		charge = 100;
		chargeCap = 100;
		unique = true;
		defaultAction = AC_BURST;
	}

	@Override
	public Asset image() {
		return element == 0 ? GeneralAsset.JAMES_ORB_FIRE
				: element == 1 ? GeneralAsset.JAMES_ORB_ICE : GeneralAsset.JAMES_ORB_BOLT;
	}

	@Override public String name() { return Tr.t("orb of elements"); }

	@Override
	public String desc() {
		return Tr.t("Attuned to: ") + Tr.t(NAMES[element]) + Tr.t(".\n\nWhile equipped, your hits have a ") + chance()
				+ Tr.t("% chance to apply the element. RELEASE spends ") + COST + Tr.t("% of the charge on an explosion around you. TUNE changes the element without taking a turn. The more it is used, the stronger it gets.");
	}

	private int chance() { return 10 + 2 * level(); }

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && !cursed) {
			actions.add(AC_BURST);
			actions.add(AC_TUNE);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_BURST.equals(action)) return Tr.t("RELEASE");
		if (AC_TUNE.equals(action)) return Tr.t("TUNE");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_BURST.equals(action) && !AC_TUNE.equals(action)) return;
		if (!isEquipped(hero)) {
			GLog.w(Tr.t("Equip the orb first."));
		} else if (hero.buff(MagicImmune.class) != null || cursed) {
			GLog.w(Tr.t("The orb doesn't respond."));
		} else if (AC_TUNE.equals(action)) {
			element = (element + 1) % NAMES.length;
			GLog.i(Tr.t("Orb attuned to ") + Tr.t(NAMES[element]) + ".");
			updateQuickslot();
		} else if (com.qsr.customspd.james.Phasing.blocks(hero)) {
			return;
		} else if (charge < COST) {
			GLog.w(Tr.t("The orb needs ") + COST + Tr.t("% charge."));
		} else {
			burst(hero);
		}
	}

	private void apply(Char ch) {
		if (element == 0) Buff.affect(ch, Burning.class).reignite(ch);
		else if (element == 1) Buff.affect(ch, Frost.class, 4f);
		else Buff.prolong(ch, Paralysis.class, 2f);
	}

	private int color() { return element == 0 ? 0xFF6600 : element == 1 ? 0x99EEFF : 0xFFFF55; }

	private void burst(Hero hero) {
		if (!Cheats.charges()) charge -= COST;
		hero.sprite.operate(hero.pos);
		Fx.ring(hero.pos, color(), 2.5f);
		Camera.main.shake(4f, 0.4f);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		for (Char ch : Hit.enemiesNear(hero.pos, 2)) {
			if (!Dungeon.level.heroFOV[ch.pos]) continue;
			Fx.burst(ch.pos, color(), 20);
			ch.damage(Random.NormalIntRange(4 + hero.lvl, 8 + 2 * hero.lvl) + 3 * level(), this);
			if (ch.isAlive()) apply(ch);
		}
		//a cada dois usos o orbe sobe um nível
		if (++exp >= 2 && level() < levelCap) {
			exp = 0;
			upgrade();
			GLog.p(Tr.t("The orb grew stronger!"));
		}
		updateQuickslot();
		hero.spendAndNext(1f);
	}

	/** efeito passivo nos golpes comuns */
	public static void onHit(Hero hero, Char enemy) {
		ElementalOrb orb = null;
		if (hero.belongings.artifact instanceof ElementalOrb) orb = (ElementalOrb) hero.belongings.artifact;
		else if (hero.belongings.misc instanceof ElementalOrb) orb = (ElementalOrb) hero.belongings.misc;
		if (orb == null || orb.cursed || Random.Int(100) >= orb.chance()) return;
		orb.apply(enemy);
		Fx.burst(enemy.pos, orb.color(), 8);
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Recharge();
	}

	@Override
	public void charge(Hero target, float amount) {
		if (charge < chargeCap && !cursed) {
			gain(4 * amount);
		}
	}

	private void gain(float amount) {
		partialCharge += amount;
		while (partialCharge >= 1 && charge < chargeCap) {
			partialCharge--;
			charge++;
		}
		if (charge >= chargeCap) partialCharge = 0;
		updateQuickslot();
	}

	public class Recharge extends ArtifactBuff {
		@Override
		public boolean act() {
			if (charge < chargeCap && !cursed && target.buff(MagicImmune.class) == null) {
				gain(1f + 0.1f * level());
			}
			spend(TICK);
			return true;
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ELEMENT, element);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		element = bundle.getInt(ELEMENT);
	}
}
