package com.qsr.customspd.james.testes;

import com.badlogic.gdx.Gdx;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Berserk;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Combo;
import com.qsr.customspd.actors.buffs.SnipersMark;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.BrokenSeal;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.armor.LeatherArmor;
import com.qsr.customspd.items.artifacts.HolyTome;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfMagicMissile;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.Greatsword;
import com.qsr.customspd.items.weapon.melee.Longsword;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.weapon.melee.Shortsword;
import com.qsr.customspd.items.weapon.melee.Sword;
import com.qsr.customspd.james.Arrows;
import com.qsr.customspd.james.Besteiro;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.ElementalForm;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.KnightServant;
import com.qsr.customspd.james.MetaForm;
import com.qsr.customspd.james.PactCopy;
import com.qsr.customspd.james.PactGear;
import com.qsr.customspd.james.BeeSwarm;
import com.qsr.customspd.james.ClassSpecial;
import com.qsr.customspd.james.PowerCore;
import com.qsr.customspd.james.Servant;
import com.qsr.customspd.james.Slingshot;
import com.qsr.customspd.james.SoulLink;
import com.qsr.customspd.james.SpectralDouble;
import com.qsr.customspd.james.SpiritFocus;
import com.qsr.customspd.james.Weapons;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Compara a força dos 11 personagens (JAMES_VITRINE=equilibrio): cada um luta TURNS turnos de verdade contra 1 e contra
 * 3 inimigos que não morrem nem batem, com o nível, a força e as melhorias que o jogador de testes costuma ter naquele
 * andar. Soma todo o dano que os inimigos levam: golpe, poderes, fogo e aliados. Sem talentos e sem anéis.
 * Saída: linhas DUELO no relatorio.txt e duelo.csv. JAMES_DUELO=0/4 roda só um quarto das lutas (para rodar em paralelo).
 */
public class Duelo {

	public static final boolean ON = "equilibrio".equals(System.getenv("JAMES_VITRINE"));

	private static final int TURNS = 15;
	/** JAMES_DEFESA=1: os inimigos também batem, e a tabela ganha a vida que o herói perde por turno */
	private static final boolean DEFENSE = "1".equals(System.getenv("JAMES_DEFESA"));
	private static long lost = 0;
	/** JAMES_ESPECIAL=0: ninguém usa o especial de ClassSpecial, para comparar */
	private static final boolean SPECIAL = !"0".equals(System.getenv("JAMES_ESPECIAL"));
	/** cada luta é repetida para a sorte pesar menos (JAMES_VEZES) */
	private static final int REPS = System.getenv("JAMES_VEZES") == null ? 2 : Integer.parseInt(System.getenv("JAMES_VEZES"));
	/** nível, força, melhorias da arma, profundidade e andar (mediana do jogador de testes nos andares 20, 70 e 130) */
	private static final int[][] ALL_STAGES = {{13, 13, 3, 4, 20}, {30, 17, 9, 14, 70}, {50, 21, 12, 24, 130}};
	/** JAMES_NIVEL=30 mede só esse nível */
	private static final int[][] STAGES = stages();

	private static int[][] stages() {
		String only = System.getenv("JAMES_NIVEL");
		for (int[] s : ALL_STAGES) if (only != null && only.equals(Integer.toString(s[0]))) return new int[][]{s};
		return ALL_STAGES;
	}

	/** um jeito de jogar: os poderes na ordem em que ele tenta usar */
	private static class Style {
		final String name;
		final HeroClass cls;
		final HeroSubClass sub;
		final int[] powers;
		/** esqueletos já de pé no começo da luta; -1 = todos os que cabem */
		int servants = 0;

		Style(String name, HeroClass cls, HeroSubClass sub, int... powers) {
			this.name = name;
			this.cls = cls;
			this.sub = sub;
			this.powers = powers;
		}
		/** aliados já de pé no começo: companheiro do Sino, Cavaleiro de Osso e cópia */
		boolean pet, knight, copy;
		/** cópias equipadas: 1 = arma e armadura, 2 = varinha e armadura; melhorias dos itens, -1 = as mesmas da arma do herói */
		int gear = 0, gearUp;
		/** forma da Druida (-1 = a de sempre) e se ela recua, deixando o rastro */
		int form = -1;
		boolean retreat;
		Style gear(int kind, int up) { gear = kind; gearUp = up; return this; }
		Style servants(int n) { servants = n; return this; }
		Style allies(boolean knight, boolean copy) {
			pet = true;
			this.knight = knight;
			this.copy = copy;
			return this;
		}
	}

	private static final ArrayList<Style> STYLES = new ArrayList<>();

	private static void add(String name, HeroClass cls, HeroSubClass sub, int... powers) {
		STYLES.add(new Style(name, cls, sub, powers));
	}

	/** JAMES_CLASSE mede só uma classe */
	private static void build() {
		all();
		//com talentos só interessa quem já escolheu a subclasse
		if (!Builds.NAME.isEmpty()) {
			add("golpe", HeroClass.ROGUE, HeroSubClass.ASSASSIN);
			add("golpe", HeroClass.ROGUE, HeroSubClass.FREERUNNER);
			add("habilidade", HeroClass.DUELIST, HeroSubClass.CHAMPION);
			add("habilidade", HeroClass.DUELIST, HeroSubClass.MONK);
			add("arma sagrada", HeroClass.CLERIC, HeroSubClass.PRIEST);
			add("dragao", HeroClass.ARCHER, HeroSubClass.HUNTER, 37, 31);
			add("dragao", HeroClass.ARCHER, HeroSubClass.MARKSMAN, 37, 31);
			add("estilingue", HeroClass.DRUID, ElementalForm.SUBCLASS);
			add("acido", HeroClass.ALCHEMIST, HeroSubClass.ELIXIRIST);
			add("acido", HeroClass.ALCHEMIST, HeroSubClass.MIXER);
			add("frascos", HeroClass.ALCHEMIST, HeroSubClass.ELIXIRIST);
			add("frascos", HeroClass.ALCHEMIST, HeroSubClass.MIXER);
			for (Style s : STYLES.toArray(new Style[0])) if (s.sub == HeroSubClass.NONE) STYLES.remove(s);
		}
		String only = System.getenv("JAMES_CLASSE");
		if (only != null && !only.isEmpty()) for (Style s : STYLES.toArray(new Style[0])) if (!s.cls.name().equals(only)) STYLES.remove(s);
		//JAMES_JEITO mede só os jeitos com este pedaço no nome
		String way = System.getenv("JAMES_JEITO");
		if (way != null && !way.isEmpty()) for (Style s : STYLES.toArray(new Style[0])) if (!s.name.contains(way)) STYLES.remove(s);
	}

	private static final boolean FORMS = "1".equals(System.getenv("JAMES_FORMAS"));

	private static void all() {
		if (FORMS) {
			String[] names = {"fogo", "gelo", "ar", "grama"};
			for (int r = 0; r < 2; r++) for (int f = 0; f < 4; f++) {
				Style s = new Style(names[f] + (r == 0 ? " parada" : " recuando"), HeroClass.DRUID, ElementalForm.SUBCLASS, Fists.LAVA + f);
				s.form = f;
				s.retreat = r == 1;
				STYLES.add(s);
			}
			return;
		}
		HeroSubClass none = HeroSubClass.NONE;
		add("golpe", HeroClass.WARRIOR, none);
		add("gladiador", HeroClass.WARRIOR, HeroSubClass.GLADIATOR);
		add("golpe", HeroClass.ROGUE, none);
		add("habilidade", HeroClass.DUELIST, none);
		add("varinha", HeroClass.MAGE, none);
		add("mago de batalha", HeroClass.MAGE, HeroSubClass.BATTLEMAGE);
		add("arco", HeroClass.HUNTRESS, none);
		add("atiradora", HeroClass.HUNTRESS, HeroSubClass.SNIPER);
		add("arma sagrada", HeroClass.CLERIC, none);
		add("paladino", HeroClass.CLERIC, HeroSubClass.PALADIN);
		add("golpe", HeroClass.FIGHTER, none);
		add("punho", HeroClass.FIGHTER, none, 0);
		add("aura e punho", HeroClass.FIGHTER, none, 8, 0);
		add("rajada", HeroClass.FIGHTER, none, 1);
		add("golpe", HeroClass.ARCHER, none);
		add("perfurante", HeroClass.ARCHER, none, 31);
		add("dragao", HeroClass.ARCHER, none, 37, 31);
		add("torre", HeroClass.ARCHER, HeroSubClass.HUNTER, 48, 31);
		add("golpe", HeroClass.SPECTRAL, none);
		add("passo", HeroClass.SPECTRAL, none, 5);
		add("lamina", HeroClass.SPECTRAL, none, 7);
		add("golpe", HeroClass.SUMMONER, none);
		add("copia e onda", HeroClass.SUMMONER, none, 9, 4);
		add("exercito e onda", HeroClass.SUMMONER, HeroSubClass.DOPPELGANGER, 10, 4);
		STYLES.add(new Style("copia e companheiro", HeroClass.SUMMONER, none, 9, 4).allies(false, true));
		STYLES.add(new Style("copias do exercito e companheiro", HeroClass.SUMMONER, HeroSubClass.DOPPELGANGER, 10, 4).allies(false, false));
		STYLES.add(new Style("exercito com arma achada", HeroClass.SUMMONER, HeroSubClass.DOPPELGANGER, 10, 4).allies(false, false).gear(1, 2));
		STYLES.add(new Style("exercito com arma no maximo", HeroClass.SUMMONER, HeroSubClass.DOPPELGANGER, 10, 4).allies(false, false).gear(1, -1));
		STYLES.add(new Style("exercito com varinha achada", HeroClass.SUMMONER, HeroSubClass.DOPPELGANGER, 10, 4).allies(false, false).gear(2, 2));
		STYLES.add(new Style("exercito com varinha no maximo", HeroClass.SUMMONER, HeroSubClass.DOPPELGANGER, 10, 4).allies(false, false).gear(2, -1));
		STYLES.add(new Style("cavaleiro copia e companheiro", HeroClass.SUMMONER, HeroSubClass.NECROMANCER, 34, 28).allies(true, true));
		STYLES.add(new Style("cavaleiro esqueleto e companheiro", HeroClass.SUMMONER, HeroSubClass.NECROMANCER, 34, 28).servants(1).allies(true, false));
		add("cavaleiro", HeroClass.SUMMONER, HeroSubClass.NECROMANCER, Fists.KNIGHT, 34, 28);
		STYLES.add(new Style("sem esqueleto", HeroClass.SUMMONER, HeroSubClass.NECROMANCER, 34, 28));
		STYLES.add(new Style("3 esqueletos", HeroClass.SUMMONER, HeroSubClass.NECROMANCER, 34, 28).servants(3));
		STYLES.add(new Style("todos os esqueletos", HeroClass.SUMMONER, HeroSubClass.NECROMANCER, 34, 28).servants(-1));
		add("estilingue", HeroClass.DRUID, none);
		add("acido", HeroClass.ALCHEMIST, none);
		add("frascos", HeroClass.ALCHEMIST, none);
		add("furia", HeroClass.WARRIOR, HeroSubClass.BERSERKER);
		add("bruxo", HeroClass.MAGE, HeroSubClass.WARLOCK);
		add("guardia", HeroClass.HUNTRESS, HeroSubClass.WARDEN);
		add("rajada", HeroClass.FIGHTER, HeroSubClass.PUGILIST, 1);
		add("aura e punho", HeroClass.FIGHTER, HeroSubClass.PUGILIST, 8, 0);
		add("rajada", HeroClass.FIGHTER, HeroSubClass.MARTIAL, 1);
		add("aura e punho", HeroClass.FIGHTER, HeroSubClass.MARTIAL, 8, 0);
		add("vigilia", HeroClass.ARCHER, HeroSubClass.MARKSMAN, 47, 31);
		add("passo", HeroClass.SPECTRAL, HeroSubClass.REAPER, 5);
		add("lamina", HeroClass.SPECTRAL, HeroSubClass.REAPER, 7);
		add("passo", HeroClass.SPECTRAL, HeroSubClass.VEILWALKER, 5);
		add("urso", HeroClass.DRUID, HeroSubClass.FLAMELORD, 50);
		add("especial de fogo", HeroClass.DRUID, ElementalForm.SUBCLASS, Fists.LAVA);
		add("muro", HeroClass.DRUID, ElementalForm.SUBCLASS, 38);
	}

	/** anda até o herói, não bate, não morre e soma o que levou */
	public static class Target extends Rat {
		long taken = 0;
		int dr, def, hit, lo, hi;
		/** até este instante fica parado longe: quem atira tem o começo da luta à distância */
		float waitUntil = 0;

		{
			state = HUNTING;
			enemySeen = true;
		}

		@Override
		protected boolean act() {
			enemySeen = true;
			fieldOfView = null;
			Hero hero = Dungeon.hero;
			if (paralysed <= 0 && Actor.now() >= waitUntil && !Dungeon.level.adjacent(pos, hero.pos)) {
				int from = pos;
				if (getCloser(hero.pos)) {
					spend(1f / speed());
					return moveSprite(from, pos);
				}
			}
			if (DEFENSE && paralysed <= 0 && Actor.now() >= waitUntil) strike(hero);
			spend(TICK);
			return true;
		}

		/** bate no mais perto (herói ou aliado dele), como um inimigo comum; só conta o que o herói perde */
		private void strike(Hero hero) {
			Char prey = hero.invisible <= 0 && Dungeon.level.adjacent(pos, hero.pos) ? hero : null;
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m.alignment != Alignment.ALLY || !m.isAlive() || !Dungeon.level.adjacent(pos, m.pos)) continue;
				if (prey == null || Random.Int(2) == 0) prey = m;
			}
			if (prey == null) return;
			if (prey == hero) hero.HP = full(hero);
			int before = prey.HP + prey.shielding();
			attack(prey);
			if (prey == hero) {
				lost += Math.max(0, before - hero.HP - hero.shielding());
				hero.HP = full(hero);
			}
		}

		@Override public int attackSkill(Char t) { return hit; }
		@Override public int damageRoll() { return Random.NormalIntRange(lo, hi); }

		@Override public int defenseSkill(Char enemy) { return paralysed > 0 ? 0 : def; }
		@Override public int drRoll() { return Random.NormalIntRange(0, dr); }
		@Override public boolean isAlive() { return true; }

		@Override
		public void damage(int dmg, Object src) {
			HP = HT = 1000000;
			super.damage(dmg, src);
			taken += HT - HP;
			HP = HT;
		}
	}

	private static final ArrayList<Target> targets = new ArrayList<>();
	private static final StringBuilder csv = new StringBuilder("classe,subclasse,jeito,nivel,inimigos,dano_por_turno,vida_perdida_por_turno\n");
	private static int at = -1, frames = 0, actions = 0, part = 0, parts = 1, realDepth;
	private static boolean fighting = false;
	private static float start;

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		if (at < 0) {
			build();
			realDepth = Dungeon.depth;
			for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
			String only = System.getenv("JAMES_DUELO");
			if (only != null && only.contains("/")) {
				part = Integer.parseInt(only.split("/")[0]);
				parts = Integer.parseInt(only.split("/")[1]);
			}
			for (Gizmo g : Game.scene().snapshot()) if (g instanceof Window) ((Window) g).hide();
			if (!PowerCheck.findField()) {
				AutoTest.log("FALHA duelo: sem campo livre");
				AutoTest.finish();
				return;
			}
			Game.fixedStep = 0.1f;
			at = part;
		}
		if (at >= STYLES.size() * STAGES.length * 2 * REPS) {
			Game.fixedStep = 0;
			Dungeon.depth = realDepth;
			Gdx.files.absolute(dir + "/duelo.csv").writeString(csv.toString(), false, "UTF-8");
			AutoTest.log("OK duelo terminado");
			AutoTest.finish();
			return;
		}
		Style s = STYLES.get(at / (STAGES.length * 2) % STYLES.size());
		int[] stage = STAGES[at / 2 % STAGES.length];
		int enemies = at % 2 == 0 ? 1 : 3;
		frames++;
		try {
			boolean free = hero.ready && Actor.isActing(hero) && !hero.sprite.isMoving;
			if (!free) {
				if (frames > 900) {
					StringBuilder who = new StringBuilder();
					for (Actor a : Actor.all()) if (Actor.isActing(a)) who.append(a.getClass().getSimpleName());
					end(s, stage, enemies, "FALHA duelo parado em " + who + " ");
					hero.next();
				}
				return;
			}
			if (!fighting) {
				setUp(hero, s, stage, enemies);
				fighting = true;
				start = Actor.now();
				actions = 0;
			} else if (Actor.now() - start >= TURNS) {
				end(s, stage, enemies, "");
				return;
			} else if (++actions > 400) {
				end(s, stage, enemies, "FALHA duelo sem gastar tempo ");
				return;
			}
			frames = 0;
			play(hero, s);
		} catch (Throwable e) {
			StackTraceElement[] t = e.getStackTrace();
			end(s, stage, enemies, "FALHA duelo " + e + (t.length > 0 ? " " + t[0] : "") + (t.length > 1 ? " " + t[1] : "") + " ");
		}
	}

	private static void end(Style s, int[] stage, int enemies, String bad) {
		long sum = 0;
		for (Target t : targets) sum += t.taken;
		float dpt = sum / Math.max(1f, Actor.now() - start);
		String n = String.format(java.util.Locale.ROOT, "%.1f", dpt);
		AutoTest.log((bad.isEmpty() ? "DUELO " : bad) + s.cls + " " + s.sub + " [" + s.name + "] nivel=" + stage[0] + " inimigos=" + enemies + " dano=" + n + " acoes=" + actions);
		if (bad.isEmpty()) csv.append(s.cls).append(',').append(s.sub).append(',').append(s.name).append(',').append(stage[0]).append(',').append(enemies).append(',').append(n).append(',').append(String.format(java.util.Locale.ROOT, "%.1f", lost / Math.max(1f, Actor.now() - start))).append('\n');
		fighting = false;
		frames = 0;
		at += parts;
	}

	// ---------- o herói de cada luta ----------

	private static void setUp(Hero hero, Style s, int[] stage, int enemies) throws Exception {
		PowerCheck.prepare(hero, s.cls, s.sub);
		for (Buff b : hero.buffs()) if (b instanceof Combo || b instanceof Berserk || b instanceof SpiritFocus || b instanceof SnipersMark
				|| b instanceof ClassSpecial || b instanceof SoulLink || b instanceof BeeSwarm) b.detach();
		hero.lvl = stage[0];
		hero.STR = stage[1];
		skill(hero, 9 + stage[0]);
		hero.HT = hero.HP = 20 + 5 * (stage[0] - 1);
		Dungeon.depth = stage[3];
		for (Item it : hero.belongings.getAllItems(Item.class)) {
			if (it instanceof SpiritBow || it instanceof Slingshot || it instanceof HolyTome) it.detachAll(hero.belongings.backpack);
		}
		arm(hero, s, stage);
		String build = Builds.spend(hero);
		if (!build.isEmpty()) {
			AutoTest.log("BUILD " + Builds.NAME + " " + s.cls + " " + s.sub + " nivel=" + stage[0] + ": " + build);
			hero.HT = hero.HP = Math.round((20 + 5 * (stage[0] - 1)) * (1f + 0.05f * hero.pointsInTalent(Talent.LG_LIFE)));
		}
		if (s.cls == HeroClass.ALCHEMIST) BotAlquimista.stock(hero, stage[2]);
		if (DEFENSE) dress(hero, s, stage);
		lost = 0;
		targets.clear();
		int[][] at = {{3, 0}, {3, 1}, {3, -1}};
		for (int i = 0; i < enemies; i++) {
			Target t = new Target();
			t.pos = PowerCheck.cell(at[i][0], at[i][1]);
			//esquiva de um inimigo comum dessa profundidade, com o aumento por andar (Scaling)
			t.def = Math.round((5 + stage[3]) * (1 + 0.012f * (stage[4] - 1 - stage[3])));
			t.dr = stage[3] / 2;
			//golpe de um inimigo comum dessa profundidade, com o aumento por andar (Scaling)
			int extra = stage[4] - 1 - stage[3];
			t.lo = Math.round((1 + stage[3]) * (1 + 0.02f * extra));
			t.hi = Math.round((5 + stage[3] * 5 / 4) * (1 + 0.02f * extra));
			t.hit = Math.round((8 + stage[3] * 6 / 5) * (1 + 0.012f * extra));
			if (ranged(s.cls) && s.form < 0) t.waitUntil = Actor.now() + TURNS / 2f;
			GameScene.add(t);
			t.HP = t.HT = 1000000;
			targets.add(t);
		}
		int raise = s.servants < 0 ? 99 : s.servants;
		for (int i = 0; i < raise && !Servant.full(); i++) {
			if (!Servant.raise(new Servant(), 0)) break;
		}
		if (s.pet) Servant.raise(new Servant.Companion(), stage[2]);
		if (s.knight) KnightServant.summon();
		gearUp(hero, s, stage);
		if (s.copy) PactCopy.create(hero, 1);
		if (s.sub == HeroSubClass.FLAMELORD && hero.pointsInTalent(Talent.SC_FLAMELORD_2) == 0) hero.upgradeTalent(Talent.SC_FLAMELORD_2);
		if (s.sub == ElementalForm.SUBCLASS) PowerCheck.form(hero, Math.max(0, s.form));
		if (s.form >= 0) {
			if (stage[0] >= 30) {
				Talent heart = com.qsr.customspd.james.DruidTalents.ELEMENTAL4[s.form];
				for (int i = 0; i < 4; i++) hero.upgradeTalent(heart);
				for (int i = 0; i < 2; i++) hero.upgradeTalent(Talent.SC_FROSTLORD_2);
			}
			hero.HT *= 10;
			hero.HP = full(hero);
		}
		Dungeon.observe();
	}

	/** a mesma armadura de couro melhorada para todos (a do robô); o Guerreiro com o selo dele */
	private static void dress(Hero hero, Style s, int[] stage) throws Exception {
		Armor armor = new LeatherArmor();
		armor.identify();
		for (int i = 0; i < stage[2]; i++) armor.upgrade();
		if (s.cls == HeroClass.WARRIOR) armor.affixSeal(new BrokenSeal());
		hero.belongings.armor = armor;
		armor.activate(hero);
		java.lang.reflect.Field f = Hero.class.getDeclaredField("defenseSkill");
		f.setAccessible(true);
		f.setInt(hero, 4 + stage[0]);
	}

	/** a precisão sobe 1 por nível, mas só ganhando experiência: aqui vai direto no campo */
	private static void skill(Hero hero, int value) throws Exception {
		java.lang.reflect.Field f = Hero.class.getDeclaredField("attackSkill");
		f.setAccessible(true);
		f.setInt(hero, value);
	}

	private static boolean ranged(HeroClass cls) {
		return cls == HeroClass.ARCHER || cls == HeroClass.HUNTRESS || cls == HeroClass.DRUID || cls == HeroClass.MAGE || cls == HeroClass.ALCHEMIST;
	}

	private static void arm(Hero hero, Style s, int[] stage) {
		int up = stage[2];
		MeleeWeapon w;
		switch (s.cls) {
			case FIGHTER: w = new Weapons.CombatGloves(); break;
			case ARCHER: w = new Weapons.HunterDagger(); break;
			case SPECTRAL: w = new Weapons.IceKatana(); break;
			case CLERIC: w = new Weapons.Cudgel(); break;
			case DRUID: w = new Weapons.DruidSickle(); break;
			case MAGE: case SUMMONER: w = new MagesStaff(new WandOfMagicMissile()); break;
			case HUNTRESS: w = new Shortsword(); break;
			case ALCHEMIST: w = new com.qsr.customspd.items.weapon.melee.Dagger(); break;
			default:
				w = common(stage);
		}
		boolean ranged = ranged(s.cls) && s.cls != HeroClass.MAGE;
		w.identify();
		if (!ranged || s.sub == HeroSubClass.FLAMELORD) for (int i = 0; i < up; i++) w.upgrade();
		w.cursed = false;
		hero.belongings.weapon = w;
		w.activate(hero);
		if (w instanceof MagesStaff) {
			Wand wand = ((MagesStaff) w).heldWand();
			wand.curCharges = wand.maxCharges;
		}
		if (s.cls == HeroClass.ARCHER || s.cls == HeroClass.HUNTRESS) {
			SpiritBow bow = new SpiritBow();
			bow.identify();
			for (int i = 0; i < up; i++) bow.upgrade();
			hero.belongings.backpack.items.add(bow);
			if (s.cls == HeroClass.ARCHER) while (Arrows.count(hero) < 25) Arrows.give(hero, 5);
		}
		if (s.cls == HeroClass.DRUID) {
			Slingshot sling = new Slingshot();
			sling.identify();
			for (int i = 0; i < up; i++) sling.upgrade();
			hero.belongings.backpack.items.add(sling);
		}
		if (s.cls == HeroClass.CLERIC) {
			HolyTome tome = new HolyTome();
			tome.identify();
			for (int i = 0; i < Math.min(10, stage[0] / 3); i++) tome.upgrade();
			tome.directCharge(20);
			hero.belongings.artifact = tome;
			tome.activate(hero);
		}
		if (s.cls == HeroClass.DUELIST) Buff.affect(hero, MeleeWeapon.Charger.class).charges = Buff.affect(hero, MeleeWeapon.Charger.class).chargeCap();
	}

	// ---------- a vez do herói ----------

	/** poder que o jogo recusou neste instante (sem espaço, alvo ruim): tenta o próximo em vez de insistir */
	private static final java.util.HashSet<Integer> refused = new java.util.HashSet<>();
	private static float refusedAt = -1;
	private static int tries = 0;

	/** a melhor arma comum que a força deste nível aguenta */
	private static MeleeWeapon common(int[] stage) {
		int tier = Math.min(5, (stage[1] - 8) / 2);
		return tier <= 2 ? new Shortsword() : tier == 3 ? new Sword() : tier == 4 ? new Longsword() : new Greatsword();
	}

	/** o que o herói daria às duas cópias neste nível; sempre em Ataque */
	private static void gearUp(Hero hero, Style s, int[] stage) {
		int up = s.gearUp < 0 ? stage[2] : s.gearUp;
		for (int i = 0; i < PactCopy.MAX; i++) {
			PactGear.Build b = PactGear.of(hero, i);
			b.weapon(null);
			b.armor(null);
			b.posture(s.gear == 0 ? PactGear.Posture.EXPLORE : PactGear.Posture.ATTACK);
			if (s.gear == 0) continue;
			com.qsr.customspd.items.armor.Armor armor = new com.qsr.customspd.items.armor.ScaleArmor();
			armor.level(up);
			b.armor(armor);
			if (s.gear == 1) {
				MeleeWeapon w = common(stage);
				w.identify();
				w.level(up);
				b.weapon(w);
			} else {
				WandOfMagicMissile w = new WandOfMagicMissile();
				w.identify();
				w.level(up);
				w.updateLevel();
				w.curCharges = w.maxCharges;
				b.wand(w);
			}
		}
	}

	private static void play(Hero hero, Style s) throws Exception {
		Target near = null;
		for (Target t : targets) if (near == null || Dungeon.level.distance(hero.pos, t.pos) < Dungeon.level.distance(hero.pos, near.pos)) near = t;
		boolean adjacent = Dungeon.level.adjacent(hero.pos, near.pos);
		if (GameScene.isCellSelecting()) GameScene.cancelCellSelector();
		//Berserker: a raiva só sobe apanhando; aqui ele leva 8% da vida por turno
		if (!DEFENSE && s.sub == HeroSubClass.BERSERKER && refusedAt != Actor.now()) Buff.affect(hero, Berserk.class).damage(hero.HT * 8 / 100);
		if (s.sub == ElementalForm.SUBCLASS) PowerCheck.form(hero, Math.max(0, s.form));
		if (s.form >= 0) {
			//o que ela curou desde a última vez desconta do que perdeu
			lost -= hero.HP - full(hero);
			hero.HP = full(hero);
		}

		if (refusedAt != Actor.now()) {
			refusedAt = Actor.now();
			refused.clear();
			tries = 0;
		}
		//aliado na frente ou golpe que não saiu: perde a vez, como um jogador sem ter o que fazer
		if (++tries > 12) {
			hero.rest(false);
			return;
		}
		ClassSpecial special = hero.buff(ClassSpecial.class);
		if (SPECIAL && special != null && special.ready() && refused.add(-2)) {
			special.doAction();
			if (!hero.ready) return;
		}
		Fists core = Fists.of(hero);
		for (int p : s.powers) {
			if (!Fists.unlocked(p) || !core.canPay(p) || !refused.add(p)) continue;
			if (Fists.melee(p) && !adjacent) continue;
			if (p == 4 && Dungeon.level.distance(hero.pos, near.pos) > 2) continue;
			if (p == 47 && hero.buff(Besteiro.Vigil.class) != null) continue;
			if (p == 50 && MetaForm.current(hero) >= 0) continue;
			if (p == 8 && hero.buff(Fists.Aura.class) != null) continue;
			if (p == 9 && alive(PactCopy.class) >= 1) continue;
			if (p == 10 && alive(PactCopy.class) >= 1) continue;
			if (p == Fists.KNIGHT && alive(KnightServant.class) >= 1) continue;
			if (p == 40 && alive(SpectralDouble.class) >= 1) continue;
			core.cast(hero, p, near.pos);
			return;
		}

		if (s.retreat && adjacent && turn++ % 2 == 0) {
			int best = -1;
			float far = 0;
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
				int c = hero.pos + n;
				if (!PowerCheck.inField(c) || !Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
				float d = 0;
				for (Target t : targets) d += Dungeon.level.trueDistance(c, t.pos);
				//longe dos inimigos, sem se encurralar no canto
				d = d / targets.size() - 0.35f * Dungeon.level.trueDistance(c, PowerCheck.cell(0, 0));
				if (best < 0 || d > far) {
					best = c;
					far = d;
				}
			}
			if (best >= 0) {
				if (hero.handle(best)) hero.next();
				return;
			}
		}

		if (MetaForm.current(hero) >= 0) {
			//como animal luta de perto, sem estilingue
			if (hero.handle(near.pos)) hero.next();
			else hero.rest(false);
			return;
		}
		switch (s.cls) {
			case HUNTRESS:
				SnipersMark mark = hero.buff(SnipersMark.class);
				if (mark != null && refused.add(-1)) {
					mark.doAction();
					return;
				}
				SpiritFocus focus = hero.buff(SpiritFocus.class);
				if (focus != null && focus.ready()) {
					focus.doAction();
					if (GameScene.isCellSelecting()) GameScene.handleCell(near.pos);
					return;
				}
			case ARCHER:
				hero.belongings.getItem(SpiritBow.class).knockArrow().cast(hero, near.pos);
				return;
			case DRUID:
				hero.belongings.getItem(Slingshot.class).new Pebble().cast(hero, near.pos);
				return;
			case ALCHEMIST:
				if (BotAlquimista.fight(hero, near, targets.size(), true, s.name.equals("frascos")) == null) BotAlquimista.throwAcid(hero, near);
				return;
			case MAGE:
			case SUMMONER:
				Wand wand = ((MagesStaff) hero.belongings.weapon).heldWand();
				if (wand.curCharges > 0 && refused.add(-1)) {
					zap(wand, hero, near.pos);
					return;
				}
				break;
			case CLERIC:
				HolyTome tome = (HolyTome) hero.belongings.artifact;
				if (hero.buff(com.qsr.customspd.actors.hero.spells.HolyWeapon.HolyWepBuff.class) == null
						&& tome.canCast(hero, com.qsr.customspd.actors.hero.spells.HolyWeapon.INSTANCE)) {
					com.qsr.customspd.actors.hero.spells.HolyWeapon.INSTANCE.onCast(tome, hero);
					return;
				}
				if (adjacent && s.sub == HeroSubClass.PALADIN && tome.canCast(hero, com.qsr.customspd.actors.hero.spells.Smite.INSTANCE)) {
					com.qsr.customspd.actors.hero.spells.Smite.INSTANCE.onCast(tome, hero);
					if (GameScene.isCellSelecting()) GameScene.handleCell(near.pos);
					return;
				}
				break;
			case DUELIST:
				MeleeWeapon w = (MeleeWeapon) hero.belongings.weapon;
				if (adjacent && Buff.affect(hero, MeleeWeapon.Charger.class).charges >= w.abilityChargeUse(hero, near)) {
					w.execute(hero, MeleeWeapon.AC_ABILITY);
					if (GameScene.isCellSelecting()) {
						GameScene.handleCell(near.pos);
						return;
					}
				}
				break;
			case WARRIOR:
				Combo combo = hero.buff(Combo.class);
				if (adjacent && combo != null && combo.canUseMove(Combo.ComboMove.FURY)) {
					combo.useMove(Combo.ComboMove.FURY);
					GameScene.handleCell(near.pos);
					return;
				}
				break;
			default:
		}
		if (hero.handle(near.pos)) hero.next();
		else hero.rest(false);
	}

	private static int turn = 0;

	/** nas lutas das formas ela luta com a vida pela metade, para a cura aparecer */
	private static int full(Hero hero) {
		return FORMS ? hero.HT / 2 : hero.HT;
	}

	private static int alive(Class<? extends Mob> type) {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (type.isInstance(m)) n++;
		return n;
	}

	private static java.lang.reflect.Field zapper;

	private static void zap(Wand w, Hero hero, int cell) throws Exception {
		if (zapper == null) {
			zapper = Wand.class.getDeclaredField("zapper");
			zapper.setAccessible(true);
		}
		w.identify();
		w.execute(hero, Wand.AC_ZAP);
		if (GameScene.isCellSelecting()) GameScene.handleCell(cell);
		else ((CellSelector.Listener) zapper.get(null)).onSelect(cell);
	}
}
