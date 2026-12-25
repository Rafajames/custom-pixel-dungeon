package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.artifacts.Artifact;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Tesouro próprio de um personagem novo: ocupa a vaga de artefato, carrega e sobe de nível com o uso. */
public abstract class Treasure extends Artifact {

	private static final String AC_POWER = "POWER";
	private static final String AC_MENU = "MENU";

	{
		levelCap = 10;
		chargeCap = 100;
		charge = 100;
		unique = true;
		defaultAction = AC_POWER;
	}

	abstract String label();
	abstract String text();
	/** nome do botão; null quando o tesouro age sozinho */
	String verb() { return Tr.t("USE"); }
	int cost() { return 100; }
	/** carga ganha por turno */
	float regen() { return 0.7f; }
	/** executa o efeito; devolve false se não deu para usar */
	boolean use(Hero hero) { return false; }

	/** texto do botão de cima do menu de poderes; null = o tesouro não abre o menu */
	String menuLabel() { return null; }

	private boolean menu(Hero hero) {
		return hero != null && menuLabel() != null && Fists.byLevel(hero.heroClass);
	}

	//Lutador, Espectral e Invocador: tocar no tesouro abre o menu de poderes
	@Override
	public String defaultAction() {
		return menu(Dungeon.hero) ? AC_MENU : super.defaultAction();
	}

	@Override public String name() { return label(); }
	@Override public String desc() {
		return text() + (verb() == null ? "" : Tr.t("\n\nUsing it costs ") + cost() + Tr.t("% of its charge.")) + Tr.t(" The more it is used, the stronger it gets.");
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (verb() != null && isEquipped(hero) && !cursed) actions.add(AC_POWER);
		if (menu(hero)) actions.add(AC_MENU);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_MENU.equals(action)) return Tr.t("POWERS");
		return AC_POWER.equals(action) ? verb() : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_MENU.equals(action)) {
			final Treasure self = this;
			GameScene.show(new WndPowers(this, hero, verb() == null ? null : new WndPowers.Top() {
				@Override public String label() { return menuLabel() + (cost() > 0 && !Cheats.charges() ? " (" + charge + "%)" : ""); }
				@Override public void run(Hero h) { self.execute(h, AC_POWER); }
			}));
			return;
		}
		if (!AC_POWER.equals(action) || verb() == null) return;
		if (!isEquipped(hero)) {
			GLog.w(Tr.t("Equip the treasure first."));
		} else if (cursed || hero.buff(MagicImmune.class) != null) {
			GLog.w(Tr.t("The treasure doesn't respond."));
		} else if (Phasing.blocks(hero)) {
			return;
		} else if (charge < cost()) {
			GLog.w(Tr.t("Needs ") + cost() + Tr.t("% charge."));
		} else if (use(hero)) {
			spent();
			hero.spendAndNext(1f);
		}
	}

	void spent() {
		if (!Cheats.charges()) charge = Math.max(0, charge - cost());
		if (++exp >= 3 && level() < levelCap) {
			exp = 0;
			upgrade();
			GLog.p(name() + Tr.t(" grew stronger!"));
		}
		updateQuickslot();
	}

	void gain(float amount) {
		if (cursed || charge >= chargeCap) return;
		partialCharge += amount;
		while (partialCharge >= 1 && charge < chargeCap) {
			partialCharge--;
			charge++;
		}
		if (charge >= chargeCap) partialCharge = 0;
		updateQuickslot();
	}

	@Override
	public void charge(Hero target, float amount) {
		gain(4 * amount);
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Recharge();
	}

	public class Recharge extends ArtifactBuff {
		@Override
		public boolean act() {
			if (target.buff(MagicImmune.class) == null) gain(regen() * (1f + 0.05f * level()));
			spend(TICK);
			return true;
		}
	}

	/** o tesouro equipado deste tipo, ou null */
	public static <T extends Treasure> T of(Hero hero, Class<T> type) {
		if (hero == null || hero.belongings == null) return null;
		if (type.isInstance(hero.belongings.artifact)) return type.cast(hero.belongings.artifact);
		if (type.isInstance(hero.belongings.misc)) return type.cast(hero.belongings.misc);
		return null;
	}

	/** Lutador: cada golpe enche o combo */
	public static class ChampionBelt extends Treasure {
		{ image = GeneralAsset.JAMES_BELT; charge = 0; }
		String label() { return Tr.t("champion's sash"); }
		@Override String menuLabel() { return Tr.t("Champion's Blow"); }
		String text() { return Tr.t("Every hit you land fills the combo. When full, unleash a devastating blow on an adjacent enemy."); }
		@Override float regen() { return 0; }
		@Override boolean use(Hero hero) {
			for (Char ch : Hit.enemiesNear(hero.pos, 1)) {
				Fx.burst(ch.pos, 0xFFDD33, 40);
				Fx.ring(ch.pos, 0xFFFFFF, 2f);
				Camera.main.shake(6f, 0.5f);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				ch.damage(ClassEdge.strike(hero) * 5 + 4 * level(), this);
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 3f);
				return true;
			}
			GLog.w(Tr.t("There is no enemy next to you."));
			return false;
		}
	}

	/** Arqueiro: chuva de flechas e flechas especiais de volta */
	/** Arqueiro: guarda as flechas (munição dos poderes do arco). Começa cabendo 10 e cabe mais a cada nível;
	 *  sobe de nível com as flechas gastas. As flechas achadas ficam na mochila e passam sozinhas para a
	 *  aljava quando há espaço. O desenho mostra uma pena por tipo de flecha que o arco já liberou. */
	public static class Quiver extends Treasure {
		private static final GeneralAsset[] IMAGES = {GeneralAsset.JAMES_QUIVER, GeneralAsset.JAMES_QUIVER_1,
				GeneralAsset.JAMES_QUIVER_2, GeneralAsset.JAMES_QUIVER_3, GeneralAsset.JAMES_QUIVER_4,
				GeneralAsset.JAMES_QUIVER_5, GeneralAsset.JAMES_QUIVER_6};
		/** flechas gastas para subir um nível */
		private static final int USES_PER_LEVEL = 8;
		{ image = GeneralAsset.JAMES_QUIVER; charge = 0; }

		/** flechas guardadas */
		public int arrows = 0;
		private int used = 0;

		/** quantas flechas cabem: 10 e mais 5 por nível */
		public int capacity() { return 10 + 5 * level(); }

		String label() { return Tr.t("bolt quiver"); }

		/** James (20/12): os poderes da besta moram na aljava. Tocar na aljava abre o menu, como o domo do Clérigo. */
		public static final String AC_POWERS = "PODERES";

		/** a besta do herói (equipada ou na mochila), ou null */
		private static com.qsr.customspd.items.weapon.SpiritBow bow(Hero hero) {
			return hero == null || hero.belongings == null ? null
					: hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
		}

		private static boolean powers(Hero hero) {
			return hero != null && hero.heroClass == com.qsr.customspd.actors.hero.HeroClass.ARCHER && bow(hero) != null;
		}

		@Override
		public String defaultAction() {
			return powers(Dungeon.hero) ? AC_POWERS : super.defaultAction();
		}

		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> actions = super.actions(hero);
			if (powers(hero)) actions.add(AC_POWERS);
			return actions;
		}

		@Override
		public String actionName(String action, Hero hero) {
			return AC_POWERS.equals(action) ? Tr.t("POWERS") : super.actionName(action, hero);
		}

		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (AC_POWERS.equals(action) && powers(hero)) {
				GameScene.show(new WndBowPowers(bow(hero), hero));
			}
		}

		@Override String verb() { return null; }
		@Override float regen() { return 0; }
		String text() {
			return Tr.t("Holds the bolts used by the crossbow's powers: each power spends one bolt from here. The bolts you find stay in your backpack and move to the quiver by themselves when there is room.\n\nBolts: ") + arrows + Tr.t(" of ") + capacity() + Tr.t(". For every ") + USES_PER_LEVEL + Tr.t(" bolts spent it levels up and holds 5 more.\n\nThe feathers showing in it represent the bolt types your crossbow has already unlocked.");
		}

		@Override
		public String desc() { return text(); }

		@Override
		public com.qsr.customspd.assets.Asset image() {
			Hero hero = Dungeon.hero;
			int t = hero == null ? 0 : ArcaneBow.tier(hero);
			return IMAGES[Math.max(0, Math.min(IMAGES.length - 1, t))];
		}

		@Override
		public String status() {
			return Integer.toString(arrows);
		}

		/** puxa as flechas da mochila até encher */
		public void refill(Hero hero) {
			if (hero == null) return;
			Arrows a = hero.belongings.getItem(Arrows.class);
			if (a == null || arrows >= capacity()) return;
			int n = Math.min(a.quantity(), capacity() - arrows);
			arrows += n;
			if (n >= a.quantity()) a.detachAll(hero.belongings.backpack);
			else a.quantity(a.quantity() - n);
			updateQuickslot();
		}

		/** gasta uma flecha; false se a aljava está vazia */
		public boolean take(Hero hero) {
			if (arrows < 1) return false;
			arrows--;
			if (++used >= USES_PER_LEVEL && level() < levelCap) {
				used = 0;
				upgrade();
				GLog.p(Tr.t("The quiver got bigger! It now holds ") + capacity() + Tr.t(" bolts."));
			}
			refill(hero);
			updateQuickslot();
			return true;
		}

		private static final String ARROWS = "arrows", USED = "used";

		@Override
		public void storeInBundle(com.watabou.utils.Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(ARROWS, arrows);
			bundle.put(USED, used);
		}

		@Override
		public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
			super.restoreFromBundle(bundle);
			arrows = bundle.getInt(ARROWS);
			used = bundle.getInt(USED);
		}
	}

	/** Espectral: vira fantasma */
	public static class SpectralMask extends Treasure {
		{ image = GeneralAsset.JAMES_MASK; }
		String label() { return Tr.t("spectral mask"); }
		@Override String menuLabel() { return Tr.t("Become a specter"); }
		String text() { return Tr.t("You become a specter: you walk through walls, fall into pits unharmed and nothing affects you, but you can't attack. Shadow Step (without the strike) and Spectral Double still work."); }
		@Override boolean use(Hero hero) {
			Buff.prolong(hero, Phasing.class, 8f + level());
			Fx.vortex(hero.pos, 0x9966FF, 2f);
			Sample.INSTANCE.play(Assets.Sounds.MELD);
			return true;
		}
	}

	/** Invocador: um companheiro permanente */
	public static class PactBell extends Treasure {
		{ image = GeneralAsset.JAMES_BELL; }
		/** com o Necromante o Sino vira um crânio (James 23/12) */
		@Override public Asset image() {
			return Dungeon.hero != null && Dungeon.hero.subClass == HeroSubClass.NECROMANCER ? GeneralAsset.JAMES_BELL_SKULL : super.image();
		}
		String label() { return Tr.t("bell of pacts"); }
		@Override String menuLabel() { return Tr.t("Call companion"); }
		String text() { return Tr.t("Calls your companion. If it is already alive, restores its health.") + (Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.SUMMONER ? "\n\n" + Tr.t("The bell also keeps the equipment of your pact copies: choose a weapon or a wand, an armor and a posture for each one.") : ""); }
		/** o mesmo botão da Rosa Seca, para a Cópia do Pacto */
		private static final String AC_COPY = "COPY";
		@Override public ArrayList<String> actions(Hero hero) {
			ArrayList<String> actions = super.actions(hero);
			if (hero.heroClass == HeroClass.SUMMONER) actions.add(AC_COPY);
			return actions;
		}
		@Override public String actionName(String action, Hero hero) {
			return AC_COPY.equals(action) ? Tr.t("EQUIP COPY") : super.actionName(action, hero);
		}
		@Override public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (AC_COPY.equals(action)) GameScene.show(new WndPactCopy(this, hero));
		}
		@Override int cost() { return 80; }
		@Override boolean use(Hero hero) {
			Sample.INSTANCE.play(Assets.Sounds.ALERT);
			for (Object mob : Dungeon.level.mobs) {
				if (mob instanceof Servant.Companion) {
					Servant.Companion pet = (Servant.Companion) mob;
					pet.HP = pet.HT;
					Fx.ring(pet.pos, 0x66FF99, 1.5f);
					return true;
				}
			}
			if (hero.subClass == HeroSubClass.NECROMANCER && Servant.full()) {
				GLog.w(Tr.t("You already have too many servants."));
				return false;
			}
			if (Servant.raise(new Servant.Companion(), 2 * level())) return true;
			GLog.w(Tr.t("There is no room next to you."));
			return false;
		}
	}

	/** Clérigo: salva da morte sozinho */
	public static class Reliquary extends Treasure {
		{ image = GeneralAsset.JAMES_RELIQUARY; }
		String label() { return Tr.t("reliquary"); }
		String text() { return Tr.t("When fully charged, saves you from death and restores half your health. Recharges slowly."); }
		@Override String verb() { return null; }
		@Override float regen() { return 0.2f; }
		public boolean save(Hero hero) {
			if (cursed || charge < 100) return false;
			hero.HP = Math.min(hero.HT, hero.HT / 2 + 3 * level());
			Fx.ring(hero.pos, 0xFFEE88, 3f);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			GLog.p(Tr.t("The Reliquary saved your life!"));
			spent();
			return true;
		}
	}
}
