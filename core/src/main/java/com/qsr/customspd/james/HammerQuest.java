package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Gnoll;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfFrost;
import com.qsr.customspd.items.wands.WandOfLightning;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.painters.Painter;
import com.qsr.customspd.levels.rooms.secret.SecretRoom;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.utils.Random;

/** Missão do martelo: um gnoll ladrão numa sala secreta do primeiro andar da masmorra. */
public class HammerQuest {

	public static final String FLOOR = "1";
	private static final int BIT = 1 << 5;

	public static boolean done(Hero hero) {
		return (Ending.state(hero).questsDone & BIT) != 0;
	}

	/** conversa com o Ferreiro */
	public static void talk(final Hero hero) {
		final Ending.State s = Ending.state(hero);
		if (done(hero)) return;
		if (hero.belongings.getItem(Hammer.class) != null) {
			GameScene.show(new WndOptions("Ferreiro", "Meu martelo! Escolha sua recompensa.",
					"Varinha de raios", "Varinha de fogo", "Varinha de gelo", "Depois") {
				@Override protected void onSelect(int index) {
					if (index >= 0 && index < 3) reward(hero, index);
				}
			});
		} else if ((s.questsTaken & BIT) == 0) {
			GameScene.show(new WndOptions("Ferreiro", "Um gnoll roubou meu martelo e se escondeu atrás de uma parede, no primeiro "
					+ "andar da masmorra. Traga o martelo e escolha uma varinha: raios, fogo ou gelo.", "Aceitar missão", "Agora não") {
				@Override protected void onSelect(int index) {
					if (index == 0) {
						s.questsTaken |= BIT;
						GLog.p("Missão aceita.");
					}
				}
			});
		} else {
			GameScene.show(new WndMessage("Ferreiro: Procure a parede falsa no primeiro andar. O gnoll está lá."));
		}
	}

	public static void reward(Hero hero, int choice) {
		Item hammer = hero.belongings.getItem(Hammer.class);
		if (hammer == null || done(hero)) return;
		hammer.detachAll(hero.belongings.backpack);
		Ending.state(hero).questsDone |= BIT;
		Wand wand = choice == 0 ? new WandOfLightning() : choice == 1 ? new WandOfFireblast() : new WandOfFrost();
		wand.cursed = false;
		wand.identify(false);
		GLog.p("Você recebeu: " + wand.title());
		if (!wand.collect()) Dungeon.level.drop(wand, hero.pos).sprite.drop();
	}

	public static void onArrive() {
		Hero hero = Dungeon.hero;
		if (hero == null || !FLOOR.equals(Dungeon.levelName)) return;
		if ((Ending.state(hero).questsTaken & BIT) != 0 && !done(hero) && hero.belongings.getItem(Hammer.class) == null) {
			GLog.w("Você ouve um gnoll rosnando atrás da parede...");
		}
	}

	public static class Hideout extends SecretRoom {
		@Override public int minWidth() { return 5; }
		@Override public int minHeight() { return 5; }
		@Override
		public void paint(Level level) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);
			Thief gnoll = new Thief();
			gnoll.pos = level.pointToCell(center());
			level.mobs.add(gnoll);
			entrance().set(Door.Type.HIDDEN);
		}
	}

	/** um pouco mais forte que um gnoll comum */
	public static class Thief extends Gnoll {
		{
			HP = HT = 20;
			defenseSkill = 5;
			EXP = 4;
		}
		@Override public String name() { return "Gnoll Ladrão"; }
		@Override public String description() { return "Está agarrado ao martelo do Ferreiro."; }
		@Override public int damageRoll() { return Random.NormalIntRange(2, 6); }
		@Override public float spawningWeight() { return 0; }
		@Override
		public void die(Object cause) {
			super.die(cause);
			if (Dungeon.hero != null && !done(Dungeon.hero) && Dungeon.hero.belongings.getItem(Hammer.class) == null) {
				Dungeon.level.drop(new Hammer(), pos).sprite.drop();
				GLog.p("O gnoll largou o martelo do Ferreiro!");
			}
		}
	}

	public static class Hammer extends Item {
		{
			image = GeneralAsset.WAR_HAMMER;
			unique = true;
			levelKnown = true;
			cursedKnown = true;
		}
		@Override public String name() { return "Martelo do Ferreiro"; }
		@Override public String desc() { return "Pesado e gasto. O Ferreiro da aldeia quer ele de volta."; }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
	}
}
