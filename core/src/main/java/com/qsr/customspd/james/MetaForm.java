package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.Speck;
import com.qsr.customspd.items.wands.WandOfBlastWave;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.HeroSprite;
import com.qsr.customspd.ui.BuffIndicator;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import kotlin.Pair;

/**
 * Subclasse Metamorfa da Druida (James 21-22/12): a própria Druida vira lobo, urso ou pássaro.
 * Cada forma é liberada por um ponto no talento dela (SC_FLAMELORD_1..3) e aparece como poder no
 * menu do estilingue. Entrar custa energia; a forma dura 8 turnos (+2 por ponto extra); quando
 * acaba, espera 15 turnos. Trocar de animal no meio custa metade. Como animal ela não usa o
 * estilingue nem as sementes. Desenhos: james_meta_<animal>.png (arte do Gemini encaixada por
 * /mnt/project-files/druida/metamorfa/gemini/encaixar.py, aprovada pelo James em 22/12).
 */
public class MetaForm extends Buff {

	public static final int LOBO = 0, URSO = 1, PASSARO = 2;
	/** nome dos arquivos de desenho (não é texto do jogo) */
	public static final String[] NAMES = {"lobo", "urso", "passaro"};
	public static final String[] TITLES = {Tr.n("Wolf Form"), Tr.n("Bear Form"), Tr.n("Bird Form")};
	/** poderes no menu do estilingue (Fists) */
	public static final int[] POWERS = {49, 50, 51};
	public static final int BASE = 8, REST = 15;

	/** subclasse Metamorfa (no código, o antigo Senhor das Chamas) */
	public static final HeroSubClass SUBCLASS = HeroSubClass.FLAMELORD;

	/** quadros de cada desenho: largura, altura, quantidade */
	public static final int[][] FRAMES = {{29, 21, 13}, {24, 24, 16}, {25, 18, 9}};
	/** o pássaro voa na altura do morcego (James 22/12): sobe 5 pixels além do normal */
	public static final float BIRD_RAISE = 11 / 16f;

	public int form = -1;
	public int left = 0;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	static Talent talent(int form) {
		switch (form) {
			case LOBO: return Talent.SC_FLAMELORD_1;
			case URSO: return Talent.SC_FLAMELORD_2;
			default:   return Talent.SC_FLAMELORD_3;
		}
	}

	public static boolean is(Hero hero) {
		return hero != null && hero.subClass == SUBCLASS;
	}

	/** James 23/12: o estilingue não tem mais menu de poderes; o primeiro ponto no talento do animal põe ele na barra */
	public static void onTalent(Hero hero, Talent talent) {
		if (!is(hero) || hero.pointsInTalent(talent) != 1) return;
		for (int f = 0; f < POWERS.length; f++) {
			if (talent == talent(f) && PowerShortcut.find(hero, POWERS[f]) == null) {
				if (hero.buff(PowerCore.class) == null) com.qsr.customspd.actors.buffs.Buff.affect(hero, PowerCore.class);
				PowerShortcut.add(hero, POWERS[f]);
			}
		}
	}

	public static int points(Hero hero, int form) {
		return is(hero) ? hero.pointsInTalent(talent(form)) : 0;
	}

	public static int formOfPower(int power) {
		for (int i = 0; i < POWERS.length; i++) if (POWERS[i] == power) return i;
		return -1;
	}

	/** poderes da Metamorfa liberados agora (para o menu) */
	public static int[] powers(Hero hero) {
		if (!is(hero)) return new int[0];
		return POWERS.clone();
	}

	public static boolean unlocked(Hero hero, int power) {
		int f = formOfPower(power);
		return f >= 0 && points(hero, f) > 0;
	}

	/** a forma atual, ou -1 */
	public static int current(Char ch) {
		MetaForm m = ch == null ? null : ch.buff(MetaForm.class);
		return m == null ? -1 : m.form;
	}

	public static boolean active(Char ch) {
		return current(ch) >= 0;
	}

	static int extra(Hero hero, int form) {
		return Math.max(0, points(hero, form) - 1);
	}

	public static int duration(Hero hero, int form) {
		return BASE + 2 * extra(hero, form);
	}

	// ---------- usar o poder ----------

	static void become(Fists core, Hero hero, int power) {
		int form = formOfPower(power);
		if (form < 0) return;
		MetaForm now = hero.buff(MetaForm.class);
		if (now != null && now.form == form) {
			//já é o animal: o botão solta o especial dele, só com a energia cheia (James 23/12)
			if (!Cheats.charges() && core.energy() < 100) {
				GLog.w(Tr.t("The special needs full energy."));
				return;
			}
			Callback after = () -> {
				core.finish(hero, power, 1f);
				//o especial gasta a energia toda
				if (!Cheats.charges()) core.gain(-core.energy());
			};
			if (form == PASSARO) {
				aimDive(core, hero, after);
				return;
			}
			hero.busy();
			if (form == LOBO) AnimalPowers.howl(core, hero, after);
			else AnimalPowers.slam(core, hero, after);
			return;
		}
		if (now == null && hero.buff(Rest.class) != null) {
			GLog.w(Tr.t("Your instinct is still tired: wait ") + (int) Math.ceil(hero.buff(Rest.class).cooldown()) + Tr.t(" turns."));
			return;
		}
		boolean swap = now != null;
		int price = DruidTalents.instinctCost(swap ? Fists.cost(power) / 2 : Fists.cost(power));
		if (!Cheats.charges() && core.energy() < price) {
			GLog.w(Tr.t("Not enough energy."));
			return;
		}
		if (now != null) now.detachQuiet();
		MetaForm m = Buff.affect(hero, MetaForm.class);
		m.form = form;
		m.left = duration(hero, form);
		m.enter(hero);
		if (form == URSO) {
			int ex = extra(hero, URSO);
			Buff.affect(hero, Barrier.class).setShield(5 + hero.lvl / 2 + 5 * ex);
		}
		hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 10);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE, 0.7f, 1.4f);
		GLog.p(Tr.t(TITLES[form]) + " (" + m.left + Tr.t(" turns") + ").");
		core.finish(hero, power, 1f);
		//trocar de animal no meio custa metade; o Instinto Selvagem barateia mais
		if (price < Fists.cost(power) && !Cheats.charges()) core.gain(Fists.cost(power) - price);
	}

	/** o mergulho do pássaro pede uma direção */
	private static void aimDive(final Fists core, final Hero hero, final Callback after) {
		GameScene.selectCell(new com.qsr.customspd.scenes.CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				if (cell == hero.pos || !Dungeon.level.heroFOV[cell]) {
					GLog.w(Tr.t("Choose a target that you can see."));
					return;
				}
				if (Dungeon.level.distance(hero.pos, cell) > AnimalPowers.DIVE_REACH) {
					GLog.w(Tr.t("Too far away."));
					return;
				}
				java.util.ArrayList<Integer> path = AnimalPowers.divePath(hero, cell);
				if (hero.rooted || path.isEmpty()) {
					GLog.w(Tr.t("There is no room to dive there."));
					return;
				}
				hero.busy();
				AnimalPowers.dive(core, hero, path, after);
			}

			@Override
			public String prompt() {
				return Tr.t("Choose the target");
			}
		});
	}

	public void enter(Hero hero) {
		hero.flying = form == PASSARO || hero.buff(com.qsr.customspd.actors.buffs.Levitation.class) != null;
		if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateArmor();
		if (hero.sprite != null) hero.sprite.place(hero.pos);
	}

	@Override
	public boolean act() {
		left--;
		if (left <= 0) {
			GLog.i(Tr.t("The Druid returns to her normal form."));
			detach();
			if (target != null) Buff.affect(target, Rest.class, DruidTalents.instinctRest(REST));
			return true;
		}
		spend(TICK);
		return true;
	}

	@Override
	public boolean attachTo(Char target) {
		if (!super.attachTo(target)) return false;
		//ao carregar o jogo, o pássaro volta a voar
		if (form == PASSARO) target.flying = true;
		return true;
	}

	/** sai da forma sem aviso e sem descanso (troca de animal) */
	void detachQuiet() {
		super.detach();
	}

	@Override
	public void detach() {
		super.detach();
		if (target == null) return;
		target.flying = target.buff(com.qsr.customspd.actors.buffs.Levitation.class) != null;
		if (Dungeon.level != null) Dungeon.level.occupyCell(target);
		if (target.sprite instanceof HeroSprite) {
			((HeroSprite) target.sprite).updateArmor();
			target.sprite.place(target.pos);
		}
	}

	// ---------- números de cada forma (chamados pelo Hero) ----------

	public static float speed(Hero hero) {
		return current(hero) == LOBO ? 2f : 1f;
	}

	public static float delay(Hero hero, float delay) {
		if (current(hero) != LOBO) return delay;
		return delay * Math.max(0.7f, 1f - 0.1f * extra(hero, LOBO));
	}

	public static int damage(Hero hero, int dmg) {
		switch (current(hero)) {
			case URSO:    return Math.round(dmg * 1.25f);
			case PASSARO: return Math.round(dmg * 0.7f);
			default:      return dmg;
		}
	}

	/** proteção extra do urso */
	public static int armor(Hero hero) {
		if (current(hero) != URSO) return 0;
		return 2 + hero.lvl / 4 + 2 * extra(hero, URSO);
	}

	public static float evasion(Hero hero, float evasion) {
		if (current(hero) != PASSARO) return evasion;
		return evasion * (1.5f + 0.25f * extra(hero, PASSARO));
	}

	/** depois do golpe: efeito do animal (corte, mordida ou vento) */
	public static void onHit(final Hero hero, final Char enemy, int damage) {
		int f = current(hero);
		if (f < 0 || enemy == null) return;
		switch (f) {
			case LOBO:
				Fx.bite(enemy);
				int ex = extra(hero, LOBO);
				//atordoa depois do dano (antes, o próprio golpe quebraria a paralisia)
				if (ex > 0 && Random.Float() < 0.1f + 0.1f * ex) later(new Runnable() {
					@Override public void run() {
						if (enemy.isAlive()) Buff.prolong(enemy, Paralysis.class, 1f);
					}
				});
				break;
			case URSO:
				Fx.claws(enemy);
				if (enemy.isAlive() && !enemy.properties().contains(Char.Property.IMMOVABLE)) {
					Ballistica path = new Ballistica(enemy.pos, enemy.pos + (enemy.pos - hero.pos), Ballistica.MAGIC_BOLT);
					if (path.path.size() > 1) WandOfBlastWave.throwChar(enemy, path, 1, false, true, hero);
				}
				break;
			case PASSARO:
				//o pássaro bica e fica na casa (James 22/12: animal nenhum sai da casa ao atacar)
				Fx.wind(hero, enemy);
				break;
		}
	}

	/** roda logo depois do golpe terminar */
	static void later(final Runnable r) {
		Actor.add(new Actor() {
			{ actPriority = VFX_PRIO; }
			@Override
			protected boolean act() {
				Actor.remove(this);
				r.run();
				return true;
			}
		});
	}

	/** como animal: nada de estilingue nem sementes */
	public static boolean blocks(Hero hero) {
		if (!active(hero)) return false;
		GLog.w(Tr.t("As an animal you can't use the slingshot or seeds."));
		return true;
	}

	// ---------- desenho ----------

	public static String sheet(int form) {
		return "sprites/chars/james_meta_" + NAMES[form] + ".png";
	}

	public static Asset icon(int power) {
		switch (formOfPower(power)) {
			case LOBO: return GeneralAsset.JAMES_POWER_49;
			case URSO: return GeneralAsset.JAMES_POWER_50;
			default:   return GeneralAsset.JAMES_POWER_51;
		}
	}

	@Override
	public Pair<Asset, Asset> icon() {
		switch (form) {
			case LOBO: return BuffIndicator.HASTE;
			case URSO: return BuffIndicator.ARMOR;
			default:   return BuffIndicator.LEVITATION;
		}
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(left);
	}

	@Override
	public float iconFadePercent() {
		int max = target instanceof Hero && form >= 0 ? duration((Hero) target, form) : BASE;
		return Math.max(0, (max - left) / (float) max);
	}

	@Override
	public String name() {
		return form >= 0 ? Tr.t(TITLES[form]) : Tr.t("Animal form");
	}

	@Override
	public String desc() {
		String what;
		switch (form) {
			case LOBO: what = Tr.t("The Druid became a wolf. She moves 2 tiles per turn and bites."); break;
			case URSO: what = Tr.t("The Druid became a bear. She takes less damage, strikes 25% harder and pushes the enemy back."); break;
			default:   what = Tr.t("The Druid became a bird. She flies over traps, water and chasms and dodges more. Deals 30% less damage."); break;
		}
		return what + Tr.t(" As an animal, she can't use the slingshot or seeds.") + Tr.t("\n\nTurns left: ") + left + ".";
	}

	private static final String FORM = "form", LEFT = "left";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(FORM, form);
		bundle.put(LEFT, left);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		form = bundle.getInt(FORM);
		left = bundle.getInt(LEFT);
	}

	/** descanso depois da forma */
	public static class Rest extends com.qsr.customspd.actors.buffs.FlavourBuff {
		{ type = buffType.NEUTRAL; }
		@Override public Pair<Asset, Asset> icon() { return BuffIndicator.TIME; }
		@Override public float iconFadePercent() { return Math.max(0, (REST - visualcooldown()) / REST); }
		@Override public String name() { return Tr.t("Tired instinct"); }
		@Override public String desc() { return Tr.t("After returning to her normal form, the Druid must rest before becoming an animal again.") + Tr.t("\n\nTurns left: ") + dispTurns() + "."; }
	}

	// ---------- efeitos dos golpes (aprovados pelo James em 22/12) ----------

	static class Fx {

		/** urso: três cortes de garra em diagonal (o risco de ferida do Shattered, claro) */
		static void claws(Char enemy) {
			if (enemy.sprite == null || enemy.sprite.parent == null) return;
			for (int i = 0; i < 3; i++) {
				Cut c = new Cut(i * 0.06f, (i - 1) * 3f);
				enemy.sprite.parent.add(c);
				c.point(enemy.sprite.center(c));
				c.x += (i - 1) * 3; c.y -= (i - 1) * 3;
			}
			Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, 1f, 0.8f);
		}

		/** lobo: mandíbulas que fecham sobre o alvo */
		static void bite(Char enemy) {
			if (enemy.sprite == null || enemy.sprite.parent == null) return;
			PointF c = enemy.sprite.center();
			enemy.sprite.parent.add(new Jaw("effects/james_bite_up.png", c, -1));
			enemy.sprite.parent.add(new Jaw("effects/james_bite_down.png", c, 1));
			Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 1f, 1.2f);
		}

		/** pássaro: onda de vento verde-clara (a da Varinha de Onda de Choque) e riscos */
		static void wind(Hero hero, Char enemy) {
			if (enemy.sprite == null || enemy.sprite.parent == null) return;
			Ring r = new Ring();
			enemy.sprite.parent.add(r);
			r.point(enemy.sprite.center(r));
			PointF c = enemy.sprite.center();
			float dir = Math.signum(c.x - hero.sprite.center().x);
			if (dir == 0) dir = 1;
			for (int i = 0; i < 3; i++) enemy.sprite.parent.add(new Streak(c.x - 6 * dir, c.y - 5 + i * 4, dir, 3 + (i % 2) * 2));
			Sample.INSTANCE.play(Assets.Sounds.PUFF, 1f, 1.3f);
		}
	}

	static class Cut extends Image {
		float delay, time = 0.5f;
		Cut(float delay, float off) {
			super(com.qsr.customspd.assets.Asset.getAssetFilePath(GeneralAsset.WOUND));
			hardlight(1f, 0.85f, 0.8f);
			origin.set(width / 2, height / 2);
			angle = 40;
			this.delay = delay;
			visible = false;
		}
		@Override public void update() {
			super.update();
			if (delay > 0) { delay -= Game.elapsed; return; }
			visible = true;
			time -= Game.elapsed;
			if (time <= 0) { killAndErase(); return; }
			alpha(time / 0.5f);
		}
	}

	static class Jaw extends Image {
		float time = 0;
		final PointF c; final int side;
		Jaw(String asset, PointF c, int side) {
			super(asset);
			this.c = c; this.side = side;
			x = c.x - width / 2; y = c.y - height / 2 + side * (height / 2 + 5);
		}
		@Override public void update() {
			super.update();
			time += Game.elapsed;
			float close = Math.min(1f, time / 0.12f);
			y = c.y - height / 2 + side * (height / 2 + 5 * (1 - close) - 1);
			if (time > 0.25f) alpha(Math.max(0, 1 - (time - 0.25f) / 0.3f));
			if (time > 0.55f) killAndErase();
		}
	}

	static class Ring extends Image {
		float time = 0.3f;
		Ring() {
			super(com.qsr.customspd.assets.Asset.getAssetFilePath(GeneralAsset.RIPPLE));
			origin.set(width / 2, height / 2);
			hardlight(0.85f, 1f, 0.87f);
		}
		@Override public void update() {
			super.update();
			time -= Game.elapsed;
			if (time <= 0) { killAndErase(); return; }
			float p = time / 0.3f;
			alpha(p);
			scale.set((1 - p) * 3);
		}
	}

	static class Streak extends ColorBlock {
		float time = 0.35f; final float dir;
		Streak(float x, float y, float dir, int len) {
			super(len, 1, 0xFFE6FFEB);
			this.x = x; this.y = y; this.dir = dir;
		}
		@Override public void update() {
			super.update();
			time -= Game.elapsed;
			if (time <= 0) { killAndErase(); return; }
			x += dir * 40 * Game.elapsed;
			alpha(time / 0.35f * 0.7f);
		}
	}
}
