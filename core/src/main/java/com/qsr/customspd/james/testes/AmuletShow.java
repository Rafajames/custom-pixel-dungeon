package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Candles;
import com.qsr.customspd.james.FakeAmulet;
import com.qsr.customspd.james.Place;
import com.qsr.customspd.james.Priestess;
import com.qsr.customspd.james.Regions;
import com.qsr.customspd.james.WndRegion;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

/**
 * Prévia do amuleto falso (teste automático com JAMES_VITRINE=amuleto): andar 27 com o amuleto no chão,
 * a Sacerdotisa sendo presa na vila, a passagem secreta, o pergaminho do andar 30 e a Sacerdotisa livre.
 */
public class AmuletShow {

	public static final boolean ON = "amuleto".equals(System.getenv("JAMES_VITRINE"));

	private static int step = 0, frame = 0, wait = 0;
	private static boolean started = false, asked = false;
	private static String dir;
	private static com.qsr.customspd.james.TeleportRune fullRune;

	public static boolean busy() {
		return ON && started;
	}

	private static String target() {
		switch (step) {
			case 0: case 2: return FakeAmulet.bossFloor();
			case 3: return Regions.floor(FakeAmulet.SCROLL_FLOOR);
			case 6: case 9: return Regions.floor(Candles.FLOORS[0]);
			default: return "Town";
		}
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void next() {
		closeAll();
		step++;
		frame = 0;
		wait = 0;
		asked = false;
	}

	public static void frame(String d) {
		dir = d;
		started = true;
		Game.fixedStep = 1 / 30f;
		if (step > 11) {
			Game.fixedStep = 0;
			AutoTest.log("OK previa amuleto falso");
			AutoTest.finish();
			return;
		}
		if (++wait > 3000) {
			AutoTest.log("FALHA previa amuleto: parou na etapa " + step);
			AutoTest.finish();
			return;
		}
		if (!(Game.scene() instanceof GameScene) || Dungeon.level == null) return;
		if (!target().equals(Dungeon.levelName)) {
			if (!asked) {
				asked = true;
				closeAll();
				WndRegion.go(target());
			}
			return;
		}
		frame++;
		try {
			Hero hero = Dungeon.hero;
			if (frame == 5) clearEnemies();
			switch (step) {
				case 0:
					if (frame == 20) {
						closeAll();
						Mob dummy = new com.qsr.customspd.actors.mobs.Rat();
						dummy.pos = free(hero.pos, 2);
						FakeAmulet.bossFell(dummy);
						look(dummy.pos);
					}
					if (frame == 50) shot("amuleto_1_andar27");
					if (frame == 52) {
						take(FakeAmulet.class);
						next();
					}
					break;
				case 1:
				case 4:
					Priestess p = null;
					for (Mob m : Dungeon.level.mobs) if (m instanceof Priestess) p = (Priestess) m;
					if (p == null) break;
					if (frame == 20) {
						closeAll();
						hero.pos = free(p.pos, 1);
						hero.sprite.place(hero.pos);
						Dungeon.observe();
						look(p.pos);
						FakeAmulet.talk(p, hero);
					}
					if (step == 1) {
						if (frame == 45) shot("amuleto_2_entregar");
						if (frame == 47) {
							closeAll();
							FakeAmulet.trap(p, hero, hero.belongings.getItem(FakeAmulet.class));
						}
						if (frame == 80) shot("amuleto_3_armadilha");
						if (frame == 82) closeAll();
						if (frame == 120) shot("amuleto_4_presa");
						if (frame == 122) next();
					} else {
						if (frame == 50) shot("amuleto_8_livre");
						if (frame == 52) closeAll();
						if (frame == 80) shot("amuleto_9_livre_vila");
						if (frame == 82) next();
					}
					break;
				case 5: //velas: o pedido
				case 7: //velas: a entrega
					Priestess b = null;
					for (Mob m : Dungeon.level.mobs) if (m instanceof Priestess) b = (Priestess) m;
					if (b == null) break;
					if (frame == 20) {
						closeAll();
						hero.pos = free(b.pos, 1);
						hero.sprite.place(hero.pos);
						Dungeon.observe();
						look(b.pos);
						com.qsr.customspd.james.Ending.state(hero).questsDone |= ~(1 << com.qsr.customspd.james.QuestLine.CANDLES) & 0x1FFF & ~2; //chegou a vez dela na fila
						if (step == 7) new Candles.Candle().quantity(2).collect();
						b.interact(hero);
					}
					if (frame == 50) shot(step == 5 ? "velas_1_pedido" : "velas_3_entrega");
					if (frame == 52) {
						if (step == 5) Candles.accept(hero);
						next();
					}
					break;
				case 6:
					if (frame == 20) {
						closeAll();
						for (Heap h : Dungeon.level.heaps.valueList()) {
							if (h.peek() instanceof Candles.Candle) {
								AutoTest.log("vela a " + Dungeon.level.distance(hero.pos, h.pos) + " casas da entrada");
								hero.pos = free(h.pos, 1);
								hero.sprite.place(hero.pos);
								Dungeon.observe();
								look(h.pos);
							}
						}
					}
					if (frame == 45) shot("velas_2_andar8");
					if (frame == 47) {
						take(Candles.Candle.class);
						next();
					}
					break;
				case 9: //runa cheia: o menu das vilas e a ida
					if (frame == 20) {
						closeAll();
						for (Item old : hero.belongings.getAllItems(com.qsr.customspd.james.TeleportRune.class)) old.detachAll(hero.belongings.backpack);
						com.watabou.utils.Bundle b1 = new com.watabou.utils.Bundle();
						b1.put("charges", 10);
						b1.put("max", 10);
						fullRune = new com.qsr.customspd.james.TeleportRune();
						fullRune.restoreFromBundle(b1);
						fullRune.quantity(1);
						fullRune.collect();
						com.qsr.customspd.james.Ending.state(hero).bossDown |= 7;
						fullRune.execute(hero, fullRune.defaultAction());
					}
					if (frame == 45) shot("runa_menu");
					if (frame == 47) {
						closeAll();
						boolean closed;
						Dungeon.level.locked = true;
						closed = com.qsr.customspd.james.WndRuneTown.towns().isEmpty();
						Dungeon.level.locked = false;
						AutoTest.log((closed ? "OK" : "FALHA") + " runa: sem vilas durante a luta com o chefe");
						//a vila é só uma opção: fechar o menu não gasta, e o uso comum gasta 1 e fica no andar
						boolean kept = fullRune.charges() == 10;
						String before = Dungeon.levelName;
						fullRune.teleport(hero, free(hero.pos, 2));
						AutoTest.log((kept && fullRune.charges() == 9 && before.equals(Dungeon.levelName) ? "OK" : "FALHA") + " runa: fechar o menu não gasta, uso comum gasta 1");
						fullRune.cheatRefill();
						fullRune.toTown(hero, 0);
						step = 10;
						frame = wait = 0;
						asked = true; //quem tem de levar à vila é a runa, não a prévia
					}
					break;
				case 10:
					if (frame == 20) {
						com.qsr.customspd.james.TeleportRune r = hero.belongings.getItem(com.qsr.customspd.james.TeleportRune.class);
						AutoTest.log((r != null && r.charges() == 0 ? "OK" : "FALHA") + " runa levou à vila e ficou sem carga");
						next();
					}
					break;
				case 11: //fila de missões: quem espera a vez, e quem paga indica o próximo
					com.qsr.customspd.james.Ending.State line = com.qsr.customspd.james.Ending.state(hero);
					if (frame == 20) {
						closeAll();
						line.questsDone = line.questsTaken = 0;
						for (Mob m : Dungeon.level.mobs) if (m instanceof com.qsr.customspd.james.Villager.Farmer) m.interact(hero);
					}
					if (frame == 40) shot("fila_1_espera");
					if (frame == 42) {
						closeAll();
						new com.qsr.customspd.james.HammerQuest.Hammer().collect();
						com.qsr.customspd.james.HammerQuest.reward(hero, 0);
					}
					if (frame == 62) shot("fila_2_indica");
					if (frame == 64) next();
					break;
				case 8: //armas de recompensa das missões (Morag, Ysolde e o Rei)
					int grade = frame / 30;
					if (frame == 5) { //o pedido de Morag: 20 esqueletos
						closeAll();
						com.qsr.customspd.james.Towns.TownFolk morag = new com.qsr.customspd.james.Towns.TownFolk();
						morag.who(0);
						morag.talk(hero);
					}
					if (frame == 25) shot("caca_morag");
					if (frame % 30 == 5 && grade >= 1 && grade <= 3) {
						closeAll();
						Item hand = hero.belongings.weapon;
						if (hand != null) hand.level(new int[]{0, 4, 14, 20}[grade]);
						GameScene.show(new com.qsr.customspd.windows.WndInfoItem(com.qsr.customspd.james.Prize.forHero(hero, grade)));
					}
					if (frame % 30 == 25 && grade >= 1 && grade <= 3) shot("premio_" + grade);
					if (frame == 120) next();
					break;
				case 2:
					if (frame == 20) {
						com.qsr.customspd.levels.features.LevelTransition t = FakeAmulet.passage();
						look(t != null ? t.cell() : hero.pos);
					}
					if (frame == 45) shot("amuleto_5_passagem");
					if (frame == 47) closeAll();
					if (frame == 75) shot("amuleto_6_portal");
					if (frame == 77) next();
					break;
				case 3:
					if (frame == 20) {
						closeAll();
						for (Heap h : Dungeon.level.heaps.valueList()) {
							if (h.peek() instanceof FakeAmulet.FreeScroll) {
								hero.pos = free(h.pos, 1);
								hero.sprite.place(hero.pos);
								Dungeon.observe();
								look(h.pos);
							}
						}
					}
					if (frame == 45) shot("amuleto_7_pergaminho");
					if (frame == 47) {
						take(FakeAmulet.FreeScroll.class);
						next();
					}
					break;
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa amuleto: " + e);
			AutoTest.finish();
		}
	}

	private static void clearEnemies() {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment == Char.Alignment.ENEMY) {
				Dungeon.level.mobs.remove(m);
				if (m.sprite != null) m.sprite.killAndErase();
				com.qsr.customspd.actors.Actor.remove(m);
			}
		}
	}

	private static int free(int center, int from) {
		int c = Place.near(Dungeon.level, center, from, 8, cell -> Dungeon.level.passable[cell] && !Dungeon.level.solid[cell]
				&& Dungeon.level.findMob(cell) == null && Dungeon.level.heaps.get(cell) == null && cell != Dungeon.hero.pos);
		return c < 0 ? Dungeon.hero.pos : c;
	}

	private static void look(int cell) {
		Camera.main.zoom(PixelScene.defaultZoom * 1.5f);
		Camera.main.snapTo(com.qsr.customspd.tiles.DungeonTilemap.tileCenterToWorld(cell));
	}

	private static void take(Class<? extends Item> type) {
		for (Heap h : Dungeon.level.heaps.valueList()) {
			if (type.isInstance(h.peek())) {
				Item it = h.pickUp();
				it.collect(Dungeon.hero.belongings.backpack);
				return;
			}
		}
		AutoTest.log("FALHA previa amuleto: não achou " + type.getSimpleName() + " no chão");
	}

	private static void shot(String name) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, -1, true);
		pixmap.dispose();
		AutoTest.log("OK previa amuleto " + name);
	}
}
