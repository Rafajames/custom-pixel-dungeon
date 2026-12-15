package com.qsr.customspd.james;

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

	@Override public String name() { return label(); }
	@Override public String desc() {
		return text() + (verb() == null ? "" : "\n\nUsar gasta " + cost() + "% da carga.") + " Quanto mais usado, mais forte fica.";
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (verb() != null && isEquipped(hero) && !cursed) actions.add(AC_POWER);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		return AC_POWER.equals(action) ? verb() : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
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

	/** Lutador: cada golpe enche o combo */
	public static class ChampionBelt extends Treasure {
		{ image = GeneralAsset.JAMES_BELT; charge = 0; }
		String label() { return "Faixa do Campeão"; }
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
	/** Arqueiro: guarda as flechas (munição dos poderes do arco). O desenho mostra uma flecha
	 *  por tipo que o arco já liberou, com a pena na cor do elemento. */
	public static class Quiver extends Treasure {
		private static final GeneralAsset[] IMAGES = {GeneralAsset.JAMES_QUIVER, GeneralAsset.JAMES_QUIVER_1,
				GeneralAsset.JAMES_QUIVER_2, GeneralAsset.JAMES_QUIVER_3, GeneralAsset.JAMES_QUIVER_4,
				GeneralAsset.JAMES_QUIVER_5, GeneralAsset.JAMES_QUIVER_6};
		{ image = GeneralAsset.JAMES_QUIVER; }

		/** flechas guardadas */
		public int arrows = 0;

		String label() { return "Aljava Encantada"; }
		String text() {
			return "Guarda as suas flechas: as que você pega vão direto para ela, e cada poder do arco gasta uma. "
					+ "As penas que aparecem nela mostram os tipos de flecha que o seu arco já liberou.\n\n"
					+ "Flechas: " + arrows + ".\n\n"
					+ "Usar dispara uma flecha em cada inimigo à vista (gasta uma flecha por inimigo). O dano cresce com o arco.";
		}
		@Override int cost() { return 60; }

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

		@Override boolean use(Hero hero) {
			final SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
			final int bonus = 2 * level() + (bow == null ? 0 : 2 * bow.buffedLvl());
			int shots = 0;
			for (Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
				if (ch.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[ch.pos]) shots++;
			}
			if (shots == 0) {
				GLog.w("Não há inimigos à vista.");
				return false;
			}
			if (arrows < 1 && !Cheats.charges()) {
				GLog.w("Sem flechas na aljava.");
				return false;
			}
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.ATK_SPIRITBOW);
			for (final Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
				if (ch.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[ch.pos]) continue;
				if (!Cheats.charges()) {
					if (arrows < 1) break;
					arrows--;
				}
				final int dmg = Random.NormalIntRange(3 + hero.lvl, 8 + 2 * hero.lvl) + bonus;
				final Hero h = hero;
				//o dano vem quando a flecha chega, não antes
				com.watabou.utils.Callback hit = new com.watabou.utils.Callback() {
					@Override
					public void call() {
						if (!ch.isAlive()) return;
						Fx.burst(ch.pos, 0xFFFFFF, 10);
						StuckArrow.stick(h, ch, 0);
						ch.damage(dmg, Quiver.this);
					}
				};
				if (bow != null) ((com.qsr.customspd.sprites.MissileSprite) hero.sprite.parent.recycle(com.qsr.customspd.sprites.MissileSprite.class))
						.reset(hero.sprite, ch.pos, bow.knockArrow(), hit);
				else {
					hero.sprite.parent.addToFront(new Lightning(hero.pos, ch.pos, null));
					hit.call();
				}
			}
			updateQuickslot();
			return true;
		}

		private static final String ARROWS = "arrows";

		@Override
		public void storeInBundle(com.watabou.utils.Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(ARROWS, arrows);
		}

		@Override
		public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
			super.restoreFromBundle(bundle);
			arrows = bundle.getInt(ARROWS);
		}
	}

	/** Espectral: vira fantasma */
	public static class SpectralMask extends Treasure {
		{ image = GeneralAsset.JAMES_MASK; }
		String label() { return "Máscara Espectral"; }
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
