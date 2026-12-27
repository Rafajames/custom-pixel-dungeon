package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.mobs.Brute;
import com.qsr.customspd.actors.mobs.Crab;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Monk;
import com.qsr.customspd.actors.mobs.Scorpio;
import com.qsr.customspd.actors.mobs.Skeleton;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.BruteSprite;
import com.qsr.customspd.sprites.CrabSprite;
import com.qsr.customspd.sprites.MonkSprite;
import com.qsr.customspd.sprites.ScorpioSprite;
import com.qsr.customspd.sprites.SkeletonSprite;
import com.watabou.utils.Random;

/** Cinco inimigos novos, um por região, com cor própria. */
public class NewMobs {

	/** a Besta Tóxica e o Caranguejo Couraçado são caranguejos do Shattered, que lá só vêm do 3º andar em diante */
	public static final int CRAB_DEPTH = 3;

	public static Mob maybe(Mob original) {
		if (Dungeon.depth < CRAB_DEPTH) return original;
		if (Dungeon.levelName == null || !Floors.common(Dungeon.levelName) || Random.Int(100) >= 12) return original;
		return of((Dungeon.depth - 1) / 5);
	}

	public static Mob of(int region) {
		switch (region) {
			case 0: return new ToxicFrog();
			case 1: return new Jailer();
			case 2: return new RockWorm();
			case 3: return new FrostMonk();
			default: return new Devourer();
		}
	}

	public static class ToxicFrog extends Crab {
		{ spriteClass = FrogSprite.class; }
		@Override public String name() { return Tr.t("toxic beast"); }
		@Override public String description() { return Tr.t("When it dies, it bursts into a cloud of toxic gas."); }
		@Override public void die(Object cause) {
			GameScene.add(Blob.seed(pos, 60, ToxicGas.class));
			super.die(cause);
		}
	}

	public static class Jailer extends Skeleton {
		{ spriteClass = JailerSprite.class; }
		@Override public String name() { return Tr.t("burning jailer"); }
		@Override public String description() { return Tr.t("His bones burn. His hits can set you on fire."); }
		@Override public int attackProc(Char enemy, int damage) {
			if (Random.Int(3) == 0) Buff.affect(enemy, Burning.class).reignite(enemy);
			return super.attackProc(enemy, damage);
		}
	}

	public static class RockWorm extends Brute {
		{ spriteClass = WormSprite.class; }
		@Override public String name() { return Tr.t("rockbreaker"); }
		@Override public String description() { return Tr.t("Hits so hard that it can stun."); }
		@Override public int attackProc(Char enemy, int damage) {
			if (Random.Int(5) == 0) Buff.prolong(enemy, Paralysis.class, 1f);
			return super.attackProc(enemy, damage);
		}
	}

	public static class FrostMonk extends Monk {
		{ spriteClass = FrostSprite.class; }
		@Override public String name() { return Tr.t("frost monk"); }
		@Override public String description() { return Tr.t("His touch freezes the muscles."); }
		@Override public int attackProc(Char enemy, int damage) {
			if (Random.Int(3) == 0) Buff.prolong(enemy, Chill.class, 3f);
			return super.attackProc(enemy, damage);
		}
	}

	public static class Devourer extends Scorpio {
		{ spriteClass = DevourerSprite.class; }
		@Override public String name() { return Tr.t("devourer"); }
		@Override public String description() { return Tr.t("Recovers health from what it tears off you."); }
		@Override public int attackProc(Char enemy, int damage) {
			HP = Math.min(HT, HP + damage / 2);
			return super.attackProc(enemy, damage);
		}
	}

	public static class FrogSprite extends CrabSprite {
		public FrogSprite() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.4f, 1f, 0.3f); }
	}

	public static class JailerSprite extends SkeletonSprite {
		public JailerSprite() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(1f, 0.5f, 0.25f); }
	}

	public static class WormSprite extends BruteSprite {
		public WormSprite() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.75f, 0.65f, 0.55f); }
	}

	public static class FrostSprite extends MonkSprite {
		public FrostSprite() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.45f, 0.75f, 1f); }
	}

	public static class DevourerSprite extends ScorpioSprite {
		public DevourerSprite() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.85f, 0.3f, 0.9f); }
	}
}
