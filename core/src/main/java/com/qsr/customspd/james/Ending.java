package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.GamesInProgress;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.AscensionChallenge;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Amulet;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.artifacts.Artifact;
import com.qsr.customspd.items.rings.Ring;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.scenes.RankingsScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

/** Final do amuleto, volta no tempo (linhas do tempo) e recompensas de chefe. */
public class Ending {

	private static final int RECHARGE = 1, VIGOR = 2, WISDOM = 4, FORTUNE = 8;
	private static final int[] BONUS = {RECHARGE, VIGOR, WISDOM, FORTUNE};
	private static final String[] BONUS_NAMES = {"Recarga 2x", "Vigor (+30% de vida)", "Sabedoria (+50% de XP)", "Fortuna"};

	public static class State extends Buff {
		{ revivePersists = true; }
		public boolean defeated = false;
		/** 0 não decidido, 1 purificado, 2 destruído */
		public int purified = 0;
		public int timeline = 1;
		public int bonuses = 0;
		/** regiões cujo mini-chefe já apareceu */
		public int miniBosses = 0;
		/** andares de chefe (5, 10, 15...) onde o chefe já apareceu: bit andar/5 */
		public int floorBosses = 0;
		/** missões da aldeia aceitas e concluídas */
		public int questsTaken = 0, questsDone = 0;
		/** andar mais fundo já alcançado, para o portal da aldeia (número do andar no caminho; saves antigos guardavam a profundidade, que é menor e se corrige sozinha) */
		public int deepestDepth = 0;
		/** chefes de região vencidos (bit da região), para abrir o povoado seguinte na hora */
		public int bossDown = 0;
		public String deepestName = null;
		/** história (Story): ritual começou, Sacerdotisa solta, chegada ao Santuário já mostrada, resgatados (bits) */
		public boolean ritual = false, freed = false, sanctumSeen = false;
		public int rescued = 0;
		/** amuleto falso (FakeAmulet): etapa e marcas */
		public int fake = 0, fakeFlags = 0;

		@Override public boolean act() { spend(TICK); return true; }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("defeated", defeated);
			b.put("purified", purified);
			b.put("timeline", timeline);
			b.put("bonuses", bonuses);
			b.put("miniBosses", miniBosses);
			b.put("floorBosses", floorBosses);
			b.put("questsTaken", questsTaken);
			b.put("questsDone", questsDone);
			b.put("deepestDepth", deepestDepth);
			b.put("bossDown", bossDown);
			if (deepestName != null) b.put("deepestName", deepestName);
			b.put("fake", fake);
			b.put("fakeFlags", fakeFlags);
			Story.store(this, b);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			defeated = b.getBoolean("defeated");
			purified = b.getInt("purified");
			timeline = b.getInt("timeline");
			bonuses = b.getInt("bonuses");
			miniBosses = b.getInt("miniBosses");
			floorBosses = b.getInt("floorBosses");
			questsTaken = b.getInt("questsTaken");
			questsDone = b.getInt("questsDone");
			deepestDepth = b.getInt("deepestDepth");
			bossDown = b.getInt("bossDown");
			deepestName = b.contains("deepestName") ? b.getString("deepestName") : null;
			fake = b.getInt("fake");
			fakeFlags = b.getInt("fakeFlags");
			Story.restore(this, b);
		}
	}

	/** bit em miniBosses: o mini-chefe da primeira região morreu */
	static final int FIRST_BOSS_DEAD = 1 << 8;

	public static State state(Hero hero) {
		return Buff.affect(hero, State.class);
	}

	private static boolean has(Char ch, int bonus) {
		if (!(ch instanceof Hero)) return false;
		State s = ch.buff(State.class);
		return s != null && (s.bonuses & bonus) != 0;
	}

	public static float recharge(Char ch) { return (has(ch, RECHARGE) ? 2f : 1f) * (1f + 0.1f * legend(ch, com.qsr.customspd.actors.hero.Talent.LG_CHARGE)); }
	private static int legend(Char ch, com.qsr.customspd.actors.hero.Talent t) {
		return ch instanceof Hero ? ((Hero) ch).pointsInTalent(t) : 0;
	}

	public static float vigor(Char ch) { return has(ch, VIGOR) ? 1.3f : 1f; }
	public static float wisdom(Char ch) { return has(ch, WISDOM) ? 1.5f : 1f; }
	public static float fortune(Char ch) { return (has(ch, FORTUNE) ? 1.5f : 1f) * (1f + 0.1f * legend(ch, com.qsr.customspd.actors.hero.Talent.LG_LUCK)); }

	/** linhas do tempo 2 e 3: inimigos batem e aguentam 15% ou 30% mais */
	public static int scale(Char target, Object src, int dmg) {
		if (Dungeon.hero == null || dmg <= 0) return dmg;
		if (src == Dungeon.hero && target.alignment == Char.Alignment.ENEMY) {
			dmg = Math.round(dmg * (1f + 0.05f * legend(Dungeon.hero, com.qsr.customspd.actors.hero.Talent.LG_FORCE)));
			//faixa Mítica: golpe crítico (dano dobrado) e sede de sangue (cura parte do dano)
			int crit = legend(Dungeon.hero, com.qsr.customspd.actors.hero.Talent.MT_CRIT);
			if (crit > 0 && Random.Float() < 0.05f * crit) {
				dmg *= 2;
				if (target.sprite != null) target.sprite.showStatus(com.qsr.customspd.sprites.CharSprite.WARNING, "crítico!");
			}
			int thirst = legend(Dungeon.hero, com.qsr.customspd.actors.hero.Talent.MT_THIRST);
			int heal = Math.round(Math.min(dmg, target.HP) * 0.02f * thirst);
			if (heal > 0 && Dungeon.hero.HP < Dungeon.hero.HT) {
				Dungeon.hero.HP = Math.min(Dungeon.hero.HT, Dungeon.hero.HP + heal);
				if (Dungeon.hero.sprite != null) Dungeon.hero.sprite.showStatus(com.qsr.customspd.sprites.CharSprite.POSITIVE, Integer.toString(heal));
			}
		}
		//faixa Mítica: pele de pedra (menos dano dos inimigos)
		if (target == Dungeon.hero && src instanceof Mob) {
			int skin = legend(Dungeon.hero, com.qsr.customspd.actors.hero.Talent.MT_SKIN);
			if (skin > 0) dmg = Math.max(1, Math.round(dmg * (1f - 0.04f * skin)));
		}
		State s = Dungeon.hero.buff(State.class);
		if (s == null || s.timeline <= 1) return dmg;
		float factor = 1f + 0.15f * (s.timeline - 1);
		if (target == Dungeon.hero && src instanceof Mob) return Math.round(dmg * factor);
		if (target instanceof Mob && target.alignment == Char.Alignment.ENEMY) return Math.max(1, Math.round(dmg / factor));
		return dmg;
	}

	public static void bossLoot(Mob boss) {
		Item armor;
		switch (Random.Int(3)) {
			case 0: armor = new FrostArmor(); break;
			case 1: armor = new StormArmor(); break;
			default: armor = new VampireArmor();
		}
		//a Runa de Afiar só cai dos chefes de região (Bosses.reward, James 16/12)
		Dungeon.level.drop(armor, boss.pos).sprite.drop();
	}

	// ---------- escolhas

	static void chooseFate(final Hero hero) {
		GameScene.show(new WndOptions("O destino do amuleto",
				"A Sacerdotisa pode purificar o amuleto. Ou o Ferreiro pode destruí-lo para sempre.",
				"Purificar", "Destruir") {
			@Override
			protected void onSelect(int index) {
				State s = state(hero);
				s.purified = index == 0 ? 1 : 2;
				AscensionChallenge curse = hero.buff(AscensionChallenge.class);
				if (curse != null) curse.detach();
				if (index == 1) {
					Amulet amulet = hero.belongings.getItem(Amulet.class);
					if (amulet != null) amulet.detachAll(hero.belongings.backpack);
					GLog.p("O Ferreiro esmaga o amuleto. A maldição acabou.");
				} else {
					GLog.p("A Sacerdotisa quebra a maldição do amuleto.");
				}
				chooseEnd(hero);
			}
		});
	}

	static void chooseEnd(final Hero hero) {
		final State s = state(hero);
		String[] options = s.timeline < 3
				? new String[]{"Finalizar o jogo", "Continuar jogando", "Voltar no tempo"}
				: new String[]{"Finalizar o jogo", "Continuar jogando"};
		GameScene.show(new WndOptions("Linha do Tempo " + s.timeline,
				"O que você quer fazer? Se continuar, você volta para a vila e pode falar com a Sacerdotisa para decidir depois.", options) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) finish();
				else if (index == 2) chooseBonus(hero);
				else if (index == 1 && Dungeon.level instanceof com.qsr.customspd.levels.Sanctum) Story.backToTown();
			}
		});
	}

	private static void finish() {
		Dungeon.win(Amulet.class);
		Dungeon.deleteGame(GamesInProgress.curSlot, true);
		Game.switchScene(RankingsScene.class);
	}

	private static void chooseBonus(final Hero hero) {
		final State s = state(hero);
		int n = 0;
		for (int b : BONUS) if ((s.bonuses & b) == 0) n++;
		final int[] values = new int[n];
		String[] names = new String[n + 1];
		int i = 0;
		for (int k = 0; k < BONUS.length; k++) {
			if ((s.bonuses & BONUS[k]) != 0) continue;
			values[i] = BONUS[k];
			names[i++] = BONUS_NAMES[k];
		}
		names[n] = "Cancelar";
		GameScene.show(new WndOptions("Voltar no tempo",
				"Você recomeça no primeiro andar, sem sua arma, com a Runa de Teleporte e um bônus. Os inimigos ficam mais fortes. "
				+ "A Lâmina de Aldric, se você tiver, vai junto e cresce com você.", names) {
			@Override
			protected void onSelect(int index) {
				if (index >= values.length) return;
				int bonuses = s.bonuses | values[index];
				if (s.timeline + 1 >= 3) chooseItem(hero, s.timeline + 1, bonuses);
				else restart(hero, s.timeline + 1, bonuses, null);
			}
		});
	}

	private static void chooseItem(final Hero hero, final int timeline, final int bonuses) {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return "Levar um anel, varinha ou artefato"; }
			@Override public boolean itemSelectable(Item item) {
				return item instanceof Ring || item instanceof Wand || (item instanceof Artifact && !(item instanceof Treasure));
			}
			@Override public void onSelect(Item item) {
				if (item != null) restart(hero, timeline, bonuses, item);
			}
		});
	}

	private static int carryTimeline = 0, carryBonuses = 0;
	private static Item carryItem = null, carryBlade = null;

	static void restart(Hero hero, int timeline, int bonuses, Item item) {
		carryTimeline = timeline;
		carryBonuses = bonuses;
		carryItem = null;
		carryBlade = AldricBlade.carry(hero);
		if (item != null) {
			//anel ou varinha levam metade das melhorias; artefato volta ao nível inicial
			carryItem = (Item) Reflection.newInstance(item.getClass());
			if (!(item instanceof Artifact)) {
				for (int i = 0; i < Math.max(0, item.trueLevel()) / 2; i++) carryItem.upgrade();
			}
			carryItem.cursed = false;
		}
		GamesInProgress.selectedClass = hero.heroClass;
		Dungeon.daily = Dungeon.dailyReplay = false;
		InterlevelScene.curTransition = null;
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene(InterlevelScene.class, new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {
				//só aqui a tela antiga já fechou e o turno em andamento terminou
				Dungeon.deleteGame(GamesInProgress.curSlot, true);
				Dungeon.hero = null;
			}

			@Override
			public void afterCreate() {}
		});
	}

	/** chamado ao criar um jogo novo */
	public static void applyCarry() {
		if (carryTimeline == 0) return;
		State s = state(Dungeon.hero);
		s.timeline = carryTimeline;
		s.bonuses = carryBonuses;
		if (carryItem != null) {
			carryItem.identify();
			carryItem.collect();
		}
		if (carryBlade != null) {
			carryBlade.collect();
			GLog.p("A Lâmina de Aldric voltou com você. Ela cresce +1 a cada nível que você ganhar.");
		}
		Dungeon.hero.updateHT(true);
		GLog.p("Linha do Tempo " + carryTimeline + ".");
		carryTimeline = carryBonuses = 0;
		carryItem = null;
		carryBlade = null;
	}
}
