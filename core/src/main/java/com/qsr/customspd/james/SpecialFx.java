package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.sprites.MissileSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Desenhos dos especiais de ClassSpecial, com as figuras e as partículas do próprio jogo. */
public class SpecialFx {

	/** cena curta: anda uma vez por quadro, mesmo que a lista do grupo mude no meio */
	private abstract static class Play extends Gizmo {
		private float last = -1;
		float time = 0;

		@Override
		public void update() {
			if (last == Game.timeTotal) return;
			last = Game.timeTotal;
			time += Game.elapsed;
			step();
		}

		abstract void step();

		void over(Callback done) {
			killAndErase();
			done.call();
		}
	}

	/** figura do herói que fica para trás e some */
	private static class Shade extends Image {
		private static final float LIFE = 0.4f;
		private float left = LIFE;

		Shade(HeroSprite s, float r, float g, float b) {
			copy(s);
			flipHorizontal = s.flipHorizontal;
			frame(s.frame());
			x = s.x;
			y = s.y;
			tint(r, g, b, 0.6f);
		}

		@Override
		public void update() {
			super.update();
			left -= Game.elapsed;
			if (left <= 0) killAndErase();
			else alpha(0.7f * left / LIFE);
		}
	}

	// ---------- Lutador

	private static final float JAB = 0.2f, FINISH = 0.5f;

	/** três socos seguidos em alturas diferentes; o último é o mais forte. "hit" vem em cada um */
	/** só o desenho, para a prévia */
	public static void test(HeroSprite hero, Char enemy) {
		combo(hero, enemy, () -> enemy.sprite.flash(), () -> {});
	}

	static void combo(final HeroSprite hero, final Char enemy, final Callback hit, final Callback done) {
		hero.turnTo(hero.ch.pos, enemy.pos);
		hero.parent.add(new Play() {
			private int n = 0, hits = 0;

			@Override
			void step() {
				//os dois primeiros golpes do combo dele e o golpe final
				if (n < 3 && time >= n * JAB) {
					hero.show(enemy.pos, n == 2 ? 4 : n, n == 2 ? FINISH : JAB);
					n++;
				}
				if (hits < 3 && time >= hits * JAB + (hits == 2 ? FINISH * 0.45f : JAB * 0.35f)) {
					PointF c = enemy.sprite.center();
					float side = hero.flipHorizontal ? 1 : -1;
					punch(c.x + side * 3, c.y + (hits == 0 ? -4 : hits == 1 ? 2 : -1), hits == 2);
					hits++;
					hit.call();
				}
				if (time >= 2 * JAB + FINISH) {
					hero.idle();
					over(done);
				}
			}
		});
	}

	/** estrela do soco: miolo branco e riscos amarelos */
	private static void punch(float x, float y, boolean big) {
		int rays = big ? 14 : 8;
		float speed = big ? 70 : 45;
		Fx.dot(x, y, 0, 0, 0xFFFFFF, big ? 9 : 6, 0.14f);
		for (int i = 0; i < rays; i++) {
			float a = i * 6.283f / rays;
			for (int k = 1; k <= 2; k++) Fx.dot(x, y, (float) Math.cos(a) * speed * k / 2, (float) Math.sin(a) * speed * k / 2,
					k == 1 ? 0xFFF3A0 : 0xFFB02E, big ? 3 : 2, 0.2f);
		}
	}

	// ---------- Besteiro

	/** virote e adaga voam menores que o item (James, 24/12) */
	private static final float SMALL = 0.7f;

	/** três virotes lado a lado; "done" vem quando os três chegam */
	static void volley(CharSprite hero, Char enemy, Item bolt, final Callback done) {
		PointF a = hero.center(), b = enemy.sprite.center(), d = PointF.diff(b, a).normalize();
		final int[] left = {3};
		for (int i = -1; i <= 1; i++) {
			//saem quase juntos da besta e chegam espalhados pelo corpo do inimigo
			PointF from = new PointF(a.x - d.y * i * 2, a.y + d.x * i * 2), to = new PointF(b.x - d.y * i * 4, b.y + d.x * i * 4);
			MissileSprite m = (MissileSprite) hero.parent.recycle(MissileSprite.class);
			m.reset(from, to, bolt, new Callback() {
				@Override
				public void call() {
					if (--left[0] == 0) done.call();
				}
			});
			m.scale.set(SMALL);
		}
	}

	// ---------- Alquimista

	/** o frasco vai de um ao outro e quebra em respingos de ácido */
	static void flask(CharSprite hero, CharSprite from, final Char enemy, Item flask, final int color, final Callback hit) {
		MissileSprite m = (MissileSprite) hero.parent.recycle(MissileSprite.class);
		final PointF to = enemy.sprite.center();
		final int cell = enemy.pos;
		m.reset(from.center(), to, flask, new Callback() {
			@Override
			public void call() {
				Sample.INSTANCE.play(Assets.Sounds.SHATTER, 0.8f, 1.1f);
				com.qsr.customspd.effects.Splash.at(cell, color, 14);
				for (int i = 0; i < 12; i++) {
					float a = i * 6.283f / 12;
					Fx.dot(to.x, to.y, (float) Math.cos(a) * 55, (float) Math.sin(a) * 40, i % 2 == 0 ? 0xFFFFFF : color, 2, 0.3f);
				}
				hit.call();
			}
		});
	}

	// ---------- Ladino

	static void dagger(CharSprite hero, Char enemy, Item dagger, Callback hit) {
		MissileSprite m = (MissileSprite) hero.parent.recycle(MissileSprite.class);
		m.reset(hero, enemy.sprite, dagger, hit);
		m.scale.set(SMALL);
	}

	// ---------- Espectral

	private static final float PREPARE = 0.22f, CELL = 0.07f, CUT = 0.45f;

	/** recua, atravessa o inimigo deixando figuras de gelo e corta; "arrive" muda a casa do herói, "hit" é o corte */
	static void dash(final HeroSprite hero, final Char enemy, final ArrayList<Integer> cells, final Callback arrive, final Callback hit, final Callback done) {
		final PointF a = hero.worldToCamera(hero.ch.pos);
		final PointF b = cells.isEmpty() ? a : hero.worldToCamera(cells.get(cells.size() - 1));
		final float run = cells.size() * CELL;
		final boolean through = cells.contains(enemy.pos);
		hero.turnTo(hero.ch.pos, enemy.pos);
		hero.castPose(false);
		final PointF back = PointF.diff(enemy.sprite.center(), hero.center()).normalize().scale(4);
		hero.parent.add(new Play() {
			private float shade = 0;
			private boolean gone = false, there = false, turned = false;

			@Override
			void step() {
				if (time < PREPARE) {
					float p = time / PREPARE;
					hero.x = a.x - back.x * p;
					hero.y = a.y - back.y * p;
					PointF c = hero.center();
					Fx.frostTrail(c.offset(Random.Float(-6, 6), Random.Float(-6, 6)));
					return;
				}
				if (!gone) {
					gone = true;
					hero.castPose(true);
					Sample.INSTANCE.play(Assets.Sounds.MISS, 1, 0.8f);
				}
				float p = run == 0 ? 1 : Math.min(1, (time - PREPARE) / run);
				if (!there) {
					while (shade < p && !cells.isEmpty()) {
						hero.x = a.x + (b.x - a.x) * shade;
						hero.y = a.y + (b.y - a.y) * shade;
						hero.parent.addToBack(new Shade(hero, 0.6f, 0.88f, 1f));
						PointF c = hero.center();
						for (int i = 0; i < 3; i++) Fx.frostTrail(new PointF(c.x + Random.Float(-5, 5), c.y + Random.Float(-2, 7)));
						shade += 0.5f / cells.size();
					}
					hero.x = a.x + (b.x - a.x) * p;
					hero.y = a.y + (b.y - a.y) * p;
				}
				if (p >= 1 && !there) {
					there = true;
					arrive.call();
					if (!through) hero.jab(0.25f);
					Fx.slash(enemy.pos, 0xFFFFFF);
					Fx.slash(enemy.pos, 0x99EEFF);
					Fx.iceShatter(enemy.pos);
					hit.call();
				}
				//passou direto: fica um instante de costas e só então se vira
				if (through && there && !turned && time >= PREPARE + run + CUT / 2) {
					turned = true;
					hero.turnTo(hero.ch.pos, enemy.pos);
				}
				if (time >= PREPARE + run + CUT) {
					hero.idle();
					over(done);
				}
			}
		});
	}

	private static final float HANG = 0.3f, DROP = 0.13f, STUCK = 0.35f, FADE = 0.3f;

	/** a katana gigante aparece no alto, despenca, crava no chão e some; "hit" é a batida */
	static void fall(final CharSprite hero, final Char target, final Callback hit, final Callback done) {
		final Image blade = new Image(Asset.getAssetFilePath(GeneralAsset.JAMES_SPECTRAL_BLADE));
		final PointF c = target.sprite.center();
		//a ponta entra no chão, aos pés do alvo
		final float ground = target.sprite.y + target.sprite.height() - blade.height() + 1;
		blade.x = Math.round(c.x - blade.width() / 2);
		blade.alpha(0);
		hero.parent.addToFront(blade);
		hero.parent.add(new Play() {
			private boolean landed = false, ended = false;

			@Override
			void step() {
				float t = time;
				if (t < HANG) {
					blade.alpha(0.9f * t / HANG);
					blade.y = ground - 34 - 4 * t / HANG;
					return;
				}
				if (t < HANG + DROP) {
					float p = (t - HANG) / DROP;
					blade.alpha(0.95f);
					blade.y = ground - 38 * (1 - p * p);
					Fx.frostTrail(new PointF(blade.center().x, blade.y));
					return;
				}
				blade.y = ground;
				if (!landed) {
					landed = true;
					Camera.main.shake(3, 0.25f);
					Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, 1, 0.7f);
					Sample.INSTANCE.play(Assets.Sounds.SHATTER);
					Fx.iceShatter(target.pos);
					Fx.ring(target.pos, 0x9FDCFF, 1.4f);
					hit.call();
				}
				float left = HANG + DROP + STUCK + FADE - t;
				if (left < FADE && !ended) {
					ended = true;
					done.call();
				}
				if (left <= 0) {
					blade.killAndErase();
					killAndErase();
				} else blade.alpha(0.95f * Math.min(1, left / FADE));
			}
		});
	}

	// ---------- Guerreiro

	private static final float WIND = 0.32f, PUNCH = 0.35f;

	/** fecha o punho juntando força e solta um soco só, com a onda de choque do jogo; não sai da casa */
	static void punch(final HeroSprite hero, final Char enemy, final Callback hit, final Callback done) {
		hero.turnTo(hero.ch.pos, enemy.pos);
		hero.castPose(false);
		hero.parent.add(new Play() {
			private boolean landed = false;
			private float next = 0;

			@Override
			void step() {
				if (time < WIND) {
					if (time < next) return;
					next = time + 0.03f;
					//faíscas correm para o punho
					PointF h = hero.center();
					float side = hero.flipHorizontal ? -1 : 1, fx = h.x + side * 6, fy = h.y + 1;
					float a = Random.Float(6.283f), dx = (float) Math.cos(a) * 9, dy = (float) Math.sin(a) * 9;
					Fx.dot(fx + dx, fy + dy, -dx / 0.18f, -dy / 0.18f, Random.Int(2) == 0 ? 0xFFF3A0 : 0xFFB02E, 2, 0.18f);
					Fx.dot(fx, fy, 0, 0, 0xFFFFFF, 1 + 3 * time / WIND, 0.05f);
					return;
				}
				if (!landed) {
					landed = true;
					hero.jab(0.35f);
					PointF h = hero.center(), e = enemy.sprite.center(), d = PointF.diff(e, h).normalize();
					SpecialFx.punch(e.x - d.x * 3, e.y - d.y * 3, true);
					WandOfBlastWave.BlastWave.blast(enemy.pos);
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG, 1, 0.8f);
					//poeira no chão para o lado em que o inimigo voa
					for (int i = 0; i < 12; i++) {
						float v = Random.Float(30, 110);
						Fx.dot(e.x + Random.Float(-4, 4), e.y + 6 + Random.Float(-1, 2), d.x * v, d.y * v, i % 2 == 0 ? 0xB8A78C : 0x8A7A62, 2, 0.35f);
					}
					hit.call();
					//o turno acaba já no golpe, para o inimigo voar na hora
					done.call();
				}
				if (time >= WIND + PUNCH) {
					if (hero.ch.isAlive() && !hero.isMoving && ((Hero) hero.ch).ready) hero.idle();
					killAndErase();
				}
			}
		});
	}

	// ---------- Invocador

	private static final int[] SOUL = {0x2F8C8A, 0x4CC0B2, 0x92F2DE};

	/** fios de alma entre o herói e cada aliado, enquanto durar o elo */
	static class Chains extends Play {
		private final Hero hero;
		private boolean stopped = false;
		private float next = 0;

		Chains(Hero hero) {
			this.hero = hero;
		}

		void stop() {
			stopped = true;
		}

		@Override
		void step() {
			if (stopped || hero.sprite == null) {
				killAndErase();
				return;
			}
			if (time < next) return;
			next = time + 0.03f;
			for (Char ally : SoulLink.allies(hero)) {
				if (ally.sprite == null || !ally.sprite.visible) continue;
				PointF a = hero.sprite.center(), b = ally.sprite.center();
				float len = PointF.distance(a, b);
				if (len < 1) continue;
				float px = -(b.y - a.y) / len, py = (b.x - a.x) / len;
				//elos que correm do herói para o aliado, balançando
				for (float k = 6 + (time * 14) % 4; k < len - 6; k += 4) {
					float t = k / len, w = 2.5f * (float) Math.sin(k * 0.35f - time * 6) * (float) Math.sin(Math.PI * t);
					float x = a.x + (b.x - a.x) * t + px * w, y = a.y + (b.y - a.y) * t + py * w;
					Fx.dot(x, y, 0, 0, SOUL[0], 3.5f, 0.1f);
					Fx.dot(x, y, 0, 0, SOUL[2], 1.8f, 0.1f);
				}
				if (Random.Int(4) == 0) Fx.dot(b.x + Random.Float(-6, 6), b.y + Random.Float(-4, 8), 0, -14, SOUL[Random.Int(3)], 2, 0.5f);
				if (Random.Int(4) == 0) Fx.dot(a.x + Random.Float(-6, 6), a.y + Random.Float(-4, 8), 0, -14, SOUL[Random.Int(3)], 2, 0.5f);
			}
		}
	}

	static Chains chains(Hero hero) {
		if (hero.sprite == null || hero.sprite.parent == null) return null;
		Chains c = new Chains(hero);
		hero.sprite.parent.add(c);
		return c;
	}

	/** o golpe corre pelo fio do herói até o aliado */
	static void passDamage(Hero hero, Char ally) {
		if (hero.sprite == null || ally.sprite == null || !ally.sprite.visible) return;
		PointF a = hero.sprite.center(), b = ally.sprite.center();
		float life = 0.25f;
		for (int i = 0; i < 8; i++) {
			float t = i * 0.05f;
			Fx.dot(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, (b.x - a.x) * (1 - t) / life, (b.y - a.y) * (1 - t) / life,
					i < 5 ? 0xFF7A6A : 0xFFFFFF, 4 - i * 0.3f, life);
		}
		Fx.ring(hero.pos, SOUL[2], 0.6f);
		Fx.burst(ally.pos, SOUL[1], 10);
	}

	private static final float ARRIVE = 0.4f, BLOW = 0.22f;

	interface Blow { void by(Char ally); }

	/** cada aliado faz o gesto do golpe na sua vez; o golpe vale no meio do gesto */
	static void assault(CharSprite hero, final ArrayList<Char> allies, final Char target, final Blow blow, final Callback done) {
		hero.parent.add(new Play() {
			private int raised = 0, struck = 0;

			@Override
			void step() {
				if (raised < allies.size() && time >= ARRIVE + raised * BLOW) {
					final CharSprite s = allies.get(raised++).sprite;
					if (s != null) s.attack(target.pos, new Callback() {
						@Override
						public void call() {
							s.idle();
						}
					});
				}
				if (struck < allies.size() && time >= ARRIVE + 0.12f + struck * BLOW) {
					Char ally = allies.get(struck++);
					if (target.isAlive()) Fx.slash(target.pos, struck % 2 == 1 ? 0xFFFFFF : SOUL[2]);
					Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
					blow.by(ally);
				}
				if (time >= ARRIVE + allies.size() * BLOW + 0.25f) over(done);
			}
		});
	}

	// ---------- Druida

	/** abelhinhas que saem da Druida, voam até a presa e rodeiam ela */
	static class Bees extends Group {
		private static final String SHEET = "sprites/james_abelhinhas.png";
		private static final int COUNT = 9, W = 5, H = 4;

		private static class Bee extends Image {
			PointF at;
			final float phase = Random.Float(6.283f), turn = Random.Float(3f, 5f) * (Random.Int(2) == 0 ? 1 : -1),
					wide = Random.Float(5, 10), tall = Random.Float(4, 8), late = Random.Float(0.2f), speed = Random.Float(130, 170);

			Bee(PointF from) {
				super(SHEET);
				at = from;
				frame(0, 0, W, H);
				visible = false;
			}
		}

		private final Bee[] bees = new Bee[COUNT];
		private Char prey;
		private float time = 0, gone = -1;

		Bees(PointF from, Char prey) {
			this.prey = prey;
			for (int i = 0; i < COUNT; i++) {
				bees[i] = new Bee(new PointF(from.x + Random.Float(-3, 3), from.y + Random.Float(-3, 3)));
				add(bees[i]);
			}
		}

		void follow(Char prey) {
			if (prey != null) this.prey = prey;
		}

		void leave() {
			if (gone < 0) gone = time;
		}

		@Override
		public synchronized void update() {
			super.update();
			time += Game.elapsed;
			boolean seen = prey != null && prey.sprite != null && (prey.sprite.visible || gone >= 0);
			PointF c = prey == null || prey.sprite == null ? null : prey.sprite.center();
			for (Bee b : bees) {
				b.visible = seen && time > b.late;
				if (!b.visible || c == null) continue;
				float a = b.phase + time * b.turn, out = gone < 0 ? 1 : 1 + (time - gone) * 4;
				PointF to = new PointF(c.x + (float) Math.cos(a) * b.wide * out,
						c.y + (float) Math.sin(a * 1.7f) * b.tall * out - (gone < 0 ? 0 : (time - gone) * 25));
				float d = PointF.distance(b.at, to), step = b.speed * Game.elapsed;
				float dx = to.x - b.at.x;
				if (d <= step) b.at = to;
				else b.at = PointF.inter(b.at, to, step / d);
				if (Math.abs(dx) > 0.3f) b.flipHorizontal = dx < 0;
				b.frame(((int) ((time + b.phase) * 18) % 2) * W, 0, W, H);
				b.x = b.at.x - W / 2f;
				b.y = b.at.y - H / 2f;
				if (gone >= 0) b.alpha(Math.max(0, 1 - (time - gone) * 1.6f));
			}
			if (gone >= 0 && time - gone > 0.65f) {
				killAndErase();
				destroy();
			}
		}
	}

	/** espera as abelhas chegarem perto da presa */
	static void flight(Hero hero, Char prey, final Callback done) {
		final float wait = 0.15f + PointF.distance(hero.sprite.center(), prey.sprite.center()) / 150;
		hero.sprite.parent.add(new Play() {
			@Override
			void step() {
				if (time >= wait) over(done);
			}
		});
	}

	static Bees bees(Hero hero, Char prey) {
		if (hero.sprite == null || hero.sprite.parent == null || prey == null) return null;
		Bees b = new Bees(hero.sprite.center(), prey);
		hero.sprite.parent.addToFront(b);
		return b;
	}
}
