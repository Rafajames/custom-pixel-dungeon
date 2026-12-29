package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.ActionIndicator;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Bundle;

/**
 * Guarda a energia dos poderes dos personagens novos, que antes ficava no livro.
 * Não aparece na tela e não sai do herói.
 * Também guarda o poder "pré-selecionado": segurar um poder no menu deixa ele no botão de ação
 * do canto direito, como o Livro Sagrado do Clérigo faz com os feitiços.
 */
public class PowerCore extends Buff implements ActionIndicator.Action {

	private static final String CORE = "core";
	private static final String QUICK = "quick";

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	/** o motor dos poderes; não fica na mochila */
	Fists core = new Fists();

	/** poder no botão de ação; -1 = nenhum */
	int quick = -1;

	/** energia cheia (sala de simulação) */
	void fill(){ core.fill(); }

	public static PowerCore of(Hero hero){
		return hero == null ? null : hero.buff(PowerCore.class);
	}

	/** segurar um poder no menu: põe no botão de ação; segurar o mesmo de novo tira */
	public void setQuick(int power){
		if (quick == power){
			quick = -1;
			ActionIndicator.clearAction(this);
			//a munição do estilingue que estava no botão antes volta para ele
			SlingQuick sq = target == null ? null : target.buff(SlingQuick.class);
			if (sq != null && sq.hasAmmo()) ActionIndicator.setAction(sq);
			FlaskQuick fq = target == null ? null : target.buff(FlaskQuick.class);
			if (fq != null && fq.active()) ActionIndicator.setAction(fq);
			ActionIndicator.refresh();
			GLog.i(Fists.title(power) + Tr.t(" was removed from the action button."));
		} else {
			quick = power;
			ActionIndicator.setAction(this);
			GLog.p(Fists.title(power) + Tr.t(" is on the action button, in the right corner."));
		}
	}

	@Override
	public boolean attachTo(com.qsr.customspd.actors.Char target) {
		if (super.attachTo(target)){
			if (quick >= 0) ActionIndicator.setAction(this);
			return true;
		}
		return false;
	}

	//nada tira o núcleo do herói
	@Override
	public void detach() {}

	@Override
	public String actionName() {
		return Fists.title(quick);
	}

	@Override
	public Asset actionIcon() {
		return Fists.icon(quick);
	}

	@Override
	public int indicatorColor() {
		return 0x5A1E0A;
	}

	@Override
	public void doAction() {
		Hero hero = (Hero) target;
		if (quick < 0 || hero == null) return;
		int power = quick;
		core.choose(hero, power);
		//como o Livro Sagrado: mira sozinho no inimigo mais perto (ou no último alvo)
		if (Fists.aims(power) && GameScene.isCellSelecting()){
			Char enemy = PowerShortcut.bestTarget(hero, power);
			if (enemy != null) GameScene.handleCell(enemy.pos);
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CORE, core);
		bundle.put(QUICK, quick);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(CORE)) core = (Fists) bundle.get(CORE);
		quick = bundle.contains(QUICK) ? bundle.getInt(QUICK) : -1;
	}
}
