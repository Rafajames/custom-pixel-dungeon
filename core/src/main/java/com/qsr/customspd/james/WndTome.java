package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.WndMessage;
import com.watabou.noosa.Image;

/** O livro aberto: um botão por poder da classe; segurar mostra a descrição. */
public class WndTome extends Window {

	private static final int WIDTH = 132;

	public WndTome(String name, int energy, int[] powers){
		super();
		//muitos poderes (Clérigo) vão em duas colunas com a tela deitada
		int cols = powers.length > 5 && PixelScene.landscape() ? 2 : 1;
		int w = cols == 2 ? 230 : WIDTH;

		RenderedTextBlock title = PixelScene.renderTextBlock(name + (energy < 0 ? "" : " - " + energy + "%"), 8);
		title.hardlight(TITLE_COLOR);
		title.setPos((w - title.width())/2, 2);
		add(title);

		RenderedTextBlock hint = PixelScene.renderTextBlock(Tr.t("Hold: what it does.  +  : add to the bar"), 5);
		hint.hardlight(0xAAAAAA);
		hint.setPos((w - hint.width())/2, title.bottom() + 2);
		add(hint);

		float top = hint.bottom() + 3;
		float bw = (w - (cols - 1)) / (float)cols;
		for (int n = 0; n < powers.length; n++){
			final int power = powers[n];
			RedButton btn = new RedButton(Fists.label(power), cols == 2 ? 6 : 7){
				@Override
				protected void onClick() {
					hide();
					onPick(power);
				}

				@Override
				protected boolean onLongClick() {
					GameScene.show(new WndMessage(Fists.title(power) + "\n\n" + Fists.describe(power)));
					return true;
				}
			};
			Asset icon = Fists.icon(power);
			if (icon != null) btn.icon(new Image(Asset.getAssetFilePath(icon)));
			if (!Fists.unlocked(power)) btn.alpha(0.4f);
			btn.setRect((n % cols) * (bw + 1), top + (n / cols) * 19, bw - 19, 18);
			add(btn);

			RedButton slot = new RedButton(PowerShortcut.find(Dungeon.hero, power) == null ? "+" : "-", 9){
				@Override
				protected void onClick() {
					if (PowerShortcut.find(Dungeon.hero, power) == null) PowerShortcut.add(Dungeon.hero, power);
					else PowerShortcut.remove(Dungeon.hero, power);
					text(PowerShortcut.find(Dungeon.hero, power) == null ? "+" : "-");
				}
			};
			if (!Fists.unlocked(power)) { slot.enable(false); slot.alpha(0.4f); }
			slot.setRect(btn.right() + 1, btn.top(), 18, 18);
			add(slot);
		}
		resize(w, (int)(top + ((powers.length + cols - 1) / cols) * 19));
	}

	protected void onPick(int power){}
}
