package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Slow;
import com.qsr.customspd.actors.buffs.Weakness;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.Splash;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * Frasco surpresa, o ataque comum do Alquimista. James (28/12): o efeito é sorteado a cada arremesso, e o frasco é
 * um tubo fino pintado com a cor do efeito. Os efeitos são marcas curtas que nenhuma poção do alambique já faz
 * (fogo, gelo e gases são das poções de jogar). Dano a mais só na Instável, com o teto de 30%.
 */
public final class WildFlask {

	private WildFlask() {}

	public static final int CORRODE = 0, SLOW = 1, SMOKE = 2, WEAK = 3, UNSTABLE = 4, COUNT = 5;

	/** o tubo fino, um pouco menor que o desenho anterior (James, 28/12: estava grande) */
	public static final float SCALE = 0.8f;

	private static final GeneralAsset[] IMAGE = {GeneralAsset.JAMES_TUBE_CORROSIVE, GeneralAsset.JAMES_TUBE_SLOW,
			GeneralAsset.JAMES_TUBE_SMOKE, GeneralAsset.JAMES_TUBE_WEAK, GeneralAsset.JAMES_TUBE_UNSTABLE};

	/** a cor do líquido e um tom mais claro, para o rastro e o respingo */
	private static final int[][] COLOR = {{0x9FE03F, 0xD6F5A0}, {0xF0AA2A, 0xFFD98A}, {0xE8E8F2, 0xFFFFFF},
			{0xB06CE8, 0xDCB8FF}, {0xFF4DC8, 0xFFB3E8}};

	private static final Class[] BUFF = {FlaskMarks.Corroded.class, Slow.class, FlaskMarks.Smoke.class,
			Weakness.class, FlaskMarks.Unstable.class};

	/** só entra no sorteio o que funciona no alvo */
	public static int roll(Char target) {
		int effect;
		do effect = Random.Int(COUNT);
		while (target != null && target.isImmune(BUFF[effect]));
		return effect;
	}

	public static Asset image(int effect) {
		return IMAGE[effect];
	}

	public static int color(int effect) {
		return COLOR[effect][0];
	}

	static String name(int effect) {
		switch (effect) {
			case CORRODE: return Tr.t("Corrosive");
			case SLOW: return Tr.t("Sticky");
			case SMOKE: return Tr.t("Smoke");
			case WEAK: return Tr.t("Sickly");
			default: return Tr.t("Unstable");
		}
	}

	public static String about() {
		return Tr.t("Never runs out, but it is limited: brew more with essence. Each throw has a random effect:")
				+ "\n" + Tr.t("_Corrosive:_ the enemy's armor protects half as much.")
				+ "\n" + Tr.t("_Sticky:_ the enemy moves and acts at half speed.")
				+ "\n" + Tr.t("_Smoke:_ the enemy misses more blows.")
				+ "\n" + Tr.t("_Sickly:_ the enemy hits weaker.")
				+ "\n" + Tr.t("_Unstable:_ the next alembic potion that hits it deals 30% more damage.");
	}

	/** o efeito no inimigo que já levou o golpe */
	public static void apply(Hero hero, Char enemy, int effect) {
		if (!enemy.isAlive()) return;
		boolean boss = enemy.properties().contains(Char.Property.BOSS) || enemy.properties().contains(Char.Property.MINIBOSS);
		switch (effect) {
			case CORRODE: Buff.prolong(enemy, FlaskMarks.Corroded.class, boss ? 3f : FlaskMarks.Corroded.DURATION); break;
			case SLOW: Buff.prolong(enemy, Slow.class, boss ? 2f : 5f); break;
			case SMOKE: Buff.prolong(enemy, FlaskMarks.Smoke.class, FlaskMarks.Smoke.DURATION); break;
			case WEAK: Buff.prolong(enemy, Weakness.class, boss ? 3f : 6f); break;
			default: Buff.prolong(enemy, FlaskMarks.Unstable.class, FlaskMarks.Unstable.DURATION);
		}
	}

	/** o vidro quebra: respingo da cor e um desenho do efeito, também quando não acerta ninguém */
	public static void shatter(int cell, int effect) {
		if (!Dungeon.level.heroFOV[cell]) return;
		Splash.at(cell, COLOR[effect][0], 12);
		Fx.ring(cell, COLOR[effect][0], 0.8f);
		Fx.burst(cell, COLOR[effect][1], 10);
		switch (effect) {
			case CORRODE: CellEmitter.get(cell).burst(Speck.factory(Speck.CORROSION), 6); break;
			case SLOW: CellEmitter.get(cell).burst(Speck.factory(Speck.DUST), 6); break;
			case SMOKE: CellEmitter.get(cell).start(Speck.factory(Speck.STEAM), 0.08f, 6); break;
			case WEAK: CellEmitter.get(cell).burst(Speck.factory(Speck.STENCH), 6); break;
			default: Fx.sparks(com.qsr.customspd.tiles.DungeonTilemap.tileCenterToWorld(cell), 14);
				Sample.INSTANCE.play(Assets.Sounds.SHATTER, 0.6f, 1.4f);
		}
	}

	/** pontos da cor do efeito atrás do frasco que voa */
	public static void trail(Hero hero, int cell, int effect) {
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
