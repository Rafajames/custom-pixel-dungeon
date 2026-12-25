package com.qsr.customspd.james;

import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;

/**
 * A tela do jogo é montada do zero ao continuar a partida, ao virar o celular e ao mudar a interface. Os efeitos do herói
 * são avisados (fx) quando a figura dele nasce, antes de ela entrar na tela: quem põe na tela um desenho próprio ainda não
 * tem onde. Aqui eles são avisados de novo, com o herói já no lugar.
 */
public class SceneFx {

	/** efeito do herói com desenho próprio na tela; o fx tem de aguentar ser chamado sem tela e mais de uma vez */
	public interface Drawn {}

	/** chamado por GameScene assim que o herói entra na tela */
	public static void opened(Hero hero) {
		ClassSpecial.interrupted();
		for (Buff b : hero.buffs()) if (b instanceof Drawn) b.fx(true);
	}
}
