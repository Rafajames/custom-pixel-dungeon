package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.assets.GeneralAsset;

/** Item de teste do molde (sai antes de juntar). */
public class LaminaDeTeste extends Weapons.Base {
	{ image = GeneralAsset.JAMES_LAMINA_DE_TESTE; hitSound = Assets.Sounds.HIT_SLASH; }
	String label() { return "Lâmina de Teste"; }
	String text()  { return "Item de teste do molde (sai antes de juntar)."; }
	int color()    { return 0xFFFFFF; } //cor do brilho da arma

	//dano: mínimo e máximo por nível (lvl = +1, +2...)
	@Override public int min(int lvl) { return 4 + lvl; }
	@Override public int max(int lvl) { return 16 + 4 * lvl; }

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//TODO efeito especial ao acertar (veja exemplos em Weapons.java)
		return super.proc(attacker, defender, damage);
	}
}
