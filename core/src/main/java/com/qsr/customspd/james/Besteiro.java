package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.mobs.Mob;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.sprites.MissileSprite;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Subclasses do Besteiro: Sentinela (MARKSMAN, longe e parado) e Artífice (HUNTER, engenhocas).
 * Os nomes internos ficaram os antigos para não mexer na árvore de talentos.
 */
public final class Besteiro {

	/** poder próprio de cada subclasse (índice do Fists) */
	public static final int VIGILIA = 47, TORRE = 48;

	private Besteiro() {}

	public static boolean sentinela(Hero hero) {
		return hero != null && hero.heroClass == HeroClass.ARCHER && hero.subClass == HeroSubClass.MARKSMAN;
	}

	public static boolean artifice(Hero hero) {
		return hero != null && hero.heroClass == HeroClass.ARCHER && hero.subClass == HeroSubClass.HUNTER;
	}

	/** o poder da subclasse, ou -1 */
	public static int subPower(Hero hero) {
		if (sentinela(hero)) return VIGILIA;
		if (artifice(hero)) return TORRE;
		return -1;
	}

	/** ao escolher a subclasse */
	public static void onChoose(Hero hero) {
		if (sentinela(hero)) Buff.affect(hero, Watch.class);
		if (subPower(hero) >= 0) GLog.p(Tr.t("New crossbow power: ##besteiro") + Fists.title(subPower(hero)) + ".");
	}

	static Watch watch(Hero hero) {
		if (!sentinela(hero)) return null;
		Watch w = hero.buff(Watch.class);
		return w != null ? w : Buff.affect(hero, Watch.class);
	}

	/** turnos seguidos sem se mexer (até 3) */
	static int still(Hero hero) {
		Watch w = hero.buff(Watch.class);
		return w == null ? 0 : w.still;
	}

	// ---------- visão ----------

	/** casas a mais de visão */
	public static int visionBonus(Hero hero) {
		if (!sentinela(hero)) return 0;
		int bonus = 4;
		if (!hero.justMoved) bonus += 2 * hero.pointsInTalent(Talent.SC_MARKSMAN_1);
		if (hero.buff(Vigil.class) != null) bonus += 4;
		return bonus;
	}

	/** a Sentinela vê inimigos por perto mesmo no escuro ou atrás de paredes; parada (Posto de Vigia) vê mais longe */
	public static int senseRange(Hero hero) {
		if (!sentinela(hero)) return 0;
		int range = 6;
		if (!hero.justMoved) range += 2 * hero.pointsInTalent(Talent.SC_MARKSMAN_1);
		if (hero.buff(Vigil.class) != null) range += 4;
		return range;
	}

	// ---------- tiro comum ----------

	/** dano do tiro comum da besta com os bônus das subclasses */
	public static int shot(Hero hero, Char target, int dmg) {
		if (!sentinela(hero) || target == null) return dmg;
		float f = 1f;
		if (Dungeon.level.distance(hero.pos, target.pos) >= 4) f += 0.2f;
		Watch w = watch(hero);
		int patient = hero.pointsInTalent(Talent.SC_MARKSMAN_2);
		if (w != null && patient > 0 && w.still > 0) {
			f += 0.1f * patient * w.still;
		}
		if (w != null) w.still = 0;
		int falcon = hero.pointsInTalent(Talent.SC_MARKSMAN_3);
		if (falcon > 0 && target instanceof Mob && ((Mob) target).surprisedBy(hero, false)) {
			f += falcon == 3 ? 1f : 0.3f * falcon;
			if (target.sprite != null) target.sprite.showStatus(0xFFDD44, Tr.t("Critical!"));
		}
		if (hero.buff(Vigil.class) != null) f *= 2f;
		return Math.round(dmg * f);
	}

	/** Mecanismo de Repetição: às vezes sai um segundo virote */
	public static void repeat(Hero hero, Char target, int damage) {
		int pts = artifice(hero) ? hero.pointsInTalent(Talent.SC_HUNTER_2) : 0;
		if (pts == 0 || target == null || !target.isAlive() || Random.Int(10) >= pts) return;
		Fx.burst(target.pos, 0xC08A3C, 10);
		if (target.sprite != null) target.sprite.showStatus(0xC08A3C, Tr.t("Repeat!"));
		target.damage(Math.max(1, damage), hero);
	}

	// ---------- poderes ----------

	/** Artífice: poderes 20% mais baratos */
	public static int cost(Hero hero, int cost) {
		return artifice(hero) ? Math.round(cost * 0.8f) : cost;
	}

	/** Virotes Reaproveitados: o virote do poder às vezes volta */
	public static void afterPower(Hero hero) {
		int pts = artifice(hero) ? hero.pointsInTalent(Talent.SC_HUNTER_1) : 0;
		if (pts > 0 && Random.Int(100) < 15 * pts) {
			Arrows.give(hero, 1);
			if (hero.sprite != null) hero.sprite.showStatus(0xC08A3C, Tr.t("Bolt recovered"));
		}
	}

	/** Placas de Bronze: menos dano de quem ataca de longe */
	public static int armor(Hero hero, Object src, int dmg) {
		int pts = artifice(hero) ? hero.pointsInTalent(Talent.SC_HUNTER_3) : 0;
		if (pts == 0 || !(src instanceof Char) || src == hero) return dmg;
		if (Dungeon.level.adjacent(hero.pos, ((Char) src).pos)) return dmg;
		return Math.round(dmg * (1f - 0.1f * pts));
	}

	/** Vigília: vale até o herói se mexer */
	static void vigil(Fists core, Hero hero) {
		Buff.affect(hero, Vigil.class);
		hero.sprite.operate(hero.pos);
		Fx.ring(hero.pos, 0x66EE88, 2f);
		hero.sprite.showStatus(0x66EE88, Tr.t("Vigil"));
		Sample.INSTANCE.play(Assets.Sounds.READ);
		GLog.p(Tr.t("Vigil: as long as you don't move, every regular shot deals double damage."));
		core.finish(hero, VIGILIA, 1f);
		Dungeon.observe();
		GameScene.updateFog();
	}

	/** Torre de Besta: monta a besta numa casa livre que você vê */
	static void tower(Fists core, Hero hero, int cell) {
		if (!Dungeon.level.passable[cell] || Dungeon.level.pit[cell] || Actor.findChar(cell) != null
				|| Dungeon.level.distance(hero.pos, cell) > 3) {
			GLog.w(Tr.t("Choose a free tile up to 3 tiles away from you."));
			return;
		}
		Turret old = hero.buff(Turret.class);
		if (old != null) old.detach();
		Turret t = Buff.affect(hero, Turret.class);
		t.cell = cell;
		t.floor = Dungeon.levelName;
		t.left = 10;
		t.fx(true);
		hero.sprite.operate(cell);
		Fx.burst(cell, 0xC08A3C, 16);
		Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
		core.finish(hero, TORRE, 1f);
	}

	// ---------- buffs ----------

	/** conta os turnos parados da Sentinela (Tiro Paciente) */
	public static class Watch extends Buff {
		int still;

		{
			revivePersists = true;
		}

		@Override
		public boolean act() {
			if (target instanceof Hero && ((Hero) target).justMoved) still = 0;
			else still = Math.min(3, still + 1);
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("still", still);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			still = bundle.getInt("still");
		}
	}

	/** Vigília da Sentinela */
	public static class Vigil extends Buff {
		{
			type = buffType.POSITIVE;
		}

		@Override
		public boolean act() {
			if (target instanceof Hero && ((Hero) target).justMoved) {
				detach();
				Dungeon.observe();
				GameScene.updateFog();
				return true;
			}
			spend(TICK);
			return true;
		}

		@Override
		public kotlin.Pair<Asset, Asset> icon() {
			return BuffIndicator.FORESIGHT;
		}

		@Override
		public String name() {
			return Tr.t("Vigil");
		}

		@Override
		public String desc() {
			return Tr.t("While standing still, you see 4 tiles farther, spot enemies in the dark even farther away, and every regular shot deals double damage. Ends when you move.");
		}
	}

	/** Torre de Besta do Artífice: atira sozinha no inimigo mais perto */
	public static class Turret extends Buff implements SceneFx.Drawn {
		int cell = -1, left;
		/** nome do andar: o número se repete (24a, 24b...) */
		String floor = "";
		private ItemSprite image;

		{
			type = buffType.POSITIVE;
		}

		@Override
		public boolean act() {
			if (left <= 0 || !floor.equals(Dungeon.levelName) || !(target instanceof Hero)) {
				detach();
				return true;
			}
			left--;
			Hero hero = (Hero) target;
			Char aim = null;
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob.alignment != Char.Alignment.ENEMY || !mob.isAlive() || mob.invisible > 0) continue;
				if (Dungeon.level.distance(cell, mob.pos) > 6) continue;
				if (new Ballistica(cell, mob.pos, Ballistica.PROJECTILE).collisionPos != mob.pos) continue;
				if (aim == null || Dungeon.level.trueDistance(cell, mob.pos) < Dungeon.level.trueDistance(cell, aim.pos)) aim = mob;
			}
			if (aim != null) shoot(hero, aim);
			spend(TICK);
			return true;
		}

		private void shoot(Hero hero, Char aim) {
			int dmg = Math.max(1, Fists.bowDamage(hero, aim) / 2);
			Fists core = Fists.of(hero);
			com.qsr.customspd.items.weapon.SpiritBow bow = hero.belongings.getItem(com.qsr.customspd.items.weapon.SpiritBow.class);
			if (bow != null && hero.sprite != null && hero.sprite.parent != null && Dungeon.level.heroFOV[cell]) {
				MissileSprite ms = (MissileSprite) hero.sprite.parent.recycle(MissileSprite.class);
				ms.reset(cell, aim.pos, bow.knockArrow(), null);
				Sample.INSTANCE.play(Assets.Sounds.ATK_SPIRITBOW, 0.7f);
			}
			aim.damage(dmg, core != null ? core : hero);
			if (aim.isAlive() && aim instanceof Mob) ((Mob) aim).aggro(hero);
		}

		@Override
		public void fx(boolean on) {
			//sempre de novo: a imagem antiga pode ser de uma tela que já foi desfeita
			if (image != null) image.killAndErase();
			image = null;
			if (on && cell >= 0 && target != null && target.sprite != null
					&& target.sprite.parent != null && floor.equals(Dungeon.levelName)) {
				image = new ItemSprite(com.qsr.customspd.assets.GeneralAsset.JAMES_POWER_48, null);
				image.place(cell);
				target.sprite.parent.add(image);
			}
		}

		@Override
		public void detach() {
			fx(false);
			super.detach();
		}

		@Override
		public kotlin.Pair<Asset, Asset> icon() {
			return BuffIndicator.DUEL_XBOW;
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (10 - left) / 10f);
		}

		@Override
		public String name() {
			return Tr.t("Crossbow Turret");
		}

		@Override
		public String desc() {
			return Tr.t("Your crossbow on the ground shoots the nearest enemy within 6 tiles by itself. Turns remaining: ") + left + ".";
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("cell", cell);
			bundle.put("floor", floor);
			bundle.put("left", left);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			cell = bundle.getInt("cell");
			floor = bundle.getString("floor");
			left = bundle.getInt("left");
		}
	}
}
