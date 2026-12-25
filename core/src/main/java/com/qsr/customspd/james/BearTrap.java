package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.ActionIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

/**
 * Armadilha de urso do Besteiro (James, 24/12). Com um inimigo colado, o botão de ação acende: ele pula uma casa para trás
 * e deixa a armadilha onde estava. Sem espaço para pular, ela fecha direto no pé do inimigo.
 */
public class BearTrap extends Buff implements ActionIndicator.Action, SceneFx.Drawn {

	/** turnos até o botão voltar e turnos que a armadilha espera no chão */
	public static final int COOLDOWN = 15, LAST = 10;
	private static final String WAIT = "wait", LIFE = "life", CELL = "cell", FLOOR = "floor";

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	private int wait = 0, life = 0, cell = -1;
	private String floor = "";
	/** o que estava no botão antes; não é gravado, porque cada um acende de novo ao abrir a partida */
	private ActionIndicator.Action before = null;

	/** chamado a cada turno do herói: partidas em andamento também ganham a armadilha */
	public static void keep(Hero hero) {
		if (hero.heroClass == HeroClass.ARCHER && hero.buff(BearTrap.class) == null) Buff.affect(hero, BearTrap.class);
	}

	/** a armadilha ainda está armada nesta casa? */
	boolean armed(int at) {
		return cell == at && cell >= 0 && target != null && floor.equals(Dungeon.levelName);
	}

	/** alguém pisou numa casa */
	public static void onStep(Level level, Char ch) {
		Hero hero = Dungeon.hero;
		if (hero == null || ch == hero || level != Dungeon.level || ch.flying) return;
		BearTrap t = hero.buff(BearTrap.class);
		if (t != null && t.armed(ch.pos) && Snare.hold(ch, Snare.TRAP, Snare.TURNS)) t.cell = -1;
	}

	/** o inimigo colado que ela consegue prender; voador não pisa no chão */
	private static Char near(Hero hero) {
		for (Char ch : Hit.enemiesNear(hero.pos, 1))
			if (!ch.flying && ch.invisible <= 0 && Dungeon.level.heroFOV[ch.pos] && Snare.can(ch)) return ch;
		return null;
	}

	private void offer() {
		boolean show = target instanceof Hero && wait <= 0 && near((Hero) target) != null;
		if (show && ActionIndicator.action != this) {
			before = ActionIndicator.action;
			ActionIndicator.setAction(this);
		} else if (!show) giveBack();
	}

	/** o que estava no botão volta para ele */
	private void giveBack() {
		if (ActionIndicator.action != this) return;
		ActionIndicator.clearAction(this);
		PowerCore core = PowerCore.of((Hero) target);
		//um especial aceso volta, se ainda valer; senão, o poder escolhido pelo jogador
		if (before instanceof Buff && ((Buff) before).target == target && target.buffs().contains(before)) ActionIndicator.setAction(before);
		else if (core != null && core.quick >= 0) ActionIndicator.setAction(core);
		before = null;
		ActionIndicator.refresh();
	}

	@Override
	public boolean act() {
		if (wait > 0) wait--;
		if (Cheats.charges()) wait = 0;
		if (cell >= 0 && (--life <= 0 || !floor.equals(Dungeon.levelName))) cell = -1;
		offer();
		spend(TICK);
		return true;
	}

	@Override
	public void doAction() {
		final Hero hero = (Hero) target;
		Char enemy = wait > 0 ? null : near(hero);
		if (enemy == null) {
			giveBack();
			return;
		}
		wait = COOLDOWN;
		giveBack();
		hero.busy();
		final int from = hero.pos, to = hero.rooted ? -1 : landing(hero, enemy);
		if (to < 0) {
			hero.sprite.turnTo(hero.pos, enemy.pos);
			hero.sprite.operate(enemy.pos, new Callback() {
				@Override
				public void call() {
					hero.sprite.idle();
				}
			});
			Snare.hold(enemy, Snare.TRAP, Snare.TURNS);
			hero.spendAndNext(1f);
			return;
		}
		cell = from;
		life = LAST;
		floor = Dungeon.levelName;
		SnareFx.lay(this, from);
		Sample.INSTANCE.play(Assets.Sounds.MISS);
		hero.sprite.jump(from, to, 7, 0.3f, new Callback() {
			@Override
			public void call() {
				hero.move(to);
				Dungeon.level.occupyCell(hero);
				hero.sprite.idle();
				hero.sprite.turnTo(to, from);
				Dungeon.observe();
				GameScene.updateFog();
				Sample.INSTANCE.play(Assets.Sounds.TRAP);
				hero.spendAndNext(1f);
			}
		});
	}

	/** a casa do pulo: a duas casas do inimigo, com a armadilha no caminho dele e longe dos outros; -1 = encurralado */
	private static int landing(Hero hero, Char enemy) {
		Level l = Dungeon.level;
		int w = l.width(), best = -1, bestScore = -1;
		//a mesma ordem em que os inimigos escolhem o passo (PathFinder.dir)
		int[] dir = {-1, 1, -w, w, -w - 1, -w + 1, w - 1, w + 1};
		for (int d : dir) {
			int c = hero.pos + d;
			if (!l.insideMap(c) || !l.passable[c] || l.avoid[c] || l.pit[c] || Actor.findChar(c) != null || l.distance(enemy.pos, c) != 2) continue;
			int score = d == hero.pos - enemy.pos ? 1 : 0;
			for (int step : dir) {
				int s = enemy.pos + step;
				if (s != hero.pos && (!l.passable[s] || Actor.findChar(s) != null) || !l.adjacent(s, c)) continue;
				if (s == hero.pos) score += 4;
				break;
			}
			if (Hit.enemiesNear(c, 1).isEmpty()) score += 2;
			if (score > bestScore) {
				bestScore = score;
				best = c;
			}
		}
		return best;
	}

	@Override
	public void fx(boolean on) {
		if (on && armed(cell)) SnareFx.lay(this, cell);
	}

	@Override
	public String actionName() {
		return Tr.t("Bear Trap");
	}

	@Override
	public Asset actionIcon() {
		return GeneralAsset.HERO_ICON_JAMES_BEAR_TRAP;
	}

	@Override
	public int indicatorColor() {
		return 0x5A3818;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(WAIT, wait);
		bundle.put(LIFE, life);
		bundle.put(CELL, cell);
		bundle.put(FLOOR, floor);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		wait = bundle.getInt(WAIT);
		life = bundle.getInt(LIFE);
		cell = bundle.contains(CELL) ? bundle.getInt(CELL) : -1;
		floor = bundle.contains(FLOOR) ? bundle.getString(FLOOR) : "";
	}
}
