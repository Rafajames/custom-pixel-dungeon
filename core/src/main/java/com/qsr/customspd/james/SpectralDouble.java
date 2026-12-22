package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.MirrorImage;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

/** Duplo Espectral: cópia visível do herói que atrai os inimigos e some depois de um tempo. */
public class SpectralDouble extends MirrorImage {

	private static final String TURNS = "turns";
	private int turns = 12;

	static boolean create(com.qsr.customspd.actors.hero.Hero hero) {
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = hero.pos + n;
			if (!Dungeon.level.passable[cell] || Actor.findChar(cell) != null) continue;
			SpectralDouble copy = new SpectralDouble();
			copy.duplicate(hero);
			MirrorInvis hidden = copy.buff(MirrorInvis.class);
			if (hidden != null) hidden.detach();
			copy.HP = copy.HT = 15 + hero.lvl * 3;
			copy.pos = cell;
			GameScene.add(copy);
			ClassTalents.onAlly(copy);
			ScrollOfTeleportation.appear(copy, cell);
			Dungeon.level.occupyCell(copy);
			Fx.vortex(cell, 0xAAEEFF, 1.5f);
			copy.lure();
			return true;
		}
		return false;
	}

	/** os inimigos que o herói vê passam a atacar a cópia */
	private void lure() {
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[mob.pos]) mob.aggro(this);
		}
	}

	@Override
	protected boolean act() {
		if (turns-- <= 0) {
			die(null);
			return true;
		}
		lure();
		return super.act();
	}

	@Override public String name() { return Tr.t("Spectral Double"); }
	@Override public String description() { return Tr.t("A reflection of you that draws the enemies' attention."); }

	@Override
	public CharSprite sprite() {
		CharSprite s = super.sprite();
		s.alpha(0.6f);
		return s;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TURNS, turns);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		turns = bundle.getInt(TURNS);
	}
}
