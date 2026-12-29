package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.MailArmor;
import com.qsr.customspd.items.potions.PotionOfFrost;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.weapon.melee.Longsword;
import com.qsr.customspd.james.Appraiser;
import com.qsr.customspd.james.Forja;
import com.qsr.customspd.james.Fragments;
import com.qsr.customspd.james.Rarity;
import com.qsr.customspd.james.SalvageBench;
import com.qsr.customspd.james.WndRegion;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;

/**
 * Teste da Bancada, da Forja e do Avaliador juntos (JAMES_VITRINE=bancada): o que cada um aceita, quanto a Bancada
 * rende de verdade em armadura e em arma, se o hidden grade does not leak e se o Avaliador está na vila.
 */
public class BenchShow {

	public static final boolean ON = "bancada".equals(System.getenv("JAMES_VITRINE"));

	private static int step = 0, wait = 0;

	/** a prévia continua durante a viagem até a vila */
	public static boolean busy() { return ON && step > 0; }
	private static boolean ok = true;

	private static void check(String label, boolean good) {
		ok &= good;
		AutoTest.log((good ? "OK" : "FALHA") + " bancada: " + label);
	}

	private static <T extends Item> T add(T item) {
		Dungeon.hero.belongings.backpack.items.add(item);
		return item;
	}

	private static MailArmor armor(int rarity, boolean identified) {
		MailArmor a = add(new MailArmor());
		a.rarity = rarity;
		if (identified) a.identify();
		return a;
	}

	/** desmonta e confere que o item sumiu e que só o tipo certo de fragmento aumentou */
	private static void dismantle(String label, Item item, int kind, int expected) {
		Hero hero = Dungeon.hero;
		int[] before = new int[Fragments.KINDS];
		for (int k = 0; k < before.length; k++) before[k] = Fragments.count(hero, k);
		boolean good = SalvageBench.canSalvage(item);
		SalvageBench.dismantle(hero, item);
		for (int k = 0; k < before.length; k++) good &= Fragments.count(hero, k) - before[k] == (k == kind ? expected : 0);
		check("dismantle " + label + " gave " + (Fragments.count(hero, kind) - before[kind]) + " (expected " + expected + ")",
				good && !hero.belongings.backpack.items.contains(item));
	}

	private static void rules() {
		Hero hero = Dungeon.hero;
		check("unidentified armor refused", !SalvageBench.canSalvage(armor(0, false)) && !SalvageBench.canSalvage(armor(3, false)));
		int mail = 1 + new MailArmor().tier / 2;
		for (int g = 1; g <= 3; g++) { //achada: só o bônus do grau
			MailArmor found = armor(g, true);
			found.giftRarity = g;
			dismantle("found armor grade " + g, found, Fragments.ARMOR, mail + new int[]{0, 5, 10, 20}[g]);
		}
		dismantle("forged legendary armor", armor(3, true), Fragments.ARMOR, mail + 20 + 52);
		boolean fair = true;
		for (int g = 0; g < 3; g++) { //subir de grau e desmontar nunca devolve mais do que custou
			for (Item i : new Item[]{new Longsword(), new WandOfFireblast()}) {
				i.rarity = i.giftRarity = g;
				int before = SalvageBench.value(i), cost = Forja.cost(i);
				i.rarity++;
				fair &= SalvageBench.value(i) - before < cost;
			}
		}
		check("forging and dismantling never pays off", fair);
		com.qsr.customspd.items.weapon.melee.MagesStaff staff = new com.qsr.customspd.items.weapon.melee.MagesStaff(new WandOfFireblast());
		staff.rarity = 3;
		staff.updateWand(false);
		Wand lent = staff.heldWand();
		lent.level(0);
		com.watabou.utils.Bundle saved = new com.watabou.utils.Bundle();
		saved.put("w", lent);
		check("grade lent by the staff gives nothing", lent.rarity == 3 && SalvageBench.value(lent) == SalvageBench.WAND
				&& SalvageBench.value((Item) saved.get("w")) == SalvageBench.WAND);
		dismantle("armor +2", armor(0, true).upgrade(2), Fragments.ARMOR, 1 + new MailArmor().tier / 2 + 10);
		Longsword sword = add(new Longsword());
		sword.identify();
		dismantle("sword +3", sword.upgrade(3), Fragments.WEAPON, 1 + sword.tier / 2 + 15);
		Longsword gift = add(new Longsword());
		gift.upgrade(3);
		gift.rarity = gift.giftRarity = 1;
		gift.giftLevel = 3;
		gift.identify();
		dismantle("rare gift sword", gift, Fragments.WEAPON, 1 + gift.tier / 2 + 5);

		//grau oculto: rara e comum com alarme falso têm de parecer iguais em tudo
		Wand rare = add(new WandOfFireblast()), common = add(new WandOfFireblast());
		rare.rarity = 2;
		rare.updateLevel();
		boolean hint = Appraiser.firstAppraisal(rare);
		Appraiser.firstAppraisal(common);
		common.hint = 1;
		rare.curCharges = common.curCharges;
		String leak = "";
		if (!hint || !Rarity.hidden(rare)) leak += " hint";
		if (!rare.title().equals(common.title())) leak += " title";
		if (!rare.info().equals(common.info())) leak += " info";
		if (!rare.status().equals(common.status())) leak += " charges";
		if (!Forja.info(rare).equals(Forja.info(common)) || !Forja.blocked(hero, rare).equals(Forja.blocked(hero, common))) leak += " forge";
		if (!SalvageBench.shown(rare).equals(SalvageBench.shown(common))) leak += " bench";
		if ((rare.emitter() == null) != (common.emitter() == null)) leak += " glow";
		check("hidden grade does not leak" + (leak.isEmpty() ? "" : ":" + leak + " | " + rare.status() + " " + common.status() + " | " + rare.info() + " | " + common.info()), leak.isEmpty());
		Item.curUser = hero;
		for (int i = 0; i < 12; i++) { rare.curCharges = 1; rare.wandUsed(); }
		check("use reveals the grade after the first appraisal", Rarity.shown(rare) == 2);
		boolean found = Appraiser.deepAppraisal(common, hero);
		check("common item can go to the forge", !found && Rarity.known(common) && !Rarity.hidden(common));
		PotionOfFrost potion = add(new PotionOfFrost());
		check("appraised potion is identified", !Appraiser.firstAppraisal(potion) && potion.isIdentified());
	}

	/** armas e armaduras achadas: grau de nascença igual na mesma semente, escondido, rendendo só o bônus do grau */
	private static void born() {
		String level = Dungeon.levelName;
		int[] low = new int[4], high = new int[4];
		boolean same = true, gift = true, bench = true, hidden = true;
		try {
			for (String name : com.qsr.customspd.james.Floors.path()) {
				Dungeon.levelName = name;
				for (int n = 0; n < 40; n++) {
					Item item = n % 2 == 0 ? com.qsr.customspd.items.Generator.randomWeapon(n % 5) : com.qsr.customspd.items.Generator.randomArmor(n % 5);
					int grade = item.rarity;
					(com.qsr.customspd.james.Scaling.floor() <= 10 ? low : high)[grade]++;
					Rarity.born(item);
					same &= item.rarity == grade;
					gift &= item.giftRarity == grade;
					hidden &= Rarity.shown(item) == 0;
					int value = SalvageBench.value(item);
					Rarity.plain(item);
					bench &= value - SalvageBench.value(item) == new int[]{0, 5, 10, 20}[grade];
				}
			}
		} finally {
			Dungeon.levelName = level;
		}
		check("born grades, floors up to 10 " + java.util.Arrays.toString(low) + ", deeper " + java.util.Arrays.toString(high),
				low[0] > 340 && low[1] > 0 && high[1] > 400 && high[2] > 120 && high[3] > 10);
		check("born grade: same seed " + same + ", gift " + gift + ", hidden " + hidden + ", grade bonus " + bench, same && gift && hidden && bench);
		boolean wands = true;
		int graded = 0;
		for (int i = 0; i < 200; i++) {
			Item wand = new WandOfFireblast().random();
			if (wand.rarity > 0) graded++;
			wand.level(0);
			wands &= SalvageBench.value(wand) == SalvageBench.value(new WandOfFireblast()) + new int[]{0, 5, 10, 20}[wand.rarity];
			if (wand.rarity == 0 && Forja.spent(wand) != 0) wands = false;
			if (wand.rarity == 1) { //só o que for pago na Forja volta
				wand.rarity = 2;
				wands &= Forja.spent(wand) == 80;
			}
		}
		check("found wands give the grade bonus (" + graded + " of 200 graded)", wands && graded > 40);
		//a espada rara e a comum têm de parecer iguais até revelar
		Longsword rare = add(new Longsword()), common = add(new Longsword());
		rare.rarity = rare.giftRarity = 2;
		boolean equal = true;
		for (int i = 0; i < 2; i++) {
			equal &= rare.title().equals(common.title()) && rare.info().equals(common.info()) && rare.value() == common.value()
					&& SalvageBench.shown(rare).equals(SalvageBench.shown(common)) && (rare.emitter() == null) == (common.emitter() == null)
					&& Forja.blocked(Dungeon.hero, rare).equals(Forja.blocked(Dungeon.hero, common));
			Appraiser.firstAppraisal(rare);
			Appraiser.firstAppraisal(common);
			common.hint = 1;
		}
		check("found rare sword looks like a common one", equal);
		rare.identify();
		check("identified sword shows the grade and costs the next one", Rarity.shown(rare) == 2 && Forja.cost(rare) == 60);
	}

	private static Mob appraiser() {
		for (Mob m : Dungeon.level.mobs) if (m instanceof Appraiser) return m;
		return null;
	}

	public static void frame(String dir) {
		Game.fixedStep = 1 / 30f;
		try {
			if (step == 0) {
				step = 1;
				rules();
				born();
				WndRegion.go("Town");
				return;
			}
			if (!(Game.scene() instanceof GameScene) || !"Town".equals(Dungeon.levelName)) {
				if (++wait < 3000) return;
				check("reach the village", false);
				step = 39;
			}
			step++;
			if (step == 2) {
				Mob a = appraiser();
				check("appraiser in the village", a != null && a.sprite != null);
				if (a == null) step = 40;
				//cada morador com missão ou loja tem de ser alcançável a pé
				Mob brewer = null;
				for (Mob m : Dungeon.level.mobs) if (m instanceof com.qsr.customspd.james.Towns.TownFolk) brewer = m;
				check("alchemist in the village", brewer != null);
				com.watabou.utils.PathFinder.buildDistanceMap(Dungeon.hero.pos, Dungeon.level.passable);
				for (Mob m : Dungeon.level.mobs) {
					if (!(m instanceof com.qsr.customspd.actors.mobs.npcs.NPC)) continue;
					int near = Integer.MAX_VALUE;
					for (int i : com.watabou.utils.PathFinder.NEIGHBOURS8) near = Math.min(near, com.watabou.utils.PathFinder.distance[m.pos + i]);
					if (near == Integer.MAX_VALUE) check("reach " + m.name(), false);
				}
			}
			if (step > 1 && step < 40) {
				java.util.Arrays.fill(Dungeon.level.visited, true);
				java.util.Arrays.fill(Dungeon.level.heroFOV, true);
				GameScene.updateFog();
				Mob a = appraiser();
				a.sprite.visible = true;
				Camera.main.snapTo(a.sprite.center());
			}
			if (step == 38) capture(dir + "/avaliador_na_vila.png");
			if (step == 40) {
				Game.fixedStep = 0;
				AutoTest.log((ok ? "OK" : "FALHA") + " previa bancada");
				AutoTest.finish();
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA previa bancada: " + e + " " + java.util.Arrays.toString(e.getStackTrace()));
			AutoTest.finish();
		}
	}

	private static void capture(String path) {
		Pixmap pixmap = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
		PixmapIO.writePNG(Gdx.files.absolute(path), pixmap, -1, true);
		pixmap.dispose();
	}
}
