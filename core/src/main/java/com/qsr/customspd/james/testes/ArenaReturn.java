package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.Statistics;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.Floors;
import com.qsr.customspd.james.Portal;
import com.qsr.customspd.james.WndRuneTown;
import com.qsr.customspd.james.boss.BossMob;
import com.qsr.customspd.james.boss.Bosses;
import com.qsr.customspd.levels.BossFloor;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.plants.Fadeleaf;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

/**
 * Sai de uma luta de mini chefe sem vencer e volta, pelas trocas de andar de verdade: durante a luta a arena
 * não tem escadas, e voltar para ela fechava o jogo (andar 73, 26/12). Volta pelo mapa e subindo a escada de baixo.
 * No fim vence o chefe e confere o portal de volta para a vila, na hora e quando o herói volta ao andar.
 */
class ArenaReturn {

	private static String arena, below;
	private static int step = 0, waiting = 0;

	/** um quadro do teste; true quando acabou */
	static boolean step() {
		try {
			return walk();
		} catch (Throwable e) {
			StringBuilder t = new StringBuilder("FALHA voltar para a arena (passo " + step + "): " + e);
			for (int i = 0; i < Math.min(5, e.getStackTrace().length); i++) t.append(" | ").append(e.getStackTrace()[i]);
			return end(t.toString());
		}
	}

	private static boolean walk() {
		if (arena == null) {
			for (String name : Floors.path()) if (Bosses.arenaFloor(name)) { arena = name; break; }
			if (arena == null) return end("FALHA voltar para a arena: nenhum andar de mini chefe");
			below = Dungeon.layout.getDungeon().get(arena).getExits().get(0);
			go(arena);
			return false;
		}
		String want = step == 0 || step == 2 || step == 4 || step == 5 || step >= 7 ? arena : step == 1 || step == 6 ? Dungeon.layout.getStart() : below;
		Hero hero = Dungeon.hero;
		if (hero != null) hero.HP = hero.HT = 100000;
		if (!(Game.scene() instanceof GameScene) || hero == null || Dungeon.level == null || !hero.ready || !want.equals(Dungeon.levelName)) {
			if (++waiting > 1500) return end("FALHA voltar para a arena: parou em " + Dungeon.levelName + " (passo " + step + ")");
			return false;
		}
		if (++waiting < 30) return false;
		waiting = 0;
		switch (step) {
			case 0:
				((BossFloor) Dungeon.level).enterArena(false);
				//a Guardiã usa a folha-fantasma para ir à escada, que não existe durante a luta
				HeroSubClass sub = hero.subClass;
				hero.subClass = HeroSubClass.WARDEN;
				Fadeleaf leaf = new Fadeleaf();
				leaf.pos = hero.pos;
				leaf.activate(hero);
				hero.subClass = sub;
				go(Dungeon.layout.getStart());
				break;
			case 1:
				go(arena);
				break;
			case 2:
				if (!fighting(hero)) return end("FALHA voltar para a arena " + arena + " pelo mapa");
				go(below);
				break;
			case 3:
				LevelTransition up = Dungeon.level.getTransition(LevelTransition.Type.REGULAR_ENTRANCE);
				Level.beforeTransition();
				InterlevelScene.curTransition = up;
				InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
				Game.switchScene(InterlevelScene.class);
				break;
			case 4:
				AutoTest.log((fighting(hero) ? "OK" : "FALHA") + " voltar para a arena " + arena + ": pelo mapa e pela escada de baixo");
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m instanceof BossMob) m.die(null);
				break;
			case 5:
				if (!BossPortalShow.check("depois da luta")) return true;
				go(Dungeon.layout.getStart());
				break;
			case 6:
				go(arena);
				break;
			case 7:
				if (!BossPortalShow.check("na volta ao andar")) return true;
				boolean rune = !WndRuneTown.towns().isEmpty();
				//depois do Amuleto nenhum portal funciona, nem a ida da runa a uma vila
				Statistics.amuletObtained = true;
				AutoTest.log((rune && WndRuneTown.towns().isEmpty() ? "OK" : "FALHA") + " runa não leva à vila depois do Amuleto");
				for (Mob m : Dungeon.level.mobs) if (m instanceof Portal) m.interact(hero);
				break;
			default:
				boolean told = false, menu = false;
				for (Gizmo g : Game.scene().snapshot()) {
					if (g instanceof WndMessage) told = true;
					if (g instanceof Portal.WndHome) menu = true;
				}
				Statistics.amuletObtained = false;
				return end((told && !menu ? "OK" : "FALHA") + " portal apagado depois do Amuleto");
		}
		step++;
		return false;
	}

	/** a luta continua: o herói num lugar livre dentro da arena e o chefe vivo */
	private static boolean fighting(Hero hero) {
		BossFloor f = (BossFloor) Dungeon.level;
		boolean boss = false;
		for (Mob m : f.mobs) {
			if (m instanceof BossMob && m.isAlive()) boss = true;
			if (m.pos == hero.pos) return false;
		}
		return boss && f.state == BossFloor.FIGHT && f.inArenaInterior(hero.pos) && f.passable[hero.pos];
	}

	private static void go(String floor) {
		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = floor;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}

	private static boolean end(String line) {
		AutoTest.log(line);
		return true;
	}
}
