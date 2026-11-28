package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;

import java.util.ArrayList;

/** Runa que leva o herói a qualquer lugar já explorado. Todos os personagens têm. */
public class TeleportRune extends Item {

	private static final String AC_USE = "TELEPORT";

	{
		image = GeneralAsset.JAMES_RUNE;
		defaultAction = AC_USE;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override public String name() { return "Runa de Teleporte"; }
	@Override public String desc() { return "Toque nela e escolha qualquer lugar que você já conheça."; }
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0x44CCFF, 2f); }
	@Override public String actionName(String action, Hero hero) {
		return AC_USE.equals(action) ? "TELEPORTAR" : super.actionName(action, hero);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_USE.equals(action)) return;
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				boolean known = Dungeon.level.visited[cell] || Dungeon.level.mapped[cell];
				if (!known || !Dungeon.level.passable[cell] || Actor.findChar(cell) != null){
					GLog.w("Escolha um lugar livre que você já conheça.");
					return;
				}
				Fx.vortex(hero.pos, 0x66CCFF, 1f);
				ScrollOfTeleportation.appear(hero, cell);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();
				hero.spendAndNext(1f);
			}

			@Override
			public String prompt() {
				return "Teleportar para onde?";
			}
		});
	}
}
