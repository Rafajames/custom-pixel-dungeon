package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.watabou.utils.GameSettings;

/** Opções da versão do James, ligadas na aba extra de Ajustes. */
public class Cheats {

	public static final String[] KEYS = {
			"james_god", "james_hunger", "james_charges", "james_start",
			"james_xp", "james_onehit", "james_reveal", "james_impact",
			"james_return", "james_loot",
			"james_fullkit", "james_row2", "james_challenge", "james_nightmare"};
	public static final String[] LABELS = {
			Tr.n("Infinite health"), Tr.n("No hunger"), Tr.n("Infinite charges"), Tr.n("Starter kit"),
			"XP x3", Tr.n("One-hit kills"), Tr.n("Map revealed"), Tr.n("Impact effects"),
			Tr.n("Arrows return"), Tr.n("Auto pick up"),
			Tr.n("Full kit"), Tr.n("2nd row of shortcuts"), Tr.n("Hard Mode"), Tr.n("Nightmare Mode")};
	//tudo que facilita vem desligado (quem recebe o jogo joga o normal); só os efeitos de impacto e a 2ª fileira de atalhos vêm ligados
	private static final boolean[] DEFAULTS = {false, false, false, false, false, false, false, true, false, false, false, true, false, false};
	public static final int HARD = 12, NIGHTMARE = 13, IMPACT = 7, LOOT = 9, ROW2 = 11, GOD = 0, HUNGER = 1, CHARGES = 2, XP = 4;
	private static final String[] SIM_KEYS = new String[KEYS.length];
	static { for (int i = 0; i < KEYS.length; i++) SIM_KEYS[i] = KEYS[i] + "_sala"; }

	public static boolean get(int i){
		return own(i) ? GameSettings.getBoolean(SIM_KEYS[i], i == HUNGER) : GameSettings.getBoolean(KEYS[i], DEFAULTS[i]);
	}

	/** na sala de simulação as trapaças e a dificuldade são só dela; fila de atalhos, efeitos e pegar sozinho são do jogador */
	private static boolean own(int i){
		return Sim.on() && i != IMPACT && i != LOOT && i != ROW2;
	}

	public static void set(int i, boolean value){
		GameSettings.put(own(i) ? SIM_KEYS[i] : KEYS[i], value);
	}

	public static boolean god()     { return get(GOD) || Sim.over(); }
	public static boolean noHunger(){ return get(1); }
	public static boolean charges() { return get(2); }
	public static boolean startKit(){ return get(3); }
	public static boolean tripleXp(){ return get(4); }
	public static boolean oneHit()  { return get(5); }
	public static boolean reveal()  { return get(6); }
	public static boolean impact()  { return get(7); }
	public static boolean returns() { return get(8); }
	public static boolean loot()    { return get(9); }
	public static boolean fullKit() { return get(10); }
	public static boolean row2()    { return get(11); }
	/** Difícil ou Pesadelo: campeões, prêmios de campeão, mais inimigos */
	public static boolean challenge(){ return get(HARD) || get(NIGHTMARE); }
	public static boolean nightmare(){ return get(NIGHTMARE); }

	/**
	 * Cargas infinitas: chamado a cada turno do herói. Enche tudo que gasta carga:
	 * artefatos, varinhas (inclusive a do cajado do Mago), Runa de Teleporte,
	 * armadura de classe, habilidades de arma e energia do Monge.
	 * Item novo com carga própria: acrescente aqui.
	 */
	public static void refill(com.qsr.customspd.actors.hero.Hero hero){
		if (!charges() || hero == null || hero.belongings == null) return;
		fill(hero);
	}

	/** enche tudo uma vez, com a opção ligada ou não */
	static void fill(com.qsr.customspd.actors.hero.Hero hero){
		boolean changed = false;
		for (com.qsr.customspd.items.artifacts.Artifact a : hero.belongings.getAllItems(com.qsr.customspd.items.artifacts.Artifact.class)) {
			a.cheatRefill();
		}
		for (com.qsr.customspd.items.wands.Wand w : hero.belongings.getAllItems(com.qsr.customspd.items.wands.Wand.class)) {
			changed |= fillWand(w);
		}
		for (com.qsr.customspd.items.weapon.melee.MagesStaff st : hero.belongings.getAllItems(com.qsr.customspd.items.weapon.melee.MagesStaff.class)) {
			changed |= fillWand(st.heldWand());
		}
		for (TeleportRune r : hero.belongings.getAllItems(TeleportRune.class)) {
			changed |= r.cheatRefill();
		}
		//poderes da armadura de classe
		if (hero.belongings.armor() instanceof com.qsr.customspd.items.armor.ClassArmor) {
			com.qsr.customspd.items.armor.ClassArmor ca = (com.qsr.customspd.items.armor.ClassArmor) hero.belongings.armor();
			if (ca.charge < 100) { ca.charge = 100; changed = true; }
		}
		//habilidades de arma do Duelista
		com.qsr.customspd.items.weapon.melee.MeleeWeapon.Charger wch = hero.buff(com.qsr.customspd.items.weapon.melee.MeleeWeapon.Charger.class);
		if (wch != null) {
			wch.charges = wch.chargeCap();
			wch.secondCharges = wch.secondChargeCap();
		}
		//energia do Monge
		com.qsr.customspd.actors.buffs.MonkEnergy monk = hero.buff(com.qsr.customspd.actors.buffs.MonkEnergy.class);
		if (monk != null && monk.energy < monk.energyCap()) {
			monk.energy = monk.energyCap();
			com.qsr.customspd.ui.BuffIndicator.refreshHero();
		}
		if (changed) com.qsr.customspd.items.Item.updateQuickslot();
	}

	private static boolean fillWand(com.qsr.customspd.items.wands.Wand w){
		if (w == null || w.curCharges >= w.maxCharges) return false;
		w.curCharges = w.maxCharges;
		return true;
	}

	/** vida e dano extra dos inimigos: Difícil +30%, Pesadelo +60% (fixo, não cresce com o nível do herói) */
	public static float challengeFactor(){
		return nightmare() ? 1.6f : get(HARD) ? 1.3f : 1f;
	}
}
