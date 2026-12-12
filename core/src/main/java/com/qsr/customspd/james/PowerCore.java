package com.qsr.customspd.james;

import com.qsr.customspd.actors.buffs.Buff;
import com.watabou.utils.Bundle;

/**
 * Guarda a energia dos poderes dos personagens novos, que antes ficava no livro.
 * Não aparece na tela e não sai do herói.
 */
public class PowerCore extends Buff {

	private static final String CORE = "core";

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	/** o motor dos poderes; não fica na mochila */
	Fists core = new Fists();

	//nada tira o núcleo do herói
	@Override
	public void detach() {}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CORE, core);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(CORE)) core = (Fists) bundle.get(CORE);
	}
}
