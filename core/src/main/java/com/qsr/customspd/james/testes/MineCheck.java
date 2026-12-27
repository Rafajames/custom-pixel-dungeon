package com.qsr.customspd.james.testes;

import com.qsr.customspd.actors.mobs.GnollGeomancer;
import com.qsr.customspd.actors.mobs.GnollGuard;
import com.qsr.customspd.actors.mobs.GnollSapper;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.levels.GnollMiningLevel;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.CrystalGuardian;
import com.qsr.customspd.actors.mobs.CrystalSpire;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.quest.DarkGold;
import com.qsr.customspd.items.quest.Pickaxe;
import com.qsr.customspd.james.Fragments;
import com.qsr.customspd.james.Mines;
import com.qsr.customspd.james.Prize;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.MiningLevel;
import com.qsr.customspd.levels.Terrain;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Confere as minas do Ferreiro (james/Mines) no teste rápido: monta vários mapas e olha se todos têm o cristal gigante,
 * os três guardiões, ouro bastante para a missão e a escada (na dos gnolls: o Geomante, três sapadores com guarda e as
 * pedras soltas); depois faz a entrega e gasta o crédito.
 */
public class MineCheck {

	public static void run() {
		try {
			for (Mines.Kind mine : Mines.Kind.values()) {
				maps(mine);
				rewards(mine);
			}
		} catch (RuntimeException e) {
			AutoTest.log("FALHA mina: " + e);
			for (int i = 0; i < Math.min(6, e.getStackTrace().length); i++) AutoTest.log("  " + e.getStackTrace()[i]);
		}
	}

	private static void maps(Mines.Kind mine) {
		String here = Dungeon.levelName;
		long seed = Dungeon.seed;
		StringBuilder bad = new StringBuilder();
		int least = Integer.MAX_VALUE, n = 12;
		try {
			Dungeon.levelName = mine.level;
			boolean gnolls = mine == Mines.Kind.GNOLL;
			for (int i = 0; i < n; i++) {
				Dungeon.seed = 1000 + i;
				Level level = gnolls ? new GnollMiningLevel() : new MiningLevel();
				level.create();
				int gold = 0, spires = 0, guards = 0, crystals = 0;
				for (int c = 0; c < level.length(); c++) {
					if (level.map[c] == Terrain.WALL_DECO && level.insideMap(c)) gold++;
					if (level.map[c] == (gnolls ? Terrain.MINE_BOULDER : Terrain.MINE_CRYSTAL)) crystals++;
				}
				for (Mob m : level.mobs) {
					if (m instanceof CrystalSpire || m instanceof GnollGeomancer) spires++;
					else if (m instanceof CrystalGuardian || m instanceof GnollSapper) guards++;
					if (m instanceof GnollSapper && !(((GnollSapper) m).getPartner() == null || ((GnollSapper) m).getPartner() instanceof GnollGuard)) bad.append(" sapador sem guarda");
				}
				for (Heap h : level.heaps.valueList()) for (Item it : h.items) if (it instanceof DarkGold) gold += it.quantity();
				least = Math.min(least, gold);
				if (i == 0) {
					//gravar e reabrir a partida dentro da mina
					Bundle b = new Bundle();
					b.put("level", level);
					Level again = (Level) b.get("level");
					if (!Arrays.equals(level.map, again.map) || level.mobs.size() != again.mobs.size()
							|| level.customTiles.size() != again.customTiles.size() || again.entrance() != level.entrance()) bad.append(" gravar e reabrir");
				}
				if (gold < Mines.GOLD_MAX || spires != 1 || guards != 3 || crystals < 50 || level.entrance() <= 0 || level.map[level.entrance()] != Terrain.ENTRANCE_SP) {
					bad.append(" [mapa ").append(i).append(": ouro ").append(gold).append(", chefe ").append(spires)
							.append(", guardas ").append(guards).append(", cristais ou pedras ").append(crystals).append(']');
				}
			}
		} finally {
			Dungeon.levelName = here;
			Dungeon.seed = seed;
		}
		AutoTest.log((bad.length() == 0 ? "OK" : "FALHA") + " " + mine.level + ": " + n + " mapas, no minimo " + least + " de ouro" + bad);
	}

	private static void rewards(Mines.Kind mine) {
		Hero hero = Dungeon.hero;
		StringBuilder bad = new StringBuilder();
		//tudo o que o teste põe na mochila sai no fim
		ArrayList<Item> before = new ArrayList<>(hero.belongings.backpack.items);
		Mines.State s = Mines.state(hero, mine);
		try {
			if (Mines.worth(60, true) != 3000 || Mines.worth(10, false) != 500) bad.append(" credito");
			if (!mine.available()) bad.append(" sem mina no mapa");
			s.favor = 3000;
			s.delivered = true;
			if (Mines.pickaxeCost(s) != 0 || !Mines.buyPickaxe(hero, mine) || Pickaxe.of(hero, Pickaxe.OWN) == null) bad.append(" picareta");
			if (!Mines.buyFragments(hero, mine, 0) || s.favor != 2000 || Mines.fragmentsCost(s) != 2000) bad.append(" fragmentos");
			if (!Mines.buyRare(hero, mine) || s.favor != 0 || s.choices.size() != 4 || Mines.buyRare(hero, mine)) bad.append(" peca rara");
			for (Item i : s.choices) if (i.rarity != Prize.RARE || !i.isIdentified() || i.level() < 3) bad.append(" ").append(i);
			if (!Mines.open(hero, mine)) bad.append(" fechou com escolha pendente");
			s.choices.clear();
			if (Mines.open(hero, mine)) bad.append(" nao fechou");
		} finally {
			for (Item i : new ArrayList<>(hero.belongings.backpack.items)) {
				if (!before.contains(i) && (i instanceof Pickaxe || i instanceof Fragments || i instanceof DarkGold)) i.detachAll(hero.belongings.backpack);
			}
			s.detach();
		}
		AutoTest.log((bad.length() == 0 ? "OK" : "FALHA") + " " + mine.level + ": entrega e recompensas" + bad);
	}
}
