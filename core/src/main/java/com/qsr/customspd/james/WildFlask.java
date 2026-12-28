package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Vertigo;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.Splash;
import com.qsr.customspd.effects.particles.FlameParticle;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Frasco surpresa, o ataque comum do Alquimista (James, 28/12: "totalmente aleatório... fogo, gelo, perturbado,
 * paralisado, em choque"). O efeito é sorteado no arremesso: o frasco já voa com a cor dele, deixa rastro e quebra
 * com um desenho próprio. Os efeitos são curtos; dano a mais só no choque, no máximo 30%.
 */
public final class WildFlask {

	private WildFlask() {}

	public static final int FIRE = 0, ICE = 1, DAZE = 2, PARALYSIS = 3, SHOCK = 4, COUNT = 5;

	/** tamanho do frasco que voa (James, 28/12: estava grande demais) */
	public static final float SCALE = 0.6f;

	private static final float SHOCK_DAMAGE = 0.3f;
	private static final int SHOCK_JUMPS = 2, SHOCK_REACH = 2;

	private static final GeneralAsset[] IMAGE = {GeneralAsset.BREW_INFERNAL, GeneralAsset.BREW_BLIZZARD, GeneralAsset.POTION_MAGENTA,
			GeneralAsset.POTION_IVORY, GeneralAsset.BREW_SHOCKING};
	private static final int[][] COLOR = {{0xFF9A28, 0xFFE070}, {0x8ADCFF, 0xFFFFFF}, {0xD63CC0, 0xFF9CF0}, {0xF2EAD2, 0xC9B88A}, {0xFFE94D, 0xFFFFFF}};
	private static final Class[] BUFF = {Burning.class, Frost.class, Vertigo.class, Paralysis.class, null};

	/** só entra no sorteio o que funciona no alvo; o choque sempre funciona */
	public static int roll(Char target) {
		int effect;
		do effect = Random.Int(COUNT);
		while (target != null && BUFF[effect] != null && target.isImmune(BUFF[effect]));
		return effect;
	}

	static Asset image(int effect) {
		return IMAGE[effect];
	}

	static int color(int effect) {
		return COLOR[effect][0];
	}

	static String about() {
		return Tr.t("Never runs out. Each throw has a random effect:") + "\n" + Tr.t("_Fire:_ sets the enemy on fire.") + "\n" + Tr.t("_Ice:_ freezes the enemy.")
				+ "\n" + Tr.t("_Daze:_ the enemy staggers around aimlessly.") + "\n" + Tr.t("_Paralysis:_ the enemy cannot move.")
				+ "\n" + Tr.t("_Shock:_ lightning leaps to the enemies near it.");
	}

	/** o efeito no inimigo que já levou o golpe */
	static void apply(Hero hero, Char enemy, int effect) {
		boolean boss = enemy.properties().contains(Char.Property.BOSS) || enemy.properties().contains(Char.Property.MINIBOSS);
		if (effect == SHOCK) {
			shock(hero, enemy);
			return;
		}
		if (!enemy.isAlive()) return;
		switch (effect) {
			case FIRE: Buff.affect(enemy, Burning.class).reignite(enemy, 3f); break;
			case ICE:
				if (boss) Buff.prolong(enemy, Chill.class, 3f);
				else Buff.prolong(enemy, Frost.class, 2f);
				break;
			case DAZE: Buff.prolong(enemy, Vertigo.class, boss ? 1f : 2f); break;
			default: Buff.prolong(enemy, Paralysis.class, boss ? 1f : 2f);
		}
	}

	/** o raio cai no alvo e pula para quem está perto */
	private static void shock(Hero hero, Char enemy) {
		ArrayList<Char> hit = new ArrayList<>();
		hit.add(enemy);
		for (Char c : Alchemist.enemiesNear(enemy.pos, SHOCK_REACH)) if (c != enemy && hit.size() <= SHOCK_JUMPS) hit.add(c);
		if (enemy.sprite != null && enemy.sprite.parent != null) {
			PointF at = enemy.sprite.center();
			enemy.sprite.parent.addToFront(new Lightning(new PointF(at.x, at.y - 60), at, null));
			for (int i = 1; i < hit.size(); i++) enemy.sprite.parent.addToFront(new Lightning(enemy.sprite.center(), hit.get(i).sprite.center(), null));
		}
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING, 0.7f, 1.1f);
		for (Char c : hit) {
			if (!c.isAlive()) continue;
			if (c.sprite != null) {
				Fx.sparks(c.sprite.center(), 14);
				c.sprite.showStatus(CharSprite.WARNING, Tr.t("Shock"));
			}
			Alchemist.hurt(hero, c, SHOCK_DAMAGE);
		}
	}

	/** o vidro quebra: respingo da cor e o desenho do efeito, também quando não acerta ninguém */
	static void shatter(int cell, int effect) {
		if (!Dungeon.level.heroFOV[cell]) return;
		Splash.at(cell, COLOR[effect][0], 12);
		Fx.ring(cell, COLOR[effect][0], 0.8f);
		Fx.burst(cell, COLOR[effect][1], 10);
		switch (effect) {
			case FIRE:
				Fx.fireBlast(cell, 1);
				CellEmitter.get(cell).burst(FlameParticle.FACTORY, 8);
				Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.7f);
				break;
			case ICE:
				Fx.iceSpikes(cell, 0);
				Fx.iceShatter(cell);
				break;
			case DAZE: CellEmitter.get(cell).start(Speck.factory(Speck.CONFUSION), 0.05f, 6); break;
			case PARALYSIS: CellEmitter.get(cell).start(Speck.factory(Speck.PARALYSIS), 0.05f, 6); break;
			default:
		}
	}

	/** pontos da cor do efeito atrás do frasco que voa */
	static void trail(Hero hero, int cell, int effect) {
		if (hero.sprite == null || hero.sprite.parent == null) return;
		PointF to = com.qsr.customspd.tiles.DungeonTilemap.raisedTileCenterToWorld(cell);
		hero.sprite.parent.add(new Trail(hero.sprite.center(), to, effect));
	}

	private static class Trail extends Gizmo {
		private static final float SPEED = 240f, STEP = 0.02f; //a mesma velocidade de MissileSprite
		private final PointF from, to;
		private final int effect;
		private final float total;
		private float time = 0, next = 0;

		Trail(PointF from, PointF to, int effect) {
			this.from = from;
			this.to = to;
			this.effect = effect;
			total = PointF.distance(from, to) / SPEED;
		}

		@Override
		public void update() {
			time += Game.elapsed;
			for (; next <= time && next <= total; next += STEP) {
				PointF p = PointF.inter(from, to, total == 0 ? 1 : next / total);
				Fx.dot(p.x + Random.Float(-2, 2), p.y + Random.Float(-2, 2), Random.Float(-6, 6), Random.Float(-6, 6),
						COLOR[effect][Random.Int(2)], Random.Float(2, 3.5f), 0.35f);
			}
			if (time >= total) killAndErase();
		}
	}

	/** no menu e no botão o frasco vai trocando de cor */
	static class Sprite extends ItemSprite {
		private float time = 0;
		private int shown = 0;

		Sprite() {
			super(IMAGE[0], null);
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			int now = (int) (time / 0.6f) % COUNT;
			if (now == shown) return;
			shown = now;
			view(IMAGE[now], null);
		}
	}
}
