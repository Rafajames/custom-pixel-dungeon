package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.AscensionChallenge;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.items.Amulet;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

/** Sacerdotisa da cidade (mod Town): conduz o final do amuleto. */
public class Priestess extends NPC {

	{
		spriteClass = VillagerSprite.Priestess.class;
		properties.add(Property.IMMOVABLE);
	}

	@Override public String name() { return "Sacerdotisa"; }
	@Override public String description() { return "Guarda os ritos antigos da cidade. Dizem que só ela ousa tocar no Amuleto de Yendor."; }
	@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean reset() { return true; }

	public static void ensure(Level level, int heroPos) {
		if (!"Town".equals(Dungeon.levelName)) return;
		for (Mob mob : level.mobs) {
			if (mob instanceof Priestess) return;
		}
		int w = level.width();
		int temple = 12 + 27 * w;
		if (temple < level.length() && temple != heroPos && open(level, temple)) {
			Priestess p = new Priestess();
			p.pos = temple;
			level.mobs.add(p);
			return;
		}
		int start = level.getTransition(null).cell();
		for (int r = 3; r < 12; r++) {
			for (int dy = -r; dy <= r; dy++) {
				for (int dx = -r; dx <= r; dx++) {
					int cell = start + dx + dy * w;
					if (cell < w || cell >= level.length() - w || cell == heroPos) continue;
					if (!open(level, cell)) continue;
					Priestess p = new Priestess();
					p.pos = cell;
					level.mobs.add(p);
					return;
				}
			}
		}
	}

	/** casa livre com todo o entorno livre */
	static boolean open(Level level, int cell) {
		for (int step : PathFinder.NEIGHBOURS9) {
			int near = cell + step;
			if (!level.passable[near] || level.findMob(near) != null || level.heaps.get(near) != null) return false;
		}
		return true;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) return true;
		final Hero hero = Dungeon.hero;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() { talk(hero); }
		});
		return true;
	}

	private void say(String text) {
		GameScene.show(new WndMessage(text));
	}

	private void talk(final Hero hero) {
		Ending.State state = hero.buff(Ending.State.class);
		if (state != null && state.defeated) {
			if (state.purified == 0) Ending.chooseFate(hero);
			else Ending.chooseEnd(hero);
			return;
		}
		if (hero.belongings.getItem(Amulet.class) == null) {
			say("Dizem que o Amuleto de Yendor está no fundo da masmorra. Se um dia o trouxer, venha falar comigo.");
			return;
		}
		AscensionChallenge curse = hero.buff(AscensionChallenge.class);
		if (curse != null && curse.stacks() >= 2f) {
			say("A maldição do amuleto ainda é forte demais. Derrote mais inimigos até o ícone dele ficar verde.");
			return;
		}
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof Guardian) {
				say("Derrote o Guardião antes!");
				return;
			}
		}
		GameScene.show(new WndOptions("Sacerdotisa",
				"Você trouxe o amuleto. Quando eu começar o ritual, o Guardião virá tomá-lo. Está pronto?",
				"Começar o ritual", "Ainda não") {
			@Override
			protected void onSelect(int index) {
				if (index == 0) Guardian.summon(hero, Priestess.this.pos);
			}
		});
	}
}
