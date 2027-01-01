package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.bombs.Bomb;
import com.qsr.customspd.items.bombs.FlashBangBomb;
import com.qsr.customspd.items.bombs.SmokeBomb;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.weapon.melee.Longsword;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Sim;
import com.qsr.customspd.journal.Creatures;
import com.qsr.customspd.scenes.BadgesScene;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.windows.WndHero;
import com.qsr.customspd.windows.WndJournal;
import com.qsr.customspd.windows.WndUpgrade;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

/** Vitrine "novidades": filme em pé com o que veio do Shattered 4.0 (janeiro de 2027), na sala de simulação. */
class NewsShow {

	static final boolean ON = "novidades".equals(System.getenv("JAMES_VITRINE"));
	private static final Callback NONE = new Callback() { @Override public void call() { } };
	private static int turns;

	private static Mob put(String kind, int dx, int dy) {
		Mob m = Sim.create(kind);
		m.pos = Dungeon.hero.pos + dx + dy * Dungeon.level.width();
		for (int i = 0; i < 40 && (!Dungeon.level.passable[m.pos] || com.qsr.customspd.actors.Actor.findChar(m.pos) != null); i++) m.pos++;
		if (!kind.equals("GnollExile")) m.state = m.HUNTING;
		GameScene.add(m);
		return m;
	}

	private static void clear() {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m.alignment == Char.Alignment.ENEMY) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
	}

	/** passa n turnos: bate em quem estiver colado (se fight) ou espera */
	private static void turns(String name, final int n, final boolean fight) {
		SimShow.add(name, () -> turns = n, () -> {
			if (!SimShow.inRoom()) return false;
			if (Dungeon.hero.curAction != null) return false;
			if (turns-- <= 0) return true;
			if (fight) for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.adjacent(m.pos, Dungeon.hero.pos) && Dungeon.hero.handle(m.pos)) {
					Dungeon.hero.next();
					return false;
				}
			}
			Dungeon.hero.rest(false);
			return false;
		}, 12);
	}

	private static void throwBomb(Bomb b, int dx) {
		b.identify();
		Bomb lit = b;
		lit.fuse = null;
		java.lang.reflect.Field f;
		try {
			f = Bomb.class.getDeclaredField("lightingFuse");
			f.setAccessible(true);
			f.set(null, true);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		lit.cast(Dungeon.hero, Dungeon.hero.pos + dx);
	}

	/** na sala nada entra no diário: só para o filme */
	private static void known(Class<?> c) throws Exception {
		java.lang.reflect.Field f = Creatures.class.getDeclaredField("found");
		f.setAccessible(true);
		@SuppressWarnings("unchecked") java.util.Map<String, Integer> found = (java.util.Map<String, Integer>) f.get(null);
		if (!found.containsKey(c.getName())) found.put(c.getName(), 1 + Math.abs(c.getName().hashCode() % 9));
	}

	static void script() {
		SimShow.add("início", () -> Game.switchScene(com.qsr.customspd.scenes.TitleScene.class), () -> Game.scene() instanceof com.qsr.customspd.scenes.TitleScene, 30);
		SimShow.add("em pé", () -> Gdx.graphics.setWindowedMode(432, 768), () -> Gdx.graphics.getWidth() == 432, 60);
		SimShow.add("entrar", () -> Sim.enter(HeroClass.WARRIOR, HeroSubClass.GLADIATOR, 20, 22), SimShow::inRoom, 10);
		SimShow.add("pronto", () -> {
			Cheats.set(Cheats.GOD, true);
			Sim.setStrength(20);
			Sim.fillTalents();
			Longsword s = new Longsword();
			s.identify();
			Dungeon.hero.belongings.weapon = s;
			s.updateQuickslot();
			//para o meio da sala
			int cell = Dungeon.hero.pos - 6 * Dungeon.level.width();
			if (Dungeon.level.passable[cell]) com.qsr.customspd.items.scrolls.ScrollOfTeleportation.appear(Dungeon.hero, cell);
			Dungeon.observe();
			GameScene.updateFog();
			SimShow.windows();
		}, () -> true, 20);

		SimShow.add("filmar", () -> { SimShow.film = true; com.watabou.noosa.Camera.main.zoom(3); com.watabou.noosa.Camera.main.snapTo(Dungeon.hero.sprite.center()); Game.fixedStep = 1 / 30f; SimShow.say("Gnoll Exilado: só briga se você bater primeiro"); put("GnollExile", 2, 0); }, () -> true, 15);
		turns("exilado quieto", 3, false);
		SimShow.add("bate", () -> { for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m.alignment == Char.Alignment.ENEMY) { m.damage(1, Dungeon.hero); } }, () -> true, 10);
		turns("exilado bravo", 6, true);
		SimShow.add("caranguejo", () -> { clear(); SimShow.say("Caranguejo Eremita: lento, resistente e sempre larga uma armadura"); put("HermitCrab", 2, 0); }, () -> true, 15);
		turns("luta com o caranguejo", 6, true);

		SimShow.add("barra", () -> {
			clear();
			SimShow.say("A barra de vida mostra o dano que ainda vai cair, e cada dano tem um ícone");
			Mob m = put("Brute", 1, 0);
			m.HP = m.HT = 120;
			Buff.affect(m, Poison.class).set(12);
			Buff.affect(m, Bleeding.class).set(12);
		}, () -> true, 15);
		turns("veneno", 5, true);

		SimShow.add("fumaça", () -> { clear(); SimShow.say("Bomba de fumaça: esconde você dos inimigos"); put("Monk", 3, 0); throwBomb(new SmokeBomb(), 2); }, SimShow::inRoom, 10);
		turns("fumaça", 5, false);
		SimShow.add("clarão", () -> { clear(); SimShow.say("Bomba de atordoar"); put("Monk", 3, 0); put("Guard", 3, 1); throwBomb(new FlashBangBomb(), 3); }, SimShow::inRoom, 10);
		turns("clarão", 4, false);

		SimShow.add("melhoria", () -> {
			clear();
			SimShow.say("Pergaminho de Melhoria: veja antes o que muda");
			GameScene.show(new WndUpgrade(new ScrollOfUpgrade(), Dungeon.hero.belongings.weapon, 3, NONE, NONE));
		}, () -> true, 75);
		SimShow.add("melhoria 2", () -> {
			SimShow.windows();
			Item w = new WandOfFireblast();
			w.identify();
			GameScene.show(new WndUpgrade(new ScrollOfUpgrade(), w, 3, NONE, NONE));
		}, () -> true, 60);
		SimShow.add("diário", () -> {
			SimShow.windows();
			SimShow.say("Diário completo: inimigos, plantas, armadilhas e suas anotações");
			for (Creatures.Group g : Creatures.GROUPS) for (Class<?> c : g.classes) known(c);
			WndJournal.last_index = 3;
			WndJournal.showCreatures();
			GameScene.show(new WndJournal());
		}, () -> true, 90);
		SimShow.add("herói", () -> { SimShow.windows(); SimShow.say("Dê um nome ao seu herói"); Dungeon.hero.customName = "James"; GameScene.show(new WndHero()); }, () -> true, 75);
		SimShow.add("medalhas", () -> { SimShow.windows(); SimShow.say("Medalhas novas"); Game.switchScene(BadgesScene.class); }, () -> Game.scene() instanceof BadgesScene, 75);
	}
}
