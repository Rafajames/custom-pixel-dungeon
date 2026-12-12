package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;

/**
 * Força dos inimigos andar a andar.
 *
 * O mapa tem 137 andares, mas só 26 profundidades: muitos andares seguidos usam a mesma
 * profundidade (4, 4a ... 4t). Sem isto os inimigos param de crescer enquanto o herói
 * continua juntando melhorias, e o herói para de ganhar XP.
 *
 * "extra" = quantos andares o herói já desceu além da profundidade do andar. Cada andar extra:
 * vida +3,5%, dano +2%, acerto e esquiva +1,2%, XP +2% e o limite de nível do inimigo
 * (acima dele o inimigo não dá XP) sobe 0,21. Com isso o herói chega perto do nível 30 no
 * andar 70 e do 50 perto do fim.
 *
 * Por andar e não pelo nível do herói: ficar mais forte continua valendo a pena
 * (escala pelo nível do herói pune quem evolui, a crítica clássica ao Oblivion).
 * Os modos Difícil e Pesadelo multiplicam por cima (Cheats.challengeFactor).
 */
public class Scaling {

	public static final float HP = 0.035f, DMG = 0.02f, SKILL = 0.012f, XP = 0.02f, CAP = 0.21f;

	/** andares além da profundidade do andar atual; nas missões (fora do caminho) conta o andar mais fundo já visitado */
	public static int extra() {
		if (Dungeon.layout == null || Dungeon.levelName == null || Dungeon.depth <= 0) return 0;
		int number = Floors.number(Dungeon.levelName);
		if (number == 0) number = Dungeon.deepestNumber();
		int n = number - 1; //a cidade é o 1
		return n <= 0 ? 0 : Math.max(0, n - Dungeon.depth);
	}

	public static boolean enemy(Char ch) {
		return ch != null && !(ch instanceof Hero) && ch.alignment == Char.Alignment.ENEMY;
	}

	/** vida, dano e acerto/esquiva de um inimigo agora (andar e modo de dificuldade) */
	public static float hp(Char ch)    { return enemy(ch) ? (1f + HP * extra()) * Cheats.challengeFactor() : 1f; }
	public static float damage(Char ch){ return enemy(ch) ? (1f + DMG * extra()) * Cheats.challengeFactor() : 1f; }
	public static float skill(Char ch) { return enemy(ch) ? 1f + SKILL * extra() : 1f; }

	/** na primeira vez que o inimigo entra no andar */
	public static void onSpawn(Mob m) {
		if (!enemy(m) || Dungeon.hero == null) return;
		int e = extra();
		float percent = m.HP / (float) m.HT;
		m.HT = Math.max(1, Math.round(m.HT * hp(m)));
		m.HP = Math.max(1, Math.round(m.HT * percent));
		if (m.EXP > 0) m.EXP = Math.round(m.EXP * (1f + XP * e));
		m.maxLvl += Math.round(CAP * e);
	}
}
