package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Dread;
import com.qsr.customspd.actors.buffs.Terror;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.effects.Flare;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * Especiais dos animais da Metamorfa (James 23/12): tocar de novo no botão do animal, já transformada e com a
 * energia cheia, solta o especial dele. Lobo = uivo que machuca e apavora os inimigos à vista.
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
}
