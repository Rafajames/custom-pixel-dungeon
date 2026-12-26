package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Random;

/**
 * Marca de chefe e o prêmio dos chefes (arenas, missões e chefes de região).
 * O chefe reforçado nos andares comuns foi desligado quando vieram as arenas; a marca fica para saves antigos.
 */
public class MiniBoss extends Buff {

	{ revivePersists = true; }

	@Override public kotlin.Pair<com.qsr.customspd.assets.Asset, com.qsr.customspd.assets.Asset> icon() { return BuffIndicator.CORRUPT; }
	@Override public String toString() { return Tr.t("Boss"); }
	@Override public String name() { return Tr.t("Boss"); }
	@Override public String desc() { return Tr.t("Much tougher. Drops a rare item."); }

	@Override
	public void fx(boolean on) {
		if (target.sprite == null) return;
		if (on) target.sprite.aura(0xAA1122);
		else target.sprite.clearAura();
	}

	private boolean announced = false;

	@Override public boolean act() {
		if (Dungeon.level != null && target.pos >= 0 && target.pos < Dungeon.level.length() && Dungeon.level.heroFOV[target.pos]) {
			if (!announced) {
				announced = true;
				Fx.bossEntrance(target);
			}
			Fx.bossAura(target);
		}
		spend(TICK);
		return true;
	}

	@Override
	public void storeInBundle(com.watabou.utils.Bundle b) {
		super.storeInBundle(b);
		b.put("announced", announced);
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle b) {
		super.restoreFromBundle(b);
		announced = b.getBoolean("announced");
	}

	public static void loot(Mob mob) {
		bossLoot(mob.pos, 2, 5);
	}

	/** item raro com melhorias e fragmentos; usado pelos chefes de andar */
	public static void bossLoot(int cell, int upgrades, int fragments) {
		if (Dungeon.depth <= 5) Ending.state(Dungeon.hero).miniBosses |= Ending.FIRST_BOSS_DEAD;
		Generator.Category[] kinds = {Generator.Category.WEAPON, Generator.Category.ARMOR,
				Generator.Category.RING, Generator.Category.WAND};
		Item item = Generator.randomUsingDefaults(Random.element(kinds));
		item.cursed = false;
		for (int i = 0; i < upgrades; i++) item.upgrade();
		item.identify(false);
		for (Item drop : new Item[]{item, new Fragments(Fragments.kindOf(item)).quantity(fragments)}) {
			Dungeon.level.drop(drop, cell).sprite.drop();
		}
		GLog.p(Tr.t("The boss dropped a rare item!"));
		//missão do Grande Cajado: o núcleo cai das cavernas em diante (ou do próximo, se o das cavernas já morreu)
		if (Dungeon.depth > 10 && Villager.staffQuestActive(Dungeon.hero)
				&& Dungeon.hero.belongings.getItem(ArcaneCore.class) == null) {
			Dungeon.level.drop(new ArcaneCore(), cell).sprite.drop();
			GLog.p(Tr.t("The boss dropped an Arcane Core!"));
		}
	}

}
