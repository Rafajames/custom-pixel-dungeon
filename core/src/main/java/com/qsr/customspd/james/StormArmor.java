package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.effects.Lightning;
import com.watabou.noosa.audio.Sample;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.utils.Random;

public class StormArmor extends Armor {

	{
		image = GeneralAsset.JAMES_ARMOR_STORM;
		levelKnown = true;
		cursedKnown = true;
	}

	public StormArmor() {
		super(4);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = super.proc(attacker, defender, damage);
		if (defender.buff(MagicImmune.class) != null) return damage;
		if (Random.Int(100) < 25) {
			for (Char ch : Hit.enemiesNear(defender.pos, 2)) {
				Lightning.nextPower = Lightning.powerFor(buffedLvl());
				defender.sprite.parent.addToFront(new Lightning(defender.pos, ch.pos, null));
				ch.damage(Random.NormalIntRange(4 + Dungeon.scalingDepth() / 2, 8 + Dungeon.scalingDepth()), this);
			}
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		}
		return damage;
	}

	@Override
	public String name() {
		String name = Tr.t("Storm Armor");
		return glyph != null && (cursedKnown || !glyph.curse()) ? glyph.name(name) : name;
	}

	@Override public String desc() { return Tr.t("When you are hit, it may release lightning at all nearby enemies."); }

	@Override
	public ItemSprite.Glowing glowing() {
		return glyph != null ? super.glowing() : new ItemSprite.Glowing(0xFFD84A, 3f);
	}
}
