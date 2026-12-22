package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.utils.GLog;

/** Botão na tela do jogo que liga e desliga a vida infinita. */
public class GodButton extends RedButton {

	private boolean shown;

	public GodButton(){
		super(Tr.t("IMMORTAL"), 6);
		shown = !Cheats.god();
	}

	@Override
	public void update() {
		super.update();
		if (shown != Cheats.god()){
			shown = Cheats.god();
			text(shown ? Tr.t("IMMORTAL: YES") : Tr.t("IMMORTAL: NO"));
			textColor(shown ? 0x44FF44 : 0xAAAAAA);
		}
	}

	@Override
	protected void onClick() {
		super.onClick();
		Cheats.set(0, !Cheats.god());
		if (Cheats.god()) GLog.p(Tr.t("Infinite health ON."));
		else GLog.w(Tr.t("Infinite health OFF."));
	}
}
