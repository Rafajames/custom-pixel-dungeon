package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.rings.RingOfAccuracy;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.Grove;
import com.qsr.customspd.james.GroveGuardian;
import com.qsr.customspd.levels.Bosque;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Point;

/**
 * Prévia do Guardião do Bosque (teste automático com JAMES_VITRINE=guardiao): ele se ergue, manda o tremor em cone, anda até
 * a Druida, esmaga o chão, passa pelas três fases e cai, deixando a Semente Ancestral. Câmera parada, um quadro a cada 2.
 * A Druida não perde vida na vitrine e age sozinha: espera de longe, foge do golpe marcado e depois ataca.
 *
 * JAMES_MEDIR=arquivo de uma Druida guardada (andar 79): luta de verdade com ela, sem encher a vida e sem gravar
 * quadros, bebendo poção de cura abaixo de 40%, e escreve uma linha MEDIDA. Com JAMES_DESATENTO=1 ela não foge do golpe.
 */
public class GuardianShow {

	public static final boolean ON = "guardiao".equals(System.getenv("JAMES_VITRINE"));

	private static final int ZOOM = 3, LEFT = 2, TOP = 2, WIDE = 17, TALL = 13;
	private static int here = 0, total = 0, shots = 0, endAt = -1, hits = 0, slams = 0, lavas = 0, quakes = 0, rounds = 0, lastHP = 0;
	private static int seen = 1, since = 0;
	private static boolean fury = false;
	private static boolean started = false, over = false, sawPending = false;
	private static String dir;

	private static final String MEDIR = System.getenv("JAMES_MEDIR");
	private static final boolean CARELESS = "1".equals(System.getenv("JAMES_DESATENTO"));
	private static boolean loaded = false, moved = false;
	private static int lowest = 100, drinks = 0, still = 0;
	private static float fought = -1, lastTime = -1;

	public static boolean busy() { return ON && started; }

	public static void frame(String d) {
		dir = d;
		started = true;
		Game.fixedStep = 1 / 30f;
		if (over) return;
		if (++total > (MEDIR != null ? 9000 : 3500)) { finish(false, "tempo esgotado"); return; }
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null || Dungeon.hero == null) return;
		Hero hero = Dungeon.hero;
		if (MEDIR != null) {
			measure(hero);
			return;
		}
		hero.HP = hero.HT;
		if (total == 1 || !Grove.LEVEL.equals(Dungeon.levelName)) {
			if (hero.lvl < 33) {
				hero.subClass = ElementalForm.SUBCLASS;
				Talent.initSubclassTalents(hero);
				while (hero.lvl < 33) hero.earnExp(hero.maxExp() - hero.exp, GuardianShow.class);
				RingOfAccuracy ring = new RingOfAccuracy();
				ring.upgrade(8);
				ring.identify();
				ring.doEquip(hero);
				InterlevelScene.mode = InterlevelScene.Mode.RETURN;
				InterlevelScene.returnLevel = Grove.LEVEL;
				InterlevelScene.returnPos = -1;
				Game.switchScene(InterlevelScene.class);
			}
			return;
		}
		here++;
		try {
			play(hero);
		} catch (Throwable e) {
			AutoTest.log("FALHA previa guardiao: " + e);
			for (int i = 0; i < Math.min(8, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			finish(false, "erro");
		}
	}

	private static void measure(Hero hero) {
		if (!loaded) {
			loaded = true;
			try {
				String slot = com.qsr.customspd.GamesInProgress.gameFile(com.qsr.customspd.GamesInProgress.curSlot);
				com.watabou.utils.FileUtils.getFileHandle(slot).writeBytes(java.nio.file.Files.readAllBytes(new java.io.File(MEDIR).toPath()), false);
				InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
				Game.switchScene(InterlevelScene.class);
			} catch (Exception e) {
				finish(false, "nao abriu o heroi: " + e);
			}
			return;
		}
		if (!moved) {
			moved = true;
			for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
			com.qsr.customspd.james.Grove.state(hero).done = false;
			InterlevelScene.mode = InterlevelScene.Mode.RETURN;
			InterlevelScene.returnLevel = Grove.LEVEL;
			InterlevelScene.returnPos = -1;
			Game.switchScene(InterlevelScene.class);
			return;
		}
		if (!Grove.LEVEL.equals(Dungeon.levelName)) return;
		if (++here == 20) {
			hero.HP = hero.HT;
			Grove.wakeGuardian();
			fought = Actor.now();
			AutoTest.log("MEDIDA-inicio vida do guardiao " + Grove.guardian().HT);
		}
		if (here <= 20) return;
		GroveGuardian g = Grove.guardian();
		lowest = Math.min(lowest, Math.max(0, hero.HP) * 100 / hero.HT);
		if (g == null || !hero.isAlive() || here > 6000) {
			AutoTest.log("MEDIDA " + new java.io.File(MEDIR).getName() + (CARELESS ? " desatenta" : " atenta") + (!hero.isAlive() ? " morreu" : g == null ? " venceu" : " nao_terminou")
					+ " nivel=" + hero.lvl + " vida=" + hero.HT + " menor_vida=" + lowest + "% pocoes=" + drinks + " turnos=" + Math.round(Actor.now() - fought)
					+ (g == null ? "" : " guardiao=" + g.HP + "/" + g.HT));
			finish(true, "medida");
			return;
		}
		if (Actor.now() != lastTime) { lastTime = Actor.now(); still = here; }
		if (!hero.ready || hero.curAction != null) return;
		if (here - still > 60) { hero.rest(false); still = here; return; }
		if (hero.HP * 100 < hero.HT * 40 && hero.buff(com.qsr.customspd.actors.buffs.Healing.class) == null) {
			com.qsr.customspd.items.potions.PotionOfHealing p = hero.belongings.getItem(com.qsr.customspd.items.potions.PotionOfHealing.class);
			if (p != null) { drinks++; p.execute(hero, "DRINK"); return; }
		}
		if (!CARELESS && g.threatens(hero.pos) && hero.paralysed == 0) {
			int to = away(hero, g);
			if (to >= 0 && hero.handle(to)) { hero.next(); return; }
		}
		if (hero.handle(g.pos)) hero.next(); else hero.rest(false);
	}

	private static void play(Hero hero) {
		if (here == 10) {
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
			HeroSprite.followCamera = false;
			Camera.main.zoom(ZOOM);
			Camera.main.setCenterOffset(0, 0);
			Camera.main.snapTo((LEFT + WIDE / 2f) * DungeonTilemap.SIZE, (TOP + TALL / 2f) * DungeonTilemap.SIZE);
			hero.pos = Bosque.cell('o') + Bosque.W + 5; //fora da linha das pedras, para a lava passar
			hero.sprite.place(hero.pos);
			Dungeon.observe();
			GameScene.updateFog();
		}
		//o empurrão do tremor puxaria a câmera junto
		Camera.main.snapTo((LEFT + WIDE / 2f) * DungeonTilemap.SIZE, (TOP + TALL / 2f) * DungeonTilemap.SIZE);
		if (here < 30) return;
		for (Gizmo g : Game.scene().snapshot()) {
			if (g != null && !(g instanceof Window) && g.camera == PixelScene.uiCamera) g.visible = false;
		}
		if (here == 40) {
			Grove.wakeGuardian();
			caption("ergue");
			lastHP = Grove.guardian().HP;
		}
		if (here % 2 == 0) capture(String.format("guardiao_v_%04d", shots++));
		if (here < 130) return;
		GroveGuardian g = Grove.guardian();
		if (g != null) {
			boolean pending = g.marked() != 0;
			if (pending && !sawPending) {
				if (g.marked() == GroveGuardian.SLAM) { if (slams++ == 0) caption("esmagar"); }
				else if (g.marked() == GroveGuardian.LAVA) { if (lavas++ == 0) caption("lava"); else if (g.phase == 3 && !fury) { fury = true; caption("lava3"); } }
				else { boolean near = g.round(); quakes++; if (near) rounds++; if (g.phase == 3) caption("tremor3"); else if (near && rounds == 1) caption("tremor"); else if (!near && quakes - rounds == 1) caption("cone"); }
			}
			sawPending = pending;
			if (g.phase != seen) { seen = g.phase; since = lavas + quakes; caption("fase" + seen); }
			if (g.HP < lastHP) { hits++; lastHP = g.HP; }
			//na vitrine a vida dele cai depressa, para mostrar as três fases sem alongar o vídeo
			boolean enough = !pending && (g.phase == 1 ? slams >= 1 && rounds >= 1 : lavas + quakes - since >= 2);
			if (enough) g.HP = Math.min(g.HP, g.phase == 1 ? g.HT * 2 / 3 + 1 : g.phase == 2 ? g.HT / 3 + 1 : 1);
			//um golpe de cada vez, com pausa para ver o movimento inteiro
			if (hero.ready && hero.curAction == null && here % 30 == 0) {
				int to = g.threatens(hero.pos) && hero.paralysed == 0 && quakes + slams + lavas > 1 ? away(hero, g) : -1;
				if (to >= 0) hero.handle(to);
				else if (enough || g.phase == 1 && !pending && quakes > 0 && Dungeon.level.distance(hero.pos, g.pos) > 1) hero.handle(g.pos);
				else if (g.phase > 1 && !pending && hero.paralysed == 0 && lavas + quakes == since && Dungeon.level.distance(hero.pos, g.pos) < 3 && back(hero, g) >= 0) hero.handle(back(hero, g));
				else { hero.rest(false); return; }
				hero.next();
			}
		} else {
			if (endAt < 0) { endAt = here; caption("cai"); }
			if (here == endAt + 130) {
				Heap found = null;
				for (Heap h : Dungeon.level.heaps.valueList()) for (Item i : h.items) if (i instanceof Grove.AncestralSeed) found = h;
				finish(found != null && Grove.state(hero).done && slams > 0 && lavas > 0 && quakes > 0 && hits > 0,
						"golpes no chao " + slams + ", lavas " + lavas + ", tremores " + quakes + ", golpes levados " + hits + ", semente " + (found != null));
			}
		}
	}

	/** a casa livre que mais afasta a Druida, sem sair da câmera */
	private static int back(Hero hero, GroveGuardian g) {
		int best = -1, w = Dungeon.level.width();
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			int c = hero.pos + n, x = c % w, y = c / w;
			if (!Dungeon.level.passable[c] || Actor.findChar(c) != null || x < LEFT + 2 || x > LEFT + WIDE - 3 || y < TOP + 2 || y > TOP + TALL - 2) continue;
			if (best < 0 || Dungeon.level.trueDistance(c, g.pos) > Dungeon.level.trueDistance(best, g.pos)) best = c;
		}
		return best;
	}

	/** foge do golpe marcado; sem casa livre dele por perto, vai para a mais longe do golem */
	private static int away(Hero hero, GroveGuardian g) {
		int best = -1, middle = Bosque.cell('o');
		float mark = 0;
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			int c = hero.pos + n;
			if (!Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
			float m = g.threatens(c) ? 10 * Dungeon.level.trueDistance(c, g.pos) : 1000;
			m -= Dungeon.level.trueDistance(c, middle);
			if (best < 0 || m > mark) { best = c; mark = m; }
		}
		return best;
	}

	private static void finish(boolean ok, String why) {
		over = true;
		HeroSprite.followCamera = true;
		Game.fixedStep = 0;
		AutoTest.log((ok ? "OK" : "FALHA") + " previa guardiao: " + why + " (" + shots + " quadros)");
		AutoTest.finish();
	}

	private static void caption(String text) { AutoTest.log("LEGENDA " + shots + " " + text); }

	private static void capture(String name) {
		Point p = Camera.main.cameraToScreen(LEFT * DungeonTilemap.SIZE, TOP * DungeonTilemap.SIZE);
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		float k = bw / (float) Game.width;
		int x = Math.max(0, Math.round(p.x * k)), w = Math.min(bw - x, Math.round(WIDE * DungeonTilemap.SIZE * ZOOM * k));
		int h = Math.round(TALL * DungeonTilemap.SIZE * ZOOM * k);
		int y = Math.max(0, bh - Math.round(p.y * k) - h);
		Pixmap pixmap = Pixmap.createFromFrameBuffer(x, y, w, Math.min(bh - y, h));
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, 6, true);
		pixmap.dispose();
	}
}
