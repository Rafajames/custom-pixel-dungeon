package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.util.List;

/**
 * Desenhos da Druida em forma de grama (James 26/12): os galhos do rastro e o Espinheiro, em que as vinhas saem do chão em
 * volta do alvo e se enrolam nos inimigos. Vinhas = as mesmas que ela já usa para prender (james_vines, aprovadas em 24/12) e os
 * tentáculos do Rot Lasher. As imagens nascem no primeiro update, que é da linha da tela.
 */
class GrassFx extends Group {

	private static final int BRANCH = 0, TENTACLE = 1, WRAP = 2;
	private static final float GROW = 0.3f, SINK = 0.25f, STAND = 0.75f, STEP = 0.07f;

	private final int kind, cell;
	private final Char who;
	private final boolean back;
	private final Callback hit;
	private float time, end = -1;
	private Image art;

	private GrassFx(int kind, int cell, Char who, boolean back, float delay, Callback hit) {
		this.kind = kind;
		this.cell = cell;
		this.who = who;
		this.back = back;
		this.hit = hit;
		time = -delay;
	}

	/** galhos numa casa do rastro; somem quando o rastro acaba */
	static void branch(Group parent, int cell) {
		if (parent != null) parent.addToBack(new GrassFx(BRANCH, cell, null, true, 0, null));
	}

	/** vinhas enroladas num inimigo enquanto ele estiver preso */
	static void wrap(Char ch) {
		if (ch.sprite == null || ch.sprite.parent == null) return;
		ch.sprite.parent.addToBack(new GrassFx(WRAP, ch.pos, ch, true, 0, null));
		ch.sprite.parent.add(new GrassFx(WRAP, ch.pos, ch, false, 0, null));
	}

	/** o Espinheiro: `hit` vem quando as vinhas do centro acabam de subir */
	static void thicket(Group parent, int center, List<Integer> cells, Callback hit) {
		for (int c : cells) {
			float delay = STEP * Dungeon.level.trueDistance(center, c);
			Char ch = Actor.findChar(c);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch.sprite != null) {
				parent.addToBack(new GrassFx(WRAP, c, ch, true, delay, null));
				parent.add(new GrassFx(WRAP, c, ch, false, delay, null));
			} else if (ch == null && (c == center || (c * 7 + c / Dungeon.level.width() * 3) % 5 < 3)) {
				parent.addToBack(new GrassFx(TENTACLE, c, null, true, delay, null));
			}
		}
		//um só avisa a hora do dano, mesmo com o centro ocupado
		parent.add(new GrassFx(-1, center, null, false, 0, hit));
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (kind == -1) {
			if (time < GROW + STEP) return;
			killAndErase();
			Camera.main.shake(2f, 0.3f);
			hit.call();
			return;
		}
		if (time < 0) return;
		CharSprite s = who == null ? null : who.sprite;
		if (who != null && (s == null || s.parent == null)) {
			killAndErase();
			return;
		}
		if (art == null) {
			art = new Image(kind == BRANCH ? "effects/james_thorns.png" : kind == TENTACLE ? "sprites/chars/rot_lasher.png" : "effects/james_vines.png");
			add(art);
			if (kind != BRANCH && Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(LeafParticle.GENERAL, 3);
		}
		if (end < 0 && over()) end = time;
		float up = end < 0 ? Math.min(1, time / GROW) : 1 - (time - end) / SINK;
		if (up <= 0) {
			killAndErase();
			return;
		}
		PointF p = DungeonTilemap.tileToWorld(cell);
		if (kind == BRANCH) {
			frame(Math.min(3, (int) (up * 4)), 0, 16, 10);
			art.x = p.x;
			art.y = p.y + 4;
			art.visible = Dungeon.level.heroFOV[cell];
		} else if (kind == TENTACLE) {
			//sobe do chão: só a parte de cima aparece até acabar de crescer
			int f = up < 1 ? 0 : (int) (time / 0.12f) % 4, tall = Math.max(1, Math.round(16 * up));
			f = f == 3 ? 1 : f;
			art.frame(art.texture.uvRect(f * 12, 0, f * 12 + 12, tall));
			art.x = p.x + 2;
			art.y = p.y + 14 - tall;
			art.visible = Dungeon.level.heroFOV[cell];
		} else {
			int f = up < 1 ? Math.min(5, (int) (up * 6)) : 5 + (int) (time / 0.45f) % 2;
			frame(f, back ? 1 : 0, 20, 10);
			art.x = Math.round(s.x + s.width() / 2f - 10);
			art.y = Math.round(s.y + s.height()) - 9;
			art.visible = s.visible;
		}
	}

	private void frame(int col, int row, int w, int h) {
		art.frame(art.texture.uvRect(col * w, row * h, (col + 1) * w, (row + 1) * h));
	}

	private boolean over() {
		if (kind == BRANCH) return time > 0.2f && Blob.volumeAt(cell, Thorns.class) <= 0;
		if (kind == TENTACLE) return time > GROW + STAND;
		//o inimigo só fica preso depois do dano, que chega um instante depois das vinhas
		return !who.isAlive() || time > 2 * GROW + STAND && who.buff(Roots.class) == null;
	}

	static void sound() {
		Sample.INSTANCE.play(Assets.Sounds.PLANT);
	}
}
