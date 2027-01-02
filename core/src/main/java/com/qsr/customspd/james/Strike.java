package com.qsr.customspd.james;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.rings.RingOfForce;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.Crossbow;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.items.weapon.missiles.darts.Dart;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.HashMap;

/**
 * Ataque próprio de cada arma, com o corpo inteiro (James, 29/12). Atacar de novo em seguida, sem sair do lugar, faz o
 * próximo golpe do combo, até o quinto. Só o desenho muda: dano e tempo do turno são os de sempre, e o dano sai no quadro
 * do contato; o fim do golpe toca enquanto o jogo já segue. Sem desenho para a arma, vale o ataque antigo.
 * Os quadros vêm de tools/visualizador (exporta.js), em assets/strikes: corpo sem braços por herói e o resto por arma.
 * Nos heróis detalhados (HeroArt.FINE) vêm de tools/herois/gera.py, em strikes/detalhe, com o dobro de pontos: cinco
 * camadas, na ordem: atrás do corpo, corpo, entre o corpo e a cabeça, cabeça e na frente de tudo.
 */
public class Strike extends Image {

	public static boolean ON = true;

	/** casa do corpo na folha e onde fica o canto do herói nela; poses por linha (iguais em exporta.js) */
	private static final int CW = 32, CH = 24, CX = 8, CY = 5, PER = 16;
	/** tela do golpe e onde fica o canto do herói nela */
	private static final int W = 104, H = 80, OX = 36, OY = 40, BODY = 16;
	private static final float FRAME = 1 / 24f;
	/** passou disto sem atacar, o combo recomeça */
	private static final float PATIENCE = 4f;

	private static class Frame {
		int pose, time, ox, oy;
		boolean hit, shake, shot;
		/** pontos em grupos de três: x, y, cor */
		byte[] back, front;
		/** só nos detalhados: as três camadas em faixas (x, y, quantos, cor), e a cabeça (de frente ou de nuca) */
		byte[][] layers;
		int hx, hy;
		boolean nape;
	}

	private static class Moves {
		Frame[][] parts;
		int[] colors;
	}

	/** corpo de um herói detalhado em todas as poses: cada desenho começa em at[pose]; os dois últimos são as cabeças */
	private static class Body {
		byte[] data;
		int colors;
		int[] at;
	}

	/** cores do braço do herói, que os golpes detalhados usam pelo número */
	private static final int ARM = 36;

	private static final HashMap<String, Moves> loaded = new HashMap<>();
	private static final HashMap<String, Body> bodies = new HashMap<>();

	private static String lastWeapon = null;
	private static int lastPos = -1, count = 0;
	private static float lastTime = 0;

	private final Hero hero;
	private final Frame[] frames;
	private final int[] colors, px;
	/** pontos por ponto do mundo: 2 nos heróis detalhados; e o tamanho da tela em pontos */
	private final int fine, cw, ch;
	private final Body body;
	private int[] palette;
	private final Pixmap sheet, map;
	private final int tier, poses, stepX;
	private final float stepY;
	/** arremesso ou tiro: o que importa é a hora de soltar */
	public final boolean ranged;
	private final int contact;
	private int at = -1;
	private float left = 0, speed = 1;
	private boolean landed = false, freed = false;
	public boolean over = false;

	/** golpes que chegaram na hora do contato desde que o jogo abriu: usado no teste */
	public static int landings = 0;

	/** quantos golpes seguidos (0 a 4): usado no teste */
	public static int chain() {
		return count;
	}

	private static boolean drawable(Hero hero) {
		return ON && hero.sprite instanceof HeroSprite && hero.sprite.parent != null && (HeroArt.is(hero.heroClass) || hero.heroClass == HeroClass.CLERIC) && !MetaForm.active(hero);
	}

	/** golpe com a arma da mão, ou null se não houver desenho */
	public static Strike melee(Hero hero, int cell) {
		if (!drawable(hero)) return null;
		KindOfWeapon w = hero.belongings.attackingWeapon();
		return create(hero, hand(hero, RingOfForce.fightingUnarmed(hero) ? null : w), cell, false);
	}

	/** o Lutador de mãos vazias, com luva, sai ou manopla tem golpes próprios: briga, boxe (Pugilista) ou chutes (Mestre Marcial) */
	private static String hand(Hero hero, KindOfWeapon w) {
		String name = w == null ? "punho" : name(w);
		if (hero.heroClass != HeroClass.FIGHTER || w != null && !Fists.isGlove(w)) return name;
		return (hero.subClass == HeroSubClass.PUGILIST ? "pugilist_" : hero.subClass == HeroSubClass.MARTIAL ? "martial_" : "fighter_") + name;
	}

	/** só o desenho de um golpe do combo (0 a 4), no tempo pedido: quem chama cuida do dano (Combo Triplo do Lutador) */
	public static Strike show(Hero hero, int cell, int part, float seconds) {
		if (!drawable(hero)) return null;
		Moves m = moves(hand(hero, hero.belongings.attackingWeapon()));
		if (m == null) return null;
		Strike s = new Strike(hero, m, m.parts[part], cell, false);
		float all = 0;
		for (Frame f : s.frames) all += f.time * FRAME;
		s.speed = all / seconds;
		s.landed = true;
		return s;
	}

	/** arremesso, flecha ou virote; null se não houver desenho (a flecha carregada da Caçadora tem o arco dela) */
	public static Strike shot(Hero hero, Item item, int cell) {
		if (!drawable(hero)) return null;
		String name;
		if (item instanceof SpiritBow.SpiritArrow) {
			SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
			if (bow == null || ((SpiritBow.SpiritArrow) item).special()) return null;
			name = name(bow);
		} else if (item instanceof Slingshot.Pebble || item instanceof Slingshot.SeedShot || item instanceof Slingshot.RuneShot) name = "james_slingshot";
		else if (item instanceof Dart) name = hero.belongings.weapon() instanceof Crossbow ? "crossbow" : "dart";
		else if (item instanceof MissileWeapon) name = name(item);
		else return null;
		return create(hero, name, cell, true);
	}

	private static String name(Item item) {
		String path = item.image().getPath();
		return path.substring(path.lastIndexOf('/') + 1).replace(".png", "");
	}

	private static Strike create(Hero hero, String weapon, int cell, boolean ranged) {
		Moves m = moves(weapon);
		if (m == null) return null;
		float now = Actor.now();
		boolean again = weapon.equals(lastWeapon) && hero.pos == lastPos && now >= lastTime && now - lastTime <= PATIENCE;
		count = again ? (count + 1) % m.parts.length : 0;
		lastWeapon = weapon;
		lastPos = hero.pos;
		lastTime = now;
		try {
			return new Strike(hero, m, m.parts[count], cell, ranged);
		} catch (RuntimeException e) {
			Game.reportException(e);
			return null;
		}
	}

	/** lê (uma vez) os quadros de uma arma */
	private static synchronized Moves moves(String weapon) {
		boolean fine = HeroArt.fine();
		String path = (fine ? "strikes/detalhe/" : "strikes/") + weapon + ".bin";
		if (loaded.containsKey(path)) return loaded.get(path);
		Moves m = null;
		com.badlogic.gdx.files.FileHandle file = Gdx.files.internal(path);
		if (file.exists()) {
			byte[] b = file.readBytes();
			int[] p = {1};
			m = new Moves();
			m.parts = new Frame[b[p[0]++]][];
			for (int i = 0; i < m.parts.length; i++) {
				m.parts[i] = new Frame[b[p[0]++] & 0xFF];
				for (int j = 0; j < m.parts[i].length; j++) {
					Frame f = m.parts[i][j] = new Frame();
					f.pose = word(b, p);
					f.time = b[p[0]++];
					f.ox = b[p[0]++];
					f.oy = b[p[0]++];
					int flags = b[p[0]++];
					f.hit = (flags & 1) != 0;
					f.shake = (flags & 2) != 0;
					f.shot = (flags & 4) != 0;
					if (fine) {
						f.nape = (flags & 8) != 0;
						f.hx = b[p[0]++];
						f.hy = b[p[0]++];
						f.layers = new byte[][]{dots(b, p, 4), dots(b, p, 4), dots(b, p, 4)};
					} else {
						f.back = dots(b, p, 3);
						f.front = dots(b, p, 3);
					}
				}
			}
			//as primeiras cores são do herói: manga, sombra da manga e as duas mãos (nos detalhados, 36 do braço)
			int n = b[p[0]++] & 0xFF, own = fine ? ARM : 4;
			m.colors = new int[n + own];
			for (int i = own; i < n + own; i++) m.colors[i] = word(b, p) << 16 | word(b, p);
		}
		loaded.put(path, m);
		return m;
	}

	private static synchronized Body body(String name) {
		Body o = bodies.get(name);
		if (o != null) return o;
		o = new Body();
		byte[] b = o.data = Gdx.files.internal("strikes/detalhe/heroi_" + name).readBytes();
		o.colors = b[1] & 0xFF;
		int[] p = {2 + 8 * (o.colors * 3 + ARM * 4)};
		o.at = new int[word(b, p) + 2];
		for (int i = 0; i < o.at.length; i++) {
			o.at[i] = p[0];
			p[0] += 4 + (b[p[0] + 2] & 0xFF) * (b[p[0] + 3] & 0xFF);
		}
		bodies.put(name, o);
		return o;
	}

	private static int word(byte[] b, int[] p) {
		int v = (b[p[0]] & 0xFF) << 8 | b[p[0] + 1] & 0xFF;
		p[0] += 2;
		return v;
	}

	private static byte[] dots(byte[] b, int[] p, int size) {
		int n = word(b, p) * size;
		byte[] d = Arrays.copyOfRange(b, p[0], p[0] + n);
		p[0] += n;
		return d;
	}

	private Strike(Hero hero, Moves m, Frame[] frames, int cell, boolean ranged) {
		super();
		this.hero = hero;
		this.frames = frames;
		this.ranged = ranged;
		String path = hero.heroClass.spritesheet();
		String file = path.substring(path.lastIndexOf('/') + 1);
		tier = Math.min(7, hero.tier());
		colors = m.colors.clone();
		fine = HeroArt.fine() ? 2 : 1;
		cw = W * fine;
		ch = H * fine;
		px = new int[cw * ch];
		if (fine > 1) {
			sheet = null;
			poses = 0;
			body = body(file.replace(".png", ".bin"));
			byte[] b = body.data;
			palette = new int[body.colors + 1];
			for (int i = 0, p = 2 + tier * body.colors * 3; i < body.colors; i++, p += 3)
				palette[i + 1] = (b[p] & 0xFF) << 24 | (b[p + 1] & 0xFF) << 16 | (b[p + 2] & 0xFF) << 8 | 0xFF;
			int[] p = {2 + 8 * body.colors * 3 + tier * ARM * 4};
			for (int i = 0; i < ARM; i++) colors[i] = word(b, p) << 16 | word(b, p);
		} else {
			body = null;
			sheet = TextureCache.get("strikes/" + file).bitmap;
			poses = sheet.getPixel(32, sheet.getHeight() - 1) >>> 8;
			for (int i = 0; i < 4; i++) colors[i] = sheet.getPixel(tier * 4 + i, sheet.getHeight() - 1);
		}
		int first = 0;
		while (first < frames.length - 1 && !(ranged ? frames[first].shot : frames[first].hit)) first++;
		contact = first;
		//o corpo avança para o lado do alvo: de lado, para cima ou para baixo
		int w = Dungeon.level.width(), dx = cell % w - hero.pos % w, dy = cell / w - hero.pos / w;
		stepX = dx == 0 && dy != 0 ? 0 : 1;
		stepY = dy == 0 ? 0 : Math.signum(dy) * (dx == 0 ? 0.8f : 0.5f);
		map = new Pixmap(cw, ch, Pixmap.Format.RGBA8888);
		texture(new SmartTexture(map));
		scale.set(1f / fine);
	}

	/** passa o tempo; devolve true uma vez só, na hora do contato (ou de soltar o projétil) */
	public boolean advance(float seconds) {
		if (over) return false;
		boolean now = false;
		if (!landed && at >= contact) {
			//golpe que já começa no contato e apareceu antes desta conta
			landed = now = true;
			landings++;
		}
		left -= seconds * speed;
		while (left <= 0) {
			at++;
			if (at >= frames.length) {
				over = true;
				at = frames.length - 1;
				break;
			}
			left += frames[at].time * FRAME;
			if (frames[at].shake && (at == 0 || !frames[at - 1].shake) && hero.sprite.visible) Camera.main.shake(1.5f, 0.12f);
			if (at == contact && !landed) {
				landed = now = true;
				landings++;
				//o contato aparece na tela antes de qualquer outra conta
				if (left <= 0) left = 0.001f;
			}
		}
		paint();
		if (over && !landed) return landed = true;
		return now;
	}

	public boolean landed() {
		return landed;
	}

	private int painted = -1;

	private void paint() {
		if (painted == at) return;
		painted = at;
		Frame f = frames[at];
		Arrays.fill(px, 0);
		int dx = OX * fine + f.ox * stepX, dy = OY * fine + f.oy + Math.round(f.ox * stepY);
		if (fine > 1) {
			runs(f.layers[0], dx, dy);
			grid(body.at[f.pose], dx, dy);
			runs(f.layers[1], dx, dy);
			grid(body.at[body.at.length - (f.nape ? 1 : 2)], dx + f.hx, dy + f.hy);
			runs(f.layers[2], dx, dy);
		} else old(f, dx, dy);
		map.getPixels().order(ByteOrder.BIG_ENDIAN).asIntBuffer().put(px);
		texture.bitmap(map);
	}

	private void runs(byte[] d, int dx, int dy) {
		for (int i = 0; i < d.length; i += 4) {
			int c = colors[d[i + 3] & 0xFF], n = d[i + 2] & 0xFF;
			if ((c & 0xFF) != 0) for (int j = 0; j < n; j++) dot(dx + d[i] + j, dy + d[i + 1], c);
		}
	}

	private void grid(int p, int dx, int dy) {
		byte[] b = body.data;
		int w = b[p + 2] & 0xFF, h = b[p + 3] & 0xFF;
		dx += b[p];
		dy += b[p + 1];
		p += 4;
		for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
			int c = b[p++] & 0xFF;
			if (c != 0) dot(dx + x, dy + y, palette[c]);
		}
	}

	private void old(Frame f, int dx, int dy) {
		dots(f.back, dx, dy);
		int cell = tier * poses + f.pose;
		int sx = cell % PER * CW, sy = cell / PER * CH;
		for (int y = 0; y < CH; y++) {
			for (int x = 0; x < CW; x++) {
				int c = sheet.getPixel(sx + x, sy + y);
				if ((c & 0xFF) != 0) dot(dx + x - CX, dy + y - CY, c);
			}
		}
		dots(f.front, dx, dy);
	}

	private void dots(byte[] d, int dx, int dy) {
		for (int i = 0; i < d.length; i += 3) dot(dx + d[i], dy + d[i + 1], colors[d[i + 2] & 0xFF]);
	}

	private void dot(int x, int y, int c) {
		if (x < 0 || y < 0 || x >= cw || y >= ch) return;
		int i = x + y * cw, a = c & 0xFF, under = px[i];
		if (a < 255 && (under & 0xFF) != 0) {
			int r = 0;
			for (int s = 24; s > 0; s -= 8) r |= (((c >>> s & 0xFF) * a + (under >>> s & 0xFF) * (255 - a)) / 255) << s;
			c = r | Math.max(a, under & 0xFF);
		}
		px[i] = c;
	}

	/** no lugar do herói, com a cor e a transparência que ele tiver agora */
	public void draw(HeroSprite body) {
		if (freed) return;
		if (painted < 0) {
			//começou depois da conta deste quadro: já mostra a primeira pose, senão o herói pisca
			at = 0;
			left = frames[0].time * FRAME;
			paint();
		}
		parent = body.parent;
		camera = body.camera();
		if (flipHorizontal != body.flipHorizontal) {
			flipHorizontal = body.flipHorizontal;
			updateFrame();
		}
		//o quadro do Clérigo (Shattered) tem 12 de largura e fica um ponto para dentro na folha dos golpes
		boolean narrow = fine == 1 && hero.heroClass == HeroClass.CLERIC;
		x = body.x + (flipHorizontal ? (narrow ? 13 : BODY) - W + OX : narrow ? -OX - 1 : -OX);
		y = body.y - OY;
		rm = body.rm; gm = body.gm; bm = body.bm; am = body.am;
		ra = body.ra; ga = body.ga; ba = body.ba; aa = body.aa;
		updateMatrix();
		draw();
		parent = null;
	}

	@Override
	public void destroy() {
		if (freed) return;
		freed = true;
		super.destroy();
		texture.delete();
	}
}
