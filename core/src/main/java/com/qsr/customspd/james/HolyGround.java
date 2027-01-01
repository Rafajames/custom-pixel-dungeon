package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import kotlin.Pair;

/** Solo Sagrado: área 3x3 fixa que cura o herói dentro dela e queima mortos-vivos e demônios. */
public class HolyGround extends Buff {

	private static final String CENTER = "center";
	private static final String FLOOR = "floor";
	private static final String TURNS = "turns";
	private int center, turns;
	private String floor = "";

	{
		type = buffType.POSITIVE;
	}

	static void create(Hero hero) {
		HolyGround ground = Buff.affect(hero, HolyGround.class);
		ground.center = hero.pos;
		ground.floor = Dungeon.levelName;
		ground.turns = 10;
	}

	@Override
	public boolean act() {
		if (turns-- <= 0 || !floor.equals(Dungeon.levelName)) {
			detach();
			return true;
		}
		Hero hero = Dungeon.hero;
		for (int n : PathFinder.NEIGHBOURS9) {
			if (!Dungeon.level.solid[center + n]) Fx.burst(center + n, 0xFFEE88, 3);
		}
		int w = Dungeon.level.width();
		if (Math.abs(target.pos % w - center % w) <= 1 && Math.abs(target.pos / w - center / w) <= 1) {
			int heal = Math.min(target.HT - target.HP, 2 + hero.lvl / 5);
			if (heal > 0) {
				target.HP += heal;
				target.sprite.showStatusWithIcon(0x00FF00, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
			}
		}
		for (Char ch : Hit.enemiesNear(center, 1)) {
			if (Char.hasProp(ch, Char.Property.UNDEAD) || Char.hasProp(ch, Char.Property.DEMONIC)) {
				Fx.burst(ch.pos, 0xFFFFFF, 12);
				ch.damage(4 + hero.lvl, Fists.of(hero));
			}
		}
		spend(TICK);
		return true;
	}

	@Override public Pair<Asset, Asset> icon() { return BuffIndicator.BLESS; }
	@Override public String name() { return Tr.t("Hallowed Ground"); }
	@Override public String desc() { return Tr.t("The consecrated ground heals you.\n\nTurns remaining: ") + turns + "."; }

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CENTER, center);
		bundle.put(FLOOR, floor);
		bundle.put(TURNS, turns);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		center = bundle.getInt(CENTER);
		floor = bundle.getString(FLOOR);
		turns = bundle.getInt(TURNS);
	}
}
