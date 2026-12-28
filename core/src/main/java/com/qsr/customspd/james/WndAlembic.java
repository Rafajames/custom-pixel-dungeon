package com.qsr.customspd.james;

import com.qsr.customspd.Chrome;
import com.qsr.customspd.SPDSettings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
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
import com.qsr.customspd.windows.WndTitledMessage;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;

import java.util.ArrayList;

/**
 * Menu do alambique, no molde do menu do estilingue: em cima os frascos prontos (e o surpresa, que não acaba), no meio o
 * que dá para preparar com essência, embaixo os pares de sementes. Tocar num frasco abre o
 * que ele faz; segurar põe no botão de ação (FlaskQuick). O "i" abre a lista de todas as poções (WndFlasks).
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
		title.setRect(0, 0, WIDTH - 18, 0);
		add(title);
		IconButton info = new IconButton(new Image(Asset.getAssetFilePath(GeneralAsset.ICON_INFO))) {
			@Override
			protected void onClick() {
				GameScene.show(new WndFlasks(hero));
			}
		};
		info.setRect(WIDTH - 16, 0, 16, 16);
		add(info);
		top = title.bottom() + 3;

		label(Tr.t("Flasks: _%1$d/%2$d_. Tap to use. Hold to place it on the action button, in the right corner.", alembic.count(), Alembic.capacity(hero)));
		ArrayList<Slot> row = new ArrayList<>();
		row.add(new Slot(new WildFlask.Sprite(), Tr.t("surprise flask"), Integer.toString(alembic.wild()), FlaskQuick.WILD) {
			@Override
			protected void onClick() {
				WndAlembic.this.hide();
				alembic.throwAcid(hero);
			}
		});
		for (int k = 0; k < Alchemist.KINDS; k++) {
			if (alembic.count(k) == 0) continue;
			final int kind = k;
			row.add(new Slot(Alchemist.potion(k), Integer.toString(alembic.count(k)), k) {
				@Override
				protected void onClick() {
					WndAlembic.this.hide();
					choose(kind);
				}
			});
		}
		rows(row);

		label(Tr.t("Essence: _%1$d/%2$d_. Tap to brew. Hold to see what it does.", alembic.essence, Alembic.MAX));
		row = new ArrayList<>();
		//James (28/12): o frasco surpresa também se prepara com essência, até 5 prontos
		Slot wild = new Slot(new WildFlask.Sprite(), Tr.t("surprise flask"), Integer.toString(Alembic.WILD_COST), FlaskQuick.NONE) {
			@Override
			protected void onClick() {
				if (alembic.brewWild(hero)) WndAlembic.this.hide();
			}
		};
		if (alembic.essence < Alembic.WILD_COST || alembic.wild() >= Alembic.MAX_WILD) wild.dim();
		row.add(wild);
		for (int k = 0; k < Alchemist.KINDS; k++) {
			if (!Alembic.brewable(k)) continue;
			final int kind = k;
			Slot s = new Slot(Alchemist.potion(k), Integer.toString(Alembic.cost(hero, k))) {
				@Override
				protected void onClick() {
					if (alembic.brew(hero, kind)) WndAlembic.this.hide();
				}
				@Override
				protected boolean onLongClick() {
					Potion p = Alchemist.potion(kind);
					GameScene.show(new WndTitledMessage(new ItemSprite(p), Messages.titleCase(p.name()), about(hero, kind)));
					return true;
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
			Slot s = new Slot(new ItemSprite(new Mixtures.Flask(m)), Mixtures.name(m), "", Mixtures.ready(alembic, m) ? FlaskQuick.MIX + m : FlaskQuick.NONE) {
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
			label(Tr.t("Heavy weapons can melt into essence."));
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
		String text = about(hero, kind);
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

	/** o que a poção faz bebida e, se serve para atacar, jogada */
	static String about(Hero hero, int kind) {
		String drink = "_" + Tr.t("Drink: ") + "_" + (Tonic.ready(hero, kind) ? Tonic.about(kind) : Tr.t("Needs the talent Manifest Element."));
		return Alchemist.throwable(kind) ? "_" + Tr.t("Throw: ") + "_" + aboutThrow(kind) + "\n" + drink : drink;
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

	private abstract class Slot extends IconButton {

		private final NinePatch bg;
		private final BitmapText count;
		private final String label;
		private final int quick;
		private Image symbol;

		Slot(Item item, String text) {
			this(new ItemSprite(item), item.name(), text, FlaskQuick.NONE);
			symbol(Alchemist.kindOf(item));
		}

		Slot(Potion potion, String text, int kind) {
			this(new ItemSprite(potion), potion.name(), text, kind);
			symbol(kind);
		}

		/** quick: o que vai para o botão de ação quando segura */
		Slot(ItemSprite sprite, String name, String text, int quick) {
			super(sprite);
			label = name;
			this.quick = quick;
			bg = Chrome.get(Chrome.Type.TOAST);
			addToBack(bg);
			count = new BitmapText(text, PixelScene.pixelFont);
			count.measure();
			add(count);
			FlaskQuick q = hero.buff(FlaskQuick.class);
			if (q != null && quick != FlaskQuick.NONE && q.holds(quick)) bg.hardlight(1f, 0.85f, 0.35f);
		}

		/** o efeito num desenho pequeno, para não depender da cor da poção */
		private void symbol(int kind) {
			if (kind < 0) return;
			symbol = WndFlasks.symbol(kind);
			add(symbol);
		}

		@Override
		protected boolean onLongClick() {
			if (quick == FlaskQuick.NONE) return false;
			WndAlembic.this.hide();
			FlaskQuick.of(hero).set(quick);
			return true;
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
			if (symbol == null) return;
			symbol.x = x + 1;
			symbol.y = y + 1;
			PixelScene.align(symbol);
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(label);
		}
	}
}
