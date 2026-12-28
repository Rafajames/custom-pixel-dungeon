package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.missiles.ThrowingKnife;
import com.qsr.customspd.levels.traps.Trap;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.ui.ActionIndicator;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.ui.QuickSlotButton;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.Collections;

import kotlin.Pair;

/**
 * Especial de quem não tinha (James, 24/12): carrega jogando, acende o botão de ação e não gasta energia, como o Tiro
 * Espiritual da Caçadora (SpiritFocus). Lutador, Besteiro, Espectral, Druida e Alquimista têm sempre; Invocador, Guerreiro e Ladino
 * só antes da subclasse, que já traz o botão dela. Os desenhos ficam em SpecialFx.
 */
public class ClassSpecial extends Buff implements ActionIndicator.Action {

	/** acertos que carregam o especial; o Ladino conta só ataque surpresa */
	public static final int HITS = 5, SURPRISES = 3;
	/** quanto cada soco do combo, virote do trio e golpe cheio vale do ataque comum */
	public static final float JAB = 0.7f, BOLT = 0.7f, HEAVY = 2f;
	/** alcance da investida, casas que o soco empurra e alcance das adagas e das abelhas */
	private static final int DASH = 2, PUSH = 2, REACH = 8;
	/** Reação em Cadeia: dano no primeiro, quantos pega e até onde pula */
	private static final float SPLASH = 1.5f;
	private static final int CHAIN = 4, LEAP = 3;
	private static final int DAGGERS = 3, FREEZE = 3, TRAIL = 6;

	private static final String COUNT = "count";

	/** golpes do próprio especial não carregam o seguinte */
	private static Hero using = null;

	/** a tela foi refeita no meio do golpe: ele não termina mais, e o próximo pode carregar */
	static void interrupted() {
		using = null;
	}

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	private int count = 0;

	public static boolean can(Hero hero) {
		if (hero == null || hero.heroClass == null) return false;
		switch (hero.heroClass) {
			case FIGHTER: case ARCHER: case SPECTRAL: case DRUID: case ALCHEMIST: return true;
			case SUMMONER: case WARRIOR: case ROGUE: return hero.subClass == HeroSubClass.NONE;
			default: return false;
		}
	}

	private static int need(HeroClass cls) {
		return cls == HeroClass.ROGUE ? SURPRISES : HITS;
	}

	// ---------- o que carrega

	private static boolean half = false;

	/** golpe do herói que acertou (arma, soco ou tiro) */
	public static void onHit(Hero hero, Char enemy) {
		if (enemy.alignment != Char.Alignment.ENEMY || !can(hero)) return;
		switch (hero.heroClass) {
			case FIGHTER: case WARRIOR: case SPECTRAL:
				//com luva rápida o Lutador só conta um golpe sim, um não
				if (Fists.share(hero) < 1f && (half = !half)) break;
				charge(hero);
				break;
			case ARCHER:
				if (hero.belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow) charge(hero);
				break;
			case ROGUE:
				if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) charge(hero);
				break;
			default:
		}
	}

	/** o Guerreiro também carrega apanhando */
	public static void onDefend(Hero hero, Char enemy) {
		if (hero.heroClass == HeroClass.WARRIOR && enemy.alignment == Char.Alignment.ENEMY) charge(hero);
	}

	/** golpe de um aliado do Invocador */
	public static void onAlly(Char ally, Char enemy) {
		if (Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.SUMMONER
				&& SoulLink.links(ally) && enemy.alignment == Char.Alignment.ENEMY) charge(Dungeon.hero);
	}

	/** pedrinha, semente ou pedra rúnica do estilingue que acertou */
	public static void onSling(Hero hero, Char enemy) {
		if (hero.heroClass == HeroClass.DRUID && enemy.alignment == Char.Alignment.ENEMY) charge(hero);
	}

	/** frasco do Alquimista que acertou alguém; um arremesso conta uma vez */
	public static void onFlask(Hero hero) {
		if (hero.heroClass == HeroClass.ALCHEMIST) charge(hero);
	}

	public static void charge(Hero hero) {
		if (using == hero || !can(hero)) return;
		ClassSpecial s = Buff.affect(hero, ClassSpecial.class);
		if (s.ready()) return;
		s.count++;
		if (s.ready()) {
			GLog.p(s.name() + Tr.t(" ready! Tap the action button."));
			s.offer();
		}
		BuffIndicator.refreshHero();
	}

	private Hero hero() {
		return (Hero) target;
	}

	public boolean ready() {
		return can(hero()) && count >= need(hero().heroClass);
	}

	/** pronto, fica no lugar do poder ou da munição que o jogador deixou no botão; o das subclasses tem a vez */
	private void offer() {
		ActionIndicator.Action now = ActionIndicator.action;
		if (ready() && now != this && (now == null || now instanceof PowerCore || now instanceof SlingQuick || now instanceof FlaskQuick)) ActionIndicator.setAction(this);
	}

	@Override
	public boolean attachTo(Char target) {
		if (!super.attachTo(target)) return false;
		offer();
		return true;
	}

	/** devolve o botão a quem estava nele */
	@Override
	public void detach() {
		Hero hero = hero();
		super.detach();
		if (ActionIndicator.action != this) return;
		ActionIndicator.clearAction(this);
		PowerCore core = hero.buff(PowerCore.class);
		SlingQuick sling = hero.buff(SlingQuick.class);
		FlaskQuick flask = hero.buff(FlaskQuick.class);
		if (sling != null && sling.hasAmmo()) ActionIndicator.setAction(sling);
		else if (flask != null && flask.active()) ActionIndicator.setAction(flask);
		else if (core != null && core.quick >= 0) ActionIndicator.setAction(core);
		ActionIndicator.refresh();
	}

	@Override
	public boolean act() {
		if (!can(hero())) detach();
		else offer();
		spend(TICK);
		return true;
	}

	// ---------- o botão

	@Override
	public void doAction() {
		final Hero hero = hero();
		if (!ready() || !hero.ready || Phasing.blocks(hero)) return;
		if (hero.heroClass == HeroClass.DRUID && MetaForm.blocks(hero)) return;
		if (hero.heroClass == HeroClass.SUMMONER) {
			if (SoulLink.allies(hero).isEmpty()) {
				GLog.w(Tr.t("You need an ally that you can see."));
				return;
			}
			start(hero);
			Buff.affect(hero, SoulLink.class).set(SoulLink.TURNS);
			hero.sprite.operate(hero.pos, new Callback() {
				@Override
				public void call() {
					hero.sprite.idle();
					end(hero);
				}
			});
			return;
		}
		if (hero.heroClass == HeroClass.ROGUE) {
			ArrayList<Char> seen = targets(hero, REACH);
			if (seen.isEmpty()) noTarget();
			else daggers(hero, seen);
			return;
		}
		boolean melee = hero.heroClass == HeroClass.FIGHTER || hero.heroClass == HeroClass.WARRIOR;
		int reach = melee ? 1 : hero.heroClass == HeroClass.SPECTRAL ? DASH : REACH;
		ArrayList<Char> seen = targets(hero, reach);
		if (seen.isEmpty()) {
			if (melee) GLog.w(Tr.t("This power only reaches an enemy next to you."));
			else noTarget();
			return;
		}
		Char enemy = seen.get(0);
		QuickSlotButton.target(enemy);
		switch (hero.heroClass) {
			case FIGHTER: combo(hero, enemy); break;
			case ARCHER: bolts(hero, enemy); break;
			case SPECTRAL: dash(hero, enemy); break;
			case WARRIOR: punch(hero, enemy); break;
			case DRUID: swarm(hero, enemy); break;
			case ALCHEMIST: chain(hero, enemy); break;
			default:
		}
	}

	private static void noTarget() {
		GLog.w(Tr.t("No enemy within reach."));
	}

	/** inimigos à vista com o caminho livre, do mais perto ao mais longe; o último alvo escolhido vem primeiro */
	private static ArrayList<Char> targets(final Hero hero, int reach) {
		ArrayList<Char> list = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment != Char.Alignment.ENEMY || !m.isAlive() || m.invisible > 0 || !Dungeon.level.heroFOV[m.pos]
					|| Dungeon.level.distance(hero.pos, m.pos) > reach) continue;
			if (hero.heroClass == HeroClass.SPECTRAL ? path(hero, m) == null
					: !Dungeon.level.adjacent(hero.pos, m.pos) && new Ballistica(hero.pos, m.pos, Ballistica.PROJECTILE).collisionPos != m.pos) continue;
			list.add(m);
		}
		Collections.sort(list, (a, b) -> order(hero, a) - order(hero, b));
		return list;
	}

	private static int order(Hero hero, Char c) {
		return c == QuickSlotButton.lastTarget ? -1 : Dungeon.level.distance(hero.pos, c.pos);
	}

	private void start(Hero hero) {
		hero.busy();
		using = hero;
		detach();
		BuffIndicator.refreshHero();
	}

	private static void end(Hero hero) {
		hero.sprite.idle();
		finish(hero);
	}

	/** gasta o turno sem mexer na figura */
	private static void finish(Hero hero) {
		using = null;
		Invisibility.dispel();
		hero.spendAndNext(Actor.TICK);
	}

	/** golpe do especial: nunca erra e usa a arma, os talentos e os efeitos do golpe comum */
	private static void strike(Hero hero, Char enemy, float power) {
		strike(hero, enemy, power, 0);
	}

	private static void strike(Hero hero, Char enemy, float power, float bonus) {
		if (enemy.isAlive() && hero.isAlive()) hero.attack(enemy, power, bonus, Char.INFINITE_ACCURACY);
	}

	/** Lutador: três socos rápidos no mesmo inimigo */
	private void combo(final Hero hero, final Char enemy) {
		start(hero);
		SpecialFx.combo((HeroSprite) hero.sprite, enemy, new Callback() {
			@Override
			public void call() {
				strike(hero, enemy, JAB);
			}
		}, new Callback() {
			@Override
			public void call() {
				end(hero);
			}
		});
	}

	/** Besteiro: três virotes saem juntos no mesmo inimigo */
	private void bolts(final Hero hero, final Char enemy) {
		final SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
		if (bow == null) {
			GLog.w(Tr.t("You need your crossbow."));
			return;
		}
		start(hero);
		hero.sprite.zap(enemy.pos);
		Sample.INSTANCE.play(Assets.Sounds.ATK_CROSSBOW, 1, 0.8f);
		SpecialFx.volley(hero.sprite, enemy, bow.knockArrow(), new Callback() {
			@Override
			public void call() {
				for (int i = 0; i < 3 && enemy.isAlive(); i++) hero.shoot(enemy, bow.knockArrow().share(BOLT));
				end(hero);
			}
		});
	}

	/**
	 * casas da corrida: atravessa o inimigo e para na casa atrás dele; sem lugar lá, para antes dele (vazio = corta de
	 * onde está). null = não dá para investir
	 */
	private static ArrayList<Integer> path(Hero hero, Char enemy) {
		ArrayList<Integer> cells = new ArrayList<>();
		boolean passed = false;
		if (!hero.rooted) for (int c : new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_TARGET).path) {
			if (c == hero.pos) continue;
			if (c == enemy.pos) {
				passed = true;
				continue;
			}
			boolean free = Dungeon.level.passable[c] && !Dungeon.level.pit[c] && Actor.findChar(c) == null;
			if (passed) {
				Trap trap = Dungeon.level.traps.get(c);
				if (free && (trap == null || !trap.visible || !trap.active)) {
					cells.add(enemy.pos);
					cells.add(c);
				}
				break;
			}
			if (!free) return null;
			cells.add(c);
		}
		return cells.isEmpty() && !Dungeon.level.adjacent(hero.pos, enemy.pos) ? null : cells;
	}

	/** Espectral: atravessa um inimigo só, corta, congela e deixa gelo no caminho */
	private void dash(final Hero hero, final Char enemy) {
		final ArrayList<Integer> cells = path(hero, enemy);
		if (cells == null) return;
		start(hero);
		final int from = hero.pos;
		SpecialFx.dash((HeroSprite) hero.sprite, enemy, cells, new Callback() {
			@Override
			public void call() {
				if (!cells.isEmpty()) {
					int to = cells.get(cells.size() - 1);
					hero.move(to);
					hero.sprite.place(to);
					Dungeon.level.occupyCell(hero);
					Dungeon.observe();
					GameScene.updateFog();
					IceSheet.add(from, TRAIL);
					for (int c : cells) if (c != to) IceSheet.add(c, TRAIL);
				}
			}
		}, new Callback() {
			@Override
			public void call() {
				strike(hero, enemy, HEAVY);
				if (enemy.isAlive()) ExclusiveTalents.freeze(hero, enemy, FREEZE);
			}
		}, new Callback() {
			@Override
			public void call() {
				end(hero);
			}
		});
	}

	/** Guerreiro: soco potente que joga o inimigo para trás */
	private void punch(final Hero hero, final Char enemy) {
		start(hero);
		SpecialFx.punch((HeroSprite) hero.sprite, enemy, new Callback() {
			@Override
			public void call() {
				strike(hero, enemy, HEAVY, 5 + hero.lvl / 3);
				if (!enemy.isAlive()) return;
				Ballistica line = new Ballistica(hero.pos, enemy.pos, Ballistica.STOP_TARGET);
				line = new Ballistica(line.collisionPos, line.path.get(line.path.size() - 1), Ballistica.PROJECTILE);
				WandOfBlastWave.throwChar(enemy, line, PUSH, true, false, hero);
			}
		}, new Callback() {
			@Override
			public void call() {
				finish(hero);
			}
		});
	}

	/** Ladino: uma adaga em cada inimigo à vista, até três */
	private void daggers(final Hero hero, ArrayList<Char> seen) {
		start(hero);
		hero.sprite.zap(seen.get(0).pos);
		Sample.INSTANCE.play(Assets.Sounds.MISS, 1, 1.2f);
		final int n = Math.min(DAGGERS, seen.size());
		final int[] left = {n};
		for (int i = 0; i < n; i++) {
			final Char enemy = seen.get(i);
			SpecialFx.dagger(hero.sprite, enemy, new ThrowingKnife(), new Callback() {
				@Override
				public void call() {
					strike(hero, enemy, 1f);
					if (--left[0] == 0) end(hero);
				}
			});
		}
	}

	/** Druida: abelhas saem dela e ferroam o inimigo por alguns turnos */
	private void swarm(final Hero hero, final Char enemy) {
		start(hero);
		Buff.detach(hero, BeeSwarm.class);
		BeeSwarm.release(hero, enemy);
		Sample.INSTANCE.play(Assets.Sounds.BEE);
		hero.sprite.zap(enemy.pos);
		SpecialFx.flight(hero, enemy, new Callback() {
			@Override
			public void call() {
				end(hero);
			}
		});
	}

	/** Alquimista: o frasco surpresa quebra no inimigo e pula para os que estão perto dele */
	private void chain(final Hero hero, final Char enemy) {
		Alembic alembic = Alchemist.alembic(hero);
		if (alembic == null) return;
		start(hero);
		Tonic.reveal(hero);
		hero.sprite.zap(enemy.pos);
		Sample.INSTANCE.play(Assets.Sounds.MISS, 1, 1.2f);
		hop(hero, alembic, hero.sprite, enemy, new ArrayList<Char>());
	}

	private static void hop(final Hero hero, final Alembic alembic, com.qsr.customspd.sprites.CharSprite from, final Char enemy, final ArrayList<Char> done) {
		final int effect = WildFlask.roll(enemy);
		SpecialFx.flask(hero.sprite, from, enemy, alembic.new Acid(effect), WildFlask.color(effect), new Callback() {
			@Override
			public void call() {
				Alchemist.hurt(hero, enemy, done.isEmpty() ? SPLASH : 1f);
				WildFlask.shatter(enemy.pos, effect);
				WildFlask.apply(hero, enemy, effect);
				done.add(enemy);
				Char next = null;
				if (done.size() < CHAIN) for (Char c : Alchemist.enemiesNear(enemy.pos, LEAP)) {
					if (done.contains(c) || !Dungeon.level.heroFOV[c.pos]
							|| new Ballistica(enemy.pos, c.pos, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET).collisionPos != c.pos) continue;
					if (next == null || Dungeon.level.distance(enemy.pos, c.pos) < Dungeon.level.distance(enemy.pos, next.pos)) next = c;
				}
				if (next == null) end(hero);
				else hop(hero, alembic, enemy.sprite, next, done);
			}
		});
	}

	// ---------- textos e desenhos

	@Override
	public String name() {
		return name(hero().heroClass);
	}

	private static String name(HeroClass cls) {
		switch (cls) {
			case FIGHTER: return Tr.t("Triple Combo");
			case ARCHER: return Tr.t("Triple Bolt");
			case SPECTRAL: return Tr.t("Icy Charge");
			case SUMMONER: return Tr.t("Soul Bond");
			case WARRIOR: return Tr.t("Mighty Punch");
			case ROGUE: return Tr.t("Fan of Daggers");
			case ALCHEMIST: return Tr.t("Chain Reaction");
			default: return Tr.t("Swarm");
		}
	}

	private static String about(HeroClass cls) {
		switch (cls) {
			case FIGHTER: return Tr.t("Three quick punches on an adjacent enemy, in a single turn. Every 5 hits charge it.");
			case ARCHER: return Tr.t("Three bolts at once on the same enemy. Every 5 bolts that hit charge it.");
			case SPECTRAL: return Tr.t("Rush through one enemy up to 2 tiles away and stop behind it: twice the damage, and it freezes. Ice covers the short path. Every 5 hits charge it.");
			case SUMMONER: return Tr.t("For 5 turns, the allies you can see take the damage in your place. Every 5 hits from your allies charge it.");
			case WARRIOR: return Tr.t("Punch an adjacent enemy: more than twice the damage, and it is thrown 2 tiles back. Every 5 hits, given or taken, charge it.");
			case ALCHEMIST: return Tr.t("The surprise flask breaks on an enemy and leaps to the others near it, up to 4 in all, each with a random effect. Every 5 flasks that hit charge it.");
			case ROGUE: return Tr.t("Throw a dagger at each enemy in sight, up to 3. Every 3 surprise attacks charge it.");
			default: return Tr.t("Tiny bees chase the enemy and sting it for 5 turns. If it dies, they move on to the next one. Every 5 slingshot hits charge it.");
		}
	}

	/** parágrafo da ficha da classe; vazio em quem já tinha o seu */
	public static String sheet(HeroClass cls) {
		switch (cls) {
			case FIGHTER: case ARCHER: case SPECTRAL: case DRUID: case ALCHEMIST:
				return "\n\n" + Tr.t("Special: ") + "_" + name(cls) + "_. " + about(cls);
			case SUMMONER: case WARRIOR: case ROGUE:
				return "\n\n" + Tr.t("Special: ") + "_" + name(cls) + "_. " + about(cls) + Tr.t(" It is replaced when you choose a subclass.");
			case HUNTRESS: return "\n\n" + Tr.t("Special: ") + SpiritFocus.about();
			default: return "";
		}
	}

	@Override
	public String desc() {
		return about(hero().heroClass) + "\n\n" + (ready() ? Tr.t("Ready: tap the action button.")
				: Tr.t("Charge: ") + count + "/" + need(hero().heroClass));
	}

	@Override
	public Pair<Asset, Asset> icon() {
		return icon(hero().heroClass);
	}

	/** o desenho grande do especial, para a ficha do personagem */
	public static Asset largeIcon(HeroClass cls) {
		return icon(cls).getSecond();
	}

	private static Pair<Asset, Asset> icon(HeroClass cls) {
		switch (cls) {
			case FIGHTER: return new Pair<>(GeneralAsset.BUFF_JAMES_SPECIAL_COMBO, GeneralAsset.LARGE_BUFF_JAMES_SPECIAL_COMBO);
			case ARCHER: return new Pair<>(GeneralAsset.BUFF_JAMES_SPECIAL_BOLTS, GeneralAsset.LARGE_BUFF_JAMES_SPECIAL_BOLTS);
			case SPECTRAL: return new Pair<>(GeneralAsset.BUFF_JAMES_SPECIAL_CHARGE, GeneralAsset.LARGE_BUFF_JAMES_SPECIAL_CHARGE);
			case SUMMONER: return new Pair<>(GeneralAsset.BUFF_JAMES_SPECIAL_BOND, GeneralAsset.LARGE_BUFF_JAMES_SPECIAL_BOND);
			case WARRIOR: return new Pair<>(GeneralAsset.BUFF_JAMES_SPECIAL_PUNCH, GeneralAsset.LARGE_BUFF_JAMES_SPECIAL_PUNCH);
			case ALCHEMIST: return new Pair<>(GeneralAsset.BUFF_JAMES_SPECIAL_CHAIN, GeneralAsset.LARGE_BUFF_JAMES_SPECIAL_CHAIN);
			case ROGUE: return new Pair<>(GeneralAsset.BUFF_JAMES_SPECIAL_DAGGERS, GeneralAsset.LARGE_BUFF_JAMES_SPECIAL_DAGGERS);
			default: return new Pair<>(GeneralAsset.BUFF_JAMES_SPECIAL_SWARM, GeneralAsset.LARGE_BUFF_JAMES_SPECIAL_SWARM);
		}
	}

	@Override
	public String actionName() {
		return name();
	}

	@Override
	public Visual primaryVisual() {
		return new Image(Asset.getAssetFilePath(icon().getSecond()));
	}

	@Override
	public int indicatorColor() {
		return 0x5A1E0A;
	}

	@Override
	public float iconFadePercent() {
		int need = need(hero().heroClass);
		return Math.max(0, (need - count) / (float) need);
	}

	@Override
	public String iconTextDisplay() {
		return ready() ? "" : Integer.toString(count);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(COUNT, count);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		count = bundle.getInt(COUNT);
	}
}
