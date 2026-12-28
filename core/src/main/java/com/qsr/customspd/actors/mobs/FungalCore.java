/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.qsr.customspd.actors.mobs;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Regrowth;
import com.qsr.customspd.actors.blobs.ToxicGas;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Poison;
import com.qsr.customspd.actors.buffs.Roots;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.TargetedCell;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.james.Mines;
import com.qsr.customspd.james.Scaling;
import com.qsr.customspd.levels.FungiMiningLevel;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.FungalCoreSprite;
import com.qsr.customspd.ui.BossHealthBar;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * O cogumelo gigante, chefe da mina dos fungos. No Shattered ele está só com a vida e o desenho provisório; a luta é
 * nossa, seguindo o que o Ferreiro de lá conta: ele se alimenta de nós de micélio escondidos nas paredes
 * (levels/FungiMiningLevel) e só apanha depois que a maioria deles é quebrada.
 *
 * Quando vê o herói, ergue raízes do chão: as casas ficam marcadas de vermelho um turno antes. Com 2/3 e 1/3 da vida
 * chama aranhas. Longe dos olhos dele, cada nó que sobrou o cura.
 */
public class FungalCore extends Mob {

	{
		HP = HT = 300;
		spriteClass = FungalCoreSprite.class;

		EXP = 20;

		state = PASSIVE;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.BOSS);
	}

	/** nós vivos com que ele ainda não pode ser ferido */
	public static final int SAFE = 3;
	private static final int ABILITY_CD = 5;

	private boolean noticed = false;
	private int calls = 0;
	private float abilityCooldown = 2;
	/** as casas marcadas, onde as raízes saem no próximo turno dele */
	private ArrayList<Integer> targets = new ArrayList<>();

	private static int nodes() {
		return Dungeon.level instanceof FungiMiningLevel ? ((FungiMiningLevel) Dungeon.level).nodes() : 0;
	}

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		throwItems();

		sprite.hideAlert();
		sprite.hideLost();

		enemy = Dungeon.hero;
		enemySeen = enemy.isAlive() && fieldOfView[enemy.pos] && enemy.invisible <= 0;

		if (!targets.isEmpty()) erupt();

		if (!enemy.isAlive()) {
			spend(TICK);
			return true;
		}

		if (!enemySeen){
			//os nós que sobraram o curam
			if (HP < HT && nodes() > 0) HP = Math.min(HT, HP + Math.max(1, HT * nodes() / 200));
			spend(TICK);
			return true;
		}

		if (!noticed){
			noticed = true;
			if (nodes() >= SAFE) GLog.w(Messages.get(this, "warning"));
			Dungeon.hero.interrupt();
		}

		if (abilityCooldown <= 0){
			if (Random.Int(2) == 0) aroundHero();
			else lineToHero();

			float delay = GameMath.gate(TICK, (int)Math.ceil(Dungeon.hero.cooldown()), 3*TICK);
			showTargets(delay);
			if (sprite.visible) ((FungalCoreSprite) sprite).swell();
			abilityCooldown = ABILITY_CD;
			Dungeon.hero.interrupt();
			spend(delay);
		} else {
			abilityCooldown--;
			spend(TICK);
		}
		return true;
	}

	/** usado no lugar do próprio cogumelo, para a morte dizer que foram as raízes */
	public static class Tendril{}

	private void erupt(){
		ArrayList<Integer> cells = targets;
		targets = new ArrayList<>();

		for (int i : cells){
			if (Dungeon.level.heroFOV[i]) CellEmitter.get(i).burst(LeafParticle.LEVEL_SPECIFIC, 10);

			Char ch = Actor.findChar(i);
			if (ch == null) {
				GameScene.add(Blob.seed(i, 5, Regrowth.class));
			} else if (ch.alignment != alignment) {
				ch.damage(Math.round(Random.NormalIntRange(10, 20) * Scaling.magic(this)), new Tendril());
				if (ch.isAlive()) {
					Buff.prolong(ch, Roots.class, 3f);
				} else if (ch == Dungeon.hero) {
					GLog.n(Messages.get(this, "tendril_kill"));
					Dungeon.fail(this);
				}
			}
		}

		Camera.main.shake( 1, 0.5f );
		Sample.INSTANCE.play( Assets.Sounds.PLANT );
	}

	/** quanto mais ferido, maior a área */
	private int phase(){
		return HP > 2*HT/3f ? 0 : HP > HT/3f ? 1 : 2;
	}

	private void aroundHero(){
		ArrayList<Integer> cells = new ArrayList<>();
		cells.add(Dungeon.hero.pos);
		for (int i = 0; i <= phase(); i++) spread(cells);
		targets = cells;
	}

	private void lineToHero(){
		ArrayList<Integer> cells = new ArrayList<>();
		Ballistica aim = new Ballistica(pos, Dungeon.hero.pos, Ballistica.WONT_STOP);
		for (int i : aim.subPath(1, 9)){
			if (Dungeon.level.solid[i]) break;
			cells.add(i);
		}
		for (int i = 0; i < phase(); i++) spread(cells);
		targets = cells;
	}

	private void spread(ArrayList<Integer> cells){
		for (int i : new ArrayList<>(cells)){
			for (int j : PathFinder.NEIGHBOURS4){
				if (!Dungeon.level.solid[i+j] && !cells.contains(i+j) && i+j != pos) cells.add(i+j);
			}
		}
	}

	private void showTargets(float delay){
		for (int i : targets) GameScene.effect(new TargetedCell(i, 0xFF4444, Actor.now() + delay));
	}

	/** partida reaberta no meio do golpe: as marcas voltam ao chão */
	public void showTargets(){
		if (targets.isEmpty()) return;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				showTargets(cooldown());
			}
		});
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return super.isInvulnerable(effect) || nodes() >= SAFE;
	}

	@Override
	public void damage(int dmg, Object src) {
		//cada nó que sobrou segura um quinto do dano
		dmg = Math.round(dmg * (5 - Math.min(4, nodes())) / 5f);
		super.damage(dmg, src);
		if (!isAlive()) return;

		if (HP < HT) {
			BossHealthBar.assignBoss(this);
			BossHealthBar.bleed(HP <= HT/3);
		}
		if (phase() > calls) {
			calls = phase();
			callSpinners();
		}
	}

	/** duas aranhas saem do mato em volta */
	private void callSpinners(){
		GLog.w(Messages.get(this, "call"));
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < Dungeon.level.length(); i++) {
			int d = Dungeon.level.distance(i, pos);
			if (d >= 2 && d <= 4 && Dungeon.level.passable[i] && Actor.findChar(i) == null
					&& !Dungeon.level.adjacent(i, Dungeon.hero.pos)
					&& new Ballistica(pos, i, Ballistica.PROJECTILE).collisionPos == i) cells.add(i);
		}
		Random.shuffle(cells);
		for (int i = 0; i < 2 && i < cells.size(); i++) {
			FungalSpinner s = new FungalSpinner();
			s.pos = cells.get(i);
			s.state = s.HUNTING;
			GameScene.add(s, 1f);
			s.beckon(Dungeon.hero.pos);
			CellEmitter.get(s.pos).burst(LeafParticle.LEVEL_SPECIFIC, 10);
		}
	}

	@Override
	public void beckon(int cell) {
		//do nothing
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		targets.clear();

		//a rede inteira morre com ele
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m instanceof FungalSentry && m.isAlive()) m.die(this);
		}

		Camera.main.shake( 3, 0.7f );
		Mines.beatBoss();
		GameScene.bossSlain();
		Music.INSTANCE.end();
	}

	@Override
	public String description() {
		int n = nodes();
		return super.description() + "\n\n" + (n >= SAFE ? Messages.get(this, "desc_safe", n, n - SAFE + 1)
				: n > 0 ? Messages.get(this, "desc_weak", n) : Messages.get(this, "desc_alone"));
	}

	{
		immunities.add( ToxicGas.class );
		immunities.add( Poison.class );
		immunities.add( Regrowth.class );
		immunities.add( Roots.class );
	}

	private static final String NOTICED = "noticed", CALLS = "calls", COOLDOWN = "ability_cooldown", TARGETS = "targets";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(NOTICED, noticed);
		bundle.put(CALLS, calls);
		bundle.put(COOLDOWN, abilityCooldown);
		int[] cells = new int[targets.size()];
		for (int i = 0; i < cells.length; i++) cells[i] = targets.get(i);
		bundle.put(TARGETS, cells);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		noticed = bundle.getBoolean(NOTICED);
		calls = bundle.getInt(CALLS);
		abilityCooldown = bundle.getFloat(COOLDOWN);
		targets = new ArrayList<>();
		for (int i : bundle.getIntArray(TARGETS)) targets.add(i);
		if (HP < HT) BossHealthBar.assignBoss(this);
	}
}
