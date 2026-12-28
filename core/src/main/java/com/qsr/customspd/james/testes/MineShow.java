package com.qsr.customspd.james.testes;

import com.qsr.customspd.actors.mobs.FungalCore;
import com.qsr.customspd.actors.mobs.FungalSentry;
import com.qsr.customspd.actors.mobs.FungalSpinner;
import com.qsr.customspd.levels.FungiMiningLevel;
import com.qsr.customspd.actors.mobs.GnollGeomancer;
import com.qsr.customspd.actors.mobs.GnollGuard;
import com.qsr.customspd.actors.mobs.GnollSapper;
import com.qsr.customspd.james.Towns;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.CrystalGuardian;
import com.qsr.customspd.actors.mobs.CrystalSpire;
import com.qsr.customspd.actors.mobs.CrystalWisp;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.quest.DarkGold;
import com.qsr.customspd.items.quest.Pickaxe;
import com.qsr.customspd.james.Mines;
import com.qsr.customspd.james.Villager;
import com.qsr.customspd.james.WndMineRewards;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

/**
 * Prévia das minas (teste automático com JAMES_VITRINE=mina, a dos cristais, mina_gnoll ou mina_fungo): a conversa com o Ferreiro, o alçapão na
 * floresta, a mina (cavar rocha, tirar ouro, quebrar cristais, guardião, cristal gigante), a saída e a entrega com
 * as recompensas. Tudo pelos caminhos do jogo (tocar na casa); o herói só é levado de uma cena à outra.
 * Câmera parada em cada cena, um quadro a cada 3.
 */
public class MineShow {

	private static final boolean GNOLL = "mina_gnoll".equals(System.getenv("JAMES_VITRINE"));
	private static final boolean FUNGI = "mina_fungo".equals(System.getenv("JAMES_VITRINE"));
	public static final boolean ON = GNOLL || FUNGI || "mina".equals(System.getenv("JAMES_VITRINE"));
	private static final Mines.Kind MINE = GNOLL ? Mines.Kind.GNOLL : FUNGI ? Mines.Kind.FUNGI : Mines.Kind.CRYSTAL;
	private static final String TOWN = GNOLL ? "CarnDubh" : FUNGI ? "CaerRhew" : "Town";

	private static int phase = 0, here = 0, total = 0, shots = 0, step = 0, target = -1, dir = 0, since = 0;
	private static boolean started = false;
	private static String out;
	private static Mob foe;

	public static boolean busy() {
		return ON && started;
	}

	public static void frame(String d) {
		out = d;
		started = true;
		Game.fixedStep = 1 / 30f;
		if (++total > 20000) {
			fail("tempo esgotado na etapa " + phase);
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null || Dungeon.hero == null) return;
		Hero hero = Dungeon.hero;
		hero.HP = hero.HT;
		here++;
		since++;
		try {
			switch (phase) {
				case 0: smith(hero); break;
				case 1: hatch(hero); break;
				case 2: if (FUNGI) grove(hero); else if (GNOLL) cavedIn(hero); else rock(hero); break;
				case 3: gold(hero); break;
				case 4: if (FUNGI) sentry(hero); else if (GNOLL) trap(hero); else crystals(hero); break;
				case 5: if (GNOLL) sapper(hero); else wisp(hero); break;
				case 6: if (FUNGI) nodes(hero); else if (GNOLL) next(null); else guardian(hero); break;
				case 7: if (FUNGI) core(hero); else if (GNOLL) geomancer(hero); else spire(hero); break;
				case 8: leave(hero); break;
				case 9: back(hero); break;
				case 10: deliver(hero); break;
				default:
					Game.fixedStep = 0;
					HeroSprite.followCamera = true;
					AutoTest.log("OK previa mina (" + shots + " quadros)");
					AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa mina etapa " + phase + ": " + e);
			for (int i = 0; i < Math.min(8, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			phase = 99;
		}
		if (Mines.here() || (phase == 1 && step > 0)) hideUi();
		if (phase < 11 && total % 3 == 0) capture(String.format("mina_v_%04d", shots++));
	}

	private static void fail(String why) {
		AutoTest.log("FALHA previa mina: " + why);
		phase = 99;
	}

	private static void next(String caption) {
		phase++;
		here = step = since = 0;
		target = -1;
		foe = null;
		if (caption != null) caption(caption);
	}

	private static void go(String level) {
		closeAll();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = level;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}

	// ---------------- cenas ----------------

	private static boolean smith(Mob m) {
		return GNOLL || FUNGI ? m instanceof Towns.TownFolk && ((Towns.TownFolk) m).folk().name.startsWith(GNOLL ? "Goban" : "Eithne") : m instanceof Villager.Smith;
	}

	private static void smith(Hero hero) {
		if (step == 0) {
			if (!TOWN.equals(Dungeon.levelName)) {
				if (here == 2) go(TOWN);
				return;
			}
			step = 1;
			here = 0;
		}
		if (here == 20) {
			//o andar 57 pede um herói crescido
			while (FUNGI && hero.lvl < 24) hero.earnExp(hero.maxExp() - hero.exp, MineShow.class);
			for (Mob m : Dungeon.level.mobs) if (smith(m)) foe = m;
			if (foe == null) {
				fail("Ferreiro nao esta na vila");
				return;
			}
			place(hero, free(foe.pos));
			caption("ferreiro");
		}
		if (here == 40) foe.interact(hero);
		if (here == 100) {
			shot("mina_0_opcoes");
			closeAll();
			Mines.talk(hero, MINE);
		}
		if (here == 105) caption("pedido");
		if (here == 260) {
			shot("mina_1_pedido");
			press(0);
		}
		if (here == 290) {
			if (Pickaxe.of(hero, MINE.loan) == null || !Mines.state(hero, MINE).taken) {
				fail("a picareta nao foi emprestada");
				return;
			}
			AutoTest.log("OK previa mina: missao aceita, alcapao no andar " + MINE.floorNumber());
			go(com.qsr.customspd.james.Floors.path().get(MINE.floorNumber() - 1));
			next(null);
		}
	}

	private static void hatch(Hero hero) {
		Mines.State s = Mines.state(hero, MINE);
		if (step == 0 && MINE.floorNumber() == com.qsr.customspd.james.Floors.number(Dungeon.levelName)) {
			if (s.door < 0) {
				fail("o alcapao nao apareceu em " + Dungeon.levelName);
				return;
			}
			step = 1;
			here = 0;
			calm();
			int spot = s.door;
			for (int i : PathFinder.NEIGHBOURS4) {
				int far = s.door + 2 * i;
				if (Dungeon.level.insideMap(far) && Dungeon.level.passable[far] && Actor.findChar(far) == null) spot = far;
			}
			place(hero, spot);
			caption("alcapao");
		}
		if (step == 1 && here > 60) {
			walk(hero, s.door);
			if (hero.pos == s.door && windowUp()) {
				step = 2;
				here = 0;
			} else if (here > 500) fail("nao pisou no alcapao");
		}
		if (step == 2 && here == 80) {
			shot("mina_2_alcapao");
			press(0);
			step = 3;
		}
		if (step == 3 && Mines.here()) {
			AutoTest.log("OK previa mina: entrou na mina");
			next(GNOLL ? "pedras" : FUNGI ? "mato" : "rocha");
		}
	}

	/** um túnel de quatro casas na rocha lisa */
	private static void rock(Hero hero) {
		Level level = Dungeon.level;
		if (here == 60) shot("mina_3_entrada");
		if (here == 90) {
			calm();
			for (int c = 0; c < level.length() && target < 0; c++) {
				if (!stand(c)) continue;
				for (int d : new int[]{1, -1}) {
					boolean solid = true;
					for (int k = 1; k <= 4; k++) solid &= level.insideMap(c + d * k) && level.map[c + d * k] == Terrain.WALL
							&& level.map[c + d * k + level.width()] != Terrain.MINE_CRYSTAL;
					if (solid) {
						target = c;
						dir = d;
					}
				}
			}
			if (target < 0) {
				AutoTest.log("sem parede comprida para o tunel");
				next("ouro");
				return;
			}
			place(hero, target);
		}
		if (here < 120) return;
		if (step < 4 && idle(hero)) {
			int cell = target + dir * (step + 1);
			if (level.map[cell] == Terrain.WALL) tap(hero, cell);
			else step++;
		}
		if (step == 4) {
			AutoTest.log("OK previa mina: cavou a rocha");
			next("ouro");
		}
	}

	private static void gold(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20 || (step == 1 && target < 0)) {
			step = 1;
			int most = 0, from = -1;
			for (int c = 0; c < level.length(); c++) {
				if (!stand(c)) continue;
				int n = 0;
				for (int i : PathFinder.NEIGHBOURS8) if (level.insideMap(c + i) && level.map[c + i] == Terrain.WALL_DECO) n++;
				if (n > most) {
					most = n;
					from = c;
				}
			}
			if (from < 0) {
				fail("nenhum ouro ao alcance");
				return;
			}
			target = from;
			place(hero, from);
			here = 21;
		}
		if (here > 60 && idle(hero)) {
			for (int i : PathFinder.NEIGHBOURS8) {
				if (level.insideMap(hero.pos + i) && level.map[hero.pos + i] == Terrain.WALL_DECO) {
					tap(hero, hero.pos + i);
					return;
				}
			}
			DarkGold g = hero.belongings.getItem(DarkGold.class);
			AutoTest.log((g != null ? "OK" : "FALHA") + " previa mina: ouro na mochila " + (g == null ? 0 : g.quantity()));
			next(GNOLL ? "armadilha" : FUNGI ? "sentinela" : "cristais");
		}
	}

	private static void crystals(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20) {
			int most = 0, from = -1;
			for (int c = 0; c < level.length(); c++) {
				if (level.map[c] != Terrain.MINE_CRYSTAL || !level.insideMap(c)) continue;
				int n = 0;
				for (int i : PathFinder.NEIGHBOURS8) if (level.map[c + i] == Terrain.MINE_CRYSTAL) n++;
				if (n <= most || near(c, 6)) continue;
				for (int i : PathFinder.NEIGHBOURS8) {
					if (!stand(c + i)) continue;
					most = n;
					target = c;
					from = c + i;
				}
			}
			if (from < 0) {
				fail("nenhum cristal ao alcance");
				return;
			}
			place(hero, from);
		}
		if (here == 70) shot("mina_4_cristais");
		if (here > 70 && step == 0 && idle(hero)) {
			tap(hero, target);
			step = 1;
			since = 0;
		}
		if (step == 1 && since > 60) {
			boolean clear = level.map[target] != Terrain.MINE_CRYSTAL;
			for (int i : PathFinder.NEIGHBOURS8) clear &= level.map[target + i] != Terrain.MINE_CRYSTAL;
			AutoTest.log((clear ? "OK" : "FALHA") + " previa mina: cristais em volta quebraram juntos");
			next("fragmento");
		}
	}

	/** o fragmento atira a luz de longe; depois o herói chega perto e o derruba */
	private static void wisp(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20) {
			int from = -1;
			for (int c = 0; c < level.length() && target < 0; c++) {
				if (!stand(c) || near(c, 8)) continue;
				for (int d : new int[]{1, -1}) {
					boolean open = true;
					for (int k = 1; k <= 4; k++) open &= level.insideMap(c + d * k) && stand(c + d * k);
					if (open) {
						from = c;
						target = c + d * 4;
					}
				}
			}
			if (from < 0) {
				fail("sem corredor livre para o fragmento");
				return;
			}
			place(hero, from);
			foe = FUNGI ? new FungalSpinner() : new CrystalWisp();
			foe.pos = target;
			foe.HP = 6;
			foe.state = foe.HUNTING;
			GameScene.add(foe);
		}
		if (here < 70) return;
		if (!foe.isAlive()) {
			if (step >= 0) {
				step = -1;
				since = 0;
				AutoTest.log("OK previa mina: " + (FUNGI ? "aranha derrotada" : "fragmento de cristal derrotado"));
			}
			if (since > 30) next(FUNGI ? "no" : "guardiao");
			return;
		}
		if (idle(hero) && since > 25) {
			since = 0;
			if (step++ < 3) hero.rest(false);
			else approach(hero, foe.pos);
			if (step == 2) shot("mina_5_fragmento");
		}
		if (here > 2500) fail("o fragmento nao caiu");
	}

	private static void hideUi() {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g != null && !(g instanceof Window) && g.camera == com.qsr.customspd.scenes.PixelScene.uiCamera) g.visible = false;
		}
	}

	/** o guardião dorme no ninho: abrir, lutar até ele cair e vê-lo se levantar */
	private static void guardian(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20) {
			for (Mob m : level.mobs) if (m instanceof CrystalGuardian) foe = m;
			int best = -1;
			for (int c = 0; c < level.length(); c++) {
				if (stand(c) && (best < 0 || level.trueDistance(c, foe.pos) < level.trueDistance(best, foe.pos))) best = c;
			}
			place(hero, best);
		}
		if (here == 90) shot("mina_5_guardiao");
		if (here < 120) return;
		CrystalGuardian g = (CrystalGuardian) foe;
		if (g.recovering()) {
			if (step == 0) {
				step = 1;
				since = 0;
				AutoTest.log("OK previa mina: guardiao caiu e vai se levantar");
			}
			if (since == 60) shot("mina_6_guardiao_caido");
			if (since > 60 && since % 4 == 0 && idle(hero)) hero.rest(false);
			return;
		}
		if (step == 1) {
			AutoTest.log("OK previa mina: guardiao se levantou");
			next("gigante");
			return;
		}
		if (g.HP > 20) g.HP = 20; //cai em poucos golpes, para caber no vídeo
		if (idle(hero)) approach(hero, g.pos);
		if (here > 2500) fail("o guardiao nao caiu");
	}

	private static void spire(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20) {
			for (Mob m : level.mobs) if (m instanceof CrystalSpire) foe = m;
			int best = -1;
			for (int c = 0; c < level.length(); c++) {
				if (stand(c) && c > foe.pos && (best < 0 || level.trueDistance(c, foe.pos) < level.trueDistance(best, foe.pos))) best = c;
			}
			place(hero, best);
		}
		if (here == 90) shot("mina_7_gigante");
		if (here < 120) return;
		if (!foe.isAlive()) {
			if (step == 0) {
				step = 1;
				since = 0;
				AutoTest.log((Mines.state(hero, MINE).boss ? "OK" : "FALHA") + " previa mina: cristal gigante destruido");
			}
			if (since > 90) {
				shot("mina_9_gigante_caiu");
				next("saida");
			}
			return;
		}
		if (idle(hero)) {
			//o vídeo tira parte da vida a cada golpe: seriam uns 33 golpes
			if (foe.HP < last) foe.HP = Math.max(1, foe.HP - 14);
			last = foe.HP;
			approach(hero, foe.pos);
		}
		if (here % 100 == 0 && here < 1500) shot("mina_8_luta_" + here);
		if (here > 5000) fail("o gigante nao caiu (vida " + foe.HP + ")");
	}

	private static int last = 300;

	// ---------------- mina dos gnolls ----------------

	/** uma passagem desmoronada: pedra solta, parede e pedra solta do outro lado */
	private static void cavedIn(Hero hero) {
		Level level = Dungeon.level;
		if (here == 60) shot("mina_3_entrada");
		if (here == 90) {
			calm();
			int best = 99;
			for (int c = 0; c < level.length(); c++) {
				if (!stand(c) || near(c, 7)) continue;
				for (int d : new int[]{1, -1, level.width(), -level.width()}) {
					int k = c + d, rocks = 0, walls = 0, after = 0;
					while (level.insideMap(k) && level.map[k] == Terrain.MINE_BOULDER) { k += d; rocks++; }
					while (level.insideMap(k) && level.map[k] == Terrain.WALL) { k += d; walls++; }
					while (level.insideMap(k) && level.map[k] == Terrain.MINE_BOULDER) { k += d; after++; }
					int all = rocks + walls + after;
					if (rocks > 0 && walls == 1 && after > 0 && level.insideMap(k) && stand(k) && all < best) {
						best = all;
						target = c;
						dir = d;
						length = all;
					}
				}
			}
			if (target < 0) {
				fail("nenhuma passagem desmoronada");
				return;
			}
			place(hero, target);
		}
		if (here < 140) return;
		if (step < length && idle(hero)) {
			int cell = target + dir * (step + 1);
			if (level.solid[cell]) tap(hero, cell);
			else step++;
			since = 0;
		}
		if (step == length) {
			if (idle(hero) && hero.pos != target + dir * (length + 1) && since < 200) walk(hero, target + dir * (length + 1));
			else if (since > 60) {
				AutoTest.log("OK previa mina: abriu a passagem desmoronada (" + length + " casas)");
				next("ouro");
			}
		}
	}

	private static int length;

	/** pisar na armadilha dos gnolls: as pedras caem e fecham o caminho */
	private static void trap(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20) {
			calm();
			for (com.qsr.customspd.levels.traps.Trap t : level.traps.valueList()) {
				if (!(t instanceof com.qsr.customspd.levels.traps.GnollRockfallTrap)) continue;
				for (int i : PathFinder.NEIGHBOURS4) if (target < 0 && stand(t.pos + i) && stand(t.pos + 2 * i)) {
					target = t.pos;
					dir = i;
				}
			}
			if (target < 0) {
				AutoTest.log("sem armadilha com espaco em volta");
				next("sapador");
				return;
			}
			place(hero, target + 2 * dir);
			for (Mob m : level.mobs) if (m instanceof GnollSapper || m instanceof GnollGuard) m.state = m.SLEEPING;
		}
		if (here == 70) {
			before = count(Terrain.MINE_BOULDER);
			tap(hero, target + dir);
		}
		if (here > 80 && step == 0 && idle(hero)) {
			//entrar de propósito na armadilha
			hero.pos = target;
			hero.sprite.move(target + dir, target);
			level.occupyCell(hero);
			hero.spendAndNext(1f);
			step = 1;
			since = 0;
		}
		if (step == 1 && since == 40) shot("mina_4_armadilha");
		if (step == 1 && since > 110) {
			AutoTest.log((count(Terrain.MINE_BOULDER) > before ? "OK" : "FALHA") + " previa mina: a armadilha derrubou pedras");
			next("sapador");
		}
	}

	private static int before;

	private static int count(int terrain) {
		int n = 0;
		for (int t : Dungeon.level.map) if (t == terrain) n++;
		return n;
	}

	/** o sapador atira e derruba pedras enquanto o guarda, protegido por ele, ataca com a lança */
	private static void sapper(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20) {
			int best = -1;
			for (Mob m : level.mobs.toArray(new Mob[0])) {
				if (!(m instanceof GnollSapper) || !(((GnollSapper) m).getPartner() instanceof GnollGuard)) continue;
				for (int c = 0; c < level.length(); c++) {
					int d = level.distance(c, m.pos);
					if (!stand(c) || d < 4 || d > 6) continue;
					if (new com.qsr.customspd.mechanics.Ballistica(c, m.pos, com.qsr.customspd.mechanics.Ballistica.PROJECTILE).collisionPos != m.pos) continue;
					best = c;
					foe = m;
				}
				if (best >= 0) break;
			}
			if (best < 0) {
				fail("sapador sem linha de visao");
				return;
			}
			place(hero, best);
			for (Mob m : new Mob[]{foe, (Mob) ((GnollSapper) foe).getPartner()}) {
				m.aggro(hero);
				m.state = m.HUNTING;
			}
		}
		if (here < 60) return;
		if (here % 90 == 0 && here < 900) shot("mina_5_sapador_" + here);
		if (!foe.isAlive()) {
			if (step >= 0) {
				step = -1;
				since = 0;
				AutoTest.log("OK previa mina: sapador derrotado");
			}
			if (since > 50) next("geomante");
			return;
		}
		if (idle(hero) && since > 6) {
			since = 0;
			//primeiro as pedras; depois a luta, curta para caber no vídeo
			if (step++ < 9) hero.rest(false);
			else {
				if (foe.HP > 14) foe.HP = 14;
				approach(hero, foe.pos);
			}
		}
		if (here > 4000) fail("o sapador nao caiu: vida " + foe.HP + " em " + foe.pos + ", heroi em " + hero.pos + " pronto " + hero.ready + " acao " + hero.curAction + " paralisado " + hero.paralysed);
	}

	/** quebrar a casca, ele acorda e foge abrindo um túnel; a luta vai atrás dele */
	private static void geomancer(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20) {
			for (Mob m : level.mobs) if (m instanceof GnollGeomancer) foe = m;
			int best = -1;
			for (int c = 0; c < level.length(); c++) {
				if (stand(c) && (best < 0 || level.trueDistance(c, foe.pos) < level.trueDistance(best, foe.pos))) best = c;
			}
			place(hero, best);
		}
		if (here == 90) shot("mina_7_geomante");
		if (here < 120) return;
		GnollGeomancer g = (GnollGeomancer) foe;
		if (!g.isAlive()) {
			if (step >= 0) {
				step = -1;
				since = 0;
				AutoTest.log((Mines.state(hero, MINE).boss ? "OK" : "FALHA") + " previa mina: Geomante derrotado");
			}
			if (since > 90) {
				shot("mina_9_geomante_caiu");
				next("saida");
			}
			return;
		}
		if (!HeroSprite.followCamera && g.state == g.HUNTING) HeroSprite.followCamera = true;
		if (idle(hero) && since > 4) {
			since = 0;
			Mob next = g;
			if (g.hasSapper()) for (Mob m : level.mobs) if (m instanceof GnollSapper && ((GnollSapper) m).getPartner() == g) next = m;
			if (next != g && next.HP > 10) next.HP = 10;
			//o vídeo tira parte da vida a cada golpe que entra
			if (g.HP < last && g.HP > 12) g.HP = Math.max(1, g.HP - 10);
			last = g.HP;
			approach(hero, next.pos);
		}
		if (here % 150 == 0 && here < 3000) shot("mina_8_luta_" + here);
		if (here > 5000) fail("o Geomante nao caiu (vida " + g.HP + ", posicao " + g.pos + ", heroi " + hero.pos + ")");
	}

	// ---------------- mina dos fungos ----------------

	private static void grove(Hero hero) {
		Level level = Dungeon.level;
		if (here == 30) {
			//a sala de sentinela com mais mato à vista
			calm();
			int most = -1;
			for (Mob m : level.mobs) if (m instanceof FungalSentry) for (int c = 0; c < level.length(); c++) {
				int d = level.distance(c, m.pos), n = 0;
				if (d < 4 || d > 5 || !stand(c) || level.map[c] == Terrain.HIGH_GRASS) continue;
				for (int y = -3; y <= 3; y++) for (int x = -3; x <= 3; x++) {
					int k = c + x + y * level.width();
					if (k >= 0 && k < level.length() && level.map[k] == Terrain.HIGH_GRASS) n++;
				}
				if (n > most) {
					most = n;
					target = c;
				}
			}
			if (target >= 0) place(hero, target);
		}
		if (here == 60) shot("mina_3_mato");
		if (here > 110) {
			calm();
			next("ouro");
		}
	}

	/** a sentinela atira em quem vê; dois passos para trás das moitas e ela para */
	private static void sentry(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20) {
			calm();
			for (Mob m : level.mobs) {
				if (!(m instanceof FungalSentry) || target >= 0) continue;
				boolean[] fov = new boolean[level.length()];
				level.updateFieldOfView(m, fov);
				for (int c = 0; c < level.length() && target < 0; c++) {
					int d = level.distance(c, m.pos);
					if (!stand(c) || !fov[c] || d < 3 || d > 5 || level.map[c] == Terrain.HIGH_GRASS) continue;
					for (int a : PathFinder.NEIGHBOURS4) for (int b : PathFinder.NEIGHBOURS4) {
						int h = c + a + b;
						if (stand(c + a) && stand(h) && !fov[h] && level.map[h] != Terrain.HIGH_GRASS && level.map[c + a] != Terrain.HIGH_GRASS) {
							target = c;
							dir = h;
							foe = m;
						}
					}
				}
			}
			if (target < 0) {
				fail("sentinela sem esconderijo por perto");
				return;
			}
			place(hero, target);
		}
		if (here == 60) shot("mina_4_sentinela");
		if (here < 60 || !idle(hero)) return;
		if (step < 5 && since > 14) {
			since = 0;
			step++;
			hero.rest(false);
		} else if (step == 5 && since > 14) {
			AutoTest.log((hero.buff(com.qsr.customspd.actors.buffs.Poison.class) != null ? "OK" : "FALHA") + " previa mina: a sentinela envenenou");
			shot("mina_4_veneno");
			caption("esconder");
			step = 6;
		} else if (step == 6) {
			if (hero.pos != dir) walk(hero, dir);
			else {
				step = 7;
				since = 0;
			}
		} else if (step >= 7 && step < 12 && since > 12) {
			since = 0;
			step++;
			hero.rest(false);
		} else if (step == 12 && since > 12) {
			AutoTest.log((!foe.fieldOfView[hero.pos] ? "OK" : "FALHA") + " previa mina: escondido da sentinela");
			com.qsr.customspd.actors.buffs.Buff.detach(hero, com.qsr.customspd.actors.buffs.Poison.class);
			next("aranha");
		}
	}

	/** quatro nós nas paredes: com o quarto, o cogumelo gigante já pode ser ferido */
	private static void nodes(Hero hero) {
		FungiMiningLevel level = (FungiMiningLevel) Dungeon.level;
		if (here < 20) return;
		if (target < 0) {
			if (level.nodes() <= 2) {
				FungalCore core = null;
				for (Mob m : level.mobs) if (m instanceof FungalCore) core = (FungalCore) m;
				AutoTest.log((core != null && !core.isInvulnerable(Pickaxe.class) ? "OK" : "FALHA") + " previa mina: quatro nos quebrados, o cogumelo pode ser ferido");
				next("cogumelo");
				return;
			}
			calm();
			//de preferência longe dos olhos das sentinelas
			for (int c : level.nodeCells()) {
				if (!stand(c + level.width())) continue;
				boolean seen = false;
				for (Mob m : level.mobs) {
					if (!(m instanceof FungalSentry)) continue;
					boolean[] fov = new boolean[level.length()];
					level.updateFieldOfView(m, fov);
					seen |= fov[c + level.width()];
				}
				if (target < 0 || !seen) target = c;
			}
			if (target < 0) {
				fail("nenhum no ao alcance");
				return;
			}
			//de lado, para o nó aparecer
			int below = target + level.width();
			place(hero, stand(below + 1) ? below + 1 : stand(below - 1) ? below - 1 : below);
			since = 0;
		}
		if (step == 0 && since >= 45 && idle(hero)) {
			shot("mina_6_no_" + level.nodes());
			tap(hero, target);
			step = 1;
			since = 0;
		}
		if (step == 1 && since > 45 && idle(hero)) {
			step = 0;
			//o veneno pode interromper o golpe: tenta de novo
			if (level.map[target] == Terrain.WALL) {
				if (here > 1500) fail("o no nao quebrou: heroi " + hero.pos + ", no " + target);
				return;
			}
			target = -1;
		}
	}

	private static void core(Hero hero) {
		Level level = Dungeon.level;
		if (here == 20) {
			calm();
			for (Mob m : level.mobs) if (m instanceof FungalCore) foe = m;
			int best = -1;
			for (int c = 0; c < level.length(); c++) {
				if (stand(c) && c > foe.pos && level.distance(c, foe.pos) == 3 && (best < 0 || Math.abs(c % level.width() - foe.pos % level.width()) < Math.abs(best % level.width() - foe.pos % level.width()))) best = c;
			}
			place(hero, best);
			last = foe.HP;
		}
		if (here == 80) shot("mina_7_cogumelo");
		if (here < 110) return;
		if (!foe.isAlive()) {
			if (step >= 0) {
				step = -1;
				since = 0;
				AutoTest.log((Mines.state(hero, MINE).boss ? "OK" : "FALHA") + " previa mina: cogumelo gigante morto");
			}
			if (since > 90) {
				shot("mina_9_cogumelo_caiu");
				next("saida");
			}
			return;
		}
		if (idle(hero) && since > 5) {
			since = 0;
			//o vídeo tira parte da vida a cada golpe que entra
			if (foe.HP < last) foe.HP = Math.max(1, foe.HP - foe.HT / 16);
			last = foe.HP;
			//preso nas raízes ele espera; solto, avança e bate
			if (step++ < 6 || hero.rooted && !level.adjacent(hero.pos, foe.pos)) hero.rest(false);
			else approach(hero, foe.pos);
		}
		if (here % 100 == 0 && here < 1500) shot("mina_8_luta_" + here);
		if (here > 5000) fail("o cogumelo nao caiu (vida " + foe.HP + ", heroi " + hero.pos + ", pronto " + hero.ready + ", preso " + hero.rooted + ")");
	}

	private static void leave(Hero hero) {
		int stairs = Dungeon.level.entrance();
		if (here == 20) {
			calm();
			place(hero, free(stairs));
		}
		if (here > 60 && step == 0) {
			if (windowUp()) {
				step = 1;
				since = 0;
			} else if (idle(hero)) {
				if (hero.rooted) hero.rest(false); //ainda preso nas raízes do cogumelo
				else tap(hero, stairs);
			}
		}
		if (step == 1 && since == 80) {
			shot("mina_10_saida");
			press(0);
			step = 2;
		}
		if (step == 2 && !Mines.here()) next(null);
		if (here > 1500) fail("nao saiu da mina");
	}

	private static void back(Hero hero) {
		if (here == 30) {
			Mines.State s = Mines.state(hero, MINE);
			AutoTest.log((Dungeon.levelName.equals(s.origin) && Dungeon.level.distance(hero.pos, s.door) <= 1 ? "OK" : "FALHA")
					+ " previa mina: voltou ao alcapao (" + Dungeon.levelName + ", " + hero.pos + ", porta " + s.door + ")");
			go(TOWN);
			step = 1;
		}
		if (step == 1 && TOWN.equals(Dungeon.levelName)) next("entrega");
	}

	private static void deliver(Hero hero) {
		Mines.State s = Mines.state(hero, MINE);
		if (here == 20) {
			for (Mob m : Dungeon.level.mobs) if (smith(m)) foe = m;
			place(hero, free(foe.pos));
			DarkGold g = hero.belongings.getItem(DarkGold.class);
			DarkGold more = new DarkGold();
			more.quantity(Mines.GOLD_MAX - (g == null ? 0 : g.quantity()));
			more.collect();
			Mines.talk(hero, MINE);
		}
		if (here == 120) {
			shot("mina_11_entrega");
			press(0);
		}
		if (here == 130) caption("recompensas");
		if (here == 280) {
			shot("mina_12_recompensas");
			closeAll();
			boolean gone = Pickaxe.of(hero, MINE.loan) == null && hero.belongings.getItem(DarkGold.class) == null;
			AutoTest.log((gone && s.favor == 3000 ? "OK" : "FALHA") + " previa mina: credito " + s.favor);
			Mines.buyRare(hero, MINE);
			GameScene.show(new WndMineRewards(hero, MINE));
			caption("rara");
		}
		if (here == 400) {
			shot("mina_13_peca_rara");
			closeAll();
			Item take = s.choices.get(0);
			Mines.pick(hero, MINE, take);
			GameScene.show(new WndMineRewards(hero, MINE));
		}
		if (here == 480) {
			shot("mina_14_resto");
			closeAll();
			next(null);
		}
	}

	// ---------------- ajudas ----------------

	private static boolean idle(Hero hero) {
		return hero.ready && hero.curAction == null && !windowUp();
	}

	private static void tap(Hero hero, int cell) {
		hero.handle(cell);
		hero.next();
	}

	private static void walk(Hero hero, int cell) {
		if (idle(hero) && hero.pos != cell) tap(hero, cell);
	}

	/** encosta no alvo e bate; cristal no caminho se quebra */
	private static void approach(Hero hero, int cell) {
		Level level = Dungeon.level;
		if (level.adjacent(hero.pos, cell)) {
			tap(hero, cell);
			return;
		}
		int best = -1;
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + i;
			boolean way = level.map[c] == Terrain.MINE_CRYSTAL || level.map[c] == Terrain.MINE_BOULDER || (level.passable[c] && Actor.findChar(c) == null)
					|| (level.insideMap(c) && level.map[c] == Terrain.WALL);
			if (way && (best < 0 || level.trueDistance(c, cell) < level.trueDistance(best, cell))) best = c;
		}
		//um guarda no meio do caminho: bate nele
		if (best < 0 || level.trueDistance(best, cell) >= level.trueDistance(hero.pos, cell)) {
			for (Mob m : level.mobs) {
				if (!(m instanceof GnollGuard || m instanceof FungalSpinner) || !level.adjacent(m.pos, hero.pos)) continue;
				if (m.HP > 4) m.HP = 4;
				tap(hero, m.pos);
				return;
			}
		}
		if (best >= 0) tap(hero, best);
	}

	private static boolean stand(int c) {
		Level level = Dungeon.level;
		return level.insideMap(c) && level.passable[c] && !level.avoid[c] && Actor.findChar(c) == null
				&& level.heaps.get(c) == null && level.map[c] != Terrain.ENTRANCE_SP;
	}

	private static boolean near(int c, int r) {
		for (Mob m : Dungeon.level.mobs) if (!(m instanceof CrystalWisp) && Dungeon.level.distance(m.pos, c) < r) return true;
		return false;
	}

	/** os bichos soltos não atrapalham a cena; o guardião e o gigante ficam */
	private static void calm() {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m instanceof FungalSentry || m instanceof FungalCore || m instanceof CrystalSpire || m instanceof CrystalGuardian || m instanceof GnollSapper || m instanceof GnollGeomancer
					|| m instanceof GnollGuard && ((GnollGuard) m).hasSapper() || m.alignment != com.qsr.customspd.actors.Char.Alignment.ENEMY) continue;
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
	}

	private static void place(Hero hero, int spot) {
		hero.interrupt();
		hero.curAction = null;
		hero.pos = spot;
		hero.sprite.place(spot);
		if (Mines.here()) for (int i = 0; i < Dungeon.level.length(); i++) if (Dungeon.level.discoverable[i]) Dungeon.level.mapped[i] = true;
		Dungeon.observe();
		GameScene.updateFog();
		HeroSprite.followCamera = false;
		Camera.main.snapTo(hero.sprite.center());
	}

	private static int free(int near) {
		for (int n : new int[]{Dungeon.level.width(), 1, -1, -Dungeon.level.width()}) if (stand(near + n)) return near + n;
		for (int n : PathFinder.NEIGHBOURS8) if (stand(near + n)) return near + n;
		return near;
	}

	private static boolean windowUp() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window && g.visible) return true;
		return false;
	}

	/** escolhe a opção da janela aberta, como o toque faria */
	private static void press(int option) {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g instanceof com.qsr.customspd.windows.WndOptions && g.visible) {
				((Window) g).hide();
				((com.qsr.customspd.windows.WndOptions) g).choose(option);
				return;
			}
		}
		fail("nenhuma janela de escolha aberta");
	}

	private static void caption(String text) {
		AutoTest.log("LEGENDA " + shots + " " + text);
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void shot(String name) {
		capture(name);
		AutoTest.log("foto " + name);
	}

	private static void capture(String name) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(out + "/" + name + ".png"), pixmap, 6, true);
		pixmap.dispose();
	}
}
