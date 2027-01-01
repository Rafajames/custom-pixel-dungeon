package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.james.boss.Bosses;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.sprites.MobSprite;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Portal arcano da aldeia: abre o menu dos andares (mapa); em mods com outro mapa, leva ao andar mais fundo alcançado. */
public class Portal extends NPC {

	{
		spriteClass = PortalSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	/** região do povoado onde o portal está (0 = vila inicial) */
	public int region = 0;
	/** portal aberto no andar do chefe: leva ao povoado desta região (0 = não é portal de chefe) */
	public int gate = 0;
	/** portal de volta, aberto por um mini chefe: região da vila (-1 = não é portal de volta) */
	public int home = -1;

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("region", region);
		b.put("gate", gate);
		b.put("home", home + 1);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		region = b.getInt("region");
		gate = b.getInt("gate");
		home = b.getInt("home") - 1;
	}

	@Override public String name() { return home >= 0 ? Tr.t("Portal to ") + Tr.t(Towns.NAMES[home]) : gate > 0 ? Tr.t("Portal to ") + Tr.t(Towns.NAMES[gate]) : Tr.t("Arcane Portal"); }
	@Override public String description() {
		if (closed()) return Tr.t(CLOSED);
		if (gate > 0) return Tr.t("It opened when the boss fell. Leads to the town of ") + Tr.t(Towns.NAMES[gate]) + Tr.t(", where the next region begins.");
		if (home >= 0) return Tr.t("It opened when the boss fell and stays open. It takes you back to town; to come back down, use the portal in town.");
		return Tr.t("A stone arch with a whirl of magic. Opens the world map: choose the region and the part of it you want to go to. Each region only opens after you defeat the previous one's boss.");
	}
	@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean reset() { return true; }

	/** guarda o andar mais fundo alcançado (chamado a cada troca de andar) */
	public static void remember() {
		if (Dungeon.hero == null || "Town".equals(Dungeon.levelName)) return;
		if (!Floors.common(Dungeon.levelName)) return;
		Ending.State s = Ending.state(Dungeon.hero);
		//vários andares têm a mesma profundidade (4, 4a ... 4t): compara a posição no caminho
		int n = Floors.number(Dungeon.levelName);
		if (n > s.deepestDepth || s.deepestName == null) {
			s.deepestDepth = n;
			s.deepestName = Dungeon.levelName;
		}
	}

	public static void ensure(Level level, int heroPos) {
		//andar do chefe já vencido: o portal para o povoado continua lá
		int boss = Towns.bossRegion(Dungeon.levelName);
		if (boss >= 0 && Regions.fits() && Regions.beaten(boss) && Towns.open(boss + 1)) {
			Portal p = Towns.gate(level, boss, heroPos);
			if (p != null) level.mobs.add(p);
			return;
		}
		//arena de mini chefe já vencida: o portal de volta para a vila continua lá
		if (level instanceof BossFloor && ((BossFloor) level).state == BossFloor.WON && Bosses.arenaFloor(Dungeon.levelName)) {
			Portal p = Towns.homeGate(level, heroPos);
			if (p != null) level.mobs.add(p);
			return;
		}
		if (!"Town".equals(Dungeon.levelName)) return;
		for (Mob mob : level.mobs) if (mob instanceof Portal) return;
		int cell = Vila.on(level) ? Place.near(level, Vila.cell(20, 17), 0, 9, c -> Place.roomy(level, c, heroPos))
				: Place.near(level, level.entrance(), 2, 9, c -> Place.roomy(level, c, heroPos));
		if (cell < 0) return;
		Portal p = new Portal();
		p.pos = cell;
		level.mobs.add(p);
	}

	private static final String CLOSED = Tr.n("The stone arch is dark and cold. Since the Amulet of Yendor was taken, no portal works: from here on, only the stairs.");

	/** com o Amuleto de verdade nas mãos, e também depois do final, a volta e a nova descida são a pé (James, 31/12) */
	public static boolean closed() {
		return Statistics.amuletObtained;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) return true;
		if (closed()) {
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndMessage(Tr.t(CLOSED)));
				}
			});
			return true;
		}
		final Hero hero = Dungeon.hero;
		used = this;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (home >= 0) {
					GameScene.show(new WndHome(home));
					return;
				}
				//menu dos andares: mapa-múndi e mapa da região (o mapa do jogo; mods com outro mapa usam o portal antigo)
				if (gate > 0) {
					GameScene.show(new WndOptions(name(), Tr.t("The boss has fallen. This portal leads to ") + Tr.t(Towns.NAMES[gate])
							+ Tr.t(", the town of Region ") + (gate + 1) + ".", Tr.t("Go to ") + Tr.t(Towns.NAMES[gate]), Tr.t("Open the map"), Tr.t("Not now")) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								travel(Towns.KEYS[gate]);
							} else if (index == 1) {
								GameScene.show(new WndWorld(gate - 1));
							}
						}
					});
					return;
				}
				if (Regions.fits()) {
					GameScene.show(new WndWorld(region));
					return;
				}
				final Ending.State s = Ending.state(hero);
				if (s.deepestName == null || !Dungeon.layout.getDungeon().containsKey(s.deepestName)) {
					GameScene.show(new WndMessage(Tr.t("The portal doesn't know any floors yet. Go down into the dungeon first.")));
					return;
				}
				GameScene.show(new WndOptions(Tr.t("Arcane Portal"),
						Tr.t("Go to the deepest floor you have reached: ") + Dungeon.floorLabel(s.deepestName) + "?",
						Tr.t("Enter"), Tr.t("Not now")) {
					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						travel(s.deepestName);
					}
				});
			}
		});
		return true;
	}

	/** escolha do portal de volta: a vila da região, a vila inicial (onde fica a Sacerdotisa) ou o mapa */
	public static class WndHome extends WndOptions {
		private final int home;

		public WndHome(int home) {
			super(Tr.t("Portal to ") + Tr.t(Towns.NAMES[home]),
					Tr.t("The boss has fallen and a way back to town has opened. To come back down, use the portal in town."), options(home));
			this.home = home;
		}

		private static String[] options(int home) {
			ArrayList<String> o = new ArrayList<>();
			o.add(Tr.t("Go to ") + Tr.t(Towns.NAMES[home]));
			if (home > 0) o.add(Tr.t("Go to ") + Tr.t(Towns.NAMES[0]));
			if (Regions.fits()) o.add(Tr.t("Open the map"));
			o.add(Tr.t("Not now"));
			return o.toArray(new String[0]);
		}

		@Override
		protected void onSelect(int index) {
			if (index == 0) travel(Towns.KEYS[home]);
			else if (home > 0 && index == 1) travel(Towns.KEYS[0]);
			else if (Regions.fits() && index == (home > 0 ? 2 : 1)) GameScene.show(new WndWorld(home));
		}
	}

	/** portal que o herói tocou por último: é nele que a viagem escolhida no mapa entra */
	private static Portal used;

	/** viaja para o andar: o herói entra no portal ao lado dele e só então a tela muda */
	public static void travel(String floor) {
		if (Dungeon.hero == null || floor == null) return;
		Portal p = used;
		used = null;
		boolean near = p != null && p.sprite != null && p.sprite.parent != null && Dungeon.hero.sprite != null
				&& Dungeon.level.mobs.contains(p) && Dungeon.level.adjacent(p.pos, Dungeon.hero.pos);
		if (near) GameScene.show(new Entering(p, floor));
		else WndRegion.go(floor);
	}

	/**
	 * O herói corre para dentro do arco, encolhe no redemoinho e some num clarão. É uma janela invisível: ela segura os
	 * toques sem mexer no turno, e se a tela for refeita no meio (celular virado) o herói só continua onde estava.
	 */
	public static class Entering extends Window {
		private static final float RUN = 0.35f, SUCK = 0.6f, WIDE = 0.68f, TALL = 0.78f, SPLIT = 0.86f, END = 1.25f;
		private static final int WHITE_BAR = 0xFFFFFFFF, PINK = 0xFF8FB4, LILAC = 0x946BF2;

		private final CharSprite hero, arch;
		private final String floor;
		private final PointF from, door, core;
		private final ColorBlock bar, tip;
		private float t, dust;
		private boolean flashed, gone;

		public Entering(Portal portal, String floor) {
			super();
			this.floor = floor;
			chrome.visible = false;
			shadow.visible = false;
			hero = Dungeon.hero.sprite;
			arch = portal.sprite;
			hero.interruptMotion();
			hero.turnTo(Dungeon.hero.pos, portal.pos);
			hero.parent.bringToFront(hero);
			hero.origin.set(hero.width / 2, hero.height / 2);
			hero.runInPlace();
			from = hero.center();
			PointF c = arch.center();
			door = new PointF(c.x, c.y + 9);
			core = new PointF(c.x, c.y - 2);
			bar = new ColorBlock(1, 1, WHITE_BAR);
			tip = new ColorBlock(1, 1, WHITE_BAR);
			bar.visible = tip.visible = false;
			GameScene.effect(bar);
			GameScene.effect(tip);
		}

		@Override public void onBackPressed() {}

		@Override
		public void update() {
			super.update();
			if (gone) return;
			t += Game.elapsed;
			if (t < RUN) {
				at(from, door, t / RUN, 1);
				dust -= Game.elapsed;
				if (dust <= 0) {
					dust = 0.07f;
					Fx.dot(hero.center().x, hero.y + hero.height - 1, 0, -4, 0x9A94A0, 2, 0.4f);
				}
			} else if (t < SUCK) {
				float p = (t - RUN) / (SUCK - RUN);
				at(door, core, p, 1 - 0.8f * p);
			} else {
				hero.visible = false;
				if (!flashed) {
					flashed = true;
					Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
					for (int i = 0; i < 7; i++) {
						float a = Random.Float(6.283f), v = Random.Float(18, 40);
						Fx.dot(core.x, core.y, (float) Math.cos(a) * v, (float) Math.sin(a) * v, i % 3 == 0 ? LILAC : PINK, 2, Random.Float(0.35f, 0.6f));
					}
				}
				if (t < WIDE) line(bar, 0, 9, 2);
				else if (t < TALL) line(bar, 0, 3, 10);
				else if (t < SPLIT) {
					line(bar, -5, 1, 3);
					line(tip, 5, 1, 3);
				} else bar.visible = tip.visible = false;
				float glow = t < TALL ? 0 : Math.max(0, 0.25f * (1 - (t - TALL) / 0.3f));
				if (glow > 0) arch.tint(LILAC, glow);
				else arch.resetColor();
			}
			if (t >= END) {
				gone = true;
				arriving = Towns.isTown(floor);
				WndRegion.go(floor);
			}
		}

		/** põe o meio do herói entre dois pontos, no tamanho pedido (o desenho encolhe em volta do próprio meio) */
		private void at(PointF a, PointF b, float p, float scale) {
			hero.scale.set(scale);
			hero.x = a.x + (b.x - a.x) * p - hero.width / 2;
			hero.y = a.y + (b.y - a.y) * p - hero.height / 2;
		}

		private void line(ColorBlock b, float dy, float w, float h) {
			b.visible = true;
			b.size(w, h);
			b.x = core.x - w / 2;
			b.y = core.y + dy - h / 2;
		}

		@Override
		public void destroy() {
			super.destroy();
			bar.killAndErase();
			tip.killAndErase();
		}
	}

	/** o herói entrou num portal que leva a uma vila: ele sai pelo portal de lá (James, 01/01) */
	private static volatile boolean arriving;
	/** portal da vila de onde o herói ainda vai sair, quando a tela abrir */
	private static volatile Portal exit;

	/** chamado a cada troca de andar: quem veio por portal aparece na frente do portal da vila; os outros, onde já iam */
	public static int arrive(Level level, int pos) {
		boolean by = arriving;
		arriving = false;
		exit = null;
		if (!by || !Towns.isTown(Dungeon.levelName)) return pos;
		ensure(level, pos);
		for (Mob mob : level.mobs) {
			if (!(mob instanceof Portal)) continue;
			int w = level.width();
			//de preferência embaixo do arco, que é a frente dele
			for (int step : new int[]{w, w - 1, w + 1, -1, 1, -w, -w - 1, -w + 1}) {
				int cell = mob.pos + step;
				if (!level.insideMap(cell) || !level.passable[cell] || level.findMob(cell) != null || level.getTransition(cell) != null) continue;
				exit = (Portal) mob;
				return cell;
			}
		}
		return pos;
	}

	/** a tela da vila abriu: se o herói veio por portal, mostra ele saindo; devolve false se não é o caso */
	public static boolean leave() {
		Portal p = exit;
		exit = null;
		if (p == null || p.sprite == null || Dungeon.hero.sprite == null || !Dungeon.hero.isAlive()
				|| !Dungeon.level.mobs.contains(p) || !Dungeon.level.adjacent(p.pos, Dungeon.hero.pos)) return false;
		GameScene.show(new Leaving(p));
		return true;
	}

	/** o contrário de Entering: clarão no redemoinho, o herói cresce lá dentro e corre até a casa da frente */
	public static class Leaving extends Window {
		private static final float OPEN = 0.7f, TALL = 0.8f, WIDE = 0.9f, GROW = 1.2f, END = 1.6f;

		private final CharSprite hero, arch;
		private final PointF to, door, core;
		private final ColorBlock bar;
		private float t;
		private boolean flashed, gone;

		public Leaving(Portal portal) {
			super();
			chrome.visible = false;
			shadow.visible = false;
			hero = Dungeon.hero.sprite;
			arch = portal.sprite;
			hero.turnTo(portal.pos, Dungeon.hero.pos);
			hero.parent.bringToFront(hero);
			hero.origin.set(hero.width / 2, hero.height / 2);
			hero.visible = false;
			to = hero.center();
			PointF c = arch.center();
			door = new PointF(c.x, c.y + 9);
			core = new PointF(c.x, c.y - 2);
			bar = new ColorBlock(1, 1, Entering.WHITE_BAR);
			bar.visible = false;
			GameScene.effect(bar);
		}

		@Override public void onBackPressed() {}

		@Override
		public void update() {
			super.update();
			if (gone) return;
			t += Math.min(Game.elapsed, 0.05f); //o primeiro quadro depois de carregar é longo
			if (t < OPEN) return;
			if (t >= END) {
				gone = true;
				hide();
				return;
			}
			if (t < TALL) line(0, 3, 10);
			else if (t < WIDE) line(0, 9, 2);
			else {
				bar.visible = false;
				if (!flashed) {
					flashed = true;
					hero.visible = true;
					hero.runInPlace();
					Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
					for (int i = 0; i < 7; i++) {
						float a = Random.Float(6.283f), v = Random.Float(18, 40);
						Fx.dot(core.x, core.y, (float) Math.cos(a) * v, (float) Math.sin(a) * v, i % 3 == 0 ? Entering.LILAC : Entering.PINK, 2, Random.Float(0.35f, 0.6f));
					}
				}
				if (t < GROW) {
					float p = (t - WIDE) / (GROW - WIDE);
					at(core, door, p, 0.2f + 0.8f * p);
				} else at(door, to, (t - GROW) / (END - GROW), 1);
			}
			float glow = Math.max(0, 0.25f * (1 - Math.abs(t - WIDE) / 0.2f));
			if (glow > 0) arch.tint(Entering.LILAC, glow);
			else arch.resetColor();
		}

		private void at(PointF a, PointF b, float p, float scale) {
			hero.scale.set(scale);
			hero.x = a.x + (b.x - a.x) * p - hero.width / 2;
			hero.y = a.y + (b.y - a.y) * p - hero.height / 2;
		}

		private void line(float dy, float w, float h) {
			bar.visible = true;
			bar.size(w, h);
			bar.x = core.x - w / 2;
			bar.y = core.y + dy - h / 2;
		}

		/** acabou, ou a janela foi fechada no meio: o herói fica inteiro na casa dele */
		@Override
		public void destroy() {
			super.destroy();
			bar.killAndErase();
			if (arch.parent != null) arch.resetColor();
			hero.visible = true;
			hero.scale.set(1);
			if (hero.parent != null && Dungeon.level != null && Dungeon.hero != null && Dungeon.hero.sprite == hero) {
				hero.place(Dungeon.hero.pos);
				hero.idle();
			}
		}
	}

	/** arco de pedra de duas casas de largura (tools/make_portal.py); o pé do arco fica na casa do portal */
	public static class PortalSprite extends MobSprite {
		public PortalSprite() {
			super();
			perspectiveRaise = 3 / 16f;
			texture(Asset.getAssetFilePath(GeneralAsset.JAMES_PORTAL));
			TextureFilm frames = new TextureFilm(texture, 32, 34);
			idle = new Animation(10, true);
			idle.frames(frames, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11);
			run = idle.clone();
			attack = idle.clone();
			die = new Animation(1, false);
			die.frames(frames, 0);
			play(idle);
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			renderShadow = false; //a sombra já vem no desenho
			if (closed()) {
				brightness(0.35f);
				idle.delay = Float.MAX_VALUE; //redemoinho parado
			}
			if (parent != null) parent.sendToBack(this); //o arco é largo: não cobre quem está ao lado
		}

		/** a luz da pedra vem de um lado só: o arco não vira */
		@Override public void turnTo(int from, int to) {}
	}
}
