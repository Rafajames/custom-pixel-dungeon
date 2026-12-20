package com.qsr.customspd.james;

import com.qsr.customspd.Chrome;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.SPDSettings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.weapon.SpiritBow;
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
 * Menu de poderes do arco do Arqueiro, no mesmo jeito do Livro Sagrado do Clérigo
 * (WndClericSpells): um botão por poder, apagado até o arco liberar.
 * Toque usa, segure põe na barra, o "i" mostra o que cada um faz.
 */
public class WndBowPowers extends Window {

	private static final int WIDTH = 120;
	private static final int BTN_SIZE = 20;
	private static final int PER_ROW = 3;

	public WndBowPowers(final SpiritBow bow, final Hero hero){
		this(bow, hero, false);
	}

	public WndBowPowers(final SpiritBow bow, final Hero hero, final boolean info){

		IconTitle title;
		if (!info) title = new IconTitle(new ItemSprite(bow), "Poderes da Besta");
		else title = new IconTitle(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO)), "O que cada poder faz");
		title.setRect(0, 0, WIDTH, 0);
		add(title);

		IconButton btnInfo = new IconButton(info ? new ItemSprite(bow) : new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO))){
			@Override
			protected void onClick() {
				GameScene.show(new WndBowPowers(bow, hero, !info));
				hide();
			}
		};
		btnInfo.setRect(WIDTH - 16, 0, 16, 16);
		add(btnInfo);

		Fists book = Fists.of(hero);
		String text;
		if (info) {
			text = "Toque num poder para ver o que ele faz. A besta libera um poder novo a cada faixa de talento.";
		} else {
			Treasure.Quiver q = Arrows.quiver(hero);
			text = "Virotes na aljava: _" + Arrows.count(hero) + (q == null ? "" : "/" + q.capacity()) + "_"
					+ (book == null || Cheats.charges() ? "" : "   Energia: _" + book.energy() + "%_")
					+ "\nCada poder gasta um virote da aljava; o tiro comum não gasta. Segure um poder para deixá-lo no botão de ação, no canto direito.";
		}
		RenderedTextBlock msg = PixelScene.renderTextBlock(text, 6);
		msg.maxWidth(WIDTH);
		msg.setPos(0, title.bottom() + 4);
		add(msg);

		int top = (int) msg.bottom() + 4;
		if (!info) {
			//tiro comum: um botão largo em cima, não gasta flecha
			final SpiritBow b = bow;
			com.qsr.customspd.ui.RedButton shot = new com.qsr.customspd.ui.RedButton("Tiro comum") {
				@Override
				protected void onClick() {
					hide();
					b.execute(hero, SpiritBow.AC_SHOOT);
				}
			};
			shot.icon(new ItemSprite(b));
			shot.setRect(0, top, WIDTH, 18);
			add(shot);
			top += 18 + 4;
		}
		int[] powers = ArcaneBow.POWERS;
		//poder da subclasse (Sentinela ou Artífice) numa linha própria, embaixo
		int sub = Besteiro.subPower(hero);
		if (sub >= 0){
			powers = java.util.Arrays.copyOf(powers, powers.length + 1);
			powers[powers.length - 1] = sub;
		}
		for (int row = 0; row * PER_ROW < powers.length; row++){
			if (row > 0){
				top += BTN_SIZE + 2;
				ColorBlock sep = new ColorBlock(WIDTH, 1, 0xFF000000);
				sep.y = top;
				add(sep);
				top += 3;
			}
			int n = Math.min(PER_ROW, powers.length - row * PER_ROW);
			int left = 2 + (WIDTH - n * (BTN_SIZE + 4)) / 2;
			for (int i = 0; i < n; i++){
				PowerButton btn = new PowerButton(powers[row * PER_ROW + i], hero, info);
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
			if (info){
				GameScene.show(new WndTitledMessage(new Image(Asset.getAssetFilePath(Fists.icon(power))),
						Fists.title(power), Fists.describe(power)));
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
