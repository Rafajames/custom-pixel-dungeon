package com.qsr.customspd.james.boss;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.mobs.Crab;
import com.qsr.customspd.actors.mobs.Eye;
import com.qsr.customspd.actors.mobs.Golem;
import com.qsr.customspd.actors.mobs.Guard;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.actors.mobs.Scorpio;
import com.qsr.customspd.actors.mobs.Shaman;
import com.qsr.customspd.actors.mobs.Skeleton;
import com.qsr.customspd.actors.mobs.Spinner;
import com.qsr.customspd.actors.mobs.Warlock;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.modding.ModManager;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CrabSprite;
import com.qsr.customspd.sprites.EyeSprite;
import com.qsr.customspd.sprites.GolemSprite;
import com.qsr.customspd.sprites.GuardSprite;
import com.qsr.customspd.sprites.RatSprite;
import com.qsr.customspd.sprites.ScorpioSprite;
import com.qsr.customspd.sprites.ShamanSprite;
import com.qsr.customspd.sprites.SkeletonSprite;
import com.qsr.customspd.sprites.SpinnerSprite;
import com.qsr.customspd.sprites.WarlockSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Random;

/** Os 10 primeiros chefes desenhados viraram inimigos raros: mais fortes, sem coroa, e deixam um item bom. */
public class RareMobs {

	public static Mob maybe(Mob original) {
		if (Dungeon.levelName == null || Dungeon.level instanceof BossFloor || Dungeon.layout == null) return original;
		String wander = Bosses.wanderer(Dungeon.levelName);
		if (wander != null && Bosses.common(Dungeon.levelName) && Random.Int(100) < 8) return Wanderer.make(wander);
		if (!Bosses.common(Dungeon.levelName) || Random.Int(100) >= 3) return original;
		int region = Math.max(0, Math.min(4, (Dungeon.depth - 1) / 5));
		boolean first = Random.Int(2) == 0;
		Mob m;
		switch (region) {
			case 0: m = first || Dungeon.depth < com.qsr.customspd.james.NewMobs.CRAB_DEPTH ? new RatQueen() : new ArmoredCrab(); break;
			case 1: m = first ? new ChainWarden() : new BoneLord(); break;
			case 2: m = first ? new WebMatriarch() : new StormShaman(); break;
			case 3: m = first ? new BronzeColossus() : new DarkArchwarlock(); break;
			default: m = first ? new AbyssEye() : new HellScorpion(); break;
		}
		m.HT = m.HP = Math.round(m.HT * 1.6f);
		m.EXP *= 2;
		return m;
	}

	static void reward(Mob m) {
		if (Dungeon.hero == null) return;
		Item item = Generator.randomUsingDefaults(Random.element(new Generator.Category[]{Generator.Category.WEAPON, Generator.Category.ARMOR, Generator.Category.RING, Generator.Category.WAND}));
		item.cursed = false;
		item.upgrade();
		item.identify(false);
		Dungeon.level.drop(item, m.pos).sprite.drop();
		GLog.p(com.qsr.customspd.messages.Messages.capitalize(m.name()) + Tr.t(" dropped a good item!"));
	}

	public static class RatQueen extends Rat {
		{ spriteClass = RatQueenSprite.class; }
		private boolean called = false;
		@Override public String name() { return Tr.t("rat queen"); }
		@Override public String description() { return Tr.t("The queen of the rats. When wounded, she calls her brood."); }
		@Override public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!called && isAlive() && HP < HT / 2) {
				called = true;
				for (int i = 0; i < 2; i++) {
					int c = BossMob.freeNear(pos);
					if (c < 0) break;
					Rat r = new Rat();
					r.pos = c;
					r.state = r.HUNTING;
					GameScene.add(r, 1f);
				}
				GLog.w(Tr.t("The Rat Queen calls her brood!"));
			}
		}
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class ArmoredCrab extends Crab {
		{ spriteClass = TintCrab.class; }
		@Override public String name() { return Tr.t("armored crab"); }
		@Override public String description() { return Tr.t("Its thick shell absorbs a good part of each blow."); }
		@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(1, 5); }
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class ChainWarden extends Guard {
		{ spriteClass = TintGuard.class; }
		@Override public String name() { return Tr.t("chain jailer"); }
		@Override public String description() { return Tr.t("Pulls its prey with heavy chains."); }
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class BoneLord extends Skeleton {
		{ spriteClass = TintSkeleton.class; }
		private boolean raised = false;
		@Override public String name() { return Tr.t("lord of bones"); }
		@Override public String description() { return Tr.t("Raises a skeleton to fight by his side."); }
		@Override public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!raised && isAlive()) {
				raised = true;
				int c = BossMob.freeNear(pos);
				if (c >= 0) {
					Skeleton s = new Skeleton();
					s.pos = c;
					s.state = s.HUNTING;
					GameScene.add(s, 1f);
				}
			}
		}
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class WebMatriarch extends Spinner {
		{ spriteClass = TintSpinner.class; }
		@Override public String name() { return Tr.t("matriarch of webs"); }
		@Override public String description() { return Tr.t("Thicker webs and stronger venom."); }
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class StormShaman extends Shaman.BlueShaman {
		{ spriteClass = TintShaman.class; }
		@Override public String name() { return Tr.t("storm shaman"); }
		@Override public String description() { return Tr.t("Stronger lightning falls from his hands."); }
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class BronzeColossus extends Golem {
		{ spriteClass = TintGolem.class; }
		@Override public String name() { return Tr.t("bronze colossus"); }
		@Override public String description() { return Tr.t("Blows that can knock anyone down."); }
		@Override public int attackProc(Char enemy, int damage) {
			if (Random.Int(4) == 0) Buff.prolong(enemy, Paralysis.class, 1f);
			return super.attackProc(enemy, damage);
		}
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class DarkArchwarlock extends Warlock {
		{ spriteClass = TintWarlock.class; }
		@Override public String name() { return Tr.t("dark archwarlock"); }
		@Override public String description() { return Tr.t("An ancient warlock with heavier magic."); }
		@Override public int damageRoll() { return Math.round(super.damageRoll() * 1.2f); }
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class AbyssEye extends Eye {
		{ spriteClass = TintEye.class; }
		@Override public String name() { return Tr.t("eye of the abyss"); }
		@Override public String description() { return Tr.t("Charges a ray that pierces everything."); }
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class HellScorpion extends Scorpio {
		{ spriteClass = TintScorpio.class; }
		@Override public String name() { return Tr.t("infernal scorpio"); }
		@Override public String description() { return Tr.t("Leaves a trail of fire wherever it goes."); }
		@Override public void move(int step, boolean travelling) {
			int from = pos;
			super.move(step, travelling);
			if (from != pos && !Dungeon.level.water[from] && Random.Int(3) == 0) GameScene.add(Blob.seed(from, 2, Fire.class));
		}
		@Override public void die(Object cause) { reward(this); super.die(cause); }
	}

	public static class RatQueenSprite extends RatSprite {
		public RatQueenSprite() {
			super();
			texture(ModManager.INSTANCE.getModdedAssetFilePath("sprites/chars/james_rat_queen.png"));
			//texture() mostra a folha inteira; play(idle) sozinho não refaz o quadro (a animação já é a mesma)
			//e a folha toda aparecia no botão de ataque, embaixo da tela
			play(idle, true);
		}
	}

	public static class TintCrab extends CrabSprite {
		public TintCrab() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(1f, 0.92f, 0.88f); }
	}
	public static class TintGuard extends GuardSprite {
		public TintGuard() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.95f, 0.75f, 0.55f); }
	}
	public static class TintSkeleton extends SkeletonSprite {
		public TintSkeleton() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.98f, 0.96f, 0.9f); }
	}
	public static class TintSpinner extends SpinnerSprite {
		public TintSpinner() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.9f, 0.88f, 0.9f); }
	}
	public static class TintShaman extends ShamanSprite.Blue {
		public TintShaman() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.95f, 0.95f, 0.95f); }
	}
	public static class TintGolem extends GolemSprite {
		public TintGolem() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(1.15f, 1.02f, 0.75f); }
	}
	public static class TintWarlock extends WarlockSprite {
		public TintWarlock() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.95f, 0.8f, 0.8f); }
	}
	public static class TintEye extends EyeSprite {
		public TintEye() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(0.92f, 0.88f, 0.92f); }
	}
	public static class TintScorpio extends ScorpioSprite {
		public TintScorpio() { super(); resetColor(); }
		@Override public void resetColor() { super.resetColor(); hardlight(1f, 0.85f, 0.78f); }
	}

	/**
	 * Chefe que não repete como chefe: volta como inimigo forte (errante) na mini região onde ele se repetia.
	 * Mais fraco que na arena, sem sala, e deixa um item bom.
	 */
	public static class Wanderer extends Mob {
		{ HP = HT = 90; defenseSkill = 22; EXP = 25; maxLvl = 30; state = WANDERING; }
		public String kind = "demonio";
		public static Wanderer make(String kind) {
			Wanderer w = new Wanderer();
			w.setKind(kind);
			return w;
		}
		void setKind(String k) {
			kind = k;
			switch (k) {
				case "trevas": spriteClass = WanderSprites.Dark.class; flying = true; break;
				case "maquina": spriteClass = WanderSprites.Machine.class; properties.add(Property.INORGANIC); break;
				default: spriteClass = WanderSprites.Demon.class; properties.add(Property.DEMONIC); break;
			}
		}
		@Override public String name() {
			switch (kind) {
				case "trevas": return Tr.t("wandering lord of darkness");
				case "maquina": return Tr.t("damaged war machine");
				default: return Tr.t("wandering demon lord");
			}
		}
		@Override public String description() { return Tr.t("A boss that roams the floors, away from its room. Strong, but it drops a good item."); }
		@Override public int damageRoll() { return Random.NormalIntRange(16, 28); }
		@Override public int attackSkill(Char target) { return 36; }
		@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(0, 10); }
		@Override public void die(Object cause) { super.die(cause); reward(this); }
		@Override public void storeInBundle(com.watabou.utils.Bundle b) { super.storeInBundle(b); b.put("kind", kind); }
		@Override public void restoreFromBundle(com.watabou.utils.Bundle b) { super.restoreFromBundle(b); setKind(b.getString("kind")); }
	}

	public static class WanderSprites {
		public static class Demon extends BossSprites.DemonLord { public Demon() { super(); scale.set(0.85f); } }
		public static class Dark extends BossSprites.Werebat { public Dark() { super(); scale.set(1.1f); } }
		public static class Machine extends BossSprites.Tank { public Machine() { super(); scale.set(1f); } }
	}
}
