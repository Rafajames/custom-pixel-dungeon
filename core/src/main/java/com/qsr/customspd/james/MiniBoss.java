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

import java.util.ArrayList;

/** Um inimigo muito mais forte em um andar de cada região; sempre deixa um item raro. */
public class MiniBoss extends Buff {

	{ revivePersists = true; }

	@Override public kotlin.Pair<com.qsr.customspd.assets.Asset, com.qsr.customspd.assets.Asset> icon() { return BuffIndicator.CORRUPT; }
	@Override public String toString() { return "Mini-chefe"; }
	@Override public String name() { return "Mini-chefe"; }
	@Override public String desc() { return "Muito mais resistente e forte. Deixa um item raro ao morrer."; }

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

	/** o andar sorteado de cada região (fixo pela semente da partida) */
	static String floorOf(int region) {
		ArrayList<String> list = new ArrayList<>();
		for (String name : Floors.path()) {
			if (Floors.common(name) && (Dungeon.layout.getDungeon().get(name).getDepth() - 1) / 5 == region) list.add(name);
		}
		if (list.isEmpty()) return null;
		//nunca logo no começo da região
		int from = list.size() / 3;
		return list.get(from + (int) (Math.abs(Dungeon.seed % 100003 + region * 31) % (list.size() - from)));
	}

	public static void ensure(Level level, int heroPos) {
		if (!Floors.common(Dungeon.levelName)) return;
		int region = (Dungeon.depth - 1) / 5;
		if (!Dungeon.levelName.equals(floorOf(region))) return;
		Ending.State state = Ending.state(Dungeon.hero);
		if ((state.miniBosses & (1 << region)) != 0) return;
		Mob m = level.createMob();
		for (int tries = 0; tries < 500; tries++) {
			int cell = level.randomRespawnCell(m);
			if (cell < 0 || level.distance(cell, heroPos) < 8 || level.findMob(cell) != null) continue;
			m.pos = cell;
			m.HP = m.HT = Math.max(60, m.HT * 6);
			level.mobs.add(m);
			Buff.affect(m, MiniBoss.class);
			state.miniBosses |= 1 << region;
			GLog.n("Você sente a presença de um mini-chefe neste andar.");
			return;
		}
	}

	public static void loot(Mob mob) {
		if (Dungeon.depth <= 5) Ending.state(Dungeon.hero).miniBosses |= Ending.FIRST_BOSS_DEAD;
		Generator.Category[] kinds = {Generator.Category.WEAPON, Generator.Category.ARMOR,
				Generator.Category.RING, Generator.Category.WAND};
		Item item = Generator.randomUsingDefaults(Random.element(kinds));
		item.cursed = false;
		item.upgrade();
		item.upgrade();
		item.identify(false);
		for (Item drop : new Item[]{item, new Fragments().quantity(5)}) {
			Dungeon.level.drop(drop, mob.pos).sprite.drop();
		}
		GLog.p("O mini-chefe deixou um item raro!");
		//missão do Grande Cajado: o núcleo cai das cavernas em diante (ou do próximo, se o das cavernas já morreu)
		if (Dungeon.depth > 10 && Villager.staffQuestActive(Dungeon.hero)
				&& Dungeon.hero.belongings.getItem(ArcaneCore.class) == null) {
			Dungeon.level.drop(new ArcaneCore(), mob.pos).sprite.drop();
			GLog.p("O mini-chefe deixou cair um Núcleo Arcano!");
		}
	}
}
