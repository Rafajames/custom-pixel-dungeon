package com.qsr.customspd.james;

import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.watabou.utils.Bundle;

/**
 * Guarda a energia dos poderes dos personagens novos, que antes ficava no livro.
 * Não aparece na tela e não sai do herói.
 */
public class PowerCore extends Buff {

	private static final String CORE = "core";
	private static final String GIFTED = "gifted";

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	/** o motor dos poderes; não fica na mochila */
	Fists core = new Fists();
	/** pontos de talento dados de graça (poder inicial e saves antigos) */
	int gifted = 0;

	public static int gifted(Hero hero){
		PowerCore pc = hero == null ? null : hero.buff(PowerCore.class);
		return pc == null ? 0 : pc.gifted;
	}

	//nada tira o núcleo do herói
	@Override
	public void detach() {}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CORE, core);
		bundle.put(GIFTED, gifted);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(CORE)) core = (Fists) bundle.get(CORE);
		gifted = bundle.getInt(GIFTED);
	}
}
