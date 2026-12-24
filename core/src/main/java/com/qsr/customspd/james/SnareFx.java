package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.ArrayList;

/**
 * Desenho de quem ficou preso (Snare). Uma parte vai atrás do inimigo e outra na frente. As imagens nascem no primeiro
 * update, que é da linha da tela: criar textura na linha dos turnos fecha o jogo. Folhas: tools/make_prender.py.
 */
class SnareFx extends Group {

	private static final int VENOM = 0xB9D432;
	private static final int VW = 20, VH = 10, TW = 16, TH = 9;
	private static final float GROW = 0.45f, SHRINK = 0.3f, FLY = 0.35f, CREEP = 0.5f;
	/** o inimigo pisa na armadilha aberta e só depois ela fecha */
	private static final float STEP = 0.2f, SNAP = 0.27f;

	/** as metades de um mesmo efeito andam juntas */
	private final boolean back;
	private final Snare.Held held;
	private final BearTrap trap;
	private final int cell, kind;
	private final ArrayList<Image> parts = new ArrayList<>();
	private float time = 0, end = -1, drip = 0;
	private boolean built = false, shut = false;

	private SnareFx(Snare.Held held, BearTrap trap, int cell, boolean back) {
		this.held = held;
		this.trap = trap;
		this.cell = cell;
		this.back = back;
		kind = held == null ? Snare.TRAP : held.kind;
	}

	/** o inimigo acabou de ser preso (ou a tela abriu com ele preso) */
	static void hold(Snare.Held held) {
		CharSprite s = held.target.sprite;
		if (s == null || s.parent == null) return;
		if (held.kind == Snare.VINES || held.kind == Snare.TRAP) s.parent.addToBack(new SnareFx(held, null, held.target.pos, true));
		s.parent.add(new SnareFx(held, null, held.target.pos, false));
	}

	/** a armadilha sobe do chão e espera aberta */
	static void lay(BearTrap trap, int cell) {
		CharSprite s = trap.target.sprite;
		if (s != null && s.parent != null) s.parent.addToBack(new SnareFx(null, trap, cell, true));
	}

	/** gotas de veneno que espirram a cada golpe da Caçadora */
	static void drops(Char enemy) {
		if (enemy.sprite == null || !enemy.sprite.visible) return;
		PointF c = enemy.sprite.center();
		for (int i = 0; i < 4; i++)
			Fx.dot(c.x + Random.Float(-3, 3), c.y + Random.Float(-3, 2), Random.Float(-18, 18), Random.Float(4, 22), VENOM, 1.5f, 0.35f);
	}

	private Image sheet(String file) {
		Image i = new Image(file);
		parts.add(i);
		add(i);
		return i;
	}

	private void build(CharSprite s) {
		built = true;
		if (kind == Snare.VINES) {
			int n = Math.max(1, Math.round(s.width() / 18f));
			for (int i = 0; i < n; i++) sheet("effects/james_vines.png");
		} else if (kind == Snare.TRAP) {
			sheet("effects/james_bear_trap.png");
		} else if (kind == Snare.SHIELD) {
			Bubble b = new Bubble((float) Math.hypot(s.width() / 2f, s.height() / 2f));
			parts.add(b);
			add(b);
			if (Dungeon.hero != null && Dungeon.hero.sprite != null && Dungeon.hero.buff(com.qsr.customspd.actors.buffs.Barrier.class) == null)
				Dungeon.hero.sprite.giveShield();
		} else {
			Image i = new Image();
			parts.add(i);
			add(i);
		}
	}

	@Override
	public void update() {
		super.update();
		CharSprite s = held == null || held.target == null ? null : held.target.sprite;
		if (held != null && (s == null || s.parent == null)) {
			killAndErase();
			return;
		}
		//espera o inimigo chegar na casa para fechar
		if (time == 0 && held != null && s.isMoving) return;
		if (!built) {
			build(s);
			if (held != null && !back && kind != Snare.TRAP) Snare.sound(kind);
		}
		time += Game.elapsed;
		boolean over = held == null ? !trap.armed(cell) : !held.target.isAlive() || held.target.buff(Snare.Held.class) != held;
		if (over && end < 0) end = time;
		boolean gone;
		if (held == null) gone = open();
		else if (kind == Snare.VINES) gone = vines(s);
		else if (kind == Snare.TRAP) gone = shut(s);
		else if (kind == Snare.SHIELD) gone = bubble(s);
		else gone = venom(s);
		if (gone) killAndErase();
	}

	private static void frame(Image i, int col, int row, int w, int h) {
		i.frame(i.texture.uvRect(col * w, row * h, (col + 1) * w, (row + 1) * h));
	}

	private boolean vines(CharSprite s) {
		int f;
		if (end >= 0) {
			f = 5 - (int) ((time - end) / SHRINK * 6);
			if (f < 0) return true;
		} else {
			f = time < GROW ? (int) (time / GROW * 6) : 5 + (int) ((time - GROW) / 0.45f) % 2;
		}
		int n = parts.size();
		for (int i = 0; i < n; i++) {
			Image v = parts.get(i);
			frame(v, f, back ? 1 : 0, VW, VH);
			v.x = Math.round(s.x + s.width() / 2f - VW / 2f + (i - (n - 1) / 2f) * 16);
			v.y = Math.round(s.y + s.height()) - VH + 1;
			v.visible = s.visible;
		}
		return false;
	}

	/** armadilha no chão, por baixo de todos */
	private boolean open() {
		if (end >= 0 && time - end > 0.3f) return true;
		//quem pisou: a armadilha aberta some quando a fechada aparece
		Char ch = com.qsr.customspd.actors.Actor.findChar(cell);
		Snare.Held h = ch == null ? null : ch.buff(Snare.Held.class);
		if (end >= 0 && h != null && ch.sprite != null) {
			if (!ch.sprite.isMoving) return true;
			end = time;
		}
		Image t = parts.get(0);
		frame(t, end >= 0 && h == null ? 1 : Math.min(3, (int) (time / 0.07f)), 0, TW, TH);
		place(t, cell);
		t.visible = Dungeon.level.heroFOV[cell];
		return false;
	}

	private static void place(Image t, int cell) {
		PointF p = DungeonTilemap.tileToWorld(cell);
		t.x = p.x + (DungeonTilemap.SIZE - TW) / 2f;
		t.y = p.y + DungeonTilemap.SIZE - 6 - TH + 2;
	}

	private boolean shut(CharSprite s) {
		if (end >= 0 && time - end > 0.25f) return true;
		Image t = parts.get(0);
		boolean closed = time > SNAP && end < 0, open = time < STEP && end < 0;
		//aberta, ela fica toda atrás: o pé aparece em cima do prato
		frame(t, closed ? 5 : open ? 3 : 4, back && !open ? 1 : 0, TW, TH);
		place(t, held.target.pos);
		t.x = Math.round(s.x + s.width() / 2f - TW / 2f);
		t.visible = s.visible && (back || !open);
		if (closed && !shut) {
			shut = true;
			if (!back) Snare.sound(kind);
			if (!back && s.visible) {
				Camera.main.shake(1.5f, 0.15f);
				Fx.sparks(new PointF(t.x + TW / 2f, t.y + 3), 5);
			}
		}
		return false;
	}

	/** a bolha sai do Mago, voa até o inimigo e fecha em volta dele */
	private boolean bubble(CharSprite s) {
		Bubble b = (Bubble) parts.get(0);
		PointF to = s.center();
		float k = Math.min(1f, time / FLY);
		k = k * k * (3 - 2 * k);
		CharSprite h = Dungeon.hero == null ? null : Dungeon.hero.sprite;
		PointF from = h == null ? to : h.center();
		float grow = 1f;
		if (time > FLY && time < FLY + 0.25f) grow += 0.18f * (float) Math.sin((time - FLY) / 0.25f * Math.PI);
		if (end >= 0) {
			float out = (time - end) / 0.3f;
			if (out >= 1) return true;
			grow += out * 0.5f;
			b.fade(1 - out);
		}
		b.size(grow);
		b.point(from.x + (to.x - from.x) * k, from.y + (to.y - from.y) * k);
		b.visible = s.visible;
		return false;
	}

	/** o veneno sobe pelo corpo, que fica duro e pingando */
	private boolean venom(CharSprite s) {
		float k = Math.min(1f, time / CREEP);
		float fade = end < 0 ? 1f : 1 - (time - end) / 0.3f;
		if (fade <= 0) return true;
		Image c = parts.get(0);
		c.copy(s);
		RectF f = s.frame();
		c.frame(new RectF(f.left, f.bottom - (f.bottom - f.top) * k, f.right, f.bottom));
		c.flipHorizontal = s.flipHorizontal;
		c.scale.set(s.scale);
		c.x = s.x;
		c.y = s.y + s.height() * (1 - k);
		c.visible = s.visible;
		c.tint((VENOM >> 16) / 255f, (VENOM >> 8 & 0xFF) / 255f, (VENOM & 0xFF) / 255f, 0.55f);
		c.alpha(fade);
		if (s.visible && end < 0 && (drip -= Game.elapsed) <= 0) {
			drip = 0.18f;
			Fx.dot(s.x + Random.Float(2, s.width() - 2), s.y + s.height() * Random.Float(0.35f, 0.8f), 0, 12, VENOM, 1.5f, 0.5f);
		}
		return false;
	}

	/** a mesma bolha do escudo do Shattered (ShieldHalo), em duas camadas para parecer fechada */
	private static class Bubble extends Halo {

		private final float full;
		private float strength = 1f;

		Bubble(float radius) {
			super(radius, 0xBBAACC, 1f);
			full = radius;
			fade(1f);
		}

		void fade(float k) {
			strength = k;
			am = -0.33f * strength;
			aa = 0.33f * strength;
		}

		void size(float k) {
			radius(full * k);
		}

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			super.draw();
			Blending.setNormalMode();
		}
	}
}
