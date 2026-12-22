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
import com.qsr.customspd.actors.buffs.Haste;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.hero.abilities.ArmorAbility;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.ClassArmor;
import com.qsr.customspd.items.scrolls.ScrollOfTeleportation;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.ui.HeroIcon;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/** Poderes de armadura dos personagens novos. */
public class Powers {

	enum Kind { NOVA, STRIKE, VOLLEY, LINE, FOCUS, SUMMON, RALLY, DASH, LEAP }
	enum Status { NONE, PARA, BURN, FROST, BLEED, ROOT, POISON, LEECH, HASTE, INVIS, FEAR }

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
		@Override public String desc() { return text + Tr.t("\n\nCosts ##custa") + (int) baseChargeUse + Tr.t("% of the armor's charge."); }
		@Override public Asset icon() { return image; }
		@Override public Talent[] talents() { return new Talent[]{power, reach, heal, Talent.HEROIC_ENERGY}; }

		@Override
		public String targetingPrompt() {
			return kind == Kind.STRIKE || kind == Kind.LINE || kind == Kind.DASH || kind == Kind.LEAP ? Tr.t("Choose the target") : null;
		}

		/** Druida Elemental: elemento da habilidade (ElementalForm.NAMES); -1 = nenhum */
		int element() { return -1; }

		/** Druida Metamorfa: animal da habilidade (MetaForm.LOBO...); -1 = nenhum */
		int animal() { return -1; }

		@Override
		protected void activate(ClassArmor armor, Hero hero, Integer target) {
			if (target == null) return;
			float strength = 1f + 0.2f * hero.pointsInTalent(power);
			int extra = (hero.pointsInTalent(reach) + 1) / 2;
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
			} else if ((kind == Kind.LINE || kind == Kind.DASH) && target == hero.pos) {
				GLog.w(Tr.t("Choose another tile."));
				return;
			}
			int land = hero.pos;
			if (kind == Kind.DASH || kind == Kind.LEAP) {
				land = landing(hero, target, kind == Kind.DASH ? radius + extra : radius + extra);
				if (land == hero.pos) {
					GLog.w(Tr.t("Choose another tile."));
					return;
				}
			}

			armor.charge -= chargeUse(hero);
			Item.updateQuickslot();
			//Metamorfa: vira o animal da habilidade na hora, sem gastar energia
			if (animal() >= 0) MetaForm.free(hero, animal());
			//Elemental: na forma do mesmo elemento, 50% mais forte e a forma dura 5 turnos a mais
			if (element() >= 0 && ElementalForm.current(hero) == element()) {
				strength *= 1.5f;
				ElementalForm f = hero.buff(ElementalForm.class);
				f.left = Math.min(ElementalForm.MAX, f.left + 5);
				GLog.p(Tr.t("The element answers: stronger, and the form lasts 5 more turns."));
			}
			if (kind == Kind.DASH || kind == Kind.LEAP) {
				move(hero, target, land, strength);
				return;
			}
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			Camera.main.shake(2f, 0.3f);

			ArrayList<Char> hits = new ArrayList<>();
			switch (kind) {
				case NOVA:
					Fx.nova(hero.pos, radius + extra, status.name());
					for (Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
						if (ch.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(ch.pos, hero.pos) <= radius + extra) hits.add(ch);
					}
					break;
				case VOLLEY:
					for (Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
						if (ch.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[ch.pos]) hits.add(ch);
					}
					strength *= 1f + 0.1f * extra;
					break;
				case LINE:
					Ballistica line = new Ballistica(hero.pos, target, Ballistica.STOP_SOLID);
					for (int c : line.subPath(1, line.dist)) {
						Fx.burst(c, 0xFFFFFF, 4);
						Char ch = Actor.findChar(c);
						if (ch != null && ch.alignment == Char.Alignment.ENEMY) hits.add(ch);
					}
					strength *= 1f + 0.1f * extra;
					break;
				case STRIKE:
					hits.add(aimed);
					if (aimed.HP * 2 < aimed.HT && status == Status.BLEED) strength *= 2f;
					strength *= 1f + 0.1f * extra;
					break;
				case FOCUS:
					Fx.focus(hero, status.name());
					shield(hero, Math.round(hero.HT * 0.25f * strength));
					cure(hero, Math.round(hero.HT * 0.15f * strength));
					if (status == Status.HASTE) Buff.prolong(hero, Haste.class, 5f + extra);
					if (status == Status.INVIS) Buff.prolong(hero, Invisibility.class, 6f + extra);
					break;
				case SUMMON:
					Fx.summon(hero);
					int made = 0;
					for (int i = 0; i < radius + extra; i++) {
						if (Servant.raise(new Servant(), Math.round(3 * strength))) made++;
					}
					if (made == 0) GLog.w(Tr.t("There is no room next to you."));
					break;
				default: break;
				case RALLY:
					Fx.rally(hero);
					for (Char ch : Dungeon.level.mobs.toArray(new Char[0])) {
						if (ch.alignment != Char.Alignment.ALLY) continue;
						ch.HP = ch.HT;
						shield(ch, Math.round((10 + 2 * hero.lvl) * strength));
						Buff.prolong(ch, Haste.class, 5f + extra);
					}
					shield(hero, Math.round(hero.HT * 0.2f * strength));
					break;
			}

			strike(hero, hits, strength);
		}

		/** casa onde ela para: no caminho até o alvo, a última casa livre (no máximo `max` casas) */
		private static int landing(Hero hero, int target, int max) {
			Ballistica path = new Ballistica(hero.pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
			int land = hero.pos;
			for (int c : path.subPath(1, path.dist)) {
				if (Dungeon.level.distance(hero.pos, c) > max) break;
				if (!Dungeon.level.passable[c] && !Dungeon.level.avoid[c]) break;
				if (Actor.findChar(c) == null && Dungeon.level.passable[c]) land = c;
			}
			return land;
		}

		/** Investida (corre em linha mordendo quem está no caminho) e Mergulho (salta e golpeia em volta) */
		private void move(final Hero hero, int target, final int land, final float strength) {
			final ArrayList<Char> hits = new ArrayList<>();
			final int from = hero.pos;
			if (kind == Kind.DASH) {
				Ballistica path = new Ballistica(from, land, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
				for (int c : path.subPath(1, path.dist)) {
					Char ch = Actor.findChar(c);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY) hits.add(ch);
				}
			}
			hero.busy();
			Sample.INSTANCE.play(kind == Kind.DASH ? Assets.Sounds.MISS : Assets.Sounds.MISS, 1f, 0.8f);
			hero.sprite.jump(from, land, kind == Kind.DASH ? 2 : 16, kind == Kind.DASH ? 0.2f : 0.4f, new com.watabou.utils.Callback() {
				@Override
				public void call() {
					hero.move(land);
					Dungeon.level.occupyCell(hero);
					Dungeon.observe();
					com.qsr.customspd.scenes.GameScene.updateFog();
					if (kind == Kind.LEAP) {
						Fx.nova(land, 1, status.name());
						for (int n : PathFinder.NEIGHBOURS8) {
							Char ch = Actor.findChar(land + n);
							if (ch != null && ch.alignment == Char.Alignment.ENEMY) hits.add(ch);
						}
					}
					Sample.INSTANCE.play(Assets.Sounds.BLAST);
					Camera.main.shake(2f, 0.3f);
					strike(hero, hits, strength);
				}
			});
		}

		/** dano e efeito em cada atingido, cura do talento e fim do turno */
		private void strike(Hero hero, ArrayList<Char> hits, float strength) {
			int total = 0;
			for (Char ch : hits) {
				int dmg = Fists.boost(Math.round(Fists.punch(hero) * mult * strength));
				Fx.powerHit(hero, ch, kind.name(), status.name());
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
					case FEAR: Buff.affect(ch, com.qsr.customspd.actors.buffs.Terror.class, 6f).object = hero.id(); break;
					default: break;
				}
			}
			if (status == Status.LEECH) cure(hero, total / 4);
			//Rugido do Urso: escudo para ela
			if (status == Status.FEAR) shield(hero, Math.round(hero.HT * 0.2f * strength));
			cure(hero, hero.HT * 5 * hero.pointsInTalent(heal) / 100);
			ClassTalents.onCast(hero);
			if (status != Status.INVIS) Invisibility.dispel();
			hero.spendAndNext(1f);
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
	}

	public static class Adrenaline extends Power {
		public Adrenaline() { super(Tr.t("Adrenaline"), Tr.t("Haste, shield and healing."), Kind.FOCUS, 0, 0f, Status.HASTE, GeneralAsset.HERO_ICON_JAMES_ADRENALINE,
				Talent.AB_ADRENALINE_A, Talent.AB_ADRENALINE_B, Talent.AB_ADRENALINE_C); }
	}

	//Druida Elemental (faixa 4, James 22/12): no elemento da forma em que ela está, 50% mais forte e +5 turnos de forma
	public static class Supernova extends Power {
		public Supernova() { super("Supernova", Tr.t("An explosion of fire around you. In fire form: 50% stronger and the form lasts 5 more turns."), Kind.NOVA, 3, 1.8f, Status.BURN, GeneralAsset.HERO_ICON_JAMES_DR_SUPERNOVA,
				Talent.AB_SUPERNOVA_A, Talent.AB_SUPERNOVA_B, Talent.AB_SUPERNOVA_C); }
		@Override int element() { return 0; }
	}

	public static class Zero extends Power {
		public Zero() { super(Tr.t("Absolute Zero"), Tr.t("Freezes the surrounding enemies. In ice form: 50% stronger and the form lasts 5 more turns."), Kind.NOVA, 3, 1.2f, Status.FROST, GeneralAsset.HERO_ICON_JAMES_DR_ZERO,
				Talent.AB_ZERO_A, Talent.AB_ZERO_B, Talent.AB_ZERO_C); }
		@Override int element() { return 1; }
	}

	public static class Thunder extends Power {
		public Thunder() { super(Tr.t("Lightning Fury"), Tr.t("A lightning bolt strikes each visible enemy. In lightning form: 50% stronger and the form lasts 5 more turns."), Kind.VOLLEY, 0, 1.8f, Status.PARA, GeneralAsset.HERO_ICON_JAMES_DR_THUNDER,
				Talent.AB_THUNDER_A, Talent.AB_THUNDER_B, Talent.AB_THUNDER_C); }
		@Override int element() { return 3; }
	}

	//Druida Metamorfa (faixa 4, James 22/12): o golpe de cada animal; vira o animal na hora, sem gastar energia
	public static class WolfCharge extends Power {
		public WolfCharge() { super(Tr.t("Wolf Charge"), Tr.t("Turns into the wolf and runs up to 4 tiles in a line, biting every enemy in the way."), Kind.DASH, 4, 2.0f, Status.BLEED, GeneralAsset.HERO_ICON_JAMES_DR_WOLF,
				Talent.AB_WOLF_A, Talent.AB_WOLF_B, Talent.AB_WOLF_C); }
		@Override int animal() { return MetaForm.LOBO; }
	}

	public static class BearRoar extends Power {
		public BearRoar() { super(Tr.t("Bear Roar"), Tr.t("Turns into the bear and roars: enemies within 2 tiles take damage and flee in fear, and she gains a shield."), Kind.NOVA, 2, 1.2f, Status.FEAR, GeneralAsset.HERO_ICON_JAMES_DR_ROAR,
				Talent.AB_ROAR_A, Talent.AB_ROAR_B, Talent.AB_ROAR_C); }
		@Override int animal() { return MetaForm.URSO; }
	}

	public static class FalconDive extends Power {
		public FalconDive() { super(Tr.t("Falcon Dive"), Tr.t("Turns into the bird, leaps up to 5 tiles and strikes and stuns every enemy around where she lands."), Kind.LEAP, 5, 2.0f, Status.PARA, GeneralAsset.HERO_ICON_JAMES_DR_DIVE,
				Talent.AB_DIVE_A, Talent.AB_DIVE_B, Talent.AB_DIVE_C); }
		@Override int animal() { return MetaForm.PASSARO; }
	}

	public static class Blades extends Power {
		public Blades() { super(Tr.t("Dance of Blades"), Tr.t("Ghostly slashes on every visible enemy."), Kind.VOLLEY, 0, 1.6f, Status.BLEED, HeroIcon.DEATH_MARK,
				Talent.AB_BLADES_A, Talent.AB_BLADES_B, Talent.AB_BLADES_C); }
	}

	public static class Execution extends Power {
		public Execution() { super(Tr.t("Execution"), Tr.t("Appear next to the target; double damage if it is below half health."), Kind.STRIKE, 0, 4.0f, Status.BLEED, HeroIcon.DEATH_MARK,
				Talent.AB_EXECUTION_A, Talent.AB_EXECUTION_B, Talent.AB_EXECUTION_C); }
	}

	public static class Veil extends Power {
		public Veil() { super(Tr.t("Spectral Veil"), Tr.t("You become invisible and gain a shield.##veu"), Kind.FOCUS, 0, 0f, Status.INVIS, HeroIcon.DEATH_MARK,
				Talent.AB_VEIL_A, Talent.AB_VEIL_B, Talent.AB_VEIL_C); }
	}

	public static class Rain extends Power {
		public Rain() { super(Tr.t("Rain of Bolts"), Tr.t("Bolts fall on every visible enemy."), Kind.VOLLEY, 0, 2.0f, Status.NONE, HeroIcon.SHOCKWAVE,
				Talent.AB_RAIN_A, Talent.AB_RAIN_B, Talent.AB_RAIN_C); }
	}

	public static class Piercer extends Power {
		public Piercer() { super(Tr.t("Piercing Bolt"), Tr.t("Pierces all enemies in a line."), Kind.LINE, 0, 4.0f, Status.BLEED, HeroIcon.SHOCKWAVE,
				Talent.AB_PIERCER_A, Talent.AB_PIERCER_B, Talent.AB_PIERCER_C); }
	}

	public static class Thorns extends Power {
		public Thorns() { super(Tr.t("Thorn Trap"), Tr.t("Roots the surrounding enemies."), Kind.NOVA, 3, 1.0f, Status.ROOT, HeroIcon.SHOCKWAVE,
				Talent.AB_THORNS_A, Talent.AB_THORNS_B, Talent.AB_THORNS_C); }
	}

	public static class Legion extends Power {
		public Legion() { super(Tr.t("Legion"), Tr.t("Summons three servants at once."), Kind.SUMMON, 3, 0f, Status.NONE, HeroIcon.HEROIC_LEAP,
				Talent.AB_LEGION_A, Talent.AB_LEGION_B, Talent.AB_LEGION_C); }
	}

	public static class Warcry extends Power {
		public Warcry() { super(Tr.t("War Cry"), Tr.t("Heals and shields all your allies."), Kind.RALLY, 0, 0f, Status.NONE, HeroIcon.HEROIC_LEAP,
				Talent.AB_WARCRY_A, Talent.AB_WARCRY_B, Talent.AB_WARCRY_C); }
	}

	public static class Shock extends Power {
		public Shock() { super(Tr.t("Pact Cataclysm"), Tr.t("A wave that wounds and stuns those around you."), Kind.NOVA, 3, 1.8f, Status.PARA, HeroIcon.HEROIC_LEAP,
				Talent.AB_SHOCK_A, Talent.AB_SHOCK_B, Talent.AB_SHOCK_C); }
	}

	public static class Harvest extends Power {
		public Harvest() { super(Tr.t("Soul Harvest"), Tr.t("Wounds everyone in sight and heals you for part of the damage."), Kind.VOLLEY, 0, 1.5f, Status.LEECH, HeroIcon.DEATH_MARK,
				Talent.AB_HARVEST_A, Talent.AB_HARVEST_B, Talent.AB_HARVEST_C); }
	}

	public static class Undead extends Power {
		public Undead() { super(Tr.t("Army of the Dead"), Tr.t("Raises four skeletons."), Kind.SUMMON, 4, 0f, Status.NONE, HeroIcon.DEATH_MARK,
				Talent.AB_UNDEAD_A, Talent.AB_UNDEAD_B, Talent.AB_UNDEAD_C); }
	}

	public static class Plague extends Power {
		public Plague() { super(Tr.t("Plague"), Tr.t("Poisons the surrounding enemies."), Kind.NOVA, 4, 0.8f, Status.POISON, HeroIcon.DEATH_MARK,
				Talent.AB_PLAGUE_A, Talent.AB_PLAGUE_B, Talent.AB_PLAGUE_C); }
	}
}
