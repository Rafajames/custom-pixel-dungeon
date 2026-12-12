package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Guard;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Spinner;
import com.qsr.customspd.actors.mobs.Wraith;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Splash;
import com.qsr.customspd.actors.blobs.Web;
import com.qsr.customspd.items.keys.IronKey;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * Uma tarefa diferente antes de cada resgate (aprovado pelo James em 12/12/2026):
 * Eila: matar as 3 aranhas que vigiam a teia. Cadoc: matar o carcereiro e abrir a porta trancada da cela com a chave de ferro.
 * Ronan: quebrar o gelo com 5 golpes (o barulho chama os monstros) ou derreter com fogo encostado.
 * Ysolde: quebrar os 3 cristais de runa espalhados pelo andar. Tam: matar as 4 sombras em volta dele.
 */
public class RescueTasks {

	public static final int ICE_HITS = 5;
	static final String[] TASK = {
			"Três aranhas vigiam a teia.",
			"A cela está trancada. O carcereiro anda por este andar com a chave de ferro.",
			"O gelo é grosso: precisa de " + ICE_HITS + " golpes, ou de fogo encostado nele.",
			"A barreira de luz é ligada a três cristais de runa espalhados pelo andar.",
			"Sombras rondam Tam e não deixam ninguém chegar perto.",
	};

	/** na primeira visita ao andar: põe os vigias em volta da pessoa presa */
	static void setUp(Level level, Story.Captive c, int heroPos) {
		switch (c.who()) {
			case Story.EILA:
				//teia de verdade (a mesma das aranhas) em cima dela
				Blob.seed(c.pos, WEB, Web.class, level);
				for (int i = 0; i < 3; i++) place(level, new WebSpider(), c.pos, 2, 4, heroPos);
				break;
			case Story.CADOC: {
				//cela de parede de verdade com porta trancada embaixo; a chave de ferro fica com o carcereiro
				int w = level.width();
				for (int n : PathFinder.NEIGHBOURS8) Level.set(c.pos + n, n == w ? Terrain.LOCKED_DOOR : Terrain.WALL, level);
				place(level, new Jailer(), c.pos, 8, 30, heroPos);
				break;
			}
			case Story.YSOLDE:
				for (int i = 0; i < 3; i++) place(level, new RuneCrystal(), c.pos, 5 + i * 3, 30, heroPos);
				break;
			case Story.TAM:
				for (int i = 0; i < 4; i++) {
					Wraith w = new TamShadow();
					w.adjustStats(Dungeon.scalingDepth());
					place(level, w, c.pos, 1, 3, heroPos);
				}
				break;
		}
	}

	private static void place(Level level, Mob m, int center, int from, int to, int heroPos) {
		int cell = -1;
		//espalhado: tenta casas sorteadas na faixa de distância, depois a primeira livre
		for (int t = 0; t < 300 && cell < 0; t++) {
			int c = Random.Int(level.length());
			int d = level.distance(c, center);
			if (d >= from && d <= to && free(level, c, heroPos)) cell = c;
		}
		if (cell < 0) cell = Place.near(level, center, from, to, c -> free(level, c, heroPos));
		if (cell < 0) return;
		m.pos = cell;
		if (m instanceof WebSpider || m instanceof TamShadow) m.state = m.WANDERING;
		level.mobs.add(m);
	}

	static final int WEB = 1000000;

	/** a cela de Cadoc precisa de chão livre em volta (raio 2), longe das escadas e armadilhas */
	static boolean fits(Level level, int who, int cell) {
		if (who != Story.CADOC) return true;
		int w = level.width(), x = cell % w, y = cell / w;
		if (x < 3 || y < 3 || x > w - 4 || y > level.height() - 4) return false;
		for (int dy = -2; dy <= 2; dy++) for (int dx = -2; dx <= 2; dx++) {
			int c = cell + dx + dy * w;
			if (!level.passable[c] || level.solid[c] || level.pit[c] || level.traps.get(c) != null
					|| level.getTransition(c) != null || level.heaps.get(c) != null || level.findMob(c) != null) return false;
		}
		return true;
	}

	/** solta a pessoa: tira a teia de Eila */
	static void release(Story.Captive c) {
		if (c.who() == Story.EILA && Dungeon.level != null) {
			Blob web = Dungeon.level.blobs.get(Web.class);
			if (web != null && web.cur != null) web.clear(c.pos);
		}
	}

	private static boolean free(Level level, int cell, int heroPos) {
		if (!Place.roomy(level, cell, heroPos) || level.distance(cell, heroPos) < 4) return false;
		for (Mob m : level.mobs) if (m.pos == cell) return false;
		return true;
	}

	static int alive(Class<? extends Mob> type) {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (type.isInstance(m) && m.isAlive()) n++;
		return n;
	}

	/** texto do botão da janela */
	static String action(Story.Captive c) {
		if (c.who() == Story.RONAN && c.ice < ICE_HITS) return "Bater no gelo (" + c.ice + "/" + ICE_HITS + ")";
		return Story.ACTION[c.who()];
	}

	/** true se já dá para soltar a pessoa; senão faz a parte da tarefa que cabe agora ou mostra o que falta */
	static boolean ready(Story.Captive c, Hero hero) {
		switch (c.who()) {
			case Story.EILA: {
				int n = alive(WebSpider.class);
				if (n == 0) return true;
				hint("As aranhas não deixam você chegar na teia. Ainda " + (n == 1 ? "falta 1 aranha." : "faltam " + n + " aranhas."));
				return false;
			}
			case Story.CADOC:
				return true; //a porta trancada já é a tarefa
			case Story.RONAN:
				if (c.ice >= ICE_HITS) return true;
				if (fireNear(c.pos)) {
					c.melt();
					return true;
				}
				c.ice++;
				hero.sprite.turnTo(hero.pos, c.pos);
				Splash.at(c.pos, 0xCCEEFF, 8);
				Camera.main.shake(1, 0.15f);
				Sample.INSTANCE.play(com.qsr.customspd.Assets.Sounds.SHATTER, 0.6f, Random.Float(0.9f, 1.2f));
				//o barulho ecoa: os monstros do andar vêm ver
				for (Mob m : Dungeon.level.mobs) if (m.alignment == Char.Alignment.ENEMY) m.beckon(hero.pos);
				if (c.ice >= ICE_HITS) {
					c.melt();
					return true;
				}
				GLog.w("O gelo racha (" + c.ice + "/" + ICE_HITS + "). O barulho ecoa pelo andar...");
				hero.spendAndNext(1f);
				return false;
			case Story.YSOLDE: {
				int n = alive(RuneCrystal.class);
				if (n == 0) return true;
				hint("A barreira ainda está ligada. " + (n == 1 ? "Falta quebrar 1 cristal de runa" : "Faltam " + n + " cristais de runa") + " neste andar.");
				return false;
			}
			default: {
				int n = alive(TamShadow.class);
				if (n == 0) return true;
				hint("As sombras ainda rondam Tam. Mate todas primeiro.");
				return false;
			}
		}
	}

	private static void hint(String text) {
		GLog.w(text);
		GameScene.show(new WndMessage(text));
	}

	static boolean fireNear(int pos) {
		Blob fire = Dungeon.level.blobs.get(Fire.class);
		if (fire == null || fire.volume <= 0) return false;
		if (fire.cur[pos] > 0) return true;
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = pos + n;
			if (c >= 0 && c < fire.cur.length && fire.cur[c] > 0) return true;
		}
		return false;
	}

	// ---------- os vigias

	/** aranha que vigia a teia de Eila (mais fraca que a das cavernas: é o andar 10) */
	public static class WebSpider extends Spinner {
		{
			HP = HT = 22;
			defenseSkill = 6;
			EXP = 4;
			maxLvl = 10;
		}
		@Override public String name() { return "Aranha tecelã"; }
		@Override public String description() { return "Ela teceu a teia em volta de Eila e não deixa ninguém chegar perto."; }
		@Override public int damageRoll() { return Random.NormalIntRange(2, 6); }
		@Override public int attackSkill(Char target) { return 12; }
		@Override public int drRoll() { return Random.NormalIntRange(0, 2); }
		@Override
		public void die(Object cause) {
			super.die(cause);
			int left = alive(WebSpider.class);
			if (left == 0) GLog.p("A última aranha caiu. Agora dá para cortar a teia de Eila.");
		}
	}

	/** carcereiro: anda pelo andar e deixa cair a chave da cela de Cadoc */
	public static class Jailer extends Guard {
		{
			lootChance = 0;
		}
		@Override public String name() { return "Carcereiro"; }
		@Override public String description() { return "O guarda que trancou o monge. A chave da cela balança no cinto dele."; }
		@Override
		public void die(Object cause) {
			super.die(cause);
			if (Dungeon.level == null) return;
			int cell = Dungeon.level.pit[pos] || !Dungeon.level.passable[pos] ? Dungeon.hero.pos : pos;
			Dungeon.level.drop(new IronKey(Dungeon.levelName), cell).sprite.drop();
			GLog.p("O carcereiro deixou cair uma chave de ferro. Deve ser a da cela.");
		}
	}

	/** cristal que alimenta a barreira de Ysolde: não anda nem ataca, só aguenta pancada */
	public static class RuneCrystal extends Mob {
		{
			spriteClass = RuneCrystalSprite.class;
			HP = HT = 40;
			defenseSkill = 0;
			EXP = 3;
			maxLvl = 30;
			alignment = Alignment.ENEMY;
			state = PASSIVE;
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
		}
		@Override public String name() { return "Cristal de runa"; }
		@Override public String description() { return "Um cristal cheio de runas. Um fio de luz sai dele e vai até a barreira de Ysolde."; }
		@Override protected boolean act() { spend(TICK); return true; }
		@Override protected Char chooseEnemy() { return null; }
		@Override public void beckon(int cell) {}
		@Override public boolean reset() { return true; }
		@Override
		public void die(Object cause) {
			super.die(cause);
			int left = alive(RuneCrystal.class);
			if (left > 0) GLog.i("O cristal se parte. Ainda " + (left == 1 ? "falta 1." : "faltam " + left + "."));
			else {
				GLog.p("O último cristal se partiu. A barreira em volta de Ysolde se apagou!");
				for (Mob m : Dungeon.level.mobs) if (m instanceof Story.Captive && m.sprite != null) {
					m.sprite.resetColor();
					uncover(m.sprite);
				}
			}
		}
	}

	public static class RuneCrystalSprite extends FixedSprite {
		public RuneCrystalSprite() { super(GeneralAsset.JAMES_CRYSTAL, 1f); }
		@Override public void link(Char ch) { super.link(ch); hardlight(0.8f, 0.5f, 1.2f); }
	}

	/** sombras que atacam Tam */
	public static class TamShadow extends Wraith {
		{
			HP = HT = 30;
			EXP = 6;
		}
		@Override public String name() { return "Sombra do amuleto"; }
		@Override public String description() { return "Um pedaço da sombra do amuleto. Ela ronda Tam esperando ele parar de respirar."; }
		@Override
		public void die(Object cause) {
			super.die(cause);
			if (alive(TamShadow.class) == 0) GLog.p("A última sombra se desfez. Corra até Tam!");
		}
	}

	// ---------- desenhos do próprio jogo junto da pessoa presa: gelo (andar de gelo), círculo de runas e poça de sangue

	public static class Overlay extends Image {
		private final CharSprite owner;
		private final boolean floor;
		Overlay(CharSprite owner, GeneralAsset asset, boolean floor) {
			super(Asset.getAssetFilePath(asset));
			this.owner = owner;
			this.floor = floor;
		}
		@Override
		public void update() {
			super.update();
			if (owner.parent == null || !owner.alive || owner.ch == null) {
				killAndErase();
				return;
			}
			visible = owner.visible;
			PointF p = DungeonTilemap.tileToWorld(owner.ch.pos);
			x = p.x + (DungeonTilemap.SIZE - width) / 2f;
			y = floor ? p.y + (DungeonTilemap.SIZE - height) / 2f + 2 : p.y + DungeonTilemap.SIZE - height;
		}
	}

	/** bloco de gelo por cima (o mesmo gelo que a varinha de gelo deixa no chão) */
	static void ice(CharSprite s) {
		if (s.parent == null) return;
		Overlay o = new Overlay(s, GeneralAsset.JAMES_ICE, false);
		o.frame(0, 0, 16, 16);
		o.alpha(0.7f);
		s.parent.add(o);
	}

	/** desenho no chão, por baixo da figura */
	static Overlay under(CharSprite s, GeneralAsset asset) {
		if (s.parent == null) return null;
		Overlay o = new Overlay(s, asset, true);
		s.parent.addToBack(o);
		return o;
	}

	static void uncover(CharSprite s) {
		if (s.parent == null) return;
		for (com.watabou.noosa.Gizmo g : s.parent.snapshot()) if (g instanceof Overlay && ((Overlay) g).owner == s) ((Overlay) g).killAndErase();
	}
}
