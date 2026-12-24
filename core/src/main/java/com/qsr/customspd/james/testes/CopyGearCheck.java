package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.LeatherArmor;
import com.qsr.customspd.items.armor.PlateArmor;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.items.wands.WandOfDisintegration;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfFrost;
import com.qsr.customspd.items.wands.WandOfLightning;
import com.qsr.customspd.items.wands.WandOfLivingEarth;
import com.qsr.customspd.items.wands.WandOfMagicMissile;
import com.qsr.customspd.items.wands.WandOfPrismaticLight;
import com.qsr.customspd.items.wands.WandOfRegrowth;
import com.qsr.customspd.items.weapon.melee.Greatsword;
import com.qsr.customspd.items.weapon.melee.Longsword;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.james.ClassEdge;
import com.qsr.customspd.james.PactCopy;
import com.qsr.customspd.james.PactGear;
import com.qsr.customspd.james.Staves;
import com.qsr.customspd.james.Treasure;
import com.qsr.customspd.james.WndPactCopy;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndBlacksmith;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * Equipamento da Cópia do Pacto: o menu do Sino dá e devolve os itens com as regras do Fantasminha, a varinha atira de
 * longe gastando a carga dela, cada postura faz o que diz e o equipamento continua com o herói quando a cópia cai.
 * JAMES_VITRINE=equipar roda só isto e tira as fotos do menu e das cópias.
 */
public class CopyGearCheck {

	public static final boolean ON = "equipar".equals(System.getenv("JAMES_VITRINE"));

	/** inimigo que não anda nem bate */
	public static class Foe extends Rat {
		final ArrayList<Integer> hits = new ArrayList<>();
		{ state = HUNTING; }
		@Override protected boolean act() { spend(TICK); return true; }
		@Override public int defenseSkill(Char enemy) { return 0; }
		@Override public int drRoll() { return 0; }
		@Override public void damage(int dmg, Object src) {
			int before = HP;
			super.damage(dmg, src);
			hits.add(before - HP);
		}
	}

	private static final Class<?>[] WANDS = {WandOfMagicMissile.class, WandOfFireblast.class, WandOfFrost.class, WandOfLightning.class,
			WandOfDisintegration.class, WandOfPrismaticLight.class, WandOfLivingEarth.class, WandOfBlastWave.class,
			Staves.Meteor.class, Staves.Vampire.class, Staves.Storm.class, Staves.Void.class};

	private static final int MENU = 0, SHOTS = 1, EMPTY = SHOTS + WANDS.length, DEFENSE = EMPTY + 1, ATTACK = DEFENSE + 1, FALL = ATTACK + 1, END = FALL + 1;

	private static int step = 0, frames = 0, turns = 0, photo = 0;
	private static boolean started = false, over = false;
	private static PactCopy copy;
	private static Foe foe;
	private static DamageWand wand;
	private static int was;

	static void reset() {
		step = 0;
		started = over = false;
	}

	/** devolve true enquanto ainda está conferindo; chamado a cada quadro */
	static boolean frame() {
		if (over) return false;
		Hero hero = Dungeon.hero;
		if (step == 0 && !started) {
			if (!PowerCheck.findField()) {
				AutoTest.log("FALHA equipar a cópia: NAO RODOU, sem campo");
				over = true;
				return false;
			}
			Game.fixedStep = 0.1f;
			frames = 0;
		}
		if (++frames > 900) {
			report("não terminou");
			return true;
		}
		if (!hero.ready || !Actor.isActing(hero) || hero.sprite.isMoving) return true;
		try {
			if (step == END) {
				Game.fixedStep = 0;
				close();
				over = true;
				return false;
			}
			if (!started) {
				started = true;
				turns = 0;
				begin(hero);
			} else if (turns < length()) {
				turns++;
				if (step > MENU) hero.rest(false);
			} else {
				report(result(hero));
			}
		} catch (Throwable e) {
			StringBuilder where = new StringBuilder(e.toString());
			for (int i = 0; i < Math.min(4, e.getStackTrace().length); i++) where.append(" | ").append(e.getStackTrace()[i]);
			report(where.toString());
		}
		return true;
	}

	private static String title() {
		if (step == MENU) return "menu";
		if (step < EMPTY) return WANDS[step - SHOTS].getSimpleName();
		return step == EMPTY ? "varinha sem carga" : step == DEFENSE ? "postura Defesa" : step == ATTACK ? "postura Ataque" : "cópia caiu";
	}

	private static void report(String bad) {
		AutoTest.log((bad.isEmpty() ? "OK" : "FALHA") + " equipar a cópia: " + title() + (foe != null && step > MENU && !foe.hits.isEmpty() ? ", dano " + foe.hits : "") + (bad.isEmpty() ? "" : ": " + bad));
		step++;
		started = false;
		frames = 0;
	}

	private static int length() {
		return step == MENU ? 0 : step < EMPTY ? 3 : step == EMPTY ? 14 : step == ATTACK ? 9 : step == DEFENSE ? 6 : 1;
	}

	private static Foe foe(int x, int y) {
		Foe f = new Foe();
		f.pos = PowerCheck.cell(x, y);
		GameScene.add(f);
		f.HP = f.HT = 1000000;
		return f;
	}

	/** campo limpo com o Doppelgänger, uma cópia ao lado dele e nada equipado */
	private static void field(Hero hero) {
		close();
		//quem some sem cair deixa a aura na tela
		for (PactCopy c : copies()) c.sprite.clearAura();
		PowerCheck.prepare(hero, HeroClass.SUMMONER, HeroSubClass.DOPPELGANGER);
		hero.STR = 18;
		for (int i = 0; i < 2; i++) {
			PactGear.of(hero, i).weapon(null);
			PactGear.of(hero, i).armor(null);
			PactGear.of(hero, i).posture(PactGear.Posture.ATTACK);
		}
		foe = null;
		PactCopy.create(hero, 1);
		copy = copies().get(0);
	}

	private static ArrayList<PactCopy> copies() {
		ArrayList<PactCopy> all = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy && m.isAlive()) all.add((PactCopy) m);
		return all;
	}

	private static void place(Char ch, int x, int y) {
		ch.pos = PowerCheck.cell(x, y);
		ch.sprite.place(ch.pos);
	}

	private static <T extends Item> T ready(T item, int level) {
		item.identify();
		item.level(level);
		item.cursed = false;
		return item;
	}

	private static void begin(Hero hero) throws Exception {
		field(hero);
		if (step >= SHOTS && step <= EMPTY) {
			wand = ready((DamageWand) (step == EMPTY ? WandOfMagicMissile.class : WANDS[step - SHOTS]).newInstance(), 3);
			wand.curCharges = step == EMPTY ? 0 : wand.maxCharges;
			was = wand.curCharges;
			PactGear.of(hero, 0).wand(wand);
			place(copy, 1, 0);
			if (step != EMPTY) foe = foe(5, 0);
		} else if (step == DEFENSE || step == ATTACK) {
			PactGear.of(hero, 0).weapon(ready(new Longsword(), 0));
			PactGear.of(hero, 0).posture(step == DEFENSE ? PactGear.Posture.DEFENSE : PactGear.Posture.ATTACK);
			place(copy, 2, 0);
			foe = foe(8, 0);
		}
		Dungeon.observe();
	}

	private static String result(Hero hero) throws Exception {
		String bad = "";
		if (step == MENU) return menu(hero);
		if (step < EMPTY) {
			int shots = was - wand.curCharges;
			if (shots < 2) bad += " atirou " + shots + " vez em 3 turnos";
			if (foe.hits.size() < shots) bad += " tiros sem dano";
			boolean fire = wand instanceof WandOfFireblast;
			//o corte da varinha do Invocador vale antes dos 80% da cópia
			float lo = ClassEdge.wand(hero, fire ? 4 : wand.min(3)) * 0.8f - 1, hi = ClassEdge.wand(hero, fire ? 8 : wand.max(3)) * 0.8f + 1;
			//fogo no chão, empurrão e raio somam dano próprio; o tiro nunca passa do máximo
			if (!foe.hits.isEmpty() && (foe.hits.get(0) < lo || foe.hits.get(0) > hi)) bad += " dano " + foe.hits.get(0) + " fora de " + lo + " a " + hi;
			if (Dungeon.level.distance(copy.pos, foe.pos) < 3) bad += " foi para perto em vez de atirar";
			if (hero.HP < hero.HT / 2) bad += " feriu o herói";
			return bad;
		}
		if (step == EMPTY) return wand.curCharges == 1 ? "" : "voltaram " + wand.curCharges + " cargas em 14 turnos, certo 1";
		if (step == DEFENSE) {
			if (!foe.hits.isEmpty()) bad += " atacou quem estava longe";
			if (Dungeon.level.distance(copy.pos, hero.pos) > 2) bad += " saiu de perto do herói";
			//quem chega perto do herói apanha
			place(foe, 3, 0);
			for (int i = 0; i < 3; i++) if (!copyWouldFight()) bad += " não defende o herói";
			return bad;
		}
		if (step == ATTACK) return foe.hits.isEmpty() ? "não atacou" : "";
		//caiu: o equipamento continua guardado e o exército nasce com um equipamento para cada
		Longsword sword = ready(new Longsword(), 0);
		PlateArmor plate = ready(new PlateArmor(), 0);
		PactGear.of(hero, 0).weapon(sword);
		PactGear.of(hero, 1).armor(plate);
		copy.die(null);
		PactCopy.create(hero, PactCopy.MAX);
		ArrayList<PactCopy> two = copies();
		if (two.size() != 2) return "nasceram " + two.size();
		if (two.get(0).gear() == two.get(1).gear()) bad += " as duas usam o mesmo equipamento";
		for (PactCopy c : two) if (c.gear().weapon() != sword && c.gear().armor() != plate) bad += " nasceu sem equipamento";
		if (hero.belongings.backpack.contains(sword) || Dungeon.level.heaps.get(copy.pos) != null) bad += " o item saiu da cópia";
		return bad;
	}

	private static boolean copyWouldFight() throws Exception {
		Method m = PactCopy.class.getDeclaredMethod("engages", Char.class);
		m.setAccessible(true);
		return (Boolean) m.invoke(copy, foe);
	}

	// ---------- o menu, tocando nos quadros de verdade ----------

	private static void find(Group g, ArrayList<WndBlacksmith.ItemButton> out) {
		for (Gizmo m : g.snapshot()) {
			if (m instanceof WndBlacksmith.ItemButton) out.add((WndBlacksmith.ItemButton) m);
			else if (m instanceof Group) find((Group) m, out);
		}
	}

	private static void tap(WndBlacksmith.ItemButton b) throws Exception {
		Method m = WndBlacksmith.ItemButton.class.getDeclaredMethod("onClick");
		m.setAccessible(true);
		m.invoke(b);
	}

	/** toca no quadro vazio e escolhe o item na mochila que abriu; false = a mochila não abriu */
	private static boolean give(WndBlacksmith.ItemButton b, Item item) throws Exception {
		tap(b);
		for (Gizmo g : Game.scene().snapshot()) {
			if (!(g instanceof WndBag)) continue;
			Field f = WndBag.class.getDeclaredField("selector");
			f.setAccessible(true);
			WndBag.ItemSelector s = (WndBag.ItemSelector) f.get(g);
			((WndBag) g).hide();
			if (!s.itemSelectable(item)) return false;
			s.onSelect(item);
			return true;
		}
		return false;
	}

	private static Item bell(Hero hero) {
		Treasure.PactBell bell = new Treasure.PactBell();
		bell.identify();
		hero.belongings.artifact = bell;
		return bell;
	}

	private static ArrayList<WndBlacksmith.ItemButton> open(Hero hero) {
		close();
		bell(hero).execute(hero, "COPY");
		ArrayList<WndBlacksmith.ItemButton> slots = new ArrayList<>();
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof WndPactCopy) find((Group) g, slots);
		return slots;
	}

	private static String menu(Hero hero) throws Exception {
		String bad = "";
		ArrayList<Item> bag = hero.belongings.backpack.items;
		bag.clear();
		Longsword sword = ready(new Longsword(), 1);
		LeatherArmor leather = ready(new LeatherArmor(), 1);
		WandOfFrost frost = ready(new WandOfFrost(), 1);
		bag.add(sword);
		bag.add(leather);
		bag.add(frost);

		ArrayList<WndBlacksmith.ItemButton> slots = open(hero);
		if (slots.size() != 4) return "quadros=" + slots.size() + ", certo 4 (2 por cópia)";
		PactGear.Build one = PactGear.of(hero, 0), two = PactGear.of(hero, 1);
		if (!give(slots.get(0), sword) || one.weapon() != sword || bag.contains(sword)) bad += " não deu a arma";
		if (!give(slots.get(1), leather) || one.armor() != leather || bag.contains(leather)) bad += " não deu a armadura";
		if (!give(slots.get(2), frost) || two.wand() != frost || two.weapon() != null || bag.contains(frost)) bad += " não deu a varinha";
		tap(slots.get(0));
		if (one.weapon() != null || !bag.contains(sword)) bad += " não devolveu a arma";
		tap(slots.get(2));
		if (two.wand() != null || !bag.contains(frost)) bad += " não devolveu a varinha";
		//a varinha entra no mesmo quadro de onde a arma saiu
		if (!give(slots.get(0), frost) || one.wand() != frost || one.weapon() != null) bad += " varinha não entrou no lugar da arma";

		Longsword unknown = new Longsword();
		Longsword cursed = ready(new Longsword(), 0);
		cursed.cursed = true;
		hero.STR = 12;
		if (WndPactCopy.refuse(unknown, hero) == null) bad += " aceitou item desconhecido";
		if (WndPactCopy.refuse(cursed, hero) == null) bad += " aceitou item amaldiçoado";
		if (WndPactCopy.refuse(ready(new Greatsword(), 0), hero) == null) bad += " aceitou item pesado demais";
		if (WndPactCopy.refuse(ready(new MagesStaff(new WandOfFrost()), 0), hero) == null) bad += " aceitou item único";
		if (WndPactCopy.refuse(ready((Wand) new WandOfRegrowth(), 0), hero) == null) bad += " aceitou varinha sem dano";
		close();
		hero.subClass = HeroSubClass.NECROMANCER;
		if (open(hero).size() != 2) bad += " quem não é Doppelgänger devia ter 2 quadros";
		close();
		return bad;
	}

	private static void close() {
		for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
	}

	// ---------- fotos ----------

	/** roda as checagens e depois tira as fotos: menu, cópias paradas e tiro da varinha */
	static void show(String dir) {
		if (frame()) return;
		Hero hero = Dungeon.hero;
		if (photo == 0) {
			field(hero);
			hero.belongings.backpack.items.clear();
			copy.sprite.clearAura();
			copy.destroy();
			copy.sprite.killAndErase();
			PactGear.of(hero, 0).weapon(ready(new Longsword(), 2));
			PactGear.of(hero, 0).armor(ready(new PlateArmor(), 1));
			PactGear.of(hero, 1).wand(ready(new WandOfFireblast(), 3));
			PactGear.of(hero, 1).wand().curCharges = 5;
			PactGear.of(hero, 1).armor(ready(new LeatherArmor(), 2));
			PactGear.of(hero, 1).posture(PactGear.Posture.DEFENSE);
			PactCopy.create(hero, 2);
			place(copies().get(0), 1, -1);
			place(copies().get(1), 1, 1);
			Dungeon.observe();
			Game.fixedStep = 1 / 30f;
		}
		if (photo != 133) Camera.main.zoom(6);
		Camera.main.snapTo((hero.pos % Dungeon.level.width() + 1.5f) * DungeonTilemap.SIZE, (hero.pos / Dungeon.level.width() + 0.5f) * DungeonTilemap.SIZE);
		if (photo == 130) grab(dir, "equipar_copias");
		if (photo == 132) {
			//tamanho de verdade no jogo, para ver se os olhos aparecem
			Camera.main.zoom(com.qsr.customspd.scenes.PixelScene.defaultZoom);
		}
		if (photo == 133) grab(dir, "equipar_tamanho_real");
		if (photo == 135) open(hero);
		if (photo == 150) grab(dir, "equipar_menu");
		if (photo == 151) {
			close();
			foe = foe(5, 1);
			PactGear.of(hero, 1).posture(PactGear.Posture.ATTACK);
			Dungeon.observe();
			hero.rest(false);
		}
		if (photo > 151 && photo < 180) grab(dir, "equipar_tiro_" + photo);
		if (++photo > 185) {
			Game.fixedStep = 0;
			AutoTest.log("OK vitrine equipar");
			AutoTest.finish();
		}
	}

	private static void grab(String dir, String name) {
		Pixmap all = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(dir + "/" + name + ".png"), all, 1, true);
		all.dispose();
	}
}
