package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfCorrosion;
import com.qsr.customspd.items.wands.WandOfCorruption;
import com.qsr.customspd.items.wands.WandOfDisintegration;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfFrost;
import com.qsr.customspd.items.wands.WandOfLightning;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.nio.ByteOrder;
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
		if (w instanceof WandOfLightning || w instanceof Staves.Storm) return StaffArt.LIGHTNING;
		if (w instanceof WandOfCorrosion) return StaffArt.ACID;
		if (w instanceof WandOfDisintegration) return StaffArt.RAY;
		if (w instanceof Staves.Meteor) return StaffArt.METEOR;
		if (w instanceof WandOfCorruption) return StaffArt.SHADOW;
		return -1;
	}

	/** dispara do personagem até a casa; false = não é do cajado, usar o tiro comum. `hit` é chamado quando encosta. */
	public static boolean shoot(Wand w, boolean special, int power, Group parent, Char from, int cell, Callback hit) {
		int style = style(w, special);
		if (style < 0 || parent == null) return false;
		Char ch = Actor.findChar(cell);
		PointF to = ch != null && ch.sprite != null ? ch.sprite.destinationCenter() : DungeonTilemap.raisedTileCenterToWorld(cell);
		PointF c = from.sprite.center();
		float dx = to.x - c.x, dy = to.y - c.y, len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
		//sai da ponta do cajado: um pouco à frente do herói, na altura da mão
		float out = Math.min(7f, len / 3);
		beam(parent, style, power, new PointF(c.x + dx / len * out, c.y + dy / len * out - 1), to, hit);
		return true;
	}

	/** raios e feixes entre dois pontos quaisquer (saltos do raio, alvos do especial) */
	public static void beam(Group parent, int style, int power, PointF from, PointF to, Callback hit) {
		parent.addToFront(new StaffFx(style, power, from, to, hit));
	}

	/** cadeia de raios já calculada pela varinha */
	public static void chain(Group parent, int power, List<com.qsr.customspd.effects.Lightning.Arc> arcs) {
		for (int i = 0; i < arcs.size(); i++)
			beam(parent, StaffArt.LIGHTNING, i == 0 ? power : 1, arcs.get(i).from(), arcs.get(i).to(), null);
	}

	/** folga em volta do disparo: a chama sobe bem acima do alvo */
	private static final int SIDE = 34, TOP = 70;
	private static final float STEP = 1 / 30f;

	private final StaffArt art;
	private final Pixmap map;
	private final float arrival;
	private Callback hit;
	private float clock = 0, time = 0;
	private boolean freed = false;

	private StaffFx(int style, int power, PointF from, PointF to, Callback hit) {
		super();
		int x0 = (int) Math.floor(Math.min(from.x, to.x)) - SIDE, y0 = (int) Math.floor(Math.min(from.y, to.y)) - TOP;
		int w = (int) Math.ceil(Math.max(from.x, to.x)) + SIDE - x0, h = (int) Math.ceil(Math.max(from.y, to.y)) + SIDE - y0;
		art = new StaffArt(w, h, style, from.x - x0, from.y - y0, to.x - x0, to.y - y0, power);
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
