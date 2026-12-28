package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.ConfusionGas;
import com.qsr.customspd.actors.blobs.CorrosiveGas;
import com.qsr.customspd.actors.blobs.ParalyticGas;
import com.qsr.customspd.actors.blobs.StenchGas;
import com.qsr.customspd.actors.buffs.Adrenaline;
import com.qsr.customspd.actors.buffs.ArcaneArmor;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Bless;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.buffs.Levitation;
import com.qsr.customspd.effects.BlobEmitter;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.FloatingText;
import com.qsr.customspd.effects.Pushing;
import com.qsr.customspd.effects.particles.ShadowParticle;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.BuffIndicator;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

import kotlin.Pair;

/**
 * Varinha do Vazio: o buraco que fica aberto no chão alguns turnos, puxando os inimigos de perto
 * uma casa por turno. O do especial implode no último turno. Cada casa guarda os turnos que faltam;
 * raio, dano e implosão de cada buraco ficam em {@link #info}.
 */
public class VoidHole extends CountdownBlob {

	/** casa do centro -> {raio, dano da implosão (0 = não implode)} */
	private final HashMap<Integer, int[]> info = new HashMap<>();

	/** abre (ou renova) um buraco */
	public static void open(int cell, int turns, int radius, int implode) {
		VoidHole h = (VoidHole) Dungeon.level.blobs.get(VoidHole.class);
		if (h != null && h.volume > 0 && h.cur[cell] > 0) h.clear(cell);
		h = Blob.seed(cell, turns, VoidHole.class);
		h.info.put(cell, new int[]{radius, implode});
		GameScene.add(h);
		h.circle(cell);
	}

	// ---------- círculo preto no chão enquanto o buraco está aberto ----------

	private final HashMap<Integer, Circle> circles = new HashMap<>();

	private void circle(int cell) {
		Circle old = circles.get(cell);
		if (old != null && old.alive && old.parent != null) return;
		int[] in = info.get(cell);
		Emitter holder = GameScene.floorEmitter();
		if (holder == null) return;
		Circle c = new Circle(this, cell, in == null ? 1 : in[0]);
		holder.add(c);
		circles.put(cell, c);
	}

	/** buraco preto em pixel art, com a borda roxa; nasce crescendo e some encolhendo */
	public static class Circle extends com.watabou.noosa.Image {
		private final VoidHole hole;
		private final int cell;
		private float grow = 0, t = 0;
		private boolean closing = false;

		Circle(VoidHole hole, int cell, int radius) {
			super(texture(Math.min(30, 6 + 4 * radius)));
			this.hole = hole;
			this.cell = cell;
			origin.set(width / 2f, height / 2f);
			PointF c = DungeonTilemap.tileCenterToWorld(cell);
			x = c.x - width / 2f;
			y = c.y - height / 2f;
			scale.set(0);
		}

		@Override
		public void update() {
			super.update();
			float dt = com.watabou.noosa.Game.elapsed;
			t += dt;
			boolean open = hole.volume > 0 && hole.cur != null && cell < hole.cur.length && hole.cur[cell] > 0
					&& Dungeon.level.blobs.get(VoidHole.class) == hole;
			if (!open) closing = true;
			grow = closing ? grow - dt * 4f : Math.min(1f, grow + dt * 4f);
			if (grow <= 0 && closing) {
				com.watabou.noosa.Group holder = parent;
				killAndErase();
				if (holder != null) holder.kill();
				return;
			}
			float pulse = 1f + 0.04f * (float) Math.sin(t * 6f);
			scale.set(grow * pulse);
			visible = Dungeon.level.heroFOV[cell];
		}

		@Override
		public void kill() {
			super.kill();
			if (hole.circles.get(cell) == this) hole.circles.remove(cell);
		}

		private static com.watabou.gltextures.SmartTexture texture(int r) {
			int size = 2 * r + 1;
			com.watabou.gltextures.SmartTexture tx = com.watabou.gltextures.TextureCache.create("james_void_hole_" + r, size, size);
			com.badlogic.gdx.graphics.Pixmap pm = tx.bitmap;
			if ((pm.getPixel(r, r) & 0xFF) == 0) {
				for (int py = 0; py < size; py++) {
					for (int px = 0; px < size; px++) {
						float d = (float) Math.sqrt((px - r) * (px - r) + (py - r) * (py - r));
						int col;
						if (d > r + 0.3f) col = 0;
						else if (d > r - 1f) col = 0x5A2D8FC8;   //borda roxa
						else if (d > r - 2.5f) col = 0x2A1646EE; //roxo escuro
						else col = 0x050208FA;                   //vazio
						pm.drawPixel(px, py, col);
					}
				}
				tx.bitmap(pm);
			}
			tx.filter(com.watabou.glwrap.Texture.NEAREST, com.watabou.glwrap.Texture.NEAREST);
			return tx;
		}
	}

	@Override
	protected int step(int cell, int value) {
		int[] in = info.get(cell);
		int radius = in == null ? 1 : in[0];
		ArrayList<Char> near = Hit.enemiesNear(cell, radius);
		pull(near, cell, 1);
		swallowGas(cell, radius);
		int left = value - 1;
		if (left <= 0) {
			if (in != null && in[1] > 0) implode(cell, radius, in[1]);
			info.remove(cell);
		}
		return left;
	}

	/** no fim do especial: o buraco fecha de uma vez e fere quem está perto, mais forte quanto mais gente */
	private void implode(int cell, int radius, int dmg) {
		ArrayList<Char> near = Hit.enemiesNear(cell, Math.max(1, radius / 2));
		if (Dungeon.level.heroFOV[cell]) {
			CellEmitter.center(cell).burst(ShadowParticle.CURSE, 20);
			suck(cell, radius, 40);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			Camera.main.shake(2f, 0.3f);
		}
		int bonus = Math.min(4, Math.max(0, near.size() - 1));
		for (Char ch : near) {
			ch.damage(Math.round(dmg * (1f + 0.25f * bonus)), this);
			if (ch.sprite != null && ch.isAlive()) ch.sprite.flash();
		}
	}

	// ---------- usados pela varinha ----------

	/** o vazio arranca cadeados: porta trancada (de ferro) no alvo ou colada nele, e baú dourado no alvo. Cristal e saída do chefe não. */
	public static boolean breakLocks(int cell) {
		com.qsr.customspd.levels.Level l = Dungeon.level;
		if (cell < 0 || cell >= l.length()) return false;
		boolean broke = false, door = false;
		if (l.map[cell] == com.qsr.customspd.levels.Terrain.LOCKED_DOOR) door = true;
		//o tiro para na casa antes da porta: arranca a porta trancada colada no alvo
		for (int n : new int[]{0, -1, 1, -l.width(), l.width()}) {
			int c = cell + n;
			if (c < 0 || c >= l.length() || l.map[c] != com.qsr.customspd.levels.Terrain.LOCKED_DOOR) continue;
			//o vazio engole a porta: fica só a passagem
			com.qsr.customspd.levels.Level.set(c, com.qsr.customspd.levels.Terrain.EMPTY);
			GameScene.updateMap(c);
			CellEmitter.center(c).burst(ShadowParticle.CURSE, 16);
			broke = true;
		}
		if (broke) {
			Dungeon.observe();
			GameScene.updateFog();
		}
		com.qsr.customspd.items.Heap heap = l.heaps.get(cell);
		if (heap != null && heap.type == com.qsr.customspd.items.Heap.Type.LOCKED_CHEST) {
			//o vazio engole o baú: ficam só os itens no chão
			heap.type = com.qsr.customspd.items.Heap.Type.HEAP;
			if (heap.sprite != null) heap.sprite.view(heap).place(cell);
			broke = true;
		}
		if (broke) {
			CellEmitter.center(cell).burst(ShadowParticle.CURSE, 16);
			suck(cell, 1f, 20);
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			com.qsr.customspd.utils.GLog.i(Tr.t("The void swallows the lock."));
		}
		return door;
	}

	/** engole os gases venenosos à vista (tóxico, corrosivo, paralisante, de confusão e fedor): a nuvem corre para o buraco */
	public static int swallowGas(int center, int radius) {
		ArrayList<Integer> cloud = GasBlast.cloudInSight(center, radius);
		if (cloud.isEmpty()) return 0;
		//as fumacinhas são sorteadas antes de o gás sumir, para terem a cor dele
		final ArrayList<int[]> puffs = new ArrayList<>();
		int each = Math.max(1, Math.min(3, 110 / cloud.size()));
		for (int cell : cloud) {
			if (!Dungeon.level.heroFOV[cell]) continue;
			int color = gasColor(cell);
			for (int i = 0; i < each; i++) puffs.add(new int[]{cell, color});
		}
		GasBlast.clearPuffs();
		GasBlast.remove(cloud);
		if (puffs.isEmpty()) return cloud.size();
		Collections.shuffle(puffs);
		final PointF c = DungeonTilemap.tileCenterToWorld(center);
		CellEmitter.center(center).burst(new Emitter.Factory() {
			@Override
			public void emit(Emitter e, int index, float x, float y) {
				int[] p = puffs.get(index % puffs.size());
				PointF from = DungeonTilemap.tileCenterToWorld(p[0]);
				((GasPuff) e.recycle(GasPuff.class)).reset(from.x + Random.Float(-8, 8), from.y + Random.Float(-8, 8), c.x, c.y, p[1]);
			}
		}, Math.min(150, puffs.size()));
		Sample.INSTANCE.play(Assets.Sounds.GAS);
		return cloud.size();
	}

	/** dano a mais pelo gás sugado: 2% por casa de gás, até +30% (15 casas; limite escolhido pelo James) */
	public static float gasPower(int cells) {
		return 1f + Math.min(0.3f, 0.02f * cells);
	}

	/** suga o gás e devolve por quanto multiplicar o dano do ataque; mostra o aumento em cima do buraco */
	public static float feed(int center, int radius) {
		float power = gasPower(swallowGas(center, radius));
		if (power > 1f && Dungeon.level.heroFOV[center]) {
			PointF c = DungeonTilemap.tileCenterToWorld(center);
			FloatingText.show(c.x, c.y - DungeonTilemap.SIZE * 1.5f, Tr.t("gas") + " +" + Math.round((power - 1f) * 100) + "%", 0x50FF60);
		}
		return power;
	}

	/** as mesmas cores das nuvens do jogo (Speck) */
	private static int gasColor(int cell) {
		if (Blob.volumeAt(cell, CorrosiveGas.class) > 0) return 0xD59A55;
		if (Blob.volumeAt(cell, ParalyticGas.class) > 0) return 0xFFFF66;
		if (Blob.volumeAt(cell, ConfusionGas.class) > 0) return Random.Int(0x1000000) | 0x000080;
		if (Blob.volumeAt(cell, StenchGas.class) > 0) return 0x003300;
		return 0x50FF60;
	}

	/** puxa para o centro, os de perto primeiro; devolve quem se mexeu */
	public static ArrayList<Char> pull(ArrayList<Char> chars, final int center, int steps) {
		Collections.sort(chars, new Comparator<Char>() {
			@Override
			public int compare(Char a, Char b) {
				return Float.compare(Dungeon.level.trueDistance(a.pos, center), Dungeon.level.trueDistance(b.pos, center));
			}
		});
		ArrayList<Char> moved = new ArrayList<>();
		int w = Dungeon.level.width();
		for (Char ch : chars) {
			if (!ch.isAlive() || ch.rooted || Char.hasProp(ch, Char.Property.IMMOVABLE)) continue;
			int n = Char.hasProp(ch, Char.Property.BOSS) ? steps / 2 : steps;
			int to = ch.pos;
			for (int i = 0; i < n && Dungeon.level.distance(to, center) > 1; i++) {
				int dx = Integer.signum(center % w - to % w), dy = Integer.signum(center / w - to / w);
				int next = best(ch, to, dx, dy);
				if (next == to) break;
				to = next;
			}
			if (to == ch.pos) continue;
			int old = ch.pos;
			ch.pos = to;
			Actor.addDelayed(new Pushing(ch, old, to), -1);
			Dungeon.level.occupyCell(ch);
			moved.add(ch);
		}
		return moved;
	}

	/** passo em direção ao centro; se a diagonal está ocupada, tenta só na horizontal ou na vertical */
	private static int best(Char ch, int from, int dx, int dy) {
		int w = Dungeon.level.width();
		int[] tries = {dx + w * dy, dx, w * dy};
		for (int s : tries) {
			if (s == 0) continue;
			int next = from + s;
			if (free(ch, next)) return next;
		}
		return from;
	}

	private static boolean free(Char ch, int c) {
		return c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c]
				&& Actor.findChar(c) == null
				&& !(Char.hasProp(ch, Char.Property.LARGE) && !Dungeon.level.openSpace[c]);
	}

	/** apaga a magia boa do inimigo e o marca para não ganhar outra por alguns turnos */
	public static void erase(Char ch, float turns) {
		if (!ch.isAlive()) return;
		boolean any = strip(ch);
		Buff.prolong(ch, Mark.class, turns);
		if (any && ch.sprite != null) {
			ch.sprite.emitter().burst(ShadowParticle.UP, 8);
			ch.sprite.showStatus(0x9933BB, Tr.t("magic erased"));
		}
	}

	@SuppressWarnings("unchecked")
	private static final Class<? extends Buff>[] MAGIC = new Class[]{
			Invisibility.class, Haste.class, Adrenaline.class, Bless.class,
			Barrier.class, ArcaneArmor.class, Levitation.class
	};

	private static boolean strip(Char ch) {
		boolean any = false;
		for (Class<? extends Buff> k : MAGIC) {
			for (Buff b : ch.buffs(k)) {
				b.detach();
				any = true;
			}
		}
		if (any && ch.invisible > 0 && ch.buff(Invisibility.class) == null) ch.invisible = 0;
		return any;
	}

	/** marca do vazio: enquanto dura, o inimigo não segura escudo, pressa, invisibilidade e afins */
	public static class Mark extends FlavourBuff {
		{ type = buffType.NEGATIVE; announced = true; }

		@Override
		public boolean act() {
			strip(target);
			return super.act();
		}

		@Override public Pair<Asset, Asset> icon() { return BuffIndicator.CORRUPT; }
		@Override public String name() { return Tr.t("Mark of the void"); }
		@Override public String desc() { return Tr.t("The void erased this creature's magic: it can't keep shields, haste, blessings or invisibility."); }
	}

	// ---------- visual (fumaça de sombra do Shattered, girando para dentro) ----------

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter);
		//cena nova (andar carregado): redesenha os círculos dos buracos abertos
		circles.clear();
		for (Integer c : new ArrayList<>(info.keySet())) if (cur != null && cur[c] > 0) circle(c);
		emitter.pour(new Emitter.Factory() {
			@Override
			public void emit(Emitter e, int index, float x, float y) {
				int w = Dungeon.level.width();
				int c = (int) (x / DungeonTilemap.SIZE) + (int) (y / DungeonTilemap.SIZE) * w;
				int[] in = info.get(c);
				float r = (in == null ? 1 : Math.min(3, in[0])) * DungeonTilemap.SIZE;
				PointF ctr = DungeonTilemap.tileCenterToWorld(c);
				if (index % 3 == 0) ((Gust) e.recycle(Gust.class)).reset(ctr.x, ctr.y, r * 1.4f);
				else ((Swirl) e.recycle(Swirl.class)).reset(ctr.x, ctr.y, r);
			}
		}, 0.012f);
	}

	@Override
	public String tileDesc() {
		return Tr.t("A hole in the void pulls in everything nearby.");
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		int[] cells = new int[info.size()], data = new int[info.size() * 2];
		int i = 0;
		for (Integer c : info.keySet()) {
			cells[i] = c;
			data[2 * i] = info.get(c)[0];
			data[2 * i + 1] = info.get(c)[1];
			i++;
		}
		bundle.put("hole_cells", cells);
		bundle.put("hole_data", data);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		info.clear();
		if (!bundle.contains("hole_cells")) return;
		int[] cells = bundle.getIntArray("hole_cells"), data = bundle.getIntArray("hole_data");
		for (int i = 0; i < cells.length; i++) info.put(cells[i], new int[]{data[2 * i], data[2 * i + 1]});
	}

	/** puxão de uma vez só (o acerto da varinha): fumaça que vem de toda a área para o centro */
	public static void suck(int cell, final float radius, int amount) {
		final PointF c = DungeonTilemap.tileCenterToWorld(cell);
		CellEmitter.center(cell).burst(new Emitter.Factory() {
			@Override
			public void emit(Emitter e, int index, float x, float y) {
				if (index % 2 == 0) ((Gust) e.recycle(Gust.class)).reset(c.x, c.y, radius * DungeonTilemap.SIZE * 1.3f);
				else ((Swirl) e.recycle(Swirl.class)).reset(c.x, c.y, radius * DungeonTilemap.SIZE);
			}
		}, amount);
	}

	/** fumacinha do gás (a mesma textura das nuvens) que corre em curva para o buraco e some lá dentro */
	public static class GasPuff extends com.watabou.noosa.Image {
		private float cx, cy, ang, start, turn, left, life;

		public GasPuff() {
			super(com.qsr.customspd.assets.Asset.getAssetFilePath(com.qsr.customspd.assets.GeneralAsset.STEAM));
			origin.set(width / 2f, height / 2f);
		}

		public void reset(float fromX, float fromY, float cx, float cy, int color) {
			revive();
			this.cx = cx;
			this.cy = cy;
			float dx = fromX - cx, dy = fromY - cy;
			start = (float) Math.sqrt(dx * dx + dy * dy);
			ang = (float) Math.atan2(dy, dx);
			turn = Random.Float(0.5f, 1.1f);
			//quem está longe chega depois
			left = life = Random.Float(0.45f, 0.65f) + Math.min(0.6f, start / 200f);
			hardlight(color);
			angle = Random.Float(360);
			angularSpeed = Random.Float(120, 300);
			place(0);
		}

		private void place(float p) {
			//começa devagar e acelera, como sugado
			float dist = start * (1 - p * p), a = ang + turn * p * p;
			x = cx + (float) Math.cos(a) * dist - origin.x;
			y = cy + (float) Math.sin(a) * dist - origin.y;
			scale.set(1.7f - 1.2f * p * p);
			am = 0.6f * Math.min(1f, (1 - p) * 6f);
		}

		@Override
		public void update() {
			super.update();
			left -= com.watabou.noosa.Game.elapsed;
			if (left <= 0) kill();
			else place(1 - left / life);
		}
	}

	/** partícula de sombra do Shattered que gira e cai no centro: roxa por fora, quase preta no meio */
	public static class Swirl extends ShadowParticle {
		private float cx, cy, ang, dist, start, spin, fall;

		public void reset(float cx, float cy, float r) {
			revive();
			this.cx = cx;
			this.cy = cy;
			ang = Random.Float(PointF.PI2);
			start = dist = Random.Float(0.35f, 1f) * r;
			left = lifespan = Random.Float(0.6f, 0.9f);
			fall = dist / lifespan;
			spin = Random.Float(3.5f, 5.5f);
			size = Random.Float(3, 5);
			place();
		}

		private void place() {
			x = cx + (float) Math.cos(ang) * dist;
			y = cy + (float) Math.sin(ang) * dist * 0.8f;
		}

		@Override
		public void update() {
			float dt = com.watabou.noosa.Game.elapsed;
			ang += spin * dt;
			dist = Math.max(0, dist - fall * dt);
			speed.set(0, 0);
			place();
			super.update();
			float p = left / lifespan;
			float k = start > 0 ? dist / start : 0;
			color(com.watabou.utils.ColorMath.interpolate(0x1A0026, 0xB060E0, Math.min(1f, k * 1.2f)));
			am = Math.min(1f, (1 - p) * 4f) * Math.min(1f, p * 3f);
		}
	}

	/** risco de vento claro girando para dentro do buraco (o vazio sugando o ar) */
	public static class Gust extends com.watabou.noosa.particles.PixelParticle {
		private float cx, cy, ang, dist, start, spin, fall, px, py;

		public void reset(float cx, float cy, float r) {
			revive();
			this.cx = cx;
			this.cy = cy;
			ang = Random.Float(PointF.PI2);
			start = dist = Random.Float(0.6f, 1f) * r;
			left = lifespan = Random.Float(0.5f, 0.75f);
			fall = dist / lifespan;
			spin = Random.Float(4f, 6f);
			color(Random.Int(2) == 0 ? 0xE6DDF5 : 0xB9A6DD);
			place();
			px = x;
			py = y;
			size(1, 1);
			am = 0;
		}

		private void place() {
			x = cx + (float) Math.cos(ang) * dist;
			y = cy + (float) Math.sin(ang) * dist * 0.8f;
		}

		@Override
		public void update() {
			float dt = com.watabou.noosa.Game.elapsed;
			px = x;
			py = y;
			ang += spin * dt;
			dist = Math.max(0, dist - fall * dt);
			speed.set(0, 0);
			place();
			super.update();
			float p = left / lifespan, k = start > 0 ? dist / start : 0;
			if (x != px || y != py) angle = (float) Math.toDegrees(Math.atan2(y - py, x - px));
			size(2f + 6f * k, 1);
			am = 0.75f * Math.min(1f, (1 - p) * 4f) * Math.min(1f, p * 3f);
		}
	}
}
