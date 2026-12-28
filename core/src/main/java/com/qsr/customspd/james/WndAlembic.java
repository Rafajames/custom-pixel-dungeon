package com.qsr.customspd.james;

import com.qsr.customspd.Chrome;
import com.qsr.customspd.SPDSettings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.IconButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.windows.IconTitle;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.NinePatch;

import java.util.ArrayList;

/**
 * Menu do alambique, no molde do menu do estilingue: em cima os frascos prontos (e o ácido, que não acaba), no meio o
 * que dá para preparar com essência, embaixo os pares de sementes. Tocar num frasco abre o que ele faz.
 */
public class WndAlembic extends Window {

	private static final int WIDTH = 120, BTN = 20, GAP = 3, PER_ROW = 5;

	private final Alembic alembic;
	private final Hero hero;
	private float top;

	public WndAlembic(final Alembic alembic, final Hero hero) {
		this.alembic = alembic;
		this.hero = hero;
		if (WndBag.INSTANCE != null) WndBag.INSTANCE.hide();

		IconTitle title = new IconTitle(new ItemSprite(alembic), Messages.titleCase(alembic.name()));
		title.setRect(0, 0, WIDTH, 0);
		add(title);
		top = title.bottom() + 3;

		label(Tr.t("Flasks: _%1$d/%2$d_. Tap to use.", alembic.count(), Alembic.capacity(hero)));
		ArrayList<Slot> row = new ArrayList<>();
		row.add(new Slot(alembic.new Acid(), "") {
			@Override
			protected void onClick() {
				WndAlembic.this.hide();
				alembic.throwAcid(hero);
			}
		});
		for (int k = 0; k < Alchemist.KINDS; k++) {
			if (alembic.count(k) == 0) continue;
			final int kind = k;
			row.add(new Slot(Alchemist.potion(k), Integer.toString(alembic.count(k))) {
				@Override
				protected void onClick() {
					WndAlembic.this.hide();
					choose(kind);
				}
			});
		}
		rows(row);

		label(Tr.t("Essence: _%1$d/%2$d_. Tap to brew.", alembic.essence, Alembic.MAX));
		row = new ArrayList<>();
		for (int k = 0; k < Alchemist.KINDS; k++) {
			if (!Alembic.brewable(k)) continue;
			final int kind = k;
			Slot s = new Slot(Alchemist.potion(k), Integer.toString(Alembic.cost(hero, k))) {
				@Override
				protected void onClick() {
					if (alembic.brew(hero, kind)) WndAlembic.this.hide();
				}
			};
			if (alembic.essence < Alembic.cost(hero, k)) s.dim();
			row.add(s);
		}
		rows(row);

		//Mistura Instável: as liberadas; as que não têm os dois frascos ficam apagadas
		row = new ArrayList<>();
		for (int m = 0; m < Mixtures.COUNT; m++) {
			if (!Mixtures.unlocked(hero, m)) continue;
			final int mix = m;
			Slot s = new Slot(new Mixtures.Flask(m), "") {
				@Override
				protected void onClick() {
					WndAlembic.this.hide();
					mixture(mix);
				}
			};
			if (!Mixtures.ready(alembic, m)) s.dim();
			row.add(s);
		}
		if (!row.isEmpty()) {
			label(Tr.t("Mixtures: two flasks become one."));
			rows(row);
		}

		ArrayList<Plant.Seed> pairs = Alembic.pairs(hero);
		if (!pairs.isEmpty()) {
			label(Tr.t("Two equal seeds become a potion."));
			row = new ArrayList<>();
			for (final Plant.Seed seed : pairs) row.add(new Slot(seed, "2") {
				@Override
				protected void onClick() {
					WndAlembic.this.hide();
					Alembic.distill(hero, seed);
				}
			});
			rows(row);
		}

		ArrayList<MeleeWeapon> heavy = Melting.inBag(hero);
		if (!heavy.isEmpty()) {
			label(Tr.t("Heavy weapons melt into essence."));
			row = new ArrayList<>();
			for (final MeleeWeapon w : heavy) row.add(new Slot(w, "+" + Melting.shown(w)) {
				@Override
				protected void onClick() {
					WndAlembic.this.hide();
					Melting.ask(hero, w);
				}
			});
			rows(row);
		}

		resize(WIDTH, (int) top);
		if (SPDSettings.interfaceSize() != 2) offset(0, (int) (GameScene.uiCamera.height / 2 - 30 - height / 2));
	}

	/** diz o que o frasco faz; só as poções de ataque têm a opção de jogar */
	public void choose(final int kind) {
		Potion p = Alchemist.potion(kind);
		boolean both = Alchemist.throwable(kind);
		String text = "_" + Tr.t("Drink: ") + "_" + (Tonic.ready(hero, kind) ? Tonic.about(kind) : Tr.t("Needs the talent Manifest Element."));
		if (both) text += "\n\n_" + Tr.t("Throw: ") + "_" + aboutThrow(kind);
		final ArrayList<Integer> partners = both && hero.subClass == com.qsr.customspd.actors.hero.HeroSubClass.MIXER ? alembic.partners(kind) : new ArrayList<Integer>();
		String[] options = !both ? new String[]{Tr.t("Drink")} : partners.isEmpty() ? new String[]{Tr.t("Drink"), Tr.t("Throw")}
				: new String[]{Tr.t("Drink"), Tr.t("Throw"), Tr.t("Throw two at once")};
		GameScene.show(new WndOptions(new ItemSprite(p), Messages.titleCase(p.name()), text, options) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) alembic.drink(hero, kind);
				else if (index == 1) alembic.aim(hero, kind);
				else if (index == 2) chooseSecond(kind, partners);
			}
		});
	}

	/** Mestre das Misturas: o frasco que vai junto */
	public void chooseSecond(final int kind, final ArrayList<Integer> partners) {
		Potion p = Alchemist.potion(kind);
		String[] options = new String[partners.size()];
		for (int i = 0; i < options.length; i++) options[i] = Messages.titleCase(Alchemist.potion(partners.get(i)).name());
		GameScene.show(new WndOptions(new ItemSprite(p), Messages.titleCase(p.name()), Tr.t("Throw it together with:"), options) {
			@Override
			protected void onSelect(int index) {
				alembic.aimTwo(hero, kind, partners.get(index));
			}
		});
	}

	public void mixture(final int mix) {
		boolean ready = Mixtures.ready(alembic, mix);
		String[] options = ready ? new String[]{Mixtures.thrown(mix) ? Tr.t("Throw") : Tr.t("Drink")} : new String[]{Tr.t("The flasks are missing")};
		GameScene.show(new WndOptions(new ItemSprite(new Mixtures.Flask(mix)), Messages.titleCase(Mixtures.name(mix)), Mixtures.about(mix), options) {
			@Override
			protected void onSelect(int index) {
				Mixtures.use(alembic, hero, mix);
			}
		});
	}

	private static String aboutThrow(int kind) {
		switch (kind) {
			case Alchemist.FIRE: return Tr.t("An explosion that leaves the ground in flames.");
			case Alchemist.FROST: return Tr.t("Freezes the whole group.");
			case Alchemist.TOXIC: return Tr.t("A bigger, stronger toxic cloud.");
			case Alchemist.PARALYTIC: return Tr.t("Paralyzes everyone in the cloud.");
			default: return Tr.t("Lifts and drops enemies: it hurts and leaves them dizzy.");
		}
	}

	private void label(String text) {
		RenderedTextBlock t = PixelScene.renderTextBlock(text, 6);
		t.maxWidth(WIDTH);
		t.setPos(0, top);
		add(t);
		top = t.bottom() + 2;
	}

	private void rows(ArrayList<Slot> list) {
		for (int i = 0; i < list.size(); i++) {
			int inRow = Math.min(PER_ROW, list.size() - i / PER_ROW * PER_ROW);
			float left = (WIDTH - inRow * BTN - (inRow - 1) * GAP) / 2f;
			add(list.get(i));
			list.get(i).setRect(left + i % PER_ROW * (BTN + GAP), top, BTN, BTN);
			if (i % PER_ROW == PER_ROW - 1 || i == list.size() - 1) top += BTN + GAP;
		}
		top += 1;
	}

	private abstract static class Slot extends IconButton {

		private final NinePatch bg;
		private final BitmapText count;
		private final String label;

		Slot(Item item, String text) {
			super(new ItemSprite(item));
			label = item.name();
			bg = Chrome.get(Chrome.Type.TOAST);
			addToBack(bg);
			count = new BitmapText(text, PixelScene.pixelFont);
			count.measure();
			add(count);
		}

		void dim() {
			icon.alpha(0.35f);
		}

		@Override
		protected void layout() {
			super.layout();
			if (bg == null || count == null) return;
			bg.size(width, height);
			bg.x = x;
			bg.y = y;
			count.x = x + width - count.width() - 1;
			count.y = y + height - count.baseLine() - 1;
			PixelScene.align(count);
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(label);
		}
	}
}
