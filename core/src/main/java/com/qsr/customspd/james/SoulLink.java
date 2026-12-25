package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Hunger;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.messages.Tr;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

import kotlin.Pair;

/** Elo de Almas, o especial do Invocador (James, 24/12): os aliados à vista recebem o dano no lugar dele. */
public class SoulLink extends Buff implements SceneFx.Drawn {

	public static final int TURNS = 5;
	private static final String LEFT = "left";

	private int left;
	private SpecialFx.Chains chains;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	void set(int turns) {
		left = turns;
	}

	/** aliados que valem: a cópia, o companheiro do Sino e os servos */
	static boolean links(Char ch) {
		return ch instanceof PactCopy || ch instanceof Servant;
	}

	static ArrayList<Char> allies(Hero hero) {
		ArrayList<Char> list = new ArrayList<>();
		//a linha da tela também passa por aqui, a cada quadro (os fios de alma)
		for (Mob m : Hit.copy(Dungeon.level.mobs)) {
			if (links(m) && m.alignment == Char.Alignment.ALLY && m.isAlive() && Dungeon.level.heroFOV[m.pos]) list.add(m);
		}
		return list;
	}

	/** divide o dano do herói entre os aliados; devolve o que sobra para ele (tudo, se não houver aliado à vista) */
	public static int redirect(Hero hero, int dmg, Object src) {
		SoulLink link = hero.buff(SoulLink.class);
		if (link == null || dmg <= 0 || src instanceof Hunger) return dmg;
		ArrayList<Char> allies = allies(hero);
		if (allies.isEmpty()) return dmg;
		int share = (int) Math.ceil(dmg / (float) allies.size());
		for (Char ally : allies) {
			SpecialFx.passDamage(hero, ally);
			ally.damage(share, link);
		}
		return 0;
	}

	@Override
	public boolean act() {
		if (left-- <= 0) detach();
		spend(TICK);
		return true;
	}

	@Override
	public void fx(boolean on) {
		if (chains != null) chains.stop();
		chains = on ? SpecialFx.chains((Hero) target) : null;
	}

	@Override public Pair<Asset, Asset> icon() { return new Pair<>(GeneralAsset.BUFF_JAMES_SPECIAL_BOND, GeneralAsset.LARGE_BUFF_JAMES_SPECIAL_BOND); }
	@Override public String iconTextDisplay() { return Integer.toString(Math.max(0, left)); }
	@Override public String name() { return Tr.t("Soul Bond"); }
	@Override public String desc() { return Tr.t("The allies you can see take the damage in your place.\n\nTurns remaining: ") + Math.max(0, left) + "."; }

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LEFT, left);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		left = bundle.getInt(LEFT);
	}
}
