package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.buffs.Terror;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.armor.ClassArmor;
import com.qsr.customspd.items.armor.ClothArmor;
import com.qsr.customspd.items.wands.WandOfMagicMissile;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.ClassEdge;
import com.qsr.customspd.james.ClassTalents;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.KnightServant;
import com.qsr.customspd.james.PactCopy;
import com.qsr.customspd.james.Powers;
import com.qsr.customspd.james.Servant;
import com.qsr.customspd.james.Weapons;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;

/**
 * Vitrine "coroa_FIGHTER", "coroa_ARCHER", "coroa_SPECTRAL" e "coroa_SUMMONER": mede a coroa com a arma contra o soco de
 * antes, confere os talentos trocados em 27/12 e grava as cenas da prévia sem o talento (_0) e com ele cheio (_4).
 */
public class CrownShow {

	private static final String ENV = System.getenv("JAMES_VITRINE");
	public static final boolean ON = ENV != null && ENV.startsWith("coroa_");
	/** nível, força e melhorias da arma: a mediana do robô (Duelo) */
	private static final int[][] STAGES = {{13, 13, 3}, {30, 17, 9}, {50, 21, 12}};
	private static final int START = 15;

	private static final ArrayList<Mob> foes = new ArrayList<>();
	private static int scene = -1, frame = 0, wait = 0;

	public static HeroClass heroClass() {
		return HeroClass.valueOf(ENV.substring("coroa_".length()));
	}

	private static String[] scenes() {
		switch (heroClass()) {
			case FIGHTER: return new String[]{"meteoro_0", "meteoro_4"};
			case ARCHER: return new String[]{"tempestade_0", "tempestade_4", "cerco_0", "cerco_4"};
			case SPECTRAL: return new String[]{"danca_0", "danca_4", "execucao_0", "execucao_4"};
			default: return new String[]{"colheita_0", "colheita_4", "ordem_0", "ordem_3", "ossada_0", "ossada_3"};
		}
	}

	private static void check(boolean good, String what) {
		AutoTest.log((good ? "OK" : "FALHA") + " coroa " + heroClass() + " " + what);
	}

	/** gnoll que anda e bate de verdade, mas fraquinho */
	public static class Foe extends Gnoll {
		@Override public int drRoll() { return 0; }
		@Override public int defenseSkill(Char enemy) { return 0; }
		@Override public int damageRoll() { return 1; }
		@Override public boolean surprisedBy(Char enemy, boolean attacking) { return enemy.invisible > 0; }
	}

	private static Mob foe(int dx, int dy, int hp) {
		Mob g = new Foe();
		g.pos = Vitrine.cell(Vitrine.x0 + dx, y() + dy);
		GameScene.add(g);
		g.HP = g.HT = hp;
		g.state = g.HUNTING;
		Dungeon.level.occupyCell(g);
		foes.add(g);
		return g;
	}

	private static int y() {
		return Vitrine.y0 + Vitrine.H / 2;
	}

	private static void points(Hero hero, Talent t, int n) {
		for (LinkedHashMap<Talent, Integer> tier : hero.talents) if (tier.containsKey(t)) { tier.put(t, n); return; }
		while (hero.talents.size() < 4) hero.talents.add(new LinkedHashMap<>());
		hero.talents.get(3).put(t, n);
	}

	private static void arm(Hero hero, int[] stage) {
		hero.lvl = stage[0];
		hero.STR = stage[1];
		hero.updateHT(true);
		hero.HP = hero.HT;
		MeleeWeapon w = heroClass() == HeroClass.FIGHTER ? new Weapons.CombatGloves() : heroClass() == HeroClass.ARCHER ? new Weapons.HunterDagger()
				: heroClass() == HeroClass.SPECTRAL ? new Weapons.IceKatana() : new MagesStaff(new WandOfMagicMissile());
		w.identify();
		for (int i = 0; i < stage[2]; i++) w.upgrade();
		w.cursed = false;
		hero.belongings.weapon = w;
		w.activate(hero);
		SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
		if (bow != null) bow.detachAll(hero.belongings.backpack);
		if (heroClass() == HeroClass.ARCHER) {
			bow = new SpiritBow();
			bow.identify();
			for (int i = 0; i < stage[2]; i++) bow.upgrade();
			hero.belongings.backpack.items.add(bow);
		}
	}

	private static float mean(Hero hero, boolean crown) {
		long sum = 0;
		for (int i = 0; i < 20000; i++) sum += crown ? ClassEdge.crownBlow(hero) : Fists.punch(hero);
		return sum / 20000f;
	}

	private static void measure(Hero hero) {
		for (int[] stage : STAGES) for (int up : new int[]{0, stage[2], 15}) {
			arm(hero, new int[]{stage[0], stage[1], up});
			AutoTest.log(String.format(java.util.Locale.ROOT, "COROA %s nivel=%d arma=+%d soco=%.1f arma=%.1f", heroClass(), stage[0], up, mean(hero, false), mean(hero, true)));
		}
		arm(hero, STAGES[1]);
		float good = mean(hero, true);
		arm(hero, new int[]{30, 17, 0});
		check(good > mean(hero, true) * 1.2f, "arma melhor deixa a coroa mais forte");
	}

	private static void cast(Hero hero, Powers.Power power, int target) {
		try {
			ClassArmor armor = ClassArmor.upgrade(hero, new ClothArmor());
			armor.charge = 100;
			hero.armorAbility = power;
			java.lang.reflect.Method run = Powers.Power.class.getDeclaredMethod("activate", ClassArmor.class, Hero.class, Integer.class);
			run.setAccessible(true);
			run.invoke(power, armor, hero, target);
			check(armor.charge < 100, power.name() + " saiu");
		} catch (Exception e) {
			check(false, power.name() + " " + e + " " + e.getCause());
		}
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
			for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
			try {
				setup(hero);
				measure(hero);
				setup(hero);
				checks(hero);
			} catch (Throwable e) {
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
		if (frame == 0) {
			if (!hero.ready && ++wait < 300) return;
			wait = 0;
			setup(hero);
			place(hero, name);
		}
		Vitrine.hideUi();
		int points = name.charAt(name.length() - 1) - '0';
		if (frame == START) {
			Random.pushGenerator(5);
			act(hero, name, points);
			Random.popGenerator();
		} else if (frame > START + 25 && hero.ready && frame % 12 == 0) hero.spendAndNext(1f);
		hero.HP = hero.HT;
		if (frame == START + 28) after(hero, name, points);
		Vitrine.camera();
		if (frame >= 6) Vitrine.capture(dir, String.format("coroa_%s_%03d", name, frame - 6));
		if (++frame > 130) {
			scene++;
			frame = 0;
		}
	}

	private static void place(Hero hero, String name) {
		int big = 100000;
		if (name.startsWith("meteoro")) { foe(4, 0, big); foe(5, 0, big); foe(5, -1, big); foe(4, 1, big); }
		else if (name.startsWith("tempestade")) { foe(5, 0, big); foe(6, -1, big); foe(6, 1, big); }
		else if (name.startsWith("cerco")) { foe(3, 0, big); foe(5, 0, big); }
		else if (name.startsWith("danca")) { foe(5, 0, big); foe(6, -1, big); foe(6, 1, big); }
		else if (name.startsWith("execucao")) { foe(4, 0, 20); foe(5, -1, big); foe(5, 1, big); }
		else if (name.startsWith("colheita")) { foe(4, 0, big); foe(5, -1, big); foe(5, 1, big); }
		else if (name.startsWith("ordem")) foe(3, 0, big);
		else { foe(4, 0, big); foe(5, 1, big); }
	}

	private static void act(Hero hero, String name, int points) {
		Mob first = foes.get(0);
		if (name.startsWith("meteoro")) { points(hero, Talent.AB_METEOR_B, points); cast(hero, new Powers.Meteor(), first.pos); }
		else if (name.startsWith("tempestade")) { points(hero, Talent.AB_RAIN_B, points); cast(hero, new Powers.Rain(), hero.pos); }
		else if (name.startsWith("cerco")) { points(hero, Talent.AB_PIERCER_B, points); cast(hero, new Powers.Piercer(), first.pos); }
		else if (name.startsWith("danca")) { points(hero, Talent.AB_BLADES_B, points); cast(hero, new Powers.Blades(), hero.pos); }
		else if (name.startsWith("execucao")) { points(hero, Talent.AB_EXECUTION_B, points); cast(hero, new Powers.Execution(), first.pos); }
		else if (name.startsWith("colheita")) { points(hero, Talent.AB_HARVEST_B, points); cast(hero, new Powers.Harvest(), hero.pos); }
		else if (name.startsWith("ordem")) {
			sub(hero, HeroSubClass.DOPPELGANGER);
			points(hero, Talent.SC_DOPPELGANGER_2, points);
			PactCopy.create(hero, 2);
		} else {
			sub(hero, HeroSubClass.NECROMANCER);
			points(hero, Talent.SC_NECROMANCER_2, points);
			Servant s = new Servant();
			s.pos = Vitrine.cell(Vitrine.x0 + 4, y() + 1);
			GameScene.add(s);
			s.HP = s.HT = 5;
			s.damage(100, first);
		}
	}

	private static void sub(Hero hero, HeroSubClass sub) {
		hero.subClass = sub;
		hero.talents.clear();
		Talent.initClassTalents(hero);
		Talent.initSubclassTalents(hero);
	}

	/** o efeito que tem de estar no inimigo pouco depois */
	private static void after(Hero hero, String name, int points) {
		boolean on = points > 0;
		Mob a = foes.get(0), b = foes.size() > 1 ? foes.get(1) : a;
		if (name.startsWith("tempestade")) check((a.buff(Roots.class) != null) == on, name + " presos");
		if (name.startsWith("danca")) check((a.buff(Cripple.class) != null) == on, name + " lentos");
		if (name.startsWith("execucao")) check(!a.isAlive() && (b.buff(Terror.class) != null) == on, name + " fogem");
		if (name.startsWith("colheita")) check((a.buff(Bleeding.class) != null) == on, name + " sangram");
		if (name.startsWith("ossada")) check((a.buff(Roots.class) != null) == on, name + " presos pelos ossos");
		if (name.startsWith("meteoro") || name.startsWith("cerco")) AutoTest.log("LUGAR " + name + " x=" + (a.pos % Dungeon.level.width() - Vitrine.x0) + " vizinho x=" + (b.pos % Dungeon.level.width() - Vitrine.x0));
	}

	// ---------- conferência

	private static int blow(Hero hero, Char enemy) {
		return ClassTalents.onHit(hero, enemy, 1000);
	}

	private static void checks(Hero hero) {
		Mob a = foe(4, 0, 1000);
		switch (heroClass()) {
			case FIGHTER:
				sub(hero, HeroSubClass.PUGILIST);
				points(hero, Talent.FT_KNOCKOUT, 2);
				ClassTalents.onKill();
				check(hero.buff(Haste.class) != null, "Gosto da Vitoria da pressa");
				Buff.detach(hero, Haste.class);
				break;
			case ARCHER:
				sub(hero, HeroSubClass.HUNTER);
				points(hero, Talent.AR_BARBED, 2);
				for (int i = 0; i < 60; i++) blow(hero, a);
				check(a.buff(Cripple.class) != null && a.buff(Bleeding.class) == null, "Pontas Farpadas deixam lento e nao sangram");
				break;
			case SPECTRAL:
				sub(hero, HeroSubClass.REAPER);
				points(hero, Talent.SC_REAPER_1, 3);
				check(blow(hero, a) == 1000, "Fio da Morte nao vale com vida cheia");
				a.HP = 400;
				check(blow(hero, a) == 1450, "Fio da Morte +45% abaixo da metade");
				a.HP = 1000;
				points(hero, Talent.SC_REAPER_3, 3);
				Fists.of(hero).gain(-1000);
				int before = Fists.of(hero).energy();
				ClassTalents.onKill();
				check(Fists.of(hero).energy() == before + 15, "Ultimo Suspiro da 15 de energia");
				sub(hero, HeroSubClass.VEILWALKER);
				float bare = ClassTalents.evasion(100);
				points(hero, Talent.SC_VEILWALKER_3, 3);
				check(bare == 100 && Math.round(ClassTalents.evasion(100)) == 118, "Corpo Ausente desvia 18% mais");
				points(hero, Talent.SC_VEILWALKER_1, 3);
				int hid = 0;
				for (int i = 0; i < 4000; i++) {
					ClassTalents.onDefend(hero, a, 10);
					if (hero.buff(Invisibility.class) != null) { hid++; hero.buff(Invisibility.class).detach(); }
				}
				check(Math.abs(hid / 4000f - 0.15f) < 0.03f, "Nevoa esconde em " + hid / 4000f);
				points(hero, Talent.SC_VEILWALKER_2, 3);
				check(blow(hero, a) == 1000, "Passo do Veu nao vale de frente");
				Buff.affect(hero, Invisibility.class, 5f);
				check(blow(hero, a) == 1450, "Passo do Veu +45% de surpresa");
				hero.buff(Invisibility.class).detach();
				break;
			default:
				sub(hero, HeroSubClass.DOPPELGANGER);
				points(hero, Talent.SU_PACK, 2);
				check(blow(hero, a) == 1000, "Matilha nao vale sozinho");
				PactCopy.create(hero, 1);
				Mob copy = null;
				for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy) copy = m;
				int home = a.pos;
				a.pos = copy.pos + 1;
				check(blow(hero, a) == 1200, "Matilha +20% com aliado ao lado");
				a.pos = home;
				float[] sum = new float[2];
				for (int p = 0; p < 2; p++) {
					points(hero, Talent.SC_DOPPELGANGER_2, 3 * p);
					for (int i = 0; i < 20000; i++) sum[p] += copy.damageRoll();
				}
				check(Math.abs(sum[1] / sum[0] - 1.3f) < 0.04f, "Ordem de Ataque: copias batem x" + sum[1] / sum[0]);
				check(blow(hero, foe(6, 1, 1000)) == 1000, "Ordem de Ataque nao fortalece mais o Invocador");
				points(hero, Talent.SC_DOPPELGANGER_1, 3);
				copy.HP = copy.HT = 10000;
				for (Buff b : copy.buffs().toArray(new Buff[0])) if (b instanceof com.qsr.customspd.actors.buffs.Barrier) b.detach();
				copy.damage(1000, a);
				check(copy.HP == 10000 - 760, "Estandarte: copia perdeu " + (10000 - copy.HP));
				copy.destroy();
				copy.sprite.killAndErase();
				sub(hero, HeroSubClass.NECROMANCER);
				Servant s = new Servant();
				KnightServant k = new KnightServant();
				Servant.Companion pet = new Servant.Companion();
				float[][] all = new float[3][2];
				for (int p = 0; p < 2; p++) {
					points(hero, Talent.SC_NECROMANCER_1, 3 * p);
					for (int i = 0; i < 40000; i++) { all[0][p] += s.damageRoll(); all[1][p] += k.damageRoll(); all[2][p] += pet.damageRoll(); }
				}
				AutoTest.log("MAGIA MORTA (forca minima, arredonda) esqueleto x" + all[0][1] / all[0][0] + " cavaleiro x" + all[1][1] / all[1][0]);
				check(Math.abs(all[2][1] / all[2][0] - 1f) < 0.02f, "Magia Morta nao vale para o companheiro do Sino");
				check(all[0][1] > all[0][0], "Magia Morta fortalece o esqueleto");
		}
	}

	// ---------- cena

	private static void setup(Hero hero) {
		Level l = Dungeon.level;
		foes.clear();
		int x = PowerCheck.x0, yy = PowerCheck.y0;
		PowerCheck.x0 = Vitrine.x0;
		PowerCheck.y0 = Vitrine.y0;
		PowerCheck.prepare(hero, heroClass(), HeroSubClass.NONE);
		PowerCheck.x0 = x;
		PowerCheck.y0 = yy;
		for (Buff b : hero.buffs().toArray(new Buff[0])) if (b instanceof Haste || b instanceof Invisibility) b.detach();
		arm(hero, STAGES[1]);
		hero.pos = Vitrine.cell(Vitrine.x0 + 1, y());
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		Arrays.fill(l.discoverable, true);
		GameScene.updateFog();
	}
}
