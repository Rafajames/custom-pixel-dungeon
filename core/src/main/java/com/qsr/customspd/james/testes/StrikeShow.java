package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Generator;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Sim;
import com.qsr.customspd.james.Slingshot;
import com.qsr.customspd.james.Strike;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;

import java.util.ArrayList;

/**
 * Ataque de cada arma no jogo de verdade (james/Strike), na sala de simulação.
 * JAMES_VITRINE=golpes: filme com um herói por arma, cinco golpes seguidos. JAMES_VITRINE=golpes_tudo (ou golpes_tudo1 a 3, em partes): cada arma, corpo a
 * corpo e de longe, com os heróis se revezando: o golpe sai, o dano chega, o turno passa e o combo anda.
 */
public class StrikeShow {

	private static final String WHAT = System.getenv("JAMES_VITRINE") == null ? "" : System.getenv("JAMES_VITRINE");
	public static final boolean ALL = WHAT.startsWith("golpes_"), ON = ALL || WHAT.equals("golpes") || WHAT.equals("lutador_filme") || WHAT.equals("clerigo_filme") || WHAT.equals("grande_filme");

	private static Mob target;
	private static int hits, best, blows;
	private static int wait, before, again;
	private static float began;
	private static boolean acting, seen;

	private static void dummy(int far, int turn) {
		if (target != null && target.isAlive() && target.sprite != null) {
			target.destroy();
			target.sprite.killAndErase();
		}
		int w = Dungeon.level.width();
		int[] dirs = {far, -far, w * far, -w * far, w * far + far};
		for (int i = 0; i < dirs.length; i++) {
			int cell = Dungeon.hero.pos + dirs[(i + turn) % dirs.length];
			if (cell < 0 || cell >= Dungeon.level.length() || !Dungeon.level.passable[cell] || com.qsr.customspd.actors.Actor.findChar(cell) != null || !Dungeon.level.heroFOV[cell]) continue;
			target = Sim.create("Rat");
			target.HP = target.HT = 999999;
			target.pos = cell;
			target.alignment = com.qsr.customspd.actors.Char.Alignment.ENEMY;
			//caçando, para não ligar o sinal de alerta a cada golpe, mas sem poder agir no teste
			target.state = target.HUNTING;
			GameScene.add(target);
			target.paralysed = ALL ? 1 : 0;
			return;
		}
		throw new IllegalStateException("sem casa livre");
	}

	/** n ataques seguidos: com a arma da mão, ou arremessando `ranged` */
	private static void attacks(String name, final int n, final Item[] ranged, final int turn) {
		//inimigo novo à vista interrompe a primeira ordem do herói: ele espera um turno antes
		SimShow.add("alvo", () -> { dummy(ranged == null ? 1 : 3, turn); Dungeon.hero.rest(false); }, () -> SimShow.inRoom() && Dungeon.hero.ready, 2);
		SimShow.add(name, () -> { hits = n; again = 0; best = 0; blows = 0; acting = seen = false; before = Strike.landings; target.HP = target.HT; }, () -> {
			Hero h = Dungeon.hero;
			if (!SimShow.inRoom()) return false;
			if (Strike.landings > before) seen = true;
			if (((HeroSprite) h.sprite).striking()) return false;
			//o golpe começa na conta do jogo, não na tela: espera ele aparecer (ou desiste e conta como não desenhado)
			if (acting && !seen && ++wait < 60) return false;
			if (h.curAction != null || !h.ready) return false;
			if (seen) { blows += Strike.landings - before; best = Math.max(best, Strike.chain()); }
			//ordem interrompida pelo jogo (aliado ou inimigo que apareceu): o turno não passou, então pede de novo
			else if (acting && com.qsr.customspd.actors.Actor.now() == began && again++ < 9) hits++;
			acting = seen = false;
			if (hits-- <= 0) return true;
			wait = 0;
			before = Strike.landings;
			began = com.qsr.customspd.actors.Actor.now();
			if (ranged == null) {
				if (h.handle(target.pos)) h.next();
			} else {
				Item i = shot(ranged[0]);
				if (i == null || i.quantity() < 1) return true;
				i.cast(h, target.pos);
			}
			acting = true;
			return false;
		}, ALL ? 1 : 12);
	}

	/** o arco e o estilingue dão a flecha e a pedrinha; arma de arremesso vai ela mesma */
	private static Item shot(Item from) {
		if (from instanceof SpiritBow) return ((SpiritBow) from).knockArrow();
		return from instanceof Slingshot ? ((Slingshot) from).new Pebble() : from;
	}

	private static Item shooter() {
		Item bow = Dungeon.hero.belongings.getItem(SpiritBow.class);
		return bow != null ? bow : Dungeon.hero.belongings.getItem(Slingshot.class);
	}

	private static void enter(HeroClass c) {
		enter(c, HeroSubClass.NONE);
	}

	private static void enter(HeroClass c, HeroSubClass sub) {
		SimShow.add("entrar " + c + " " + sub, () -> Sim.enter(c, sub, 20, 20), SimShow::inRoom, 10);
		SimShow.add("pronto " + c, () -> { target = null; Cheats.set(Cheats.GOD, true); Sim.setStrength(30); }, () -> true, 2);
	}

	private static void hold(Item w) {
		w.identify();
		Dungeon.hero.belongings.weapon = (KindOfWeapon) w;
		w.updateQuickslot();
	}

	/** todas as armas do sorteio e as do James */
	static ArrayList<Item> weapons(boolean missiles) {
		ArrayList<Item> l = new ArrayList<>();
		ArrayList<String> seen = new ArrayList<>();
		for (Generator.Category cat : Generator.Category.values()) for (Class<?> c : cat.classes == null ? new Class<?>[0] : cat.classes) {
			if (!(missiles ? MissileWeapon.class : MeleeWeapon.class).isAssignableFrom(c) || seen.contains(c.getName())) continue;
			Item i = (Item) com.watabou.utils.Reflection.newInstance(c);
			if (i == null) continue;
			seen.add(c.getName());
			l.add(i);
		}
		if (!missiles) for (Class<?> c : com.qsr.customspd.james.Weapons.class.getDeclaredClasses()) {
			if (!MeleeWeapon.class.isAssignableFrom(c) || java.lang.reflect.Modifier.isAbstract(c.getModifiers()) || seen.contains(c.getName())) continue;
			Item i = (Item) com.watabou.utils.Reflection.newInstance(c);
			if (i != null) l.add(i);
		}
		return l;
	}

	private static void check(String what, int n, boolean chain) {
		SimShow.add("conferir " + what, () -> SimShow.need(blows == n && (!chain || best == 4) && target.HP < target.HT,
				what + ": " + blows + " de " + n + " golpes desenhados, combo até " + (best + 1) + ", dano " + (target.HT - target.HP)), () -> true, 1);
	}

	static void script() {
		if (WHAT.equals("golpes_lutador")) fighterCheck(); else if (ALL) everything(); else if (WHAT.equals("lutador_filme")) fighter(); else if (WHAT.equals("clerigo_filme")) cleric(); else if (WHAT.equals("grande_filme")) big(); else film();
	}

	private static void everything() {
		if (WHAT.equals("golpes_andar")) { enter(HeroClass.WARRIOR); walk(); return; }
		ArrayList<Item> melee = weapons(false), far = weapons(true);
		HeroClass[] cls = HeroClass.values();
		int n = 0, per = melee.size() / cls.length + 1, perFar = far.size() / cls.length + 1;
		for (HeroClass c : cls) {
			if (WHAT.length() == 12 && n % 3 != WHAT.charAt(11) - '1') { n++; continue; }
			enter(c);
			for (int i = n * per; i < Math.min(melee.size(), (n + 1) * per); i++) {
				final Item w = melee.get(i);
				String name = c + " com " + w.getClass().getSimpleName();
				SimShow.add("arma", () -> hold(w), () -> true, 1);
				attacks(name, 7, null, i);
				check(name, 7, true);
			}
			SimShow.add("mão vazia", () -> Dungeon.hero.belongings.weapon = null, () -> true, 1);
			attacks("soco", 6, null, n);
			check(c + " de mãos vazias", 6, true);
			for (int i = n * perFar; i < Math.min(far.size(), (n + 1) * perFar); i++) {
				final Item w = far.get(i);
				String name = c + " arremessa " + w.getClass().getSimpleName();
				final Item[] stack = new Item[1];
				SimShow.add("arma", () -> { w.quantity(20); w.identify(); w.collect(); stack[0] = Dungeon.hero.belongings.getItem(w.getClass()); }, () -> true, 1);
				attacks(name, 6, stack, i);
				check(name, 6, true);
			}
			if (c == HeroClass.HUNTRESS || c == HeroClass.ARCHER || c == HeroClass.DRUID) {
				final Item[] bow = new Item[1];
				SimShow.add("arco", () -> bow[0] = shooter(), () -> true, 1);
				attacks("tiro " + c, 6, bow, 0);
				check(c + " atira", 6, true);
			}
			n++;
		}
		walk();
	}

	/** armadura da próxima cena, só no filme do Lutador novo */
	private static com.qsr.customspd.items.armor.Armor wear;

	private static void walk() {
		//andar no meio do golpe e recomeçar o combo
		attacks("antes de andar", 3, null, 0);
		final int[] from = new int[1];
		SimShow.add("andar", () -> { from[0] = Dungeon.hero.pos; if (Dungeon.hero.handle(free())) Dungeon.hero.next(); }, () -> SimShow.inRoom() && Dungeon.hero.pos != from[0] && Dungeon.hero.curAction == null, 2);
		attacks("depois de andar", 1, null, 0);
		SimShow.add("combo recomeça", () -> SimShow.need(best == 0, "andar recomeça o combo: golpe " + (best + 1) + ", casa " + from[0] + " e " + Dungeon.hero.pos + ", golpes " + blows), () -> true, 1);
	}

	private static int free() {
		for (int d : com.watabou.utils.PathFinder.NEIGHBOURS8) {
			int c = Dungeon.hero.pos + d;
			if (Dungeon.level.passable[c] && com.qsr.customspd.actors.Actor.findChar(c) == null) return c;
		}
		return Dungeon.hero.pos;
	}

	private static void scene(HeroClass c, String text, Class<? extends Item> weapon, boolean ranged, int side) {
		scene(c, HeroSubClass.NONE, text, weapon, ranged, side);
	}

	private static void scene(HeroClass c, HeroSubClass sub, String text, Class<? extends Item> weapon, boolean ranged, int side) {
		enter(c, sub);
		final Item[] far = new Item[1];
		SimShow.add("arma", () -> {
			if (weapon != null) {
				Item w = com.watabou.utils.Reflection.newInstance(weapon);
				w.identify();
				if (ranged) { w.quantity(20); w.collect(); far[0] = w; } else hold(w);
			} else if (ranged) far[0] = shooter();
			if (wear != null) Dungeon.hero.belongings.armor = wear;
			SimShow.windows();
			//sai de perto da parede e aproxima a câmera
			Dungeon.hero.pos -= Dungeon.level.width() * 5;
			Dungeon.hero.sprite.place(Dungeon.hero.pos);
			Dungeon.level.occupyCell(Dungeon.hero);
			Dungeon.observe();
			GameScene.updateFog();
			Camera.main.zoom(6f);
			Camera.main.snapTo(Dungeon.hero.sprite.center());
		}, () -> true, 25);
		SimShow.add("gravar", () -> { SimShow.film = true; Game.fixedStep = 1 / 30f; SimShow.say(text); }, () -> true, 6);
		attacks(text, text.contains("especial") ? 1 : 5, ranged ? far : null, side);
		if (text.contains("especial")) SimShow.add("especial", () -> {
			com.qsr.customspd.james.SpecialFx.test((HeroSprite) Dungeon.hero.sprite, target);
		}, () -> true, 50);
		SimShow.add("cortar", () -> { SimShow.film = false; Game.fixedStep = 0; }, () -> true, 1);
	}

	/** Lutador em meio-termo (james/BigArt, teste): hoje, as três lutas e os outros movimentos */
	private static void walk(String text, int go) {
		SimShow.add("andar", () -> {
			if (text != null) cut(text);
			if (Dungeon.hero.handle(Dungeon.hero.pos + go)) Dungeon.hero.next();
		}, () -> SimShow.inRoom() && Dungeon.hero.curAction == null && !Dungeon.hero.sprite.isMoving, 6);
	}

	private static void big() {
		HeroSubClass[] subs = {HeroSubClass.NONE, HeroSubClass.PUGILIST, HeroSubClass.MARTIAL};
		String[] names = {"Lutador", "Pugilista", "Mestre Marcial"};
		SimShow.add("hoje", () -> com.qsr.customspd.james.BigArt.ON = false, () -> true, 1);
		scene(HeroClass.FIGHTER, "Como é hoje", null, false, 0);
		SimShow.add("novo", () -> com.qsr.customspd.james.BigArt.ON = true, () -> true, 1);
		com.qsr.customspd.items.armor.Armor[] first = {new com.qsr.customspd.items.armor.ClothArmor(), new com.qsr.customspd.items.armor.MailArmor(), new com.qsr.customspd.items.armor.PlateArmor()};
		for (int i = 0; i < 3; i++) {
			com.qsr.customspd.items.armor.Armor a = first[i];
			SimShow.add("armadura", () -> wear = a, () -> true, 1);
			scene(HeroClass.FIGHTER, subs[i], names[i] + " novo", null, false, i == 1 ? 1 : 0);
		}
		SimShow.add("sem alvo", () -> { target.destroy(); target.sprite.killAndErase(); cut("Parado, respirando"); }, () -> true, 75);
		walk("Correndo", 5);
		walk(null, -5);
		SimShow.add("ler", () -> { cut("Lendo"); ((HeroSprite) Dungeon.hero.sprite).read(); }, () -> true, 25);
		SimShow.add("mexer", () -> { cut("Pegando um item"); Dungeon.hero.sprite.operate(Dungeon.hero.pos, () -> { }); }, () -> true, 25);
		String[] dress = {"Sem armadura", "Tecido", "Couro", "Malha", "Escamas", "Placas", "Do herói", "Dourada (ancestral)"};
		com.qsr.customspd.items.armor.Armor[] armor = {null, new com.qsr.customspd.items.armor.ClothArmor(), new com.qsr.customspd.items.armor.LeatherArmor(), new com.qsr.customspd.items.armor.MailArmor(),
				new com.qsr.customspd.items.armor.ScaleArmor(), new com.qsr.customspd.items.armor.PlateArmor(), new com.qsr.customspd.items.armor.WarriorArmor(), new com.qsr.customspd.james.AncestralArmor()};
		for (int i = 0; i < 8; i++) {
			int n = i;
			SimShow.add("vestir", () -> { Dungeon.hero.belongings.armor = armor[n]; Dungeon.hero.sprite.idle(); cut(dress[n]); }, () -> true, 28);
			walk(null, n % 2 == 0 ? 4 : -4);
		}
		SimShow.add("cair", () -> { cut("Morte: vira a caveirinha"); Dungeon.hero.sprite.die(); }, () -> true, 50);
		SimShow.add("cortar", () -> { SimShow.film = false; Game.fixedStep = 0; com.qsr.customspd.james.BigArt.ON = false; }, () -> true, 1);
	}

	private static void cut(String text) {
		SimShow.film = true;
		Game.fixedStep = 1 / 30f;
		SimShow.say(text);
	}

	private static void fighter() {
		HeroSubClass[] subs = {HeroSubClass.NONE, HeroSubClass.PUGILIST, HeroSubClass.MARTIAL};
		String[] names = {"Lutador", "Pugilista", "Mestre Marcial"};
		for (int i = 0; i < 3; i++) scene(HeroClass.FIGHTER, subs[i], names[i] + ": luvas", null, false, 0);
		for (int i = 0; i < 3; i++) scene(HeroClass.FIGHTER, subs[i], names[i] + ": especial", null, false, 0);
		for (int i = 0; i < 3; i++) scene(HeroClass.FIGHTER, subs[i], names[i] + ": manopla", com.qsr.customspd.items.weapon.melee.Gauntlet.class, false, 1);
		for (int i = 0; i < 3; i++) scene(HeroClass.FIGHTER, subs[i], names[i] + ": sai", com.qsr.customspd.items.weapon.melee.Sai.class, false, 0);
	}

	/** o Lutador e as duas subclasses, com cada luva e de mãos vazias */
	private static void fighterCheck() {
		for (HeroSubClass sub : new HeroSubClass[]{HeroSubClass.NONE, HeroSubClass.PUGILIST, HeroSubClass.MARTIAL}) {
			enter(HeroClass.FIGHTER, sub);
			int i = 0;
			for (Item w : new Item[]{null, new com.qsr.customspd.james.Weapons.CombatGloves(), new com.qsr.customspd.items.weapon.melee.Gloves(),
					new com.qsr.customspd.items.weapon.melee.Sai(), new com.qsr.customspd.items.weapon.melee.Gauntlet()}) {
				String name = sub + " com " + (w == null ? "nada" : w.getClass().getSimpleName());
				SimShow.add("arma", () -> { if (w == null) Dungeon.hero.belongings.weapon = null; else hold(w); }, () -> true, 1);
				attacks(name, 7, null, i++);
				check(name, 7, true);
			}
		}
	}

	private static void cleric() {
		scene(HeroClass.CLERIC, "Clérigo: maça", com.qsr.customspd.items.weapon.melee.Mace.class, false, 0);
		scene(HeroClass.CLERIC, "Clérigo: porrete", com.qsr.customspd.james.Weapons.Cudgel.class, false, 1);
		scene(HeroClass.CLERIC, "Clérigo: martelo de guerra", com.qsr.customspd.items.weapon.melee.WarHammer.class, false, 0);
		scene(HeroClass.CLERIC, "Clérigo: espada longa", com.qsr.customspd.items.weapon.melee.Longsword.class, false, 1);
		scene(HeroClass.CLERIC, "Clérigo: lança", com.qsr.customspd.items.weapon.melee.Spear.class, false, 0);
		scene(HeroClass.CLERIC, "Clérigo: escudo grande", com.qsr.customspd.items.weapon.melee.Greatshield.class, false, 0);
		scene(HeroClass.CLERIC, "Clérigo: azagaia", com.qsr.customspd.items.weapon.missiles.Javelin.class, true, 1);
	}

	private static void film() {
		scene(HeroClass.WARRIOR, "Guerreiro: martelo de guerra", com.qsr.customspd.items.weapon.melee.WarHammer.class, false, 0);
		scene(HeroClass.DUELIST, "Duelista: espada longa", com.qsr.customspd.items.weapon.melee.Longsword.class, false, 1);
		scene(HeroClass.SPECTRAL, "Espectral: katana de gelo", null, false, 0);
		scene(HeroClass.FIGHTER, "Lutador: manopla", com.qsr.customspd.items.weapon.melee.Gauntlet.class, false, 1);
		scene(HeroClass.ROGUE, "Ladino: adaga", com.qsr.customspd.items.weapon.melee.Dagger.class, false, 0);
		scene(HeroClass.SUMMONER, "Invocador: foice de guerra", com.qsr.customspd.items.weapon.melee.WarScythe.class, false, 1);
		scene(HeroClass.ALCHEMIST, "Alquimista: machado de batalha", com.qsr.customspd.items.weapon.melee.BattleAxe.class, false, 0);
		scene(HeroClass.HUNTRESS, "Caçadora: arco", null, true, 1);
		scene(HeroClass.ARCHER, "Besteiro: besta", null, true, 0);
		scene(HeroClass.DRUID, "Druida: estilingue", null, true, 1);
	}
}
