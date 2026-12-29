package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.boss.Bosses;
import com.watabou.utils.Random;

/**
 * Força dos inimigos andar a andar.
 *
 * O mapa tem 137 andares, mas só 26 profundidades: muitos andares seguidos usam a mesma
 * profundidade (4, 4a ... 4t). Sem isto os inimigos param de crescer enquanto o herói
 * continua juntando melhorias, e o herói para de ganhar XP.
 *
 * "extra" = quantos andares o herói já desceu além da profundidade do andar. Cada andar extra:
 * vida +3,5%, dano +2%, acerto e esquiva +1,2%. Do 51º extra em diante (perto do andar 65), um terço
 * disso: ali o herói já cresce mais devagar, e os inimigos das regiões 4 e 5 já são mais fortes de
 * origem. Sem o freio, vencer um inimigo comum custava 5 a 20 vezes o que custa no Shattered.
 *
 * Experiência (25/12): até o andar 10 vale a regra do Shattered. Dali em diante cada andar tem um
 * nível esperado (level: 10 no andar 10, 24 no 52, 33 no 78, 50 no 130, um nível a cada 3 andares) e
 * TODO inimigo dá experiência: a da espécie, no ritmo do andar; quem está atrás do esperado ganha
 * mais e quem está na frente ganha menos (exp). Antes havia um corte seco, e do 53 ao 78 quase 9 em
 * cada 10 lutas não davam nada. Chefes ficam de fora: o prêmio deles cresce +2% por andar extra.
 *
 * Por andar e não pelo nível do herói: ficar mais forte continua valendo a pena
 * (escala pelo nível do herói pune quem evolui, a crítica clássica ao Oblivion).
 * Os modos Difícil e Pesadelo multiplicam por cima (Cheats.challengeFactor).
 */
public class Scaling {

	public static final float HP = 0.035f, DMG = 0.02f, SKILL = 0.012f, XP = 0.02f, CAP = 0.21f;
	/** andares extras no ritmo cheio; os que passam disso crescem só uma parte */
	private static final int FULL = 50;
	private static final float SLOWER = 1 / 3f;

	/**
	 * ajuste fino por andar (26/12): {andar mostrado, vida, dano}, em linha reta entre um ponto e o outro.
	 * Antes do primeiro ponto vale 1; depois do último vale o último. Vale para golpe, magia e chefes.
	 */
	private static final float[][] EASE = {
		{10, 1.0f, 1.0f},
		{13, 1.4f, 2.2f},
		{26, 1.65f, 3.0f},
		{27, 1.2f, 1.8f},
		{30, 1.33f, 2.05f},
		{51, 1.43f, 2.43f},
		{53, 1.17f, 1.55f},
		{54, 1.15f, 1.5f},
		{60, 1.2f, 1.6f},
		{78, 1.25f, 1.85f},
		{79, 1.32f, 1.06f},
		{80, 1.43f, 0.97f},
		{84, 1.43f, 0.90f},
		{87, 0.99f, 0.90f},
		{90, 1.21f, 0.90f},
		{96, 1.26f, 1.06f},
		{101, 1.26f, 1.06f},
		{103, 1.10f, 1.06f},
		{105, 1.08f, 1.06f},
		{106, 0.95f, 0.58f},
		{118, 0.95f, 0.72f},
		{125, 0.92f, 0.7f},
		{128, 0.855f, 0.7f},
		{137, 0.88f, 0.73f},
	};

	/** até este andar (número mostrado) a experiência é a do Shattered; depois, um nível a cada FLOORS_PER_LEVEL andares */
	public static final int EARLY = 10;
	private static final float FLOORS_PER_LEVEL = 3f;
	/** cada nível acima do esperado deixa a experiência em 75%; cada nível abaixo aumenta na mesma conta, até o triplo */
	private static final float AHEAD = 0.75f, CATCH_UP = 3f;
	/** o inimigo só para de deixar itens para quem passou muito do nível do andar */
	private static final int LOOT_MARGIN = 8;

	/** número mostrado do andar atual; nas missões (fora do caminho) conta o andar mais fundo já visitado */
	public static int floor() {
		if (Dungeon.layout == null || Dungeon.levelName == null || Dungeon.depth <= 0) return 0;
		if (Sim.on()) return Sim.floor();
		int number = Floors.number(Dungeon.levelName);
		return number == 0 ? Dungeon.deepestNumber() : number;
	}

	/** andares além da profundidade do andar atual */
	public static int extra() {
		Mines.Kind mine = Mines.current();
		if (mine != null) return mine.extra; //a mina tem a força dela, igual para quem chega cedo ou tarde
		int n = floor() - 1; //a cidade é o 1
		return n <= 0 ? 0 : Math.max(0, n - Dungeon.depth);
	}

	/** quanto um número do inimigo (vida, dano, acerto) cresce no andar atual, a esse tanto por andar extra */
	public static float growth(float rate) {
		int e = extra();
		return 1f + rate * (Math.min(e, FULL) + Math.max(0, e - FULL) * SLOWER);
	}

	/** ajuste fino do andar atual: o que = 1 vida, 2 dano */
	private static float ease(int what) {
		Mines.Kind mine = Mines.current();
		if (mine != null) return what == 2 ? mine.damage : 1f;
		float e = table(what);
		if (e <= 1f) return e;
		String name = Dungeon.levelName;
		if ("lich".equals(Sim.on() ? Sim.arena() : Bosses.themeKind(name))) return LICH;
		boolean boss = Sim.on() ? Sim.bossFight() : Bosses.arenaFloor(name) || Floors.number(name) > 0 && !Floors.common(name);
		return boss ? 1f + (e - 1f) * bossPart(floor()) : e;
	}

	/** o Lich é o mini chefe mais mortal do trecho dele: fica um pouco abaixo da força normal */
	private static final float LICH = 0.9f;

	/** quanto do que passa de 1 vale no andar de chefe e de mini chefe: metade; do 28 ao 52, onde eles já eram a parte difícil, um quarto */
	private static float bossPart(int n) {
		return n >= 28 && n <= 52 ? 0.25f : 0.5f;
	}

	private static float table(int what) {
		int n = floor();
		if (n <= EASE[0][0]) return 1f;
		for (int i = 1; i < EASE.length; i++) {
			float[] a = EASE[i - 1], b = EASE[i];
			if (n <= b[0]) return a[what] + (b[what] - a[what]) * (n - a[0]) / (b[0] - a[0]);
		}
		return EASE[EASE.length - 1][what];
	}

	/** do 79 ao 104 os andares comuns têm mais inimigos, em vez de golpes mais fortes; os puxados e os de chefe já são os mais duros */
	private static final int CROWD_FROM = 79, CROWD_TO = 104;
	private static final float CROWD = 1.2f;

	/** quanto a quantidade de inimigos do andar atual cresce */
	public static float mobs() {
		if (HardFloors.here()) return HardFloors.mobs();
		String name = Dungeon.levelName;
		int n = Floors.number(name);
		return n >= CROWD_FROM && n <= CROWD_TO && Floors.common(name) && !Bosses.arenaFloor(name) ? CROWD : 1f;
	}

	public static float easeHp()     { return ease(1) * HardFloors.hp(); }
	public static float easeDamage() { return ease(2) * HardFloors.damage(); }

	/** nível esperado do herói num andar (número mostrado) */
	public static float level(int number) {
		return number <= EARLY ? Math.max(1, number) : EARLY + (number - EARLY) / FLOORS_PER_LEVEL;
	}

	private static boolean boss(Mob m) {
		return Char.hasProp(m, Char.Property.BOSS) || Char.hasProp(m, Char.Property.MINIBOSS);
	}

	/** experiência que este inimigo dá ao herói agora (Mob.destroy e AllyBuff) */
	public static int exp(Mob m) {
		Hero hero = Dungeon.hero;
		int number = floor();
		//invocados e criaturas sem prêmio (limite negativo ou zero), começo do jogo e chefes: a regra do Shattered
		if (m.EXP <= 0 || m.maxLvl <= 0 || number <= EARLY || boss(m)) return hero.lvl <= m.maxLvl ? m.EXP : 0;
		float expected = level(number);
		//no Shattered o herói sobe um nível por andar: aqui a mesma luta vale a mesma fração do nível, dividida pelos andares
		float share = m.EXP * (expected + 1) / (Dungeon.depth + 2) / FLOORS_PER_LEVEL;
		share *= Math.min(CATCH_UP, (float) Math.pow(AHEAD, hero.lvl - expected));
		int whole = (int) share;
		if (Random.Float() < share - whole) whole++;
		//subindo com o Amuleto, inimigo fraco vale 10 (Mob.destroy): zero aqui deixa aquela regra valer
		if (whole == 0 && hero.buff(com.qsr.customspd.actors.buffs.AscensionChallenge.class) != null) return 0;
		return Math.max(1, whole);
	}

	public static boolean enemy(Char ch) {
		return ch != null && !(ch instanceof Hero) && ch.alignment == Char.Alignment.ENEMY;
	}

	/** vida, dano e acerto/esquiva de um inimigo agora (andar e modo de dificuldade) */
	public static float hp(Char ch)    { return enemy(ch) ? growth(HP) * easeHp() * Cheats.challengeFactor() : 1f; }
	public static float damage(Char ch){ return enemy(ch) ? growth(DMG) * easeDamage(ch) * Cheats.challengeFactor() : 1f; }
	/** a estátua animada bate com uma arma de verdade, já forte, e o golpe da abelha sai da vida dela, que já cresceu: ficam com o alívio da tabela, mas não com o aumento */
	private static float easeDamage(Char ch) {
		return ch instanceof com.qsr.customspd.actors.mobs.Statue || ch instanceof com.qsr.customspd.actors.mobs.Bee ? Math.min(1f, easeDamage()) : easeDamage();
	}
	public static float skill(Char ch) { return enemy(ch) ? growth(SKILL) : 1f; }
	/** magia e explosão: não cresce por andar (ela já ignora a armadura do herói), mas acompanha o Difícil e o Pesadelo */
	public static float magic(Char ch) { return enemy(ch) ? easeDamage() * Cheats.challengeFactor() : 1f; }

	/** na primeira vez que o inimigo entra no andar */
	public static void onSpawn(Mob m) {
		if (!enemy(m) || Dungeon.hero == null) return;
		int e = extra();
		float percent = m.HP / (float) m.HT;
		m.HT = Math.max(1, Math.round(m.HT * hp(m)));
		m.HP = Math.max(1, Math.round(m.HT * percent));
		if (m.EXP > 0 && boss(m)) m.EXP = Math.round(m.EXP * (1f + XP * e));
		int number = floor();
		if (m.maxLvl > 0) {
			m.maxLvl += Math.round(CAP * e);
			if (number > EARLY) m.maxLvl = Math.max(m.maxLvl, Math.round(level(number)) + LOOT_MARGIN);
		}
	}
}
