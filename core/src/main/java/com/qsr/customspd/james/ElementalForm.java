package com.qsr.customspd.james;

import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.ConfusionGas;
import com.qsr.customspd.actors.blobs.Electricity;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.blobs.Freezing;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Vertigo;
import com.qsr.customspd.actors.buffs.Vulnerable;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.plants.Blindweed;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.plants.Icecap;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.plants.Stormvine;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.utils.GLog;
import com.watabou.utils.Bundle;
import kotlin.Pair;

/**
 * Subclasse Elemental da Druida (James 21/12): ela come uma semente do elemento e vira o elemental.
 * A forma dura 10 turnos; cada semente a mais do mesmo elemento soma tempo, até 30. Comer outra
 * semente troca a forma e zera o tempo. Por onde ela passa fica um rastro do elemento por 2 turnos,
 * que machuca os inimigos; ela não sofre com o próprio elemento. Cabelo e olhos continuam verdes
 * (desenhos james_druid_<elemento>.png, tools: /mnt/project-files/druida/elemental/v2).
 */
public class ElementalForm extends Buff {

	public static final String[] NAMES = {"fogo", "gelo", "ar", "raio"};
	public static final String[] TITLES = {Tr.n("Fire"), Tr.n("Ice"), Tr.n("Air"), Tr.n("Lightning")};
	public static final int BASE = 10, MAX = 30;
	public static final String AC_EAT = "EAT_ELEMENT";

	/** subclasse Elemental (no código, o antigo Senhor da Geada) */
	public static final HeroSubClass SUBCLASS = HeroSubClass.FROSTLORD;

	/** TESTE (James 26/12): o que ocupa a vaga do raio: 0 raio, 1 pedra, 2 grama */
	public static int fourth = System.getenv("JAMES_FORMA") == null ? 0 : Integer.parseInt(System.getenv("JAMES_FORMA"));

	public int element = -1;
	public int left = 0;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	/** elemento da semente: 0 fogo, 1 gelo, 2 ar, 3 raio; -1 = não serve */
	public static int elementOf(Plant.Seed seed) {
		if (seed instanceof Firebloom.Seed) return 0;
		if (seed instanceof Icecap.Seed) return 1;
		if (seed instanceof Stormvine.Seed) return 2;
		if (seed instanceof Blindweed.Seed) return 3;
		return -1;
	}

	public static boolean canEat(Hero hero, Plant.Seed seed) {
		return hero != null && hero.subClass == SUBCLASS && elementOf(seed) >= 0;
	}

	/** a forma atual do herói, ou -1 */
	public static int current(Char ch) {
		ElementalForm f = ch == null ? null : ch.buff(ElementalForm.class);
		return f == null ? -1 : f.element;
	}

	/** comer a semente: entra na forma, soma tempo ou troca de elemento */
	public static void eat(Hero hero, Plant.Seed seed) {
		int el = elementOf(seed);
		if (el < 0) return;
		seed.detach(hero.belongings.backpack);
		int per = BASE + 3 * hero.pointsInTalent(Talent.SC_FROSTLORD_1);
		ElementalForm f = hero.buff(ElementalForm.class);
		com.watabou.gltextures.SmartTexture before = f != null && f.element == el || hero.sprite == null ? null : hero.sprite.texture;
		if (f != null && f.element == el) {
			f.left = Math.min(MAX, f.left + per);
		} else {
			if (f != null) f.detachQuiet();
			f = Buff.affect(hero, ElementalForm.class);
			f.element = el;
			f.left = Math.min(MAX, per);
			f.setImmunities();
		}
		GLog.p(Tr.t("Elemental form: ") + Tr.t(TITLES[el]) + " (" + f.left + Tr.t(" turns)."));
		if (hero.sprite != null) {
			//mais tempo na mesma forma: só o brilho de sempre; forma nova: a transformação
			if (before == null) hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
			if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateArmor();
			FormFx.play(hero.sprite, before, el);
		}
		Buff.prolong(hero, Vulnerable.class, 2f);
		hero.spendAndNext(1f);
	}

	public void setImmunities() {
		immunities.clear();
		switch (element) {
			case 0: immunities.add(Fire.class); immunities.add(Burning.class); break;
			case 1: immunities.add(Freezing.class); immunities.add(Frost.class); immunities.add(Chill.class); break;
			case 2: immunities.add(ConfusionGas.class); immunities.add(Vertigo.class); break;
			case 3:
				if (fourth == 1) { immunities.add(FormTrail.Stones.class); immunities.add(com.qsr.customspd.actors.buffs.Cripple.class); }
				else if (fourth == 2) { immunities.add(FormTrail.Thorns.class); immunities.add(com.qsr.customspd.actors.buffs.Roots.class); }
				else { immunities.add(Electricity.class); immunities.add(Paralysis.class); }
				break;
		}
	}

	/** rastro na casa que ela acabou de pisar */
	public static void trail(Hero hero, int cell) {
		int el = current(hero);
		if (el < 0 || cell < 0 || Dungeon.level == null || Dungeon.level.solid[cell]) return;
		float strong = 1f + 0.5f * hero.pointsInTalent(Talent.SC_FROSTLORD_2);
		switch (el) {
			case 0: GameScene.add(Blob.seed(cell, Math.round(2 * strong), Fire.class)); break;
			case 1: GameScene.add(Blob.seed(cell, Math.round(2 * strong), Freezing.class)); break;
			case 2: GameScene.add(Blob.seed(cell, Math.round(8 * strong), ConfusionGas.class)); break;
			case 3: {
				Class<? extends Blob> kind = fourth == 1 ? FormTrail.Stones.class : fourth == 2 ? FormTrail.Thorns.class : Electricity.class;
				GameScene.add(Blob.seed(cell, Math.round(2 * strong), kind));
				break;
			}
		}
	}

	@Override
	public boolean act() {
		//James 23/12: na forma ela fica vulnerável a tudo (leva 33% a mais de dano)
		if (left > 0 && target != null) Buff.prolong(target, Vulnerable.class, 2f);
		left--;
		if (left <= 0) {
			end();
			return true;
		}
		spend(TICK);
		return true;
	}

	private void end() {
		if (target instanceof Hero) {
			Hero hero = (Hero) target;
			int pts = hero.pointsInTalent(Talent.SC_FROSTLORD_3);
			if (pts > 0) hero.HP = Math.min(hero.HT, hero.HP + Math.round(hero.HT * 0.05f * pts));
			GLog.i(Tr.t("The Druid returns to normal form."));
		}
		detach();
	}

	/** sai da forma sem aviso (troca de elemento) */
	public void detachQuiet() {
		super.detach();
	}

	@Override
	public void detach() {
		super.detach();
		if (target != null && target.sprite instanceof HeroSprite) ((HeroSprite) target.sprite).updateArmor();
	}

	@Override
	public Pair<Asset, Asset> icon() {
		switch (element) {
			case 0: return BuffIndicator.FIRE;
			case 1: return BuffIndicator.FROST;
			case 2: return BuffIndicator.VERTIGO;
			default: return BuffIndicator.RECHARGING;
		}
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(left);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (MAX - left) / (float) MAX);
	}

	@Override
	public String name() {
		return Tr.t("Form: ") + (element >= 0 ? Tr.t(TITLES[element]) : "elemental");
	}

	@Override
	public String desc() {
		return Tr.t("The Druid is an elemental of ") + (element >= 0 ? Messages.lowerCase(Tr.t(TITLES[element])) : "?")
				+ Tr.t(". Wherever she walks she leaves a trail of the element, which hurts enemies; she is not harmed by it. Eating another seed of the same element adds time (up to ") + MAX + Tr.t(" turns); a different element changes the form.\n\nTurns remaining: ") + left + ".";
	}

	private static final String ELEMENT = "element", LEFT = "left";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ELEMENT, element);
		bundle.put(LEFT, left);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		element = bundle.getInt(ELEMENT);
		left = bundle.getInt(LEFT);
		setImmunities();
	}
}
