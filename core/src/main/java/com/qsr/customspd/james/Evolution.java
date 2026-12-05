package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.armor.Armor;
import com.qsr.customspd.items.wands.Wand;
import com.qsr.customspd.items.weapon.melee.*;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.windows.WndBag;
import com.qsr.customspd.windows.WndMessage;
import com.qsr.customspd.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/**
 * Evolução: juntar duas peças iguais na bancada. Estágios: 1 +I (+15%), 2 +II (+30% e um poder),
 * 3 +III (+50%, poder mais forte e nome novo). Cada estágio também soma um nível.
 */
public class Evolution {

	public static final int MAX = 3;
	private static final float[] BONUS = {0f, 0.15f, 0.30f, 0.50f};
	private static final int[] FRAGMENTS = {0, 0, 10, 20};
	private static final String[] STAGES = {"", "+I", "+II", "+III"};

	private enum Family { SWORD, SPEAR, HEAVY, DAGGER, FIST, SCYTHE }

	public static float factor(Item item) {
		return item == null ? 1f : 1f + BONUS[Math.min(MAX, item.evolution)];
	}

	public static int apply(Item item, int value) {
		return Math.round(value * factor(item));
	}

	public static boolean evolvable(Item item) {
		return (item instanceof MeleeWeapon || item instanceof Armor || item instanceof Wand) && !item.unique;
	}

	private static Family family(Item w) {
		if (w instanceof Spear || w instanceof Glaive) return Family.SPEAR;
		if (w instanceof HandAxe || w instanceof BattleAxe || w instanceof Greataxe || w instanceof Mace
				|| w instanceof WarHammer || w instanceof Flail || w instanceof Weapons.SeismicHammer
				|| w instanceof Weapons.Cudgel) return Family.HEAVY;
		if (w instanceof Weapons.HunterDagger || w instanceof Dagger || w instanceof Dirk || w instanceof AssassinsBlade) return Family.DAGGER;
		if (w instanceof Gloves || w instanceof Sai || w instanceof Gauntlet || w instanceof Weapons.CombatGloves) return Family.FIST;
		if (w instanceof Sickle || w instanceof WarScythe || w instanceof Weapons.SoulScythe
				|| w instanceof Weapons.VampireScythe) return Family.SCYTHE;
		return Family.SWORD;
	}

	private static String powerText(Item item) {
		if (item instanceof Armor) return "ao ser atingido, às vezes cria um escudo";
		if (item instanceof Wand) return "às vezes não gasta carga";
		switch (family(item)) {
			case SPEAR:  return "atravessa e acerta o inimigo de trás";
			case HEAVY:  return "atordoa quem está em volta do alvo";
			case DAGGER: return "envenena";
			case FIST:   return "acerta um segundo golpe";
			case SCYTHE: return "rouba vida";
			default:     return "corta em arco os inimigos ao seu lado";
		}
	}

	public static String title(Item item, String name) {
		if (item.evolution <= 0) return name;
		if (item.evolution < MAX) return name + " (" + STAGES[item.evolution] + ")";
		String legend;
		if (item instanceof Armor) legend = "Égide Eterna";
		else if (item instanceof Wand) legend = "Cetro do Arquimago";
		else switch (family(item)) {
			case SPEAR:  legend = "Lança do Dragão"; break;
			case HEAVY:  legend = "Quebra-Mundos"; break;
			case DAGGER: legend = "Presa da Noite"; break;
			case FIST:   legend = "Punhos do Titã"; break;
			case SCYTHE: legend = "Colhedora de Almas"; break;
			default:     legend = "Lâmina dos Reis";
		}
		return legend + " (" + name + ")";
	}

	/** texto extra na janela do item */
	public static String info(Item item) {
		if (item.evolution <= 0) return "";
		String text = "\n\nEvolução " + STAGES[item.evolution] + ": +" + Math.round(BONUS[item.evolution] * 100) + "% de ";
		text += item instanceof Armor ? "defesa" : item instanceof Wand ? "dano e " + item.evolution + " carga(s) a mais" : "dano";
		if (item.evolution >= 2) text += ". Poder: " + powerText(item) + " (" + (item.evolution == 2 ? 25 : 50) + "% de chance)";
		return text + ".";
	}

	private static boolean proc(Item item) {
		return item != null && item.evolution >= 2 && Random.Int(100) < (item.evolution == 2 ? 25 : 50);
	}

	/** poder das armas evoluídas */
	public static void onHit(Hero hero, Char enemy, int damage) {
		Object weapon = hero.belongings.attackingWeapon();
		if (!(weapon instanceof MeleeWeapon)) return;
		MeleeWeapon w = (MeleeWeapon) weapon;
		if (!proc(w)) return;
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
				int heal = Math.min(hero.HT - hero.HP, Math.max(1, damage / 4));
				if (heal > 0) { hero.HP += heal; hero.sprite.showStatus(0x00FF00, "+" + heal); }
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

	/** poder da armadura evoluída */
	public static void onDefend(Hero hero) {
		if (proc(hero.belongings.armor())) {
			Buff.affect(hero, Barrier.class).setShield(2 + hero.lvl / 2);
		}
	}

	/** poder da varinha evoluída: devolve a carga */
	public static boolean refund(Wand wand) {
		return proc(wand);
	}

	// ---------- bancada

	/** peça comum que também serve de cópia para as armas exclusivas, que não caem no jogo */
	private static Class<?> twin(Item item) {
		if (item instanceof Weapons.HunterDagger) return Dagger.class;
		if (item instanceof Weapons.CombatGloves) return Gloves.class;
		if (item instanceof Weapons.SoulScythe || item instanceof Weapons.VampireScythe) return Sickle.class;
		if (item instanceof Weapons.Cudgel) return Mace.class;
		if (item instanceof Weapons.IceKatana) return Katana.class;
		if (item instanceof Weapons.ThunderBlade) return Longsword.class;
		if (item instanceof Weapons.SeismicHammer) return WarHammer.class;
		return item.getClass();
	}

	/** a cópia a ser consumida: a menos evoluída e de menor nível */
	private static Item copyOf(Hero hero, Item base) {
		Item best = null;
		for (Item item : hero.belongings.getAllItems(Item.class)) {
			if (item == base || item.unique || item.isEquipped(hero)) continue;
			if (item.getClass() != base.getClass() && item.getClass() != twin(base)) continue;
			if (best == null || item.evolution < best.evolution
					|| (item.evolution == best.evolution && item.trueLevel() < best.trueLevel())) best = item;
		}
		return best;
	}

	private static int fragments(Hero hero) {
		Fragments held = hero.belongings.getItem(Fragments.class);
		return held == null ? 0 : held.quantity();
	}

	public static void open(final Hero hero) {
		GameScene.selectItem(new WndBag.ItemSelector() {
			@Override public String textPrompt() { return "Evoluir o quê?"; }
			@Override public boolean itemSelectable(Item item) { return evolvable(item) && item.evolution < MAX; }
			@Override public void onSelect(Item item) {
				if (item != null) confirm(hero, item);
			}
		});
	}

	private static void confirm(final Hero hero, final Item base) {
		final int stage = base.evolution + 1;
		final Item copy = copyOf(hero, base);
		final int cost = FRAGMENTS[stage];
		String need = "outra peça igual (sem estar equipada)";
		if (twin(base) != base.getClass()) {
			need += " ou " + ((Item) com.watabou.utils.Reflection.newInstance(twin(base))).name();
		}
		if (cost > 0) need += " e " + cost + " fragmentos";
		if (copy == null || fragments(hero) < cost) {
			GameScene.show(new WndMessage("Para a evolução " + STAGES[stage] + " você precisa de " + need + ".") {
				@Override
				public void onBackPressed() {
					super.onBackPressed();
					open(hero);
				}
			});
			return;
		}
		GameScene.show(new WndOptions("Evoluir para " + STAGES[stage] + "?",
				"Consome: " + copy.title() + (cost > 0 ? " e " + cost + " fragmentos." : "."),
				"Evoluir", "Cancelar") {
			@Override
			protected void onSelect(int index) {
				if (index == 0) evolve(hero, base, copy, cost);
				open(hero);
			}
		});
	}

	private static void evolve(Hero hero, Item base, Item copy, int cost) {
		int level = Math.max(base.trueLevel(), copy.trueLevel()) + 1;
		copy.detachAll(hero.belongings.backpack);
		if (cost > 0) {
			Fragments held = hero.belongings.getItem(Fragments.class);
			int rest = held.quantity() - cost;
			held.detachAll(hero.belongings.backpack);
			if (rest > 0) new Fragments().quantity(rest).collect();
		}
		base.evolution++;
		//mantém o encantamento ou glifo ao subir de nível, sem sortear um novo:
		//upgrade(true) só preserva quando já existe um; se não existe, ele sorteia um de graça
		while (base.trueLevel() < level) {
			if (base instanceof com.qsr.customspd.items.weapon.Weapon) {
				com.qsr.customspd.items.weapon.Weapon w = (com.qsr.customspd.items.weapon.Weapon) base;
				w.upgrade(w.enchantment != null);
			} else if (base instanceof Armor) {
				((Armor) base).upgrade(((Armor) base).glyph != null);
			} else base.upgrade();
		}
		if (base instanceof Wand) ((Wand) base).updateLevel();
		base.identify();
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		hero.sprite.operate(hero.pos);
		Item.updateQuickslot();
		GLog.p("Evoluiu: " + base.title() + "!");
		hero.spendAndNext(1f);
	}
}
