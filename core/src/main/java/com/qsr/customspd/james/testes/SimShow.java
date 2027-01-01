package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.GamesInProgress;
import com.qsr.customspd.SPDSettings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Sim;
import com.qsr.customspd.james.WndSim;
import com.qsr.customspd.james.WndSimList;
import com.qsr.customspd.james.boss.BossMob;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.TitleScene;
import com.qsr.customspd.ui.Button;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndSettings;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;

import java.util.ArrayList;

/**
 * Sala de simulação (james/Sim). JAMES_VITRINE=sala: passeia pelos menus como o James faria, em pé, e grava os quadros.
 * JAMES_VITRINE=sala_tudo: confere cada personagem, cada inimigo da lista e cada chefe na arena, com alguns turnos de luta,
 * e que sair, voltar e morrer na sala não mexem no jogo normal.
 */
public class SimShow {

	private static final String WHAT = System.getenv("JAMES_VITRINE") == null ? "" : System.getenv("JAMES_VITRINE");
	private static final boolean ALL = WHAT.startsWith("sala_tudo");
	/** sala_tudo1 a 4: heróis, metade dos inimigos, outra metade, chefes; sem número, tudo */
	private static final String PART = ALL ? WHAT.substring(9) : "";
	private static boolean part(String p) { return PART.isEmpty() || PART.equals(p); }
	public static final boolean ON = ALL || WHAT.equals("sala") || StrikeShow.ON || NewsShow.ON;

	interface Step { void run() throws Exception; }
	interface Until { boolean ok(); }

	private static class Entry {
		final String name; final Step step; final Until until; final int after;
		Entry(String name, Step step, Until until, int after) { this.name = name; this.step = step; this.until = until; this.after = after; }
	}

	private static ArrayList<Entry> steps;
	private static int at = 0, wait = 0, rest = 0, shots = 0, ticks = 0, fails = 0, turnsLeft = 0;
	private static boolean ran = false;
	static boolean film = false;
	private static String dir;

	static void add(String name, Step step, Until until, int after) { steps.add(new Entry(name, step, until, after)); }

	static boolean inRoom() {
		return Game.scene() instanceof GameScene && Sim.on() && Dungeon.hero != null && Dungeon.hero.ready && Dungeon.level != null;
	}

	static void windows() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static Window top() {
		Window w = null;
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) w = (Window) g;
		return w;
	}

	static void need(boolean ok, String what) {
		if (!ok) fails++;
		AutoTest.log((ok ? "OK" : "FALHA") + " sala: " + what);
	}

	private static void photo(String name) {
		Pixmap p = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), p, 6, true);
		p.dispose();
	}

	/** abre uma janela, espera assentar e fotografa */
	private static void window(String name, Step open) {
		add("janela " + name, open, () -> top() != null, 25);
		add("foto " + name, () -> photo("sala_" + name), () -> true, film ? 35 : 15);
	}

	private static Window inner(String name) throws Exception {
		for (Class<?> c : WndSim.class.getDeclaredClasses()) {
			if (!c.getSimpleName().equals(name)) continue;
			java.lang.reflect.Constructor<?> k = c.getDeclaredConstructors()[0];
			k.setAccessible(true);
			return (Window) k.newInstance();
		}
		throw new IllegalArgumentException(name);
	}

	private static void pick(Window w, Object value) throws Exception {
		java.lang.reflect.Method m = w.getClass().getDeclaredMethod("pick", Object.class);
		m.setAccessible(true);
		m.invoke(w, value);
	}

	private static int seen = 0;
	private static float lastTurn = -1;

	/** o herói luta sozinho por n turnos (ataca o mais perto) */
	private static void fight(String name, int turns) {
		add(name, () -> { turnsLeft = turns; }, () -> {
			if (!inRoom()) return false;
			Hero h = Dungeon.hero;
			if (turnsLeft <= 0 || Sim.over()) {
				if (boss() != null) AutoTest.log("sala: " + name + " herói em " + h.pos + ", chefe em " + boss().pos + " visto " + Dungeon.level.heroFOV[boss().pos] + " desenho " + (boss().sprite == null ? null : boss().sprite.visible + " " + boss().sprite.x + "," + boss().sprite.y) + " estado " + boss().state.getClass().getSimpleName() + " turno " + com.qsr.customspd.actors.Actor.now() + " faltam " + turnsLeft);
				return true;
			}
			if (h.curAction != null) return false;
			turnsLeft--;
			Mob near = null;
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m.alignment != com.qsr.customspd.actors.Char.Alignment.ENEMY || !m.isAlive() || !Dungeon.level.heroFOV[m.pos]) continue;
				if (near == null || Dungeon.level.distance(h.pos, m.pos) < Dungeon.level.distance(h.pos, near.pos)) near = m;
			}
			if (near != null && h.handle(near.pos)) h.next(); else h.rest(false);
			return false;
		}, 5);
	}

	static void say(String text) {
		Gdx.files.absolute(dir + "/legenda.txt").writeString(shots + "|" + text + "\n", true, "UTF-8");
	}

	/** o passeio inteiro num filme só, com legendas */
	private static void preview() {
		add("título", () -> Game.switchScene(TitleScene.class), () -> Game.scene() instanceof TitleScene, 30);
		add("em pé", () -> Gdx.graphics.setWindowedMode(432, 768), () -> Gdx.graphics.getWidth() == 432, 60);
		add("filmar", () -> { film = true; Game.fixedStep = 1 / 30f; say("Modo James, na tela inicial"); }, () -> true, 5);
		window("01_ajustes", () -> {
			WndSettings.last_index = 5;
			Game.scene().addToFront(new WndSettings());
		});
		add("entrar", () -> { say("A sala: chão, água, mato e quartos com porta"); Sim.enter(); }, SimShow::inRoom, 50);
		add("foto", () -> photo("sala_02_sala"), () -> true, 20);
		window("03_menu", () -> { say("Botão Sala: tudo num menu só"); GameScene.show(new WndSim()); });
		window("04_classes", () -> { say("Escolha o herói e a subclasse"); windows(); GameScene.show(inner("Classes")); });
		add("personagem", () -> { windows(); Sim.enter(HeroClass.WARRIOR, HeroSubClass.GLADIATOR, 20, 22); }, SimShow::inRoom, 10);
		add("pronto", () -> { 
			com.qsr.customspd.items.weapon.melee.Greatsword g = new com.qsr.customspd.items.weapon.melee.Greatsword();
			g.identify();
			Dungeon.hero.belongings.weapon = g;
			Sim.setStrength(20);
			Sim.setLevel(30);
			Sim.setUpgrade(g, 8);
			Sim.setUpgrade(Sim.armor(), 15);
			Sim.fillTalents();
			Sim.heal();
		 }, () -> true, 25);
		window("05_heroi", () -> { say("Nível, força, arma, armadura e talentos"); GameScene.show(inner("HeroPage")); });
		window("06_itens", () -> { say("Qualquer item, com a melhoria que quiser"); windows(); GameScene.show(inner("Categories")); });
		window("07_inimigos", () -> { say("Escolha os inimigos e quantos de cada vez"); windows(); GameScene.show(inner("Enemies")); });
		add("inimigos", () -> { Window w = top(); pick(w, "Monk"); pick(w, "Warlock"); pick(w, "Ghoul"); }, () -> true, 30);
		add("lutar", () -> { windows(); say("A luta, com o contador de dano"); }, () -> true, 20);
		fight("luta", 16);
		add("foto", () -> photo("sala_08_luta"), () -> true, 25);
		window("09_chefes", () -> { windows(); say("Os 27 chefes, cada um na arena dele"); GameScene.show(inner("BossList")); });
		add("arena", () -> { windows(); Sim.setArena("dragaov"); }, () -> inRoom() && boss() != null, 60);
		add("sem aviso", SimShow::windows, () -> true, 10);
		fight("luta com o chefe", 14);
		add("foto", () -> photo("sala_10_arena"), () -> true, 15);
		window("11_caiu", () -> { windows(); say("Se cair, é só repetir: ninguém perde nada"); Dungeon.hero.die(new Object()); });
		add("andar", () -> { windows(); say("Mude o andar: muda a força e o cenário"); Sim.setFloor(90); Sim.setArena(null); }, SimShow::inRoom, 60);
		add("foto", () -> photo("sala_12_andar90"), () -> true, 30);
	}

	private static Mob boss() {
		if (Dungeon.level != null) for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (com.qsr.customspd.actors.Char.hasProp(m, com.qsr.customspd.actors.Char.Property.BOSS) || m instanceof BossMob) return m;
		}
		return null;
	}

	private static int hp;

	private static void everything() {
		add("título", () -> Game.switchScene(TitleScene.class), () -> Game.scene() instanceof TitleScene, 10);
		if (part("1")) for (HeroClass c : HeroClass.values()) for (HeroSubClass s : c.subClasses()) {
			add("herói " + s, () -> Sim.enter(c, s, 45, 60), SimShow::inRoom, 10);
			add("conferir " + s, () -> {
				Hero h = Dungeon.hero;
				Sim.readyForFloor();
				Sim.fillTalents();
				Sim.resetTalents();
				Sim.setLevel(5);
				int low = h.HT;
				Sim.setLevel(40);
				need(h.heroClass == c && h.subClass == s && h.lvl == 40 && h.HT > low && Dungeon.floorNumber() == 60, c + " " + s + " nível " + h.lvl + " vida " + h.HT + " força " + h.STR
						+ " arma " + (Sim.weapon() == null ? "-" : Sim.weapon().title()) + " armadura " + (Sim.armor() == null ? "-" : Sim.armor().title()));
				Sim.fillTalents();
				Sim.add("Gnoll", 2);
			}, () -> true, 5);
			fight("luta " + s, 4);
		}
		add("inimigos", () -> Sim.enter(HeroClass.WARRIOR, HeroSubClass.NONE, 30, 30), SimShow::inRoom, 10);
		add("sem dano", () -> { Cheats.set(Cheats.GOD, true); lista(); }, () -> true, 1);
		add("limpar", () -> Sim.setArena(null), SimShow::inRoom, 5);
		add("golpe", () -> { Cheats.set(Cheats.GOD, false); Dungeon.hero.HP = Dungeon.hero.HT; Sim.add("Rat", 1); hp = Dungeon.hero.HT; Dungeon.hero.die(new Object()); }, () -> top() != null, 5);
		add("morte", () -> {
			need(Dungeon.hero.isAlive() && Dungeon.hero.HP == hp && Sim.over(), "o herói caiu e voltou");
			windows();
			need(!Sim.over(), "a luta segue depois da janela");
			Cheats.set(Cheats.GOD, true);
		}, () -> true, 5);
	}

	/** cada inimigo entra e luta alguns turnos; depois, os chefes; por fim, sair e voltar */
	private static void lista() {
		ArrayList<Entry> tail = new ArrayList<>(steps.subList(at + 1, steps.size()));
		while (steps.size() > at + 1) steps.remove(steps.size() - 1);
		ArrayList<String> kinds = Sim.kinds();
		int half = kinds.size() / 16 * 8, from = PART.equals("3") ? half : 0, to = PART.equals("2") ? half : kinds.size();
		if (part("2") || part("3")) for (int i = from; i < to; i += 8) {
			final java.util.List<String> group = kinds.subList(i, Math.min(to, i + 8));
			add("grupo " + group, () -> {
				for (String k : group) {
					int before = Sim.foes();
					Mob m = Sim.create(k);
					if (m == null) { need(false, "inimigo sem classe: " + k); continue; }
					m.sprite();
					Sim.add(k, 1);
					if (Sim.foes() <= before) need(false, "inimigo não entrou: " + k + " " + m.alignment);
					else seen++;
				}
			}, () -> true, 3);
			fight("turnos com " + group, 12);
			add("limpar", () -> Sim.setArena(null), SimShow::inRoom, 3);
		}
		if (part("2") || part("3")) add("contagem", () -> need(seen == to - from, "inimigos da lista: " + seen + " de " + (to - from)), () -> true, 1);
		if (part("4")) for (String id : Sim.bosses().keySet()) {
			boolean own = java.util.Arrays.asList("goo", "tengu", "dm300", "rei", "yog").contains(id);
			add("chefe " + id, () -> Sim.setArena(id), () -> inRoom() && (own || boss() != null), 15);
			add("conferir " + id, () -> { windows(); need(own || boss() != null, "chefe " + id + ": " + (boss() == null ? "espera o herói achar" : boss().name() + " com " + boss().HP + " de vida")); }, () -> true, 1);
			fight("turnos com " + id, 12);
		}
		add("sala de novo", () -> { windows(); Sim.setArena(null); }, SimShow::inRoom, 5);
		add("sair", () -> { windows(); Sim.add("Rat", 3); Sim.quit(); }, () -> Game.scene() instanceof TitleScene, 10);
		add("fora", () -> need(!Sim.on() && !Cheats.god() && GamesInProgress.checkAll().isEmpty(), "fora da sala as opções são as do jogo e a lista de partidas está vazia"), () -> true, 1);
		add("voltar", Sim::enter, SimShow::inRoom, 10);
		add("igual", () -> need(Sim.foes() == 3 && Cheats.god() && Dungeon.floorNumber() == 30, "a sala voltou como estava: " + Sim.foes() + " inimigos"), () -> true, 1);
		steps.addAll(tail);
	}

	public static void frame(String d) {
		dir = d;
		if (steps == null) {
			steps = new ArrayList<>();
			SPDSettings.intro(false);
			if (ALL || StrikeShow.ALL) Game.fixedStep = 1 / 12f;
			else {
				SPDSettings.interfaceSize(0);
			}
			for (int i = 0; i < Cheats.KEYS.length; i++) if (i < 7) Cheats.set(i, false);
			if (NewsShow.ON) NewsShow.script(); else if (StrikeShow.ON) StrikeShow.script(); else if (ALL) everything(); else preview();
		}
		if (film && (++ticks % 2 == 0 || StrikeShow.ON)) photo(String.format("sala_v_%04d", shots++));
		if (at >= steps.size()) {
			need(fails == 0, "fim, " + fails + " falha(s)");
			AutoTest.finish();
			at = Integer.MIN_VALUE;
			return;
		}
		if (at < 0) return;
		Entry e = steps.get(at);
		if (rest > 0) { rest--; return; }
		if (!ran) {
			ran = true;
			wait = 0;
			try {
				e.step.run();
			} catch (Throwable t) {
				need(false, e.name + ": " + t + (t.getCause() == null ? "" : " causa " + t.getCause()) + " em " + java.util.Arrays.toString(java.util.Arrays.copyOf((t.getCause() == null ? t : t.getCause()).getStackTrace(), 5)));
			}
			return;
		}
		boolean done = e.until.ok();
		if (!done && ++wait > 900) {
			need(false, e.name + ": não terminou, faltam " + turnsLeft + ", cena " + Game.scene().getClass().getSimpleName() + (Dungeon.hero == null ? "" : " pronto " + Dungeon.hero.ready + " paralisado " + Dungeon.hero.paralysed + " ação " + Dungeon.hero.curAction + " vez de " + com.qsr.customspd.actors.Actor.processing() + " efeitos " + Dungeon.hero.buffs()) + " janela " + top());
			done = true;
		}
		if (done) {
			rest = e.after;
			ran = false;
			at++;
		}
	}
}
