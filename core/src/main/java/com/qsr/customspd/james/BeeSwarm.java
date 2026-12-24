package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import kotlin.Pair;

/** Enxame, o especial da Druida (James, 24/12): abelhas bem pequenas ferroam um inimigo; se ele cai, vão para o próximo. */
public class BeeSwarm extends Buff {

	private static final int TURNS = 5, JUMP = 6;
	/** cada turno vale isto de uma pedrinha: nos 5 turnos, o dobro dela */
	private static final float STING = 0.4f;
	private static final String LEFT = "left", PREY = "prey", LAST = "last";

	private int left = TURNS, prey, last;
	private SpecialFx.Bees bees;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	static void release(Hero hero, Char enemy) {
		BeeSwarm s = new BeeSwarm();
		s.prey = enemy.id();
		s.last = enemy.pos;
		s.attachTo(hero);
	}

	/** a presa viva; senão o inimigo à vista mais perto de onde ela caiu */
	Char prey() {
		Actor a = Actor.findById(prey);
		if (a instanceof Char && ((Char) a).isAlive() && ((Char) a).alignment == Char.Alignment.ENEMY) return (Char) a;
		Char best = null;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment != Char.Alignment.ENEMY || !m.isAlive() || !Dungeon.level.heroFOV[m.pos]) continue;
			int d = Dungeon.level.distance(last, m.pos);
			if (d <= JUMP && (best == null || d < Dungeon.level.distance(last, best.pos))) best = m;
		}
		if (best != null) prey = best.id();
		return best;
	}

	@Override
	public boolean act() {
		Char ch = left > 0 ? prey() : null;
		if (ch == null) {
			detach();
			spend(TICK);
			return true;
		}
		left--;
		last = ch.pos;
		Slingshot sling = ((Hero) target).belongings.getItem(Slingshot.class);
		int dmg = sling == null ? 1 : Math.max(1, Math.round(sling.damageRoll(target) * STING));
		ch.damage(dmg, this);
		if (ch.sprite != null && Dungeon.level.heroFOV[ch.pos]) {
			ch.sprite.flash();
			Sample.INSTANCE.play(Assets.Sounds.BEE, 0.6f, Random.Float(1.2f, 1.5f));
		}
		if (bees != null) bees.follow(prey());
		spend(TICK);
		return true;
	}

	@Override
	public void fx(boolean on) {
		if (bees != null) bees.leave();
		bees = on ? SpecialFx.bees((Hero) target, prey()) : null;
	}

	@Override public Pair<Asset, Asset> icon() { return BuffIndicator.THORNS; }
	@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.8f, 0.1f); }
	@Override public String iconTextDisplay() { return Integer.toString(left); }
	@Override public String name() { return Tr.t("Swarm"); }
	@Override public String desc() { return Tr.t("Your bees are stinging an enemy.\n\nTurns remaining: ") + left + "."; }

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LEFT, left);
		bundle.put(PREY, prey);
		bundle.put(LAST, last);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		left = bundle.getInt(LEFT);
		prey = bundle.getInt(PREY);
		last = bundle.getInt(LAST);
	}
}
