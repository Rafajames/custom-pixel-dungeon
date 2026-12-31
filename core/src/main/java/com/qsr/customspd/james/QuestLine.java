package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.utils.GLog;

import java.util.ArrayList;
import java.util.List;

/**
 * Missões de cada vila. Todas ficam abertas desde o começo e podem andar juntas, em qualquer ordem (James, 31/12: "as
 * missões têm que poder ser iniciadas, sem precisar ter finalizado outra antes"; antes era uma fila, uma por vez).
 * Quem paga ainda diz os nomes de quem não foi ouvido.
 *
 * Vila inicial: os números são os bits de Ending.State.questsTaken e questsDone. Povoados: os números são os das
 * missões de {@link Towns}. Ficam fora da lista: amuleto falso, resgates, Grande Cajado, Pergaminho dos
 * Três Mestres, as minas e o Bosque da Druida.
 */
public class QuestLine {

	/** a vila inicial, no lugar do número do povoado (1 a 4) */
	public static final int VILLAGE = 0;

	public static final int FRAGMENTS = 1, BAKER = 2, ELDER = 3, HAMMER = 5, RUNIST = 6, CANDLES = 7, FARMER = 8,
			ALCHEMIST_1 = 9, ALCHEMIST_2 = 10, ALCHEMIST_3 = 11, FISHER = 12, HUNTER = 13;

	/** as missões de cada vila, na ordem em que os nomes são citados */
	private static final int[][] QUESTS = {
			{HAMMER, RUNIST, FARMER, BAKER, ELDER, ALCHEMIST_1, ALCHEMIST_2, ALCHEMIST_3, FISHER, CANDLES, FRAGMENTS, HUNTER},
			{1, 0},
			{4, 3, 2},
			{6, 5, 7},
			{9, 10, 8}};

	/** missões de matar da vila inicial: quantos ratos e quantos gnolls */
	public static final int RATS = 8, GNOLLS = 15;
	/** onde ficam as contagens da vila inicial em Towns.Log.kills (os povoados usam os primeiros números) */
	private static final int KILLS = 16;

	public static boolean done(Hero hero, int town, int id) {
		int bits = town == VILLAGE ? Ending.state(hero).questsDone : Towns.log(hero).done;
		return (bits & (1 << id)) != 0;
	}

	public static boolean taken(Hero hero, int town, int id) {
		int bits = town == VILLAGE ? Ending.state(hero).questsTaken : Towns.log(hero).taken;
		return (bits & (1 << id)) != 0;
	}

	/** as missões da vila */
	public static int[] all(int town) {
		return QUESTS[town].clone();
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

	/** para juntar ao agradecimento, depois de marcar a missão como cumprida: quem mais tem um pedido ainda não aceito */
	public static String next(Hero hero, int town, int id) {
		boolean allDone = true, again = false;
		ArrayList<String> others = new ArrayList<>();
		for (int q : QUESTS[town]) {
			if (done(hero, town, q)) continue;
			allDone = false;
			if (taken(hero, town, q)) continue;
			String who = giver(town, q);
			if (who.equals(giver(town, id))) again = true;
			else if (!others.contains(who)) others.add(who);
		}
		if (allDone) return "\n\n" + Tr.t("You have helped everyone around here. We won't forget it.");
		if (again) return "\n\n" + Tr.t("And I have one more request, when you can.");
		if (others.isEmpty()) return "";
		StringBuilder names = new StringBuilder();
		for (String who : others) names.append(names.length() == 0 ? "" : "; ").append(who);
		return "\n\n" + Tr.t("Others here need help too, in any order: %s.", names);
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
