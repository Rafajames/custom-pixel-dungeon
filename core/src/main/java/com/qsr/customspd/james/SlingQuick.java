package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.PixelScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.ui.ActionIndicator;
import com.qsr.customspd.ui.QuickSlotButton;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Visual;
import com.watabou.utils.Bundle;

/**
 * James 22/12: a munição "pré-selecionada" do estilingue, como o feitiço rápido do Livro Sagrado do Clérigo.
 * Segurar uma munição no menu do estilingue deixa ela no botão de ação do canto direito; um toque nele
 * atira no último alvo ou no inimigo mais perto. Segurar a mesma de novo tira. Não aparece na tela.
 */
public class SlingQuick extends Buff implements ActionIndicator.Action {

	private static final String AMMO = "ammo";

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	/** a classe da munição no botão (a pedrinha também vale); null = nenhuma */
	private Class<? extends Item> ammo = null;
	private int shown = -1;

	public static SlingQuick of(Hero hero) {
		return Buff.affect(hero, SlingQuick.class);
	}

	public boolean hasAmmo() {
		return ammo != null;
	}

	public boolean holds(Item item) {
		return item != null && item.getClass() == ammo;
	}

	/** segurar uma munição no menu: põe no botão de ação; segurar a mesma de novo tira */
	public void set(Item item) {
		if (holds(item)) {
			drop();
			GLog.i(item.name() + Tr.t(" was removed from the action button."));
		} else {
			ammo = item.getClass();
			shown = -1;
			ActionIndicator.setAction(this);
			GLog.p(item.name() + Tr.t(" is on the action button, in the right corner."));
		}
	}

	private void drop() {
		ammo = null;
		ActionIndicator.clearAction(this);
		//o poder que estava no botão antes volta para ele
		PowerCore core = PowerCore.of((Hero) target);
		if (core != null && core.quick >= 0) ActionIndicator.setAction(core);
		ActionIndicator.refresh();
	}

	private boolean pebble() {
		return ammo == Slingshot.Pebble.class;
	}

	private Slingshot sling() {
		return target instanceof Hero ? ((Hero) target).belongings.getItem(Slingshot.class) : null;
	}

	/** a munição da mochila; para a pedrinha, uma pedrinha nova (ela não acaba) */
	private Item item() {
		Slingshot sling = sling();
		if (ammo == null || sling == null) return null;
		if (pebble()) return sling.new Pebble();
		return ((Hero) target).belongings.getItem(ammo);
	}

	private int count() {
		Item i = pebble() ? null : item();
		return i == null ? 0 : i.quantity();
	}

	@Override
	public boolean attachTo(Char target) {
		if (super.attachTo(target)) {
			if (ammo != null) ActionIndicator.setAction(this);
			return true;
		}
		return false;
	}

	@Override
	public boolean act() {
		//o número no botão acompanha a mochila; quando a munição acaba, o botão sai
		if (ammo != null && !pebble()) {
			int n = count();
			if (n == 0) {
				drop();
			} else if (n != shown && ActionIndicator.action == this) {
				shown = n;
				ActionIndicator.refresh();
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public String actionName() {
		Item i = item();
		return i != null ? i.name() : Tr.t("slingshot");
	}

	@Override
	public Visual primaryVisual() {
		Item i = item();
		return i != null ? new ItemSprite(i) : new ItemSprite(new Slingshot());
	}

	@Override
	public Visual secondaryVisual() {
		if (pebble()) return null;
		BitmapText txt = new BitmapText(PixelScene.pixelFont);
		shown = count();
		txt.text(Integer.toString(shown));
		txt.measure();
		return txt;
	}

	@Override
	public int indicatorColor() {
		return 0x2E5A14;
	}

	@Override
	public void doAction() {
		Hero hero = (Hero) target;
		Slingshot sling = sling();
		Item item = item();
		if (hero == null || sling == null) return;
		if (item == null) {
			GLog.w(Tr.t("You have no more of that ammo."));
			drop();
			return;
		}
		if (pebble()) sling.execute(hero, Slingshot.AC_SHOOT);
		else Druid.aim(hero, item);
		//como o Livro Sagrado: mira sozinho no último alvo ou no inimigo mais perto
		if (GameScene.isCellSelecting()) {
			Char enemy = bestTarget(hero);
			if (enemy != null) {
				int cell = QuickSlotButton.autoAim(enemy, sling);
				GameScene.handleCell(cell != -1 ? cell : enemy.pos);
			}
		}
		if (count() == 0 && !pebble()) drop();
		else ActionIndicator.refresh();
	}

	/** o último alvo se ainda servir; senão o inimigo visível mais perto, dentro do alcance do estilingue */
	static Char bestTarget(Hero hero) {
		Char best = null;
		int bestDistance = Integer.MAX_VALUE;
		int range = Slingshot.range(hero);
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.alignment != Char.Alignment.ENEMY || !mob.isAlive() || mob.invisible > 0
					|| !Dungeon.level.heroFOV[mob.pos]) continue;
			int distance = Dungeon.level.distance(hero.pos, mob.pos);
			if (distance > range) continue;
			if (mob == QuickSlotButton.lastTarget) distance = -1;
			if (distance < bestDistance) {
				best = mob;
				bestDistance = distance;
			}
		}
		return best;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (ammo != null) bundle.put(AMMO, ammo);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		ammo = bundle.contains(AMMO) ? (Class<? extends Item>) bundle.getClass(AMMO) : null;
	}
}
