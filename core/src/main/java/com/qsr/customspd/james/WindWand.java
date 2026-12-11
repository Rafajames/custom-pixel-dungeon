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

		Sample.INSTANCE.play(Assets.Sounds.MISS, 1f, 0.6f);
		Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, 1f, 1.2f);

		//o vento leva o ar junto (gás vira arma; fumaça e vapor saem do caminho)
		if (gas) blow(cells, step, 2 + cost);

		//o vento corta: dano, sangramento e espirro de sangue (ninguém é empurrado)
		PointF from = hero.sprite.center();
		for (Char ch : targets) {
			int dmg = StaffSpecial.hitFor(wand, ch, ch == primary, strong, cost);
			if (ch.sprite != null) ch.sprite.bloodBurstA(from, dmg);
			if (!ch.isAlive()) continue;
			if (!Char.hasProp(ch, Char.Property.INORGANIC) && !Char.hasProp(ch, Char.Property.UNDEAD))
				Buff.affect(ch, com.qsr.customspd.actors.buffs.Bleeding.class).set(Math.max(1, dmg / 3f + cost));
			if (burning) Elements.ignite(ch, false); //vento com fogo: cortes em chamas
			if (wet) {
				//vento com água: borrifo que apaga o fogo e cega um instante
				Buff.detach(ch, Burning.class);
				Buff.prolong(ch, Blindness.class, 2f);
			}
		}
		if (burning) GasBlast.check();
		cuts(STYLE, hero, center, targets, StaffSpecial.radius(lvl), kind, cost);
		Dungeon.observe();
		GameScene.updateFog();
	}

	/** jeito de mostrar os cortes do especial (prévia com 4 opções para o James escolher) */
	public static int STYLE = 0;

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

	private static void crossCut(Char ch, int[] cols, float size) {
		if (ch.sprite == null) return;
		PointF c = ch.sprite.center();
		float a = Random.Float(0.5f, 1.1f);
		for (int i = 0; i < 2; i++, a += 1.6f) {
			float x = (float) Math.cos(a) * size, y = (float) Math.sin(a) * size;
			slashLine(c.x - x, c.y - y, c.x + x, c.y + y, cols);
		}
	}

	private static void cuts(final int style, final Hero hero, int center, final ArrayList<Char> targets,
							 final int radius, int kind, final int cost) {
		final int[] cols = CUT[kind];
		final PointF c = DungeonTilemap.tileCenterToWorld(center);
		final Group parent = hero.sprite.parent;
		final PointF from = hero.sprite.center();
		float dx0 = c.x - from.x, dy0 = c.y - from.y, l0 = Math.max(1f, (float) Math.sqrt(dx0 * dx0 + dy0 * dy0));
		final float ux = dx0 / l0, uy = dy0 / l0;
		switch (style) {
			default:
			case 0: //cortes em X em cada inimigo, a nuvem se desfaz no alvo
				puff(c, 6);
				parent.add(new Tweener(parent, 0.15f * targets.size() + 0.01f) {
					int done = 0;
					@Override
					protected void updateValues(float p) {
						while (done < targets.size() && p * targets.size() >= done) crossCut(targets.get(done++), cols, 10);
					}
					@Override
					protected void onComplete() {
						super.onComplete();
						killAndErase();
					}
				});
				break;
			case 1: //três lâminas de vento giram pela área e passam por cada inimigo
				parent.add(new Tweener(parent, 1.4f) {
					int done = 0;
					@Override
					protected void updateValues(float p) {
						//cada inimigo é cortado quando uma lâmina passa por ele
						while (done < targets.size() && p >= 0.15f + 0.7f * done / targets.size()) crossCut(targets.get(done++), cols, 7);
						float R = radius * DungeonTilemap.SIZE * (0.4f + 0.6f * p);
						for (int b = 0; b < 3; b++) {
							float a = p * 14 + b * 2.094f;
							for (int j = 0; j < 7; j++) {
								float aa = a - j * 0.09f, rr = R - Math.abs(j - 3) * 0.8f;
								Fx.dot(c.x + (float) Math.cos(aa) * rr, c.y + (float) Math.sin(aa) * rr * 0.7f, 0, 0,
										j < 2 ? cols[0] : cols[1 + j % 3], j < 3 ? 2.2f : 1.5f, 0.08f);
							}
						}
					}
					@Override
					protected void onComplete() {
						super.onComplete();
						killAndErase();
					}
				});
				break;
			case 2: //a nuvem se abre num redemoinho baixo, rente ao chão, com cortes piscando
				parent.add(new Tweener(parent, 1.6f) {
					float last = 0;
					@Override
					protected void updateValues(float p) {
						float R = radius * DungeonTilemap.SIZE * Math.min(1f, p * 2.5f);
						float fade = p > 0.7f ? (1 - p) / 0.3f : 1f;
						for (int ring = 1; ring <= 3; ring++) {
							float r = R * ring / 3f;
							for (int k = 0; k < 2; k++) {
								if (Random.Float() > fade) continue;
								float a = p * 14 / ring + k * 3.1416f + ring;
								Puff.at(c.x + (float) Math.cos(a) * r, c.y + 4 + (float) Math.sin(a) * r * 0.45f,
										-(float) Math.sin(a) * 30, (float) Math.cos(a) * 12, cols[1 + Random.Int(3)], 0.45f, 0.6f, 1.3f, 0.15f);
							}
						}
						if (p - last > 0.1f && !targets.isEmpty()) {
							last = p;
							Char ch = targets.get(Random.Int(targets.size()));
							if (ch.sprite != null) {
								PointF q = ch.sprite.center();
								float a = Random.Float(6.283f), x = (float) Math.cos(a) * 7, y = (float) Math.sin(a) * 7;
								slashLine(q.x - x, q.y - y, q.x + x, q.y + y, cols);
							}
						}
					}
					@Override
					protected void onComplete() {
						super.onComplete();
						killAndErase();
					}
				});
				break;
			case 3: //a nuvem atravessa a área e segue em frente; cada inimigo leva um corte longo no sentido do vento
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
				break;
		}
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

	/** verde-menta escuro escolhido pelo James para os riscos de vento */
	public static final int STREAK = 0x8FD9C4;

	/** risco ondulado de vento (sprite james_wind.png, 9x3), virado na direção em que corre */
	public static class Wisp extends com.watabou.noosa.Image {
		private float life, left;

		public Wisp() {
			super(com.qsr.customspd.assets.Asset.getAssetFilePath(GeneralAsset.JAMES_WIND));
			origin.set(width / 2f, height / 2f);
		}

		public static Wisp at(float x, float y, float vx, float vy, int color, float life) {
			Wisp w = new Wisp();
			w.x = x - w.origin.x;
			w.y = y - w.origin.y;
			w.speed.set(vx, vy);
			w.angle = (float) Math.toDegrees(Math.atan2(vy, vx));
			w.hardlight(color);
			w.life = w.left = life;
			w.am = 0;
			GameScene.effect(w);
			return w;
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
			am = p < 0.2f ? p * 5 : (1 - p) / 0.8f;
		}
	}

	/**
	 * rajada (escolha do James): só a nuvem. Sai da ponta da varinha e vai se esticando casa por casa,
	 * devagar, até o alvo; fica estendida como um feixe e depois se desfaz toda junto.
	 */
	public static void gust(Group parent, PointF center, final PointF to, final int power, final Callback done) {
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
				swirl(to, 6 + 2 * power, 6 + power);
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

	private static final int[][] TWISTER = {
			{0xFFFFFF, 0xE6FFF8, 0xBFEDE0, 0x8FD9C4, 0xB8AE98},     //vento
			{0xFFF3A0, 0xFFB02E, 0xE8501A, 0xFFFFFF, 0x7A1D12},     //fogo
			{0xFFFFFF, 0xCCEEFF, 0x88CCFF, 0x5AA9E6, 0xBFEDE0}};    //água

	/** tornado: funil girando que sobe do chão, mais largo em cima, com poeira girando no piso */
	public static void twister(int cell, final int radius, final int kind, final int cost) {
		final PointF c = DungeonTilemap.tileCenterToWorld(cell);
		final float life = 1.4f + 0.2f * cost;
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
				//funil de fumaça girando: fino embaixo, largo em cima, balançando
				for (float h = 0; h <= top; h += 3.5f) {
					float r = (1.5f + h * 0.45f) * (0.8f + 0.2f * grow);
					float sway = 2.5f * (float) Math.sin(t * 5 + h * 0.1f);
					for (int k = 0; k < 2; k++) {
						if (Random.Float() > fade) continue;
						float a = t * 13 + h * 0.3f + k * 3.1416f;
						float x = (float) Math.cos(a), y = (float) Math.sin(a);
						boolean front = y > 0;
						Puff.at(c.x + sway + x * r, c.y + 4 - h + y * r * 0.3f, -y * r * 5, 0,
								front ? cols[Random.Int(2)] : cols[2 + Random.Int(2)],
								front ? 0.6f : 0.35f, 0.5f + h / 45f, 0.9f + h / 30f, 0.12f);
					}
				}
				//poeira levantando na base e se espalhando pela área
				if (Random.Int(4) == 0) {
					float area = radius * DungeonTilemap.SIZE * Random.Float(0.2f, 0.8f), a = t * 6 + Random.Float(6.283f);
					float x = (float) Math.cos(a), y = (float) Math.sin(a);
					Puff.at(c.x + x * area, c.y + 5 + y * area * 0.6f, -y * 25, x * 15 - 4, cols[4], 0.3f, 0.5f, 1.4f, 0.5f);
				}
			}

			@Override
			protected void onComplete() {
				super.onComplete();
				killAndErase();
			}
		});
	}

	/**
	 * projétil do especial (ideia do James): a nuvem sai girando como um tornado deitado,
	 * com a ponta fina presa na varinha e a parte larga na frente; no alvo ela se levanta no tornado
	 */
	/** como a magia viaja até o alvo no especial (prévia com opções para o James) */
	public static int BOLT = 0;

	public static void bolt(Group parent, Char from, int cell, final int cost, final Callback done) {
		switch (BOLT) {
			case 1: crescent(parent, from, cell, cost, done); return;
			case 2: thickGust(parent, from, cell, cost, done); return;
			case 3: airBall(parent, from, cell, cost, done); return;
			case 4: waves(parent, from, cell, cost, done); return;
		}
		PointF center = from.sprite.center();
		final PointF to = DungeonTilemap.raisedTileCenterToWorld(cell);
		float dx0 = to.x - center.x, dy0 = to.y - center.y;
		float l0 = Math.max(1f, (float) Math.sqrt(dx0 * dx0 + dy0 * dy0));
		final PointF tip = new PointF(center.x + dx0 / l0 * 6, center.y + dy0 / l0 * 6 - 2);
		final float dx = to.x - tip.x, dy = to.y - tip.y;
		final float len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		final float ux = dx / len, uy = dy / len, px = -uy, py = ux;
		final float time = Math.max(0.4f, len / 80f);
		final float wide = 5f + 1.5f * cost;
		parent.add(new Tweener(parent, time) {
			@Override
			protected void updateValues(float p) {
				float clock = p * time, head = p * len;
				for (float d = 0; d <= head; d += 3.5f) {
					float k = head < 1 ? 1 : d / head;
					float r = 0.5f + k * k * wide;
					for (int s = 0; s < 2; s++) {
						float a = d * 0.35f - clock * 14 + s * 3.1416f;
						float off = r * (float) Math.cos(a);
						boolean front = Math.sin(a) > 0;
						Puff.at(tip.x + ux * d + px * off, tip.y + uy * d + py * off - r * 0.25f * (float) Math.sin(a), 0, 0,
								front ? AIR[Random.Int(2)] : AIR[2 + Random.Int(2)], front ? 0.55f : 0.3f,
								0.4f + k * 0.6f, 0.7f + k * 0.9f, 0.1f);
					}
				}
			}

			@Override
			protected void onComplete() {
				super.onComplete();
				if (done != null) done.call();
				killAndErase();
			}
		});
	}

	/** ponta da varinha e direção até o alvo: {tipX, tipY, toX, toY, ux, uy, len} */
	private static float[] aim(Char from, int cell) {
		PointF center = from.sprite.center();
		PointF to = DungeonTilemap.raisedTileCenterToWorld(cell);
		float dx0 = to.x - center.x, dy0 = to.y - center.y;
		float l0 = Math.max(1f, (float) Math.sqrt(dx0 * dx0 + dy0 * dy0));
		float tx = center.x + dx0 / l0 * 6, ty = center.y + dy0 / l0 * 6 - 2;
		float dx = to.x - tx, dy = to.y - ty, len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		return new float[]{tx, ty, to.x, to.y, dx / len, dy / len, len};
	}

	private static abstract class Travel extends Tweener {
		Travel(Group parent, float time) { super(parent, time); }
		Callback done;
		@Override
		protected void onComplete() {
			super.onComplete();
			if (done != null) done.call();
			killAndErase();
		}
	}

	/** opção 1: uma lâmina de vento em meia-lua (fumaça clara com fio branco) voando devagar até o alvo */
	private static void crescent(Group parent, Char from, int cell, final int cost, Callback done) {
		final float[] a = aim(from, cell);
		final float time = Math.max(0.4f, a[6] / 85f), r = 11 + 1.5f * cost;
		Travel t = new Travel(parent, time) {
			@Override
			protected void updateValues(float p) {
				float hx = a[0] + a[4] * a[6] * p, hy = a[1] + a[5] * a[6] * p;
				float base = (float) Math.atan2(a[5], a[4]);
				for (int j = -9; j <= 9; j++) {
					float ang = base + j * 0.13f, k = 1 - Math.abs(j) / 10f;
					for (int layer = 0; layer < 3; layer++) {
						float rr = r - layer * 1.5f * k;
						float x = hx + (float) Math.cos(ang) * rr - a[4] * r, y = hy + (float) Math.sin(ang) * rr - a[5] * r;
						Fx.dot(x, y, 0, 0, layer == 0 ? 0xFFFFFF : AIR[layer], 1.2f + 1.3f * k, 0.05f);
					}
					if (Random.Int(2) == 0) {
						float x = hx + (float) Math.cos(ang) * r - a[4] * (r + 3), y = hy + (float) Math.sin(ang) * r - a[5] * (r + 3);
						Puff.at(x, y, -a[4] * 20, -a[5] * 20, AIR[1 + Random.Int(3)], 0.5f * k, 0.6f, 1.5f, 0.35f);
					}
				}
			}
		};
		t.done = done;
		parent.add(t);
	}

	/** opção 2: a mesma nuvem da rajada (a aprovada), mais grossa e com o miolo mais claro */
	private static void thickGust(Group parent, Char from, int cell, int cost, Callback done) {
		gust(parent, from.sprite.center(), DungeonTilemap.raisedTileCenterToWorld(cell), cost + 3, done);
	}

	/** opção 3: uma bola de ar girando (visto de cima, como um ciclone pequeno) que rola até o alvo deixando rastro */
	private static void airBall(Group parent, Char from, int cell, final int cost, Callback done) {
		final float[] a = aim(from, cell);
		final float time = Math.max(0.4f, a[6] / 75f), r = 9 + cost;
		Travel t = new Travel(parent, time) {
			@Override
			protected void updateValues(float p) {
				float hx = a[0] + a[4] * a[6] * p, hy = a[1] + a[5] * a[6] * p, spin = p * time * 16;
				for (int arm = 0; arm < 3; arm++) {
					for (int j = 0; j < 12; j++) {
						float ang = spin + arm * 2.094f + j * 0.3f, rr = 1 + j * r / 12f;
						Fx.dot(hx + (float) Math.cos(ang) * rr, hy + (float) Math.sin(ang) * rr * 0.8f, 0, 0,
								j < 4 ? 0xFFFFFF : AIR[1 + j % 3], j < 6 ? 2f : 1.4f, 0.05f);
					}
				}
				Puff.at(hx, hy, 0, 0, AIR[Random.Int(2)], 0.55f, 1.2f, 2.2f, 0.12f);
				Puff.at(hx - a[4] * 4, hy - a[5] * 4, -a[4] * 12, -a[5] * 12, AIR[Random.Int(3)], 0.45f, 1f, 2f, 0.5f);
			}
		};
		t.done = done;
		parent.add(t);
	}

	/** opção 4: três ondas de ar (arcos de fumaça de lado) que saem uma atrás da outra */
	private static void waves(Group parent, Char from, int cell, final int cost, Callback done) {
		final float[] a = aim(from, cell);
		final float time = Math.max(0.5f, a[6] / 80f), lag = 0.18f;
		Travel t = new Travel(parent, time + 2 * lag) {
			@Override
			protected void updateValues(float p) {
				float clock = p * (time + 2 * lag);
				for (int w = 0; w < 3; w++) {
					float q = (clock - w * lag) / time;
					if (q < 0 || q > 1) continue;
					float hx = a[0] + a[4] * a[6] * q, hy = a[1] + a[5] * a[6] * q;
					float half = 7 + 8 * q + cost;
					for (float s = -half; s <= half; s += 1.5f) {
						float bend = -(s * s) / (half * 2.5f);
						for (int layer = 0; layer < 2; layer++) {
							float x = hx - a[5] * s + a[4] * (bend - layer * 2), y = hy + a[4] * s + a[5] * (bend - layer * 2);
							Fx.dot(x, y, 0, 0, layer == 0 && Math.abs(s) < half * 0.6f ? 0xFFFFFF : AIR[1 + Random.Int(3)], 1.8f - layer * 0.5f, 0.05f);
						}
					}
					for (int k = 0; k < 2; k++) {
						float s = Random.Float(-half, half), bend = -(s * s) / (half * 2.5f);
						Puff.at(hx - a[5] * s + a[4] * (bend - 4), hy + a[4] * s + a[5] * (bend - 4), -a[4] * 10, -a[5] * 10,
								AIR[Random.Int(3)], 0.45f, 0.7f, 1.6f, 0.4f);
					}
				}
			}
		};
		t.done = done;
		parent.add(t);
	}
}
