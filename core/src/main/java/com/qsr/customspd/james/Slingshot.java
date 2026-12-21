package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Barkskin;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.stones.Runestone;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.sprites.MissileSprite;
import com.qsr.customspd.ui.Window;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Estilingue, a arma do Druida (desenho aprovado por James em 20/12: galho em Y, cipó no lugar do
 * elástico e bolsinha de couro). Atira pedrinhas sem gastar munição, como o tiro comum do arco.
 * Diferente da varinha, o alcance é curto e cresce com a força (James 19/12): 5 casas com 10 de
 * força, uma casa a mais por ponto de força, até 10 casas com 15 ou mais.
 * A Druida também atira sementes e pedras rúnicas (Bolsa de Sementes): o efeito sai na hora onde caem.
 */
public class Slingshot extends Weapon {

	public static final String AC_SHOOT = "SHOOT";
	public static final String AC_SEED = "SEED";
	public static final String AC_POWERS = "POWERS";

	public static final int BASE_RANGE = 5;
	public static final int MAX_RANGE = 10;

	{
		image = GeneralAsset.JAMES_SLINGSHOT;

		defaultAction = AC_SHOOT;
		usesTargeting = true;

		bones = false;
	}

	/** alcance em casas: 5 com 10 de força, até 10 com 15 de força ou mais */
	public static int range(Hero hero) {
		int extra = hero == null ? 0 : hero.STR() - 10;
		return Math.min(MAX_RANGE, BASE_RANGE + Math.max(0, extra));
	}

	@Override
	public String name() {
		String n = "Estilingue";
		return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name(n) : n;
	}

	@Override
	public String desc() {
		String d = "Um galho em forquilha, com um cipó no lugar do elástico e uma bolsinha de couro. "
				+ "Atira pedrinhas sem gastar munição. O alcance é curto e cresce com a força: "
				+ "5 casas com 10 de força, até 10 casas com 15 ou mais.";
		if (Dungeon.hero != null) d += " Agora ele alcança _" + range(Dungeon.hero) + " casas_.";
		return d;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_SEED.equals(action)) return "SEMENTE";
		if (AC_POWERS.equals(action)) return "PODERES";
		return AC_SHOOT.equals(action) ? "ATIRAR" : super.actionName(action, hero);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		//como o arco: atira da mochila, não vai para a mão
		actions.remove(AC_EQUIP);
		actions.add(AC_SHOOT);
		//Druida: sementes e pedras rúnicas, e o menu dos poderes (ela não tem tesouro)
		if (Druid.is(hero)) {
			actions.add(AC_SEED);
			actions.add(AC_POWERS);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_SHOOT)) {
			curUser = hero;
			curItem = this;
			GameScene.selectCell(shooter);
		} else if (action.equals(AC_SEED)) {
			Druid.pickAmmo(hero);
		} else if (action.equals(AC_POWERS)) {
			GameScene.show(powersWindow(hero));
		}
	}

	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl); //tier 1
	}

	private static int heroLevel() {
		return Dungeon.hero == null ? 1 : Dungeon.hero.lvl;
	}

	/** mais fraco que o arco: é um tiro curto e de pedra */
	@Override
	public int min(int lvl) {
		int dmg = 1 + heroLevel() / 6 + Math.max(0, lvl);
		return Math.max(0, Rarity.apply(this, dmg));
	}

	@Override
	public int max(int lvl) {
		int dmg = 4 + heroLevel() / 3 + 2 * Math.max(0, lvl);
		return Math.max(0, Rarity.apply(this, dmg));
	}

	@Override
	public int damageRoll(Char owner) {
		int damage = augment.damageFactor(super.damageRoll(owner));
		if (owner instanceof Hero) {
			int exStr = ((Hero) owner).STR() - STRReq();
			if (exStr > 0) damage += Random.IntRange(0, exStr);
		}
		return damage;
	}

	@Override
	public int targetingPos(Hero user, int dst) {
		return new Pebble().targetingPos(user, dst);
	}

	/** menu dos poderes da Druida; o botão de cima atira semente ou pedra rúnica */
	public Window powersWindow(final Hero hero) {
		return new WndPowers(this, hero, new WndPowers.Top() {
			@Override public String label() { return "Atirar semente ou runa"; }
			@Override public void run(Hero h) { Druid.pickAmmo(h); }
		});
	}

	/** Druida: atira uma semente ou pedra rúnica, cortada no alcance do estilingue */
	public void shootAmmo(Hero hero, Item ammo, int target) {
		int cell = new Pebble().throwPos(hero, target);
		if (ammo instanceof Runestone) {
			ammo.cast(hero, cell);
		} else if (ammo instanceof Plant.Seed) {
			Item one = ammo.detach(hero.belongings.backpack);
			if (one instanceof Plant.Seed) new SeedShot((Plant.Seed) one).cast(hero, cell);
		}
	}

	/** a semente em voo: ao cair, a planta age na hora (não fica plantada esperando alguém pisar) */
	public static class SeedShot extends Item {

		private Plant.Seed seed;

		public SeedShot() {}

		SeedShot(Plant.Seed seed) {
			this.seed = seed;
		}

		@Override
		public Asset image() {
			return seed != null ? seed.image() : super.image();
		}

		@Override
		public String name() {
			return seed != null ? seed.name() : "semente";
		}

		/** James (21/12): a semente em voo é menor que o desenho do item */
		@Override
		public void cast(final Hero user, final int dst) {
			final int cell = throwPos(user, dst);
			final float delay = castDelay(user, dst);
			user.sprite.zap(cell);
			user.busy();
			throwSound();
			final MissileSprite ms = (MissileSprite) user.sprite.parent.recycle(MissileSprite.class);
			ms.reset(user.sprite, cell, this, new com.watabou.utils.Callback() {
				@Override public void call() {
					ms.scale.set(1f);
					curUser = user;
					onThrow(cell);
					user.spendAndNext(delay);
				}
			});
			ms.scale.set(0.55f);
		}

		@Override
		protected void onThrow(int cell) {
			if (seed == null) return;
			Plant plant = seed.couch(cell, Dungeon.level);
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(LeafParticle.GENERAL, 6);
			if (Dungeon.level.heroFOV[cell] && Dungeon.hero.hasTalent(Talent.NATURES_AID)) {
				Buff.affect(Dungeon.hero, Barkskin.class).set(2, 1 + 2 * Dungeon.hero.pointsInTalent(Talent.NATURES_AID));
			}
			plant.activate(Actor.findChar(cell));
		}
	}

	/** a pedrinha que o estilingue atira (a pedra de arremesso do jogo, em outra cor) */
	public class Pebble extends MissileWeapon {

		{
			image = GeneralAsset.JAMES_PEBBLE;
			hitSound = Assets.Sounds.HIT;
			hitSoundPitch = 1.1f;
		}

		@Override
		public String name() {
			return "pedrinha";
		}

		@Override
		public String desc() {
			return "Uma pedrinha atirada pelo estilingue.";
		}

		/** corta o tiro no alcance do estilingue: a pedrinha cai antes se o alvo estiver longe */
		@Override
		public int throwPos(Hero user, int dst) {
			int full = super.throwPos(user, dst);
			int r = range(user);
			if (Dungeon.level.distance(user.pos, full) <= r) return full;
			Ballistica path = new Ballistica(user.pos, full, Ballistica.STOP_TARGET);
			int last = user.pos;
			for (int cell : path.path) {
				if (cell == user.pos) continue;
				if (Dungeon.level.distance(user.pos, cell) > r) break;
				last = cell;
				if (cell == full) break;
			}
			return last;
		}

		@Override
		public int damageRoll(Char owner) {
			return Slingshot.this.damageRoll(owner);
		}

		@Override
		public boolean hasEnchant(Class<? extends Enchantment> type, Char owner) {
			return Slingshot.this.hasEnchant(type, owner);
		}

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			return Slingshot.this.proc(attacker, defender, damage);
		}

		@Override
		public float delayFactor(Char user) {
			return Slingshot.this.delayFactor(user);
		}

		@Override
		public int STRReq(int lvl) {
			return Slingshot.this.STRReq();
		}

		@Override
		protected void onThrow(int cell) {
			//a pedrinha não fica no chão: o estilingue não gasta munição
			Char enemy = Actor.findChar(cell);
			if (enemy == null || enemy == curUser) {
				parent = null;
			} else {
				curUser.shoot(enemy, this);
			}
		}
	}

	private final CellSelector.Listener shooter = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer target) {
			if (target != null) new Pebble().cast(curUser, target);
		}

		@Override
		public String prompt() {
			return "Escolha onde atirar";
		}
	};
}
