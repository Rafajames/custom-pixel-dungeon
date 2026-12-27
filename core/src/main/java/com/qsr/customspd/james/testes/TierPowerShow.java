package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.james.Cheats;
import com.qsr.customspd.james.Fists;
import com.qsr.customspd.james.FrostMist;
import com.qsr.customspd.james.PactCopy;
import com.qsr.customspd.james.Weapons;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.noosa.Game;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Vitrines "poderes_SPECTRAL" e "poderes_SUMMONER": os poderes das faixas que estavam vazias (27/12), usados pelo mesmo
 * caminho do jogador (choose e o toque na casa). Confere o efeito e grava as cenas da prévia.
 */
public class TierPowerShow {

	private static final String ENV = System.getenv("JAMES_VITRINE");
	public static final boolean ON = ENV != null && ENV.startsWith("poderes_");
	private static final int START = 25;

	private static final ArrayList<Mob> foes = new ArrayList<>();
	private static int scene = -1, frame = 0, freezes = 0, hp;
	private static boolean wasFrozen;

	public static HeroClass heroClass() {
		return HeroClass.valueOf(ENV.substring("poderes_".length()));
	}

	private static String[] scenes() {
		return heroClass() == HeroClass.SPECTRAL ? new String[]{"nevoa", "queda", "combo"}
				: new String[]{"corrente", "ataque", "chefe", "sozinho"};
	}

	private static void check(boolean good, String what) {
		AutoTest.log((good ? "OK" : "FALHA") + " poderes " + heroClass() + " " + what);
	}

	/** gnoll que anda e bate de verdade, mas fraquinho */
	public static class Foe extends Gnoll {
		boolean boss = false;
		@Override public int drRoll() { return 0; }
		@Override public int defenseSkill(Char enemy) { return 0; }
		@Override public int damageRoll() { return 1; }
		void crown() { boss = true; properties.add(Property.BOSS); }
	}

	private static Foe foe(int dx, int dy, boolean hunting) {
		Foe g = new Foe();
		g.pos = Vitrine.cell(Vitrine.x0 + dx, y() + dy);
		GameScene.add(g);
		g.HP = g.HT = 100000;
		g.state = hunting ? g.HUNTING : g.PASSIVE;
		Dungeon.level.occupyCell(g);
		foes.add(g);
		return g;
	}

	private static int y() {
		return Vitrine.y0 + Vitrine.H / 2;
	}

	/** o poder pelo caminho do jogador */
	private static void use(Hero hero, int power, int cell) {
		Fists core = Fists.of(hero);
		core.gain(100);
		core.choose(hero, power);
		if (GameScene.isCellSelecting()) GameScene.handleCell(cell);
	}

	public static void frame(String dir) {
		Hero hero = Dungeon.hero;
		if (scene < 0) {
			Game.fixedStep = 1 / 30f;
			HeroSprite.followCamera = false;
			if (!Vitrine.findArea(Dungeon.level)) {
				check(false, "area");
				AutoTest.finish();
				return;
			}
			scene = 0;
		}
		if (scene >= scenes().length) {
			Game.fixedStep = 0;
			AutoTest.finish();
			return;
		}
		String name = scenes()[scene];
		if (frame == 0) setup(hero, name);
		Vitrine.hideUi();
		play(hero, name);
		Vitrine.camera();
		if (frame >= 6) Vitrine.capture(dir, String.format("poderes_%s_%03d", name, frame - 6));
		if (++frame > length(name)) {
			if (!hero.ready && frame < length(name) + 90) return;
			check(hero.ready, name + ": a vez voltou para o heroi");
			scene++;
			frame = 0;
		}
	}

	private static int length(String name) {
		return name.equals("nevoa") ? 270 : name.equals("sozinho") ? 40 : name.equals("combo") ? 110 : 130;
	}

	private static void play(Hero hero, String name) {
		Fists core = Fists.of(hero);
		Mob one = foes.get(0);
		//para de passar turnos antes do fim: a cena seguinte só monta com todos parados
		boolean rest = frame > START && frame < length(name) - 25 && frame % 20 == 0 && hero.ready;
		switch (name) {
			case "nevoa": {
				if (frame == START) use(hero, Fists.MIST, 0);
				if (rest) hero.rest(false);
				Frost ice = one.buff(Frost.class);
				if (ice != null && !wasFrozen) {
					freezes++;
					AutoTest.log("QUADRO nevoa congelou " + (frame - 6) + " por " + ice.cooldown());
				}
				wasFrozen = ice != null;
				if (frame == START + 60) check(one.buff(Chill.class) != null || ice != null || freezes > 0, "nevoa deixa lento");
				if (frame == length(name)) {
					check(freezes == 1, "congelou uma vez so: " + freezes);
					check(hero.buff(Chill.class) == null && hero.buff(Frost.class) == null, "nao faz mal ao heroi");
					check(Blob.volumeAt(hero.pos, FrostMist.class) == 0, "a nevoa acabou");
				}
				break;
			}
			case "queda":
			case "combo":
				if (frame == START - 10 && name.equals("combo")) Buff.affect(one, Frost.class, 20f);
				if (frame == START) use(hero, Fists.FALL, one.pos);
				if (frame == START + 60) {
					int lost = one.HT - one.HP, side = foes.get(1).HT - foes.get(1).HP;
					check(lost > 0 && side > 0 && lost > side, "queda tirou " + lost + " do alvo e " + side + " do vizinho");
					check(foes.get(2).HP == foes.get(2).HT, "quem esta longe nao leva");
					check(hero.ready && core.energy() == 40, "cobrou a energia: " + core.energy());
					if (name.equals("combo")) check(one.buff(Frost.class) == null, "o golpe quebrou o gelo");
				}
				break;
			case "corrente":
			case "chefe":
				if (frame == START) {
					PactCopy copy = copy();
					hp = one.pos;
					use(hero, Fists.CHAIN, one.pos);
					AutoTest.log("QUADRO " + name + " copia " + (copy != null));
				}
				if (frame == START + 32) {
					PactCopy copy = copy();
					boolean moved = one.pos != hp;
					check(one.buff(Roots.class) != null, name + ": ficou preso");
					check(moved == name.equals("corrente"), name + ": arrastado " + moved);
					if (moved) check(Dungeon.level.adjacent(copy.pos, one.pos), "parou ao lado da copia");
				}
				if (rest) hero.rest(false);
				break;
			case "ataque":
				if (frame == START) use(hero, Fists.ASSAULT, one.pos);
				if (frame == START + 45) {
					int near = 0;
					for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy && Dungeon.level.adjacent(m.pos, one.pos)) near++;
					check(near == 2, "copias ao lado do alvo: " + near);
					check(one.HP < one.HT, "as copias bateram " + (one.HT - one.HP));
				}
				if (rest && frame > START + 50) hero.rest(false);
				break;
			default:
				if (frame == START) {
					use(hero, Fists.CHAIN, one.pos);
					check(core.energy() == 100 && hero.ready && one.buff(Roots.class) == null, "corrente sem aliado nao gasta nada");
				}
				if (frame == START + 5) {
					use(hero, Fists.ASSAULT, one.pos);
					check(core.energy() == 100 && hero.ready && one.HP == one.HT, "ataque sem aliado nao gasta nada");
				}
		}
	}

	private static PactCopy copy() {
		for (Mob m : Dungeon.level.mobs) if (m instanceof PactCopy) return (PactCopy) m;
		return null;
	}

	private static void setup(Hero hero, String name) {
		Level l = Dungeon.level;
		foes.clear();
		freezes = 0;
		wasFrozen = false;
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) {
				m.sprite.clearAura();
				m.sprite.killAndErase();
			}
		}
		for (Blob b : l.blobs.values()) b.fullyClear();
		for (com.qsr.customspd.items.Heap h : new ArrayList<>(l.heaps.valueList())) h.destroy();
		for (int dy = -1; dy <= Vitrine.H; dy++) for (int dx = -1; dx < Vitrine.W + 2; dx++) {
			int c = Vitrine.cell(Vitrine.x0 + dx, Vitrine.y0 + dy);
			if (l.traps.get(c) != null) l.traps.remove(c);
			if (l.plants.get(c) != null) l.uproot(c);
			if (l.map[c] != Terrain.EMPTY) {
				Level.set(c, Terrain.EMPTY);
				GameScene.updateMap(c);
			}
		}
		for (int i = 0; i < Cheats.KEYS.length; i++) Cheats.set(i, false);
		hero.lvl = 45;
		hero.STR = 20;
		hero.subClass = heroClass() == HeroClass.SUMMONER ? HeroSubClass.DOPPELGANGER : HeroSubClass.NONE;
		hero.updateHT(true);
		hero.HP = hero.HT;
		if (heroClass() == HeroClass.SPECTRAL) {
			Weapons.IceKatana katana = new Weapons.IceKatana();
			katana.identify();
			hero.belongings.weapon = katana;
		}
		hero.pos = Vitrine.cell(Vitrine.x0 + (name.equals("nevoa") ? 4 : 2), y());
		hero.sprite.place(hero.pos);
		hero.sprite.idle();
		switch (name) {
			case "nevoa":
				foe(8, 0, true);
				foe(9, -1, true);
				foe(9, 1, true);
				break;
			case "queda":
			case "combo":
				foe(6, 0, false);
				foe(7, 1, false);
				foe(9, -1, false);
				break;
			case "corrente":
				foe(9, 0, true);
				break;
			case "chefe":
				foe(8, 0, false).crown();
				break;
			default:
				foe(8, 0, false);
		}
		Dungeon.observe();
		if (heroClass() == HeroClass.SUMMONER && !name.equals("sozinho")) PactCopy.create(hero, name.equals("ataque") ? 2 : 1);
		hero.sprite.turnTo(hero.pos, foes.get(0).pos);
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		Arrays.fill(l.discoverable, true);
		GameScene.updateFog();
	}
}
