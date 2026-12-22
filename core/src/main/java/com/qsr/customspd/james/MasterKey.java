package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.artifacts.Artifact;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Bundle;

/**
 * Chave Esqueleto — artefato inspirado no do Shattered 4.0 (versão própria e simplificada).
 * Equipada, abre portas trancadas e baús (dourados e de cristal) quando falta a chave do andar,
 * gastando uma carga. As cargas voltam com o tempo; subir de nível dá mais cargas e recarga
 * mais rápida. Não abre a saída do chefe.
 */
public class MasterKey extends Artifact {

	{
		image = GeneralAsset.SKELETON_KEY;
		levelCap = 10;
		charge = 2;
		chargeCap = 2;
		defaultAction = null;
	}

	@Override public String name() { return Tr.t("Skeleton Key"); }

	@Override
	public String desc() {
		String text = Tr.t("An old bone key that molds itself to any lock. While it is equipped, locked doors and golden or crystal chests open even without the floor's key, spending one charge. Charges return over time.");
		if (isEquipped(com.qsr.customspd.Dungeon.hero)) {
			text += Tr.t("\n\nCharges: ") + charge + "/" + chargeCap + ".";
			if (cursed) text += Tr.t(" It doesn't work while cursed.");
		}
		return text;
	}

	private void updateCap() {
		chargeCap = 2 + level() / 3; //2 no nível 0, 5 no nível 10
	}

	@Override
	public com.qsr.customspd.items.Item upgrade() {
		super.upgrade();
		updateCap();
		return this;
	}

	/** a chave equipada e com carga, ou null */
	public static MasterKey ready(Hero hero) {
		if (hero == null || hero.belongings == null || hero.buff(MagicImmune.class) != null) return null;
		MasterKey key = null;
		if (hero.belongings.artifact instanceof MasterKey) key = (MasterKey) hero.belongings.artifact;
		else if (hero.belongings.misc instanceof MasterKey) key = (MasterKey) hero.belongings.misc;
		return key != null && !key.cursed && key.charge > 0 ? key : null;
	}

	/** gasta uma carga no lugar da chave; devolve true se abriu */
	public static boolean use(Hero hero) {
		MasterKey key = ready(hero);
		if (key == null) return false;
		if (!Cheats.charges()) key.charge--;
		if (++key.exp >= 2 + key.level() && key.level() < key.levelCap) {
			key.exp = 0;
			key.upgrade();
			GLog.p(Tr.t("The Skeleton Key grew stronger!"));
		}
		GLog.i(Tr.t("The Skeleton Key opened the lock (") + key.charge + "/" + key.chargeCap + ").");
		updateQuickslot();
		return true;
	}

	@Override
	public void charge(Hero target, float amount) {
		gain(0.25f * amount);
	}

	private void gain(float amount) {
		if (cursed || charge >= chargeCap) return;
		partialCharge += amount;
		while (partialCharge >= 1 && charge < chargeCap) {
			partialCharge--;
			charge++;
			updateQuickslot();
		}
		if (charge >= chargeCap) partialCharge = 0;
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Recharge();
	}

	public class Recharge extends ArtifactBuff {
		@Override
		public boolean act() {
			//uma carga a cada ~150 turnos no nível 0, ~75 no nível 10
			if (target.buff(MagicImmune.class) == null) gain((1f / 150f) * (1f + 0.1f * level()));
			spend(TICK);
			return true;
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		updateCap();
	}
}
