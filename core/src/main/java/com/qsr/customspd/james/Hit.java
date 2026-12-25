package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;

public class Hit {

	/** cópia de uma lista que a linha dos turnos pode mudar enquanto a da tela lê; se mudar no meio da cópia, copia de novo */
	static <T> ArrayList<T> copy(Collection<T> live){
		ArrayList<T> out = new ArrayList<>();
		for (int i = 0; i < 100; i++){
			out.clear();
			try {
				for (T t : live) if (t != null) out.add(t);
				return out;
			} catch (ConcurrentModificationException e) {
				//mudou agora: tenta de novo
			}
		}
		return out;
	}

	/** inimigos vivos a até radius casas da posição, sem contar o herói e aliados */
	public static ArrayList<Char> enemiesNear(int cell, int radius){
		ArrayList<Char> found = new ArrayList<>();
		int w = Dungeon.level.width();
		for (Char ch : Actor.chars()){
			if (ch.alignment != Char.Alignment.ENEMY || !ch.isAlive()) continue;
			int dx = Math.abs(ch.pos % w - cell % w);
			int dy = Math.abs(ch.pos / w - cell / w);
			if (Math.max(dx, dy) <= radius) found.add(ch);
		}
		return found;
	}
}
