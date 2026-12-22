package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.utils.GLog;

/** Pega tudo do chão onde o herói pisa, sem gastar turno. */
public class AutoLoot {

	/** enquanto verdadeiro, pegar item não consome tempo */
	public static boolean free = false;

	public static void take(Hero hero){
		Heap heap = Dungeon.level.heaps.get(hero.pos);
		if (heap == null || heap.type != Heap.Type.HEAP) return;
		free = true;
		try {
			for (int left = heap.size(); left > 0 && !heap.isEmpty(); left--){
				Item item = heap.peek();
				if (!item.doPickUp(hero)) break;
				heap.pickUp();
				GLog.i(Tr.t("Picked up: ") + Messages.titleCase(item.name()));
			}
		} finally {
			free = false;
		}
	}
}
