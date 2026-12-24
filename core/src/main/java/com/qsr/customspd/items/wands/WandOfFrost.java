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
import com.qsr.customspd.actors.blobs.Freezing;
import com.qsr.customspd.actors.blobs.Fire;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Chill;
import com.qsr.customspd.actors.buffs.FlavourBuff;
import com.qsr.customspd.actors.buffs.Frost;
import com.qsr.customspd.effects.MagicMissile;
import com.qsr.customspd.items.Heap;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.levels.rooms.special.MagicalFireRoom;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.assets.GeneralAsset;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class WandOfFrost extends DamageWand {

	{
		image = GeneralAsset.WAND_FROST;
	}

	public int min(int lvl){
		return 2+lvl;
	}

	public int max(int lvl){
		return 8+5*lvl;
	}

	@Override
	public void onZap(Ballistica bolt) {

		//o tiro para uma casa antes do fogo eterno, então apaga a casa seguinte também
		MagicalFireRoom.EternalFire eternalFire = (MagicalFireRoom.EternalFire)Dungeon.level.blobs.get(MagicalFireRoom.EternalFire.class);
		if (eternalFire != null && eternalFire.volume > 0 && bolt.path.size() > bolt.dist+1) {
			eternalFire.clear( bolt.path.get(bolt.dist+1) );
		}

		//área em círculo: +0 a +2 = 5 casas e 3 turnos; +3 a +6 = 13 casas e 4; +7 ou mais = 21 casas e 5
		int lvl = buffedLvl();
		int r2 = areaFor(lvl);
		int turns = turnsFor(lvl);
		int center = bolt.collisionPos;
		com.qsr.customspd.james.Fx.frostCell(center, 0f);
		com.qsr.customspd.james.IceSheet.crystal(center);
		if (!Dungeon.level.solid[center]) iceGround(center, turns);

		Char ch = Actor.findChar(center);
		if (ch != null){
			freeze(ch, true, turns, 0f);
		} else {
			Dungeon.level.pressCell(center);
		}

		int w = Dungeon.level.width();
		int cx = center % w, cy = center / w;
		for (int y = cy - 2; y <= cy + 2; y++) {
			for (int x = cx - 2; x <= cx + 2; x++) {
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int d2 = (x - cx)*(x - cx) + (y - cy)*(y - cy);
				int cell = x + y * w;
				//a casa do herói fica sem gelo: senão ele escorrega e acaba congelado pela própria varinha
				if (cell == center || cell == curUser.pos || d2 > r2 || Dungeon.level.solid[cell]) continue;
				//paredes bloqueiam o gelo
				Ballistica path = new Ballistica(center, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
				if (path.collisionPos != cell) continue;
				float delay = 0.18f * (float)Math.sqrt(d2);
				com.qsr.customspd.james.Fx.frostCell(cell, delay);
				iceGround(cell, turns);
				Char other = Actor.findChar(cell);
				if (other != null && other != curUser && other.alignment != Char.Alignment.ALLY) {
					freeze(other, false, turns, delay);
				}
			}
		}
	}

	/** apaga o fogo na hora, congela os itens e deixa o gelo da armadilha no chão */
	public static void iceGround(int cell, int turns){
		Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);
		if (fire != null && fire.volume > 0) {
			//gelo em cima do fogo: vapor pelo nível (3/4/5 turnos = +0/+3/+7)
			if (fire.cur[cell] > 0) com.qsr.customspd.james.Elements.steam(cell, turns >= 5 ? 7 : turns >= 4 ? 3 : 0, false);
			fire.clear(cell);
		}
		MagicalFireRoom.EternalFire eternal = (MagicalFireRoom.EternalFire)Dungeon.level.blobs.get(MagicalFireRoom.EternalFire.class);
		if (eternal != null && eternal.volume > 0) eternal.clear(cell);
		Heap heap = Dungeon.level.heaps.get(cell);
		if (heap != null) heap.freeze();
		//gelo de verdade: na água dura o dobro e a água vira chão até derreter
		if (com.qsr.customspd.james.Elements.water(cell)) turns *= 2;
		com.qsr.customspd.james.IceSheet.add(cell, turns);
		com.qsr.customspd.scenes.GameScene.add(Blob.seed(cell, turns, Freezing.class));
	}

	/** raio ao quadrado da área */
	private static int areaFor(int lvl){
		return lvl >= 7 ? 5 : lvl >= 3 ? 4 : 1;
	}

	public static int turnsFor(int lvl){
		return lvl >= 7 ? 5 : lvl >= 3 ? 4 : 3;
	}

	/** dano e congelamento; quem está em volta leva metade do dano */
	private void freeze(Char ch, boolean primary, int turns, float delay){
		int damage = damageRoll();
		if (!primary) damage = Math.max(1, damage / 2);
		//na água: +50% de dano e congela o dobro do tempo
		boolean wet = com.qsr.customspd.james.Elements.water(ch.pos) || com.qsr.customspd.james.IceSheet.frozenWater(ch.pos);
		if (wet) damage = Math.round(damage * 1.5f);

		if (ch.buff(Frost.class) != null){
			return; //do nothing, can't affect a frozen target
		}
		if (ch.buff(Chill.class) != null){
			//6.67% less damage per turn of chill remaining, to a max of 10 turns (50% dmg)
			float chillturns = Math.min(10, ch.buff(Chill.class).cooldown());
			damage = (int)Math.round(damage * Math.pow(0.9333f, chillturns));
		} else {
			ch.sprite.burst( 0xFF99CCFF, buffedLvl() / 2 + 2 );
		}

		wandProc(ch, chargesPerCast());
		ch.damage(damage, this);
		Sample.INSTANCE.play( Assets.Sounds.HIT_MAGIC, 1, 1.1f * Random.Float(0.87f, 1.15f) );

		if (ch.isAlive()){
			if (ch == curUser || ch.alignment == Char.Alignment.ALLY) {
				//herói e aliados só ficam resfriados
				Buff.affect(ch, Chill.class, 2+buffedLvl());
			} else {
				Frost frost = Buff.affect(ch, Frost.class, wet ? turns * 2 : turns);
				if (ch.buff(Frost.class) != null) {
					frost.fromWand = true; //o gelo do chão não prolonga este congelamento
					ch.sprite.iceRise(delay);
				}
			}
		}
	}

	/**
	 * Teste automático: um alvo ao lado do herói tem que ficar congelado. Devolve o que saiu errado; "" = certo; null = não rodou, sem lugar livre.
	 * O lugar é procurado no andar inteiro, sempre na mesma ordem: antes, sem casa livre ao lado do herói, o teste
	 * acusava a varinha sem ter testado nada.
	 */
	public static String selfTest(com.qsr.customspd.actors.hero.Hero hero){
		int[] place = testPlace(hero);
		if (place == null) return null;
		int back = hero.pos, cell = place[1];
		com.qsr.customspd.items.Item.curUser = hero;
		hero.pos = place[0];
		com.qsr.customspd.actors.mobs.Rat rat = new com.qsr.customspd.actors.mobs.Rat();
		rat.pos = cell;
		try {
			com.qsr.customspd.scenes.GameScene.add(rat);
			rat.HP = rat.HT = 500;
			com.qsr.customspd.scenes.GameScene.add(Blob.seed(cell, 3, Fire.class));
			new WandOfFrost().onZap(new Ballistica(hero.pos, cell, Ballistica.MAGIC_BOLT));
			String bad = "";
			Frost frost = rat.buff(Frost.class);
			boolean wet = com.qsr.customspd.james.IceSheet.frozenWater(cell);
			if (frost == null) bad += " semFrost";
			else if (Math.abs(frost.cooldown() - (wet ? 6 : 3)) > 0.01f) bad += " duracao=" + frost.cooldown();
			if (rat.HP > 498) bad += " semDano"; //sem teto: gás ou armadilha do andar pode somar
			if (areaFor(0) != 1 || areaFor(3) != 4 || areaFor(7) != 5) bad += " area";
			if (Blob.volumeAt(cell, Freezing.class) <= 0) bad += " semGeloNoChao";
			if (Blob.volumeAt(cell, Fire.class) != 0) bad += " fogoFicou";
			if (Blob.volumeAt(hero.pos, Freezing.class) > 0) bad += " geloNoHeroi";
			rat.damage(1, hero);
			if (rat.buff(Frost.class) != null) bad += " naoQuebrou";
			WandOfFireblast.thaw(cell);
			if (Blob.volumeAt(cell, Freezing.class) != 0) bad += " naoDerreteu";
			return bad;
		} finally {
			rat.destroy();
			if (rat.sprite != null) rat.sprite.killAndErase();
			hero.pos = back;
		}
	}

	/** {casa do herói, casa do alvo}: onde o herói está, se servir; senão a primeira dupla livre do andar. null = não há */
	private static int[] testPlace(com.qsr.customspd.actors.hero.Hero hero){
		for (int i = -1; i < Dungeon.level.length(); i++) {
			int a = i < 0 ? hero.pos : i;
			if (!Dungeon.level.insideMap(a) || Blob.volumeAt(a, Freezing.class) > 0) continue;
			if (a != hero.pos && !testFree(a)) continue;
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS4) {
				if (testFree(a + n) && noHeaps(a + n)) return new int[]{a, a + n};
			}
		}
		return null;
	}

	private static boolean testFree(int cell){
		return Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell] && !Dungeon.level.solid[cell]
				&& Actor.findChar(cell) == null
				&& Blob.volumeAt(cell, Freezing.class) == 0 && Blob.volumeAt(cell, Fire.class) == 0;
	}

	/** o gelo quebra as poções do chão, e o que sai delas apaga o gelo (pureza) ou acende fogo (chamas) */
	private static boolean noHeaps(int cell){
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS9) if (Dungeon.level.heaps.get(cell + n) != null) return false;
		return true;
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		if (com.qsr.customspd.james.StaffFx.shoot(this, false, 2, curUser.sprite.parent, curUser, bolt.collisionPos, callback)) {
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
			return;
		}
		MagicMissile.boltFromChar(curUser.sprite.parent,
				MagicMissile.ICE_SHARD,
				curUser.sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		Chill chill = defender.buff(Chill.class);

		//o golpe quebra o gelo; deixa resfriado para o próximo golpe poder congelar
		if (defender.buff(Frost.class) != null) {
			new FlavourBuff() {
				{
					actPriority = VFX_PRIO;
				}

				public boolean act() {
					Buff.affect(target, Chill.class, 3f);
					return super.act();
				}
			}.attachTo(defender);
		} else if (chill != null) {

			//1/9 at 2 turns of chill, scaling to 9/9 at 10 turns
			float procChance = ((int)Math.floor(chill.cooldown()) - 1)/9f;
			procChance *= procChanceMultiplier(attacker);

			if (Random.Float() < procChance) {

				float powerMulti = Math.max(1f, procChance);

				//need to delay this through an actor so that the freezing isn't broken by taking damage from the staff hit.
				new FlavourBuff() {
					{
						actPriority = VFX_PRIO;
					}

					public boolean act() {
						Buff.affect(target, Frost.class, Math.round(Frost.DURATION * powerMulti));
						return super.act();
					}
				}.attachTo(defender);
			}
		}
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color(0x88CCFF);
		particle.am = 0.6f;
		particle.setLifespan(2f);
		float angle = Random.Float(PointF.PI2);
		particle.speed.polar( angle, 2f);
		particle.acc.set( 0f, 1f);
		particle.setSize( 0f, 1.5f);
		particle.radiateXY(Random.Float(1f));
	}

}
