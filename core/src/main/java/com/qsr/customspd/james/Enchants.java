package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Bleeding;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Terror;
import com.qsr.customspd.items.wands.CursedWand;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.levels.traps.GeyserTrap;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.sprites.ItemSprite;
import com.watabou.utils.Random;

/**
 * Encantamentos e maldições do Shattered 4.0, adaptados (código próprio, mesma ideia).
 * Os números seguem o 4.0: os efeitos crescem com o nível da arma.
 */
public class Enchants {

	public static abstract class Base extends Weapon.Enchantment {
		abstract String label();
		abstract String text();
		abstract int color();
		/** chance base de ativar, dado o nível da arma */
		abstract float chance(int level);
		abstract int apply(int level, Char attacker, Char defender, int damage);

		@Override public String name(String weaponName) { return weaponName + " " + label(); }
		@Override public String name() { return name(Tr.t("weapon")); }
		@Override public String desc() { return text(); }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(color()); }

		/** usado por poderes que forçam o encantamento; strength faz o papel do nível */
		@Override
		public int proc(float probability, int strength, Char attacker, Char defender, int damage) {
			return Random.Float() < probability ? apply(Math.max(0, strength), attacker, defender, damage) : damage;
		}

		@Override
		public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
			int level = Math.max(0, weapon.buffedLvl());
			return proc(chance(level) * procChanceMultiplier(attacker), level, attacker, defender, damage);
		}
	}

	/** 25% de chance; o veneno dura 3 + metade do nível e se acumula. */
	public static class Venomous extends Base {
		String label() { return Tr.t("venomous"); }
		String text()  { return Tr.t("Can poison the target. The poison stacks and gets stronger with the weapon's upgrades."); }
		int color()    { return 0x66AA22; }
		float chance(int level) { return 0.25f; }
		int apply(int level, Char a, Char d, int damage) {
			Poison poison = d.buff(Poison.class);
			if (poison == null) poison = Buff.affect(d, Poison.class);
			poison.extend(3f + level / 2f);
			Fx.burst(d.pos, 0x77CC33, 10);
			return damage;
		}
	}

	/** 25% de chance; o sangramento acompanha o dano do golpe. */
	public static class Vorpal extends Base {
		String label() { return Tr.t("lacerating"); }
		String text()  { return Tr.t("Can make the target bleed, according to the damage of the hit."); }
		int color()    { return 0xAA1111; }
		float chance(int level) { return 0.25f; }
		int apply(int level, Char a, Char d, int damage) {
			if (d.isImmune(Bleeding.class)) return damage;
			Buff.affect(d, Bleeding.class).set(2f + damage / 2f);
			Fx.burst(d.pos, 0xCC0000, 14);
			return damage;
		}
	}

	/** chance (nível+1)/(nível+4): 25%, 40%, 50%...; assusta os outros inimigos por perto. */
	public static class Eldritch extends Base {
		String label() { return Tr.t("sinister"); }
		String text()  { return Tr.t("Can frighten the enemies around, except the target. The chance grows with upgrades."); }
		int color()    { return 0x7722AA; }
		float chance(int level) { return (level + 1f) / (level + 4f); }
		int apply(int level, Char a, Char d, int damage) {
			for (Char ch : Hit.enemiesNear(a.pos, 3)){
				if (ch != d) Buff.affect(ch, Terror.class, 5f).object = a.id();
			}
			Fx.ring(a.pos, 0x9933CC, 3f);
			return damage;
		}
	}

	/**
	 * Antes: +50% de dano em todo golpe (muito acima dos outros raros).
	 * Agora: 1 em 3 golpes acerta em cheio e causa dano dobrado (~+33% na média).
	 */
	public static class Crystal extends Base {
		String label() { return Tr.t("crystal"); }
		String text()  { return Tr.t("One in three hits, on average, lands perfectly and deals double damage."); }
		int color()    { return 0xEEFFFF; }
		float chance(int level) { return 1f / 3f; }
		int apply(int level, Char a, Char d, int damage) {
			Fx.burst(d.pos, 0xDDFFFF, 10);
			return damage * 2;
		}
	}

	// ---------- maldições do 4.0

	public static abstract class Curse extends Base {
		@Override public boolean curse() { return true; }
		int color() { return 0x000000; }
		float chance(int level) { return 1f / 8f; }
	}

	/** 1 em 8 golpes solta um gêiser de água no alvo, que empurra quem estiver perto (inclusive você). */
	public static class Pressurized extends Curse {
		String label() { return Tr.t("pressurized"); }
		String text()  { return Tr.t("Curse: sometimes releases a geyser on the target, pushing everyone around, including you."); }
		int apply(int level, Char a, Char d, int damage) {
			GeyserTrap geyser = new GeyserTrap();
			geyser.pos = d.pos;
			//golpe corpo a corpo: empurra o alvo para longe de quem bateu
			if (com.qsr.customspd.Dungeon.level.adjacent(a.pos, d.pos)) {
				Ballistica aim = new Ballistica(a.pos, d.pos, Ballistica.STOP_TARGET);
				if (aim.path.size() > aim.dist + 1) {
					geyser.centerKnockBackDirection = aim.path.get(aim.dist + 1);
				}
			}
			geyser.source = this;
			geyser.activate();
			return damage;
		}
	}

	/** 1 em 8 golpes dispara um efeito aleatório de varinha amaldiçoada. */
	public static class Wondrous extends Curse {
		String label() { return Tr.t("prodigious"); }
		String text()  { return Tr.t("Curse: sometimes triggers a random cursed wand effect, good or bad."); }
		int apply(int level, Char a, Char d, int damage) {
			Fx.burst(d.pos, 0xFF66FF, 20);
			//origin null: pula a transmutação, que trocaria a arma equipada por um item grátis
			CursedWand.cursedEffect(null, a, d);
			return damage;
		}
	}
}
