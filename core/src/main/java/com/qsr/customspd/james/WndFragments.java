package com.qsr.customspd.james;

import com.qsr.customspd.windows.WndJournal;

/**
 * A tabela de fragmentos, aberta direto na aba dela do diário (mesma janela, com rolagem como o diário).
 */
public class WndFragments extends WndJournal {

	public WndFragments(int kind) {
		super();
		select(5); //a aba dos fragmentos
		fragments().show(kind);
	}
}
