package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class Hit {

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
