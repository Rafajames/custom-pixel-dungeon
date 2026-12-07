package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.effects.BlobEmitter;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.FlameParticle;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Perigos de cenário: gelo escorregadio, fendas de fogo e de gás, desabamentos. */
public class Hazards {

	public static abstract class Hazard extends Blob {
		int turns = 0;

		@Override
		protected void evolve() {
			ArrayList<Integer> cells = new ArrayList<>();
			for (int cell = 0; cell < cur.length; cell++) {
				off[cell] = cur[cell];
				volume += off[cell];
				if (cur[cell] > 0) cells.add(cell);
			}
			turns++;
			if (Dungeon.hero != null && Dungeon.hero.isAlive() && !cells.isEmpty()) tick(cells);
		}

		abstract void tick(ArrayList<Integer> cells);

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("turns", turns);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			turns = b.getInt("turns");
		}
	}

	public static class Ice extends Hazard {
		@Override void tick(ArrayList<Integer> cells) {
			Char hero = Dungeon.hero;
			if (cur[hero.pos] <= 0 || Dungeon.hero.flying || Random.Int(100) >= 25) return;
			ArrayList<Integer> free = new ArrayList<>();
			for (int step : PathFinder.NEIGHBOURS8) {
				int c = hero.pos + step;
				if (Dungeon.level.passable[c] && Actor.findChar(c) == null) free.add(c);
			}
			if (free.isEmpty()) return;
			int to = Random.element(free), from = hero.pos;
			Dungeon.hero.interrupt();
			hero.pos = to;
			if (hero.sprite != null) hero.sprite.move(from, to);
			Dungeon.level.occupyCell(hero);
			Dungeon.observe();
			GLog.w("Você escorregou no gelo!");
		}
		@Override public void use(BlobEmitter e) { super.use(e); e.pour(Speck.factory(Speck.LIGHT), 1.2f); }
		@Override public String tileDesc() { return "Gelo escorregadio. Você pode deslizar para o lado."; }
	}

	public static class FireVent extends Hazard {
		@Override void tick(ArrayList<Integer> cells) {
			if (turns % 9 == 8) warn(cells, "As fendas no chão estão esquentando...");
			if (turns % 9 == 0) for (int c : cells) GameScene.add(Blob.seed(c, 2, Fire.class));
		}
		@Override public void use(BlobEmitter e) { super.use(e); e.pour(FlameParticle.FACTORY, 0.8f); }
		@Override public String tileDesc() { return "Fenda de fogo. Solta chamas de tempos em tempos."; }
	}

	public static class GasVent extends Hazard {
		@Override void tick(ArrayList<Integer> cells) {
			if (turns % 12 == 11) warn(cells, "Você ouve um chiado de gás...");
			for (int c : cells) {
				if (off[c] > 1) {
					//apagada por uma explosão
					off[c]--;
					volume--;
					if (off[c] == 1) GameScene.add(Blob.seed(c, 25, ToxicGas.class));
				} else if (turns % 12 == 0) {
					GameScene.add(Blob.seed(c, 25, ToxicGas.class));
				}
			}
		}
		@Override public void use(BlobEmitter e) { super.use(e); e.pour(Speck.factory(Speck.TOXIC), 1.5f); }
		@Override public String tileDesc() { return "Rachadura de gás. Solta gás tóxico de tempos em tempos."; }
	}

	public static class CaveIn extends Hazard {
		private int target = -1;
		@Override void tick(ArrayList<Integer> cells) {
			if (target >= 0) {
				fall(target);
				target = -1;
			} else if (turns % 6 == 0) {
				for (int c : cells) {
					if (Dungeon.level.distance(c, Dungeon.hero.pos) <= 2) {
						target = c;
						CellEmitter.get(c).start(Speck.factory(Speck.ROCK), 0.2f, 3);
						GLog.w("O teto está rachando! Afaste-se!");
						Dungeon.hero.interrupt();
						return;
					}
				}
			}
		}
		private void fall(int center) {
			Camera.main.shake(3f, 0.5f);
			for (int step : PathFinder.NEIGHBOURS9) {
				int c = center + step;
				if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c]) continue;
				CellEmitter.get(c).start(Speck.factory(Speck.ROCK), 0.07f, 5);
				Char ch = Actor.findChar(c);
				if (ch == null) continue;
				ch.damage(Random.NormalIntRange(2 + Dungeon.depth / 2, 5 + Dungeon.depth), this);
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 1f);
				else if (ch == Dungeon.hero) {
					Dungeon.fail(getClass());
					GLog.n("Você foi soterrado.");
				}
			}
		}
		@Override public void use(BlobEmitter e) { super.use(e); e.pour(Speck.factory(Speck.ROCK), 4f); }
		@Override public String tileDesc() { return "Teto instável. Pedras podem cair aqui."; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("target", target + 1); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); target = b.getInt("target") - 1; }
	}

	private static void warn(ArrayList<Integer> cells, String text) {
		for (int c : cells) {
			if (Dungeon.level.distance(c, Dungeon.hero.pos) <= 5) {
				GLog.w(text);
				return;
			}
		}
	}

	static Class<? extends Hazard> typeFor(String name) {
		if (!Floors.common(name) || Floors.number(name) < 3) return null;
		if (com.qsr.customspd.james.boss.Bosses.arenaFloor(name)) return null;
		//mistura a semente para andares vizinhos não saírem iguais
		long roll = ((Dungeon.seed * 31 + name.hashCode()) * 0x9E3779B97F4A7C15L) >>> 24;
		if (roll % 100 >= 45) return null;
		String scenery = SceneryNames.of(Dungeon.layout.getDungeon().get(name).getLayout()).toLowerCase();
		if (scenery.contains("gel") || scenery.contains("nevad") || scenery.contains("frigor")) return Ice.class;
		boolean other = (roll / 100) % 2 == 0;
		switch ((Dungeon.layout.getDungeon().get(name).getDepth() - 1) / 5) {
			case 0: return other ? GasVent.class : Ice.class;
			case 1: return other ? FireVent.class : GasVent.class;
			case 2: return other ? CaveIn.class : Ice.class;
			case 3: return other ? GasVent.class : FireVent.class;
			default: return other ? FireVent.class : CaveIn.class;
		}
	}

	public static void ensure(Level level, int heroPos) {
		if (level instanceof com.qsr.customspd.levels.BossFloor) return;
		Class<? extends Hazard> type = typeFor(Dungeon.levelName);
		if (type == null) return;
		for (Blob b : level.blobs.values()) if (b instanceof Hazard) return;
		int patches = type == Ice.class ? 6 : 4;
		int w = level.width();
		for (int tries = 0; tries < 3000 && patches > 0; tries++) {
			int cell = Random.Int(w + 1, level.length() - w - 1);
			//em mapas apertados, aceita qualquer casa de chão
			boolean ok = tries < 1500 ? Priestess.open(level, cell)
					: level.passable[cell] && !level.solid[cell] && level.heaps.get(cell) == null;
			if (!ok || level.distance(cell, heroPos) < (tries < 2500 ? 7 : 3)) continue;
			Blob.seed(cell, 1, type, level);
			if (type == Ice.class) for (int step : PathFinder.NEIGHBOURS4) if (level.passable[cell + step]) Blob.seed(cell + step, 1, type, level);
			patches--;
		}
	}
}
