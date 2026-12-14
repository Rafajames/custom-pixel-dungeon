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
		spriteClass = TrapSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	@Override public String name() { return "Brígida, a Sacerdotisa"; }
	@Override public String description() { return "Guarda os ritos antigos da cidade. Dizem que só ela ousa tocar no Amuleto de Yendor."; }
	@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
	@Override protected Char chooseEnemy() { return null; }
	@Override public void damage(int dmg, Object src) {}
	@Override public boolean add(Buff buff) { return false; }
	@Override public boolean reset() { return true; }

	public static void ensure(Level level, int heroPos) {
		if (!"Town".equals(Dungeon.levelName)) return;
		//presa no Santuário: some da vila até ser solta
		Ending.State st = Dungeon.hero == null ? null : Dungeon.hero.buff(Ending.State.class);
		if (st != null && st.ritual && !st.freed) {
			for (Mob mob : level.mobs.toArray(new Mob[0])) if (mob instanceof Priestess) level.mobs.remove(mob);
			return;
		}
		for (Mob mob : level.mobs) {
			if (mob instanceof Priestess) return;
		}
		//o templo da aldeia; se estiver ocupado, perto da entrada
		int temple = 12 + 27 * level.width();
		int cell = temple < level.length() && temple != heroPos && open(level, temple) ? temple
				: Place.near(level, level.getTransition(null).cell(), 3, 11, c -> Place.roomy(level, c, heroPos));
		if (cell < 0) return;
		Priestess p = new Priestess();
		p.pos = cell;
		level.mobs.add(p);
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
		if (FakeAmulet.talk(this, hero)) return;
		Ending.State state = hero.buff(Ending.State.class);
		if (state != null && state.defeated) {
			if (state.purified == 0) Ending.chooseFate(hero);
			else Ending.chooseEnd(hero);
			return;
		}
		if (hero.belongings.getItem(Amulet.class) == null) {
			say(Story.PRIESTESS_INTRO);
			return;
		}
		AscensionChallenge curse = hero.buff(AscensionChallenge.class);
		if (curse != null && curse.stacks() >= 2f) {
			say("A maldição do amuleto ainda é forte demais. Derrote mais inimigos até o ícone dele ficar verde.");
			return;
		}
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof Guardian) {
				say("Derrote Aldric antes!");
				return;
			}
		}
		GameScene.show(new WndOptions("Sacerdotisa",
				"Você trouxe o amuleto. Com ele eu posso acabar com a sombra que levou meu irmão. Está pronto para o ritual?",
				"Começar o ritual", "Ainda não") {
			@Override
			protected void onSelect(int index) {
				if (index != 0) return;
				if (Story.sanctumExists()) Story.ritual(hero, Priestess.this.pos);
				else Guardian.summon(hero, Priestess.this.pos);
			}
		});
	}

	/** a Sacerdotisa na vila; presa pela sombra do amuleto falso, fica roxa com fumaça subindo */
	public static class TrapSprite extends VillagerSprite.Priestess {
		private com.watabou.noosa.particles.Emitter aura;

		@Override
		public void link(Char ch) {
			super.link(ch);
			if (FakeAmulet.trapped()) trap();
		}

		void trap() {
			hardlight(0.75f, 0.5f, 1f);
			if (aura == null) {
				aura = emitter();
				aura.pour(com.qsr.customspd.effects.particles.ShadowParticle.UP, 0.08f);
			}
		}

		void free() {
			resetColor();
			if (aura != null) aura.on = false;
			aura = null;
		}

		@Override
		public void kill() {
			super.kill();
			if (aura != null) aura.on = false;
		}
	}
}
