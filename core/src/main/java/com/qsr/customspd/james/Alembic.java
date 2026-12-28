package com.qsr.customspd.james;

import com.qsr.customspd.Assets;
import com.qsr.customspd.Dungeon;
import com.qsr.customspd.actors.Actor;
import com.qsr.customspd.actors.Char;
import com.qsr.customspd.actors.buffs.Buff;
import com.qsr.customspd.actors.buffs.Ooze;
import com.qsr.customspd.actors.hero.Hero;
import com.qsr.customspd.actors.hero.Talent;
import com.qsr.customspd.assets.Asset;
import com.qsr.customspd.assets.GeneralAsset;
import com.qsr.customspd.items.Item;
import com.qsr.customspd.items.potions.Potion;
import com.qsr.customspd.items.potions.PotionOfHealing;
import com.qsr.customspd.items.weapon.missiles.MissileWeapon;
import com.qsr.customspd.mechanics.Ballistica;
import com.qsr.customspd.messages.Tr;
import com.qsr.customspd.plants.Plant;
import com.qsr.customspd.scenes.CellSelector;
import com.qsr.customspd.scenes.GameScene;
import com.qsr.customspd.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Alambique de bolso do Alquimista: faz poções em qualquer lugar. Cada inimigo morto dá essência; com ela sai um frasco
 * de uma poção que ele já conhece. Duas sementes iguais viram a poção delas. O frasco surpresa (Acid, WildFlask) é o ataque comum e não acaba.
 * Pergaminho de Melhoria no alambique fortalece todos os frascos.
 */
public class Alembic extends Item {

	public static final String AC_OPEN = "OPEN";
	public static final String AC_ACID = "ACID";

	public static final int MAX = 120, PER_KILL = 12, COST = 20, CAPACITY = 6, RANGE = 7;

	/** James (28/12): o frasco surpresa não é infinito; recria-se com essência */
	public static final int MAX_WILD = 6, WILD_COST = 5, START_WILD = 5;

	public int essence = 40;
	private int wild = START_WILD;
	private final int[] flasks = new int[Alchemist.KINDS];

	{
		image = GeneralAsset.ARTIFACT_TOOLKIT;
		defaultAction = AC_OPEN;
		unique = true;
		bones = false;
	}

	@Override
	public boolean isUpgradable() {
		return true;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public String name() {
		return Tr.t("pocket alembic");
	}

	@Override
	public String status() {
		return Integer.toString(count());
	}

	@Override
	public String desc() {
		String d = Tr.t("A small copper still that brews potions anywhere. Each slain enemy fills it with essence, and essence becomes a flask of a potion you already know. Two equal seeds also become the potion of that seed.\n\nDrink a flask to empower yourself, or throw fire, frost, toxic, paralytic and levitation flasks to attack. The surprise flask is your regular attack: each throw has a random effect. You carry a few, and brew more with essence. Upgrading the alembic makes every flask stronger.");
		if (Dungeon.hero != null) d += "\n\n" + Tr.t("Surprise flask: _%1$d to %2$d_ damage.", acidMin(Dungeon.hero), acidMax(Dungeon.hero));
		return d + "\n" + Tr.t("Essence: _%1$d/%2$d_. Flasks: _%3$d/%4$d_.", essence, MAX, count(), capacity(Dungeon.hero));
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_DROP);
		actions.remove(AC_THROW);
		if (Alchemist.is(hero)) {
			actions.add(AC_OPEN);
			actions.add(AC_ACID);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_OPEN.equals(action)) return Tr.t("OPEN");
		return AC_ACID.equals(action) ? Tr.t("SURPRISE FLASK") : super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_OPEN.equals(action)) GameScene.show(new WndAlembic(this, hero));
		else if (AC_ACID.equals(action)) throwAcid(hero);
	}

	// ---------- essência e frascos

	public int count() {
		int n = 0;
		for (int f : flasks) n += f;
		return n;
	}

	public int count(int kind) {
		return flasks[kind];
	}

	public void gain(int amount) {
		essence = Math.min(MAX, essence + amount);
		updateQuickslot();
	}

	/** Alambique Maior: uma vaga por ponto */
	public static int capacity(Hero hero) {
		return CAPACITY + (hero == null ? 0 : hero.pointsInTalent(Talent.AL_BIG_ALEMBIC));
	}

	/** Mão Firme: o frasco jogado não foi gasto? */
	boolean steady(Hero hero) {
		if (Random.Int(100) >= 10 * hero.pointsInTalent(Talent.AL_STEADY_HAND)) return false;
		GLog.p(Tr.t("Steady hand: the flask was not spent."));
		return true;
	}

	/** o que gasta agora: escondido (Invisibilidade), metade */
	public static int cost(Hero hero, int kind) {
		return Tonic.has(hero, Alchemist.INVISIBILITY) ? cost(kind) / 2 : cost(kind);
	}

	/** a Cura gasta o triplo */
	public static int cost(int kind) {
		//James (28/12): o frasco surpresa ficou mais fraco, então o elemento preparado custa menos
		if (kind == Alchemist.HEALING) return 3 * COST;
		return Alchemist.throwable(kind) ? COST * 3 / 4 : COST;
	}

	/** Experiência ele não prepara: subiria de nível sem parar */
	public static boolean brewable(int kind) {
		return kind != Alchemist.EXPERIENCE && Alchemist.potion(kind).isKnown();
	}

	public boolean fill(int kind) {
		if (count() >= capacity(Dungeon.hero)) return false;
		flasks[kind]++;
		updateQuickslot();
		return true;
	}

	/** gasta um turno e a essência; diz se preparou */
	public boolean brew(Hero hero, int kind) {
		if (!hero.ready || !brewable(kind)) return false;
		if (count() >= capacity(Dungeon.hero)) {
			GLog.w(Tr.t("The alembic only holds %d flasks.", capacity(hero)));
			return false;
		}
		if (essence < cost(hero, kind)) {
			GLog.w(Tr.t("Not enough essence: defeat enemies to fill the alembic."));
			return false;
		}
		essence -= cost(hero, kind);
		fill(kind);
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		hero.sprite.operate(hero.pos);
		hero.busy();
		hero.spend(Tonic.time(hero));
		return true;
	}

	/** sementes que dão um par */
	public static ArrayList<Plant.Seed> pairs(Hero hero) {
		ArrayList<Plant.Seed> list = new ArrayList<>();
		for (Item i : hero.belongings)
			if (i instanceof Plant.Seed && i.quantity() >= 2 && Potion.SeedToPotion.types.containsKey(i.getClass())) list.add((Plant.Seed) i);
		return list;
	}

	/** duas sementes iguais viram a poção delas, com o mesmo limite de curas do caldeirão */
	public static void distill(Hero hero, Plant.Seed seed) {
		if (!hero.ready || !hero.belongings.contains(seed) || seed.quantity() < 2) return;
		Potion potion = Reflection.newInstance(Potion.SeedToPotion.types.get(seed.getClass()));
		seed.detach(hero.belongings.backpack);
		seed.detach(hero.belongings.backpack);
		potion.identify();
		if (potion instanceof PotionOfHealing) {
			if (Random.Int(10) < Dungeon.LimitedDrops.COOKING_HP.count)
				potion = (Potion) com.qsr.customspd.items.Generator.randomUsingDefaults(com.qsr.customspd.items.Generator.Category.POTION);
			else Dungeon.LimitedDrops.COOKING_HP.count++;
		}
		GLog.p(Tr.t("The seeds became: %s.", potion.name()));
		if (!potion.collect(hero.belongings.backpack)) Dungeon.level.drop(potion, hero.pos).sprite.drop();
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		hero.sprite.operate(hero.pos);
		hero.busy();
		hero.spend(Tonic.time(hero));
	}

	/** James (28/12): frascos surpresa prontos; o ataque comum gasta um */
	public int wild() {
		return wild;
	}

	/** prepara um frasco surpresa com essência, como os outros */
	public boolean brewWild(Hero hero) {
		if (!hero.ready) return false;
		if (wild >= MAX_WILD) {
			GLog.w(Tr.t("The alembic holds at most %d surprise flasks.", MAX_WILD));
			return false;
		}
		if (essence < WILD_COST) {
			GLog.w(Tr.t("Not enough essence: defeat enemies to fill the alembic."));
			return false;
		}
		essence -= WILD_COST;
		wild++;
		updateQuickslot();
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		hero.sprite.operate(hero.pos);
		hero.busy();
		hero.spend(Tonic.time(hero));
		return true;
	}

	public boolean takeWild() {
		if (wild <= 0) return false;
		wild--;
		updateQuickslot();
		return true;
	}

	public boolean take(int kind) {
		if (flasks[kind] <= 0) return false;
		flasks[kind]--;
		updateQuickslot();
		return true;
	}

	public void drink(Hero hero, int kind) {
		if (Alchemist.pointless(hero, kind)) {
			GLog.w(Tr.t("Needs the talent Manifest Element."));
			return;
		}
		if (!hero.ready || !take(kind)) return;
		hero.busy();
		hero.spend(Tonic.sip(hero));
		Alchemist.drinkFlask(hero, kind);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		hero.sprite.operate(hero.pos);
	}

	public void aim(final Hero hero, final int kind) {
		if (flasks[kind] <= 0 || !Alchemist.throwable(kind)) return;
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer target) {
				if (target == null || !hero.ready || count(kind) == 0) return;
				if (!steady(hero)) take(kind);
				new Flask(kind).cast(hero, target);
			}
			@Override
			public String prompt() {
				return Tr.t("Choose where to throw");
			}
		});
	}

	/** Mestre das Misturas: com que frasco este pode ir junto */
	public ArrayList<Integer> partners(int kind) {
		ArrayList<Integer> list = new ArrayList<>();
		for (int k = 0; k < Alchemist.KINDS; k++)
			if (Alchemist.throwable(k) && flasks[k] >= (k == kind ? 2 : 1)) list.add(k);
		return list;
	}

	/** Mestre das Misturas: dois frascos num arremesso só */
	public void aimTwo(final Hero hero, final int one, final int two) {
		if (hero.subClass != com.qsr.customspd.actors.hero.HeroSubClass.MIXER || flasks[one] == 0 || !partners(one).contains(two)) return;
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer target) {
				if (target == null || !hero.ready || count(one) == 0 || !partners(one).contains(two)) return;
				if (!steady(hero)) take(one);
				if (!steady(hero)) take(two);
				new Flask(one, two).cast(hero, target);
			}
			@Override
			public String prompt() {
				return Tr.t("Choose where to throw");
			}
		});
	}

	// ---------- o frasco surpresa

	/** cresce com o nível do herói e com as melhorias do alambique, no passo do estilingue da Druida */
	public int acidMin(Hero hero) {
		return 4 + hero.lvl / 3 + 2 * level();
	}

	public int acidMax(Hero hero) {
		return 10 + 2 * hero.lvl / 3 + 4 * level();
	}

	public int acidRoll(Hero hero) {
		//Frasco Reforçado
		return Math.round(Random.NormalIntRange(acidMin(hero), acidMax(hero)) * (1 + 0.05f * hero.pointsInTalent(Talent.AL_REINFORCED)));
	}

	public void throwAcid(final Hero hero) {
		if (!Alchemist.is(hero)) return;
		if (wild <= 0) {
			GLog.w(Tr.t("No surprise flasks left: brew more with essence."));
			return;
		}
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer target) {
				if (target != null && hero.ready && takeWild()) new Acid(WildFlask.roll(Actor.findChar(target))).cast(hero, target);
			}
			@Override
			public String prompt() {
				return Tr.t("Choose where to throw");
			}
		});
	}

	/** corta o arremesso no alcance dele */
	static int reach(Hero user, int full) {
		int range = RANGE + Tonic.reach(user);
		if (Dungeon.level.distance(user.pos, full) <= range) return full;
		int last = user.pos;
		for (int cell : new Ballistica(user.pos, full, Ballistica.STOP_TARGET).path) {
			if (Dungeon.level.distance(user.pos, cell) > range) break;
			last = cell;
			if (cell == full) break;
		}
		return last;
	}

	/** o frasco comum; o nome da classe ficou de quando era só ácido. O efeito é sorteado no arremesso (WildFlask) */
	public class Acid extends MissileWeapon {

		private final int effect;

		public Acid() {
			this(WildFlask.roll(null));
		}

		public Acid(int effect) {
			this.effect = effect;
			image = WildFlask.image(effect);
		}

		{
			hitSound = Assets.Sounds.SHATTER;
			tier = 1;
		}

		/** de perto ele não perde a pontaria: é o ataque comum dele, e só leva arma leve */
		@Override
		protected float adjacentAccFactor(Char owner, Char target) {
			return Math.max(1f, super.adjacentAccFactor(owner, target));
		}

		@Override
		public String name() {
			return Tr.t("surprise flask");
		}

		@Override
		public String desc() {
			return WildFlask.about();
		}

		@Override
		public int min(int lvl) {
			return acidMin(Dungeon.hero);
		}

		@Override
		public int max(int lvl) {
			return acidMax(Dungeon.hero);
		}

		@Override
		public int damageRoll(Char owner) {
			return acidRoll((Hero) owner);
		}

		@Override
		public int STRReq(int lvl) {
			return 0;
		}

		@Override
		public int throwPos(Hero user, int dst) {
			return reach(user, super.throwPos(user, dst));
		}

		@Override
		public float castDelay(Char user, int dst) {
			return super.castDelay(user, dst) * Tonic.time(user);
		}

		@Override
		public void cast(Hero user, int dst) {
			super.cast(user, dst);
			WildFlask.trail(user, throwPos(user, dst), effect);
		}

		@Override
		public void onThrow(int cell) {
			parent = null;
			WildFlask.shatter(cell, effect);
			Char enemy = Actor.findChar(cell);
			if (enemy == null || enemy == curUser) {
				Sample.INSTANCE.play(Assets.Sounds.SHATTER, 0.6f, 1.2f);
				Dungeon.level.pressCell(cell);
			} else {
				Alchemist.flaskHit = true;
				try {
					//Ácido Grudento
					if (curUser.shoot(enemy, this)) {
						if (enemy.alignment == Char.Alignment.ENEMY) ClassSpecial.onFlask(curUser);
						WildFlask.apply(curUser, enemy, effect);
						if (enemy.isAlive() && curUser.hasTalent(Talent.AL_STICKY_ACID))
							Buff.affect(enemy, Ooze.class).set(1 + curUser.pointsInTalent(Talent.AL_STICKY_ACID));
					}
				} finally {
					Alchemist.flaskHit = false;
				}
			}
		}
	}

	/** frasco preparado em voo */
	public static class Flask extends Item {

		private int kind = 0, second = -1;

		public Flask() {}

		public Flask(int kind) {
			this.kind = kind;
		}

		/** dois juntos; o segundo voa atrás, um pouco ao lado */
		public Flask(int kind, int second) {
			this.kind = kind;
			this.second = second;
		}

		@Override
		public void cast(Hero user, int dst) {
			super.cast(user, dst);
			if (second < 0 || user.sprite == null || user.sprite.parent == null) return;
			com.watabou.utils.PointF a = user.sprite.center(), b = com.qsr.customspd.tiles.DungeonTilemap.tileCenterToWorld(throwPos(user, dst));
			((com.qsr.customspd.sprites.MissileSprite) user.sprite.parent.recycle(com.qsr.customspd.sprites.MissileSprite.class))
					.reset(new com.watabou.utils.PointF(a.x, a.y - 7), new com.watabou.utils.PointF(b.x, b.y - 7), new Flask(second), null);
		}

		@Override
		public Asset image() {
			return Alchemist.potion(kind).image();
		}

		@Override
		public String name() {
			return Alchemist.potion(kind).name();
		}

		@Override
		public int throwPos(Hero user, int dst) {
			return reach(user, super.throwPos(user, dst));
		}

		@Override
		public float castDelay(Char user, int dst) {
			return super.castDelay(user, dst) * Tonic.time(user);
		}

		@Override
		public void onThrow(int cell) {
			Dungeon.level.pressCell(cell);
			Alchemist.burst(curUser, kind, cell);
			if (second >= 0) Alchemist.burst(curUser, second, cell);
		}
	}

	private static final String ESSENCE = "essence", FLASKS = "flasks", WILD = "wild";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ESSENCE, essence);
		bundle.put(FLASKS, flasks);
		bundle.put(WILD, wild);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		essence = bundle.getInt(ESSENCE);
		wild = bundle.getInt(WILD);
		int[] saved = bundle.getIntArray(FLASKS);
		if (saved != null) System.arraycopy(saved, 0, flasks, 0, Math.min(saved.length, flasks.length));
	}
}
