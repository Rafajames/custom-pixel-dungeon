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

package com.qsr.customspd.items.weapon;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.RevealedArea;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.hero.abilities.huntress.NaturesPower;
import com.qsr.customspd.effects.Splash;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.items.rings.RingOfSharpshooting;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.plants.Blindweed;
import com.qsr.customspd.plants.Firebloom;
import com.qsr.customspd.plants.Icecap;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.plants.Sorrowmoss;
import com.qsr.customspd.plants.Stormvine;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.sprites.MissileSprite;
import com.qsr.customspd.ui.QuickSlotButton;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class SpiritBow extends Weapon {
	
	public static final String AC_SHOOT		= "SHOOT";
	
	{
		image = GeneralAsset.SPIRIT_BOW;
		
		defaultAction = AC_SHOOT;
		usesTargeting = true;
		
		unique = true;
		bones = false;
	}
	
	/** Arqueiro: abre o menu de poderes do arco (igual ao Livro Sagrado do Clérigo) */
	public static final String AC_POWERS = "PODERES";

	/** nível em que o arco pode ser equipado como arma principal (faixa 3) */
	public static final int MAIN_LEVEL = 13;

	public static boolean canWield(Hero hero) {
		return hero != null && hero.lvl >= MAIN_LEVEL;
	}

	@Override
	public boolean doEquip(Hero hero) {
		if (!canWield(hero)) {
			com.qsr.customspd.utils.GLog.w((besteiro() ? "A besta" : "O arco") + " só pode ir para a mão a partir do nível " + MAIN_LEVEL + ".");
			return false;
		}
		return super.doEquip(hero);
	}

	/** Besteiro (classe ARCHER): o Arco Espiritual vira a Besta de Anão (nome, desenho e virotes) */
	public static boolean besteiro() {
		return Dungeon.hero != null && Dungeon.hero.heroClass == com.qsr.customspd.actors.hero.HeroClass.ARCHER;
	}

	@Override
	public com.qsr.customspd.assets.Asset image() {
		return besteiro() ? GeneralAsset.JAMES_CROSSBOW : super.image();
	}

	@Override
	public String name() {
		if (!besteiro()) return super.name();
		String n = "Besta de Anão";
		return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name( n ) : n;
	}

	@Override
	public String desc() {
		if (!besteiro()) return super.desc();
		return "Uma besta mecânica feita nas oficinas dos anões, de madeira escura, ferro e bronze. "
				+ "Não precisa recarregar: o tiro comum sai no toque e não gasta virote. Os poderes gastam virotes da aljava.";
	}

	@Override
	public String actionName( String action, Hero hero ) {
		return AC_POWERS.equals(action) ? "PODERES" : super.actionName( action, hero );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing g = Dungeon.hero != null && Dungeon.hero.heroClass == com.qsr.customspd.actors.hero.HeroClass.ARCHER
				? com.qsr.customspd.james.ArcaneBow.glow(Dungeon.hero) : null;
		return g != null ? g : super.glowing();
	}

	public boolean sniperSpecial = false;
	public float sniperSpecialBonusDamage = 0f;
	
	@Override
	public String defaultAction() {
		//Arqueiro: tocar no arco abre o menu de ataques (como o Livro Sagrado do Clérigo)
		Hero h = com.qsr.customspd.Dungeon.hero;
		if (h != null && h.heroClass == com.qsr.customspd.actors.hero.HeroClass.ARCHER) return AC_POWERS;
		return super.defaultAction();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		//arma principal (James 16/12): a partir do nível MAIN_LEVEL o arco pode ir para a mão
		if (!canWield(hero)) actions.remove(AC_EQUIP);
		actions.add(AC_SHOOT);
		if (hero.heroClass == com.qsr.customspd.actors.hero.HeroClass.ARCHER) actions.add(AC_POWERS);
		return actions;
	}
	
	@Override
	public void execute(Hero hero, String action) {
		
		super.execute(hero, action);

		if (action.equals(AC_POWERS)) {
			GameScene.show(new com.qsr.customspd.james.WndBowPowers(this, hero));
		}
		
		if (action.equals(AC_SHOOT)) {
			
			curUser = hero;
			curItem = this;
			GameScene.selectCell( shooter );
			
		}
	}

	private static Class[] harmfulPlants = new Class[]{
			Blindweed.class, Firebloom.class, Icecap.class, Sorrowmoss.class,  Stormvine.class
	};

	@Override
	public int proc(Char attacker, Char defender, int damage) {

		if (attacker.buff(NaturesPower.naturesPowerTracker.class) != null && !sniperSpecial){

			Actor.add(new Actor() {
				{
					actPriority = VFX_PRIO;
				}

				@Override
				protected boolean act() {

					if (Random.Int(12) < ((Hero)attacker).pointsInTalent(Talent.NATURES_WRATH)){
						Plant plant = (Plant) Reflection.newInstance(Random.element(harmfulPlants));
						plant.pos = defender.pos;
						plant.activate( defender.isAlive() ? defender : null );
					}

					if (!defender.isAlive()){
						NaturesPower.naturesPowerTracker tracker = attacker.buff(NaturesPower.naturesPowerTracker.class);
						if (tracker != null){
							tracker.extend(((Hero) attacker).pointsInTalent(Talent.WILD_MOMENTUM));
						}
					}

					Actor.remove(this);
					return true;
				}
			});

		}

		damage = com.qsr.customspd.james.ArcaneBow.damage(attacker, defender, damage);
		if (attacker instanceof Hero) damage = com.qsr.customspd.james.Besteiro.shot((Hero) attacker, defender, damage);
		com.qsr.customspd.james.ArcaneBow.proc(attacker, defender, damage);
		if (attacker instanceof Hero) com.qsr.customspd.james.Besteiro.repeat((Hero) attacker, defender, damage);
		com.qsr.customspd.james.StuckArrow.stick(attacker, defender, 0);
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String info() {
		String info = desc();
		if (Dungeon.hero.heroClass == com.qsr.customspd.actors.hero.HeroClass.ARCHER) {
			info += com.qsr.customspd.james.ArcaneBow.info(Dungeon.hero);
		}
		
		if (besteiro()) {
			info += "\n\nA besta fica mais forte conforme você sobe de nível, e os Pergaminhos de Melhoria também funcionam nela: "
					+ "cada um soma mais dano quanto mais forte você for. Agora os virotes causam _"
					+ Math.round(augment.damageFactor(min())) + "-" + Math.round(augment.damageFactor(max()))
					+ " de dano_ e pedem _" + STRReq() + " de força_.";
		} else {
			info += "\n\n" + Messages.get( SpiritBow.class, "stats",
					Math.round(augment.damageFactor(min())),
					Math.round(augment.damageFactor(max())),
					STRReq());
		}
		
		if (STRReq() > Dungeon.hero.STR()) {
			info += " " + Messages.get(Weapon.class, "too_heavy");
		} else if (Dungeon.hero.STR() > STRReq()){
			info += " " + Messages.get(Weapon.class, "excess_str", Dungeon.hero.STR() - STRReq());
		}
		
		switch (augment) {
			case SPEED:
				info += "\n\n" + Messages.get(Weapon.class, "faster");
				break;
			case DAMAGE:
				info += "\n\n" + Messages.get(Weapon.class, "stronger");
				break;
			case NONE:
		}
		
		if (enchantment != null && (cursedKnown || !enchantment.curse())){
			info += "\n\n" + Messages.get(Weapon.class, "enchanted", enchantment.name());
			info += " " + Messages.get(enchantment, "desc");
		}
		
		if (cursed && isEquipped( Dungeon.hero )) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed_worn");
		} else if (cursedKnown && cursed) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			info += "\n\n" + Messages.get(Weapon.class, "not_cursed");
		}
		
		info += "\n\n" + (besteiro() ? "Feita para atirar de longe: acerta mais em inimigos distantes e bem menos em quem está colado."
				: Messages.get(MissileWeapon.class, "distance"));

		info += "\n\n" + (canWield(Dungeon.hero)
				? (besteiro() ? "Você já pode equipar a besta como arma principal: com ela na mão, tocar num inimigo atira um virote."
						: "Você já pode equipar o arco como arma principal: com ele na mão, tocar num inimigo atira uma flecha.")
				: "A partir do nível " + MAIN_LEVEL + (besteiro() ? " a besta pode ser equipada" : " o arco pode ser equipado") + " como arma principal.");
		
		return info;
	}
	
	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl); //tier 1
	}
	
	//equilíbrio (16/12): o arco também aceita Pergaminhos de Melhoria. Cada melhoria soma
	//+1 no mínimo e, no máximo, o tier que a força aguenta (james.Strength), como uma arma de
	//arremesso: com 10 ou 12 de força +2, com 18 ou mais +5. A raridade da forja agora vale no dano.
	private int upgrades() {
		return Math.max(0, trueLevel());
	}

	@Override
	public int min(int lvl) {
		int dmg = 1 + Dungeon.hero.lvl/5
				+ upgrades()
				+ RingOfSharpshooting.levelDamageBonus(Dungeon.hero)
				+ (curseInfusionBonus ? 1 + Dungeon.hero.lvl/30 : 0);
		return Math.max(0, com.qsr.customspd.james.Rarity.apply(this, dmg));
	}
	
	@Override
	public int max(int lvl) {
		int dmg = 6 + (int)(Dungeon.hero.lvl/2.5f)
				+ upgrades() * com.qsr.customspd.james.Strength.tier(2)
				+ 2*RingOfSharpshooting.levelDamageBonus(Dungeon.hero)
				+ (curseInfusionBonus ? 2 + Dungeon.hero.lvl/15 : 0);
		return Math.max(0, com.qsr.customspd.james.Rarity.apply(this, dmg));
	}

	@Override
	public int targetingPos(Hero user, int dst) {
		return knockArrow().targetingPos(user, dst);
	}
	
	private int targetPos;
	
	@Override
	public int damageRoll(Char owner) {
		int damage = augment.damageFactor(super.damageRoll(owner));
		
		if (owner instanceof Hero) {
			int exStr = ((Hero)owner).STR() - STRReq();
			if (exStr > 0) {
				damage += Random.IntRange( 0, exStr );
			}
		}

		if (sniperSpecial){
			damage = Math.round(damage * (1f + sniperSpecialBonusDamage));

			switch (augment){
				case NONE:
					damage = Math.round(damage * 0.667f);
					break;
				case SPEED:
					damage = Math.round(damage * 0.5f);
					break;
				case DAMAGE:
					//as distance increases so does damage, capping at 3x:
					//1.20x|1.35x|1.52x|1.71x|1.92x|2.16x|2.43x|2.74x|3.00x
					int distance = Dungeon.level.distance(owner.pos, targetPos) - 1;
					float multiplier = Math.min(3f, 1.2f * (float)Math.pow(1.125f, distance));
					damage = Math.round(damage * multiplier);
					break;
			}
		}
		
		return damage;
	}
	
	@Override
	protected float baseDelay(Char owner) {
		if (sniperSpecial){
			switch (augment){
				case NONE: default:
					return 0f;
				case SPEED:
					return 1f;
				case DAMAGE:
					return 2f;
			}
		} else{
			return super.baseDelay(owner) * com.qsr.customspd.james.ArcaneBow.delay(owner);
		}
	}

	@Override
	protected float speedMultiplier(Char owner) {
		float speed = super.speedMultiplier(owner);
		if (owner.buff(NaturesPower.naturesPowerTracker.class) != null){
			// +33% speed to +50% speed, depending on talent points
			speed += ((8 + ((Hero)owner).pointsInTalent(Talent.GROWING_POWER)) / 24f);
		}
		return speed;
	}

	@Override
	public int level() {
		int level = (Dungeon.hero == null ? 0 : Dungeon.hero.lvl/5) + upgrades();
		if (curseInfusionBonus) level += 1 + level/6;
		return level;
	}

	@Override
	public int buffedLvl() {
		//level isn't affected by buffs/debuffs
		return level();
	}
	
	@Override
	public boolean isUpgradable() {
		return true;
	}
	
	public SpiritArrow knockArrow(){
		return new SpiritArrow();
	}
	
	public class SpiritArrow extends MissileWeapon {
		
		{
			image = GeneralAsset.SPIRIT_ARROW;

			hitSound = Assets.Sounds.HIT_ARROW;
		}

		//Besteiro: o tiro é um virote
		@Override
		public com.qsr.customspd.assets.Asset image() {
			return besteiro() ? GeneralAsset.JAMES_BOLT_FLY : super.image();
		}

		@Override
		public Emitter emitter() {
			if (Dungeon.hero.buff(NaturesPower.naturesPowerTracker.class) != null && !sniperSpecial){
				Emitter e = new Emitter();
				e.pos(5, 5);
				e.fillTarget = false;
				e.pour(LeafParticle.GENERAL, 0.01f);
				return e;
			} else {
				return super.emitter();
			}
		}

		@Override
		public int damageRoll(Char owner) {
			return SpiritBow.this.damageRoll(owner);
		}
		
		@Override
		public boolean hasEnchant(Class<? extends Enchantment> type, Char owner) {
			return SpiritBow.this.hasEnchant(type, owner);
		}
		
		@Override
		public int proc(Char attacker, Char defender, int damage) {
			return SpiritBow.this.proc(attacker, defender, damage);
		}
		
		@Override
		public float delayFactor(Char user) {
			return SpiritBow.this.delayFactor(user);
		}
		
		@Override
		public float accuracyFactor(Char owner, Char target) {
			if (sniperSpecial && SpiritBow.this.augment == Augment.DAMAGE){
				return Float.POSITIVE_INFINITY;
			} else {
				return super.accuracyFactor(owner, target) * com.qsr.customspd.james.ArcaneBow.accuracy(owner);
			}
		}
		
		@Override
		public int STRReq(int lvl) {
			return SpiritBow.this.STRReq();
		}

		@Override
		protected void onThrow( int cell ) {
			Char enemy = Actor.findChar( cell );
			if (enemy == null || enemy == curUser) {
				parent = null;
				Splash.at( cell, 0xCC99FFFF, 1 );
			} else {
				if (!curUser.shoot( enemy, this )) {
					Splash.at(cell, 0xCC99FFFF, 1);
				}
				if (sniperSpecial && SpiritBow.this.augment != Augment.SPEED) sniperSpecial = false;
			}
		}

		@Override
		public void throwSound() {
			Sample.INSTANCE.play( Assets.Sounds.ATK_SPIRITBOW, 1, Random.Float(0.87f, 1.15f) );
		}

		int flurryCount = -1;
		Actor flurryActor = null;

		@Override
		public void cast(final Hero user, final int dst) {
			final int cell = throwPos( user, dst );
			SpiritBow.this.targetPos = cell;
			if (sniperSpecial && SpiritBow.this.augment == Augment.SPEED){
				if (flurryCount == -1) flurryCount = 3;
				
				final Char enemy = Actor.findChar( cell );
				
				if (enemy == null){
					if (user.buff(Talent.LethalMomentumTracker.class) != null){
						user.buff(Talent.LethalMomentumTracker.class).detach();
						user.next();
					} else {
						user.spendAndNext(castDelay(user, dst));
					}
					sniperSpecial = false;
					flurryCount = -1;

					if (flurryActor != null){
						flurryActor.next();
						flurryActor = null;
					}
					return;
				}

				QuickSlotButton.target(enemy);
				
				user.busy();
				
				throwSound();

				user.sprite.zap(cell);
				((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
						reset(user.sprite,
								cell,
								this,
								new Callback() {
									@Override
									public void call() {
										if (enemy.isAlive()) {
											curUser = user;
											onThrow(cell);
										}

										flurryCount--;
										if (flurryCount > 0){
											Actor.add(new Actor() {

												{
													actPriority = VFX_PRIO-1;
												}

												@Override
												protected boolean act() {
													flurryActor = this;
													int target = QuickSlotButton.autoAim(enemy, SpiritArrow.this);
													if (target == -1) target = cell;
													cast(user, target);
													Actor.remove(this);
													return false;
												}
											});
											curUser.next();
										} else {
											if (user.buff(Talent.LethalMomentumTracker.class) != null){
												user.buff(Talent.LethalMomentumTracker.class).detach();
												user.next();
											} else {
												user.spendAndNext(castDelay(user, dst));
											}
											sniperSpecial = false;
											flurryCount = -1;
										}

										if (flurryActor != null){
											flurryActor.next();
											flurryActor = null;
										}
									}
								});
				
			} else {

				if (user.hasTalent(Talent.SEER_SHOT)
						&& user.buff(Talent.SeerShotCooldown.class) == null){
					int shotPos = throwPos(user, dst);
					if (Actor.findChar(shotPos) == null) {
						RevealedArea a = Buff.affect(user, RevealedArea.class, 5 * user.pointsInTalent(Talent.SEER_SHOT));
						a.level = Dungeon.levelName;
						a.pos = shotPos;
						Buff.affect(user, Talent.SeerShotCooldown.class, 20f);
					}
				}

				super.cast(user, dst);
			}
		}
	}
	
	private CellSelector.Listener shooter = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target != null) {
				knockArrow().cast(curUser, target);
			}
		}
		@Override
		public String prompt() {
			return Messages.get(SpiritBow.class, "prompt");
		}
	};
}
