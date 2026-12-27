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
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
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
 * Um efeito por vez; beber outra troca.
 */
public class Tonic extends Buff implements SceneFx.Drawn {

	/** James (27/12): "um período curto, não pode ser longo, tipo 15 turnos" */
	public static final int TURNS = 15;

	public static final String[] TITLES = {Tr.n("Giant's Strength"), Tr.n("Endless Vigor"), Tr.n("Blood of Fire"), Tr.n("Skin of Ice"),
			Tr.n("Venom Veins"), Tr.n("Skin of Stone"), Tr.n("Lightning Hands"), Tr.n("Shadow Strike"), Tr.n("Feather Body"),
			Tr.n("Hawk's Eye"), Tr.n("Pure Body"), Tr.n("Bright Mind")};

	private static final String[] ABOUT = {
			Tr.n("Blows and flasks deal 30% more damage, and blows push the enemy back."),
			Tr.n("Recovers 2% of maximum health each turn."),
			Tr.n("Does not burn, and every hit sets the enemy on fire."),
			Tr.n("Takes 40% less damage, does not freeze, and chills whoever strikes him up close."),
			Tr.n("Immune to poison and toxic gas, and leaves a trail of toxic gas."),
			Tr.n("Takes half the damage, and is immune to paralysis."),
			Tr.n("Runs, and attacks twice as fast."),
			Tr.n("The first hit deals twice the damage."),
			Tr.n("Floats, and dodges twice as much."),
			Tr.n("Sees enemies through walls and never misses."),
			Tr.n("Nothing bad sticks to him: poison, fire, gas, blindness, weakness."),
			Tr.n("Gains 50% more experience.")};

	public int kind = -1;
	public int left = 0;
	private int total = TURNS;

	private TonicFx fx;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	/** as poções de elemento só o fazem girar com o talento Manifestar Elemento (James, 27/12) */
	public static boolean ready(Hero hero, int kind) {
		return wandOf(kind) == null || hero.pointsInTalent(Talent.AL_MANIFEST) > 0;
	}

	public static void start(Hero hero, int kind) {
		if (!ready(hero, kind)) return;
		Tonic t = hero.buff(Tonic.class);
		if (t != null) t.detach();
		t = new Tonic();
		//antes de entrar: o desenho e as proteções dependem do tipo
		t.kind = kind;
		t.total = t.left = turns(hero, kind);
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

	/** o efeito atual, ou -1 */
	public static int current(Char ch) {
		Tonic t = ch == null ? null : ch.buff(Tonic.class);
		return t == null ? -1 : t.kind;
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
		switch (current(hero)) {
			case Alchemist.STRENGTH: return Math.round(dmg * 1.3f);
			case Alchemist.INVISIBILITY: return dmg * 2;
			default: return dmg;
		}
	}

	/** Experiência (James, 27/12): além do nível, metade a mais de experiência por uns turnos */
	public static int exp(Hero hero, int exp) {
		return current(hero) == Alchemist.EXPERIENCE ? Math.round(exp * 1.5f) : exp;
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
		if (dmg <= 0 || wand.getClass() != wandOf(current(hero))) return dmg;
		//o que sobra da conta vira chance de +1: com dano baixo o bônus também aparece
		return (int) (dmg * wandBonus(hero) + Random.Float());
	}

	public static int taken(Hero hero, int dmg) {
		if (dmg <= 0) return dmg;
		switch (current(hero)) {
			case Alchemist.FROST: return Math.max(1, Math.round(dmg * 0.6f));
			case Alchemist.PARALYTIC: return Math.max(1, Math.round(dmg * 0.5f));
			default: return dmg;
		}
	}

	public static float evasion(Hero hero, float evasion) {
		return current(hero) == Alchemist.LEVITATION ? evasion * 2 : evasion;
	}

	public static boolean sure(Hero hero) {
		return current(hero) == Alchemist.MIND;
	}

	public static float delay(Hero hero, float delay) {
		return current(hero) == Alchemist.HASTE ? delay / 2 : delay;
	}

	public static void onHit(Hero hero, Char enemy) {
		Tonic t = hero.buff(Tonic.class);
		if (t == null) return;
		if (t.kind == Alchemist.FIRE) Buff.affect(enemy, Burning.class).reignite(enemy);
		else if (t.kind == Alchemist.INVISIBILITY) t.detach(); //o golpe da sombra é um só
		else if (t.kind == Alchemist.STRENGTH && !(hero.belongings.attackingWeapon() instanceof MissileWeapon)) t.push = enemy.id();
	}

	static void spendShadow(Hero hero) {
		Tonic t = hero.buff(Tonic.class);
		if (t != null && t.kind == Alchemist.INVISIBILITY) t.detach();
	}

	private int push = 0;

	/** depois do golpe, com a vida já descontada */
	public static void afterHit(Hero hero, Char enemy) {
		Tonic t = hero.buff(Tonic.class);
		if (t == null || t.push != enemy.id()) return;
		t.push = 0;
		if (enemy.isAlive()) Alchemist.nudge(hero, enemy);
	}

	public static void onDefend(Hero hero, Char enemy) {
		if (current(hero) == Alchemist.FROST && Dungeon.level.adjacent(hero.pos, enemy.pos)) {
			if (Random.Int(3) == 0) Buff.affect(enemy, Frost.class, 3f);
			else Buff.prolong(enemy, Chill.class, 5f);
		}
	}

	public static void trail(Hero hero, int cell) {
		if (current(hero) == Alchemist.TOXIC && !Dungeon.level.solid[cell])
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
		fx = on && target != null && target.sprite != null && target.sprite.parent != null ? new TonicFx(target.sprite, kind) : null;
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

	private static final String KIND = "kind", LEFT = "left", TOTAL = "total";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(KIND, kind);
		bundle.put(LEFT, left);
		bundle.put(TOTAL, total);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		kind = bundle.getInt(KIND);
		left = bundle.getInt(LEFT);
		total = Math.max(1, bundle.getInt(TOTAL));
		setImmunities();
	}
}
