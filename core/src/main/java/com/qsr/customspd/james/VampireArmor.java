package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.utils.Random;

public class VampireArmor extends Armor {

	{
		image = GeneralAsset.JAMES_ARMOR_VAMPIRE;
		levelKnown = true;
		cursedKnown = true;
	}

	public VampireArmor() {
		super(4);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);
		if (defender.buff(MagicImmune.class) != null) return damage;
		if (damage > 0 && defender.HP < defender.HT && Random.Int(100) < 30) {
			int heal = Math.min(defender.HT - defender.HP, Math.max(1, damage / 2));
			defender.HP += heal;
			defender.sprite.showStatusWithIcon(0x00FF00, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
			Fx.vortex(defender.pos, 0xCC2233, 1f);
		}
		return damage;
	}

	@Override
	public String name() {
		String name = Tr.t("vampiric armor");
		return glyph != null && (cursedKnown || !glyph.curse()) ? glyph.name(name) : name;
	}

	@Override public String desc() { return Tr.t("Part of the hits you take returns health to you."); }

	@Override
	public ItemSprite.Glowing glowing() {
		return glyph != null ? super.glowing() : new ItemSprite.Glowing(0xCC2233, 3f);
	}
}
