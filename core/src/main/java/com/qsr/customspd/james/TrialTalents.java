package com.qsr.customspd.james;

import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Talentos da faixa 4 das fases próprias (james/Trials), no lugar dos da habilidade da coroa: 3 passivos
 * por personagem, 3 níveis cada. Publicados a pedido do James em 29/12; dano novo até +30% (regra de 28/12).
 */
public final class TrialTalents {

	private TrialTalents() {}

	/** os da faixa 4 deste personagem (nenhum para quem ainda não tem fase) */
	public static Talent[] of(HeroClass cls) {
		switch (cls) {
			case WARRIOR:  return new Talent[]{Talent.TR_GLADIATOR_BLOOD, Talent.TR_CHEER, Talent.TR_STAND_FAST};
			case ARCHER:   return new Talent[]{Talent.TR_PIERCING_BOLT, Talent.TR_IRON_GATE, Talent.TR_SIEGE_AIM};
			case SPECTRAL: return new Talent[]{Talent.TR_COLD_BLOOD, Talent.TR_SNOW_FADE, Talent.TR_HEADSMAN_SOUL};
			default:       return new Talent[0];
		}
	}

	/** golpes dados desde o último reforçado (Torcida) */
	public static class Cheer extends Buff {
		{ revivePersists = true; }
		int hits = 0;

		@Override public boolean act() { spend(TICK * 10); return true; }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("hits", hits);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			hits = b.getInt("hits");
		}
	}

	public static class GateCooldown extends FlavourBuff {}

	/** em que andar Sumir na Neve já foi usado */
	public static class Faded extends Buff {
		{ revivePersists = true; }
		String floor;

		@Override public boolean act() { spend(TICK * 10); return true; }

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			if (floor != null) b.put("floor", floor);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			floor = b.contains("floor") ? b.getString("floor") : null;
		}
	}

	/** golpe ou tiro que acertou (Hero.attackProc) */
	public static int onHit(Hero hero, Char enemy, int damage) {
		int cheer = hero.pointsInTalent(Talent.TR_CHEER);
		if (cheer > 0) {
			Cheer c = Buff.affect(hero, Cheer.class);
			if (c.hits >= 5) {
				c.hits = 0;
				damage = Math.round(damage * (1f + 0.1f * cheer));
				if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, Tr.t("Cheer!"));
			} else {
				c.hits++;
			}
		}
		int aim = hero.pointsInTalent(Talent.TR_SIEGE_AIM);
		if (aim > 0 && enemy.properties().contains(Char.Property.BOSS)) {
			damage = Math.round(damage * (1f + 0.08f * aim));
		}
		int cold = hero.pointsInTalent(Talent.TR_COLD_BLOOD);
		if (cold > 0 && enemy.isAlive() && Random.Int(10) < cold) Buff.affect(enemy, Frost.class, 2f);
		return damage;
	}

	/** Virote Atravessador: o tiro segue e acerta quem está atrás (SpiritBow.proc) */
	public static void pierce(Hero hero, Char target, int damage) {
		int p = hero.pointsInTalent(Talent.TR_PIERCING_BOLT);
		if (p == 0 || target == null || Random.Int(100) >= 15 * p) return;
		Char next = behind(hero.pos, target);
		if (next == null) return;
		Fx.burst(next.pos, 0xC08A3C, 8);
		next.damage(Math.max(1, damage), hero);
	}

	/** o primeiro inimigo depois do alvo, na mesma linha */
	public static Char behind(int from, Char target) {
		Ballistica line = new Ballistica(from, target.pos, Ballistica.STOP_SOLID);
		boolean past = false;
		for (int cell : line.path) {
			if (cell == target.pos) { past = true; continue; }
			if (!past) continue;
			Char ch = com.qsr.customspd.actors.Actor.findChar(cell);
			if (ch != null) return ch.alignment == Char.Alignment.ENEMY ? ch : null;
			if (Dungeon.level.solid[cell]) return null;
		}
		return null;
	}

	/** dano que o herói vai levar (Hero.damage): Sem Recuar */
	public static int taken(Hero hero, int dmg) {
		int p = hero.pointsInTalent(Talent.TR_STAND_FAST);
		if (p == 0 || dmg <= 0 || adjacentEnemies(hero) < 2) return dmg;
		return Math.max(1, Math.round(dmg * (1f - 0.1f * p)));
	}

	private static int adjacentEnemies(Hero hero) {
		int n = 0;
		for (int off : PathFinder.NEIGHBOURS8) {
			Char ch = com.qsr.customspd.actors.Actor.findChar(hero.pos + off);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) n++;
		}
		return n;
	}

	/** começo do turno do herói: Portão de Ferro e Sumir na Neve */
	public static void onTurn(Hero hero) {
		int gate = hero.pointsInTalent(Talent.TR_IRON_GATE);
		if (gate > 0 && hero.buff(GateCooldown.class) == null && adjacentEnemies(hero) > 0) {
			Buff.affect(hero, Barrier.class).setShield(Math.round(hero.HT * 0.05f * gate));
			Buff.affect(hero, GateCooldown.class, 20f);
		}
		int fade = hero.pointsInTalent(Talent.TR_SNOW_FADE);
		if (fade > 0 && hero.HP > 0 && hero.HP * 10 < hero.HT * 3) {
			Faded f = Buff.affect(hero, Faded.class);
			if (!Dungeon.levelName.equals(f.floor)) {
				f.floor = Dungeon.levelName;
				Buff.prolong(hero, Invisibility.class, 1 + 2 * fade);
			}
		}
	}

	/** inimigo derrotado pelo herói (Mob.die): Sangue de Gladiador e Alma do Carrasco */
	public static void onKill(Mob mob, Object cause) {
		Hero hero = Dungeon.hero;
		if (hero == null || mob.alignment != Char.Alignment.ENEMY) return;
		if (cause != hero && !(cause instanceof Weapon) && !(cause instanceof Weapon.Enchantment) && !(cause instanceof Fists)) return;
		int blood = hero.pointsInTalent(Talent.TR_GLADIATOR_BLOOD);
		int heal = Math.min(hero.HT - hero.HP, Math.round(hero.HT * 0.03f * blood));
		if (heal > 0 && hero.isAlive()) {
			hero.HP += heal;
			if (hero.sprite != null) hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
		}
		int soul = hero.pointsInTalent(Talent.TR_HEADSMAN_SOUL);
		Fists energy = Fists.of(hero);
		if (soul > 0 && energy != null) energy.gain(5 * soul);
	}
}
