package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Blindness;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.effects.Beam;
import com.qsr.customspd.effects.Lightning;
import com.qsr.customspd.effects.MagicMissile;
import com.qsr.customspd.items.wands.DamageWand;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.items.wands.WandOfDisintegration;
import com.qsr.customspd.items.wands.WandOfFireblast;
import com.qsr.customspd.items.wands.WandOfFrost;
import com.qsr.customspd.items.wands.WandOfLightning;
import com.qsr.customspd.items.wands.WandOfLivingEarth;
import com.qsr.customspd.items.wands.WandOfPrismaticLight;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * O tiro de varinha da Cópia do Pacto. As varinhas do jogo supõem que quem atira é o herói (turno, talentos, talismãs),
 * então a cópia tem o tiro dela: lê o tipo e o nível da varinha e causa 80% do dano que ela causaria, com uma versão
 * simples do efeito. Nunca acerta o herói nem os aliados.
 */
final class PactWand {

	static final int RANGE = 6;

	private PactWand() {}

	/** o inimigo está perto e nada fica no caminho? */
	static boolean reaches(Char from, Char target) {
		return Dungeon.level.distance(from.pos, target.pos) <= RANGE
				&& new Ballistica(from.pos, target.pos, Ballistica.MAGIC_BOLT).collisionPos == target.pos;
	}

	/** desenho do tiro saindo da cópia; done roda quando ele chega no alvo */
	static void show(Char from, DamageWand wand, Char target, Callback done) {
		Group stage = from.sprite.parent;
		PointF a = from.sprite.center();
		PointF b = DungeonTilemap.raisedTileCenterToWorld(target.pos);
		if (wand instanceof WandOfLightning || wand instanceof Staves.Storm) {
			ArrayList<Lightning.Arc> arcs = new ArrayList<>();
			arcs.add(new Lightning.Arc(a, target.sprite.center()));
			for (Char ch : around(wand, target)) arcs.add(new Lightning.Arc(target.sprite.center(), ch.sprite.center()));
			stage.addToFront(new Lightning(arcs, null));
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			done.call();
		} else if (wand instanceof WandOfDisintegration) {
			stage.add(new Beam.DeathRay(a, b));
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			done.call();
		} else if (wand instanceof WandOfPrismaticLight) {
			stage.add(new Beam.LightRay(a, b));
			Sample.INSTANCE.play(Assets.Sounds.RAY);
			done.call();
		} else if (wand instanceof WandOfLivingEarth) {
			RockShot.volley(stage, a, RockShot.target(target.pos), RockShot.power(wand.buffedLvl()), done);
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		} else {
			MagicMissile.boltFromChar(stage, missile(wand), from.sprite, target.pos, done);
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}
	}

	private static int missile(DamageWand wand) {
		if (wand instanceof WandOfFireblast || wand instanceof Staves.Meteor) return MagicMissile.FIREBALL;
		if (wand instanceof WandOfFrost) return MagicMissile.ICE_SHARD;
		if (wand instanceof WandOfBlastWave) return MagicMissile.FORCE;
		if (wand instanceof Staves.Void || wand instanceof Staves.Vampire) return MagicMissile.SHADOW;
		return MagicMissile.MAGIC_MISSILE;
	}

	/** os outros inimigos que o mesmo tiro atinge */
	private static ArrayList<Char> around(DamageWand wand, Char target) {
		int radius = wand instanceof Staves.Storm || wand instanceof Staves.Void ? 2
				: wand instanceof WandOfLightning || wand instanceof Staves.Meteor ? 1 : 0;
		ArrayList<Char> others = radius == 0 ? new ArrayList<Char>() : Hit.enemiesNear(target.pos, radius);
		others.remove(target);
		return others;
	}

	private static int roll(DamageWand wand) {
		int lvl = wand.buffedLvl();
		//a de fogo soma dano pelas cargas que gasta de uma vez; a cópia gasta sempre uma
		int dmg = wand instanceof WandOfFireblast ? Random.NormalIntRange(1 + lvl, 2 + 2 * lvl)
				: Random.NormalIntRange(wand.min(lvl), wand.max(lvl));
		return Math.max(1, ClassTalents.allyDamage(Math.round(ClassEdge.wand(Dungeon.hero, dmg) * ClassEdge.COPY)));
	}

	/** dano e efeito do tiro */
	static void hit(Char from, DamageWand wand, Char target) {
		int lvl = wand.buffedLvl();
		ArrayList<Char> others = around(wand, target);
		int cell = target.pos;
		if (wand instanceof WandOfDisintegration) {
			//atravessa: pega quem está atrás do alvo na mesma linha
			for (int c : new Ballistica(from.pos, cell, Ballistica.WONT_STOP).subPath(1, RANGE)) {
				if (Dungeon.level.solid[c]) break;
				Char ch = Actor.findChar(c);
				if (ch != null && ch != target && ch.alignment == Char.Alignment.ENEMY) others.add(ch);
			}
		}

		int dmg = roll(wand);
		if (wand instanceof WandOfPrismaticLight && (Char.hasProp(target, Char.Property.UNDEAD) || Char.hasProp(target, Char.Property.DEMONIC))) {
			dmg = Math.round(dmg * 1.333f);
		}
		target.damage(dmg, wand);
		ClassSpecial.onAlly(from, target);
		float share = wand instanceof WandOfLightning ? 0.5f : 1f;
		for (Char ch : others) ch.damage(Math.max(1, Math.round(roll(wand) * share)), wand);

		if (wand instanceof Staves.Meteor) {
			Fx.burst(cell, 0xFF6622, 30);
			Fx.ring(cell, 0xFFAA33, 1.5f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		} else if (wand instanceof Staves.Storm) {
			others.add(target);
			for (Char ch : others) if (ch.isAlive() && Random.Int(4) == 0) Buff.prolong(ch, Paralysis.class, 1f);
		} else if (wand instanceof Staves.Vampire) {
			int heal = Math.min(from.HT - from.HP, Math.max(1, dmg / 3));
			if (heal > 0) {
				from.HP += heal;
				if (from.sprite != null) from.sprite.showStatusWithIcon(0x00FF00, Integer.toString(heal), com.qsr.customspd.effects.FloatingText.HEALING);
			}
		} else if (wand instanceof WandOfLivingEarth) {
			//no herói ela junta pedras para um guardião; na cópia, as pedras viram escudo dela
			Barrier shield = Buff.affect(from, Barrier.class);
			shield.setShield(Math.min(from.HT / 2, shield.shielding() + Math.max(1, dmg / 2)));
		}

		if (!target.isAlive()) return;
		if (wand instanceof WandOfFrost) {
			Buff.prolong(target, Chill.class, 2 + lvl);
		} else if (wand instanceof WandOfFireblast) {
			Buff.affect(target, Burning.class).reignite(target);
		} else if (wand instanceof WandOfPrismaticLight) {
			if (Random.Int(5 + lvl) >= 3) Buff.prolong(target, Blindness.class, 2f + lvl * 0.333f);
		} else if (wand instanceof WandOfBlastWave) {
			Ballistica line = new Ballistica(from.pos, cell, Ballistica.MAGIC_BOLT);
			if (line.path.size() > line.dist + 1) {
				Ballistica push = new Ballistica(cell, line.path.get(line.dist + 1), Ballistica.MAGIC_BOLT);
				WandOfBlastWave.throwChar(target, push, 1 + lvl / 3, false, true, wand);
			}
		}
	}
}
