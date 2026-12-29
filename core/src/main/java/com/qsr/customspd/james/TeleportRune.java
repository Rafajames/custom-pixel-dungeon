package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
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
	private static final int START = 3, LIMIT = 10;
	/** turnos por carga; era 60 até 26/12 (James: "demora mais a ser recarregada, porque ela é muito roubada") */
	public static final float RECHARGE = 300f;

	private int charges = START, max = START, used = 0;
	private float partial = 0;

	@Override
	public boolean collect(com.qsr.customspd.items.bags.Bag container) {
		if (!super.collect(container)) return false;
		if (container.owner instanceof Hero) com.qsr.customspd.actors.buffs.Buff.affect(container.owner, Recharge.class);
		return true;
	}

	/** leva o herói até a casa e gasta a carga (nada se as cargas forem infinitas) */
	public void teleport(Hero hero, int cell) {
		Fx.vortex(hero.pos, 0x66CCFF, 1f);
		ScrollOfTeleportation.appear(hero, cell);
		Dungeon.level.occupyCell(hero);
		Dungeon.observe();
		GameScene.updateFog();
		if (!Cheats.charges()) charges--;
		if (++used >= 5 && max < LIMIT) {
			used = 0;
			max++;
			charges++;
			GLog.p(Tr.t("The rune now holds ") + max + Tr.t(" charges."));
		}
		updateQuickslot();
	}

	/** runa cheia, com as 10 cargas: leva a uma vila aberta, só de ida, e gasta todas */
	public void toTown(Hero hero, int town) {
		if (!full() || !WndRuneTown.towns().contains(town)) return;
		if (!Cheats.charges()) charges = 0;
		updateQuickslot();
		Portal.travel(Towns.KEYS[town]);
	}

	public boolean full() { return charges >= LIMIT; }

	public int charges() { return charges; }

	/** cargas infinitas: enche a runa; devolve true se mudou */
	public boolean cheatRefill() {
		if (charges >= max) return false;
		charges = max;
		return true;
	}

	@Override public String status() { return charges + "/" + max; }

	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("charges", charges);
		bundle.put("max", max);
		bundle.put("used", used);
		bundle.put("partial", partial);
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains("max")) {
			charges = bundle.getInt("charges");
			max = bundle.getInt("max");
			used = bundle.getInt("used");
			partial = bundle.getFloat("partial");
		}
	}

	public static class Recharge extends com.qsr.customspd.actors.buffs.Buff {
		{ revivePersists = true; }
		@Override
		public boolean act() {
			if (target instanceof Hero) {
				TeleportRune rune = ((Hero) target).belongings.getItem(TeleportRune.class);
				if (rune != null && rune.charges < rune.max) {
					rune.partial += com.qsr.customspd.items.rings.RingOfEnergy.artifactChargeMultiplier(target) / RECHARGE;
					if (rune.partial >= 1) {
						rune.partial = 0;
						rune.charges++;
						Item.updateQuickslot();
					}
				}
			}
			spend(TICK);
			return true;
		}
	}

	{
		image = GeneralAsset.JAMES_RUNE;
		defaultAction = AC_USE;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override public String name() { return Tr.t("teleport rune"); }
	@Override public String desc() { return Tr.t("Tap it and choose any place you already know. Each teleport spends 1 charge, which slowly returns over time. With all 10 charges, it can also take you to a town you have already opened, one way, spending them all.\n\nCharges: ") + charges + Tr.t(" of ") + max + Tr.t(". The more it is used, the more charges it holds (up to ") + LIMIT + ")."; }
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xFFFFFF, 3f); }
	@Override public String actionName(String action, Hero hero) {
		return AC_USE.equals(action) ? Tr.t("TELEPORT") : super.actionName(action, hero);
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
		if (charges <= 0) {
			GLog.w(Tr.t("The rune is out of charges."));
			return;
		}
		if (full() && !Sim.on() && !WndRuneTown.towns().isEmpty()) GameScene.show(new WndRuneTown(this, hero));
		else choosePlace(hero);
	}

	void choosePlace(final Hero hero) {
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				boolean known = Dungeon.level.visited[cell] || Dungeon.level.mapped[cell];
				if (!known || !Dungeon.level.passable[cell] || Actor.findChar(cell) != null){
					GLog.w(Tr.t("Choose a free spot that you already know."));
					return;
				}
				teleport(hero, cell);
				hero.spendAndNext(1f);
			}

			@Override
			public String prompt() {
				return Tr.t("Teleport where?");
			}
		});
	}
}
