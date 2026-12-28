package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Ending;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.Forja;
import com.qsr.customspd.james.Fragments;
import com.qsr.customspd.james.Merchant;
import com.qsr.customspd.james.Rarity;
import com.qsr.customspd.james.SalvageBench;
import com.qsr.customspd.james.TeleportRune;
import com.qsr.customspd.james.Towns;
import com.qsr.customspd.james.Villager;
import com.qsr.customspd.james.WndShop;
import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Hunger;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Ankh;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.EquipableItem;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.food.Food;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.items.potions.PotionOfExperience;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.potions.PotionOfStrength;
import com.qsr.customspd.items.rings.Ring;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;

/**
 * Jogador de testes que joga DE VERDADE (teste automático com JAMES_VITRINE=jogador e JAMES_CLASSE=<classe>):
 * anda pelo mapa, explora as salas, abre portas e baús, pega o que está no chão, compra nas lojas quando
 * tem ouro, luta com o que aparece (arma, varinhas, armas de arremesso), come, bebe poções, lê melhorias,
 * troca de arma, armadura e anéis quando acha coisa melhor e desce as escadas, andar por andar.
 * Morrer não acaba o teste: um Ankh abençoado na mochila ressuscita, a morte fica registrada e ele segue.
 *
 * Grava jogador_<classe>.csv (um andar por linha) e linhas JOGADOR/EVENTO no relatório.
 *
 * Regra: ele só lê e mexe na partida com a linha dos turnos parada (Actor.holdTurns), e só age na vez do herói.
 * O fim sai na linha "JOGADOR resultado=<código>", lida por tools/jogador_situacao.py.
 */
public class Explorador {

	public static final boolean ON = System.getenv("JAMES_VITRINE") != null && System.getenv("JAMES_VITRINE").startsWith("jogador");

	/** classe escolhida pelo teste (JAMES_CLASSE), Lutador se vazio */
	public static HeroClass heroClass() {
		String c = System.getenv("JAMES_CLASSE");
		String v = System.getenv("JAMES_VITRINE");
		if ((c == null || c.isEmpty()) && v != null && v.contains(":")) c = v.substring(v.indexOf(':') + 1);
		if (c != null) {
			for (HeroClass h : HeroClass.values()) if (h.name().equalsIgnoreCase(c.trim())) return h;
		}
		return HeroClass.FIGHTER;
	}

	/** só um pedaço do jogo (JAMES_TRECHO=53-78): começa no primeiro andar com um herói já crescido e para depois do último */
	private static final int[] SECTION = section();
	private static boolean placed = false;

	private static int[] section() {
		String t = System.getenv("JAMES_TRECHO");
		if (!ON || t == null || !t.matches("\\d+-\\d+")) return null;
		return new int[]{Integer.parseInt(t.substring(0, t.indexOf('-'))), Integer.parseInt(t.substring(t.indexOf('-') + 1))};
	}

	/** herói do trecho: nível do andar, arma da classe e armadura de couro com as melhorias que o robô costuma ter; mapas iguais para a mesma JAMES_SEMENTE */
	private static void outfit(Hero hero) {
		int level = Math.round(com.qsr.customspd.james.Scaling.level(SECTION[0])), plus = Math.round(SECTION[0] * 0.14f);
		String seed = System.getenv("JAMES_SEMENTE");
		Dungeon.seed = 1000L * (seed == null || seed.isEmpty() ? 1 : Long.parseLong(seed)) + hero.heroClass.ordinal();
		while (hero.lvl < Math.min(level, Hero.MAX_LEVEL)) hero.earnExp(hero.maxExp() - hero.exp, com.qsr.customspd.items.potions.PotionOfExperience.class);
		hero.STR = 10 + SECTION[0] / 9;
		// quem luta de longe põe as melhorias no arco ou na besta; a Druida divide entre a foice e o estilingue
		SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
		com.qsr.customspd.james.Slingshot sling = hero.belongings.getItem(com.qsr.customspd.james.Slingshot.class);
		if (bow != null) bow.identify().upgrade(plus);
		else if (sling != null) sling.identify().upgrade(plus / 2);
		if (BotAlquimista.is(hero)) com.qsr.customspd.james.Alchemist.alembic(hero).upgrade(plus);
		if (hero.belongings.weapon instanceof Item && bow == null && !BotAlquimista.is(hero)) ((Item) hero.belongings.weapon).identify().upgrade(sling == null ? plus : plus - plus / 2);
		Armor armor = new com.qsr.customspd.items.armor.LeatherArmor();
		armor.identify();
		armor.upgrade(plus);
		hero.belongings.armor = armor;
		armor.activate(hero);
		new com.qsr.customspd.items.potions.PotionOfHealing().identify().quantity(3).collect();
		new com.qsr.customspd.items.food.Food().quantity(3).collect();
		growUp(hero);
		hero.HP = hero.HT;
	}

	/** começos de região em que o herói é guardado, com tudo o que juntou no caminho */
	private static final int[] KEEP = {28, 53, 79, 106};
	/** JAMES_HEROI=arquivo: o trecho começa com esse herói de verdade, e não com o montado em outfit */
	private static final String HERO_FILE = System.getenv("JAMES_HEROI");

	/** guarda a partida ao chegar no andar, sem os andares já visitados: quem carregar gera o andar de novo, com a semente que quiser */
	private static void keepHero(int number) {
		if (HERO_FILE != null && SECTION != null && number == SECTION[0]) return; //é o próprio herói guardado
		String[] visited = Dungeon.visited;
		int pos = Dungeon.hero.pos;
		try {
			Dungeon.visited = new String[0];
			Dungeon.hero.pos = -1; //na chegada do andar
			Dungeon.saveGame(KEEP_SLOT);
			String seed = System.getenv("JAMES_SEMENTE");
			java.io.File to = new java.io.File(dir, "heroi_" + number + "_" + Dungeon.hero.heroClass + "_" + (seed == null || seed.isEmpty() ? "1" : seed) + ".dat");
			java.nio.file.Files.copy(com.watabou.utils.FileUtils.getFileHandle(com.qsr.customspd.GamesInProgress.gameFile(KEEP_SLOT)).file().toPath(), to.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
			event("guardou o herói do andar " + number);
		} catch (Exception e) {
			event("não guardou o herói do andar " + number + ": " + e);
		} finally {
			Dungeon.visited = visited;
			Dungeon.hero.pos = pos;
		}
	}

	private static final int KEEP_SLOT = 99;

	/** troca a partida pela do herói guardado, com os mapas da JAMES_SEMENTE */
	private static void loadHero() throws Exception {
		if (new java.io.File(HERO_FILE).isDirectory()) { loadGame(); return; }
		String slot = com.qsr.customspd.GamesInProgress.gameFile(com.qsr.customspd.GamesInProgress.curSlot);
		com.badlogic.gdx.files.FileHandle to = com.watabou.utils.FileUtils.getFileHandle(slot);
		to.writeBytes(java.nio.file.Files.readAllBytes(new java.io.File(HERO_FILE).toPath()), false);
		com.watabou.utils.Bundle b = com.watabou.utils.FileUtils.bundleFromFile(slot);
		String seed = System.getenv("JAMES_SEMENTE");
		b.put("seed", 1000L * (seed == null || seed.isEmpty() ? 1 : Long.parseLong(seed)) + Dungeon.hero.heroClass.ordinal());
		com.watabou.utils.FileUtils.bundleToFile(slot, b);
		event("começa com o herói guardado " + new java.io.File(HERO_FILE).getName());
		InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
		Game.switchScene(InterlevelScene.class);
	}

	/** JAMES_HEROI=pasta: continua uma partida inteira (de outra versão, por exemplo) e confere se todos os andares visitados abrem */
	private static void loadGame() throws Exception {
		int slot = com.qsr.customspd.GamesInProgress.curSlot;
		com.badlogic.gdx.files.FileHandle to = com.watabou.utils.FileUtils.getFileHandle(com.qsr.customspd.GamesInProgress.gameFolder(slot));
		to.deleteDirectory();
		to.mkdirs();
		for (com.badlogic.gdx.files.FileHandle f : new com.badlogic.gdx.files.FileHandle(HERO_FILE).list()) f.copyTo(to.child(f.name()));
		Dungeon.loadGame(slot);
		StringBuilder bag = new StringBuilder();
		for (com.qsr.customspd.items.Item i : Dungeon.hero.belongings) bag.append(i.title()).append(" x").append(i.quantity()).append(", ");
		event("bolsa da partida: " + bag);
		int fine = 0;
		for (String level : Dungeon.visited) {
			String file = com.qsr.customspd.GamesInProgress.levelFile(slot, level);
			if (!com.watabou.utils.FileUtils.fileExists(file)) continue;
			Dungeon.levelName = level;
			try {
				if (Dungeon.loadLevel(slot) != null) fine++;
			} catch (Exception e) {
				event("ERRO: não abriu o andar " + level + ": " + e);
			}
		}
		event("continua uma partida guardada; andares que abriram: " + fine);
		InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
		Game.switchScene(InterlevelScene.class);
	}

	private static boolean started = false;
	private static long startMs, limitMs;
	private static String dir;
	private static StringBuilder csv;

	// ---------- registro do andar atual ----------
	private static String floor = null;
	private static int floorNumber, kills0, xp0, deathsFloor, items, stuckEvents;
	private static float turns0;
	private static long dealt, taken, floorStartMs;
	private static int lastHeroHP;
	private static final HashMap<Integer, Integer> mobHP = new HashMap<>();
	private static int deaths, firstDeath;
	private static final StringBuilder floorEvents = new StringBuilder();

	// ---------- para não travar ----------
	private static int decisions, samePos, lastPos = -1, floorDecisions;
	private static final HashMap<Integer, Integer> tried = new HashMap<>();
	private static final HashSet<Integer> ignore = new HashSet<>();

	private static Jogador judge;
	private static Hero judgeOf;
	private static long pulseMs, outsideMs;
	private static int outsideLogs, exitBlocked;
	/** o que ele tentava fazer quando a ação não gastou tempo (3 vezes seguidas) */
	private static final HashMap<String, Integer> noTimeBy = new HashMap<>();
	private static int pulseFrames, pulseDecisions;

	public static boolean started() {
		return started;
	}

	/** chamado quando o herói chega ao primeiro andar */
	public static void start(String d) {
		started = true;
		dir = d;
		startMs = System.currentTimeMillis();
		int minutes = 40;
		try { minutes = Integer.parseInt(System.getenv("JAMES_TEMPO").trim()); } catch (Throwable ignored) {}
		limitMs = minutes * 60_000L;
		for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
		Game.fixedStep = 0.5f; //animações rápidas
		Game.skipDraw = System.getenv("JAMES_DESENHAR") == null; //pintar a tela era 95% do tempo da partida, e ninguém olha
		csv = new StringBuilder("classe,andar,nome,profundidade,nivel,vida_max,forca,turnos,inimigos_mortos,dano_dado,dano_tomado,mortes,sem_comida,itens,ouro,xp,segundos,build,eventos\n");
		watchScreen();
		judge = new Jogador(Dungeon.hero, Dungeon.hero.heroClass);
		judgeOf = Dungeon.hero;
		bagCount = bagSize(Dungeon.hero);
		lastHeroHP = Dungeon.hero.HP;
		TeleportRune r = Dungeon.hero.belongings.getItem(TeleportRune.class);
		AutoTest.log("JOGADOR inicio " + Dungeon.hero.heroClass + " limite " + minutes + " min, runa: " + (r == null ? "não tem" : r.charges() + " cargas"));
	}

	// ---------- como a partida terminou (códigos lidos por tools/jogador_situacao.py) ----------
	private static final String DONE = "concluida", DIED = "heroi_morreu", HUNG = "travado", MEMORY = "memoria", ROBOT = "erro_robo";
	/** erros do próprio robô: com tantos assim a partida não vale mais (já houve noite com 925 mil) */
	private static final int MAX_ERRORS = 30;
	/** sem nenhum quadro desenhado, ou com o relógio do jogo parado no meio de um turno, por este tempo: travou */
	private static final long HUNG_MS = 90_000;

	private static int robotErrors, hangs;
	private static String firstHang;
	private static volatile long lastFrameMs;

	public static void frame(String d) {
		lastFrameMs = System.currentTimeMillis();
		try {
			// a linha dos turnos fica parada entre duas ações enquanto o robô lê e mexe na partida
			step(Actor.holdTurns(20));
		} catch (OutOfMemoryError e) {
			halt(MEMORY, "memória cheia na vez do robô");
		} catch (Throwable e) {
			StackTraceElement top = null;
			for (StackTraceElement el : e.getStackTrace()) if (el.getClassName().startsWith("com.qsr")) { top = el; break; }
			event("erro do jogador: " + e + " em " + top);
			// o caminho inteiro, numa linha só: a primeira função sozinha não diz quem errou
			StringBuilder path = new StringBuilder("CAMINHO DO ERRO");
			for (StackTraceElement el : e.getStackTrace()) if (el.getClassName().startsWith("com.")) path.append(" < ").append(el.getClassName().replaceAll(".*\\.", "")).append('.').append(el.getMethodName()).append(':').append(el.getLineNumber());
			AutoTest.log(path.toString());
			if (++robotErrors >= MAX_ERRORS) finish("o robô errou " + robotErrors + " vezes, a última: " + e + " em " + top, ROBOT);
		} finally {
			Actor.releaseTurns();
		}
	}

	/** o jogo parou sem ser a vez do herói: a partida pode até seguir, mas o resultado dela já é "travado" */
	private static void hang(String what) {
		hangs++;
		if (firstHang == null) firstHang = "andar " + floorNumber + " (" + floor + "): " + what;
		event(what);
	}

	/** o que ainda está no ar ou em movimento na cena (tiro que não chegou, animação que não acabou) */
	private static String flying() {
		StringBuilder b = new StringBuilder();
		if (Dungeon.hero.sprite == null || Dungeon.hero.sprite.parent == null) return "sem cena";
		for (Gizmo g : Dungeon.hero.sprite.parent.snapshot()) {
			if (g != null && g.exists && (g instanceof com.qsr.customspd.sprites.MissileSprite || g instanceof com.watabou.noosa.tweeners.Tweener))
				b.append(g.getClass().getSimpleName()).append(g.active ? " " : "(inativo) ");
		}
		return b.toString();
	}

	/** onde cada linha de execução do jogo está parada */
	private static String threads() {
		StringBuilder b = new StringBuilder();
		// de quem é o turno que não termina
		try {
			java.lang.reflect.Field f = Actor.class.getDeclaredField("current");
			f.setAccessible(true);
			Object c = f.get(null);
			b.append(" turno de ").append(c == null ? "ninguém" : c.getClass().getName().replace("com.qsr.customspd.", ""));
		} catch (Exception e) {
			b.append(" turno de ? ").append(e);
		}
		for (java.util.Map.Entry<Thread, StackTraceElement[]> t : Thread.getAllStackTraces().entrySet()) {
			int n = 0;
			for (StackTraceElement el : t.getValue()) {
				if (!el.getClassName().startsWith("com.qsr") && !el.getClassName().startsWith("com.watabou")) continue;
				if (n++ == 0) b.append(" [").append(t.getKey().getName()).append("]");
				if (n <= 4) b.append(' ').append(el.getClassName().replace("com.qsr.customspd.", "")).append('.').append(el.getMethodName()).append(':').append(el.getLineNumber());
			}
		}
		return b.toString();
	}

	/** encerra na hora, sem passar pelo jogo (que não responde mais) */
	private static void halt(String result, String why) {
		System.out.println("AUTOTESTE JOGADOR resultado=" + result + " (" + why + ")");
		System.out.flush();
		Runtime.getRuntime().halt(4);
	}

	/** a tela também pode travar, e aí frame() nunca mais é chamado: outra linha de execução vigia */
	private static void watchScreen() {
		lastFrameMs = System.currentTimeMillis();
		Thread t = new Thread("Vigia do robô") {
			@Override
			public void run() {
				while (true) {
					try { Thread.sleep(5000); } catch (InterruptedException e) { return; }
					if (System.currentTimeMillis() - lastFrameMs > HUNG_MS) {
						halt(HUNG, "a tela parou de desenhar no andar " + floorNumber + " (" + floor + "):" + threads());
					}
				}
			}
		};
		t.setDaemon(true);
		t.start();
	}

	private static void event(String what) {
		AutoTest.log("EVENTO andar " + floorNumber + " (" + floor + "): " + what);
		if (floorEvents.length() < 600) floorEvents.append(what.replace(',', ' ').replace('\n', ' ')).append(" / ");
	}

	/** @param quiet a linha dos turnos está parada; se não estiver, nada da partida pode ser lido nem mudado */
	private static void step(boolean quiet) {
		Hero hero = Dungeon.hero;
		if (System.currentTimeMillis() - startMs > limitMs) {
			finish("tempo acabou", DONE);
			return;
		}
		// pegou o Amuleto: a partida chegou ao fim de verdade
		if (Game.scene() instanceof com.qsr.customspd.scenes.AmuletScene) {
			finish("chegou ao fim do jogo", DONE);
			return;
		}
		// o caldeirão abriu a tela de alquimia: ele faz a alquimia sozinho, então volta para o andar
		if (Game.scene() instanceof com.qsr.customspd.scenes.AlchemyScene) {
			Game.switchScene(GameScene.class);
			return;
		}
		if (!(Game.scene() instanceof GameScene) || hero == null || Dungeon.level == null) {
			watchMs = System.currentTimeMillis();
			// fora do jogo por muito tempo (tela de carregar andar presa?): conta onde cada linha de execução está
			if (outsideMs == 0) outsideMs = System.currentTimeMillis();
			else if (System.currentTimeMillis() - outsideMs > 30_000 && outsideLogs < 3) {
				outsideLogs++;
				outsideMs = System.currentTimeMillis();
				String where = "PRESO FORA DO JOGO em " + (Game.scene() == null ? "nada" : Game.scene().getClass().getSimpleName()) + ":" + threads();
				AutoTest.log("EVENTO " + where);
				if (outsideLogs == 3) {
					hang(where);
					finish("não voltou para o andar", HUNG);
				}
			}
			return;
		}
		outsideMs = 0;
		outsideLogs = 0;

		// o relógio do jogo andou? (o começo de uma parada, para medir em tempo de verdade)
		if (clock() != watchTime) {
			watchTime = clock();
			watchFrames = 0;
			watchMs = System.currentTimeMillis();
		}
		if (!quiet) {
			if (System.currentTimeMillis() - watchMs > HUNG_MS) {
				hang("O TURNO NUNCA TERMINA:" + threads());
				halt(HUNG, firstHang);
			}
			return;
		}
		boolean myTurn = hero.ready && hero.curAction == null && Actor.isActing(hero);

		// janelas abertas (história, níveis, lojas...): fecha
		for (Gizmo g : Game.scene().snapshot()) {
			// comprar e aceitar missão mexem na partida: a janela espera aberta até a vez do herói
			if (!myTurn && (g instanceof WndShop || (runistaAsk && g instanceof com.qsr.customspd.windows.WndOptions))) continue;
			if (g instanceof WndShop && shopping == null) {
				shopping = ((WndShop) g).shop;
				try { shop(hero, shopping); } catch (Throwable e) { event("loja falhou: " + e); }
				if (shopMob != null) shopsDone.add(shopMob.id());
			}
			// só o diálogo do próprio aldeão (classe Villager), não outra janela de escolha
			if (g instanceof com.qsr.customspd.windows.WndOptions && runistaAsk && g.getClass().getEnclosingClass() == Villager.class) {
				runistaAsk = false;
				acceptRunista((com.qsr.customspd.windows.WndOptions) g);
			}
			if (g instanceof Window) ((Window) g).hide();
		}
		shopping = null;

		if (SECTION != null && !placed) {
			if (!myTurn) return;
			placed = true;
			if (HERO_FILE != null) {
				try { loadHero(); } catch (Exception e) { finish("não carregou o herói guardado: " + e, ROBOT); }
				return;
			}
			outfit(hero);
			travel(Floors.path().get(SECTION[0] - 1), "começa no andar " + SECTION[0] + " no nível " + hero.lvl);
			return;
		}

		// o herói guardado é outro objeto: quem julga as armas precisa olhar para ele
		if (judgeOf != hero) {
			judgeOf = hero;
			judge = new Jogador(hero, hero.heroClass);
			bagCount = bagSize(hero);
			lastHeroHP = hero.HP;
			ankhsBefore = hero.belongings.getAllItems(Ankh.class).size();
			lastLvl = 0;
		}

		// novo andar
		if (!Dungeon.levelName.equals(floor)) arrive();
		if (SECTION != null && floorNumber > SECTION[1]) {
			finish("fim do trecho", DONE);
			return;
		}
		if (!hero.isAlive()) {
			event("MORTE DE VERDADE (o Ankh não segurou)");
			finish("morreu de verdade", DIED);
			return;
		}
		// morte: o Ankh abençoado ressuscitou (sempre leva 2, para não ficar sem nenhum entre dois quadros)
		// (4 Ankhs: no gás ele morria duas vezes entre dois quadros e a 2ª morte era de verdade)
		int ankhs = hero.belongings.getAllItems(Ankh.class).size();
		// repõe na vez do herói; fora dela só na última, também com os turnos parados
		if (myTurn || ankhs <= 1) for (int k = ankhs; k < 4; k++) giveAnkh();
		if (ankhs < ankhsBefore) {
			taken += lastHeroHP; //a vida que tinha até zerar
			lastHeroHP = hero.HP;
			deaths++;
			deathsFloor++;
			if (firstDeath == 0) firstDeath = floorNumber;
			Mob e = nearestEnemy(hero);
			for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) if (m.properties().contains(Char.Property.BOSS)) event("chefe na morte " + deathsFloor + ": " + m.name() + " " + m.HP + "/" + m.HT + " distância " + Dungeon.level.distance(hero.pos, m.pos));
			event("MORREU (nível " + hero.lvl + ", perto de " + (e == null ? "ninguém" : e.name()) + ", fazendo " + lastDoing + ", " + why(hero) + ")");
			// morreu demais no mesmo andar: um jogador desistiria e seguiria em frente
			if (deathsFloor >= 12) {
				stuck("morreu " + deathsFloor + " vezes aqui (último: " + (e == null ? "algo que não via" : e.name()) + ")");
				return;
			}
			reborn = REBORN;
		}
		ankhsBefore = hero.belongings.getAllItems(Ankh.class).size();
		track();
		if (reborn && myTurn) {
			reborn = false;
			rebirth(hero);
			return;
		}

		// a cada minuto de relógio real: quantos quadros e decisões passaram (acha andar lento sem turno)
		pulseFrames++;
		if (System.currentTimeMillis() - pulseMs > 60_000) {
			if (System.currentTimeMillis() - floorStartMs > 60_000) {
				event("lento: " + pulseFrames + " quadros, " + (decisions - pulseDecisions) + " decisões, relógio " + (int) clock() + ", pronto=" + hero.ready
						+ " ação=" + (hero.curAction == null ? "-" : hero.curAction.getClass().getSimpleName()) + " fazendo " + lastDoing + " alvo " + lastTarget + " herói em " + hero.pos);
			}
			pulseMs = System.currentTimeMillis();
			pulseFrames = 0;
			pulseDecisions = decisions;
		}

		// o jogo parou de andar (herói sem vez por muito tempo e o relógio parado): registra e segue
		watchFrames++;
		if (watchFrames == 600) {
			// tentativa de destravar: algum boneco ficou "andando" para sempre e o turno espera por ele
			int fixed = 0;
			for (Char ch : Actor.chars()) {
				if (ch.sprite == null) continue;
				synchronized (ch.sprite) {
					if (ch.sprite.isMoving) fixed++;
					ch.sprite.isMoving = false;
					ch.sprite.notifyAll();
				}
				ch.next();
			}
			unstuck++;
			String what = "destravou o turno (" + fixed + " bonecos parados, " + unstuck + "ª vez, fazendo " + lastDoing + ")";
			// na vez do herói é o robô que não gasta tempo, e não o jogo que parou
			if (!myTurn) hang(what);
			else if (unstuck <= 5 || unstuck % 20 == 0) event(what);
		} else if (watchFrames > 1800) {
			watchFrames = 0;
			StringBuilder b = new StringBuilder();
			for (Buff x : hero.buffs()) b.append(x.getClass().getSimpleName()).append(' ');
			StringBuilder w = new StringBuilder();
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) w.append(g.getClass().getSimpleName()).append(' ');
			String what = (myTurn ? "ROBÔ SEM AÇÃO (" : "JOGO PAROU (") + "pronto=" + hero.ready + " ação=" + hero.curAction + " paralisado=" + hero.paralysed
					+ " movendo=" + (hero.sprite != null && hero.sprite.isMoving) + " efeitos=" + b + " janelas=" + w + ")"
					+ (myTurn ? "" : " parado em" + threads() + " sprites=" + flying());
			if (myTurn) event(what); else hang(what);
			stuck(myTurn ? "o robô ficou sem ação" : "o jogo parou");
			return;
		}
		if (!myTurn) return;
		if (floorDecisions > 0 && floorDecisions % 700 == 0) {
			event("situação: " + lastDoing + ", alvo " + lastTarget + ", herói em " + hero.pos + ", vida " + hero.HP + "/" + hero.HT
					+ (Towns.isTown(floor) ? ", povoado: volta para " + returnTo : ""));
		}
		if (++floorDecisions > 6000) {
			stuck("andar longo demais");
			return;
		}
		decisions++;
		watchWeapon(hero);
		Mob enemy = nearestEnemy(hero);
		if (hero.pos == lastPos && enemy == null && !"descanso".equals(lastDoing)) samePos++; else samePos = 0;
		lastPos = hero.pos;
		if (samePos > 120) {
			stuck("parado no mesmo lugar, alvo " + lastTarget);
			return;
		}

		if (hero.lvl != lastLvl) {
			lastLvl = hero.lvl;
			growUp(hero);
		}

		// preso (raízes, teia) ou o último passo não gastou tempo: espera um turno
		boolean adjacent = enemy != null && Dungeon.level.adjacent(hero.pos, enemy.pos);
		if (adjacent && clock() == lastDuration && noTime >= 2 && waitLogs < 3) {
			waitLogs++;
			event("ATAQUE SEM EFEITO contra " + enemy.name() + " (herói " + hero.pos + ", inimigo " + enemy.pos + ", ação " + hero.curAction
					+ ", arma " + (hero.belongings.weapon == null ? "nenhuma" : ((Item) hero.belongings.weapon).name()) + ", fazendo " + lastDoing + ")");
		}
		if (!adjacent && (hero.rooted || hero.paralysed > 0) || (clock() == lastDuration && ++noTime >= 3)) {
			noTime = 0;
			if (!"esperar".equals(lastDoing)) {
				Integer k = noTimeBy.get(lastDoing);
				noTimeBy.put(lastDoing, k == null ? 1 : k + 1);
				// a escada não deixa chegar (caminho fechado): um jogador usaria o menu de viagem
				if ("descer".equals(lastDoing) && ++exitBlocked >= 40) {
					stuck("não conseguiu chegar à escada (alvo " + lastTarget + ", herói em " + hero.pos + ")");
					return;
				}
			}
			lastDoing = "esperar";
			hero.rest(false);
			return;
		}
		if (clock() != lastDuration) noTime = 0;
		lastDuration = clock();

		if (harmful(hero.pos) && !adjacent) {
			Integer safe = safeCell(hero);
			if (safe != null) {
				lastDoing = "fugir do gás/fogo";
				go(hero, safe);
				return;
			}
		}

		if (dodge(hero)) return;

		if (maintenance(hero)) return;

		if (pylonTask(hero)) return;

		if (yogTask(hero)) return;
		if (baitTask(hero)) return;

		if (enemy != null) {
			lastDoing = "luta com " + enemy.name();
			// 150 decisões contra o mesmo inimigo longe, sem ninguém se ferir: ele não tem como ser alcançado
			if (enemy.id() != duelId || dealt != duelDealt || adjacent || taken != duelTaken) {
				duelId = enemy.id();
				duelDealt = dealt;
				duelTaken = taken;
				duel = 0;
			} else if (++duel > 150) {
				duel = 0;
				badMobs.add(enemy.id());
				event("desistiu de " + enemy.name() + ": não consegue alcançar");
			}
			fighting = enemy;
			fight(hero, enemy);
			fighting = null;
			return;
		}

		// sem inimigos à vista: descansa se estiver machucado
		Hunger hunger = hero.buff(Hunger.class);
		// (no máximo 150 descansos por andar: se a vida não sobe, segue em frente)
		if (hero.HP < hero.HT * 0.75f && (hunger == null || !hunger.isStarving()) && !hurtingBuff(hero) && !harmful(hero.pos) && hurtFrames > 20 && restsFloor < 150) {
			restsFloor++;
			lastDoing = "descanso";
			hero.rest(false);
			return;
		}

		if (pendingTown >= 0) {
			travel(Towns.KEYS[pendingTown], "foi ao povoado " + Towns.NAMES[pendingTown]);
			pendingTown = -1;
			return;
		}
		if (Towns.isTown(floor) && Towns.index(floor) > 0) {
			if (shopTarget(hero) != null || townTask(hero)) return;
			if (returnTo != null) {
				String back = returnTo;
				returnTo = null;
				travel(back, "voltou do povoado");
				return;
			}
		} else if (shopTarget(hero) != null || benchTask(hero) || alchemyTask(hero) || doorTask(hero) || runistaTask(hero)) {
			return;
		}

		Integer target = heapTarget(hero);
		lastDoing = "pegar item";
		if (target == null && (target = grass(hero)) != null) lastDoing = "pisar no capim (sementes)";
		if (target == null) { target = frontier(hero); lastDoing = "explorar"; }
		if (target == null) {
			int exit = dmArena(hero);
			if (exit < 0) exit = kingArena();
			if (exit < 0) exit = exitCell();
			if (exit < 0) exit = arenaDoor(hero);
			// chefe fora da vista (atrás de coluna, voando): no meio da luta a escada não existe, então vai atrás dele
			Mob far = exit < 0 ? boss() : null;
			if (far != null) exit = far.pos;
			if (exit < 0) {
				stuck("não achou a escada para " + nextFloor());
				return;
			}
			target = exit;
			lastDoing = "descer";
			fetchWeapon(hero);
			// andar de chefe: a escada só abre com o chefe morto; vai atrás dele
			Mob boss = boss();
			if (boss != null) {
				target = boss.pos;
				lastDoing = "procurar o chefe " + boss.name();
			}
		}
		// longe demais: usa a Runa de Teleporte para chegar perto
		if (!lastDoing.startsWith("procurar") && rune(hero, target)) return;
		go(hero, target);
	}

	// ---------- chefe ----------

	/** andar de mini chefe antes da luta: a escada só existe depois dela, e a luta começa quando o herói pisa na porta da arena */
	private static int arenaDoor(Hero hero) {
		if (!(Dungeon.level instanceof com.qsr.customspd.levels.BossFloor)) return -1;
		com.qsr.customspd.levels.BossFloor f = (com.qsr.customspd.levels.BossFloor) Dungeon.level;
		int door = f.door();
		if (door < 0) return -1;
		// porta trancada: aciona as placas que a abrem
		if (f.map[door] == com.qsr.customspd.levels.Terrain.LOCKED_DOOR) {
			for (com.qsr.customspd.james.boss.Props.Prop p : f.props(com.qsr.customspd.james.boss.Props.Plate.class)) if (!p.on) return p.pos;
			// chave ou engrenagem que ele largou porque alguém estava no caminho: sem ela a porta não abre
			for (com.qsr.customspd.items.Heap h : f.heaps.valueList()) {
				for (com.qsr.customspd.items.Item i : h.items) {
					if (!(i instanceof com.qsr.customspd.james.boss.ArenaStuff.Gear || i instanceof com.qsr.customspd.items.keys.IronKey)) continue;
					// a chave ficou debaixo de outros itens e a mochila está cheia: o jogador abriria espaço, o robô puxa a chave para cima
					if (h.pos == hero.pos && h.peek() != i) {
						h.items.remove(i);
						h.items.addFirst(i);
					}
					return h.pos;
				}
			}
			// quem carrega a chave ainda está vivo: vai atrás dele
			for (Mob m : f.mobs.toArray(new Mob[0])) if (m instanceof com.qsr.customspd.james.boss.ArenaStuff.KeyKeeper && m.isAlive()) return m.pos;

			if (com.qsr.customspd.journal.Notes.keyCount(new com.qsr.customspd.items.keys.IronKey(Dungeon.levelName)) > 0) return door;
			return -1;
		}
		// já está na porta: o jogo perguntou se paga o pedágio e o robô fechou a janela; escolhe lutar
		if (hero.pos == door) f.enterArena(false);
		return door;
	}

	private static Mob boss() {
		if (!(Dungeon.level instanceof com.qsr.customspd.levels.BossFloor)) return null;
		if (((com.qsr.customspd.levels.BossFloor) Dungeon.level).state == com.qsr.customspd.levels.BossFloor.WON) return null;
		for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) { // cópia: a thread dos atores mexe na lista ao mesmo tempo
			if (m.isAlive() && m.alignment == Char.Alignment.ENEMY && m.properties().contains(Char.Property.BOSS)) return m;
		}
		return null;
	}

	private static java.lang.reflect.Field pendingField, rocksField;

	/** as casas que o chefe marcou no chão para o próximo golpe (o jogador vê a marca e tem um turno para sair) */
	private static HashSet<Integer> marked() {
		HashSet<Integer> out = new HashSet<>();
		try {
			if (pendingField == null) {
				pendingField = com.qsr.customspd.james.boss.BossMob.class.getDeclaredField("pending");
				pendingField.setAccessible(true);
				rocksField = com.qsr.customspd.actors.mobs.DM300.FallingRockBuff.class.getDeclaredField("rockPositions");
				rocksField.setAccessible(true);
			}
			for (Mob m : new ArrayList<>(Dungeon.level.mobs)) {
				if (m.alignment != Char.Alignment.ENEMY) continue;
				if (m instanceof com.qsr.customspd.james.boss.BossMob) out.addAll((ArrayList<Integer>) pendingField.get(m));
				for (Buff b : m.buffs()) {
					if (!(b instanceof com.qsr.customspd.actors.mobs.DM300.FallingRockBuff)) continue;
					int[] rocks = (int[]) rocksField.get(b);
					if (rocks != null) for (int c : rocks) out.add(c);
				}
			}
		} catch (ReflectiveOperationException e) {
			event("não consegui ler as marcas do chefe: " + e);
		}
		return out;
	}

	private static int dodges;

	/** está numa casa marcada e há uma casa livre do lado: sai dela */
	private static boolean dodge(Hero hero) {
		HashSet<Integer> marks = marked();
		if (!marks.contains(hero.pos)) return false;
		int best = -1;
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + o;
			if (c < 0 || c >= Dungeon.level.length() || !Dungeon.level.passable[c] || Dungeon.level.avoid[c] || marks.contains(c) || harmful(c) || Actor.findChar(c) != null) continue;
			best = c;
			break;
		}
		if (best < 0) return false;
		if (++dodges == 1) event("desviou de um golpe marcado pela primeira vez");
		lastDoing = "desviar do golpe";
		if (hero.handle(best)) hero.next(); else return false;
		return true;
	}

	/** a luta do Rei dos Anões começa quando o herói entra no salão do trono; antes disso a porta de cima está trancada */
	private static int kingArena() {
		if (!(Dungeon.level instanceof com.qsr.customspd.levels.CityBossLevel) || Dungeon.level.locked) return -1;
		for (int t : Dungeon.level.map) {
			if (t == com.qsr.customspd.levels.Terrain.LOCKED_DOOR) return com.qsr.customspd.levels.CityBossLevel.throne + 3 * Dungeon.level.width();
		}
		return -1;
	}

	/** arena do DM-300 antes da luta: ele só aparece quando o herói chega perto de uma torre */
	private static int dmArena(Hero hero) {
		if (!(Dungeon.level instanceof com.qsr.customspd.levels.CavesBossLevel) || Dungeon.level.locked) return -1;
		// portão aberto: o chefe já caiu
		if (!Dungeon.level.solid[Dungeon.level.pointToCell(new com.watabou.utils.Point(com.qsr.customspd.levels.CavesBossLevel.gate.left, com.qsr.customspd.levels.CavesBossLevel.gate.top))]) return -1;
		PathFinder.buildDistanceMap(hero.pos, Dungeon.level.passable);
		int best = -1;
		for (int p : com.qsr.customspd.levels.CavesBossLevel.pylonPositions) {
			for (int o : PathFinder.NEIGHBOURS8) {
				int c = p + o;
				if (PathFinder.distance[c] != Integer.MAX_VALUE && c != hero.pos && !ignore.contains(c) && (best < 0 || PathFinder.distance[c] < PathFinder.distance[best])) best = c;
			}
		}
		return best;
	}

	/**
	 * Yog-Dzewa: com um punho vivo ele não sente dano, e o punho também não enquanto está a até 4 casas dele.
	 * O jogador (o jogo avisa) recua, espera o punho sair de perto e bate nele longe; só volta ao Yog sem punho nenhum.
	 */
	private static boolean yogTask(Hero hero) {
		com.qsr.customspd.actors.mobs.YogDzewa yog = null;
		com.qsr.customspd.actors.mobs.YogFist fist = null;
		Mob near = null;
		for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) {
			if (!m.isAlive() || m.alignment != Char.Alignment.ENEMY) continue;
			if (m instanceof com.qsr.customspd.actors.mobs.YogDzewa) yog = (com.qsr.customspd.actors.mobs.YogDzewa) m;
			else if (m instanceof com.qsr.customspd.actors.mobs.YogFist) fist = (com.qsr.customspd.actors.mobs.YogFist) m;
			else if (m.invisible <= 0 && hero.fieldOfView != null && hero.fieldOfView[m.pos] && Dungeon.level.distance(hero.pos, m.pos) <= 2
					&& (near == null || Dungeon.level.distance(hero.pos, m.pos) < Dungeon.level.distance(hero.pos, near.pos))) near = m;
		}
		if (yog == null) return false;
		if (fist == null) {
			// escuro: o Yog não aparece de longe, mas ele fica sempre no mesmo lugar
			if (near != null || (hero.fieldOfView != null && hero.fieldOfView[yog.pos])) return false;
			lastDoing = "procurar o Yog";
			PathFinder.buildDistanceMap(hero.pos, known());
			int side = -1;
			for (int o : PathFinder.NEIGHBOURS8) {
				int c = yog.pos + o;
				if (PathFinder.distance[c] != Integer.MAX_VALUE && Actor.findChar(c) == null && (side < 0 || PathFinder.distance[c] < PathFinder.distance[side])) side = c;
			}
			if (side < 0) return false;
			go(hero, side);
			return true;
		}
		boolean seen = hero.fieldOfView != null && hero.fieldOfView[fist.pos];
		boolean exposed = Dungeon.level.distance(fist.pos, yog.pos) > 4;
		if (exposed && seen && (near == null || Dungeon.level.adjacent(hero.pos, fist.pos))) {
			lastDoing = "luta com " + fist.name() + " longe do Yog";
			fight(hero, fist);
			return true;
		}
		if (Dungeon.level.distance(hero.pos, yog.pos) < 7 || (near == null && shot(fist, hero.pos))) {
			PathFinder.buildDistanceMap(hero.pos, known());
			int best = -1;
			for (int c = 0; c < Dungeon.level.length(); c++) {
				if (PathFinder.distance[c] == Integer.MAX_VALUE || PathFinder.distance[c] == 0 || Dungeon.level.distance(c, yog.pos) < 7 || shot(fist, c) || harmful(c) || Actor.findChar(c) != null) continue;
				if (best < 0 || PathFinder.distance[c] < PathFinder.distance[best]) best = c;
			}
			if (best >= 0) {
				if (++lures == 1) event("recuou para tirar o punho de perto do Yog");
				lastDoing = "afastar o punho do Yog";
				go(hero, best);
				return true;
			}
		}
		if (near != null) {
			lastDoing = "luta com " + near.name();
			fight(hero, near);
			return true;
		}
		lastDoing = "esperar o punho sair de perto do Yog";
		hero.rest(false);
		return true;
	}

	private static int lures;

	/** o punho atira de longe e, enquanto acerta, não sai de perto do Yog: o jogador espera atrás de uma parede ou coluna */
	private static boolean shot(Mob fist, int cell) {
		return new com.qsr.customspd.mechanics.Ballistica(fist.pos, cell, com.qsr.customspd.mechanics.Ballistica.MAGIC_BOLT).collisionPos == cell;
	}

	/** DM-300 carregado não sente dano: como avisa o jogo, o jogador larga dele e vai derrubar a torre acesa, pelos lados sem choque */
	private static boolean pylonTask(Hero hero) {
		com.qsr.customspd.actors.mobs.DM300 dm = null;
		Mob pylon = null;
		for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) {
			if (m instanceof com.qsr.customspd.actors.mobs.DM300 && m.isAlive()) dm = (com.qsr.customspd.actors.mobs.DM300) m;
			if (m instanceof com.qsr.customspd.actors.mobs.Pylon && m.alignment == Char.Alignment.ENEMY && m.isAlive()) pylon = m;
		}
		if (dm == null || pylon == null || !dm.isSupercharged()) return false;
		lastDoing = "derrubar a torre do DM-300";
		if (Dungeon.level.adjacent(hero.pos, pylon.pos)) {
			fight(hero, pylon);
			return true;
		}
		if (hero.HP < hero.HT * 0.35f) {
			for (Item it : items(hero)) if (it instanceof PotionOfHealing && use(hero, it, Potion.AC_DRINK, "bebeu Poção de Cura com " + hero.HP + "/" + hero.HT + " correndo do DM-300")) return true;
		}
		// primeiro sem pisar em nada eletrificado; se não houver caminho, atravessa
		for (int round = 0; round < 2; round++) {
			boolean[] pass = new boolean[Dungeon.level.length()];
			for (int i = 0; i < pass.length; i++) {
				Char there = Actor.findChar(i);
				pass[i] = Dungeon.level.passable[i] && (there == null || there == hero)
						&& (round == 1 || com.qsr.customspd.actors.blobs.Blob.volumeAt(i, com.qsr.customspd.levels.CavesBossLevel.PylonEnergy.class) <= 0);
			}
			pass[hero.pos] = true;
			PathFinder.buildDistanceMap(pylon.pos, pass);
			int best = -1;
			for (int o : PathFinder.NEIGHBOURS8) {
				int c = hero.pos + o;
				if (c < 0 || c >= pass.length || !pass[c] || PathFinder.distance[c] == Integer.MAX_VALUE) continue;
				if (PathFinder.distance[c] < PathFinder.distance[hero.pos] && (best < 0 || PathFinder.distance[c] < PathFinder.distance[best])) best = c;
			}
			if (best >= 0) {
				lastTarget = pylon.pos;
				if (hero.handle(best)) hero.next(); else hero.rest(false);
				return true;
			}
		}
		return false;
	}

	private static java.lang.reflect.Field eatingField;
	private static int baits;

	/** Fera Ratazana só sente dano comendo: joga a isca perto dela, bate enquanto ela come e, sem isca, fica longe */
	private static boolean baitTask(Hero hero) {
		com.qsr.customspd.james.boss.BossKinds.RatBeast beast = null;
		for (Mob m : new ArrayList<>(Dungeon.level.mobs)) if (m instanceof com.qsr.customspd.james.boss.BossKinds.RatBeast && m.isAlive()) beast = (com.qsr.customspd.james.boss.BossKinds.RatBeast) m;
		if (beast == null || beast.invisible > 0) return false;
		// as ratazanas da ninhada vêm primeiro
		Mob near = nearestEnemy(hero);
		if (near == null || (near != beast && Dungeon.level.adjacent(hero.pos, near.pos))) return false;
		try {
			if (eatingField == null) {
				eatingField = com.qsr.customspd.james.boss.BossKinds.RatBeast.class.getDeclaredField("eating");
				eatingField.setAccessible(true);
			}
			if (eatingField.getInt(beast) > 0) {
				lastDoing = "luta com " + beast.name();
				fight(hero, beast);
				return true;
			}
		} catch (ReflectiveOperationException e) {
			event("não consegui ler a Fera: " + e);
			return false;
		}
		if (hero.HP < hero.HT * 0.35f) {
			for (Item it : items(hero)) if (it instanceof PotionOfHealing && use(hero, it, Potion.AC_DRINK, "bebeu Poção de Cura com " + hero.HP + "/" + hero.HT + " contra " + beast.name())) return true;
		}
		com.watabou.utils.SparseArray<Heap> heaps = Dungeon.level.heaps;
		int onFloor = -1;
		for (Heap h : heaps.valueList()) if (h.peek() instanceof com.qsr.customspd.james.boss.ArenaStuff.Bait) onFloor = h.pos;
		com.qsr.customspd.james.boss.ArenaStuff.Bait bait = hero.belongings.getItem(com.qsr.customspd.james.boss.ArenaStuff.Bait.class);
		if (onFloor < 0 && bait != null) {
			lastDoing = "jogar a isca";
			if (++baits <= 2) event("jogou a isca para a Fera Ratazana");
			bait.cast(hero, beast.pos);
			return true;
		}
		// à espera da isca: a casa vizinha mais longe dela
		lastDoing = "ficar longe da Fera Ratazana";
		int best = -1;
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + o;
			if (!Dungeon.level.passable[c] || Dungeon.level.avoid[c] || harmful(c) || Actor.findChar(c) != null) continue;
			if (Dungeon.level.trueDistance(c, beast.pos) > Dungeon.level.trueDistance(hero.pos, beast.pos)
					&& (best < 0 || Dungeon.level.trueDistance(c, beast.pos) > Dungeon.level.trueDistance(best, beast.pos))) best = c;
		}
		if (best >= 0 && hero.handle(best)) hero.next(); else hero.rest(false);
		return true;
	}

	// ---------- Runa de Teleporte ----------

	private static int runeUses;

	private static boolean rune(Hero hero, int target) {
		TeleportRune r = hero.belongings.getItem(TeleportRune.class);
		if (r == null || r.charges() <= 0) return false;
		PathFinder.buildDistanceMap(target, known());
		if (PathFinder.distance[hero.pos] < 20 || PathFinder.distance[hero.pos] == Integer.MAX_VALUE) return false;
		// a casa livre e conhecida mais perto do alvo
		int best = -1;
		for (int i = 0; i < Dungeon.level.length(); i++) {
			int d = PathFinder.distance[i];
			if (d > 0 && d < 4 && Dungeon.level.passable[i] && !Dungeon.level.avoid[i] && Actor.findChar(i) == null
					&& (Dungeon.level.visited[i] || Dungeon.level.mapped[i]) && (best < 0 || d < PathFinder.distance[best])) best = i;
		}
		if (best < 0) return false;
		runeUses++;
		if (runeUses <= 3 || runeUses % 25 == 0) event("usou a Runa de Teleporte (" + runeUses + "ª vez)");
		r.teleport(hero, best);
		hero.spendAndNext(1f);
		return true;
	}

	// ---------- lojas e mercadores ----------

	private static WndShop.Shop shopping;
	private static Mob shopMob;
	private static final HashSet<Integer> shopsDone = new HashSet<>();
	private static int shopTries;
	private static long spent, earned;

	/** já conhece um caminho até encostar nessa casa? A Sentinela percebe gente atrás da parede antes de achar a porta */
	private static boolean wayTo(Hero hero, int cell) {
		if (Dungeon.level.adjacent(hero.pos, cell)) return true;
		PathFinder.buildDistanceMap(hero.pos, known());
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = cell + o;
			if (c >= 0 && c < PathFinder.distance.length && PathFinder.distance[c] < Integer.MAX_VALUE) return true;
		}
		return false;
	}

	private static Mob shopTarget(Hero hero) {
		Mob best = null;
		for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) { // cópia: a thread dos atores mexe na lista ao mesmo tempo
			if (!(m instanceof com.qsr.customspd.actors.mobs.npcs.Shopkeeper || m instanceof Merchant)) continue;
			if (shopsDone.contains(m.id()) || !(Dungeon.level.visited[m.pos] || Dungeon.level.mapped[m.pos]) || !wayTo(hero, m.pos)) continue;
			if (best == null || Dungeon.level.distance(hero.pos, m.pos) < Dungeon.level.distance(hero.pos, best.pos)) best = m;
		}
		if (best == null) return null;
		if (best != shopMob) { shopMob = best; shopTries = 0; }
		if (++shopTries > 60) {
			shopsDone.add(best.id());
			event("não conseguiu chegar à loja");
			return null;
		}
		lastDoing = "ir à loja";
		if (!rune(hero, best.pos)) go(hero, best.pos);
		return best;
	}

	/** vende o que não usa e compra o que falta, como um jogador */
	private static void shop(Hero hero, WndShop.Shop shop) {
		// vender: armas e armaduras que não está usando, anéis sobrando, arremessos fracos
		if (!(shopMob instanceof Merchant) && hero.belongings.backpack.items.size() > 15) {
			for (Item it : items(hero)) {
				boolean junk = (it instanceof MeleeWeapon || it instanceof Armor || (it instanceof Ring && hero.belongings.ring != null && hero.belongings.misc != null))
						&& !it.isEquipped(hero) && it.value() > 0;
				if (!junk) continue;
				int before = Dungeon.gold;
				com.qsr.customspd.windows.WndTradeItem.sell(it);
				earned += Dungeon.gold - before;
				event("vendeu " + it.name() + " por " + (Dungeon.gold - before));
			}
		}
		// comprar, na ordem de importância
		for (int round = 0; round < 6; round++) {
			WndShop.Entry pick = null;
			int bestRank = 99;
			for (WndShop.Entry e : shop.entries()) {
				if (e.price > Dungeon.gold) continue;
				int rank = want(hero, e.item);
				if (rank < bestRank) { bestRank = rank; pick = e; }
			}
			if (pick == null) break;
			Dungeon.gold -= pick.price;
			spent += pick.price;
			pick.bought.run();
			if (!pick.item.collect()) Dungeon.level.drop(pick.item, hero.pos);
			bagCount = bagSize(hero);
			event("comprou " + pick.item.name() + " por " + pick.price);
		}
	}

	private static boolean cursedGear(Hero hero) {
		for (Item i : new Item[]{(Item) hero.belongings.weapon, hero.belongings.armor, hero.belongings.ring, hero.belongings.misc, hero.belongings.artifact}) {
			if (i != null && i.cursed) return true;
		}
		return false;
	}

	private static int countOf(Hero hero, Class<?> c) {
		int n = 0;
		for (Item i : items(hero)) if (c.isInstance(i)) n += i.quantity();
		return n;
	}

	/** quanto quer o item: 0 mais importante; 99 não quer */
	private static int want(Hero hero, Item it) {
		if (it instanceof Food) return countOf(hero, Food.class) < 4 ? 0 : 99;
		if (it instanceof PotionOfHealing) return countOf(hero, PotionOfHealing.class) < 3 ? 1 : 99;
		if (it instanceof ScrollOfUpgrade || it instanceof PotionOfStrength || it instanceof com.qsr.customspd.items.potions.elixirs.ElixirOfMight) return 2;
		if (BotAlquimista.heavy(hero, it)) return 99;
		if (it instanceof MeleeWeapon) {
			KindOfWeapon now = hero.belongings.weapon;
			return now == null || judge.weaponScore((KindOfWeapon) it) > judge.weaponScore(now) * 1.15f ? 3 : 99;
		}
		if (it instanceof Armor) {
			Armor now = hero.belongings.armor;
			return now == null || judge.armorScore((Armor) it) > judge.armorScore(now) + 1f ? 3 : 99;
		}
		if (it instanceof Ring) return hero.belongings.ring == null || hero.belongings.misc == null ? 4 : 99;
		if (it instanceof Fragments) return 5;
		// virotes: cada poder da besta gasta um
		if (it instanceof com.qsr.customspd.james.Arrows) return hero.heroClass == HeroClass.ARCHER && countOf(hero, com.qsr.customspd.james.Arrows.class) < 20 ? 3 : 99;
		if (it instanceof com.qsr.customspd.items.wands.DamageWand) return countOf(hero, com.qsr.customspd.items.wands.DamageWand.class) < 3 ? 5 : 99;
		return 99;
	}

	// ---------- bancada: desmontar e forjar ----------

	private static final HashSet<Integer> benchDone = new HashSet<>();
	private static int salvaged, forged;

	/** vai à bancada (ao lado do caldeirão), desmonta o que não usa e forja a arma e a armadura */
	private static boolean benchTask(Hero hero) {
		Mob bench = null;
		for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) { // cópia: a thread dos atores mexe na lista ao mesmo tempo
			if (m instanceof SalvageBench && !benchDone.contains(m.id()) && (Dungeon.level.visited[m.pos] || Dungeon.level.mapped[m.pos]) && wayTo(hero, m.pos)) bench = m;
		}
		if (bench == null) return false;
		if (!Dungeon.level.adjacent(hero.pos, bench.pos)) {
			Integer n = tried.get(-bench.id());
			tried.put(-bench.id(), n == null ? 1 : n + 1);
			if (n != null && n > 80) {
				benchDone.add(bench.id());
				return false;
			}
			lastDoing = "ir à bancada";
			if (!rune(hero, bench.pos)) go(hero, bench.pos);
			return true;
		}
		benchDone.add(bench.id());
		int got = 0;
		for (Item it : items(hero)) {
			if (it instanceof Ring && (hero.belongings.ring == null || hero.belongings.misc == null)) continue;
			if (it instanceof com.qsr.customspd.items.wands.DamageWand) continue;
			if (!SalvageBench.canSalvage(it) || it instanceof MissileWeapon) continue;
			// o estilingue atira da mochila e nunca fica na mão: é a arma principal da Druida
			if (it instanceof com.qsr.customspd.james.Slingshot && hero.heroClass == HeroClass.DRUID) continue;
			int v = SalvageBench.value(it);
			it.detachAll(hero.belongings.backpack);
			Fragments.give(hero, Fragments.kindOf(it), v);
			got += v;
			salvaged++;
		}
		if (got > 0) event("desmontou itens: +" + got + " fragmentos");
		for (int i = 0; i < 6; i++) {
			Item best = null;
			for (Item c : Forja.candidates(hero)) {
				if (!c.isEquipped(hero) || Forja.blocked(hero, c) != null) continue;
				if (best == null || Forja.cost(c) < Forja.cost(best)) best = c;
			}
			if (best == null || !Forja.forge(hero, best)) break;
			forged++;
			event("FORJOU " + best.name() + " para " + Rarity.nameOf(best.rarity));
		}
		bagCount = bagSize(hero);
		hero.spendAndNext(1f);
		return true;
	}

	// ---------- alquimia ----------

	private static boolean alchemyDone;
	private static int brewed;
	private static final HashMap<String, Integer> brews = new HashMap<>();

	/** ingredientes que ele aceita gastar: sementes, frutas, carnes e comida (nunca poções e pergaminhos) */
	private static boolean ingredient(Item it) {
		return it instanceof com.qsr.customspd.plants.Plant.Seed || it instanceof com.qsr.customspd.items.food.Blandfruit
				|| it instanceof com.qsr.customspd.items.food.MysteryMeat || it instanceof com.qsr.customspd.items.food.Pasty
				|| (it instanceof Food && it.getClass() == Food.class);
	}

	private static int alchemyCell() {
		for (int i = 0; i < Dungeon.level.length(); i++) {
			if (Dungeon.level.map[i] == com.qsr.customspd.levels.Terrain.ALCHEMY && (Dungeon.level.visited[i] || Dungeon.level.mapped[i])) return i;
		}
		return -1;
	}

	/** vai ao caldeirão e faz o que der: poções com 3 sementes, fruta cozida, torta de carne */
	private static boolean alchemyTask(Hero hero) {
		if (alchemyDone) return false;
		int seeds = countOf(hero, com.qsr.customspd.plants.Plant.Seed.class);
		boolean fruit = countOf(hero, com.qsr.customspd.items.food.Blandfruit.class) > 0;
		if (seeds < 3 && !(fruit && seeds > 0)) return false;
		int pot = alchemyCell();
		if (pot < 0) return false;
		if (!Dungeon.level.adjacent(hero.pos, pot)) {
			Integer n = tried.get(-pot - 100000);
			tried.put(-pot - 100000, n == null ? 1 : n + 1);
			if (n != null && n > 80) { alchemyDone = true; return false; }
			lastDoing = "ir ao caldeirão";
			// vai para o lado do caldeirão (tocar nele abre a tela de alquimia)
			PathFinder.buildDistanceMap(hero.pos, known());
			int side = -1;
			for (int o : PathFinder.NEIGHBOURS8) {
				int c = pot + o;
				if (c >= 0 && c < Dungeon.level.length() && PathFinder.distance[c] != Integer.MAX_VALUE && (side < 0 || PathFinder.distance[c] < PathFinder.distance[side])) side = c;
			}
			if (side < 0) { alchemyDone = true; return false; }
			if (!rune(hero, side)) go(hero, side);
			return true;
		}
		alchemyDone = true;
		for (int round = 0; round < 10; round++) {
			if (!brewOnce(hero)) break;
		}
		bagCount = bagSize(hero);
		hero.spendAndNext(1f);
		return true;
	}

	private static boolean brewOnce(Hero hero) {
		// cada unidade de cada item vira uma vaga (uma pilha de 3 sementes conta 3 vezes)
		ArrayList<Item> units = new ArrayList<>();
		for (Item it : items(hero)) {
			if (!ingredient(it)) continue;
			for (int q = 0; q < Math.min(3, it.quantity()); q++) units.add(it);
		}
		int n = units.size();
		for (int size = 2; size <= 3; size++) {
			for (int a = 0; a < n; a++) for (int b = a + 1; b < n; b++) for (int c = (size == 3 ? b + 1 : n); c <= (size == 3 ? n - 1 : n); c++) {
				ArrayList<Item> in = new ArrayList<>();
				in.add(units.get(a));
				in.add(units.get(b));
				if (size == 3) in.add(units.get(c));
				ArrayList<com.qsr.customspd.items.Recipe> found;
				try { found = com.qsr.customspd.items.Recipe.findRecipes(in); } catch (Throwable e) { continue; }
				for (com.qsr.customspd.items.Recipe r : found) {
					if (r.cost(in) > Dungeon.energy) continue;
					Item sample = r.sampleOutput(in);
					if (!(sample instanceof Potion || sample instanceof Food)) continue;
					int cost = r.cost(in);
					Item out = r.brew(in);
					if (out == null) continue;
					Dungeon.energy -= cost;
					for (Item it : in) {
						if (it.quantity() <= 0) it.detachAll(hero.belongings.backpack);
					}
					if (!out.collect()) Dungeon.level.drop(out, hero.pos);
					out.identify();
					brewed++;
					Integer k = brews.get(out.name());
					brews.put(out.name(), k == null ? 1 : k + 1);
					event("ALQUIMIA: fez " + out.name());
					return true;
				}
			}
		}
		return false;
	}

	// ---------- runista: a runa de teleporte ----------

	private static boolean runistaAsk;
	private static int restsFloor;
	private static int runistaTries, runistaTrips;

	private static int runestonesIn(Hero hero) {
		int n = 0;
		for (Item i : items(hero)) if (i instanceof com.qsr.customspd.items.stones.Runestone) n += i.quantity();
		return n;
	}

	/** o Mestre Teobaldo (aldeia) dá a runa de teleporte por 2 pedras rúnicas: aceita e entrega, como um jogador */
	private static boolean runistaTask(Hero hero) {
		if (hero.belongings.getItem(TeleportRune.class) != null) return false;
		Ending.State s = Ending.state(hero);
		if ((s.questsDone & (1 << 6)) != 0) return false;
		//na fila, o martelo vem antes da runa; o robô não faz essa missão, então ela conta como feita, sem prêmio
		s.questsDone |= 1 << com.qsr.customspd.james.QuestLine.HAMMER;
		boolean taken = (s.questsTaken & (1 << 6)) != 0;
		int stones = runestonesIn(hero);
		boolean inTown = Towns.KEYS[0].equals(floor);
		if (!inTown) {
			// com as pedras na mão, volta à aldeia (pelo menu de viagem)
			if (stones >= 2 && taken && runistaTrips < 6) {
				runistaTrips++;
				lastDoing = "voltar à aldeia para o runista";
				travel(Towns.KEYS[0], "voltou à aldeia com as pedras rúnicas");
				return true;
			}
			return false;
		}
		Villager runista = null;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Villager && ((Villager) m).quest() == 6) runista = (Villager) m;
		if (runista == null) return false;
		if (taken && stones < 2) return false;
		if (++runistaTries > 40) return false;
		lastDoing = "falar com o Mestre Teobaldo";
		if (Dungeon.level.adjacent(hero.pos, runista.pos)) {
			runistaAsk = true;
			if (hero.handle(runista.pos)) hero.next();
			return true;
		}
		go(hero, runista.pos);
		return true;
	}

	/** o diálogo da missão: a primeira fala tem o botão "Aceitar missão" (o teste clica nele) */
	private static void acceptRunista(com.qsr.customspd.windows.WndOptions w) {
		try {
			for (Class<?> c = w.getClass(); c != null; c = c.getSuperclass()) {
				try {
					java.lang.reflect.Method m = c.getDeclaredMethod("onSelect", int.class);
					m.setAccessible(true);
					m.invoke(w, 0);
					event("aceitou a missão do runista");
					return;
				} catch (NoSuchMethodException ignored) {
				}
			}
		} catch (Throwable e) {
			event("runista: não consegui aceitar " + e);
		}
	}

	// ---------- portas trancadas ----------

	private static int doorsOpened, lastDoor = -1;

	/** porta trancada já vista e com a chave na mão (ou Chave Esqueleto): vai abrir. O laboratório (caldeirão) fica atrás de uma. */
	private static boolean doorTask(Hero hero) {
		if (lastDoor >= 0 && lastDoor < Dungeon.level.length() && Dungeon.level.map[lastDoor] != com.qsr.customspd.levels.Terrain.LOCKED_DOOR
				&& Dungeon.level.map[lastDoor] != com.qsr.customspd.levels.Terrain.CRYSTAL_DOOR) {
			doorsOpened++;
			event("ABRIU porta trancada");
			lastDoor = -1;
		}
		boolean master = com.qsr.customspd.james.MasterKey.ready(hero) != null;
		boolean iron = master || com.qsr.customspd.journal.Notes.keyCount(new com.qsr.customspd.items.keys.IronKey(Dungeon.levelName)) > 0;
		boolean crystal = master || com.qsr.customspd.journal.Notes.keyCount(new com.qsr.customspd.items.keys.CrystalKey(Dungeon.levelName)) > 0;
		if (!iron && !crystal) return false;
		boolean[] pass = known();
		PathFinder.buildDistanceMap(hero.pos, pass);
		int best = -1, bestD = Integer.MAX_VALUE;
		for (int i = 0; i < Dungeon.level.length(); i++) {
			int t = Dungeon.level.map[i];
			boolean ok = (t == com.qsr.customspd.levels.Terrain.LOCKED_DOOR && iron) || (t == com.qsr.customspd.levels.Terrain.CRYSTAL_DOOR && crystal);
			if (!ok || ignore.contains(i) || !(Dungeon.level.visited[i] || Dungeon.level.mapped[i])) continue;
			for (int o : PathFinder.NEIGHBOURS4) {
				int c = i + o;
				if (c < 0 || c >= Dungeon.level.length() || PathFinder.distance[c] == Integer.MAX_VALUE) continue;
				if (PathFinder.distance[c] < bestD) { bestD = PathFinder.distance[c]; best = i; }
			}
		}
		if (best < 0) return false;
		lastDoing = "abrir porta trancada";
		lastDoor = best;
		go(hero, best);
		return true;
	}

	// ---------- povoados e missões ----------

	private static int pendingTown = -1;
	private static String returnTo;
	private static final boolean[] townSeen = new boolean[Towns.KEYS.length];
	private static final int[] trips = new int[Towns.KEYS.length];
	private static int questsTaken, questsDone;

	/** ao chegar num andar comum: algum povoado novo aberto, ou missão pronta para entregar? */
	private static void checkTowns() {
		if (Towns.isTown(floor) || floorNumber <= 0) return;
		Towns.Log log = Towns.log(Dungeon.hero);
		for (int r = 1; r < Towns.KEYS.length; r++) {
			if (!Towns.open(r)) continue;
			boolean ready = false;
			for (Towns.Folk f : Towns.FOLK) {
				if (f.town != r || f.quest == null) continue;
				int bit = 1 << f.quest.id;
				if ((log.taken & bit) != 0 && (log.done & bit) == 0 && Towns.ready(Dungeon.hero, log, f.quest)) ready = true;
			}
			if (!townSeen[r] || (ready && trips[r] < 8)) {
				townSeen[r] = true;
				trips[r]++;
				pendingTown = r;
				returnTo = floor;
				return;
			}
		}
	}

	/** no povoado: aceita as missões e entrega as prontas, falando com cada morador */
	private static boolean townTask(Hero hero) {
		Towns.Log log = Towns.log(hero);
		Towns.TownFolk best = null;
		for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) { // cópia: a thread dos atores mexe na lista ao mesmo tempo
			if (!(m instanceof Towns.TownFolk)) continue;
			Towns.Quest q = ((Towns.TownFolk) m).folk().quest;
			if (q == null) continue;
			int bit = 1 << q.id;
			boolean todo = ((log.taken & bit) == 0 && com.qsr.customspd.james.QuestLine.open(hero, Towns.index(floor), q.id)) || ((log.done & bit) == 0 && Towns.ready(hero, log, q));
			if (todo && !talked.contains(q.id * 2 + ((log.taken & bit) == 0 ? 0 : 1))
					&& (best == null || Dungeon.level.distance(hero.pos, m.pos) < Dungeon.level.distance(hero.pos, best.pos))) best = (Towns.TownFolk) m;
		}
		if (best == null) return false;
		// morador fora do mapa conhecido: explora o povoado primeiro
		PathFinder.buildDistanceMap(hero.pos, known());
		if (!Dungeon.level.adjacent(hero.pos, best.pos)) {
			boolean reach = false;
			for (int o : PathFinder.NEIGHBOURS8) {
				int c = best.pos + o;
				if (c >= 0 && c < PathFinder.distance.length && PathFinder.distance[c] < Integer.MAX_VALUE) reach = true;
			}
			if (!reach) {
				Integer f = frontier(hero);
				if (f == null) {
					talked.add(best.folk().quest.id * 2);
					talked.add(best.folk().quest.id * 2 + 1);
					return true;
				}
				lastDoing = "explorar o povoado";
				go(hero, f);
				return true;
			}
		}
		Towns.Quest q = best.folk().quest;
		int bit = 1 << q.id;
		if (Dungeon.level.adjacent(hero.pos, best.pos)) {
			if ((log.taken & bit) == 0) {
				log.taken |= bit;
				questsTaken++;
				talked.add(q.id * 2);
				event("aceitou missão de " + best.folk().name + " (" + Towns.progress(hero, log, q) + ")");
			} else {
				Towns.complete(hero, log, q);
				questsDone++;
				talked.add(q.id * 2 + 1);
				bagCount = bagSize(hero);
				event("CUMPRIU missão de " + best.folk().name);
			}
			hero.spendAndNext(1f);
			return true;
		}
		lastDoing = "falar com " + best.folk().name;
		go(hero, best.pos);
		return true;
	}

	private static final HashSet<Integer> talked = new HashSet<>();

	private static void travel(String level, String why) {
		event(why);
		com.qsr.customspd.levels.Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = level;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}

	// ---------- andares ----------

	private static void arrive() {
		if (floor != null) writeFloor();
		floor = Dungeon.levelName;
		floorNumber = Floors.number(floor);
		if (floorNumber > 0 && floorNumber <= deepest) event("voltou para um andar já visitado");
		else if (com.qsr.customspd.james.HardFloors.here()) event("ANDAR PUXADO");
		if (floorNumber > deepest) for (int k : KEEP) if (k == floorNumber) keepHero(k);
		deepest = Math.max(deepest, floorNumber);
		kills0 = Statistics.enemiesSlain;
		xp0 = totalXp(Dungeon.hero);
		turns0 = clock();
		dealt = taken = 0;
		deathsFloor = items = noFoodFloor = 0;
		floorStartMs = System.currentTimeMillis();
		floorDecisions = 0;
		samePos = 0;
		tried.clear();
		ignore.clear();
		grassDone.clear();
		restsFloor = 0;
		exitBlocked = 0;
		lastGrass = -1;
		refused.clear();
		shopsDone.clear();
		benchDone.clear();
		alchemyDone = false;
		lastDoor = -1;
		waitLogs = 0;
		talked.clear();
		shopMob = null;
		checkTowns();
		badMobs.clear();
		mobHP.clear();
		floorEvents.setLength(0);
		lastHeroHP = Dungeon.hero.HP;
		ankhsBefore = Dungeon.hero.belongings.getAllItems(Ankh.class).size();
		if (floorNumber >= Floors.path().size() && Floors.path().size() > 0) {
			AutoTest.log("JOGADOR chegou ao último andar " + floor);
		}
	}

	private static void writeFloor() {
		Hero h = Dungeon.hero;
		if (h.heroClass == HeroClass.SPECTRAL || h.heroClass == HeroClass.SUMMONER) event("poderes até aqui: " + powersUsed);
		int kills = Statistics.enemiesSlain - kills0;
		int xp = totalXp(h) - xp0;
		int turns = Math.round(clock() - turns0);
		long secs = (System.currentTimeMillis() - floorStartMs) / 1000;
		String build = judge == null ? "" : judge.build();
		if (h.heroClass == HeroClass.DUELIST) event("habilidades da arma até aqui: " + abilities);
		csv.append(h.heroClass).append(',').append(floorNumber).append(',').append(floor).append(',').append(Dungeon.depth).append(',')
				.append(h.lvl).append(',').append(h.HT).append(',').append(h.STR).append(',').append(turns).append(',').append(kills).append(',')
				.append(dealt).append(',').append(taken).append(',').append(deathsFloor).append(',').append(noFoodFloor).append(',').append(items).append(',')
				.append(Dungeon.gold).append(',').append(xp).append(',').append(secs).append(',').append(build).append(',')
				.append(floorEvents.toString().replace(',', ' ')).append('\n');
		AutoTest.log(String.format(Locale.ROOT, "JOGADOR andar=%d nome=%s nivel=%d vida=%d turnos=%d mortos=%d dado=%d tomado=%d mortes=%d itens=%d ouro=%d seg=%d",
				floorNumber, floor, h.lvl, h.HT, turns, kills, dealt, taken, deathsFloor, items, Dungeon.gold, secs));
		Gdx.files.absolute(dir + "/jogador_" + h.heroClass.name().toLowerCase(Locale.ROOT) + ".csv").writeString(csv.toString(), false, "UTF-8");
	}

	private static void finish(String why, String result) {
		// uma partida que travou no caminho nunca sai como normal, mesmo que tenha seguido até o fim
		if (hangs > 0 && (result.equals(DONE) || result.equals(DIED))) {
			result = HUNG;
			why = "travou " + hangs + " vezes, a primeira no " + firstHang;
		}
		AutoTest.log("JOGADOR resultado=" + result + " (" + why + ")");
		try {
			if (floor != null) writeFloor();
			lastLine(why);
		} catch (Throwable e) {
			// mochila estragada: o resultado já foi escrito, só faltam os números
			AutoTest.log("JOGADOR sem os números do fim: " + e);
		}
		AutoTest.finish();
	}

	private static void lastLine(String why) {
		Hero h = Dungeon.hero;
		AutoTest.log("JOGADOR fim (" + why + ") " + h.heroClass + " andar=" + floorNumber + " nivel=" + h.lvl + " mortes=" + deaths
				+ " primeira_morte_andar=" + firstDeath + " faltou_comida=" + noFood + " missoes=" + questsDone + "/" + questsTaken + " gastou=" + spent + " vendeu=" + earned + " tiros=" + shots + " habilidades=" + abilities + " cajado=" + staffShots + " sino=" + bells + " iscas=" + baits + " marcas=" + marks + " espirituais=" + spirits + " runa=" + runeUses + " desmontou=" + salvaged + " forjou=" + forged + " poderes=" + powersUsed.toString().replace(',', ';') + " alquimia=" + brews.toString().replace(',', ';') + " sem_tempo=" + noTimeBy.toString().replace(',', ';') + " portas=" + doorsOpened + " sementes=" + countOf(Dungeon.hero, com.qsr.customspd.plants.Plant.Seed.class) + " erros_do_robo=" + robotErrors + " minutos=" + (System.currentTimeMillis() - startMs) / 60000
				+ " build=" + (judge == null ? "" : judge.build()));
	}

	private static int bagCount;

	/** tudo o que carrega, também dentro das bolsas (sementes, poções, pergaminhos e varinhas ficam nelas) */
	private static ArrayList<Item> items(Hero hero) {
		ArrayList<Item> out = new ArrayList<>();
		addAll(hero.belongings.backpack, out);
		return out;
	}

	private static void addAll(com.qsr.customspd.items.bags.Bag bag, ArrayList<Item> out) {
		for (Item it : new ArrayList<>(bag.items)) {
			if (it instanceof com.qsr.customspd.items.bags.Bag) addAll((com.qsr.customspd.items.bags.Bag) it, out);
			else out.add(it);
		}
	}

	private static int bagSize(Hero h) {
		int n = 0;
		for (Item it : items(h)) n += it.quantity();
		return n;
	}

	/** dano dado e tomado: compara a vida de todo mundo a cada quadro */
	private static void track() {
		Hero h = Dungeon.hero;
		int bag = bagSize(h);
		if (bag > bagCount) items += bag - bagCount;
		bagCount = bag;
		if (h.HP < lastHeroHP) { taken += lastHeroHP - h.HP; hurtFrames = 0; } else hurtFrames++;
		lastHeroHP = h.HP;
		HashSet<Integer> alive = new HashSet<>();
		for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) { // cópia: a thread dos atores mexe na lista ao mesmo tempo
			if (m.alignment != Char.Alignment.ENEMY) continue;
			alive.add(m.id());
			Integer before = mobHP.get(m.id());
			if (before != null && m.HP < before) dealt += before - m.HP;
			mobHP.put(m.id(), m.HP);
		}
		for (Integer id : new ArrayList<>(mobHP.keySet())) {
			if (!alive.contains(id)) {
				dealt += Math.max(0, mobHP.get(id)); //morreu com o resto da vida
				mobHP.remove(id);
			}
		}
	}

	/** o que pode ter matado: vizinhos (até invisíveis), gases no lugar, efeitos de dano */
	private static String why(Hero hero) {
		StringBuilder b = new StringBuilder();
		for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) { // cópia: a thread dos atores mexe na lista ao mesmo tempo
			if (Dungeon.level.distance(hero.pos, m.pos) <= 2) b.append(m.getClass().getSimpleName()).append(m.invisible > 0 ? "(invisível)" : "").append(' ');
		}
		for (com.qsr.customspd.actors.blobs.Blob blob : new java.util.ArrayList<>(Dungeon.level.blobs.values())) {
			if (blob != null && blob.volume > 0 && blob.cur != null && blob.cur[hero.pos] > 0) b.append("gás:").append(blob.getClass().getSimpleName()).append(' ');
		}
		for (Buff x : hero.buffs()) {
			String n = x.getClass().getSimpleName();
			if (!n.contains("Charger") && !n.equals("Regeneration") && !n.equals("Hunger") && !n.equals("Recharge") && !n.equals("PowerCore")
					&& !n.equals("State") && !n.equals("Luck") && !n.equals("Sorcery") && !n.equals("QuestState") && !n.equals("AnkhInvulnerability")) b.append(n).append(' ');
		}
		Hunger h = hero.buff(Hunger.class);
		if (h != null && h.isStarving()) b.append("FOME ");
		b.append("chão:").append(Dungeon.level.map[hero.pos]);
		return b.toString().trim();
	}

	private static int ankhsBefore, noFoodFloor, noFood;

	/** gás, fogo, ácido... no lugar */
	private static boolean harmful(int cell) {
		for (com.qsr.customspd.actors.blobs.Blob blob : new java.util.ArrayList<>(Dungeon.level.blobs.values())) {
			if (blob == null || blob.volume <= 0 || blob.cur == null || blob.cur[cell] <= 0) continue;
			String n = blob.getClass().getSimpleName();
			if (n.contains("Gas") || n.contains("Fire") || n.contains("Inferno") || n.contains("Blizzard") || n.contains("Electric")
					|| n.contains("Acid") || n.contains("Puddle") || n.contains("Freez") || n.contains("Miasma") || n.contains("Corros")) return true;
		}
		return false;
	}

	/** a casa mais perto sem gás nem fogo */
	private static Integer safeCell(Hero hero) {
		boolean[] pass = known();
		PathFinder.buildDistanceMap(hero.pos, pass, 12);
		Integer best = null;
		int bestD = Integer.MAX_VALUE;
		for (int i = 0; i < pass.length; i++) {
			int d = PathFinder.distance[i];
			if (!pass[i] || d >= bestD || d == Integer.MAX_VALUE || i == hero.pos || harmful(i)) continue;
			best = i;
			bestD = d;
		}
		return best;
	}

	private static boolean hurtingBuff(Hero hero) {
		for (Buff x : hero.buffs()) if (x.type == Buff.buffType.NEGATIVE) return true;
		return false;
	}

	/** JAMES_RENASCE=perto volta ao jeito antigo: revive com pouca vida ao lado de quem o matou */
	private static final boolean REBORN = !"perto".equals(System.getenv("JAMES_RENASCE"));
	private static boolean reborn;

	/** morreu: recomeça na entrada do andar com a vida cheia, como quem volta a jogar, e não insiste no item que o matou.
	 *  Em arena fechada fica onde está, só com a vida cheia. */
	private static void rebirth(Hero hero) {
		hero.HP = lastHeroHP = hero.HT;
		if ("pegar item".equals(lastDoing)) ignore.add(lastTarget);
		int cell = Dungeon.level.entrance();
		if (Dungeon.level.locked || Dungeon.level instanceof com.qsr.customspd.levels.BossFloor || cell < 0) return;
		if (Actor.findChar(cell) != null) {
			int free = -1;
			for (int o : PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[cell + o] && Actor.findChar(cell + o) == null) free = cell + o;
			if (free < 0) return;
			cell = free;
		}
		com.qsr.customspd.items.scrolls.ScrollOfTeleportation.teleportToLocation(hero, cell);
		hero.spendAndNext(1f);
	}

	private static void giveAnkh() {
		Ankh a = new Ankh();
		a.bless();
		a.identify();
		if (!a.collect(Dungeon.hero.belongings.backpack)) Dungeon.hero.belongings.backpack.items.add(a);
		bagCount = bagSize(Dungeon.hero);
	}

	private static int totalXp(Hero h) {
		int sum = h.exp;
		for (int l = 1; l < h.lvl; l++) sum += Hero.maxExp(l);
		return sum;
	}

	/** mapa do andar em texto para o log (quando trava): # parede, . chão, Z placa, < > escada, @ herói */
	private static void dumpMap() {
		try {
			com.qsr.customspd.levels.Level lv = Dungeon.level;
			int w = lv.width(), h = lv.height();
			AutoTest.log("MAPA andar " + floorNumber + " (" + w + "x" + h + ") herói em " + Dungeon.hero.pos);
			if (lv instanceof com.qsr.customspd.levels.BossFloor) {
				com.qsr.customspd.levels.BossFloor f = (com.qsr.customspd.levels.BossFloor) lv;
				StringBuilder d = new StringBuilder("andar de chefe " + f.kind + " estado=" + f.state + " porta=" + f.door() + (f.door() >= 0 ? " terreno=" + lv.map[f.door()] : "")
						+ " chaves=" + com.qsr.customspd.journal.Notes.keyCount(new com.qsr.customspd.items.keys.IronKey(Dungeon.levelName)) + " montes:");
				for (com.qsr.customspd.items.Heap p : lv.heaps.valueList()) d.append(' ').append(p.pos).append(p.type);
				for (com.qsr.customspd.items.Heap p : lv.heaps.valueList()) for (com.qsr.customspd.items.Item i : p.items) d.append(' ').append(p.pos).append(i.getClass().getSimpleName());
				d.append(" bichos:");
				for (Mob m : lv.mobs.toArray(new Mob[0])) d.append(' ').append(m.pos).append(m.getClass().getSimpleName()).append(m.isAlive() ? "" : "(morto)");
				AutoTest.log(d.toString());
			}
			// existe caminho de verdade até a saída (sem contar o que o robô viu)? separa robô perdido de jogador preso
			int out = exitCell();
			if (out >= 0) {
				boolean[] open = lv.passable.clone(), secret = new boolean[lv.length()], any = new boolean[lv.length()];
				for (int c = 0; c < lv.length(); c++) {
					int t = lv.map[c];
					if (lv.avoid[c] && !lv.solid[c]) open[c] = true;
					secret[c] = open[c] || t == com.qsr.customspd.levels.Terrain.SECRET_DOOR;
					any[c] = secret[c] || t == com.qsr.customspd.levels.Terrain.LOCKED_DOOR
							|| t == com.qsr.customspd.levels.Terrain.CRYSTAL_DOOR || t == com.qsr.customspd.levels.Terrain.BARRICADE;
				}
				PathFinder.buildDistanceMap(out, open);
				boolean free = PathFinder.distance[Dungeon.hero.pos] != Integer.MAX_VALUE;
				PathFinder.buildDistanceMap(out, secret);
				boolean search = PathFinder.distance[Dungeon.hero.pos] != Integer.MAX_VALUE;
				PathFinder.buildDistanceMap(out, any);
				boolean behind = PathFinder.distance[Dungeon.hero.pos] != Integer.MAX_VALUE;
				StringBuilder d = new StringBuilder("CAMINHO até a saída " + out + ": " + (free ? "livre" : search ? "atrás de porta secreta" : behind ? "ATRÁS DE PORTA TRANCADA" : "NÃO EXISTE")
						+ ", herói em " + Dungeon.hero.pos + " raiz=" + Dungeon.hero.rooted + ", em volta:");
				for (int o : PathFinder.NEIGHBOURS8) {
					Char ch = Actor.findChar(Dungeon.hero.pos + o);
					if (ch != null) d.append(' ').append(ch.getClass().getSimpleName()).append('/').append(ch.alignment);
				}
				AutoTest.log(d.toString());
			}
			for (int y = 0; y < h; y++) {
				StringBuilder sb = new StringBuilder();
				for (int x = 0; x < w; x++) {
					int c = x + y * w, t = lv.map[c];
					char ch;
					if (c == Dungeon.hero.pos) ch = '@';
					else if (t == com.qsr.customspd.levels.Terrain.EXIT) ch = '>';
					else if (t == com.qsr.customspd.levels.Terrain.ENTRANCE) ch = '<';
					else if (t == com.qsr.customspd.levels.Terrain.SIGN) ch = 'Z';
					else if (lv.solid[c]) ch = '#';
					else if (lv.passable[c]) ch = '.';
					else ch = '?';
					sb.append(ch);
				}
				AutoTest.log(sb.toString());
			}
		} catch (Exception e) {
			AutoTest.log("MAPA falhou: " + e);
		}
	}

	/** JAMES_ARMA=Weapons$IceKatana: joga o trecho com esta arma do jogo, na melhoria da que o herói guardado tinha, e não a troca por outra */
	private static final String ARM = System.getenv("JAMES_ARMA") == null || System.getenv("JAMES_ARMA").isEmpty() ? null : System.getenv("JAMES_ARMA");
	private static boolean armed = ARM == null;

	private static boolean chosenArm(Object weapon) {
		return ARM != null && weapon != null && weapon.getClass().getName().endsWith("." + ARM);
	}

	private static void arm(Hero hero) {
		if (armed) return;
		armed = true;
		try {
			MeleeWeapon w = (MeleeWeapon) Class.forName("com.qsr.customspd.james." + ARM).getDeclaredConstructor().newInstance();
			w.identify();
			Item old = (Item) hero.belongings.weapon;
			w.upgrade(old == null ? 0 : old.trueLevel());
			hero.belongings.weapon = w;
			w.activate(hero);
			event("começa com a arma escolhida " + w.name() + " +" + w.trueLevel());
		} catch (Exception e) {
			event("ERRO na arma escolhida: " + e);
		}
	}

	private static KindOfWeapon lastWeapon, lost;

	/** guarda qual arma a armadilha de desarmar jogou longe */
	private static void watchWeapon(Hero hero) {
		arm(hero);
		KindOfWeapon now = hero.belongings.weapon;
		if (now == null && lastWeapon != null && !hero.belongings.contains((Item) lastWeapon)) lost = lastWeapon;
		lastWeapon = now;
	}

	/** antes de deixar o andar: pega de volta a arma que a armadilha jogou longe, como um jogador iria buscar */
	private static void fetchWeapon(Hero hero) {
		if (lost == null) return;
		Item w = (Item) lost;
		lost = null;
		for (Heap h : new ArrayList<>(Dungeon.level.heaps.valueList())) {
			if (!h.items.contains(w)) continue;
			h.items.remove(w);
			if (h.items.isEmpty()) h.destroy();
			if (!w.collect()) Dungeon.level.drop(w, hero.pos);
			event("buscou a arma que a armadilha tirou: " + w.name());
			return;
		}
	}

	private static void stuck(String why) {
		stuckEvents++;
		if (Dungeon.hero.isAlive()) fetchWeapon(Dungeon.hero);
		event("PULOU O ANDAR (" + why + "): vai para o próximo");
		dumpMap();
		Hero hero = Dungeon.hero;
		hero.curAction = null;
		floorDecisions = 0;
		samePos = 0;
		try {
			String next = nextFloor();
			if (next == null) {
				finish("acabaram os andares", DONE);
				return;
			}
			com.qsr.customspd.levels.Level.beforeTransition();
			InterlevelScene.mode = InterlevelScene.Mode.RETURN;
			InterlevelScene.returnLevel = next;
			InterlevelScene.returnPos = -1;
			Game.switchScene(InterlevelScene.class);
		} catch (Throwable e) {
			event("não conseguiu descer: " + e);
		}
	}

	/** o próximo andar do caminho principal (depois do mais fundo já visitado) */
	private static String nextFloor() {
		java.util.List<String> path = Floors.path();
		int n = Math.max(floorNumber, deepest);
		return n < path.size() ? path.get(n) : null;
	}

	private static int deepest;

	/** a escada que leva ao próximo andar do caminho principal */
	private static int exitCell() {
		String next = nextFloor();
		com.qsr.customspd.levels.features.LevelTransition t = next == null ? null
				: Dungeon.level.getTransition(com.qsr.customspd.levels.features.LevelTransition.Type.REGULAR_EXIT, next);
		if (t == null || t.type != com.qsr.customspd.levels.features.LevelTransition.Type.REGULAR_EXIT) return -1;
		return t.cell();
	}

	// ---------- itens (não gasta turno, exceto comer e beber) ----------

	private static final java.util.Set<Item> refused = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Item, Boolean>());
	private static Item pending;
	private static int pendingQty;
	/** arma ou armadura trocada por outra melhor, com o nível que tinha */
	private static final java.util.IdentityHashMap<Item, Integer> swapped = new java.util.IdentityHashMap<>();

	/** usa um item; se no quadro seguinte ele continuar igual na mochila, o jogo recusou: não tenta mais */
	private static boolean use(Hero hero, Item it, String action, String what) {
		if (refused.contains(it)) return false;
		event(what);
		pending = it;
		pendingQty = it.quantity();
		// a Campeã (Duelista) abre uma janela perguntando em qual mão: o robô põe na principal, senão ficava sem arma
		if (EquipableItem.AC_EQUIP.equals(action) && it instanceof KindOfWeapon && hero.subClass == com.qsr.customspd.actors.hero.HeroSubClass.CHAMPION) ((KindOfWeapon) it).doEquip(hero);
		else it.execute(hero, action);
		return true;
	}

	private static boolean maintenance(Hero hero) {
		if (pending != null) {
			if (items(hero).contains(pending) && pending.quantity() == pendingQty) {
				refused.add(pending);
				event("o jogo não deixou usar " + pending.name());
			}
			pending = null;
		}
		ArrayList<Item> bag = items(hero);
		for (Item it : bag) {
			if (!it.isIdentified()) {
				try { it.identify(); } catch (Throwable ignored) {}
			}
		}
		// mochila quase cheia: larga o que não usa (armas, armaduras e arremessos sobrando)
		if (hero.belongings.backpack.items.size() >= hero.belongings.backpack.capacity() - 1) {
			Item worst = null;
			for (Item it : bag) {
				if (it.isEquipped(hero) || it.unique || chosenArm(it)) continue;
				//a armadilha de desarmar tirou a arma da mão: ele não larga nenhuma até pegar uma de volta
				if (hero.belongings.weapon == null && it instanceof MeleeWeapon) continue;
				if (it instanceof MeleeWeapon || it instanceof Armor || (it instanceof MissileWeapon && it != judge.missile)) {
					if (worst == null || it.value() < worst.value()) worst = it;
				}
			}
			if (worst != null) {
				worst.detachAll(hero.belongings.backpack);
				Dungeon.level.drop(worst, hero.pos);
				ignore.add(hero.pos);
				event("mochila cheia: largou " + worst.name());
				return false;
			}
		}
		// andar escuro (salões do final): acende uma tocha, como qualquer jogador; sem ela só enxerga de 2 a 5 casas
		if (Dungeon.level.viewDistance < com.qsr.customspd.actors.buffs.Light.DISTANCE && hero.buff(com.qsr.customspd.actors.buffs.Light.class) == null) {
			for (Item it : bag) {
				if (it instanceof com.qsr.customspd.items.Torch && use(hero, it, com.qsr.customspd.items.Torch.AC_LIGHT, "acendeu uma tocha")) return true;
			}
		}
		// comer
		Hunger hunger = hero.buff(Hunger.class);
		if (hunger != null && hunger.hunger() >= Hunger.HUNGRY) {
			for (Item it : bag) {
				if (it instanceof Food && use(hero, it, Food.AC_EAT, "comeu " + it.name())) return true;
			}
			if (hunger.isStarving()) {
				//acabou a comida: o teste dá uma ração e anota (senão a fome mata sem parar e esconde o resto)
				noFood++;
				noFoodFloor++;
				event("FALTOU COMIDA (ganhou uma ração)");
				if (noFoodFloor <= 3) {
					StringBuilder b = new StringBuilder("mochila (" + hero.belongings.backpack.items.size() + "/" + hero.belongings.backpack.capacity() + "):");
					for (Item x : hero.belongings.backpack.items) b.append(' ').append(x.getClass().getSimpleName()).append(x instanceof Bag ? "(" + ((Bag) x).items.size() + ")" : "");
					event(b.toString() + " fome=" + hunger.hunger());
				}
				if (!new com.qsr.customspd.items.food.Food().collect(hero.belongings.backpack)) {
					hunger.satisfy(new com.qsr.customspd.items.food.Food().energy);
					event("mochila cheia: comeu a ração na hora");
				}
				bagCount = bagSize(hero);
				return false;
			}
		}
		// mapa do andar e tirar maldição
		for (Item it : bag) {
			if (it instanceof com.qsr.customspd.items.scrolls.ScrollOfMagicMapping && floorDecisions < 5
					&& use(hero, it, com.qsr.customspd.items.scrolls.Scroll.AC_READ, "leu Mapeamento")) return true;
			if (it instanceof com.qsr.customspd.items.scrolls.ScrollOfRemoveCurse && cursedGear(hero)
					&& use(hero, it, com.qsr.customspd.items.scrolls.Scroll.AC_READ, "leu Remover Maldição")) return true;
		}
		// beber força e experiência na hora
		for (Item it : bag) {
			if ((it instanceof PotionOfStrength || it instanceof PotionOfExperience) && use(hero, it, Potion.AC_DRINK, "bebeu " + it.name())) return true;
		}
		// Alquimista: sem inimigo por perto, cuida do alambique
		if (BotAlquimista.is(hero) && nearestEnemy(hero) == null) {
			String did = BotAlquimista.tend(hero);
			if (did != null) return used(did);
		}
		// melhorias: arma ou armadura, a que estiver mais atrás
		for (Item it : bag) {
			if (it instanceof ScrollOfUpgrade) {
				it.detach(hero.belongings.backpack);
				Item w = hero.belongings.weapon instanceof Item ? (Item) hero.belongings.weapon : null;
				Armor a = hero.belongings.armor;
				// quem luta de longe melhora o arco ou a besta, e não a arma de reserva
				SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
				if (bow != null) w = bow;
				if (BotAlquimista.is(hero)) w = com.qsr.customspd.james.Alchemist.alembic(hero); // o alambique é a arma dele
				Item target = a == null || (w != null && w.trueLevel() <= a.trueLevel()) ? w : a;
				if (target == null) target = a;
				// Druida: só a foice e a armadura; com o estilingue na divisão ela morria mais (docs/notas/equilibrio.md)
				// arma ou armadura amaldiçoada não sai do corpo: uma melhoria solta, e vem antes das outras
				Item held = hero.belongings.weapon instanceof Item ? (Item) hero.belongings.weapon : null;
				if (held != null && held.cursed) target = held;
				else if (a != null && a.cursed) target = a;
				if (target != null) {
					target.upgrade();
					event("melhorou " + target.name() + " para +" + target.trueLevel());
				}
				return false;
			}
		}
		// equipamento melhor
		for (Item it : bag) {
			if (it.cursed || refused.contains(it) || BotAlquimista.heavy(hero, it)) continue;
			// já saiu do corpo e continua igual: não volta (a nota varia um pouco e ele trocava sem parar, no meio da luta)
			Integer left = swapped.get(it);
			if (left != null && it.trueLevel() <= left && (it instanceof Armor ? hero.belongings.armor != null : hero.belongings.weapon != null)) continue;
			if (it instanceof MeleeWeapon || it instanceof SpiritBow) {
				KindOfWeapon now = hero.belongings.weapon;
				// a besta na mão atira até em quem encosta: o Besteiro não a larga
				if (now instanceof SpiritBow && hero.heroClass == HeroClass.ARCHER) continue;
				if (ARM != null && now != null && (chosenArm(now) || !chosenArm(it))) continue;
				if (now != null && ((Item) now).cursed) continue; //amaldiçoada: o jogo não deixa trocar
				if (now == null || judge.weaponScore((KindOfWeapon) it) > judge.weaponScore(now) * 1.1f) {
					if (now != null) swapped.put((Item) now, ((Item) now).trueLevel());
					if (use(hero, it, EquipableItem.AC_EQUIP, "trocou de arma: " + (now == null ? "nada" : ((Item) now).name()) + " -> " + it.name() + " +" + it.level())) return true;
				}
			} else if (it instanceof Armor) {
				Armor now = hero.belongings.armor;
				if (now == null || judge.armorScore((Armor) it) > judge.armorScore(now) + 0.5f) {
					if (now != null) swapped.put(now, now.trueLevel());
					if (use(hero, it, EquipableItem.AC_EQUIP, "trocou de armadura: " + (now == null ? "nada" : now.name()) + " -> " + it.name() + " +" + it.level())) return true;
				}
			} else if (it instanceof com.qsr.customspd.items.artifacts.Artifact && hero.belongings.artifact == null) {
				if (use(hero, it, EquipableItem.AC_EQUIP, "colocou o artefato " + it.name())) return true;
			} else if (it instanceof Ring) {
				if (hero.belongings.ring == null || hero.belongings.misc == null) {
					if (use(hero, it, EquipableItem.AC_EQUIP, "colocou " + it.name())) return true;
				}
			}
		}
		return false;
	}

	// ---------- luta ----------

	private static Mob nearestEnemy(Hero hero) {
		Mob best = null;
		int bestD = Integer.MAX_VALUE;
		for (Mob m : new java.util.ArrayList<>(Dungeon.level.mobs)) { // cópia: a thread dos atores mexe na lista ao mesmo tempo
			if (m.alignment != Char.Alignment.ENEMY || !m.isAlive() || m.invisible > 0) continue;
			// no trono ele não sente dano: a luta é com os súditos
			if (m instanceof com.qsr.customspd.actors.mobs.DwarfKing && m.isInvulnerable(hero.getClass())) continue;
			if (hero.fieldOfView == null || m.pos < 0 || m.pos >= hero.fieldOfView.length || !hero.fieldOfView[m.pos]) continue;
			int d = Dungeon.level.distance(hero.pos, m.pos);
			boolean aim = d == 1 || inShot(hero, m, d);
			// quem ele não alcança a pé volta a valer quando entra na mira do arco, da besta ou do estilingue
			if (badMobs.contains(m.id()) && !aim) continue;
			// a Sentinela percebe inimigos atrás da parede: não vai atrás deles, segue o caminho até eles aparecerem
			if (!aim && com.qsr.customspd.james.Besteiro.sentinela(hero) && !open(hero.pos, m.pos)) continue;
			if (d < bestD) { bestD = d; best = m; }
		}
		return best;
	}

	/** nada de sólido no meio do caminho */
	private static boolean open(int from, int to) {
		return new com.qsr.customspd.mechanics.Ballistica(from, to, com.qsr.customspd.mechanics.Ballistica.STOP_TARGET | com.qsr.customspd.mechanics.Ballistica.STOP_SOLID).collisionPos == to;
	}

	/** dá para acertar daqui com o arco, a besta ou o estilingue */
	private static boolean inShot(Hero hero, Mob m, int d) {
		if (com.qsr.customspd.james.MetaForm.current(hero) >= 0) return false;
		if (BotAlquimista.is(hero)) return BotAlquimista.reach(hero, m);
		if (hero.belongings.getItem(SpiritBow.class) == null
				&& (hero.belongings.getItem(com.qsr.customspd.james.Slingshot.class) == null || d > com.qsr.customspd.james.Slingshot.range(hero))) return false;
		return new com.qsr.customspd.mechanics.Ballistica(hero.pos, m.pos, com.qsr.customspd.mechanics.Ballistica.PROJECTILE).collisionPos == m.pos;
	}

	private static void fight(Hero hero, Mob enemy) {
		// cura quando a vida está baixa
		if (hero.HP < hero.HT * 0.35f) {
			for (Item it : items(hero)) {
				if (it instanceof PotionOfHealing && use(hero, it, Potion.AC_DRINK, "bebeu Poção de Cura com " + hero.HP + "/" + hero.HT + " contra " + enemy.name())) return;
			}
		}
		boolean alchemist = BotAlquimista.is(hero);
		if (alchemist && hero.HP < hero.HT * 0.35f && BotAlquimista.heal(hero) && used("beber cura do alambique")) return;
		int d = Dungeon.level.distance(hero.pos, enemy.pos);
		ArrayList<Item> bag = items(hero);
		boolean strong = enemy.properties().contains(Char.Property.BOSS) || enemy.properties().contains(Char.Property.MINIBOSS)
				|| enemy.HP > 4 * Math.max(1, alchemist ? BotAlquimista.acid(hero) : hero.damageRoll());
		// apuro: vida baixa e sem cura
		if (hero.HP < hero.HT * 0.3f) {
			for (Item it : bag) {
				if (it instanceof com.qsr.customspd.items.scrolls.ScrollOfTeleportation && use(hero, it, com.qsr.customspd.items.scrolls.Scroll.AC_READ, "leu Teleporte para fugir de " + enemy.name())) return;
				if (it instanceof com.qsr.customspd.items.potions.PotionOfInvisibility && use(hero, it, Potion.AC_DRINK, "bebeu Invisibilidade para fugir de " + enemy.name())) return;
				if (d <= 2 && (it instanceof com.qsr.customspd.items.scrolls.ScrollOfTerror || it instanceof com.qsr.customspd.items.scrolls.ScrollOfLullaby)
						&& use(hero, it, com.qsr.customspd.items.scrolls.Scroll.AC_READ, "leu " + it.name() + " contra " + enemy.name())) return;
			}
		}
		// poderes (energia do livro): usa quando tem
		if (bell(hero)) return;
		if (alchemist) {
			String did = BotAlquimista.fight(hero, enemy, enemiesNear(enemy.pos, 2), strong, true);
			if (did != null && used(did)) return;
		}
		if (hero.heroClass == HeroClass.ARCHER ? archer(hero, enemy, d, strong) : hero.heroClass == HeroClass.DRUID ? druid(hero, enemy, d, strong) : power(hero, enemy, strong)) return;
		// inimigo forte: poções de arremesso e pergaminhos de luta
		if (strong) {
			for (Item it : bag) {
				if (d >= 2 && (it instanceof com.qsr.customspd.items.potions.PotionOfLiquidFlame || it instanceof com.qsr.customspd.items.potions.PotionOfToxicGas
						|| it instanceof com.qsr.customspd.items.potions.PotionOfFrost || it instanceof com.qsr.customspd.items.potions.PotionOfParalyticGas)) {
					event("jogou " + it.name() + " em " + enemy.name());
					it.cast(hero, enemy.pos);
					return;
				}
				if ((it instanceof com.qsr.customspd.items.scrolls.ScrollOfMirrorImage || it instanceof com.qsr.customspd.items.scrolls.ScrollOfRetribution
						|| it instanceof com.qsr.customspd.items.potions.PotionOfHaste)
						&& use(hero, it, it instanceof Potion ? Potion.AC_DRINK : com.qsr.customspd.items.scrolls.Scroll.AC_READ, "usou " + it.name() + " contra " + enemy.name())) return;
			}
		}
		if (duelistAbility(hero, enemy, d)) return;
		if (huntressAction(hero)) return;
		// quina no caminho: o tiro nem sai do lugar, então anda até o inimigo em vez de ficar parado
		boolean clear = new com.qsr.customspd.mechanics.Ballistica(hero.pos, enemy.pos, com.qsr.customspd.mechanics.Ballistica.PROJECTILE).collisionPos != hero.pos;
		if (d > 1 && clear) {
			// varinhas
			for (Item it : items(hero)) {
				if (it instanceof Wand && ((Wand) it).curCharges > 0 && zap((Wand) it, hero, enemy.pos)) return;
			}
			// o Cajado do Mago e do Invocador também atira
			com.qsr.customspd.items.weapon.melee.MagesStaff staff = hero.belongings.weapon instanceof com.qsr.customspd.items.weapon.melee.MagesStaff
					? (com.qsr.customspd.items.weapon.melee.MagesStaff) hero.belongings.weapon : hero.belongings.getItem(com.qsr.customspd.items.weapon.melee.MagesStaff.class);
			if (staff != null && staff.heldWand() != null && staff.heldWand().curCharges > 0 && zap(staff.heldWand(), hero, enemy.pos)) {
				if (++staffShots == 1) event("atirou com o cajado pela primeira vez");
				return;
			}
			// arco, besta ou estilingue, que não gastam munição
			if (shoot(hero, enemy, d)) return;
			// arma de arremesso
			for (Item it : items(hero)) {
				if (it instanceof MissileWeapon) {
					it.cast(hero, enemy.pos);
					return;
				}
			}
		}
		// Druida: encostado, a pedrinha acerta metade das vezes; ainda assim vale se bater mais que a arma da mão
		if (hero.heroClass == HeroClass.DRUID && d == 1 && pebble(hero) * 0.5f > judge.weaponScore(hero.belongings.weapon) && shoot(hero, enemy, d)) return;
		// Alquimista: o frasco ácido, de longe ou encostado
		if (alchemist && (d > 1 || BotAlquimista.acid(hero) > judge.weaponScore(hero.belongings.weapon)) && BotAlquimista.throwAcid(hero, enemy)) {
			used("frasco ácido");
			return;
		}
		// com o arco na mão, tocar no inimigo encostado também atira
		if (hero.belongings.weapon instanceof SpiritBow && shoot(hero, enemy, d)) return;
		go(hero, enemy.pos);
	}

	private static int shots, abilities, staffShots, bells;

	/** Invocador: chama o companheiro do Sino dos Pactos quando ele não está vivo e há carga */
	private static boolean bell(Hero hero) {
		if (!(hero.belongings.artifact instanceof com.qsr.customspd.james.Treasure.PactBell)) return false;
		for (Mob m : new ArrayList<>(Dungeon.level.mobs)) if (m instanceof com.qsr.customspd.james.Servant.Companion && m.isAlive()) return false;
		if (!hero.belongings.artifact.actions(hero).contains("POWER")) return false;
		float before = clock();
		hero.belongings.artifact.execute(hero, "POWER");
		// sem carga ou sem lugar o turno não passa: segue a luta
		if (hero.ready && clock() == before && Actor.isActing(hero)) return false;
		if (++bells == 1) event("chamou o companheiro do Sino pela primeira vez");
		return true;
	}

	/** o tiro comum da Caçadora, do Besteiro e da Druida, como tocar no inimigo com ele na mira */
	private static boolean shoot(Hero hero, Mob enemy, int d) {
		if (com.qsr.customspd.james.MetaForm.blocks(hero)) return false;
		if (new com.qsr.customspd.mechanics.Ballistica(hero.pos, enemy.pos, com.qsr.customspd.mechanics.Ballistica.PROJECTILE).collisionPos != enemy.pos) return false;
		SpiritBow bow = hero.belongings.weapon instanceof SpiritBow ? (SpiritBow) hero.belongings.weapon : hero.belongings.getItem(SpiritBow.class);
		com.qsr.customspd.james.Slingshot sling = hero.belongings.getItem(com.qsr.customspd.james.Slingshot.class);
		if (bow != null) bow.knockArrow().cast(hero, enemy.pos);
		else if (sling != null && d <= com.qsr.customspd.james.Slingshot.range(hero)) {
			Item.curUser = hero;
			sling.new Pebble().cast(hero, enemy.pos);
		} else return false;
		if (++shots == 1) event("atirou com " + (bow != null ? bow.name() : sling.name()) + " pela primeira vez");
		return true;
	}

	/** Duelista: a habilidade da arma, quando há carga */
	private static boolean duelistAbility(Hero hero, Mob enemy, int d) {
		if (hero.heroClass != HeroClass.DUELIST || !(hero.belongings.weapon instanceof MeleeWeapon)) return false;
		MeleeWeapon w = (MeleeWeapon) hero.belongings.weapon;
		MeleeWeapon.Charger charger = hero.buff(MeleeWeapon.Charger.class);
		// o florete e as katanas avançam em quem está a 2 casas; as outras armas pedem o inimigo encostado
		boolean lunge = w instanceof com.qsr.customspd.items.weapon.melee.Rapier || w instanceof com.qsr.customspd.items.weapon.melee.Katana
				|| w instanceof com.qsr.customspd.james.Weapons.IceKatana;
		if (d != (lunge ? 2 : 1)) return false;
		if (charger == null || charger.charges < w.abilityChargeUse(hero, enemy) || decisions - abilityLast < 3) return false;
		abilityLast = decisions;
		w.execute(hero, MeleeWeapon.AC_ABILITY);
		if (!GameScene.isCellSelecting()) {
			if (!hero.ready) abilities++; //o furtivo das adagas não pede alvo e já gasta o turno
			return !hero.ready;
		}
		GameScene.handleCell(enemy.pos);
		if (GameScene.isCellSelecting()) GameScene.cancelCellSelector();
		if (++abilities == 1) event("usou a habilidade da arma pela primeira vez");
		return true;
	}

	private static int marks, spirits;

	/** Caçadora: o botão de ação. Marca do Atirador (depois de um arremesso) e Tiro Espiritual (a cada 5 flechas certas) */
	private static boolean huntressAction(Hero hero) {
		if (hero.heroClass != HeroClass.HUNTRESS) return false;
		com.qsr.customspd.actors.buffs.SnipersMark mark = hero.buff(com.qsr.customspd.actors.buffs.SnipersMark.class);
		if (mark != null) {
			mark.doAction();
			// sem linha de tiro a marca fica: segue a luta normal
			if (hero.buff(com.qsr.customspd.actors.buffs.SnipersMark.class) == null) {
				if (++marks == 1) event("usou a Marca do Atirador pela primeira vez");
				return true;
			}
		}
		com.qsr.customspd.james.SpiritFocus focus = hero.buff(com.qsr.customspd.james.SpiritFocus.class);
		if (focus == null || !focus.ready()) return false;
		focus.doAction();
		if (GameScene.isCellSelecting()) { // ninguém na linha de tiro
			GameScene.cancelCellSelector();
			return false;
		}
		if (++spirits == 1) event("usou o Tiro Espiritual pela primeira vez");
		return true;
	}

	/** o turno do herói andou, ou o golpe já começou */
	private static boolean acted(Hero hero, float before) {
		return !(hero.ready && clock() == before && Actor.isActing(hero));
	}

	/** conta o que o herói usou (sai na linha final, em poderes) */
	private static boolean used(String what) {
		Integer c = powersUsed.get(what);
		powersUsed.put(what, c == null ? 1 : c + 1);
		if (c == null) event("usou " + what + " pela primeira vez");
		return true;
	}

	/** o especial da classe, no botão de ação (cinco acertos carregam) */
	private static boolean special(Hero hero) {
		com.qsr.customspd.james.ClassSpecial s = hero.buff(com.qsr.customspd.james.ClassSpecial.class);
		if (s == null || !s.ready()) return false;
		float before = clock();
		s.doAction();
		return acted(hero, before) && used("especial");
	}

	/** um poder escolhido, com o alvo já dado */
	private static boolean cast(Hero hero, int p, int cell) {
		Fists book = Fists.of(hero);
		if (book == null || !Fists.unlocked(p) || !book.canPay(p)) return false;
		float before = clock();
		book.choose(hero, p);
		if (GameScene.isCellSelecting()) GameScene.handleCell(cell);
		if (GameScene.isCellSelecting()) GameScene.cancelCellSelector();
		return acted(hero, before) && used(Fists.title(p));
	}

	private static int enemiesNear(int cell, int reach) {
		int n = 0;
		for (Mob m : new ArrayList<>(Dungeon.level.mobs)) {
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos] && Dungeon.level.distance(cell, m.pos) <= reach) n++;
		}
		return n;
	}

	/** Besteiro: armadilha ou salto em quem encosta, Vigília e gelo contra os fortes, chuva nos grupos e o especial */
	private static boolean archer(Hero hero, Mob enemy, int d, boolean strong) {
		boolean vigil = hero.buff(com.qsr.customspd.james.Besteiro.Vigil.class) != null;
		if (d == 1) {
			// a Vigília acaba quando ele se mexe: só foge se estiver apanhando muito
			if (!vigil || hero.HP < hero.HT * 0.5f) {
				com.qsr.customspd.james.BearTrap trap = hero.buff(com.qsr.customspd.james.BearTrap.class);
				float before = clock();
				if (trap != null) {
					trap.doAction();
					if (acted(hero, before)) return used("armadilha");
				}
				if (cast(hero, 44, enemy.pos)) return true;
			}
			return special(hero);
		}
		boolean clear = new com.qsr.customspd.mechanics.Ballistica(hero.pos, enemy.pos, com.qsr.customspd.mechanics.Ballistica.PROJECTILE).collisionPos == enemy.pos;
		if (!clear) return false;
		if (special(hero)) return true;
		if (strong && !vigil && cast(hero, com.qsr.customspd.james.Besteiro.VIGILIA, hero.pos)) return true;
		if (enemiesNear(enemy.pos, 2) >= 3 && cast(hero, 36, enemy.pos)) return true;
		if (strong && d <= 4 && enemy.buff(com.qsr.customspd.actors.buffs.Frost.class) == null && enemy.buff(com.qsr.customspd.actors.buffs.Slow.class) == null
				&& cast(hero, 35, enemy.pos)) return true;
		return false;
	}

	/** dano médio de uma pedrinha do estilingue */
	private static float pebble(Hero hero) {
		com.qsr.customspd.james.Slingshot sling = hero.belongings.getItem(com.qsr.customspd.james.Slingshot.class);
		if (sling == null) return 0;
		float sum = 0;
		for (int i = 0; i < 20; i++) sum += sling.damageRoll(hero);
		return sum / 20f;
	}

	/** Druida: vira animal quando encostam nela, solta as abelhas e atira as sementes de ataque nos fortes */
	private static boolean druid(Hero hero, Mob enemy, int d, boolean strong) {
		Fists book = Fists.of(hero);
		int form = com.qsr.customspd.james.MetaForm.current(hero);
		int[] animals = com.qsr.customspd.james.MetaForm.POWERS;
		if (form >= 0) {
			// o especial do animal gasta metade da barra: usa no fim da forma ou no aperto
			boolean now = book != null && book.energy() >= com.qsr.customspd.james.MetaForm.SPECIAL && (book.energy() <= 70 || hero.HP < hero.HT * 0.5f);
			return now && d <= 2 && form != com.qsr.customspd.james.MetaForm.PASSARO && cast(hero, animals[form], enemy.pos);
		}
		if (d == 1 && (strong || hero.HP < hero.HT * 0.6f || enemiesNear(hero.pos, 1) > 1)) {
			if (cast(hero, animals[com.qsr.customspd.james.MetaForm.URSO], enemy.pos) || cast(hero, animals[com.qsr.customspd.james.MetaForm.LOBO], enemy.pos)) return true;
		}
		if (special(hero)) return true;
		com.qsr.customspd.james.Slingshot sling = hero.belongings.getItem(com.qsr.customspd.james.Slingshot.class);
		if (!strong || d < 2 || sling == null || d > com.qsr.customspd.james.Slingshot.range(hero)
				|| new com.qsr.customspd.mechanics.Ballistica(hero.pos, enemy.pos, com.qsr.customspd.mechanics.Ballistica.PROJECTILE).collisionPos != enemy.pos) return false;
		for (Item it : items(hero)) {
			// sementes que machucam ou prendem quem está longe
			if (!(it instanceof com.qsr.customspd.plants.Firebloom.Seed || it instanceof com.qsr.customspd.plants.Icecap.Seed || it instanceof com.qsr.customspd.plants.Sorrowmoss.Seed
					|| it instanceof com.qsr.customspd.plants.Stormvine.Seed || it instanceof com.qsr.customspd.plants.Blindweed.Seed)) continue;
			if (d < 3 && it instanceof com.qsr.customspd.plants.Firebloom.Seed) continue; // o fogo chega nela
			Item.curUser = hero;
			sling.shootAmmo(hero, it, enemy.pos);
			return used("semente no estilingue");
		}
		return false;
	}

	private static int abilityLast = -10;

	private static final HashMap<String, Integer> powersUsed = new HashMap<>();
	private static final HashMap<Integer, Integer> powerLast = new HashMap<>();

	private static boolean besideAlly(Mob enemy) {
		for (Mob m : Dungeon.level.mobs) if (m.alignment == Char.Alignment.ALLY && Dungeon.level.adjacent(m.pos, enemy.pos)) return true;
		return false;
	}

	/** Espectral: a névoa contra grupo ou inimigo forte; a katana nos fortes, e guarda energia para ela em vez de gastar nos poderes baratos */
	private static boolean spectral(Hero hero, Mob enemy, int p, boolean strong, Fists book) {
		if (p == Fists.FALL) return strong || enemiesNear(enemy.pos, 1) > 1;
		boolean mist = com.qsr.customspd.actors.blobs.Blob.volumeAt(hero.pos, com.qsr.customspd.james.FrostMist.class) > 0;
		if (p == Fists.MIST) return !mist && enemy.buff(com.qsr.customspd.actors.buffs.Frost.class) == null && Dungeon.level.distance(hero.pos, enemy.pos) <= 2 && (strong || enemiesNear(hero.pos, 2) > 1);
		int saving = Fists.unlocked(Fists.FALL) ? Fists.FALL : Fists.unlocked(Fists.MIST) ? Fists.MIST : -1;
		return saving < 0 || hero.HP < hero.HT * 0.4f || book.energy() >= 90;
	}

	/** usa um poder do livro, mirando no inimigo, como o jogador tocando no atalho */
	private static boolean power(Hero hero, Mob enemy, boolean strong) {
		Fists book = Fists.of(hero);
		int[] own = Fists.powersOf(hero.heroClass);
		if (book == null || own == null) return false;
		if (hero.heroClass == HeroClass.SPECTRAL) { //os da ponta da lista são os mais fortes
			own = own.clone();
			for (int i = 0, j = own.length - 1; i < j; i++, j--) { int t = own[i]; own[i] = own[j]; own[j] = t; }
		}
		boolean adjacent = Dungeon.level.adjacent(hero.pos, enemy.pos);
		for (int p : own) {
			if (p == 18 || p == Fists.SWAP || !Fists.unlocked(p) || !book.canPay(p)) continue;
			if (Fists.melee(p) && !adjacent) continue;
			if (hero.heroClass == HeroClass.SPECTRAL && !spectral(hero, enemy, p, strong, book)) continue;
			if (p == Fists.CHAIN && (adjacent || besideAlly(enemy))) continue; //já está preso na luta: não gasta a corrente
			if (!Fists.aims(p) && !adjacent && Dungeon.level.distance(hero.pos, enemy.pos) > 3) continue;
			// poderes sem alvo (invocar, escudo, aura): no máximo um a cada 25 decisões
			Integer last = powerLast.get(p);
			if (!Fists.aims(p) && last != null && decisions - last < 25) continue;
			powerLast.put(p, decisions);
			float before = clock();
			try {
				book.choose(hero, p);
				if (GameScene.isCellSelecting()) GameScene.handleCell(enemy.pos);
				if (GameScene.isCellSelecting()) GameScene.cancelCellSelector();
			} catch (Throwable e) {
				event("poder " + Fists.title(p) + " falhou: " + e);
				continue;
			}
			if (hero.ready && clock() == before && Actor.isActing(hero)) continue; // não saiu (alvo fora da vista, sem lugar): tenta outra coisa
			String n = Fists.title(p);
			Integer c = powersUsed.get(n);
			powersUsed.put(n, c == null ? 1 : c + 1);
			if (c == null) event("usou o poder " + n + " pela primeira vez");
			return true;
		}
		return false;
	}

	private static java.lang.reflect.Field zapper;

	private static boolean zap(Wand w, Hero hero, int cell) {
		try {
			if (zapper == null) {
				zapper = Wand.class.getDeclaredField("zapper");
				zapper.setAccessible(true);
			}
			Item.curUser = hero;
			Item.curItem = w;
			((com.qsr.customspd.scenes.CellSelector.Listener) zapper.get(null)).onSelect(cell);
			return true;
		} catch (Throwable e) {
			event("varinha falhou: " + e);
			return false;
		}
	}

	// ---------- andar pelo mapa ----------

	private static int swaps;

	/** a casa de um aliado encostado no herói e mais perto do destino do que ele, ou -1 */
	private static int allyInTheWay(Hero hero, int cell) {
		PathFinder.buildDistanceMap(cell, known());
		int mine = PathFinder.distance[hero.pos];
		if (mine == Integer.MAX_VALUE) return -1;
		for (int o : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + o;
			Char ch = Actor.findChar(c);
			if (ch instanceof com.qsr.customspd.actors.mobs.npcs.DirectableAlly && ch.alignment == Char.Alignment.ALLY
					&& !(ch instanceof com.qsr.customspd.james.PactCopy) && PathFinder.distance[c] < mine) return c;
		}
		return -1;
	}

	private static void go(Hero hero, int cell) {
		Integer n = tried.get(cell);
		tried.put(cell, n == null ? 1 : n + 1);
		if (n != null && n > 30) ignore.add(cell);
		if (cell == lastTarget && hero.pos == lastGoPos) {
			// um aliado parado na passagem: troca de lugar com ele, como o jogador tocando nele
			int ally = noMove >= 1 ? allyInTheWay(hero, cell) : -1;
			if (ally >= 0) {
				swaps++;
				if (swaps <= 3 || swaps % 50 == 0) event("trocou de lugar com um aliado na passagem (" + swaps + "ª vez)");
				noMove = 0;
				if (hero.handle(ally)) hero.next();
				return;
			}
			if (++noMove >= 4) {
				ignore.add(cell);
				noMove = 0;
			}
		} else noMove = 0;
		lastGoPos = hero.pos;
		lastTarget = cell;
		if (hero.handle(cell)) hero.next();
		else {
			if (fighting != null) { if (!Dungeon.level.adjacent(hero.pos, fighting.pos)) badMobs.add(fighting.id()); } else ignore.add(cell);
			hero.rest(false);
		}
	}

	private static int lastLvl, noTime, watchFrames, unstuck, waitLogs, hurtFrames;

	/** relógio do jogo ao vivo (Statistics.duration só anda quando o jogo acerta o tempo, nas trocas de andar) */
	private static float clock() {
		return Statistics.duration + Actor.now();
	}
	private static float watchTime = -1;
	private static long watchMs;
	private static float lastDuration = -1;

	/** JAMES_SUBCLASSE=1: joga com a segunda subclasse (Doppelgänger, por exemplo); 0 ou sem ela, com a primeira (0 também troca a do herói guardado) */
	private static final int SUBCLASS = "1".equals(System.getenv("JAMES_SUBCLASSE")) ? 1 : 0;

	/** o herói guardado já vem com a primeira subclasse: troca pela pedida e devolve os pontos dela e os da habilidade da armadura */
	private static void otherSubclass(Hero hero) {
		if (System.getenv("JAMES_SUBCLASSE") == null || HERO_FILE == null || hero.subClass == com.qsr.customspd.actors.hero.HeroSubClass.NONE) return;
		com.qsr.customspd.actors.hero.HeroSubClass to = hero.heroClass.subClasses()[SUBCLASS];
		if (hero.subClass == to) return;
		String old = "SC_" + hero.subClass.name();
		hero.talents.get(2).keySet().removeIf(t -> t.name().startsWith(old) || t.name().startsWith("AL_") && t != com.qsr.customspd.actors.hero.Talent.AL_BIG_ALEMBIC);
		hero.subClass = to;
		com.qsr.customspd.actors.hero.Talent.initSubclassTalents(hero);
		hero.armorAbility = null;
		if (hero.talents.size() > 3) hero.talents.get(3).clear();
		event("trocou a subclasse para " + to);
	}

	/** pontos de talento gastos na ordem (como um jogador apressado); subclasse no 12 e habilidade da armadura no 18 */
	private static void growUp(Hero hero) {
		try {
			otherSubclass(hero);
			if (hero.lvl >= 12 && hero.subClass == com.qsr.customspd.actors.hero.HeroSubClass.NONE && hero.heroClass.subClasses().length > 0) {
				hero.subClass = hero.heroClass.subClasses()[SUBCLASS];
				com.qsr.customspd.actors.hero.Talent.initSubclassTalents(hero);
				event("subclasse " + hero.subClass);
			}
			if (hero.lvl >= 18 && hero.armorAbility == null && hero.heroClass.armorAbilities().length > 0) {
				hero.armorAbility = hero.heroClass.armorAbilities()[0];
				com.qsr.customspd.actors.hero.Talent.initArmorTalents(hero);
			}
			//Druida: a faixa 4 vem do Bosque Escondido
			if (hero.lvl >= 18 && hero.heroClass == HeroClass.DRUID) com.qsr.customspd.james.Grove.state(hero).opened = true;
			if (hero.lvl >= 18 && com.qsr.customspd.james.Trials.of(hero.heroClass) != null) com.qsr.customspd.james.Trials.state(hero).done = true;
		} catch (Throwable e) {
			event("subclasse falhou: " + e);
		}
		for (int tier = 1; tier <= hero.talents.size(); tier++) {
			for (com.qsr.customspd.actors.hero.Talent t : new java.util.LinkedHashMap<>(hero.talents.get(tier - 1)).keySet()) {
				while (hero.talentPointsAvailable(tier) > 0 && hero.pointsInTalent(t) < t.maxPoints) {
					try {
						hero.upgradeTalent(t);
					} catch (Throwable e) {
						event("talento " + t + " falhou: " + e);
						break;
					}
				}
			}
		}
		hero.updateHT(false);
	}

	private static Mob fighting;
	private static int duelId, duel;
	private static long duelDealt, duelTaken;
	private static final HashSet<Integer> badMobs = new HashSet<>();
	private static int lastTarget = -1, lastGoPos = -1, noMove;
	private static String lastDoing = "";

	private static boolean[] known() {
		int len = Dungeon.level.length();
		boolean[] pass = new boolean[len];
		for (int i = 0; i < len; i++) {
			pass[i] = Dungeon.level.passable[i] && !Dungeon.level.avoid[i]
					&& (Dungeon.level.visited[i] || Dungeon.level.mapped[i]);
		}
		return pass;
	}

	/** o item mais perto (loja: só se der para pagar) */
	private static Integer heapTarget(Hero hero) {
		boolean[] pass = known();
		PathFinder.buildDistanceMap(hero.pos, pass);
		Integer best = null;
		int bestD = Integer.MAX_VALUE;
		for (Heap h : Dungeon.level.heaps.valueList()) {
			if (ignore.contains(h.pos) || h.isEmpty()) continue;
			if (!(Dungeon.level.visited[h.pos] || Dungeon.level.mapped[h.pos])) continue;
			if (h.type == Heap.Type.FOR_SALE) continue; //loja: a compra abre janela; fica para depois
			int d = PathFinder.distance[h.pos];
			if (d < bestD && d < Integer.MAX_VALUE) { bestD = d; best = h.pos; }
		}
		if (best != null && best == hero.pos) {
			//está em cima e não pegou (mochila cheia ou baú trancado): esquece
			ignore.add(best);
			return heapTarget(hero);
		}
		return best;
	}

	/** a casa conhecida mais perto que encosta em algo ainda não visto */
	/** como um jogador: pisa no capim alto perto dele para achar sementes (no máximo 12 moitas por andar, cada uma tentada uma vez) */
	private static Integer grass(Hero hero) {
		if (lastGrass >= Dungeon.level.length()) lastGrass = -1; //moita de outro andar
		if (lastGrass >= 0) {
			Integer n = tried.get(lastGrass);
			// chegou, o capim baixou, ou já tentou demais: essa moita acabou
			if (hero.pos == lastGrass || Dungeon.level.map[lastGrass] != com.qsr.customspd.levels.Terrain.HIGH_GRASS || (n != null && n > 8)) {
				grassDone.add(lastGrass);
				lastGrass = -1;
			} else {
				return lastGrass;
			}
		}
		if (grassDone.size() >= 12) return null;
		boolean[] pass = known();
		PathFinder.buildDistanceMap(hero.pos, pass);
		Integer best = null;
		int bestD = 7;
		for (int i = 0; i < Dungeon.level.length(); i++) {
			if (i == hero.pos || Dungeon.level.map[i] != com.qsr.customspd.levels.Terrain.HIGH_GRASS || ignore.contains(i) || grassDone.contains(i)) continue;
			int d = PathFinder.distance[i];
			if (d < bestD) { bestD = d; best = i; }
		}
		if (best != null) lastGrass = best;
		return best;
	}

	private static final HashSet<Integer> grassDone = new HashSet<>();
	private static int lastGrass = -1;

	private static Integer frontier(Hero hero) {
		boolean[] pass = known();
		PathFinder.buildDistanceMap(hero.pos, pass);
		int w = Dungeon.level.width(), len = Dungeon.level.length();
		Integer best = null;
		int bestD = Integer.MAX_VALUE;
		for (int i = 0; i < len; i++) {
			if (!pass[i] || ignore.contains(i)) continue;
			int d = PathFinder.distance[i];
			if (d >= bestD || d == Integer.MAX_VALUE) continue;
			boolean edge = false;
			for (int o : PathFinder.NEIGHBOURS8) {
				int c = i + o;
				if (c >= 0 && c < len && !Dungeon.level.visited[c] && !Dungeon.level.mapped[c]
						&& (Dungeon.level.passable[c] || Dungeon.level.avoid[c] || Dungeon.level.secret[c] || !Dungeon.level.solid[c])) {
					edge = true;
					break;
				}
			}
			if (edge && i != hero.pos) { bestD = d; best = i; }
		}
		return best;
	}
}
