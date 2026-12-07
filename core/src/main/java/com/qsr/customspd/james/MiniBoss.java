package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Random;

/** Chefe a cada 5 andares: trava a descida e deixa um item raro. O do fim da região é o chefe original, mais forte. */
public class MiniBoss extends Buff {

	{ revivePersists = true; }

	@Override public kotlin.Pair<com.qsr.customspd.assets.Asset, com.qsr.customspd.assets.Asset> icon() { return BuffIndicator.CORRUPT; }
	@Override public String toString() { return "Chefe"; }
	@Override public String name() { return "Chefe"; }
	@Override public String desc() { return "Muito mais resistente. A descida fica fechada até ele cair. Deixa um item raro."; }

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

	/** andares 5, 10, 15... (os dos chefes de região ficam de fora) */
	static boolean bossFloor(String name) {
		int n = Floors.number(name);
		return n > 0 && n % 5 == 0 && Floors.common(name);
	}

	/** vida máxima por região, sempre abaixo do chefe que fecha a região (100, 200, 300, 300, 1000) */
	private static final int[] CAP = {80, 160, 240, 260, 500};

	public static void ensure(Level level, int heroPos) {
		if (!enabled || !bossFloor(Dungeon.levelName)) return;
		int bit = 1 << (Floors.number(Dungeon.levelName) / 5);
		Ending.State state = Ending.state(Dungeon.hero);
		if ((state.floorBosses & bit) != 0) return;
		Mob m = level.createMob();
		for (int tries = 0; tries < 500; tries++) {
			int cell = level.randomRespawnCell(m);
			if (cell < 0 || level.distance(cell, heroPos) < 8 || level.findMob(cell) != null) continue;
			m.pos = cell;
			int region = Math.max(0, Math.min(4, (Dungeon.depth - 1) / 5));
			m.HP = m.HT = Math.max(CAP[region] / 2, Math.min(CAP[region], m.HT * 6));
			level.mobs.add(m);
			Buff.affect(m, MiniBoss.class);
			state.floorBosses |= bit;
			GLog.n("Andar de chefe! A descida só abre quando você derrotá-lo.");
			return;
		}
	}

	/** ainda há um chefe vivo neste andar (um chefe dominado não conta) */
	public static boolean blocksExit() {
		for (Mob m : Dungeon.level.mobs) {
			if (m.isAlive() && m.alignment == com.qsr.customspd.actors.Char.Alignment.ENEMY
					&& m.buff(MiniBoss.class) != null) return true;
		}
		return false;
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
		for (Item drop : new Item[]{item, new Fragments().quantity(fragments)}) {
			Dungeon.level.drop(drop, cell).sprite.drop();
		}
		GLog.p("O chefe deixou um item raro!");
		//missão do Grande Cajado: o núcleo cai das cavernas em diante (ou do próximo, se o das cavernas já morreu)
		if (Dungeon.depth > 10 && Villager.staffQuestActive(Dungeon.hero)
				&& Dungeon.hero.belongings.getItem(ArcaneCore.class) == null) {
			Dungeon.level.drop(new ArcaneCore(), cell).sprite.drop();
			GLog.p("O chefe deixou cair um Núcleo Arcano!");
		}
	}

	/** o andar comum não ganha mais o chefe reforçado: agora há arenas */
	public static boolean enabled = false;
}
