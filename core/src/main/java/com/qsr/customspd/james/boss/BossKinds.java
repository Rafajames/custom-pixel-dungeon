package com.qsr.customspd.james.boss;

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
		@Override public String name() { return "Rei Lagarto"; }
		@Override public String description() { return "Mergulha nos lagos para se curar. Cada alavanca seca o lago do seu canto por um tempo."; }
		@Override public String hint() { return "O Rei Lagarto mergulha nos lagos para se curar. Puxe a alavanca do canto daquele lago para secá-lo. A água volta depois de um tempo."; }
		@Override public String hint2() { return "O Rei Lagarto abriu os canos: o lado seco onde você está vai inundar!"; }
		@Override public String hint3() { return "O Rei Lagarto começa a saltar! Saia da casa marcada."; }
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
					GLog.w("O Rei Lagarto mergulha no lago para se curar!");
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
					GLog.w("Os canos rangem: aquele lago vai encher de novo!");
					return true;
				}
			}
			if (phase >= 3 && turn % 6 == 0 && heroInReach(6)) {
				ArrayList<Integer> c = new ArrayList<>();
				c.add(hero());
				mark(c, LEAP);
				GLog.w("O Rei Lagarto se prepara para saltar!");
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
		@Override public String name() { return hidden ? "Baú" : "Mímico Sombrio"; }
		@Override public String description() { return hidden ? "Um baú comum... será? Repare se ele respira." : "Esconde-se entre os baús das celas e cospe moedas."; }
		@Override public String hint() { return "O Mímico Sombrio se esconde entre os baús das celas. Repare qual baú solta vapor e toque nele."; }
		@Override public String hint2() { return "Ele se esconde mais rápido e as moedas agora espalham!"; }
		@Override public String hint3() { return "Os baús falsos estão ganhando vida!"; }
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
			GLog.w("O Mímico Sombrio sumiu entre os baús...");
		}
		void reveal(boolean caught) {
			hidden = false;
			alignment = Alignment.ENEMY;
			if (sprite != null) sprite.alpha(1f);
			if (caught) {
				GLog.p("Achou! Era o Mímico Sombrio!");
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
		@Override public String name() { return "Dragão das Profundezas"; }
		@Override public String description() { return "Voa e sopra fogo. Depois do sopro, pousa cansado num dos ninhos."; }
		@Override public String hint() { return "Esconda-se atrás das colunas quando ele inspirar. Depois do sopro ele pousa cansado num ninho: corra até lá e ataque."; }
		@Override public String hint2() { return "O fogo agora quebra as colunas!"; }
		@Override public String hint3() { return "O teto da caverna começa a desabar!"; }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return tired > 0 ? 2f : 0.6f; }
		@Override
		protected boolean special() {
			if (tired > 0) {
				tired--;
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, "cansado");
				return true;
			}
			if (turn % 5 == 0 && heroInReach(7)) {
				mark(cone(this, hero(), 7), BREATH);
				GLog.w("O dragão enche o peito de fogo!");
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
			GLog.p("O dragão pousou cansado no ninho!");
			tired = 3;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("tired", tired); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); tired = b.getInt("tired"); }
	}

	public static class WarMachine extends BossMob {
		{ spriteClass = BossSprites.Tank.class; properties.add(Property.INORGANIC); baseSpeed = 0.75f; }
		private int exposed = 0, socketCd = 0;
		@Override public String name() { return "Máquina de Guerra"; }
		@Override public String description() { return "Ligada a uma tomada de vapor, fica blindada e se conserta. Desligue a tomada e ataque enquanto ela trava ou recarrega o canhão."; }
		@Override public String hint() { return "A Máquina de Guerra se liga nas tomadas de vapor dos cantos e fica blindada. Atravesse a garagem, desligue a tomada acesa e bata enquanto ela trava."; }
		@Override public String hint2() { return "Os tiros agora derrubam as paredes e soltam pedras do teto!"; }
		@Override public String hint3() { return "Duas tomadas acendem ao mesmo tempo!"; }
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
			off.sort((x, y) -> Dungeon.level.distance(y.pos, hero()) - Dungeon.level.distance(x.pos, hero()));
			for (int i = 0; i < n && i < off.size(); i++) ((Props.Socket) off.get(i)).turnOn();
			if (!off.isEmpty()) GLog.w("Uma tomada de vapor acende: a Máquina de Guerra está blindada!");
		}
		/** uma tomada foi desligada: a máquina trava */
		public void overload() {
			exposed = 3;
			socketCd = phase >= 3 ? 5 : 7;
			Buff.prolong(this, Paralysis.class, 2f);
			if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, "sobrecarga");
			GLog.p("A Máquina de Guerra perdeu o vapor e travou!");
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
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, "recarregando");
				return true;
			}
			if (turn % 4 == 0 && heroInReach(9)) {
				mark(around(hero(), true), CANNON);
				GLog.w("O canhão mira em você!");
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
		@Override public String name() { return "Senhor das Trevas"; }
		@Override public String description() { return "As trevas o protegem. Perto de um braseiro aceso, ele sangra."; }
		@Override public String hint() { return "Só perto de um braseiro aceso o Senhor das Trevas se fere. Os braseiros apagam sozinhos e ele apaga o mais perto dele: corra pela catedral reacendendo."; }
		@Override public String hint2() { return "O Senhor das Trevas chama os morcegos!"; }
		@Override public String hint3() { return "O frio da catedral aumenta: os braseiros duram metade do tempo!"; }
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
		@Override public String name() { return "Dragão Vermelho"; }
		@Override public String description() { return "Escamas em brasa. Na água elas esfriam e amolecem."; }
		@Override public String hint() { return "Atraia o Dragão Vermelho para a água: só com as escamas frias ele sente os golpes. A água seca a cada fase."; }
		@Override public String hint2() { return "O calor secou o lago do meio! Sobraram as poças dos cantos."; }
		@Override public String hint3() { return "Mais duas poças secaram!"; }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return cooled > 0 ? 1.3f : 0.4f; }
		@Override
		protected boolean special() {
			if (Dungeon.level.water[pos]) {
				if (cooled == 0) GLog.p("As escamas do dragão esfriaram!");
				cooled = 4;
				CellEmitter.get(pos).burst(Speck.factory(Speck.STEAM), 6);
			} else if (cooled > 0) cooled--;
			if (turn % 5 == 0 && heroInReach(7)) {
				mark(cone(this, hero(), 6), BREATH);
				GLog.w("O Dragão Vermelho prepara o sopro!");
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
		@Override public String name() { return "Rei de Diamante"; }
		@Override public String description() { return "Armadura de diamante. Ao investir contra um cristal, ela racha."; }
		@Override public String hint() { return "Fique atrás de um cristal: quando o Rei investir e bater nele, a armadura racha. Cada cristal quebrado nasce de novo do outro lado do salão."; }
		@Override public String hint2() { return "O Rei de Diamante investe mais rápido!"; }
		@Override public String hint3() { return "O Rei não para mais quando erra a investida!"; }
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
				GLog.w("O Rei de Diamante vai investir!");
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
			GLog.i("Um cristal novo brota do outro lado do salão.");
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
				GLog.p("O cristal se partiu e a armadura do Rei rachou!");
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
		@Override public String name() { return "Demônio da Fornalha"; }
		@Override public String description() { return "Fornalhas acesas o curam, e cada uma o deixa mais forte."; }
		@Override public String hint() { return "Cada válvula apaga a fornalha do outro lado da fundição, e ela reacende em 20 turnos. Apague todas e ataque."; }
		@Override public String hint2() { return "O chão em volta do demônio pega fogo!"; }
		@Override public String hint3() { return "As fornalhas acesas cospem brasas em volta!"; }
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
		@Override public String name() { return "Lorde Demônio"; }
		@Override public String description() { return "Os portais o protegem. Feche todos para poder feri-lo."; }
		@Override public String hint() { return "Cada portal fica numa ilha. Enquanto houver portal aberto, o Lorde Demônio quase não sente os golpes. A lava sobe a cada fase."; }
		@Override public String hint2() { return "A lava sobe: as ilhas estão encolhendo!"; }
		@Override public String hint3() { return "Um portal se abriu de novo, e a lava sobe mais!"; }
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
		@Override public String name() { return shard ? "Fragmento de Fogo" : "Elemental de Fogo"; }
		@Override public String description() { return "Se divide em quatro. Se algum sobreviver, eles voltam a se juntar."; }
		@Override public String hint() { return "Ele se divide em 4 e os fragmentos tentam se juntar de novo. Enquanto você estiver no círculo do meio, eles não conseguem."; }
		@Override public String hint2() { return "O Elemental se dividiu! Fique no círculo do meio e mate os fragmentos."; }
		@Override public String hint3() { return "O Elemental queima tudo em volta dele!"; }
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
				if (turn % 4 == 0) GLog.p("Você segura o círculo: os fragmentos não conseguem se juntar!");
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
					GLog.n("Os fragmentos se juntaram de novo!");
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
		@Override public String name() { return "Cavaleiro Troll"; }
		@Override public String description() { return "Regenera muito rápido, a não ser que esteja queimando. Na água o fogo apaga."; }
		@Override public String hint() { return "Atraia o Cavaleiro Troll para as fogueiras das cabeceiras: queimando, ele não se cura. Não deixe a luta parar perto da água."; }
		@Override public String hint2() { return "O Cavaleiro Troll agora arremessa você para longe, e corre para a água quando pega fogo!"; }
		@Override public String hint3() { return "O fogo se espalha pela ponte!"; }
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
					if (turn % 3 == 0) GLog.w("O troll corre para a água para apagar o fogo!");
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
		@Override public String name() { return "Bruxa do Fogo"; }
		@Override public String description() { return "Atira bolas de fogo e salta entre os círculos mágicos."; }
		@Override public String hint() { return "Toque nos círculos mágicos atrás das estantes para apagá-los: sem eles a Bruxa não foge. O fogo queima as estantes e abre caminho, para você e para ela."; }
		@Override public String hint2() { return "As bolas de fogo agora explodem!"; }
		@Override public String hint3() { return "Dois círculos mágicos voltaram a brilhar!"; }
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
			free.sort((a, b) -> Dungeon.level.distance(b, hero()) - Dungeon.level.distance(a, hero()));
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
		@Override public String name() { return "Rainha Aranha"; }
		@Override public String description() { return "Mãe da colmeia. Os casulos a protegem e a curam."; }
		@Override public String hint() { return "Enquanto houver casulos, a Rainha se cura e leva metade do dano. Rasgue os casulos antes que eclodam: ela põe ovos novos de tempos em tempos."; }
		@Override public String hint2() { return "A Rainha cospe teia! Teia prende quem pisa nela."; }
		@Override public String hint3() { return "A Rainha põe ovos mais depressa!"; }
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
			GLog.w("A Rainha pôs um ovo num canto do ninho!");
		}
		@Override
		protected boolean special() {
			int n = cocoons();
			if (n > 0 && HP < HT) {
				HP = Math.min(HT, HP + regen() * n);
				if (sprite != null && Dungeon.level.heroFOV[pos]) sprite.showStatus(CharSprite.POSITIVE, "+" + regen() * n);
			}
			if (turn % (phase >= 3 ? 5 : 8) == 0) lay();
			if (phase2 && turn % 4 == 0 && heroInReach(6)) {
				for (int c : around(hero(), true)) {
					if (c == hero() || Random.Int(2) == 0) GameScene.add(Blob.seed(c, 15, com.qsr.customspd.actors.blobs.Web.class));
				}
				Sample.INSTANCE.play(Assets.Sounds.MISS);
				GLog.w("A Rainha cuspiu teia em você!");
				return true;
			}
			return false;
		}
	}

	/** Abismo: salta sobre a área marcada e fica tonto depois do salto */
	public static class Rasgador extends BossMob {
		{ spriteClass = BossSprites.Rasgador.class; properties.add(Property.DEMONIC); }
		private int dizzy = 0;
		@Override public String name() { return "Rasgador Ancestral"; }
		@Override public String description() { return "O primeiro dos rasgadores do abismo. Salta de longe e cai com tudo."; }
		@Override public String hint() { return "O Rasgador salta sobre a área marcada em vermelho: saia dela! Depois do salto ele fica tonto e leva muito mais dano."; }
		@Override public String hint2() { return "O Rasgador salta mais vezes!"; }
		@Override public String hint3() { return "O Rasgador quase não fica mais tonto!"; }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return dizzy > 0 ? 1.8f : 0.6f; }
		@Override
		protected boolean special() {
			if (dizzy > 0) {
				dizzy--;
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, "tonto");
				return true;
			}
			if (turn % (phase2 ? 3 : 5) == 0 && Dungeon.level.distance(pos, hero()) >= 2 && heroInReach(9)) {
				mark(around(hero(), true), LEAP);
				GLog.w("O Rasgador se prepara para saltar!");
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
		@Override public String name() { return "Olho do Vazio"; }
		@Override public String description() { return "Um olho que enxerga através do nada. O raio dele atravessa tudo, menos as colunas."; }
		@Override public String hint() { return "O Olho mira um raio na linha marcada: saia dela ou se esconda atrás de uma coluna. Depois de disparar, ele fica fraco por um instante."; }
		@Override public String hint2() { return "O Olho mira mais depressa!"; }
		@Override public String hint3() { return "O Olho dispara dois raios seguidos!"; }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return tired > 0 ? 1.7f : 0.6f; }
		private boolean again = false;
		@Override
		protected boolean special() {
			if (tired > 0) {
				tired--;
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, "fraco");
				return true;
			}
			if ((again || turn % (phase2 ? 3 : 5) == 0) && heroInReach(10)) {
				again = false;
				ArrayList<Integer> l = line(hero(), 14);
				if (l.isEmpty()) return false;
				mark(l, BURST);
				GLog.w("O Olho do Vazio vai disparar!");
				return true;
			}
			return false;
		}
		@Override
		protected void resolve(int type, ArrayList<Integer> cells) {
			if (sprite != null) sprite.attack(cells.get(cells.size() - 1));
			hit(cells, 2f, false);
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			if (phase >= 3 && !again && tired == 0) { again = true; tired = 0; }
			else tired = 2;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("tired", tired); b.put("again", again); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); tired = b.getInt("tired"); again = b.getBoolean("again"); }
	}

	/** Lab. espacial: solta gás tóxico em volta; depois do gás, as aberturas ficam expostas */
	public static class Prototype extends BossMob {
		{ spriteClass = BossSprites.Prototipo.class; properties.add(Property.INORGANIC); immunities.add(com.qsr.customspd.actors.blobs.ToxicGas.class); baseSpeed = 0.8f; }
		private int open = 0;
		@Override public String name() { return "Protótipo DM-X"; }
		@Override public String description() { return "Máquina experimental do laboratório. A blindagem abre quando ela solta o gás."; }
		@Override public String hint() { return "O Protótipo solta gás tóxico em volta de si. Afaste-se do gás e ataque logo depois: com as aberturas expostas ele leva muito mais dano."; }
		@Override public String hint2() { return "O Protótipo solta gás mais vezes!"; }
		@Override public String hint3() { return "O gás do Protótipo se espalha mais!"; }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return open > 0 ? 1.8f : 0.5f; }
		@Override
		protected boolean special() {
			if (open > 0) open--;
			if (turn % (phase2 ? 5 : 7) == 0) {
				GameScene.add(Blob.seed(pos, (phase >= 3 ? 400 : 250) + tier * 30, com.qsr.customspd.actors.blobs.ToxicGas.class));
				if (sprite != null) sprite.zap(pos);
				Sample.INSTANCE.play(Assets.Sounds.GAS);
				GLog.w("O Protótipo soltou gás! As aberturas estão expostas.");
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
		@Override public String name() { return "Filhote de aranha"; }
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
		@Override public String name() { return "Fera Ratazana"; }
		@Override public String description() { return "Só pode ser ferida enquanto come a isca. Foge para as tocas quando se machuca."; }
		@Override public String hint() { return "A Fera só sente dano enquanto come uma isca de carne: jogue a isca no chão e ataque enquanto ela come. Se acabar a isca, outra aparece na arena. Fique 2 turnos ao lado de uma toca para tapá-la."; }
		@Override public String hint2() { return "A Fera chama a ninhada pelas tocas abertas!"; }
		@Override public String hint3() { return "A Fera está furiosa e morde mais forte!"; }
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
			GLog.p("Você tapou uma toca! Faltam " + f.burrows.size() + ".");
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
			GLog.w("A Fera fugiu para uma toca!");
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
					GLog.w("A Fera saiu de outra toca!");
				}
				return true;
			}
			if (eating > 0) {
				eating--;
				if (eating == 0) checkFlee();
				else if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, "comendo");
				return true;
			}
			Heap bait = null;
			for (Heap h : Dungeon.level.heaps.valueList()) if (h.peek() instanceof ArenaStuff.Bait) bait = h;
			//sem isca no chão nem na mochila, a luta não teria fim: uma isca nova cai na arena
			if (bait == null && Dungeon.hero.belongings.getItem(ArenaStuff.Bait.class) == null && turn % 6 == 0) {
				int c = randomFloor(2);
				if (c >= 0) {
					Dungeon.level.drop(new ArenaStuff.Bait(), c).sprite.drop();
					GLog.p("Uma isca de carne caiu na arena!");
				}
			}
			if (bait != null) {
				if (Dungeon.level.distance(pos, bait.pos) <= 1) {
					bait.pickUp();
					if (bait.isEmpty()) bait.destroy();
					eating = 5;
					GLog.p("A Fera está comendo a isca! Ataque agora.");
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
		@Override public String description() { return "Enquanto a urna existir, ele volta da morte."; }
		@Override public String hint() { return "Ache a urna nos cantos da cripta e quebre-a, senão o Lich sempre volta. A cada fase ele esconde a urna em outro canto."; }
		@Override public String hint2() { return "O Lich escondeu a urna em outro lugar, e os túmulos se abrem!"; }
		@Override public String hint3() { return "A urna mudou de lugar de novo!"; }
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
				GLog.n("O Lich se ergue de novo! Quebre a urna.");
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
		@Override public String name() { return "Golem de Rocha Negra"; }
		@Override public String description() { return "Quase nenhuma arma o arranha... a não ser que o teto caia sobre ele."; }
		@Override public String hint() { return "Leve o Golem para baixo do teto rachado: as pedras quebram a casca dele. O teto racha em outros lugares a cada fase."; }
		@Override public String hint2() { return "O teto racha em novos lugares!"; }
		@Override public String hint3() { return "A mina treme: pedras caem perto de você!"; }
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
			if (cracked > 0 && --cracked == 0) GLog.w("A casca do Golem endureceu de novo.");
			BossFloor f = floor();
			if (f != null && f.cracks.contains(pos)) {
				mark(around(pos, true), CEILING);
				GLog.w("O teto treme sobre o Golem!");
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
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, "rachou!");
				GLog.p("As pedras racharam a casca do Golem! Ataque agora.");
			}
			if (f != null) for (int c : cells) f.removeCrack(c);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("cracked", cracked); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); cracked = b.getInt("cracked"); }
	}

	public static class DwarfGeneral extends BossMob {
		{ spriteClass = BossSprites.DwarfGeneral.class; }
		@Override public String name() { return "General Anão"; }
		@Override public String description() { return "Os soldados lutam pelo estandarte. Sem ele, fogem."; }
		@Override public String hint() { return "Derrube o estandarte atrás da linha de soldados: eles fogem e o General fica exposto."; }
		@Override public String hint2() { return "O General ergue um estandarte novo do outro lado do pátio!"; }
		@Override public String hint3() { return "O General ergue o último estandarte e chama reforços!"; }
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
		@Override public String name() { return "Cavaleiro Sombrio"; }
		@Override public String description() { return "Contra-ataca quem golpeia na hora errada. O golpe pesado empurra para longe."; }
		@Override public String hint() { return "Não ataque quando ele estiver em postura. Desvie do golpe marcado e revide. O golpe empurra, e a ponte é estreita!"; }
		@Override public String hint2() { return "A lava fecha as laterais da ponte!"; }
		@Override public String hint3() { return "A lava sobe mais: só o meio da ponte é seguro!"; }
		@Override protected boolean threePhases() { return true; }
		@Override protected float takenMul(Object src) { return open > 0 ? 2f : 0.8f; }
		@Override
		public void damage(int dmg, Object src) {
			if (stance > 0 && src instanceof Char && src != this) {
				if (sprite != null) sprite.showStatus(CharSprite.NEGATIVE, "contra-ataque!");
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
				if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, "aberto");
				return false;
			}
			if (stance > 0) {
				stance = 0;
				ArrayList<Integer> c = new ArrayList<>();
				c.add(hero());
				for (int s : PathFinder.NEIGHBOURS4) c.add(hero() + s);
				mark(c, HEAVY);
				GLog.w("O Cavaleiro ergue a espada para um golpe pesado!");
				return true;
			}
			if (turn % (phase2 ? 3 : 5) == 0 && Dungeon.level.distance(pos, hero()) <= 3) {
				stance = 1;
				if (sprite != null) sprite.showStatus(CharSprite.NEUTRAL, "POSTURA");
				GLog.w("O Cavaleiro Sombrio assume postura de defesa: não ataque agora!");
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
