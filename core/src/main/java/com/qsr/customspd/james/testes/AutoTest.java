package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.AldricBlade;
import com.qsr.customspd.james.Ambient;
import com.qsr.customspd.james.ArcaneBow;
import com.qsr.customspd.james.ArcaneCore;
import com.qsr.customspd.james.Arrows;
import com.qsr.customspd.james.Besteiro;
import com.qsr.customspd.james.Breach;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Druid;
import com.qsr.customspd.james.MetaForm;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.Elements;
import com.qsr.customspd.james.Ending;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.FixedSprite;
import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.Forja;
import com.qsr.customspd.james.Fragments;
import com.qsr.customspd.james.SalvageBench;
import com.qsr.customspd.james.FrostArmor;
import com.qsr.customspd.james.Fx;
import com.qsr.customspd.james.GasBlast;
import com.qsr.customspd.james.GreatStaff;
import com.qsr.customspd.james.Guardian;
import com.qsr.customspd.james.HammerQuest;
import com.qsr.customspd.james.Hazards;
import com.qsr.customspd.james.IceSheet;
import com.qsr.customspd.james.ItemFx;
import com.qsr.customspd.james.MasterKey;
import com.qsr.customspd.james.Masters;
import com.qsr.customspd.james.Merchant;
import com.qsr.customspd.james.NewMobs;
import com.qsr.customspd.james.News;
import com.qsr.customspd.james.Phasing;
import com.qsr.customspd.james.Place;
import com.qsr.customspd.james.Portal;
import com.qsr.customspd.james.PowerCore;
import com.qsr.customspd.james.PowerShortcut;
import com.qsr.customspd.james.Powers;
import com.qsr.customspd.james.Priestess;
import com.qsr.customspd.james.Rarity;
import com.qsr.customspd.james.Regions;
import com.qsr.customspd.james.RescueTasks;
import com.qsr.customspd.james.Scaling;
import com.qsr.customspd.james.SharpenRune;
import com.qsr.customspd.james.Slingshot;
import com.qsr.customspd.james.StaffSpecial;
import com.qsr.customspd.james.Staves;
import com.qsr.customspd.james.StormArmor;
import com.qsr.customspd.james.Story;
import com.qsr.customspd.james.TeleportRune;
import com.qsr.customspd.james.QuestLine;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.TransmutationRecipe;
import com.qsr.customspd.james.VampireArmor;
import com.qsr.customspd.james.Villager;
import com.qsr.customspd.james.Weapons;
import com.qsr.customspd.james.WindWand;
import com.qsr.customspd.james.WndFloors;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.james.WndWorld;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.GamesInProgress;
import com.qsr.customspd.SPDSettings;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.CustomMob;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Teste automático (só no computador do GitHub, com a variável JAMES_AUTOTEST apontando para uma pasta):
 * entra em todos os andares, cria os inimigos e armas novos, tira fotos e grava um relatório.
 */
public class AutoTest {

	private static final String DIR = System.getenv("JAMES_AUTOTEST");

	private static ArrayList<String> floors;
	private static int index = -1; // -1: começando a partida
	private static int frames, waiting;
	private static boolean asked;

	public static boolean active() {
		return DIR != null;
	}

	/** o que o teste dos andares tem de ter feito; sem isso, "nenhuma falha" quer dizer que nada foi testado */
	private static final String[] MUST = {"OK andar ", "OK varinha de gelo", "OK medida poder ", "OK medida especial ", "OK medidas feitas",
			"OK salvar e abrir", "OK volta-no-tempo", "OK escadas", "OK voltar para a arena"};
	private static final int[] ran = new int[MUST.length];

	/** no fim do teste dos andares: acusa o que não rodou */
	private static void checkRan() {
		for (int i = 0; i < MUST.length; i++) if (ran[i] == 0) log("FALHA não rodou: " + MUST[i].substring(3).trim());
		if (floors == null || ran[0] < floors.size()) log("FALHA andares: " + ran[0] + " de " + (floors == null ? 0 : floors.size()));
	}

	static void log(String line) {
		for (int i = 0; i < MUST.length; i++) if (line.startsWith(MUST[i])) ran[i]++;
		System.out.println("AUTOTESTE " + line);
		Gdx.files.absolute(DIR + "/relatorio.txt").writeString(line + "\n", true, "UTF-8");
	}

	private static boolean idiomaPronto = false;

	/** o teste e as prévias rodam em português; JAMES_IDIOMA=en roda em inglês */
	private static void idioma() {
		if (idiomaPronto) return;
		idiomaPronto = true;
		com.qsr.customspd.messages.Languages lang = "en".equals(System.getenv("JAMES_IDIOMA"))
				? com.qsr.customspd.messages.Languages.ENGLISH : com.qsr.customspd.messages.Languages.PORTUGUESE;
		com.qsr.customspd.SPDSettings.language(lang);
		com.qsr.customspd.messages.Messages.setup(lang);
	}

	/** chamado depois de cada quadro desenhado */
	public static void frame() {
		if (!active()) return;
		idioma();
		try {
			step();
		} catch (Throwable e) {
			fail(e);
		}
	}

	private static void fail(Throwable e) {
		StringBuilder text = new StringBuilder("FALHA " + current() + ": " + e);
		for (int i = 0; i < Math.min(6, e.getStackTrace().length); i++) text.append(" | ").append(e.getStackTrace()[i]);
		log(text.toString());
		next();
	}

	private static String current() {
		return index < 0 ? "inicio" : index < floors.size() ? "andar " + floors.get(index) : "armas";
	}

	private static void next() {
		index++;
		asked = false;
		frames = waiting = 0;
	}

	private static int travel = 0;

	/** arenas fotografadas no fim do teste (para conferir o desenho no tileset de verdade) */
	private static final String[] ARENA_SHOTS = {"lagarto", "aranha", "rasgador", "olho", "prototipo", "mimico", "dragaoprof", "maquina", "trevas", "dragaov", "diamante", "fornalha", "demonio", "elemental", "troll", "bruxa", "ratazana", "lich", "golem", "general", "sombrio"};
	private static int shotIdx = 0, shotFrames = 0;

	private static int shotWait = 0;

	private static void arenaShots() {
		if (!(Dungeon.level instanceof com.qsr.customspd.levels.BossFloor) || !(Game.scene() instanceof GameScene)) {
			shotIdx = ARENA_SHOTS.length;
			return;
		}
		com.qsr.customspd.levels.BossFloor f = (com.qsr.customspd.levels.BossFloor) Dungeon.level;
		String k = ARENA_SHOTS[shotIdx];
		if (shotFrames == 0) {
			//só mexe nos monstros com a vez do herói (o turno dos outros roda em outra linha de execução
			//e trocar a lista no meio dava ConcurrentModificationException em Actor.process)
			if (!Dungeon.hero.ready && ++shotWait < 600) return;
			shotWait = 0;
			try {
				for (Mob m : f.mobs.toArray(new Mob[0])) if (m instanceof com.qsr.customspd.james.boss.BossMob || m instanceof com.qsr.customspd.james.boss.Props.Prop) { m.destroy(); if (m.sprite != null) m.sprite.killAndErase(); }
				f.kind = k;
				f.region = com.qsr.customspd.james.boss.Bosses.def(k).tileset;
				f.state = com.qsr.customspd.levels.BossFloor.APPROACH;
				f.enterArena(false);
				f.showStairsForPhoto();
				Game.resetScene();
			} catch (Throwable e) {
				log("FALHA foto arena " + k + ": " + e);
				shotIdx++;
				return;
			}
		}
		shotFrames++;
		Dungeon.hero.HP = Dungeon.hero.HT;
		if (shotFrames == 10) {
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
			Arrays.fill(Dungeon.level.visited, true);
			Arrays.fill(Dungeon.level.heroFOV, true);
			GameScene.updateFog();
			for (Mob mob : Dungeon.level.mobs) if (mob.sprite != null) mob.sprite.visible = true;
		}
		if (shotFrames >= 10 && shotFrames < 40) {
			float w = Dungeon.level.width() * DungeonTilemap.SIZE;
			float h = Dungeon.level.height() * DungeonTilemap.SIZE;
			Camera.main.zoom(Math.min(Game.width / w, Game.height / h));
			Camera.main.snapTo(w / 2, h / 2);
		}
		if (shotFrames == 38) for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
		if (shotFrames < 40) return;
		shot("arena_" + k);
		log("OK foto arena " + k);
		shotIdx++;
		shotFrames = 0;
	}

	/** prévia: a tela de talentos com os poderes nas faixas (o herói do teste e o Elemental) */
	private static final com.qsr.customspd.actors.hero.HeroClass[] TALENT_SHOTS = {null, com.qsr.customspd.actors.hero.HeroClass.DRUID,
			com.qsr.customspd.actors.hero.HeroClass.FIGHTER, com.qsr.customspd.actors.hero.HeroClass.SUMMONER};
	private static int talentShot = 0, talentFrames = 0, talentLvl;
	private static com.qsr.customspd.actors.hero.HeroClass talentCls;
	private static com.qsr.customspd.actors.hero.HeroSubClass talentSub;
	private static com.qsr.customspd.actors.hero.abilities.ArmorAbility talentAbil;
	private static com.qsr.customspd.ui.TalentsPane talentPane;
	private static float talentScroll;
	private static ArrayList<java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer>> talentOld;
	private static Window talentWnd;

	private static void talentShots() {
		if (!(Game.scene() instanceof GameScene)) {
			talentShot = TALENT_SHOTS.length;
			return;
		}
		Hero hero = Dungeon.hero;
		if (talentFrames == 0) {
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
		}
		if (talentFrames == 5) {
			try {
				talentLvl = hero.lvl;
				talentCls = hero.heroClass;
				talentSub = hero.subClass;
				talentAbil = hero.armorAbility;
				talentOld = new ArrayList<>(hero.talents);
				com.qsr.customspd.actors.hero.HeroClass c = TALENT_SHOTS[talentShot] == null ? hero.heroClass : TALENT_SHOTS[talentShot];
				hero.heroClass = c;
				hero.subClass = c.subClasses()[0];
				hero.armorAbility = c.armorAbilities().length > 0 ? c.armorAbilities()[0] : null;
				hero.talents.clear();
				com.qsr.customspd.actors.hero.Talent.initClassTalents(c, hero.talents);
				com.qsr.customspd.actors.hero.Talent.initSubclassTalents(c.subClasses()[0], hero.talents);
				if (c.armorAbilities().length > 0) com.qsr.customspd.actors.hero.Talent.initArmorTalents(c.armorAbilities()[0], hero.talents);
				//um ponto em cada poder até a faixa 4, como um herói no nível 25
				hero.lvl = 45;
				for (int tier = 1; tier <= 4; tier++) for (com.qsr.customspd.actors.hero.Talent x : Fists.powerTalents(c, tier)) hero.talents.get(tier - 1).put(x, 1);
				final com.qsr.customspd.ui.TalentsPane pane = new com.qsr.customspd.ui.TalentsPane(com.qsr.customspd.ui.TalentButton.Mode.UPGRADE);
				talentPane = pane;
				talentWnd = new Window() {
					{
						add(pane);
						pane.setRect(0, 0, 120, 10);
						float h = pane.content().height();
						int max = (int) (com.qsr.customspd.scenes.PixelScene.uiCamera.height - 12);
						resize(120, (int) Math.min(h, max));
						pane.setRect(0, 0, 120, Math.min(h, max));
						talentScroll = Math.max(0, h - max);
					}
				};
				GameScene.show(talentWnd);
			} catch (Throwable e) {
				log("FALHA prévia talentos: " + e);
				restoreTalents(hero);
				talentShot++;
				talentFrames = 0;
				return;
			}
		}
		if (++talentFrames == 25) {
			shotWindow("talentos_" + hero.heroClass.name().toLowerCase() + "_1", talentWnd);
			//a segunda foto mostra o fim da lista (faixas 4 a 6)
			if (talentPane != null) talentPane.scrollTo(0, talentScroll);
			return;
		}
		if (talentFrames < 35) return;
		String name = "talentos_" + hero.heroClass.name().toLowerCase();
		shotWindow(name + "_2", talentWnd);
		log("OK prévia " + name);
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
		restoreTalents(hero);
		talentShot++;
		talentFrames = 0;
	}

	private static void restoreTalents(Hero hero) {
		if (talentOld == null) return;
		hero.talents.clear();
		hero.talents.addAll(talentOld);
		hero.heroClass = talentCls;
		hero.subClass = talentSub;
		hero.armorAbility = talentAbil;
		hero.lvl = talentLvl;
		talentOld = null;
	}

	/** prévia: abre a ficha de cada item mudado neste branch (JAMES_FICHAS) e fotografa */
	private static ArrayList<Item> fichas;
	private static int ficha = 0, fichaFrames = 0;
	private static Window fichaWnd;

	private static void fichaShots() {
		if (fichas == null) {
			try {
				fichas = ItemCheck.changed(new ItemCheck.Log() { @Override public void line(String l) { log(l); } });
			} catch (Throwable e) {
				log("FALHA prévia dos itens: " + e);
				fichas = new ArrayList<>();
			}
			if (!fichas.isEmpty()) log("INFO prévia de " + fichas.size() + " item(ns)");
			return;
		}
		if (!(Game.scene() instanceof GameScene)) {
			ficha = fichas.size();
			return;
		}
		Item item = fichas.get(ficha);
		if (fichaFrames == 0) {
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
		}
		if (fichaFrames == 5) {
			try {
				fichaWnd = new com.qsr.customspd.windows.WndInfoItem(item);
				GameScene.show(fichaWnd);
			} catch (Throwable e) {
				log("FALHA prévia " + item.getClass().getSimpleName() + ": " + e);
				ficha++;
				fichaFrames = 0;
				return;
			}
		}
		if (++fichaFrames < 25) return;
		String name = item.getClass().getName();
		name = name.substring(name.lastIndexOf('.') + 1).replace('$', '.');
		shotWindow("ficha_" + name, fichaWnd);
		log("OK prévia " + name);
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
		ficha++;
		fichaFrames = 0;
	}

	/** prévia da varinha de terra: grava quadros do tiro normal e do especial do cajado */
	private static int rockFrame = 0, rockTarget = -1;
	private static final com.qsr.customspd.items.wands.WandOfLivingEarth ROCK_WAND = new com.qsr.customspd.items.wands.WandOfLivingEarth();
	//três tiros (fraco, médio, forte) e depois o especial
	private static final int ROCK_ZAP = 15, ROCK_SPECIAL = 105, ROCK_END = 190;
	private static final int[] ROCK_LEVELS = {2, 6, 10};

	private static void rockShots() {
		if (!(Game.scene() instanceof GameScene)) {
			rockFrame = -1;
			return;
		}
		Hero hero = Dungeon.hero;
		hero.HP = hero.HT;
		int w = Dungeon.level.width();
		if (rockFrame == 0) {
			try {
				for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
				int[] dirs = {1, -1, w, -w};
				for (int d : dirs) {
					boolean ok = true;
					for (int i = 1; i <= 5 && ok; i++) {
						int c = hero.pos + d * i;
						ok = c > 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && com.qsr.customspd.actors.Actor.findChar(c) == null;
					}
					if (ok) { rockTarget = hero.pos + d * 4; break; }
				}
				if (rockTarget < 0) throw new RuntimeException("sem espaço livre");
				int[] around = {rockTarget, rockTarget + w + 1, rockTarget - w + 1};
				for (int c : around) {
					if (c <= 0 || c >= Dungeon.level.length() || !Dungeon.level.passable[c] || com.qsr.customspd.actors.Actor.findChar(c) != null) continue;
					com.qsr.customspd.actors.mobs.Rat r = new com.qsr.customspd.actors.mobs.Rat();
					r.HP = r.HT = 5000;
					r.pos = c;
					r.state = r.PASSIVE;
					GameScene.add(r);
				}
				ROCK_WAND.level(6);
				ROCK_WAND.identify();
			} catch (Throwable e) {
				log("FALHA previa pedras: " + e);
				rockFrame = -1;
				return;
			}
		}
		rockFrame++;
		Arrays.fill(Dungeon.level.visited, true);
		Arrays.fill(Dungeon.level.heroFOV, true);
		GameScene.updateFog();
		for (Mob mob : Dungeon.level.mobs) if (mob.sprite != null) mob.sprite.visible = true;
		Camera.main.zoom(4);
		PointF a = DungeonTilemap.tileCenterToWorld(hero.pos), b = DungeonTilemap.tileCenterToWorld(rockTarget);
		Camera.main.snapTo((a.x + b.x) / 2, (a.y + b.y) / 2);
		//quadros a 30 por segundo, mesmo com o computador lento do teste (passo fixo da vitrine)
		Game.fixedStep = 1f / 30f;
		try {
			int shotN = (rockFrame - ROCK_ZAP) / 30;
			if (rockFrame >= ROCK_ZAP && (rockFrame - ROCK_ZAP) % 30 == 0 && shotN < ROCK_LEVELS.length) {
				ROCK_WAND.level(ROCK_LEVELS[shotN]);
				Item.curUser = hero;
				ROCK_WAND.fx(new com.qsr.customspd.mechanics.Ballistica(hero.pos, rockTarget, com.qsr.customspd.mechanics.Ballistica.MAGIC_BOLT), new com.watabou.utils.Callback() {
					@Override public void call() { log("OK previa pedras tiro"); }
				});
			}
			if (rockFrame == ROCK_SPECIAL) {
				ROCK_WAND.level(6);
				StaffSpecial.cast(ROCK_WAND, rockTarget, 3, new com.watabou.utils.Callback() {
					@Override public void call() { log("OK previa pedras especial"); }
				});
			}
		} catch (Throwable e) {
			log("FALHA previa pedras: " + e);
		}
		if (rockFrame >= ROCK_ZAP - 3) {
			int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
			int cw = Math.min(bw, 880), ch = Math.min(bh, 600);
			Pixmap pixmap = Pixmap.createFromFrameBuffer((bw - cw) / 2, (bh - ch) / 2, cw, ch);
			PixmapIO.writePNG(Gdx.files.absolute(DIR + "/pedras/q" + String.format("%03d", rockFrame) + ".png"), pixmap, -1, true);
			pixmap.dispose();
		}
		if (rockFrame >= ROCK_END) {
			Game.fixedStep = 0;
			rockFrame = -1;
			log("OK previa pedras quadros");
		}
	}

	/** JAMES_PODERES=20 pula os andares e só mede os poderes e a gravação, 20 vezes seguidas (alarme falso aparece aqui) */
	private static final int REPEAT = number(System.getenv("JAMES_PODERES"));
	private static int measure = 0, round = 1;

	private static int number(String s) {
		return s == null || s.isEmpty() ? 0 : Integer.parseInt(s.trim());
	}

	/** mede os poderes e os especiais no andar 1 e confere que salvar, fechar e abrir devolve tudo */
	private static void measures() {
		boolean here = Game.scene() instanceof GameScene && Dungeon.hero != null && "1".equals(Dungeon.levelName);
		if (measure == 0) {
			measure = 1;
			waiting = 0;
			InterlevelScene.mode = InterlevelScene.Mode.RETURN;
			InterlevelScene.returnLevel = "1";
			InterlevelScene.returnPos = -1;
			Game.switchScene(InterlevelScene.class);
		} else if (measure == 1) {
			if (!here) {
				if (++waiting < 1500) return;
				log("FALHA medidas: NAO RODOU, o andar 1 não carregou");
				finish();
			} else if (++waiting > 30 && !PowerCheck.frame()) {
				measure = 2;
				waiting = 0;
			}
		} else if (!CopyGearCheck.frame() && !ReopenCheck.frame()) {
			if (round < REPEAT) {
				log("OK rodada " + round + " de " + REPEAT);
				round++;
				measure = 0;
				PowerCheck.reset();
				CopyGearCheck.reset();
				ReopenCheck.reset();
				return;
			}
			measure = 3;
			if (REPEAT > 0) finish();
		}
	}

	/** volta no tempo de verdade e confere o jogo novo */
	private static void timeTravel() {
		if (travel < 0) {
			stairs();
			return;
		}
		if (travel == 0) {
			travel = 1;
			waiting = 0;
			Ending.restart(Dungeon.hero, 2, 1, null);
			return;
		}
		boolean ready = Game.scene() instanceof GameScene && Dungeon.hero != null && Dungeon.hero.buff(Ending.State.class) != null;
		if (!ready && ++waiting < 1500) return;
		if (ready && ++travel < 60) return;
		boolean priestess = false;
		if (ready) for (Mob m : Dungeon.level.mobs) if (m instanceof Priestess) priestess = true;
		boolean ok = ready && Dungeon.hero.buff(Ending.State.class).timeline == 2 && "Town".equals(Dungeon.levelName)
				&& priestess && Dungeon.hero.belongings.getItem(TeleportRune.class) == null;
		log((ok ? "OK" : "FALHA") + " volta-no-tempo pronto=" + ready + " andar=" + Dungeon.levelName + " sacerdotisa=" + priestess);
		if (!ready) {
			finish();
			return;
		}
		travel = -1;
		stairs = 0;
		waiting = 0;
	}

	private static int stairs = 0;

	/** o morador está na casa (x, y) da aldeia e o herói consegue chegar ao lado dele */
	private static boolean atHome(Class<? extends Mob> who, int x, int y) {
		int cell = x + y * Dungeon.level.width();
		Mob found = Dungeon.level.findMob(cell);
		if (!who.isInstance(found)) return false;
		com.watabou.utils.PathFinder.buildDistanceMap(Dungeon.hero.pos, Dungeon.level.passable);
		for (int step : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			if (com.watabou.utils.PathFinder.distance[cell + step] != Integer.MAX_VALUE) return true;
		}
		return false;
	}

	/** depois de voltar no tempo: desce pela escada da aldeia e sobe de volta pela escada do andar 2 */
	private static void stairs() {
		if (stairs == 4) {
			if (!ArenaReturn.step()) return;
			checkRan();
			finish();
			return;
		}
		boolean inGame = Game.scene() instanceof GameScene && Dungeon.hero != null && Dungeon.level != null
				&& Dungeon.hero.ready;
		String want = stairs == 0 || stairs == 3 ? Dungeon.layout.getStart()
				: Dungeon.layout.getDungeon().get(Dungeon.layout.getStart()).getExits().get(0);
		if (!inGame || !want.equals(Dungeon.levelName)) {
			if (++waiting > 1500) {
				log("FALHA escadas: parou em " + Dungeon.levelName + " (" + Game.scene().getClass().getSimpleName()
						+ ", passo " + stairs + ")");
				finish();
			}
			return;
		}
		if (++waiting < 30) return;
		waiting = 0;
		if (stairs == 3) {
			log("OK escadas: desceu ao andar 2 e subiu de volta para a aldeia");
			stairs = 4;
			return;
		}
		if (stairs == 1) stairs = 2;
		com.qsr.customspd.levels.features.LevelTransition t = Dungeon.level.getTransition(stairs == 0
				? com.qsr.customspd.levels.features.LevelTransition.Type.REGULAR_EXIT
				: com.qsr.customspd.levels.features.LevelTransition.Type.REGULAR_ENTRANCE);
		if (t == null) {
			log("FALHA escadas: " + Dungeon.levelName + " sem escada " + (stairs == 0 ? "de descida" : "de subida"));
			finish();
			return;
		}
		Hero hero = Dungeon.hero;
		hero.pos = t.cell();
		hero.sprite.place(hero.pos);
		Dungeon.observe();
		hero.handle(hero.pos);
		hero.next();
		stairs = stairs == 0 ? 1 : 3;
	}

	/** fotos da tela de título com o fundo animado (antes de começar a partida) */
	private static int titleFrames = -1;
	private static final int TITLE_END = 570;

	private static Window newsWnd;

	/** o botão "i" da escolha de personagem: na versão 899 ele fechava o jogo em 8 dos 11 heróis */
	private static void heroSheets() {
		com.qsr.customspd.Badges.loadGlobal(); //a tela de escolha também carrega antes (a aba de habilidades consulta as conquistas)
		String broken = "";
		for (HeroClass c : HeroClass.values()) {
			try {
				com.qsr.customspd.windows.WndHeroInfo sheet = new com.qsr.customspd.windows.WndHeroInfo(c);
				if (!sheet.everyLineHasIcon()) broken += " " + c.name() + " (linha sem ícone)";
				sheet.destroy();
			} catch (Throwable e) {
				broken += " " + c.name() + " (" + e + (e.getStackTrace().length > 0 ? " em " + e.getStackTrace()[0] : "") + ")";
			}
		}
		log((broken.isEmpty() ? "OK" : "FALHA") + " ficha dos heróis na tela de escolha" + (broken.isEmpty() ? "" : ":" + broken));
	}

	private static void titleShots() {
		if (titleFrames < 0) {
			titleFrames = 0;
			Game.switchScene(com.qsr.customspd.scenes.TitleScene.class);
			return;
		}
		if (titleFrames == 0 && !(Game.scene() instanceof com.qsr.customspd.scenes.TitleScene)) {
			if (++waiting > 600) { log("FALHA abertura: tela de título não abriu"); titleFrames = TITLE_END; waiting = 0; }
			return;
		}
		titleFrames++;
		try {
			if (titleFrames == 90) shot("abertura_paisagem");
			if (titleFrames > 90 && titleFrames <= 210 && titleFrames % 4 == 0) shot(String.format("abertura_quadro_%03d", (titleFrames - 90) / 4));
			if (titleFrames == 211) {
				News.force = true; //prévia: botão Mudanças com asterisco
				Game.resetScene();
			}
			if (titleFrames == 250) shot("novidades_menu");
			if (titleFrames == 251) {
				newsWnd = News.open();
				if (newsWnd == null) log("INFO novidades: sem novidades.md (o CI copia o CHANGELOG)");
			}
			if (titleFrames == 258 && newsWnd != null) {
				shotWindow("novidades", newsWnd);
				newsWnd.hide();
				log("OK botão e janela de novidades");
			}
			if (titleFrames == 262) Game.switchScene(com.qsr.customspd.scenes.RankingsScene.class);
			if (titleFrames == 330) shot("abertura_ranking");
			if (titleFrames == 340) Game.switchScene(com.qsr.customspd.scenes.ChangesScene.class);
			if (titleFrames == 400) shot("tela_mudancas");
			if (titleFrames == 405) com.watabou.utils.ErrorLog.note("Exemplo da prévia: inimigo de mod \"noob\" não existe mais (mod desligado?): tirado do save.");
			if (titleFrames == 410) Game.switchScene(com.qsr.customspd.scenes.AboutScene.class);
			if (titleFrames == 470) shot("tela_sobre");
			//prévia da janela de erros (botão Erros da tela Sobre)
			if (titleFrames == 472 && Game.scene() instanceof com.qsr.customspd.scenes.AboutScene)
				((com.qsr.customspd.scenes.AboutScene) Game.scene()).showErrors();
			if (titleFrames == 490) shot("tela_erros");
			if (titleFrames == 495) {
				//arquivo de arte faltando fecha o jogo; personagem novo sem arte própria mostra a da classe base
				String missing = "";
				for (HeroClass c : HeroClass.values())
					if (!Gdx.files.internal(c.splashArt()).exists() || (c.isNew() && !c.splashArt().contains("james_"))) missing += " " + c.name();
				log((missing.isEmpty() ? "OK" : "FALHA") + " arte da tela de escolha" + (missing.isEmpty() ? "" : " falta:" + missing));
				heroSheets();
				GamesInProgress.selectedClass = PotionShow.ON ? HeroClass.ALCHEMIST : HeroClass.DRUID;
				Game.switchScene(com.qsr.customspd.scenes.HeroSelectScene.class);
			}
			if (titleFrames == 560) shot("tela_escolha_druida");
		} catch (Throwable e) {
			log("FALHA abertura: " + e);
			titleFrames = TITLE_END;
		}
		if (titleFrames >= TITLE_END) {
			log("OK abertura animada (fundo do Shattered)");
			waiting = 0;
		}
	}

	private static void step() {
		if (SimShow.ON) {
			SimShow.frame(DIR);
			return;
		}
		if (titleFrames < TITLE_END && !Explorador.ON) {
			titleShots();
			return;
		}
		if (Explorador.started()) {
			Explorador.frame(DIR);
			return;
		}
		if (REPEAT > 0 && index >= 0) {
			measures();
			return;
		}
		if (index >= 0 && floors != null && index >= floors.size()) {
			if (talentShot < TALENT_SHOTS.length) talentShots();
			else if (fichas == null || ficha < fichas.size()) fichaShots();
			else if (shotIdx < ARENA_SHOTS.length) arenaShots();
			else if (rockFrame >= 0) rockShots();
			else if (measure < 3) measures();
			else timeTravel();
			return;
		}
		if (!asked) {
			if (++waiting < 60) return;
			if (index >= 0 && (floors == null || index >= floors.size())) {
				finish();
				return;
			}
			asked = true;
			waiting = 0;
			for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, i == 0 || i == 1);
			if (index < 0) {
				SPDSettings.intro(false);
				GamesInProgress.selectedClass = TrialShow.ON ? TrialShow.heroClass() : Explorador.ON ? Explorador.heroClass() : PotionShow.ON ? HeroClass.ALCHEMIST : SpecialShow.ON ? SpecialShow.heroClass() : ExclusiveShow.ON ? ExclusiveShow.heroClass() : CrownShow.ON ? CrownShow.heroClass() : ArmsShow.ON ? HeroClass.DUELIST : TierPowerShow.ON ? TierPowerShow.heroClass() : StaffShow.ON || HeroShow.ON ? HeroClass.MAGE : SniperShow.ON ? HeroClass.HUNTRESS : SpikeShow.ON || MetaShow.ON || WindShow.ON || GrassShow.ON ? HeroClass.DRUID : CopyShow.ON || CopyGearCheck.ON || KnightShow.ON ? HeroClass.SUMMONER : FistShow.ON || DanoShow.ON || MasterShow.ON ? HeroClass.FIGHTER : DruidShow.ON || GroveShow.ON || GuardianShow.ON ? HeroClass.DRUID : MineShow.ON ? HeroClass.WARRIOR : HeroClass.ARCHER;
				GamesInProgress.curSlot = 1;
				Dungeon.hero = null;
				Dungeon.daily = Dungeon.dailyReplay = false;
				InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
			} else {
				InterlevelScene.mode = InterlevelScene.Mode.RETURN;
				InterlevelScene.returnLevel = floors.get(index);
				InterlevelScene.returnPos = -1;
			}
			Game.switchScene(InterlevelScene.class);
			return;
		}

		//prévia do menu dos andares: segue gravando até o herói descer para o andar escolhido
		if (MapShow.busy()) {
			MapShow.frame(DIR);
			return;
		}
		if (BossPortalShow.busy()) {
			BossPortalShow.frame(DIR);
			return;
		}
		if (PortalShow.busy()) {
			PortalShow.frame(DIR);
			return;
		}
		if (LoadShow.busy()) {
			LoadShow.frame(DIR);
			return;
		}
		if (RoomsShow.busy()) {
			RoomsShow.frame(DIR);
			return;
		}
		if (CrystalRoomCheck.busy()) {
			CrystalRoomCheck.frame(DIR);
			return;
		}
		if (BenchShow.busy()) {
			BenchShow.frame(DIR);
			return;
		}
		if (TownShow.busy()) {
			TownShow.frame(DIR);
			return;
		}
		if (BoardShow.busy()) {
			BoardShow.frame(DIR);
			return;
		}
		if (VilasShow.busy()) {
			VilasShow.frame(DIR);
			return;
		}
		if (VilaShow.busy()) {
			VilaShow.frame(DIR);
			return;
		}
		if (QuestShow.busy()) {
			QuestShow.frame(DIR);
			return;
		}
		if (AlchemistShow.busy()) {
			AlchemistShow.frame(DIR);
			return;
		}
		if (MineShow.busy()) {
			MineShow.frame(DIR);
			return;
		}
		if (TrialShow.busy()) {
			TrialShow.frame(DIR);
			return;
		}
		if (GuardianShow.busy()) {
			GuardianShow.frame(DIR);
			return;
		}
		if (GroveShow.busy()) {
			GroveShow.frame(DIR);
			return;
		}
		if (MasterShow.busy()) {
			MasterShow.frame(DIR);
			return;
		}
		if (AmuletShow.busy()) {
			AmuletShow.frame(DIR);
			return;
		}
		if (ArenaShow.busy()) {
			ArenaShow.frame(DIR);
			return;
		}

		//prévia da cópia: segue gravando enquanto os dois descem para o andar seguinte
		if (CopyShow.travelling()) {
			CopyShow.frame(DIR);
			return;
		}

		boolean arrived = Game.scene() instanceof GameScene && Dungeon.level != null
				&& (index < 0 || floors.get(index).equals(Dungeon.levelName));
		if (!arrived) {
			if (++waiting > 1500) {
				log("FALHA " + current() + ": não carregou (" + Game.scene().getClass().getSimpleName() + ")");
				next();
			}
			return;
		}

		frames++;
		if (index < 0) {
			if (frames < 30) return;
			if (Explorador.ON) {
				Explorador.start(DIR);
				return;
			}
			if (!Vitrine.ON && !DanoShow.ON && (SaveCheck.frame() || CopyCheck.frame())) return;
			floors = new ArrayList<>(Dungeon.layout.getDungeon().keySet());
			//teste rápido: aldeia, um andar a cada 8, as lojas (6, 11, 16, 21) e um mercador; as checagens finais rodam igual
			if (System.getenv("JAMES_QUICK") != null && !System.getenv("JAMES_QUICK").isEmpty()) {
				ArrayList<String> quick = new ArrayList<>();
				boolean merchant = false;
				for (int i = 0; i < floors.size(); i++) {
					String f = floors.get(i);
					boolean pick = i % 8 == 0 || Towns.isTown(f) || f.equals(com.qsr.customspd.levels.Sanctum.NAME) || f.equals(com.qsr.customspd.james.Grove.LEVEL) || f.equals(HammerQuest.FLOOR) || f.equals("6") || f.equals("11") || f.equals("16") || f.equals("21");
					if (!merchant && Merchant.here(f)) { pick = true; merchant = true; }
					if (pick) quick.add(f);
				}
				if (quick.contains(floors.get(floors.size() - 1)) == false) quick.add(floors.get(floors.size() - 1));
				floors = quick;
			}
			if (Vitrine.ON) {
				//vitrine: só um andar comum, para montar as cenas
				String pick = floors.contains("1") ? "1" : floors.get(Math.min(1, floors.size() - 1));
				floors = new ArrayList<>(java.util.Collections.singletonList(pick));
			}
			if (DanoShow.ON) floors = DanoShow.pick(floors);
			log("INICIO " + floors.size() + " andares");
			next();
			return;
		}

		if (Vitrine.ON) {
			if (frames >= 20) {
				if (PotionShow.ON) PotionShow.frame(DIR);
				else if (SpecialShow.ON) SpecialShow.frame(DIR);
				else if (ExclusiveShow.ON) ExclusiveShow.frame(DIR);
				else if (CrownShow.ON) CrownShow.frame(DIR);
				else if (ArmsShow.ON) ArmsShow.frame(DIR);
				else if (TierPowerShow.ON) TierPowerShow.frame(DIR);
				else if (SnareShow.ON) SnareShow.frame(DIR);
				else if (GrassShow.ON) GrassShow.frame(DIR);
				else if (HeroShow.ON) HeroShow.frame(DIR);
				else if (TextShow.ON) TextShow.frame();
				else if (StaffShow.ON) StaffShow.frame(DIR);
				else if (SpikeShow.ON) SpikeShow.frame(DIR);
				else if (MetaShow.ON) MetaShow.frame(DIR);
				else if (WindShow.ON) WindShow.frame(DIR);
				else if (SniperShow.ON) SniperShow.frame(DIR);
				else if (KnightShow.ON) KnightShow.frame(DIR);
				else if (CopyShow.ON) CopyShow.frame(DIR);
				else if (CopyGearCheck.ON) CopyGearCheck.show(DIR);
				else if (BowShow.ON) BowShow.frame(DIR);
				else if (DruidShow.ON) DruidShow.frame(DIR);
				else if (GroveShow.ON) GroveShow.frame(DIR);
				else if (TrialShow.ON) TrialShow.frame(DIR);
				else if (GuardianShow.ON) GuardianShow.frame(DIR);
				else if (MineShow.ON) MineShow.frame(DIR);
				else if (MasterShow.ON) MasterShow.frame(DIR);
				else if (FistShow.ON) FistShow.frame(DIR);
				else if (DanoShow.ON) DanoShow.frame(DIR);
				else if (MapShow.ON) MapShow.frame(DIR);
				else if (WandIdShow.ON) WandIdShow.frame(DIR);
				else if (BenchShow.ON) BenchShow.frame(DIR);
				else if (AppraiserShow.ON) AppraiserShow.frame(DIR);
				else if (CrystalRoomCheck.ON) CrystalRoomCheck.frame(DIR);
				else if (RoomsShow.ON) RoomsShow.frame(DIR);
				else if (LoadShow.ON) LoadShow.frame(DIR);
				else if (MedalShow.ON) MedalShow.frame(DIR);
				else if (ForjaShow.ON) ForjaShow.frame(DIR);
				else if (BossPortalShow.ON) BossPortalShow.frame(DIR);
				else if (PortalShow.ON) PortalShow.frame(DIR);
				else if (TownShow.ON) TownShow.frame(DIR);
				else if (BoardShow.ON) BoardShow.frame(DIR);
				else if (VilaShow.ON) VilaShow.frame(DIR);
				else if (VilasShow.ON) VilasShow.frame(DIR);
				else if (QuestShow.ON) QuestShow.frame(DIR);
				else if (AlchemistShow.ON) AlchemistShow.frame(DIR);
				else if (AmuletShow.ON) AmuletShow.frame(DIR);
				else if (ArenaShow.ON) ArenaShow.frame(DIR);
				else if (Partida.ON) Partida.frame(DIR);
				else if (Duelo.ON) Duelo.frame(DIR);
				else if (ShotCheck.ON) ShotCheck.frame(DIR);
				else if (ReachShow.ON) ReachShow.frame(DIR);
				else if (GloveCheck.ON) GloveCheck.frame(DIR);
				else Vitrine.frame(DIR);
			}
			return;
		}

		if (frames == 20) {
			for (Gizmo g : Game.scene().snapshot()) {
				if (g instanceof Window) ((Window) g).hide();
			}
			Arrays.fill(Dungeon.level.visited, true);
			Arrays.fill(Dungeon.level.heroFOV, true);
			GameScene.updateFog();
			for (Mob mob : Dungeon.level.mobs) if (mob.sprite != null) mob.sprite.visible = true;
		}
		if (frames >= 20 && frames < 50) {
			float w = Dungeon.level.width() * DungeonTilemap.SIZE;
			float h = Dungeon.level.height() * DungeonTilemap.SIZE;
			Camera.main.zoom(Math.min(Game.width / w, Game.height / h));
			Camera.main.snapTo(w / 2, h / 2);
		}
		//povoados: foto com o mapa todo aceso (para a prévia)
		if (frames == 47 && Towns.index(floors.get(index)) > 0) {
			Arrays.fill(Dungeon.level.heroFOV, true);
			GameScene.updateFog();
		}
		if (frames < 50) return;
		if (DanoShow.ON && frames == 50) DanoShow.frame(DIR); //uma medição por andar

		// última foto: a janela do botão "Ir para o andar"
		if (index == floors.size() - 1) {
			if (frames == 50) {
				Camera.main.zoom(com.qsr.customspd.scenes.PixelScene.defaultZoom);
				GameScene.show(new WndFloors(4));
			}
			if (frames < 80) return;
			shot("janela_andares");
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
		}

		String name = floors.get(index);
		shot(String.format("andar_%02d_%s", index, name));
		StringBuilder mobs = new StringBuilder();
		for (String mob : Dungeon.layout.getDungeon().get(name).getBestiary()) {
			if (!Gdx.files.internal("mobs/" + mob + ".json").exists()) continue;
			CustomMob m = new CustomMob(mob);
			m.sprite();
			if ((m.name() + m.description()).contains("!!!")) mobs.append(" sem-texto:").append(mob);
		}
		if (Merchant.here(name)) {
			boolean found = false;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Merchant) {
				found = true;
				com.watabou.utils.Bundle mb = new com.watabou.utils.Bundle();
				mb.put("m", m);
				mb.get("m");
				m.interact(Dungeon.hero);
				found = m.name().contains(com.qsr.customspd.messages.Tr.t(" (traveling merchant)"));
				//Ankh à venda só nas visitas combinadas
				int ankhs = 0;
				for (com.watabou.utils.Bundlable i : mb.getBundle("m").getCollection("stock")) if (i instanceof com.qsr.customspd.items.Ankh) ankhs++;
				for (com.watabou.utils.Bundlable i : mb.getBundle("m").getCollection("special")) if (i instanceof com.qsr.customspd.items.Ankh) ankhs++;
				log((ankhs == (Merchant.ankhHere(name) ? 1 : 0) ? "OK" : "FALHA") + " Ankh do mercador " + name + " ankhs=" + ankhs);
			}
			log((found ? "OK" : "FALHA") + " mercador " + name);
		}
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (!(m instanceof com.qsr.customspd.actors.mobs.npcs.Shopkeeper)) continue;
			int onFloor = 0;
			for (com.qsr.customspd.items.Heap h : Dungeon.level.heaps.valueList()) if (h.type == com.qsr.customspd.items.Heap.Type.FOR_SALE) onFloor++;
			int stock = ((com.qsr.customspd.actors.mobs.npcs.Shopkeeper) m).stock.size();
			m.interact(Dungeon.hero);
			log((stock > 0 && onFloor == 0 ? "OK" : "FALHA") + " loja " + name + " itens=" + stock + " chao=" + onFloor);
		}
		if (com.qsr.customspd.james.boss.Bosses.arenaFloor(name)) {
			boolean ok = Dungeon.level instanceof com.qsr.customspd.levels.BossFloor
					&& Dungeon.level.getTransition(com.qsr.customspd.levels.features.LevelTransition.Type.REGULAR_EXIT) == null;
			String theme = com.qsr.customspd.james.boss.Bosses.themeKind(name);
			if (ok && theme != null) {
				com.qsr.customspd.levels.BossFloor bf = (com.qsr.customspd.levels.BossFloor) Dungeon.level;
				ok = theme.equals(bf.kind) && bf.themeTiles != null && bf.themeTiles.equals(Dungeon.level.tilesTex());
				log((ok ? "OK" : "FALHA") + " mini chefe " + theme + " cenario=" + bf.themeTiles);
			}
			log((ok ? "OK" : "FALHA") + " arena andar " + Floors.number(name) + " "
					+ (Dungeon.level instanceof com.qsr.customspd.levels.BossFloor ? ((com.qsr.customspd.levels.BossFloor) Dungeon.level).kind : Dungeon.level.getClass().getSimpleName()));
		}
		Class<?> hazard = Hazards.typeFor(name);
		if (hazard != null) {
			boolean found = false;
			for (com.qsr.customspd.actors.blobs.Blob b : new java.util.ArrayList<>(Dungeon.level.blobs.values())) {
				if (b.getClass() != hazard) continue;
				found = b.volume > 0;
				com.watabou.utils.Bundle hb = new com.watabou.utils.Bundle();
				hb.put("h", b);
				hb.get("h");
				for (int t = 0; t < 30; t++) { Dungeon.hero.HP = Dungeon.hero.HT; b.act(); }
			}
			log((found ? "OK" : "FALHA") + " perigo " + hazard.getSimpleName() + " " + name);
		}
		if ("Town".equals(name)) {
			int people = 0; //15 moradores e a alquimista
			boolean temple = false, portal = false, appraiser = false;
			for (Mob m : Dungeon.level.mobs) {
				if (m instanceof Portal) portal = true;
				if (m instanceof com.qsr.customspd.james.Appraiser) appraiser = true;
				if (m instanceof Villager) people++;
				if (m instanceof Priestess) temple = m.pos == com.qsr.customspd.james.Vila.cell(22, 32);
			}
			log((people == 16 && temple && appraiser ? "OK" : "FALHA") + " aldeia moradores=" + people + " templo=" + temple + " avaliador=" + appraiser);
			log((portal ? "OK" : "FALHA") + " portal da aldeia");
			log((atHome(Villager.Runist.class, 9, 30) && atHome(Towns.TownFolk.class, 11, 9)
					&& atHome(Villager.Innkeeper.class, 25, 6) && atHome(Villager.Baker.class, 42, 13) ? "OK" : "FALHA") + " runista, alquimista, taverneiro e padeira nas suas casas, com caminho até eles");
		}
		if (Towns.index(name) > 0) {
			int folk = 0, expected = 0;
			boolean merchant = false, portal = false;
			for (Towns.Folk f : Towns.FOLK) if (f.town == Towns.index(name)) expected++;
			for (Mob m : Dungeon.level.mobs) {
				if (m instanceof Towns.TownFolk) folk++;
				if (m instanceof Merchant) merchant = true;
				if (m instanceof Portal && ((Portal) m).region == Towns.index(name)) portal = true;
			}
			boolean stairs = Dungeon.level.getTransition(com.qsr.customspd.levels.features.LevelTransition.Type.REGULAR_EXIT) != null
					&& Dungeon.level.getTransition(com.qsr.customspd.levels.features.LevelTransition.Type.REGULAR_ENTRANCE) != null;
			log((folk == expected && merchant && portal && stairs ? "OK" : "FALHA") + " povoado " + name + " moradores=" + folk + "/" + expected
					+ " mercador=" + merchant + " portal=" + portal + " escadas=" + stairs);
			povoado();
			townTraps();
		}
		if (com.qsr.customspd.levels.Sanctum.NAME.equals(name)) santuario();
		if (HammerQuest.FLOOR.equals(name)) {
			boolean thief = false;
			for (Mob m : Dungeon.level.mobs) thief |= m instanceof HammerQuest.Thief;
			log((thief ? "OK" : "FALHA") + " sala secreta do gnoll");
		}
		log("OK andar " + name + " " + Dungeon.level.getClass().getSimpleName()
				+ " inimigos=" + Dungeon.level.mobs.size() + mobs);
		if (index == floors.size() - 1) {
			items();
			ankhs();
			spectre();
			falls();
			MineCheck.run();
			talents();
			poderes();
			masterKey();
			infinito();
			escala();
			trinkets();
			cleric();
			novidades();
			quatro();
			seis();
			aldeia();
			inimigosDeMod();
			folhaInteira();
			mapa();
			missoes();
			varinhas();
			efeitos();
			try {
				CrystalRoomCheck.check();
			} catch (Throwable e) {
				log("FALHA salas de cristal: " + e);
			}
			ShatteredCheck.run();
			elementos();
			especialCajado();
			chefes();
			try {
				StaffSpecial.cast(new Staves.Meteor(), Dungeon.hero.pos + 1, 2, new com.watabou.utils.Callback() {
					@Override
					public void call() {
						log("OK movimento do cajado");
					}
				});
			} catch (Throwable e) {
				log("FALHA movimento do cajado: " + e);
			}
			//por último: equipar e desequipar centenas de itens mexe no herói, não pode afetar as outras checagens
			try {
				ItemCheck.run(new ItemCheck.Log() { @Override public void line(String l) { log(l); } });
			} catch (Throwable e) {
				log("FALHA conferência de itens: " + e);
			}
			try {
				MedalShow.check(false);
			} catch (Throwable e) {
				log("FALHA medalhas: " + e);
			}
		}
		next();
	}

	/** os 17 chefes: mapas, figuras, e uma luta de verdade com troca de mapa */
	private static void chefes() {
		//equilíbrio: Yog sempre no fim, vida por categoria e força igual depois de salvar
		try {
			com.qsr.customspd.james.boss.BossMob b = com.watabou.utils.Reflection.newInstance(com.qsr.customspd.james.boss.Bosses.def("trevas").cls);
			b.setup(2, com.qsr.customspd.james.boss.Bosses.bossHP(2, com.qsr.customspd.james.boss.Bosses.ARENA));
			com.watabou.utils.Bundle bb = new com.watabou.utils.Bundle();
			bb.put("b", b);
			com.qsr.customspd.james.boss.BossMob c = (com.qsr.customspd.james.boss.BossMob) bb.get("b");
			boolean ok = !com.qsr.customspd.james.boss.Bosses.regionAlt(4) && b.attackSkill(Dungeon.hero) == 20
					&& c.defenseSkill(Dungeon.hero) == b.defenseSkill(Dungeon.hero) && c.HT == b.HT;
			log((ok ? "OK" : "FALHA") + " equilibrio vida=" + b.HT);
		} catch (Throwable e) {
			log("FALHA equilibrio: " + e);
		}
		for (String k : com.qsr.customspd.james.boss.Bosses.DEFS.keySet()) {
			try {
				String err = com.qsr.customspd.levels.BossFloor.selfTest(k);
				com.qsr.customspd.james.boss.Bosses.Def d = com.qsr.customspd.james.boss.Bosses.def(k);
				com.qsr.customspd.james.boss.BossMob b = com.watabou.utils.Reflection.newInstance(d.cls);
				b.setup(2, 200);
				b.sprite();
				if ((b.name() + b.description() + b.hint()).contains("!!!")) err += " sem-texto";
				log((err.isEmpty() ? "OK" : "FALHA") + " chefe " + k + err);
			} catch (Throwable e) {
				log("FALHA chefe " + k + ": " + e);
			}
		}
		for (String k : new String[]{"mimico", "golem", "elemental"}) {
			try {
				com.qsr.customspd.levels.BossFloor f = new com.qsr.customspd.levels.BossFloor(k, 1, 120);
				f.create();
				log("OK caminho " + k + " " + f.width() + "x" + f.height());
			} catch (Throwable e) {
				log("FALHA caminho " + k + ": " + e);
			}
		}
		//luta de verdade: entra numa fase de missão, troca o mapa e derruba o chefe
		try {
			if (Dungeon.level instanceof com.qsr.customspd.levels.BossFloor) {
				com.qsr.customspd.levels.BossFloor f = (com.qsr.customspd.levels.BossFloor) Dungeon.level;
				f.enterArena(false);
				com.qsr.customspd.james.boss.BossMob boss = null;
				for (Mob m : f.mobs) if (m instanceof com.qsr.customspd.james.boss.BossMob) boss = (com.qsr.customspd.james.boss.BossMob) m;
				boolean fight = f.state == com.qsr.customspd.levels.BossFloor.FIGHT && boss != null;
				for (int t = 0; boss != null && t < 12; t++) { Dungeon.hero.HP = Dungeon.hero.HT; boss.damage(3, Dungeon.hero); }
				com.watabou.utils.Bundle bb = new com.watabou.utils.Bundle();
				bb.put("f", f);
				if (boss != null) for (int t = 0; t < 30 && f.state != com.qsr.customspd.levels.BossFloor.WON; t++) boss.die(Dungeon.hero);
				boolean won = f.state == com.qsr.customspd.levels.BossFloor.WON && f.getTransition(null) != null;
				log((fight && won ? "OK" : "FALHA") + " luta de chefe " + f.kind + " luta=" + fight + " venceu=" + won);
				//cada arena: troca o mapa, o chefe age, entra na fase 2 e cai
				for (String k : com.qsr.customspd.james.boss.Bosses.DEFS.keySet()) {
					String step = "mapa";
					try {
						f.kind = k;
						f.state = com.qsr.customspd.levels.BossFloor.APPROACH;
						f.enterArena(false);
						com.qsr.customspd.james.boss.BossMob b = null;
						for (Mob m : f.mobs) if (m instanceof com.qsr.customspd.james.boss.BossMob) b = (com.qsr.customspd.james.boss.BossMob) m;
						int props = 0;
						for (Mob m : f.mobs) if (m instanceof com.qsr.customspd.james.boss.Props.Prop) props++;
						step = "acoes";
						for (int t = 0; b != null && t < 60 && b.isAlive(); t++) {
							Dungeon.hero.HP = Dungeon.hero.HT;
							if (t == 20) b.damage(b.HT / 2 + 1, new com.qsr.customspd.james.boss.BossMob.Hit());
							if (t == 25 && b.isAlive()) b.damage(b.HT / 5, new com.qsr.customspd.james.boss.BossMob.Hit());
							if (t == 30) {
								for (int s : com.watabou.utils.PathFinder.NEIGHBOURS8) {
									int c = Dungeon.hero.pos + s;
									if (f.passable[c] && com.qsr.customspd.actors.Actor.findChar(c) == null) { b.pos = c; if (b.sprite != null) b.sprite.place(c); break; }
								}
							}
							b.testAct();
						}
						step = "props";
						for (Mob m : f.mobs.toArray(new Mob[0])) if (m instanceof com.qsr.customspd.james.boss.Props.Prop) m.interact(Dungeon.hero);
						step = "morte";
						for (int t = 0; t < 10 && f.state != com.qsr.customspd.levels.BossFloor.WON; t++) {
							for (Mob m : f.mobs.toArray(new Mob[0])) if (m instanceof com.qsr.customspd.james.boss.BossMob && m.isAlive()) m.die(Dungeon.hero);
							for (Mob m : f.mobs.toArray(new Mob[0])) if (m instanceof com.qsr.customspd.james.boss.Props.Urn) m.die(Dungeon.hero);
						}
						Dungeon.hero.HP = Dungeon.hero.HT;
						boolean ok = b != null && f.state == com.qsr.customspd.levels.BossFloor.WON;
						log((ok ? "OK" : "FALHA") + " arena " + k + " objetos=" + props + " venceu=" + ok);
					} catch (Throwable e) {
						StringBuilder t = new StringBuilder("FALHA arena " + k + " (" + step + "): " + e);
						for (int i = 0; i < Math.min(5, e.getStackTrace().length); i++) t.append(" | ").append(e.getStackTrace()[i]);
						log(t.toString());
					}
				}
				try {
					f.kind = "troll";
					f.state = com.qsr.customspd.levels.BossFloor.APPROACH;
					f.enterArena(true);
					log((f.state == com.qsr.customspd.levels.BossFloor.WON ? "OK" : "FALHA") + " pedagio do troll");
				} catch (Throwable e) {
					log("FALHA pedagio do troll: " + e);
				}
			} else {
				log("OK luta de chefe (último andar não é de chefe: " + Dungeon.levelName + ")");
			}
		} catch (Throwable e) {
			StringBuilder t = new StringBuilder("FALHA luta de chefe: " + e);
			for (int i = 0; i < Math.min(5, e.getStackTrace().length); i++) t.append(" | ").append(e.getStackTrace()[i]);
			log(t.toString());
		}
	}

	private static void items() {
		Class<?>[] all = {Staves.Vampire.class, Staves.Void.class, WindWand.class};
		for (Class<?> type : all) {
			try {
				Item item = (Item) com.watabou.utils.Reflection.newInstance(type);
				item.random();
				item.rarity = 3;
				item.collect();
				item.info();
				item.image();
				log("OK arma " + item.title());
			} catch (Throwable e) {
				log("FALHA arma " + type.getSimpleName() + ": " + e);
			}
		}
	}

	/** Ankh de reserva continua valendo com a mochila caída, e volta ao normal quando ela é recuperada */
	private static void ankhs() {
		com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
		com.qsr.customspd.items.Ankh spare = new com.qsr.customspd.items.Ankh();
		spare.collect();
		com.qsr.customspd.windows.WndResurrect.keepSpares(hero);
		com.qsr.customspd.actors.buffs.Buff.affect(hero, com.qsr.customspd.actors.buffs.LostInventory.class);
		boolean kept = hero.belongings.getAllItems(com.qsr.customspd.items.Ankh.class).contains(spare);
		com.qsr.customspd.actors.buffs.Buff.detach(hero, com.qsr.customspd.actors.buffs.LostInventory.class);
		spare.keptThoughLostInvent = false;
		spare.detach(hero.belongings.backpack);
		log((kept ? "OK" : "FALHA") + " Ankh de reserva com a mochila caída");
	}

	/** confere a forma de espectro: sem dano, sem efeito ruim e sai da parede ao acabar */
	private static void spectre() {
		com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
		Cheats.set(0, false);
		com.qsr.customspd.actors.buffs.Buff.prolong(hero, Phasing.class, 10f);
		int hp = hero.HP;
		hero.damage(5, new Object());
		com.qsr.customspd.actors.buffs.Buff.prolong(hero, com.qsr.customspd.actors.buffs.Cripple.class, 5f);
		boolean safe = hero.HP == hp && hero.buff(com.qsr.customspd.actors.buffs.Cripple.class) == null;
		int wall = 0;
		while (!(Dungeon.level.solid[wall] && Dungeon.level.insideMap(wall))) wall++;
		hero.pos = wall;
		hero.buff(Phasing.class).detach();
		boolean out = Dungeon.level.passable[hero.pos];
		Cheats.set(0, true);
		log((safe && out ? "OK" : "FALHA") + " espectro protegido=" + safe + " saiu-da-parede=" + out);
		//com vida infinita a pancada não fere, mas quebra o gelo; mochila vazia, para o frio não estourar uma poção
		ArrayList<Item> bag = new ArrayList<>(hero.belongings.backpack.items);
		hero.belongings.backpack.items.clear();
		com.qsr.customspd.actors.buffs.Buff.affect(hero, com.qsr.customspd.actors.buffs.Frost.class, 10f);
		boolean frozen = hero.paralysed > 0;
		hero.damage(5, new Object());
		boolean free = hero.buff(com.qsr.customspd.actors.buffs.Frost.class) == null && hero.paralysed == 0;
		hero.belongings.backpack.items.addAll(bag);
		log((frozen && free && hero.HP == hero.HT ? "OK" : "FALHA") + " gelo com vida infinita: congelou=" + frozen + " a pancada soltou=" + free);
	}

	/** povoado não tem casa sorteada: armadilha levada até ele não pode sumir com o item nem travar o jogo */
	private static void townTraps() {
		com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
		StringBuilder bad = new StringBuilder();
		com.qsr.customspd.levels.traps.Trap[] traps = { new com.qsr.customspd.levels.traps.TeleportationTrap(), new com.qsr.customspd.levels.traps.GatewayTrap() };
		for (com.qsr.customspd.levels.traps.Trap t : traps) {
			int cell = -1;
			for (int c = 0; c < Dungeon.level.length() && cell < 0; c++) {
				if (!Dungeon.level.insideMap(c) || !Dungeon.level.passable[c]) continue;
				boolean free = true;
				for (int i : com.watabou.utils.PathFinder.NEIGHBOURS9) free &= com.qsr.customspd.actors.Actor.findChar(c + i) == null && Dungeon.level.heaps.get(c + i) == null;
				if (free) cell = c;
			}
			Item item = new com.qsr.customspd.items.food.Food();
			Dungeon.level.drop(item, cell);
			t.pos = cell;
			t.activate();
			com.qsr.customspd.items.Heap heap = Dungeon.level.heaps.get(cell);
			if (heap == null || !heap.items.contains(item)) bad.append(' ').append(t.getClass().getSimpleName()).append(" sumiu com o item");
			else { heap.items.remove(item); heap.destroy(); }
		}
		com.qsr.customspd.items.KindOfWeapon w = hero.belongings.weapon;
		hero.belongings.weapon = new com.qsr.customspd.items.weapon.melee.Dagger();
		com.qsr.customspd.levels.traps.DisarmingTrap d = new com.qsr.customspd.levels.traps.DisarmingTrap();
		d.pos = hero.pos;
		d.activate();
		if (hero.belongings.weapon == null) bad.append(" a arma sumiu");
		hero.belongings.weapon = w;
		log((bad.length() == 0 ? "OK" : "FALHA") + " armadilhas no povoado" + bad);
	}

	/** item que cai num poço vai para onde o herói cairia, em todos os andares: os de missão, o bosque e o santuário não têm saída */
	private static void falls() {
		String here = Dungeon.levelName;
		java.util.HashMap<String, ArrayList<Item>> before = new java.util.HashMap<>(Dungeon.droppedItems);
		StringBuilder bad = new StringBuilder();
		int n = 0;
		for (String floor : Dungeon.layout.getDungeon().keySet()) {
			Dungeon.levelName = floor;
			Dungeon.droppedItems.clear();
			String to = Dungeon.layout.getDungeon().get(floor).getChasm();
			try {
				Dungeon.dropToChasm(new com.qsr.customspd.items.Gold(1));
				if (Dungeon.droppedItems.get(to) == null || !Dungeon.layout.getDungeon().containsKey(to)) bad.append(' ').append(floor).append(" cai em outro lugar");
				else n++;
			} catch (RuntimeException e) {
				bad.append(' ').append(floor).append(' ').append(e);
			}
		}
		Dungeon.levelName = here;
		Dungeon.droppedItems.clear();
		Dungeon.droppedItems.putAll(before);
		log((bad.length() == 0 ? "OK" : "FALHA") + " item que cai no poço chega a um andar: " + n + " andares" + bad);
	}

	/** nível 50: os pontos de talento precisam dar para encher todas as linhas */
	private static void talents() {
		com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
		if (hero.subClass == com.qsr.customspd.actors.hero.HeroSubClass.NONE && hero.heroClass.subClasses().length > 0) {
			hero.subClass = hero.heroClass.subClasses()[0];
			com.qsr.customspd.actors.hero.Talent.initSubclassTalents(hero);
		}
		if (hero.armorAbility == null && hero.heroClass.armorAbilities().length > 0) {
			hero.armorAbility = hero.heroClass.armorAbilities()[0];
			com.qsr.customspd.actors.hero.Talent.initArmorTalents(hero);
		}
		if (hero.heroClass == HeroClass.DRUID) com.qsr.customspd.james.Grove.state(hero).opened = true;
		if (com.qsr.customspd.james.Trials.of(hero.heroClass) != null) com.qsr.customspd.james.Trials.state(hero).done = true;
		int oldLvl = hero.lvl;
		hero.lvl = com.qsr.customspd.actors.hero.Hero.MAX_LEVEL;
		int capacity = 0;
		for (int tier = 1; tier <= com.qsr.customspd.actors.hero.Talent.MAX_TALENT_TIERS; tier++) {
			for (com.qsr.customspd.actors.hero.Talent t : hero.talents.get(tier-1).keySet()) capacity += t.maxPoints();
		}
		hero.lvl = com.qsr.customspd.actors.hero.Hero.MAX_LEVEL;
		int points = com.qsr.customspd.actors.hero.Hero.talentPointsEarned(hero.lvl);
		//tudo numa faixa só tem de sair do saldo de todas
		int before = hero.talentPool();
		com.qsr.customspd.actors.hero.Talent first = hero.talents.get(0).keySet().iterator().next();
		int had = hero.talents.get(0).get(first);
		hero.talents.get(0).put(first, had + 1);
		boolean shared = hero.talentPool() == before - 1 && hero.talentPointsAvailable(5) == hero.talentPool();
		hero.talents.get(0).put(first, had);
		if (!shared) points = -1;
		hero.lvl = oldLvl;
		//o herói escolhe: os pontos não enchem tudo
		log((points == 49 && points < capacity ? "OK" : "FALHA") + " talentos nivel50 " + hero.heroClass.name() + " pontos=" + points + " capacidade=" + capacity);
	}

	/** Sentinela e Artífice: visão, dano do tiro, custo e poderes próprios */
	/** Druida: kit, semente que age na hora onde cai e mato mais generoso */
	private static void druidCheck(Hero hero) {
		if (Druid.is(hero)) {
			boolean kit = hero.belongings.getItem(Slingshot.class) != null
					&& hero.belongings.weapon instanceof Weapons.DruidSickle
					&& hero.belongings.getItem(com.qsr.customspd.plants.Firebloom.Seed.class) != null
					&& hero.belongings.getItem(com.qsr.customspd.items.bags.VelvetPouch.class) != null;
			log((kit ? "OK" : "FALHA") + " druida comeca com estilingue, foice, sementes e bolsa de sementes");
		}
		int cell = -1;
		for (int c = 0; c < Dungeon.level.length() && cell < 0; c++) {
			int d = Dungeon.level.distance(hero.pos, c);
			if (d >= 3 && d <= 5 && Dungeon.level.passable[c] && !Dungeon.level.water[c]
					&& !Dungeon.level.pit[c] && com.qsr.customspd.actors.Actor.findChar(c) == null) cell = c;
		}
		if (cell < 0) { log("OK druida semente: sem casa livre para testar"); return; }
		new Slingshot.SeedShot(new com.qsr.customspd.plants.Firebloom.Seed()).onThrow(cell);
		boolean fire = com.qsr.customspd.actors.blobs.Blob.volumeAt(cell, com.qsr.customspd.actors.blobs.Fire.class) > 0;
		com.qsr.customspd.actors.blobs.Blob b = Dungeon.level.blobs.get(com.qsr.customspd.actors.blobs.Fire.class);
		if (b != null) b.clear(cell);
		log((fire ? "OK" : "FALHA") + " druida semente de fogo pega fogo na hora onde cai");
		com.qsr.customspd.actors.hero.HeroClass real = hero.heroClass;
		boolean grass = real == com.qsr.customspd.actors.hero.HeroClass.DRUID || Druid.grass(Dungeon.level, hero.pos, 0.1f) == 0.1f;
		hero.heroClass = com.qsr.customspd.actors.hero.HeroClass.DRUID;
		grass &= Druid.grass(Dungeon.level, hero.pos, 0.1f) == 0.2f;
		hero.heroClass = real;
		log((grass ? "OK" : "FALHA") + " druida mato da o dobro de sementes (so para ela)");
		scytheCheck(hero, cell);
		//Elemental: forma de fogo deixa rastro de fogo e ela não queima
		int spot = -1;
		for (int c = 0; c < Dungeon.level.length() && spot < 0; c++) {
			int d = Dungeon.level.distance(hero.pos, c);
			if (d >= 3 && d <= 6 && c != cell && Dungeon.level.passable[c] && !Dungeon.level.water[c]
					&& !Dungeon.level.pit[c] && com.qsr.customspd.actors.Actor.findChar(c) == null) spot = c;
		}
		boolean elem = ElementalForm.elementOf(new com.qsr.customspd.plants.Firebloom.Seed()) == 0
				&& ElementalForm.elementOf(new com.qsr.customspd.plants.Sungrass.Seed()) == 3
				&& ElementalForm.elementOf(new com.qsr.customspd.plants.Blindweed.Seed()) < 0;
		if (spot >= 0) {
			ElementalForm f = com.qsr.customspd.actors.buffs.Buff.affect(hero, ElementalForm.class);
			f.element = 0;
			f.left = 10;
			f.setImmunities();
			ElementalForm.trail(hero, spot);
			elem &= com.qsr.customspd.actors.blobs.Blob.volumeAt(spot, com.qsr.customspd.actors.blobs.Fire.class) > 0;
			elem &= hero.isImmune(com.qsr.customspd.actors.buffs.Burning.class);
			//forma de grama (James 26/12): espinheiro no rastro, e ela não fica presa nele
			f.element = 3;
			f.setImmunities();
			ElementalForm.trail(hero, spot);
			elem &= com.qsr.customspd.actors.blobs.Blob.volumeAt(spot, com.qsr.customspd.james.Thorns.class) > 0;
			elem &= hero.isImmune(com.qsr.customspd.actors.buffs.Roots.class) && !hero.isImmune(com.qsr.customspd.actors.buffs.Burning.class);
			com.qsr.customspd.actors.blobs.Blob th = Dungeon.level.blobs.get(com.qsr.customspd.james.Thorns.class);
			if (th != null) th.clear(spot);
			f.detachQuiet();
			com.qsr.customspd.actors.blobs.Blob fb = Dungeon.level.blobs.get(com.qsr.customspd.actors.blobs.Fire.class);
			if (fb != null) fb.clear(spot);
		}
		log((elem ? "OK" : "FALHA") + " druida elemental: semente certa, rastro de fogo e de espinhos, sem sofrer com eles");
		metaCheck(hero);
		blowCheck(hero);
	}

	/** teto de um golpe: de vida cheia o herói sempre sobra vivo; com pouca vida, o mesmo golpe ainda mata */
	private static void blowCheck(Hero hero) {
		boolean god = Cheats.god();
		Cheats.set(0, false);
		int hp = hero.HP, cap = hero.HT * 80 / 100;
		com.qsr.customspd.actors.mobs.Brute brute = new com.qsr.customspd.actors.mobs.Brute();
		brute.pos = hero.pos;
		brute.sprite = brute.sprite();
		com.qsr.customspd.actors.buffs.Buff.affect(hero, com.qsr.customspd.actors.buffs.Vulnerable.class, 5f);
		hero.HP = hero.HT;
		boolean hit = brute.attack(hero, 100f, 0, com.qsr.customspd.actors.Char.INFINITE_ACCURACY);
		int blow = hero.HT - hero.HP;
		//escudo não conta no teto: gasta inteiro e o golpe ainda tira até 80% da vida
		hero.HP = hero.HT;
		com.qsr.customspd.actors.buffs.Buff.affect(hero, com.qsr.customspd.actors.buffs.Barrier.class).setShield(5);
		hero.damage(hero.HT * 10, brute);
		int shielded = hero.HT - hero.HP;
		//golpe comum não muda
		hero.HP = hero.HT;
		hero.damage(1, new com.qsr.customspd.levels.features.Chasm());
		int small = hero.HT - hero.HP;
		//com 80% da vida ou menos o golpe grande cobre toda a vida que resta; inimigo não tem teto
		boolean deadly = com.qsr.customspd.james.ClassEdge.blow(hero, hero.HT * 10) >= cap
				&& com.qsr.customspd.james.ClassEdge.blow(brute, 9999) == 9999;
		com.qsr.customspd.actors.buffs.Buff.detach(hero, com.qsr.customspd.actors.buffs.Vulnerable.class);
		com.qsr.customspd.actors.buffs.Buff.detach(hero, com.qsr.customspd.actors.buffs.Barrier.class);
		hero.HP = hp;
		Cheats.set(0, god);
		log((hit && blow == cap && shielded == cap && small >= 1 && small <= 2 && deadly ? "OK" : "FALHA") + " teto de um golpe: vida " + hero.HT
				+ ", Bruto tirou " + blow + ", com escudo " + shielded + ", golpe fraco " + small + ", com pouca vida mata=" + deadly);
	}

	/** Colheita da Foice: matar com qualquer foice solta semente; com espada, nunca */
	private static void scytheCheck(Hero hero, int cell) {
		com.qsr.customspd.actors.hero.HeroClass real = hero.heroClass;
		com.qsr.customspd.items.KindOfWeapon old = hero.belongings.weapon;
		ArrayList<java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer>> talents = new ArrayList<>(hero.talents);
		hero.heroClass = com.qsr.customspd.actors.hero.HeroClass.DRUID;
		hero.talents.clear();
		com.qsr.customspd.actors.hero.Talent.initClassTalents(hero);
		hero.talents.get(0).put(com.qsr.customspd.actors.hero.Talent.DR_SICKLE_HARVEST, 2);
		com.qsr.customspd.actors.mobs.Rat rat = new com.qsr.customspd.actors.mobs.Rat();
		rat.pos = cell;
		com.qsr.customspd.items.KindOfWeapon[] arms = {new Weapons.DruidSickle(), new com.qsr.customspd.items.weapon.melee.Sickle(),
				new com.qsr.customspd.items.weapon.melee.WarScythe(), new Weapons.VampireScythe(), new com.qsr.customspd.items.weapon.melee.Sword()};
		boolean ok = true;
		String text = "";
		for (com.qsr.customspd.items.KindOfWeapon w : arms) {
			hero.belongings.weapon = w;
			int seeds = 0;
			for (int i = 0; i < 60; i++) {
				com.qsr.customspd.james.DruidTalents.onKill(rat, hero);
				com.qsr.customspd.items.Heap heap = Dungeon.level.heaps.get(cell);
				if (heap == null) continue;
				seeds++;
				heap.destroy();
			}
			ok &= (seeds > 0) == !(w instanceof com.qsr.customspd.items.weapon.melee.Sword);
			text += " " + w.getClass().getSimpleName() + "=" + seeds;
		}
		//forja lendária: só a Foice Vampírica rouba vida, as outras fazem sangrar
		boolean forge = true;
		int hp = hero.HP;
		for (int k = 0; k < 4; k++) {
			com.qsr.customspd.items.KindOfWeapon w = arms[k];
			w.rarity = 3;
			hero.belongings.weapon = w;
			hero.HP = 1;
			boolean bled = false;
			for (int i = 0; i < 60; i++) {
				com.qsr.customspd.james.Rarity.onHit(hero, rat, 20);
				bled |= rat.buff(com.qsr.customspd.actors.buffs.Bleeding.class) != null;
				com.qsr.customspd.actors.buffs.Buff.detach(rat, com.qsr.customspd.actors.buffs.Bleeding.class);
			}
			boolean vampire = w instanceof Weapons.VampireScythe;
			forge &= bled != vampire && (hero.HP > 1) == vampire;
			w.rarity = 0;
		}
		hero.HP = hp;
		log((forge ? "OK" : "FALHA") + " foice na forja: roubo de vida so na vampirica, sangramento nas outras");
		hero.belongings.weapon = old;
		hero.heroClass = real;
		hero.talents.clear();
		hero.talents.addAll(talents);
		log((ok ? "OK" : "FALHA") + " druida colheita com qualquer foice, sementes em 60:" + text);
	}

	/** Metamorfa: cada animal com o desenho e os números dele, e o descanso quando a forma acaba */
	private static void metaCheck(Hero hero) {
		com.qsr.customspd.actors.hero.HeroSubClass old = hero.subClass;
		hero.subClass = MetaForm.SUBCLASS;
		boolean ok = Fists.title(49).equals("Forma de Lobo") && Fists.title(50).equals("Forma de Urso")
				&& Fists.title(51).equals("Forma de Pássaro") && MetaForm.powers(hero).length == 3;
		ok &= MetaForm.points(hero, MetaForm.LOBO) > 0 || !Fists.unlocked(49);
		MetaForm m = com.qsr.customspd.actors.buffs.Buff.affect(hero, MetaForm.class);
		m.form = MetaForm.LOBO; m.enter(hero);
		ok &= MetaForm.speed(hero) == 2f && MetaForm.blocks(hero) && MetaForm.armor(hero) == 0;
		m.form = MetaForm.URSO; m.enter(hero);
		ok &= MetaForm.armor(hero) > 0 && MetaForm.damage(hero, 100) == 125 && MetaForm.speed(hero) == 1f;
		m.form = MetaForm.PASSARO; m.enter(hero);
		ok &= hero.flying && MetaForm.damage(hero, 100) == 70 && MetaForm.evasion(hero, 10) >= 15;
		//James 25/12: a barra cheia dura 8 turnos, golpe de animal não enche, e em 0% ela volta ao normal
		if (hero.buff(com.qsr.customspd.james.PowerCore.class) == null) com.qsr.customspd.actors.buffs.Buff.affect(hero, com.qsr.customspd.james.PowerCore.class);
		Fists core = Fists.of(hero);
		int energy = core.energy(), turns = 0, full = MetaForm.duration(hero, MetaForm.PASSARO);
		boolean infinite = com.qsr.customspd.james.Cheats.charges();
		com.qsr.customspd.james.Cheats.set(2, false);
		core.gain(100);
		m.act();
		int before = core.energy();
		Fists.onHit(hero, hero);
		ok &= before < 100 && core.energy() == before;
		for (turns = 1; MetaForm.active(hero) && turns < 50; turns++) m.act();
		ok &= turns == full && core.energy() == com.qsr.customspd.james.DruidTalents.instinctEnergy();
		//com menos de 100% ela não vira animal
		core.gain(99 - core.energy());
		ok &= !core.canPay(49);
		core.gain(1);
		ok &= core.canPay(49);
		core.gain(energy - core.energy());
		com.qsr.customspd.james.Cheats.set(2, infinite);
		ok &= !MetaForm.active(hero)
				&& (!hero.flying || hero.buff(com.qsr.customspd.actors.buffs.Levitation.class) != null);
		hero.subClass = old;
		log((ok ? "OK" : "FALHA") + " druida metamorfa: lobo rapido, urso forte, passaro voa, a energia desce e em 0% volta (" + turns + " turnos)");
	}

	private static void besteiroSubclasses(Hero hero) {
		com.qsr.customspd.actors.hero.HeroSubClass old = hero.subClass;
		boolean ok = Besteiro.subPower(hero) < 0 || old != com.qsr.customspd.actors.hero.HeroSubClass.NONE;
		hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.MARKSMAN;
		ok &= Besteiro.visionBonus(hero) >= 4 && Besteiro.senseRange(hero) >= 6 && Fists.unlocked(Besteiro.VIGILIA) && !Fists.unlocked(Besteiro.TORRE);
		ok &= !hero.heroClass.subClasses()[0].title().contains("Franco") && hero.heroClass.subClasses()[0].title().equals(com.qsr.customspd.messages.Messages.get(com.qsr.customspd.actors.hero.HeroSubClass.class, "marksman"));
		int far = Besteiro.shot(hero, null, 100);
		ok &= far == 100;
		hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.HUNTER;
		ok &= Besteiro.cost(hero, 50) == 40 && Fists.unlocked(Besteiro.TORRE) && !Fists.unlocked(Besteiro.VIGILIA);
		ok &= hero.heroClass.subClasses()[1].title().equals(com.qsr.customspd.messages.Messages.get(com.qsr.customspd.actors.hero.HeroSubClass.class, "hunter"));
		ok &= Fists.title(Besteiro.VIGILIA).equals(com.qsr.customspd.messages.Tr.t("Vigil")) && Fists.title(Besteiro.TORRE).equals(com.qsr.customspd.messages.Tr.t("Crossbow Turret"));
		hero.subClass = old;
		log((ok ? "OK" : "FALHA") + " besteiro subclasses sentinela e artifice");
	}

	/** poderes dos personagens novos: saíram do livro e viraram talentos, um por faixa */
	private static void poderes() {
		try {
			Hero hero = Dungeon.hero;
			com.qsr.customspd.actors.hero.HeroClass cls = hero.heroClass;
			int[] own = Fists.powersOf(cls);
			druidCheck(hero);
			if (cls == com.qsr.customspd.actors.hero.HeroClass.ARCHER) {
				//Arqueiro: os poderes vêm do arco pelo nível, sem talento, e gastam flecha
				int oldLvl = hero.lvl;
				hero.lvl = 1;
				boolean ok = !Fists.unlocked(own[0]);
				hero.lvl = ArcaneBow.level(1);
				ok &= Fists.unlocked(own[0]) && !Fists.unlocked(own[1]) && ArcaneBow.tier(hero) == 1;
				hero.lvl = ArcaneBow.level(6);
				ok &= Fists.unlocked(own[5]) && ArcaneBow.tier(hero) == 6;
				hero.lvl = oldLvl;
				ok &= Fists.powerTalents(cls, 1).isEmpty() && Arrows.count(hero) >= 1;
				int before = Arrows.count(hero);
				ok &= Arrows.spend(hero) && (Cheats.charges() || Arrows.count(hero) == before - 1);
				Arrows.give(hero, 1);
				log((ok ? "OK" : "FALHA") + " arco do arqueiro libera poderes por nivel e gasta flecha");
				besteiroSubclasses(hero);
			} else if (own != null && Fists.byLevel(cls)) {
				//Lutador, Espectral, Invocador, Necromante: poderes liberam pelo nível, fora da árvore
				int oldLvl = hero.lvl;
				boolean druid = cls == com.qsr.customspd.actors.hero.HeroClass.DRUID;
				com.qsr.customspd.actors.hero.HeroSubClass oldSub = hero.subClass;
				//Druida (James 23/12): os poderes por nível são só da subclasse Elemental
				if (druid) hero.subClass = com.qsr.customspd.james.ElementalForm.SUBCLASS;
				hero.lvl = 1;
				boolean ok = hero.buff(PowerCore.class) != null && !Fists.unlocked(own[0]) && Fists.powerTalents(cls, 1).isEmpty();
				hero.lvl = ArcaneBow.level(1);
				ok &= Fists.unlocked(own[0]) && !Fists.unlocked(own[1]);
				hero.lvl = ArcaneBow.level(6);
				ok &= Fists.unlocked(own[own.length - 1]);
				if (druid) {
					hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.NONE;
					ok &= !Fists.unlocked(own[0]);
					hero.subClass = com.qsr.customspd.james.MetaForm.SUBCLASS;
					ok &= !Fists.unlocked(own[0]);
				}
				hero.subClass = oldSub;
				hero.lvl = oldLvl;
				Item host = druid ? hero.belongings.getItem(Slingshot.class) : hero.belongings.artifact;
				ok &= host != null && (druid ? !host.actions(hero).contains("POWERS") && host.actions(hero).contains(Slingshot.AC_SEED)
						: "MENU".equals(host.defaultAction()));
				log((ok ? "OK" : "FALHA") + (druid ? " poderes por nivel so da Elemental, estilingue so municao " : " poderes por nivel no menu ") + cls.name());
			} else if (own != null) {
				com.qsr.customspd.actors.hero.Talent first = com.qsr.customspd.actors.hero.Talent.ofPower(own[0]);
				boolean ok = hero.buff(PowerCore.class) != null && hero.belongings.getItem(Fists.class) == null
						&& hero.pointsInTalent(first) == 0 && !Fists.unlocked(own[0]) && PowerShortcut.find(hero, own[0]) == null;
				hero.upgradeTalent(first);
				ok &= Fists.unlocked(own[0]) && PowerShortcut.find(hero, own[0]) != null && !Fists.unlocked(own[1]);
				com.qsr.customspd.actors.hero.Talent second = com.qsr.customspd.actors.hero.Talent.ofPower(own[1]);
				hero.upgradeTalent(second);
				ok &= Fists.unlocked(own[1]) && PowerShortcut.find(hero, own[1]) != null;
				ok &= Fists.of(hero) != null;
				log((ok ? "OK" : "FALHA") + " poderes viraram talentos " + cls.name());
			}
			int base = com.qsr.customspd.actors.hero.Hero.talentPointsEarned(com.qsr.customspd.actors.hero.Hero.MAX_LEVEL);
			for (com.qsr.customspd.actors.hero.HeroClass c : com.qsr.customspd.actors.hero.HeroClass.values()) {
				int[] powers = Fists.powersOf(c);
				if (powers == null) continue;
				int n = 0;
				for (int tier = 1; tier <= 6; tier++) {
					for (com.qsr.customspd.actors.hero.Talent t : Fists.powerTalents(c, tier)) {
						if (t.title().isEmpty() || !t.desc().contains("_+1:_")) throw new Exception("texto " + t);
						n++;
					}
				}
				java.util.ArrayList<java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer>> t = new java.util.ArrayList<>();
				com.qsr.customspd.actors.hero.Talent.initClassTalents(c, t);
				com.qsr.customspd.actors.hero.Talent.initSubclassTalents(c.subClasses()[0], t);
				if (c.armorAbilities().length > 0 && com.qsr.customspd.james.TrialTalents.of(c).length == 0) com.qsr.customspd.actors.hero.Talent.initArmorTalents(c.armorAbilities()[0], t);
				for (java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer> tier : t) if (tier.size() > 4) throw new Exception("faixa com " + tier.size() + " talentos");
				int capacity = 0, earned = base;
				for (java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer> tier : t) for (com.qsr.customspd.actors.hero.Talent x : tier.keySet()) capacity += x.maxPoints();
				int want = Fists.byLevel(c) ? 0 : powers.length;
				log((n == want && earned == 49 && capacity > earned ? "OK" : "FALHA") + " poderes " + c.name() + " talentos=" + n
						+ " capacidade=" + capacity + " pontos=" + earned);
			}
		} catch (Throwable e) {
			log("FALHA poderes: " + e);
		}
	}

	/** Chave Esqueleto: equipada abre com carga, gasta a carga e recarrega com o tempo */
	private static void masterKey() {
		com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
		com.qsr.customspd.items.KindofMisc old = hero.belongings.misc;
		MasterKey key = new MasterKey();
		key.identify();
		hero.belongings.misc = key;
		boolean readyOk = MasterKey.ready(hero) == key;
		boolean used = MasterKey.use(hero) && MasterKey.use(hero) && MasterKey.use(hero);
		boolean empty = MasterKey.ready(hero) == null;
		key.charge(hero, 4f);
		boolean recharged = MasterKey.ready(hero) != null;
		hero.belongings.misc = old;
		boolean ok = readyOk && used && empty && recharged;
		log((ok ? "OK" : "FALHA") + " chave pronta=" + readyOk + " usou3=" + used + " vazia=" + empty + " recarregou=" + recharged);
	}

	/** inimigos crescem andar a andar; Difícil e Pesadelo por cima; faixas 5 e 6 de talentos */
	private static void escala() {
		try {
			int e = Scaling.extra();
			com.qsr.customspd.actors.mobs.Rat base = new com.qsr.customspd.actors.mobs.Rat();
			com.qsr.customspd.actors.mobs.Rat r = new com.qsr.customspd.actors.mobs.Rat();
			Scaling.onSpawn(r);
			//o crescimento é cheio até o 50º andar extra e um terço depois
			float grown = Math.min(e, 50) + Math.max(0, e - 50) / 3f;
			int want = Math.round(base.HT * (1f + Scaling.HP * grown) * Scaling.easeHp());
			boolean hp = r.HT == want && r.HP == r.HT;
			int number = Scaling.floor();
			boolean slow = number > Scaling.EARLY;
			boolean cap = slow ? r.maxLvl >= Scaling.level(number) + 5 : r.maxLvl == base.maxLvl + Math.round(Scaling.CAP * e);
			//experiência: do andar 11 em diante toda luta vale algo; quem está atrás do andar ganha mais, quem está na frente ganha menos
			int lvl = Dungeon.hero.lvl, due = Math.round(Scaling.level(number));
			com.qsr.customspd.actors.mobs.Brute b = new com.qsr.customspd.actors.mobs.Brute();
			Scaling.onSpawn(b);
			int least = Integer.MAX_VALUE;
			float[] xp = new float[3]; //atrás, no nível, na frente
			for (int k = 0; k < 3; k++) {
				Dungeon.hero.lvl = due + (k - 1) * 5;
				for (int i = 0; i < 300; i++) {
					int got = Scaling.exp(b);
					least = Math.min(least, got);
					xp[k] += got / 300f;
				}
			}
			Dungeon.hero.lvl = lvl;
			boolean exp = !slow || (least >= 1 && xp[0] > xp[1] && xp[1] > xp[2]);
			Cheats.set(Cheats.HARD, true);
			float hard = Scaling.damage(r) / (1f + Scaling.DMG * grown) / Scaling.easeDamage();
			boolean magic = Math.abs(Scaling.magic(r) / Scaling.easeDamage() - 1.3f) < 0.01f;
			Cheats.set(Cheats.HARD, false);
			Cheats.set(Cheats.NIGHTMARE, true);
			float night = Scaling.damage(r) / (1f + Scaling.DMG * grown) / Scaling.easeDamage();
			magic &= Math.abs(Scaling.magic(r) / Scaling.easeDamage() - 1.6f) < 0.01f;
			boolean both = Cheats.challenge() && Cheats.nightmare();
			Cheats.set(Cheats.NIGHTMARE, false);
			boolean modes = Math.abs(hard - 1.3f) < 0.01f && Math.abs(night - 1.6f) < 0.01f && both && !Cheats.challenge()
					&& magic && Math.abs(Scaling.magic(r) / Scaling.easeDamage() - 1f) < 0.01f; //a magia dos inimigos acompanha os modos
			boolean ally = Scaling.hp(Dungeon.hero) == 1f;
			boolean tiers = com.qsr.customspd.actors.hero.Talent.MAX_TALENT_TIERS == 6
					&& Dungeon.hero.talents.get(5).containsKey(com.qsr.customspd.actors.hero.Talent.MT_CRIT);
			//andares puxados: do 10 em diante, no máximo 5 andares até o próximo puxado ou chefe, e nunca dois puxados quase seguidos
			StringBuilder hardList = new StringBuilder();
			boolean rhythm = true;
			for (int n = 1, last = 10, before = 0; n < Floors.path().size(); n++) {
				String name = Floors.path().get(n - 1);
				boolean hard1 = com.qsr.customspd.james.HardFloors.at(n);
				if (!hard1 && Floors.common(name) && !com.qsr.customspd.james.boss.Bosses.arenaFloor(name)) continue;
				if (n > 10 && n - last > 5) rhythm = false;
				last = Math.max(last, n);
				if (!hard1) continue;
				if (before > 0 && n - before < 4) rhythm = false;
				before = n;
				hardList.append(n).append(' ');
			}
			log((rhythm && hardList.length() > 0 ? "OK" : "FALHA") + " andares puxados: " + hardList);
			boolean ok = e > 0 && hp && cap && exp && modes && ally && tiers;
			log((ok ? "OK" : "FALHA") + " escala andar=" + Floors.number(Dungeon.levelName) + " extra=" + e
					+ " rato vida " + base.HT + "->" + r.HT + " limite " + base.maxLvl + "->" + r.maxLvl
					+ String.format(java.util.Locale.ROOT, " exp do bruto: 5 niveis atras %.1f, no nivel %d %.1f, 5 na frente %.1f, menor %d", xp[0], due, xp[1], xp[2], least)
					+ " dificil=" + hard + " pesadelo=" + night + " heroi=" + ally + " faixa6=" + tiers);
		} catch (Throwable t) {
			log("FALHA escala: " + t);
		}
	}

	/** Cargas infinitas: runa, chave, varinha, artefato e armadura não perdem carga */
	private static void infinito() {
		com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
		int home = hero.pos, dest = -1;
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (c != home && Dungeon.level.visited[c] && Dungeon.level.passable[c]
					&& com.qsr.customspd.actors.Actor.findChar(c) == null) { dest = c; break; }
		}
		TeleportRune rune = hero.belongings.getItem(TeleportRune.class);
		boolean added = false;
		if (rune == null) { rune = new TeleportRune(); added = rune.collect(hero.belongings.backpack); }
		com.qsr.customspd.items.KindofMisc oldMisc = hero.belongings.misc;
		boolean old = Cheats.charges();
		try {
			//sem o modo: a runa gasta (prova que o teste mede algo)
			Cheats.set(2, false);
			rune.cheatRefill();
			int before = rune.charges();
			if (dest >= 0) { rune.teleport(hero, dest); rune.teleport(hero, home); }
			boolean spendsOff = dest >= 0 && rune.charges() < before;

			//com o modo: 5 teleportes e a carga não cai
			Cheats.set(2, true);
			Cheats.refill(hero);
			int full = rune.charges();
			for (int i = 0; i < 5 && dest >= 0; i++) { rune.teleport(hero, dest); rune.teleport(hero, home); }
			boolean runeOk = dest >= 0 && rune.charges() >= full && hero.pos == home;

			MasterKey key = new MasterKey();
			key.identify();
			hero.belongings.misc = key;
			Cheats.refill(hero);
			String keyBefore = key.status();
			boolean keyOk = MasterKey.use(hero) && MasterKey.use(hero) && MasterKey.use(hero)
					&& MasterKey.use(hero) && keyBefore != null && keyBefore.equals(key.status());

			com.qsr.customspd.items.wands.WandOfMagicMissile wand = new com.qsr.customspd.items.wands.WandOfMagicMissile();
			wand.identify();
			wand.curCharges = 0;
			hero.belongings.backpack.items.add(wand);
			//esvazia a chave sem o modo, liga o modo e confere que tudo enche
			Cheats.set(2, false);
			for (int i = 0; i < 10 && MasterKey.ready(hero) != null; i++) MasterKey.use(hero);
			boolean drained = MasterKey.ready(hero) == null;
			Cheats.set(2, true);
			Cheats.refill(hero);
			boolean wandOk = wand.curCharges == wand.maxCharges;
			boolean artOk = drained && MasterKey.ready(hero) != null;
			hero.belongings.backpack.items.remove(wand);

			boolean ok = spendsOff && runeOk && keyOk && wandOk && artOk;
			log((ok ? "OK" : "FALHA") + " cargas infinitas desligado-gasta=" + spendsOff + " runa=" + runeOk
					+ " (" + rune.charges() + ") chave=" + keyOk + " varinha=" + wandOk + " artefato=" + artOk);
		} catch (Throwable e) {
			log("FALHA cargas infinitas: " + e);
		} finally {
			hero.belongings.misc = oldMisc;
			if (added) rune.detachAll(hero.belongings.backpack);
			Cheats.set(2, old);
			if (hero.pos != home) { hero.pos = home; hero.sprite.place(home); }
		}
	}

	/** bugigangas: cada uma na mochila, efeitos consultados e janela do catalisador aberta */
	private static void trinkets() {
		com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
		int ok = 0, total = 0;
		StringBuilder bad = new StringBuilder();
		for (Class<?> cls : com.qsr.customspd.items.Generator.Category.TRINKET.classes) {
			total++;
			try {
				com.qsr.customspd.items.Item t = (com.qsr.customspd.items.Item) com.watabou.utils.Reflection.newInstance(cls);
				t.identify();
				t.collect(hero.belongings.backpack);
				String text = t.name() + t.info();
				//consulta os efeitos com a bugiganga na mochila
				com.qsr.customspd.items.trinkets.FerretTuft.evasionMultiplier();
				com.qsr.customspd.items.trinkets.SaltCube.hungerGainMultiplier();
				com.qsr.customspd.items.trinkets.SaltCube.healthRegenMultiplier();
				com.qsr.customspd.items.trinkets.RatSkull.exoticChanceMultiplier();
				com.qsr.customspd.items.trinkets.EyeOfNewt.mindVisionRange();
				com.qsr.customspd.items.trinkets.DimensionalSundial.spawnMultiplierAtCurrentTime();
				com.qsr.customspd.items.trinkets.MimicTooth.mimicChanceMultiplier();
				com.qsr.customspd.items.trinkets.ExoticCrystals.consumableExoticChance();
				com.qsr.customspd.items.trinkets.ChaoticCenser.averageTurnsUntilGas();
				com.qsr.customspd.items.trinkets.ThirteenLeafClover.alterHeroDamageChance();
				com.qsr.customspd.items.trinkets.VialOfBlood.delayBurstHealing();
				com.qsr.customspd.items.trinkets.ParchmentScrap.enchantChanceMultiplier();
				com.qsr.customspd.items.trinkets.PetrifiedSeed.grassLootMultiplier();
				com.qsr.customspd.items.trinkets.TrapMechanism.revealHiddenTrapChance();
				com.qsr.customspd.items.trinkets.CrackedSpyglass.extraLootChance();
				com.qsr.customspd.items.trinkets.ShardOfOblivion.lootChanceMultiplier();
				t.detachAll(hero.belongings.backpack);
				if (text.contains("!!!NO TEXT")) bad.append(" texto:").append(cls.getSimpleName());
				else ok++;
			} catch (Throwable e) {
				bad.append(" ").append(cls.getSimpleName()).append("=").append(e);
			}
		}
		boolean wnd;
		try {
			com.qsr.customspd.items.trinkets.TrinketCatalyst cata = new com.qsr.customspd.items.trinkets.TrinketCatalyst();
			com.qsr.customspd.items.trinkets.TrinketCatalyst.WndTrinket w = new com.qsr.customspd.items.trinkets.TrinketCatalyst.WndTrinket(cata);
			com.qsr.customspd.scenes.GameScene.show(w);
			w.hide();
			wnd = true;
		} catch (Throwable e) {
			wnd = false;
			bad.append(" catalisador=").append(e);
		}
		log((ok == total && wnd ? "OK" : "FALHA") + " bugigangas " + ok + "/" + total + " janela=" + wnd + bad);
	}

	/** Clérigo do Shattered: feitiços, talentos, subclasses, habilidades e Tomo Sagrado com textos e ícones */
	private static void cleric() {
		StringBuilder bad = new StringBuilder();
		int spells = 0;
		String nt = com.qsr.customspd.messages.Messages.NO_TEXT_FOUND;
		try {
			for (com.qsr.customspd.actors.hero.spells.ClericSpell s : com.qsr.customspd.actors.hero.spells.ClericSpell.getAllSpells()) {
				spells++;
				String t = s.name() + s.desc();
				if (t.contains(nt)) bad.append(" texto:").append(s.getClass().getSimpleName());
				if (s.icon() == null) bad.append(" icone:").append(s.getClass().getSimpleName());
			}
			for (com.qsr.customspd.actors.hero.Talent t : new com.qsr.customspd.actors.hero.Talent[]{
					com.qsr.customspd.actors.hero.Talent.SATIATED_SPELLS, com.qsr.customspd.actors.hero.Talent.HOLY_LANCE,
					com.qsr.customspd.actors.hero.Talent.LAY_ON_HANDS, com.qsr.customspd.actors.hero.Talent.STASIS}) {
				if ((t.title() + t.desc()).contains(nt)) bad.append(" talento:").append(t.name());
			}
			for (com.qsr.customspd.actors.hero.HeroSubClass sc : com.qsr.customspd.actors.hero.HeroClass.CLERIC.subClasses()) {
				if ((sc.title() + sc.desc()).contains(nt)) bad.append(" subclasse:").append(sc.name());
			}
			for (com.qsr.customspd.actors.hero.abilities.ArmorAbility a : com.qsr.customspd.actors.hero.HeroClass.CLERIC.armorAbilities()) {
				if ((a.name() + a.desc()).contains(nt)) bad.append(" habilidade:").append(a.getClass().getSimpleName());
				if (a.talents().length == 0) bad.append(" semtalentos:").append(a.getClass().getSimpleName());
			}
			com.qsr.customspd.items.artifacts.HolyTome tome = new com.qsr.customspd.items.artifacts.HolyTome();
			if ((tome.name() + tome.info()).contains(nt)) bad.append(" tomo");
		} catch (Throwable e) {
			bad.append(" erro=").append(e);
		}
		//lança feitiços sem alvo e ataca um inimigo com os efeitos ativos
		String cast = "";
		try {
			com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
			com.qsr.customspd.items.artifacts.HolyTome tome = new com.qsr.customspd.items.artifacts.HolyTome();
			com.qsr.customspd.actors.hero.spells.ClericSpell[] list = {
					com.qsr.customspd.actors.hero.spells.HolyWeapon.INSTANCE, com.qsr.customspd.actors.hero.spells.HolyWard.INSTANCE,
					com.qsr.customspd.actors.hero.spells.DivineSense.INSTANCE, com.qsr.customspd.actors.hero.spells.Radiance.INSTANCE,
					com.qsr.customspd.actors.hero.spells.Cleanse.INSTANCE};
			for (com.qsr.customspd.actors.hero.spells.ClericSpell sp : list) {
				sp.onCast(tome, hero);
				cast += " " + sp.getClass().getSimpleName();
			}
			Dungeon.observe();
			boolean wep = hero.buff(com.qsr.customspd.actors.hero.spells.HolyWeapon.HolyWepBuff.class) != null;
			boolean ward = hero.buff(com.qsr.customspd.actors.hero.spells.HolyWard.HolyArmBuff.class) != null;
			com.qsr.customspd.actors.mobs.Mob target = null;
			for (com.qsr.customspd.actors.mobs.Mob m : Dungeon.level.mobs) { if (m.alignment == com.qsr.customspd.actors.Char.Alignment.ENEMY) { target = m; break; } }
			if (target != null) {
				hero.attackProc(target, 5);
				target.defenseProc(hero, 5);
				hero.defenseProc(target, 5);
				cast += " ataque";
			}
			if (!wep || !ward) bad.append(" buffs wep=").append(wep).append(" ward=").append(ward);
		} catch (Throwable e) {
			bad.append(" lancar=").append(e);
			StackTraceElement[] st = e.getStackTrace();
			for (int i = 0; i < Math.min(4, st.length); i++) bad.append(" @").append(st[i]);
		}
		log((bad.length() == 0 && spells >= 25 ? "OK" : "FALHA") + " clerigo feiticos=" + spells + " lancados:" + cast + bad);
	}

	/** runas, armaduras novas, Sacerdotisa e Guardião, incluindo salvar e carregar */
	private static void novidades() {
		try {
			com.qsr.customspd.actors.hero.Hero hero = Dungeon.hero;
			for (Item item : new Item[]{new FrostArmor(), new StormArmor(), new VampireArmor(), new SharpenRune()}) {
				item.collect();
				item.info();
				item.image();
			}
			com.qsr.customspd.items.weapon.melee.Longsword sword = new com.qsr.customspd.items.weapon.melee.Longsword();
			sword.sharpened = true;
			com.watabou.utils.Bundle b = new com.watabou.utils.Bundle();
			b.put("w", sword);
			boolean sharp = ((com.qsr.customspd.items.weapon.Weapon) b.get("w")).sharpened && sword.min() >= sword.max() / 2;
			//arco e cajado também afiam, e o cajado leva a runa para a varinha, até depois de gravar e trocar de varinha
			com.qsr.customspd.items.weapon.SpiritBow bow = new com.qsr.customspd.items.weapon.SpiritBow();
			sharp &= SharpenRune.can(bow);
			bow.sharpened = true;
			sharp &= !SharpenRune.can(bow) && bow.min() >= bow.max() / 2;
			com.qsr.customspd.items.weapon.melee.MagesStaff staff = new com.qsr.customspd.items.weapon.melee.MagesStaff(new com.qsr.customspd.items.wands.WandOfDisintegration());
			sharp &= SharpenRune.can(staff);
			staff.sharpened = true;
			staff.sharpenWand();
			for (int i = 0; i < 6; i++) staff.upgrade();
			b.put("s", staff);
			staff = (com.qsr.customspd.items.weapon.melee.MagesStaff) b.get("s");
			com.qsr.customspd.items.wands.DamageWand held = (com.qsr.customspd.items.wands.DamageWand) staff.heldWand();
			sharp &= held.min() >= held.max() / 2 && held.min() > held.min(held.buffedLvl());
			for (int i = 0; i < 200; i++) sharp &= held.damageRoll() >= held.max() / 2;
			staff.imbueWand(new com.qsr.customspd.items.wands.WandOfLightning(), null);
			sharp &= !held.sharpened && ((com.qsr.customspd.items.wands.DamageWand) staff.heldWand()).sharpened;
			com.qsr.customspd.actors.mobs.Mob foe = new Guardian.ShadowSoldier();
			foe.pos = hero.pos + 1;
			foe.HP = foe.HT = 10000;
			GameScene.add(foe);
			for (int i = 0; i < 60; i++) {
				new FrostArmor().proc(foe, hero, 10);
				new VampireArmor().proc(foe, hero, 10);
				if (hero.sprite.parent != null) new StormArmor().proc(foe, hero, 10);
			}
			TeleportRune rune = new TeleportRune();
			com.watabou.utils.Bundle r = new com.watabou.utils.Bundle();
			r.put("r", rune);
			boolean charges = "3/3".equals(((TeleportRune) r.get("r")).status());
			Guardian.summon(hero, hero.pos);
			Guardian g = null;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Guardian) g = (Guardian) m;
			int turns = 0;
			for (int hp = 3; hp >= 1; hp--) {
				g.HP = g.HT * hp / 3 - 1;
				for (int i = 0; i < 20; i++, turns++) {
					hero.HP = hero.HT;
					g.act();
				}
			}
			com.watabou.utils.Bundle gb = new com.watabou.utils.Bundle();
			gb.put("g", g);
			gb.put("p", new Priestess());
			gb.put("s", new Ending.State());
			gb.get("g"); gb.get("p"); gb.get("s");
			new FixedSprite.PriestessSprite();
			new FixedSprite.CrystalSprite();
			g.die(null);
			boolean done = Ending.state(hero).defeated;
			Ending.bossLoot(g);
			log((sharp && charges && done ? "OK" : "FALHA") + " novidades afiada=" + sharp + " cargas=" + charges + " guardiao=" + done + " turnos=" + turns);
		} catch (Throwable e) {
			StringBuilder t = new StringBuilder("FALHA novidades: " + e);
			for (int i = 0; i < Math.min(6, e.getStackTrace().length); i++) t.append(" | ").append(e.getStackTrace()[i]);
			log(t.toString());
		}
	}

	/** o final: Santuário com o Cavaleiro, a barreira e a Sacerdotisa presa; matar o Cavaleiro derruba a barreira */
	private static void santuario() {
		try {
			Guardian g = null;
			int barrier = 0;
			boolean bound = false;
			for (Mob m : Dungeon.level.mobs) {
				if (m instanceof Guardian) g = (Guardian) m;
				if (m instanceof Story.Barrier) barrier++;
				if (m instanceof Story.Bound) bound = true;
			}
			log((g != null && barrier == 13 && bound ? "OK" : "FALHA") + " santuario cavaleiro=" + (g != null) + " barreira=" + barrier + " sacerdotisa=" + bound);
			if (g != null) {
				g.die(null);
				int left = 0;
				for (Mob m : Dungeon.level.mobs) if (m instanceof Story.Barrier) left++;
				for (Gizmo w : Game.scene().snapshot()) if (w instanceof Window) ((Window) w).hide();
				log((left == 0 && Ending.state(Dungeon.hero).defeated ? "OK" : "FALHA") + " santuario barreira caiu restantes=" + left);
				boolean dropped = false;
				for (com.qsr.customspd.items.Heap h : Dungeon.level.heaps.valueList())
					for (Item i : h.items) if (i instanceof AldricBlade) dropped = true;
				AldricBlade b = new AldricBlade();
				b.target = 7;
				com.watabou.utils.Bundle bb = new com.watabou.utils.Bundle();
				bb.put("b", b);
				boolean kept = ((AldricBlade) bb.get("b")).target == 7 && b.max() > new com.qsr.customspd.items.weapon.melee.Greatsword().max();
				log((dropped && kept ? "OK" : "FALHA") + " lamina de aldric caiu=" + dropped + " salva=" + kept);
				Ending.state(Dungeon.hero).defeated = false;
			}
			//resgates: as cinco pessoas e os moradores salvos (figuras e salvar/carregar)
			boolean people = true;
			for (int who = 0; who < 5; who++) {
				Story.Captive c = Story.Captive.make(who);
				c.sprite();
				com.watabou.utils.Bundle cb = new com.watabou.utils.Bundle();
				cb.put("c", c);
				people &= cb.get("c") instanceof Story.Captive && Story.reward(who) != null == (who != Story.TAM);
			}
			for (Story.Rescued r : new Story.Rescued[]{new Story.RescuedEila(), new Story.RescuedCadoc(), new Story.RescuedRonan(), new Story.RescuedYsolde()}) {
				r.sprite();
				people &= r.lines().length > 0;
			}
			//tarefas antes dos resgates: vigias, chave da cela, gelo
			for (Mob m : new Mob[]{new RescueTasks.WebSpider(), new RescueTasks.Jailer(), new RescueTasks.RuneCrystal(), new RescueTasks.TamShadow()}) {
				m.sprite();
				com.watabou.utils.Bundle mb = new com.watabou.utils.Bundle();
				mb.put("m", m);
				people &= mb.get("m").getClass() == m.getClass() && m.name() != null;
			}
			Story.Captive ronan = Story.Captive.make(Story.RONAN);
			ronan.ice = 3;
			com.watabou.utils.Bundle rb = new com.watabou.utils.Bundle();
			rb.put("r", ronan);
			boolean ice = ((Story.Captive) rb.get("r")).ice == 3;
			boolean eila = RescueTasks.ready(Story.Captive.make(Story.EILA), Dungeon.hero);
			boolean cadoc = RescueTasks.ready(Story.Captive.make(Story.CADOC), Dungeon.hero);
			log((ice && cadoc && eila ? "OK" : "FALHA") + " tarefas dos resgates gelo=" + ice + " cela=" + cadoc + " teia=" + eila);
			Ending.State s = new Ending.State();
			s.rescued = 21; s.ritual = true; s.freed = true;
			com.watabou.utils.Bundle sb = new com.watabou.utils.Bundle();
			sb.put("s", s);
			Ending.State back = (Ending.State) sb.get("s");
			people &= back.rescued == 21 && back.ritual && back.freed;
			log((people ? "OK" : "FALHA") + " resgates da historia");
		} catch (Throwable e) {
			StringBuilder t = new StringBuilder("FALHA santuario: " + e);
			for (int i = 0; i < Math.min(6, e.getStackTrace().length); i++) t.append(" | ").append(e.getStackTrace()[i]);
			log(t.toString());
		}
	}

	private static void quatro() {
		try {
			TransmutationRecipe r = new TransmutationRecipe();
			java.util.ArrayList<Item> in = new java.util.ArrayList<>();
			in.add(new com.qsr.customspd.items.stones.StoneOfShock().quantity(2));
			in.add(new com.qsr.customspd.items.stones.StoneOfBlink());
			boolean recipe = com.qsr.customspd.items.Recipe.findRecipes(in).size() > 0 && r.brew(in) != null && in.get(0).quantity() == 0;
			com.qsr.customspd.items.weapon.melee.Longsword s = new com.qsr.customspd.items.weapon.melee.Longsword();
			s.level(20);
			boolean damage = s.max() < s.max(20) && s.max() > s.max(10);
			log((recipe && damage ? "OK" : "FALHA") + " receita=" + recipe + " dano+20=" + s.max() + " (antes " + s.max(20) + ", +10 " + s.max(10) + ")");
		} catch (Throwable e) {
			log("FALHA quatro: " + e);
		}
	}

	/** simula um mod que troca o mapa inteiro: o jogo ainda tem de começar na aldeia */
	/** desenho que troca a textura depois do construtor não pode mostrar a folha inteira (botão de ataque, janelas) */
	private static void folhaInteira() {
		try {
			com.watabou.noosa.Image[] all = {
					new com.qsr.customspd.james.boss.RareMobs.RatQueenSprite(),
					new com.qsr.customspd.james.VillagerSprite.Runist() };
			StringBuilder bad = new StringBuilder();
			for (com.watabou.noosa.Image s : all) {
				((com.watabou.noosa.MovieClip) s).paused = true;
				if (s.width >= s.texture.width) bad.append(' ').append(s.getClass().getSimpleName());
			}
			log((bad.length() == 0 ? "OK" : "FALHA") + " desenho sem folha inteira" + bad);
		} catch (Throwable e) {
			log("FALHA desenho sem folha inteira: " + e);
		}
	}

	/** inimigos de mod (json) criados por armadilha, raro do andar, mapas e save: nada pode travar */
	private static void inimigosDeMod() {
		try {
			com.qsr.customspd.actors.mobs.Bestiary b = com.qsr.customspd.actors.mobs.Bestiary.INSTANCE;
			StringBuilder bad = new StringBuilder();
			for (java.util.Map.Entry<String, com.qsr.customspd.modding.LevelScheme> e : Dungeon.layout.getDungeon().entrySet()) {
				for (String n : e.getValue().getBestiary()) if (b.create(n) == null) bad.append(' ').append(e.getKey()).append(':').append(n);
				String r = e.getValue().getRareMob();
				if (r != null && b.create(r) == null) bad.append(' ').append(e.getKey()).append(":raro=").append(r);
			}
			log((bad.length() == 0 ? "OK" : "FALHA") + " nomes de inimigos dos andares" + bad);
			//raro de mod (More Mobs usa "noob" como rare_mob): antes virava classe nula e travava
			Mob noob = b.create("noob");
			boolean rare = noob instanceof CustomMob && noob.sprite() != null;
			java.util.List<String> q = new java.util.ArrayList<>(java.util.Arrays.asList("cockroach", "noob"));
			Mob first = b.create(CustomMob.class, q);
			boolean queue = first != null && first.name().equals(new CustomMob("cockroach").name()) && q.size() == 1;
			boolean unknown = b.create("NaoExisteNenhum") == null;
			log((rare && queue && unknown ? "OK" : "FALHA") + " inimigo raro de mod raro=" + rare + " fila=" + queue + " desconhecido=" + unknown);
			//armadilha de distorção e criação normal do andar, várias vezes
			int n = 0;
			for (int i = 0; i < 60; i++) {
				Mob m = i % 2 == 0 ? b.randomMob() : Dungeon.level.createMob();
				if (m != null && m.sprite() != null) n++;
			}
			log((n == 60 ? "OK" : "FALHA") + " inimigos aleatorios do andar " + n + "/60");
			//salvar e carregar: inimigo de mod aliado continua aliado e com a vida crescida
			CustomMob c = new CustomMob("noob");
			c.HT = c.HP = 999;
			c.alignment = com.qsr.customspd.actors.Char.Alignment.ALLY;
			com.watabou.utils.Bundle bundle = new com.watabou.utils.Bundle();
			bundle.put("m", c);
			Mob c2 = (Mob) bundle.get("m");
			boolean save = c2 instanceof CustomMob && c2.HT == 999 && c2.alignment == com.qsr.customspd.actors.Char.Alignment.ALLY && c2.sprite() != null;
			log((save ? "OK" : "FALHA") + " inimigo de mod salvo e carregado");
			modDesligado();
		} catch (Throwable e) {
			log("FALHA inimigos de mod: " + e);
		}
	}

	/** save com inimigo de um mod que depois foi desligado: o andar carrega sem ele, sem travar */
	private static void modDesligado() {
		try {
			int errosAntes = com.watabou.utils.ErrorLog.count;
			//inimigo de mod cujo json não existe mais (como se o mod tivesse sido desligado)
			CustomMob ghost = new CustomMob("noob");
			java.lang.reflect.Field f = CustomMob.class.getDeclaredField("name");
			f.setAccessible(true);
			f.set(ghost, "ModDesligadoTeste");
			ghost.pos = Dungeon.hero.pos;
			com.watabou.utils.Bundle one = new com.watabou.utils.Bundle();
			one.put("m", ghost);
			Object back = one.get("m");
			boolean single = back instanceof CustomMob && ((CustomMob) back).isMissing();
			//andar inteiro salvo com esse inimigo e carregado de novo
			com.qsr.customspd.levels.Level lv = Dungeon.level;
			int antes = lv.mobs.size();
			com.watabou.utils.Bundle lb = new com.watabou.utils.Bundle();
			lv.mobs.add(ghost);
			try {
				lv.storeInBundle(lb);
			} finally {
				lv.mobs.remove(ghost);
			}
			com.qsr.customspd.levels.Level copy = com.watabou.utils.Reflection.newInstance(lv.getClass());
			copy.restoreFromBundle(lb);
			boolean level = copy.mobs.size() == antes;
			for (Mob m : copy.mobs) if (m instanceof CustomMob && ((CustomMob) m).isMissing()) level = false;
			boolean logged = com.watabou.utils.ErrorLog.count > errosAntes;
			log((single && level && logged ? "OK" : "FALHA") + " save com inimigo de mod desligado carrega"
					+ " inimigo=" + single + " andar=" + level + " (" + copy.mobs.size() + "/" + antes + ") registrado=" + logged);
		} catch (Throwable e) {
			log("FALHA save com inimigo de mod desligado: " + e);
		}
	}

	private static void aldeia() {
		try {
			String base = com.badlogic.gdx.Gdx.files.internal("dungeon/dungeon.json").readString();
			String mod = "{\"start\":\"a\",\"dungeon\":{\"a\":{\"depth\":1,\"entrances\":[\"surface\"]}}}";
			String out = com.qsr.customspd.modding.JsonConfigRetriever.INSTANCE.withTown(
					(kotlinx.serialization.json.JsonObject) kotlinx.serialization.json.Json.Default.parseToJsonElement(base),
					(kotlinx.serialization.json.JsonObject) kotlinx.serialization.json.Json.Default.parseToJsonElement(mod)).toString();
			boolean ok = out.startsWith("{\"start\":\"Town\"") && out.contains("\"exits\":[\"a\"]") && out.contains("\"entrances\":[\"Town\"]");
			log((ok ? "OK" : "FALHA") + " aldeia com mod de mapa");
			//mod com "merge": true (Exotic Dungeon, More Mobs...) traz "start": "1" e herda a aldeia
			String merged = base.replaceFirst("\"start\"\\s*:\\s*\"Town\"", "\"start\":\"1\"");
			String out2 = com.qsr.customspd.modding.JsonConfigRetriever.INSTANCE.withTown(
					(kotlinx.serialization.json.JsonObject) kotlinx.serialization.json.Json.Default.parseToJsonElement(base),
					(kotlinx.serialization.json.JsonObject) kotlinx.serialization.json.Json.Default.parseToJsonElement(merged)).toString();
			boolean ok2 = !merged.equals(base) && out2.startsWith("{\"start\":\"Town\"");
			log((ok2 ? "OK" : "FALHA") + " aldeia com mod que mescla o mapa");
			//mod que mescla trazendo andares do mapa antigo (More Mobs: "4" sai direto no "5") não encurta o caminho
			String more = "{\"merge\":true,\"start\":\"1\",\"dungeon\":{"
					+ "\"4\":{\"depth\":4,\"type\":\"regular\",\"layout\":\"SewerLevel\",\"entrances\":[\"3\"],\"exits\":[\"5\"],\"chasm\":\"5\",\"passage\":\"1\",\"bestiary\":[\"Rat\",\"noob\"],\"rare_mob\":\"Skeleton\"},"
					+ "\"5\":{\"depth\":5,\"type\":\"regular\",\"layout\":\"SewerBossLevel\",\"entrances\":[\"4\"],\"exits\":[\"6\"],\"boss\":true,\"bestiary\":[\"Rat\"]}}}";
			kotlinx.serialization.json.JsonObject baseObj = (kotlinx.serialization.json.JsonObject) kotlinx.serialization.json.Json.Default.parseToJsonElement(base);
			kotlinx.serialization.json.JsonObject mix = com.qsr.customspd.modding.JsonConfigRetriever.INSTANCE.mergeDungeonLayouts(baseObj,
					(kotlinx.serialization.json.JsonObject) kotlinx.serialization.json.Json.Default.parseToJsonElement(more));
			mix = com.qsr.customspd.modding.JsonConfigRetriever.INSTANCE.withTown(baseObj, mix);
			kotlinx.serialization.json.JsonObject levels = (kotlinx.serialization.json.JsonObject) mix.get("dungeon");
			java.util.HashSet<String> seen = new java.util.HashSet<>();
			String at = "Town";
			while (at != null && seen.add(at) && levels.containsKey(at)) {
				kotlinx.serialization.json.JsonElement ex = ((kotlinx.serialization.json.JsonObject) levels.get(at)).get("exits");
				if (ex == null || ((kotlinx.serialization.json.JsonArray) ex).isEmpty()) break;
				at = ((kotlinx.serialization.json.JsonPrimitive) ((kotlinx.serialization.json.JsonArray) ex).get(0)).getContent();
			}
			String four = levels.get("4").toString();
			boolean ok3 = seen.size() == Floors.path().size() && four.contains("noob") && four.contains("\"exits\":[\"4a\"]");
			log((ok3 ? "OK" : "FALHA") + " mod que mescla nao encurta o mapa andares=" + seen.size() + "/" + Floors.path().size());
		} catch (Throwable e) {
			log("FALHA aldeia: " + e);
		}
	}

	/** missões dos povoados: aceitar, contar e entregar a recompensa; e o portal do chefe */
	private static void povoado() {
		try {
			Hero hero = Dungeon.hero;
			Towns.Log log = Towns.log(hero);
			int[] kills = log.kills.clone();
			int taken = log.taken, done = log.done, gold = Dungeon.gold;
			Towns.Quest q = null;
			for (Towns.Folk f : Towns.FOLK) if (f.quest != null && f.quest.kind == Towns.KILL) { q = f.quest; break; }
			log.taken |= 1 << q.id;
			//cada missão de caça: o inimigo pedido existe na região, só ele conta, e a missão fecha no número certo
			boolean hunts = true;
			StringBuilder prey = new StringBuilder();
			for (Towns.Folk f : Towns.FOLK) if (f.quest != null && f.quest.kind == Towns.KILL) {
				Towns.Quest h = f.quest;
				log.taken |= 1 << h.id;
				log.done &= ~(1 << h.id);
				log.kills[h.id] = 0;
				Towns.slain(new com.qsr.customspd.actors.mobs.Rat());
				hunts &= Towns.firstFloor(h) > 0 && log.kills[h.id] == 0;
				for (int i = 0; i < h.amount; i++) {
					hunts &= !Towns.ready(hero, log, h);
					Towns.slain((Mob) com.watabou.utils.Reflection.newInstance(h.item));
				}
				hunts &= Towns.ready(hero, log, h);
				prey.append(h.amount).append(' ').append(h.item.getSimpleName()).append(" do ").append(Towns.firstFloor(h)).append("; ");
			}
			log("caças dos povoados: " + prey);
			boolean ready = Towns.ready(hero, log, q);
			int items = 0;
			for (Item i : hero.belongings.backpack) items += i.quantity();
			Towns.complete(hero, log, q);
			int after = 0;
			for (Item i : hero.belongings.backpack) after += i.quantity();
			boolean ok = hunts && ready && (log.done & (1 << q.id)) != 0 && after > items;
			StringBuilder paid = new StringBuilder();
			for (Towns.Folk f : Towns.FOLK) if (f.quest != null) {
				for (Item i : Towns.reward(f.quest)) paid.append(f.quest.id).append(':').append(i.getClass().getSuperclass().getSimpleName()).append(i.level()).append('x').append(i.quantity()).append(i.cursed ? "!" : "").append(' ');
			}
			String p = paid.toString();
			ok &= p.contains("2:Potion0x1 ") && p.matches(".* 3:\\w+3x1 .*") && !p.contains("0:InventoryScroll") && !p.contains("8:InventoryScroll") && p.contains("10:Ring4x1 ") && !p.contains("!")
					&& Story.reward(Story.CADOC) instanceof com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
			log("premios dos povoados " + p);
			//armas de recompensa: grau e nível certos para cada classe, e desmontar não devolve o nível de presente
			com.qsr.customspd.actors.hero.HeroClass own = hero.heroClass;
			Item inHand = hero.belongings.weapon;
			int giftWas = inHand == null ? 0 : inHand.giftLevel;
			StringBuilder arms = new StringBuilder();
			for (com.qsr.customspd.actors.hero.HeroClass cls : com.qsr.customspd.actors.hero.HeroClass.values()) {
				hero.heroClass = cls;
				for (int grade = 1; grade <= 3; grade++) {
					Item prize = com.qsr.customspd.james.Prize.forHero(hero, grade);
					com.watabou.utils.Bundle saved = new com.watabou.utils.Bundle();
					prize.storeInBundle(saved);
					Item back = (Item) com.watabou.utils.Reflection.newInstance(prize.getClass());
					back.restoreFromBundle(saved);
					boolean fine = Rarity.gradable(prize) && prize.rarity == grade && prize.isIdentified() && !prize.cursed
							&& prize.trueLevel() >= new int[]{0, 3, 6, 10}[grade] && (inHand == null || prize.trueLevel() >= inHand.trueLevel())
							&& com.qsr.customspd.james.SalvageBench.value(prize) <= 4 + new int[]{0, 5, 10, 20}[grade] && com.qsr.customspd.james.SalvageBench.value(back) == com.qsr.customspd.james.SalvageBench.value(prize);
					ok &= fine;
					arms.append(cls).append(' ').append(prize.title()).append(fine ? "; " : " ERRADO; ");
				}
			}
			hero.heroClass = own;
			if (inHand != null) inHand.giftLevel = giftWas;
			log("armas de recompensa " + arms);
			log.taken = taken;
			log.done = done;
			log.kills = kills;
			Dungeon.gold = gold;
			log((ok ? "OK" : "FALHA") + " missao do povoado (aceitar, contar, recompensa)");
		} catch (Throwable e) {
			log("FALHA missao do povoado: " + e);
		}
	}

	/** menu dos andares: trava das regiões e as janelas do mapa abrindo */
	private static void mapa() {
		Ending.State s = Ending.state(Dungeon.hero);
		int saved = s.deepestDepth;
		try {
			boolean fits = Regions.fits();
			boolean floors = true;
			for (int r = 0; r < Regions.COUNT; r++) {
				for (int f : Regions.FIRST[r]) floors &= Regions.floor(f) != null && Floors.common(Regions.floor(f));
				floors &= Dungeon.layout.getDungeon().get(Regions.floor(Regions.BOSS[r])).getBoss();
			}
			s.deepestDepth = 0;
			boolean a = Regions.open(0) && !Regions.open(1) && Regions.miniOpen(0, 0) && !Regions.miniOpen(0, 1);
			s.deepestDepth = 27;
			boolean b = !Regions.open(1) && Regions.miniFrontier(0) == 4;
			s.deepestDepth = 28;
			boolean c = Regions.open(1) && !Regions.open(2) && Regions.frontier() == 1 && Regions.miniFrontier(1) == 0;
			s.deepestDepth = 60;
			boolean d = Regions.frontier() == 2 && Regions.miniFrontier(2) == 1 && Regions.miniOpen(0, 4);
			log((fits && floors && a && b && c && d ? "OK" : "FALHA") + " trava das regioes fits=" + fits + " andares=" + floors + " " + a + b + c + d);
			for (int r = 0; r < Regions.COUNT; r++) {
				WndRegion w = new WndRegion(r);
				GameScene.show(w);
				w.hide();
			}
			WndWorld w = new WndWorld(0);
			GameScene.show(w);
			w.hide();
			log("OK menu dos andares (mapa-mundi e 5 regioes)");
		} catch (Throwable e) {
			log("FALHA menu dos andares: " + e);
		} finally {
			s.deepestDepth = saved;
		}
	}

	/** cada tipo de fragmento só serve no item do mesmo tipo, e sobrevive a gravar e abrir */
	private static boolean fragmentos(Hero hero) {
		for (int k = 0; k < Fragments.KINDS; k++) Fragments.spend(hero, k, Fragments.count(hero, k));
		com.qsr.customspd.items.rings.Ring ring = new com.qsr.customspd.items.rings.RingOfHaste();
		com.qsr.customspd.items.weapon.melee.Sword blade = new com.qsr.customspd.items.weapon.melee.Sword();
		new Fragments(Fragments.WEAPON).quantity(10).collect();
		boolean ok = !Fragments.improve(hero, ring) && ring.trueLevel() == 0;
		new Fragments(Fragments.RING).quantity(15).collect();
		ok &= Fragments.count(hero, Fragments.WEAPON) == 10 && Fragments.count(hero, Fragments.RING) == 15;
		ok &= Fragments.improve(hero, ring) && ring.trueLevel() == 1 && !Fragments.improve(hero, ring);
		ok &= Fragments.improve(hero, blade) && blade.trueLevel() == 1 && Fragments.count(hero, Fragments.WEAPON) == 0;
		com.watabou.utils.Bundle b = new com.watabou.utils.Bundle();
		b.put("f", new Fragments(Fragments.RING).quantity(4));
		Fragments back = (Fragments) b.get("f");
		ok &= back.kind() == Fragments.RING && back.quantity() == 4 && back.isSimilar(new Fragments(Fragments.RING)) && !back.isSimilar(new Fragments());
		ok &= SalvageBench.value(ring) == 9;
		Fragments.spend(hero, Fragments.RING, 5);
		//os 30 que o resto do teste espera
		new Fragments(Fragments.WAND).quantity(30).collect();
		log((ok ? "OK" : "FALHA") + " fragmentos por tipo");
		return ok;
	}

	private static void missoes() {
		try {
			Hero hero = Dungeon.hero;
			Ending.State s = Ending.state(hero);
			new Fragments().quantity(10).collect();
			new com.qsr.customspd.items.food.MysteryMeat().quantity(3).collect();
			s.miniBosses |= Ending.FIRST_BOSS_DEAD;
			boolean ok = true;
			for (int q = 1; q <= 3; q++) {
				ok &= Villager.ready(hero, s, q);
				Villager.complete(hero, s, q);
			}
			log((ok && !Villager.ready(hero, s, 2) ? "OK" : "FALHA") + " missoes");
			new HammerQuest.Hammer().collect();
			HammerQuest.reward(hero, 2);
			log((HammerQuest.done(hero) && hero.belongings.getItem(HammerQuest.Hammer.class) == null
					&& hero.belongings.getItem(com.qsr.customspd.items.wands.WandOfFrost.class) != null ? "OK" : "FALHA") + " missao do martelo");
			//velas do templo: uma vez só, some com as três e dá um Ankh
			int ankhs = hero.belongings.getAllItems(com.qsr.customspd.items.Ankh.class).size();
			com.qsr.customspd.james.Candles.accept(hero);
			new com.qsr.customspd.james.Candles.Candle().quantity(3).collect();
			com.qsr.customspd.james.Candles.complete(hero);
			log((com.qsr.customspd.james.Candles.done(hero) && hero.belongings.getItem(com.qsr.customspd.james.Candles.Candle.class) == null
					&& hero.belongings.getAllItems(com.qsr.customspd.items.Ankh.class).size() == ankhs + 1
					&& hero.belongings.getItem(SharpenRune.class) != null ? "OK" : "FALHA") + " missao das velas e runa do ferreiro");
			//runista: 2 pedras rúnicas quaisquer viram a runa de teleporte
			int runes = hero.belongings.getAllItems(TeleportRune.class).size();
			new com.qsr.customspd.items.stones.StoneOfBlink().collect();
			boolean early = Villager.ready(hero, s, 6);
			new com.qsr.customspd.items.stones.StoneOfShock().collect();
			boolean ready = Villager.ready(hero, s, 6);
			Villager.complete(hero, s, 6);
			log((!early && ready && hero.belongings.getAllItems(TeleportRune.class).size() == runes + 1
					&& !Villager.ready(hero, s, 6) ? "OK" : "FALHA") + " missao do runista");
			//a carga da runa volta no número certo de turnos
			TeleportRune slow = hero.belongings.getItem(TeleportRune.class);
			com.watabou.utils.Bundle empty = new com.watabou.utils.Bundle();
			slow.storeInBundle(empty);
			com.watabou.utils.Bundle was = new com.watabou.utils.Bundle();
			slow.storeInBundle(was);
			empty.put("charges", 0);
			empty.put("partial", 0f);
			slow.restoreFromBundle(empty);
			TeleportRune.Recharge clock = new TeleportRune.Recharge();
			clock.target = hero;
			int turns = 0;
			while (slow.charges() == 0 && turns < 2000) { clock.act(); turns++; }
			slow.restoreFromBundle(was);
			log((Math.abs(turns - TeleportRune.RECHARGE) <= 2 ? "OK" : "FALHA") + " runa: 1 carga a cada " + turns + " turnos");
		} catch (Throwable e) {
			log("FALHA missoes: " + e);
		}
		missoesJuntas();
		mestres();
	}

	/** missões das vilas: todas abertas juntas, em qualquer ordem, e as três de matar e resgatar da vila inicial pagam */
	private static void missoesJuntas() {
		Hero hero = Dungeon.hero;
		Ending.State s = Ending.state(hero);
		Towns.Log log = Towns.log(hero);
		int taken = s.questsTaken, done = s.questsDone, rescued = s.rescued, logTaken = log.taken, logDone = log.done;
		int[] kills = log.kills.clone();
		try {
			boolean ok = true;
			//todas abertas ao mesmo tempo: aceitar todas de uma vez e cumprir na ordem contrária
			int accepted = 0;
			for (int town = 0; town < Towns.KEYS.length; town++) {
				s.questsTaken = s.questsDone = log.taken = log.done = 0;
				int[] all = QuestLine.all(town);
				int quests = 0;
				for (Towns.Folk f : Towns.FOLK) if (f.town == town && f.quest != null) quests++;
				ok &= all.length == (town == 0 ? 12 : quests);
				for (int id : all) {
					ok &= !QuestLine.giver(town, id).isEmpty() && !QuestLine.taken(hero, town, id);
					if (town == 0) s.questsTaken |= 1 << id; else log.taken |= 1 << id;
					accepted++;
				}
				for (int i = all.length - 1; i >= 0; i--) {
					ok &= !QuestLine.done(hero, town, all[i]);
					if (town == 0) s.questsDone |= 1 << all[i]; else log.done |= 1 << all[i];
					//todas já aceitas: ninguém mais para indicar, até a última agradecer por todas
					ok &= QuestLine.next(hero, town, all[i]).isEmpty() == (i > 0);
				}
			}
			log("missões juntas: " + accepted + " aceitas");
			//as novas: contam o inimigo certo, fecham no número e pagam
			s.questsDone = 0;
			s.questsTaken = 1 << QuestLine.FARMER | 1 << QuestLine.HUNTER;
			log.kills = new int[32];
			for (int i = 0; i < QuestLine.RATS; i++) {
				ok &= !Villager.ready(hero, s, QuestLine.FARMER);
				Towns.slain(new com.qsr.customspd.actors.mobs.Rat());
			}
			for (int i = 0; i < QuestLine.GNOLLS; i++) {
				ok &= !Villager.ready(hero, s, QuestLine.HUNTER);
				Towns.slain(new com.qsr.customspd.actors.mobs.Gnoll());
			}
			ok &= Villager.ready(hero, s, QuestLine.FARMER) && Villager.ready(hero, s, QuestLine.HUNTER);
			s.rescued = 0;
			ok &= !Villager.ready(hero, s, QuestLine.FISHER);
			s.rescued = 1;
			ok &= Villager.ready(hero, s, QuestLine.FISHER);
			for (int q : new int[]{QuestLine.FARMER, QuestLine.FISHER, QuestLine.HUNTER}) {
				Villager.complete(hero, s, q);
				ok &= QuestLine.done(hero, 0, q);
			}
			int first = QuestLine.firstFloor(com.qsr.customspd.actors.mobs.Rat.class, 2, 27), second = QuestLine.firstFloor(com.qsr.customspd.actors.mobs.Gnoll.class, 2, 27);
			ok &= first == 2 && second == 13;
			Item gift = com.qsr.customspd.james.Prize.armor(hero, 1);
			ok &= gift.rarity == 1 && gift.trueLevel() >= 1 && com.qsr.customspd.james.SalvageBench.value(gift) <= 9;
			log((ok ? "OK" : "FALHA") + " missões sem ordem (ratos do " + first + ", gnolls do " + second + ", " + gift.title() + ")");
		} catch (Throwable e) {
			log("FALHA missões sem ordem: " + e);
		}
		s.questsTaken = taken;
		s.questsDone = done;
		s.rescued = rescued;
		log.taken = logTaken;
		log.done = logDone;
		log.kills = kills;
	}

	/** Pergaminho dos Três Mestres: 3 partes viram o pergaminho, e os 3 pontos passam do teto de 50 */
	private static void mestres() {
		try {
			Hero hero = Dungeon.hero;
			Masters.State s = Masters.state(hero);
			int lvl = hero.lvl;
			hero.lvl = Hero.MAX_LEVEL;
			int base = hero.talentPointsTotal();
			com.qsr.customspd.actors.buffs.Buff.affect(hero, com.qsr.customspd.items.potions.exotic.PotionOfDivineInspiration.DivineInspirationTracker.class).setBoosted(1);
			int capped = hero.talentPointsTotal();
			s.taken = true;
			for (int i = 0; i < 2; i++) new Masters.Piece(i).doPickUp(hero, hero.pos);
			boolean early = Masters.complete(s);
			new Masters.Piece(2).doPickUp(hero, hero.pos);
			boolean ready = Masters.complete(s) && hero.belongings.getAllItems(Masters.Piece.class).size() == 3;
			Masters.finish(hero);
			Masters.MasterScroll scroll = hero.belongings.getItem(Masters.MasterScroll.class);
			boolean swapped = scroll != null && hero.belongings.getItem(Masters.Piece.class) == null;
			if (scroll != null) scroll.execute(hero, Masters.MasterScroll.AC_READ);
			int after = hero.talentPointsTotal();
			hero.buff(com.qsr.customspd.items.potions.exotic.PotionOfDivineInspiration.DivineInspirationTracker.class).detach();
			s.detach();
			hero.lvl = lvl;
			log((base == 49 && capped == 50 && !early && ready && swapped && after == 53 ? "OK" : "FALHA")
					+ " pergaminho dos tres mestres pontos " + base + " " + capped + " " + after);
		} catch (Throwable e) {
			log("FALHA pergaminho dos tres mestres: " + e);
		}
	}

	/** Grande Cajado, paredes da Desintegração, força do raio e andar do portal */
	private static void varinhas() {
		try {
			Hero hero = Dungeon.hero;
			Ending.State s = Ending.state(hero);
			com.qsr.customspd.items.weapon.melee.MagesStaff staff =
					new com.qsr.customspd.items.weapon.melee.MagesStaff(new com.qsr.customspd.items.wands.WandOfMagicMissile());
			staff.identify();
			staff.collect();
			new Fragments().quantity(20).collect();
			new ArcaneCore().collect();
			s.questsTaken |= 1 << 4;
			boolean ready = Villager.ready(hero, s, 4);
			Villager.complete(hero, s, 4);
			GreatStaff g = hero.belongings.getItem(GreatStaff.class);
			boolean ok = ready && g != null && g.heldWand() != null && g.heldWand().level() == g.level() + 1
					&& Villager.staffOf(hero) == null && g.STRReq() == 16;
			log((ok ? "OK" : "FALHA") + " grande cajado");
			log((Dungeon.deepestNumber() >= Floors.number(Dungeon.levelName) ? "OK" : "FALHA")
					+ " andar maximo " + Dungeon.deepestNumber());
			int gap = 0, worst = 0;
			for (String name : Floors.path()) {
				gap = Dungeon.labFloor(name) ? 0 : gap + 1;
				worst = Math.max(worst, gap);
			}
			log((worst < 5 ? "OK" : "FALHA") + " alquimia a cada 5 andares (maior intervalo " + worst + ")");
			Statistics_forge: {
				String[] before = Dungeon.visited;
				Dungeon.visited = new String[]{ Floors.path().get(Floors.path().size() - 1) };
				new Fragments(Fragments.WAND).quantity(300).collect();
				g.level(10);
				Forja.forge(hero, g);
				boolean fo = g.rarity == 1 && g.trueLevel() == 3;
				Forja.forge(hero, g);
				Forja.forge(hero, g);
				fo &= g.rarity == 3 && g.heldWand() != null && g.heldWand().rarity == 3;
				//arma comum: mesma forja, tabela de armas (+15/+30/+50%), poder e nome de lenda
				new Fragments().quantity(105).collect();
				com.qsr.customspd.items.weapon.melee.Longsword sword = new com.qsr.customspd.items.weapon.melee.Longsword();
				sword.identify();
				sword.collect();
				fo &= Forja.forge(hero, sword) && Forja.forge(hero, sword) && Forja.forge(hero, sword);
				fo &= sword.rarity == 3 && Math.abs(Rarity.mult(sword) - 1.5f) < 0.01f && sword.title().startsWith(com.qsr.customspd.messages.Tr.t("Blade of Kings"));
				fo &= Forja.explain(hero, sword).size() >= 3 && Forja.explain(hero, g).size() >= 3 && Forja.fragments(hero, g) == 30 && fragmentos(hero);
				Dungeon.visited = new String[0];
				int r = g.rarity;
				Forja.forge(hero, g);
				fo &= r == g.rarity && Rarity.mult(g) > 2.5f;
				com.qsr.customspd.items.armor.LeatherArmor leather = new com.qsr.customspd.items.armor.LeatherArmor();
				leather.identify();
				fo &= !Forja.forge(hero, leather) && Forja.blocked(hero, leather).startsWith(com.qsr.customspd.messages.Tr.t("Reach floor "));
				sword.detachAll(hero.belongings.backpack);
				Dungeon.visited = before;
				log((fo ? "OK" : "FALHA") + " forja (grau unico)");
				log((ForjaShow.mergeRules(hero) ? "OK" : "FALHA") + " juntar itens repetidos");
			}
			ok = Breach.walls(10) == 0
					&& com.qsr.customspd.effects.Lightning.powerFor(2) == 0 && com.qsr.customspd.effects.Lightning.powerFor(7) == 2;
			log((ok ? "OK" : "FALHA") + " regras varinhas");
			log((s.deepestName != null ? "OK" : "FALHA") + " portal andar=" + s.deepestName);
		} catch (Throwable e) {
			log("FALHA varinhas: " + e);
		}
	}

	/** água e elementos: cada interação numa casa livre ao lado do herói, e o portal guardando o andar mais fundo */
	private static void elementos() {
		Hero hero = Dungeon.hero;
		com.qsr.customspd.levels.Level l = Dungeon.level;
		//andares e portal
		try {
			boolean ok = Floors.number(Dungeon.layout.getStart()) == 1 && Floors.number("4t") > Floors.number("4")
					&& com.qsr.customspd.messages.Tr.t("Quest").equals(Dungeon.floorLabel("missao1")) && Floors.path().size() > 100;
			Ending.State s = Ending.state(hero);
			String name = Dungeon.levelName, oldName = s.deepestName;
			int depth = Dungeon.depth, oldDeep = s.deepestDepth;
			s.deepestName = null;
			s.deepestDepth = 0;
			for (String f : new String[]{"4", "4t", "4a"}) {
				Dungeon.levelName = f;
				Dungeon.depth = 4;
				Portal.remember();
			}
			ok &= "4t".equals(s.deepestName);
			log((ok ? "OK" : "FALHA") + " portal guarda o andar mais fundo (" + s.deepestName + ")");
			Dungeon.levelName = name;
			Dungeon.depth = depth;
			s.deepestName = oldName;
			s.deepestDepth = oldDeep;
		} catch (Throwable e) {
			log("FALHA portal/andares: " + e);
		}
		//chama azul continua azul depois de salvar
		try {
			com.qsr.customspd.actors.buffs.Burning b = new com.qsr.customspd.actors.buffs.Burning();
			b.blue = true;
			com.watabou.utils.Bundle bundle = new com.watabou.utils.Bundle();
			bundle.put("b", b);
			com.qsr.customspd.actors.buffs.Burning back = (com.qsr.customspd.actors.buffs.Burning) bundle.get("b");
			log((back != null && back.blue ? "OK" : "FALHA") + " chama azul salva");
		} catch (Throwable e) {
			log("FALHA chama azul salva: " + e);
		}
		//casa livre perto do herói (as checagens anteriores ocupam as vizinhas)
		int cell = Place.near(l, hero.pos, 1, 8, c -> l.passable[c] && !l.solid[c] && !l.pit[c]
				&& com.qsr.customspd.actors.Actor.findChar(c) == null && l.map[c] != com.qsr.customspd.levels.Terrain.WATER
				&& l.heaps.get(c) == null);
		if (cell < 0) {
			log("FALHA elementos: sem casa livre perto do heroi");
			return;
		}
		int terrain = l.map[cell];
		String step = "";
		try {
			step = "vapor";
			Elements.steam(cell, 7, false);
			boolean ok = com.qsr.customspd.actors.blobs.Blob.volumeAt(cell, Elements.Steam3.class) > 0;
			l.blobs.get(Elements.Steam3.class).clear(cell);
			step = "gelo e fogo";
			IceSheet.add(cell, 5);
			boolean ice = IceSheet.at(cell) != null;
			com.qsr.customspd.items.wands.WandOfFireblast.thaw(cell, 0);
			ice &= IceSheet.at(cell) == null;
			log((ok ? "OK" : "FALHA") + " vapor denso");
			log((ice ? "OK" : "FALHA") + " fogo derrete o gelo");
			if (Elements.lavaFloor()) {
				log("OK agua: andar de lava, regras de agua desligadas");
			} else {
				step = "agua congela";
				com.qsr.customspd.levels.Level.set(cell, com.qsr.customspd.levels.Terrain.WATER);
				IceSheet.add(cell, 5);
				boolean frozen = IceSheet.frozenWater(cell) && l.map[cell] != com.qsr.customspd.levels.Terrain.WATER;
				IceSheet.melt(cell);
				frozen &= l.map[cell] == com.qsr.customspd.levels.Terrain.WATER;
				log((frozen ? "OK" : "FALHA") + " agua congela e volta");
				step = "raio na agua";
				Elements.shock(cell, 3);
				boolean shock = com.qsr.customspd.actors.blobs.Blob.volumeAt(cell, com.qsr.customspd.actors.blobs.Electricity.class) > 0;
				l.blobs.get(com.qsr.customspd.actors.blobs.Electricity.class).clear(cell);
				log((shock ? "OK" : "FALHA") + " raio eletrifica a agua");
				step = "poca acida";
				Elements.acid(cell, 0);
				boolean acid = com.qsr.customspd.actors.blobs.Blob.volumeAt(cell, Elements.AcidPuddle.class) > 0;
				l.blobs.get(Elements.AcidPuddle.class).clear(cell);
				log((acid ? "OK" : "FALHA") + " poca acida");
				step = "onda";
				Elements.wave(cell, 1, 1);
				log("OK onda move a agua sem travar");
			}
		} catch (Throwable e) {
			log("FALHA elementos (" + step + "): " + e);
		}
		//devolve o chão como estava
		if (IceSheet.at(cell) != null) IceSheet.melt(cell);
		com.qsr.customspd.levels.Level.set(cell, terrain);
		com.qsr.customspd.scenes.GameScene.updateMap(cell);
	}

	/** especial do cajado: custo por nível/cargas e nenhum efeito pode travar */
	private static void especialCajado() {
		try {
			Hero hero = Dungeon.hero;
			com.qsr.customspd.items.weapon.melee.MagesStaff staff = null;
			java.util.ArrayList<Class<?>> kinds = new java.util.ArrayList<>(java.util.Arrays.asList(
					com.qsr.customspd.items.Generator.Category.WAND.classes));
			for (Class<?> k : new Class<?>[]{ Staves.Meteor.class, Staves.Storm.class, Staves.Vampire.class, Staves.Void.class }) {
				if (!kinds.contains(k)) kinds.add(k);
			}
			staff = new com.qsr.customspd.items.weapon.melee.MagesStaff(new com.qsr.customspd.items.wands.WandOfFireblast());
			staff.identify();
			staff.collect();
			com.qsr.customspd.items.wands.Wand w = staff.heldWand();
			w.curCharges = 5;
			staff.level(4);
			boolean ok = StaffSpecial.cost(w) == 0;
			staff.level(5);
			ok &= StaffSpecial.cost(w) == 3;
			staff.level(8);
			ok &= StaffSpecial.cost(w) == 4;
			w.curCharges = 3;
			ok &= StaffSpecial.cost(w) == 3;
			w.curCharges = 2;
			ok &= StaffSpecial.extraCost(w) == 0;
			ok &= StaffSpecial.cost(w) == 0 && StaffSpecial.radius(5) == 2 && StaffSpecial.radius(13) == 6;
			log((ok ? "OK" : "FALHA") + " custo do especial");
			staff.detach(hero.belongings.backpack);
			int done = 0;
			for (Class<?> k : kinds) {
				try {
					com.qsr.customspd.items.wands.Wand wand = (com.qsr.customspd.items.wands.Wand) k.newInstance();
					int center = -1;
					//casa livre perto do herói (raio maior se as vizinhas estiverem ocupadas)
					int lw = Dungeon.level.width();
					for (int r = 1; r <= 4 && center < 0; r++) {
						for (int dy = -r; dy <= r && center < 0; dy++) for (int dx = -r; dx <= r && center < 0; dx++) {
							int c = hero.pos + dx + dy * lw;
							if (c > 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && com.qsr.customspd.actors.Actor.findChar(c) == null) center = c;
						}
					}
					com.qsr.customspd.actors.mobs.Mob rat = new com.qsr.customspd.actors.mobs.Rat();
					rat.pos = center;
					GameScene.add(rat);
					hero.HP = hero.HT;
					StaffSpecial.resolve(wand, center, done % 2 == 0 ? 3 : 4, 9);
					if (rat.isAlive()) rat.destroy();
					done++;
				} catch (Throwable e) {
					log("FALHA especial " + k.getSimpleName() + ": " + e);
				}
			}
			hero.HP = hero.HT;
			com.qsr.customspd.actors.buffs.Buff.detach(hero, com.qsr.customspd.actors.buffs.Burning.class);
			log((done == kinds.size() ? "OK" : "FALHA") + " especial do cajado " + done + "/" + kinds.size());
		} catch (Throwable e) {
			log("FALHA especial do cajado: " + e);
		}
	}

	/** efeitos novos não podem travar o jogo */
	private static void efeitos() {
		try {
			Hero hero = Dungeon.hero;
			int made = 0;
			for (Class<?> c : com.qsr.customspd.items.Generator.Category.WAND.classes) {
				com.qsr.customspd.items.wands.Wand w = (com.qsr.customspd.items.wands.Wand) com.watabou.utils.Reflection.newInstance(c);
				if (w.emitter() != null) made++;
			}
			Item bow = new Staves.Void();
			bow.rarity = 3;
			com.qsr.customspd.items.weapon.melee.MagesStaff staffFx =
					new com.qsr.customspd.items.weapon.melee.MagesStaff(new com.qsr.customspd.items.wands.WandOfFireblast());
			staffFx.rarity = 2;
			boolean ok = made == com.qsr.customspd.items.Generator.Category.WAND.classes.length && bow.emitter() != null
					&& staffFx.emitter() instanceof ItemFx.Combo;
			Fx.levelUp(hero);
			for (String st : new String[]{"NONE", "PARA", "BURN", "FROST", "BLEED", "ROOT", "POISON", "LEECH", "HASTE", "INVIS"}) {
				Fx.nova(hero.pos, 2, st);
				Fx.focus(hero, st);
				for (String k : new String[]{"NOVA", "STRIKE", "VOLLEY", "LINE"}) Fx.powerHit(hero, hero, k, st);
			}
			Fx.summon(hero);
			Fx.rally(hero);
			Fx.bossEntrance(hero);
			Fx.bossAura(hero);
			new Ambient().update();
			log((ok ? "OK" : "FALHA") + " efeitos varinhas=" + made);
			String ice = com.qsr.customspd.items.wands.WandOfFrost.selfTest(hero);
			if (ice == null) log("FALHA varinha de gelo: NAO RODOU, nenhum lugar livre em " + Dungeon.levelName);
			else log((ice.isEmpty() ? "OK" : "FALHA") + " varinha de gelo congela" + ice);
			log((gas(hero) ? "OK" : "FALHA") + " gas explode");
			log((voidGas(hero) ? "OK" : "FALHA") + " vazio suga os venenos");
		} catch (Throwable e) {
			log("FALHA efeitos: " + e);
		}
	}

	/** o mesmo tiro com e sem gás: com a nuvem cheia (25 casas) o dano médio sobe perto de 30% */
	private static boolean voidPower(Hero hero, int cell) {
		com.qsr.customspd.actors.mobs.Rat rat = new com.qsr.customspd.actors.mobs.Rat();
		rat.pos = cell;
		com.qsr.customspd.scenes.GameScene.add(rat);
		java.util.ArrayList<Integer> floor = new java.util.ArrayList<>();
		for (int c = 0; c < Dungeon.level.length() && floor.size() < 25; c++) if (Dungeon.level.heroFOV[c] && !Dungeon.level.solid[c]) floor.add(c);
		Staves.Void wand = new Staves.Void();
		wand.level(10);
		float[] sum = new float[2];
		for (int i = 0; i < 400; i++) {
			rat.HP = rat.HT = 100000;
			if (i % 2 == 1) for (int c : floor) com.qsr.customspd.actors.blobs.Blob.seed(c, 5, com.qsr.customspd.actors.blobs.ToxicGas.class);
			wand.onZap(new com.qsr.customspd.mechanics.Ballistica(hero.pos, cell, com.qsr.customspd.mechanics.Ballistica.STOP_TARGET));
			sum[i % 2] += 100000 - rat.HP;
		}
		rat.destroy();
		rat.sprite.killAndErase();
		com.qsr.customspd.actors.blobs.Blob hole = Dungeon.level.blobs.get(com.qsr.customspd.james.VoidHole.class);
		if (hole != null) hole.fullyClear();
		float want = com.qsr.customspd.james.VoidHole.gasPower(floor.size()), got = sum[1] / sum[0];
		log("vazio: dano medio sem gas=" + sum[0] / 200 + " com gas=" + sum[1] / 200 + " casas=" + floor.size() + " vezes=" + got + " esperado=" + want);
		return want > 1f && Math.abs(got - want) < 0.12f;
	}

	/** varinha do vazio (a de verdade, pelo onZap): some todo gás venenoso à vista, e a fumaça comum fica */
	@SuppressWarnings("unchecked")
	private static boolean voidGas(Hero hero) {
		Class<?>[] gases = {com.qsr.customspd.actors.blobs.ToxicGas.class, com.qsr.customspd.actors.blobs.CorrosiveGas.class,
				com.qsr.customspd.actors.blobs.ParalyticGas.class, com.qsr.customspd.actors.blobs.ConfusionGas.class,
				com.qsr.customspd.actors.blobs.StenchGas.class};
		int far = hero.pos;
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (Dungeon.level.heroFOV[c] && Dungeon.level.passable[c]
					&& Dungeon.level.distance(hero.pos, c) > Dungeon.level.distance(hero.pos, far)) far = c;
		}
		int near = hero.pos;
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			if (Dungeon.level.passable[hero.pos + n] && com.qsr.customspd.actors.Actor.findChar(hero.pos + n) == null) near = hero.pos + n;
		}
		Class<com.qsr.customspd.actors.blobs.SmokeScreen> smoke = com.qsr.customspd.actors.blobs.SmokeScreen.class;
		for (Class<?> g : gases) com.qsr.customspd.scenes.GameScene.add(com.qsr.customspd.actors.blobs.Blob.seed(far, 20, (Class<? extends com.qsr.customspd.actors.blobs.Blob>) g));
		com.qsr.customspd.scenes.GameScene.add(com.qsr.customspd.actors.blobs.Blob.seed(far, 20, smoke));
		new Staves.Void().onZap(new com.qsr.customspd.mechanics.Ballistica(hero.pos, near, com.qsr.customspd.mechanics.Ballistica.STOP_TARGET));
		String left = "";
		for (Class<?> g : gases) {
			if (com.qsr.customspd.actors.blobs.Blob.volumeAt(far, (Class<? extends com.qsr.customspd.actors.blobs.Blob>) g) > 0) left += " " + g.getSimpleName();
		}
		boolean kept = com.qsr.customspd.actors.blobs.Blob.volumeAt(far, smoke) > 0;
		Dungeon.level.blobs.get(smoke).clear(far);
		com.qsr.customspd.actors.blobs.Blob hole = Dungeon.level.blobs.get(com.qsr.customspd.james.VoidHole.class);
		if (hole != null) hole.fullyClear();
		if (!voidPower(hero, near)) return false;
		if (!left.isEmpty() || !kept) log("vazio: distancia=" + Dungeon.level.distance(hero.pos, far) + " sobrou=" + left + " fumaca ficou=" + kept);
		return left.isEmpty() && kept;
	}

	/** fogo no gás: a nuvem some e quem está nela leva dano */
	private static boolean gas(Hero hero) {
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			int cell = hero.pos + n;
			if (!Dungeon.level.passable[cell] || com.qsr.customspd.actors.Actor.findChar(cell) != null
					|| com.qsr.customspd.actors.blobs.Blob.volumeAt(cell, com.qsr.customspd.actors.blobs.ToxicGas.class) > 0) continue;
			com.qsr.customspd.actors.mobs.Rat rat = new com.qsr.customspd.actors.mobs.Rat();
			rat.pos = cell;
			rat.HP = rat.HT = 500;
			com.qsr.customspd.scenes.GameScene.add(rat);
			int start = rat.HP; //a vida cresce com o andar (Scaling)
			com.qsr.customspd.scenes.GameScene.add(com.qsr.customspd.actors.blobs.Blob.seed(cell, 20, com.qsr.customspd.actors.blobs.ToxicGas.class));
			com.qsr.customspd.scenes.GameScene.add(com.qsr.customspd.actors.blobs.Blob.seed(cell, 2, com.qsr.customspd.actors.blobs.Fire.class));
			GasBlast.check();
			boolean ok = com.qsr.customspd.actors.blobs.Blob.volumeAt(cell, com.qsr.customspd.actors.blobs.ToxicGas.class) == 0 && rat.HP < start;
			com.qsr.customspd.actors.blobs.Blob fire = Dungeon.level.blobs.get(com.qsr.customspd.actors.blobs.Fire.class);
			if (!ok) log("gas: sobrou=" + com.qsr.customspd.actors.blobs.Blob.volumeAt(cell, com.qsr.customspd.actors.blobs.ToxicGas.class)
					+ " fogo=" + fire.cur[cell] + " hp=" + rat.HP);
			fire.clear(cell);
			rat.destroy();
			rat.sprite.killAndErase();
			return ok;
		}
		log("gas: sem casa livre ao lado do heroi pos=" + hero.pos);
		return false;
	}

	private static void seis() {
		Hero hero = Dungeon.hero;
		com.qsr.customspd.actors.hero.HeroClass cls = hero.heroClass;
		com.qsr.customspd.actors.hero.HeroSubClass old = hero.subClass;
		try {
			for (int r = 0; r < 5; r++) {
				Mob m = NewMobs.of(r);
				m.pos = Dungeon.level.randomRespawnCell(m);
				com.qsr.customspd.scenes.GameScene.add(m);
				m.damage(100000, hero);
				log("OK inimigo " + m.name());
			}
			for (com.qsr.customspd.actors.hero.HeroClass c : com.qsr.customspd.actors.hero.HeroClass.values()) {
				if (!c.isNew() || c == com.qsr.customspd.actors.hero.HeroClass.CLERIC) continue;
				int n = 0;
				for (com.qsr.customspd.actors.hero.HeroSubClass sc : c.subClasses()) {
					java.util.ArrayList<java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer>> t = new java.util.ArrayList<>();
					com.qsr.customspd.actors.hero.Talent.initClassTalents(c, t);
					com.qsr.customspd.actors.hero.Talent.initSubclassTalents(sc, t);
					for (com.qsr.customspd.actors.hero.Talent x : t.get(2).keySet()) { if (x.title().contains("!") || x.desc().contains("!!!")) throw new Exception("texto " + x); n++; }
					sc.title(); sc.desc(); sc.shortDesc();
				}
				for (com.qsr.customspd.actors.hero.abilities.ArmorAbility a : c.armorAbilities()) {
					for (com.qsr.customspd.actors.hero.Talent x : a.talents()) { x.title(); x.desc(); x.icon(); }
					hero.heroClass = c;
					hero.HP = hero.HT;
					com.qsr.customspd.items.armor.ClassArmor armor = com.qsr.customspd.items.armor.ClassArmor.upgrade(hero, new com.qsr.customspd.items.armor.ClothArmor());
					armor.charge = 100;
					hero.armorAbility = a;
					Mob m = NewMobs.of(1);
					for (int step : com.watabou.utils.PathFinder.NEIGHBOURS8) {
						int cell = hero.pos + step;
						if (Dungeon.level.passable[cell] && com.qsr.customspd.actors.Actor.findChar(cell) == null) { m.pos = cell; break; }
					}
					com.qsr.customspd.scenes.GameScene.add(m);
					Dungeon.observe();
					java.lang.reflect.Method run = Powers.Power.class.getDeclaredMethod("activate", com.qsr.customspd.items.armor.ClassArmor.class, Hero.class, Integer.class);
					run.setAccessible(true);
					run.invoke(a, armor, hero, a.targetingPrompt() == null ? hero.pos : m.pos);
					if (m.isAlive()) m.damage(100000, hero);
					log((armor.charge < 100 ? "OK" : "FALHA") + " poder " + c + " " + a.name());
				}
				log((n >= 6 ? "OK" : "FALHA") + " subclasses " + c + " talentos=" + n);
			}
		} catch (Throwable e) {
			log("FALHA seis: " + e + (e.getCause() != null ? " " + e.getCause() : ""));
		} finally {
			hero.heroClass = cls;
			hero.subClass = old;
			hero.armorAbility = null;
			hero.HP = hero.HT;
		}
	}

	/** foto só da janela (com uma margem), para a prévia ficar legível */
	static void shotWindow(String name, Window w) {
		if (w == null || w.camera == null) {
			shot(name);
			return;
		}
		float k = Gdx.graphics.getBackBufferWidth() / (float) Game.width;
		int m = 8;
		int x = Math.max(0, (int) (w.camera.x * k) - m);
		int y = Math.max(0, (int) (w.camera.y * k) - m);
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		int cw = Math.min(bw - x, (int) (w.camera.screenWidth() * k) + 2 * m);
		int ch = Math.min(bh - y, (int) (w.camera.screenHeight() * k) + 2 * m);
		Pixmap pixmap = Pixmap.createFromFrameBuffer(x, bh - y - ch, cw, ch);
		PixmapIO.writePNG(Gdx.files.absolute(DIR + "/" + name + ".png"), pixmap, -1, true);
		pixmap.dispose();
	}

	static void shot(String name) {
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(DIR + "/" + name + ".png"), pixmap, -1, true);
		pixmap.dispose();
	}

	static void finish() {
		//erros que o jogo registrou em erros.txt durante o teste (antes eram engolidos sem rastro)
		log("AVISO erros registrados no teste: " + com.watabou.utils.ErrorLog.count);
		for (String e : com.watabou.utils.ErrorLog.recent) log("  erro: " + e);
		log("FIM");
		System.exit(0);
	}
}
