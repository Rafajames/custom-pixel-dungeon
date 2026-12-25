package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/** Uma vez por arma: o dano mínimo passa a ser pelo menos metade do máximo. Vale também no arco, na besta e na magia do cajado (James, 24/12). */
public class SharpenRune extends Item {

	private static final String AC_SHARPEN = "SHARPEN";

	{
		image = GeneralAsset.JAMES_SHARPEN_RUNE;
		stackable = true;
		defaultAction = AC_SHARPEN;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override public String name() { return Tr.t("sharpening rune"); }
	@Override public String desc() { return Tr.t("Sharpens a melee weapon, a bow, a crossbow, a slingshot or a mage's staff: its minimum damage becomes half of the maximum. On a staff it also works on the magic of the wand inside. Only once per weapon."); }
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public String actionName(String action, Hero hero) {
		return AC_SHARPEN.equals(action) ? Tr.t("SHARPEN") : super.actionName(action, hero);
	}

	/** o que a runa pode afiar */
	public static boolean can(Item item) {
		return (item instanceof MeleeWeapon || item instanceof SpiritBow || item instanceof Slingshot) && !((Weapon) item).sharpened;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_SHARPEN);
		return actions;
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_SHARPEN.equals(action)) return;
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return Tr.t("Sharpen which weapon?"); }
			@Override public boolean itemSelectable(Item item) {
				return can(item);
			}
			@Override public void onSelect(Item item) {
				if (item == null) return;
				((Weapon) item).sharpened = true;
				if (item instanceof MagesStaff) ((MagesStaff) item).sharpenWand();
				SharpenRune.this.detach(hero.belongings.backpack);
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				hero.sprite.operate(hero.pos);
				GLog.p(item.name() + Tr.t(" received the Sharpening Rune!"));
				updateQuickslot();
				hero.spendAndNext(1f);
			}
		});
	}
}
