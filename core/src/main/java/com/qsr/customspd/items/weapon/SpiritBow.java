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

import com.qsr.customspd.messages.Tr;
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
import com.qsr.customspd.james.SpiritCharge;
import com.qsr.customspd.james.SpiritFocus;
import com.qsr.customspd.sprites.HeroSprite;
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
			com.qsr.customspd.utils.GLog.w((besteiro() ? Tr.t("The crossbow") : Tr.t("The bow")) + Tr.t(" can only be wielded from level ") + MAIN_LEVEL + ".");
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
		String n = Tr.t("dwarven crossbow");
		return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name( n ) : n;
	}

	@Override
	public String desc() {
		if (!besteiro()) return super.desc();
		return Tr.t("A mechanical crossbow made in the dwarven workshops, of dark wood, iron and bronze. It needs no reloading: the regular shot fires with a tap and spends no bolts. Powers spend bolts from the quiver.");
	}

	@Override
	public String actionName( String action, Hero hero ) {
		return AC_POWERS.equals(action) ? Tr.t("POWERS") : super.actionName( action, hero );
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
		//James (20/12): tocar na besta dá o tiro comum; os poderes ficam na aljava
		Hero h = com.qsr.customspd.Dungeon.hero;
		if (h != null && h.heroClass == com.qsr.customspd.actors.hero.HeroClass.ARCHER) return AC_SHOOT;
		return super.defaultAction();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		//arma principal (James 16/12): a partir do nível MAIN_LEVEL o arco pode ir para a mão
		if (!canWield(hero)) actions.remove(AC_EQUIP);
		actions.add(AC_SHOOT);
		//James (20/12): o menu de poderes agora fica na aljava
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
		if (attacker instanceof Hero) com.qsr.customspd.james.TrialTalents.pierce((Hero) attacker, defender, damage);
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
			info += Tr.t("\n\nThe crossbow gets stronger as you level up, and Scrolls of Upgrade work on it too: each one adds more damage the stronger you are. Bolts now deal _")
					+ shotMin() + "-" + shotMax()
					+ Tr.t(" damage_ and require _") + STRReq() + Tr.t(" strength_.");
		} else {
			info += "\n\n" + Messages.get( SpiritBow.class, "stats",
					shotMin(),
					shotMax(),
					STRReq());
			if (SpiritFocus.can(Dungeon.hero)) info += "\n\n" + SpiritFocus.about();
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
		
		info += "\n\n" + (besteiro() ? Tr.t("Made for long-range shooting: hits distant enemies more often and those right next to you much less.")
				: Messages.get(MissileWeapon.class, "distance"));

		info += " " + Tr.t("At least half of each shot always gets past the enemy's armor.");

		info += "\n\n" + (canWield(Dungeon.hero)
				? (besteiro() ? Tr.t("You can now equip the crossbow as your main weapon: while wielding it, tapping an enemy shoots a bolt.")
						: Tr.t("You can now equip the bow as your main weapon: while wielding it, tapping an enemy shoots an arrow."))
				: Tr.t("From level ") + MAIN_LEVEL + (besteiro() ? Tr.t(" the crossbow can be equipped") : Tr.t(" the bow can be equipped")) + Tr.t(" as your main weapon."));
		
		return info;
	}
	
	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl); //tier 1
	}
	
	//equilíbrio (16/12): o arco também aceita Pergaminhos de Melhoria. Cada melhoria soma
	//+1 no mínimo e, no máximo, o tier que a força aguenta (james.Strength), como uma arma de
	//arremesso: com 10 ou 12 de força +2, com 18 ou mais +5. A raridade da forja agora vale no dano.
	//James (24/12): o tiro comum era fraco (1 a 7 no nível 4) e deve crescer o jogo todo, porque o arco e a besta não são
	//a arma principal: +2 desde o começo e mais 1 a cada 10 níveis. Só no tiro: os poderes do Besteiro usam min() e max()
	public static int growth() {
		return 2 + Dungeon.hero.lvl/10;
	}

	/** menor e maior dano do tiro comum, para as fichas */
	public int shotMin() { return augment.damageFactor(min()) + growth(); }
	public int shotMax() { return augment.damageFactor(max()) + growth(); }

	/** o que sobra de um tiro depois da armadura: pelo menos metade sempre passa, então nunca dá 0 (James, 24/12) */
	public static int pierce(int shot, int afterArmor) {
		return Math.max(afterArmor, (shot + 1) / 2);
	}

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
		return roll(owner, 0);
	}

	private int roll(Char owner, int bonus) {
		int damage = augment.damageFactor(super.damageRoll(owner)) + bonus;
		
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

		/** Tiro Espiritual da Caçadora (james.SpiritFocus) */
		private boolean spirit = false;

		public SpiritArrow spirit() {
			spirit = true;
			return this;
		}

		/** parte do dano do virote: os três do especial do Besteiro (james.ClassSpecial), que também nunca erram */
		private float share = 0;

		public SpiritArrow share(float share) {
			this.share = share;
			return this;
		}

		public boolean special() {
			return spirit;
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
			int damage = SpiritBow.this.roll(owner, growth()) * (spirit ? SpiritFocus.POWER : 1);
			return share > 0 ? Math.max(1, Math.round(damage * share)) : damage;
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
			if (spirit || share > 0 || sniperSpecial && SpiritBow.this.augment == Augment.DAMAGE){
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
				boolean foe = enemy.alignment == Char.Alignment.ENEMY;
				if (!curUser.shoot( enemy, this )) {
					Splash.at(cell, 0xCC99FFFF, 1);
				} else if (!spirit && foe) {
					SpiritFocus.hit(curUser);
				}
				if (sniperSpecial && SpiritBow.this.augment != Augment.SPEED) sniperSpecial = false;
			}
		}

		@Override
		public void throwSound() {
			Sample.INSTANCE.play( besteiro() ? Assets.Sounds.ATK_CROSSBOW : Assets.Sounds.ATK_SPIRITBOW, 1, Random.Float(0.87f, 1.15f) );
		}

		private boolean charged = false;
		int flurryCount = -1;
		Actor flurryActor = null;

		@Override
		public void cast(final Hero user, final int dst) {
			final int cell = throwPos( user, dst );
			SpiritBow.this.targetPos = cell;
			//Tiro Espiritual (James, 23/12): ela puxa o arco e junta energia antes de soltar
			if (spirit && !com.qsr.customspd.james.Phasing.on(user) && user.sprite instanceof HeroSprite && user.sprite.visible && user.sprite.parent != null) {
				if (!charged) {
					charged = true;
					user.busy();
					Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.6f, 1.6f );
					SpiritCharge.charge((HeroSprite) user.sprite, cell, new Callback() {
						@Override
						public void call() {
							cast(user, dst);
						}
					});
					return;
				}
				SpiritCharge.release((HeroSprite) user.sprite, cell);
			}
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
				
				final Callback launch = new Callback() {
					@Override
					public void call() {
						throwSound();
						((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
								reset(user.sprite,
										cell,
										SpiritArrow.this,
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
					}
				};
				if (user.sprite instanceof HeroSprite) ((HeroSprite) user.sprite).shoot(cell, this, launch);
				else {
					user.sprite.zap(cell);
					launch.call();
				}
				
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
