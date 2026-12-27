package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.DirectableAlly;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.GnollSprite;
import com.qsr.customspd.sprites.SkeletonSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/** Aliados que lutam ao lado do herói: esqueletos do Necromante e o companheiro do Invocador. */
public class Servant extends DirectableAlly {

	protected int power = 1;

	{
		spriteClass = SkeletonSprite.class;
		EXP = 0;
	}

	/** força do servo: nível do herói e nível da arma equipada */
	static int strength() {
		Object weapon = Dungeon.hero.belongings.weapon;
		int bonus = weapon instanceof com.qsr.customspd.items.weapon.Weapon
				? ((com.qsr.customspd.items.weapon.Weapon) weapon).buffedLvl() : 0;
		return Dungeon.hero.lvl + 2 * Math.max(0, bonus);
	}

	protected void grow(int power, int baseHp) {
		this.power = power;
		HP = HT = Math.max(1, Math.round((baseHp + 5 * power) * ClassEdge.SERVANT_HP));
		defenseSkill = 5 + power;
	}

	@Override public String name() { return Tr.t("skeleton servant"); }
	@Override public String description() { return Tr.t("A dead one raised to fight for you."); }
	@Override public int attackSkill(Char target) { return 10 + 2 * power; }
	@Override public int damageRoll() { return ClassTalents.allyDamage(roll()); }
	protected int roll() { return Random.NormalIntRange(1 + power / 8, 3 + power / 4); }

	/** Ossada: só quando alguém o derruba; ao dar lugar ao Cavaleiro (sem causa) não vale */
	@Override
	public void die(Object cause) {
		if (cause != null && !(this instanceof Companion)) ClassTalents.onBones(pos);
		super.die(cause);
	}
	@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(0, power / 2); }

	/** companheiro permanente do Sino dos Pactos */
	public static class Companion extends Servant {
		{ spriteClass = GnollSprite.class; }
		//os talentos do Necromante são dos mortos-vivos, não dele
		@Override public int damageRoll() { return roll(); }
		@Override public String name() { return Tr.t("pact companion"); }
		@Override public String description() { return Tr.t("Your faithful ally. Grows stronger along with you."); }
	}

	/** o Necromante já tem todos os aliados que consegue manter? */
	public static boolean full() {
		return count(Servant.class) + count(KnightServant.class) + count(Companion.class) + PactCopy.count() >= ClassEdge.NECRO_ALLIES;
	}

	/** o Cavaleiro toma o lugar de um esqueleto quando já há aliados demais */
	static void makeRoom() {
		if (!full()) return;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.getClass() == Servant.class) {
				mob.die(null);
				return;
			}
		}
	}

	public static int count(Class<? extends Servant> type) {
		int n = 0;
		for (Object mob : Dungeon.level.mobs) {
			if (mob.getClass() == type) n++;
		}
		return n;
	}

	/** chama um servo numa casa livre ao lado do herói */
	public static boolean raise(Servant servant, int sizeBonus) {
		for (int step : PathFinder.NEIGHBOURS8) {
			int cell = Dungeon.hero.pos + step;
			if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null) {
				servant.grow(strength() + sizeBonus, servant instanceof Companion ? 30 : 12);
				servant.pos = cell;
				GameScene.add(servant);
				ClassTalents.onAlly(servant);
				ScrollOfTeleportation.appear(servant, cell);
				Dungeon.level.occupyCell(servant);
				Fx.vortex(cell, 0x66FFAA, 1.2f);
				return true;
			}
		}
		return false;
	}

	private static final String POWER = "power";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(POWER, power);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		power = bundle.getInt(POWER);
		defenseSkill = 5 + power;
	}
}
