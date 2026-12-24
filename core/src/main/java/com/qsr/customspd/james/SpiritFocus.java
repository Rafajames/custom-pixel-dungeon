package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.ActionIndicator;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.ui.QuickSlotButton;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Bundle;

import kotlin.Pair;

/**
 * Tiro Espiritual, o especial da Caçadora (James, 23/12): a cada SHOTS flechas do arco que acertam um inimigo, o botão
 * de ação acende. O tiro nunca erra e dá POWER vezes o dano da flecha. Usar zera a conta.
 */
public class SpiritFocus extends Buff implements ActionIndicator.Action {

	public static final int SHOTS = 5, POWER = 3;
	private static final String COUNT = "count";

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	private int count = 0;

	/** só a Caçadora: o Besteiro usa o mesmo arco por dentro, mas tem os poderes dele */
	public static boolean can(Hero hero) {
		return hero != null && hero.heroClass == HeroClass.HUNTRESS;
	}

	/** uma flecha do arco acertou um inimigo */
	public static void hit(Hero hero) {
		if (!can(hero)) return;
		SpiritFocus f = Buff.affect(hero, SpiritFocus.class);
		if (f.ready()) return;
		f.count++;
		if (f.ready()) {
			GLog.p(Tr.t("Spirit Shot ready!"));
			f.offer();
		}
		BuffIndicator.refreshHero();
	}

	public static String about() {
		return Tr.t("Every ") + SHOTS + Tr.t(" arrows that hit an enemy charge a _Spirit Shot_: it never misses and deals ") + POWER + Tr.t(" times the damage of an arrow.");
	}

	public boolean ready() {
		return count >= SHOTS;
	}

	/** o botão é um só: a Marca do Atirador, que dura pouco, tem a vez; depois o tiro volta para ele */
	private void offer() {
		if (ready() && ActionIndicator.action == null) ActionIndicator.setAction(this);
	}

	@Override
	public boolean attachTo(Char target) {
		if (!super.attachTo(target)) return false;
		offer();
		return true;
	}

	@Override
	public void detach() {
		super.detach();
		ActionIndicator.clearAction(this);
	}

	@Override
	public boolean act() {
		offer();
		spend(TICK);
		return true;
	}

	@Override
	public void doAction() {
		if (!(target instanceof Hero) || !ready()) return;
		Hero hero = (Hero) target;
		SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
		if (bow == null) {
			GLog.w(Tr.t("You need your bow for the Spirit Shot."));
			return;
		}
		if (Phasing.blocks(hero)) return;
		Char enemy = bestTarget(hero);
		int cell = enemy == null ? -1 : QuickSlotButton.autoAim(enemy, bow.knockArrow());
		if (cell != -1) shoot(hero, bow, cell);
		else GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell != null && cell != hero.pos && ready()) shoot(hero, bow, cell);
			}

			@Override
			public String prompt() {
				return Tr.t("Choose the target of the Spirit Shot");
			}
		});
	}

	private void shoot(Hero hero, SpiritBow bow, int cell) {
		detach();
		BuffIndicator.refreshHero();
		bow.knockArrow().spirit().cast(hero, cell);
	}

	/** o último alvo se ainda servir; senão o inimigo visível mais perto */
	private static Char bestTarget(Hero hero) {
		Char best = null;
		int near = Integer.MAX_VALUE;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob.alignment != Char.Alignment.ENEMY || !mob.isAlive() || mob.invisible > 0 || !Dungeon.level.heroFOV[mob.pos]) continue;
			int distance = mob == QuickSlotButton.lastTarget ? -1 : Dungeon.level.distance(hero.pos, mob.pos);
			if (distance < near) {
				best = mob;
				near = distance;
			}
		}
		return best;
	}

	@Override
	public Pair<Asset, Asset> icon() {
		return new Pair<>(GeneralAsset.BUFF_JAMES_SPIRIT_SHOT, GeneralAsset.LARGE_BUFF_JAMES_SPIRIT_SHOT);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, 1 - count / (float) SHOTS);
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(count);
	}

	@Override
	public String name() {
		return Tr.t("Spirit Shot");
	}

	@Override
	public String desc() {
		return about() + Tr.t("\n\nArrows charged: ") + count + Tr.t(" of ") + SHOTS + "." + (ready() ? Tr.t("\n\nTap the action button, in the right corner, to shoot.") : "");
	}

	@Override
	public String actionName() {
		return Tr.t("Spirit Shot");
	}

	@Override
	public Asset actionIcon() {
		return GeneralAsset.HERO_ICON_JAMES_SPIRIT_SHOT;
	}

	@Override
	public int indicatorColor() {
		return 0x155560;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(COUNT, count);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		count = bundle.getInt(COUNT);
	}
}
