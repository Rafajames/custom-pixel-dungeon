package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.effects.CellEmitter;
import com.qsr.customspd.effects.particles.LeafParticle;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.stones.Runestone;
import com.qsr.customspd.items.weapon.Weapon;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.levels.Terrain;
import com.qsr.customspd.levels.traps.Trap;
import com.qsr.customspd.utils.GLog;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.ui.Window;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Estilingue, a arma do Druida (desenho aprovado por James em 20/12: galho em Y, cipó no lugar do
 * elástico e bolsinha de couro). Atira pedrinhas sem gastar munição, como o tiro comum do arco.
 * Diferente da varinha, o alcance é curto e cresce com a força (James 19/12): 5 casas com 10 de
 * força, uma casa a mais por ponto de força, até 10 casas com 15 ou mais.
 * A Druida também atira sementes e pedras rúnicas (Bolsa de Sementes): o efeito sai na hora onde caem.
 * Para ela, tocar no estilingue abre o menuzinho da munição (WndSlingshot).
 */
public class Slingshot extends Weapon {

	public static final String AC_SHOOT = "SHOOT";
	public static final String AC_SEED = "SEED";
	public static final String AC_POWERS = "POWERS";
	/** "Atirar" no menu da própria semente: sai pelo estilingue */
	public static final String AC_SLING = "SLING";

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
		String n = Tr.t("Slingshot");
		return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name(n) : n;
	}

	@Override
	public String desc() {
		String d = Tr.t("A forked branch with a vine for elastic and a small leather pouch. Shoots pebbles without using ammunition. Its range is short and grows with strength: 5 tiles at 10 strength, up to 10 tiles at 15 or more.");
		if (Dungeon.hero != null) d += Tr.t(" It now reaches _") + range(Dungeon.hero) + Tr.t(" tiles_.");
		d += Tr.t("\n\nThe slingshot adds force: a pebble, seed or runestone shot with it hits three times as hard as a stone thrown by hand, and more with each point of strength above 10.");
		if (Dungeon.hero != null) d += Tr.t(" Now: _x") + num(force(Dungeon.hero)) + "_.";
		return d;
	}

	/** Druida: tocar no estilingue abre o menuzinho dele (pedrinha, sementes e pedras rúnicas);
	 *  quem não é Druida só atira a pedrinha, direto no alvo */
	@Override
	public String defaultAction() {
		boolean druid = Druid.is(Dungeon.hero);
		usesTargeting = !druid;
		return druid ? AC_SEED : AC_SHOOT;
	}

	private static String num(float f) {
		return String.format(java.util.Locale.ROOT, "%.1f", f).replace('.', ',');
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_SEED.equals(action)) return Tr.t("AMMO");
		if (AC_POWERS.equals(action)) return Tr.t("POWERS");
		return AC_SHOOT.equals(action) ? Tr.t("SHOOT") : super.actionName(action, hero);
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
		//Metamorfa: como animal, nada de estilingue (o menu dos poderes continua, para trocar de animal)
		if ((action.equals(AC_SHOOT) || action.equals(AC_SEED)) && MetaForm.blocks(hero)) return;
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

	/** a base é a pedra de arremesso jogada com a mão (2 a 5), que cresce com o nível do herói e as melhorias */
	@Override
	public int min(int lvl) {
		int dmg = 2 + heroLevel() / 6 + Math.max(0, lvl);
		return Math.max(0, Rarity.apply(this, dmg));
	}

	@Override
	public int max(int lvl) {
		int dmg = 5 + heroLevel() / 3 + 2 * Math.max(0, lvl);
		return Math.max(0, Rarity.apply(this, dmg));
	}

	/** James 22/12: o estilingue dá força ao que atira. Pedrinha, semente e pedra rúnica batem o triplo da pedra
	 *  jogada com a mão (com a mão a semente e a pedra rúnica nem machucam): x3 com 10 de força, +0,2 por ponto acima */
	public static float force(Hero hero) {
		return 3f + 0.2f * Math.max(0, hero == null ? 0 : hero.STR() - 10);
	}

	/** um tiro: a base (pedra jogada com a mão, com nível, melhorias e grau) vezes a força, mais a força de sobra */
	@Override
	public int damageRoll(Char owner) {
		int damage = augment.damageFactor(super.damageRoll(owner));
		if (owner instanceof Hero) {
			Hero hero = (Hero) owner;
			//a força de sobra conta como na pedra jogada (1 a menos de exigência) e também é triplicada
			int exStr = hero.STR() - (STRReq() - 1);
			if (exStr > 0) damage += Random.IntRange(0, exStr);
			damage = Math.round(damage * force(hero));
		}
		return damage;
	}

	/** a semente ou a pedra rúnica acerta quem está na casa com a força do estilingue; diz se o alvo segue vivo */
	public static boolean impact(int cell) {
		Char ch = Actor.findChar(cell);
		if (ch == null || ch == curUser || ch.alignment != Char.Alignment.ENEMY || !(curUser instanceof Hero)) return true;
		Slingshot sling = ((Hero) curUser).belongings.getItem(Slingshot.class);
		if (sling == null) return true;
		ch.damage(Math.max(1, sling.damageRoll(curUser) - ch.drRoll()), curUser);
		if (ch.sprite != null) ch.sprite.flash();
		Sample.INSTANCE.play(Assets.Sounds.HIT, 1, Random.Float(0.9f, 1.1f));
		return ch.isAlive();
	}

	@Override
	public int targetingPos(Hero user, int dst) {
		return new Pebble().targetingPos(user, dst);
	}

	/** tamanho do que o estilingue atira, em voo (James 21/12: tudo do tamanho da semente) */
	public static final float SHOT_SCALE = 0.55f;
	public static boolean small(Item item) {
		return item instanceof Pebble || item instanceof SeedShot || item instanceof RuneShot;
	}

	/** menu dos poderes da Druida; o botão de cima atira semente ou pedra rúnica */
	public Window powersWindow(final Hero hero) {
		return new WndPowers(this, hero, new WndPowers.Top() {
			@Override public String label() { return Tr.t("Choose the ammo"); }
			@Override public void run(Hero h) { Druid.pickAmmo(h); }
		});
	}

	/** Druida: atira uma semente ou pedra rúnica, cortada no alcance do estilingue */
	public void shootAmmo(Hero hero, Item ammo, int target) {
		int cell = new Pebble().throwPos(hero, target);
		if (ammo instanceof Runestone) {
			Item one = ammo.detach(hero.belongings.backpack);
			if (one instanceof Runestone) new RuneShot((Runestone) one).cast(hero, cell);
		} else if (ammo instanceof Plant.Seed) {
			//Semente Dupla: às vezes a semente volta para a bolsa (sai uma cópia, a da bolsa fica)
			Item one = DruidTalents.keepSeed(hero) ? Reflection.newInstance(ammo.getClass())
					: ammo.detach(hero.belongings.backpack);
			if (one instanceof Plant.Seed) new SeedShot((Plant.Seed) one).cast(hero, cell);
		}
	}

	/** James 22/12: a pedrinha ou a semente que cai no chão dispara a armadilha dali, até a escondida (a pedra
	 *  rúnica já fazia isso sozinha). Se alguém está na casa, o tiro acerta a pessoa e a armadilha fica. */
	public static void hitTrap(int cell) {
		Trap trap = Dungeon.level.traps.get(cell);
		if (trap == null || !trap.active || Actor.findChar(cell) != null) return;
		if (Dungeon.level.map[cell] == Terrain.SECRET_TRAP) GLog.i(Tr.t("A hidden trap went off!"));
		trap.trigger();
	}

	/** a semente em voo: ao cair, a planta age na hora (não fica plantada esperando alguém pisar) */
	public static class SeedShot extends Item {

		private Plant.Seed seed;

		public SeedShot() {}

		public SeedShot(Plant.Seed seed) {
			this.seed = seed;
		}

		@Override
		public Asset image() {
			return seed != null ? seed.image() : super.image();
		}

		@Override
		public String name() {
			return seed != null ? seed.name() : Tr.t("seed");
		}

		@Override
		public void onThrow(int cell) {
			if (seed == null) return;
			hitTrap(cell);
			//James 22/12: com a mão a semente não machuca; pelo estilingue ela bate o triplo da pedra jogada com a mão
			if (!impact(cell)) return;
			Plant plant = seed.couch(cell, Dungeon.level);
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(LeafParticle.GENERAL, 6);
			DruidTalents.beforeSeed(cell);
			plant.activate(Actor.findChar(cell));
			DruidTalents.afterSeed(cell);
		}
	}

	/** a pedra rúnica em voo: acerta quem está na casa com a força do estilingue e depois faz o efeito dela */
	public static class RuneShot extends Item {

		private Runestone stone;

		public RuneShot() {}

		public RuneShot(Runestone stone) {
			this.stone = stone;
		}

		@Override
		public Asset image() {
			return stone != null ? stone.image() : super.image();
		}

		@Override
		public String name() {
			return stone != null ? stone.name() : Tr.t("runestone");
		}

		@Override
		public void onThrow(int cell) {
			if (stone == null) return;
			impact(cell);
			stone.land(cell);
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
			return Tr.t("pebble");
		}

		@Override
		public String desc() {
			return Tr.t("A pebble shot from the slingshot.");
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
			if (attacker instanceof Hero) DruidTalents.onPebbleHit((Hero) attacker);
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
		public void onThrow(int cell) {
			//a pedrinha não fica no chão: o estilingue não gasta munição
			Char enemy = Actor.findChar(cell);
			if (enemy == null || enemy == curUser) {
				parent = null;
				hitTrap(cell);
			} else {
				boolean unaware = DruidTalents.unaware(curUser, enemy);
				boolean hit = curUser.shoot(enemy, this);
				DruidTalents.afterPebble(enemy, hit, unaware);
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
			return Tr.t("Choose where to shoot");
		}
	};
}
