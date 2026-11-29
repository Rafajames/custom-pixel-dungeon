package com.qsr.customspd.james;

import com.watabou.utils.GameSettings;

/** Opções da versão do James, ligadas na aba extra de Ajustes. */
public class Cheats {

	public static final String[] KEYS = {
			"james_god", "james_hunger", "james_charges", "james_start",
			"james_xp", "james_onehit", "james_reveal", "james_impact",
			"james_return", "james_loot",
			"james_fullkit", "james_row2", "james_challenge"};
	public static final String[] LABELS = {
			"Vida infinita", "Sem fome", "Cargas infinitas", "Kit inicial",
			"XP x3", "Matar com 1 golpe", "Mapa revelado", "Efeitos de impacto",
			"Flechas voltam", "Pegar ao passar",
			"Kit completo", "2ª fileira", "Modo Desafio"};
	private static final boolean[] DEFAULTS = {false, true, true, true, false, false, false, true, true, true, false, true, false};

	public static boolean get(int i){
		return GameSettings.getBoolean(KEYS[i], DEFAULTS[i]);
	}

	public static void set(int i, boolean value){
		GameSettings.put(KEYS[i], value);
	}

	public static boolean god()     { return get(0); }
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
	public static boolean challenge(){ return get(12); }

	/** quanto os inimigos ficam mais fortes no Modo Desafio; cresce com o nível do herói */
	public static float challengeFactor(){
		int lvl = com.qsr.customspd.Dungeon.hero == null ? 1 : com.qsr.customspd.Dungeon.hero.lvl;
		return 1.25f + 0.05f * lvl;
	}
}
