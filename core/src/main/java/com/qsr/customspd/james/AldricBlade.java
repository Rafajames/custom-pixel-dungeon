package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Bundle;

/**
 * Lâmina de Aldric: a espada do chefe final, a mesma desenhada na mão dele (aprovado pelo James em 12/12/2026).
 * Cai quando Aldric morre. Na volta no tempo vai junto: volta no +0 e sobe +1 a cada nível que o herói ganha,
 * até o nível que tinha antes mais 3. Pergaminhos de Melhoria continuam valendo por cima.
 */
public class AldricBlade extends Weapons.Base {

	public static final int DROP_LEVEL = 3, BONUS = 3;

	{
		image = GeneralAsset.JAMES_ALDRIC_BLADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.85f;
		tier = 5;
		unique = true;
	}

	/** até que nível ela ainda sobe sozinha com o herói (0 = não sobe) */
	public int target = 0;

	@Override String label() { return Tr.t("Aldric's blade"); }
	@Override String text() {
		String t = Tr.t("The sword of Sir Aldric, which he carried his whole life. The steel is dark, a purple groove glows down the middle and the golden guard is shaped like wings. It is the strongest weapon in the game.");
		if (target > level()) t += Tr.t("\n\nIt is growing along with you: +1 for every level you gain, up to +") + target + ".";
		return t;
	}
	@Override int color() { return 0x9A50E0; }
	@Override Weapons.Skill skill() { return Weapons.Skill.CLEAVE; }

	@Override boolean grows() { return false; }
	@Override public int STRReq(int lvl) { return 16; }
	@Override public int min(int lvl) { return 6 + lvl; }
	@Override public int max(int lvl) { return 32 + 6 * lvl; }

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Fx.burst(defender.pos, 0xB070FF, 5);
		return super.proc(attacker, defender, damage);
	}

	/** quando Aldric morre: só uma por herói */
	public static void drop(int pos) {
		if (Dungeon.hero == null || Dungeon.hero.belongings.getItem(AldricBlade.class) != null) return;
		AldricBlade b = new AldricBlade();
		for (int i = 0; i < DROP_LEVEL; i++) b.upgrade();
		b.identify();
		b.cursed = false;
		Dungeon.level.drop(b, pos).sprite.drop();
		GLog.p(Tr.t("Aldric's Blade fell to the ground."));
	}

	/** na volta no tempo: a espada nova começa no +0 e cresce até o nível antigo mais 3 */
	public static Item carry(Hero hero) {
		AldricBlade old = hero.belongings.getItem(AldricBlade.class);
		if (old == null) return null;
		AldricBlade b = new AldricBlade();
		b.target = Math.max(old.trueLevel(), old.target) + BONUS;
		b.enchantment = old.enchantment;
		b.identify();
		return b;
	}

	/** chamado quando o herói sobe de nível */
	public static void onLevelUp(Hero hero) {
		AldricBlade b = hero.belongings.getItem(AldricBlade.class);
		if (b == null || b.trueLevel() >= b.target) return;
		b.upgrade();
		GLog.p(Tr.t("Aldric's Blade grew with you: +") + b.trueLevel() + ".");
		updateQuickslot();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("target", target);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		target = bundle.getInt("target");
	}
}
