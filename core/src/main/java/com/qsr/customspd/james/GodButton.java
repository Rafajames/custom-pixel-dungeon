package com.qsr.customspd.james;

import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.utils.GLog;

/** Botão na tela do jogo que liga e desliga a vida infinita. */
public class GodButton extends RedButton {

	private boolean shown;

	public GodButton(){
		super("IMORTAL", 6);
		shown = !Cheats.god();
	}

	@Override
	public void update() {
		super.update();
		if (shown != Cheats.god()){
			shown = Cheats.god();
			text(shown ? "IMORTAL: SIM" : "IMORTAL: NÃO");
			textColor(shown ? 0x44FF44 : 0xAAAAAA);
		}
	}

	@Override
	protected void onClick() {
		super.onClick();
		Cheats.set(0, !Cheats.god());
		if (Cheats.god()) GLog.p("Vida infinita LIGADA.");
		else GLog.w("Vida infinita DESLIGADA.");
	}
}
