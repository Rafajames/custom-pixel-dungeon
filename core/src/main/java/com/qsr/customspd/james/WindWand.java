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
import com.qsr.customspd.actors.buffs.Vertigo;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;

/**
 * Varinha do Vento: uma rajada em linha reta que empurra o primeiro alvo para longe
 * e carrega o que estiver no ar pelo caminho (gás, fumaça, vapor e as chamas).
 * Especial do cajado (+5): um tornado no alvo que gira, deixa tonto e arremessa todos na direção do disparo.
 */
public class WindWand extends Staves.Base {

	{ image = GeneralAsset.JAMES_WAND_WIND; }

	/** cores do vento (claro para escuro) */
	public static final int[] AIR = {0xFFFFFF, 0xE6FFF8, 0xBFEDE0, 0x8FD9C4};
	public static final int MINT = 0x8FE6CF;
	private static final int DUST = 0xB8AE98;

	String label() { return "Varinha do Vento"; }
	String text() {
		return "Solta uma rajada de vento em linha reta: fere pouco, mas empurra o primeiro inimigo para longe "
				+ "(mais longe se ele voa ou está na água ou no gelo; contra a parede, ele se machuca e fica atordoado). "
				+ "A rajada carrega gás, fumaça e vapor para a frente e aviva as chamas pelo caminho.";
	}

	@Override public int min(int lvl) { return 2 + lvl; }
	@Override public int max(int lvl) { return 6 + 2 * lvl; }

	@Override
	public String statsDesc() {
		int lvl = levelKnown ? buffedLvl() : 0;
		return super.statsDesc() + " Empurra " + push(lvl) + " casas.";
	}

	/** quantas casas a rajada empurra */
	public static int push(int lvl) {
		return 2 + lvl / 2;
	}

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
		int step = step(user.pos, target);
		fan(bolt, carry(lvl));
		blow(lane, step, carry(lvl));
		GasBlast.check(); //chama levada até o gás: a nuvem explode

		Char ch = Actor.findChar(target);
		if (ch != null && ch != user) {
			wandProc(ch, chargesPerCast());
			hit(ch);
			if (ch.isAlive()) {
				Burning b = ch.buff(Burning.class);
				if (b != null) b.reignite(ch); //o vento aviva a chama
				if (bolt.path.size() > bolt.dist + 1) {
					Ballistica way = new Ballistica(ch.pos, bolt.path.get(bolt.dist + 1), Ballistica.MAGIC_BOLT);
					WandOfBlastWave.throwChar(ch, way, push(lvl) + bonus(ch), false, true, this);
				}
			}
		} else {
			Dungeon.level.pressCell(target);
		}
		Dungeon.observe();
		GameScene.updateFog();
	}

	void hit(Char ch) {
		ch.damage(damageRoll(), this);
	}

	/** voa, está na água ou no gelo: vai mais longe */
	public static int bonus(Char ch) {
		int b = 0;
		if (ch.flying) b += 2;
		if (Elements.water(ch.pos) || IceSheet.at(ch.pos) != null) b += 1;
		return b;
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
	public void fx(Ballistica bolt, Callback callback) {
		Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.8f);
		gust(curUser.sprite.parent, curUser.sprite.center(),
				DungeonTilemap.raisedTileCenterToWorld(bolt.collisionPos), 1, callback);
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

		twister(center, StaffSpecial.radius(lvl), kind, cost);
		Sample.INSTANCE.play(Assets.Sounds.GAS, 1f, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.6f);
		Camera.main.shake(2f, 0.4f);

		int throwDist = 1 + cost;
		//o tornado leva o ar junto com os inimigos (gás vira arma; fumaça e vapor saem do caminho)
		if (gas) blow(cells, step, throwDist + 1);

		for (Char ch : targets) {
			StaffSpecial.hitFor(wand, ch, ch == primary, strong, cost);
			if (!ch.isAlive()) continue;
			Buff.prolong(ch, Vertigo.class, 1f + cost);
			if (burning) Elements.ignite(ch, false); //tornado de fogo
			if (wet) {
				//tromba d'água: encharca, apaga o fogo e cega um instante
				Buff.detach(ch, Burning.class);
				Buff.prolong(ch, Blindness.class, 2f);
			}
		}
		if (burning) {
			for (int c : cells) {
				if (Dungeon.level.flamable[c] && Random.Int(2) == 0) GameScene.add(Blob.seed(c, 3, Fire.class));
			}
			GasBlast.check();
		}

		//arremessa na direção do disparo, os da frente primeiro para abrir espaço
		final int w = Dungeon.level.width(), h = Dungeon.level.height();
		final int sx = Integer.signum(Math.round((center % w - hero.pos % w) / (float) Math.max(1, Dungeon.level.distance(hero.pos, center))));
		final int sy = Integer.signum(Math.round((center / w - hero.pos / w) / (float) Math.max(1, Dungeon.level.distance(hero.pos, center))));
		ArrayList<Char> thrown = new ArrayList<>(targets);
		Collections.sort(thrown, new Comparator<Char>() {
			@Override
			public int compare(Char a, Char b) {
				int pa = (a.pos % w) * sx + (a.pos / w) * sy, pb = (b.pos % w) * sx + (b.pos / w) * sy;
				return pb - pa;
			}
		});
		for (Char ch : thrown) {
			if (!ch.isAlive()) continue;
			int fx = Math.max(0, Math.min(w - 1, ch.pos % w + sx * 12));
			int fy = Math.max(0, Math.min(h - 1, ch.pos / w + sy * 12));
			int far = fx + fy * w;
			if (far == ch.pos) continue;
			Ballistica way = new Ballistica(ch.pos, far, Ballistica.MAGIC_BOLT);
			WandOfBlastWave.throwChar(ch, way, throwDist + bonus(ch), false, true, wand);
		}
		Dungeon.observe();
		GameScene.updateFog();
	}

	// ------------------------------------------------------------------ visual

	/**
	 * Nuvenzinha de ar: a mesma textura macia dos gases do Shattered (steam), clareada,
	 * girando devagar, crescendo e sumindo.
	 */
	public static class Puff extends com.watabou.noosa.Image {
		private float life, left, peak, s0, s1;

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
			am = peak * (float) Math.sqrt(p < 0.25f ? p * 4 : (1 - p) / 0.75f);
			scale.set(s0 + (s1 - s0) * p);
		}
	}

	/**
	 * rajada no estilo do Shattered: uma frente de ar (nuvens macias claras girando) que avança,
	 * deixa um rastro que se abre e se desfaz, com riscos finos e transparentes de vento correndo ao lado
	 */
	public static void gust(Group parent, final PointF from, final PointF to, final int power, final Callback done) {
		final float dx = to.x - from.x, dy = to.y - from.y;
		final float len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		final float ux = dx / len, uy = dy / len, px = -uy, py = ux;
		final float time = Math.max(0.15f, len / 160f);
		final float big = 1f + 0.15f * power;
		puff(from, 3);
		parent.add(new Tweener(parent, time) {
			float last = 0;

			@Override
			protected void updateValues(float p) {
				float d0 = last * len, d1 = p * len;
				last = p;
				for (float d = d0; d <= d1; d += 7f) {
					float hx = from.x + ux * d, hy = from.y + uy * d;
					//frente da rajada: nuvem clara e mais forte
					float s = Random.Float(-2.5f, 2.5f) * big;
					Puff.at(hx + px * s, hy + py * s, ux * 25 + px * s * 4, uy * 25 + py * s * 4,
							AIR[Random.Int(2)], 0.75f, 0.5f * big, 1.3f * big, 0.3f);
					//rastro: nuvens mais fracas que se abrem para os lados e ficam para trás
					if (Random.Int(4) == 0) {
						float side = Random.Int(2) == 0 ? -1 : 1;
						Puff.at(hx + px * side * 3, hy + py * side * 3, -ux * 12 + px * side * 14, -uy * 12 + py * side * 14,
								AIR[1 + Random.Int(3)], 0.4f, 0.6f * big, 1.8f * big, 0.5f);
					}
				}
				//riscos de vento (como as partículas de vento dos andares, mas rápidos)
				if (Random.Int(5) < 2) {
					float d = Random.Float(d0, d1 + 1), s = Random.Float(-7, 7) * big;
					streak(from.x + ux * d + px * s, from.y + uy * d + py * s, ux, uy, Random.Float(150, 220));
				}
			}

			@Override
			protected void onComplete() {
				super.onComplete();
				swirl(to, 7 + 2 * power, 5 + power);
				if (done != null) done.call();
				killAndErase();
			}
		});
	}

	/** risco fino e transparente de vento: alguns pixels em fila correndo juntos */
	private static void streak(float x, float y, float ux, float uy, float sp) {
		int n = 3 + Random.Int(4);
		for (int i = 0; i < n; i++) {
			Fx.dot(x - ux * i, y - uy * i, ux * sp, uy * sp, i == 0 ? 0xFFFFFF : 0xDDF5EE, 1f, 0.12f + 0.01f * i);
		}
	}

	/** lufada pequena que se abre em volta de um ponto */
	public static void puff(PointF c, int amount) {
		for (int i = 0; i < amount; i++) {
			float a = Random.Float(6.283f), s = Random.Float(12, 25);
			Puff.at(c.x, c.y, (float) Math.cos(a) * s, (float) Math.sin(a) * s, AIR[Random.Int(3)], 0.5f, 0.4f, 1.2f, 0.35f);
		}
	}

	/** redemoinho no impacto: nuvens girando em volta do ponto e se abrindo, riscos curvos e um pouco de poeira */
	public static void swirl(PointF c, float r, int amount) {
		for (int i = 0; i < amount; i++) {
			float a = i * 6.283f / amount, rr = r * Random.Float(0.5f, 0.9f);
			float x = (float) Math.cos(a), y = (float) Math.sin(a);
			Puff.at(c.x + x * rr * 0.5f, c.y + y * rr * 0.35f, -y * 50 + x * 22, (x * 50 + y * 22) * 0.7f,
					AIR[Random.Int(3)], 0.55f, 0.5f, 1.6f, 0.45f);
		}
		//dois caracóis de risco fino girando
		float start = Random.Float(6.283f);
		for (int arm = 0; arm < 2; arm++) {
			for (int j = 0; j < 9; j++) {
				float a = start + arm * 3.14f + j * 0.35f, rr = 3 + j * r / 9f;
				float x = (float) Math.cos(a), y = (float) Math.sin(a);
				Fx.dot(c.x + x * rr, c.y + y * rr * 0.7f, -y * 45, x * 45 * 0.7f, j < 3 ? 0xFFFFFF : AIR[1 + j % 2], 1f, 0.25f);
			}
		}
		for (int i = 0; i < amount / 3; i++) {
			float a = Random.Float(6.283f), s = Random.Float(15, 35);
			Puff.at(c.x, c.y + 5, (float) Math.cos(a) * s, (float) Math.sin(a) * s * 0.4f, DUST, 0.35f, 0.4f, 1.2f, 0.4f);
		}
	}

	private static final int[][] TWISTER = {
			{0xFFFFFF, 0xE6FFF8, 0xBFEDE0, 0x8FD9C4, 0xB8AE98},     //vento
			{0xFFF3A0, 0xFFB02E, 0xE8501A, 0xFFFFFF, 0x7A1D12},     //fogo
			{0xFFFFFF, 0xCCEEFF, 0x88CCFF, 0x5AA9E6, 0xBFEDE0}};    //água

	/** tornado: funil girando que sobe do chão, mais largo em cima, com poeira girando no piso */
	public static void twister(int cell, final int radius, final int kind, final int cost) {
		final PointF c = DungeonTilemap.tileCenterToWorld(cell);
		final float life = 1.1f + 0.15f * cost;
		final int[] cols = TWISTER[kind];
		final Group parent = Dungeon.hero.sprite.parent;
		parent.add(new Tweener(parent, life) {
			float last = 0;

			@Override
			protected void updateValues(float p) {
				float t = p * life;
				float dt = t - last;
				last = t;
				if (dt <= 0) return;
				float grow = Math.min(1f, t / 0.2f), fade = t > life - 0.25f ? (life - t) / 0.25f : 1f;
				float top = (26 + 4 * cost) * grow;
				//funil: anéis empilhados, mais largos em cima; faixas giram pela frente (claras) e por trás (escuras)
				for (float h = 0; h <= top; h += 4.5f) {
					float r = (2f + h * 0.42f) * (0.85f + 0.15f * grow);
					float sway = 2f * (float) Math.sin(t * 6 + h * 0.12f);
					float ry = Math.max(1f, r * 0.3f);
					float stepA = 1.3f / r;
					for (float a = 0; a < 6.283f; a += stepA) {
						float band = (float) Math.sin(a * 2 - t * 22 + h * 0.35f);
						boolean front = Math.sin(a) > 0;
						if (band < (front ? -0.1f : 0.5f) || Random.Float() > fade) continue;
						int col = front ? cols[band > 0.6f ? 0 : 1] : cols[2 + Random.Int(2)];
						Fx.dot(c.x + sway + (float) Math.cos(a) * r, c.y + 4 - h + (float) Math.sin(a) * ry, 0, 0,
								col, front ? 1.3f + (kind == 1 ? 0.4f : 0) : 1f, 0.05f);
					}
				}
				//volume: nuvens claras girando no funil e poeira levantando na base
				if (Random.Int(3) == 0 && Random.Float() < fade) {
					float h = Random.Float(top), r = 2f + h * 0.42f, a = t * 15 + Random.Float(6.283f);
					float x = (float) Math.cos(a), y = (float) Math.sin(a);
					Puff.at(c.x + x * r, c.y + 4 - h + y * r * 0.28f, -y * r * 6, -8, cols[Random.Int(3)],
							0.45f, 0.5f + h / 40f, 1.2f + h / 25f, 0.3f);
				}
				if (Random.Int(8) == 0) {
					float a = Random.Float(6.283f);
					Puff.at(c.x + (float) Math.cos(a) * 5, c.y + 5, (float) Math.cos(a) * 25, -6, cols[4], 0.35f, 0.5f, 1.4f, 0.4f);
				}
				//fiapos soltos que escapam do topo
				if (Random.Int(2) == 0) {
					float a = Random.Float(6.283f), r = 2f + top * 0.42f;
					Fx.dot(c.x + (float) Math.cos(a) * r, c.y + 4 - top, (float) Math.cos(a) * 30, -10, cols[Random.Int(3)], 1f, 0.3f);
				}
				//poeira girando no chão, na área toda
				float area = radius * DungeonTilemap.SIZE;
				for (int i = 0; i < 3; i++) {
					float a = t * 6 + Random.Float(6.283f), r = Random.Float(0.3f, 1f) * area;
					float x = (float) Math.cos(a), y = (float) Math.sin(a);
					Fx.floorDot(c.x + x * r, c.y + y * r * 0.75f, cols[4], Random.Float(1, 1.8f), 0.25f);
					Fx.dot(c.x + x * r, c.y + y * r * 0.75f, -y * 40, x * 30, cols[Random.Int(3)], 1f, 0.2f);
				}
			}

			@Override
			protected void onComplete() {
				super.onComplete();
				killAndErase();
			}
		});
	}

	/** projétil do especial: a mesma rajada, mais grossa */
	public static void bolt(Group parent, Char from, int cell, int cost, Callback done) {
		gust(parent, from.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(cell), cost, done);
	}
}
