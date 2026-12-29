package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.KingsCrown;
import com.qsr.customspd.items.rings.RingOfAccuracy;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.Grove;
import com.qsr.customspd.levels.Bosque;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.plants.Icecap;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.plants.Sungrass;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.TalentButton;
import com.qsr.customspd.ui.TalentsPane;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;

/**
 * Prévia do Bosque Escondido (teste automático com JAMES_VITRINE=bosque): a coroa recusando a Druida,
 * a conversa com a Anciã em Camulodun, a passagem de raízes no 4º andar da Cidade, a clareira com o
 * ritual (3 sementes, as aranhas, os 10 turnos), o Guardião, a Semente Ancestral e a tela de talentos com a faixa 4
 * das duas subclasses. Na clareira a câmera fica parada e grava um quadro a cada 3.
 * Na vitrine a Druida mata com um golpe (truque "um golpe") para o ritual caber no vídeo.
 */
public class GroveShow {

	public static final boolean ON = "bosque".equals(System.getenv("JAMES_VITRINE"));

	private static final int ZOOM = 2;
	private static int phase = 0, frame = 0, here = 0, total = 0, shots = 0, seeds = 0, absorbAt = -1, nextThrow = 0, enteredAt = -1;
	private static boolean started = false, told = false, woke = false, shown = false, picking = false;
	private static String dir;
	private static Window wnd;
	private static TalentsPane pane;
	private static float scroll;

	public static boolean busy() {
		return ON && started;
	}

	public static void frame(String d) {
		dir = d;
		started = true;
		Game.fixedStep = 1 / 30f;
		if (++total > 20000) {
			fail("tempo esgotado na etapa " + phase);
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null || Dungeon.hero == null) return;
		Hero hero = Dungeon.hero;
		hero.HP = hero.HT;
		frame++;
		try {
			switch (phase) {
				case 0: start(hero); break;
				case 1: village(hero); break;
				case 2: passage(hero); break;
				case 3: grove(hero); break;
				case 4: talents(hero); break;
				default:
					Game.fixedStep = 0;
					HeroSprite.followCamera = true;
					AutoTest.log("OK previa bosque");
					AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa bosque etapa " + phase + ": " + e);
			for (int i = 0; i < Math.min(6, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			phase = 9;
		}
	}

	private static void fail(String why) {
		AutoTest.log("FALHA previa bosque: " + why);
		Game.fixedStep = 0;
		AutoTest.finish();
		phase = 9;
	}

	private static void go(String level) {
		closeAll();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = level;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
		phase++;
		here = 0;
	}

	/** quadros desde que chegou no andar pedido; 0 = ainda viajando */
	private static int arrived(String level) {
		if (level == null || !level.equals(Dungeon.levelName)) return here = 0;
		return ++here;
	}

	/** a coroa recusa a Druida; ela vira Elemental no nível 33 e leva 3 sementes */
	private static void start(Hero hero) {
		if (frame == 1) {
			hero.subClass = ElementalForm.SUBCLASS;
			Talent.initSubclassTalents(hero);
			//o nível de quem chega no andar 82 (perto do 33); subir de nível de verdade aumenta o acerto
			while (hero.lvl < 33) hero.earnExp(hero.maxExp() - hero.exp, GroveShow.class);
			//anel de precisão: a aranha desvia muito, e a vitrine precisa acertar para caber no vídeo
			RingOfAccuracy ring = new RingOfAccuracy();
			ring.upgrade(8);
			ring.identify();
			ring.doEquip(hero);
			new Firebloom.Seed().collect();
			new Icecap.Seed().collect();
			new Sungrass.Seed().collect();
			Cheats.set(5, true); //um golpe: o ritual cabe no vídeo
			KingsCrown crown = new KingsCrown();
			crown.collect();
			crown.execute(hero, "WEAR");
			caption("coroa");
		}
		if (frame == 30) shot("bosque_0_coroa");
		if (frame == 32) go("Camulodun");
	}

	/** Camulodun: a Anciã do Bosque (só aparece para a Druida) */
	private static void village(Hero hero) {
		int h = arrived("Camulodun");
		if (h == 30) {
			Grove.Ancient elder = null;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Grove.Ancient) elder = (Grove.Ancient) m;
			if (elder == null) {
				fail("a Ancia nao esta em Camulodun");
				return;
			}
			int spot = free(elder.pos, -1);
			hero.pos = spot;
			hero.sprite.place(spot);
			Dungeon.observe();
			GameScene.updateFog();
			Camera.main.snapTo(hero.sprite.center());
			elder.interact(hero);
		}
		if (h == 70) shot("bosque_1_ancia");
		if (h == 72) {
			closeAll();
			Grove.state(hero).taken = true;
			GLog.p(Tr.t("Quest accepted."));
			AutoTest.log("OK previa bosque: Ancia em Camulodun");
		}
		if (h == 80) go(Grove.floorName());
	}

	/** 4º andar da Cidade: a passagem de raízes abriu; ela pisa e aparece a pergunta */
	private static void passage(Hero hero) {
		int h = arrived(Grove.floorName());
		Grove.State s = Grove.state(hero);
		if (h == 30) {
			if (s.door < 0) {
				fail("a passagem nao abriu no andar " + Dungeon.levelName);
				return;
			}
			//a Druida fica duas casas para dentro da sala, de frente para a brecha
			int room = -1;
			for (int n : PathFinder.NEIGHBOURS4) if (Dungeon.level.passable[s.door + n]) room = s.door + n;
			int back = room + (room - s.door);
			int spot = Dungeon.level.passable[back] && Actor.findChar(back) == null ? back
					: Actor.findChar(room) == null ? room : free(room, s.door);
			AutoTest.log("passagem: brecha " + s.door + ", sala " + room + ", heroina " + spot);
			hero.pos = spot;
			hero.sprite.place(spot);
			Dungeon.observe();
			GameScene.updateFog();
			Camera.main.snapTo(hero.sprite.center());
		}
		if (h == 50) shot("bosque_2_passagem");
		//anda até a brecha; ao pisar nela abre a pergunta "Entrar"
		if (h >= 52 && enteredAt < 0 && hero.pos != s.door && hero.ready && hero.curAction == null) {
			hero.handle(s.door);
			hero.next();
		}
		if (enteredAt < 0 && hero.pos == s.door && windowUp()) enteredAt = h;
		if (enteredAt > 0 && h == enteredAt + 20) {
			shot("bosque_3_entrar");
			AutoTest.log("OK previa bosque: passagem de raizes");
		}
		if (enteredAt > 0 && h == enteredAt + 22) {
			closeAll();
			go(Grove.LEVEL);
		}
		if (enteredAt < 0 && h == 400) fail("a heroina nao entrou na passagem (pos " + hero.pos + ", brecha " + s.door + ")");
	}

	/** a clareira: as 3 sementes, as aranhas, os 10 turnos, a Semente Ancestral */
	private static void grove(Hero hero) {
		int h = arrived(Grove.LEVEL);
		if (h == 0) return;
		Grove.State s = Grove.state(hero);
		if (h == 20) {
			closeAll();
			//câmera parada no meio da clareira, sem a interface por cima
			HeroSprite.followCamera = false;
			Camera.main.zoom(ZOOM);
			Camera.main.setCenterOffset(0, 0);
			Camera.main.snapTo(Bosque.W * DungeonTilemap.SIZE / 2f, Bosque.H * DungeonTilemap.SIZE / 2f);
			caption("clareira");
		}
		if (h < 20) return;
		hideUi();
		//anda até o meio do círculo: da entrada, a pedra da frente tapa a cova de cima
		int middle = Bosque.cell('o');
		if (h == 40 && hero.ready) {
			hero.handle(middle);
			hero.next();
		}
		//as três sementes, uma em cada cova
		Class<?>[] kinds = {Firebloom.Seed.class, Icecap.Seed.class, Sungrass.Seed.class};
		if (seeds < 3 && hero.pos == middle && h >= nextThrow && hero.ready) {
			nextThrow = h + 45;
			Plant.Seed seed = (Plant.Seed) hero.belongings.getItem((Class) kinds[seeds]);
			if (seed != null) {
				seed.cast(hero, Bosque.spots()[seeds]);
				if (seeds == 0) caption("sementes");
			}
			seeds++;
		}
		//a luta: espera a primeira muda levar uma mordida e então defende
		//o tempo só anda quando ela age: sem alvo, ela espera um turno
		boolean ritual = hero.buff(Grove.Ritual.class) != null;
		boolean guardian = Grove.guardian() != null;
		if (guardian && hero.ready && hero.curAction == null && h % 12 == 0) {
			//o Guardião: espera ele mostrar o primeiro golpe e então ataca
			if (Grove.guardian().marked() != 0) shown = true;
			if (shown) Grove.guardian().HP = 1; //cabe no vídeo
			if (shown) hero.handle(Grove.guardian().pos); else hero.rest(false);
			hero.next();
		}
		if (guardian && !woke) {
			woke = true;
			caption("guardiao");
		}
		if (ritual && hero.ready && hero.curAction == null) {
			//a aranha que chega perto de uma muda (a 2 casas) leva o golpe; sem alvo, espera um turno
			Mob foe = foe();
			if (foe != null && (bitten() || near(foe) <= 2)) {
				hero.handle(foe.pos);
				hero.next();
			} else if (h % 12 == 0) {
				hero.rest(false);
			}
		}
		if (ritual && !told) {
			told = true;
			caption("aranhas");
		}
		//o círculo floresceu: pega a Semente Ancestral e absorve
		Heap heap = null;
		for (Heap x : Dungeon.level.heaps.valueList()) if (x.peek() instanceof Grove.AncestralSeed) heap = x;
		if (s.done && absorbAt < 0 && hero.ready && hero.curAction == null) {
			Grove.AncestralSeed seed = hero.belongings.getItem(Grove.AncestralSeed.class);
			if (seed != null) {
				seed.execute(hero, "ABSORB");
				absorbAt = h;
				caption("absorve");
			} else if (heap != null) {
				//em cima da semente, o mesmo toque apanha; longe, anda até ela
				if (!picking) caption("floresceu");
				picking = true;
				if (hero.rooted) hero.rest(false); //presa nas vinhas: o turno precisa passar
				else hero.handle(heap.pos);
				hero.next();
			}
		}
		if (h % 3 == 0) capture(String.format("bosque_v_%04d", shots++));
		if (absorbAt > 0 && h >= absorbAt + 60) {
			AutoTest.log((Grove.opened(hero) ? "OK" : "FALHA") + " previa bosque: ritual e Semente Ancestral (" + shots + " quadros)");
			HeroSprite.followCamera = true;
			showUi();
			phase++;
			frame = 0;
		}
		if (seeds >= 3 && !s.done && !ritual && !guardian && sprouts() == 0 && h > 200) {
			showUi();
			fail("as mudas morreram e o circulo apagou");
			return;
		}
		if (h > 3000) {
			showUi();
			fail("o ritual nao terminou (" + Grove.Sprout.class.getSimpleName() + ": " + sprouts() + ")");
		}
	}

	/** distância da aranha até a muda mais perto */
	private static int near(Mob foe) {
		int best = Integer.MAX_VALUE;
		for (Mob sp : Dungeon.level.mobs) if (sp instanceof Grove.Sprout) best = Math.min(best, Dungeon.level.distance(foe.pos, sp.pos));
		return best;
	}

	private static void hideUi() {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g != null && !(g instanceof Window) && g.camera == PixelScene.uiCamera) g.visible = false;
		}
	}

	private static void showUi() {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g != null && g.camera == PixelScene.uiCamera) g.visible = true;
		}
	}

	private static boolean windowUp() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window && g.visible) return true;
		return false;
	}

	private static int sprouts() {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Grove.Sprout) n++;
		return n;
	}

	private static boolean bitten() {
		for (Mob m : Dungeon.level.mobs) if (m instanceof Grove.Sprout && m.HP < m.HT) return true;
		return false;
	}

	/** a aranha mais perto de uma muda */
	private static Mob foe() {
		Mob best = null;
		int bestD = Integer.MAX_VALUE;
		for (Mob m : Dungeon.level.mobs) {
			if (m.alignment != Char.Alignment.ENEMY || !m.isAlive()) continue;
			for (Mob sp : Dungeon.level.mobs) {
				if (!(sp instanceof Grove.Sprout)) continue;
				int d = Dungeon.level.distance(m.pos, sp.pos);
				if (d < bestD) { bestD = d; best = m; }
			}
		}
		return best;
	}

	/** a tela de talentos com a faixa 4 aberta: Elemental e depois Metamorfa */
	private static void talents(Hero hero) {
		if (frame == 2) openTalents(hero);
		if (frame == 30) {
			AutoTest.shotWindow("bosque_4_talentos_elemental", wnd);
			pane.scrollTo(0, scroll);
		}
		if (frame == 40) AutoTest.shotWindow("bosque_5_talentos_elemental_faixa4", wnd);
		if (frame == 42) {
			closeAll();
			hero.talents.clear();
			Talent.initClassTalents(hero);
			hero.subClass = HeroSubClass.FLAMELORD;
			Talent.initSubclassTalents(hero);
			openTalents(hero);
		}
		if (frame == 70) pane.scrollTo(0, scroll);
		if (frame == 80) {
			AutoTest.shotWindow("bosque_6_talentos_metamorfa_faixa4", wnd);
			boolean four = hero.talents.get(3).containsKey(Talent.DR_SOUL_WOLF) && hero.talentPointsAvailable(4) > 0;
			AutoTest.log((four ? "OK" : "FALHA") + " previa bosque: faixa 4 aberta com os talentos passivos");
		}
		if (frame == 82) {
			closeAll();
			phase++;
		}
	}

	private static void openTalents(Hero hero) {
		closeAll();
		final TalentsPane p = new TalentsPane(TalentButton.Mode.UPGRADE);
		pane = p;
		wnd = new Window() {
			{
				add(p);
				p.setRect(0, 0, 120, 10);
				float h = p.content().height();
				int max = (int) (PixelScene.uiCamera.height - 12);
				resize(120, (int) Math.min(h, max));
				p.setRect(0, 0, 120, Math.min(h, max));
				scroll = Math.max(0, h - max);
			}
		};
		GameScene.show(wnd);
	}

	private static int free(int near, int not) {
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = near + n;
			if (c != not && Dungeon.level.passable[c] && Actor.findChar(c) == null) return c;
		}
		return near;
	}

	/** marca para o vídeo: o texto em português fica no script que monta o vídeo */
	private static void caption(String text) {
		AutoTest.log("LEGENDA " + shots + " " + text);
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void shot(String name) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, -1, true);
		pixmap.dispose();
		AutoTest.log("OK previa bosque " + name);
	}

	/** só a clareira, com a câmera parada */
	private static void capture(String name) {
		int ww = Bosque.W * DungeonTilemap.SIZE * ZOOM, hh = Bosque.H * DungeonTilemap.SIZE * ZOOM;
		Point p = Camera.main.cameraToScreen(0, 0);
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
