package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.KindOfWeapon;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.SpiritBow;
import com.qsr.customspd.items.weapon.melee.*;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.utils.Random;

/**
 * Grau do item (sistema único de melhoria, 16/12): Comum, Raro, Épico e Lendário. Vale para armas,
 * armaduras, varinhas e as armas exclusivas (cajado, arco, livro de poderes). Sobe só na Forja
 * do Ferreiro ({@link Forja}), com fragmentos. Substitui a antiga evolução (+I, +II, +III) e a
 * antiga forja de raridade.
 *
 * Dois grupos, porque as armas mágicas já nascem fracas e não ganham força:
 * - armas e armaduras: +15%, +30%, +50%; Épico e Lendário ganham um poder; Lendário ganha nome;
 * - mágicas (varinhas, cajados, arco, livro): +35%, +75%, +150%, cargas a mais e chance de não gastar carga.
 */
public class Rarity {

	public static final int MAX = 3;
	private static final float[] MAGIC = {1f, 1.35f, 1.75f, 2.5f};
	private static final float[] GEAR = {1f, 1.15f, 1.30f, 1.50f};
	private static final String[] NAMES = {Tr.n("Common"), Tr.n("Rare"), Tr.n("Epic"), Tr.n("Legendary")};
	private static final int[] COLORS = {0xFFFFFF, 0x3388FF, 0xAA44FF, 0xFFBB22};

	public static int roll() {
		int n = Random.Int(100);
		return n < 60 ? 0 : n < 85 ? 1 : n < 96 ? 2 : 3;
	}

	/** chance, em mil, de arma ou armadura achada nascer com cada grau: cresce até o andar 100 (varinha: 250, 110, 40) */
	static int gearChance(int grade, int floor) {
		int f = Math.max(0, Math.min(100, floor));
		return grade == 1 ? 40 + 110 * f / 100 : grade == 2 ? 60 * f / 100 : grade == 3 ? f / 10 : 0;
	}

	static int gearGrade(int roll, int floor) {
		for (int g = MAX; g > 0; g--) {
			roll -= gearChance(g, floor);
			if (roll < 0) return g;
		}
		return 0;
	}

	/**
	 * Grau de nascença da arma ou armadura achada (26/12), escondido como o da varinha. Conta como presente: não rende
	 * fragmentos na Bancada. O sorteio sai do próprio item e do andar, com gerador à parte: assim o resto do mapa da
	 * mesma semente continua igual.
	 */
	public static void born(Item item) {
		int floor = Scaling.floor();
		if (floor == 0 || !gradable(item) || magic(item)) return;
		Random.pushGenerator(Dungeon.seedCurDepth() + 1000003L * item.getClass().getName().hashCode()
				+ 31L * item.trueLevel() + (item.cursed ? 7 : 0));
		item.rarity = item.giftRarity = gearGrade(Random.Int(1000), floor);
		Random.popGenerator();
	}

	/** arma e armadura de loja são sempre comuns: o preço não conta o grau */
	public static void plain(Item item) {
		if (!magic(item)) item.rarity = item.giftRarity = 0;
	}

	/** varinhas, cajados, o arco espiritual, o estilingue da Druida e o livro de poderes */
	public static boolean magic(Item item) {
		return item instanceof Wand || item instanceof MagesStaff || item instanceof SpiritBow || item instanceof Fists
				|| item instanceof Slingshot;
	}

	/** o item pode ter grau */
	public static boolean gradable(Item item) {
		if (item == null) return false;
		if (magic(item)) return true;
		return (item instanceof MeleeWeapon || item instanceof Armor) && !item.unique;
	}

	/** multiplicador do grau (dano, ou defesa na armadura); o Grande Cajado ganha 10% a mais */
	public static float mult(Item item) {
		if (item == null || item.rarity <= 0) return 1f;
		int r = Math.min(MAX, item.rarity);
		if (!magic(item)) return GEAR[r];
		return item instanceof GreatStaff ? MAGIC[r] * 1.1f : MAGIC[r];
	}

	public static float mult(Item item, int rarity) {
		int old = item.rarity;
		item.rarity = rarity;
		float m = mult(item);
		item.rarity = old;
		return m;
	}

	/** o valor com o bônus só do grau que o jogador já conhece (textos da ficha) */
	public static int visible(Item item, int value) {
		return Math.round(value * mult(item, shown(item)));
	}

	public static int apply(Item item, int value) {
		return Math.round(value * mult(item));
	}

	/** golpe do herói e defesa da armadura: só armas e armaduras (as mágicas já somam no próprio dano) */
	public static int applyGear(Item item, int value) {
		return item == null || magic(item) ? value : apply(item, value);
	}

	public static String nameOf(int rarity) {
		return Tr.t(NAMES[rarity]);
	}

	public static int color(int rarity) {
		return COLORS[rarity];
	}

	/** o avaliador viu uma opção oculta e o grau ainda não foi revelado (falta o uso, o pergaminho ou a 2ª avaliação) */
	public static boolean hidden(Item item) {
		return item.hint == 1 && !item.gradeKnown;
	}

	/** o jogador já sabe o grau; é o que decide tudo o que a ficha, a Forja e a Bancada podem mostrar */
	public static boolean known(Item item) {
		return item.gradeKnown || item.isIdentified() && !hidden(item);
	}

	/** grau que o jogador pode ver */
	public static int shown(Item item) {
		return known(item) ? item.rarity : 0;
	}

	public static String title(Item item, String name) {
		int r = shown(item);
		if (r <= 0) return name;
		if (r >= MAX && !magic(item)) return legend(item) + " (" + name + ")";
		return name + " [" + Tr.t(NAMES[Math.min(MAX, r)]) + "]";
	}

	public static ItemSprite.Glowing glow(Item item) {
		int r = shown(item);
		return r == 0 ? null : new ItemSprite.Glowing(COLORS[Math.min(MAX, r)]);
	}

	/** o que o grau dá, em uma frase (ficha do item e Forja) */
	public static String perk(Item item, int rarity) {
		if (rarity <= 0) return Tr.t("no bonus");
		String text = "+" + Math.round((mult(item, rarity) - 1) * 100) + Tr.t("% ") + (item instanceof Armor ? Tr.t("defense") : Tr.t("damage##forja"));
		if (item instanceof Slingshot) {
			//o estilingue não tem carga: o grau só aumenta o dano da pedrinha
		} else if (magic(item)) {
			//só a varinha e o cajado têm carga: no arco, na besta e nos poderes o grau é só o dano
			if (item instanceof Fists || item instanceof SpiritBow) return text;
			text += ", " + rarity + (rarity == 1 ? Tr.t(" extra charge") : Tr.t(" extra charges"));
			if (rarity >= 2) text += Tr.t(" and ") + (rarity == 2 ? 15 : 30) + Tr.t("% chance not to spend a charge");
		} else if (rarity >= 2) {
			text += Tr.t(" and power: ") + powerText(item) + " (" + (rarity == 2 ? 25 : 50) + Tr.t("% chance)");
		}
		return text;
	}

	public static String info(Item item) {
		int r = shown(item);
		if (r <= 0 || !gradable(item)) return "";
		return Tr.t("\n\nGrade ") + Tr.t(NAMES[Math.min(MAX, r)]) + ": " + perk(item, r) + ".";
	}

	/** mágicas épicas e lendárias: às vezes não gastam carga */
	public static boolean proc(Item item) {
		return item.rarity >= 2 && Random.Int(100) < (item.rarity == 2 ? 15 : 30);
	}

	// ---------- poderes das armas e armaduras de grau Épico e Lendário

	private enum Family { SWORD, SPEAR, HEAVY, DAGGER, FIST, SCYTHE }

	private static Family family(Item w) {
		if (w instanceof Spear || w instanceof Glaive) return Family.SPEAR;
		if (w instanceof HandAxe || w instanceof BattleAxe || w instanceof Greataxe || w instanceof Mace
				|| w instanceof WarHammer || w instanceof Flail || w instanceof Weapons.SeismicHammer
				|| w instanceof Weapons.Cudgel) return Family.HEAVY;
		if (w instanceof Weapons.HunterDagger || w instanceof Dagger || w instanceof Dirk || w instanceof AssassinsBlade) return Family.DAGGER;
		if (w instanceof Gloves || w instanceof Sai || w instanceof Gauntlet || w instanceof Weapons.CombatGloves) return Family.FIST;
		if (w instanceof KindOfWeapon && DruidTalents.scythe((KindOfWeapon) w)) return Family.SCYTHE;
		return Family.SWORD;
	}

	static String powerText(Item item) {
		if (item instanceof Armor) return Tr.t("when hit, sometimes creates a shield");
		switch (family(item)) {
			case SPEAR:  return Tr.t("pierces and hits the enemy behind");
			case HEAVY:  return Tr.t("stuns those around the target");
			case DAGGER: return Tr.t("poisons");
			case FIST:   return Tr.t("lands a second hit");
			case SCYTHE: return item instanceof Weapons.VampireScythe ? Tr.t("steals life") : Tr.t("causes bleeding");
			default:     return Tr.t("also hits the other enemies next to you");
		}
	}

	private static String legend(Item item) {
		if (item instanceof Armor) return Tr.t("Eternal Aegis");
		switch (family(item)) {
			case SPEAR:  return Tr.t("Dragon Lance");
			case HEAVY:  return Tr.t("Worldbreaker");
			case DAGGER: return Tr.t("Night Fang");
			case FIST:   return Tr.t("Titan's Fists");
			case SCYTHE: return Tr.t("Soul Reaper");
			default:
				//o golpe em volta é de quem não tem família; o nome acompanha a arma
				if (item instanceof Whip) return Tr.t("Serpent's Tongue");
				if (item instanceof Quarterstaff) return Tr.t("Staff of the Ancients");
				if (item instanceof RoundShield || item instanceof Greatshield) return Tr.t("Unbreakable Wall");
				if (item instanceof Crossbow) return Tr.t("Thunder Crossbow");
				return Tr.t("Blade of Kings");
		}
	}

	private static boolean power(Item item) {
		return item != null && !magic(item) && item.rarity >= 2 && Random.Int(100) < (item.rarity == 2 ? 25 : 50);
	}

	/** poder das armas épicas e lendárias */
	public static void onHit(Hero hero, Char enemy, int damage) {
		Object weapon = hero.belongings.attackingWeapon();
		if (!(weapon instanceof MeleeWeapon)) return;
		MeleeWeapon w = (MeleeWeapon) weapon;
		if (!power(w)) return;
		int half = Math.max(1, damage / 2);
		switch (family(w)) {
			case SPEAR: {
				int behind = enemy.pos + (enemy.pos - hero.pos);
				if (Dungeon.level.adjacent(hero.pos, enemy.pos) && behind >= 0 && behind < Dungeon.level.length()) {
					Char ch = com.qsr.customspd.actors.Actor.findChar(behind);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY) { Fx.slash(behind, 0xFFFFFF); ch.damage(damage, w); }
				}
				break;
			}
			case HEAVY:
				Fx.ring(enemy.pos, 0xCC9955, 1.5f);
				for (Char ch : Hit.enemiesNear(enemy.pos, 1)) Buff.prolong(ch, Paralysis.class, 1f);
				break;
			case DAGGER:
				Buff.affect(enemy, Poison.class).set(3 + hero.lvl / 3);
				break;
			case FIST:
				Fx.burst(enemy.pos, 0xFFDD33, 10);
				enemy.damage(half, w);
				break;
			case SCYTHE: {
				//James 24/12: roubar vida é só da Foice Vampírica; as outras foices fazem sangrar
				if (!(w instanceof Weapons.VampireScythe)) {
					if (enemy.isAlive()) Buff.affect(enemy, Bleeding.class).set(Math.max(1, damage / 4));
					break;
				}
				int heal = Math.min(hero.HT - hero.HP, Math.max(1, damage / 4));
				if (heal > 0) { hero.HP += heal; hero.sprite.showStatusWithIcon(0x00FF00, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING); }
				break;
			}
			default:
				for (Char ch : Hit.enemiesNear(hero.pos, 1)) {
					if (ch == enemy) continue;
					Fx.slash(ch.pos, 0xFFFFAA);
					ch.damage(half, w);
				}
		}
	}

	/** poder da armadura épica e lendária */
	public static void onDefend(Hero hero) {
		if (power(hero.belongings.armor())) {
			Buff.affect(hero, Barrier.class).setShield(2 + hero.lvl / 2);
		}
	}
}
