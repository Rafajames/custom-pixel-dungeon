package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.effects.Beam;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.particles.EarthParticle;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.james.boss.BossMob;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.modding.ModManager;
import com.qsr.customspd.sprites.MobSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.util.ArrayList;

/**
 * Guardião do Bosque (James 28/12, vídeo do golem com a árvore nas costas): acorda no meio do círculo quando o
 * ritual do Bosque Escondido termina; vencido, deixa a Semente Ancestral (james/Grove.java).
 *
 * De perto ergue os dois punhos e, um turno depois, esmaga o chão em volta dele. De longe junta luz nos olhos e, um
 * turno depois, solta um raio em linha reta, que as pedras do círculo seguram. As casas ficam marcadas nesse turno.
 * Abaixo da metade da vida descansa menos entre os golpes, e quem é esmagado fica preso em raízes.
 */
public class GroveGuardian extends BossMob {

	public static final int SLAM = 1, RAY = 2;
	private static final int REACH = 8;

	/** turnos comuns até o próximo golpe marcado */
	private int rest = 0;

	{
		spriteClass = GuardianSprite.class;
		properties.add(Property.INORGANIC);
		setup(3, 210);
	}

	@Override public String name() { return Tr.t("Guardian of the Grove"); }
	@Override public String description() { return Tr.t("A golem as old as the stones of the circle, with a tree growing on its back. When it raises its fists, get away from it. When its eyes shine, leave the line or hide behind a stone."); }
	@Override public String hint() { return Tr.t("The stones of the circle rise. The Guardian wants to know if you deserve the seed."); }
	@Override public String hint2() { return Tr.t("Roots spread around the Guardian. It will not wait as long now."); }

	/** golpe já marcado para o próximo turno: SLAM, RAY ou 0 */
	public int marked() { return pending.isEmpty() ? 0 : pendingType; }

	private GuardianSprite look() { return sprite instanceof GuardianSprite ? (GuardianSprite) sprite : null; }

	@Override
	protected boolean special() {
		if (rest > 0) {
			rest--;
			return false;
		}
		int d = Dungeon.level.distance(pos, hero());
		if (Dungeon.hero.invisible > 0 || d > REACH || !sees(hero())) return false;
		if (sprite != null) sprite.turnTo(pos, hero());
		if (d <= 1) {
			mark(around(pos, false), SLAM);
			if (look() != null) look().raise();
			Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		} else {
			mark(line(hero(), REACH), RAY);
			if (look() != null) look().gather();
			Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		}
		return true;
	}

	@Override
	protected void resolve(int type, ArrayList<Integer> cells) {
		rest = phase2 ? 2 : 3;
		if (type == SLAM) {
			if (look() != null) look().smash();
			for (int c : cells) if (Dungeon.level.heroFOV[c]) CellEmitter.bottom(c).burst(EarthParticle.FACTORY, 3);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			Camera.main.shake(3, 0.5f);
			strike(cells, 1.3f, phase2);
		} else {
			if (look() != null && !cells.isEmpty()) look().shine(cells.get(cells.size() - 1));
			strike(cells, 1.1f, false);
		}
	}

	private void strike(ArrayList<Integer> cells, float mul, boolean roots) {
		for (int c : cells) {
			Char ch = Actor.findChar(c);
			if (ch == null || ch == this || ch.alignment == alignment) continue;
			ch.damage(Math.max(0, Math.round(damageRoll() * mul) - ch.drRoll()), new Hit());
			if (ch.isAlive()) {
				if (roots) Buff.prolong(ch, Roots.class, 2f);
			} else if (ch == Dungeon.hero) {
				Dungeon.fail(getClass());
				GLog.n(Tr.t("You were defeated by ") + name() + ".");
			}
		}
	}

	@Override
	protected void onPhase2() {
		if (sprite != null) sprite.emitter().burst(LeafParticle.GENERAL, 20);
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
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		rest = b.getInt("rest");
	}

	/** o golem: poses e ritmo do vídeo do James, desenho próprio (tools/make_golem_bosque.py) */
	public static class GuardianSprite extends MobSprite {

		private static final int W = 60, H = 52;
		/** segundos de um passo; o passo comum (0,1 s) não deixaria ver os punhos andando */
		private static final float STEP = 0.35f;

		private final Animation left, right, hurt, raise, smash, gather, shine, rise;
		private boolean odd = false;
		/** movimento que espera o de levar dano acabar; sem isto o golpe dele, no mesmo instante, escondia a dor */
		private Animation next = null;

		public GuardianSprite() {
			super();
			texture(ModManager.INSTANCE.getModdedAssetFilePath("sprites/chars/james_golem_bosque.png"));
			TextureFilm f = new TextureFilm(texture, W, H);
			idle = anim(f, 5, true, 0, 1, 2, 3);
			run = anim(f, 7, true, 4, 5, 6, 7, 8, 9, 10, 11);
			right = anim(f, 12, true, 5, 6, 7, 8);
			left = anim(f, 12, true, 9, 10, 11, 4);
			hurt = anim(f, 14, false, 12, 13, 14, 14, 15);
			raise = anim(f, 12, false, 16, 17, 18, 19, 20);
			smash = anim(f, 14, false, 21, 22, 23, 24, 24, 25);
			attack = anim(f, 16, false, 16, 17, 18, 21, 22, 23, 24);
			gather = anim(f, 8, false, 26, 27, 28);
			shine = anim(f, 10, false, 29, 30, 29, 30, 29, 30, 31);
			zap = shine.clone();
			die = anim(f, 8, false, 32, 33, 34, 35, 36, 37);
			rise = anim(f, 6, false, 37, 37, 36, 35, 34, 33, 32, 0);
			shadowWidth = 0.9f;
			shadowHeight = 0.2f;
			play(idle);
		}

		private static Animation anim(TextureFilm film, int fps, boolean loop, Object... frames) {
			Animation a = new Animation(fps, loop);
			a.frames(film, frames);
			return a;
		}

		void rise() { play(rise, true); }
		void raise() { afterHurt(raise); }
		void smash() { play(smash, true); }
		void gather() { afterHurt(gather); }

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

		void shine(int to) {
			turnTo(ch.pos, to);
			play(shine, true);
			if (parent != null && (visible || Dungeon.level.heroFOV[to])) {
				PointF eyes = new PointF(x + width / 2 + (flipHorizontal ? -5 : 5), y + height - 22);
				parent.add(new Beam.GroveRay(eyes, DungeonTilemap.raisedTileCenterToWorld(to)));
			}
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
			//um punho por passo, trocando a cada casa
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
			if (ch != null && ch.isAlive() && (curAnim == idle || curAnim == hurt || curAnim == smash || curAnim == shine)) play(hurt, true);
		}

		@Override
		public synchronized void onComplete(Animation anim) {
			if (anim == hurt || anim == smash || anim == shine || anim == rise) {
				if (curAnim != anim) return;
				Animation after = anim == hurt && next != null ? next : idle;
				next = null;
				play(after, true);
				return;
			}
			super.onComplete(anim);
		}

		@Override
		public synchronized void play(Animation anim, boolean force) {
			if (curAnim != null && curAnim == die) return;
			super.play(anim, force);
		}

		@Override public int blood() { return 0xFF988A82; }
	}
}
