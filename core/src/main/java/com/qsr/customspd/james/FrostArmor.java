package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.utils.Random;

public class FrostArmor extends Armor {

	{
		image = GeneralAsset.JAMES_ARMOR_FROST;
		levelKnown = true;
		cursedKnown = true;
	}

	public FrostArmor() {
		super(4);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);
		if (defender.buff(MagicImmune.class) != null) return damage;
		if (attacker.isAlive() && Random.Int(100) < 25) {
			Buff.affect(attacker, Frost.class, 3f);
			Fx.burst(attacker.pos, 0xBBEEFF, 20);
		}
		return damage;
	}

	@Override
	public String name() {
		String name = Tr.t("frost armor");
		return glyph != null && (cursedKnown || !glyph.curse()) ? glyph.name(name) : name;
	}

	@Override public String desc() { return Tr.t("Those who strike it may be frozen."); }

	@Override
	public ItemSprite.Glowing glowing() {
		return glyph != null ? super.glowing() : new ItemSprite.Glowing(0x7FD0FF, 3f);
	}
}
