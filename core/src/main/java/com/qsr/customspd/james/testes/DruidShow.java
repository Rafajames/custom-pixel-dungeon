package com.qsr.customspd.james.testes;

import com.qsr.customspd.james.Druid;
import com.qsr.customspd.james.MetaForm;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.Slingshot;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.james.WndSlingshot;
import com.qsr.customspd.ui.QuickSlotButton;
import com.qsr.customspd.items.stones.StoneOfBlast;
import com.qsr.customspd.items.stones.StoneOfShock;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.plants.Icecap;
import com.qsr.customspd.plants.Sorrowmoss;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndUseItem;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Point;

import java.util.Arrays;

/**
 * Prévia da Druida (teste automático com JAMES_VITRINE=druida): a bolsa, a mochila com as sementes,
 * a foice, e o estilingue atirando pedrinha, sementes e pedras rúnicas num rato, quadro a quadro.
 */
public class DruidShow {

	/** "metamorfa": só o menu e as cenas dos animais (mais rápido de gravar) */
	static final boolean META_ONLY = "metamorfa".equals(System.getenv("JAMES_VITRINE"));
	/** só o estilingue (James 22/12): janela de escolher semente e o tiro que dispara armadilhas */
	static final boolean SLING_ONLY = "estilingue".equals(System.getenv("JAMES_VITRINE"));
	/** só os talentos próprios da Druida (James 22/12): a tela de talentos e uma cena com os efeitos */
	static final boolean TAL_ONLY = "talentos".equals(System.getenv("JAMES_VITRINE"));
	/** "grama": só a forma de grama (James 26/12): vira, anda, o rastro prende um rato */
	static final boolean GRASS_ONLY = "grama".equals(System.getenv("JAMES_VITRINE"));
	public static final boolean ON = GRASS_ONLY || "druida".equals(System.getenv("JAMES_VITRINE")) || META_ONLY || SLING_ONLY || TAL_ONLY;

	//o urso por último: o escudo dele não aparece na cena seguinte
	private static final String[] SCENES = GRASS_ONLY ? new String[]{"forma_grama"} : TAL_ONLY ? new String[]{"talentos"}
			: SLING_ONLY ? new String[]{"dano"}
			: META_ONLY ? new String[]{"meta_lobo", "meta_passaro", "meta_urso"}
			: new String[]{"pedrinha", "fogo", "gelo", "veneno", "explosao", "choque",
			"forma_fogo", "forma_gelo", "forma_ar", "forma_grama",
			"meta_lobo", "meta_urso", "meta_passaro"};
	/** cenas dos animais em câmera lenta: o jogo anda 1/120 s por quadro (as outras, 1/30) e a foto é a cada 3 */
	private static final int W = 9, H = 5, ZOOM = 3, LENGTH = 90;
	/** o rato de pancada das cenas da Metamorfa */
	private static Rat dummy;
	private static boolean reached = false;
	/** próxima ação da cena da Metamorfa: 0 andar, 1-3 atacar, 4 voltar, 5 acabou */
	private static int act = 0, late = 0, dieAt = -1;
	private static final int[] ACT_AT = {60, 132, 180, 228, 288};
	private static final String[] PHASE = {"vira", "anda", "ataca", "ataca", "ataca", "volta"};

	private static int step = -1, frame = 0, x0 = -1, y0, wait = 0;
	/** ponto fixo da câmera nas cenas de forma (James 23/12) */
	private static float camX, camY;
	private static String dir;
	private static Window wnd;

	public static void frame(String d) {
		dir = d;
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		Slingshot sling = hero.belongings.getItem(Slingshot.class);
		if (step < 0) {
			Game.fixedStep = 1 / 30f;
			if (sling == null || !Druid.is(hero)) {
				AutoTest.log("FALHA previa druida: sem estilingue (classe " + hero.heroClass + ")");
				AutoTest.finish();
				return;
			}
			if (!findArea(l)) {
				AutoTest.log("FALHA previa druida: sem área aberta no andar " + Dungeon.levelName);
				AutoTest.finish();
				return;
			}
			Arrays.fill(l.visited, true);
			new Sorrowmoss.Seed().collect();
			new StoneOfBlast().collect();
			new StoneOfShock().collect();
			step = 0;
			frame = 0;
		}
		//na cena dos talentos a vida baixa de propósito, para ver a cura do Chá de Ervas
		if (!TAL_ONLY) hero.HP = hero.HT;
		frame++;
		try {
			if (step == 0) {
				windows(hero, sling);
				return;
			}
			int s = step - 1;
			if (s >= SCENES.length) {
				Game.fixedStep = 0;
				AutoTest.log("OK previa druida " + SCENES.length + " cenas");
				AutoTest.finish();
				return;
			}
			scene(s, hero, l, sling);
		} catch (Throwable e) {
			AutoTest.log("FALHA previa druida etapa " + step + ": " + e);
			for (int i = 0; i < Math.min(5, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
			step++;
			frame = 0;
		}
	}

	/** as janelas: bolsa de sementes, mochila, foice e estilingue */
	private static void windows(Hero hero, Slingshot sling) {
		if (GRASS_ONLY) {
			closeAll();
			step++;
			frame = 0;
			return;
		}
		if (META_ONLY && frame < 130) frame = 130;
		if ((SLING_ONLY || TAL_ONLY) && frame < 162) frame = 162;
		if (TAL_ONLY) {
			talentWindow(hero);
			return;
		}
		//James 22/12: tocar no estilingue da barra abre o menuzinho dele, só com a munição
		if (SLING_ONLY && frame == 164) {
			closeAll();
			QuickSlotButton.set(0, sling);
			QuickSlotButton.refresh();
			sling.execute(hero); //o mesmo que tocar no botão da barra
		}
		if (SLING_ONLY && frame == 192) {
			WndSlingshot menu = null;
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof WndSlingshot) menu = (WndSlingshot) g;
			AutoTest.log((menu != null ? "OK" : "FALHA") + " estilingue: tocar abre o menu da municao ("
					+ WndSlingshot.ammoOf(hero).size() + " tipos + pedrinha)");
			shot("druida_6_menu_estilingue");
			//como no Livro Sagrado: segurar a semente põe ela no botão de ação do canto direito
			Item seed = hero.belongings.getItem(com.qsr.customspd.plants.Firebloom.Seed.class);
			if (menu != null && seed != null) menu.hold(seed);
		}
		if (SLING_ONLY && frame == 220) {
			boolean ok = com.qsr.customspd.ui.ActionIndicator.action instanceof com.qsr.customspd.james.SlingQuick;
			AutoTest.log((ok ? "OK" : "FALHA") + " estilingue: segurar a semente no menu poe ela no botao de acao");
			shot("druida_7_acao");
		}
		//James 22/12: o estilingue melhora como as outras armas (pergaminho e forja do Ferreiro)
		if (SLING_ONLY && frame == 222) {
			GameScene.cancelCellSelector();
			closeAll();
			int before = sling.max();
			sling.upgrade();
			AutoTest.log((sling.max() > before && com.qsr.customspd.james.Rarity.gradable(sling) ? "OK" : "FALHA")
					+ " estilingue melhora: dano maximo " + before + " -> " + sling.max() + ", forja " + com.qsr.customspd.james.Rarity.gradable(sling));
			for (int i = 0; i < 40; i++) new com.qsr.customspd.james.Fragments().collect();
			show(new com.qsr.customspd.james.WndForja(hero, sling));
		}
		if (SLING_ONLY && frame == 250) shot("druida_8_forja");
		//James 23/12: o estilingue é só munição (sem PODERES); os poderes são só da Elemental e vão para a barra
		if (SLING_ONLY && frame == 252) {
			closeAll();
			boolean ok = !sling.actions(hero).contains("POWERS") && sling.actions(hero).contains(Slingshot.AC_SEED);
			AutoTest.log((ok ? "OK" : "FALHA") + " estilingue: so municao, sem poderes " + sling.actions(hero));
			show(new WndUseItem(null, sling));
		}
		if (SLING_ONLY && frame == 280) shot("druida_9_acoes_estilingue");
		if (SLING_ONLY && frame == 282) {
			closeAll();
			lvl0 = hero.lvl;
			hero.lvl = com.qsr.customspd.james.ArcaneBow.level(2);
			boolean before = com.qsr.customspd.james.Fists.unlocked(38);
			hero.subClass = com.qsr.customspd.james.ElementalForm.SUBCLASS;
			com.qsr.customspd.actors.hero.Talent.initSubclassTalents(hero);
			Druid.onChoose(hero);
			boolean ok = !before && com.qsr.customspd.james.PowerShortcut.find(hero, 38) != null
					&& com.qsr.customspd.james.PowerShortcut.find(hero, 14) != null;
			AutoTest.log((ok ? "OK" : "FALHA") + " druida: sem subclasse nao tem poder; Elemental ganha os poderes na barra");
			QuickSlotButton.refresh();
		}
		if (SLING_ONLY && frame == 310) shot("druida_10_elemental_barra");
		if (SLING_ONLY && frame == 312) {
			com.qsr.customspd.james.PowerShortcut.remove(hero, 38);
			com.qsr.customspd.james.PowerShortcut.remove(hero, 14);
			hero.subClass = MetaForm.SUBCLASS;
			com.qsr.customspd.actors.hero.Talent.initSubclassTalents(hero);
			boolean off = !com.qsr.customspd.james.Fists.unlocked(38);
			for (com.qsr.customspd.actors.hero.Talent t : new com.qsr.customspd.actors.hero.Talent[]{
					com.qsr.customspd.actors.hero.Talent.SC_FLAMELORD_1, com.qsr.customspd.actors.hero.Talent.SC_FLAMELORD_2,
					com.qsr.customspd.actors.hero.Talent.SC_FLAMELORD_3}) hero.upgradeTalent(t);
			boolean ok = off;
			for (int p : MetaForm.POWERS) ok &= com.qsr.customspd.james.PowerShortcut.find(hero, p) != null;
			AutoTest.log((ok ? "OK" : "FALHA") + " druida: Metamorfa sem os poderes da Elemental; cada animal vai para a barra");
			QuickSlotButton.refresh();
		}
		if (SLING_ONLY && frame == 340) shot("druida_11_metamorfa_barra");
		if (SLING_ONLY && frame == 342) {
			closeAll();
			for (int p : MetaForm.POWERS) com.qsr.customspd.james.PowerShortcut.remove(hero, p);
			hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.NONE;
			hero.lvl = lvl0;
			damageTable(hero, sling);
			step++;
			frame = 0;
		}
		if (SLING_ONLY) return;
		if (frame == 10) show(new WndSlingshot(sling, hero));
		if (frame == 40) shot("druida_1_municao");
		if (frame == 42) show(new WndBag(hero.belongings.backpack));
		if (frame == 70) shot("druida_2_mochila");
		if (frame == 72) show(new WndUseItem(null, sling));
		if (frame == 100) shot("druida_3_estilingue");
		if (frame == 102 && hero.belongings.weapon != null) show(new WndUseItem(null, hero.belongings.weapon));
		if (frame == 130) shot("druida_4_foice");
		//Metamorfa: as três formas ficam na barra
		if (frame == 132) {
			closeAll();
			metaTalents(hero);
			for (int p : MetaForm.POWERS)
				if (com.qsr.customspd.james.PowerShortcut.find(hero, p) == null) com.qsr.customspd.james.PowerShortcut.add(hero, p);
		}
		if (frame == 160) shot("druida_5_metamorfa");
		if (frame == 162) {
			closeAll();
			hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.NONE;
			step++;
			frame = 0;
		}
	}

	private static void scene(int s, Hero hero, Level l, Slingshot sling) {
		int row = y0 + H / 2, left = x0 + 1;
		if (frame == 1) {
			closeAll();
			setup(l, hero, row, left);
			if (!SCENES[s].startsWith("forma_") && !SCENES[s].startsWith("meta_")) rat(cell(left + 5, row));
			if (SCENES[s].equals("explosao") || SCENES[s].equals("veneno")) rat(cell(left + 6, row - 1));
			Dungeon.observe();
			GameScene.updateFog();
		}
		//a névoa às vezes fica parada no meio da cena: refaz a visão a cada quadro
		Arrays.fill(l.visited, true);
		Arrays.fill(l.mapped, true);
		Dungeon.observe();
		GameScene.updateFog();
		hideUi();
		camera();
		if (SCENES[s].startsWith("meta_")) {
			meta(s, hero, row, left);
			return;
		}
		if (SCENES[s].equals("armadilha")) {
			trapScene(s, hero, row, left, sling);
			return;
		}
		if (SCENES[s].equals("dano")) {
			damageScene(s, hero, row, left, sling);
			return;
		}
		if (SCENES[s].equals("talentos")) {
			talentScene(s, hero, row, left, sling);
			return;
		}
		//subclasse Elemental: vira o elemental e anda entre dois ratos, deixando o rastro
		if (SCENES[s].startsWith("forma_")) {
			if (frame == 2) {
				hero.subClass = ElementalForm.SUBCLASS;
				ElementalForm old = hero.buff(ElementalForm.class);
				if (old != null) old.detachQuiet();
				ElementalForm f = com.qsr.customspd.actors.buffs.Buff.affect(hero, ElementalForm.class);
				f.element = Arrays.asList(ElementalForm.NAMES).indexOf(SCENES[s].substring(6));
				f.left = 10;
				f.setImmunities();
				//a transformação (James 23/12): o desenho de antes é guardado para a Forma nascer do corpo
				com.watabou.gltextures.SmartTexture before = hero.sprite.texture;
				if (hero.sprite instanceof com.qsr.customspd.sprites.HeroSprite) ((com.qsr.customspd.sprites.HeroSprite) hero.sprite).updateArmor();
				com.qsr.customspd.james.FormFx.play(hero.sprite, before, f.element);
				//James 23/12: a câmera fica parada; só o personagem anda dentro da tela
				com.qsr.customspd.sprites.HeroSprite.followCamera = false;
				camX = hero.sprite.center().x;
				camY = hero.sprite.center().y;
				com.watabou.noosa.Camera.main.snapTo(camX, camY);
				int side = GRASS_ONLY ? 5 : 3;
				rat(cell(left + side, row - 1));
				rat(cell(left + side, row + 1));
			}
			int go = GRASS_ONLY ? 63 : 15; //na vitrine da grama ela só anda depois de se transformar
			if (frame >= go && frame <= go + 60 && frame % 12 == 3 && hero.ready) {
				int from = hero.pos, to = from + 1;
				hero.sprite.move(from, to);
				hero.move(to, true);
				hero.spendAndNext(1f);
			}
			//um rato entra no rastro de grama e fica preso
			if (GRASS_ONLY && frame >= 128 && frame < 160 && hero.ready) {
				Char r = Actor.findChar(cell(left + 5, row - 1));
				int to = hero.pos - 1;
				if (r != null && Actor.findChar(to) == null) {
					r.HP = r.HT = 50;
					r.sprite.move(r.pos, to);
					r.move(to, true);
					hero.spendAndNext(1f);
				}
			}
			//a câmera não sai do lugar: o jogo a puxa para o herói a cada passo, então trava de novo a cada quadro
			if (frame >= 2) com.watabou.noosa.Camera.main.snapTo(camX, camY);
			if (frame >= 3 && frame % 2 == 1) capture(String.format("druida_cena_%d_%s_%03d", s, SCENES[s], (frame - 3) / 2));
			if (frame > (GRASS_ONLY ? 190 : LENGTH)) {
				ElementalForm f = hero.buff(ElementalForm.class);
				if (f != null) f.detachQuiet();
				hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.NONE;
				AutoTest.log("OK previa druida cena " + SCENES[s]);
				com.qsr.customspd.sprites.HeroSprite.followCamera = true;
				step++;
				frame = 0;
			}
			return;
		}
		if (frame == 15) {
			if (!hero.ready) {
				if (++wait < 300) {
					frame--;
					return;
				}
			}
			wait = 0;
			int target = cell(left + 5, row);
			String n = SCENES[s];
			if (n.equals("pedrinha")) sling.new Pebble().cast(hero, target);
			else {
				Item ammo = n.equals("fogo") ? hero.belongings.getItem(Firebloom.Seed.class)
						: n.equals("gelo") ? hero.belongings.getItem(Icecap.Seed.class)
						: n.equals("veneno") ? hero.belongings.getItem(Sorrowmoss.Seed.class)
						: n.equals("explosao") ? hero.belongings.getItem(StoneOfBlast.class)
						: hero.belongings.getItem(StoneOfShock.class);
				if (ammo == null) AutoTest.log("FALHA previa druida: sem munição " + n);
				else sling.shootAmmo(hero, ammo, target);
			}
		}
		if (frame >= 3 && frame % 2 == 1) capture(String.format("druida_cena_%d_%s_%03d", s, SCENES[s], (frame - 3) / 2));
		if (frame > LENGTH) {
			AutoTest.log("OK previa druida cena " + SCENES[s]);
			step++;
			frame = 0;
		}
	}

	/** dano médio da pedrinha e da semente com força 10, 12 e 15 (500 tiros de cada), para a prévia */
	private static void damageTable(Hero hero, Slingshot sling) {
		int str = hero.STR;
		for (int f : new int[]{10, 12, 15}) {
			hero.STR = f;
			float p = 0, hand = 0;
			//a pedra de arremesso com a mão, no mesmo nível de melhoria do estilingue
			com.qsr.customspd.items.weapon.missiles.ThrowingStone stone = new com.qsr.customspd.items.weapon.missiles.ThrowingStone();
			stone.level(Math.max(0, sling.trueLevel()));
			for (int i = 0; i < 500; i++) {
				p += sling.damageRoll(hero);
				hand += stone.damageRoll(hero);
			}
			AutoTest.log(String.format(java.util.Locale.ROOT, "DANO forca=%d nivel=%d +%d mao=%.1f estilingue=%.1f x%.1f",
					f, hero.lvl, sling.trueLevel(), hand / 500, p / 500, Slingshot.force(hero)));
		}
		hero.STR = str;
	}

	/** James 22/12: a pedrinha e depois a semente da barra (toque no botão) no mesmo rato */
	private static void damageScene(int s, Hero hero, int row, int left, Slingshot sling) {
		final int target = cell(left + 5, row);
		Char rat = Actor.findChar(target);
		if (frame == 2 && rat != null) rat.HP = rat.HT = 120;
		if (frame == 20 && hero.ready && rat != null) {
			hp0 = rat.HP;
			sling.new Pebble().cast(hero, target);
		}
		if (frame == 60 && rat != null) {
			AutoTest.log("DANO cena pedrinha " + (hp0 - rat.HP));
			hp0 = rat.HP;
		}
		//um toque no botão de ação (canto direito) com a semente: mira sozinho no rato e atira pelo estilingue
		if (frame == 62 && hero.ready) {
			com.qsr.customspd.ui.ActionIndicator.Action a = com.qsr.customspd.ui.ActionIndicator.action;
			int before = hero.belongings.getItem(Firebloom.Seed.class) == null ? 0 : hero.belongings.getItem(Firebloom.Seed.class).quantity();
			if (a instanceof com.qsr.customspd.james.SlingQuick) a.doAction();
			Item rest = hero.belongings.getItem(Firebloom.Seed.class);
			int after = rest == null ? 0 : rest.quantity();
			AutoTest.log((after < before ? "OK" : "FALHA") + " estilingue: um toque no botao de acao atira a semente no rato");
		}
		if (frame == 96 && rat != null) {
			AutoTest.log("DANO cena semente " + (hp0 - rat.HP) + (rat.isAlive() ? "" : " (morreu)"));
			hp0 = rat.HP;
		}
		//a pedra rúnica também bate com a força do estilingue
		if (frame == 98 && hero.ready && rat != null && rat.isAlive()) {
			Item stone = hero.belongings.getItem(StoneOfShock.class);
			if (stone != null) sling.shootAmmo(hero, stone, rat.pos);
		}
		if (frame == 134 && rat != null) AutoTest.log("DANO cena runa " + (hp0 - rat.HP) + (rat.isAlive() ? "" : " (morreu)"));
		if (frame >= 3 && frame % 2 == 1) capture(String.format("druida_cena_%d_%s_%03d", s, SCENES[s], (frame - 3) / 2));
		if (frame > 150) {
			AutoTest.log("OK previa druida cena dano");
			step++;
			frame = 0;
		}
	}

	private static int hp0 = 0, lvl0 = 1;

	/** James 22/12: a pedrinha dispara a armadilha de fogo que se vê; a semente dispara a de choque escondida */
	private static void trapScene(int s, Hero hero, int row, int left, Slingshot sling) {
		final int fire = cell(left + 4, row), hidden = cell(left + 3, row + 1);
		if (frame == 2) {
			rat(cell(left + 5, row));
			Dungeon.level.setTrap(new com.qsr.customspd.levels.traps.BurningTrap().reveal(), fire);
			com.qsr.customspd.levels.Level.set(fire, com.qsr.customspd.levels.Terrain.TRAP);
			Dungeon.level.setTrap(new com.qsr.customspd.levels.traps.ShockingTrap().hide(), hidden);
			com.qsr.customspd.levels.Level.set(hidden, com.qsr.customspd.levels.Terrain.SECRET_TRAP);
			GameScene.updateMap(fire);
			GameScene.updateMap(hidden);
			new com.qsr.customspd.plants.Sungrass.Seed().collect();
		}
		if (frame == 20 && hero.ready) sling.new Pebble().cast(hero, fire);
		if (frame == 75 && hero.ready) {
			Item seed = hero.belongings.getItem(com.qsr.customspd.plants.Sungrass.Seed.class);
			if (seed != null) sling.shootAmmo(hero, seed, hidden);
			else AutoTest.log("FALHA previa druida: sem semente para a armadilha escondida");
		}
		if (frame >= 3 && frame % 2 == 1) capture(String.format("druida_cena_%d_%s_%03d", s, SCENES[s], (frame - 3) / 2));
		if (frame > 140) {
			boolean ok = Dungeon.level.traps.get(fire) == null || !Dungeon.level.traps.get(fire).active;
			boolean ok2 = Dungeon.level.traps.get(hidden) == null || !Dungeon.level.traps.get(hidden).active;
			AutoTest.log((ok && ok2 ? "OK" : "FALHA") + " previa druida cena armadilha (fogo "
					+ (ok ? "disparou" : "NAO disparou") + ", escondida " + (ok2 ? "disparou" : "NAO disparou") + ")");
			step++;
			frame = 0;
		}
	}

	private static com.qsr.customspd.ui.TalentsPane talentPane;
	private static float talentScroll;

	/** a tela de talentos da Druida (com a Metamorfa), em duas fotos: começo e fim da lista */
	private static void talentWindow(Hero hero) {
		if (frame == 164) {
			closeAll();
			metaTalents(hero);
			hero.lvl = 45;
			final com.qsr.customspd.ui.TalentsPane pane = new com.qsr.customspd.ui.TalentsPane(com.qsr.customspd.ui.TalentButton.Mode.UPGRADE);
			talentPane = pane;
			show(new Window() {
				{
					add(pane);
					pane.setRect(0, 0, 120, 10);
					float h = pane.content().height();
					int max = (int) (PixelScene.uiCamera.height - 12);
					resize(120, (int) Math.min(h, max));
					pane.setRect(0, 0, 120, Math.min(h, max));
					talentScroll = Math.max(0, h - max);
				}
			});
		}
		if (frame == 192) {
			AutoTest.shotWindow("druida_7_talentos_1", wnd);
			talentPane.scrollTo(0, talentScroll);
		}
		if (frame == 202) AutoTest.shotWindow("druida_7_talentos_2", wnd);
		if (frame == 204) {
			closeAll();
			hero.lvl = 1;
			hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.NONE;
			AutoTest.log("OK previa druida tela de talentos");
			step++;
			frame = 0;
		}
	}

	private static Rat sleeper, rooted;

	/** James 22/12, os 9 talentos: um vídeo com Pedra na Testa (rato dormindo), Raízes que Prendem e Jardim Vivo
	 *  (semente no outro rato), Faro de Armadilha (anda 1 casa e acha a escondida), Chá de Ervas (come) e
	 *  Amiga das Plantas (semente de fogo do lado dela, que não a queima). Todos os talentos no máximo. */
	private static void talentScene(int s, Hero hero, int row, int left, Slingshot sling) {
		final int trap = cell(left + 4, row + 2);
		if (frame == 2) {
			for (java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer> tier : hero.talents)
				for (com.qsr.customspd.actors.hero.Talent t : tier.keySet())
					if (t.name().startsWith("DR_")) tier.put(t, t.maxPoints);
			sleeper = rat(cell(left + 4, row));
			sleeper.state = sleeper.SLEEPING;
			rooted = rat(cell(left + 5, row - 2));
			Dungeon.level.setTrap(new com.qsr.customspd.levels.traps.ShockingTrap().hide(), trap);
			Level.set(trap, Terrain.SECRET_TRAP);
			GameScene.updateMap(trap);
			new com.qsr.customspd.plants.Sungrass.Seed().collect();
			new Firebloom.Seed().collect();
			hero.HP = hero.HT / 2;
		}
		//Pedra na Testa: o rato dormindo leva a pedrinha e fica tonto
		if (frame == 20 && hero.ready) sling.new Pebble().cast(hero, sleeper.pos);
		if (frame == 60) {
			boolean ok = sleeper.buff(com.qsr.customspd.actors.buffs.Paralysis.class) != null;
			AutoTest.log((ok ? "OK" : "FALHA") + " previa talentos: pedra na testa " + (ok ? "deixou tonto" : "NAO deixou tonto"));
			sleeper.state = sleeper.PASSIVE;
		}
		//Raízes que Prendem e Jardim Vivo: a semente no outro rato
		if (frame == 75 && hero.ready) {
			Item seed = hero.belongings.getItem(com.qsr.customspd.plants.Sungrass.Seed.class);
			if (seed != null) sling.shootAmmo(hero, seed, rooted.pos);
		}
		if (frame == 115) {
			boolean ok = rooted.buff(com.qsr.customspd.actors.buffs.Roots.class) != null;
			boolean grass = Dungeon.level.map[rooted.pos] == Terrain.HIGH_GRASS || Dungeon.level.map[rooted.pos + 1] == Terrain.HIGH_GRASS;
			AutoTest.log((ok && grass ? "OK" : "FALHA") + " previa talentos: raizes " + (ok ? "prenderam" : "NAO prenderam")
					+ ", mato " + (grass ? "brotou" : "NAO brotou"));
			sleeper.state = sleeper.PASSIVE;
			rooted.state = rooted.PASSIVE;
		}
		//Faro de Armadilha: anda 1 casa e a armadilha escondida a 3 casas aparece
		if (frame == 130 && hero.ready) {
			hero.handle(cell(left + 1, row));
			hero.next();
		}
		if (frame == 170) {
			boolean ok = Dungeon.level.map[trap] == Terrain.TRAP;
			AutoTest.log((ok ? "OK" : "FALHA") + " previa talentos: faro de armadilha " + (ok ? "achou" : "NAO achou") + " a escondida");
		}
		//Chá de Ervas: come e o mato brota em volta
		if (frame == 185 && hero.ready) {
			com.qsr.customspd.items.food.Food food = new com.qsr.customspd.items.food.Food();
			food.collect();
			hero.HP = hero.HT / 2;
			int before = hero.HP;
			food.execute(hero, com.qsr.customspd.items.food.Food.AC_EAT);
			hero.next();
			AutoTest.log("OK previa talentos: cha de ervas comeu (vida " + before + " -> " + hero.HP + ")");
		}
		//Amiga das Plantas: semente de fogo do lado dela; o fogo pega no mato e não a queima
		if (frame == 250 && hero.ready) {
			Item seed = hero.belongings.getItem(Firebloom.Seed.class);
			if (seed != null) sling.shootAmmo(hero, seed, cell(left + 2, row));
		}
		if (frame == 320) {
			boolean ok = hero.buff(com.qsr.customspd.actors.buffs.Burning.class) == null;
			AutoTest.log((ok ? "OK" : "FALHA") + " previa talentos: amiga das plantas " + (ok ? "nao queimou" : "QUEIMOU"));
		}
		if (frame >= 3 && frame % 2 == 1) capture(String.format("druida_cena_%d_%s_%03d", s, SCENES[s], (frame - 3) / 2));
		if (frame > 340) {
			AutoTest.log("OK previa druida cena talentos");
			step++;
			frame = 0;
		}
	}

	private static Rat rat(int c) {
		Rat r = new Rat();
		r.pos = c;
		r.state = r.PASSIVE;
		GameScene.add(r);
		r.HT = r.HP = 999;
		return r;
	}

	/** Metamorfa com um ponto em cada forma */
	private static void metaTalents(Hero hero) {
		hero.subClass = MetaForm.SUBCLASS;
		com.qsr.customspd.actors.hero.Talent.initSubclassTalents(hero);
		com.qsr.customspd.actors.hero.Talent[] meta = {com.qsr.customspd.actors.hero.Talent.SC_FLAMELORD_1,
				com.qsr.customspd.actors.hero.Talent.SC_FLAMELORD_2, com.qsr.customspd.actors.hero.Talent.SC_FLAMELORD_3};
		for (java.util.LinkedHashMap<com.qsr.customspd.actors.hero.Talent, Integer> tier : hero.talents)
			for (com.qsr.customspd.actors.hero.Talent t : meta) if (tier.containsKey(t)) tier.put(t, 1);
	}

	/** Metamorfa (James 22/12: vídeo lento, câmera parada, ver andar e atacar parado): vira o animal pelo
	 *  poder, anda 4 casas, ataca 3 vezes o rato ao lado sem sair do lugar, volta andando 4 casas e, no fim,
	 *  mostra a animação de morrer (só o desenho), para o vídeo usar todos os quadros da folha. */
	private static void meta(int s, Hero hero, int row, int left) {
		int form = Arrays.asList(MetaForm.NAMES).indexOf(SCENES[s].substring(5));
		if (frame == 2) {
			Game.fixedStep = 1 / 120f;
			com.qsr.customspd.sprites.HeroSprite.followCamera = false;
			metaTalents(hero);
			//o escudo do urso não passa para a cena seguinte
			com.qsr.customspd.actors.buffs.Barrier shield = hero.buff(com.qsr.customspd.actors.buffs.Barrier.class);
			if (shield != null) shield.detach();
			Fists book = Fists.of(hero);
			if (book != null) book.gain(100);
			dummy = rat(cell(left + 5, row));
			//atrás do rato, outro rato segura o empurrão do urso: assim dá para ver o golpe parado
			if (form == MetaForm.URSO) rat(cell(left + 6, row));
		}
		//vira o animal assim que puder agir
		if (frame >= 20 && frame < 100 && MetaForm.current(hero) != form && hero.ready) {
			Fists book = Fists.of(hero);
			if (book != null) book.choose(hero, MetaForm.POWERS[form]);
		}
		boolean animal = MetaForm.current(hero) == form;
		//na vitrine a energia fica cheia, para a forma durar a cena inteira (no jogo são 8 turnos)
		if (animal && Fists.of(hero) != null) Fists.of(hero).gain(100);
		//cada ação espera a anterior acabar (a Druida pronta) e a sua hora chegar
		if (act < ACT_AT.length && frame >= ACT_AT[act] + late && animal && hero.ready) {
			if (act == 0) hero.handle(cell(left + 4, row));          //anda 4 casas até o rato
			else if (act == 4) hero.handle(cell(left, row));         //volta andando 4 casas
			else { dummy.HP = dummy.HT; hero.handle(dummy.pos); }    //três ataques parados
			hero.next();
			late = Math.max(late, frame - ACT_AT[act]);
			act++;
		}
		if (animal) reached = true;
		//voltou e parou: um tempo parado e depois a animação de morrer
		if (dieAt < 0 && animal && act >= ACT_AT.length && hero.ready && hero.curAction == null
				&& frame >= ACT_AT[ACT_AT.length - 1] + late + 20) dieAt = frame + 45;
		if (dieAt > 0 && frame == dieAt) hero.sprite.die();
		boolean done = dieAt > 0 ? frame >= dieAt + 110
				: act >= ACT_AT.length && !animal && frame >= ACT_AT[ACT_AT.length - 1] + late + 100;
		String phase = dieAt > 0 && frame >= dieAt ? "morre" : PHASE[act];
		if (frame >= 3 && !done && frame <= 900 && frame % 3 == 0)
			capture(String.format("druida_cena_%d_%s_%03d_%s", s, SCENES[s], frame / 3, phase));
		if (done || frame > 900) {
			//espera o golpe terminar: trocar o desenho no meio do golpe deixa a Druida parada para sempre
			if (!hero.ready && ++wait < 240) return;
			wait = 0;
			hero.curAction = null;
			if (dieAt > 0) hero.sprite.idle();
			dieAt = -1;
			MetaForm m = hero.buff(MetaForm.class);
			if (m != null) m.detach();
			hero.subClass = com.qsr.customspd.actors.hero.HeroSubClass.NONE;
			Game.fixedStep = 1 / 30f;
			com.qsr.customspd.sprites.HeroSprite.followCamera = true;
			AutoTest.log((reached ? "OK" : "FALHA") + " previa druida cena " + SCENES[s] + (reached ? "" : " (nao virou o animal)"));
			reached = false;
			act = 0;
			late = 0;
			step++;
			frame = 0;
		}
	}

	private static void setup(Level l, Hero hero, int row, int left) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (int dy = 0; dy < H; dy++) {
			for (int dx = 0; dx < W; dx++) {
				int c = cell(x0 + dx, y0 + dy);
				if (l.traps.get(c) != null) l.traps.remove(c);
				if (l.map[c] != Terrain.EMPTY) {
					Level.set(c, Terrain.EMPTY);
					GameScene.updateMap(c);
				}
			}
		}
		for (com.qsr.customspd.actors.blobs.Blob b : l.blobs.values()) b.fullyClear();
		hero.pos = cell(left, row);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
	}

	private static int cell(int x, int y) {
		return x + y * Dungeon.level.width();
	}

	private static boolean findArea(Level l) {
		int w = l.width();
		int best = -1, bestFree = -1;
		for (int y = 4; y + H + 3 < l.height(); y++) {
			for (int x = 3; x + W + 3 < w; x++) {
				int free = 0;
				for (int dy = -2; dy <= H + 1; dy++) {
					for (int dx = -2; dx <= W + 1; dx++) {
						int c = x + dx + (y + dy) * w;
						if (l.passable[c] && !l.solid[c] && !l.pit[c] && l.map[c] != Terrain.DOOR && l.map[c] != Terrain.OPEN_DOOR) free++;
					}
				}
				if (free > bestFree) {
					bestFree = free;
					best = x + y * w;
				}
			}
		}
		if (best < 0) return false;
		x0 = best % w;
		y0 = best / w;
		return true;
	}

	private static void show(Window w) {
		closeAll();
		wnd = w;
		GameScene.show(w);
	}

	private static void closeAll() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	private static void hideUi() {
		for (Gizmo g : Game.scene().snapshot()) {
			if (g == null) continue;
			if (g instanceof Window) ((Window) g).hide();
			else if (g.camera == PixelScene.uiCamera) g.visible = false;
		}
	}

	private static void camera() {
		float cx = (x0 + W / 2f + 0.5f) * DungeonTilemap.SIZE, cy = (y0 + H / 2f - 0.5f) * DungeonTilemap.SIZE;
		Camera.main.zoom(ZOOM);
		Camera.main.snapTo(cx, cy);
	}

	private static void shot(String name) {
		int bw = Gdx.graphics.getBackBufferWidth(), bh = Gdx.graphics.getBackBufferHeight();
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, bw, bh);
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), pixmap, -1, true);
		pixmap.dispose();
		AutoTest.log("OK previa druida " + name);
	}

	private static void capture(String name) {
		float wx = (x0 - 1) * DungeonTilemap.SIZE, wy = (y0 - 2) * DungeonTilemap.SIZE;
		int ww = (W + 2) * DungeonTilemap.SIZE * ZOOM, hh = (H + 3) * DungeonTilemap.SIZE * ZOOM;
		Point p = Camera.main.cameraToScreen(wx, wy);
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
