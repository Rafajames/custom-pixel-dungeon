package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.actors.mobs.npcs.NPC;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.particles.ShadowParticle;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.scrolls.ScrollOfRemoveCurse;
import com.qsr.customspd.items.scrolls.ScrollOfUpgrade;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Sanctum;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.scenes.InterlevelScene;
import com.qsr.customspd.sprites.CharSprite;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * A história do jogo: Sir Aldric (o guarda da vila, hoje o Cavaleiro Caído), a irmã dele, a Sacerdotisa Brígida,
 * as cinco pessoas para resgatar (uma por região) e o final no Santuário Partido.
 * Plano aprovado pelo James em 12/12/2026 (documento "História e final do Abyss Pixel Dungeon").
 */
public class Story {

	// ---------- textos

	public static final String PRIESTESS_INTRO =
			"Meu irmão, Sir Aldric, era o guarda desta vila. Ele desceu atrás do Amuleto de Yendor e nunca voltou. "
			+ "Desde então, gente daqui some lá embaixo. Traga o amuleto e eu acabo com essa sombra.";

	static final String RITUAL =
			"Brígida ergue o amuleto e começa a purificação. As runas do templo acendem...\n\n"
			+ "De repente o amuleto solta fios de sombra que se enrolam nela. O chão some debaixo dos seus pés "
			+ "e tudo fica roxo. Você está sendo puxado para outro lugar.";

	static final String ARRIVAL =
			"Uma sala de pedra fria, fora do mundo. No alto, Brígida está presa no altar, enrolada pela sombra do amuleto. "
			+ "Uma barreira de cristais fecha o caminho até ela.\n\n"
			+ "Entre você e o altar, uma armadura enorme se levanta. Os olhos roxos você conhece dos desenhos da vila: "
			+ "é Sir Aldric.";

	static final String ALDRIC_FALLS =
			"A armadura cai de joelhos. Por um instante a luz roxa some dos olhos.\n\n"
			+ "Aldric: \"Eu... tentei guardar o amuleto longe dela. Ele me devorou por dentro. "
			+ "Salve minha irmã. Não deixe que ele pegue mais ninguém.\"\n\n"
			+ "Os cristais da barreira racham e se desfazem.";

	static final String ALDRIC_ALL =
			"\n\nAldric olha para você: \"Eila, Cadoc, Ronan, Ysolde... você trouxe todos de volta. "
			+ "E o Tam... diga a ele que eu me lembrei.\"";

	static final String FREED =
			"Você rompe os fios de sombra. Brígida cai nos seus braços, fraca, mas viva. "
			+ "O amuleto pulsa, sem força, no altar.\n\n"
			+ "Brígida: \"Ele ainda estava lá dentro, não estava? Obrigada por trazê-lo de volta, mesmo que por um instante.\"";

	// ---------- o ritual (vila -> Santuário)

	public static boolean sanctumExists() {
		return Dungeon.layout != null && Dungeon.layout.getDungeon().containsKey(Sanctum.NAME);
	}

	/** a Sacerdotisa começa o ritual; o amuleto a prende e leva todos para o Santuário */
	static void ritual(final Hero hero, final int priestessPos) {
		Fx.vortex(priestessPos, 0x9944CC, 2.5f);
		Camera.main.shake(3f, 1f);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
		GameScene.show(new WndOptions("O ritual", RITUAL, "...") {
			@Override
			protected void onSelect(int index) {
				Ending.state(hero).ritual = true;
				InterlevelScene.mode = InterlevelScene.Mode.RETURN;
				InterlevelScene.returnLevel = Sanctum.NAME;
				InterlevelScene.returnPos = Sanctum.start();
				Game.switchScene(InterlevelScene.class);
			}
		});
	}

	/** volta para a vila (depois da escolha final, se o jogador continuar) */
	public static void backToTown() {
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnLevel = "Town";
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}

	/** chamado ao chegar num andar (Dungeon.switchLevel) */
	public static void onArrive(Level level, int heroPos) {
		if (Dungeon.hero == null) return;
		if (level instanceof Sanctum) {
			Ending.State s = Ending.state(Dungeon.hero);
			if (!s.defeated && !s.sanctumSeen) {
				s.sanctumSeen = true;
				Game.runOnRenderThread(new Callback() {
					@Override public void call() { GameScene.show(new WndMessage(ARRIVAL)); }
				});
			}
			return;
		}
		Captive.ensure(level, heroPos);
		Rescued.ensureInTown(level, heroPos);
		FakeAmulet.onArrive(level, heroPos);
	}

	/** o Cavaleiro Caído morreu no Santuário: a barreira cai e Aldric fala */
	static void guardianFell() {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m instanceof Barrier) {
				Fx.burst(m.pos, 0xC080FF, 10);
				m.die(null);
			}
		}
		Hero hero = Dungeon.hero;
		String text = ALDRIC_FALLS + (Ending.state(hero).rescued == ALL ? ALDRIC_ALL : "");
		GameScene.show(new WndMessage(text));
		GLog.p("A barreira caiu. Vá até Brígida, no altar.");
	}

	// ---------- a Sacerdotisa presa no altar

	public static class Bound extends NPC {

		{
			spriteClass = BoundSprite.class;
			properties.add(Property.IMMOVABLE);
		}

		@Override public String name() { return "Brígida, a Sacerdotisa"; }
		@Override public String description() {
			return Ending.state(Dungeon.hero).freed ? "A Sacerdotisa da vila, livre da sombra."
					: "Presa no altar, enrolada pela sombra do amuleto.";
		}
		@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
		@Override protected Char chooseEnemy() { return null; }
		@Override public void damage(int dmg, Object src) {}
		@Override public boolean add(Buff buff) { return false; }
		@Override public boolean reset() { return true; }
		@Override protected boolean act() { spend(TICK); return true; }

		@Override
		public boolean interact(Char c) {
			if (c != Dungeon.hero) return true;
			final Hero hero = Dungeon.hero;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					Ending.State s = Ending.state(hero);
					if (!s.defeated) {
						GameScene.show(new WndMessage("Brígida mal consegue falar: \"Aldric... ele não é mais ele. Cuidado!\""));
					} else if (!s.freed) {
						s.freed = true;
						if (sprite instanceof BoundSprite) ((BoundSprite) sprite).release();
						Fx.burst(pos, 0xFFFFFF, 14);
						GameScene.show(new WndOptions("Brígida", FREED, "Continuar") {
							@Override protected void onSelect(int index) {
								if (s.purified == 0) Ending.chooseFate(hero);
								else Ending.chooseEnd(hero);
							}
						});
					} else if (s.purified == 0) {
						Ending.chooseFate(hero);
					} else {
						Ending.chooseEnd(hero);
					}
				}
			});
			return true;
		}
	}

	public static class BoundSprite extends VillagerSprite.Priestess {
		private Emitter aura;

		@Override
		public void link(Char ch) {
			super.link(ch);
			if (Dungeon.hero != null && !Ending.state(Dungeon.hero).freed) {
				hardlight(0.75f, 0.5f, 1f);
				aura = emitter();
				aura.pour(ShadowParticle.UP, 0.08f);
			}
		}

		void release() {
			resetColor();
			if (aura != null) aura.on = false;
		}

		@Override
		public void kill() {
			super.kill();
			if (aura != null) aura.on = false;
		}
	}

	// ---------- a barreira de cristais (cai quando o Cavaleiro morre)

	public static class Barrier extends Mob {
		{
			spriteClass = FixedSprite.CrystalSprite.class;
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
			EXP = 0;
			state = PASSIVE;
			alignment = Alignment.NEUTRAL;
			HP = HT = 1;
		}
		@Override public String name() { return "Barreira de cristal"; }
		@Override public String description() { return "Cristais da sombra do amuleto. Só caem quando o Cavaleiro Caído morrer."; }
		@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
		@Override public void damage(int dmg, Object src) {}
		@Override public boolean add(Buff buff) { return false; }
		@Override protected boolean act() { spend(TICK); return true; }
		@Override public void beckon(int cell) {}
	}

	// ---------- resgates: uma pessoa por região

	public static final int EILA = 0, CADOC = 1, RONAN = 2, YSOLDE = 3, TAM = 4;
	public static final int ALL = 31;
	/** andar (número mostrado) de cada resgate: Colmeia, Prisão, Gelo, Torres, Vazio */
	public static final int[] FLOORS = {10, 30, 61, 87, 119};
	static final String[] NAMES = {"Eila", "Irmão Cadoc", "Ronan", "Ysolde", "Tam"};
	static final String[] FOUND = {
			"Uma moça desacordada, presa numa teia grossa. É Eila, a filha do pescador da vila.",
			"Um monge magro, trancado numa cela imunda. Ele mal abre os olhos.",
			"Um mineiro congelado dentro de um bloco de gelo. Ainda respira, devagar.",
			"Uma maga desmaiada dentro de uma barreira de luz que se apaga e acende.",
			"Um rapaz com o escudo da vila, caído numa poça de sangue. É Tam, o escudeiro de Aldric.",
	};
	static final String[] ACTION = {"Cortar a teia", "Abrir a cela", "Quebrar o gelo", "Desfazer a barreira", "Ajudar Tam"};
	static final String[] TELL = {
			"Eila: \"Obrigada! Eu vi Sir Aldric descer aqui, anos atrás. Tinha uma luz roxa no peito... Vou voltar para a vila.\"",
			"Cadoc: \"O amuleto escolhe um guardião e devora a alma dele aos poucos. Foi o que os antigos escreveram. "
					+ "Que os deuses protejam Aldric.\" Ele te entrega um pergaminho e some num brilho.",
			"Ronan: \"Eu lutei do lado de Aldric aqui no gelo. No fim ele já não reconhecia ninguém, nem a mim.\" "
					+ "Ele te dá uma pedra de forja e volta para a superfície.",
			"Ysolde: \"Você sabia que a Sacerdotisa é irmã de Aldric? Ela sabe mais do que disse. "
					+ "Tome cuidado com o ritual.\" Ela te dá um pergaminho e se teletransporta.",
			"Tam tosse sangue: \"Não dá mais para mim... Leve o diário dele. Aldric ainda luta lá dentro da armadura. "
					+ "Não deixe... a irmã dele... sozinha.\" Tam fecha os olhos e não acorda mais.",
	};

	static Item reward(int who) {
		switch (who) {
			case EILA: return new PotionOfHealing().quantity(2);
			case CADOC: return new ScrollOfRemoveCurse();
			case RONAN: return new Fragments().quantity(15);
			case YSOLDE: return new ScrollOfUpgrade();
			default: return null;
		}
	}

	static boolean rescued(int who) {
		return Dungeon.hero != null && (Ending.state(Dungeon.hero).rescued & (1 << who)) != 0;
	}

	static int whoHere(String levelName) {
		if (levelName == null || !Floors.common(levelName)) return -1;
		int n = Floors.number(levelName);
		for (int i = 0; i < FLOORS.length; i++) if (FLOORS[i] == n) return i;
		return -1;
	}

	/** a pessoa presa, no andar dela, até ser resgatada */
	public static abstract class Captive extends NPC {
		{
			properties.add(Property.IMMOVABLE);
		}
		abstract int who();

		@Override public String name() { return NAMES[who()]; }
		@Override public String description() { return FOUND[who()] + " " + RescueTasks.TASK[who()]; }
		@Override public int defenseSkill(Char enemy) { return INFINITE_EVASION; }
		@Override protected Char chooseEnemy() { return null; }
		@Override public void damage(int dmg, Object src) {}
		@Override public boolean add(Buff buff) { return false; }
		@Override public boolean reset() { return true; }
		@Override
		protected boolean act() {
			//fogo encostado derrete o gelo de Ronan sozinho
			if (who() == RONAN && ice < RescueTasks.ICE_HITS && RescueTasks.fireNear(pos)) {
				melt();
				GLog.p("O fogo derreteu o gelo em volta de Ronan!");
			}
			spend(TICK);
			return true;
		}

		/** golpes já dados no gelo de Ronan (5 = livre) */
		int ice;

		void melt() {
			ice = RescueTasks.ICE_HITS;
			if (sprite instanceof FrozenMan) ((FrozenMan) sprite).melt();
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("ice", ice);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			ice = bundle.getInt("ice");
		}

		static void ensure(Level level, int heroPos) {
			int who = whoHere(Dungeon.levelName);
			if (who < 0 || rescued(who)) return;
			for (Mob m : level.mobs) if (m instanceof Captive) return;
			Captive c = make(who);
			int entrance = level.getTransition(null) == null ? heroPos : level.getTransition(null).cell();
			//longe da chegada, num canto livre
			for (int t = 0; t < 400 && c.pos < 0; t++) {
				int cell = Random.Int(level.length());
				if (Place.roomy(level, cell, heroPos) && RescueTasks.fits(level, who, cell) && level.distance(cell, entrance) >= 10 - t / 50) c.pos = cell;
			}
			if (c.pos < 0) c.pos = Place.near(level, entrance, 2, 12, cell -> Place.roomy(level, cell, heroPos) && RescueTasks.fits(level, who, cell));
			if (c.pos < 0) return;
			level.mobs.add(c);
			RescueTasks.setUp(level, c, heroPos);
		}

		static Captive make(int who) {
			switch (who) {
				case EILA: return new CaptiveEila();
				case CADOC: return new CaptiveCadoc();
				case RONAN: return new CaptiveRonan();
				case YSOLDE: return new CaptiveYsolde();
				default: return new CaptiveTam();
			}
		}

		{
			pos = -1;
		}

		@Override
		public boolean interact(Char c) {
			if (c != Dungeon.hero) return true;
			final Hero hero = Dungeon.hero;
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndOptions(name(), description(), RescueTasks.action(Captive.this), "Agora não") {
						@Override protected void onSelect(int index) {
							if (index == 0 && RescueTasks.ready(Captive.this, hero)) rescue(hero);
						}
					});
				}
			});
			return true;
		}

		void rescue(Hero hero) {
			final int who = who();
			Ending.state(hero).rescued |= 1 << who;
			Item item = reward(who);
			if (item != null && !item.collect()) Dungeon.level.drop(item, hero.pos).sprite.drop();
			RescueTasks.release(this);
			GameScene.show(new WndMessage(TELL[who]));
			if (who == TAM) {
				GLog.n("Tam morreu. Você guarda o diário de Aldric.");
				destroy();
				if (sprite != null) sprite.die();
			} else {
				GLog.p(NAMES[who] + " foi salvo e volta para a vila.");
				Fx.vortex(pos, 0x7B3FE4, 1.2f);
				destroy();
				if (sprite != null) sprite.killAndErase();
			}
		}
	}

	public static class CaptiveEila extends Captive { { spriteClass = LyingGirl.class; } @Override int who() { return EILA; } }
	public static class CaptiveCadoc extends Captive { { spriteClass = LyingElder.class; } @Override int who() { return CADOC; } }
	public static class CaptiveRonan extends Captive { { spriteClass = FrozenMan.class; } @Override int who() { return RONAN; } }
	public static class CaptiveYsolde extends Captive { { spriteClass = LyingWoman.class; } @Override int who() { return YSOLDE; } }
	public static class CaptiveTam extends Captive { { spriteClass = LyingBoy.class; } @Override int who() { return TAM; } }

	/** deitado no chão (desacordado) */
	static void lie(CharSprite s) {
		s.origin.set(s.width / 2, s.height / 2);
		s.angle = 90;
	}

	public static class LyingGirl extends VillagerSprite.Girl {
		@Override public void link(Char ch) { super.link(ch); lie(this); tint(0.85f, 0.85f, 0.85f, 0.35f); }
	}
	public static class LyingElder extends VillagerSprite.Elder {
		@Override public void link(Char ch) { super.link(ch); lie(this); }
	}
	public static class FrozenMan extends VillagerSprite.Man {
		boolean frozen;
		@Override
		public void link(Char ch) {
			super.link(ch);
			if (ch instanceof Captive && ((Captive) ch).ice >= RescueTasks.ICE_HITS) return;
			frozen = true;
			hardlight(0.55f, 0.8f, 1.2f);
			RescueTasks.ice(this);
		}
		void melt() {
			if (!frozen) return;
			frozen = false;
			resetColor();
			paused = false;
			RescueTasks.uncover(this);
			com.qsr.customspd.effects.Splash.at(center(), 0xCCEEFF, 12);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		}
		@Override public void update() { super.update(); if (frozen && curAnim == idle) paused = true; }
	}
	public static class LyingWoman extends VillagerSprite.Woman {
		@Override
		public void link(Char ch) {
			super.link(ch);
			lie(this);
			if (Dungeon.level != null && RescueTasks.alive(RescueTasks.RuneCrystal.class) > 0) {
				hardlight(0.9f, 0.7f, 1.1f);
				RescueTasks.Overlay o = RescueTasks.under(this, GeneralAsset.JAMES_RUNE_CIRCLE);
				if (o != null) o.hardlight(0.75f, 0.45f, 1.3f);
			}
		}
	}
	public static class LyingBoy extends VillagerSprite.Boy {
		@Override public void link(Char ch) { super.link(ch); lie(this); tint(0.6f, 0f, 0f, 0.25f); RescueTasks.under(this, GeneralAsset.JAMES_BLOOD_POOL); }
	}

	/** quem foi salvo mora na vila e conta o que sabe */
	public static abstract class Rescued extends Villager {
		abstract int who();
		@Override String label() { return NAMES[who()]; }
		@Override int range() { return 2; }
		@Override public String description() { return "Você salvou essa pessoa na masmorra."; }

		static void ensureInTown(Level level, int heroPos) {
			if (!"Town".equals(Dungeon.levelName)) return;
			for (int who = EILA; who <= YSOLDE; who++) {
				if (!rescued(who)) continue;
				boolean here = false;
				for (Mob m : level.mobs) if (m instanceof Rescued && ((Rescued) m).who() == who) here = true;
				if (here) continue;
				Rescued r = who == EILA ? new RescuedEila() : who == CADOC ? new RescuedCadoc() : who == RONAN ? new RescuedRonan() : new RescuedYsolde();
				int cell = Place.near(level, level.getTransition(null).cell(), 3, 12, c -> Place.roomy(level, c, heroPos) && Actor.findChar(c) == null);
				if (cell < 0) continue;
				r.pos = cell;
				level.mobs.add(r);
			}
		}
	}

	public static class RescuedEila extends Rescued {
		{ spriteClass = VillagerSprite.Girl.class; }
		@Override int who() { return EILA; }
		@Override String[] lines() { return new String[]{
				"Ainda sonho com aquelas teias. Obrigada por me tirar de lá.",
				"Meu pai chorou quando me viu. Você é bem-vindo na nossa casa sempre.",
				"Sir Aldric tinha uma luz roxa no peito. Era o amuleto, eu tenho certeza."}; }
	}
	public static class RescuedCadoc extends Rescued {
		{ spriteClass = VillagerSprite.Elder.class; }
		@Override int who() { return CADOC; }
		@Override String[] lines() { return new String[]{
				"Os antigos chamavam o amuleto de \"o que escolhe\". Ele sempre quer um guardião.",
				"Rezo por Aldric todas as noites. E por você também.",
				"Se a Sacerdotisa começar o ritual, fique perto dela."}; }
	}
	public static class RescuedRonan extends Rescued {
		{ spriteClass = VillagerSprite.Man.class; }
		@Override int who() { return RONAN; }
		@Override String[] lines() { return new String[]{
				"Meus dedos ainda não esquentaram direito.",
				"Aldric me salvou uma vez lá embaixo. Depois, não me reconhecia mais.",
				"Se encontrar o Tam, o escudeiro dele, diga que eu estou vivo."}; }
	}
	public static class RescuedYsolde extends Rescued {
		{ spriteClass = VillagerSprite.Woman.class; }
		@Override int who() { return YSOLDE; }
		@Override String[] lines() { return new String[]{
				"A magia do amuleto não purifica: ela prende. Tome cuidado.",
				"Brígida e Aldric cresceram nesta vila. Ela nunca deixou de esperar por ele.",
				"Estou estudando um jeito de enfraquecer a sombra. Volte depois."}; }
	}

	// ---------- salvar o estado (campos ficam em Ending.State)

	static void store(Ending.State s, Bundle b) {
		b.put("ritual", s.ritual);
		b.put("freed", s.freed);
		b.put("sanctumSeen", s.sanctumSeen);
		b.put("rescued", s.rescued);
	}

	static void restore(Ending.State s, Bundle b) {
		s.ritual = b.getBoolean("ritual");
		s.freed = b.getBoolean("freed");
		s.sanctumSeen = b.getBoolean("sanctumSeen");
		s.rescued = b.getInt("rescued");
	}
}
