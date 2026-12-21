package com.qsr.customspd.james;

import com.qsr.customspd.scenes.GameScene;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.hero.Hero;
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
	String verb() { return "USAR"; }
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

	//Lutador, Espectral, Invocador e Necromante: tocar no tesouro abre o menu de poderes
	@Override
	public String defaultAction() {
		return menu(Dungeon.hero) ? AC_MENU : super.defaultAction();
	}

	@Override public String name() { return label(); }
	@Override public String desc() {
		return text() + (verb() == null ? "" : "\n\nUsar gasta " + cost() + "% da carga.") + " Quanto mais usado, mais forte fica.";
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
		if (AC_MENU.equals(action)) return "PODERES";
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
			GLog.w("Equipe o tesouro primeiro.");
		} else if (cursed || hero.buff(MagicImmune.class) != null) {
			GLog.w("O tesouro não responde.");
		} else if (Phasing.blocks(hero)) {
			return;
		} else if (charge < cost()) {
			GLog.w("Precisa de " + cost() + "% de carga.");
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
			GLog.p(name() + " ficou mais forte!");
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

	/** Druida: abre o menu dos poderes; o botão de cima atira uma semente ou pedra rúnica com o estilingue */
	public static class SeedPouch extends Treasure {
		{ image = GeneralAsset.POUCH; charge = 100; }
		String label() { return "Bolsa de Sementes"; }
		@Override String menuLabel() { return "Atirar semente ou runa"; }
		@Override String verb() { return "SEMENTE"; }
		@Override int cost() { return 0; }
		@Override float regen() { return 0; }
		String text() { return "Guarda as sementes da Druida. Escolha uma semente ou pedra rúnica e atire com o estilingue: "
				+ "o efeito sai na hora onde ela cair. O alcance é o do estilingue."; }
		@Override public String desc() { return text(); }
		@Override boolean use(Hero hero) {
			Druid.pickAmmo(hero);
			return false; //o tiro gasta o turno sozinho
		}
	}

	/** Lutador: cada golpe enche o combo */
	public static class ChampionBelt extends Treasure {
		{ image = GeneralAsset.JAMES_BELT; charge = 0; }
		String label() { return "Faixa do Campeão"; }
		@Override String menuLabel() { return "Golpe do Campeão"; }
		String text() { return "Cada golpe acertado enche o combo. Cheio, solte um golpe devastador num inimigo ao lado."; }
		@Override float regen() { return 0; }
		@Override boolean use(Hero hero) {
			for (Char ch : Hit.enemiesNear(hero.pos, 1)) {
				Fx.burst(ch.pos, 0xFFDD33, 40);
				Fx.ring(ch.pos, 0xFFFFFF, 2f);
				Camera.main.shake(6f, 0.5f);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				ch.damage(Fists.punch(hero) * 5 + 4 * level(), this);
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 3f);
				return true;
			}
			GLog.w("Não há inimigo ao seu lado.");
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

		String label() { return "Aljava de Virotes"; }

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
			return AC_POWERS.equals(action) ? "PODERES" : super.actionName(action, hero);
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
			return "Guarda os virotes que os poderes da besta usam: cada poder gasta um virote daqui. "
					+ "Os virotes que você acha ficam na mochila e passam sozinhos para a aljava quando há espaço.\n\n"
					+ "Virotes: " + arrows + " de " + capacity() + ". "
					+ "A cada " + USES_PER_LEVEL + " virotes gastos ela sobe de nível e cabe mais 5.\n\n"
					+ "As penas que aparecem nela mostram os tipos de virote que a sua besta já liberou.";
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
				GLog.p("A aljava ficou maior! Agora cabem " + capacity() + " virotes.");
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
		String label() { return "Máscara Espectral"; }
		@Override String menuLabel() { return "Virar espectro"; }
		String text() { return "Você vira um espectro: atravessa paredes, cai nos buracos sem dano e nada o afeta, mas não pode atacar."; }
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
		String label() { return "Sino dos Pactos"; }
		@Override String menuLabel() { return "Chamar companheiro"; }
		String text() { return "Chama seu companheiro. Se ele já está vivo, recupera a vida dele."; }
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
			if (Servant.raise(new Servant.Companion(), 2 * level())) return true;
			GLog.w("Não há espaço ao seu lado.");
			return false;
		}
	}

	/** Clérigo: salva da morte sozinho */
	public static class Reliquary extends Treasure {
		{ image = GeneralAsset.JAMES_RELIQUARY; }
		String label() { return "Relicário"; }
		String text() { return "Com a carga cheia, salva você da morte e devolve metade da vida. Recarrega devagar."; }
		@Override String verb() { return null; }
		@Override float regen() { return 0.2f; }
		public boolean save(Hero hero) {
			if (cursed || charge < 100) return false;
			hero.HP = Math.min(hero.HT, hero.HT / 2 + 3 * level());
			Fx.ring(hero.pos, 0xFFEE88, 3f);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			GLog.p("O Relicário salvou sua vida!");
			spent();
			return true;
		}
	}

	/** Necromante: junta almas e ergue servos */
	public static class SoulLantern extends Treasure {
		{ image = GeneralAsset.JAMES_LANTERN; }
		String label() { return "Lanterna das Almas"; }
		@Override String menuLabel() { return "Erguer servo"; }
		String text() { return "Cada inimigo morto enche a lanterna de almas. Use para erguer um esqueleto servo."; }
		@Override int cost() { return 40; }
		@Override float regen() { return 0; }
		/** chamado quando um inimigo morre */
		public static void soul(Hero hero) {
			SoulLantern lantern = of(hero, SoulLantern.class);
			if (lantern != null) lantern.gain(20);
		}
		@Override boolean use(Hero hero) {
			int max = 2 + level() / 3;
			if (Servant.count(Servant.class) >= max) {
				GLog.w("Você já tem " + max + " servos.");
				return false;
			}
			if (Servant.raise(new Servant(), level())) return true;
			GLog.w("Não há espaço ao seu lado.");
			return false;
		}
	}
}
