package com.qsr.customspd.james;

import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.messages.Messages;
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
 * James 28/12: segurar um frasco no menu do alambique deixa ele no botão de ação, como as sementes da Druida (SlingQuick).
 * Um toque joga no último alvo ou no inimigo mais perto (ou bebe, se a poção é só dele). Quando o frasco acaba, o
 * botão passa para o frasco surpresa, que não acaba.
 */
public class FlaskQuick extends Buff implements ActionIndicator.Action {

	/** o que está no botão: um tipo de poção (0 a 11), o frasco surpresa ou uma mistura */
	public static final int NONE = -1, WILD = 100, MIX = 200;

	private static final String HELD = "held";

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	private int held = NONE;
	private int shown = -1;

	public static FlaskQuick of(Hero hero) {
		return Buff.affect(hero, FlaskQuick.class);
	}

	public boolean active() {
		return held != NONE;
	}

	public boolean holds(int what) {
		return held == what;
	}

	/** segurar no menu põe no botão; segurar o mesmo de novo tira */
	public void set(int what) {
		if (held == what) {
			String name = label();
			held = NONE;
			ActionIndicator.clearAction(this);
			PowerCore core = PowerCore.of((Hero) target);
			if (core != null && core.quick >= 0) ActionIndicator.setAction(core);
			ActionIndicator.refresh();
			GLog.i(name + Tr.t(" was removed from the action button."));
		} else {
			put(what);
			ActionIndicator.setAction(this);
			GLog.p(label() + Tr.t(" is on the action button, in the right corner."));
		}
	}

	private void put(int what) {
		held = what;
		shown = -1;
	}

	private Alembic alembic() {
		return target instanceof Hero ? Alchemist.alembic((Hero) target) : null;
	}

	private int count() {
		Alembic a = alembic();
		if (a == null) return 0;
		return held >= MIX ? Mixtures.count(a, held - MIX) : held == WILD ? a.wild() : a.count(held);
	}

	private Item item() {
		return held >= MIX ? new Mixtures.Flask(held - MIX) : Alchemist.potion(held);
	}

	private String label() {
		return Messages.titleCase(held == WILD ? Tr.t("surprise flask") : item().name());
	}

	@Override
	public boolean attachTo(Char target) {
		if (!super.attachTo(target)) return false;
		if (active()) ActionIndicator.setAction(this);
		return true;
	}

	@Override
	public boolean act() {
		sync();
		spend(TICK);
		return true;
	}

	/** o número no botão acompanha o alambique; vazio, fica o frasco surpresa */
	private void sync() {
		if (!active()) return;
		int n = count();
		if (n == 0 && held != WILD) put(WILD);
		if (n != shown && ActionIndicator.action == this) ActionIndicator.refresh();
		shown = n;
	}

	@Override
	public String actionName() {
		return active() ? label() : Tr.t("pocket alembic");
	}

	@Override
	public Visual primaryVisual() {
		return !active() || held == WILD ? new WildFlask.Sprite() : new ItemSprite(item());
	}

	@Override
	public Visual secondaryVisual() {
		if (!active()) return null;
		BitmapText txt = new BitmapText(PixelScene.pixelFont);
		txt.text(Integer.toString(count()));
		txt.measure();
		return txt;
	}

	@Override
	public int indicatorColor() {
		return 0x5A2E14;
	}

	@Override
	public void doAction() {
		Hero hero = (Hero) target;
		Alembic a = alembic();
		if (a == null || !active() || !hero.ready) return;
		if (count() == 0 && held != WILD) put(WILD);
		if (held == WILD) a.throwAcid(hero);
		else if (held >= MIX) Mixtures.use(a, hero, held - MIX);
		else if (Alchemist.throwable(held)) a.aim(hero, held);
		else a.drink(hero, held);
		if (GameScene.isCellSelecting()) {
			Char enemy = SlingQuick.bestTarget(hero, Alembic.RANGE + Tonic.reach(hero));
			if (enemy != null) {
				int cell = QuickSlotButton.autoAim(enemy, a);
				GameScene.handleCell(cell != -1 ? cell : enemy.pos);
			}
		}
		ActionIndicator.refresh();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(HELD, held);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		held = bundle.getInt(HELD);
	}
}
