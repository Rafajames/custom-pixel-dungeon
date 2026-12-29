package com.qsr.customspd.james.boss;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.TargetedCell;
import com.qsr.customspd.effects.particles.BlastParticle;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.ui.BossHealthBar;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Base dos chefes novos: força por nível, fase 2 na metade da vida, golpes marcados no chão um turno antes. */
public abstract class BossMob extends Mob {

	{
		properties.add(Property.BOSS);
		state = HUNTING;
		EXP = 20;
		maxLvl = 60;
	}

	public int tier = 0;
	public boolean phase2 = false;
	/** fase atual (1..3); chefes com três fases mudam aos 66% e 33% da vida */
	public int phase = 1;
	protected int turn = 0;
	/** casas marcadas para o próximo golpe e o tipo do golpe */
	protected ArrayList<Integer> pending = new ArrayList<>();
	protected int pendingType = 0;
	private boolean announced = false;
	/** o golpe só termina quando o desenho chega: quem liga isto em resolve() chama next() depois do dano */
	protected boolean holdTurn = false;

	/** força por região, igual aos chefes originais (Goo, Tengu, DM-300, Rei Anão, punhos do Yog) */
	private static final int[] DEFENSE = {8, 15, 15, 22, 20};
	private static final int[] ACCURACY = {10, 20, 20, 26, 36};
	private static final int[] DMG_MIN = {1, 6, 15, 15, 18};
	private static final int[] DMG_MAX = {8, 12, 25, 25, 36};
	private static final int[] ARMOR = {2, 5, 10, 10, 15};

	private int region() { return Math.max(0, Math.min(4, tier)); }

	private void stats() {
		defenseSkill = DEFENSE[region()];
		EXP = 10 + region() * 10;
	}

	/** cura por turno: no ritmo do Goo, crescendo por região */
	protected int regen() { return 1 + region(); }

	/** força: tier 0..4 e vida total */
	public void setup(int tier, int hp) {
		this.tier = tier;
		HP = HT = hp;
		stats();
	}

	public abstract String hint();
	public String hint2() { return null; }
	public String hint3() { return null; }

	/** true: fases aos 66% e 33% da vida (a sala muda a cada fase); false: só fase 2 na metade */
	protected boolean threePhases() { return false; }

	/** fase 3 (só nos chefes de três fases) */
	protected void onPhase3() {}

	@Override public int attackSkill(Char target) { return ACCURACY[region()]; }
	@Override public int damageRoll() { return Math.round(Random.NormalIntRange(DMG_MIN[region()], DMG_MAX[region()]) * damageMul()); }
	@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(0, ARMOR[region()]); }

	protected float damageMul() { return 1f; }

	/** multiplicador do dano recebido (0 = imune) */
	protected float takenMul(Object src) { return 1f; }

	@Override
	public void damage(int dmg, Object src) {
		if (dmg > 0 && !(src instanceof Hit)) {
			float mul = takenMul(src);
			if (mul <= 0) {
				if (sprite != null) sprite.showStatus(CharSprite.NEUTRAL, Tr.t("immune"));
				return;
			}
			dmg = Math.max(1, Math.round(dmg * mul));
		}
		super.damage(dmg, src);
		checkPhase();
	}

	protected void checkPhase() {
		if (!isAlive()) return;
		boolean three = threePhases();
		if (!phase2 && HP <= (three ? HT * 2 / 3 : HT / 2)) {
			phase2 = true;
			phase = 2;
			if (sprite != null) sprite.showStatus(CharSprite.NEGATIVE, Tr.t("FURY!"));
			String h = hint2();
			if (h != null) GLog.w(h);
			onPhase2();
		}
		if (three && phase == 2 && HP <= HT / 3) {
			phase = 3;
			if (sprite != null) sprite.showStatus(CharSprite.NEGATIVE, Tr.t("FURY!"));
			Camera.main.shake(3, 0.6f);
			String h = hint3();
			if (h != null) GLog.w(h);
			onPhase3();
		}
	}

	protected void onPhase2() {}

	@Override
	protected boolean act() {
		if (!announced && Dungeon.level.heroFOV[pos]) {
			announced = true;
			notice();
		}
		turn++;
		if (paralysed > 0) return super.act();
		if (!pending.isEmpty()) {
			ArrayList<Integer> cells = new ArrayList<>(pending);
			int type = pendingType;
			pending.clear();
			holdTurn = false;
			spend(TICK);
			resolve(type, cells);
			return !holdTurn;
		}
		if (Dungeon.hero != null && Dungeon.hero.isAlive() && special()) {
			spend(TICK);
			return true;
		}
		return super.act();
	}

	/** usado pelo teste automático */
	public boolean testAct() { return act(); }

	/** golpe especial do turno; true se gastou o turno */
	protected boolean special() { return false; }

	protected void resolve(int type, ArrayList<Integer> cells) {}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
			Sample.INSTANCE.play(Assets.Sounds.BOSS);
		}
	}

	protected void mark(ArrayList<Integer> cells, int type) {
		pending.clear();
		for (int c : cells) {
			if (!Dungeon.level.insideMap(c)) continue;
			pending.add(c);
			if (Dungeon.level.heroFOV[c]) GameScene.effect(new TargetedCell(c, 0xFF3300));
		}
		pendingType = type;
		Dungeon.hero.interrupt();
	}

	protected int hero() { return Dungeon.hero.pos; }

	protected boolean sees(int cell) {
		return new Ballistica(pos, cell, Ballistica.PROJECTILE).collisionPos == cell;
	}

	protected boolean heroInReach(int range) {
		return Dungeon.level.distance(pos, hero()) <= range && sees(hero()) && Dungeon.level.heroFOV[pos];
	}

	/** caminho em linha até bater em parede (o alvo não para o caminho) */
	protected ArrayList<Integer> line(int target, int range) {
		ArrayList<Integer> out = new ArrayList<>();
		Ballistica b = new Ballistica(pos, target, Ballistica.STOP_SOLID);
		for (int c : b.subPath(1, Math.min(range, b.dist))) {
			if (Dungeon.level.solid[c]) break;
			out.add(c);
		}
		return out;
	}

	protected static ArrayList<Integer> around(int cell, boolean withCenter) {
		ArrayList<Integer> out = new ArrayList<>();
		for (int s : withCenter ? PathFinder.NEIGHBOURS9 : PathFinder.NEIGHBOURS8) {
			int c = cell + s;
			if (Dungeon.level.insideMap(c) && !Dungeon.level.solid[c]) out.add(c);
		}
		return out;
	}

	/** dano em área: atinge quem não é aliado do chefe */
	protected void hit(ArrayList<Integer> cells, float mul, boolean fire) {
		for (int c : cells) {
			if (Dungeon.level.heroFOV[c]) CellEmitter.center(c).burst(BlastParticle.FACTORY, 5);
			if (fire && !Dungeon.level.water[c] && !Dungeon.level.solid[c]) GameScene.add(Blob.seed(c, 3, Fire.class));
			Char ch = Actor.findChar(c);
			if (ch != null && ch.alignment != alignment && ch != this) {
				ch.damage(Math.round(damageRoll() * mul), new Hit());
				if (ch == Dungeon.hero && !ch.isAlive()) {
					Dungeon.fail(getClass());
					GLog.n(Tr.t("You were defeated by ") + name() + ".");
				}
			}
		}
		Camera.main.shake(2, 0.3f);
	}

	/** empurra alguém para longe do chefe (como a varinha de onda de choque) */
	protected void push(Char ch, int power) {
		if (ch == null || !ch.isAlive() || ch.pos == pos) return;
		Ballistica line = new Ballistica(pos, ch.pos, Ballistica.STOP_TARGET);
		int idx = line.path.indexOf(ch.pos);
		if (idx < 1) return;
		int dir = ch.pos - line.path.get(idx - 1);
		Ballistica traj = new Ballistica(ch.pos, ch.pos + dir, Ballistica.MAGIC_BOLT);
		traj = new Ballistica(traj.sourcePos, traj.path.get(Math.min(traj.dist, traj.path.size() - 1)), Ballistica.MAGIC_BOLT);
		com.qsr.customspd.items.wands.WandOfBlastWave.throwChar(ch, traj, power, false, true, this);
	}

	/** pedras caem do teto perto de uma casa no próximo turno (o efeito do DM-300) */
	protected void rocksNear(int cell, int n, ArrayList<Integer> skip) {
		BossFloor f = floor();
		ArrayList<Integer> rocks = new ArrayList<>();
		for (int t = 0; t < 40 && rocks.size() < n; t++) {
			int c = cell + PathFinder.NEIGHBOURS8[Random.Int(8)] * Random.IntRange(1, 2);
			if (Dungeon.level.insideMap(c) && !Dungeon.level.solid[c] && (skip == null || !skip.contains(c)) && !rocks.contains(c)
					&& (f == null || f.inArena(c))) rocks.add(c);
		}
		if (!rocks.isEmpty()) com.qsr.customspd.actors.buffs.Buff.append(this, com.qsr.customspd.actors.mobs.DM300.FallingRockBuff.class, 1f).setRockPositions(rocks);
	}

	public static int freeNearPublic(int cell) { return freeNear(cell); }

	/** casa livre perto de outra */
	protected static int freeNear(int cell) {
		if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null) return cell;
		for (int r = 1; r < 6; r++) {
			ArrayList<Integer> c = new ArrayList<>();
			for (int i = 0; i < Dungeon.level.length(); i++) {
				if (Dungeon.level.distance(i, cell) == r && Dungeon.level.passable[i] && !Dungeon.level.solid[i] && Actor.findChar(i) == null) c.add(i);
			}
			if (!c.isEmpty()) return Random.element(c);
		}
		return -1;
	}

	protected int randomFloor(int minFromHero) {
		BossFloor f = floor();
		for (int t = 0; t < 200; t++) {
			int c = Random.Int(Dungeon.level.length());
			if (Dungeon.level.passable[c] && !Dungeon.level.solid[c] && !Dungeon.level.water[c] && Actor.findChar(c) == null
					&& (f == null || f.inArena(c)) && Dungeon.level.distance(c, hero()) >= minFromHero) return c;
		}
		return -1;
	}

	protected void blink(int cell) {
		if (cell < 0) return;
		com.qsr.customspd.items.scrolls.ScrollOfTeleportation.appear(this, cell);
	}

	protected void summon(Mob m, int near) {
		int c = freeNear(near);
		if (c < 0) return;
		m.pos = c;
		m.state = m.HUNTING;
		GameScene.add(m, 1f);
	}

	protected static BossFloor floor() {
		return Dungeon.level instanceof BossFloor ? (BossFloor) Dungeon.level : null;
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		BossFloor f = floor();
		if (f != null) f.onBossDeath(this);
	}

	@Override public float spawningWeight() { return 0; }
	@Override public boolean reset() { return true; }

	/** origem do dano dos golpes especiais (não passa pelos multiplicadores do chefe) */
	public static class Hit {}

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("tier", tier);
		b.put("phase2", phase2);
		b.put("phase", phase);
		b.put("turn", turn);
		b.put("announced", announced);
		int[] p = new int[pending.size()];
		for (int i = 0; i < p.length; i++) p[i] = pending.get(i);
		b.put("pending", p);
		b.put("pendingType", pendingType);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		tier = b.getInt("tier");
		stats();
		phase2 = b.getBoolean("phase2");
		phase = b.contains("phase") ? b.getInt("phase") : (phase2 ? 2 : 1);
		turn = b.getInt("turn");
		announced = b.getBoolean("announced");
		pending.clear();
		if (b.contains("pending")) for (int c : b.getIntArray("pending")) pending.add(c);
		pendingType = b.getInt("pendingType");
		BossHealthBar.assignBoss(this);
	}
}
