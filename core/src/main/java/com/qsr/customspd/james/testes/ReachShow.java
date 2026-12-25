package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.Rat;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.items.weapon.enchantments.Projecting;
import com.qsr.customspd.items.weapon.melee.Glaive;
import com.qsr.customspd.items.weapon.melee.Spear;
import com.qsr.customspd.items.weapon.melee.Sword;
import com.qsr.customspd.items.weapon.melee.Whip;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.watabou.noosa.Game;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Vitrine "alcance" (James, 24/12): a Caçadora e o Besteiro tocam no inimigo de verdade. Ao alcance da arma da mão
 * golpeiam com ela; mais longe, atiram com o arco ou a besta, sem sair do lugar. Grava as cenas do chicote.
 */
public class ReachShow {

	public static final boolean ON = "alcance".equals(System.getenv("JAMES_VITRINE"));

	private static final HeroClass[] CLS = {HeroClass.ARCHER, HeroClass.HUNTRESS};
	private static final String[] WEAPON = {"chicote", "lanca", "glaive", "espada", "projecao", "vazia", "arco"};
	private static final int[] REACH = {3, 2, 2, 1, 2, 1, 0};
	private static final int FAR = 5, START = 12, END = 45;

	private static int cls = 0, weapon = 0, distance = 1, frame = 0, from, tries;
	private static Target foe;

	/** rato que anota se levou golpe ou tiro */
	public static class Target extends Rat {
		int blows, shots;
		{ HP = HT = 5000; defenseSkill = 0; state = PASSIVE; }
		@Override public void damage(int dmg, Object src) {
			if (src == Dungeon.hero) {
				if (Dungeon.hero.belongings.thrownWeapon != null) shots++;
				else blows++;
			}
			super.damage(dmg, src);
		}
	}

	private static Weapon weapon(Hero h) {
		switch (weapon) {
			case 0: return new Whip();
			case 1: return new Spear();
			case 2: return new Glaive();
			case 3: return new Sword();
			case 4: return (Weapon) new Sword().enchant(new Projecting());
			case 5: return null;
			default: return h.belongings.getItem(SpiritBow.class);
		}
	}

	private static void setup(Hero h, Level l) {
		for (Mob m : l.mobs.toArray(new Mob[0])) {
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
		for (Heap p : new ArrayList<>(l.heaps.valueList())) p.destroy();
		for (int y = 0; y < Vitrine.H; y++) for (int x = 0; x < Vitrine.W; x++) {
			int c = Vitrine.cell(Vitrine.x0 + x, Vitrine.y0 + y);
			if (l.traps.get(c) != null) l.traps.remove(c);
			if (l.map[c] != Terrain.EMPTY) {
				Level.set(c, Terrain.EMPTY);
				GameScene.updateMap(c);
			}
		}
		h.heroClass = CLS[cls];
		h.subClass = HeroSubClass.NONE;
		h.talents.clear();
		Talent.initClassTalents(h);
		h.lvl = 20;
		h.STR = 20;
		h.belongings.weapon = weapon(h);
		from = Vitrine.cell(Vitrine.x0 + 1, Vitrine.y0 + 2);
		h.pos = from;
		((HeroSprite) h.sprite).updateArmor();
		h.sprite.place(from);
		foe = new Target();
		foe.pos = from + distance;
		GameScene.add(foe);
		foe.sprite.turnTo(foe.pos, from);
		h.sprite.turnTo(from, foe.pos);
		h.sprite.idle();
		tries = 0;
		Arrays.fill(l.discoverable, true);
		Dungeon.observe();
		Arrays.fill(l.visited, true);
		GameScene.updateFog();
	}

	public static void frame(String dir) {
		Hero h = Dungeon.hero;
		if (Vitrine.x0 < 0) {
			Game.fixedStep = 1 / 30f;
			HeroSprite.followCamera = false;
			if (h.belongings.getItem(SpiritBow.class) == null || !Vitrine.findArea(Dungeon.level)) {
				AutoTest.log("FALHA alcance: arco/area");
				AutoTest.finish();
				return;
			}
		}
		if (frame == 0) {
			if (!h.ready) return;
			setup(h, Dungeon.level);
		}
		h.HP = h.HT;
		Vitrine.hideUi();
		//o mesmo caminho do toque no inimigo e do botão de ataque; se errar, tenta de novo
		boolean hit = foe.blows + foe.shots > 0;
		if (frame >= START && !hit && h.ready && h.pos == from && frame % 15 == 0 && tries++ < 10 && h.handle(foe.pos)) h.next();
		Vitrine.camera();
		if (weapon == 0 && (distance == 3 || distance == FAR))
			Vitrine.capture(dir, String.format("alcance_%s_%d_%03d", CLS[cls], distance, frame));
		frame++;
		if (frame < START + END || (!hit && h.pos == from && tries < 10 && frame < 400) || !h.ready) return;
		boolean blow = distance <= REACH[weapon];
		boolean ok = h.pos == from && (blow ? foe.blows > 0 && foe.shots == 0 : foe.shots > 0 && foe.blows == 0);
		AutoTest.log((ok ? "OK" : "FALHA") + " alcance " + CLS[cls] + " " + WEAPON[weapon] + " a " + distance + ": golpes " + foe.blows
				+ ", tiros " + foe.shots + (h.pos == from ? "" : ", andou") + " (esperado: " + (blow ? "golpe" : "tiro") + ")");
		h.belongings.weapon = null;
		frame = 0;
		if (++distance <= FAR) return;
		distance = 1;
		if (++weapon < WEAPON.length) return;
		weapon = 0;
		if (++cls < CLS.length) return;
		Game.fixedStep = 0;
		AutoTest.finish();
	}
}
