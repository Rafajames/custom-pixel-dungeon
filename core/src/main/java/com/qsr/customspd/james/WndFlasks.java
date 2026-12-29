package com.qsr.customspd.james;

import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.ScrollPane;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.IconTitle;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

/**
 * James 28/12: "informações sobre as poções, pra eu saber o tipo de ataque que eu quero fazer, independente da cor".
 * Lista de todas: primeiro as de atacar, depois as que ele só bebe. A cor de uma poção ainda desconhecida não aparece.
 */
public class WndFlasks extends Window {

	private static final int WIDTH = 124, LEFT = 20;

	private float y = 0;
	private final Component c = new Component();

	public WndFlasks(Hero hero) {
		IconTitle title = new IconTitle(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO)), Tr.t("What each potion does"));
		title.setRect(0, 0, WIDTH, 0);
		add(title);

		header(Tr.t("To attack"));
		row(new WildFlask.Sprite(), null, Tr.t("surprise flask"), WildFlask.about());
		for (int k = 0; k < Alchemist.KINDS; k++) if (Alchemist.throwable(k)) row(hero, k);
		for (int m = 0; m < Mixtures.COUNT; m++) if (Mixtures.thrown(m) && Mixtures.unlocked(hero, m)) mixture(m);
		header(Tr.t("Only to drink"));
		for (int k = 0; k < Alchemist.KINDS; k++) if (!Alchemist.throwable(k)) row(hero, k);
		for (int m = 0; m < Mixtures.COUNT; m++) if (!Mixtures.thrown(m) && Mixtures.unlocked(hero, m)) mixture(m);
		c.setSize(WIDTH, y);

		float top = title.bottom() + 3;
		int height = (int) Math.min(top + y, PixelScene.uiCamera.height - 40);
		resize(WIDTH, height);
		ScrollPane list = new ScrollPane(c);
		add(list);
		list.setRect(0, top, WIDTH, height - top);
		list.scrollTo(0, 0);
	}

	private void mixture(int mix) {
		row(new ItemSprite(new Mixtures.Flask(mix)), null, Mixtures.name(mix), Mixtures.about(mix));
	}

	private void row(Hero hero, int kind) {
		Potion p = Alchemist.potion(kind);
		boolean known = p.isKnown();
		row(known ? new ItemSprite(p) : new ItemSprite(GeneralAsset.POTION_HOLDER, null), symbol(kind),
				Messages.get(p, "name") + (known ? "" : " " + Tr.t("(not found yet)")), WndAlembic.about(hero, kind));
	}

	/** o desenho pequeno que diz o efeito, o mesmo que o jogo põe nas poções identificadas */
	static Image symbol(int kind) {
		return new Image(Asset.getAssetFilePath(Alchemist.potion(kind).icon));
	}

	private void header(String text) {
		RenderedTextBlock t = PixelScene.renderTextBlock(text, 8);
		t.hardlight(TITLE_COLOR);
		t.setPos((WIDTH - t.width()) / 2f, y + 3);
		PixelScene.align(t);
		c.add(t);
		y = t.bottom() + 3;
	}

	private void row(ItemSprite sprite, Image symbol, String name, String text) {
		ColorBlock line = new ColorBlock(WIDTH, 1, 0xFF222222);
		line.y = y;
		c.add(line);
		sprite.x = (LEFT - 2 - sprite.width()) / 2f;
		sprite.y = y + 3;
		PixelScene.align(sprite);
		c.add(sprite);
		float x = LEFT;
		if (symbol != null) {
			symbol.x = x;
			symbol.y = y + 3;
			PixelScene.align(symbol);
			c.add(symbol);
			x += symbol.width() + 2;
		}
		RenderedTextBlock n = PixelScene.renderTextBlock(Messages.titleCase(name), 7);
		n.maxWidth((int) (WIDTH - x - 4));
		n.setPos(x, y + 3);
		PixelScene.align(n);
		c.add(n);
		RenderedTextBlock t = PixelScene.renderTextBlock(text, 6);
		t.maxWidth(WIDTH - LEFT - 4);
		t.setPos(LEFT, n.bottom() + 2);
		PixelScene.align(t);
		c.add(t);
		y = Math.max(t.bottom(), sprite.y + sprite.height()) + 4;
	}
}
