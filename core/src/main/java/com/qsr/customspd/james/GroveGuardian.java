package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.particles.EarthParticle;
import com.qsr.customspd.effects.particles.FlameParticle;
import com.qsr.customspd.james.boss.BossMob;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.mechanics.ConeAOE;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.modding.ModManager;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.MobSprite;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Guardião do Bosque (James 28/12, vídeo do golem com a árvore nas costas): acorda no meio do círculo quando o
 * ritual do Bosque Escondido termina; vencido, deixa a Semente Ancestral (james/Grove.java).
 *
 * Três fases, aos 66% e 33% da vida. Todo golpe marca as casas antes (o tremor, dois turnos antes; os outros, um):
 * 1, pedra: esmaga em volta e faz o tremor do especial do urso da Druida, maior: perto, em volta; longe, uma onda em cone.
 * 2, lava: bate no chão e as presas de lava sobem em fila; o chão fica em brasa (HotStone). O tremor continua.
 * 3, fúria: lava em três direções, e logo depois do tremor, sem descanso.
 * As pedras do círculo seguram o tremor e a lava.
 */
public class GroveGuardian extends BossMob {

	public static final int SLAM = 1, LAVA = 2, QUAKE = 3;
	private static final int REACH = 8;
	/** descanso entre os golpes, em cada fase */
	private static final int[] REST = {3, 2, 2};
	/** o tremor: em volta até ROUND casas (a última volta só empurra, com metade do dano) ou em cone até FAR casas */
	private static final int ROUND = 3, FAR = 6, CONE = 50;
	/** a pancada chega ao chão neste tempo do movimento de esmagar */
	private static final float LAND = 0.2f;
	/** direções das filas de lava, a partir da Druida; se uma pedra tapa uma, usa a seguinte */
	private static final double[] SIDES = {0, 0.95, -0.95, 1.6, -1.6, 2.4, -2.4};

	/** turnos comuns até o próximo golpe marcado */
	private int rest = 0;
	/** qual golpe da sequência */
	private int step = 0;
	/** turnos a mais com os punhos erguidos antes do tremor */
	private int windup = 0;
	/** onde termina cada fila de lava já marcada; no tremor em cone, a direção dele */
	private int[] aims = {};

	{
		spriteClass = GuardianSprite.class;
		properties.add(Property.INORGANIC);
		setup(3, 210);
	}

	@Override protected boolean threePhases() { return true; }
	@Override public String name() { return Tr.t("Guardian of the Grove"); }
	@Override public String description() { return Tr.t("A golem as old as the stones of the circle, with a tree growing on its back. The ground shows where it will strike: leave the marked spots or hide behind a stone of the circle. Its quake pushes and stuns, and its lava leaves the ground burning."); }
	@Override public String hint() { return Tr.t("The stones of the circle rise. The Guardian wants to know if you deserve the seed."); }
	@Override public String hint2() { return Tr.t("The ground under the Guardian burns. Now its fists wake the lava."); }
	@Override public String hint3() { return Tr.t("The Guardian is furious! Lava bursts out on every side."); }

	/** golpe já marcado para o próximo turno: SLAM, LAVA, QUAKE ou 0 */
	public int marked() { return pending.isEmpty() ? 0 : pendingType; }
	/** o tremor marcado é em volta dele, não em cone */
	public boolean round() { return aims.length == 0; }
	/** a casa está marcada para o próximo golpe */
	public boolean threatens(int cell) { return pending.contains(cell); }

	private GuardianSprite look() { return sprite instanceof GuardianSprite ? (GuardianSprite) sprite : null; }

	@Override
	protected boolean special() {
		if (rest > 0) {
			rest--;
			return false;
		}
		int d = Dungeon.level.distance(pos, hero());
		if (Dungeon.hero.invisible > 0 || d > REACH || !Dungeon.level.heroFOV[pos]) return false;
		int type = QUAKE, s = step++;
		if (phase == 1) {
			if (d <= 1 && s % 2 == 1) type = SLAM;
		} else if (s % 3 != 1) type = s % 3 == 2 && d <= 1 && phase == 2 ? SLAM : LAVA;
		ArrayList<Integer> cells = new ArrayList<>();
		if (type == LAVA) {
			aims = aims(phase >= 3 ? 3 : 1, Math.max(d, 4));
			for (int a : aims) for (int c : line(a, REACH + 2)) if (Dungeon.level.distance(pos, c) <= Dungeon.level.distance(pos, a) && !cells.contains(c)) cells.add(c);
			//colado numa pedra a lava não tem por onde sair
			if (cells.isEmpty()) type = QUAKE;
		}
		if (type == QUAKE) {
			windup = 1;
			boolean round = d < ROUND;
			aims = round ? new int[0] : new int[]{hero()};
			if (round) {
				for (int c = 0; c < Dungeon.level.length(); c++)
					if (c != pos && Dungeon.level.distance(pos, c) <= ROUND && !Dungeon.level.solid[c] && new Ballistica(pos, c, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET).collisionPos == c) cells.add(c);
			} else for (int c : new ConeAOE(new Ballistica(pos, hero(), Ballistica.WONT_STOP), FAR, CONE, Ballistica.STOP_SOLID).cells)
				if (c != pos && !Dungeon.level.solid[c]) cells.add(c);
		}
		if (type == SLAM) cells = around(pos, false);
		if (sprite != null) sprite.turnTo(pos, hero());
		mark(cells, type);
		if (look() != null) look().raise();
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		return true;
	}

	/** a Druida e, com três filas, mais uma de cada lado; a fila para antes de uma pedra */
	private int[] aims(int n, int far) {
		int w = Dungeon.level.width(), x = pos % w, y = pos / w;
		double dir = Math.atan2(hero() / w - y, hero() % w - x);
		ArrayList<Integer> out = new ArrayList<>();
		for (int i = 0; i < SIDES.length && out.size() < n; i++) {
			double a = dir + SIDES[i];
			double k = Math.max(Math.abs(Math.cos(a)), Math.abs(Math.sin(a)));
			int cx = x + (int) Math.round(Math.cos(a) / k * far), cy = y + (int) Math.round(Math.sin(a) / k * far);
			cx = Math.max(1, Math.min(w - 2, cx));
			cy = Math.max(1, Math.min(Dungeon.level.height() - 2, cy));
			ArrayList<Integer> path = line(cx + cy * w, far);
			if (path.isEmpty()) continue;
			int cell = path.get(path.size() - 1);
			if (!out.contains(cell)) out.add(cell);
		}
		int[] r = new int[out.size()];
		for (int i = 0; i < r.length; i++) r[i] = out.get(i);
		return r;
	}

	@Override
	protected void resolve(int type, final ArrayList<Integer> cells) {
		if (type == QUAKE && windup > 0) {
			//mais um turno com os punhos no alto: dá tempo de correr
			windup--;
			mark(cells, type);
			if (look() != null) look().hold();
			return;
		}
		rest = REST[Math.min(phase, 3) - 1];
		if (look() != null) look().smash();
		boolean shown = sprite != null && sprite.parent != null;
		if (type == SLAM) {
			for (int c : cells) if (Dungeon.level.heroFOV[c]) {
				CellEmitter.bottom(c).burst(EarthParticle.FACTORY, 3);
				if (phase >= 2) CellEmitter.bottom(c).burst(FlameParticle.FACTORY, 3);
			}
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			Camera.main.shake(3, 0.5f);
			for (int c : cells) strike(c, 1.3f);
		} else if (type == QUAKE) {
			//na fúria a lava vem logo atrás do tremor
			if (phase >= 3) rest = 0;
			if (!shown) {
				quake(cells);
				return;
			}
			holdTurn = true;
			AnimalPowers.quake(sprite.parent, pos, aims.length == 0 ? -1 : aims[0], cells, LAND, () -> {
				quake(cells);
				next();
			});
		} else {
			if (!shown || aims.length == 0) {
				lava(cells);
				return;
			}
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			holdTurn = true;
			for (int i = 0; i < aims.length; i++)
				StaffFx.spikes(sprite.parent, pos, aims[i], i > 0 ? null : (Callback) () -> {
					lava(cells);
					next();
				}, 3);
		}
	}

	/** machuca, empurra e atordoa, como a pancada do urso; na última volta só empurra */
	private void quake(ArrayList<Integer> cells) {
		ArrayList<Char> hit = new ArrayList<>();
		for (int c : cells) {
			Char ch = Actor.findChar(c);
			if (ch != null && ch != this && ch.alignment != alignment) hit.add(ch);
		}
		for (Char ch : hit) {
			boolean edge = aims.length == 0 && Dungeon.level.distance(pos, ch.pos) >= ROUND;
			strike(ch.pos, edge ? 0.5f : 1f);
			if (!ch.isAlive()) continue;
			if (!edge) Buff.prolong(ch, Paralysis.class, 1f);
			push(ch, edge ? 1 : 2);
		}
	}

	private void lava(ArrayList<Integer> cells) {
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		Camera.main.shake(3, 0.4f);
		for (int c : cells) {
			strike(c, 1.2f);
			GameScene.add(Blob.seed(c, HotStone.TURNS, HotStone.class));
		}
	}

	private void strike(int c, float mul) {
		Char ch = Actor.findChar(c);
		if (ch == null || ch == this || ch.alignment == alignment) return;
		//cresce por andar como um golpe comum, porque a armadura também desconta
		ch.damage(Math.max(0, Math.round(damageRoll() * mul * Scaling.damage(this)) - ch.drRoll()), new Hit());
		if (ch == Dungeon.hero && !ch.isAlive()) {
			Dungeon.fail(getClass());
			GLog.n(Tr.t("You were defeated by ") + name() + ".");
		}
	}

	private void burn(int n) {
		if (sprite != null) sprite.emitter().burst(FlameParticle.FACTORY, n);
		if (look() != null) look().glow();
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
	}

	@Override
	protected void onPhase2() {
		step = 0;
		rest = Math.min(rest, 1);
		burn(25);
	}

	@Override
	protected void onPhase3() {
		step = 0;
		rest = Math.min(rest, 1);
		burn(45);
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		Grove.guardianFell(pos);
	}

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("rest", rest);
		b.put("step", step);
		b.put("windup", windup);
		b.put("aims", aims);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		rest = b.getInt("rest");
		step = b.getInt("step");
		windup = b.getInt("windup");
		aims = b.getIntArray("aims");
	}

	/** o golem: os quadros do vídeo do James, um por um, a 20 por segundo como lá, com outras cores (tools/make_golem_bosque.py) */
	public static class GuardianSprite extends MobSprite {

		private static final int W = 98, H = 64;
		/** segundos de uma casa: metade da caminhada do vídeo (12 quadros), um punho e um pé por casa */
		private static final float STEP = 0.6f;
		private static final int FPS = 20;

		private final Animation left, right, hurt, raise, smash, recover, glow, rise;
		private boolean odd = false;
		/** movimento que espera o de levar dano acabar; sem isto o golpe dele, no mesmo instante, escondia a dor */
		private Animation next = null;

		public GuardianSprite() {
			super();
			texture(ModManager.INSTANCE.getModdedAssetFilePath("sprites/chars/james_golem_bosque.png"));
			TextureFilm f = new TextureFilm(texture, W, H);
			idle = anim(f, FPS, true, 0, 59, 1);
			run = anim(f, FPS, true, 60, 83, 1);
			//a caminhada fica quieta nos quadros 61 e 73: cada metade é o passo de um lado
			right = anim(f, FPS, true, 62, 73, 1);
			left = anim(f, FPS, true, 74, 85, 1);
			hurt = anim(f, FPS, false, 84, 99, 1);
			raise = anim(f, FPS, false, 100, 117, 1);
			smash = anim(f, FPS, false, 118, 138, 1);
			attack = anim(f, FPS, false, 100, 122, 2);
			recover = anim(f, FPS, false, 123, 138, 1);
			//o brilho do rosto no vídeo: quando muda de fase
			glow = anim(f, FPS, false, 139, 179, 1);
			zap = glow.clone();
			die = anim(f, 8, false, 180, 187, 1);
			rise = anim(f, 6, false, 187, 180, -1);
			play(idle);
		}

		/** do quadro `from` ao `to`, de `by` em `by`; depois do 83 da caminhada volta o 60 */
		private static Animation anim(TextureFilm film, int fps, boolean loop, int from, int to, int by) {
			Object[] frames = new Object[(to - from) / by + 1];
			for (int i = 0; i < frames.length; i++) {
				int k = from + i * by;
				frames[i] = from == 74 && k > 83 ? k - 24 : k;
			}
			Animation a = new Animation(fps, loop);
			a.frames(film, frames);
			return a;
		}

		/** a sombra já vem no desenho, como no vídeo */
		@Override
		public void link(Char ch) {
			super.link(ch);
			renderShadow = false;
		}

		private float ember = 0;

		@Override
		public void update() {
			super.update();
			//com um golpe esperando, a dor é cortada depois do tranco
			if (curAnim == hurt && next != null && curFrame >= 8) onComplete(hurt);
			//brasas subindo do corpo: poucas na fase 2, muitas na 3
			int phase = ch instanceof GroveGuardian ? ((GroveGuardian) ch).phase : 1;
			if (phase < 2 || !visible || curAnim == die || (ember -= Game.elapsed) > 0) return;
			ember = phase == 2 ? 0.16f : 0.05f;
			Fx.dot(x + width * Random.Float(0.25f, 0.75f), y + height * Random.Float(0.35f, 0.9f), Random.Float(-5, 5), Random.Float(-34, -16),
					Random.Int(3) == 0 ? 0xFFC050 : 0xFF5A20, 1.5f, 0.8f);
		}

		void rise() { play(rise, true); }
		void raise() { afterHurt(raise); }
		void smash() { play(smash, true); }
		void glow() { afterHurt(glow); }
		/** continua com os punhos no alto, mesmo se levou um golpe no meio */
		void hold() { if (curAnim != raise) afterHurt(raise); }

		private synchronized void afterHurt(Animation a) {
			if (curAnim == hurt) next = a;
			else play(a, true);
		}

		@Override
		public synchronized void attack(int cell, Callback callback) {
			if (curAnim != hurt) {
				super.attack(cell, callback);
				return;
			}
			animCallback = callback;
			turnTo(ch.pos, cell);
			next = attack;
		}

		@Override
		public void place(int cell) {
			super.place(cell);
			//é grande: fica atrás dos outros, para não tapar a Druida
			if (parent != null) parent.sendToBack(this);
		}

		@Override
		public void move(int from, int to) {
			super.move(from, to);
			//um lado por casa, trocando a cada uma
			odd = !odd;
			play(odd ? right : left, true);
			if (motion != null) {
				motion.listener = null;
				motion.killAndErase();
				motion = new PosTweener(this, worldToCamera(to), STEP);
				motion.listener = this;
				parent.add(motion);
			}
		}

		@Override
		public void bloodBurstA(PointF from, int damage) {
			super.bloodBurstA(from, damage);
			if (ch != null && ch.isAlive() && (curAnim == idle || curAnim == hurt || curAnim == smash || curAnim == glow || curAnim == recover)) play(hurt, true);
		}

		@Override
		public synchronized void onComplete(Animation anim) {
			if (anim == hurt || anim == smash || anim == glow || anim == recover || anim == rise) {
				if (curAnim != anim) return;
				Animation after = anim == hurt && next != null ? next : idle;
				next = null;
				play(after, true);
				return;
			}
			super.onComplete(anim);
			if (anim == attack && curAnim == idle) play(recover, true);
		}

		@Override
		public synchronized void play(Animation anim, boolean force) {
			if (curAnim != null && curAnim == die) return;
			super.play(anim, force);
		}

		@Override public int blood() { return 0xFF5E6373; }
	}
}
