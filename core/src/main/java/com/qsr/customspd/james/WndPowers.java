package com.qsr.customspd.james;

import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Chrome;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.SPDSettings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.IconButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.IconTitle;
import com.qsr.customspd.windows.WndTitledMessage;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;

/**
 * Menu de poderes dos personagens novos (Lutador, Espectral, Invocador, Necromante), igual ao
 * do arco do Arqueiro e ao Livro Sagrado do Clérigo: um botão por poder, apagado até o nível
 * liberar. Em cima, um botão largo com a ação do próprio item. Toque usa, segure põe na barra.
 */
public class WndPowers extends Window {

	private static final int WIDTH = 120;
	private static final int BTN_SIZE = 20;
	private static final int PER_ROW = 3;

	/** a ação do item, no botão largo de cima */
	public interface Top {
		String label();
		void run(Hero hero);
	}

	public WndPowers(final Item bow, final Hero hero, final Top action){
		this(bow, hero, action, false);
	}

	public WndPowers(final Item bow, final Hero hero, final Top action, final boolean info){

		IconTitle title;
		if (!info) title = new IconTitle(new ItemSprite(bow), Messages.titleCase(bow.name()));
		else title = new IconTitle(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO)), Tr.t("What each power does"));
		title.setRect(0, 0, WIDTH - 18, 0); //o botão "i" fica no canto
		add(title);

		IconButton btnInfo = new IconButton(info ? new ItemSprite(bow) : new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO))){
			@Override
			protected void onClick() {
				GameScene.show(new WndPowers(bow, hero, action, !info));
				hide();
			}
		};
		btnInfo.setRect(WIDTH - 16, 0, 16, 16);
		add(btnInfo);

		Fists book = Fists.of(hero);
		String text;
		if (info) {
			text = Tr.t("Tap a power to see what it does. A new power unlocks by itself with each talent tier, without spending a point.");
		} else {
			text = (book == null || Cheats.charges() ? "" : Tr.t("Energy of the powers: _") + book.energy() + Tr.t("%_\nEvery hit you land restores energy. "))
					+ Tr.t("Hold a power to place it on the action button, in the right corner.");
		}
		RenderedTextBlock msg = PixelScene.renderTextBlock(text, 6);
		msg.maxWidth(WIDTH);
		msg.setPos(0, title.bottom() + 4);
		add(msg);

		int top = (int) msg.bottom() + 4;
		if (!info && action != null) {
			//a ação do próprio item: um botão largo em cima
			int size = 9;
			while (size > 6 && PixelScene.renderTextBlock(action.label(), size).width() > WIDTH - 26) size--;
			com.qsr.customspd.ui.RedButton shot = new com.qsr.customspd.ui.RedButton(action.label(), size) {
				@Override
				protected void onClick() {
					hide();
					action.run(hero);
				}
			};
			shot.icon(new ItemSprite(bow));
			shot.setRect(0, top, WIDTH, 18);
			add(shot);
			top += 18 + 4;
		}
		int[] powers = Fists.powersOf(hero.heroClass);
		if (powers == null) powers = new int[0];
		//linhas de até 3 botões; as formas da Metamorfa (Druida) ficam numa linha própria, embaixo
		java.util.ArrayList<int[]> rows = new java.util.ArrayList<>();
		for (int i = 0; i < powers.length; i += PER_ROW)
			rows.add(java.util.Arrays.copyOfRange(powers, i, Math.min(powers.length, i + PER_ROW)));
		int[] meta = MetaForm.powers(hero);
		if (meta.length > 0) rows.add(meta);
		for (int row = 0; row < rows.size(); row++){
			if (row > 0){
				top += BTN_SIZE + 2;
				ColorBlock sep = new ColorBlock(WIDTH, 1, 0xFF000000);
				sep.y = top;
				add(sep);
				top += 3;
			}
			int[] line = rows.get(row);
			int left = 2 + (WIDTH - line.length * (BTN_SIZE + 4)) / 2;
			for (int p : line){
				PowerButton btn = new PowerButton(p, hero, info);
				add(btn);
				btn.setRect(left, top, BTN_SIZE, BTN_SIZE);
				left += BTN_SIZE + 4;
			}
		}

		resize(WIDTH, top + BTN_SIZE);

		//no celular, a janela fica logo acima da barra, como a do Clérigo
		if (SPDSettings.interfaceSize() != 2){
			offset(0, (int) (GameScene.uiCamera.height / 2 - 30 - height / 2));
		}
	}

	private class PowerButton extends IconButton {

		private final int power;
		private final Hero hero;
		private final boolean info;
		private NinePatch bg;

		PowerButton(int power, Hero hero, boolean info){
			super(new Image(Asset.getAssetFilePath(Fists.icon(power))));
			this.power = power;
			this.hero = hero;
			this.info = info;
			if (!usable()) icon.alpha(0.3f);
			bg = Chrome.get(Chrome.Type.TOAST);
			addToBack(bg);
		}

		private boolean usable(){
			Fists book = Fists.of(hero);
			return Fists.unlocked(power) && book != null && book.canPay(power);
		}

		@Override
		protected void onPointerUp() {
			super.onPointerUp();
			if (!usable()) icon.alpha(0.3f);
		}

		@Override
		protected void layout() {
			super.layout();
			if (bg != null){
				bg.size(width, height);
				bg.x = x;
				bg.y = y;
			}
		}

		@Override
		protected void onClick() {
			//poder que ainda não liberou: o menu fica aberto e a janela diz quando libera
			if (info || !Fists.unlocked(power)){
				GameScene.show(new WndTitledMessage(new Image(Asset.getAssetFilePath(Fists.icon(power))),
						Fists.title(power), Fists.describe(hero, power)));
				return;
			}
			Fists book = Fists.of(hero);
			hide();
			if (book != null) book.choose(hero, power);
		}

		@Override
		protected boolean onLongClick() {
			if (!Fists.unlocked(power)) return false;
			hide();
			//como o Livro Sagrado: segurar deixa o poder no botão de ação do canto direito
			PowerCore core = PowerCore.of(hero);
			if (core != null) core.setQuick(power);
			return true;
		}

		@Override
		protected String hoverText() {
			return "_" + Fists.title(power) + "_";
		}
	}
}
