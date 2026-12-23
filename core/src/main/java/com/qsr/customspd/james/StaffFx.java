package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.effects.particles.SparkParticle;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfCorrosion;
import com.qsr.customspd.items.wands.WandOfDisintegration;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfFrost;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.mechanics.ConeAOE;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.nio.ByteOrder;
import java.util.HashSet;
import java.util.List;

/**
 * Disparos próprios do Cajado do Mago (James, 23/12): a varinha dentro do cajado atira um jato desenhado
 * ponto a ponto (StaffArt); a mesma varinha solta continua com o tiro comum.
 */
public class StaffFx extends Image {

	/** estilo do disparo, ou -1 se a varinha está solta ou não tem desenho próprio */
	public static int style(Wand w, boolean special) {
		if (!StaffSpecial.inStaff(w)) return -1;
		if (w instanceof WandOfFireblast) return Elements.blue(w.buffedLvl()) ? StaffArt.BLUE_FIRE : StaffArt.FIRE;
		if (w instanceof WandOfFrost) return StaffArt.MIST;
		if (w instanceof WindWand) return StaffArt.WIND;
		if (w instanceof WandOfCorrosion) return StaffArt.ACID;
		if (w instanceof WandOfDisintegration) return StaffArt.RAY;
		if (w instanceof Staves.Meteor) return StaffArt.METEOR;
		return -1;
	}

	/** dispara do personagem até a casa; false = não é do cajado, usar o tiro comum. `hit` é chamado quando encosta. */
	public static boolean shoot(Wand w, boolean special, int power, Group parent, Char from, int cell, Callback hit) {
		int style = style(w, special);
		if (style < 0 || parent == null) return false;
		Char ch = Actor.findChar(cell);
		PointF to = ch != null && ch.sprite != null ? ch.sprite.destinationCenter() : DungeonTilemap.raisedTileCenterToWorld(cell);
		if (style == StaffArt.METEOR) {
			fall(parent, power, to, to.x < from.sprite.center().x, 0, hit);
			return true;
		}
		PointF c = from.sprite.center();
		float dx = to.x - c.x, dy = to.y - c.y, len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		//sai da ponta do cajado: um pouco à frente do herói, na altura da mão
		float out = Math.min(7f, len / 3);
		beam(parent, style, power, new PointF(c.x + dx / len * out, c.y + dy / len * out - 1), to, hit);
		return true;
	}

	/** meteoro que cai do alto, vindo do lado do herói */
	public static void fall(Group parent, int power, PointF to, boolean left, float delay, Callback hit) {
		StaffFx f = new StaffFx(StaffArt.METEOR, power, new PointF(to.x + (left ? 48 : -48), to.y - 100), to, hit);
		f.wait = delay;
		parent.addToFront(f);
	}

	/** chuva de meteoros: um grande no centro e um menor em cada inimigo da área e em algumas casas vazias */
	public static void rain(Group parent, int center, int radius, int power, boolean left, Callback hit) {
		java.util.ArrayList<Integer> cells = StaffSpecial.area(center, radius), spots = new java.util.ArrayList<>();
		for (int c : cells) {
			Char ch = Actor.findChar(c);
			if (c != center && ch != null && ch != com.qsr.customspd.Dungeon.hero && ch.alignment == Char.Alignment.ENEMY) spots.add(c);
		}
		com.watabou.utils.Random.shuffle(cells);
		for (int c : cells) if (spots.size() < Math.max(6, 2 * radius + 1) && c != center && Actor.findChar(c) == null && !com.qsr.customspd.Dungeon.level.solid[c]) spots.add(c);
		//os menores caem em volta do grande, quase juntos; o golpe vem com o grande
		for (int i = 0; i < spots.size(); i++)
			fall(parent, 1, DungeonTilemap.raisedTileCenterToWorld(spots.get(i)), left, i * 0.09f, null);
		fall(parent, power, DungeonTilemap.raisedTileCenterToWorld(center), left, Math.max(0.25f, spots.size() * 0.06f), hit);
	}

	/** raios e feixes entre dois pontos quaisquer (saltos do raio, alvos do especial) */
	public static void beam(Group parent, int style, int power, PointF from, PointF to, Callback hit) {
		parent.addToFront(new StaffFx(style, power, from, to, hit));
	}

	/** GUARDADO para uso futuro (James, 23/12): o raio novo, em cadeia. Raio e corrupção ficaram com o visual de sempre. */
	public static void chain(Group parent, int power, List<com.qsr.customspd.effects.Lightning.Arc> arcs) {
		for (int i = 0; i < arcs.size(); i++)
			beam(parent, StaffArt.LIGHTNING, i == 0 ? power : 1, arcs.get(i).from(), arcs.get(i).to(), null);
	}

	private static final int SPIKES = 99;

	/** espinhos de lava da Druida: saem dos pés de quem ataca e vão pelo chão até a casa; `hit` vem com a pedra grande */
	public static void spikes(Group parent, int from, int to, Callback hit) {
		spikes(parent, from, to, hit, 0);
	}

	/** kind: 0 lava, 1 gelo, 2 ar, 3 raio (cai do céu) */
	public static void spikes(Group parent, int from, int to, Callback hit, int kind) {
		PointF a = DungeonTilemap.tileCenterToWorld(from), b = DungeonTilemap.tileCenterToWorld(to);
		a.y += 2;
		b.y += 4;
		if (kind == 1) {
			ice(parent, from, to, hit);
			return;
		}
		if (kind == 2) {
			WindWaves.cast(parent, from, to, hit);
			return;
		}
		if (kind == 3) {
			sky(parent, to, hit);
			return;
		}
		parent.addToFront(new StaffFx(SPIKES, kind, a, b, hit));
	}

	/** cone de gelo da Druida: alcance em casas e abertura em graus */
	public static final int ICE_REACH = 5, ICE_ANGLE = 36;

	/** o cone de gelo sai de `from` na direção de `to`, até ICE_REACH ou a parede; devolve as casas que ele congela */
	public static HashSet<Integer> ice(Group parent, int from, int to, Callback hit) {
		Ballistica line = new Ballistica(from, to, Ballistica.WONT_STOP);
		HashSet<Integer> cells = new ConeAOE(line, ICE_REACH, ICE_ANGLE, Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID).cells;
		PointF a = DungeonTilemap.tileCenterToWorld(from), b = DungeonTilemap.tileCenterToWorld(to);
		int free = 0;
		for (int c : line.subPath(1, line.dist)) {
			if (Dungeon.level.solid[c]) break;
			free = c;
			if (Dungeon.level.trueDistance(from, c) >= ICE_REACH) break;
		}
		float len = (float) Math.hypot(b.x - a.x, b.y - a.y);
		float reach = (free == 0 ? 0.5f : Math.min(ICE_REACH, Dungeon.level.trueDistance(from, free)) + 0.5f) * DungeonTilemap.SIZE / len;
		b = new PointF(a.x + (b.x - a.x) * reach, a.y + (b.y - a.y) * reach);
		a.y += 3;
		b.y += 3;
		parent.addToBack(new StaffFx(SPIKES, 4, a, b, null));
		parent.addToFront(new StaffFx(SPIKES, 1, a, b, hit));
		return cells;
	}

	/** até onde o chão crepita em volta do raio, em casas (um pouco menos que a Chuva de Meteoros do cajado) */
	public static final int SHOCK = 3;

	/** raio do céu: o raio amarelo do especial do cajado (Lightning forte), na vertical, e o chão eletrificado em volta */
	public static void sky(Group parent, int cell, Callback hit) {
		PointF ground = DungeonTilemap.tileCenterToWorld(cell);
		Lightning.nextPower = 2;
		parent.addToFront(new Lightning(new PointF(ground.x, ground.y - 120), ground, hit));
		Level l = Dungeon.level;
		int w = l.width(), cx = cell % w, cy = cell / w;
		for (int y = Math.max(0, cy - SHOCK); y <= Math.min(l.height() - 1, cy + SHOCK); y++)
			for (int x = Math.max(0, cx - SHOCK); x <= Math.min(w - 1, cx + SHOCK); x++) {
				int c = x + y * w;
				if ((x - cx) * (x - cx) + (y - cy) * (y - cy) > SHOCK * SHOCK + 1 || l.solid[c] || !l.heroFOV[c]) continue;
				//a mesma faísca, no mesmo ritmo, da eletricidade na água (Electricity.use)
				CellEmitter.get(c).start(SparkParticle.FACTORY, 0.05f, 40);
			}
	}

	/** folga em volta do disparo: a chama sobe bem acima do alvo */
	private static final int SIDE = 34, TOP = 70;
	private static final float STEP = 1 / 30f;

	private final StaffArt art;
	private final Pixmap map;
	private final float arrival;
	private Callback hit;
	private float clock = 0, time = 0, wait = 0;
	private boolean freed = false;

	private StaffFx(int style, int power, PointF from, PointF to, Callback hit) {
		super();
		int x0 = (int) Math.floor(Math.min(from.x, to.x)) - SIDE, y0 = (int) Math.floor(Math.min(from.y, to.y)) - TOP;
		int w = (int) Math.ceil(Math.max(from.x, to.x)) + SIDE - x0, h = (int) Math.ceil(Math.max(from.y, to.y)) + SIDE - y0;
		art = style == SPIKES ? (power == 0 ? new LavaSpikes(w, h, from.x - x0, from.y - y0, to.x - x0, to.y - y0)
				: new ElementArt(w, h, power, from.x - x0, from.y - y0, to.x - x0, to.y - y0))
				: new StaffArt(w, h, style, from.x - x0, from.y - y0, to.x - x0, to.y - y0, power);
		arrival = art.arrival();
		map = new Pixmap(w, h, Pixmap.Format.RGBA8888);
		texture(new SmartTexture(map));
		x = x0;
		y = y0;
		this.hit = hit;
	}

	@Override
	public void update() {
		super.update();
		if (wait > 0) {
			wait -= Game.elapsed;
			return;
		}
		time += Game.elapsed;
		clock = Math.min(clock + Game.elapsed, 0.2f);
		boolean changed = false;
		while (clock >= STEP - 0.0001f) {
			clock -= STEP;
			art.step(STEP);
			changed = true;
		}
		if (changed) {
			art.paint();
			map.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(art.px);
			texture.bitmap(map);
		}
		if (hit != null && time >= arrival) {
			Callback c = hit;
			hit = null;
			c.call();
		}
		if (art.done()) {
			killAndErase();
			destroy();
		}
	}

	/** a imagem é só deste disparo: devolve a memória quando acaba (ou quando a tela fecha) */
	@Override
	public void destroy() {
		super.destroy();
		if (freed) return;
		freed = true;
		texture.delete();
	}
}
