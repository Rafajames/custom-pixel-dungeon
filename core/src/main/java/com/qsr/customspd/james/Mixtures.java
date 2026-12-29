package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.effects.Splash;
import com.qsr.customspd.effects.particles.BlastParticle;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Misturas do Mestre das Misturas (James aprovou a lista em 27/12): dois frascos do alambique viram uma poção que só ele
 * faz. O talento Mistura Instável libera duas por ponto, na ordem da lista. As três primeiras são jogadas; as outras, bebidas.
 */
public final class Mixtures {

	private Mixtures() {}

	public static final int CLOUD = 0, STEAM = 1, SHARDS = 2, SHELL = 3, SHADOW = 4, GIANT = 5, COUNT = 6;

	private static final int[][] PAIR = {{Alchemist.FIRE, Alchemist.TOXIC}, {Alchemist.FIRE, Alchemist.FROST},
			{Alchemist.FROST, Alchemist.STRENGTH}, {Alchemist.HEALING, Alchemist.PARALYTIC},
			{Alchemist.HASTE, Alchemist.INVISIBILITY}, {Alchemist.STRENGTH, Alchemist.FIRE}};

	private static final GeneralAsset[] IMAGE = {GeneralAsset.BREW_INFERNAL, GeneralAsset.BREW_SHOCKING, GeneralAsset.BREW_BLIZZARD,
			GeneralAsset.ELIXIR_HONEY, GeneralAsset.ELIXIR_ARCANE, GeneralAsset.ELIXIR_MIGHT};

	private static final String[] NAME = {Tr.n("explosive cloud"), Tr.n("scalding steam"), Tr.n("ice shards"), Tr.n("living shell"),
			Tr.n("shadow step"), Tr.n("giant's blood")};

	private static final String[] ABOUT = {Tr.n("The gas spreads and explodes."), Tr.n("Hurts and blinds everyone in a wide area."),
			Tr.n("Freezes the target, and the pieces of ice hurt whoever is near it."), Tr.n("A skin of stone that heals while it lasts."),
			Tr.n("Vanishes and runs, and brews hidden and faster."), Tr.n("Grows, hits harder and sets on fire whatever he strikes.")};

	public static boolean unlocked(Hero hero, int mix) {
		return mix < 2 * hero.pointsInTalent(Talent.AL_UNSTABLE);
	}

	public static boolean thrown(int mix) {
		return mix <= SHARDS;
	}

	public static boolean ready(Alembic alembic, int mix) {
		return alembic.count(PAIR[mix][0]) > 0 && alembic.count(PAIR[mix][1]) > 0;
	}

	/** quantas dá para fazer com os frascos prontos */
	static int count(Alembic alembic, int mix) {
		return Math.min(alembic.count(PAIR[mix][0]), alembic.count(PAIR[mix][1]));
	}

	public static String name(int mix) {
		return Tr.t(NAME[mix]);
	}

	/** o que faz e de que é feita */
	public static String about(int mix) {
		return Tr.t(ABOUT[mix]) + "\n\n" + Tr.t("Made of: %1$s and %2$s.", Alchemist.potion(PAIR[mix][0]).name(), Alchemist.potion(PAIR[mix][1]).name());
	}

	public static void use(final Alembic alembic, final Hero hero, final int mix) {
		if (!ready(alembic, mix)) return;
		if (thrown(mix)) {
			GameScene.selectCell(new CellSelector.Listener() {
				@Override
				public void onSelect(Integer target) {
					if (target == null || !hero.ready || !ready(alembic, mix)) return;
					if (!alembic.steady(hero)) spend(alembic, mix);
					new Flask(mix).cast(hero, target);
				}
				@Override
				public String prompt() {
					return Tr.t("Choose where to throw");
				}
			});
		} else if (hero.ready) {
			spend(alembic, mix);
			hero.busy();
			hero.spend(Tonic.sip(hero));
			drink(hero, mix);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			hero.sprite.operate(hero.pos);
		}
	}

	private static void spend(Alembic alembic, int mix) {
		alembic.take(PAIR[mix][0]);
		alembic.take(PAIR[mix][1]);
	}

	/** os dois efeitos juntos, pelo tempo inteiro, mesmo sem o talento do elemento */
	public static void drink(Hero hero, int mix) {
		Alchemist.onFlaskDrunk(hero);
		if (mix == SHADOW) {
			Buff.prolong(hero, Invisibility.class, Tonic.TURNS);
			Buff.prolong(hero, Haste.class, Tonic.TURNS);
		}
		Tonic.mix(hero, PAIR[mix][0], PAIR[mix][1], mix == GIANT);
	}

	public static void burst(Hero hero, int mix, int cell) {
		Alchemist.fumes(hero);
		Tonic.reveal(hero);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		int radius = mix == STEAM ? 3 : 2;
		ArrayList<Char> near = Alchemist.enemiesNear(cell, radius);
		if (!near.isEmpty()) ClassSpecial.onFlask(hero);
		if (mix == SHARDS) {
			shards(hero, cell, near);
			return;
		}
		Sample.INSTANCE.play(mix == CLOUD ? Assets.Sounds.BLAST : Assets.Sounds.BURNING);
		int w = Dungeon.level.width();
		for (int dy = -radius; dy <= radius; dy++) for (int dx = -radius; dx <= radius; dx++) {
			int c = cell + dx + dy * w;
			if (!Dungeon.level.insideMap(c) || Dungeon.level.solid[c] || !Dungeon.level.heroFOV[c]) continue;
			if (mix == CLOUD) {
				CellEmitter.get(c).start(Speck.factory(Speck.TOXIC), 0.1f, 4);
				if (Math.abs(dx) + Math.abs(dy) <= radius) CellEmitter.get(c).burst(BlastParticle.FACTORY, 6);
			} else CellEmitter.get(c).start(Speck.factory(Speck.STEAM), 0.12f, 6);
		}
		for (Char ch : near) {
			//dois frascos num só: a explosão bate como dois
			Alchemist.hurt(hero, ch, mix == CLOUD ? 2 * Alchemist.BURST : Alchemist.BURST);
			if (!ch.isAlive()) continue;
			if (mix == CLOUD) Buff.affect(ch, Burning.class).reignite(ch);
			else Buff.prolong(ch, Blindness.class, 8f);
		}
	}

	private static void shards(Hero hero, int cell, ArrayList<Char> near) {
		if (Dungeon.level.heroFOV[cell]) {
			Splash.at(cell, 0xB2D6FF, 12);
			Fx.iceShatter(cell);
		}
		for (Char ch : near) {
			if (ch.pos != cell) Fx.iceShatter(ch.pos);
			Alchemist.hurt(hero, ch, ch.pos == cell ? 2 * Alchemist.BURST : Alchemist.BURST);
			//gela depois do dano, que quebraria o gelo
			if (ch.pos == cell && ch.isAlive()) Buff.affect(ch, Frost.class, 5f);
		}
	}

	/** a mistura em voo e no menu */
	public static class Flask extends Item {

		private int mix = 0;

		public Flask() {}

		public Flask(int mix) {
			this.mix = mix;
		}

		@Override
		public Asset image() {
			return IMAGE[mix];
		}

		@Override
		public String name() {
			return Mixtures.name(mix);
		}

		@Override
		public int throwPos(Hero user, int dst) {
			return Alembic.reach(user, super.throwPos(user, dst));
		}

		@Override
		public float castDelay(Char user, int dst) {
			return super.castDelay(user, dst) * Tonic.time(user);
		}

		@Override
		public void onThrow(int cell) {
			Dungeon.level.pressCell(cell);
			burst(curUser, mix, cell);
		}
	}
}
