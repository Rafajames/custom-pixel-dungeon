package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Electricity;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Corrosion;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.buffs.Slow;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.effects.BlobEmitter;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.particles.SmokeParticle;
import com.qsr.customspd.items.armor.MailArmor;
import com.qsr.customspd.items.armor.PlateArmor;
import com.qsr.customspd.items.armor.ScaleArmor;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import com.qsr.customspd.actors.blobs.Freezing;
import com.qsr.customspd.actors.blobs.SmokeScreen;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Game;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Regras de água e interação entre elementos (plano agua-elementos, 09/12/2026):
 * chama azul, gelo escorregadio, raio na água, onda que move a água, poças das varinhas,
 * fogo que ilumina e fumaça da grama. Lava nunca é afetada.
 */
public class Elements {

	// ---------------------------------------------------------------- água

	private static String lavaName = null;
	private static boolean lavaValue = false;

	/** Minas de Lava: a lava parece água recolorida, então as regras de água não valem nesses andares */
	public static boolean lavaFloor() {
		try {
			String name = Dungeon.levelName;
			if (name == null) return false;
			if (!name.equals(lavaName)) {
				String n = SceneryNames.of(Dungeon.layout.getDungeon().get(name).getLayout());
				lavaValue = n != null && n.toLowerCase().contains("lava");
				lavaName = name;
			}
			return lavaValue;
		} catch (Throwable t) {
			return false;
		}
	}

	public static boolean water(int cell) {
		Level l = Dungeon.level;
		return l != null && cell >= 0 && cell < l.length() && l.water[cell] && !lavaFloor();
	}

	/** casas de água dentro do quadrado de raio r */
	public static ArrayList<Integer> waterNear(int center, int r) {
		ArrayList<Integer> out = new ArrayList<>();
		Level l = Dungeon.level;
		int w = l.width(), cx = center % w, cy = center / w;
		for (int y = cy - r; y <= cy + r; y++) {
			for (int x = cx - r; x <= cx + r; x++) {
				if (x < 0 || y < 0 || x >= w || y >= l.height()) continue;
				if (water(x + y * w)) out.add(x + y * w);
			}
		}
		return out;
	}

	// ---------------------------------------------------------------- chama azul (fogo +11)

	public static boolean blue(int wandLevel) {
		return wandLevel >= 11;
	}

	public static boolean isBlue(int cell) {
		Level l = Dungeon.level;
		return l != null && cell >= 0 && cell < l.length() && Blob.volumeAt(cell, BlueFlame.class) > 0;
	}

	/** acende a criatura; chama azul queima um pouco mais forte */
	public static void ignite(Char ch, boolean blue) {
		Burning b = Buff.affect(ch, Burning.class);
		b.reignite(ch);
		b.blue = blue;
	}

	/** acompanha o fogo, só para trocar a cor da chama */
	public static class BlueFlame extends CountdownBlob {
		@Override
		protected int step(int cell, int value) {
			Blob fire = Dungeon.level.blobs.get(Fire.class);
			return fire != null && fire.volume > 0 && fire.cur[cell] > 0 ? value : 0;
		}

		@Override
		public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(BlueFlameParticle.FACTORY, 0.03f);
		}
	}

	public static class BlueFlameParticle extends PixelParticle.Shrinking {
		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				((BlueFlameParticle) emitter.recycle(BlueFlameParticle.class)).reset(x, y);
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public BlueFlameParticle() {
			super();
			color(0x3A7BFF);
			lifespan = 0.8f;
			acc.set(0, -70);
		}

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan;
			size = 5;
			speed.set(0);
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = p > 0.8f ? (1 - p) * 5 : 1;
		}
	}

	// ---------------------------------------------------------------- fogo ilumina / fumaça

	/** a bola de fogo ilumina o caminho: marca no mapa as casas do trajeto e vizinhas, como a Luz (sem revelar segredos) */
	public static void lightPath(Ballistica path) {
		Level l = Dungeon.level;
		for (int c : path.subPath(0, path.dist)) {
			if (!l.insideMap(c)) continue;
			for (int n : PathFinder.NEIGHBOURS9) {
				int cell = c + n;
				if (cell >= 0 && cell < l.length() && l.discoverable[cell]) l.mapped[cell] = true;
			}
			if (l.heroFOV[c]) CellEmitter.center(c).burst(Speck.factory(Speck.LIGHT), 1);
		}
		GameScene.updateFog();
	}

	/** chamas acesas iluminam ~2 casas em volta, desde que o herói enxergue a chama */
	public static void fireLight(boolean[] fov) {
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		if (hero == null || !hero.isAlive() || l == null || hero.buff(Blindness.class) != null) return;
		Blob fire = l.blobs.get(Fire.class);
		if (fire == null || fire.volume <= 0 || fire.cur == null || fire.cur.length != l.length()) return;
		int w = l.width(), h = l.height(), counted = 0;
		//só a área ocupada pelo fogo (o mapa inteiro se ela ainda não foi calculada)
		boolean whole = fire.area.isEmpty();
		int x0 = whole ? 0 : Math.max(0, fire.area.left - 1), x1 = whole ? w - 1 : Math.min(w - 1, fire.area.right);
		int y0 = whole ? 0 : Math.max(0, fire.area.top - 1), y1 = whole ? h - 1 : Math.min(h - 1, fire.area.bottom);
		for (int fy = y0; fy <= y1 && counted < 80; fy++) for (int fx = x0; fx <= x1 && counted < 80; fx++) {
			int c = fx + fy * w;
			if (fire.cur[c] <= 0) continue;
			counted++;
			if (!fov[c]) {
				if (l.distance(hero.pos, c) > 24) continue;
				Ballistica b = new Ballistica(hero.pos, c, Ballistica.PROJECTILE);
				if (b.collisionPos != c) continue;
			}
			int cx = c % w, cy = c / w;
			for (int dy = -2; dy <= 2; dy++) {
				for (int dx = -2; dx <= 2; dx++) {
					int x = cx + dx, y = cy + dy;
					if (x < 0 || y < 0 || x >= w || y >= l.height()) continue;
					int cell = x + y * w;
					if (fov[cell]) continue;
					boolean near = Math.abs(dx) <= 1 && Math.abs(dy) <= 1;
					if (near || !l.solid[cell]) fov[cell] = true;
				}
			}
		}
	}

	/** grama queimando solta fumaça só visual (não bloqueia a visão) */
	public static void grassSmoke(int cell) {
		if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 4);
	}

	// ---------------------------------------------------------------- desintegração: piso queimado

	/** o feixe evapora a água e deixa piso queimado por onde passa */
	public static void scorch(int cell) {
		Level l = Dungeon.level;
		if (cell < 0 || cell >= l.length()) return;
		boolean wet = water(cell);
		int t = l.map[cell];
		if (wet || t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS
				|| t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS) {
			Level.set(cell, Terrain.EMBERS);
			GameScene.updateMap(cell);
			if (wet) CellEmitter.get(cell).burst(Speck.factory(Speck.STEAM), 3);
		}
	}

	// ---------------------------------------------------------------- gelo escorregadio

	/** gelo da varinha: 25% por turno de escorregar para uma casa livre ao lado */
	public static void slip(int cell) {
		Char ch = Actor.findChar(cell);
		if (ch == null || !ch.isAlive() || ch.flying) return;
		if (ch.buff(Frost.class) != null || ch.buff(Paralysis.class) != null || ch.buff(Roots.class) != null) return;
		if (ch.properties().contains(Char.Property.IMMOVABLE)) return;
		if (Random.Int(100) >= 25) return;
		Level l = Dungeon.level;
		boolean large = Char.hasProp(ch, Char.Property.LARGE);
		ArrayList<Integer> free = new ArrayList<>();
		for (int step : PathFinder.NEIGHBOURS8) {
			int c = ch.pos + step;
			//nunca para dentro do fogo ou de outra casa perigosa; os grandes só onde cabem
			if (c >= 0 && c < l.length() && l.passable[c] && !l.solid[c] && !l.avoid[c]
					&& (!large || l.openSpace[c]) && Actor.findChar(c) == null) free.add(c);
		}
		if (free.isEmpty()) return;
		int to = Random.element(free), from = ch.pos;
		if (ch == Dungeon.hero) Dungeon.hero.interrupt();
		ch.pos = to;
		if (ch.sprite != null) ch.sprite.move(from, to);
		Dungeon.level.occupyCell(ch);
		if (ch == Dungeon.hero) {
			Dungeon.observe();
			//avisa uma vez por trecho de gelo, não a cada escorregão
			if (Math.abs(Actor.now() - lastSlipWarning) > 10) GLog.w("Você escorregou no gelo!");
			lastSlipWarning = Actor.now();
		}
	}

	private static float lastSlipWarning = -100;

	/** contorno claro do gelo nas bordas da água (onde a vizinha não é água) */
	public static void iceEdges(int cell, float delay) {
		Hero hero = Dungeon.hero;
		if (hero == null || hero.sprite == null || hero.sprite.parent == null || !Dungeon.level.heroFOV[cell]) return;
		int w = Dungeon.level.width();
		int[][] d = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
		for (int k = 0; k < 4; k++) {
			if (water(cell + d[k][0] + d[k][1] * w)) continue;
			hero.sprite.parent.addToBack(new EdgeBlock(cell, k, delay));
		}
	}

	private static class EdgeBlock extends ColorBlock {
		private float t;

		EdgeBlock(int cell, int side, float delay) {
			super(side % 2 == 0 ? DungeonTilemap.SIZE : 2, side % 2 == 0 ? 2 : DungeonTilemap.SIZE, 0xFFEAF8FF);
			t = -delay;
			PointF p = DungeonTilemap.tileToWorld(cell);
			x = p.x;
			y = p.y;
			if (side == 1) x += DungeonTilemap.SIZE - 2;
			if (side == 2) y += DungeonTilemap.SIZE - 2;
			alpha(0);
		}

		@Override
		public void update() {
			super.update();
			t += Game.elapsed;
			if (t < 0) return;
			alpha(0.7f * Math.max(0, Math.min(1, Math.min(t * 3, (2.5f - t) * 2))));
			if (t >= 2.5f) killAndErase();
		}
	}

	// ---------------------------------------------------------------- raio na água

	public static int shockPower(int lvl) {
		return Math.min(5, 2 + lvl / 4);
	}

	/** o raio que cai na água eletrifica a poça ligada (paralisa e fere quem está nela, herói incluído) */
	public static void shock(int cell, int power) {
		if (water(cell)) GameScene.add(Blob.seed(cell, power, Electricity.class));
		GasBlast.electricAt(cell);
	}

	/** armadura de metal leva um pouco mais de raio */
	public static float metal(Char ch) {
		if (ch instanceof Hero) {
			Object a = ((Hero) ch).belongings.armor();
			if (a instanceof MailArmor || a instanceof PlateArmor || a instanceof ScaleArmor) return 1.25f;
		}
		return 1f;
	}

	// ---------------------------------------------------------------- onda move a água

	/** a água das casas atingidas some e reaparece `shift` casas para fora; sem lugar, fica onde estava */
	public static void wave(int center, int radius, int shift) {
		if (lavaFloor()) return;
		Level l = Dungeon.level;
		int w = l.width(), h = l.height(), cx = center % w, cy = center / w;
		ArrayList<int[]> moves = new ArrayList<>();
		for (int dy = -radius; dy <= radius; dy++) {
			for (int dx = -radius; dx <= radius; dx++) {
				int x = cx + dx, y = cy + dy;
				if (x < 0 || y < 0 || x >= w || y >= h || dx * dx + dy * dy > radius * radius + 1) continue;
				int cell = x + y * w;
				if (!l.water[cell] || l.map[cell] != Terrain.WATER) continue;
				float len = (float) Math.sqrt(dx * dx + dy * dy);
				float ux = len == 0 ? 0 : dx / len, uy = len == 0 ? 1 : dy / len;
				moves.add(new int[]{cell, x + Math.round(ux * shift), y + Math.round(uy * shift)});
			}
		}
		if (moves.isEmpty()) return;
		for (int[] m : moves) Level.set(m[0], Terrain.EMPTY);
		ArrayList<Integer> touched = new ArrayList<>();
		for (int[] m : moves) {
			int tx = m[1], ty = m[2], dest = m[0];
			if (tx >= 0 && ty >= 0 && tx < w && ty < h) {
				int t = l.map[tx + ty * w];
				if (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS || t == Terrain.GRASS) dest = tx + ty * w;
			}
			Level.set(dest, Terrain.WATER);
			touched.add(m[0]);
			touched.add(dest);
		}
		for (int c : touched) GameScene.updateMap(c);
		Dungeon.observe();
	}

	// ---------------------------------------------------------------- vapor (fogo + água/gelo)

	/** vapor: nível <+3 só bloqueia a visão; +3 a +6 queima leve; +7 ou mais é denso, queima mais e cega. Em cima de gelo vira neblina gelada (lento). */
	public static abstract class SteamBase extends CountdownBlob {
		abstract int tier();

		@Override
		protected int step(int cell, int value) {
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.isAlive()) touch(ch, cell);
			return value - 1;
		}

		private void touch(Char ch, int cell) {
			if (Blob.volumeAt(cell, Freezing.class) > 0) {
				if (!ch.isImmune(Freezing.class)) Buff.affect(ch, Chill.class, 3f);
				return;
			}
			if (tier() < 2 || ch.isImmune(Burning.class)) return;
			int dmg = tier() == 2 ? Random.IntRange(1, 2) : Random.IntRange(2, 4);
			if (tier() == 3) Buff.prolong(ch, Blindness.class, 2f);
			ch.damage(dmg, this);
			if (!ch.isAlive() && ch == Dungeon.hero) {
				Dungeon.fail(getClass());
				GLog.n("O vapor matou você...");
			}
		}

		@Override
		public void use(BlobEmitter e) {
			super.use(e);
			e.pour(Speck.factory(Speck.STEAM), 0.3f);
		}

		@Override
		public String tileDesc() {
			return tier() == 1 ? "Vapor. Atrapalha a visão." : tier() == 2 ? "Vapor quente. Queima de leve." : "Vapor denso e escaldante. Queima e cega.";
		}
	}

	public static class Steam1 extends SteamBase { @Override int tier() { return 1; } }
	public static class Steam2 extends SteamBase { @Override int tier() { return 2; } }
	public static class Steam3 extends SteamBase { @Override int tier() { return 3; } }

	/** solta vapor pelo nível do ataque; `small` (fogo caindo na água) é um degrau mais fraco e sem área */
	public static void steam(int cell, int lvl, boolean small) {
		Level l = Dungeon.level;
		int tier = lvl >= 7 ? 3 : lvl >= 3 ? 2 : 1;
		if (small) tier = Math.max(1, tier - 1);
		int turns = tier == 3 ? 6 : tier == 2 ? 4 : 3;
		int r = (tier == 3 && !small) ? 1 : 0;
		Class<? extends Blob> type = tier == 3 ? Steam3.class : tier == 2 ? Steam2.class : Steam1.class;
		int w = l.width();
		for (int dy = -r; dy <= r; dy++) {
			for (int dx = -r; dx <= r; dx++) {
				int c = cell + dx + dy * w;
				if (c < 0 || c >= l.length() || l.solid[c]) continue;
				GameScene.add(Blob.seed(c, turns, type));
				//vapor fraco e denso bloqueiam a visão; o médio só queima
				if (tier != 2) GameScene.add(Blob.seed(c, turns, SmokeScreen.class));
			}
		}
		if (l.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.STEAM), 4 + tier * 2);
	}

	// ---------------------------------------------------------------- poças das varinhas

	public static abstract class Puddle extends CountdownBlob {
		abstract void touch(Char ch);

		@Override
		protected int step(int cell, int value) {
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.isAlive() && !ch.flying) touch(ch);
			return value - 1;
		}
	}

	/** Corrosão: a poça fica ácida e corrói quem está nela */
	public static class AcidPuddle extends Puddle {
		@Override
		void touch(Char ch) {
			if (!ch.isImmune(Corrosion.class)) Buff.affect(ch, Corrosion.class).set(3f, 2);
		}

		@Override
		public void use(BlobEmitter e) {
			super.use(e);
			e.pour(Speck.factory(Speck.CORROSION), 0.35f);
		}

		@Override
		public String tileDesc() {
			return "Poça ácida. Corrói quem estiver nela.";
		}
	}

	/** Terra Viva: a poça vira lama e deixa lento */
	public static class MudPuddle extends Puddle {
		@Override
		void touch(Char ch) {
			Buff.prolong(ch, Slow.class, 2f);
		}

		@Override
		public void use(BlobEmitter e) {
			super.use(e);
			//bolhas de lama na água (antes eram pedras caindo do teto o tempo todo, o que parecia um bug)
			e.pour(new com.watabou.noosa.particles.Emitter.Factory() {
				@Override
				public void emit(com.watabou.noosa.particles.Emitter em, int i, float x, float y) {
					if (OLD_LOOK) Speck.factory(Speck.ROCK).emit(em, i, x, y);
					else MudBubble.FACTORY.emit(em, i, x, y);
				}
			}, 0.6f);
		}

		@Override
		public String tileDesc() {
			return "Lama. Quem estiver nela fica lento.";
		}
	}

	/** PRÉVIA: mostra o visual antigo (pedras caindo) para comparar */
	public static boolean OLD_LOOK;

	/** bolha marrom que sobe devagar da poça de lama e some */
	public static class MudBubble extends com.watabou.noosa.particles.PixelParticle {
		public static final com.watabou.noosa.particles.Emitter.Factory FACTORY = new com.watabou.noosa.particles.Emitter.Factory() {
			@Override
			public void emit(com.watabou.noosa.particles.Emitter emitter, int index, float x, float y) {
				((MudBubble) emitter.recycle(MudBubble.class)).reset(x, y);
			}
		};

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			color(com.watabou.utils.ColorMath.random(0x4A3418, 0x7A5A30));
			left = lifespan = Random.Float(0.6f, 0.9f);
			speed.set(0, -Random.Float(2, 5));
			acc.set(0, 0);
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			size(2.5f * (p > 0.5f ? (1 - p) * 2 : 1));
			am = p < 0.4f ? p / 0.4f : 1f;
		}
	}

	/** Regeneração: plantas na poça prendem */
	public static class Vines extends Puddle {
		@Override
		void touch(Char ch) {
			Buff.prolong(ch, Roots.class, 2f);
		}

		@Override
		public void use(BlobEmitter e) {
			super.use(e);
			e.pour(LeafParticle.GENERAL, 0.5f);
		}

		@Override
		public String tileDesc() {
			return "Plantas na água. Prendem quem estiver nelas.";
		}
	}

	private static void puddle(Class<? extends Puddle> type, int center, int r, int turns) {
		for (int c : waterNear(center, r)) GameScene.add(Blob.seed(c, turns, type));
	}

	public static void acid(int center, int lvl) {
		puddle(AcidPuddle.class, center, 2 + lvl / 3, 5 + lvl / 2);
	}

	public static void mud(int center, int lvl) {
		puddle(MudPuddle.class, center, 2 + lvl / 3, 8);
	}

	/** Luz refletida na água: cega os inimigos ao redor da poça */
	public static void reflect(int center, int lvl) {
		ArrayList<Integer> pool = waterNear(center, 1);
		if (pool.isEmpty()) return;
		int r = 2 + lvl / 3;
		for (int c : waterNear(center, r)) {
			if (Random.Int(3) == 0) CellEmitter.center(c).burst(Speck.factory(Speck.LIGHT), 2);
		}
		for (Char ch : new ArrayList<>(Actor.chars())) {
			if (ch == Dungeon.hero || ch.alignment == Char.Alignment.ALLY || !ch.isAlive()) continue;
			if (Dungeon.level.distance(ch.pos, center) <= r) Buff.prolong(ch, Blindness.class, 2f + lvl / 3f);
		}
	}

	/** Regeneração perto da água: a grama cresce mais alta, se espalha um pouco e as plantas na poça prendem */
	public static void regrow(Collection<Integer> cells) {
		Level l = Dungeon.level;
		if (lavaFloor()) return;
		for (int c : new ArrayList<>(cells)) {
			if (waterNear(c, 2).isEmpty()) continue;
			if (l.map[c] == Terrain.GRASS && Random.Int(2) == 0) {
				Level.set(c, Terrain.HIGH_GRASS);
				GameScene.updateMap(c);
			}
			for (int n : PathFinder.NEIGHBOURS4) {
				int nb = c + n;
				if (nb >= 0 && nb < l.length() && (l.map[nb] == Terrain.EMPTY || l.map[nb] == Terrain.EMPTY_DECO)
						&& Actor.findChar(nb) == null && Random.Int(3) == 0) {
					Level.set(nb, Terrain.GRASS);
					GameScene.updateMap(nb);
				}
			}
			for (int w : waterNear(c, 1)) GameScene.add(Blob.seed(w, 6, Vines.class));
		}
	}
}
