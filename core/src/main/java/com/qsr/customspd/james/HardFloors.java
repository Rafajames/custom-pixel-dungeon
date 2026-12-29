package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.james.boss.Bosses;
import com.qsr.customspd.messages.Tr;

import java.util.List;

/**
 * Andares puxados (James, 26/12): um andar comum mais difícil no meio do caminho entre dois chefes ou mini chefes,
 * que já caem mais ou menos de 5 em 5 andares. Assim o jogador alterna andar puxado e chefe, sem dois seguidos.
 * Neles os inimigos têm mais vida e dano (Scaling.ease) e vêm em maior número (RegularLevel.mobLimit); o jogo avisa na entrada.
 */
public class HardFloors {

	/** o primeiro possível: antes disso o herói ainda é fraco. Do 15 em diante, a força toda */
	private static final int FROM = 8, FULL = 15;
	private static final float HP = 0.12f, DMG = 0.25f, MOBS = 0.25f;

	/** chefe, mini chefe ou cidade */
	private static boolean mark(List<String> path, int number) {
		String name = path.get(number - 1);
		return !Floors.common(name) || Bosses.arenaFloor(name);
	}

	/** o andar deste número (o mostrado) é puxado? */
	public static boolean at(int number) {
		List<String> path = Floors.path();
		if (number < FROM || number >= path.size() || mark(path, number)) return false;
		int before = number, after = number;
		while (before > 1 && !mark(path, before)) before--;
		while (after < path.size() && !mark(path, after)) after++;
		int since = number - before;
		return after - before == 4 ? since == 2 : since % 5 == 3 && after - number >= 2;
	}

	/** o número do andar atual; na sala de simulação, o do andar simulado */
	private static int number() {
		return Sim.on() ? Sim.floor() : Floors.number(Dungeon.levelName);
	}

	/** o andar atual é puxado? Nas missões, fora do caminho, não */
	public static boolean here() {
		return Dungeon.layout != null && at(number());
	}

	/** quanto da força o andar atual usa: 0 fora dos puxados, um pouco mais da metade no 10, 1 do 15 em diante */
	private static float part() {
		if (!here()) return 0f;
		return Math.min(1f, 0.5f + 0.5f * (number() - FROM) / (FULL - FROM));
	}

	/** do 106 em diante todo andar já pede mais: o puxado soma metade da força, e o número de inimigos igual */
	private static final int LATE = 106;
	private static float late() { return part() * (number() >= LATE ? 0.5f : 1f); }

	public static float hp()     { return 1f + HP * late(); }
	public static float damage() { return 1f + DMG * late(); }
	public static float mobs()   { return 1f + MOBS * part(); }

	public static String warning() {
		return Tr.t("The enemies on this floor are stronger and more numerous. Be careful!");
	}
}
