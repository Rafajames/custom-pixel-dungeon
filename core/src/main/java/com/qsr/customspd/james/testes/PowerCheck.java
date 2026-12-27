package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.CorrosiveGas;
import com.qsr.customspd.actors.blobs.Electricity;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.Freezing;
import com.qsr.customspd.actors.buffs.Adrenaline;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Corrosion;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.actors.buffs.Dread;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Light;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.buffs.Terror;
import com.qsr.customspd.actors.buffs.Vulnerable;
import com.qsr.customspd.actors.buffs.Weakness;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.effects.Pushing;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.rings.Ring;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.items.wands.WandOfCorrosion;
import com.qsr.customspd.items.wands.WandOfCorruption;
import com.qsr.customspd.items.wands.WandOfDisintegration;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfFrost;
import com.qsr.customspd.items.wands.WandOfLightning;
import com.qsr.customspd.items.wands.WandOfLivingEarth;
import com.qsr.customspd.items.wands.WandOfMagicMissile;
import com.qsr.customspd.items.wands.WandOfPrismaticLight;
import com.qsr.customspd.items.wands.WandOfRegrowth;
import com.qsr.customspd.items.wands.WandOfTransfusion;
import com.qsr.customspd.items.wands.WandOfWarding;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.james.Arrows;
import com.qsr.customspd.james.Besteiro;
import com.qsr.customspd.james.ClassEdge;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.Elements;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.KnightServant;
import com.qsr.customspd.james.MetaForm;
import com.qsr.customspd.james.PactCopy;
import com.qsr.customspd.james.PowerCore;
import com.qsr.customspd.james.Servant;
import com.qsr.customspd.james.SpectralDouble;
import com.qsr.customspd.james.StaffSpecial;
import com.qsr.customspd.james.Staves;
import com.qsr.customspd.james.StoneWall;
import com.qsr.customspd.james.WindWand;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;

/**
 * Mede cada poder e cada especial de cajado num campo limpo, com um herói sempre igual (nível 50, força 10, sem
 * equipamento), e compara com os valores aprovados em 24/12/2026: energia, dano, cura, duração, alcance e efeito.
 * Quem mudar o equilíbrio de propósito muda o número aqui junto.
 */
class PowerCheck {

	/** quantas medições têm de sair no relatório: 41 poderes e 18 especiais com 3 e com 4 cargas */
	static final int TOTAL = 45 + 18 * 2;

	private static final int W = 16, H = 7, HX = 4, HY = 3, LEVEL = 50, HT = 500;
	/** soco no nível 50 com força 10, sem luvas; besta comum no nível 50 (11 a 26, mais 0 a 4 da força que sobra) */
	private static final int PLO = 52, PHI = 108, BLO = 11, BHI = 30;
	/** os poderes do Lutador batem uma parte do soco, e os tiros de poder uma parte do virote (24/12, ClassEdge) */
	private static final float GLOVE = ClassEdge.punch(HeroClass.FIGHTER), FP = ClassEdge.FIGHTER_POWER * GLOVE, BP = ClassEdge.BOLT_POWER;
	/** o Necromante bate 25% mais forte com os poderes; a cura é contada antes desse aumento */
	private static final float NECRO = 1.25f;
	/** poderes do Espectral e do Invocador: parte do soco */
	private static final float SP = ClassEdge.punch(HeroClass.SPECTRAL), SU = ClassEdge.punch(HeroClass.SUMMONER);

	// ---------- os inimigos de mentira ----------

	/** não age, não morre e anota cada golpe dos poderes (o fogo e o veneno batem depois e não contam) */
	public static class Dummy extends Rat {
		final ArrayList<Integer> hits = new ArrayList<>();
		int start;
		boolean safe;

		{ state = PASSIVE; }

		@Override
		protected boolean act() {
			spend(TICK);
			return true;
		}

		@Override
		public void damage(int dmg, Object src) {
			int before = HP;
			super.damage(dmg, src);
			if (src instanceof Fists || src instanceof Wand || src == TAP) hits.add(before - HP);
		}
	}

	/** golpe de fora, para conferir o que muda no dano seguinte */
	private static final Object TAP = new Object();

	private interface Step { void run(Hero hero) throws Exception; }
	/** devolve o que saiu errado; "" = certo */
	private interface Check { String run(Hero hero) throws Exception; }

	private static class Case {
		final int power, cost;
		final HeroClass cls;
		final HeroSubClass sub;
		int[][] at = {};
		int[] safeAt;
		int aim = 1, hits = 0;
		float lo, hi;
		Class<? extends Buff> buff;
		float turns = -1;
		Step before;
		Check also;

		Case(int power, HeroClass cls, HeroSubClass sub, int cost) {
			this.power = power;
			this.cls = cls;
			this.sub = sub;
			this.cost = cost;
		}
		/** alvos, em casas a partir do herói: x, y, x, y... */
		Case at(int... xy) {
			at = new int[xy.length / 2][];
			for (int i = 0; i < at.length; i++) at[i] = new int[]{xy[2 * i], xy[2 * i + 1]};
			return this;
		}
		/** um inimigo fora do alcance: não pode levar nada */
		Case safe(int x, int y) { safeAt = new int[]{x, y}; return this; }
		Case aim(int x) { aim = x; return this; }
		Case dmg(float lo, float hi, int hits) { this.lo = lo; this.hi = hi; this.hits = hits; return this; }
		Case fixed(int dmg) { return dmg(dmg, dmg, 1); }
		Case punch(float times) { return dmg(PLO * times, PHI * times, 1); }
		Case bow(float times, int distance) {
			float far = 1f + 0.05f * Math.min(8, distance);
			return dmg(BLO * BP * times * far, BHI * BP * times * far, 1);
		}
		/** efeito nos alvos; turns -1 = só tem de existir */
		Case buff(Class<? extends Buff> b, float t) { buff = b; turns = t; return this; }
		Case before(Step s) { before = s; return this; }
		Case also(Check c) { also = c; return this; }
	}

	private static final ArrayList<Case> CASES = new ArrayList<>();

	private static Case add(int power, HeroClass cls, HeroSubClass sub, int cost) {
		Case c = new Case(power, cls, sub, cost);
		CASES.add(c);
		return c;
	}

	private static void build() {
		HeroSubClass none = HeroSubClass.NONE;
		HeroClass f = HeroClass.FIGHTER, a = HeroClass.ARCHER, s = HeroClass.SPECTRAL, m = HeroClass.SUMMONER, d = HeroClass.DRUID;

		//Lutador
		add(0, f, none, 20).at(1, 0).safe(1, 1).punch(2 * FP).buff(Burning.class, -1);
		add(1, f, none, 30).at(1, 0).safe(1, 1).dmg(PLO * FP * .6f, PHI * FP * .6f, 5);
		add(3, f, none, 25).at(1, 0).safe(1, 1).punch(2 * FP).buff(Paralysis.class, 2).also(h -> moved(0, 4));
		add(45, f, none, 25).at(1, 0).also(h -> {
			String bad = lasts(h, Fists.Counter.class, 6);
			int taken = Fists.counter(h, dummies.get(0), 50);
			return bad + (taken == 0 ? "" : " bloqueio=" + taken) + (h.buff(Fists.Counter.class) == null ? "" : " naoGastou")
					+ range(dummies.get(0).hits, 1, PLO * 2 * FP, PHI * 2 * FP);
		});
		add(46, f, none, 45).at(1, 0, 4, 0).buff(Paralysis.class, 2).also(h -> {
			ArrayList<Integer> one = dummies.get(0).hits;
			if (one.size() != 2) return " golpes=" + one;
			return moved(0, 2) + range(new ArrayList<>(one.subList(0, 1)), 1, PLO * 1.5f * FP, PHI * 1.5f * FP)
					+ range(new ArrayList<>(one.subList(1, 2)), 1, PLO * FP, PHI * FP) + range(dummies.get(1).hits, 1, PLO * FP, PHI * FP);
		});
		add(8, f, none, 70).also(h -> {
			String bad = lasts(h, Fists.Aura.class, 15) + lasts(h, Adrenaline.class, 15);
			ArrayList<Integer> punches = new ArrayList<>();
			for (int i = 0; i < 400; i++) punches.add(Fists.punch(h));
			return bad + mean(punches, PLO * 1.25f * GLOVE, PHI * 1.25f * GLOVE);
		});

		//Besteiro (custo 0 na tabela gasta 1: decisão do James de 23/12)
		add(31, a, none, 1).at(3, 0, 5, 0).safe(4, 1).aim(3).dmg(BLO * BP * 2 * 1.15f, BHI * BP * 2 * 1.25f, 1);
		add(35, a, none, 1).at(3, 0).safe(3, 1).aim(3).bow(1.5f, 3).buff(Frost.class, 6).also(h -> {
			//o golpe seguinte bate 30% mais forte e não quebra o gelo
			Dummy r = dummies.get(0);
			r.hits.clear();
			r.damage(1000, TAP);
			return range(r.hits, 1, 1300, 1300) + (r.buff(Frost.class) == null ? " quebrouOGelo" : "");
		});
		add(36, a, none, 45).at(4, 0, 5, 1).safe(7, 0).aim(4).dmg(BLO * BP * 1.5f * 1.2f, BHI * BP * 1.5f * 1.25f, 1);
		add(37, a, none, 60).at(3, 0, 5, 1).safe(5, -2).aim(3).dmg(BLO * BP * 4 * 1.15f, BHI * BP * 4 * 1.25f, 1).buff(Burning.class, -1);
		add(43, a, none, 1).at(3, 0).aim(3).bow(1, 3).buff(Fists.HunterMark.class, 10).also(h -> {
			Dummy r = dummies.get(0);
			r.hits.clear();
			r.damage(1000, TAP);
			return range(r.hits, 1, 1300, 1300);
		});
		add(44, a, none, 40).at(1, 0).bow(2, 4).also(h -> h.pos == cell(-3, 0) ? "" : " pulou=" + (h.pos - cell(0, 0)));
		add(47, a, HeroSubClass.MARKSMAN, 30).at(2, 0).also(h -> {
			int shot = Besteiro.shot(h, dummies.get(0), 100);
			return h.buff(Besteiro.Vigil.class) == null ? " semVigilia" : shot == 200 ? "" : " tiro=" + shot;
		});
		//Artífice: 20% mais barato (50 vira 40)
		add(48, a, HeroSubClass.HUNTER, 40).aim(2).also(h -> h.buff(Besteiro.Turret.class) == null ? " semTorre" : "");

		//Espectral
		add(5, s, none, 30).at(5, 0).aim(5).punch(2 * SP)
				.also(h -> Dungeon.level.adjacent(h.pos, dummies.get(0).pos) ? "" : " naoChegouAoLado");
		add(7, s, none, 50).at(3, 0, 5, 1).safe(4, 2).aim(3).punch(1.5f * SP);
		add(39, s, none, 30).at(1, 0).safe(1, 1).punch(1.5f * SP).buff(Terror.class, 8);
		add(40, s, none, 40).also(h -> allies(SpectralDouble.class, 1, 15 + 3 * LEVEL));

		//um turno na névoa: lento; quem está fora não sente. O congelamento está na vitrine poderes_SPECTRAL
		add(Fists.MIST, s, none, 40).at(1, 0, 2, 2, 3, 0).also(h -> (dummies.get(0).buff(Chill.class) == null || dummies.get(1).buff(Chill.class) == null ? " semLentidao" : "")
				+ (dummies.get(2).buff(Chill.class) != null ? " longeDemais" : "") + (h.buff(Chill.class) != null ? " heroiLento" : ""));
		add(Fists.FALL, s, none, 60).at(4, 0).safe(6, 0).aim(4).punch(3 * SP);

		//Invocador e as duas subclasses
		add(Fists.CHAIN, m, none, 30).at(7, 0).aim(7).before(h -> PactCopy.create(h, 1)).buff(Roots.class, 4)
				.also(h -> Dungeon.level.distance(first(PactCopy.class).pos, dummies.get(0).pos) <= 1 ? "" : " naoPuxou");
		add(Fists.ASSAULT, m, HeroSubClass.DOPPELGANGER, 45).at(5, 0).aim(5).before(h -> PactCopy.create(h, 2)).also(h -> {
			int near = 0;
			for (Mob mob : Dungeon.level.mobs) if (mob instanceof PactCopy && Dungeon.level.adjacent(mob.pos, dummies.get(0).pos)) near++;
			return (near == 2 ? "" : " copiasAoLado=" + near) + (dummies.get(0).HP < dummies.get(0).HT ? "" : " semDano");
		});
		add(9, m, none, 60).also(h -> allies(PactCopy.class, 1, HT / 2));
		add(4, m, none, 40).at(1, 0, 2, 1).safe(3, 0).punch(1.5f * SU).also(h -> moved(1, 2));
		add(33, m, none, 40).before(h -> {
			Servant hurt = new Servant();
			Servant.raise(hurt, 0);
			hurt.HP = 1;
		}).also(h -> {
			Mob ally = first(Servant.class);
			return healed(h, 10 + 2 * LEVEL) + lasts(h, Fists.HolyWeapon.class, 30)
					+ (ally == null ? " semAliado" : (ally.HP < ally.HT ? " aliado=" + ally.HP : "") + lasts(ally, Adrenaline.class, 20));
		});
		add(27, m, HeroSubClass.NECROMANCER, 53).also(h -> allies(Servant.class, 1, (12 + 5 * LEVEL) / 2));
		add(Fists.KNIGHT, m, HeroSubClass.NECROMANCER, 100).before(h -> {
			//com 3 esqueletos, o Cavaleiro toma o lugar de um
			for (int i = 0; i < 3; i++) Servant.raise(new Servant(), 0);
		}).also(h -> allies(KnightServant.class, 1, (30 + 5 * LEVEL) / 2)
				+ (Servant.count(Servant.class) == 2 && Servant.full() ? "" : " esqueletos=" + Servant.count(Servant.class)));
		add(28, m, HeroSubClass.NECROMANCER, 25).at(3, 0).safe(3, 1).aim(3).dmg((3 + LEVEL / 2) * SU * NECRO, (8 + LEVEL) * SU * NECRO, 1)
				.also(h -> healed(h, Math.round(total() / NECRO / 2)));
		add(30, m, HeroSubClass.NECROMANCER, 30).at(3, 0, 4, 1).safe(5, 0).aim(3).buff(Weakness.class, 10)
				.also(h -> lasts(dummies.get(1), Vulnerable.class, 10) + (dummies.get(2).buff(Weakness.class) == null ? "" : " longeDemais"));
		add(29, m, HeroSubClass.NECROMANCER, 40).at(1, 0, 1, 1).safe(5, 0).before(h -> Servant.raise(new Servant(), 0))
				.fixed(Math.round((10 + 2 * LEVEL) * NECRO)).also(h -> first(Servant.class) == null ? "" : " esqueletoFicou");
		add(34, m, HeroSubClass.NECROMANCER, 60).at(2, 0, 5, 2).punch(SU * NECRO).also(h -> healed(h, Math.round(total() / NECRO / 4)));
		add(Fists.SWAP, m, HeroSubClass.DOPPELGANGER, 15).before(h -> {
			PactCopy.create(h, 1);
			swapTo = first(PactCopy.class).pos;
		}).also(h -> h.pos == swapTo ? "" : " naoTrocou");
		add(10, m, HeroSubClass.DOPPELGANGER, 80).also(h -> {
			//com cópia viva, invocar de novo é recusado e não gasta energia
			int energy = Fists.of(h).energy();
			Fists.of(h).gain(100);
			int full = Fists.of(h).energy();
			Fists.of(h).cast(h, 9, h.pos);
			boolean refused = Fists.of(h).energy() == full;
			Fists.of(h).gain(energy - full);
			return allies(PactCopy.class, PactCopy.MAX, HT * 30 / 100) + (refused ? "" : " invocouComCopiaViva");
		});

		//Druida Elemental
		add(38, d, ElementalForm.SUBCLASS, 25).at(3, 0, 3, 2).safe(4, 0).aim(3).punch(.5f).buff(Burning.class, -1)
				.also(h -> burned ? "" : " semFogoNoChao");
		add(14, d, ElementalForm.SUBCLASS, 40).at(1, 0, 3, 1).safe(4, 0).fixed(6 + LEVEL / 2).buff(Frost.class, 5);
		add(41, d, ElementalForm.SUBCLASS, 30).aim(3).also(h -> allies(StoneWall.class, 3, -1));
		add(25, d, ElementalForm.SUBCLASS, 60).at(2, 0, 5, 2).punch(1);
		add(12, d, ElementalForm.SUBCLASS, 50).at(4, 0, 5, 1).safe(6, 0).aim(4).fixed(22 + LEVEL);
		//os quatro especiais: dano com o andar 1, nível 50 e sem arma
		int lo = 28 + 2 * LEVEL, hi = 49 + 3 * LEVEL;
		add(Fists.LAVA, d, ElementalForm.SUBCLASS, 100).before(h -> form(h, 0)).at(4, 0, 5, 1).safe(6, 0).aim(4).dmg(lo * .75f, hi * .75f, 1);
		add(Fists.ICE, d, ElementalForm.SUBCLASS, 100).before(h -> form(h, 1)).at(2, 0, 4, 0).safe(-1, 0).aim(4).dmg(lo * .75f, hi * .75f, 1).buff(Frost.class, 6);
		add(Fists.WIND, d, ElementalForm.SUBCLASS, 100).before(h -> form(h, 2)).at(2, 0, 5, 1).safe(7, 0).aim(4).dmg(lo * .75f, hi * .75f, 1);
		add(Fists.THICKET, d, ElementalForm.SUBCLASS, 100).before(h -> form(h, 3)).at(4, 0, 6, 0).safe(8, 0).aim(4).dmg(lo * .75f, hi * .75f, 1).buff(com.qsr.customspd.actors.buffs.Roots.class, 6)
				.also(h -> Dungeon.level.map[cell(4, 1)] == Terrain.GRASS ? "" : " chaoSemGrama");

		//Druida Metamorfa: a barra cheia desce 1/8 por turno (12%); tocar de novo solta o especial e gasta 50
		for (int i = 0; i < 3; i++) {
			final int form = i;
			Case c = add(MetaForm.POWERS[i], d, MetaForm.SUBCLASS, 12).before(h -> {
				for (LinkedHashMap<Talent, Integer> tier : h.talents) for (Talent t : new Talent[]{Talent.SC_FLAMELORD_1, Talent.SC_FLAMELORD_2, Talent.SC_FLAMELORD_3})
					if (tier.containsKey(t)) tier.put(t, 1);
			});
			c.also(h -> {
				if (second) {
					String bad = 100 - Fists.of(h).energy() >= 62 && 100 - Fists.of(h).energy() <= 63 ? "" : " energiaDoEspecial=" + (100 - Fists.of(h).energy());
					if (form == 0) return bad + spread(lo * .5f, hi * .5f) + (dummies.get(0).buff(Dread.class) == null ? " semPavor" : "");
					if (form == 1) return bad + spread(lo * .75f, hi * .75f) + lasts(dummies.get(0), Paralysis.class, 3);
					return bad + spread(lo, hi) + (h.pos == cell(6, 0) ? "" : " naoPousou");
				}
				MetaForm now = h.buff(MetaForm.class);
				if (now == null || now.form != form) return " naoVirou";
				String bad = "";
				if (form == 1 && h.shielding() < 28) bad += " escudo=" + h.shielding();
				if (!bad.isEmpty()) return bad;
				again = true;
				return "";
			});
		}
	}

	// ---------- os especiais do cajado ----------

	/** dano da varinha no nível 9 (mínimo e máximo com 3 cargas, depois com 4); 0 = não machuca na hora */
	private static final Object[][] STAVES = {
			{WandOfMagicMissile.class, 11, 26, 16.5f, 39},
			{WandOfFireblast.class, 30, 72, 40, 104},
			{WandOfFrost.class, 11, 53, 16.5f, 79.5f},
			{WandOfLightning.class, 14, 55, 21, 82.5f},
			{WandOfBlastWave.class, 10, 30, 15, 45},
			{WandOfDisintegration.class, 11, 44, 16.5f, 66},
			{WandOfPrismaticLight.class, 10, 32, 15, 48},
			{WandOfTransfusion.class, 11, 26, 16.5f, 39},
			{WandOfLivingEarth.class, 4, 24, 6, 36},
			{WandOfCorrosion.class, 0, 0, 0, 0},
			{WandOfCorruption.class, 0, 0, 0, 0},
			{WandOfRegrowth.class, 0, 0, 0, 0},
			{WandOfWarding.class, 0, 0, 0, 0},
			{WindWand.class, 11, 24, 16.5f, 36},
			{Staves.Vampire.class, 12, 36, 18, 54},
			{Staves.Void.class, 13, 48, 19.5f, 72},
			{Staves.Meteor.class, 12, 36, 18, 54},
			{Staves.Storm.class, 12, 26, 18, 39},
	};

	private static final int SHOTS = 8;

	private static void staff(Hero hero, int index) throws Exception {
		Object[] row = STAVES[index / 2];
		Class<?> type = (Class<?>) row[0];
		int cost = 3 + index % 2;
		float lo = ((Number) row[1 + 2 * (cost - 3)]).floatValue(), hi = ((Number) row[2 + 2 * (cost - 3)]).floatValue();
		//o Mago bate mais forte com varinhas a cada nível (ClassEdge)
		float edge = DamageWand.class.isAssignableFrom(type) ? 1f + 0.03f * LEVEL : 1f;
		lo *= edge;
		hi *= edge;
		ArrayList<Integer> main = new ArrayList<>(), side = new ArrayList<>();
		String bad = "";
		int maxHeal = 0;
		for (int i = 0; i < SHOTS && bad.isEmpty(); i++) {
			Wand wand = (Wand) type.newInstance();
			wand.level(9);
			prepare(hero, HeroClass.MAGE, HeroSubClass.NONE);
			//vida cheia de menos, para ver a cura: metade das vezes com muita vida, metade com pouca, onde vale o limite
			hero.HT = i % 2 == 0 ? 5000 : 20;
			hero.HP = 1;
			Dummy one = put(6, 0, false), two = put(7, 0, false), far = put(11, 2, true);
			//o raio só deixa o chão elétrico na água
			if (type == WandOfLightning.class) {
				Level.set(cell(6, 0), Terrain.WATER);
				GameScene.updateMap(cell(6, 0));
			}
			StaffSpecial.resolve(wand, one.pos, cost, 9);
			main.addAll(one.hits);
			side.addAll(two.hits);
			if (!far.hits.isEmpty()) bad += " bateuForaDaArea";
			int per = hi > 0 ? 1 : 0;
			if (one.hits.size() != per || two.hits.size() != per) bad += " golpes=" + one.hits + two.hits;
			int healed = hero.HP - 1;
			maxHeal = Math.max(maxHeal, healed);
			int sum = 0;
			for (int h : one.hits) sum += h;
			for (int h : two.hits) sum += h;
			int heal = type == WandOfTransfusion.class || type == Staves.Vampire.class ? Math.min(hero.HT - 1, Math.min(sum / 4, hero.HT / 5)) : 0;
			if (healed != heal) bad += " cura=" + healed + " esperada=" + heal;
			bad += effect(hero, type, cost, one, two);
		}
		if (bad.isEmpty() && hi > 0) bad = mean(main, lo, hi) + mean(side, lo * 0.6f, hi * 0.6f);
		report("especial " + type.getSimpleName() + " " + cost + " cargas", bad, main, maxHeal > 0 ? ", cura até " + maxHeal : "");
	}

	private static String effect(Hero hero, Class<?> type, int cost, Dummy one, Dummy two) {
		boolean four = cost == 4;
		if (type == WandOfFireblast.class) return lasts(two, four ? Paralysis.class : Cripple.class, 4)
				+ (two.buff(Burning.class) == null ? " semFogo" : "") + ground(Fire.class) + push(two, 1);
		if (type == WandOfFrost.class) return lasts(one, Frost.class, four ? 5 : 3) + lasts(two, Frost.class, four ? 5 : 3) + ground(Freezing.class);
		if (type == WandOfLightning.class) return ground(Electricity.class);
		if (type == WandOfBlastWave.class) return push(two, cost);
		if (type == WandOfPrismaticLight.class) return lasts(two, Blindness.class, 5) + lasts(hero, Light.class, 55);
		if (type == WandOfLivingEarth.class) return allies(WandOfLivingEarth.EarthGuardian.class, 1, 22 * cost);
		if (type == WandOfCorrosion.class) return (two.buff(Corrosion.class) == null ? " semCorrosao" : "") + ground(CorrosiveGas.class);
		if (type == WandOfCorruption.class) return lasts(two, Weakness.class, 3 + 2 * cost) + lasts(two, Vulnerable.class, 3 + 2 * cost);
		if (type == WandOfRegrowth.class) return lasts(one, Roots.class, 3 * cost) + lasts(two, Roots.class, 3 * cost)
				+ (Dungeon.level.map[cell(6, 1)] == Terrain.EMPTY ? " semGrama" : "");
		if (type == WandOfWarding.class) return allies(WandOfWarding.Ward.class, 3, -1);
		if (type == WindWand.class) return ground(Elements.Steam1.class);
		return "";
	}

	private static String ground(Class<? extends Blob> type) {
		return Blob.volumeAt(cell(6, 0), type) > 0 ? "" : " sem" + type.getSimpleName() + "NoChao";
	}

	private static String push(Dummy d, int cells) {
		int went = Dungeon.level.distance(d.start, d.pos);
		return went == cells ? "" : " empurrou=" + went;
	}

	// ---------- conferências ----------

	private static String lasts(Char ch, Class<? extends Buff> type, float turns) {
		Buff b = ch.buff(type);
		if (b == null) return " sem" + type.getSimpleName();
		float left = b.cooldown() + Actor.now() - castAt;
		return turns < 0 || Math.abs(left - turns) < 0.05f ? "" : " " + type.getSimpleName() + "=" + left + " turnos, certo " + turns;
	}

	private static String moved(int target, int cells) {
		return push(dummies.get(target), cells);
	}

	/** a regeneração do herói pode somar 1 ou 2 no turno, e o arredondamento tirar 1 */
	private static String healed(Hero hero, int amount) {
		int got = hero.HP - HT / 2;
		return got >= amount - 1 && got <= amount + 2 ? "" : " cura=" + got + " certa " + amount;
	}

	private static int total() {
		int sum = 0;
		for (Dummy d : dummies) for (int h : d.hits) sum += h;
		return sum;
	}

	private static Mob first(Class<? extends Mob> type) {
		for (Mob m : Dungeon.level.mobs) if (m.getClass() == type) return m;
		return null;
	}

	private static String allies(Class<? extends Mob> type, int amount, int health) {
		int n = 0;
		String bad = "";
		for (Mob m : Dungeon.level.mobs) {
			if (m.getClass() != type) continue;
			n++;
			if (health >= 0 && (type == WandOfLivingEarth.EarthGuardian.class ? m.HP : m.HT) != health) bad = " vida=" + m.HP + "/" + m.HT + " certa " + health;
		}
		return (n == amount ? "" : " " + type.getSimpleName() + "=" + n + " certo " + amount) + bad;
	}

	/** todos os golpes dentro do mínimo e do máximo; o arredondamento pode comer ou somar 1 em cada conta */
	private static String range(ArrayList<Integer> hits, int amount, float lo, float hi) {
		if (hits.size() != amount) return " golpes=" + hits + " certo " + amount;
		int slack = lo == hi ? 0 : 1 + Math.round(hi * 0.02f);
		for (int h : hits) if (h < lo - slack || h > hi + slack) return " dano=" + h + " fora de " + lo + " a " + hi;
		return "";
	}

	/** além dos limites, a média: com o sorteio do jogo ela sai desta faixa menos de uma vez em um milhão */
	private static String mean(ArrayList<Integer> hits, float lo, float hi) {
		String bad = range(hits, hits.size(), lo, hi);
		if (!bad.isEmpty() || hits.isEmpty()) return hits.isEmpty() ? " semDano" : bad;
		float sum = 0;
		for (int h : hits) sum += h;
		float mean = sum / hits.size(), mid = (lo + hi) / 2;
		float slack = lo == hi ? 0 : 1f + 0.02f * hi + 5f * 0.205f * (hi - lo) / (float) Math.sqrt(hits.size());
		return Math.abs(mean - mid) <= slack ? "" : " dano médio=" + mean + " certo " + mid;
	}

	private static String spread(float lo, float hi) {
		String bad = "";
		for (Dummy d : dummies) if (!d.safe) bad += range(d.hits, 1, lo, hi);
		return bad;
	}

	// ---------- o campo ----------

	static int x0 = -1, y0;
	private static float castAt;
	private static final ArrayList<Dummy> dummies = new ArrayList<>();
	private static int swapTo;
	private static boolean second, again, burned;

	static int cell(int dx, int dy) {
		return x0 + HX + dx + (y0 + HY + dy) * Dungeon.level.width();
	}

	static boolean inField(int c) {
		int w = Dungeon.level.width(), x = c % w, y = c / w;
		return x >= x0 && x < x0 + W && y >= y0 && y < y0 + H;
	}

	private static Dummy put(int x, int y, boolean safe) {
		Dummy d = new Dummy();
		d.pos = d.start = cell(x, y);
		d.safe = safe;
		GameScene.add(d);
		d.HP = d.HT = 1000000;
		dummies.add(d);
		return d;
	}

	/** o pedaço mais aberto do andar, longe das escadas */
	static boolean findField() {
		Level l = Dungeon.level;
		int w = l.width(), best = -1;
		for (int y = 1; y + H < l.height(); y++) for (int x = 1; x + W < w; x++) {
			int free = 0;
			for (int dy = 0; dy < H; dy++) for (int dx = 0; dx < W; dx++) if (l.passable[x + dx + (y + dy) * w]) free++;
			for (LevelTransition t : l.transitions) {
				int tx = t.cell() % w, ty = t.cell() / w;
				if (tx >= x - 1 && tx <= x + W && ty >= y - 1 && ty <= y + H) free = -1;
			}
			if (free > best) {
				best = free;
				x0 = x;
				y0 = y;
			}
		}
		return best >= 0;
	}

	/** o herói de sempre no campo limpo */
	static void prepare(Hero hero, HeroClass cls, HeroSubClass sub) {
		Level l = Dungeon.level;
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		dummies.clear();
		for (Blob b : l.blobs.values()) b.fullyClear();
		//empurrão de um inimigo que já saiu nunca termina e seguraria o turno
		for (Actor a : Actor.all()) if (a instanceof Pushing) Actor.remove(a);
		for (int dy = 0; dy < H; dy++) for (int dx = 0; dx < W; dx++) {
			int c = x0 + dx + (y0 + dy) * l.width();
			if (com.qsr.customspd.james.IceSheet.at(c) != null) com.qsr.customspd.james.IceSheet.melt(c);
			l.traps.remove(c);
			l.plants.remove(c);
			Heap heap = l.heaps.get(c);
			if (heap != null) heap.destroy();
			if (l.map[c] != Terrain.EMPTY) {
				Level.set(c, Terrain.EMPTY);
				GameScene.updateMap(c);
			}
		}
		for (Buff b : hero.buffs()) {
			if (b instanceof FlavourBuff || b instanceof Barrier || b instanceof MetaForm || b instanceof ElementalForm || b instanceof Burning
					|| b instanceof Ring.RingBuff || b instanceof Besteiro.Vigil || b instanceof Besteiro.Turret || b instanceof Besteiro.Watch) b.detach();
		}
		hero.heroClass = cls;
		hero.subClass = sub;
		hero.armorAbility = null;
		hero.talents.clear();
		Talent.initClassTalents(hero);
		Talent.initSubclassTalents(hero);
		hero.belongings.weapon = null;
		hero.belongings.armor = null;
		hero.belongings.artifact = null;
		hero.belongings.misc = null;
		hero.belongings.ring = null;
		hero.lvl = LEVEL;
		hero.STR = 10;
		hero.HT = HT;
		hero.HP = HT / 2;
		if (hero.buff(PowerCore.class) == null) Buff.affect(hero, PowerCore.class);
		Fists.of(hero).gain(100);
		hero.pos = cell(0, 0);
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
		Dungeon.observe();
		castAt = Actor.now();
	}

	static void form(Hero hero, int element) {
		ElementalForm f = Buff.affect(hero, ElementalForm.class);
		f.element = element;
		f.left = ElementalForm.BASE;
		f.setImmunities();
	}

	// ---------- a sequência ----------

	/** quantas vezes cada poder que bate é usado, para a média valer */
	private static final int TIMES = 3;

	private static int at = -1, times = 0, frames = 0, bolts, done = 0;
	private static boolean casting;
	private static final String EARLY = " heróiLivreAntesDeCobrar";
	private static String problem = "";
	private static final ArrayList<Integer> hits = new ArrayList<>();

	private static void report(String what, String bad, ArrayList<Integer> dmg, String more) {
		done++;
		String text = "";
		if (!dmg.isEmpty()) {
			int lo = Integer.MAX_VALUE, hi = 0;
			for (int h : dmg) {
				lo = Math.min(lo, h);
				hi = Math.max(hi, h);
			}
			text = ", dano " + lo + " a " + hi;
		}
		AutoTest.log((bad.isEmpty() ? "OK" : "FALHA") + " medida " + what + text + more + (bad.isEmpty() ? "" : ":" + bad));
	}

	/** recomeça a medição (o modo que repete os poderes várias vezes) */
	static void reset() {
		at = -1;
		done = 0;
	}

	/** devolve true enquanto ainda está medindo; chamado a cada quadro */
	static boolean frame() {
		Hero hero = Dungeon.hero;
		if (at < 0) {
			if (CASES.isEmpty()) build();
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
			if (!findField()) {
				AutoTest.log("FALHA medida dos poderes: NAO RODOU, sem campo no andar " + Dungeon.levelName);
				return false;
			}
			Game.fixedStep = 0.1f; //as animações passam depressa
			begin(0);
		}
		int total = CASES.size() + 2 * STAVES.length;
		if (at >= total) {
			Game.fixedStep = 0;
			AutoTest.log((done == TOTAL ? "OK" : "FALHA") + " medidas feitas=" + done + " de " + TOTAL);
			return false;
		}
		frames++;
		boolean free = hero.ready && Actor.isActing(hero) && !hero.sprite.isMoving;
		//livre antes de cobrar, o jogador usaria o poder de novo ou trocaria de andar sem pagar
		if (casting && hero.ready && Fists.of(hero).energy() == 100 && !problem.contains(EARLY)) problem += EARLY;
		if (!free) {
			if (frames > 600) {
				problem += " a vez do herói não voltou (" + stuck(hero) + ")";
				finishCase(hero);
			}
			return true;
		}
		try {
			if (at >= CASES.size()) {
				staff(hero, at - CASES.size());
				begin(at + 1);
			} else if (!casting) {
				cast(hero, CASES.get(at));
			} else if (frames > 2) {
				measure(hero, CASES.get(at));
			}
		} catch (Throwable e) {
			StringBuilder where = new StringBuilder(" " + e);
			for (int i = 0; i < Math.min(3, e.getStackTrace().length); i++) where.append(" | ").append(e.getStackTrace()[i]);
			problem += where;
			finishCase(hero);
		}
		return true;
	}

	/** o que segura o turno, para achar a causa sem repetir o teste */
	private static String stuck(Hero hero) {
		StringBuilder s = new StringBuilder("pronto=" + hero.ready + " andando=" + hero.sprite.isMoving + " energia=" + Fists.of(hero).energy() + " agindo=");
		for (Actor a : Actor.all()) if (Actor.isActing(a)) s.append(a.getClass().getSimpleName());
		return s.toString();
	}

	private static void begin(int next) {
		at = next;
		times = 0;
		problem = "";
		hits.clear();
		casting = second = again = false;
		frames = 0;
	}

	private static void finishCase(Hero hero) {
		if (at < CASES.size()) {
			Case c = CASES.get(at);
			report("poder " + c.power + " " + Fists.title(c.power), problem, hits, ", energia " + c.cost);
		} else report("especial " + ((Class<?>) STAVES[(at - CASES.size()) / 2][0]).getSimpleName(), problem, hits, "");
		begin(at + 1);
	}

	private static final java.util.regex.Pattern SPAN = java.util.regex.Pattern.compile("(\\d+) (?:a|to) (\\d+)"), ONE = java.util.regex.Pattern.compile(": (\\d+)");

	/** o texto do poder promete o dano medido; no Besteiro ele cobre todas as distâncias, então só pode ser mais largo */
	private static String promise(Case c) {
		String text = Fists.describe(c.power);
		java.util.regex.Matcher m = SPAN.matcher(text);
		float lo, hi;
		if (m.find()) {
			lo = Integer.parseInt(m.group(1));
			hi = Integer.parseInt(m.group(2));
		} else {
			m = ONE.matcher(text);
			if (!m.find()) return " textoSemDano";
			lo = hi = Integer.parseInt(m.group(1));
		}
		float slack = 1 + c.hi * 0.02f;
		boolean far = c.cls == HeroClass.ARCHER;
		boolean ok = far ? lo <= c.lo + slack && lo > c.lo * 0.8f && hi >= c.hi - slack && hi < c.hi * 1.3f
				: Math.abs(lo - c.lo) <= slack && Math.abs(hi - c.hi) <= slack;
		return ok ? "" : " texto=" + lo + " a " + hi + " certo " + c.lo + " a " + c.hi;
	}

	private static void cast(Hero hero, Case c) throws Exception {
		prepare(hero, c.cls, c.sub);
		if (c.cls == HeroClass.ARCHER) {
			for (SpiritBow old : hero.belongings.getAllItems(SpiritBow.class)) old.detachAll(hero.belongings.backpack);
			hero.belongings.backpack.items.add(new SpiritBow());
			if (Arrows.count(hero) < 5) Arrows.give(hero, 5);
			bolts = Arrows.count(hero);
		}
		for (int[] xy : c.at) put(xy[0], xy[1], false);
		if (c.safeAt != null) put(c.safeAt[0], c.safeAt[1], true);
		if (c.before != null) c.before.run(hero);
		if (c.hits > 0 && times == 0) problem += promise(c);
		Dungeon.observe();
		int aim = c.power == Fists.SWAP ? swapTo : cell(c.aim, 0);
		castAt = Actor.now();
		casting = true;
		frames = 0;
		if (c.power == 12) {
			//a Chuva de Meteoros pergunta o lugar na tela: vai pelo botão de ação, como no jogo
			PowerCore core = PowerCore.of(hero);
			core.setQuick(12);
			core.doAction();
			core.setQuick(12);
		} else Fists.of(hero).cast(hero, c.power, aim);
		burned = Blob.volumeAt(cell(3, 0), Fire.class) > 0;
	}

	private static void measure(Hero hero, Case c) throws Exception {
		String bad = "";
		if (!second) {
			int spent = 100 - Fists.of(hero).energy();
			if (spent != c.cost) bad += " energia=" + spent + " certa " + c.cost;
			if (c.cls == HeroClass.ARCHER && Arrows.count(hero) != bolts - 1) bad += " virotes=" + (bolts - Arrows.count(hero));
			for (Dummy d : dummies) {
				if (d.safe) {
					if (!d.hits.isEmpty()) bad += " bateuForaDoAlcance";
					continue;
				}
				if (c.hits > 0) {
					bad += range(d.hits, c.hits, c.lo, c.hi);
					hits.addAll(d.hits);
				}
				if (c.buff != null) bad += lasts(d, c.buff, c.turns);
			}
		}
		if (c.also != null) bad += c.also.run(hero);
		problem += bad;
		if (again && !second && bad.isEmpty()) {
			//o segundo toque da Metamorfa: o especial do animal
			second = true;
			frames = 0;
			put(2, 0, false);
			//a pancada do urso só alcança 2 casas; o uivo e o mergulho vão mais longe
			boolean bear = c.power == MetaForm.POWERS[1];
			put(bear ? 1 : 4, bear ? 1 : 0, false);
			Fists.of(hero).gain(100);
			castAt = Actor.now();
			Dungeon.observe();
			Fists.of(hero).cast(hero, c.power, cell(6, 0));
			if (c.power == MetaForm.POWERS[MetaForm.PASSARO]) GameScene.handleCell(cell(6, 0));
			return;
		}
		if (bad.isEmpty() && c.hits > 0 && c.lo != c.hi && ++times < TIMES) {
			casting = false;
			frames = 0;
			return;
		}
		if (problem.isEmpty() && c.hits > 0) problem = mean(hits, c.lo, c.hi);
		finishCase(hero);
	}
}
