package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Chefe final em três fases. Persegue, cerca, investe, recua e prepara golpes. */
public class Guardian extends Mob {

	{
		spriteClass = GuardianSprite.class;
		properties.add(Property.BOSS);
		EXP = 0;
		state = HUNTING;
	}

	private int level = 30;
	private int phase = 1;
	private int turn = 0;
	/** casa marcada para o golpe preparado ou para a investida */
	private int marked = -1;
	private boolean charging = false;
	private int retreat = 0;

	@Override public String name() { return Tr.t("Aldric, the Fallen Knight"); }
	@Override public String description() { return Tr.t("The town guard, taken by the amulet's shadow: now a fallen knight with purple eyes. When an area is marked, get out of it."); }
	@Override public int attackSkill(Char target) { return 20 + level; }
	@Override public int damageRoll() { return Random.NormalIntRange(HT / 60 + level / 2, HT / 40 + level); }
	@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(0, level / 3); }

	/** o Cavaleiro Caído com a força do herói (vida = 6x a do herói, no mínimo 500) */
	public static Guardian create(Hero hero) {
		Guardian g = new Guardian();
		g.level = hero.lvl;
		g.HP = g.HT = Math.max(500, hero.HT * 6);
		g.defenseSkill = 10 + hero.lvl / 2;
		return g;
	}

	public static void summon(Hero hero, int near) {
		Guardian g = create(hero);
		int cell = freeCell(near, hero.pos, 4);
		if (cell < 0) return;
		g.pos = cell;
		GameScene.add(g);
		g.beckon(hero.pos);
		Fx.vortex(cell, 0x9944CC, 3f);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		GLog.n(Tr.t("Aldric, the Fallen Knight, emerges from the shadows!"));
	}

	private static int freeCell(int center, int avoid, int radius) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < Dungeon.level.length(); i++) {
			int d = Dungeon.level.distance(i, center);
			if (d >= 2 && d <= radius && Dungeon.level.passable[i] && Actor.findChar(i) == null
					&& Dungeon.level.distance(i, avoid) >= 2 && fightArea(i)) cells.add(i);
		}
		return cells.isEmpty() ? -1 : Random.element(cells);
	}

	/** no Santuário, tudo o que o Cavaleiro chama fica do lado de cá da barreira */
	private static boolean fightArea(int cell) {
		return !(Dungeon.level instanceof com.qsr.customspd.levels.Sanctum) || com.qsr.customspd.levels.Sanctum.fightCell(cell);
	}

	private boolean heroWithin(int cell, int radius) {
		return Dungeon.level.distance(Dungeon.hero.pos, cell) <= radius;
	}

	private void hurtHero(int dmg) {
		Dungeon.hero.damage(dmg, this);
		if (!Dungeon.hero.isAlive()) Dungeon.fail(getClass());
	}

	private int crystals() {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Crystal) n++;
		return n;
	}

	@Override
	protected boolean act() {
		if (!isAlive()) return super.act();
		Hero hero = Dungeon.hero;
		state = HUNTING;
		target = hero.pos;
		turn++;
		if (!com.qsr.customspd.ui.BossHealthBar.isAssigned()) com.qsr.customspd.ui.BossHealthBar.assignBoss(this);

		if (phase == 1 && HP <= HT * 2 / 3) {
			phase = 2;
			for (int i = 0; i < 3; i++) {
				int cell = freeCell(pos, hero.pos, 5);
				if (cell < 0) continue;
				Crystal c = new Crystal();
				c.pos = cell;
				c.HP = c.HT = Math.max(30, HT / 20);
				GameScene.add(c);
			}
			GLog.n(Tr.t("Three crystals appear and heal Aldric! Break the crystals."));
		} else if (phase == 2 && HP <= HT / 3) {
			phase = 3;
			baseSpeed = 1.5f;
			for (int i = 0; i < 3; i++) {
				int cell = freeCell(pos, hero.pos, 4);
				if (cell < 0) continue;
				ShadowSoldier s = new ShadowSoldier();
				s.pos = cell;
				s.power = level;
				s.HP = s.HT = 40 + level * 2;
				s.defenseSkill = level / 2;
				GameScene.add(s);
				s.beckon(hero.pos);
			}
			GLog.n(Tr.t("Aldric calls dark soldiers and becomes faster!"));
		}

		int healers = crystals();
		if (healers > 0 && HP < HT) HP = Math.min(HT, HP + healers * Math.max(1, HT / 200));

		if (paralysed > 0) {
			marked = -1;
			return super.act();
		}

		//executa o que foi preparado no turno anterior
		if (marked >= 0) {
			if (charging) {
				int cell = freeCell(marked, hero.pos, 3);
				if (heroWithin(marked, 0)) {
					hurtHero(damageRoll() * 3 / 2);
					GLog.n(Tr.t("The charge hit full force!"));
				}
				for (int step : PathFinder.NEIGHBOURS8) {
					if (Dungeon.level.passable[marked + step] && Actor.findChar(marked + step) == null) {
						cell = marked + step;
						break;
					}
				}
				if (cell >= 0) ScrollOfTeleportation.appear(this, cell);
				retreat = 2;
			} else {
				if (sprite instanceof GuardianSprite) ((GuardianSprite) sprite).slam();
				Fx.ring(marked, 0xFF3333, 1.5f);
				Camera.main.shake(4f, 0.3f);
				if (heroWithin(marked, 1)) hurtHero(damageRoll() * 2);
				retreat = 1;
			}
			marked = -1;
			spend(TICK);
			return true;
		}

		if (turn % 7 == 0) {
			charging = Dungeon.level.distance(pos, hero.pos) > 2;
			marked = charging ? hero.pos : pos;
			if (!charging) marked = hero.pos;
			Fx.vortex(marked, 0xFF3333, charging ? 0.8f : 1.5f);
			if (sprite != null) sprite.showStatus(0xFF3333, charging ? Tr.t("CHARGE!") : Tr.t("STRIKE!"));
			GLog.w(charging ? Tr.t("Aldric aims a charge: get out of the way!") : Tr.t("Aldric raises his greatsword: back away!"));
			spend(TICK);
			return true;
		}

		//de longe: onda de corte que voa até o herói
		if (!Dungeon.level.adjacent(pos, hero.pos) && Dungeon.level.distance(pos, hero.pos) <= 7 && turn % 4 == 2
				&& new Ballistica(pos, hero.pos, Ballistica.PROJECTILE).collisionPos == hero.pos) {
			GLog.w(Tr.t("Aldric unleashes a slashing wave!"));
			spend(TICK);
			if (sprite instanceof GuardianSprite && (sprite.visible || hero.sprite.visible)) {
				((GuardianSprite) sprite).wave(hero.pos, this);
				return false;
			}
			waveHit();
			return true;
		}

		if (phase == 3 && turn % 5 == 0) {
			Fx.ring(pos, 0x9944CC, 4f);
			if (heroWithin(pos, 4)) {
				if (sprite != null) sprite.parent.addToFront(new Lightning(pos, hero.pos, null));
				hurtHero(damageRoll() / 2);
			}
			spend(TICK);
			return true;
		}

		if (retreat > 0) {
			retreat--;
			int old = pos;
			if (getFurther(hero.pos)) {
				spend(1 / speed());
				return moveSprite(old, pos);
			}
		}

		//cerca o herói: às vezes muda de lado em vez de ficar parado
		if (Dungeon.level.adjacent(pos, hero.pos) && Random.Int(4) == 0) {
			ArrayList<Integer> sides = new ArrayList<>();
			for (int step : PathFinder.NEIGHBOURS8) {
				int c = pos + step;
				if (Dungeon.level.adjacent(c, hero.pos) && Dungeon.level.passable[c] && Actor.findChar(c) == null) sides.add(c);
			}
			if (!sides.isEmpty()) {
				int old = pos;
				move(Random.element(sides));
				spend(1 / speed());
				return moveSprite(old, pos);
			}
		}

		return super.act();
	}

	/** a onda acerta quem estiver no caminho até o herói */
	void waveHit() {
		Hero hero = Dungeon.hero;
		Ballistica path = new Ballistica(pos, hero.pos, Ballistica.PROJECTILE);
		Char hit = Actor.findChar(path.collisionPos);
		if (hit != null && hit != this && hit.alignment != alignment) {
			int dmg = damageRoll() * 3 / 4;
			if (hit == hero) {
				Camera.main.shake(3f, 0.3f);
				hurtHero(dmg);
			} else {
				hit.damage(dmg, this);
			}
		}
	}

	void waveDone() {
		waveHit();
		next();
	}

	/** golpe de espada pesado: a tela treme a cada acerto */
	@Override
	public int attackProc(Char enemy, int damage) {
		if (enemy == Dungeon.hero) Camera.main.shake(2f, 0.25f);
		return super.attackProc(enemy, damage);
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m instanceof Crystal || m instanceof ShadowSoldier) m.die(null);
		}
		Ending.state(Dungeon.hero).defeated = true;
		AldricBlade.drop(pos);
		if (Dungeon.level instanceof com.qsr.customspd.levels.Sanctum) Story.guardianFell();
		else GLog.p(Tr.t("Aldric has fallen. Speak to the Priestess."));
	}

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("level", level);
		b.put("phase", phase);
		b.put("turn", turn);
		b.put("marked", marked);
		b.put("charging", charging);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		level = b.getInt("level");
		phase = b.getInt("phase");
		turn = b.getInt("turn");
		marked = b.getInt("marked");
		charging = b.getBoolean("charging");
		if (phase == 3) baseSpeed = 1.5f;
		defenseSkill = 10 + level / 2;
	}

	public static class Crystal extends Mob {
		{
			spriteClass = FixedSprite.CrystalSprite.class;
			properties.add(Property.IMMOVABLE);
			EXP = 0;
			state = PASSIVE;
		}
		@Override public String name() { return Tr.t("Dark Crystal"); }
		@Override public String description() { return Tr.t("Heals the Guardian as long as it exists."); }
		@Override protected boolean act() { spend(TICK); return true; }
		@Override public void beckon(int cell) {}
	}

	public static class ShadowSoldier extends Mob {
		int power = 20;
		{
			spriteClass = FixedSprite.ShadowSoldierSprite.class;
			EXP = 0;
			state = HUNTING;
		}
		@Override public String name() { return Tr.t("Dark Soldier"); }
		@Override public String description() { return Tr.t("A shadow in the Guardian's service."); }
		@Override public int attackSkill(Char target) { return 15 + power; }
		@Override public int damageRoll() { return Random.NormalIntRange(power / 3 + 2, power / 2 + 8); }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("power", power); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); power = b.getInt("power"); defenseSkill = power / 2; }
	}
}
