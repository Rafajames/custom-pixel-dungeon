package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/** Uma vez por arma: o dano mínimo passa a ser pelo menos metade do máximo. */
public class SharpenRune extends Item {

	private static final String AC_SHARPEN = "SHARPEN";

	{
		image = GeneralAsset.JAMES_SHARPEN_RUNE;
		stackable = true;
		defaultAction = AC_SHARPEN;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override public String name() { return Tr.t("Sharpening Rune"); }
	@Override public String desc() { return Tr.t("Sharpens a melee weapon: its minimum damage becomes half of the maximum. Only once per weapon."); }
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public String actionName(String action, Hero hero) {
		return AC_SHARPEN.equals(action) ? Tr.t("SHARPEN") : super.actionName(action, hero);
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
				return item instanceof MeleeWeapon && !((MeleeWeapon) item).sharpened;
			}
			@Override public void onSelect(Item item) {
				if (item == null) return;
				((MeleeWeapon) item).sharpened = true;
				SharpenRune.this.detach(hero.belongings.backpack);
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				hero.sprite.operate(hero.pos);
				GLog.p(item.name() + Tr.t(" was sharpened!"));
				updateQuickslot();
				hero.spendAndNext(1f);
			}
		});
	}
}
