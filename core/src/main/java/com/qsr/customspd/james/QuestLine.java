package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.utils.GLog;

import java.util.List;

/**
 * Fila de missões de cada vila (James, 26/12: "eu pego uma missão, aí eu cumpro ela, eu volto e desbloqueio a outra
 * [...] todas elas linkadas, mas não obrigatórias"). Uma missão por vez; quem paga indica a próxima pessoa.
 *
 * Vila inicial: os números são os bits de Ending.State.questsTaken e questsDone. Povoados: os números são os das
 * missões de {@link Towns}. Ficam fora da fila, sempre abertas: amuleto falso, resgates, Grande Cajado, Pergaminho dos
 * Três Mestres e o Bosque da Druida.
 */
public class QuestLine {

	/** a vila inicial, no lugar do número do povoado (1 a 4) */
	public static final int VILLAGE = 0;

	public static final int FRAGMENTS = 1, BAKER = 2, ELDER = 3, HAMMER = 5, RUNIST = 6, CANDLES = 7, FARMER = 8,
			ALCHEMIST_1 = 9, ALCHEMIST_2 = 10, ALCHEMIST_3 = 11, FISHER = 12, HUNTER = 13;

	/** a alquimista já mora na vila? Sem ela, a fila pula as três missões dela */
	public static final boolean ALCHEMIST = false;

	/** ordem das missões em cada vila */
	private static final int[][] ORDER = {
			{HAMMER, RUNIST, FARMER, BAKER, ELDER, ALCHEMIST_1, ALCHEMIST_2, ALCHEMIST_3, FISHER, CANDLES, FRAGMENTS, HUNTER},
			{1, 0},
			{4, 3, 2},
			{6, 5, 7},
			{9, 10, 8}};

	/** missões de matar da vila inicial: quantos ratos e quantos gnolls */
	public static final int RATS = 8, GNOLLS = 15;
	/** onde ficam as contagens da vila inicial em Towns.Log.kills (os povoados usam os primeiros números) */
	private static final int KILLS = 16;

	private static boolean exists(int town, int id) {
		return town != VILLAGE || ALCHEMIST || id < ALCHEMIST_1 || id > ALCHEMIST_3;
	}

	public static boolean done(Hero hero, int town, int id) {
		int bits = town == VILLAGE ? Ending.state(hero).questsDone : Towns.log(hero).done;
		return (bits & (1 << id)) != 0;
	}

	/** a primeira missão da vila ainda não cumprida, ou -1 se acabaram */
	public static int current(Hero hero, int town) {
		for (int id : ORDER[town]) if (exists(town, id) && !done(hero, town, id)) return id;
		return -1;
	}

	/** a missão está liberada: tudo o que vem antes dela na fila já foi cumprido */
	public static boolean open(Hero hero, int town, int id) {
		return done(hero, town, id) || current(hero, town) == id;
	}

	/** nome de quem dá a missão, já traduzido */
	public static String giver(int town, int id) {
		if (town != VILLAGE) {
			for (Towns.Folk f : Towns.FOLK) if (f.quest != null && f.quest.id == id) return Tr.t(f.name);
			return "";
		}
		switch (id) {
			case HAMMER: case FRAGMENTS: return Tr.t("the Blacksmith");
			case RUNIST: return Tr.t("Master Teobaldo");
			case FARMER: return Tr.t("the Farmer");
			case BAKER: return Tr.t("the Baker");
			case ELDER: return Tr.t("Old Anselmo");
			case FISHER: return Tr.t("the Fisherman");
			case CANDLES: return Tr.t("Brígida, the Priestess");
			case HUNTER: return Tr.t("Bran, the Hunter");
			default: return Tr.t("the Alchemist");
		}
	}

	/** o que diz quem ainda não chegou na vez */
	public static String wait(Hero hero, int town, int id) {
		int now = current(hero, town);
		return now < 0 ? "" : Tr.t("I'll need your help too, but first someone else does. Talk to: %s.", giver(town, now));
	}

	/** para juntar ao agradecimento, depois de marcar a missão como cumprida: indica a próxima pessoa */
	public static String next(Hero hero, int town, int id) {
		int now = current(hero, town);
		if (now < 0) return "\n\n" + Tr.t("You have helped everyone around here. We won't forget it.");
		if (giver(town, now).equals(giver(town, id))) return "\n\n" + Tr.t("And I have one more request, when you can.");
		return "\n\n" + Tr.t("There is someone else who needs help. Talk to: %s.", giver(town, now));
	}

	// ---------------- missões de matar da vila inicial ----------------

	public static int kills(Hero hero, int id) {
		return Towns.log(hero).kills[KILLS + id];
	}

	public static void slain(Mob mob) {
		count(mob, FARMER, Rat.class, RATS);
		count(mob, HUNTER, Gnoll.class, GNOLLS);
	}

	private static void count(Mob mob, int id, Class<? extends Mob> prey, int amount) {
		Hero hero = Dungeon.hero;
		Ending.State s = hero.buff(Ending.State.class);
		if (s == null || (s.questsTaken & (1 << id)) == 0 || (s.questsDone & (1 << id)) != 0) return;
		int[] kills = Towns.log(hero).kills;
		//mapa de mod sem esse inimigo: vale qualquer um, para a missão nunca ficar impossível
		if (kills[KILLS + id] >= amount || (!prey.isInstance(mob) && firstFloor(prey, 2, Regions.BOSS[0]) > 0)) return;
		tell(giver(VILLAGE, id), ++kills[KILLS + id], amount);
	}

	/** o andar mais raso, de um número a outro, onde o inimigo nasce; 0 se não nasce em nenhum */
	public static int firstFloor(Class<?> prey, int from, int to) {
		List<String> path = Floors.path();
		for (int n = from; n < Math.min(path.size(), to); n++) {
			if (Dungeon.layout.getDungeon().get(path.get(n - 1)).getBestiary().contains(prey.getSimpleName())) return n;
		}
		return 0;
	}

	/** conta no registro do jogo */
	static void tell(String giver, int n, int amount) {
		if (n == amount) GLog.p(Tr.t("Quest ready! Go back to %s.", giver));
		else GLog.i(Tr.t("%1$s's quest: %2$d of %3$d.", giver, n, amount));
	}
}
