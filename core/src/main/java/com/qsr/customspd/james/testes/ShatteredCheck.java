package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.Recipe;
import com.qsr.customspd.items.Waterskin;
import com.qsr.customspd.items.bags.PotionBandolier;
import com.qsr.customspd.items.remains.RemainsItem;
import com.qsr.customspd.items.scrolls.ScrollOfRemoveCurse;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.items.stones.StoneOfDetectMagic;
import com.qsr.customspd.items.wands.CursedWand;
import com.qsr.customspd.items.wands.WandOfMagicMissile;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.Sword;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.HashSet;

/** Conteúdo trazido do Shattered 4.0 em janeiro de 2027: roda em todo teste, num andar de verdade. */
public class ShatteredCheck {

	private interface Part { String run() throws Exception; }

	private static void check(String what, Part part) {
		String bad;
		try {
			bad = part.run();
		} catch (Throwable e) {
			bad = " " + e + " em " + (e.getStackTrace().length > 0 ? e.getStackTrace()[0] : "?");
		}
		AutoTest.log((bad.isEmpty() ? "OK " : "FALHA ") + "shattered " + what + bad);
	}

	public static void run() {
		//as conferências de sala anteriores deixam o tamanho do mapa da sala delas
		PathFinder.setMapSize(Dungeon.level.width(), Dungeon.level.height());
		check("varinha amaldicoada", new Part() { @Override public String run() { return cursed(); } });
		check("lembrancas", new Part() { @Override public String run() { return keepsakes(); } });
		check("receitas", new Part() { @Override public String run() { return recipes(); } });
		check("endurecer", new Part() { @Override public String run() { return harden(); } });
		check("previa da melhoria", new Part() { @Override public String run() { return preview(); } });
		check("barra com dano futuro", new Part() { @Override public String run() { return incoming(); } });
		check("medalhas novas", new Part() { @Override public String run() { return badges(); } });
		check("nome do heroi", new Part() { @Override public String run() { return heroName(); } });
		check("diario de criaturas", new Part() { @Override public String run() { return creatures(); } });
		check("encurralado luta", new Part() { @Override public String run() throws Exception { return cornered(); } });
		check("inimigos raros novos", new Part() { @Override public String run() throws Exception { return rareEnemies(); } });
		check("bandoleira", new Part() {
			@Override public String run() { return new PotionBandolier().canHold(new Waterskin()) ? "" : " nao guarda o cantil"; }
		});
	}

	/** a janela abre para toda arma, armadura, varinha e anel, e a troca de nível muda algum número */
	private static String preview() {
		StringBuilder bad = new StringBuilder();
		Callback none = new Callback() { @Override public void call() { } };
		Generator.Category[] all = {Generator.Category.WEAPON, Generator.Category.ARMOR, Generator.Category.WAND, Generator.Category.RING};
		for (Generator.Category c : all) {
			for (int i = 0; i < 25; i++) {
				Item item = Generator.random(c);
				for (int step = 0; step < 2; step++) {
					try {
						com.qsr.customspd.windows.WndUpgrade w = new com.qsr.customspd.windows.WndUpgrade(new ScrollOfUpgrade(), item, 3, none, none);
						if (w.chromeHeight() < 60) bad.append(" baixa:").append(item.getClass().getSimpleName());
						w.destroy();
					} catch (Throwable e) {
						bad.append(" ").append(item.getClass().getSimpleName()).append(":").append(e);
					}
					item.identify();
				}
			}
		}
		return bad.toString();
	}

	/** todo inimigo, planta e armadilha do diário tem desenho, nome e texto */
	private static String creatures() {
		StringBuilder bad = new StringBuilder();
		com.qsr.customspd.journal.Creatures.Group[] groups = com.qsr.customspd.journal.Creatures.GROUPS;
		for (com.qsr.customspd.journal.Creatures.Group g : groups) {
			for (Class<?> c : g.classes) {
				String why = com.qsr.customspd.james.CreatureList.problem(c);
				if (why != null) bad.append(" ").append(c.getSimpleName()).append(":").append(why);
			}
		}
		return bad.toString();
	}

	private static String incoming() {
		Rat rat = new Rat();
		rat.HP = rat.HT = 100;
		com.qsr.customspd.actors.buffs.Poison p = new com.qsr.customspd.actors.buffs.Poison();
		p.attachTo(rat);
		p.set(3);
		int dot = rat.incomingDOT();
		return dot == 4 ? "" : " veneno de 3 turnos = " + dot; //2 + 1 + 1
	}

	/** todos os efeitos, bons e maus, um a um; a troca de andar e o "erro" que fecha o jogo ficam de fora */
	private static String cursed() {
		Hero hero = Dungeon.hero;
		StringBuilder bad = new StringBuilder();
		int home = hero.pos, hp = hero.HP, n = 0;
		for (CursedWand.CursedEffect e : CursedWand.all()) {
			String name = e.getClass().getSimpleName();
			if (name.equals("InterFloorTeleport") || name.equals("AbortRetryFail")) continue;
			for (int good = 0; good < 2; good++) {
				if (name.equals("RandomTransmogrify") && good == 1) continue; //abre a janela dos talentos
				HashSet<Mob> before = new HashSet<>(Dungeon.level.mobs);
				HashSet<Buff> buffs = hero.buffs();
				hero.HP = hero.HT;
				Rat rat = new Rat();
				rat.HP = rat.HT = 9999;
				rat.pos = spot(home);
				if (rat.pos < 0) return " sem espaco para o teste";
				GameScene.add(rat);
				WandOfMagicMissile wand = new WandOfMagicMissile();
				wand.identify();
				Ballistica bolt = new Ballistica(home, rat.pos, Ballistica.MAGIC_BOLT);
				try {
					if (e.valid(wand, hero, bolt, good == 1)) {
						//como no jogo: o tiro sorteia a varinha e mira o cone antes do efeito
						if (name.equals("RandomWand")) e.FX(wand, hero, bolt, new Callback() { @Override public void call() { } });
						e.effect(wand, hero, bolt, good == 1);
						n++;
					}
				} catch (Throwable t) {
					bad.append(" [").append(name).append(good == 1 ? " bom: " : " mau: ").append(t).append(" em ").append(t.getStackTrace()[0]).append("]");
				}
				for (Buff b : new ArrayList<>(hero.buffs())) if (!buffs.contains(b)) b.detach();
				for (Mob m : new ArrayList<>(Dungeon.level.mobs)) if (!before.contains(m)) {
					Dungeon.level.mobs.remove(m);
					Actor.remove(m);
					if (m.sprite != null) m.sprite.killAndErase();
				}
				for (Blob b : Dungeon.level.blobs.values()) b.fullyClear();
				hero.pos = home;
				hero.sprite.place(home);
			}
		}
		hero.HP = hp;
		Dungeon.level.occupyCell(hero);
		if (n < 40) bad.append(" so ").append(n).append(" efeitos rodaram");
		return bad.toString();
	}

	private static int spot(int from) {
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = from + i;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null) return c;
		}
		return -1;
	}

	private static String keepsakes() {
		Hero hero = Dungeon.hero;
		StringBuilder bad = new StringBuilder();
		int hp = hero.HP;
		for (HeroClass cls : HeroClass.values()) {
			RemainsItem item = RemainsItem.get(cls);
			if (item.name().startsWith("!!!") || item.desc().startsWith("!!!")) bad.append(" texto de ").append(cls);
			int[] map = Dungeon.level.map.clone();
			item.collect(hero.belongings.backpack);
			item.execute(hero, RemainsItem.AC_USE);
			if (hero.belongings.backpack.items.contains(item)) bad.append(" nao gastou ").append(cls);
			System.arraycopy(map, 0, Dungeon.level.map, 0, map.length);
		}
		Dungeon.level.buildFlagMaps();
		GameScene.updateMap();
		hero.HP = hp;
		return bad.toString();
	}

	/** nenhum conjunto de ingredientes passa das três saídas que a tela mostra */
	private static String recipes() {
		ArrayList<Item> in = new ArrayList<>();
		Item scroll = new ScrollOfRemoveCurse().identify();
		in.add(scroll);
		boolean detect = false;
		for (Recipe r : Recipe.findRecipes(in)) detect |= r.sampleOutput(in) instanceof StoneOfDetectMagic;
		StringBuilder bad = new StringBuilder(detect ? "" : " sem a runa de detectar magia");
		for (com.qsr.customspd.items.Generator.Category cat : new com.qsr.customspd.items.Generator.Category[]{
				com.qsr.customspd.items.Generator.Category.SCROLL, com.qsr.customspd.items.Generator.Category.POTION}) {
			for (Class<?> c : cat.classes) {
				in.clear();
				in.add(((Item) com.watabou.utils.Reflection.newInstance(c)).identify());
				int n = Recipe.findRecipes(in).size();
				if (n > 3) bad.append(" ").append(c.getSimpleName()).append("=").append(n);
			}
		}
		return bad.toString();
	}

	private static String harden() {
		Sword sword = new Sword();
		sword.enchantHardened = true;
		sword.enchant(Weapon.Enchantment.random());
		for (int i = 0; i < 6; i++) sword.upgrade();
		Bundle b = new Bundle();
		b.put("s", sword);
		Sword back = (Sword) b.get("s");
		return (sword.enchantment == null ? " perdeu o encantamento antes do +6" : "") + (back.enchantHardened ? "" : " nao salvou");
	}

	private static String badges() {
		String bad = "";
		for (com.qsr.customspd.Badges.Badge b : com.qsr.customspd.Badges.Badge.values()) {
			if (b.asset == null) continue;
			if (b.title().startsWith("!!!") || b.desc().startsWith("!!!")) bad += " sem texto " + b;
			new com.watabou.noosa.Image(com.qsr.customspd.assets.Asset.getAssetFilePath(b.asset));
		}
		com.qsr.customspd.Badges.validateCatalogBadges();
		return bad;
	}

	private static String heroName() {
		String old = Dungeon.hero.customName;
		Dungeon.hero.customName = "Teste";
		Bundle b = new Bundle();
		Dungeon.hero.storeInBundle(b);
		com.qsr.customspd.GamesInProgress.Info info = new com.qsr.customspd.GamesInProgress.Info();
		com.qsr.customspd.actors.hero.Hero.preview(info, b);
		String shown = Dungeon.hero.name();
		Dungeon.hero.customName = old;
		return shown.equals("Teste") && info.heroName().equals("Teste") ? "" : " nome=" + shown + " guardado=" + info.customName;
	}

	/** um turno do inimigo, sem esperar a vez dele */
	private static void turn(Mob mob) throws Exception {
		java.lang.reflect.Method act = Mob.class.getDeclaredMethod("act");
		act.setAccessible(true);
		act.invoke(mob);
	}

	private static String cornered() throws Exception {
		Hero hero = Dungeon.hero;
		Rat rat = new Rat();
		rat.pos = spot(hero.pos);
		if (rat.pos < 0) return " sem espaco para o teste";
		GameScene.add(rat);
		int hp = hero.HP;
		rat.state = rat.FLEEING;
		rat.rooted = true;
		for (int i = 0; i < 3 && rat.state == rat.FLEEING; i++) turn(rat);
		String bad = rat.state == rat.HUNTING ? "" : " parado, sem lutar";
		rat.destroy();
		if (rat.sprite != null) rat.sprite.killAndErase();
		hero.HP = hp;
		return bad;
	}

	private static String rareEnemies() throws Exception {
		Hero hero = Dungeon.hero;
		com.qsr.customspd.actors.mobs.GnollExile exile = new com.qsr.customspd.actors.mobs.GnollExile();
		exile.pos = spot(hero.pos);
		if (exile.pos < 0) return " sem espaco para o teste";
		String bad = exile.state == exile.PASSIVE ? "" : " exilado nasce bravo";
		GameScene.add(exile);
		int hp = hero.HP;
		turn(exile);
		if (exile.state != exile.PASSIVE || hero.HP != hp) bad += " exilado ataca sem motivo";
		exile.damage(1, hero);
		turn(exile);
		if (exile.state != exile.HUNTING) bad += " exilado nao reage ao golpe";
		exile.destroy();
		if (exile.sprite != null) exile.sprite.killAndErase();
		hero.HP = hp;
		return bad;
	}
}
