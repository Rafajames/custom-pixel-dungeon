package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blizzard;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.ConfusionGas;
import com.qsr.customspd.actors.blobs.CorrosiveGas;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.Freezing;
import com.qsr.customspd.actors.blobs.Inferno;
import com.qsr.customspd.actors.blobs.ParalyticGas;
import com.qsr.customspd.actors.blobs.SmokeScreen;
import com.qsr.customspd.actors.blobs.StenchGas;
import com.qsr.customspd.actors.blobs.StormCloud;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;

/**
 * Varinha do Vento (escolha do James): a nuvem grossa voa até o primeiro inimigo, atravessa e corta só ele
 * (espirra sangue e deixa sangrando; não empurra). O vento carrega gás, fumaça e vapor pelo caminho e aviva as chamas.
 * Especial do cajado (+5): o mesmo corte, mas a nuvem atravessa a área e corta todos nela.
 */
public class WindWand extends Staves.Base {

	{ image = GeneralAsset.JAMES_WAND_WIND; }

	/** cores do vento (claro para escuro) */
	public static final int[] AIR = {0xFFFFFF, 0xE6FFF8, 0xBFEDE0, 0x8FD9C4};
	public static final int MINT = 0x8FE6CF;

	String label() { return "Varinha do Vento"; }
	String text() {
		return "Solta uma nuvem grossa de vento que voa até o primeiro inimigo e o atravessa cortando: "
				+ "espirra sangue e deixa sangrando (quem não tem sangue, como esqueletos e golens, não sangra). "
				+ "Com fogo no alvo o corte queima; na água, apaga o fogo e cega um instante. "
				+ "O vento carrega gás, fumaça e vapor para a frente e aviva as chamas pelo caminho.";
	}

	@Override public int min(int lvl) { return 2 + lvl; }
	@Override public int max(int lvl) { return 6 + 2 * lvl; }

	/** quantas casas o gás anda com a rajada */
	public static int carry(int lvl) {
		return 2 + lvl / 3;
	}

	@Override
	public void onZap(Ballistica bolt) {
		int lvl = buffedLvl();
		int target = bolt.collisionPos;
		Hero user = Dungeon.hero;

		//o ar do caminho (corredor de 3 casas) anda junto com a rajada
		LinkedHashSet<Integer> lane = new LinkedHashSet<>();
		for (int i = 1; i <= bolt.dist && i < bolt.path.size(); i++) {
			int c = bolt.path.get(i);
			for (int n : PathFinder.NEIGHBOURS9) {
				int k = c + n;
				if (k >= 0 && k < Dungeon.level.length() && k != user.pos && !Dungeon.level.solid[k]) lane.add(k);
			}
		}
		boolean burning = kind(target) == 1, wet = kind(target) == 2;
		fan(bolt, carry(lvl));
		blow(lane, step(user.pos, target), carry(lvl));
		GasBlast.check(); //chama levada até o gás: a nuvem explode

		Char ch = Actor.findChar(target);
		if (ch != null && ch != user) {
			wandProc(ch, chargesPerCast());
			int dmg = damageRoll();
			ch.damage(dmg, this);
			if (ch.sprite != null) ch.sprite.bloodBurstA(user.sprite.center(), dmg);
			if (ch.isAlive()) cut(ch, dmg, 1, burning, wet);
		} else {
			Dungeon.level.pressCell(target);
		}
		Dungeon.observe();
		GameScene.updateFog();
	}

	void hit(Char ch) {
		ch.damage(damageRoll(), this);
	}

	/** o que o corte deixa: sangramento, e fogo ou água conforme o lugar */
	static void cut(Char ch, int dmg, int cost, boolean burning, boolean wet) {
		if (!Char.hasProp(ch, Char.Property.INORGANIC) && !Char.hasProp(ch, Char.Property.UNDEAD))
			Buff.affect(ch, com.qsr.customspd.actors.buffs.Bleeding.class).set(Math.max(1, dmg / 3f + cost));
		Burning b = ch.buff(Burning.class);
		if (b != null) b.reignite(ch); //o vento aviva a chama
		if (burning) Elements.ignite(ch, false); //vento com fogo: corte em chamas
		if (wet) {
			//vento com água: borrifo que apaga o fogo e cega um instante
			Buff.detach(ch, Burning.class);
			Buff.prolong(ch, Blindness.class, 2f);
		}
	}

	/** 0 = vento, 1 = fogo na casa, 2 = água na casa */
	static int kind(int cell) {
		Blob fire = Dungeon.level.blobs.get(Fire.class);
		if (fire != null && fire.volume > 0 && fire.cur[cell] > 0) return 1;
		return Elements.water(cell) ? 2 : 0;
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		//golpe com o cajado: às vezes uma lufada afasta o inimigo uma casa
		if (Random.Float() < 0.25f * Wand.procChanceMultiplier(attacker) && defender.isAlive()) {
			int w = Dungeon.level.width();
			int dx = Integer.signum(defender.pos % w - attacker.pos % w), dy = Integer.signum(defender.pos / w - attacker.pos / w);
			Ballistica way = new Ballistica(defender.pos, defender.pos + dx + dy * w, Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(defender, way, 1, false, false, this);
			puff(defender.sprite.center(), 8);
		}
	}

	@Override
	public void fx(final Ballistica bolt, final Callback callback) {
		//a nuvem grossa voa até o alvo; ao chegar, atravessa e corta (o mesmo visual do especial, num inimigo só)
		Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.8f);
		final Hero hero = (Hero) curUser;
		final int target = bolt.collisionPos;
		bolt(hero.sprite.parent, hero, target, 1, new Callback() {
			@Override
			public void call() {
				Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, 1f, 1.2f);
				ArrayList<Char> one = new ArrayList<>();
				Char ch = Actor.findChar(target);
				if (ch != null && ch != hero) one.add(ch);
				cuts(hero, target, one, 1, kind(target), 1);
				callback.call();
			}
		});
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(AIR[Random.Int(AIR.length)]);
		particle.am = 0.6f;
		particle.setLifespan(0.8f);
		particle.speed.polar(Random.Float(PointF.PI2), 6f);
		particle.setSize(0.5f, 1.5f);
		particle.radiateXY(2.5f);
	}

	// ------------------------------------------------------------------ elementos

	/** direção (uma das 8) de `from` para `to` */
	public static int step(int from, int to) {
		int w = Dungeon.level.width();
		int dx = to % w - from % w, dy = to / w - from / w;
		int max = Math.max(Math.abs(dx), Math.abs(dy));
		if (max == 0) return 0;
		return Math.round(dx / (float) max) + w * Math.round(dy / (float) max);
	}

	/** gás, fumaça, vapor e nuvens que o vento leva */
	public static boolean airborne(Blob b) {
		return b instanceof ToxicGas || b instanceof ParalyticGas || b instanceof ConfusionGas
				|| b instanceof StenchGas || b instanceof CorrosiveGas || b instanceof SmokeScreen
				|| b instanceof Freezing || b instanceof Blizzard || b instanceof Inferno
				|| b instanceof StormCloud || b instanceof Elements.SteamBase;
	}

	/** leva o ar das casas `cells` até `dist` casas na direção `step`, parando antes da parede */
	public static int blow(Collection<Integer> cells, int step, int dist) {
		if (step == 0 || dist <= 0) return 0;
		int moved = 0;
		for (Blob b : Dungeon.level.blobs.values().toArray(new Blob[0])) {
			if (!airborne(b) || b.volume <= 0 || b.cur == null) continue;
			ArrayList<int[]> go = new ArrayList<>();
			for (int c : cells) {
				int amount = b.cur[c];
				if (amount <= 0) continue;
				go.add(new int[]{c, amount});
			}
			for (int[] g : go) b.clear(g[0]);
			for (int[] g : go) {
				int to = g[0];
				for (int i = 0; i < dist; i++) {
					int next = to + step;
					if (next < 0 || next >= Dungeon.level.length() || Dungeon.level.solid[next]) break;
					to = next;
				}
				b.seed(Dungeon.level, to, g[1]);
				moved++;
			}
		}
		return moved;
	}

	/** as chamas do caminho são sopradas para a frente (no que pega fogo, o fogo se espalha) */
	public static int fan(Ballistica bolt, int dist) {
		Blob fire = Dungeon.level.blobs.get(Fire.class);
		if (fire == null || fire.volume <= 0) return 0;
		int lit = 0;
		int end = Math.min(bolt.dist, bolt.path.size() - 1);
		for (int i = end; i >= 1; i--) {
			if (fire.cur[bolt.path.get(i)] <= 0) continue;
			for (int k = 1; k <= dist && i + k < bolt.path.size(); k++) {
				int c = bolt.path.get(i + k);
				if (Dungeon.level.solid[c] && !Dungeon.level.flamable[c]) break;
				if (Elements.water(c)) break;
				GameScene.add(Blob.seed(c, Dungeon.level.flamable[c] ? 4 : 2, Fire.class));
				lit++;
			}
		}
		return lit;
	}

	// ------------------------------------------------------------------ especial do cajado: tornado

	/** chamado pelo especial do cajado; `targets` já são os inimigos da área */
	public static void tornado(Wand wand, Hero hero, int center, ArrayList<Integer> cells,
							   ArrayList<Char> targets, Char primary, int cost, int lvl, float strong) {
		int step = step(hero.pos, center);

		Blob fire = Dungeon.level.blobs.get(Fire.class);
		boolean burning = false, wet = false, gas = false;
		for (int c : cells) {
			if (fire != null && fire.volume > 0 && fire.cur[c] > 0) burning = true;
			if (Elements.water(c)) wet = true;
			for (Blob b : Dungeon.level.blobs.values()) if (airborne(b) && b.cur != null && b.volume > 0 && b.cur[c] > 0) gas = true;
		}
		final int kind = burning ? 1 : wet ? 2 : 0;

		Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.6f);
		Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, 1f, 1.2f);

		//o vento leva o ar junto (gás vira arma; fumaça e vapor saem do caminho)
		if (gas) blow(cells, step, 2 + cost);

		//o vento corta: dano, sangramento e espirro de sangue (ninguém é empurrado)
		PointF from = hero.sprite.center();
		for (Char ch : targets) {
			int dmg = StaffSpecial.hitFor(wand, ch, ch == primary, strong, cost);
			if (ch.sprite != null) ch.sprite.bloodBurstA(from, dmg);
			if (ch.isAlive()) cut(ch, dmg, cost, burning, wet);
		}
		if (burning) GasBlast.check();
		cuts(hero, center, targets, StaffSpecial.radius(lvl), kind, cost);
		Dungeon.observe();
		GameScene.updateFog();
	}

	private static final int[][] CUT = {
			{0xFFFFFF, 0xE6FFF8, 0xBFEDE0, 0x8FD9C4},     //vento
			{0xFFF3A0, 0xFFB02E, 0xFFFFFF, 0xE8501A},     //fogo
			{0xFFFFFF, 0xCCEEFF, 0x88CCFF, 0x5AA9E6}};    //água

	/** risco de corte: o traço corre de uma ponta à outra e some devagar, da cauda para a ponta */
	public static void slashLine(final float x0, final float y0, float x1, float y1, final int[] cols) {
		final float dx = x1 - x0, dy = y1 - y0, len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		final Group parent = Dungeon.hero.sprite.parent;
		parent.add(new Tweener(parent, 0.18f) {
			float last = 0;
			@Override
			protected void updateValues(float p) {
				for (float d = last * len; d <= p * len; d += 1f) {
					float k = d / len, thick = (float) Math.sin(k * 3.1416f);
					Fx.dot(x0 + dx * k, y0 + dy * k, 0, 0, thick > 0.6f ? cols[0] : cols[1], 1f + 1.2f * thick, 0.35f + 0.3f * k);
				}
				last = p;
			}
			@Override
			protected void onComplete() {
				super.onComplete();
				killAndErase();
			}
		});
	}

	/** a nuvem atravessa a área e segue em frente; cada inimigo leva um corte longo no sentido do vento */
	private static void cuts(final Hero hero, int center, final ArrayList<Char> targets,
							 final int radius, int kind, final int cost) {
		final int[] cols = CUT[kind];
		final PointF c = DungeonTilemap.tileCenterToWorld(center);
		final Group parent = hero.sprite.parent;
		final PointF from = hero.sprite.center();
		float dx0 = c.x - from.x, dy0 = c.y - from.y, l0 = Math.max(1f, (float) Math.sqrt(dx0 * dx0 + dy0 * dy0));
		final float ux = dx0 / l0, uy = dy0 / l0;
		for (Char ch : targets) {
			if (ch.sprite == null) continue;
			PointF q = ch.sprite.center();
			slashLine(q.x - ux * 12 - uy * 3, q.y - uy * 12 + ux * 3, q.x + ux * 12 + uy * 3, q.y + uy * 12 - ux * 3, cols);
		}
		final float len = (radius + 2) * DungeonTilemap.SIZE;
		parent.add(new Tweener(parent, len / 70f) {
			float last = 0;
			@Override
			protected void updateValues(float p) {
				for (float d = last * len; d <= p * len; d += 3f) {
					float k = d / len, s = Random.Float(-2, 2) * (1 + cost * 0.3f) * (1 + k);
					Puff.at(c.x + ux * d - uy * s, c.y + uy * d + ux * s, ux * 20, uy * 20,
							cols[1 + Random.Int(2)], 0.5f * (1 - k), 0.7f, 1.6f + k, 0.4f);
				}
				last = p;
			}
			@Override
			protected void onComplete() {
				super.onComplete();
				killAndErase();
			}
		});
	}

	// ------------------------------------------------------------------ visual

	/**
	 * Nuvenzinha de ar: a mesma textura macia dos gases do Shattered (steam), clareada,
	 * girando devagar, crescendo e sumindo.
	 */
	public static class Puff extends com.watabou.noosa.Image {
		private float life, left, peak, s0, s1, grow = 0.3f;
		private boolean hold;

		public Puff() {
			super(com.qsr.customspd.assets.Asset.getAssetFilePath(GeneralAsset.STEAM));
			origin.set(width / 2f, height / 2f);
		}

		public static Puff at(float x, float y, float vx, float vy, int color, float peak, float s0, float s1, float life) {
			Puff p = new Puff();
			p.x = x - p.origin.x;
			p.y = y - p.origin.y;
			p.speed.set(vx, vy);
			p.hardlight(color);
			p.peak = peak;
			p.s0 = s0;
			p.s1 = s1;
			p.life = p.left = life;
			p.angle = Random.Float(360);
			p.angularSpeed = Random.Float(-240, 240);
			p.scale.set(s0);
			p.am = 0;
			GameScene.effect(p);
			return p;
		}

		@Override
		public void update() {
			super.update();
			left -= com.watabou.noosa.Game.elapsed;
			if (left <= 0) {
				killAndErase();
				return;
			}
			float p = 1 - left / life;
			if (hold) {
				//entra rápido, fica e só some no fim (para a nuvem ficar esticada como um feixe)
				float t = life - left;
				am = peak * Math.min(1f, t / 0.12f) * Math.min(1f, left / 0.45f);
				scale.set(s0 + (s1 - s0) * Math.min(1f, t / grow));
			} else {
				am = peak * (float) Math.sqrt(p < 0.25f ? p * 4 : (1 - p) / 0.75f);
				scale.set(s0 + (s1 - s0) * p);
			}
		}
	}

	/**
	 * rajada (escolha do James): só a nuvem. Sai da ponta da varinha e vai se esticando casa por casa,
	 * devagar, até o alvo; fica estendida como um feixe e depois se desfaz toda junto.
	 */
	public static void gust(Group parent, PointF center, final PointF to, final int power, final boolean swirlEnd, final Callback done) {
		float dx0 = to.x - center.x, dy0 = to.y - center.y;
		float l0 = Math.max(1f, (float) Math.sqrt(dx0 * dx0 + dy0 * dy0));
		//ponta da varinha: um pouco à frente do herói, na altura da mão
		final PointF from = new PointF(center.x + dx0 / l0 * 6, center.y + dy0 / l0 * 6 - 2);
		final float dx = to.x - from.x, dy = to.y - from.y;
		final float len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		final float ux = dx / len, uy = dy / len, px = -uy, py = ux;
		final float time = Math.max(0.3f, len / 90f);
		final float size = 1f + 0.12f * power;
		parent.add(new Tweener(parent, time) {
			float last = 0, clock = 0;

			@Override
			protected void updateValues(float p) {
				clock = p * time;
				float d0 = last * len, d1 = p * len;
				last = p;
				for (float d = (float) Math.ceil(d0 / 3f) * 3f; d <= d1; d += 3f) {
					float s = Random.Float(-1.5f, 1.5f) * size;
					//vive até a nuvem chegar no alvo e mais um pouco: fica esticada inteira
					float life = (time - clock) + 0.5f + Random.Float(0.15f);
					Puff c = Puff.at(from.x + ux * d + px * s, from.y + uy * d + py * s,
							ux * 6 + px * s * 2, uy * 6 + py * s * 2,
							AIR[Random.Int(3)], 0.5f, 0.5f * size, 1.4f * size, life);
					c.hold = true;
					c.angularSpeed = Random.Float(-90, 90);
				}
			}

			@Override
			protected void onComplete() {
				super.onComplete();
				if (swirlEnd) swirl(to, 6 + 2 * power, 6 + power);
				if (done != null) done.call();
				killAndErase();
			}
		});
	}

	/** lufada pequena: fumacinhas que se abrem em volta de um ponto */
	public static void puff(PointF c, int amount) {
		amount = Math.max(3, amount / 2);
		for (int i = 0; i < amount; i++) {
			float a = i * 6.283f / amount + Random.Float(0.4f), s = Random.Float(15, 30);
			Puff.at(c.x, c.y, (float) Math.cos(a) * s, (float) Math.sin(a) * s, AIR[Random.Int(3)], 0.5f, 0.5f, 1.3f, 0.5f);
		}
	}

	/** impacto: a nuvem gira em volta do alvo e se abre, devagar */
	public static void swirl(PointF c, float r, int amount) {
		float start = Random.Float(6.283f);
		for (int i = 0; i < amount; i++) {
			float a = start + i * 6.283f / amount;
			float x = (float) Math.cos(a), y = (float) Math.sin(a);
			Puff.at(c.x + x * r * 0.5f, c.y + y * r * 0.35f, -y * 30 + x * 12, (x * 30 + y * 12) * 0.7f,
					AIR[Random.Int(3)], 0.55f, 0.6f, 1.6f, 0.7f);
		}
	}

	/** projétil do especial (escolha do James): a mesma nuvem da rajada, mais grossa */
	public static void bolt(Group parent, Char from, int cell, final int cost, final Callback done) {
		gust(parent, from.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(cell), cost + 3, true, done);
	}
}
