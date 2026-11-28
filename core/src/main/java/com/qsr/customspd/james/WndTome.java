package com.qsr.customspd.james;

import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndMessage;

import java.util.ArrayList;

/** O livro aberto: um botão por poder; segurar mostra a descrição. */
public class WndTome extends Window {

	public WndTome(int energy, ArrayList<Integer> powers){
		super();
		int cols = PixelScene.landscape() ? 3 : 2;
		int w = PixelScene.landscape() ? 200 : 124;

		RenderedTextBlock title = PixelScene.renderTextBlock("Livro de Poderes - energia " + energy, 7);
		title.hardlight(TITLE_COLOR);
		title.setPos((w - title.width())/2, 2);
		add(title);

		RenderedTextBlock hint = PixelScene.renderTextBlock("Segure um poder para ver o que faz", 5);
		hint.hardlight(0xAAAAAA);
		hint.setPos((w - hint.width())/2, title.bottom() + 2);
		add(hint);

		float top = hint.bottom() + 3;
		float bw = (w - (cols - 1)) / (float)cols;
		for (int n = 0; n < powers.size(); n++){
			final int power = powers.get(n);
			RedButton btn = new RedButton(Fists.label(power), 6){
				@Override
				protected void onClick() {
					hide();
					onPick(power);
				}

				@Override
				protected boolean onLongClick() {
					GameScene.show(new WndMessage(Fists.title(power) + "\n\n" + Fists.INFO[power]));
					return true;
				}
			};
			if (power >= 12) btn.textColor(0xFFEE88);
			btn.setRect((n % cols) * (bw + 1), top + (n / cols) * 15, bw, 14);
			add(btn);
		}
		resize(w, (int)(top + ((powers.size() + cols - 1) / cols) * 15));
	}

	protected void onPick(int power){}
}
