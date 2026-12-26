package com.qsr.customspd.james;

import com.qsr.customspd.actors.buffs.ArtifactRecharge;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Hunger;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Recharging;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.food.Food;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.utils.GLog;
import kotlin.Pair;

/**
 * Bebidas da alquimista: milkshake, vitamina, café e chá. Matam a fome como qualquer comida, e cada uma dá um efeito
 * curto e pequeno. Só uma bebida com efeito por vez: enquanto o efeito dura, as outras só matam a fome.
 */
public class Bebidas {

	/** turnos em que vale o efeito da última bebida */
	static final float TURNS = 3f;

	/** marca que uma bebida está fazendo efeito (sem ícone na tela) */
	public static class Ativa extends FlavourBuff {
		{ type = buffType.POSITIVE; }
		@Override public Pair<Asset, Asset> icon() { return BuffIndicator.NONE; }
	}

	public abstract static class Drink extends Food {

		{
			stackable = true;
			energy = Hunger.HUNGRY;
		}

		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			if (hero.buff(Ativa.class) != null) {
				GLog.w(Tr.t("You still feel the last drink. This one only fills your stomach."));
				return;
			}
			Buff.affect(hero, Ativa.class, TURNS);
			effect(hero);
		}

		/** o efeito pequeno da bebida (chamado só quando não há outro ativo) */
		protected abstract void effect(Hero hero);
	}

	/** milkshake de morango: um escudo pequeno que diminui com o tempo */
	public static class Milkshake extends Drink {
		{ image = GeneralAsset.JAMES_DRINK_MILKSHAKE; }
		@Override public String name() { return Tr.t("strawberry milkshake"); }
		@Override public String desc() { return Tr.t("A thick strawberry milkshake with a striped straw. A small shield of cream stays on you for a while."); }
		@Override protected void effect(Hero hero) {
			Buff.affect(hero, Barrier.class).setShield(Math.max(3, hero.HT / 10));
		}
	}

	/** vitamina de banana: carga de artefatos por um pouco de tempo */
	public static class Vitamin extends Drink {
		{ image = GeneralAsset.JAMES_DRINK_VITAMIN; }
		@Override public String name() { return Tr.t("banana smoothie"); }
		@Override public String desc() { return Tr.t("A creamy banana smoothie. It gives your artifacts a little boost."); }
		@Override protected void effect(Hero hero) {
			Buff.affect(hero, ArtifactRecharge.class).prolong(2f);
		}
	}

	/** café forte na caneca: recarrega varinhas e artefatos por poucos turnos */
	public static class Coffee extends Drink {
		{ image = GeneralAsset.JAMES_DRINK_COFFEE; }
		@Override public String name() { return Tr.t("strong coffee"); }
		@Override public String desc() { return Tr.t("Strong coffee in a mug, still hot. Your wands and artifacts recharge faster for a few turns."); }
		@Override protected void effect(Hero hero) {
			Buff.affect(hero, Recharging.class, 2f);
			Buff.affect(hero, ArtifactRecharge.class).prolong(2f);
		}
	}

	/** chá de ervas: só tira o veneno, não cura o resto */
	public static class Tea extends Drink {
		{ image = GeneralAsset.JAMES_DRINK_TEA; }
		@Override public String name() { return Tr.t("herbal tea"); }
		@Override public String desc() { return Tr.t("Herbal tea in a cup with a saucer. It calms the poison in your blood and does nothing else."); }
		@Override protected void effect(Hero hero) {
			Poison p = hero.buff(Poison.class);
			if (p != null) p.detach();
		}
	}
}
