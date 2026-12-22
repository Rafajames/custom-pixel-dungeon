package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.StatueSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/** Muralha de Pedra: blocos que ocupam a casa, não podem ser feridos e desmoronam depois. */
public class StoneWall extends NPC {

	private static final String TURNS = "turns";
	private int turns = 10;

	{
		spriteClass = StatueSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	static boolean raise(int from, int cell) {
		boolean any = false;
		for (int c : Fists.line(from, cell, 1)) {
			if (!Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
			StoneWall rock = new StoneWall();
			rock.pos = c;
			GameScene.add(rock);
			Fx.burst(c, 0xBB9966, 20);
			any = true;
		}
		if (any) Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		return any;
	}

	@Override
	protected boolean act() {
		if (turns-- <= 0) {
			Fx.burst(pos, 0xBB9966, 12);
			destroy();
			sprite.killAndErase();
			return true;
		}
		spend(TICK);
		return true;
	}

	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean interact(Char c) { return true; }
	@Override public String name() { return Tr.t("Stone Wall"); }
	@Override public String description() { return Tr.t("Stones raised from the ground. They block the way for a short time."); }

	@Override
	public CharSprite sprite() {
		CharSprite s = super.sprite();
		s.hardlight(0.8f, 0.65f, 0.45f);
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
