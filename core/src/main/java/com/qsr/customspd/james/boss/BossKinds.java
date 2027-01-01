package com.qsr.customspd.james.boss;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Terror;
import com.qsr.customspd.actors.mobs.Bat;
import com.qsr.customspd.actors.mobs.Mimic;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.actors.mobs.Skeleton;
import com.qsr.customspd.actors.mobs.Wraith;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.FlameParticle;
import com.qsr.customspd.effects.particles.ShadowParticle;
import com.qsr.customspd.items.Gold;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Os 17 chefes novos e o jeito de vencer cada um. */
public class BossKinds {

	static final int LEAP = 1, BREATH = 2, CANNON = 3, CHARGE = 4, BURST = 5, CEILING = 6, HEAVY = 7, FLOOD = 8;

	// ================= REGIÃO =================

	public static class LizardKing extends BossMob {
		{ spriteClass = BossSprites.Lizard.class; }
		private int diveCd = 6, floodCd = 9;
		@Override public String name() { return Tr.t("Lizard King"); }
		@Override public String description() { return Tr.t("Dives into the lakes to heal. Each lever drains the lake in its corner for a while."); }
		@Override public String hint() { return Tr.t("The Lizard King dives into the lakes to heal. Pull the lever in that lake's corner to drain it. The water returns after a while."); }
		@Override public String hint2() { return Tr.t("The Lizard King opened the pipes: the dry side you are standing on is about to flood!"); }
		@Override public String hint3() { return Tr.t("The Lizard King starts leaping! Get off the marked tile."); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return Dungeon.level.water[pos] ? 0.6f : 1f; }
		@Override
		protected boolean special() {
			BossFloor f = floor();
			if (Dungeon.level.water[pos] && HP < HT) {
				HP = Math.min(HT, HP + 2 * regen());
				if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
			}
			if (diveCd > 0) diveCd--;
			if (floodCd > 0) floodCd--;
			//mergulha no lago mais perto quando está ferido
			if (f != null && diveCd == 0 && !Dungeon.level.water[pos] && HP < HT * 9 / 10) {
				int best = -1;
				for (int c : f.pool) {
					if (!Dungeon.level.water[c] || Actor.findChar(c) != null) continue;
					if (best < 0 || Dungeon.level.distance(pos, c) < Dungeon.level.distance(pos, best)) best = c;
				}
				if (best >= 0 && Dungeon.level.distance(pos, best) <= 9) {
					diveCd = phase >= 3 ? 9 : 12;
					blink(best);
					CellEmitter.get(best).burst(Speck.factory(Speck.STEAM), 6);
					Sample.INSTANCE.play(Assets.Sounds.WATER);
					GLog.w(Tr.t("The Lizard King dives into the lake to heal!"));
					return true;
				}
			}
			//fase 2: os canos inundam o lado seco onde o herói está
			if (phase >= 2 && f != null && floodCd == 0) {
				int q = f.quadrant(hero());
				if (q < 0 || !f.dry(q)) q = f.anyDry();
				if (q >= 0) {
					floodCd = 10;
					mark(f.poolOf(q), FLOOD);
					GLog.w(Tr.t("The pipes creak: that lake is about to fill up again!"));
					return true;
				}
			}
			if (phase >= 3 && turn % 6 == 0 && heroInReach(6)) {
				ArrayList<Integer> c = new ArrayList<>();
				c.add(hero());
				mark(c, LEAP);
				GLog.w(Tr.t("The Lizard King gets ready to leap!"));
				return true;
			}
			return false;
		}
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			BossFloor f = floor();
			if (type == FLOOD) {
				if (f != null && !cells.isEmpty()) f.flood(f.quadrant(cells.get(0)));
				return;
			}
			int target = cells.get(0);
			int land = freeNear(target);
			if (land >= 0) blink(land);
			hit(cells, 1.5f, false);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("diveCd", diveCd); b.put("floodCd", floodCd); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); diveCd = b.getInt("diveCd"); floodCd = b.getInt("floodCd"); }
	}

	public static class ShadowMimic extends BossMob {
		{ spriteClass = BossSprites.DarkMimic.class; }
		public boolean hidden = false;
		private int hideTurns = 0;
		@Override public String name() { return hidden ? Tr.t("chest") : Tr.t("Shadow Mimic"); }
		@Override public String description() { return hidden ? Tr.t("An ordinary chest... or is it? Watch whether it breathes.") : Tr.t("Hides among the chests in the cells and spits coins."); }
		@Override public String hint() { return Tr.t("The Shadow Mimic hides among the chests in the cells. Notice which chest lets out steam and tap it."); }
		@Override public String hint2() { return Tr.t("It hides faster and its coins now scatter!"); }
		@Override public String hint3() { return Tr.t("The fake chests are coming to life!"); }
		@Override protected boolean threePhases() { return true; }
		/** lugar ao lado de um baú longe do herói */
		int hideSpot() {
			BossFloor f = floor();
			ArrayList<Integer> c = new ArrayList<>();
			if (f != null) for (Heap h : Dungeon.level.heaps.valueList()) {
				if (h.type != Heap.Type.CHEST || !f.inArena(h.pos) || Dungeon.level.distance(h.pos, hero()) < 5) continue;
				int n = freeNear(h.pos);
				if (n >= 0 && n != h.pos) c.add(n);
			}
			return c.isEmpty() ? randomFloor(4) : Random.element(c);
		}
		@Override
		protected boolean special() {
			if (hidden) {
				HP = Math.min(HT, HP + regen());
				if (turn % 3 == 0 && sprite != null && Dungeon.level.heroFOV[pos]) CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 2);
				if (++hideTurns > 12) reveal(false);
				return true;
			}
			if (turn % (phase >= 2 ? 6 : 8) == 0 && Dungeon.level.distance(pos, hero()) >= 2) {
				int c = hideSpot();
				if (c >= 0) {
					blink(c);
					hide();
					return true;
				}
			}
			int d = Dungeon.level.distance(pos, hero());
			if (d >= 2 && d <= 5 && sees(hero()) && Random.Int(3) == 0) {
				Sample.INSTANCE.play(Assets.Sounds.GOLD);
				CellEmitter.get(hero()).burst(Speck.factory(Speck.COIN), 8);
				ArrayList<Integer> c = new ArrayList<>();
				if (phase >= 2) c = around(hero(), true);
				else c.add(hero());
				hit(c, 0.7f, false);
				int drop = freeNear(hero());
				if (drop >= 0) Dungeon.level.drop(new Gold(5 + tier * 10), drop).sprite.drop();
				return true;
			}
			return false;
		}
		void hide() {
			hidden = true;
			hideTurns = 0;
			alignment = Alignment.NEUTRAL;
			if (sprite != null) sprite.alpha(0.85f);
			if (sprite instanceof CharSprite) sprite.idle();
			GLog.w(Tr.t("The Shadow Mimic vanished among the chests..."));
		}
		void reveal(boolean caught) {
			hidden = false;
			alignment = Alignment.ENEMY;
			if (sprite != null) sprite.alpha(1f);
			if (caught) {
				GLog.p(Tr.t("Found it! It was the Shadow Mimic!"));
				super.damage(Dungeon.hero.damageRoll(), Dungeon.hero);
			}
		}
		@Override
		public boolean interact(Char c) {
			if (hidden && c == Dungeon.hero) { reveal(true); return true; }
			return super.interact(c);
		}
		@Override
		protected void onPhase3() {
			BossFloor f = floor();
			if (f == null) return;
			int n = 0;
			for (Heap h : Dungeon.level.heaps.valueList().toArray(new Heap[0])) {
				if (h.type != Heap.Type.CHEST || !f.inArena(h.pos) || n >= 3 || Actor.findChar(h.pos) != null) continue;
				ArrayList<Item> items = new ArrayList<>(h.items);
				h.destroy();
				Mimic m = Mimic.spawnAt(h.pos, items);
				m.alignment = Alignment.ENEMY;
				m.state = m.HUNTING;
				GameScene.add(m);
				n++;
			}
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("hidden", hidden); b.put("hideTurns", hideTurns); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); hidden = b.getBoolean("hidden"); hideTurns = b.getInt("hideTurns"); if (hidden) alignment = Alignment.NEUTRAL; }
	}

	/** sopro de fogo em cone; colunas e paredes protegem */
	static ArrayList<Integer> cone(BossMob boss, int target, int range) {
		ArrayList<Integer> path = boss.line(target, range);
		ArrayList<Integer> out = new ArrayList<>(path);
		for (int i = 1; i < path.size(); i++) {
			for (int s : PathFinder.NEIGHBOURS4) {
				int c = path.get(i) + s;
				if (!out.contains(c) && Dungeon.level.insideMap(c) && !Dungeon.level.solid[c]
						&& new Ballistica(boss.pos, c, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == c) out.add(c);
			}
		}
		return out;
	}

	public static class DeepWyrm extends BossMob {
		{ spriteClass = BossSprites.Wyrm.class; flying = true; properties.add(Property.FIERY); }
		private int tired = 0;
		@Override public String name() { return Tr.t("Dragon of the Depths"); }
		@Override public String description() { return Tr.t("Flies and breathes fire. After its breath, it lands tired in one of the nests."); }
		@Override public String hint() { return Tr.t("Hide behind the columns when it inhales. After its breath it lands tired in a nest: run there and attack."); }
		@Override public String hint2() { return Tr.t("The fire now breaks the columns!"); }
		@Override public String hint3() { return Tr.t("The cave ceiling starts to collapse!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return tired > 0 ? 2f : 0.6f; }
		@Override
		protected boolean special() {
			if (tired > 0) {
				tired--;
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Tr.t("tired"));
				return true;
			}
			if (turn % 5 == 0 && heroInReach(7)) {
				mark(cone(this, hero(), 7), BREATH);
				GLog.w(Tr.t("The dragon fills its chest with fire!"));
				return true;
			}
			return false;
		}
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			hit(cells, 1.3f, true);
			if (phase2 && !cells.isEmpty()) {
				Ballistica b = new Ballistica(pos, cells.get(cells.size() - 1), Ballistica.STOP_SOLID);
				if (b.collisionPos != null && Dungeon.level.map[b.collisionPos] == Terrain.STATUE) {
					Dungeon.level.set(b.collisionPos, Terrain.EMPTY_DECO);
					GameScene.updateMap(b.collisionPos);
					CellEmitter.get(b.collisionPos).burst(Speck.factory(Speck.ROCK), 10);
				}
				for (int c : cells) {
					if (Dungeon.level.map[c] == Terrain.STATUE) {
						Dungeon.level.set(c, Terrain.EMPTY_DECO);
						GameScene.updateMap(c);
					}
				}
			}
			if (phase >= 3) rocksNear(hero(), 3, cells);
			//pousa cansado num ninho (longe de onde está)
			BossFloor f = floor();
			if (f != null && !f.spots.isEmpty()) {
				ArrayList<Integer> nests = new ArrayList<>();
				for (int n : f.spots) if (Dungeon.level.distance(n, pos) > 3) nests.add(n);
				if (!nests.isEmpty()) {
					int land = freeNear(Random.element(nests));
					if (land >= 0) blink(land);
				}
			}
			GLog.p(Tr.t("The dragon landed tired in the nest!"));
			tired = 3;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("tired", tired); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); tired = b.getInt("tired"); }
	}

	public static class WarMachine extends BossMob {
		{ spriteClass = BossSprites.Tank.class; properties.add(Property.INORGANIC); baseSpeed = 0.75f; }
		private int exposed = 0, socketCd = 0;
		@Override public String name() { return Tr.t("War Machine"); }
		@Override public String description() { return Tr.t("Connected to a steam outlet, it is armored and repairs itself. Shut off the outlet and attack while it jams or reloads its cannon."); }
		@Override public String hint() { return Tr.t("The War Machine connects to the steam outlets in the corners and becomes armored. Cross the garage, shut off the lit outlet and strike while it jams."); }
		@Override public String hint2() { return Tr.t("Its shots now knock down walls and shake rocks loose from the ceiling!"); }
		@Override public String hint3() { return Tr.t("Two outlets light up at the same time!"); }
		@Override protected boolean threePhases() { return true; }
		boolean charged() {
			BossFloor f = floor();
			if (f == null) return false;
			for (Props.Prop p : f.props(Props.Socket.class)) if (p.on) return true;
			return false;
		}
		@Override protected float takenMul(Object src) { return exposed > 0 ? 1.5f : charged() ? 0.3f : 0.8f; }
		/** liga as tomadas mais longe do herói */
		void powerUp(int n) {
			BossFloor f = floor();
			if (f == null) return;
			ArrayList<Props.Prop> off = new ArrayList<>();
			for (Props.Prop p : f.props(Props.Socket.class)) if (!p.on) off.add(p);
			java.util.Collections.sort(off, (x, y) -> Dungeon.level.distance(y.pos, hero()) - Dungeon.level.distance(x.pos, hero()));
			for (int i = 0; i < n && i < off.size(); i++) ((Props.Socket) off.get(i)).turnOn();
			if (!off.isEmpty()) GLog.w(Tr.t("A steam outlet lights up: the War Machine is armored!"));
		}
		/** uma tomada foi desligada: a máquina trava */
		public void overload() {
			exposed = 3;
			socketCd = phase >= 3 ? 5 : 7;
			Buff.prolong(this, Paralysis.class, 2f);
			if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Tr.t("overload"));
			GLog.p(Tr.t("The War Machine lost its steam and jammed!"));
		}
		@Override
		protected boolean special() {
			boolean charged = charged();
			if (charged && HP < HT) HP = Math.min(HT, HP + regen());
			if (!charged) {
				if (socketCd > 0) socketCd--;
				else { powerUp(phase >= 3 ? 2 : 1); socketCd = 7; }
			}
			if (exposed > 0) {
				exposed--;
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Tr.t("reloading"));
				return true;
			}
			if (turn % 4 == 0 && heroInReach(9)) {
				mark(around(hero(), true), CANNON);
				GLog.w(Tr.t("The cannon is aiming at you!"));
				return true;
			}
			return false;
		}
		@Override
		protected void onPhase3() {
			powerUp(2);
		}
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			hit(cells, 1.4f, false);
			if (phase2) {
				BossFloor f = floor();
				for (int s : PathFinder.NEIGHBOURS9) {
					int c = cells.get(0) + s;
					if (f != null && f.inArenaInterior(c) && Dungeon.level.map[c] == Terrain.WALL) {
						Dungeon.level.set(c, Terrain.EMPTY_DECO);
						GameScene.updateMap(c);
						CellEmitter.get(c).burst(Speck.factory(Speck.ROCK), 8);
					}
				}
				Dungeon.level.cleanWalls();
				Dungeon.observe();
				//pedras caem perto do herói (o mesmo efeito do DM-300)
				ArrayList<Integer> rocks = new ArrayList<>();
				for (int t = 0; t < 30 && rocks.size() < 3; t++) {
					int c = hero() + PathFinder.NEIGHBOURS8[Random.Int(8)] * Random.IntRange(1, 2);
					if (Dungeon.level.insideMap(c) && !Dungeon.level.solid[c] && !cells.contains(c) && !rocks.contains(c)
							&& (f == null || f.inArena(c))) rocks.add(c);
				}
				if (!rocks.isEmpty()) Buff.append(this, com.qsr.customspd.actors.mobs.DM300.FallingRockBuff.class, 1f).setRockPositions(rocks);
			}
			exposed = 2;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("exposed", exposed); b.put("socketCd", socketCd); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); exposed = b.getInt("exposed"); socketCd = b.getInt("socketCd"); }
	}

	public static class DarkLord extends BossMob {
		{ spriteClass = BossSprites.Werebat.class; flying = true; }
		@Override public String name() { return Tr.t("Lord of Darkness"); }
		@Override public String description() { return Tr.t("Darkness protects him. Near a lit brazier, he bleeds."); }
		@Override public String hint() { return Tr.t("The Lord of Darkness can only be hurt near a lit brazier. The braziers go out on their own and he snuffs the one closest to him: run through the cathedral relighting them."); }
		@Override public String hint2() { return Tr.t("The Lord of Darkness calls the bats!"); }
		@Override public String hint3() { return Tr.t("The cathedral grows colder: the braziers last half as long!"); }
		@Override protected boolean threePhases() { return true; }
		boolean lit() {
			BossFloor f = floor();
			if (f == null) return true;
			for (Props.Prop p : f.props(Props.Brazier.class)) if (p.on && Dungeon.level.distance(p.pos, pos) <= 2) return true;
			return false;
		}
		@Override protected float takenMul(Object src) { return lit() ? 1.2f : 0.35f; }
		@Override public int attackProc(Char enemy, int damage) {
			HP = Math.min(HT, HP + damage / 2);
			return super.attackProc(enemy, damage);
		}
		@Override
		protected boolean special() {
			BossFloor f = floor();
			if (f != null && phase >= 3) for (Props.Prop p : f.props(Props.Brazier.class)) {
				Props.Brazier b = (Props.Brazier) p;
				if (b.on && b.fuel > 10) b.fuel = 10;
			}
			if (f != null && turn % 10 == 0) {
				Props.Brazier near = null;
				for (Props.Prop p : f.props(Props.Brazier.class)) {
					if (!p.on) continue;
					if (near == null || Dungeon.level.distance(p.pos, pos) < Dungeon.level.distance(near.pos, pos)) near = (Props.Brazier) p;
				}
				if (near != null) {
					near.douse();
					if (sprite != null) sprite.emitter().burst(ShadowParticle.UP, 8);
					return true;
				}
			}
			if (turn % 7 == 0) {
				int best = -1;
				for (int t = 0; t < 20; t++) {
					int c = randomFloor(2);
					if (c < 0) continue;
					boolean dark = true;
					if (f != null) for (Props.Prop p : f.props(Props.Brazier.class)) if (p.on && Dungeon.level.distance(p.pos, c) <= 2) dark = false;
					if (dark) { best = c; break; }
				}
				if (best >= 0) { blink(best); return true; }
			}
			if (phase2 && turn % 8 == 0) {
				for (int i = 0; i < 2; i++) summon(new Bat(), pos);
				return true;
			}
			return false;
		}
	}

	// ================= ARENA (sorteio) =================

	public static class RedDragon extends BossMob {
		{ spriteClass = BossSprites.RedDragon.class; properties.add(Property.FIERY); }
		private int cooled = 0;
		@Override public String name() { return Tr.t("Red Dragon"); }
		@Override public String description() { return Tr.t("Its scales are red-hot. In water they cool down and soften."); }
		@Override public String hint() { return Tr.t("Lure the Red Dragon into the water: it only feels your blows while its scales are cold. Water dries up with each phase."); }
		@Override public String hint2() { return Tr.t("The heat dried up the middle lake! Only the pools in the corners remain."); }
		@Override public String hint3() { return Tr.t("Two more pools dried up!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return cooled > 0 ? 1.3f : 0.4f; }
		@Override
		protected boolean special() {
			if (Dungeon.level.water[pos]) {
				if (cooled == 0) GLog.p(Tr.t("The dragon's scales have cooled!"));
				cooled = 4;
				CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 6);
			} else if (cooled > 0) cooled--;
			if (turn % 5 == 0 && heroInReach(7)) {
				mark(cone(this, hero(), 6), BREATH);
				GLog.w(Tr.t("The Red Dragon prepares its breath!"));
				return true;
			}
			return false;
		}
		@Override
		protected void onPhase2() {
			BossFloor f = floor();
			if (f == null) return;
			ArrayList<Integer> mid = new ArrayList<>();
			for (int c : f.pool) if (Dungeon.level.distance(c, f.arenaCenter()) <= 5) mid.add(c);
			f.dryCells(mid);
		}
		@Override
		protected void onPhase3() {
			BossFloor f = floor();
			if (f == null) return;
			ArrayList<Integer> qs = new ArrayList<>();
			for (int q = 0; q < 4; q++) qs.add(q);
			java.util.Collections.shuffle(qs, new java.util.Random(Random.Long()));
			for (int i = 0; i < 2; i++) f.dryCells(f.poolOf(qs.get(i)));
		}
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			hit(cells, 1.2f, true);
			if (phase2) for (int c : around(pos, false)) if (Random.Int(3) == 0 && !Dungeon.level.water[c]) GameScene.add(Blob.seed(c, 3, Fire.class));
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("cooled", cooled); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); cooled = b.getInt("cooled"); }
	}

	public static class DiamondKing extends BossMob {
		{ spriteClass = BossSprites.DiamondKing.class; properties.add(Property.INORGANIC); }
		private int cracked = 0;
		@Override public String name() { return Tr.t("Diamond King"); }
		@Override public String description() { return Tr.t("Diamond armor. It cracks when he charges into a crystal."); }
		@Override public String hint() { return Tr.t("Stand behind a crystal: when the King charges and hits it, his armor cracks. Each broken crystal grows back on the other side of the hall."); }
		@Override public String hint2() { return Tr.t("The Diamond King charges faster!"); }
		@Override public String hint3() { return Tr.t("The King no longer stops when his charge misses!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return cracked > 0 ? 1.5f : 0.3f; }
		@Override
		protected boolean special() {
			if (cracked > 0) cracked--;
			if (turn % (phase2 ? 3 : 5) == 0 && heroInReach(10)) {
				Ballistica b = new Ballistica(pos, hero(), Ballistica.STOP_SOLID);
				ArrayList<Integer> path = new ArrayList<>();
				for (int c : b.subPath(1, Math.min(11, b.dist))) { if (Dungeon.level.solid[c]) break; path.add(c); }
				if (path.isEmpty()) return false;
				mark(path, CHARGE);
				GLog.w(Tr.t("The Diamond King is about to charge!"));
				return true;
			}
			return false;
		}
		/** cristal novo no lugar marcado mais longe do herói */
		void regrow() {
			BossFloor f = floor();
			if (f == null) return;
			int best = -1;
			for (int c : f.spots) {
				if (Actor.findChar(c) != null) continue;
				if (best < 0 || Dungeon.level.distance(c, hero()) > Dungeon.level.distance(best, hero())) best = c;
			}
			if (best < 0) return;
			Props.Crystal k = new Props.Crystal();
			k.HP = k.HT = 10 + tier * 10;
			f.addProp(k, best);
			CellEmitter.get(best).burst(Speck.factory(Speck.ROCK), 8);
			GLog.i(Tr.t("A new crystal sprouts on the other side of the hall."));
		}
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			int dest = pos;
			Char hitChar = null;
			for (int c : cells) {
				Char ch = Actor.findChar(c);
				if (ch != null && ch != this) { hitChar = ch; break; }
				dest = c;
			}
			if (dest != pos) {
				int from = pos;
				move(dest, false);
				if (sprite != null) sprite.place(dest);
				Dungeon.level.occupyCell(this);
				CellEmitter.get(from).burst(Speck.factory(Speck.DUST), 6);
			}
			Camera.main.shake(3, 0.4f);
			if (hitChar instanceof Props.Crystal) {
				hitChar.die(this);
				cracked = 6;
				Buff.prolong(this, Paralysis.class, 2f);
				GLog.p(Tr.t("The crystal shattered and the King's armor cracked!"));
				regrow();
			} else if (hitChar != null && hitChar.alignment != alignment) {
				ArrayList<Integer> c = new ArrayList<>();
				c.add(hitChar.pos);
				hit(c, 1.8f, false);
				if (hitChar.isAlive()) Buff.prolong(hitChar, Paralysis.class, 1f);
			} else if (phase < 3) {
				Buff.prolong(this, Paralysis.class, 1f);
			}
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("cracked", cracked); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); cracked = b.getInt("cracked"); }
	}

	public static class FurnaceDemon extends BossMob {
		{ spriteClass = BossSprites.FurnaceDemon.class; properties.add(Property.FIERY); properties.add(Property.DEMONIC); }
		@Override public String name() { return Tr.t("Furnace Demon"); }
		@Override public String description() { return Tr.t("Lit furnaces heal it, and each one makes it stronger."); }
		@Override public String hint() { return Tr.t("Each valve puts out the furnace on the other side of the foundry, and it relights in 20 turns. Put them all out and attack."); }
		@Override public String hint2() { return Tr.t("The ground around the demon catches fire!"); }
		@Override public String hint3() { return Tr.t("The lit furnaces spit embers all around!"); }
		@Override protected boolean threePhases() { return true; }
		int lit() {
			BossFloor f = floor();
			int n = 0;
			if (f != null) for (Props.Prop p : f.props(Props.Furnace.class)) if (p.on) n++;
			return n;
		}
		@Override protected float damageMul() { return 1f + 0.15f * lit(); }
		@Override protected float takenMul(Object src) { return lit() == 0 ? 1.3f : 0.5f; }
		@Override
		protected boolean special() {
			int lit = lit();
			if (lit > 0 && HP < HT) HP = Math.min(HT, HP + regen());
			if (lit > 0 && turn % 3 == 0) {
				for (int c : around(pos, false)) if (Random.Int(4) == 0 && !Dungeon.level.water[c]) GameScene.add(Blob.seed(c, 2, Fire.class));
			}
			BossFloor f = floor();
			if (phase >= 3 && f != null && turn % 4 == 0) {
				for (Props.Prop p : f.props(Props.Furnace.class)) if (p.on) {
					for (int c : around(p.pos, false)) if (Random.Int(2) == 0) GameScene.add(Blob.seed(c, 3, Fire.class));
				}
			}
			if (phase2 && turn % 5 == 0 && heroInReach(9)) {
				ArrayList<Integer> c = new ArrayList<>();
				for (int s : PathFinder.NEIGHBOURS9) if (Random.Int(2) == 0) c.add(hero() + s);
				c.add(hero());
				mark(c, BURST);
				return true;
			}
			return false;
		}
		@Override protected void resolve(int type, ArrayList<Integer> cells) { hit(cells, 0.8f, true); }
	}

	public static class DemonLord extends BossMob {
		{ spriteClass = BossSprites.DemonLord.class; properties.add(Property.DEMONIC); properties.add(Property.FIERY); }
		private int[] gates = null;
		@Override public String name() { return Tr.t("Demon Lord"); }
		@Override public String description() { return Tr.t("The portals protect him. Close them all to be able to hurt him."); }
		@Override public String hint() { return Tr.t("Each portal is on an island. While any portal is open, the Demon Lord barely feels your blows. The lava rises with each phase."); }
		@Override public String hint2() { return Tr.t("The lava rises: the islands are shrinking!"); }
		@Override public String hint3() { return Tr.t("A portal has opened again, and the lava rises further!"); }
		@Override protected boolean threePhases() { return true; }
		boolean shielded() {
			BossFloor f = floor();
			return f != null && !f.props(Props.Portal.class).isEmpty();
		}
		@Override protected float takenMul(Object src) { return shielded() ? 0.2f : 1f; }
		@Override
		protected boolean special() {
			BossFloor f = floor();
			if (f != null && gates == null) {
				ArrayList<Props.Prop> ps = f.props(Props.Portal.class);
				gates = new int[ps.size()];
				for (int i = 0; i < gates.length; i++) gates[i] = ps.get(i).pos;
			}
			if (f != null && turn % 6 == 0) {
				ArrayList<Props.Prop> ps = f.props(Props.Portal.class);
				if (!ps.isEmpty()) {
					int c = freeNear(Random.element(ps).pos);
					if (c >= 0) {
						Wraith w = new Wraith();
						w.adjustStats(Dungeon.scalingDepth());
						w.pos = c;
						w.state = w.HUNTING;
						GameScene.add(w, 1f);
						CellEmitter.get(c).burst(ShadowParticle.UP, 8);
					}
				}
			}
			return false;
		}
		@Override
		protected void onPhase2() {
			BossFloor f = floor();
			if (f != null) f.raiseLava();
		}
		@Override
		protected void onPhase3() {
			BossFloor f = floor();
			if (f == null) return;
			f.raiseLava();
			if (gates != null && f.props(Props.Portal.class).isEmpty()) {
				int best = -1;
				for (int g : gates) if (Actor.findChar(g) == null && Dungeon.level.passable[g]
						&& (best < 0 || Dungeon.level.distance(g, hero()) > Dungeon.level.distance(best, hero()))) best = g;
				if (best >= 0) {
					f.addProp(new Props.Portal(), best);
					CellEmitter.get(best).burst(ShadowParticle.UP, 12);
				}
			}
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); if (gates != null) b.put("gates", gates); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); if (b.contains("gates")) gates = b.getIntArray("gates"); }
	}

	public static class FireElemental extends BossMob {
		{ spriteClass = BossSprites.FireElemental.class; properties.add(Property.FIERY); }
		public boolean shard = false;
		private boolean split = false;
		private int mergeIn = 0;
		@Override public String name() { return shard ? Tr.t("fire fragment") : Tr.t("Fire Elemental"); }
		@Override public String description() { return Tr.t("Splits into four. If any of them survives, they join together again."); }
		@Override public String hint() { return Tr.t("It splits into 4 and the fragments try to join again. While you stand in the middle circle, they can't."); }
		@Override public String hint2() { return Tr.t("The Elemental has split! Stay in the middle circle and kill the fragments."); }
		@Override public String hint3() { return Tr.t("The Elemental burns everything around it!"); }
		@Override protected boolean threePhases() { return !shard; }
		boolean heroHoldsCenter() {
			BossFloor f = floor();
			return f != null && Dungeon.level.map[hero()] == Terrain.EMPTY_SP && Dungeon.level.distance(hero(), f.arenaCenter()) <= 2;
		}
		@Override public CharSprite sprite() {
			if (shard) spriteClass = BossSprites.SmallElemental.class;
			return super.sprite();
		}
		@Override
		protected void onPhase2() {
			if (shard || split) return;
			split = true;
			mergeIn = 14;
			int part = Math.max(1, HP / 4);
			HP = part;
			for (int i = 0; i < 3; i++) {
				FireElemental s = new FireElemental();
				s.setup(tier, Math.max(1, HT / 4));
				s.HP = part;
				s.shard = true;
				s.phase2 = true;
				summon(s, pos);
			}
		}
		@Override
		protected boolean special() {
			if (split && !shard && mergeIn > 0 && heroHoldsCenter()) {
				if (turn % 4 == 0) GLog.p(Tr.t("You hold the circle: the fragments can't join together!"));
			} else if (split && !shard && mergeIn > 0 && --mergeIn == 0) {
				int total = HP;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m instanceof FireElemental && ((FireElemental) m).shard && m.isAlive()) {
						total += m.HP;
						m.destroy();
						if (m.sprite != null) m.sprite.killAndErase();
					}
				}
				if (total > HP) {
					HP = Math.min(HT, Math.round(total * 1.2f));
					GLog.n(Tr.t("The fragments joined together again!"));
					CellEmitter.get(pos).burst(FlameParticle.FACTORY, 20);
					split = false;
					phase2 = HP <= HT / 2;
				}
				return true;
			}
			if (turn % (phase >= 3 ? 2 : 4) == 0 && Dungeon.level.distance(pos, hero()) <= 2) {
				mark(around(pos, false), BURST);
				return true;
			}
			return false;
		}
		@Override protected void resolve(int type, ArrayList<Integer> cells) { hit(cells, 0.9f, true); }
		@Override
		public void die(Object cause) {
			//o principal morto antes dos fragmentos: um fragmento assume o lugar dele
			super.die(cause);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("shard", shard); b.put("split", split); b.put("mergeIn", mergeIn); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); shard = b.getBoolean("shard"); split = b.getBoolean("split"); mergeIn = b.getInt("mergeIn"); }
	}

	public static class TrollKnight extends BossMob {
		{ spriteClass = BossSprites.TrollKnight.class; }
		private int grown = 0;
		@Override public String name() { return Tr.t("Troll Knight"); }
		@Override public String description() { return Tr.t("Regenerates very quickly, unless it is burning. Water puts out the fire."); }
		@Override public String hint() { return Tr.t("Lure the Troll Knight to the bonfires at the ends of the bridge: while burning, he doesn't heal. Don't let the fight settle near the water."); }
		@Override public String hint2() { return Tr.t("The Troll Knight now throws you far away, and runs to the water when he catches fire!"); }
		@Override public String hint3() { return Tr.t("The fire spreads across the bridge!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return buff(Burning.class) != null ? 1.3f : 1f; }
		@Override
		public int attackProc(Char enemy, int damage) {
			int d = super.attackProc(enemy, damage);
			if (phase2 && enemy == Dungeon.hero && Random.Int(2) == 0) push(enemy, 3);
			return d;
		}
		@Override
		protected boolean special() {
			boolean burning = buff(Burning.class) != null;
			if (!burning && HP < HT) {
				HP = Math.min(HT, HP + regen());
				if (sprite != null && turn % 2 == 0) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			}
			//queimando: corre para a água mais perto
			if (burning && phase2 && !Dungeon.level.water[pos] && Random.Int(2) == 0) {
				int best = -1;
				for (int c = 0; c < Dungeon.level.length(); c++) {
					if (!Dungeon.level.water[c] || Dungeon.level.distance(c, pos) > 2) continue;
					if (best < 0 || Dungeon.level.distance(c, pos) < Dungeon.level.distance(best, pos)) best = c;
				}
				if (best >= 0 && getCloser(best)) {
					if (turn % 3 == 0) GLog.w(Tr.t("The troll runs to the water to put out the fire!"));
					return true;
				}
			}
			BossFloor f = floor();
			if (phase >= 3 && f != null && turn % 7 == 0 && grown < 3) {
				grown++;
				int c = randomFloor(2);
				if (c >= 0 && !Dungeon.level.water[c]) f.addFirePit(c);
			}
			return false;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("grown", grown); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); grown = b.getInt("grown"); }
	}

	public static class FireWitch extends BossMob {
		{ spriteClass = BossSprites.FireWitch.class; properties.add(Property.FIERY); }
		private int[] marks = null;
		@Override public String name() { return Tr.t("Fire Witch"); }
		@Override public String description() { return Tr.t("Throws fireballs and jumps between the magic circles."); }
		@Override public String hint() { return Tr.t("Tap the magic circles behind the bookshelves to erase them: without them the Witch can't escape. Fire burns the bookshelves and opens the way, for you and for her."); }
		@Override public String hint2() { return Tr.t("The fireballs now explode!"); }
		@Override public String hint3() { return Tr.t("Two magic circles are glowing again!"); }
		@Override protected boolean threePhases() { return true; }
		@Override
		protected boolean special() {
			BossFloor f = floor();
			if (f != null && marks == null) {
				ArrayList<Props.Prop> cs = f.props(Props.Circle.class);
				marks = new int[cs.size()];
				for (int i = 0; i < marks.length; i++) marks[i] = cs.get(i).pos;
			}
			if (f != null && turn % 4 == 0) {
				ArrayList<Props.Prop> cs = f.props(Props.Circle.class);
				if (!cs.isEmpty()) {
					int c = freeNear(Random.element(cs).pos);
					if (c >= 0 && c != pos) { blink(c); return true; }
				}
			}
			int d = Dungeon.level.distance(pos, hero());
			if (d >= 2 && d <= 7 && sees(hero()) && turn % 2 == 0) {
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				ArrayList<Integer> c = new ArrayList<>();
				c.add(hero());
				if (phase2) c = around(hero(), true);
				CellEmitter.get(hero()).burst(FlameParticle.FACTORY, 10);
				hit(c, 0.9f, true);
				return true;
			}
			return false;
		}
		@Override
		protected void onPhase3() {
			BossFloor f = floor();
			if (f == null || marks == null) return;
			ArrayList<Integer> free = new ArrayList<>();
			for (int m : marks) if (Actor.findChar(m) == null && Dungeon.level.passable[m]) free.add(m);
			java.util.Collections.sort(free, (a, b) -> Dungeon.level.distance(b, hero()) - Dungeon.level.distance(a, hero()));
			for (int i = 0; i < 2 && i < free.size(); i++) {
				f.addProp(new Props.Circle(), free.get(i));
				CellEmitter.get(free.get(i)).burst(FlameParticle.FACTORY, 10);
			}
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); if (marks != null) b.put("marks", marks); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); if (b.contains("marks")) marks = b.getIntArray("marks"); }
	}

	public static class SpiderQueen extends BossMob {
		{ spriteClass = BossSprites.SpiderQueen.class; }
		@Override public String name() { return Tr.t("Spider Queen"); }
		@Override public String description() { return Tr.t("Mother of the hive. The cocoons protect and heal her."); }
		@Override public String hint() { return Tr.t("While there are cocoons, the Queen heals and takes half damage. Tear the cocoons before they hatch: she lays new eggs from time to time."); }
		@Override public String hint2() { return Tr.t("The Queen spits webs! Webs trap anyone who steps on them."); }
		@Override public String hint3() { return Tr.t("The Queen lays eggs faster!"); }
		@Override protected boolean threePhases() { return true; }
		int cocoons() {
			int n = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Props.Cocoon && m.isAlive()) n++;
			return n;
		}
		@Override protected float takenMul(Object src) { return cocoons() > 0 ? 0.5f : 1.25f; }
		/** ovo novo no lugar marcado mais longe do herói */
		void lay() {
			BossFloor f = floor();
			if (f == null || cocoons() >= 4) return;
			int best = -1;
			for (int c : f.spots) {
				if (Actor.findChar(c) != null) continue;
				if (best < 0 || Dungeon.level.distance(c, hero()) > Dungeon.level.distance(best, hero())) best = c;
			}
			if (best < 0) return;
			Props.Cocoon o = new Props.Cocoon();
			o.tier = tier;
			o.HP = o.HT = 6 + tier * 10;
			f.addProp(o, best);
			CellEmitter.get(best).burst(Speck.factory(Speck.DUST), 8);
			GLog.w(Tr.t("The Queen laid an egg in a corner of the nest!"));
		}
		@Override
		protected boolean special() {
			int n = cocoons();
			if (n > 0 && HP < HT) {
				HP = Math.min(HT, HP + regen() * n);
				if (sprite != null && Dungeon.level.heroFOV[pos]) sprite.showStatusWithIcon(CharSprite.POSITIVE, "+" + regen() * n, com.qsr.customspd.effects.FloatingText.HEALING);
			}
			if (turn % (phase >= 3 ? 5 : 8) == 0) lay();
			if (phase2 && turn % 4 == 0 && heroInReach(6)) {
				for (int c : around(hero(), true)) {
					if (c == hero() || Random.Int(2) == 0) GameScene.add(Blob.seed(c, 15, com.qsr.customspd.actors.blobs.Web.class));
				}
				Sample.INSTANCE.play(Assets.Sounds.MISS);
				GLog.w(Tr.t("The Queen spat a web at you!"));
				return true;
			}
			return false;
		}
	}

	/** Abismo: salta sobre a área marcada e fica tonto depois do salto */
	public static class Rasgador extends BossMob {
		{ spriteClass = BossSprites.Rasgador.class; properties.add(Property.DEMONIC); }
		private int dizzy = 0;
		@Override public String name() { return Tr.t("Ancestral Ripper"); }
		@Override public String description() { return Tr.t("The first of the rippers of the abyss. Leaps from afar and lands with full force."); }
		@Override public String hint() { return Tr.t("The Ripper leaps onto the area marked in red: get out of it! After the leap it is dizzy and takes much more damage."); }
		@Override public String hint2() { return Tr.t("The Ripper leaps more often!"); }
		@Override public String hint3() { return Tr.t("The Ripper barely gets dizzy anymore!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return dizzy > 0 ? 1.8f : 0.6f; }
		@Override
		protected boolean special() {
			if (dizzy > 0) {
				dizzy--;
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Tr.t("dizzy"));
				return true;
			}
			if (turn % (phase2 ? 3 : 5) == 0 && Dungeon.level.distance(pos, hero()) >= 2 && heroInReach(9)) {
				mark(around(hero(), true), LEAP);
				GLog.w(Tr.t("The Ripper gets ready to leap!"));
				return true;
			}
			return false;
		}
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			int target = -1;
			for (int c : cells) if (Actor.findChar(c) == null && Dungeon.level.passable[c]) { target = c; break; }
			hit(cells, 1.6f, false);
			if (target >= 0) {
				move(target, false);
				if (sprite != null) sprite.place(target);
				Dungeon.level.occupyCell(this);
			}
			CellEmitter.get(pos).burst(Speck.factory(Speck.DUST), 10);
			dizzy = phase >= 3 ? 1 : 2;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("dizzy", dizzy); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); dizzy = b.getInt("dizzy"); }
	}

	/** Vazio: raio em linha marcada; as colunas protegem; fica fraco depois de disparar */
	public static class VoidEye extends BossMob {
		{ spriteClass = BossSprites.Olho.class; flying = true; }
		private int tired = 0;
		@Override public String name() { return Tr.t("Eye of the Void"); }
		@Override public String description() { return Tr.t("An eye that sees through nothingness. Its ray pierces everything except the columns."); }
		@Override public String hint() { return Tr.t("The Eye aims a ray along the marked line: get out of it or hide behind a column. After firing, it is weak for a moment."); }
		@Override public String hint2() { return Tr.t("The Eye aims faster!"); }
		@Override public String hint3() { return Tr.t("The Eye fires two rays in a row!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return tired > 0 ? 1.7f : 0.6f; }
		/** again: falta o segundo raio da dupla; second: o próximo raio é o segundo, e depois dele o olho cansa */
		private boolean again = false, second = false;
		@Override
		protected boolean special() {
			if (tired > 0) {
				tired--;
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Tr.t("weak"));
				return true;
			}
			if ((again || turn % (phase2 ? 3 : 5) == 0) && heroInReach(10)) {
				again = false;
				ArrayList<Integer> l = line(hero(), 14);
				if (l.isEmpty()) return false;
				mark(l, BURST);
				GLog.w(Tr.t("The Eye of the Void is about to fire!"));
				return true;
			}
			return false;
		}
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			//só o gesto: sem o retorno próprio, o fim da animação dava um golpe comum fora da vez dele, e se ele matasse um
			//aliado que estava atacando, o turno do aliado nunca acabava e o jogo parava
			if (sprite != null) sprite.attack(cells.get(cells.size() - 1), new com.watabou.utils.Callback() {
				@Override public void call() { if (sprite != null) sprite.idle(); }
			});
			hit(cells, 2f, false);
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			//na última fase são dois raios seguidos e só então ele cansa (antes atirava sem parar e nunca abria a guarda)
			if (phase >= 3 && !second) again = second = true;
			else { second = false; tired = 2; }
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("tired", tired); b.put("again", again); b.put("second", second); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); tired = b.getInt("tired"); again = b.getBoolean("again"); second = b.getBoolean("second"); }
	}

	/** Lab. espacial: solta gás tóxico em volta; depois do gás, as aberturas ficam expostas */
	public static class Prototype extends BossMob {
		{ spriteClass = BossSprites.Prototipo.class; properties.add(Property.INORGANIC); immunities.add(com.qsr.customspd.actors.blobs.ToxicGas.class); baseSpeed = 0.8f; }
		private int open = 0;
		@Override public String name() { return Tr.t("DM-X Prototype"); }
		@Override public String description() { return Tr.t("An experimental machine from the laboratory. Its plating opens when it releases gas."); }
		@Override public String hint() { return Tr.t("The Prototype releases toxic gas around itself. Get away from the gas and attack right after: with its vents exposed it takes much more damage."); }
		@Override public String hint2() { return Tr.t("The Prototype releases gas more often!"); }
		@Override public String hint3() { return Tr.t("The Prototype's gas spreads farther!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return open > 0 ? 1.8f : 0.5f; }
		@Override
		protected boolean special() {
			if (open > 0) open--;
			if (turn % (phase2 ? 5 : 7) == 0) {
				GameScene.add(Blob.seed(pos, (phase >= 3 ? 400 : 250) + tier * 30, com.qsr.customspd.actors.blobs.ToxicGas.class));
				if (sprite != null) sprite.zap(pos);
				Sample.INSTANCE.play(Assets.Sounds.GAS);
				GLog.w(Tr.t("The Prototype released gas! Its vents are exposed."));
				open = 4;
				return true;
			}
			return false;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("open", open); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); open = b.getInt("open"); }
	}

	/** filhote que sai do casulo: a aranha do jogo, menor e mais fraca */
	public static class Hatchling extends com.qsr.customspd.actors.mobs.Spinner {
		{ spriteClass = BossSprites.Hatchling.class; EXP = 0; maxLvl = 0; lootChance = 0; }
		public int tier = 0;
		public static Hatchling make(int tier) {
			Hatchling h = new Hatchling();
			h.tier = tier;
			h.HP = h.HT = 8 + tier * 14;
			h.defenseSkill = 4 + tier * 4;
			return h;
		}
		@Override public String name() { return Tr.t("spiderling"); }
		@Override public int damageRoll() { return Random.NormalIntRange(1 + tier * 3, 4 + tier * 6); }
		@Override public int attackSkill(Char target) { return 10 + tier * 6; }
		@Override public int drRoll() { return Random.NormalIntRange(0, 1 + tier * 2); }
		@Override public int attackProc(Char enemy, int damage) { return damage; }
		@Override public float spawningWeight() { return 0; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("tier", tier); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); tier = b.getInt("tier"); }
	}

	// ================= MISSÕES =================

	public static class RatBeast extends BossMob {
		{ spriteClass = BossSprites.RatBeast.class; }
		private int hiddenTurns = 0, eating = 0, fled = 0;
		@Override public String name() { return Tr.t("Rat Beast"); }
		@Override public String description() { return Tr.t("It can only be hurt while eating the bait. Flees to the burrows when wounded."); }
		@Override public String hint() { return Tr.t("The Beast only takes damage while eating meat bait: throw the bait on the ground and attack while it eats. If you run out, more bait appears in the arena. Stay next to a burrow for 2 turns to plug it."); }
		@Override public String hint2() { return Tr.t("The Beast calls its brood through the open burrows!"); }
		@Override public String hint3() { return Tr.t("The Beast is furious and bites harder!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float damageMul() { return phase >= 3 ? 1.3f : 1f; }
		private int plugCell = -1, plugTurns = 0;
		/** o herói parado ao lado de uma toca por 2 turnos tapa a toca */
		void plug() {
			BossFloor f = floor();
			if (f == null) return;
			int near = -1;
			for (int c : f.burrows) if (Dungeon.level.distance(c, hero()) == 1 && c != pos) near = c;
			if (near < 0) { plugCell = -1; plugTurns = 0; return; }
			if (near != plugCell) { plugCell = near; plugTurns = 1; return; }
			if (++plugTurns < 2) return;
			f.burrows.remove((Integer) near);
			Dungeon.level.set(near, Terrain.EMPTY_DECO);
			GameScene.updateMap(near);
			CellEmitter.get(near).burst(Speck.factory(Speck.ROCK), 8);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			GLog.p(Tr.t("You plugged a burrow! Remaining: ") + f.burrows.size() + ".");
			plugCell = -1;
			plugTurns = 0;
		}
		/** só sente dano enquanto come a isca */
		@Override protected float takenMul(Object src) { return hiddenTurns > 0 ? 0f : eating > 0 ? 1.5f : 0f; }
		/** foge para a toca a cada quarto de vida perdido */
		void checkFlee() {
			int stage = HP * 4 / Math.max(1, HT);
			if (isAlive() && eating == 0 && hiddenTurns == 0 && 3 - stage > fled) {
				fled = 3 - stage;
				hideInBurrow();
			}
		}
		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			checkFlee();
		}
		void hideInBurrow() {
			BossFloor f = floor();
			if (f == null || f.burrows.isEmpty()) return;
			int c = Random.element(f.burrows);
			if (Actor.findChar(c) != null) return;
			blink(c);
			hiddenTurns = 5;
			invisible++;
			if (sprite != null) sprite.visible = false;
			GLog.w(Tr.t("The Beast fled into a burrow!"));
		}
		@Override
		protected boolean special() {
			plug();
			if (hiddenTurns > 0) {
				HP = Math.min(HT, HP + regen());
				if (--hiddenTurns == 0) {
					invisible = Math.max(0, invisible - 1);
					BossFloor f = floor();
					if (f != null && !f.burrows.isEmpty()) {
						int c = Random.element(f.burrows);
						if (Actor.findChar(c) == null) blink(c);
					}
					if (sprite != null) sprite.visible = true;
					GLog.w(Tr.t("The Beast came out of another burrow!"));
				}
				return true;
			}
			if (eating > 0) {
				eating--;
				if (eating == 0) checkFlee();
				else if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Tr.t("eating"));
				return true;
			}
			Heap bait = null;
			for (Heap h : Dungeon.level.heaps.valueList()) if (h.peek() instanceof ArenaStuff.Bait) bait = h;
			//sem isca no chão nem na mochila, a luta não teria fim: uma isca nova cai na arena
			if (bait == null && Dungeon.hero.belongings.getItem(ArenaStuff.Bait.class) == null && turn % 6 == 0) {
				int c = randomFloor(2);
				if (c >= 0) {
					Dungeon.level.drop(new ArenaStuff.Bait(), c).sprite.drop();
					GLog.p(Tr.t("Some meat bait fell into the arena!"));
				}
			}
			if (bait != null) {
				if (Dungeon.level.distance(pos, bait.pos) <= 1) {
					bait.pickUp();
					if (bait.isEmpty()) bait.destroy();
					eating = 5;
					GLog.p(Tr.t("The Beast is eating the bait! Attack now."));
					return true;
				}
				return getCloser(bait.pos) ? spendAndTrue() : false;
			}
			if (phase2 && turn % 7 == 0) {
				BossFloor f = floor();
				if (f != null && !f.burrows.isEmpty()) for (int i = 0; i < 2; i++) summon(new Rat(), Random.element(f.burrows));
				return true;
			}
			return false;
		}
		private boolean spendAndTrue() { return true; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("hiddenTurns", hiddenTurns); b.put("eating", eating); b.put("fled", fled); b.put("plugCell", plugCell); b.put("plugTurns", plugTurns); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); hiddenTurns = b.getInt("hiddenTurns"); eating = b.getInt("eating"); fled = b.getInt("fled"); plugCell = b.contains("plugCell") ? b.getInt("plugCell") : -1; plugTurns = b.getInt("plugTurns"); if (hiddenTurns > 0) invisible = 1; }
	}

	public static class Lich extends BossMob {
		{ spriteClass = BossSprites.Lich.class; properties.add(Property.UNDEAD); }
		private int lives = 0;
		@Override public String name() { return "Lich"; }
		@Override public String description() { return Tr.t("As long as the urn exists, he returns from death."); }
		@Override public String hint() { return Tr.t("Find the urn in the corners of the crypt and break it, or the Lich will always return. With each phase he hides the urn in another corner."); }
		@Override public String hint2() { return Tr.t("The Lich hid the urn somewhere else, and the graves are opening!"); }
		@Override public String hint3() { return Tr.t("The urn has moved again!"); }
		@Override protected boolean threePhases() { return true; }
		@Override
		protected boolean special() {
			if (turn % 5 == 0) {
				int c = randomFloor(3);
				if (c >= 0) { blink(c); return true; }
			}
			if (turn % 6 == 0) {
				//esqueleto levanta do túmulo mais perto do herói
				Heap tomb = null;
				for (Heap h : Dungeon.level.heaps.valueList()) {
					if (h.type != Heap.Type.TOMB) continue;
					if (tomb == null || Dungeon.level.distance(h.pos, hero()) < Dungeon.level.distance(tomb.pos, hero())) tomb = h;
				}
				summon(new Skeleton(), tomb != null ? tomb.pos : pos);
				return true;
			}
			int d = Dungeon.level.distance(pos, hero());
			if (d >= 2 && d <= 6 && sees(hero()) && turn % 2 == 0) {
				CellEmitter.get(hero()).burst(ShadowParticle.CURSE, 8);
				ArrayList<Integer> c = new ArrayList<>();
				c.add(hero());
				hit(c, 0.8f, false);
				return true;
			}
			return false;
		}
		/** a urna vai para o canto marcado mais longe do herói */
		void moveUrn() {
			BossFloor f = floor();
			if (f == null || f.props(Props.Urn.class).isEmpty()) return;
			Props.Prop urn = f.props(Props.Urn.class).get(0);
			int best = -1;
			for (int c : f.spots) {
				if (c == urn.pos || Actor.findChar(c) != null) continue;
				if (best < 0 || Dungeon.level.distance(c, hero()) > Dungeon.level.distance(best, hero())) best = c;
			}
			if (best < 0) return;
			CellEmitter.get(urn.pos).burst(ShadowParticle.UP, 10);
			com.qsr.customspd.items.scrolls.ScrollOfTeleportation.appear(urn, best);
		}
		@Override
		protected void onPhase2() {
			moveUrn();
			for (int i = 0; i < 2; i++) summon(new Skeleton(), pos);
		}
		@Override protected void onPhase3() { moveUrn(); }
		@Override
		public void die(Object cause) {
			BossFloor f = floor();
			if (f != null && !f.props(Props.Urn.class).isEmpty() && lives < 6) {
				lives++;
				HP = HT / 2;
				Props.Prop urn = f.props(Props.Urn.class).get(0);
				int c = freeNear(urn.pos);
				if (c >= 0) blink(c);
				if (sprite != null) sprite.emitter().burst(ShadowParticle.UP, 15);
				GLog.n(Tr.t("The Lich rises again! Break the urn."));
				return;
			}
			super.die(cause);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("lives", lives); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); lives = b.getInt("lives"); }
	}

	public static class BedrockGolem extends BossMob {
		{ spriteClass = BossSprites.BedrockGolem.class; properties.add(Property.INORGANIC); baseSpeed = 0.75f; }
		private int cracked = 0;
		@Override public String name() { return Tr.t("Black Rock Golem"); }
		@Override public String description() { return Tr.t("Almost no weapon can scratch it... unless the ceiling falls on it."); }
		@Override public String hint() { return Tr.t("Lead the Golem under the cracked ceiling: the rocks break its shell. The ceiling cracks in other places with each phase."); }
		@Override public String hint2() { return Tr.t("The ceiling cracks in new places!"); }
		@Override public String hint3() { return Tr.t("The mine shakes: rocks fall near you!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return cracked > 0 ? 1.4f : 0.15f; }
		void newCracks(int n) {
			BossFloor f = floor();
			if (f == null) return;
			for (int c : new ArrayList<>(f.cracks)) f.removeCrack(c);
			for (int i = 0; i < n; i++) { int c = randomFloor(3); if (c >= 0) f.addCrack(c); }
		}
		@Override
		protected boolean special() {
			if (cracked > 0 && --cracked == 0) GLog.w(Tr.t("The Golem's shell has hardened again."));
			BossFloor f = floor();
			if (f != null && f.cracks.contains(pos)) {
				mark(around(pos, true), CEILING);
				GLog.w(Tr.t("The ceiling trembles above the Golem!"));
				return false;
			}
			if (f != null && f.cracks.isEmpty()) newCracks(3);
			if (phase >= 3 && turn % 6 == 0) rocksNear(hero(), 2, null);
			return false;
		}
		@Override protected void onPhase2() { newCracks(4); }
		@Override protected void onPhase3() { newCracks(4); }
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			BossFloor f = floor();
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			for (int c : cells) CellEmitter.get(c).start(Speck.factory(Speck.ROCK), 0.07f, 6);
			hit(cells, 1f, false);
			if (cells.contains(pos)) {
				cracked = 8;
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Tr.t("cracked!"));
				GLog.p(Tr.t("The rocks cracked the Golem's shell! Attack now."));
			}
			if (f != null) for (int c : cells) f.removeCrack(c);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("cracked", cracked); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); cracked = b.getInt("cracked"); }
	}

	public static class DwarfGeneral extends BossMob {
		{ spriteClass = BossSprites.DwarfGeneral.class; }
		@Override public String name() { return Tr.t("Dwarf General"); }
		@Override public String description() { return Tr.t("The soldiers fight for the banner. Without it, they flee."); }
		@Override public String hint() { return Tr.t("Take down the banner behind the line of soldiers: they flee and the General is exposed."); }
		@Override public String hint2() { return Tr.t("The General raises a new banner on the other side of the courtyard!"); }
		@Override public String hint3() { return Tr.t("The General raises the last banner and calls reinforcements!"); }
		@Override protected boolean threePhases() { return true; }
		boolean banner() {
			BossFloor f = floor();
			return f != null && !f.props(Props.Banner.class).isEmpty();
		}
		@Override protected float takenMul(Object src) { return banner() ? 0.35f : 1.2f; }
		/** estandarte novo no lugar mais longe do herói */
		void raiseBanner() {
			BossFloor f = floor();
			if (f == null || banner()) return;
			ArrayList<Integer> c = new ArrayList<>(f.spots);
			int best = -1;
			for (int s : c) if (Actor.findChar(s) == null && (best < 0 || Dungeon.level.distance(s, hero()) > Dungeon.level.distance(best, hero()))) best = s;
			if (best < 0 || Dungeon.level.distance(best, hero()) < 4) best = randomFloor(6);
			if (best < 0) return;
			Props.Banner b = new Props.Banner();
			b.HP = b.HT = 30 + tier * 25;
			f.addProp(b, best);
			for (int i = 0; i < 2; i++) summon(ArenaStuff.soldier(), best);
		}
		@Override protected void onPhase2() { raiseBanner(); }
		@Override protected void onPhase3() { raiseBanner(); for (int i = 0; i < 2; i++) summon(ArenaStuff.soldier(), pos); }
		@Override
		protected boolean special() {
			if (phase2 && banner() && turn % 8 == 0) {
				for (int i = 0; i < 2; i++) summon(ArenaStuff.soldier(), pos);
				return true;
			}
			return false;
		}
	}

	public static class DreadKnight extends BossMob {
		{ spriteClass = BossSprites.DreadKnight.class; immunities.add(Burning.class); }
		private int stance = 0, open = 0;
		@Override public String name() { return Tr.t("Dark Knight"); }
		@Override public String description() { return Tr.t("Counterattacks those who strike at the wrong time. His heavy blow pushes you away."); }
		@Override public String hint() { return Tr.t("Don't attack while he is in his stance. Dodge the marked blow and strike back. The blow pushes you, and the bridge is narrow!"); }
		@Override public String hint2() { return Tr.t("Lava closes off the sides of the bridge!"); }
		@Override public String hint3() { return Tr.t("The lava rises further: only the middle of the bridge is safe!"); }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return open > 0 ? 2f : 0.8f; }
		@Override
		public void damage(int dmg, Object src) {
			if (stance > 0 && src instanceof Char && src != this) {
				if (sprite != null) sprite.showStatus(CharSprite.NEGATIVE, Tr.t("counterattack!"));
				Char a = (Char) src;
				a.damage(Math.round(damageRoll() * 1.5f), new Hit());
				if (a == Dungeon.hero && !a.isAlive()) Dungeon.fail(getClass());
				return;
			}
			super.damage(dmg, src);
		}
		@Override
		protected boolean special() {
			if (open > 0) {
				open--;
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Tr.t("open"));
				return false;
			}
			if (stance > 0) {
				stance = 0;
				ArrayList<Integer> c = new ArrayList<>();
				c.add(hero());
				for (int s : PathFinder.NEIGHBOURS4) c.add(hero() + s);
				mark(c, HEAVY);
				GLog.w(Tr.t("The Knight raises his sword for a heavy blow!"));
				return true;
			}
			if (turn % (phase2 ? 3 : 5) == 0 && Dungeon.level.distance(pos, hero()) <= 3) {
				stance = 1;
				if (sprite != null) sprite.showStatus(CharSprite.NEUTRAL, Tr.t("STANCE"));
				GLog.w(Tr.t("The Dark Knight takes a defensive stance: don't attack now!"));
				return true;
			}
			return false;
		}
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
			boolean wasHere = cells.contains(hero());
			hit(cells, 2f, false);
			if (wasHere && Dungeon.hero.isAlive()) push(Dungeon.hero, 2);
			open = 2;
		}
		@Override
		protected void onPhase2() {
			BossFloor f = floor();
			if (f != null) f.raiseLava();
		}
		@Override
		protected void onPhase3() {
			BossFloor f = floor();
			if (f != null) f.raiseLava();
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("stance", stance); b.put("open", open); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); stance = b.getInt("stance"); open = b.getInt("open"); }
	}

	/** soldado comum, que foge quando o estandarte cai */
	static void scareSoldiers() {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m instanceof BossMob || m instanceof Props.Prop || m.alignment != Char.Alignment.ENEMY) continue;
			Buff.affect(m, Terror.class, 20f);
		}
	}
}
