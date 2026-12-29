package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.rings.RingOfAccuracy;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.james.Grove;
import com.qsr.customspd.james.TrialMobs;
import com.qsr.customspd.james.TrialTalents;
import com.qsr.customspd.james.Trials;
import com.qsr.customspd.levels.TrialLevel;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;

/**
 * Prévia e conferência das fases próprias (JAMES_VITRINE=prova:WARRIOR, prova:ARCHER ou prova:SPECTRAL):
 * o morador de Camulodun, a passagem, a fase jogada até o fim (vida sempre cheia) e a faixa 4 aberta.
 * Na fase a câmera fica parada no mapa inteiro e grava um quadro a cada 3.
 */
public class TrialShow {

	private static final String ARG = System.getenv("JAMES_VITRINE");
	public static final boolean ON = ARG != null && ARG.startsWith("prova:");

	public static HeroClass heroClass() {
		return HeroClass.valueOf(ARG.substring(6));
	}

	/**
	 * JAMES_MEDIR=arquivo do herói guardado (andar 79): joga a fase com ele, sem encher a vida, bebendo poção de
	 * cura abaixo de 40%, e escreve uma linha MEDIDA com o que aconteceu. Sem os talentos da coroa, que ele não
	 * teria antes da fase. Não grava quadros.
	 */
	private static final String MEDIR = System.getenv("JAMES_MEDIR");
	private static boolean loaded = false;
	private static int lowest = 100, drinks = 0, falls = 0, start = 0;
	private static float lastWave = 0;

	private static int still = 0;
	private static float lastTime = -1;

	private static final int ZOOM = 2;
	private static int phase = 0, frame = 0, here = 0, total = 0, shots = 0, enteredAt = -1, wonAt = -1;
	private static boolean started = false, gateLost = false;
	private static String dir, name;

	public static boolean busy() {
		return ON && started;
	}

	public static void frame(String d) {
		dir = d;
		started = true;
		Game.fixedStep = 1 / 30f;
		if (++total > 40000) {
			fail("tempo esgotado na etapa " + phase);
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null || Dungeon.hero == null) return;
		Hero hero = Dungeon.hero;
		frame++;
		if (MEDIR == null) hero.HP = hero.HT;
		else if (!loaded) {
			load();
			return;
		} else if (!hero.isAlive()) {
			report(hero, "morreu");
			return;
		}
		try {
			Trials.Trial trial = Trials.of(hero.heroClass);
			name = "prova_" + hero.heroClass.name().toLowerCase(java.util.Locale.ROOT);
			switch (phase) {
				case 0: start(hero); break;
				case 1: village(hero); break;
				case 2: passage(hero); break;
				case 3: fight(hero, trial); break;
				case 4: talents(hero); break;
				default:
					Game.fixedStep = 0;
					HeroSprite.followCamera = true;
					AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa prova etapa " + phase + ": " + e);
			for (int i = 0; i < Math.min(8, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			phase = 9;
		}
	}

	private static void load() {
		loaded = true;
		frame = 0;
		try {
			String slot = com.qsr.customspd.GamesInProgress.gameFile(com.qsr.customspd.GamesInProgress.curSlot);
			com.watabou.utils.FileUtils.getFileHandle(slot).writeBytes(java.nio.file.Files.readAllBytes(new java.io.File(MEDIR).toPath()), false);
			InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
			Game.switchScene(InterlevelScene.class);
		} catch (Exception e) {
			fail("nao abriu o heroi: " + e);
		}
	}

	private static void report(Hero hero, String end) {
		showUi();
		if (end.startsWith("nao") && Dungeon.level instanceof TrialLevel) {
			Trials.Fight f = hero.buff(Trials.Fight.class);
			StringBuilder sb = new StringBuilder("MEDIDA-detalhe onda=" + (f == null ? -1 : f.wave) + " heroi=" + hero.pos % Dungeon.level.width() + "," + hero.pos / Dungeon.level.width());
			for (Mob m : Dungeon.level.mobs) if (m instanceof TrialMobs.Foe) sb.append(" | ").append(m.getClass().getSimpleName()).append(' ').append(m.pos % Dungeon.level.width()).append(',').append(m.pos / Dungeon.level.width()).append(' ').append(m.HP).append('/').append(m.HT).append(' ').append(m.state.getClass().getSimpleName()).append(Dungeon.level.heroFOV[m.pos] ? " visto" : " oculto").append(m.invisible > 0 ? " invisivel" : "");
			sb.append(" || turno=").append(com.qsr.customspd.actors.Actor.now()).append(" pronto=").append(hero.ready).append(" acao=").append(hero.curAction).append(" vivo=").append(hero.isAlive()).append(" paralisado=").append(hero.paralysed);
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window && g.visible) sb.append(" janela=").append(g.getClass().getName());
			for (com.qsr.customspd.actors.buffs.Buff bf : hero.buffs()) sb.append(" ").append(bf.getClass().getSimpleName());
			AutoTest.log(sb.toString());
		}
		com.qsr.customspd.items.potions.PotionOfHealing p = hero.belongings.getItem(com.qsr.customspd.items.potions.PotionOfHealing.class);
		AutoTest.log("MEDIDA " + hero.heroClass + " " + new java.io.File(MEDIR).getName() + " " + end + " nivel=" + hero.lvl + " vida=" + hero.HT
				+ " menor_vida=" + lowest + "% pocoes_bebidas=" + drinks + " sobraram=" + (p == null ? 0 : p.quantity()) + " portao_caiu=" + falls);
		Game.fixedStep = 0;
		AutoTest.finish();
		phase = 9;
	}

	private static void fail(String why) {
		AutoTest.log("FALHA previa prova: " + why);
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

	private static int arrived(String level) {
		if (level == null || !level.equals(Dungeon.levelName)) return here = 0;
		return ++here;
	}

	/** o herói como quem chega no andar 82 */
	private static void start(Hero hero) {
		if (MEDIR != null) {
			if (frame == 5) {
				hero.armorAbility = null;
				if (hero.talents.size() > 3) {
					for (com.qsr.customspd.actors.hero.Talent t : new java.util.ArrayList<>(hero.talents.get(3).keySet())) {
						if (t.power() < 0) hero.talents.get(3).remove(t);
					}
				}
				Trials.state(hero).done = false;
			}
			if (frame == 20) go("Camulodun");
			return;
		}
		if (frame == 1) {
			while (hero.lvl < 33) hero.earnExp(hero.maxExp() - hero.exp, TrialShow.class);
			RingOfAccuracy ring = new RingOfAccuracy();
			ring.upgrade(6);
			ring.identify();
			ring.doEquip(hero);
			if (hero.belongings.weapon() != null) {
				MeleeWeapon w = (MeleeWeapon) hero.belongings.weapon();
				w.upgrade(14);
				w.identify();
			}
			hero.STR = 20;
		}
		if (frame == 20) go("Camulodun");
	}

	private static void village(Hero hero) {
		int h = arrived("Camulodun");
		if (h == 30) {
			Mob giver = null;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Trials.Giver) giver = m;
			if (giver == null) {
				fail("o morador nao esta em Camulodun");
				return;
			}
			place(hero, free(giver.pos, -1));
			((Trials.Giver) giver).interact(hero);
		}
		if (h == 70 && MEDIR == null) shot(name + "_1_missao");
		if (h == 72) {
			closeAll();
			Trials.state(hero).taken = true;
		}
		if (h == 80) go(Grove.floorName());
	}

	private static void passage(Hero hero) {
		int h = arrived(Grove.floorName());
		Trials.State s = Trials.state(hero);
		if (h == 30) {
			if (s.door < 0) {
				fail("a passagem nao abriu");
				return;
			}
			int room = -1;
			for (int n : PathFinder.NEIGHBOURS4) if (Dungeon.level.passable[s.door + n]) room = s.door + n;
			place(hero, room);
		}
		if (h >= 40 && enteredAt < 0 && hero.pos != s.door && hero.ready && hero.curAction == null) {
			hero.handle(s.door);
			hero.next();
		}
		if (enteredAt < 0 && hero.pos == s.door && windowUp()) enteredAt = h;
		if (enteredAt > 0 && h == enteredAt + 20) {
			if (MEDIR == null) shot(name + "_2_passagem");
			closeAll();
			go(Trials.of(hero.heroClass).level);
		}
		if (enteredAt < 0 && h == 400) fail("o heroi nao entrou na passagem");
	}

	private static void fight(Hero hero, Trials.Trial trial) {
		if (trial == null) return;
		int h = arrived(trial.level);
		if (h == 0) return;
		TrialLevel level = (TrialLevel) Dungeon.level;
		if (h == 20) {
			closeAll();
			HeroSprite.followCamera = false;
			Camera.main.zoom(ZOOM);
			Camera.main.setCenterOffset(0, 0);
			Camera.main.snapTo(level.w() * DungeonTilemap.SIZE / 2f, level.h() * DungeonTilemap.SIZE / 2f);
		}
		if (h < 20) return;
		hideUi();
		if (MEDIR != null) {
			if (start == 0) start = h;
			lowest = Math.min(lowest, hero.HP * 100 / hero.HT);
			Trials.Fight fight = hero.buff(Trials.Fight.class);
			if (fight != null) {
				if (fight.wave < lastWave) falls++;
				lastWave = fight.wave;
			}
			if (hero.HP * 100 < hero.HT * 40 && hero.ready && hero.curAction == null) {
				com.qsr.customspd.items.potions.PotionOfHealing p = hero.belongings.getItem(com.qsr.customspd.items.potions.PotionOfHealing.class);
				if (p != null && hero.buff(com.qsr.customspd.actors.buffs.Healing.class) == null) {
					drinks++;
					p.execute(hero, "DRINK");
					return;
				}
			}
			if (falls >= 3) {
				report(hero, "portao_caiu_3_vezes");
				return;
			}
			if (Trials.done(hero)) {
				report(hero, "venceu");
				return;
			}
		}
		//um encanto ou algo parecido pode barrar o golpe sem gastar turno: parado há muito tempo, espera um turno
		if (com.qsr.customspd.actors.Actor.now() != lastTime) {
			lastTime = com.qsr.customspd.actors.Actor.now();
			still = h;
		}
		if (h - still > 60 && hero.ready && !windowUp()) {
			hero.rest(false);
			still = h;
		} else if (hero.ready && hero.curAction == null && !windowUp()) act(hero, level, trial, h);
		if (MEDIR == null && h % 4 == 0) capture(level, String.format("%s_v_%05d", name, shots++));
		if (Trials.done(hero) && wonAt < 0) wonAt = h;
		if (wonAt > 0 && h >= wonAt + 40) {
			showUi();
			AutoTest.log((hero.tier4Open() ? "OK" : "FALHA") + " previa prova " + hero.heroClass + ": fase vencida e faixa 4 aberta (" + shots + " quadros, " + h + " quadros de jogo)");
			phase++;
		}
		if (h > 9000) {
			if (MEDIR != null) {
				report(hero, "nao_terminou");
				return;
			}
			showUi();
			fail("a fase nao terminou");
		}
	}

	private static int talentFrame = 0;

	/** depois de vencer: os três talentos sobem, fazem efeito, a coroa não soma outros, e a tela deles */
	private static void talents(Hero hero) {
		int t = ++talentFrame;
		if (t == 5) {
			//a tela só mostra a faixa 4 com subclasse escolhida
			hero.subClass = hero.heroClass.subClasses()[0];
			Talent.initSubclassTalents(hero);
			Talent[] own = TrialTalents.of(hero.heroClass);
			for (Talent talent : own) while (hero.pointsInTalent(talent) < 3) hero.upgradeTalent(talent);
			int before = hero.talents.get(3).size();
			hero.armorAbility = hero.heroClass.armorAbilities()[0];
			Talent.initArmorTalents(hero);
			check(hero.talents.get(3).size() == before && hero.talents.get(3).containsKey(own[0]), "a coroa nao soma talentos (" + before + ")");
			effects(hero);
		}
		if (t == 40) {
			showUi();
			closeAll();
			com.qsr.customspd.windows.WndHero.lastIdx = 1;
			GameScene.show(new com.qsr.customspd.windows.WndHero());
		}
		if (t == 70) {
			//rola a lista até a faixa 4
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) scroll((com.watabou.noosa.Group) g);
		}
		if (t == 90) shot(name + "_3_talentos");
		if (t == 92) {
			closeAll();
			phase++;
		}
	}

	private static void scroll(com.watabou.noosa.Group group) {
		for (Gizmo g : group.snapshot()) {
			if (g instanceof com.qsr.customspd.ui.ScrollPane) ((com.qsr.customspd.ui.ScrollPane) g).scrollTo(0, 1000);
			if (g instanceof com.watabou.noosa.Group) scroll((com.watabou.noosa.Group) g);
		}
	}

	private static void effects(Hero hero) {
		int cell = free(hero.pos, -1);
		TrialMobs.Shade dummy = new TrialMobs.Shade();
		TrialMobs.spawnAt((TrialLevel) Dungeon.level, dummy, cell, hero);
		switch (hero.heroClass) {
			case WARRIOR: {
				int last = 0;
				for (int i = 0; i < 6; i++) last = TrialTalents.onHit(hero, dummy, 100);
				check(last == 130, "torcida no sexto golpe: " + last);
				hero.HP = hero.HT / 2;
				TrialTalents.onKill(dummy, hero);
				check(hero.HP > hero.HT / 2, "sangue de gladiador cura");
				break;
			}
			case ARCHER: {
				TrialTalents.onTurn(hero);
				check(hero.shielding() >= Math.round(hero.HT * 0.15f), "portao de ferro da escudo: " + hero.shielding());
				break;
			}
			default: {
				hero.HP = hero.HT / 5;
				TrialTalents.onTurn(hero);
				check(hero.invisible > 0, "sumir na neve");
				hero.HP = hero.HT;
			}
		}
		dummy.die(null);
	}

	private static void check(boolean ok, String what) {
		AutoTest.log((ok ? "OK" : "FALHA") + " talentos da prova " + Dungeon.hero.heroClass + ": " + what);
	}

	private static void act(Hero hero, TrialLevel level, Trials.Trial trial, int h) {
		Mob best = null;
		for (Mob m : level.mobs) {
			if (!(m instanceof TrialMobs.Foe) || !m.isAlive()) continue;
			if (!level.heroFOV[m.pos]) continue;
			if (best == null || level.distance(hero.pos, m.pos) < level.distance(hero.pos, best.pos)) best = m;
		}
		int target = -1;
		if (trial == Trials.Trial.FORTRESS) {
			//do alto da muralha: fica perto do fosso e atira
			int post = level.cellOf('G') - 2 * level.width();
			com.qsr.customspd.items.weapon.SpiritBow bow = hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
			if (best != null && bow != null) {
				if (clear(hero.pos, best.pos)) {
					bow.knockArrow().cast(hero, best.pos);
					return;
				}
				//o portão fica na frente: anda pela muralha até ter linha de tiro
				int spot = -1;
				for (int c = 0; c < level.length(); c++) {
					if (c / level.width() > 5 || !level.passable[c] || c == hero.pos || !clear(c, best.pos)) continue;
					if (spot < 0 || level.distance(hero.pos, c) < level.distance(hero.pos, spot)) spot = c;
				}
				if (spot >= 0) target = spot;
			} else if (hero.pos != post) target = post;
		} else if (trial == Trials.Trial.ARENA) {
			if (best != null && level.distance(hero.pos, best.pos) <= 4) target = best.pos;
			else if (hero.pos != level.cellOf('c')) target = level.cellOf('c');
		} else {
			//anda alguns passos pelo caminho até o algoz; o mapa ainda não visto não serve de alvo direto
			if (best != null) target = best.pos;
			else {
				com.watabou.utils.PathFinder.Path path = PathFinder.find(hero.pos, level.cellOf('X') + level.width(), level.passable);
				if (path != null && !path.isEmpty()) {
					int step = hero.pos;
					for (int i = 0; i < 2 && !path.isEmpty(); i++) step = path.removeFirst();
					target = step;
				}
			}
		}
		if (target >= 0 && target != hero.pos && hero.handle(target)) {
			hero.next();
		} else if (h % 10 == 0) {
			hero.rest(false);
		}
	}

	private static boolean clear(int from, int to) {
		return new com.qsr.customspd.mechanics.Ballistica(from, to, com.qsr.customspd.mechanics.Ballistica.PROJECTILE).collisionPos == to;
	}

	private static void place(Hero hero, int cell) {
		hero.pos = cell;
		hero.sprite.place(cell);
		Dungeon.observe();
		GameScene.updateFog();
		Camera.main.snapTo(hero.sprite.center());
	}

	private static int free(int near, int not) {
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = near + n;
			if (c != not && Dungeon.level.passable[c] && com.qsr.customspd.actors.Actor.findChar(c) == null) return c;
		}
		return near;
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

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void shot(String n) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + n + ".png"), pixmap, -1, true);
		pixmap.dispose();
	}

	/** só o mapa, com a câmera parada */
	private static void capture(TrialLevel level, String n) {
		int ww = level.w() * DungeonTilemap.SIZE * ZOOM, hh = level.h() * DungeonTilemap.SIZE * ZOOM;
		Point p = Camera.main.cameraToScreen(0, 0);
		float k = Gdx.graphics.getBackBufferWidth() / (float) Game.width;
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		int x = Math.max(0, Math.round(p.x * k)), w = Math.min(bw - x, Math.round(ww * k));
		int h = Math.round(hh * k);
		int y = Math.max(0, bh - Math.round(p.y * k) - h);
		h = Math.min(bh - y, h);
		Pixmap pixmap = Pixmap.createFromFrameBuffer(x, y, w, h);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + n + ".png"), pixmap, 6, true);
		pixmap.dispose();
	}
}
