package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.Freezing;
import com.qsr.customspd.actors.blobs.ParalyticGas;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.buffs.BlobImmunity;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Corrosion;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Ooze;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Slow;
import com.qsr.customspd.actors.buffs.Vertigo;
import com.qsr.customspd.actors.buffs.Vulnerable;
import com.qsr.customspd.actors.buffs.Weakness;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.wands.WandOfCorrosion;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfFrost;
import com.qsr.customspd.items.wands.WandOfLightning;
import com.qsr.customspd.items.wands.WandOfLivingEarth;
import com.watabou.utils.Reflection;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import kotlin.Pair;

/**
 * O Alquimista fortalecido pela poção que bebeu. Ele não se transforma: o elemento gira em volta dele (TonicFx).
 * Beber outra troca o efeito, menos com o Gole Duplo e nas misturas (Mixtures). Nada aqui imita outro personagem
 * (James, 27/12: invisível e golpe forte é só do Ladino): fora os elementos, as poções ajudam a alquimia.
 */
public class Tonic extends Buff implements SceneFx.Drawn {

	/** James (27/12): "um período curto, não pode ser longo, tipo 15 turnos" */
	public static final int TURNS = 15;
	private static final float ELIXIRIST = 0.15f;

	public static final String[] TITLES = {Tr.n("Giant's Strength"), Tr.n("Endless Vigor"), Tr.n("Blood of Fire"), Tr.n("Skin of Ice"),
			Tr.n("Venom Veins"), Tr.n("Skin of Stone"), Tr.n("Lightning Hands"), Tr.n("Hidden Workshop"), Tr.n("Feather Body"),
			Tr.n("Hawk's Eye"), Tr.n("Pure Body"), Tr.n("Bright Mind")};

	private static final String[] ABOUT = {
			Tr.n("Blows and flasks deal 30% more damage."),
			Tr.n("Recovers 2% of maximum health each turn."),
			Tr.n("Does not burn, and every hit sets the enemy on fire."),
			Tr.n("Takes 40% less damage, does not freeze, and chills whoever strikes him up close."),
			Tr.n("Immune to poison and toxic gas, and leaves a trail of toxic gas."),
			Tr.n("Takes half the damage, and is immune to paralysis."),
			Tr.n("Runs, and brews, drinks and throws flasks in half the time."),
			Tr.n("While unseen, brewing a flask costs half the essence. Attacking ends the effect."),
			Tr.n("Floats, and throws flasks 3 tiles farther."),
			Tr.n("Sees enemies through walls, and the surprise flask never misses."),
			Tr.n("Nothing bad sticks to him: poison, fire, gas, blindness, weakness."),
			Tr.n("Gains 50% more experience.")};

	public int kind = -1;
	public int left = 0;
	private int total = TURNS;
	/** Gole Duplo: já é a sobra da poção anterior */
	private boolean fading = false;
	/** Sangue de Gigante: ele cresce */
	private boolean giant = false;

	private TonicFx fx;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	/** as poções de elemento só o fazem girar com o talento Manifestar Elemento (James, 27/12) */
	public static boolean ready(Hero hero, int kind) {
		return wandOf(kind) == null || hero.pointsInTalent(Talent.AL_MANIFEST) > 0;
	}

	/** beber outra apaga a anterior; com o Gole Duplo a anterior ainda fica 3, 5 ou 7 turnos */
	public static void start(Hero hero, int kind) {
		if (!ready(hero, kind)) return;
		fade(hero, kind);
		add(hero, kind, turns(hero, kind), false);
	}

	/** mistura: os dois efeitos entram juntos */
	static void mix(Hero hero, int first, int second, boolean giant) {
		fade(hero, first);
		for (Tonic t : hero.buffs(Tonic.class)) if (t.kind == second) t.detach();
		int turns = hero.subClass == HeroSubClass.ELIXIRIST ? TURNS * 3 / 2 : TURNS;
		add(hero, first, turns, giant);
		add(hero, second, turns, false);
	}

	private static void fade(Hero hero, int kind) {
		int points = hero.pointsInTalent(Talent.AL_DOUBLE_SIP);
		for (Tonic t : hero.buffs(Tonic.class)) {
			if (points == 0 || t.fading || t.kind == kind) t.detach();
			else {
				t.fading = true;
				t.left = Math.min(t.left, 1 + 2 * points);
			}
		}
	}

	private static void add(Hero hero, int kind, int turns, boolean giant) {
		Tonic t = new Tonic();
		//antes de entrar: o desenho e as proteções dependem do tipo
		t.kind = kind;
		t.total = t.left = turns;
		t.giant = giant;
		t.setImmunities();
		t.attachTo(hero);
		if (kind == Alchemist.PURITY) {
			PotionOfHealing.cure(hero);
			Buff.detach(hero, Burning.class);
			Buff.detach(hero, Ooze.class);
			Buff.detach(hero, Corrosion.class);
		} else if (kind == Alchemist.FIRE) {
			Buff.detach(hero, Burning.class);
		} else if (kind == Alchemist.FROST) {
			Buff.detach(hero, Chill.class);
		} else if (kind == Alchemist.TOXIC) {
			Buff.detach(hero, Poison.class);
		}
	}

	/** este efeito está valendo? (o Gole Duplo e as misturas deixam mais de um) */
	public static boolean has(Char ch, int kind) {
		if (ch != null) for (Tonic t : ch.buffs(Tonic.class)) if (t.kind == kind) return true;
		return false;
	}

	private void setImmunities() {
		immunities.clear();
		switch (kind) {
			case Alchemist.FIRE: add(Fire.class, Burning.class); break;
			case Alchemist.FROST: add(Freezing.class, Frost.class, Chill.class); break;
			case Alchemist.TOXIC: add(ToxicGas.class, Poison.class); break;
			case Alchemist.PARALYTIC: add(ParalyticGas.class, Paralysis.class); break;
			case Alchemist.PURITY:
				immunities.addAll(new BlobImmunity().immunities());
				add(Burning.class, Poison.class, Blindness.class, Weakness.class, Vulnerable.class, Slow.class, Cripple.class,
						Vertigo.class, Bleeding.class, Ooze.class, Corrosion.class, Chill.class);
				break;
			default:
		}
	}

	private void add(Class... what) {
		for (Class c : what) immunities.add(c);
	}

	// ---------- o que muda na luta

	/** golpes e frascos do herói */
	public static int damage(Hero hero, int dmg) {
		float times = has(hero, Alchemist.STRENGTH) ? 1.3f : 1f;
		//Mestre dos Elixires: qualquer poção valendo já deixa ele um pouco mais forte
		if (hero.subClass == HeroSubClass.ELIXIRIST && hero.buff(Tonic.class) != null) times += ELIXIRIST;
		return Math.round(dmg * times);
	}

	/** quanto demora preparar, beber ou jogar um frasco */
	static float time(Char ch) {
		return has(ch, Alchemist.HASTE) ? 0.5f : 1f;
	}

	/** quanto demora beber: o Mestre dos Elixires bebe sem gastar a vez */
	static float sip(Hero hero) {
		return hero.subClass == HeroSubClass.ELIXIRIST ? 0f : time(hero);
	}

	/** casas a mais para jogar frascos */
	static int reach(Char ch) {
		return has(ch, Alchemist.LEVITATION) ? 3 : 0;
	}

	/** Experiência (James, 27/12): além do nível, metade a mais de experiência por uns turnos */
	public static int exp(Hero hero, int exp) {
		return has(hero, Alchemist.EXPERIENCE) ? Math.round(exp * 1.5f) : exp;
	}

	/** James (27/12): a varinha do mesmo elemento da poção que gira nele bate mais forte */
	/** James (27/12): 50% "é muito roubado"; 15% e no máximo 30% */
	private static float wandBonus(Hero hero) {
		return hero.pointsInTalent(Talent.AL_MANIFEST) > 1 ? 1.3f : 1.15f;
	}

	/** a varinha que combina com a poção, ou null */
	public static Class<? extends Wand> wandOf(int kind) {
		switch (kind) {
			case Alchemist.FIRE: return WandOfFireblast.class;
			case Alchemist.FROST: return WandOfFrost.class;
			case Alchemist.TOXIC: return WandOfCorrosion.class;
			case Alchemist.PARALYTIC: return WandOfLivingEarth.class;
			case Alchemist.HASTE: return WandOfLightning.class;
			case Alchemist.LEVITATION: return WindWand.class;
			default: return null;
		}
	}

	public static int wand(Hero hero, Wand wand, int dmg) {
		if (dmg <= 0 || hero == null || hero.pointsInTalent(Talent.AL_MANIFEST) == 0) return dmg;
		for (Tonic t : hero.buffs(Tonic.class))
			//o que sobra da conta vira chance de +1: com dano baixo o bônus também aparece
			if (wand.getClass() == wandOf(t.kind)) return (int) (dmg * wandBonus(hero) + Random.Float());
		return dmg;
	}

	public static int taken(Hero hero, int dmg) {
		if (dmg <= 0) return dmg;
		//as duas peles juntas não somam: vale a mais forte
		if (has(hero, Alchemist.PARALYTIC)) return Math.max(1, Math.round(dmg * 0.5f));
		return has(hero, Alchemist.FROST) ? Math.max(1, Math.round(dmg * 0.6f)) : dmg;
	}

	public static boolean sure(Hero hero) {
		return has(hero, Alchemist.MIND) && hero.belongings.attackingWeapon() instanceof Alembic.Acid;
	}

	public static void onHit(Hero hero, Char enemy) {
		if (has(hero, Alchemist.FIRE)) Buff.affect(enemy, Burning.class).reignite(enemy);
		reveal(hero);
	}

	/** atacar acaba com a oficina escondida */
	public static void reveal(Hero hero) {
		for (Tonic t : hero.buffs(Tonic.class)) if (t.kind == Alchemist.INVISIBILITY) t.detach();
	}

	public static void onDefend(Hero hero, Char enemy) {
		if (!Dungeon.level.adjacent(hero.pos, enemy.pos)) return;
		if (has(hero, Alchemist.FROST)) {
			if (Random.Int(3) == 0) Buff.affect(enemy, Frost.class, 3f);
			else Buff.prolong(enemy, Chill.class, 5f);
		}
		//Elemento Vivo: quem bate de perto pode sofrer o elemento que gira
		int chance = 10 * hero.pointsInTalent(Talent.AL_LIVING_ELEMENT);
		if (chance == 0) return;
		for (Tonic t : hero.buffs(Tonic.class)) if (wandOf(t.kind) != null && Random.Int(100) < chance) t.touch(enemy);
	}

	private void touch(Char enemy) {
		switch (kind) {
			case Alchemist.FIRE: Buff.affect(enemy, Burning.class).reignite(enemy); break;
			case Alchemist.FROST: Buff.affect(enemy, Frost.class, 3f); break;
			case Alchemist.TOXIC: Buff.affect(enemy, Poison.class).set(3 + Dungeon.scalingDepth() / 3); break;
			case Alchemist.PARALYTIC: Buff.prolong(enemy, Cripple.class, 5f); break;
			case Alchemist.HASTE: Buff.prolong(enemy, Paralysis.class, 2f); break;
			case Alchemist.LEVITATION: Buff.prolong(enemy, Vertigo.class, 3f); break;
			default:
		}
	}

	public static void trail(Hero hero, int cell) {
		if (has(hero, Alchemist.TOXIC) && !Dungeon.level.solid[cell])
			GameScene.add(Blob.seed(cell, 30, ToxicGas.class));
	}

	// ---------- o tempo

	@Override
	public boolean act() {
		if (kind == Alchemist.HEALING && target.isAlive() && target.HP < target.HT) {
			target.HP = Math.min(target.HT, target.HP + Math.max(1, target.HT / 50));
			if (target.sprite != null && left % 3 == 0) target.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
		}
		if (--left <= 0) detach();
		else spend(TICK);
		return true;
	}

	@Override
	public void fx(boolean on) {
		if (fx != null) fx.stop();
		fx = null;
		if (target == null || target.sprite == null) return;
		if (giant) {
			target.sprite.scale.set(on ? 1.25f : 1f);
			target.sprite.place(target.pos);
		}
		if (!on || target.sprite.parent == null) return;
		int turn = 0;
		for (Tonic t : target.buffs(Tonic.class)) if (t != this) turn++;
		fx = new TonicFx(target.sprite, kind, turn);
	}

	@Override
	public Pair<Asset, Asset> icon() {
		switch (kind) {
			case Alchemist.STRENGTH: return BuffIndicator.FURY;
			case Alchemist.HEALING: return BuffIndicator.HEALING;
			case Alchemist.FIRE: return BuffIndicator.FIRE;
			case Alchemist.FROST: return BuffIndicator.FROST;
			case Alchemist.TOXIC: return BuffIndicator.POISON;
			case Alchemist.PARALYTIC: return BuffIndicator.ARMOR;
			case Alchemist.HASTE: return BuffIndicator.HASTE;
			case Alchemist.INVISIBILITY: return BuffIndicator.INVISIBLE;
			case Alchemist.LEVITATION: return BuffIndicator.LEVITATION;
			case Alchemist.MIND: return BuffIndicator.MIND_VISION;
			case Alchemist.PURITY: return BuffIndicator.IMMUNITY;
			default: return BuffIndicator.BLESS;
		}
	}

	/** Mestre dos Elixires: metade a mais, menos no elemento, que nunca passa de 15 turnos */
	public static int turns(Hero hero, int kind) {
		if (wandOf(kind) != null) return hero.pointsInTalent(Talent.AL_MANIFEST) > 1 || hero.subClass == HeroSubClass.ELIXIRIST ? TURNS : 10;
		return hero.subClass == HeroSubClass.ELIXIRIST ? TURNS * 3 / 2 : TURNS;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(left);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (total - left) / (float) total);
	}

	public static String title(int kind) {
		return Tr.t(TITLES[kind]);
	}

	public static String about(int kind) {
		String text = Tr.t(ABOUT[kind]);
		Class<? extends Wand> wand = wandOf(kind);
		return wand == null ? text : text + " " + Tr.t("The %1$s deals %2$d%% more damage.", Reflection.newInstance(wand).name(), Math.round((wandBonus(Dungeon.hero) - 1) * 100));
	}

	@Override
	public String name() {
		return kind < 0 ? "" : title(kind);
	}

	@Override
	public String desc() {
		return kind < 0 ? "" : about(kind) + "\n\n" + Tr.t("Turns remaining: ") + left + ".";
	}

	private static final String KIND = "kind", LEFT = "left", TOTAL = "total", FADING = "fading", GIANT = "giant";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
		bundle.put(LEFT, left);
		bundle.put(TOTAL, total);
		bundle.put(FADING, fading);
		bundle.put(GIANT, giant);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		kind = bundle.getInt(KIND);
		left = bundle.getInt(LEFT);
		total = Math.max(1, bundle.getInt(TOTAL));
		fading = bundle.getBoolean(FADING);
		giant = bundle.getBoolean(GIANT);
		setImmunities();
	}
}
