package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.ConfusionGas;
import com.qsr.customspd.actors.blobs.CorrosiveGas;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.ParalyticGas;
import com.qsr.customspd.actors.blobs.StenchGas;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.particles.BlastParticle;
import com.qsr.customspd.effects.particles.SmokeParticle;
import com.qsr.customspd.items.bombs.Bomb;
import com.qsr.customspd.levels.rooms.special.ToxicGasRoom;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** fogo encostando no gás: a nuvem inteira explode */
public class GasBlast {

	private static final Class<?>[] GASES = {
			ToxicGas.class, ParalyticGas.class, ConfusionGas.class, StenchGas.class, CorrosiveGas.class };

	private static final int ROOM_PAUSE = 10, CRACK_PAUSE = 36;

	@SuppressWarnings("unchecked")
	public static boolean gasAt(int cell){
		for (Class<?> g : GASES) if (Blob.volumeAt(cell, (Class<? extends Blob>)g) > 0) return true;
		return false;
	}

	public static void check(){
		Blob fire = Dungeon.level.blobs.get(Fire.class);
		if (fire == null || fire.volume == 0) return;
		boolean[] seen = new boolean[Dungeon.level.length()];
		ArrayList<Integer> cloud = new ArrayList<>();
		for (int cell = 0; cell < seen.length; cell++) {
			if (fire.cur[cell] > 0 && gasAt(cell)) {
				seen[cell] = true;
				cloud.add(cell);
			}
		}
		if (cloud.isEmpty()) return;
		grow(cloud, seen);
		explode(cloud, false);
	}

	/** faísca elétrica (raio) acendendo o gás: a nuvem inteira explode em explosão elétrica */
	public static void electricAt(int cell){
		if (cell < 0 || cell >= Dungeon.level.length() || !gasAt(cell)) return;
		boolean[] seen = new boolean[Dungeon.level.length()];
		ArrayList<Integer> cloud = new ArrayList<>();
		seen[cell] = true;
		cloud.add(cell);
		grow(cloud, seen);
		explode(cloud, true);
	}

	/** o fogo (ou a faísca) corre por toda a nuvem ligada */
	private static void grow(ArrayList<Integer> cloud, boolean[] seen){
		for (int i = 0; i < cloud.size(); i++) {
			for (int n : PathFinder.NEIGHBOURS8) {
				int c = cloud.get(i) + n;
				if (c >= 0 && c < seen.length && !seen[c] && gasAt(c)) {
					seen[c] = true;
					cloud.add(c);
				}
			}
		}
	}

	/** toda nuvem de gás que o herói vê (inteira, mesmo a ponta escondida) e a que está a até `radius` casas de `center` */
	static ArrayList<Integer> cloudInSight(int center, int radius){
		boolean[] seen = new boolean[Dungeon.level.length()];
		ArrayList<Integer> cloud = new ArrayList<>();
		for (int cell = 0; cell < seen.length; cell++) {
			if ((Dungeon.level.heroFOV[cell] || Dungeon.level.distance(center, cell) <= radius) && gasAt(cell)) {
				seen[cell] = true;
				cloud.add(cell);
			}
		}
		grow(cloud, seen);
		return cloud;
	}

	/** tira da tela as fumacinhas paradas dos gases: sem isto elas ainda ficam uns 3 segundos depois que o gás sumiu */
	@SuppressWarnings("unchecked")
	static void clearPuffs(){
		for (Class<?> g : GASES) {
			Blob gas = Dungeon.level.blobs.get((Class<? extends Blob>)g);
			if (gas == null || gas.emitter == null) continue;
			for (com.watabou.noosa.Gizmo puff : gas.emitter.snapshot()) if (puff != null && puff.alive) puff.kill();
		}
	}

	/** some com o gás dessas casas e cala por um tempo as fontes dele (sala do gás, rachaduras) */
	@SuppressWarnings("unchecked")
	static void remove(ArrayList<Integer> cloud){
		for (int cell : cloud) {
			for (Class<?> g : GASES) {
				Blob gas = Dungeon.level.blobs.get((Class<? extends Blob>)g);
				if (gas != null && gas.volume > 0) gas.clear(cell);
			}
		}
		CorrosiveGas acid = (CorrosiveGas) Dungeon.level.blobs.get(CorrosiveGas.class);
		if (acid != null) acid.forget();
		pauseSources(cloud);
	}

	private static void explode(ArrayList<Integer> cloud, boolean electric){
		remove(cloud);

		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		boolean seen = false;
		int sparks = Math.max(6, Math.min(30, 150 / cloud.size()));
		for (int cell : cloud) {
			if (!Dungeon.level.heroFOV[cell]) continue;
			seen = true;
			if (electric) {
				CellEmitter.center(cell).burst(com.qsr.customspd.effects.particles.SparkParticle.FACTORY, sparks);
			} else {
				CellEmitter.center(cell).burst(BlastParticle.FACTORY, sparks);
				CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 4);
			}
		}
		if (seen) Camera.main.shake(4, 0.6f);
		if (electric && seen) {
			com.qsr.customspd.scenes.GameScene.flash(0x2244AA, true);
			ArrayList<com.qsr.customspd.effects.Lightning.Arc> arcs = new ArrayList<>();
			for (int i = 1; i < cloud.size() && arcs.size() < 8; i += Math.max(1, cloud.size() / 8)) {
				arcs.add(new com.qsr.customspd.effects.Lightning.Arc(
						com.qsr.customspd.tiles.DungeonTilemap.raisedTileCenterToWorld(cloud.get(i - 1)),
						com.qsr.customspd.tiles.DungeonTilemap.raisedTileCenterToWorld(cloud.get(i))));
			}
			if (!arcs.isEmpty() && Dungeon.hero != null && Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null) {
				Dungeon.hero.sprite.parent.addToFront(new com.qsr.customspd.effects.Lightning(arcs, null));
			}
		}

		//dano de bomba em quem estiver na nuvem; itens no chão não são destruídos
		Char atual = null;
		try {
			for (int cell : cloud) {
				Char ch = Actor.findChar(cell);
				atual = ch;
				if (ch == null || !ch.isAlive()) continue;
				int dmg = Random.NormalIntRange(5 + Dungeon.scalingDepth(), 10 + Dungeon.scalingDepth()*2) - ch.drRoll();
				if (dmg > 0) ch.damage(dmg, new Bomb());
				if (electric && ch.isAlive()) com.qsr.customspd.actors.buffs.Buff.prolong(ch, com.qsr.customspd.actors.buffs.Paralysis.class, 1f);
				if (ch == Dungeon.hero && !ch.isAlive()) {
					GLog.n(Tr.t("The gas explosion killed you..."));
					Dungeon.fail(Bomb.class);
				}
			}
		} catch (RuntimeException e) {
			// diagnóstico do teste de jogador: onde a explosão quebrou (alvo atual da explosão)
			if (System.getenv("JAMES_AUTOTEST") != null) {
				System.out.println("GASBLAST ERRO no dano, alvo " + (atual == null ? "nenhum" : atual.getClass().getName()) + ": " + e);
			}
			throw e;
		}
	}

	/** o gás das salas volta depois de um tempo; o das rachaduras demora bem mais */
	private static void pauseSources(ArrayList<Integer> cloud){
		ToxicGasRoom.ToxicGasSeed room = (ToxicGasRoom.ToxicGasSeed) Dungeon.level.blobs.get(ToxicGasRoom.ToxicGasSeed.class);
		if (room != null && room.volume > 0) {
			for (int cell : cloud) {
				if (near(room, cell, 3)) {
					room.pause = ROOM_PAUSE;
					break;
				}
			}
		}
		Blob cracks = Dungeon.level.blobs.get(Hazards.GasVent.class);
		if (cracks != null && cracks.volume > 0) {
			for (int v = 0; v < cracks.cur.length; v++) {
				if (cracks.cur[v] <= 0) continue;
				for (int cell : cloud) {
					if (Dungeon.level.distance(v, cell) <= 2) {
						//o valor da casa guarda quantos turnos a rachadura fica apagada
						cracks.volume += CRACK_PAUSE + 1 - cracks.cur[v];
						cracks.cur[v] = CRACK_PAUSE + 1;
						break;
					}
				}
			}
		}
	}

	private static boolean near(Blob source, int cell, int dist){
		for (int v = 0; v < source.cur.length; v++) {
			if (source.cur[v] > 0 && Dungeon.level.distance(v, cell) <= dist) return true;
		}
		return false;
	}
}
