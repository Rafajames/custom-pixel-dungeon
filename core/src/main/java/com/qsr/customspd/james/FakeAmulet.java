package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.features.LevelTransition;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

/**
 * O amuleto falso (ideia do James): o chefe do andar 27 deixa um "Amuleto de Yendor". Na vila, a Sacerdotisa
 * tenta purificá-lo e descobre que é falso: a sombra dele a prende. Voltando ao andar 27, o herói acha uma
 * passagem secreta que leva adiante. Um pergaminho no andar 30 liberta a Sacerdotisa.
 *
 * Etapas em Ending.State.fake: 0 nada, 1 amuleto caiu, 2 Sacerdotisa presa, 3 passagem aberta, 4 Sacerdotisa livre.
 */
public class FakeAmulet extends Item {

	public static final int NONE = 0, DROPPED = 1, TRAPPED = 2, PASSAGE = 3, FREE = 4;
	/** andar (número mostrado) do chefe que deixa o amuleto e do pergaminho */
	static final int SCROLL_FLOOR = 30;

	{
		image = GeneralAsset.AMULET;
		unique = true;
		levelKnown = true;
		cursedKnown = true;
	}

	@Override public String name() { return "Amuleto de Yendor"; }
	@Override public String desc() {
		return "O amuleto lendário! Ou parece ser... Ele pesa menos do que deveria e esfria a mão de quem o segura. "
				+ "Leve-o à Sacerdotisa, na vila: só ela sabe purificá-lo.";
	}
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }

	public static int stage(Hero hero) {
		return hero == null ? NONE : Ending.state(hero).fake;
	}

	/** a Sacerdotisa está presa pela sombra do amuleto falso */
	public static boolean trapped() {
		int s = stage(Dungeon.hero);
		return s == TRAPPED || s == PASSAGE;
	}

	static String bossFloor() {
		return Regions.floor(Regions.BOSS[0]);
	}

	static boolean onBossFloor() {
		return Regions.fits() && Dungeon.levelName != null && Dungeon.levelName.equals(bossFloor());
	}

	// ---------- 1: o chefe do andar 27 cai e deixa o amuleto

	/** chamado por Towns.onDeath no chefe da região 1; true = a história tomou conta (sem portal para o povoado ainda) */
	static boolean bossFell(Mob boss) {
		Ending.State s = Ending.state(Dungeon.hero);
		if (s.fake != NONE) return false;
		s.fake = DROPPED;
		Dungeon.level.drop(new FakeAmulet(), boss.pos).sprite.drop();
		Portal back = Towns.gate(Dungeon.level, -1, Dungeon.hero.pos);
		if (back != null) GameScene.add(back);
		GLog.p("O chefe caiu e deixou... o Amuleto de Yendor?! Um portal se abriu de volta para a vila.");
		return true;
	}

	/** a saída do andar 27 fica fechada até a Sacerdotisa ser presa e a passagem aparecer */
	public static boolean blocks(LevelTransition t) {
		if (!onBossFloor() || t.type != LevelTransition.Type.REGULAR_EXIT) return false;
		int s = stage(Dungeon.hero);
		if (s != DROPPED && s != TRAPPED) return false;
		GLog.w(s == DROPPED ? "Uma magia fecha a descida. Leve o amuleto à Sacerdotisa, na vila."
				: "A descida continua fechada... mas algo mudou neste andar. Procure nas paredes.");
		return true;
	}

	// ---------- 2: na vila, a Sacerdotisa tenta purificar e é presa

	/** conversa com a Sacerdotisa; true se a história do amuleto falso respondeu */
	static boolean talk(final Priestess priestess, final Hero hero) {
		final Ending.State s = Ending.state(hero);
		final FakeAmulet amulet = hero.belongings.getItem(FakeAmulet.class);
		if (s.fake == DROPPED && amulet != null) {
			GameScene.show(new WndOptions("Brígida, a Sacerdotisa",
					"O amuleto! Você o encontrou tão cedo? Deixe-me purificá-lo antes que a sombra dele se espalhe.",
					"Entregar o amuleto", "Ainda não") {
				@Override
				protected void onSelect(int index) {
					if (index == 0) trap(priestess, hero, amulet);
				}
			});
			return true;
		}
		if (s.fake == TRAPPED || s.fake == PASSAGE) {
			final FreeScroll scroll = hero.belongings.getItem(FreeScroll.class);
			if (scroll != null) {
				scroll.detachAll(hero.belongings.backpack);
				s.fake = FREE;
				if (priestess.sprite instanceof Priestess.TrapSprite) ((Priestess.TrapSprite) priestess.sprite).free();
				Fx.burst(priestess.pos, 0xFFFFFF, 16);
				Fx.ring(priestess.pos, 0xFFE9A0, 2f);
				Sample.INSTANCE.play(Assets.Sounds.READ);
				GameScene.show(new WndMessage("Você lê o Pergaminho da Libertação. As palavras queimam a sombra, que se desfaz em fumaça.\n\n"
						+ "Brígida: \"Obrigada... Aquele amuleto era uma isca. O verdadeiro está muito mais fundo, "
						+ "no fim da masmorra. Quando o encontrar, traga-o para mim.\""));
				GLog.p("A Sacerdotisa está livre!");
				return true;
			}
			GameScene.show(new WndMessage("Brígida está presa num círculo de sombra e mal consegue falar:\n\n"
					+ "\"O amuleto era falso... uma armadilha. Dizem que no andar " + SCROLL_FLOOR
					+ " há um pergaminho capaz de quebrar esta sombra. Traga-o para mim.\""));
			return true;
		}
		return false;
	}

	static void trap(Priestess priestess, Hero hero, FakeAmulet amulet) {
		Ending.State s = Ending.state(hero);
		amulet.detachAll(hero.belongings.backpack);
		s.fake = TRAPPED;
		Fx.vortex(priestess.pos, 0x9944CC, 2.5f);
		Camera.main.shake(3f, 1f);
		Sample.INSTANCE.play(Assets.Sounds.CURSED);
		if (priestess.sprite instanceof Priestess.TrapSprite) ((Priestess.TrapSprite) priestess.sprite).trap();
		GameScene.show(new WndMessage("Brígida começa o ritual... e o amuleto se desfaz em sombra nas mãos dela!\n\n"
				+ "\"É FALSO! É uma armadilha!\" A sombra se enrola nela e a prende no chão do templo.\n\n"
				+ "Algo estalou lá embaixo, no andar " + Regions.BOSS[0] + ". Talvez a armadilha tenha aberto mais do que esta prisão."));
		GLog.n("A Sacerdotisa foi presa pela sombra do amuleto falso.");
	}

	// ---------- 3 e 4: a passagem secreta no andar 27 e o pergaminho no andar 30

	/** chamado ao chegar num andar (Story.onArrive) */
	static void onArrive(final Level level, int heroPos) {
		if (Dungeon.hero == null || !Regions.fits()) return;
		final Ending.State s = Ending.state(Dungeon.hero);
		if (onBossFloor()) {
			if (s.fake == DROPPED || s.fake == TRAPPED) {
				//o portal de volta para a vila continua lá
				Portal back = Towns.gate(level, -1, heroPos);
				if (back != null) level.mobs.add(back);
			}
			if (s.fake == TRAPPED) openPassage(level, heroPos, s);
		}
		if (s.fake == PASSAGE && (s.fakeFlags & SCROLL_PLACED) == 0
				&& Dungeon.levelName != null && Dungeon.levelName.equals(Regions.floor(SCROLL_FLOOR))) {
			int cell = Place.near(level, heroPos, 4, 14, c -> level.passable[c] && !level.solid[c] && !level.pit[c]
					&& level.heaps.get(c) == null && level.getTransition(c) == null && level.findMob(c) == null);
			if (cell < 0) cell = Place.near(level, heroPos, 1, 30, c -> level.passable[c] && level.heaps.get(c) == null);
			if (cell >= 0) {
				level.drop(new FreeScroll(), cell);
				s.fakeFlags |= SCROLL_PLACED;
				Game.runOnRenderThread(new Callback() {
					@Override public void call() { GLog.p("Você sente uma luz neste andar: o pergaminho que pode libertar a Sacerdotisa está por aqui."); }
				});
			}
		}
	}

	static final int SCROLL_PLACED = 1;

	private static void openPassage(Level level, int heroPos, Ending.State s) {
		s.fake = PASSAGE;
		//a região 2 abre agora, com o portal para o povoado
		s.bossDown |= 1;
		for (Mob m : level.mobs.toArray(new Mob[0])) if (m instanceof Portal) level.mobs.remove(m);
		Portal gate = Towns.gate(level, 0, heroPos);
		if (gate != null) level.mobs.add(gate);
		//a passagem secreta: uma escada para baixo surge no chão, perto do herói
		int cell = Place.near(level, heroPos, 2, 6, c -> level.passable[c] && !level.solid[c] && !level.pit[c]
				&& level.map[c] != com.qsr.customspd.levels.Terrain.ENTRANCE && level.heaps.get(c) == null
				&& level.getTransition(c) == null && level.findMob(c) == null && c != heroPos);
		if (cell >= 0 && !Dungeon.layout.getDungeon().get(Dungeon.levelName).getExits().isEmpty()) {
			com.qsr.customspd.levels.Level.set(cell, com.qsr.customspd.levels.Terrain.EXIT, level);
			level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.REGULAR_EXIT, 0));
		}
		s.fakeFlags |= PASSAGE_NOTE;
		com.qsr.customspd.actors.buffs.Buff.affect(Dungeon.hero, Note.class);
	}

	static final int PASSAGE_NOTE = 2;

	/** mostra o aviso da passagem quando o andar já está na tela (no onArrive a tela ainda não existe) */
	public static class Note extends com.qsr.customspd.actors.buffs.Buff {
		{ actPriority = VFX_PRIO; }

		@Override
		public boolean act() {
			detach();
			final LevelTransition exit = passage();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (exit != null) {
						Fx.vortex(exit.cell(), 0x9944CC, 2f);
						Fx.burst(exit.cell(), 0x9944CC, 12);
					}
					Camera.main.shake(2f, 0.7f);
					Sample.INSTANCE.play(Assets.Sounds.ROCKS);
					GameScene.show(new WndMessage("O chão tremeu e uma passagem secreta se abriu: uma escada escondida desce para a escuridão!\n\n"
							+ "A sombra que prendeu a Sacerdotisa abriu o caminho. Um portal também leva ao povoado de " + Towns.NAMES[1] + ". "
							+ "Brígida ainda precisa de ajuda: o pergaminho que a liberta está no andar " + SCROLL_FLOOR + "."));
				}
			});
			return true;
		}
	}

	/** a escada da passagem secreta (a última saída do andar) */
	static LevelTransition passage() {
		LevelTransition last = null;
		for (LevelTransition t : Dungeon.level.transitions) if (t.type == LevelTransition.Type.REGULAR_EXIT) last = t;
		return last;
	}

	/** o Pergaminho da Libertação, no andar 30: entregue (lido) na Sacerdotisa, quebra a sombra */
	public static class FreeScroll extends Item {
		{
			image = GeneralAsset.SCROLL_BERKANAN;
			unique = true;
			levelKnown = true;
			cursedKnown = true;
		}

		@Override public String name() { return "Pergaminho da Libertação"; }
		@Override public String desc() {
			return "Um pergaminho que brilha com luz própria. Lido diante da Sacerdotisa, quebra a sombra que a prende. "
					+ "Volte à vila e fale com ela.";
		}
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xFFE9A0); }
	}
}
