package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.ui.RenderedTextBlock;
import com.qsr.customspd.ui.Window;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;

/** Tela da Cópia do Pacto: o herói escolhe a arma, a armadura e a postura dela. */
public class WndPactCopy extends Window {

	private static final int WIDTH = 132;
	private static final int BTN_H = 18;

	private final PactCopy copy;

	public WndPactCopy(PactCopy copy) {
		super();
		this.copy = copy;

		RenderedTextBlock title = PixelScene.renderTextBlock(Tr.t("Pact Copy"), 8);
		title.hardlight(TITLE_COLOR);
		title.setPos((WIDTH - title.width()) / 2, 2);
		add(title);

		String info = Tr.t("Weapon: ") + (copy.weapon() != null ? copy.weapon().name() : Tr.t("none")) + "\n"
				+ Tr.t("Armor: ") + (copy.armor() != null ? copy.armor().name() : Tr.t("none")) + "\n"
				+ Tr.t("Wand: ") + (copy.wand() != null ? copy.wand().name() + " " + copy.wandCharges() + "/" + copy.wand().maxCharges : Tr.t("none")) + "\n"
				+ Tr.t("Posture: ") + postureName(copy.posture());
		RenderedTextBlock text = PixelScene.renderTextBlock(info, 6);
		text.maxWidth(WIDTH - 4);
		text.setPos(2, title.bottom() + 4);
		add(text);

		float top = text.bottom() + 4;
		top = button(Tr.t("Give a weapon"), top, new Runnable() {
			@Override public void run() { pickWeapon(); }
		});
		top = button(Tr.t("Give an armor"), top, new Runnable() {
			@Override public void run() { pickArmor(); }
		});
		top = button(Tr.t("Give a wand"), top, new Runnable() {
			@Override public void run() { pickWand(); }
		});
		for (final PactCopy.Posture p : PactCopy.Posture.values()) {
			String label = (p == copy.posture() ? "> " : "") + postureName(p);
			top = button(label, top, new Runnable() {
				@Override public void run() {
					copy.setPosture(p);
					GLog.i(Tr.t("Your copy is now: %s."), postureName(p));
					hide();
				}
			});
		}
		resize(WIDTH, (int) top + 2);
	}

	private float button(String label, float top, final Runnable action) {
		RedButton btn = new RedButton(label, 6) {
			@Override
			protected void onClick() {
				action.run();
			}
		};
		btn.setRect(0, top, WIDTH, BTN_H);
		add(btn);
		return btn.bottom() + 2;
	}

	static String postureName(PactCopy.Posture p) {
		switch (p) {
			case ATTACK: return Tr.t("Attack");
			case DEFENSE: return Tr.t("Defend");
			default: return Tr.t("Explore");
		}
	}

	private void pickWeapon() {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Give your copy a weapon"); }
			@Override public boolean itemSelectable(Item item) {
				return item instanceof MeleeWeapon && !(item.cursed && item.cursedKnown);
			}
			@Override public void onSelect(Item item) {
				if (item == null) return;
				item.detach(Dungeon.hero.belongings.backpack);
				copy.equip((MeleeWeapon) item);
				GLog.i(Tr.t("Your copy equipped: %s."), item.name());
			}
		});
		hide();
	}

	private void pickWand() {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Give your copy a wand"); }
			@Override public boolean itemSelectable(Item item) {
				return item instanceof DamageWand && !(item.cursed && item.cursedKnown);
			}
			@Override public void onSelect(Item item) {
				if (item == null) return;
				item.detach(Dungeon.hero.belongings.backpack);
				copy.equip((DamageWand) item);
				GLog.i(Tr.t("Your copy got a wand: %s."), item.name());
			}
		});
		hide();
	}

	private void pickArmor() {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Give your copy an armor"); }
			@Override public boolean itemSelectable(Item item) {
				return item instanceof Armor && !(item.cursed && item.cursedKnown);
			}
			@Override public void onSelect(Item item) {
				if (item == null) return;
				item.detach(Dungeon.hero.belongings.backpack);
				copy.equip((Armor) item);
				GLog.i(Tr.t("Your copy put on: %s."), item.name());
			}
		});
		hide();
	}
}
