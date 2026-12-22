package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Druid;
import com.qsr.customspd.james.MetaForm;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.Slingshot;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.stones.StoneOfBlast;
import com.qsr.customspd.items.stones.StoneOfShock;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.plants.Icecap;
import com.qsr.customspd.plants.Sorrowmoss;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndUseItem;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Point;

import java.util.Arrays;

/**
 * Prévia da Druida (teste automático com JAMES_VITRINE=druida): a bolsa, a mochila com as sementes,
 * a foice, e o estilingue atirando pedrinha, sementes e pedras rúnicas num rato, quadro a quadro.
 */
public class DruidShow {

	/** "metamorfa": só o menu e as cenas dos animais (mais rápido de gravar) */
	static final boolean META_ONLY = "metamorfa".equals(System.getenv("JAMES_VITRINE"));
	/** só o estilingue (James 22/12): janela de escolher semente e o tiro que dispara armadilhas */
	static final boolean SLING_ONLY = "estilingue".equals(System.getenv("JAMES_VITRINE"));
	public static final boolean ON = "druida".equals(System.getenv("JAMES_VITRINE")) || META_ONLY || SLING_ONLY;

	//o urso por último: o escudo dele não aparece na cena seguinte
	private static final String[] SCENES = SLING_ONLY ? new String[]{"armadilha"}
			: META_ONLY ? new String[]{"meta_lobo", "meta_passaro", "meta_urso"}
			: new String[]{"pedrinha", "fogo", "gelo", "veneno", "explosao", "choque",
			"forma_fogo", "forma_gelo", "forma_ar", "forma_raio",
			"meta_lobo", "meta_urso", "meta_passaro"};
	/** cenas dos animais em câmera lenta: o jogo anda 1/120 s por quadro (as outras, 1/30) e a foto é a cada 3 */
	private static final int W = 9, H = 5, ZOOM = 3, LENGTH = 90;
	/** o rato de pancada das cenas da Metamorfa */
	private static Rat dummy;
	private static boolean reached = false;
	/** próxima ação da cena da Metamorfa: 0 andar, 1-3 atacar, 4 voltar, 5 acabou */
	private static int act = 0, late = 0, dieAt = -1;
	private static final int[] ACT_AT = {60, 132, 180, 228, 288};
	private static final String[] PHASE = {"vira", "anda", "ataca", "ataca", "ataca", "volta"};

	private static int step = -1, frame = 0, x0 = -1, y0, wait = 0;
	private static String dir;
	private static Window wnd;

	public static void frame(String d) {
		dir = d;
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		Slingshot sling = hero.belongings.getItem(Slingshot.class);
		if (step < 0) {
			Game.fixedStep = 1 / 30f;
			if (sling == null || !Druid.is(hero)) {
				AutoTest.log("FALHA previa druida: sem estilingue (classe " + hero.heroClass + ")");
				AutoTest.finish();
				return;
			}
			if (!findArea(l)) {
				AutoTest.log("FALHA previa druida: sem área aberta no andar " + Dungeon.levelName);
				AutoTest.finish();
				return;
			}
			Arrays.fill(l.visited, true);
			new Sorrowmoss.Seed().collect();
			new StoneOfBlast().collect();
			new StoneOfShock().collect();
			step = 0;
			frame = 0;
		}
		hero.HP = hero.HT;
		frame++;
		try {
			if (step == 0) {
				windows(hero, sling);
				return;
			}
			int s = step - 1;
			if (s >= SCENES.length) {
				Game.fixedStep = 0;
				AutoTest.log("OK previa druida " + SCENES.length + " cenas");
				AutoTest.finish();
				return;
			}
			scene(s, hero, l, sling);
		} catch (Throwable e) {
			AutoTest.log("FALHA previa druida etapa " + step + ": " + e);
			for (int i = 0; i < Math.min(5, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			step++;
			frame = 0;
		}
	}

	/** as janelas: bolsa de sementes, mochila, foice e estilingue */
	private static void windows(Hero hero, Slingshot sling) {
		if (META_ONLY && frame < 130) frame = 130;
		if (SLING_ONLY && frame < 162) frame = 162;
		//a janela de escolher semente abre direto na bolsa de sementes
		if (SLING_ONLY && frame == 164) {
			closeAll();
			Druid.pickAmmo(hero);
		}
		if (SLING_ONLY && frame == 192) shot("druida_6_escolher_semente");
		if (SLING_ONLY && frame == 194) {
			closeAll();
			step++;
			frame = 0;
		}
		if (SLING_ONLY) return;
		if (frame == 10) show(sling.powersWindow(hero));
		if (frame == 40) shot("druida_1_poderes");
		if (frame == 42) show(new WndBag(hero.belongings.backpack));
		if (frame == 70) shot("druida_2_mochila");
		if (frame == 72) show(new WndUseItem(null, sling));
		if (frame == 100) shot("druida_3_estilingue");
		if (frame == 102 && hero.belongings.weapon != null) show(new WndUseItem(null, hero.belongings.weapon));
		if (frame == 130) shot("druida_4_foice");
		//Metamorfa: as três formas numa linha própria do menu
		if (frame == 132) {
			metaTalents(hero);
			show(sling.powersWindow(hero));
		}
		if (frame == 160) shot("druida_5_metamorfa");
		if (frame == 162) {
			closeAll();
			hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.NONE;
			step++;
			frame = 0;
		}
	}

	private static void scene(int s, Hero hero, Level l, Slingshot sling) {
		int row = y0 + H / 2, left = x0 + 1;
		if (frame == 1) {
			closeAll();
			setup(l, hero, row, left);
			if (!SCENES[s].startsWith("forma_") && !SCENES[s].startsWith("meta_")) rat(cell(left + 5, row));
			if (SCENES[s].equals("explosao") || SCENES[s].equals("veneno")) rat(cell(left + 6, row - 1));
			Dungeon.observe();
			GameScene.updateFog();
		}
		//a névoa às vezes fica parada no meio da cena: refaz a visão a cada quadro
		Arrays.fill(l.visited, true);
		Arrays.fill(l.mapped, true);
		Dungeon.observe();
		GameScene.updateFog();
		hideUi();
		camera();
		if (SCENES[s].startsWith("meta_")) {
			meta(s, hero, row, left);
			return;
		}
		if (SCENES[s].equals("armadilha")) {
			trapScene(s, hero, row, left, sling);
			return;
		}
		//subclasse Elemental: vira o elemental e anda entre dois ratos, deixando o rastro
		if (SCENES[s].startsWith("forma_")) {
			if (frame == 2) {
				hero.subClass = ElementalForm.SUBCLASS;
				ElementalForm old = hero.buff(ElementalForm.class);
				if (old != null) old.detachQuiet();
				ElementalForm f = com.qsr.customspd.actors.buffs.Buff.affect(hero, ElementalForm.class);
				f.element = Arrays.asList(ElementalForm.NAMES).indexOf(SCENES[s].substring(6));
				f.left = 10;
				f.setImmunities();
				if (hero.sprite instanceof com.qsr.customspd.sprites.HeroSprite) ((com.qsr.customspd.sprites.HeroSprite) hero.sprite).updateArmor();
				rat(cell(left + 3, row - 1));
				rat(cell(left + 3, row + 1));
			}
			if (frame >= 15 && frame <= 75 && frame % 12 == 3 && hero.ready) {
				int from = hero.pos, to = from + 1;
				hero.sprite.move(from, to);
				hero.move(to, true);
				hero.spendAndNext(1f);
			}
			if (frame >= 3 && frame % 2 == 1) capture(String.format("druida_cena_%d_%s_%03d", s, SCENES[s], (frame - 3) / 2));
			if (frame > LENGTH) {
				ElementalForm f = hero.buff(ElementalForm.class);
				if (f != null) f.detachQuiet();
				hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.NONE;
				AutoTest.log("OK previa druida cena " + SCENES[s]);
				step++;
				frame = 0;
			}
			return;
		}
		if (frame == 15) {
			if (!hero.ready) {
				if (++wait < 300) {
					frame--;
					return;
				}
			}
			wait = 0;
			int target = cell(left + 5, row);
			String n = SCENES[s];
			if (n.equals("pedrinha")) sling.new Pebble().cast(hero, target);
			else {
				Item ammo = n.equals("fogo") ? hero.belongings.getItem(Firebloom.Seed.class)
						: n.equals("gelo") ? hero.belongings.getItem(Icecap.Seed.class)
						: n.equals("veneno") ? hero.belongings.getItem(Sorrowmoss.Seed.class)
						: n.equals("explosao") ? hero.belongings.getItem(StoneOfBlast.class)
						: hero.belongings.getItem(StoneOfShock.class);
				if (ammo == null) AutoTest.log("FALHA previa druida: sem munição " + n);
				else sling.shootAmmo(hero, ammo, target);
			}
		}
		if (frame >= 3 && frame % 2 == 1) capture(String.format("druida_cena_%d_%s_%03d", s, SCENES[s], (frame - 3) / 2));
		if (frame > LENGTH) {
			AutoTest.log("OK previa druida cena " + SCENES[s]);
			step++;
			frame = 0;
		}
	}

	/** James 22/12: a pedrinha dispara a armadilha de fogo que se vê; a semente dispara a de choque escondida */
	private static void trapScene(int s, Hero hero, int row, int left, Slingshot sling) {
		final int fire = cell(left + 4, row), hidden = cell(left + 3, row + 1);
		if (frame == 2) {
			rat(cell(left + 5, row));
			Dungeon.level.setTrap(new com.qsr.customspd.levels.traps.BurningTrap().reveal(), fire);
			com.qsr.customspd.levels.Level.set(fire, com.qsr.customspd.levels.Terrain.TRAP);
			Dungeon.level.setTrap(new com.qsr.customspd.levels.traps.ShockingTrap().hide(), hidden);
			com.qsr.customspd.levels.Level.set(hidden, com.qsr.customspd.levels.Terrain.SECRET_TRAP);
			GameScene.updateMap(fire);
			GameScene.updateMap(hidden);
			new com.qsr.customspd.plants.Sungrass.Seed().collect();
		}
		if (frame == 20 && hero.ready) sling.new Pebble().cast(hero, fire);
		if (frame == 75 && hero.ready) {
			Item seed = hero.belongings.getItem(com.qsr.customspd.plants.Sungrass.Seed.class);
			if (seed != null) sling.shootAmmo(hero, seed, hidden);
			else AutoTest.log("FALHA previa druida: sem semente para a armadilha escondida");
		}
		if (frame >= 3 && frame % 2 == 1) capture(String.format("druida_cena_%d_%s_%03d", s, SCENES[s], (frame - 3) / 2));
		if (frame > 140) {
			boolean ok = Dungeon.level.traps.get(fire) == null || !Dungeon.level.traps.get(fire).active;
			boolean ok2 = Dungeon.level.traps.get(hidden) == null || !Dungeon.level.traps.get(hidden).active;
			AutoTest.log((ok && ok2 ? "OK" : "FALHA") + " previa druida cena armadilha (fogo "
					+ (ok ? "disparou" : "NAO disparou") + ", escondida " + (ok2 ? "disparou" : "NAO disparou") + ")");
			step++;
			frame = 0;
		}
	}

	private static Rat rat(int c) {
		Rat r = new Rat();
		r.pos = c;
		r.state = r.PASSIVE;
		GameScene.add(r);
		r.HT = r.HP = 999;
		return r;
	}

	/** Metamorfa com um ponto em cada forma */
	private static void metaTalents(Hero hero) {
		hero.subClass = MetaForm.SUBCLASS;
		com.qsr.customspd.actors.hero.Talent.initSubclassTalents(hero);
		com.qsr.customspd.actors.hero.Talent[] meta = {com.qsr.customspd.actors.hero.Talent.SC_FLAMELORD_1,
				com.qsr.customspd.actors.hero.Talent.SC_FLAMELORD_2, com.qsr.customspd.actors.hero.Talent.SC_FLAMELORD_3};
		for (java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer> tier : hero.talents)
			for (com.qsr.customspd.actors.hero.Talent t : meta) if (tier.containsKey(t)) tier.put(t, 1);
	}

	/** Metamorfa (James 22/12: vídeo lento, câmera parada, ver andar e atacar parado): vira o animal pelo
	 *  poder, anda 4 casas, ataca 3 vezes o rato ao lado sem sair do lugar, volta andando 4 casas e, no fim,
	 *  mostra a animação de morrer (só o desenho), para o vídeo usar todos os quadros da folha. */
	private static void meta(int s, Hero hero, int row, int left) {
		int form = Arrays.asList(MetaForm.NAMES).indexOf(SCENES[s].substring(5));
		if (frame == 2) {
			Game.fixedStep = 1 / 120f;
			com.qsr.customspd.sprites.HeroSprite.followCamera = false;
			metaTalents(hero);
			MetaForm.Rest rest = hero.buff(MetaForm.Rest.class);
			if (rest != null) rest.detach();
			//o escudo do urso não passa para a cena seguinte
			com.qsr.customspd.actors.buffs.Barrier shield = hero.buff(com.qsr.customspd.actors.buffs.Barrier.class);
			if (shield != null) shield.detach();
			Fists book = Fists.of(hero);
			if (book != null) book.gain(100);
			dummy = rat(cell(left + 5, row));
			//atrás do rato, outro rato segura o empurrão do urso: assim dá para ver o golpe parado
			if (form == MetaForm.URSO) rat(cell(left + 6, row));
		}
		//vira o animal assim que puder agir
		if (frame >= 20 && frame < 100 && MetaForm.current(hero) != form && hero.ready) {
			Fists book = Fists.of(hero);
			if (book != null) book.choose(hero, MetaForm.POWERS[form]);
			//na vitrine a forma dura a cena inteira (no jogo são 8 turnos)
			MetaForm m = hero.buff(MetaForm.class);
			if (m != null && m.form == form) m.left = 60;
		}
		boolean animal = MetaForm.current(hero) == form;
		//cada ação espera a anterior acabar (a Druida pronta) e a sua hora chegar
		if (act < ACT_AT.length && frame >= ACT_AT[act] + late && animal && hero.ready) {
			if (act == 0) hero.handle(cell(left + 4, row));          //anda 4 casas até o rato
			else if (act == 4) hero.handle(cell(left, row));         //volta andando 4 casas
			else { dummy.HP = dummy.HT; hero.handle(dummy.pos); }    //três ataques parados
			hero.next();
			late = Math.max(late, frame - ACT_AT[act]);
			act++;
		}
		if (animal) reached = true;
		//voltou e parou: um tempo parado e depois a animação de morrer
		if (dieAt < 0 && animal && act >= ACT_AT.length && hero.ready && hero.curAction == null
				&& frame >= ACT_AT[ACT_AT.length - 1] + late + 20) dieAt = frame + 45;
		if (dieAt > 0 && frame == dieAt) hero.sprite.die();
		boolean done = dieAt > 0 ? frame >= dieAt + 110
				: act >= ACT_AT.length && !animal && frame >= ACT_AT[ACT_AT.length - 1] + late + 100;
		String phase = dieAt > 0 && frame >= dieAt ? "morre" : PHASE[act];
		if (frame >= 3 && !done && frame <= 900 && frame % 3 == 0)
			capture(String.format("druida_cena_%d_%s_%03d_%s", s, SCENES[s], frame / 3, phase));
		if (done || frame > 900) {
			//espera o golpe terminar: trocar o desenho no meio do golpe deixa a Druida parada para sempre
			if (!hero.ready && ++wait < 240) return;
			wait = 0;
			hero.curAction = null;
			if (dieAt > 0) hero.sprite.idle();
			dieAt = -1;
			MetaForm m = hero.buff(MetaForm.class);
			if (m != null) m.detach();
			MetaForm.Rest rest = hero.buff(MetaForm.Rest.class);
			if (rest != null) rest.detach();
			hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.NONE;
			Game.fixedStep = 1 / 30f;
			com.qsr.customspd.sprites.HeroSprite.followCamera = true;
			AutoTest.log((reached ? "OK" : "FALHA") + " previa druida cena " + SCENES[s] + (reached ? "" : " (nao virou o animal)"));
			reached = false;
			act = 0;
			late = 0;
			step++;
			frame = 0;
		}
	}

	private static void setup(Level l, Hero hero, int row, int left) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (int dy = 0; dy < H; dy++) {
			for (int dx = 0; dx < W; dx++) {
				int c = cell(x0 + dx, y0 + dy);
				if (l.traps.get(c) != null) l.traps.remove(c);
				if (l.map[c] != Terrain.EMPTY) {
					Level.set(c, Terrain.EMPTY);
					GameScene.updateMap(c);
				}
			}
		}
		for (com.qsr.customspd.actors.blobs.Blob b : l.blobs.values()) b.fullyClear();
		hero.pos = cell(left, row);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
	}

	private static int cell(int x, int y) {
		return x + y * Dungeon.level.width();
	}

	private static boolean findArea(Level l) {
		int w = l.width();
		int best = -1, bestFree = -1;
		for (int y = 4; y + H + 3 < l.height(); y++) {
			for (int x = 3; x + W + 3 < w; x++) {
				int free = 0;
				for (int dy = -2; dy <= H + 1; dy++) {
					for (int dx = -2; dx <= W + 1; dx++) {
						int c = x + dx + (y + dy) * w;
						if (l.passable[c] && !l.solid[c] && !l.pit[c] && l.map[c] != Terrain.DOOR && l.map[c] != Terrain.OPEN_DOOR) free++;
					}
				}
				if (free > bestFree) {
					bestFree = free;
					best = x + y * w;
				}
			}
		}
		if (best < 0) return false;
		x0 = best % w;
		y0 = best / w;
		return true;
	}

	private static void show(Window w) {
		closeAll();
		wnd = w;
		GameScene.show(w);
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void hideUi() {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g == null) continue;
			if (g instanceof Window) ((Window) g).hide();
			else if (g.camera == PixelScene.uiCamera) g.visible = false;
		}
	}

	private static void camera() {
		float cx = (x0 + W / 2f + 0.5f) * DungeonTilemap.SIZE, cy = (y0 + H / 2f - 0.5f) * DungeonTilemap.SIZE;
		Camera.main.zoom(ZOOM);
		Camera.main.snapTo(cx, cy);
	}

	private static void shot(String name) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, -1, true);
		pixmap.dispose();
		AutoTest.log("OK previa druida " + name);
	}

	private static void capture(String name) {
		float wx = (x0 - 1) * DungeonTilemap.SIZE, wy = (y0 - 2) * DungeonTilemap.SIZE;
		int ww = (W + 2) * DungeonTilemap.SIZE * ZOOM, hh = (H + 3) * DungeonTilemap.SIZE * ZOOM;
		Point p = Camera.main.cameraToScreen(wx, wy);
		float k = Gdx.graphics.getBackBufferWidth() / (float) Game.width;
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		int x = Math.max(0, Math.round(p.x * k)), w = Math.min(bw - x, Math.round(ww * k));
		int h = Math.round(hh * k);
		int y = Math.max(0, bh - Math.round(p.y * k) - h);
		h = Math.min(bh - y, h);
		Pixmap pixmap = Pixmap.createFromFrameBuffer(x, y, w, h);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, 6, true);
		pixmap.dispose();
	}
}
