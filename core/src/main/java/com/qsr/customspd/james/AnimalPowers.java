package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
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
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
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
					hero.sprite.parent.addToBack(new Ripple(hero.sprite.center(), 0));
					hero.sprite.parent.addToBack(new Ripple(hero.sprite.center(), 0.12f));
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
		private float time;

		Ripple(PointF c, float delay) {
			super(Asset.getAssetFilePath(GeneralAsset.RIPPLE));
			origin.set(width / 2, height / 2);
			x = c.x - width / 2;
			y = c.y + 4 - height / 2;
			time = -delay;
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
			scale.set(p * (2 * SLAM_REACH + 1) * 16 / width);
		}
	}
}
