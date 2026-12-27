package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Berserk;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Hunger;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.BrokenSeal;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.armor.LeatherArmor;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.EternalIce;
import com.qsr.customspd.james.ExclusiveTalents;
import com.qsr.customspd.james.Weapons;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Vitrine "exclusivo_SPECTRAL" e "exclusivo_WARRIOR": confere os talentos que só um personagem tem (ExclusiveTalents) e
 * grava as cenas da prévia, cada uma sem o talento (_0) e com 3 pontos (_3). As linhas QUADRO levam os números da tela.
 */
public class ExclusiveShow {

	private static final String ENV = System.getenv("JAMES_VITRINE");
	public static final boolean ON = ENV != null && ENV.startsWith("exclusivo_");

	private static final int START = 20;
	private static final ArrayList<Mob> foes = new ArrayList<>();
	private static int scene = -1, frame = 0;

	public static HeroClass heroClass() {
		return HeroClass.valueOf(ENV.substring("exclusivo_".length()));
	}

	private static String[] scenes() {
		return heroClass() == HeroClass.SPECTRAL ? new String[]{"gelo_0", "gelo_3", "estilhaco_0", "estilhaco_3"}
				: new String[]{"muralha_0", "muralha_3", "ultimo_3"};
	}

	private static void check(boolean good, String what) {
		AutoTest.log((good ? "OK" : "FALHA") + " exclusivo " + heroClass() + " " + what);
	}

	/** alvo parado que não conta como surpresa */
	public static class Foe extends Gnoll {
		@Override public boolean surprisedBy(Char enemy, boolean attacking) { return false; }
		@Override public void notice() { }
		@Override public int drRoll() { return 0; }
		@Override public int defenseSkill(Char enemy) { return 0; }
	}

	private static Mob foe(int x, int y) {
		Mob g = new Foe();
		g.pos = Vitrine.cell(x, y);
		g.state = g.PASSIVE;
		GameScene.add(g);
		g.HP = g.HT = 100000;
		Dungeon.level.occupyCell(g);
		foes.add(g);
		return g;
	}

	private static void points(Hero hero, Talent t, int n) {
		for (java.util.LinkedHashMap<Talent, Integer> tier : hero.talents) if (tier.containsKey(t)) tier.put(t, n);
	}

	private static int y() {
		return Vitrine.y0 + Vitrine.H / 2;
	}

	public static void frame(String dir) {
		final Hero hero = Dungeon.hero;
		if (scene < 0) {
			Game.fixedStep = 1 / 30f;
			HeroSprite.followCamera = false;
			if (!Vitrine.findArea(Dungeon.level)) {
				check(false, "area");
				AutoTest.finish();
				return;
			}
			setup(hero);
			try {
				if (heroClass() == HeroClass.SPECTRAL) checkIce(hero);
				else checkShield(hero);
			} catch (Exception e) {
				check(false, "parou: " + e);
				e.printStackTrace();
			}
			scene = 0;
		}
		if (scene >= scenes().length) {
			Game.fixedStep = 0;
			AutoTest.finish();
			return;
		}
		String name = scenes()[scene];
		if (frame == 0) setup(hero);
		Vitrine.hideUi();
		play(hero, name, name.endsWith("_3") ? 3 : 0);
		Vitrine.camera();
		if (frame >= 6) {
			BrokenSeal.WarriorShield seal = hero.buff(BrokenSeal.WarriorShield.class);
			Frost ice = foes.get(0).buff(Frost.class);
			Vitrine.capture(dir, String.format("exclusivo_%s_%03d", name, frame - 6));
			AutoTest.log("QUADRO " + name + " " + (frame - 6) + " " + hero.HP + " " + hero.HT + " " + hero.shielding() + " "
					+ (seal == null ? 0 : seal.maxShield()) + " " + (ice == null ? 0 : Math.round(ice.cooldown())));
		}
		if (++frame > length(name)) {
			scene++;
			frame = 0;
		}
	}

	private static int length(String name) {
		return name.startsWith("gelo") ? 170 : name.startsWith("estilhaco") ? 80 : name.startsWith("muralha") ? 210 : 130;
	}

	private static void play(final Hero hero, String name, int points) {
		final Mob enemy = foes.get(0);
		if (name.startsWith("gelo")) {
			if (frame == 0) points(hero, Talent.SP_ETERNAL_ICE, points);
			if (frame == START) ExclusiveTalents.freeze(hero, enemy, 4f);
			if (frame == START + 5) check((EternalIce.of(enemy) != null) == points > 0, "bloco de gelo em volta: " + (points > 0));
			if (frame == START + 40 && points > 0) {
				//semente em que a sorte dos 30% deixa o gelo de pé
				long seed = 1;
				while (!lucky(seed)) seed++;
				Random.pushGenerator(seed);
				enemy.damage(25, hero);
				Random.popGenerator();
				check(enemy.buff(Frost.class) != null && EternalIce.of(enemy) != null, "o bloco aguentou o golpe");
			}
			if (frame > START && (frame - START) % 15 == 0 && hero.ready) hero.spendAndNext(1f);
			if (frame == length(name)) check(enemy.buff(Frost.class) == null && EternalIce.of(enemy) == null, "o gelo e o bloco acabaram");
		} else if (name.startsWith("estilhaco")) {
			if (frame == 0) {
				points(hero, Talent.SP_SHATTER, points);
				foe(Vitrine.x0 + 6, y() - 1);
				foe(Vitrine.x0 + 6, y() + 1);
			}
			if (frame == 8) Buff.affect(enemy, Frost.class, 10f);
			if (frame == START + 10) strike(hero, enemy);
		} else if (name.startsWith("muralha")) {
			if (frame == 0) {
				points(hero, Talent.WR_BULWARK, points);
				hero.buff(BrokenSeal.WarriorShield.class).supercharge(hero.buff(BrokenSeal.WarriorShield.class).maxShield());
			}
			//quatro rodadas: apanha uma vez e bate duas
			int k = frame - START;
			if (k >= 0 && k < 180) {
				if (k % 45 == 0) hurt(hero, enemy, 14);
				if (k % 45 == 15 || k % 45 == 30) strike(hero, enemy);
			}
		} else {
			if (frame == 0) {
				points(hero, Talent.WR_LAST_STAND, points);
				hero.HP = hero.HT * 2 / 3;
			}
			if (frame == START || frame == START + 30) hurt(hero, enemy, hero.HT / 2);
		}
	}

	private static boolean lucky(long seed) {
		Random.pushGenerator(seed);
		boolean good = Random.Float() < 0.05f;
		Random.popGenerator();
		return good;
	}

	/** golpe com o gesto; a sorte é sempre a mesma, para comparar as duas cenas */
	private static void strike(final Hero hero, final Char enemy) {
		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				Random.pushGenerator(7);
				int before = enemy.HP;
				hero.attack(enemy, 1f, 0f, Char.INFINITE_ACCURACY);
				Random.popGenerator();
				AutoTest.log("GOLPE " + scenes()[scene] + " " + (before - enemy.HP));
				hero.sprite.idle();
			}
		});
	}

	private static void hurt(final Hero hero, final Mob enemy, final int dmg) {
		enemy.sprite.attack(hero.pos, new Callback() {
			@Override
			public void call() {
				hero.damage(dmg, enemy);
				enemy.sprite.idle();
			}
		});
	}

	// ---------- conferência

	private static int hit(Char target, int dmg, Object src) {
		int before = target.HP;
		target.damage(dmg, src);
		int dealt = before - target.HP;
		target.HP = target.HT;
		return dealt;
	}

	private static void checkIce(Hero hero) {
		Mob a = foes.get(0), b = foe(Vitrine.x0 + 6, y() - 1);
		for (int p = 0; p <= 3; p++) {
			points(hero, Talent.SP_ETERNAL_ICE, p);
			Weapons.IceKatana katana = new Weapons.IceKatana();
			Frost ice = null;
			for (int i = 0; i < 400 && ice == null; i++) {
				katana.proc(hero, a, 1);
				ice = a.buff(Frost.class);
			}
			check(ice != null && Math.round(ice.cooldown()) == 4 + p, "katana congela " + (4 + p) + " turnos com " + p + " pontos");
			check(ice != null && ice.eternal == p > 0, "bloco com " + p + " pontos: " + (p > 0));
			if (ice != null) {
				Bundle saved = new Bundle();
				ice.storeInBundle(saved);
				Frost back = new Frost();
				back.restoreFromBundle(saved);
				check(back.eternal == p > 0, "o jogo salvo guarda o bloco");
			}
			Buff.detach(a, Frost.class);
			int kept = 0, total = 4000;
			for (int i = 0; i < total; i++) {
				if (a.buff(Frost.class) == null) Buff.affect(a, Frost.class, 5f);
				a.damage(1, hero);
				if (a.buff(Frost.class) != null) kept++;
			}
			a.HP = a.HT;
			float rate = kept / (float) total;
			check(Math.abs(rate - 0.1f * p) < 0.03f, "gelo nao quebra em " + rate + " com " + p + " pontos");
			Buff.detach(a, Frost.class);
		}
		points(hero, Talent.SP_ETERNAL_ICE, 0);
		for (int p = 0; p <= 3; p++) {
			points(hero, Talent.SP_SHATTER, p);
			Buff.detach(b, Chill.class);
			Buff.affect(a, Frost.class, 5f);
			int dealt = hit(a, 1000, hero);
			check(dealt == 1000 + 200 * p && a.buff(Frost.class) == null, "congelado levou " + dealt + " com " + p + " pontos");
			check((b.buff(Chill.class) != null) == p > 0, "vizinho lento: " + (p > 0));
			check(a.buff(Chill.class) == null, "o proprio alvo nao fica lento");
			check(hit(a, 1000, hero) == 1000, "sem gelo nao tem bonus");
		}
		Buff.detach(b, Chill.class);
		Buff.affect(a, Frost.class, 5f);
		check(hit(a, 1000, b) == 1000 && a.buff(Frost.class) == null && b.buff(Chill.class) == null, "golpe de outro so quebra o gelo");
		Buff.affect(a, Frost.class, 5f);
		check(hit(a, 1000, com.qsr.customspd.james.Fists.of(hero)) >= 1600, "poder tambem ganha o bonus");
		points(hero, Talent.SP_SHATTER, 0);
	}

	private static void checkShield(Hero hero) {
		Mob a = foes.get(0);
		BrokenSeal.WarriorShield seal = hero.buff(BrokenSeal.WarriorShield.class);
		int max = seal.maxShield();
		check(max > 5, "escudo do selo tem " + max);
		int bare = 0;
		for (int p = 0; p <= 3; p++) {
			points(hero, Talent.WR_BULWARK, p);
			seal.decShield(seal.shielding());
			ExclusiveTalents.onHit(hero);
			check(seal.shielding() == p, "um golpe devolve " + seal.shielding() + " com " + p + " pontos");
			for (int i = 0; i < 50; i++) ExclusiveTalents.onHit(hero);
			check(seal.shielding() == (p == 0 ? 0 : max), "para no maximo do selo");
			seal.supercharge(max * 3);
			ExclusiveTalents.onHit(hero);
			check(seal.shielding() == max * 3, "nao tira o escudo a mais da furia");
			hero.HT = hero.HP = 100000;
			int dealt = lost(hero, 1000, a);
			if (p == 0) bare = dealt;
			check(Math.abs(dealt - bare * (1f - 0.05f * p)) <= 2, "com escudo levou " + dealt + " com " + p + " pontos");
			seal.decShield(seal.shielding());
			check(lost(hero, 1000, a) == bare, "sem escudo leva inteiro");
		}
		points(hero, Talent.WR_BULWARK, 0);
		hero.updateHT(true);
		String floor = Dungeon.levelName;
		for (int p = 1; p <= 3; p++) {
			points(hero, Talent.WR_LAST_STAND, p);
			Dungeon.levelName = "teste" + p;
			clear(hero);
			hero.HP = hero.HT / 2; //com a vida cheia o teto de um golpe já segura
			hero.damage(hero.HT * 10, a);
			check(hero.isAlive() && hero.HP == 1 && hero.shielding() == Math.round(hero.HT * 0.1f * p), "sobreviveu com 1 de vida e escudo " + hero.shielding() + "/" + hero.HT);
		}
		Dungeon.levelName = "teste1";
		clear(hero);
		hero.HP = 0;
		ExclusiveTalents.lastStand(hero, a);
		check(hero.HP == 0, "nao vale duas vezes no mesmo andar, nem voltando a ele");
		Bundle saved = new Bundle();
		hero.buff(ExclusiveTalents.LastStand.class).storeInBundle(saved);
		hero.buff(ExclusiveTalents.LastStand.class).detach();
		ExclusiveTalents.LastStand back = new ExclusiveTalents.LastStand();
		back.restoreFromBundle(saved);
		back.attachTo(hero);
		ExclusiveTalents.lastStand(hero, a);
		check(hero.HP == 0, "gravou os andares usados");
		Dungeon.levelName = "teste9";
		ExclusiveTalents.lastStand(hero, new Hunger());
		check(hero.HP == 0, "nao salva da fome");
		//Berserker com a Fúria Imortal pronta: o Último de Pé vem antes e não gasta a fúria
		hero.subClass = HeroSubClass.BERSERKER;
		Talent.initSubclassTalents(hero);
		points(hero, Talent.DEATHLESS_FURY, 3);
		Berserk rage = Buff.affect(hero, Berserk.class);
		clear(hero);
		for (int i = 0; i < 60; i++) rage.damage(hero.HT);
		hero.HP = hero.HT / 2; //com a vida cheia o teto de um golpe já segura
		hero.damage(hero.HT * 10, a);
		check(hero.isAlive() && hero.HP == 1 && !rage.raging(), "vem antes da Furia Imortal");
		hero.buff(com.qsr.customspd.actors.buffs.Barrier.class).detach();
		hero.HP = hero.HT / 2; //com a vida cheia o teto de um golpe já segura
		hero.damage(hero.HT * 10, a);
		check(hero.isAlive() && hero.HP == 0 && rage.raging(), "no golpe seguinte entra a Furia Imortal");
		rage.detach();
		hero.HP = hero.HT;
		hero.subClass = HeroSubClass.NONE;
		hero.buff(ExclusiveTalents.LastStand.class).detach();
		points(hero, Talent.WR_LAST_STAND, 0);
		Dungeon.levelName = floor;
	}

	private static void clear(Hero hero) {
		hero.HP = hero.HT;
		Buff.detach(hero, com.qsr.customspd.actors.buffs.Barrier.class);
		BrokenSeal.WarriorShield seal = hero.buff(BrokenSeal.WarriorShield.class);
		seal.decShield(seal.shielding());
	}

	/** vida e escudo que o golpe tirou */
	private static int lost(Hero hero, int dmg, Object src) {
		int before = hero.HP + hero.shielding();
		hero.damage(dmg, src);
		int dealt = before - hero.HP - hero.shielding();
		hero.HP = hero.HT;
		return dealt;
	}

	// ---------- cena

	private static void setup(Hero hero) {
		Level l = Dungeon.level;
		foes.clear();
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (com.qsr.customspd.items.Heap h : new ArrayList<>(l.heaps.valueList())) h.destroy();
		for (int dy = -1; dy <= Vitrine.H; dy++) for (int dx = -1; dx < Vitrine.W + 2; dx++) {
			int c = Vitrine.cell(Vitrine.x0 + dx, Vitrine.y0 + dy);
			if (l.traps.get(c) != null) l.traps.remove(c);
			if (l.plants.get(c) != null) l.uproot(c);
			if (l.map[c] != Terrain.EMPTY) {
				Level.set(c, Terrain.EMPTY);
				GameScene.updateMap(c);
			}
		}
		for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
		for (Buff b : hero.buffs().toArray(new Buff[0])) if (b instanceof com.qsr.customspd.actors.buffs.Barrier) b.detach();
		hero.lvl = 40;
		hero.STR = 18;
		hero.updateHT(true);
		hero.HP = hero.HT;
		if (heroClass() == HeroClass.WARRIOR && hero.buff(BrokenSeal.WarriorShield.class) == null) {
			Armor armor = new LeatherArmor();
			armor.identify();
			for (int i = 0; i < 10; i++) armor.upgrade();
			armor.affixSeal(new BrokenSeal());
			hero.belongings.armor = armor;
			armor.activate(hero);
		}
		if (hero.buff(BrokenSeal.WarriorShield.class) != null) clear(hero);
		for (Talent t : new Talent[]{Talent.SP_ETERNAL_ICE, Talent.SP_SHATTER, Talent.WR_BULWARK, Talent.WR_LAST_STAND}) points(hero, t, 0);
		hero.pos = Vitrine.cell(Vitrine.x0 + 4, y());
		hero.sprite.place(hero.pos);
		foe(Vitrine.x0 + 5, y());
		hero.sprite.turnTo(hero.pos, foes.get(0).pos);
		hero.sprite.idle();
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		Arrays.fill(l.discoverable, true);
		GameScene.updateFog();
	}
}
