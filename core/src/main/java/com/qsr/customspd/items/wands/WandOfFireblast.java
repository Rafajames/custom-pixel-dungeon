/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2023 Evan Debenham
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

package com.qsr.customspd.items.wands;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.blobs.Blob;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Burning;
import com.qsr.customspd.actors.buffs.Cripple;
import com.qsr.customspd.actors.buffs.Paralysis;
import com.qsr.customspd.actors.hero.abilities.mage.WildMagic;
import com.qsr.customspd.effects.MagicMissile;
import com.qsr.customspd.items.weapon.enchantments.Blazing;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.levels.Level;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.mechanics.ConeAOE;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.assets.GeneralAsset;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class WandOfFireblast extends DamageWand {

	{
		image = GeneralAsset.WAND_FIREBOLT;

		//only used for targeting, actual projectile logic is Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID
		collisionProperties = Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID;
	}

	//1/2/3 base damage with 1/2/3 scaling based on charges used
	public int min(int lvl){
		return (1+lvl) * chargesPerCast();
	}

	//2/8/18 base damage with 2/4/6 scaling based on charges used
	public int max(int lvl){
		switch (chargesPerCast()){
			case 1: default:
				return 2 + 2*lvl;
			case 2:
				return 2*(4 + 2*lvl);
			case 3:
				return 3*(6+2*lvl);
			case 4: //especial do +8: antes caía no valor de 1 carga e saía mais fraco que o de 3
				return 4*(8+2*lvl);
		}
	}

	ConeAOE cone;
	//no Cajado do Mago não há cone: queima as casas em volta do alvo
	private ArrayList<Integer> around;
	//casa onde a bola de fogo explode (primeiro inimigo ou antes da parede)
	int impact;

	@Override
	public void onZap(Ballistica bolt) {

		if (com.qsr.customspd.james.StaffSpecial.extraShot) {
			com.qsr.customspd.james.StaffSpecial.meteors(this, impact);
			return;
		}

		Char primary = Actor.findChar(impact);
		ArrayList<Char> affectedChars = new ArrayList<>();
		boolean blue = com.qsr.customspd.james.Elements.blue(buffedLvl());
		ArrayList<Integer> cells = new ArrayList<>(around != null ? around : cone.cells);
		if (!cells.contains(impact)) cells.add(impact);
		for( int cell : cells ){

			//ignore caster cell
			if (cell == curUser.pos){
				continue;
			}

			//knock doors open
			if (Dungeon.level.map[cell] == Terrain.DOOR){
				Level.set(cell, Terrain.OPEN_DOOR);
				GameScene.updateMap(cell);
			}

			thaw(cell, buffedLvl()); //derrete o gelo antes, senão ele apagaria este fogo
			if (com.qsr.customspd.james.Elements.water(cell)) com.qsr.customspd.james.Elements.steam(cell, buffedLvl(), true);
			GameScene.add( Blob.seed( cell, 1+chargesPerCast(), Fire.class ) );
			if (blue) GameScene.add( Blob.seed( cell, 1+chargesPerCast(), com.qsr.customspd.james.Elements.BlueFlame.class ) );

			Char ch = Actor.findChar( cell );
			if (ch != null && ch != curUser && !affectedChars.contains(ch)) {
				affectedChars.add(ch);
			}
		}

		com.qsr.customspd.james.GasBlast.check(); //explode o gás na hora

		for ( Char ch : affectedChars ){
			wandProc(ch, chargesPerCast());
			//o alvo da bola leva o dano cheio; os outros no cone, metade
			int dmg = damageRoll();
			if (ch != primary) dmg = Math.max(1, dmg / 2);
			ch.damage(dmg, this);
			if (ch.isAlive()) {
				com.qsr.customspd.james.Elements.ignite(ch, blue);
				switch (chargesPerCast()) {
					case 1:
						break; //no effects
					case 2:
						Buff.affect(ch, Cripple.class, 4f);
						break;
					case 3:
						Buff.affect(ch, Paralysis.class, 4f);
						break;
				}
			}
		}
	}

	/** o fogo derrete o gelo do chão e descongela quem está na casa */
	public static void thaw(int cell){
		thaw(cell, 0);
	}

	/** derrete o gelo (vapor pelo nível da varinha) */
	public static void thaw(int cell, int lvl){
		com.qsr.customspd.actors.blobs.Blob ice = Dungeon.level.blobs.get(com.qsr.customspd.actors.blobs.Freezing.class);
		if (ice != null && ice.volume > 0) {
			if (ice.cur[cell] > 0) com.qsr.customspd.james.Elements.steam(cell, lvl, false);
			ice.clear(cell);
		}
		com.qsr.customspd.james.IceSheet.melt(cell);
		Char ch = Actor.findChar(cell);
		if (ch != null) {
			Buff.detach(ch, com.qsr.customspd.actors.buffs.Frost.class);
			Buff.detach(ch, com.qsr.customspd.actors.buffs.Chill.class);
		}
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		//acts like blazing enchantment
		new FireBlastOnHit().proc( staff, attacker, defender, damage);
	}

	private static class FireBlastOnHit extends Blazing {
		@Override
		protected float procChanceMultiplier(Char attacker) {
			return Wand.procChanceMultiplier(attacker);
		}
	}

	@Override
	public void fx(Ballistica bolt, final Callback callback) {
		//a bola voa até o primeiro inimigo ou parede e explode num cone na mesma direção

		final int charges = chargesPerCast();
		// 5/7/9 distance
		final int maxDist = 3 + 2*charges + com.qsr.customspd.items.rings.RingOfSorcery.bonus(curUser)/2;

		Ballistica ball = new Ballistica(curUser.pos, bolt.collisionPos, Ballistica.MAGIC_BOLT | Ballistica.STOP_TARGET);
		impact = ball.collisionPos;
		com.qsr.customspd.james.Elements.lightPath(ball); //o fogo ilumina o caminho
		if (Dungeon.level.solid[impact] && ball.dist > 0) impact = ball.path.get(ball.dist - 1);

		if (com.qsr.customspd.james.StaffSpecial.extraShot) {
			//ataque de 10 cargas do cajado: chuva de meteoros
			com.qsr.customspd.james.StaffFx.rain(curUser.sprite.parent, impact, com.qsr.customspd.james.StaffSpecial.radius(buffedLvl()), 3,
					impact % Dungeon.level.width() < curUser.pos % Dungeon.level.width(), callback);
			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			return;
		}

		//direção do disparo, a partir do herói
		int w = Dungeon.level.width();
		int fx = curUser.pos % w, fy = curUser.pos / w;
		int tx = bolt.collisionPos % w, ty = bolt.collisionPos / w;
		float dx = tx - fx, dy = ty - fy;
		float len = (float)Math.sqrt(dx*dx + dy*dy);
		if (len == 0) { dx = 1; len = 1; }
		int ix = impact % w, iy = impact / w;
		int ex = (int)com.watabou.utils.GameMath.gate(0, Math.round(ix + dx/len*(maxDist+1)), w-1);
		int ey = (int)com.watabou.utils.GameMath.gate(0, Math.round(iy + dy/len*(maxDist+1)), Dungeon.level.height()-1);
		int far = ex + ey*w;
		if (far == impact) far = bolt.collisionPos;

		cone = new ConeAOE( new Ballistica(impact, far, Ballistica.WONT_STOP),
				maxDist,
				30 + 20*charges,
				Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);

		final com.watabou.noosa.Group parent = curUser.sprite.parent;
		//no Cajado do Mago: um jato de fogo que sobe no alvo, no lugar da bola e do cone
		around = com.qsr.customspd.james.StaffSpecial.inStaff(this)
				? com.qsr.customspd.james.StaffSpecial.area(impact, charges >= 3 ? 2 : 1) : null;
		if (com.qsr.customspd.james.StaffFx.shoot(this, false, 1 + charges, parent, curUser, impact, new Callback() {
			@Override
			public void call() {
				Sample.INSTANCE.play( Assets.Sounds.BLAST, 0.6f );
				callback.call();
			}
		})) {
			Sample.INSTANCE.play( Assets.Sounds.ZAP );
			Sample.INSTANCE.play( Assets.Sounds.BURNING );
			return;
		}
		MagicMissile.nextPower = charges;
		MagicMissile.boltFromChar( parent, MagicMissile.FIREBALL, curUser.sprite, impact, new Callback() {
			@Override
			public void call() {
				com.qsr.customspd.james.Fx.fireBlast(impact, charges);
				Sample.INSTANCE.play( Assets.Sounds.BLAST, 0.6f );
				if (cone.outerRays.isEmpty()) {
					callback.call();
					return;
				}
				for (Ballistica ray : cone.outerRays){
					((MagicMissile)parent.recycle( MagicMissile.class )).reset(
							MagicMissile.FIRE_CONE, impact, ray.path.get(ray.dist), null);
				}
				Ballistica core = cone.coreRay;
				int mid = core.path.get(Math.min(core.dist, Math.max(1, maxDist/2)));
				((MagicMissile)parent.recycle( MagicMissile.class )).reset(
						MagicMissile.FIRE_CONE, impact, mid, callback);
			}
		});
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
	}

	@Override
	protected int chargesPerCast() {
		if (com.qsr.customspd.james.StaffSpecial.casting > 0) return com.qsr.customspd.james.StaffSpecial.casting;
		if (cursed || charger != null && charger.target.buff(WildMagic.WildMagicTracker.class) != null){
			return 1;
		}
		//consumes 30% of current charges, rounded up, with a min of 1 and a max of 3.
		return (int) GameMath.gate(1, (int)Math.ceil(curCharges*0.3f), 3);
	}

	@Override
	public String statsDesc() {
		String key = com.qsr.customspd.james.StaffSpecial.inStaff(this) ? "stats_desc_staff" : "stats_desc";
		if (levelKnown)
			return Messages.get(this, key, chargesPerCast(), min(), max());
		else
			return Messages.get(this, key, chargesPerCast(), min(0), max(0));
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color( 0xEE7722 );
		particle.am = 0.5f;
		particle.setLifespan(0.6f);
		particle.acc.set(0, -40);
		particle.setSize( 0f, 3f);
		particle.shuffleXY( 1.5f );
	}

}
