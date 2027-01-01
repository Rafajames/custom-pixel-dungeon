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

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Badges;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barrier;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Invisibility;
import com.qsr.customspd.actors.buffs.LockedFloor;
import com.qsr.customspd.actors.buffs.MagicImmune;
import com.qsr.customspd.actors.buffs.Recharging;
import com.qsr.customspd.actors.buffs.ScrollEmpower;
import com.qsr.customspd.actors.buffs.SoulMark;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.HeroClass;
import com.qsr.customspd.actors.hero.HeroSubClass;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.actors.hero.abilities.mage.WildMagic;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.MagicMissile;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.artifacts.TalismanOfForesight;
import com.qsr.customspd.items.bags.Bag;
import com.qsr.customspd.items.bags.MagicalHolster;
import com.qsr.customspd.items.rings.RingOfEnergy;
import com.qsr.customspd.items.scrolls.ScrollOfRecharging;
import com.qsr.customspd.items.weapon.melee.MagesStaff;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.messages.Messages;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.ItemSprite;
import com.qsr.customspd.windows.WndOptions;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.ui.QuickSlotButton;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class Wand extends Item {

	public static final String AC_ZAP	= "ZAP";

	private static final float TIME_TO_ZAP	= 1f;
	
	public int maxCharges = initialCharges();
	public int curCharges = maxCharges;
	public float partialCharge = 0f;
	
	protected Charger charger;
	
	public boolean curChargeKnown = false;
	
	public boolean curseInfusionBonus = false;
	public int resinBonus = 0;

	private static final int USES_TO_ID = 10;
	private float usesLeftToID = USES_TO_ID;
	//26/12 (Claude, a pedido do James): a varinha se identifica só com os disparos, sem precisar subir de nível
	private float availableUsesToID = USES_TO_ID;

	protected int collisionProperties = Ballistica.MAGIC_BOLT;
	
	{
		defaultAction = AC_ZAP;
		usesTargeting = true;
		bones = true;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (curCharges > 0 || !curChargeKnown) {
			actions.add( AC_ZAP );
		}

		return actions;
	}
	
	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_ZAP )) {
			
			curUser = hero;
			curItem = this;
			GameScene.selectCell( zapper );
			
		}
	}

	@Override
	public int targetingPos(Hero user, int dst) {
		return new Ballistica( user.pos, dst, collisionProperties ).collisionPos;
	}

	public abstract void onZap(Ballistica attack);

	public abstract void onHit( MagesStaff staff, Char attacker, Char defender, int damage);

	//not affected by enchantment proc chance changers
	public static float procChanceMultiplier( Char attacker ){
		if (attacker.buff(Talent.EmpoweredStrikeTracker.class) != null){
			return 1f + ((Hero)attacker).pointsInTalent(Talent.EMPOWERED_STRIKE)/2f;
		}
		return 1f;
	}

	public boolean tryToZap( Hero owner, int target ){

		if (com.qsr.customspd.james.Phasing.blocks(owner)) return false;

		if (owner.buff(MagicImmune.class) != null){
			GLog.w( Messages.get(this, "no_magic") );
			return false;
		}

		if ( curCharges >= chargesPerCast()){
			return true;
		} else {
			GLog.w(Messages.get(this, "fizzles"));
			return false;
		}
	}

	@Override
	public boolean collect( Bag container ) {
		if (super.collect( container )) {
			if (container.owner != null) {
				if (container instanceof MagicalHolster)
					charge( container.owner, ((MagicalHolster) container).HOLSTER_SCALE_FACTOR );
				else
					charge( container.owner );
			}
			return true;
		} else {
			return false;
		}
	}

	public void gainCharge( float amt ){
		gainCharge( amt, false );
	}

	public void gainCharge( float amt, boolean overcharge ){
		partialCharge += amt;
		while (partialCharge >= 1) {
			if (overcharge) curCharges = Math.min(maxCharges+(int)amt, curCharges+1);
			else curCharges = Math.min(maxCharges, curCharges+1);
			partialCharge--;
			updateQuickslot();
		}
	}
	
	public void charge( Char owner ) {
		if (charger == null) charger = new Charger();
		charger.attachTo( owner );
	}

	public void charge( Char owner, float chargeScaleFactor ){
		charge( owner );
		charger.setScaleFactor( chargeScaleFactor );
	}

	public void wandProc(Char target, int chargesUsed){
		wandProc(target, buffedLvl(), chargesUsed);
	}

	//TODO Consider externalizing char awareness buff
	public static void wandProc(Char target, int wandLevel, int chargesUsed){
		if (Dungeon.hero.hasTalent(Talent.ARCANE_VISION)) {
			int dur = 5 + 5*Dungeon.hero.pointsInTalent(Talent.ARCANE_VISION);
			Buff.append(Dungeon.hero, TalismanOfForesight.CharAwareness.class, dur).charID = target.id();
		}

		if (target != Dungeon.hero &&
				Dungeon.hero.subClass == HeroSubClass.WARLOCK &&
				//standard 1 - 0.92^x chance, plus 7%. Starts at 15%
				Random.Float() > (Math.pow(0.92f, (wandLevel*chargesUsed)+1) - 0.07f)){
			SoulMark.prolong(target, SoulMark.class, SoulMark.DURATION + wandLevel);
		}

		//Clérigo (Shattered 3.0)
		if (Dungeon.hero.subClass == HeroSubClass.PRIEST && target.buff(com.qsr.customspd.actors.hero.spells.GuidingLight.Illuminated.class) != null) {
			target.buff(com.qsr.customspd.actors.hero.spells.GuidingLight.Illuminated.class).detach();
			target.damage(Dungeon.hero.lvl+5, com.qsr.customspd.actors.hero.spells.GuidingLight.INSTANCE);
		}
		if (target.alignment != Char.Alignment.ALLY
				&& Dungeon.hero.heroClass != com.qsr.customspd.actors.hero.HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.SUNRAY)){
			if (Random.Int(20) < 1 + 2*Dungeon.hero.pointsInTalent(Talent.SUNRAY)){
				Buff.prolong(target, com.qsr.customspd.actors.buffs.Blindness.class, 4f);
			}
		}
	}

	@Override
	public void onDetach( ) {
		stopCharging();
	}

	public void stopCharging() {
		if (charger != null) {
			charger.detach();
			charger = null;
		}
	}
	
	public void level( int value) {
		super.level( value );
		updateLevel();
	}
	
	@Override
	public Item identify( boolean byHero ) {
		
		curChargeKnown = true;
		super.identify(byHero);
		
		updateQuickslot();
		
		return this;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		levelPercent *= Talent.itemIDSpeedFactor(hero, this);
		if (!isIdentified() && availableUsesToID <= USES_TO_ID/2f) {
			//gains enough uses to ID over 1 level
			availableUsesToID = Math.min(USES_TO_ID/2f, availableUsesToID + levelPercent * USES_TO_ID/2f);
		}
	}

	@Override
	public String info() {
		String desc = desc();

		desc += "\n\n" + statsDesc();

		if (resinBonus == 1){
			desc += "\n\n" + Messages.get(Wand.class, "resin_one");
		} else if (resinBonus > 1){
			desc += "\n\n" + Messages.get(Wand.class, "resin_many", resinBonus);
		}

		if (cursed && cursedKnown) {
			desc += "\n\n" + Messages.get(Wand.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			desc += "\n\n" + Messages.get(Wand.class, "not_cursed");
		}

		if (Dungeon.hero.subClass == HeroSubClass.BATTLEMAGE){
			desc += "\n\n" + Messages.get(this, "bmage_desc");
		}

		//o especial vale para toda varinha (os cajados novos já trazem o texto na descrição)
		if (!(this instanceof com.qsr.customspd.james.Staves.Base)) desc += "\n\n" + com.qsr.customspd.messages.Tr.t(com.qsr.customspd.james.StaffSpecial.INFO);

		return desc;
	}

	public String statsDesc(){
		return Messages.get(this, "stats_desc");
	}
	
	@Override
	public boolean isIdentified() {
		return super.isIdentified() && curChargeKnown;
	}
	
	@Override
	public String status() {
		if (levelKnown) {
			//o grau dá cargas a mais: enquanto ele está oculto, o total não aparece
			return (curChargeKnown ? curCharges : "?") + "/" + (com.qsr.customspd.james.Rarity.hidden(this) ? "?" : maxCharges);
		} else {
			return null;
		}
	}
	
	@Override
	public int level() {
		if (!cursed && curseInfusionBonus){
			curseInfusionBonus = false;
			updateLevel();
		}
		int level = super.level();
		if (curseInfusionBonus) level += 1 + level/6;
		level += resinBonus;
		return level;
	}
	
	@Override
	public Item upgrade() {

		super.upgrade();

		if (Random.Int(3) == 0) {
			cursed = false;
		}

		if (resinBonus > 0){
			resinBonus--;
		}

		updateLevel();
		curCharges = Math.min( curCharges + 1, maxCharges );
		updateQuickslot();
		
		return this;
	}
	
	@Override
	public Item degrade() {
		super.degrade();
		
		updateLevel();
		updateQuickslot();
		
		return this;
	}

	@Override
	public int buffedLvl() {
		int lvl = super.buffedLvl();

		if (charger != null && charger.target != null) {
			if (charger.target.buff(WildMagic.WildMagicTracker.class) != null){
				int bonus = 4 + ((Hero)charger.target).pointsInTalent(Talent.WILD_POWER);
				if (Random.Int(2) == 0) bonus++;
				bonus /= 2; // +2/+2.5/+3/+3.5/+4 at 0/1/2/3/4 talent points

				int maxBonusLevel = 3 + ((Hero)charger.target).pointsInTalent(Talent.WILD_POWER);
				if (lvl < maxBonusLevel) {
					lvl = Math.min(lvl + bonus, maxBonusLevel);
				}
			}

			ScrollEmpower empower = charger.target.buff(ScrollEmpower.class);
			if (empower != null){
				lvl += empower.levels();
			}

			//Mago, Poder Desesperado: a última carga sai mais forte
			if (curCharges == 1 && charger.target instanceof Hero){
				lvl += ((Hero) charger.target).pointsInTalent(Talent.DESPERATE_POWER);
			}

			WandOfMagicMissile.MagicCharge buff = charger.target.buff(WandOfMagicMissile.MagicCharge.class);
			if (buff != null && buff.level() > lvl){
				return buff.level();
			}
		}
		return lvl;
	}

	public void updateLevel() {
		maxCharges = Math.min( initialCharges() + level(), 10 ) + rarity;
		curCharges = Math.min( curCharges, maxCharges );
	}
	
	protected int initialCharges() {
		return 2;
	}

	protected int chargesPerCast() {
		return 1;
	}
	
	public void fx(Ballistica bolt, Callback callback) {
		MagicMissile.boltFromChar( curUser.sprite.parent,
				MagicMissile.MAGIC_MISSILE,
				curUser.sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
	}

	public void staffFx( MagesStaff.StaffParticle particle ){
		particle.color(0xFFFFFF); particle.am = 0.3f;
		particle.setLifespan( 1f);
		particle.speed.polar( Random.Float(PointF.PI2), 2f );
		particle.setSize( 1f, 2f );
		particle.radiateXY(0.5f);
	}

	/** cargas do especial do cajado neste disparo (0 = disparo normal) */
	public int specialCost = 0;

	public void wandUsed() {
		if (!isIdentified() || com.qsr.customspd.james.Rarity.hidden(this)) {
			float uses = Math.min( availableUsesToID, Talent.itemIDSpeedFactor(Dungeon.hero, this) );
			availableUsesToID -= uses;
			usesLeftToID -= uses;
			if ((usesLeftToID <= 0 || Dungeon.hero.pointsInTalent(Talent.SCHOLARS_INTUITION) == 2) && !com.qsr.customspd.items.trinkets.ShardOfOblivion.passiveIDDisabled()) {
				identify();
				GLog.p( Messages.get(Wand.class, "identify") );
				Badges.validateItemLevelAquired( this );
			}
		}

		//inside staff
		if (charger != null && charger.target == Dungeon.hero && !Dungeon.hero.belongings.contains(this)){
			if (Dungeon.hero.hasTalent(Talent.EXCESS_CHARGE) && curCharges >= maxCharges){
				Buff.affect(Dungeon.hero, Barrier.class).setShield(Math.round(buffedLvl()*0.67f*Dungeon.hero.pointsInTalent(Talent.EXCESS_CHARGE)));
			}
		}
		
		if (!com.qsr.customspd.james.Cheats.charges() && !com.qsr.customspd.james.Rarity.proc(this)) {
			curCharges -= cursed ? 1 : com.qsr.customspd.items.rings.RingOfSorcery.cost(curUser, specialCost > 0 ? specialCost : chargesPerCast());
		}

		specialCost = 0;
		curCharges = Math.max(0, curCharges);

		//remove magic charge at a higher priority, if we are benefiting from it are and not the
		//wand that just applied it
		WandOfMagicMissile.MagicCharge buff = curUser.buff(WandOfMagicMissile.MagicCharge.class);
		if (buff != null
				&& buff.wandJustApplied() != this
				&& buff.level() == buffedLvl()
				&& buffedLvl() > super.buffedLvl()){
			buff.detach();
		} else {
			ScrollEmpower empower = curUser.buff(ScrollEmpower.class);
			if (empower != null){
				empower.use();
			}
		}

		//If hero owns wand but it isn't in belongings it must be in the staff
		if (Dungeon.hero.hasTalent(Talent.EMPOWERED_STRIKE)
				&& charger != null && charger.target == Dungeon.hero
				&& !Dungeon.hero.belongings.contains(this)){

			Buff.prolong(Dungeon.hero, Talent.EmpoweredStrikeTracker.class, 10f);

		}
		Invisibility.dispel();
		updateQuickslot();

		curUser.spendAndNext( TIME_TO_ZAP );
	}
	
	@Override
	public Item random() {
		//o grau de nascença conta como presente: não rende fragmentos na Bancada
		rarity = giftRarity = com.qsr.customspd.james.Rarity.roll();
		curCharges += rarity;

		//+0: 66.67% (2/3)
		//+1: 26.67% (4/15)
		//+2: 6.67%  (1/15)
		int n = 0;
		if (Random.Int(3) == 0) {
			n++;
			if (Random.Int(5) == 0){
				n++;
			}
		}
		level(n);
		curCharges += n;
		
		//30% chance to be cursed
		if (Random.Float() < 0.3f) {
			cursed = true;
		}

		return this;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (resinBonus == 0) return com.qsr.customspd.james.Rarity.glow(this);

		return new ItemSprite.Glowing(0xFFFFFF, 1f/(float)resinBonus);
	}

	@Override
	public int value() {
		int price = 75;
		if (cursed && cursedKnown) {
			price /= 2;
		}
		if (levelKnown) {
			if (level() > 0) {
				price *= (level() + 1);
			} else if (level() < 0) {
				price /= (1 - level());
			}
		}
		if (price < 1) {
			price = 1;
		}
		return price;
	}
	
	public boolean readyToIdentify(){
		return !isIdentified() && usesLeftToID <= 0;
	}

	private static final String USES_LEFT_TO_ID     = "uses_left_to_id";
	private static final String AVAILABLE_USES      = "available_uses";
	private static final String CUR_CHARGES         = "curCharges";
	private static final String CUR_CHARGE_KNOWN    = "curChargeKnown";
	private static final String PARTIALCHARGE       = "partialCharge";
	private static final String CURSE_INFUSION_BONUS= "curse_infusion_bonus";
	private static final String RESIN_BONUS         = "resin_bonus";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( USES_LEFT_TO_ID, usesLeftToID );
		bundle.put( AVAILABLE_USES, availableUsesToID );
		bundle.put( CUR_CHARGES, curCharges );
		bundle.put( CUR_CHARGE_KNOWN, curChargeKnown );
		bundle.put( PARTIALCHARGE , partialCharge );
		bundle.put( CURSE_INFUSION_BONUS, curseInfusionBonus );
		bundle.put( RESIN_BONUS, resinBonus );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		updateLevel();
		usesLeftToID = bundle.getInt( USES_LEFT_TO_ID );
		availableUsesToID = bundle.getInt( AVAILABLE_USES );
		curseInfusionBonus = bundle.getBoolean(CURSE_INFUSION_BONUS);
		resinBonus = bundle.getInt(RESIN_BONUS);

		updateLevel();

		curCharges = bundle.getInt( CUR_CHARGES );
		curChargeKnown = bundle.getBoolean( CUR_CHARGE_KNOWN );
		partialCharge = bundle.getFloat( PARTIALCHARGE );
	}
	
	@Override
	public void reset() {
		super.reset();
		usesLeftToID = USES_TO_ID;
		availableUsesToID = USES_TO_ID;
	}

	public int collisionProperties(int target){
		if (cursed)     return Ballistica.MAGIC_BOLT;
		//James: mirar no chão para o disparo na casa escolhida (inimigo ou parede antes ainda param)
		if (collisionProperties == Ballistica.MAGIC_BOLT) return Ballistica.MAGIC_BOLT | Ballistica.STOP_TARGET;
		return collisionProperties;
	}

	public static class PlaceHolder extends Wand {

		{
			image = GeneralAsset.WAND_HOLDER;
		}

		@Override
		public boolean isSimilar(Item item) {
			return item instanceof Wand;
		}

		@Override
		public void onZap(Ballistica attack) {}
		public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {}

		@Override
		public String info() {
			return "";
		}
	}
	
	/** modo do disparo: -1 pergunta (janelinha), 0 normal, 1 especial, 2 extra. O teste automático força o modo. */
	public static int forcedMode = -1;

	/** dispara de verdade, já com o modo escolhido */
	private static void fire(final Wand curWand, final Ballistica shot, final int target, final int cell, int mode) {
		final int special = mode == 1 ? com.qsr.customspd.james.StaffSpecial.cost(curWand) : 0;
		final int extra = mode == 2 ? com.qsr.customspd.james.StaffSpecial.extraCost(curWand) : 0;
		curUser.sprite.zap(cell);

		//attempts to target the cell aimed at if something is there, otherwise targets the collision pos.
		if (Actor.findChar(target) != null)
			QuickSlotButton.target(Actor.findChar(target));
		else
			QuickSlotButton.target(Actor.findChar(cell));
		
		if (special > 0 || extra > 0 ? com.qsr.customspd.james.StaffSpecial.canZap(curWand, curUser)
				: curWand.tryToZap(curUser, target)) {
			
			curUser.busy();

			//backup barrier logic
			//This triggers before the wand zap, mostly so the barrier helps vs skeletons
			if (curUser.hasTalent(Talent.BACKUP_BARRIER)
					&& curWand.curCharges == curWand.chargesPerCast()
					&& curWand.charger != null && curWand.charger.target == curUser){

				//regular. If hero owns wand but it isn't in belongings it must be in the staff
				if (curUser.heroClass.base() == HeroClass.MAGE && !curUser.belongings.contains(curWand)){
					//grants 3/5 shielding
					Buff.affect(Dungeon.hero, Barrier.class).setShield(1 + 2 * Dungeon.hero.pointsInTalent(Talent.BACKUP_BARRIER));

				//metamorphed. Triggers if wand is highest level hero has
				} else if (curUser.heroClass.base() != HeroClass.MAGE) {
					boolean highest = true;
					for (Item i : curUser.belongings.getAllItems(Wand.class)){
						if (i.level() > curWand.level()){
							highest = false;
						}
					}
					if (highest){
						//grants 3/5 shielding
						Buff.affect(Dungeon.hero, Barrier.class).setShield(1 + 2 * Dungeon.hero.pointsInTalent(Talent.BACKUP_BARRIER));
					}
				}
			}
			
			if (curWand.cursed){
				if (!curWand.cursedKnown){
					GLog.n(Messages.get(Wand.class, "curse_discover", curWand.name()));
				}
				CursedWand.cursedZap(curWand,
						curUser,
						new Ballistica(curUser.pos, target, Ballistica.MAGIC_BOLT),
						new Callback() {
							@Override
							public void call() {
								curWand.wandUsed();
							}
						});
			} else if (special > 0) {
				curWand.specialCost = special;
				com.qsr.customspd.james.StaffSpecial.cast(curWand, target, special, new Callback() {
					public void call() {
						curWand.wandUsed();
					}
				});
			} else if (extra > 0) {
				//ataque que muda o ambiente: carga longa com o anel colorido e depois o tiro
				curWand.specialCost = extra;
				com.qsr.customspd.james.StaffSpecial.chargeExtra(curWand, target, new Callback() {
					public void call() {
						com.qsr.customspd.james.StaffSpecial.extraShot = true;
						curWand.fx(shot, new Callback() {
							public void call() {
								try {
									curWand.onZap(shot);
								} finally {
									com.qsr.customspd.james.StaffSpecial.extraShot = false;
								}
								curWand.wandUsed();
							}
						});
					}
				});
			} else {
				com.qsr.customspd.james.StaffSpecial.swing(curWand, curUser, cell);
				curWand.fx(shot, new Callback() {
					public void call() {
						curWand.onZap(shot);
						curWand.wandUsed();
					}
				});
			}
			curWand.cursedKnown = true;
			
		}
	}

	/** dispara num modo escolhido (prévia do ataque de 10 cargas) */
	public static void zapMode(Hero user, Wand wand, int target, int mode) {
		int old = forcedMode;
		forcedMode = mode;
		try {
			curUser = user;
			curItem = wand;
			zapper.onSelect(target);
		} finally {
			forcedMode = old;
		}
	}

	/** dispara perguntando o modo, como o jogador faz (prévia da janelinha de escolha) */
	public static void zapAsk(Hero user, Wand wand, int target) {
		curUser = user;
		curItem = wand;
		zapper.onSelect(target);
	}

	/** dispara como o jogador faria (teste automático e vitrine) */
	public static void zapFor(Hero user, Wand wand, int target) {
		curUser = user;
		curItem = wand;
		int old = forcedMode;
		if (forcedMode < 0) forcedMode = 1;
		try {
			zapper.onSelect(target);
		} finally {
			forcedMode = old;
		}
	}

	protected static CellSelector.Listener zapper = new  CellSelector.Listener() {
		
		@Override
		public void onSelect( Integer target ) {
			
			if (target != null) {
				
				//FIXME this safety check shouldn't be necessary
				//it would be better to eliminate the curItem static variable.
				final Wand curWand;
				if (curItem instanceof Wand) {
					curWand = (Wand) Wand.curItem;
				} else {
					return;
				}

				final Ballistica shot = new Ballistica( curUser.pos, target, curWand.collisionProperties(target));
				int cell = shot.collisionPos;
				
				if (target == curUser.pos || cell == curUser.pos) {
					if (target == curUser.pos && curUser.hasTalent(Talent.SHIELD_BATTERY)){

						if (curUser.buff(MagicImmune.class) != null){
							GLog.w( Messages.get(Wand.class, "no_magic") );
							return;
						}

						float shield = curUser.HT * (0.04f*curWand.curCharges);
						if (curUser.pointsInTalent(Talent.SHIELD_BATTERY) == 2) shield *= 1.5f;
						Buff.affect(curUser, Barrier.class).setShield(Math.round(shield));
						if (!com.qsr.customspd.james.Cheats.charges()) curWand.curCharges = 0;
						curUser.sprite.operate(curUser.pos);
						Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
						ScrollOfRecharging.charge(curUser);
						updateQuickslot();
						curUser.spendAndNext(Actor.TICK);
						return;
					}
					GLog.i( Messages.get(Wand.class, "self_target") );
					return;
				}

				final int special = com.qsr.customspd.james.StaffSpecial.cost(curWand);
				final int extra = com.qsr.customspd.james.StaffSpecial.extraCost(curWand);
				int mode = forcedMode;
				//a janelinha só aparece quando há a opção extra (carga para mudar o ambiente);
				//sem ela, o especial dispara sozinho quando dá, como antes
				if (mode < 0 && extra == 0) mode = special > 0 ? 1 : 0;
				if (mode < 0) {
					//como o Livro Instável: escolhe entre o tiro normal, o especial e o extra
					final java.util.ArrayList<Integer> modes = new java.util.ArrayList<>();
					java.util.ArrayList<String> labels = new java.util.ArrayList<>();
					modes.add(0);
					labels.add(Tr.t("Regular shot (") + curWand.chargesPerCast() + (curWand.chargesPerCast() == 1 ? Tr.t(" charge)") : Tr.t(" charges)")));
					if (special > 0) {
						modes.add(1);
						labels.add(Tr.t("Special (") + special + Tr.t(" charges)"));
					}
					if (extra > 0) {
						modes.add(2);
						labels.add(com.qsr.customspd.james.StaffSpecial.extraName(curWand) + " (" + extra + Tr.t(" charges)"));
					}
					GameScene.show(new WndOptions(new ItemSprite(curWand), curWand.name(),
							Tr.t("How do you want to fire?"), labels.toArray(new String[0])) {
						@Override
						protected void onSelect(int index) {
							fire(curWand, shot, target, cell, modes.get(index));
						}
					});
					return;
				}
				//modo forçado sem cargas ou nível para ele: tiro normal
				if ((mode == 1 && special == 0) || (mode == 2 && extra == 0)) mode = 0;
				fire(curWand, shot, target, cell, mode);
				
			}
		}
		
		@Override
		public String prompt() {
			return Messages.get(Wand.class, "prompt");
		}
	};
	
	public class Charger extends Buff {
		
		private static final float BASE_CHARGE_DELAY = 10f;
		private static final float SCALING_CHARGE_ADDITION = 40f;
		private static final float NORMAL_SCALE_FACTOR = 0.875f;

		private static final float CHARGE_BUFF_BONUS = 0.25f;

		float scalingFactor = NORMAL_SCALE_FACTOR;

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )) {
				//if we're loading in and the hero has partially spent a turn, delay for 1 turn
				if (target instanceof Hero && Dungeon.hero == null && cooldown() == 0 && target.cooldown() > 0) {
					spend(TICK);
				}
				return true;
			}
			return false;
		}
		
		@Override
		public boolean act() {
			if (curCharges < maxCharges && target.buff(MagicImmune.class) == null)
				recharge();
			
			while (partialCharge >= 1 && curCharges < maxCharges) {
				partialCharge--;
				curCharges++;
				updateQuickslot();
			}
			
			if (curCharges == maxCharges){
				partialCharge = 0;
			}
			
			spend( TICK );
			
			return true;
		}

		private void recharge(){
			int missingCharges = maxCharges - curCharges;
			missingCharges = Math.max(0, missingCharges);

			float turnsToCharge = (float) (BASE_CHARGE_DELAY
					+ (SCALING_CHARGE_ADDITION * Math.pow(scalingFactor, missingCharges)));

			LockedFloor lock = target.buff(LockedFloor.class);
			if (lock == null || lock.regenOn())
				partialCharge += (1f/turnsToCharge) * RingOfEnergy.wandChargeMultiplier(target);

			for (Recharging bonus : target.buffs(Recharging.class)){
				if (bonus != null && bonus.remainder() > 0f) {
					partialCharge += CHARGE_BUFF_BONUS * bonus.remainder();
				}
			}
		}
		
		public Wand wand(){
			return Wand.this;
		}

		public void gainCharge(float charge){
			if (curCharges < maxCharges) {
				partialCharge += charge;
				while (partialCharge >= 1f) {
					curCharges++;
					partialCharge--;
				}
				curCharges = Math.min(curCharges, maxCharges);
				updateQuickslot();
			}
		}

		private void setScaleFactor(float value){
			this.scalingFactor = value;
		}
	}

	@Override
	public com.watabou.noosa.particles.Emitter emitter() {
		//varinhas animadas no inventário: cada uma com o efeito da sua magia
		return com.qsr.customspd.james.ItemFx.wand(this);
	}
}
