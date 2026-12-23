package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/** Cavaleiro de osso: o especial que só a subclasse Necromante do Invocador tem. */
public class KnightServant extends Servant {

	{ spriteClass = BoneKnightSprite.class; }

	@Override public String name() { return Tr.t("Bone Knight"); }
	@Override public String description() { return Tr.t("A knight of bone, raised from the ground to fight for you."); }
	@Override public int attackSkill(Char target) { return 12 + 3 * power; }
	@Override public int damageRoll() { return Random.NormalIntRange(4 + power, 9 + 2 * power); }

	/** ergue o cavaleiro numa casa livre ao lado do herói; ele só age depois que sai do chão */
	public static KnightServant summon(int cell) {
		if (!Dungeon.level.passable[cell] || Actor.findChar(cell) != null) return null;
		KnightServant knight = new KnightServant();
		knight.grow(Dungeon.hero.lvl, 30);
		knight.pos = cell;
		GameScene.add(knight, 1f);
		ClassTalents.onAlly(knight);
		Dungeon.level.occupyCell(knight);
		SoulFx.play(knight.sprite, SoulFx.NECRO);
		return knight;
	}

	public static KnightServant summon() {
		for (int step : PathFinder.NEIGHBOURS8) {
			KnightServant knight = summon(Dungeon.hero.pos + step);
			if (knight != null) return knight;
		}
		return null;
	}
}
