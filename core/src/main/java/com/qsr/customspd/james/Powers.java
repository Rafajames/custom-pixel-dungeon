package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.buffs.Ooze;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.buffs.Terror;
import com.qsr.customspd.actors.buffs.Vertigo;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.hero.abilities.ArmorAbility;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.ClassArmor;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.ui.HeroIcon;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/** Poderes de armadura dos personagens novos. */
public class Powers {

	enum Kind { NOVA, STRIKE, VOLLEY, LINE, FOCUS, SUMMON, RALLY }
	enum Status { NONE, PARA, BURN, FROST, BLEED, ROOT, POISON, LEECH, HASTE, INVIS, ACID, FLASKS, DISTILL }

	public static abstract class Power extends ArmorAbility {
		private final String label, text;
		private final Kind kind;
		private final int radius;
		private final float mult;
		private final Status status;
		private final Asset image;
		private final Talent power, reach, heal;

		Power(String label, String text, Kind kind, int radius, float mult, Status status, Asset image,
			  Talent power, Talent reach, Talent heal) {
			this.label = label; this.text = text; this.kind = kind; this.radius = radius;
			this.mult = mult; this.status = status; this.image = image;
			this.power = power; this.reach = reach; this.heal = heal;
		}

		@Override public String name() { return label; }
		@Override public String shortDesc() { return "_" + label + ":_ " + text; }
		@Override public String desc() { return text + weaponShare() + Tr.t("\n\nCosts ##custa") + (int) baseChargeUse + Tr.t("% of the armor's charge."); }
		@Override public Asset icon() { return image; }

		/** quanto do golpe da arma a habilidade causa em cada inimigo */
		private String weaponShare() {
			if (mult <= 0 || Dungeon.hero == null || Dungeon.hero.heroClass == null) return "";
			int percent = Math.round(mult * 100 * ClassEdge.crown(Dungeon.hero.heroClass));
			String share = Tr.t("\n\nDamage: _") + percent + "%_";
			switch (Dungeon.hero.heroClass) {
				case FIGHTER: return share + Tr.t(" of your punch (or of the weapon you hold).");
				case ARCHER: return share + Tr.t(" of a bolt from your crossbow.");
				case ALCHEMIST: return share + Tr.t(" of a surprise flask.");
				default: return share + Tr.t(" of a hit with your weapon.");
			}
		}
		@Override public Talent[] talents() { return new Talent[]{power, reach, heal, Talent.HEROIC_ENERGY}; }

		@Override
		public String targetingPrompt() {
			return kind == Kind.STRIKE || kind == Kind.LINE ? Tr.t("Choose the target") : null;
		}

		@Override
		protected void activate(ClassArmor armor, Hero hero, Integer target) {
			if (target == null) return;
			float strength = 1f + 0.2f * hero.pointsInTalent(power);
			//todo ponto do 2º talento vale alguma coisa: na onda, casa a mais no 1º e no 3º e dano no 2º e no 4º
			int second = hero.pointsInTalent(reach);
			int extra = (second + 1) / 2;
			Char aimed = null;
			if (kind == Kind.STRIKE) {
				aimed = Actor.findChar(target);
				if (aimed == null || aimed.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[target]) {
					GLog.w(Tr.t("Choose a visible enemy."));
					return;
				}
				if (!Dungeon.level.adjacent(hero.pos, target)) {
					int cell = -1;
					for (int step : PathFinder.NEIGHBOURS8) {
						if (Dungeon.level.passable[target + step] && Actor.findChar(target + step) == null) { cell = target + step; break; }
					}
					if (cell < 0) { GLog.w(Tr.t("There is no room next to it.")); return; }
					ScrollOfTeleportation.appear(hero, cell);
					Dungeon.level.occupyCell(hero);
					Dungeon.observe();
				}
			} else if (kind == Kind.LINE && target == hero.pos) {
				GLog.w(Tr.t("Choose another tile."));
				return;
			} else if (kind == Kind.SUMMON && !full(hero) && !room(hero)) {
				GLog.w(Tr.t("There is no room next to you."));
				return;
			}

			armor.charge -= chargeUse(hero);
			Item.updateQuickslot();
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(sound());
			if (kind != Kind.FOCUS && kind != Kind.RALLY) Camera.main.shake(2f, 0.3f);

			ArrayList<Char> hits = new ArrayList<>();
			Ballistica line = null;
			switch (kind) {
				case NOVA:
					Fx.nova(hero.pos, radius + extra, status.name());
					for (Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
						if (ch.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(ch.pos, hero.pos) <= radius + extra) hits.add(ch);
					}
					strength *= 1f + 0.1f * (second / 2);
					break;
				case VOLLEY:
					for (Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
						if (ch.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[ch.pos]) hits.add(ch);
					}
					break;
				case LINE:
					line = new Ballistica(hero.pos, target, Ballistica.STOP_SOLID);
					for (int c : line.subPath(1, line.dist)) {
						Fx.burst(c, 0xFFFFFF, 4);
						Char ch = Actor.findChar(c);
						if (ch != null && ch.alignment == Char.Alignment.ENEMY) hits.add(ch);
					}
					break;
				case STRIKE:
					hits.add(aimed);
					if (aimed.HP * 2 < aimed.HT && status == Status.BLEED) strength *= 2f;
					break;
				case FOCUS:
					Fx.focus(hero, status.name());
					shield(hero, Math.round(hero.HT * 0.25f * strength));
					cure(hero, Math.round(hero.HT * 0.15f * strength));
					if (status == Status.HASTE) Buff.prolong(hero, Haste.class, 5f + second);
					if (status == Status.INVIS) Buff.prolong(hero, Invisibility.class, 6f + second);
					if (status == Status.DISTILL) Alchemist.distillAll(hero, second);
					break;
				case SUMMON:
					Fx.summon(hero);
					//o Necromante mantém no máximo 3 aliados (James, 24/12): o poder completa o grupo e cura quem já está de pé
					boolean dead = hero.subClass == HeroSubClass.NECROMANCER;
					for (int i = 0; i < radius + (dead ? 0 : extra) && !full(hero); i++) {
						if (!Servant.raise(new Servant(), 3 + 2 * hero.pointsInTalent(power))) break;
					}
					int guard = 10 * (dead ? second : second / 2);
					for (Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
						if (ch.alignment != Char.Alignment.ALLY) continue;
						if (dead) ch.HP = ch.HT;
						if (guard > 0) shield(ch, ch.HT * guard / 100);
					}
					break;
				case RALLY:
					Fx.rally(hero);
					for (Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
						if (ch.alignment != Char.Alignment.ALLY) continue;
						ch.HP = ch.HT;
						shield(ch, Math.round((10 + 2 * hero.lvl) * strength));
						Buff.prolong(ch, Haste.class, 5f + second);
					}
					shield(hero, Math.round(hero.HT * 0.2f * strength));
					break;
			}

			int total = 0;
			for (Char ch : hits) {
				int dmg = Fists.boost(Math.round(ClassEdge.crownBlow(hero) * mult * strength));
				Fx.powerHit(hero, ch, kind.name(), status.name());
				//Chuva de Frascos: cada inimigo recebe um elemento
				int brew = status == Status.FLASKS ? Alchemist.rainFlask(ch) : -1;
				total += Math.min(dmg, ch.HP);
				ch.damage(dmg, this);
				if (!ch.isAlive()) continue;
				switch (status) {
					case PARA: Buff.prolong(ch, Paralysis.class, 2f); break;
					case BURN: Buff.affect(ch, Burning.class).reignite(ch); break;
					case FROST: Buff.prolong(ch, Chill.class, 8f); Buff.prolong(ch, Paralysis.class, 3f); break;
					case BLEED: Buff.affect(ch, Bleeding.class).set(3 + hero.lvl / 3f); break;
					case ROOT: Buff.prolong(ch, Roots.class, 5f); break;
					case POISON: Buff.affect(ch, Poison.class).set(6 + hero.lvl / 2); break;
					case ACID: Buff.affect(ch, Ooze.class).set(5f); break;
					case FLASKS:
						if (brew == Alchemist.FIRE) Buff.affect(ch, Burning.class).reignite(ch);
						else if (brew == Alchemist.FROST) Buff.prolong(ch, Chill.class, 8f);
						else Buff.affect(ch, Poison.class).set(6 + hero.lvl / 2);
						break;
					default: break;
				}
			}
			if (second > 0) after(hero, hits, line, second);
			if (status == Status.LEECH) cure(hero, total / 4);
			cure(hero, hero.HT * 5 * hero.pointsInTalent(heal) / 100);
			ClassTalents.onCast(hero);
			if (status != Status.INVIS) Invisibility.dispel();
			hero.spendAndNext(1f);
		}

		/** o 2º talento das seis habilidades de golpe (James, 27/12): um efeito próprio, no lugar de mais dano */
		protected void after(Hero hero, ArrayList<Char> hits, Ballistica line, int points) { }

		/** joga o inimigo para longe do ponto; na parede ele se machuca e fica atordoado */
		void hurl(Char ch, int next, int tiles) {
			if (!ch.isAlive() || !Dungeon.level.insideMap(next)) return;
			WandOfBlastWave.throwChar(ch, new Ballistica(ch.pos, next, Ballistica.MAGIC_BOLT), tiles, false, true, this);
			FighterTalents.onPush(ch);
		}

		/** cada poder com o som do que ele faz; antes todos usavam o da explosão */
		private String sound() {
			switch (kind) {
				case VOLLEY:
					if (status == Status.LEECH) return Assets.Sounds.CURSED;
					if (status == Status.FLASKS) return Assets.Sounds.MISS;
					if (status == Status.PARA) return Assets.Sounds.LIGHTNING;
					return status == Status.BLEED ? Assets.Sounds.HIT_SLASH : Assets.Sounds.ATK_CROSSBOW;
				case LINE: return Assets.Sounds.ATK_CROSSBOW;
				case FOCUS: return status == Status.DISTILL ? Assets.Sounds.PUFF : status == Status.INVIS ? Assets.Sounds.MELD : Assets.Sounds.CHARGEUP;
				case SUMMON: return Assets.Sounds.BONES;
				case RALLY: return Assets.Sounds.CHALLENGE;
				case STRIKE: return status == Status.BLEED ? Assets.Sounds.HIT_SLASH : Assets.Sounds.BLAST;
				default:
					if (status == Status.ROOT) return Assets.Sounds.PLANT;
					if (status == Status.POISON) return Assets.Sounds.GAS;
					if (status == Status.ACID) return Assets.Sounds.SHATTER;
					return status == Status.FROST ? Assets.Sounds.SHATTER : Assets.Sounds.BLAST;
			}
		}

		/** o Necromante já está com os 3 aliados dele */
		private static boolean full(Hero hero) {
			return hero.subClass == HeroSubClass.NECROMANCER && Servant.full();
		}

		private static boolean room(Hero hero) {
			for (int step : PathFinder.NEIGHBOURS8) {
				if (Dungeon.level.passable[hero.pos + step] && Actor.findChar(hero.pos + step) == null) return true;
			}
			return false;
		}

		private static void shield(Char ch, int amount) {
			Barrier b = Buff.affect(ch, Barrier.class);
			if (b.shielding() < amount) b.setShield(amount);
		}

		private static void cure(Hero hero, int amount) {
			hero.HP += Math.max(0, Math.min(amount, hero.HT - hero.HP));
		}
	}

	public static class QuakeStomp extends Power {
		public QuakeStomp() { super(Tr.t("Seismic Stomp"), Tr.t("Stomps the ground and stuns everyone within 2 tiles."), Kind.NOVA, 2, 2.0f, Status.PARA, GeneralAsset.HERO_ICON_JAMES_QUAKESTOMP,
				Talent.AB_QUAKESTOMP_A, Talent.AB_QUAKESTOMP_B, Talent.AB_QUAKESTOMP_C); }
	}

	public static class Meteor extends Power {
		public Meteor() { super(Tr.t("Meteor Punch"), Tr.t("A devastating punch on a visible enemy, leaping to it."), Kind.STRIKE, 0, 5.0f, Status.PARA, GeneralAsset.HERO_ICON_JAMES_METEOR,
				Talent.AB_METEOR_A, Talent.AB_METEOR_B, Talent.AB_METEOR_C); }

		/** Onda do impacto: quem está em volta do alvo voa 1 a 4 casas; o alvo fica */
		@Override
		protected void after(Hero hero, ArrayList<Char> hits, Ballistica line, int points) {
			int at = hits.get(0).pos;
			for (int step : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(at + step);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY) hurl(ch, at + 2 * step, points);
			}
		}
	}

	public static class Adrenaline extends Power {
		public Adrenaline() { super(Tr.t("Adrenaline"), Tr.t("Haste, shield and healing."), Kind.FOCUS, 0, 0f, Status.HASTE, GeneralAsset.HERO_ICON_JAMES_ADRENALINE,
				Talent.AB_ADRENALINE_A, Talent.AB_ADRENALINE_B, Talent.AB_ADRENALINE_C); }
	}

	//Alquimista (James, 27/12: poder dele é de alquimia, nada de outro personagem)
	public static class Cauldron extends Power {
		public Cauldron() { super(Tr.t("Boiling Cauldron"), Tr.t("Spills a wave of boiling acid that burns every enemy within 3 tiles and keeps corroding them."), Kind.NOVA, 3, 1.4f, Status.ACID, GeneralAsset.HERO_ICON_JAMES_CAULDRON,
				Talent.AB_CAULDRON_A, Talent.AB_CAULDRON_B, Talent.AB_CAULDRON_C); }
	}

	public static class FlaskRain extends Power {
		public FlaskRain() { super(Tr.t("Rain of Flasks"), Tr.t("A flask of fire, frost or poison falls on each visible enemy."), Kind.VOLLEY, 0, 1.4f, Status.FLASKS, GeneralAsset.HERO_ICON_JAMES_FLASKS,
				Talent.AB_FLASKS_A, Talent.AB_FLASKS_B, Talent.AB_FLASKS_C); }

		/** Vapores: tontos por 1 turno por ponto */
		@Override
		protected void after(Hero hero, ArrayList<Char> hits, Ballistica line, int points) {
			for (Char ch : hits) if (ch.isAlive()) Buff.prolong(ch, Vertigo.class, points);
		}
	}

	public static class Distillation extends Power {
		public Distillation() { super(Tr.t("Grand Distillation"), Tr.t("Fills the alembic with essence, and the vapors shield and heal you."), Kind.FOCUS, 0, 0f, Status.DISTILL, GeneralAsset.HERO_ICON_JAMES_DISTILL,
				Talent.AB_DISTILL_A, Talent.AB_DISTILL_B, Talent.AB_DISTILL_C); }
	}

	public static class Supernova extends Power {
		public Supernova() { super("Supernova", Tr.t("An explosion of fire around you."), Kind.NOVA, 3, 1.8f, Status.BURN, HeroIcon.HEROIC_LEAP,
				Talent.AB_SUPERNOVA_A, Talent.AB_SUPERNOVA_B, Talent.AB_SUPERNOVA_C); }
	}

	public static class Zero extends Power {
		public Zero() { super(Tr.t("Absolute Zero"), Tr.t("Freezes the surrounding enemies."), Kind.NOVA, 3, 1.2f, Status.FROST, HeroIcon.HEROIC_LEAP,
				Talent.AB_ZERO_A, Talent.AB_ZERO_B, Talent.AB_ZERO_C); }
	}

	public static class Thunder extends Power {
		public Thunder() { super(Tr.t("Lightning Fury"), Tr.t("A lightning bolt strikes each visible enemy."), Kind.VOLLEY, 0, 1.8f, Status.PARA, HeroIcon.HEROIC_LEAP,
				Talent.AB_THUNDER_A, Talent.AB_THUNDER_B, Talent.AB_THUNDER_C); }
	}

	public static class Blades extends Power {
		public Blades() { super(Tr.t("Dance of Blades"), Tr.t("Ghostly slashes wound every visible enemy and make them bleed."), Kind.VOLLEY, 0, 1.6f, Status.BLEED, GeneralAsset.HERO_ICON_JAMES_BLADES,
				Talent.AB_BLADES_A, Talent.AB_BLADES_B, Talent.AB_BLADES_C); }

		/** Cortes nas pernas: lento por 2 turnos por ponto */
		@Override
		protected void after(Hero hero, ArrayList<Char> hits, Ballistica line, int points) {
			for (Char ch : hits) if (ch.isAlive()) Buff.prolong(ch, Cripple.class, 2f * points);
		}
	}

	public static class Execution extends Power {
		public Execution() { super(Tr.t("Execution"), Tr.t("Appear next to the target; double damage if it is below half health."), Kind.STRIKE, 0, 4.0f, Status.BLEED, GeneralAsset.HERO_ICON_JAMES_EXECUTION,
				Talent.AB_EXECUTION_A, Talent.AB_EXECUTION_B, Talent.AB_EXECUTION_C); }

		/** Sangue frio: se o alvo cai, os outros à vista fogem */
		@Override
		protected void after(Hero hero, ArrayList<Char> hits, Ballistica line, int points) {
			if (hits.get(0).isAlive()) return;
			for (Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
				if (ch.alignment == Char.Alignment.ENEMY && ch.isAlive() && Dungeon.level.heroFOV[ch.pos]) {
					Buff.affect(ch, Terror.class, 1f + 2 * points).object = hero.id();
				}
			}
		}
	}

	public static class Veil extends Power {
		public Veil() { super(Tr.t("Spectral Veil"), Tr.t("You become invisible for 6 turns, gain a shield and recover part of your health."), Kind.FOCUS, 0, 0f, Status.INVIS, GeneralAsset.HERO_ICON_JAMES_VEIL,
				Talent.AB_VEIL_A, Talent.AB_VEIL_B, Talent.AB_VEIL_C); }
	}

	public static class Rain extends Power {
		public Rain() { super(Tr.t("Bolt Storm"), Tr.t("Bolts fall on every visible enemy."), Kind.VOLLEY, 0, 2.0f, Status.NONE, GeneralAsset.HERO_ICON_JAMES_BOLT_STORM,
				Talent.AB_RAIN_A, Talent.AB_RAIN_B, Talent.AB_RAIN_C); }

		/** Pregados no chão: presos por 1 turno por ponto */
		@Override
		protected void after(Hero hero, ArrayList<Char> hits, Ballistica line, int points) {
			for (Char ch : hits) if (ch.isAlive()) Buff.prolong(ch, Roots.class, points);
		}
	}

	public static class Piercer extends Power {
		public Piercer() { super(Tr.t("Siege Bolt"), Tr.t("A huge bolt pierces every enemy in a line and makes them bleed."), Kind.LINE, 0, 4.0f, Status.BLEED, GeneralAsset.HERO_ICON_JAMES_SIEGE_BOLT,
				Talent.AB_PIERCER_A, Talent.AB_PIERCER_B, Talent.AB_PIERCER_C); }

		/** Corda esticada: empurra na direção do tiro, do mais longe para o mais perto */
		@Override
		protected void after(Hero hero, ArrayList<Char> hits, Ballistica line, int points) {
			for (int i = hits.size() - 1; i >= 0; i--) {
				int at = line.path.indexOf(hits.get(i).pos);
				if (at >= 0 && at + 1 < line.path.size()) hurl(hits.get(i), line.path.get(at + 1), points);
			}
		}
	}

	public static class Thorns extends Power {
		public Thorns() { super(Tr.t("Thorn Trap"), Tr.t("Thorns sprout around you: they wound and root every enemy within 3 tiles."), Kind.NOVA, 3, 1.0f, Status.ROOT, GeneralAsset.HERO_ICON_JAMES_THORN_TRAP,
				Talent.AB_THORNS_A, Talent.AB_THORNS_B, Talent.AB_THORNS_C); }
	}

	public static class Legion extends Power {
		public Legion() { super(Tr.t("Legion"), Tr.t("Summons three servants at once."), Kind.SUMMON, 3, 0f, Status.NONE, GeneralAsset.HERO_ICON_JAMES_LEGION,
				Talent.AB_LEGION_A, Talent.AB_LEGION_B, Talent.AB_LEGION_C); }
	}

	public static class Warcry extends Power {
		public Warcry() { super(Tr.t("War Cry"), Tr.t("Fully heals your allies and gives them a shield and haste. You gain a shield too."), Kind.RALLY, 0, 0f, Status.NONE, GeneralAsset.HERO_ICON_JAMES_WARCRY,
				Talent.AB_WARCRY_A, Talent.AB_WARCRY_B, Talent.AB_WARCRY_C); }
	}

	public static class Shock extends Power {
		public Shock() { super(Tr.t("Pact Cataclysm"), Tr.t("A wave that wounds and stuns every enemy within 3 tiles."), Kind.NOVA, 3, 1.8f, Status.PARA, GeneralAsset.HERO_ICON_JAMES_CATACLYSM,
				Talent.AB_SHOCK_A, Talent.AB_SHOCK_B, Talent.AB_SHOCK_C); }
	}

	public static class Harvest extends Power {
		public Harvest() { super(Tr.t("Soul Harvest"), Tr.t("Wounds everyone in sight and heals you for part of the damage."), Kind.VOLLEY, 0, 1.5f, Status.LEECH, GeneralAsset.HERO_ICON_JAMES_HARVEST,
				Talent.AB_HARVEST_A, Talent.AB_HARVEST_B, Talent.AB_HARVEST_C); }

		/** Almas dilaceradas: sangram */
		@Override
		protected void after(Hero hero, ArrayList<Char> hits, Ballistica line, int points) {
			for (Char ch : hits) if (ch.isAlive()) Buff.affect(ch, Bleeding.class).set(points * (1f + hero.lvl / 20f));
		}
	}

	public static class Undead extends Power {
		public Undead() { super(Tr.t("Army of the Dead"), Tr.t("Raises skeletons until you have 3 allies and heals the ones already standing."), Kind.SUMMON, ClassEdge.NECRO_ALLIES, 0f, Status.NONE, GeneralAsset.HERO_ICON_JAMES_UNDEAD,
				Talent.AB_UNDEAD_A, Talent.AB_UNDEAD_B, Talent.AB_UNDEAD_C); }
	}

	public static class Plague extends Power {
		public Plague() { super(Tr.t("Plague"), Tr.t("Wounds and poisons every enemy within 4 tiles."), Kind.NOVA, 4, 0.8f, Status.POISON, GeneralAsset.HERO_ICON_JAMES_PLAGUE,
				Talent.AB_PLAGUE_A, Talent.AB_PLAGUE_B, Talent.AB_PLAGUE_C); }
	}
}
