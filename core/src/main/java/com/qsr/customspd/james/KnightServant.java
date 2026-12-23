package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.SkeletonSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/** cavaleiro de osso: especial exclusivo da subclasse Necromante do Invocador (sem arte própria ainda: usa o esqueleto) */
public class KnightServant extends Servant {

	{ spriteClass = SkeletonSprite.class; }

	@Override public String name() { return Tr.t("Bone Knight"); }
	@Override public String description() { return Tr.t("A knight of bone, raised from the ground to fight for you."); }
	@Override public int attackSkill(Char target) { return 12 + 3 * power; }
	@Override public int damageRoll() { return Random.NormalIntRange(4 + power, 9 + 2 * power); }


	/** invoca o cavaleiro numa casa livre ao lado do herói, com o efeito que sobe do chão */
	public static boolean summon() {
		for (int step : PathFinder.NEIGHBOURS8) {
			int cell = Dungeon.hero.pos + step;
			if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null) {
				KnightServant knight = new KnightServant();
				knight.grow(Dungeon.hero.lvl / 2 + 3, 20);
				knight.pos = cell;
				GameScene.add(knight);
				Dungeon.level.occupyCell(knight);
				Fx.rise(cell, 0x66FFCC, 1.4f);
				return true;
			}
		}
		return false;
	}
}
