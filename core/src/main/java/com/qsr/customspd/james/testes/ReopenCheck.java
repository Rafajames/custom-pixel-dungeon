package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.GamesInProgress;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Adrenaline;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Weakness;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.PlateArmor;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.rings.RingOfMight;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.weapon.melee.Longsword;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.james.BearTrap;
import com.qsr.customspd.james.BeeSwarm;
import com.qsr.customspd.james.Besteiro;
import com.qsr.customspd.james.ClassSpecial;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.PactCopy;
import com.qsr.customspd.james.PactGear;
import com.qsr.customspd.james.PowerCore;
import com.qsr.customspd.james.PowerShortcut;
import com.qsr.customspd.james.Servant;
import com.qsr.customspd.james.SoulLink;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.ui.ActionIndicator;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.PathFinder;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Salvar, fechar e abrir pelo caminho de verdade (o do botão Continuar): herói, talentos, itens vestidos e na
 * mochila, efeitos, energia dos poderes, aliados e o que eles carregam têm de voltar iguais. Depois a tela é refeita com a
 * partida aberta (virar o celular, mudar a interface), e tudo tem de continuar lá.
 */
class ReopenCheck {

	private static int step = 0, frames = 0;
	private static Hero old;
	private static TreeMap<String, String> before;

	static void reset() {
		step = 0;
		frames = 0;
	}

	/** devolve true enquanto ainda está conferindo; chamado a cada quadro */
	static boolean frame() {
		if (step > 2) return false;
		try {
			if (++frames > 1500) {
				AutoTest.log("FALHA salvar e abrir: a etapa " + step + " não terminou");
				step = 3;
				return true;
			}
			boolean free = Game.scene() instanceof GameScene && Dungeon.hero != null && Dungeon.hero.ready
					&& Actor.isActing(Dungeon.hero) && !Dungeon.hero.sprite.isMoving;
			if (step == 0 && free && frames > 5) {
				setUp(Dungeon.hero);
				before = picture(Dungeon.hero);
				ActionIndicator.action = Dungeon.hero.buff(BearTrap.class);
				Dungeon.saveAll();
				old = Dungeon.hero;
				Dungeon.hero = null;
				Dungeon.gold = 0;
				GamesInProgress.curSlot = 1;
				InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
				Game.switchScene(InterlevelScene.class);
				step = 1;
				frames = 0;
			} else if (step == 1 && free && Dungeon.hero != old) {
				compare("salvar e abrir", picture(Dungeon.hero));
				ActionIndicator.Action button = ActionIndicator.action;
				if (button instanceof Buff && ((Buff) button).target != Dungeon.hero) AutoTest.log("FALHA salvar e abrir: o botão de ação ficou com o herói de antes");
				//a tela é refeita no meio de um especial
				using().set(null, Dungeon.hero);
				Game.resetScene();
				step = 2;
				frames = 0;
			} else if (step == 2 && free && frames > 5) {
				compare("refazer a tela", picture(Dungeon.hero));
				if (using().get(null) != null) AutoTest.log("FALHA refazer a tela: o especial interrompido não carrega mais");
				step = 3;
			}
		} catch (Throwable e) {
			AutoTest.log("FALHA salvar e abrir: " + e + " | " + e.getStackTrace()[0]);
			step = 3;
		}
		return true;
	}

	private static void setUp(Hero hero) throws Exception {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		hero.heroClass = HeroClass.SUMMONER;
		hero.subClass = HeroSubClass.NECROMANCER;
		hero.talents.clear();
		Talent.initClassTalents(hero);
		Talent.initSubclassTalents(hero);
		for (LinkedHashMap<Talent, Integer> tier : hero.talents) for (Talent t : tier.keySet()) tier.put(t, 1 + tier.size() % 2);
		hero.lvl = 27;
		hero.exp = 7;
		hero.STR = 15;
		Dungeon.gold = 1234;

		hero.belongings.backpack.items.clear();
		Longsword sword = new Longsword();
		sword.level(4);
		sword.rarity = 2;
		sword.enchant(new com.qsr.customspd.items.weapon.enchantments.Blazing());
		hero.belongings.weapon = sword;
		PlateArmor armor = new PlateArmor();
		armor.level(3);
		armor.rarity = 1;
		hero.belongings.armor = armor;
		hero.belongings.ring = new RingOfMight();
		hero.belongings.ring.level(2);
		com.qsr.customspd.items.bags.VelvetPouch pouch = new com.qsr.customspd.items.bags.VelvetPouch();
		hero.belongings.backpack.items.add(pouch);
		MagesStaff staff = new MagesStaff(new WandOfFireblast());
		staff.level(6);
		for (Item i : new Item[]{staff, new PotionOfHealing().quantity(3), new ScrollOfUpgrade().quantity(2), new Firebloom.Seed().quantity(5)})
			if (!i.collect()) throw new Exception("mochila não aceitou " + i);
		hero.updateHT(false);
		hero.HP = hero.HT / 2;

		for (Buff b : hero.buffs()) if (b instanceof FlavourBuff) b.detach();
		Buff.affect(hero, Adrenaline.class, 40);
		Buff.affect(hero, Haste.class, 25);
		Buff.affect(hero, Barrier.class).setShield(33);
		PowerCore core = Buff.affect(hero, PowerCore.class);
		Fists.of(hero).gain(-Fists.of(hero).energy());
		Fists.of(hero).gain(37);
		if (quick(core) != 27) core.setQuick(27);
		if (PowerShortcut.find(hero, 4) == null) PowerShortcut.add(hero, 4);

		PactCopy.create(hero, 1);
		Longsword given = new Longsword();
		given.level(2);
		PactGear.of(hero, 0).weapon(given);
		com.qsr.customspd.items.wands.WandOfFrost frost = new com.qsr.customspd.items.wands.WandOfFrost();
		frost.level(3);
		PactGear.of(hero, 1).wand(frost);
		PactGear.of(hero, 1).armor(new PlateArmor());
		PactGear.of(hero, 1).posture(PactGear.Posture.DEFENSE);
		Servant.raise(new Servant(), 0);
		for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy) carried(m).add(new PotionOfHealing().quantity(2));
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = hero.pos + n;
			if (!Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
			PowerCheck.Dummy enemy = new PowerCheck.Dummy();
			enemy.pos = c;
			GameScene.add(enemy);
			enemy.HP = 321;
			enemy.HT = 654;
			Buff.affect(enemy, Weakness.class, 50);
			Dungeon.level.drop(new PotionOfHealing(), c);
			drawn(hero, enemy);
			return;
		}
		throw new Exception("sem lugar para o inimigo");
	}

	/** os efeitos do herói com desenho próprio na tela (SceneFx.Drawn): um deles já impediu a partida de abrir */
	private static void drawn(Hero hero, Char enemy) throws Exception {
		BeeSwarm.release(hero, enemy);
		Buff.affect(hero, SoulLink.class);
		BearTrap trap = Buff.affect(hero, BearTrap.class);
		set(trap, "cell", hero.pos);
		set(trap, "life", BearTrap.LAST);
		set(trap, "floor", Dungeon.levelName);
		trap.fx(true);
		Besteiro.Turret turret = Buff.affect(hero, Besteiro.Turret.class);
		set(turret, "cell", hero.pos);
		set(turret, "left", 10);
		set(turret, "floor", Dungeon.levelName);
		turret.fx(true);
	}

	private static void set(Object o, String field, Object value) throws Exception {
		Field f = o.getClass().getDeclaredField(field);
		f.setAccessible(true);
		f.set(o, value);
	}

	private static Field using() throws Exception {
		Field f = ClassSpecial.class.getDeclaredField("using");
		f.setAccessible(true);
		return f;
	}

	/** quantos desenhos de cada efeito estão na tela, junto da figura do herói */
	private static void drawings(TreeMap<String, String> p, Hero hero) {
		for (String name : new String[]{"Bees", "Chains", "SnareFx", "ItemSprite"}) {
			int n = 0;
			for (Gizmo g : hero.sprite.parent.snapshot()) if (g != null && g.exists && g.getClass().getSimpleName().equals(name)) n++;
			p.put("desenho " + name, "" + n);
		}
	}

	@SuppressWarnings("unchecked")
	private static ArrayList<Item> carried(Mob copy) throws Exception {
		Field f = PactCopy.class.getDeclaredField("carried");
		f.setAccessible(true);
		return (ArrayList<Item>) f.get(copy);
	}

	private static int quick(PowerCore core) throws Exception {
		Field f = PowerCore.class.getDeclaredField("quick");
		f.setAccessible(true);
		return f.getInt(core);
	}

	/** tudo o que tem de voltar, uma linha por coisa */
	private static TreeMap<String, String> picture(Hero hero) throws Exception {
		TreeMap<String, String> p = new TreeMap<>();
		p.put("personagem", hero.heroClass + " " + hero.subClass + " nivel " + hero.lvl + " exp " + hero.exp + " força " + hero.STR);
		p.put("vida", hero.HP + "/" + hero.HT);
		p.put("ouro e andar", Dungeon.gold + " " + Dungeon.levelName);
		p.put("casa", "" + hero.pos);
		p.put("energia", "" + Fists.of(hero).energy());
		p.put("poder no botão", "" + quick(PowerCore.of(hero)));
		p.put("atalho", "" + (PowerShortcut.find(hero, 4) != null));
		for (LinkedHashMap<Talent, Integer> tier : hero.talents) for (Map.Entry<Talent, Integer> t : tier.entrySet()) p.put("talento " + t.getKey().name(), "" + t.getValue());
		item(p, "arma", hero.belongings.weapon);
		item(p, "armadura", hero.belongings.armor);
		item(p, "anel", hero.belongings.ring);
		bag(p, "mochila", hero.belongings.backpack);
		buffs(p, "herói", hero);
		drawings(p, hero);
		for (int i = 0; i < PactCopy.MAX; i++) {
			PactGear.Build b = PactGear.of(hero, i);
			item(p, "arma da cópia " + i, b.weapon());
			item(p, "varinha da cópia " + i, b.wand());
			item(p, "armadura da cópia " + i, b.armor());
			p.put("postura da cópia " + i, b.posture() + "");
		}
		int n = 0;
		for (Mob m : Dungeon.level.mobs) {
			if (!(m instanceof PactCopy || m instanceof Servant || m instanceof PowerCheck.Dummy)) continue;
			String who = m.getClass().getSimpleName();
			p.put(who, m.alignment + " vida " + m.HP + "/" + m.HT);
			buffs(p, who, m);
			if (m instanceof PactCopy) for (Item i : carried(m)) item(p, "carga da cópia " + n++, i);
			if (m instanceof PowerCheck.Dummy) {
				Heap h = Dungeon.level.heaps.get(m.pos);
				p.put("item no chão", h == null ? "sumiu" : h.type + " " + h.items.size() + " " + h.peek().getClass().getSimpleName());
			}
		}
		return p;
	}

	private static void bag(TreeMap<String, String> p, String where, Bag bag) {
		int n = 0;
		for (Item i : bag.items) {
			String key = where + " " + n++;
			item(p, key, i);
			if (i instanceof Bag) bag(p, key, (Bag) i);
		}
	}

	private static void item(TreeMap<String, String> p, String where, Object o) {
		if (!(o instanceof Item)) {
			p.put(where, "nada");
			return;
		}
		Item i = (Item) o;
		String more = "";
		if (i instanceof com.qsr.customspd.items.weapon.Weapon && ((com.qsr.customspd.items.weapon.Weapon) i).enchantment != null)
			more = " " + ((com.qsr.customspd.items.weapon.Weapon) i).enchantment.getClass().getSimpleName();
		if (i instanceof MagesStaff) more += " " + ((MagesStaff) i).heldWand().getClass().getSimpleName() + " cargas " + ((MagesStaff) i).heldWand().curCharges;
		p.put(where, i.getClass().getSimpleName() + " +" + i.level() + " x" + i.quantity() + " grau " + i.rarity + more);
	}

	private static void buffs(TreeMap<String, String> p, String who, Char ch) {
		for (Buff b : ch.buffs()) {
			if (b instanceof FlavourBuff) p.put("efeito " + who + " " + b.getClass().getSimpleName(), "~" + b.cooldown());
			else if (b instanceof Barrier || b instanceof PowerCore) p.put("efeito " + who + " " + b.getClass().getSimpleName(), b instanceof Barrier ? "" + ((Barrier) b).shielding() : "sim");
		}
	}

	private static void compare(String what, TreeMap<String, String> after) {
		StringBuilder bad = new StringBuilder();
		for (Map.Entry<String, String> e : before.entrySet()) {
			String now = after.get(e.getKey());
			if (!same(e.getValue(), now)) bad.append(" [").append(e.getKey()).append(": ").append(e.getValue()).append(" virou ").append(now).append("]");
		}
		for (String k : after.keySet()) if (!before.containsKey(k)) bad.append(" [apareceu ").append(k).append(" ").append(after.get(k)).append("]");
		//menos que isso é sinal de que a preparação não pôs as coisas no lugar
		if (before.size() < 40) bad.append(" [só ").append(before.size()).append(" coisas]");
		AutoTest.log((bad.length() == 0 ? "OK" : "FALHA") + " " + what + ": " + before.size() + " coisas comparadas" + bad);
	}

	/** duração de efeito pode andar até um turno enquanto o jogo abre */
	private static boolean same(String a, String b) {
		if (a.equals(b)) return true;
		return b != null && a.startsWith("~") && b.startsWith("~")
				&& Math.abs(Float.parseFloat(a.substring(1)) - Float.parseFloat(b.substring(1))) <= 1.01f;
	}
}
