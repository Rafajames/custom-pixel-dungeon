package com.qsr.customspd.james;

import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndJournal;

/** A tabela de fragmentos numa janela só dela; abre pelos Registros do diário (James, 02/01: só ali). */
public class WndFragments extends Window {

	private final FragmentTable table;

	public WndFragments() {
		super();
		resize(PixelScene.landscape() ? WndJournal.WIDTH_L : WndJournal.WIDTH_P, PixelScene.landscape() ? WndJournal.HEIGHT_L : WndJournal.HEIGHT_P);
		table = new FragmentTable();
		add(table);
		table.setRect(0, 0, width, height);
	}

	public WndFragments(int kind) {
		this();
		table.show(kind);
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		table.setRect(0, 0, width, height);
	}
}
