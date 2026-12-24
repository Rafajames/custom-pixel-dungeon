package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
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
	@Override public int damageRoll() { return Random.NormalIntRange(2 + power / 2, 5 + power); }

	//força: nível do herói e da arma, como nos outros servos
	static int health(Hero hero) { return 30 + 5 * strength(); }
	static int lo(Hero hero) { return 2 + strength() / 2; }
	static int hi(Hero hero) { return 5 + strength(); }

	/** põe o cavaleiro na casa; quem chama toca o SoulFx */
	public static KnightServant summon(int cell) {
		if (!Dungeon.level.passable[cell] || Actor.findChar(cell) != null) return null;
		KnightServant knight = new KnightServant();
		knight.grow(strength(), 30);
		knight.pos = cell;
		GameScene.add(knight, 1f);
		ClassTalents.onAlly(knight);
		Dungeon.level.occupyCell(knight);
		return knight;
	}

	/** duas casas à frente do herói, para dar para ver ele subir; sem espaço, ao lado */
	public static KnightServant summon() {
		int side = Dungeon.hero.sprite.flipHorizontal ? -1 : 1;
		for (int s : new int[]{side, -side}) {
			int next = Dungeon.hero.pos + s, cell = next + s;
			if (!Dungeon.level.insideMap(next) || !Dungeon.level.insideMap(cell)) continue;
			if (!Dungeon.level.passable[next] || !Dungeon.level.heroFOV[cell] || Dungeon.level.avoid[cell]) continue;
			KnightServant knight = summon(cell);
			if (knight != null) return knight;
		}
		for (int step : PathFinder.NEIGHBOURS8) {
			KnightServant knight = summon(Dungeon.hero.pos + step);
			if (knight != null) return knight;
		}
		return null;
	}
}
