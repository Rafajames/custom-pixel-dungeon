package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.james.Masters;
import com.qsr.customspd.james.Regions;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.ui.TalentButton;
import com.qsr.customspd.ui.TalentsPane;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.scenes.PixelScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

/**
 * Prévia do Pergaminho dos Três Mestres (JAMES_VITRINE=mestres): a conversa com o Taverneiro em Camulodun, a luta
 * de verdade com os três ecos (andares 85, 91 e 96), a entrega e a tela de talentos com os pontos livres.
 * Diz também quantos turnos cada luta levou e quanta vida o herói perdeu.
 */
public class MasterShow {

	public static final boolean ON = "mestres".equals(System.getenv("JAMES_VITRINE"));

	private static int phase = 0, here = 0, total = 0, shots = 0, hits = 0, lost = 0, lastHp = 0, wonAt = -1;
	private static boolean started = false, met = false;
	private static String dir;
	private static Window wnd;

	public static boolean busy() { return ON && started; }

	public static void frame(String d) {
		dir = d;
		started = true;
		Game.fixedStep = 1 / 30f;
		if (++total > 20000) { fail("tempo esgotado na etapa " + phase); return; }
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null || Dungeon.hero == null) return;
		Hero hero = Dungeon.hero;
		try {
			switch (phase) {
				case 0: start(hero); break;
				case 1: ask(hero); break;
				case 2: case 3: case 4: fight(hero, phase - 2); break;
				case 5: deliver(hero); break;
				default:
					Game.fixedStep = 0;
					AutoTest.log("OK previa mestres");
					AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa mestres etapa " + phase + ": " + e);
			for (int i = 0; i < Math.min(6, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			phase = 9;
		}
	}

	private static void fail(String why) {
		AutoTest.log("FALHA previa mestres: " + why);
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
		met = false;
		wonAt = -1;
	}

	/** Lutador no nível de quem chega ao 85 (perto do 34), com luvas e armadura melhoradas como nas partidas do robô */
	private static void start(Hero hero) {
		if (++here != 5) return;
		com.qsr.customspd.james.Cheats.set(0, false);
		hero.subClass = hero.heroClass.subClasses()[0];
		Talent.initSubclassTalents(hero);
		while (hero.lvl < 34) hero.earnExp(hero.maxExp() - hero.exp, MasterShow.class);
		hero.STR = 17;
		for (int i = 0; i < 8; i++) {
			hero.belongings.weapon.upgrade();
			hero.belongings.armor.upgrade();
		}
		hero.HP = hero.HT;
		go(Towns.KEYS[3]);
	}

	private static Towns.TownFolk keeper() {
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Towns.TownFolk && ((Towns.TownFolk) m).folk().name.startsWith("Dáire")) return (Towns.TownFolk) m;
		}
		return null;
	}

	private static void place(Hero hero, int near) {
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = near + n;
			if (!Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
			hero.pos = c;
			hero.sprite.place(c);
			break;
		}
		Dungeon.observe();
		GameScene.updateFog();
		Camera.main.snapTo(hero.sprite.center());
	}

	private static void ask(Hero hero) {
		if (!Towns.KEYS[3].equals(Dungeon.levelName)) return;
		here++;
		if (here == 30) { place(hero, keeper().pos); keeper().talk(hero); }
		if (here == 60) shot("mestres_1_taverneiro");
		if (here == 62) { closeAll(); Masters.state(hero).taken = true; go(Regions.floor(Masters.floorNumber(0))); }
	}

	private static void fight(Hero hero, int who) {
		if (!Regions.floor(Masters.floorNumber(who)).equals(Dungeon.levelName)) return;
		here++;
		Masters.Echo echo = null;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Masters.Echo) echo = (Masters.Echo) m;
		if (here < 25) return;
		if (!met) {
			if (echo == null) { fail("eco ausente: " + Dungeon.levelName); return; }
			//só o eco e o herói, para a luta caber no vídeo
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m != echo && m.alignment == com.qsr.customspd.actors.Char.Alignment.ENEMY) { m.destroy(); if (m.sprite != null) m.sprite.killAndErase(); }
			met = true;
			hero.HP = hero.HT;
			lastHp = hero.HP;
			lost = hits = 0;
			place(hero, echo.pos);
			echo.aggro(hero);
			AutoTest.log("LEGENDA " + shots + " eco" + who + " vida " + echo.HT + " heroi " + hero.HT);
		}
		if (hero.HP < lastHp) lost += lastHp - hero.HP;
		if (hero.HP < hero.HT / 3) hero.HP = hero.HT;
		lastHp = hero.HP;
		ui(false);
		if (here % 3 == 0) shot(String.format("mestres_v_%04d", shots++));
		if (hero.ready && hero.curAction == null) {
			if (echo != null && echo.isAlive()) {
				if (Dungeon.level.heroFOV[echo.pos]) { hero.handle(echo.pos); hero.next(); hits++; }
				else hero.rest(false);
			} else {
				Heap heap = null;
				for (Heap h : Dungeon.level.heaps.valueList()) if (h.peek() instanceof Masters.Piece) heap = h;
				if (heap != null) { hero.handle(heap.pos); hero.next(); }
			}
		}
		if ((Masters.state(hero).parts & (1 << who)) != 0 && wonAt < 0) {
			wonAt = here;
			AutoTest.log("OK previa mestres eco " + who + ": " + hits + " acoes, heroi perdeu " + lost + " de " + hero.HT);
		}
		if (wonAt > 0 && here == wonAt + 40) go(who < 2 ? Regions.floor(Masters.floorNumber(who + 1)) : Towns.KEYS[3]);
		if (here > 5000) fail("luta longa: eco " + who);
	}

	private static void deliver(Hero hero) {
		if (!Towns.KEYS[3].equals(Dungeon.levelName)) return;
		here++;
		if (here == 30) { place(hero, keeper().pos); keeper().talk(hero); }
		if (here == 60) shot("mestres_2_entrega");
		if (here == 62) { closeAll(); GameScene.show(new com.qsr.customspd.windows.WndUseItem(null, hero.belongings.getItem(Masters.MasterScroll.class))); }
		if (here == 90) shot("mestres_3_pergaminho");
		if (here == 92) { closeAll(); hero.belongings.getItem(Masters.MasterScroll.class).execute(hero, Masters.MasterScroll.AC_READ); }
		if (here == 93) { ui(false); AutoTest.log("LEGENDA " + shots + " leitura"); }
		if (here == 131) ui(true);
		if (here > 92 && here < 130 && here % 3 == 0) shot(String.format("mestres_v_%04d", shots++));
		if (here == 135) {
			//uma build de exemplo: gasta 20 pontos e deixa o resto livre
			for (int i = 0; i < 20; i++) spendOne(hero);
			final TalentsPane p = new TalentsPane(TalentButton.Mode.UPGRADE);
			wnd = new Window() {
				{
					add(p);
					resize(120, (int) (PixelScene.uiCamera.height - 16));
					p.setRect(0, 0, 120, height);
				}
			};
			GameScene.show(wnd);
		}
		if (here == 165) { AutoTest.shotWindow("mestres_4_talentos", wnd); phase++; }
	}

	private static void spendOne(Hero hero) {
		for (int tier = 1; tier <= 3; tier++) for (Talent t : hero.talents.get(tier - 1).keySet()) {
			if (hero.talentPointsAvailable(tier) > 0 && hero.pointsInTalent(t) < t.maxPoints()) { hero.upgradeTalent(t); return; }
		}
	}

	/** no vídeo só o cenário, sem a interface por cima */
	private static void ui(boolean on) {
		for (Gizmo g : Game.scene().snapshot()) if (g != null && !(g instanceof Window) && g.camera == PixelScene.uiCamera) g.visible = on;
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void shot(String name) {
		Pixmap p = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), p, 6, true);
		p.dispose();
	}
}
