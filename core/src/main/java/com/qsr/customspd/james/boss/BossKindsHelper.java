package com.qsr.customspd.james.boss;

import com.qsr.customspd.actors.mobs.Mob;

/** Ponte pública para o andar de chefe (fica em outro pacote). */
public class BossKindsHelper {
	public static Mob soldier() { return ArenaStuff.soldier(); }
	public static void furnaceOff(Props.Furnace f) { f.off(); }
	public static void scare() { BossKinds.scareSoldiers(); }
}
