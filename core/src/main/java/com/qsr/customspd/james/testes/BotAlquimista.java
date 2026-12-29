package com.qsr.customspd.james.testes;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.weapon.melee.MeleeWeapon;
import com.qsr.customspd.james.Alchemist;
import com.qsr.customspd.james.Alembic;
import com.qsr.customspd.james.ClassSpecial;
import com.qsr.customspd.james.Melting;
import com.qsr.customspd.james.Mixtures;
import com.qsr.customspd.james.Tonic;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.scenes.GameScene;

/**
 * Como o robô (Explorador e Duelo) joga com o Alquimista: guarda curas, prepara frascos fora da luta, derrete arma pesada,
 * bebe a pele de pedra (Elixires), joga misturas e frascos nos fortes e nos grupos, e o frasco ácido no resto.
 */
final class BotAlquimista {

	private BotAlquimista() {}

	private static final int[] ATTACK = {Alchemist.FIRE, Alchemist.TOXIC, Alchemist.FROST, Alchemist.PARALYTIC};

	static boolean is(Hero hero) {
		return hero.heroClass == HeroClass.ALCHEMIST && Alchemist.alembic(hero) != null;
	}

	/** o que ele não consegue empunhar */
	static boolean heavy(Hero hero, Item it) {
		return Melting.heavy(hero, it);
	}

	static float acid(Hero hero) {
		Alembic a = Alchemist.alembic(hero);
		return (a.acidMin(hero) + a.acidMax(hero)) / 2f;
	}

	/** dá para jogar daqui e acertar */
	static boolean reach(Hero hero, Mob m) {
		return Dungeon.level.distance(hero.pos, m.pos) <= Alembic.RANGE
				&& new Ballistica(hero.pos, m.pos, Ballistica.PROJECTILE).collisionPos == m.pos;
	}

	/** sem inimigo à vista: derrete, destila e prepara; o que fez, ou null */
	static String tend(Hero hero) {
		Alembic a = Alchemist.alembic(hero);
		for (MeleeWeapon w : Melting.inBag(hero)) {
			if (a.essence + Melting.worth(w) <= Alembic.MAX && Melting.melt(hero, w)) return "derreter arma";
		}
		for (Plant.Seed s : Alembic.pairs(hero)) {
			Alembic.distill(hero, s);
			return "destilar sementes";
		}
		//frasco surpresa: o ataque comum gasta um, então prepara antes de faltar
		if (a.wild() < 2 && a.essence >= Alembic.WILD_COST && a.brewWild(hero)) return "preparar frasco surpresa";
		if (a.count() >= Alembic.capacity(hero)) return null;
		//uma cura guardada cedo, duas quando o alambique já enche mais
		if (a.count(Alchemist.HEALING) < 2) {
			if (Alembic.brewable(Alchemist.HEALING) && a.essence >= Alembic.cost(hero, Alchemist.HEALING))
				return a.brew(hero, Alchemist.HEALING) ? "preparar cura" : null;
			//junta para a cura, mas não fica sem frasco nenhum de ataque
			if (attacks(a) >= 2) return null;
		}
		//Mestre dos Elixires: a pele e a força vêm antes dos frascos de jogar
		if (sips(hero)) {
			int skin = skin(a, true);
			if (skin >= 0 && a.count(skin) < 2) return brew(a, hero, skin);
			if (Alembic.brewable(Alchemist.STRENGTH) && a.count(Alchemist.STRENGTH) < 1) return brew(a, hero, Alchemist.STRENGTH);
			if (skin >= 0) return brew(a, hero, skin);
		}
		int kind = -1;
		for (int k : ATTACK) if (Alembic.brewable(k) && (kind < 0 || a.count(k) < a.count(kind))) kind = k;
		return kind < 0 ? null : brew(a, hero, kind);
	}

	private static String brew(Alembic a, Hero hero, int kind) {
		return a.essence >= Alembic.cost(hero, kind) && a.brew(hero, kind) ? "preparar frasco" : null;
	}

	/** luta bebendo: o Mestre dos Elixires com o talento do elemento */
	private static boolean sips(Hero hero) {
		return hero.subClass == HeroSubClass.ELIXIRIST && Tonic.ready(hero, Alchemist.FROST);
	}

	/** a pele que mais protege: pedra e, sem ela, gelo; brew = que ele sabe preparar, senão que está pronta */
	private static int skin(Alembic a, boolean brew) {
		for (int k : new int[]{Alchemist.PARALYTIC, Alchemist.FROST}) if (brew ? Alembic.brewable(k) : a.count(k) > 0) return k;
		return -1;
	}

	private static int attacks(Alembic a) {
		int n = 0;
		for (int k : ATTACK) n += a.count(k);
		return n;
	}

	/** bebe o frasco de cura */
	static boolean heal(Hero hero) {
		Alembic a = Alchemist.alembic(hero);
		return sip(a, hero, Alchemist.HEALING);
	}

	/** o que ele faz contra este inimigo, ou null (segue a luta comum); strong = vale gastar frasco */
	static String fight(Hero hero, Mob enemy, int group, boolean strong, boolean flasks) {
		Alembic a = Alchemist.alembic(hero);
		int d = Dungeon.level.distance(hero.pos, enemy.pos);
		if (flasks && sips(hero) && (strong || group >= 2 || hero.HP < hero.HT * 0.6f)) {
			boolean skinned = Tonic.has(hero, Alchemist.PARALYTIC) || Tonic.has(hero, Alchemist.FROST);
			//a força primeiro, de longe; a pele por cima, quando vão encostar (com o Gole Duplo as duas ficam juntas um pouco)
			if (d >= 4 && strong && !skinned && !Tonic.has(hero, Alchemist.STRENGTH) && sip(a, hero, Alchemist.STRENGTH)) return "beber força";
			int skin = skin(a, false);
			if (d <= 3 && !skinned && skin >= 0 && sip(a, hero, skin)) return "beber pele " + skin;
		}
		if (!reach(hero, enemy)) return null;
		ClassSpecial special = hero.buff(ClassSpecial.class);
		if (special != null && special.ready()) {
			special.doAction();
			if (!hero.ready) return "especial";
		}
		if (flasks && d >= 2 && (strong || group >= 3)) {
			for (int mix : new int[]{Mixtures.CLOUD, Mixtures.SHARDS, Mixtures.STEAM}) {
				if (!Mixtures.unlocked(hero, mix) || !Mixtures.ready(a, mix)) continue;
				Mixtures.use(a, hero, mix);
				if (aim(hero, enemy)) return "mistura " + mix;
			}
			if (hero.subClass == HeroSubClass.MIXER && a.count(Alchemist.FIRE) > 0 && a.partners(Alchemist.FIRE).contains(Alchemist.TOXIC) && d >= 4) {
				a.aimTwo(hero, Alchemist.FIRE, Alchemist.TOXIC);
				if (aim(hero, enemy)) return "dois frascos";
			}
			for (int k : ATTACK) {
				//gás e fogo chegam nele quando o alvo está perto; quem está gelado ou parado não precisa de outro
				if (sips(hero) && (k == Alchemist.PARALYTIC || k == Alchemist.FROST)) continue; //guarda para beber
				if (a.count(k) == 0 || d < (k == Alchemist.FROST ? 3 : 4)) continue;
				if (k == Alchemist.FROST && enemy.buff(Frost.class) != null || enemy.paralysed > 0 && k == Alchemist.PARALYTIC) continue;
				a.aim(hero, k);
				if (aim(hero, enemy)) return "frasco " + k;
			}
		}
		return null;
	}

	private static boolean sip(Alembic a, Hero hero, int kind) {
		if (a.count(kind) == 0) return false;
		a.drink(hero, kind);
		return !hero.ready;
	}

	/** o frasco ácido */
	static boolean throwAcid(Hero hero, Mob enemy) {
		if (!reach(hero, enemy) || Alchemist.alembic(hero).wild() <= 0) return false;
		Alchemist.alembic(hero).throwAcid(hero);
		return aim(hero, enemy);
	}

	private static boolean aim(Hero hero, Mob enemy) {
		if (GameScene.isCellSelecting()) GameScene.handleCell(enemy.pos);
		if (GameScene.isCellSelecting()) GameScene.cancelCellSelector();
		return !(hero.ready && Actor.isActing(hero));
	}

	/** Duelo: enche o alambique (o máximo que ele levaria para uma luta) */
	static void stock(Hero hero, int upgrades) {
		Alembic old = Alchemist.alembic(hero);
		if (old != null) old.detachAll(hero.belongings.backpack);
		Alembic a = new Alembic();
		a.level(upgrades);
		hero.belongings.backpack.items.add(a);
		new com.qsr.customspd.items.potions.PotionOfToxicGas().identify();
		for (int i = 0; a.count() < Alembic.capacity(hero); i++) a.fill(sips(hero) ? (i % 3 == 0 ? Alchemist.STRENGTH : Alchemist.PARALYTIC) : ATTACK[i % 3]);
	}
}
