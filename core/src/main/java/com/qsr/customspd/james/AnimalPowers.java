package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Dread;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Terror;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Flare;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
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

/**
 * Especiais dos animais da Metamorfa (James 23/12): tocar de novo no botão do animal, já transformada e com a
 * energia cheia, solta o especial dele. Lobo = uivo que machuca e apavora os inimigos à vista.
 * Urso = pancada no chão que machuca, empurra e atordoa todos em volta.
 * Pássaro = mergulho em linha reta que acerta todos no caminho.
 */
public class AnimalPowers {

	private static final float RISE = 0.15f, END = 1.15f;

	/**
	 * o uivo é o Pergaminho do Pavor do jogo, mais forte (James 23/12): o mesmo clarão vermelho, em cima do lobo, e
	 * todos os inimigos à vista levam dano e fogem com pavor (quem é imune ao pavor fica com o terror comum).
	 */
	public static void howl(final Object source, final Hero hero, final Callback after) {
		if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).castPose(false);
		hero.sprite.parent.add(new Gizmo() {
			private float time = 0;
			private boolean done = false;

			@Override
			public void update() {
				time += Game.elapsed;
				if (!done && time >= RISE) {
					done = true;
					new Flare(5, 32).color(0xFF0000, true).show(hero.sprite, 2f);
					Sample.INSTANCE.play(Assets.Sounds.CHALLENGE, 1f, 1.3f);
					Camera.main.shake(1f, 0.6f);
					scare(source, hero);
				}
				if (time >= END) {
					killAndErase();
					hero.sprite.idle();
					after.call();
				}
			}
		});
	}

	/** metade do dano dos espinhos de lava: pega a tela toda e ainda espanta */
	static int howlLo(Hero hero) { return ElementalPowers.areaLo(hero) * 2 / 3; }
	static int howlHi(Hero hero) { return ElementalPowers.areaHi(hero) * 2 / 3; }

	private static void scare(Object source, Hero hero) {
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[mob.pos]) continue;
			//primeiro o dano: a dor encurta o pavor
			mob.damage(Random.NormalIntRange(howlLo(hero), howlHi(hero)), source);
			if (!mob.isAlive()) continue;
			if (!mob.isImmune(Dread.class)) Buff.affect(mob, Dread.class).object = hero.id();
			else {
				Terror fear = Buff.affect(mob, Terror.class, Terror.DURATION);
				if (fear != null) fear.object = hero.id();
			}
		}
	}

	// ---------- urso ----------

	/** alcance da pancada, quantas casas ela empurra e por quantos turnos atordoa */
	public static final int SLAM_REACH = 2, SLAM_PUSH = 2;
	public static final float SLAM_TURNS = 3f;
	private static final float LIFT = 0.35f, SLAM_END = 1.35f;

	/** o urso ergue os dois braços, bate os dois no chão e o tremor empurra e atordoa todos os inimigos em volta */
	public static void slam(final Object source, final Hero hero, final Callback after) {
		final HeroSprite bear = hero.sprite instanceof HeroSprite ? (HeroSprite) hero.sprite : null;
		if (bear != null) bear.castPose(false);
		hero.sprite.parent.add(new Gizmo() {
			private float time = 0;
			private int ring = 0;

			@Override
			public void update() {
				time += Game.elapsed;
				if (ring == 0 && time >= LIFT) {
					ring = 1;
					if (bear != null) bear.castPose(true);
					Sample.INSTANCE.play(Assets.Sounds.BLAST, 1f, 0.8f);
					Sample.INSTANCE.play(Assets.Sounds.ROCKS);
					//o tremor do DM-300 (chefe do jogo original), que o James pediu em 23/12
					Camera.main.shake(5f, 1f);
					hero.sprite.parent.addToBack(new Ripple(hero.sprite.center(), 0, SLAM_REACH));
					hero.sprite.parent.addToBack(new Ripple(hero.sprite.center(), 0.12f, SLAM_REACH));
					stones(hero.pos, 1);
					strike(source, hero);
					//o turno passa já na batida, para os inimigos serem jogados junto com a onda
					after.call();
				}
				//as pedras saltam casa por casa, acompanhando a onda
				if (ring > 0 && ring < SLAM_REACH && time >= LIFT + ring * 0.1f) stones(hero.pos, ++ring);
				//o turno já passou, mas ele segue com os braços no chão enquanto treme (se o jogador não agir)
				if (ring > 0 && bear != null && hero.ready && !bear.casting()) bear.castPose(true);
				if (time >= SLAM_END) {
					killAndErase();
					if (bear != null && bear.casting()) bear.idle();
				}
			}
		});
	}

	/**
	 * o tremor do urso em escala maior, para o Guardião do Bosque (James 28/12): a mesma onda, o mesmo tremor e as pedras
	 * saltando casa por casa, só nas casas do golpe. aim < 0 = em volta; senão, em cone na direção dessa casa.
	 * `hit` vem na batida, `delay` segundos depois.
	 */
	static void quake(final Group parent, final int from, final int aim, final ArrayList<Integer> cells, final float delay, final Callback hit) {
		int far = 1;
		for (int c : cells) far = Math.max(far, Dungeon.level.distance(from, c));
		final int reach = far;
		parent.add(new Gizmo() {
			private float time = 0;
			private int ring = 0;

			@Override
			public void update() {
				time += Game.elapsed;
				if (ring == 0 && time >= delay) {
					Sample.INSTANCE.play(Assets.Sounds.BLAST, 1f, 0.6f);
					Sample.INSTANCE.play(Assets.Sounds.ROCKS);
					Camera.main.shake(6f, 1.1f);
					PointF c = DungeonTilemap.tileCenterToWorld(from);
					if (aim < 0) for (int i = 0; i < 3; i++) parent.addToBack(new Ripple(c, i * 0.12f, reach + 0.5f));
					else {
						//em cone: uma onda por casa, cada vez mais larga
						PointF t = DungeonTilemap.tileCenterToWorld(aim);
						double a = Math.atan2(t.y - c.y, t.x - c.x);
						for (int i = 1; i <= reach; i++) parent.addToBack(new Ripple(new PointF(c.x + (float) Math.cos(a) * i * 14, c.y + (float) Math.sin(a) * i * 14), (i - 1) * PACE, 0.6f + i * 0.35f));
					}
					hit.call();
				}
				while (ring < reach && time >= delay + ring * PACE) {
					ring++;
					for (int c : cells) if (Dungeon.level.distance(from, c) == ring && Dungeon.level.heroFOV[c]) {
						int w = Dungeon.level.width();
						if (ring > 1 && (c % w + c / w) % 2 != 0) CellEmitter.bottom(c).burst(com.qsr.customspd.effects.particles.EarthParticle.FACTORY, 3);
						else CellEmitter.get(c).start(Speck.factory(Speck.ROCK), 0.09f, 5);
					}
				}
				if (ring >= reach) killAndErase();
			}
		});
	}

	private static final float PACE = 0.09f;

	private static void stones(int center, int ring) {
		int w = Dungeon.level.width();
		for (int dy = -ring; dy <= ring; dy++) for (int dx = -ring; dx <= ring; dx++) {
			//na volta de fora, casa sim, casa não: pedra demais escondia os inimigos
			if (Math.max(Math.abs(dx), Math.abs(dy)) != ring || ring > 1 && (dx + dy) % 2 != 0) continue;
			int x = center % w + dx, y = center / w + dy, c = x + y * w;
			if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height() || Dungeon.level.solid[c] || !Dungeon.level.heroFOV[c]) continue;
			CellEmitter.get(c).start(Speck.factory(Speck.ROCK), 0.12f, 3);
		}
	}

	private static void strike(Object source, Hero hero) {
		ArrayList<Mob> near = new ArrayList<>();
		for (Mob mob : Dungeon.level.mobs)
			if (mob.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[mob.pos] && Dungeon.level.distance(hero.pos, mob.pos) <= SLAM_REACH) near.add(mob);
		int w = Dungeon.level.width();
		for (Mob mob : near) {
			mob.damage(Random.NormalIntRange(ElementalPowers.areaLo(hero), ElementalPowers.areaHi(hero)), source);
			if (!mob.isAlive()) continue;
			Buff.prolong(mob, Paralysis.class, SLAM_TURNS);
			int step = Integer.signum(mob.pos % w - hero.pos % w) + w * Integer.signum(mob.pos / w - hero.pos / w);
			Ballistica path = new Ballistica(mob.pos, mob.pos + step, Ballistica.MAGIC_BOLT);
			if (path.path.size() > 1) WandOfBlastWave.throwChar(mob, path, SLAM_PUSH, false, false, hero);
		}
	}

	/** a onda da Varinha de Onda de Choque, aberta até onde a pancada alcança */
	private static class Ripple extends Image {
		private static final float LIFE = 0.45f;
		private final float reach;
		private float time;

		Ripple(PointF c, float delay, float reach) {
			super(Asset.getAssetFilePath(GeneralAsset.RIPPLE));
			origin.set(width / 2, height / 2);
			x = c.x - width / 2;
			y = c.y + 4 - height / 2;
			time = -delay;
			this.reach = reach;
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			if (time < 0) return;
			if (time >= LIFE) {
				killAndErase();
				return;
			}
			visible = true;
			float p = time / LIFE;
			alpha(1 - p * p);
			scale.set(p * (2 * reach + 1) * 16 / width);
		}
	}

	// ---------- pássaro ----------

	/** até onde o mergulho vai */
	public static final int DIVE_REACH = 8;
	private static final float AIM = 0.35f, PER_CELL = 0.075f, SETTLE = 0.2f;

	/** casas do mergulho: até o alvo ou, se tiver alguém nele, até a primeira casa livre depois (ou a última antes) */
	static ArrayList<Integer> divePath(Hero hero, int cell) {
		Ballistica line = new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);
		ArrayList<Integer> open = new ArrayList<>();
		for (int c : line.subPath(1, line.dist)) {
			if (Dungeon.level.solid[c] && !Dungeon.level.passable[c]) break;
			open.add(c);
		}
		int want = open.indexOf(cell), end = want < 0 ? open.size() - 1 : want;
		int land = end;
		while (land < open.size() && Actor.findChar(open.get(land)) != null) land++;
		if (land >= open.size()) for (land = end; land >= 0 && Actor.findChar(open.get(land)) != null; ) land--;
		return new ArrayList<>(open.subList(0, land + 1));
	}

	/** vitrine: o mergulho inteiro, com o caminho escolhido pela regra de verdade */
	public static void showDive(Hero hero, int cell, Callback after) {
		dive(hero, hero, divePath(hero, cell), after);
	}

	/** o pássaro sobe, fecha as asas e cruza a linha de uma vez, acertando todos os inimigos no caminho; pousa no fim */
	public static void dive(final Object source, final Hero hero, final ArrayList<Integer> path, final Callback after) {
		final HeroSprite bird = (HeroSprite) hero.sprite;
		final int from = hero.pos, to = path.get(path.size() - 1);
		final PointF a = bird.worldToCamera(from), b = bird.worldToCamera(to);
		final float dir = Math.signum(b.x - a.x), fly = path.size() * PER_CELL;
		bird.turnTo(from, to);
		bird.castPose(false);
		bird.parent.add(new Gizmo() {
			private float time = 0, gone = 0, last = -1;
			private int passed = 0;
			private boolean landed = false;

			@Override
			public void update() {
				//pôr o rastro atrás empurra a lista do grupo e este objeto seria chamado de novo no mesmo quadro
				if (last == Game.timeTotal) return;
				last = Game.timeTotal;
				time += Game.elapsed;
				if (time < AIM) {
					//toma impulso: sobe e recua um pouco
					float p = time / AIM;
					bird.x = a.x - dir * 4 * p;
					bird.y = a.y - 8 * p;
					return;
				}
				float p = Math.min(1f, (time - AIM) / fly);
				if (passed == 0) {
					bird.castPose(true);
					Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.7f);
				}
				if (!landed) {
					float x0 = a.x - dir * 4;
					bird.x = x0 + (b.x - x0) * p;
					//desce logo no começo e cruza a linha rente ao chão, na altura dos inimigos
					float low = Math.min(1f, p * path.size() / 1.5f);
					bird.y = a.y - 8 + 8 * low + (b.y - a.y) * p + 4 * (float) Math.sin(Math.PI * p);
					//a cada meia casa fica uma figura do pássaro para trás, e riscos de vento correm junto
					float way = p * path.size();
					while (way >= gone + 0.55f) {
						gone += 0.55f;
						bird.parent.addToBack(new Shade(bird));
						float back = dir == 0 ? 0 : -dir * 10;
						for (int i = 0; i < 2; i++) bird.parent.add(new MetaForm.Streak(bird.center().x + back + Random.Float(-4, 4),
								bird.center().y + Random.Float(-7, 7), dir == 0 ? 1 : dir, dir == 0 ? 2 : 7 + Random.Int(6)));
					}
				}
				while (passed < path.size() && p * path.size() >= passed + 0.5f) {
					Char ch = Actor.findChar(path.get(passed++));
					if (ch == null || ch.alignment != Char.Alignment.ENEMY) continue;
					MetaForm.Fx.wind(hero, ch);
					Camera.main.shake(2f, 0.15f);
					ch.damage(Random.NormalIntRange(diveLo(hero), diveHi(hero)), source);
				}
				if (!landed && p >= 1) {
					landed = true;
					hero.move(to);
					bird.place(to);
					Dungeon.level.occupyCell(hero);
					Dungeon.observe();
					GameScene.updateFog();
				}
				if (time >= AIM + fly + SETTLE) {
					killAndErase();
					bird.idle();
					after.call();
				}
			}
		});
	}

	/** o mesmo dano dos espinhos de lava: só pega quem está na linha e não para ninguém */
	static int diveLo(Hero hero) { return ElementalPowers.areaLo(hero) * 4 / 3; }
	static int diveHi(Hero hero) { return ElementalPowers.areaHi(hero) * 4 / 3; }

	/** rastro do mergulho: a própria figura do pássaro, no verde-claro do vento dele, sumindo */
	private static class Shade extends Image {
		private static final float LIFE = 0.45f;
		private float left = LIFE;

		Shade(HeroSprite bird) {
			copy(bird);
			flipHorizontal = bird.flipHorizontal;
			frame(bird.frame());
			x = bird.x;
			y = bird.y;
			tint(0.85f, 1f, 0.87f, 0.45f);
		}

		@Override
		public void update() {
			super.update();
			left -= Game.elapsed;
			if (left <= 0) killAndErase();
			else alpha(0.75f * left / LIFE);
		}
	}
}
