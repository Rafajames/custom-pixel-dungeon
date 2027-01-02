package com.qsr.customspd.james;

import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.util.ArrayList;

/**
 * Base das telas do menu dos andares: um pedaço do mapa-múndi, o caminho pontilhado, os pontos
 * (numerados, com cadeado quando fechados) e o herói da classe escolhida andando pelo caminho.
 */
public abstract class MapWnd extends Window {

	/** velocidade do herói no mapa, em pixels da tela do jogo por segundo (igual nos dois níveis) */
	private static final float SPEED = 34;

	protected static final int OPEN = 0xFFE040, DONE = 0x7FA36F, LOCKED = 0x6A6A6A, BOSS = 0xD03030;

	private static final int MASK_STEP = 4;

	/** pedaço do mapa mostrado (pixels do mapa-múndi) e onde ele fica na janela */
	protected float cropX, cropY, mapX, mapY, scale;
	protected float mapW, mapH;

	private SmartTexture shade;
	private Hero hero;
	private final ArrayList<PointF> walk = new ArrayList<>();
	private Callback arrive;

	private ColorBlock[] ring;
	private float ringTime;

	/** tamanho disponível para a janela (em pixels da tela do jogo) */
	protected static int screenW() {
		return (int) (Game.width / (float) PixelScene.defaultZoom) - 8;
	}

	protected static int screenH() {
		return (int) (Game.height / (float) PixelScene.defaultZoom) - 10;
	}

	protected RenderedTextBlock title(String text, int width) {
		RenderedTextBlock t = PixelScene.renderTextBlock(text, 9);
		t.hardlight(TITLE_COLOR);
		t.setPos((width - t.width()) / 2f, 1);
		PixelScene.align(t);
		add(t);
		return t;
	}

	/** põe o recorte do mapa (cx, cy, cw, ch em pixels do mapa) em x, y com a largura e altura dadas */
	protected void map(float cx, float cy, float cw, float ch, float x, float y, float w, float h, boolean smooth) {
		cropX = cx;
		cropY = cy;
		mapX = x;
		mapY = y;
		mapW = w;
		mapH = h;
		scale = w / cw;

		ColorBlock frame = new ColorBlock(w + 2, h + 2, 0xFF6B5A3A);
		frame.x = x - 1;
		frame.y = y - 1;
		add(frame);

		Image map = new Image(Asset.getAssetFilePath(GeneralAsset.JAMES_WORLD_MAP));
		map.texture.filter(smooth ? Texture.LINEAR : Texture.NEAREST, smooth ? Texture.LINEAR : Texture.NEAREST);
		map.frame(map.texture.uvRect(cx, cy, cx + cw, cy + ch));
		map.x = x;
		map.y = y;
		map.scale.set(w / map.width, h / map.height);
		add(map);

		//regiões fechadas ficam escuras
		Pixmap mask = TextureCache.getBitmap(Asset.getAssetFilePath(GeneralAsset.JAMES_WORLD_MASK));
		if (mask != null) {
			Pixmap dark = new Pixmap(mask.getWidth(), mask.getHeight(), Pixmap.Format.RGBA8888);
			boolean any = false;
			for (int py = 0; py < mask.getHeight(); py++) {
				for (int px = 0; px < mask.getWidth(); px++) {
					int c = mask.getPixel(px, py);
					if ((c & 0xFF) == 0) continue;
					int region = ((c >>> 24) & 0xFF) / 40 - 1;
					if (region < 0 || region >= Regions.COUNT || Regions.open(region)) continue;
					dark.drawPixel(px, py, 0x0A0A14C0);
					any = true;
				}
			}
			mask.dispose();
			if (any) {
				shade = new SmartTexture(dark, Texture.LINEAR, Texture.CLAMP, false);
				Image over = new Image(shade);
				over.frame(shade.uvRect(cx / MASK_STEP, cy / MASK_STEP, (cx + cw) / MASK_STEP, (cy + ch) / MASK_STEP));
				over.x = x;
				over.y = y;
				over.scale.set(w / over.width, h / over.height);
				add(over);
			} else {
				dark.dispose();
			}
		}

		add(new PointerArea(x, y, w, h) {
			@Override
			protected void onClick(PointerEvent event) {
				if (!walk.isEmpty()) return;
				PointF p = MapWnd.this.camera.screenToCamera((int) event.current.x, (int) event.current.y);
				onMapClick(p.x, p.y);
			}
		});
	}

	public void onMapClick(float x, float y) {}

	/** ponto do mapa-múndi na janela */
	public PointF at(float[] p) {
		return new PointF(mapX + (p[0] - cropX) * scale, mapY + (p[1] - cropY) * scale);
	}

	protected boolean inside(PointF p) {
		return p.x >= mapX - 0.5f && p.y >= mapY - 0.5f && p.x <= mapX + mapW + 0.5f && p.y <= mapY + mapH + 0.5f;
	}

	/** caminho pontilhado ligando os pontos (pixels do mapa) */
	protected void dots(ArrayList<float[]> pts, boolean lit) {
		float step = 3f, left = 0;
		for (int i = 0; i + 1 < pts.size(); i++) {
			PointF a = at(pts.get(i)), b = at(pts.get(i + 1));
			float len = (float) Math.hypot(b.x - a.x, b.y - a.y);
			for (float d = left; d < len; d += step) {
				PointF p = new PointF(a.x + (b.x - a.x) * d / len, a.y + (b.y - a.y) * d / len);
				if (!inside(p)) continue;
				ColorBlock shadow = new ColorBlock(1.5f, 1.5f, 0xFF1A1408);
				shadow.x = p.x - 0.5f;
				shadow.y = p.y - 0.25f;
				add(shadow);
				ColorBlock dot = new ColorBlock(1, 1, lit ? 0xFFF4E3A0 : 0xFF8A8A8A);
				dot.x = p.x - 0.5f;
				dot.y = p.y - 0.5f;
				add(dot);
			}
			left = (left + step - len % step) % step;
		}
	}

	/** ponto numerado; locked põe o cadeado do jogo, boss a caveira */
	protected void node(float[] where, int color, String label, boolean locked, boolean boss) {
		PointF p = at(where);
		ColorBlock edge = new ColorBlock(6, 6, 0xFF1A1408);
		edge.x = p.x - 3;
		edge.y = p.y - 3;
		add(edge);
		ColorBlock fill = new ColorBlock(4, 4, 0xFF000000 | color);
		fill.x = p.x - 2;
		fill.y = p.y - 2;
		add(fill);
		if (boss) {
			Image skull = new Image(Asset.getAssetFilePath(GeneralAsset.BOSS_SKULL));
			skull.x = locked ? p.x - 2 - skull.width : p.x - skull.width / 2f;
			skull.y = p.y - 3 - skull.height;
			add(skull);
		}
		if (locked) {
			Image lock = new Image(Asset.getAssetFilePath(GeneralAsset.BUFF_LOCKED_FLOOR));
			lock.x = p.x + 2;
			lock.y = p.y - 3 - lock.height;
			add(lock);
		}
		if (label != null) {
			RenderedTextBlock t = PixelScene.renderTextBlock(label, 6);
			t.hardlight(locked ? 0xAAAAAA : 0xFFFFFF);
			t.setPos(p.x - t.width() / 2f, p.y + 3.5f);
			PixelScene.align(t);
			add(t);
		}
	}

	/** moldura piscando em volta do ponto escolhido */
	protected void select(float[] where) {
		PointF p = at(where);
		if (ring == null) {
			ring = new ColorBlock[4];
			for (int i = 0; i < 4; i++) {
				ring[i] = new ColorBlock(1, 1, 0xFFFFFFFF);
				add(ring[i]);
			}
		}
		float s = 10, x = p.x - s / 2, y = p.y - s / 2;
		ring[0].size(s, 1); ring[0].x = x; ring[0].y = y;
		ring[1].size(s, 1); ring[1].x = x; ring[1].y = y + s - 1;
		ring[2].size(1, s); ring[2].x = x; ring[2].y = y;
		ring[3].size(1, s); ring[3].x = x + s - 1; ring[3].y = y;
		//o herói fica na frente da moldura
		if (hero != null) bringToFront(hero);
	}

	/** herói pequeno da classe escolhida, de pé no ponto */
	protected void hero(float[] where) {
		hero = new Hero();
		add(hero);
		place(at(where));
	}

	private void place(PointF p) {
		hero.x = p.x - hero.width() / 2f;
		hero.y = p.y - hero.height() + 1;
	}

	/** anda pelos pontos (pixels do mapa) e chama arrive no fim */
	protected void walk(ArrayList<float[]> pts, Callback arrive) {
		walk.clear();
		for (float[] p : pts) walk.add(at(p));
		this.arrive = arrive;
		if (walk.isEmpty()) {
			if (arrive != null) arrive.call();
			return;
		}
		hero.run();
	}

	protected boolean walking() {
		return !walk.isEmpty();
	}

	@Override
	public void update() {
		super.update();
		ringTime += Game.elapsed;
		if (ring != null) for (ColorBlock b : ring) b.alpha(0.4f + 0.6f * (float) Math.abs(Math.sin(ringTime * 3)));
		if (hero == null || walk.isEmpty()) return;
		float left = SPEED * Game.elapsed;
		while (left > 0 && !walk.isEmpty()) {
			PointF feet = new PointF(hero.x + hero.width() / 2f, hero.y + hero.height() - 1);
			PointF to = walk.get(0);
			float dx = to.x - feet.x, dy = to.y - feet.y;
			float d = (float) Math.hypot(dx, dy);
			if (Math.abs(dx) > 0.2f) hero.flipHorizontal = dx < 0;
			if (d <= left) {
				place(to);
				walk.remove(0);
				left -= d;
			} else {
				place(new PointF(feet.x + dx / d * left, feet.y + dy / d * left));
				left = 0;
			}
		}
		if (walk.isEmpty()) {
			hero.stand();
			Callback c = arrive;
			arrive = null;
			if (c != null) c.call();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (shade != null) {
			shade.delete();
			shade = null;
		}
	}

	/** o herói do jogador, com os quadros de parado e correndo do próprio sprite */
	private static class Hero extends MovieClip {

		private final Animation idle, run;
		private static final float SIZE = 0.8f;

		Hero() {
			super(Dungeon.hero.heroClass.spritesheet());
			TextureFilm film = HeroSprite.film(Dungeon.hero.heroClass, Dungeon.hero.tier());
			idle = new Animation(1, true);
			idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);
			run = new Animation(16, true);
			run.frames(film, 2, 3, 4, 5, 6, 7);
			if (HeroArt.is(Dungeon.hero.heroClass)) run.frames(film, 4, 5, 6, 7, 8, 9, 10, 11);
			play(idle);
			scale.set(HD.is(Dungeon.hero.heroClass) ? SIZE / HD.dots() : SIZE);
		}

		void run() {
			play(run);
		}

		void stand() {
			play(idle);
		}
	}
}
