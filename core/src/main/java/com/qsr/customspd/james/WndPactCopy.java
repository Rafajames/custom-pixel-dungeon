package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Belongings;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.EquipableItem;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.IconTitle;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndBlacksmith;
import com.qsr.customspd.windows.WndOptions;

/**
 * Equipamento das Cópias do Pacto: o mesmo menu do Fantasminha (WndGhostHero, na Rosa Seca), com um botão de postura.
 * No quadro da arma cabe uma arma OU uma varinha (James, 24/12). O Doppelgänger tem um par de quadros por cópia.
 */
public class WndPactCopy extends Window {

	private static final int BTN_SIZE = 32;
	private static final float GAP = 2;
	private static final float BTN_GAP = 12;
	private static final int WIDTH = 116;
	private static final int POSTURE_H = 16;

	private final Hero hero;

	public WndPactCopy(Item bell, Hero hero) {
		super();
		this.hero = hero;
		int copies = PactGear.slots(hero);

		IconTitle titlebar = new IconTitle();
		titlebar.icon(new ItemSprite(bell));
		titlebar.label(copies > 1 ? Tr.t("Equipment of the copies") : Tr.t("Copy's equipment"));
		titlebar.setRect(0, 0, WIDTH, 0);
		add(titlebar);

		RenderedTextBlock message = PixelScene.renderTextBlock(
				Tr.t("A wand goes in the place of the weapon. The copy can use items requiring up to ") + "_" + hero.STR() + "_" + Tr.t(" strength."), 6);
		message.maxWidth(WIDTH);
		message.setPos(0, titlebar.bottom() + GAP);
		add(message);

		float y = message.bottom() + GAP;
		for (int i = 0; i < copies; i++) y = row(PactGear.of(hero, i), y) + 2 * GAP;
		resize(WIDTH, (int) (y - GAP));
	}

	/** os dois quadros e a postura de uma cópia; devolve onde a linha termina */
	private float row(final PactGear.Build gear, float y) {
		Slot weapon = new Slot(GeneralAsset.WEAPON_HOLDER, Tr.t("Select a weapon or a wand")) {
			@Override Item current() { return gear.weapon != null ? gear.weapon : gear.wand; }
			@Override boolean fits(Item item) { return item instanceof MeleeWeapon || item instanceof Wand; }
			@Override void set(Item item) {
				if (item instanceof DamageWand) gear.wand((DamageWand) item);
				else gear.weapon((MeleeWeapon) item);
			}
		};
		weapon.setRect((WIDTH - BTN_GAP) / 2 - BTN_SIZE, y, BTN_SIZE, BTN_SIZE);
		weapon.refresh();
		add(weapon);

		Slot armor = new Slot(GeneralAsset.ARMOR_HOLDER, Tr.t("Select an armor")) {
			@Override Item current() { return gear.armor; }
			@Override boolean fits(Item item) { return item instanceof Armor; }
			@Override void set(Item item) { gear.armor((Armor) item); }
		};
		armor.setRect(weapon.right() + BTN_GAP, y, BTN_SIZE, BTN_SIZE);
		armor.refresh();
		add(armor);

		RedButton posture = new RedButton(postureLabel(gear), 7) {
			@Override
			protected void onClick() {
				final RedButton self = this;
				GameScene.show(new WndOptions(Tr.t("Posture"),
						Tr.t("_Attack:_ walks with you and fights everything it sees.\n_Defense:_ stays by your side and only fights what gets close.\n_Exploration:_ explores the floor on its own."),
						postureName(PactGear.Posture.ATTACK), postureName(PactGear.Posture.DEFENSE), postureName(PactGear.Posture.EXPLORE)) {
					@Override
					protected void onSelect(int index) {
						gear.posture(PactGear.Posture.values()[index]);
						self.text(postureLabel(gear));
					}
				});
			}
		};
		posture.setRect(weapon.left(), weapon.bottom() + GAP, armor.right() - weapon.left(), POSTURE_H);
		add(posture);
		return posture.bottom();
	}

	private static String postureLabel(PactGear.Build gear) {
		return postureName(gear.posture());
	}

	static String postureName(PactGear.Posture p) {
		switch (p) {
			case ATTACK: return Tr.t("Attack##postura");
			case DEFENSE: return Tr.t("Defense##postura");
			default: return Tr.t("Exploration##postura");
		}
	}

	/** por que a cópia não pode usar este item; null = pode. As mesmas regras do Fantasminha */
	public static String refuse(Item item, Hero hero) {
		if (item.unique || (item instanceof Armor && ((Armor) item).checkSeal() != null)) return Tr.t("The copy can't use unique items.");
		if (item instanceof Wand && !(item instanceof DamageWand)) return Tr.t("The copy can only use wands that deal damage.");
		if (!item.isIdentified()) return Tr.t("You don't know enough about that item.");
		if (item.cursed) return Tr.t("You can't give the copy cursed equipment.");
		int str = item instanceof MeleeWeapon ? ((MeleeWeapon) item).STRReq() : item instanceof Armor ? ((Armor) item).STRReq() : 0;
		if (str > hero.STR()) return Tr.t("The copy is not strong enough to use that.");
		return null;
	}

	/** um quadro: vazio, tocar escolhe da mochila; cheio, tocar devolve o item ao herói */
	private abstract class Slot extends WndBlacksmith.ItemButton {
		private final GeneralAsset holder;
		private final String prompt;

		Slot(GeneralAsset holder, String prompt) {
			this.holder = holder;
			this.prompt = prompt;
		}

		abstract Item current();
		abstract boolean fits(Item item);
		/** guarda o item, ou deixa vazio com null */
		abstract void set(Item item);

		void refresh() {
			item(current() != null ? current() : new WndBag.Placeholder(holder));
			for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy) ((PactCopy) m).dress();
		}

		@Override
		protected void onClick() {
			//com o herói ocupado o turno está andando: mexer na mochila agora perderia itens
			if (!hero.ready) return;
			Item old = current();
			if (old != null) {
				set(null);
				if (!old.collect(hero.belongings.backpack)) Dungeon.level.drop(old, hero.pos).sprite.drop();
				refresh();
				return;
			}
			GameScene.selectItem(new WndBag.ItemSelector() {
				@Override public String textPrompt() { return prompt; }
				@Override public Class<? extends Bag> preferredBag() { return Belongings.Backpack.class; }
				@Override public boolean itemSelectable(Item item) { return fits(item); }
				@Override public void onSelect(Item item) {
					if (item == null || !fits(item)) return;
					String why = refuse(item, hero);
					if (why != null) {
						GLog.w(why);
						hide();
						return;
					}
					if (item.isEquipped(hero)) {
						if (!((EquipableItem) item).doUnequip(hero, false, false)) return;
					} else {
						item = item.detach(hero.belongings.backpack);
					}
					set(item);
					refresh();
				}
			});
		}
	}
}
