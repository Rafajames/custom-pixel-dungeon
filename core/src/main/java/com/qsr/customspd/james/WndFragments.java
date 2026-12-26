package com.qsr.customspd.james;

import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndJournal;

/** A tabela de fragmentos numa janela só dela (bancada, forja e o próprio fragmento). */
public class WndFragments extends Window {

	private final FragmentTable table;

	public WndFragments(int kind) {
		super();
		boolean wide = PixelScene.landscape();
		//a tabela precisa de altura para mostrar as linhas de cada tipo sem rolar
		resize(wide ? WndJournal.WIDTH_L : WndJournal.WIDTH_P, wide ? WndJournal.HEIGHT_L : 260);
		FragmentTable.select(kind);
		table = new FragmentTable();
		add(table);
		table.setRect(0, 0, width, height);
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		table.setRect(0, 0, width, height);
	}
}
